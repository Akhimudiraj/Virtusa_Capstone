import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { User } from '../models/user.model';

@Injectable({
  providedIn: 'root'
})
export class UserService {
  constructor(private http: HttpClient) {}

  getAllUsers(): Observable<User[]> {
    return this.http.get<User[]>(`${environment.apiUrl}/admin/users`);
  }

  getUserById(id: number): Observable<User> {
    return this.http.get<User>(`${environment.apiUrl}/admin/users/${id}`);
  }

  createUser(user: any): Observable<User> {
    return this.http.post<User>(`${environment.apiUrl}/admin/users`, user);
  }

  updateUser(id: number, user: Partial<User>): Observable<User> {
    return this.http.put<User>(`${environment.apiUrl}/admin/users/${id}`, user);
  }

  updateUserStatus(id: number, isActive: boolean): Observable<void> {
    return this.http.patch<void>(`${environment.apiUrl}/admin/users/${id}/status`, null, {
      params: { isActive: isActive.toString() }
    });
  }

  updateUserRole(id: number, role: 'USER' | 'ADMIN'): Observable<void> {
    return this.http.patch<void>(`${environment.apiUrl}/admin/users/${id}/role`, null, {
      params: { role }
    });
  }
}