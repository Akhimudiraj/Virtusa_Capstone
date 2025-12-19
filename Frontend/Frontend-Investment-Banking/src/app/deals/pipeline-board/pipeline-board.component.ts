import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { CdkDragDrop, moveItemInArray, transferArrayItem } from '@angular/cdk/drag-drop';
import { DragDropModule } from '@angular/cdk/drag-drop';
import { DealService } from '../../core/services/deal.service';
import { AuthService } from '../../core/services/auth.service';
import { NotificationService } from '../../core/services/notification.service';
import { Deal, DealStage, PipelineSummary } from '../../core/models/deal.model';
import { SharedModule } from '../../shared/shared-module';

@Component({
  selector: 'app-pipeline-board',
  templateUrl: './pipeline-board.component.html',
  styleUrls: ['./pipeline-board.component.scss']
  ,
  standalone: true,
  imports: [CommonModule, DragDropModule, SharedModule, RouterModule]
})
export class PipelineBoardComponent implements OnInit {
  getConnectedLists(): string[] {
    return this.stages.map(s => s.stage);
  }

  stages: { stage: DealStage, label: string, deals: Deal[], summary?: PipelineSummary }[] = [
    { stage: 'PROSPECT', label: 'Prospect', deals: [] },
    { stage: 'UNDER_EVALUATION', label: 'Under Evaluation', deals: [] },
    { stage: 'TERM_SHEET_SUBMITTED', label: 'Term Sheet', deals: [] },
    { stage: 'CLOSED', label: 'Closed', deals: [] },
    { stage: 'LOST', label: 'Lost', deals: [] }
  ];

  loading = false;
  pipelineSummary: PipelineSummary[] = [];
  totalDeals = 0;
  totalValue = 0;

  constructor(
    private dealService: DealService,
    public authService: AuthService,
    private notification: NotificationService
  ) {}

  ngOnInit(): void {
    this.loadPipelineData();
  }

  loadPipelineData(): void {
    this.loading = true;
    
    // Load deals by stage
    this.stages.forEach(stageItem => {
      this.dealService.getDealsByStage(stageItem.stage).subscribe({
        next: (deals) => {
          stageItem.deals = deals;
        },
        error: () => {
          this.notification.showError(`Failed to load ${stageItem.label} deals`);
        }
      });
    });

    // Load pipeline summary
    this.dealService.getPipelineSummary().subscribe({
      next: (summary) => {
        this.pipelineSummary = summary;
        this.calculateTotals();
        this.updateStageSummaries();
        this.loading = false;
      },
      error: () => {
        this.notification.showError('Failed to load pipeline summary');
        this.loading = false;
      }
    });
  }

  calculateTotals(): void {
    this.totalDeals = this.pipelineSummary.reduce((sum, stage) => sum + stage.dealCount, 0);
    this.totalValue = this.pipelineSummary.reduce((sum, stage) => sum + stage.totalValue, 0);
  }

  updateStageSummaries(): void {
    this.stages.forEach(stageItem => {
      const summary = this.pipelineSummary.find(s => s.stage === stageItem.stage);
      if (summary) {
        stageItem.summary = summary;
      }
    });
  }

  drop(event: CdkDragDrop<Deal[]>, newStage: DealStage): void {
    if (event.previousContainer === event.container) {
      moveItemInArray(event.container.data, event.previousIndex, event.currentIndex);
    } else {
      const deal = event.previousContainer.data[event.previousIndex];
      
      // Update deal stage on backend
      this.dealService.updateDealStage(deal.id, newStage).subscribe({
        next: (updatedDeal) => {
          transferArrayItem(
            event.previousContainer.data,
            event.container.data,
            event.previousIndex,
            event.currentIndex
          );
          
          // Update the deal in the new array
          event.container.data[event.currentIndex] = updatedDeal;
          
          this.notification.showSuccess(`Deal moved to ${this.getStageLabel(newStage)}`);
          this.loadPipelineData(); // Refresh summaries
        },
        error: () => {
          this.notification.showError('Failed to update deal stage');
        }
      });
    }
  }

  getStageLabel(stage: DealStage): string {
    const stageItem = this.stages.find(s => s.stage === stage);
    return stageItem ? stageItem.label : stage;
  }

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
}