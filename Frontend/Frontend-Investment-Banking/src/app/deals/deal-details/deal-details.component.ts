import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatDialog } from '@angular/material/dialog';
import { SharedModule } from '../../shared/shared-module';
import { DealService } from '../../core/services/deal.service';
import { AuthService } from '../../core/services/auth.service';
import { NotificationService } from '../../core/services/notification.service';
import { Deal, DealNote, NoteType, NoteRequest } from '../../core/models/deal.model';
import { AddNoteDialogComponent } from './add-note-dialog.component';

@Component({
  selector: 'app-deal-details',
  templateUrl: './deal-details.component.html',
  styleUrls: ['./deal-details.component.scss'],
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, SharedModule, RouterModule]
})
export class DealDetailsComponent implements OnInit {
  deal: Deal | null = null;
  loading = false;
  notes: DealNote[] = [];
  noteForm: FormGroup;
  addingNote = false;

  noteTypes = [
    { value: 'INTERNAL', label: 'Internal' },
    { value: 'CLIENT_COMMUNICATION', label: 'Client Communication' },
    { value: 'MEETING_SUMMARY', label: 'Meeting Summary' },
    { value: 'FOLLOW_UP', label: 'Follow Up' }
  ];

  stages = [
    { value: 'PROSPECT', label: 'Prospect' },
    { value: 'UNDER_EVALUATION', label: 'Under Evaluation' },
    { value: 'TERM_SHEET_SUBMITTED', label: 'Term Sheet Submitted' },
    { value: 'CLOSED', label: 'Closed' },
    { value: 'LOST', label: 'Lost' }
  ];

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private dealService: DealService,
    public authService: AuthService,
    private notification: NotificationService,
    private fb: FormBuilder,
    private dialog: MatDialog
  ) {
    this.noteForm = this.fb.group({
      content: ['', [Validators.required, Validators.maxLength(1000)]],
      noteType: ['INTERNAL'],
      isPrivate: [false]
    });
  }

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      const id = +params['id'];
      if (id) {
        this.loadDeal(id);
      }
    });
  }

  loadDeal(id: number): void {
    this.loading = true;
    this.dealService.getDealById(id).subscribe({
      next: (deal) => {
        this.deal = deal;
        this.loading = false;
      },
      error: () => {
        this.notification.showError('Failed to load deal details');
        this.loading = false;
        this.router.navigate(['/deals']);
      }
    });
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

  formatCurrency(value: number, currency: string = 'USD'): string {
    if (value >= 1000000) {
      return `${currency} ${(value / 1000000).toFixed(1)}M`;
    } else if (value >= 1000) {
      return `${currency} ${(value / 1000).toFixed(1)}K`;
    }
    return `${currency} ${value}`;
  }

  updateDealStage(newStage: string): void {
    if (!this.deal) return;

    if (confirm(`Change deal stage to ${newStage}?`)) {
      this.dealService.updateDealStage(this.deal.id, newStage).subscribe({
        next: (updatedDeal) => {
          this.deal = updatedDeal;
          this.notification.showSuccess('Deal stage updated');
        },
        error: () => {
          this.notification.showError('Failed to update deal stage');
        }
      });
    }
  }

  updateDealValue(): void {
    if (!this.deal) return;

    const newValue = prompt('Enter new deal value:', this.deal.dealValue.toString());
    if (newValue && !isNaN(parseFloat(newValue))) {
      this.dealService.updateDealValue(this.deal.id, parseFloat(newValue)).subscribe({
        next: (updatedDeal) => {
          this.deal = updatedDeal;
          this.notification.showSuccess('Deal value updated');
        },
        error: () => {
          this.notification.showError('Only ADMIN can update deal value');
        }
      });
    }
  }

  openAddNoteDialog(): void {
    const dialogRef = this.dialog.open(AddNoteDialogComponent, {
      width: '500px',
      data: { dealId: this.deal?.id }
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result) {
        this.loadDeal(this.deal!.id);
      }
    });
  }

  deleteDeal(): void {
    if (!this.deal) return;

    if (confirm('Are you sure you want to delete this deal? This action cannot be undone.')) {
      this.dealService.deleteDeal(this.deal.id).subscribe({
        next: () => {
          this.notification.showSuccess('Deal deleted successfully');
          this.router.navigate(['/deals']);
        },
        error: () => {
          this.notification.showError('Failed to delete deal. Only ADMIN can delete deals.');
        }
      });
    }
  }

  archiveDeal(): void {
    if (!this.deal) return;

    if (confirm('Archive this deal?')) {
      // Implement archive functionality
      this.notification.showInfo('Archive functionality to be implemented');
    }
  }
}