import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { Deal, DealStage } from '../../../core/models/deal.model';
import { TruncatePipe } from '../../pipes/truncate.pipe';

@Component({
  selector: 'app-deal-card',
  templateUrl: './deal-card.component.html',
  styleUrls: ['./deal-card.component.scss'],
  standalone: true,
  imports: [CommonModule, MatCardModule, MatFormFieldModule, MatSelectModule, MatIconModule, MatButtonModule, MatCheckboxModule, TruncatePipe]
})
export class DealCardComponent {
  @Input() deal!: Deal;
  @Input() showActions = true;
  @Output() view = new EventEmitter<number>();
  @Output() edit = new EventEmitter<number>();
  @Output() delete = new EventEmitter<number>();
  @Output() stageChange = new EventEmitter<{id: number, stage: DealStage}>();

  stages: {value: DealStage, label: string}[] = [
    {value: 'PROSPECT', label: 'Prospect'},
    {value: 'UNDER_EVALUATION', label: 'Under Evaluation'},
    {value: 'TERM_SHEET_SUBMITTED', label: 'Term Sheet'},
    {value: 'CLOSED', label: 'Closed'},
    {value: 'LOST', label: 'Lost'}
  ];

  getStageClass(stage: DealStage): string {
    const classes: Record<DealStage, string> = {
      'PROSPECT': 'stage-prospect',
      'UNDER_EVALUATION': 'stage-evaluation',
      'TERM_SHEET_SUBMITTED': 'stage-termsheet',
      'CLOSED': 'stage-closed',
      'LOST': 'stage-lost'
    };
    return classes[stage] || '';
  }

  formatCurrency(value: number): string {
    if (value >= 1000000) {
      return '$' + (value / 1000000).toFixed(1) + 'M';
    } else if (value >= 1000) {
      return '$' + (value / 1000).toFixed(1) + 'K';
    }
    return '$' + value.toString();
  }

  onView(): void {
    this.view.emit(this.deal.id);
  }

  onEdit(): void {
    this.edit.emit(this.deal.id);
  }

  onDelete(): void {
    if (confirm('Are you sure you want to delete this deal?')) {
      this.delete.emit(this.deal.id);
    }
  }

  onStageChange(newStage: DealStage): void {
    this.stageChange.emit({id: this.deal.id, stage: newStage});
  }
}