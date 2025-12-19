import { Component, OnInit, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatPaginator } from '@angular/material/paginator';
import { MatSort } from '@angular/material/sort';
import { MatTableDataSource } from '@angular/material/table';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule } from '@angular/material/paginator';
import { MatSortModule } from '@angular/material/sort';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { FormsModule } from '@angular/forms';
import { AuditService } from '../../core/services/audit.service';
import { NotificationService } from '../../core/services/notification.service';
import { AuditLog } from '../../core/models/audit.model';

@Component({
  selector: 'app-audit-logs',
  templateUrl: './audit-logs.component.html',
  styleUrls: ['./audit-logs.component.scss'],
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatTableModule,
    MatPaginatorModule,
    MatSortModule,
    MatIconModule,
    MatButtonModule,
    MatTooltipModule,
    MatFormFieldModule,
    MatInputModule,
    MatProgressSpinnerModule
  ]
})
export class AuditLogsComponent implements OnInit {
  displayedColumns: string[] = ['timestamp', 'username', 'action', 'entityType', 'entityId', 'details', 'ipAddress'];
  dataSource = new MatTableDataSource<AuditLog>();
  
  @ViewChild(MatPaginator) paginator!: MatPaginator;
  @ViewChild(MatSort) sort!: MatSort;
  
  loading = false;
  searchTerm = '';
  startDate?: Date;
  endDate?: Date;
  
  constructor(
    private auditService: AuditService,
    private notification: NotificationService
  ) {}

  ngOnInit(): void {
    this.loadAuditLogs();
  }

  ngAfterViewInit(): void {
    this.dataSource.paginator = this.paginator;
    this.dataSource.sort = this.sort;
  }

  loadAuditLogs(): void {
    this.loading = true;
    this.auditService.getAuditLogs(
      this.paginator?.pageIndex || 0,
      this.paginator?.pageSize || 20
    ).subscribe({
      next: (response) => {
        this.dataSource.data = response.content;
        this.paginator.length = response.totalElements;
        this.loading = false;
      },
      error: () => {
        this.notification.showError('Failed to load audit logs');
        this.loading = false;
      }
    });
  }

  applyFilter(): void {
    this.paginator.pageIndex = 0;
    this.loadAuditLogs();
  }

  clearFilters(): void {
    this.searchTerm = '';
    this.startDate = undefined;
    this.endDate = undefined;
    this.applyFilter();
  }

  formatDate(dateString: string): string {
    return new Date(dateString).toLocaleString();
  }

  getActionColor(action: string): string {
    if (action.includes('CREATE')) return '#4caf50';
    if (action.includes('UPDATE')) return '#2196f3';
    if (action.includes('DELETE')) return '#f44336';
    if (action.includes('LOGIN')) return '#9c27b0';
    return '#666';
  }
}