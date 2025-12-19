import { Component, Inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, FormsModule } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule } from '@angular/material/dialog';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { UserService } from '../../core/services/user.service';
import { NotificationService } from '../../core/services/notification.service';
import { User } from '../../core/models/user.model';

@Component({
  selector: 'app-edit-user-dialog',
  templateUrl: './edit-user-dialog.component.html',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatDialogModule,
    MatProgressSpinnerModule
  ]
})
export class EditUserDialogComponent {
  userForm: FormGroup;
  submitting = false;

  roles = [
    { value: 'USER', label: 'User' },
    { value: 'ADMIN', label: 'Admin' }
  ];

  constructor(
    private fb: FormBuilder,
    private dialogRef: MatDialogRef<EditUserDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: { user: User },
    private userService: UserService,
    private notification: NotificationService
  ) {
    this.userForm = this.fb.group({
      firstName: [data.user.firstName || ''],
      lastName: [data.user.lastName || ''],
      role: [data.user.role, { disabled: data.user.id === 1 }], // Don't allow editing admin user's role
      department: [data.user.department || '']
    });
  }

  get f() { return this.userForm.controls; }

  onSubmit(): void {
    if (this.userForm.invalid) {
      return;
    }

    this.submitting = true;
    this.userService.updateUser(this.data.user.id, this.userForm.value).subscribe({
      next: () => {
        this.notification.showSuccess('User updated successfully');
        this.dialogRef.close(true);
      },
      error: () => {
        this.submitting = false;
        this.notification.showError('Failed to update user');
      }
    });
  }

  onCancel(): void {
    this.dialogRef.close(false);
  }
}