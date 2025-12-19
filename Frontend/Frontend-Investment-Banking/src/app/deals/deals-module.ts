import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { SharedModule } from '../shared/shared-module';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule } from '@angular/material/paginator';
import { MatSortModule } from '@angular/material/sort';
import { MatInputModule } from '@angular/material/input';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { MatChipsModule } from '@angular/material/chips';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatDialogModule } from '@angular/material/dialog';

import { DealListComponent } from './deal-list/deal-list.component';
import { DealFormComponent } from './deal-form/deal-form.component';
import { DealDetailsComponent } from './deal-details/deal-details.component';
import { PipelineBoardComponent } from './pipeline-board/pipeline-board.component';
import { AddNoteDialogComponent } from './deal-details/add-note-dialog.component';

const routes: Routes = [
  { path: '', component: DealListComponent },
  { path: 'create', component: DealFormComponent },
  { path: 'pipeline', component: PipelineBoardComponent },
  { path: ':id', component: DealDetailsComponent },
  { path: ':id/edit', component: DealFormComponent }
];

@NgModule({
  imports: [
    RouterModule.forChild(routes),
    SharedModule,
    // standalone components imported so they can be used by the router and dialogs
    DealListComponent,
    DealFormComponent,
    DealDetailsComponent,
    PipelineBoardComponent,
    AddNoteDialogComponent,
    // material modules used in templates declared here
    MatTableModule,
    MatPaginatorModule,
    MatSortModule,
    MatInputModule,
    MatDatepickerModule,
    MatNativeDateModule,
    MatChipsModule,
    MatAutocompleteModule,
    MatProgressSpinnerModule,
    MatDialogModule
  ]
})
export class DealsModule { }