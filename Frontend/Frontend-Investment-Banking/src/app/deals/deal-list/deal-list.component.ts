import { Component, OnInit, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatPaginator } from '@angular/material/paginator';
import { MatSort } from '@angular/material/sort';
import { MatTableDataSource } from '@angular/material/table';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule } from '@angular/material/paginator';
import { MatSortModule } from '@angular/material/sort';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { SharedModule } from '../../shared/shared-module';
import { DealService } from '../../core/services/deal.service';
import { AuthService } from '../../core/services/auth.service';
import { NotificationService } from '../../core/services/notification.service';
import { Deal, DealStage } from '../../core/models/deal.model';

@Component({
  selector: 'app-deal-list',
  templateUrl: './deal-list.component.html',
  styleUrls: ['./deal-list.component.scss'],
  standalone: true,
  imports: [CommonModule, SharedModule, MatTableModule, MatPaginatorModule, MatSortModule, MatProgressSpinnerModule, RouterModule, FormsModule]
})
export class DealListComponent implements OnInit {
  displayedColumns: string[] = ['dealId', 'clientName', 'dealType', 'sector', 'dealValue', 'currentStage', 'probability', 'createdByName', 'updatedAt', 'actions'];
  dataSource = new MatTableDataSource<Deal>();
  
  @ViewChild(MatPaginator) paginator!: MatPaginator;
  @ViewChild(MatSort) sort!: MatSort;
  
  loading = false;
  searchTerm = '';
  selectedStage = '';
  selectedType = '';
  
  stages = [
    { value: '', label: 'All Stages' },
    { value: 'PROSPECT', label: 'Prospect' },
    { value: 'UNDER_EVALUATION', label: 'Under Evaluation' },
    { value: 'TERM_SHEET_SUBMITTED', label: 'Term Sheet Submitted' },
    { value: 'CLOSED', label: 'Closed' },
    { value: 'LOST', label: 'Lost' }
  ];
  
  types = [
    { value: '', label: 'All Types' },
    { value: 'M_AND_A', label: 'M&A' },
    { value: 'EQUITY_FINANCING', label: 'Equity Financing' },
    { value: 'DEBT_OFFERING', label: 'Debt Offering' },
    { value: 'IPO_MANDATE', label: 'IPO Mandate' }
  ];

  constructor(
    private dealService: DealService,
    public authService: AuthService,
    private notification: NotificationService
  ) {}

  ngOnInit(): void {
    this.loadDeals();
  }

  ngAfterViewInit(): void {
    this.dataSource.paginator = this.paginator;
    this.dataSource.sort = this.sort;
  }

  loadDeals(): void {
    this.loading = true;
    this.dealService.getAllDeals(
      this.paginator?.pageIndex || 0,
      this.paginator?.pageSize || 10
    ).subscribe({
      next: (response) => {
        this.dataSource.data = response.content;
        this.paginator.length = response.totalElements;
        this.loading = false;
      },
      error: (error) => {
        this.notification.showError('Failed to load deals');
        this.loading = false;
      }
    });
  }

  applyFilter(): void {
    this.paginator.pageIndex = 0;
    this.loadDeals();
  }

  onSearch(): void {
    if (this.searchTerm.trim()) {
      this.dealService.searchDeals(this.searchTerm).subscribe({
        next: (deals) => {
          this.dataSource.data = deals;
        },
        error: () => {
          this.notification.showError('Search failed');
        }
      });
    } else {
      this.loadDeals();
    }
  }

  onStageChange(id: number, stage: DealStage): void {
    this.dealService.updateDealStage(id, stage).subscribe({
      next: () => {
        this.notification.showSuccess('Deal stage updated');
        this.loadDeals();
      },
      error: () => {
        this.notification.showError('Failed to update stage');
      }
    });
  }

  deleteDeal(id: number): void {
    if (confirm('Are you sure you want to delete this deal?')) {
      this.dealService.deleteDeal(id).subscribe({
        next: () => {
          this.notification.showSuccess('Deal deleted successfully');
          this.loadDeals();
        },
        error: () => {
          this.notification.showError('Failed to delete deal');
        }
      });
    }
  }

  getStageClass(stage: string): string {
    const classes: Record<string, string> = {
      'PROSPECT': 'stage-prospect',
      'UNDER_EVALUATION': 'stage-evaluation',
      'TERM_SHEET_SUBMITTED': 'stage-termsheet',
      'CLOSED': 'stage-closed',
      'LOST': 'stage-lost'
    };
    return classes[stage] || '';
  }
}