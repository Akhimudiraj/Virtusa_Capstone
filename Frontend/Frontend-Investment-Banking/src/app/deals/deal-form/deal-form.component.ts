import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule, FormsModule } from '@angular/forms';
import { SharedModule } from '../../shared/shared-module';
import { ActivatedRoute, Router } from '@angular/router';
import { DealService } from '../../core/services/deal.service';
import { UserService } from '../../core/services/user.service';
import { AuthService } from '../../core/services/auth.service';
import { NotificationService } from '../../core/services/notification.service';
import { CreateDealRequest, UpdateDealRequest, DealType, DealStage } from '../../core/models/deal.model';
import { User } from '../../core/models/user.model';

@Component({
  selector: 'app-deal-form',
  templateUrl: './deal-form.component.html',
  styleUrls: ['./deal-form.component.scss'],
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule, SharedModule]
})
export class DealFormComponent implements OnInit {
  dealForm: FormGroup;
  isEditMode = false;
  dealId: number | null = null;
  loading = false;
  submitting = false;
  
  dealTypes = [
    { value: 'M_AND_A', label: 'M&A' },
    { value: 'EQUITY_FINANCING', label: 'Equity Financing' },
    { value: 'DEBT_OFFERING', label: 'Debt Offering' },
    { value: 'IPO_MANDATE', label: 'IPO Mandate' }
  ];
  
  stages = [
    { value: 'PROSPECT', label: 'Prospect' },
    { value: 'UNDER_EVALUATION', label: 'Under Evaluation' },
    { value: 'TERM_SHEET_SUBMITTED', label: 'Term Sheet Submitted' },
    { value: 'CLOSED', label: 'Closed' },
    { value: 'LOST', label: 'Lost' }
  ];
  
  users: User[] = [];
  tags: string[] = [];
  filteredUsers: User[] = [];
  
  get f() { return this.dealForm.controls; }

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    public router: Router,
    private dealService: DealService,
    private userService: UserService,
    public authService: AuthService,
    private notification: NotificationService
  ) {
    this.dealForm = this.createForm();
  }

  ngOnInit(): void {
    this.loadUsers();
    
    this.route.params.subscribe(params => {
      if (params['id']) {
        this.isEditMode = true;
        this.dealId = +params['id'];
        this.loadDeal();
      }
    });
  }

  createForm(): FormGroup {
    return this.fb.group({
      clientName: ['', [Validators.required, Validators.maxLength(200)]],
      dealType: ['', Validators.required],
      sector: ['', [Validators.required, Validators.maxLength(100)]],
      subSector: ['', Validators.maxLength(100)],
      dealValue: [''],
      currency: ['USD'],
      currentStage: ['PROSPECT'],
      probability: [0, [Validators.min(0), Validators.max(100)]],
      summary: ['', [Validators.required, Validators.maxLength(1000)]],
      expectedCloseDate: [''],
      assignedToId: [''],
      tags: [[]],
      teamMemberIds: [[]]
    });
  }

  loadUsers(): void {
    this.userService.getAllUsers().subscribe({
      next: (users) => {
        this.users = users.filter(user => user.isActive);
        this.filteredUsers = [...this.users];
      },
      error: () => {
        this.notification.showError('Failed to load users');
      }
    });
  }

  loadDeal(): void {
    if (!this.dealId) return;
    
    this.loading = true;
    this.dealService.getDealById(this.dealId).subscribe({
      next: (deal) => {
        this.dealForm.patchValue(deal);
        this.tags = deal.tags || [];
        this.loading = false;
      },
      error: () => {
        this.notification.showError('Failed to load deal');
        this.loading = false;
      }
    });
  }

  filterUsers(event: any): void {
    const search = event.target.value.toLowerCase();
    this.filteredUsers = this.users.filter(user => 
      user.firstName.toLowerCase().includes(search) ||
      user.lastName.toLowerCase().includes(search) ||
      user.email.toLowerCase().includes(search)
    );
  }

  addTag(event: any): void {
    const input = event.input;
    const value = event.value;

    if ((value || '').trim()) {
      this.tags.push(value.trim());
    }

    if (input) {
      input.value = '';
    }
  }

  removeTag(tag: string): void {
    const index = this.tags.indexOf(tag);
    if (index >= 0) {
      this.tags.splice(index, 1);
    }
  }

  onSubmit(): void {
    if (this.dealForm.invalid) {
      return;
    }

    this.submitting = true;
    const formValue = this.dealForm.value;
    formValue.tags = this.tags;

    if (this.isEditMode && this.dealId) {
      const updateRequest: UpdateDealRequest = formValue;
      this.dealService.updateDeal(this.dealId, updateRequest).subscribe({
        next: () => {
          this.notification.showSuccess('Deal updated successfully');
          this.router.navigate(['/deals', this.dealId]);
        },
        error: () => {
          this.notification.showError('Failed to update deal');
          this.submitting = false;
        }
      });
    } else {
      const createRequest: CreateDealRequest = formValue;
      this.dealService.createDeal(createRequest).subscribe({
        next: (deal) => {
          this.notification.showSuccess('Deal created successfully');
          this.router.navigate(['/deals', deal.id]);
        },
        error: () => {
          this.notification.showError('Failed to create deal');
          this.submitting = false;
        }
      });
    }
  }

  toggleTeamMember(event: any, userId: number): void {
    const teamMemberIds = this.dealForm.get('teamMemberIds')?.value || [];
    if (event.checked) {
      if (!teamMemberIds.includes(userId)) {
        teamMemberIds.push(userId);
      }
    } else {
      const index = teamMemberIds.indexOf(userId);
      if (index > -1) {
        teamMemberIds.splice(index, 1);
      }
    }
    this.dealForm.get('teamMemberIds')?.setValue(teamMemberIds);
  }
}