import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { 
  Deal, 
  CreateDealRequest, 
  UpdateDealRequest, 
  NoteRequest,
  PipelineSummary,
  PaginatedResponse 
} from '../models/deal.model';

@Injectable({
  providedIn: 'root'
})
export class DealService {
  constructor(private http: HttpClient) {}

  getAllDeals(page: number = 0, size: number = 10, sortBy: string = 'updatedAt', direction: string = 'desc'): Observable<PaginatedResponse<Deal>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString())
      .set('sortBy', sortBy)
      .set('direction', direction);

    return this.http.get<PaginatedResponse<Deal>>(`${environment.apiUrl}/deals`, { params });
  }

  getDealById(id: number): Observable<Deal> {
    return this.http.get<Deal>(`${environment.apiUrl}/deals/${id}`);
  }

  createDeal(deal: CreateDealRequest): Observable<Deal> {
    return this.http.post<Deal>(`${environment.apiUrl}/deals`, deal);
  }

  updateDeal(id: number, deal: UpdateDealRequest): Observable<Deal> {
    return this.http.put<Deal>(`${environment.apiUrl}/deals/${id}`, deal);
  }

  updateDealStage(id: number, stage: string): Observable<Deal> {
    return this.http.patch<Deal>(`${environment.apiUrl}/deals/${id}/stage`, { stage });
  }

  updateDealValue(id: number, value: number): Observable<Deal> {
    return this.http.patch<Deal>(`${environment.apiUrl}/deals/${id}/value`, { value });
  }

  addNote(id: number, note: NoteRequest): Observable<Deal> {
    return this.http.post<Deal>(`${environment.apiUrl}/deals/${id}/notes`, note);
  }

  deleteDeal(id: number): Observable<void> {
    return this.http.delete<void>(`${environment.apiUrl}/deals/${id}`);
  }

  searchDeals(keyword: string): Observable<Deal[]> {
    return this.http.get<Deal[]>(`${environment.apiUrl}/deals/search`, {
      params: { keyword }
    });
  }

  getPipelineSummary(): Observable<PipelineSummary[]> {
    return this.http.get<PipelineSummary[]>(`${environment.apiUrl}/deals/pipeline/summary`);
  }

  getUpcomingDeals(): Observable<Deal[]> {
    return this.http.get<Deal[]>(`${environment.apiUrl}/deals/upcoming`);
  }

  getDealsByStage(stage: string): Observable<Deal[]> {
    return this.http.get<Deal[]>(`${environment.apiUrl}/deals`, {
      params: { stage }
    });
  }
}