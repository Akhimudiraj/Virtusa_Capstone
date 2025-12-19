import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe, TitleCasePipe } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { DealService } from '../core/services/deal.service';
import { UserService } from '../core/services/user.service';
import { AuthService } from '../core/services/auth.service';
import { NotificationService } from '../core/services/notification.service';
import { Deal, PipelineSummary } from '../core/models/deal.model';
import { User } from '../core/models/user.model';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss'],
  standalone: true,
  imports: [CommonModule, DatePipe, TitleCasePipe, RouterModule, MatCardModule, MatIconModule, MatProgressSpinnerModule]
})
export class DashboardComponent implements OnInit {
  pipelineSummary: PipelineSummary[] = [];
  upcomingDeals: Deal[] = [];
  recentDeals: Deal[] = [];
  topUsers: User[] = [];
  
  loading = false;
  totalDeals = 0;
  totalValue = 0;
  activeUsers = 0;
  
  // Chart data
  chartData: any;
  chartOptions: any;

  constructor(
    private dealService: DealService,
    private userService: UserService,
    public authService: AuthService,
    private notification: NotificationService
  ) {}

  ngOnInit(): void {
    this.loadDashboardData();
    this.initChart();
  }

  loadDashboardData(): void {
    this.loading = true;

    // Load pipeline summary
    this.dealService.getPipelineSummary().subscribe({
      next: (summary) => {
        this.pipelineSummary = summary;
        this.calculateTotals();
        this.updateChartData();
      },
      error: () => {
        this.notification.showError('Failed to load pipeline summary');
      }
    });

    // Load upcoming deals
    this.dealService.getUpcomingDeals().subscribe({
      next: (deals) => {
        this.upcomingDeals = deals.slice(0, 5);
      },
      error: () => {
        this.notification.showError('Failed to load upcoming deals');
      }
    });

    // Load recent deals
    this.dealService.getAllDeals(0, 5).subscribe({
      next: (response) => {
        this.recentDeals = response.content;
      },
      error: () => {
        this.notification.showError('Failed to load recent deals');
      }
    });

    // Load active users
    this.userService.getAllUsers().subscribe({
      next: (users) => {
        this.activeUsers = users.filter(u => u.isActive).length;
        this.topUsers = users
          .filter(u => u.isActive)
          .sort((a, b) => (b.dealCount || 0) - (a.dealCount || 0))
          .slice(0, 5);
        this.loading = false;
      },
      error: () => {
        this.notification.showError('Failed to load users');
        this.loading = false;
      }
    });
  }

  calculateTotals(): void {
    this.totalDeals = this.pipelineSummary.reduce((sum, stage) => sum + stage.dealCount, 0);
    this.totalValue = this.pipelineSummary.reduce((sum, stage) => sum + stage.totalValue, 0);
  }

  initChart(): void {
    this.chartOptions = {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: {
          position: 'bottom',
          labels: {
            padding: 20,
            usePointStyle: true
          }
        }
      }
    };
  }

  updateChartData(): void {
    this.chartData = {
      labels: this.pipelineSummary.map(s => s.stageDisplayName),
      datasets: [
        {
          data: this.pipelineSummary.map(s => s.dealCount),
          backgroundColor: [
            '#FF9800', // Prospect
            '#2196F3', // Under Evaluation
            '#9C27B0', // Term Sheet
            '#4CAF50', // Closed
            '#F44336'  // Lost
          ],
          borderWidth: 1
        }
      ]
    };
  }

  formatCurrency(value: number): string {
    if (value >= 1000000) {
      return '$' + (value / 1000000).toFixed(1) + 'M';
    } else if (value >= 1000) {
      return '$' + (value / 1000).toFixed(1) + 'K';
    }
    return '$' + value.toString();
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