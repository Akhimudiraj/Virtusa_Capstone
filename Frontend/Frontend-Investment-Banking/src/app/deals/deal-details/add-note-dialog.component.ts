import { Component, Inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { DealService } from '../../core/services/deal.service';
import { NotificationService } from '../../core/services/notification.service';
import { SharedModule } from '../../shared/shared-module';

@Component({
  selector: 'app-add-note-dialog',
  templateUrl: './add-note-dialog.component.html',
  styleUrls: ['./add-note-dialog.component.scss'],
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, SharedModule]
})
export class AddNoteDialogComponent {
  noteForm: FormGroup;
  submitting = false;

  noteTypes = [
    { value: 'INTERNAL', label: 'Internal' },
    { value: 'CLIENT_COMMUNICATION', label: 'Client Communication' },
    { value: 'MEETING_SUMMARY', label: 'Meeting Summary' },
    { value: 'FOLLOW_UP', label: 'Follow Up' }
  ];

  constructor(
    private fb: FormBuilder,
    private dialogRef: MatDialogRef<AddNoteDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: { dealId: number },
    private dealService: DealService,
    private notification: NotificationService
  ) {
    this.noteForm = this.fb.group({
      content: ['', [Validators.required, Validators.maxLength(1000)]],
      noteType: ['INTERNAL'],
      isPrivate: [false]
    });
  }

  get f() { return this.noteForm.controls; }

  onSubmit(): void {
    if (this.noteForm.invalid) {
      return;
    }

    this.submitting = true;
    this.dealService.addNote(this.data.dealId, this.noteForm.value).subscribe({
      next: () => {
        this.notification.showSuccess('Note added successfully');
        this.dialogRef.close(true);
      },
      error: () => {
        this.notification.showError('Failed to add note');
        this.submitting = false;
      }
    });
  }

  onCancel(): void {
    this.dialogRef.close(false);
  }
}