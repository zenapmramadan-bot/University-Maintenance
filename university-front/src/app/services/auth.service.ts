import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

export interface User {
  id: number; name: string; email: string; role: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private url = 'http://localhost:8080/api/auth';
  constructor(private http: HttpClient) {}
  register(data: any): Observable<User> {
    return this.http.post<User>(this.url + '/register', data).pipe(tap(user => this.saveUser(user)));
  }
  login(data: any): Observable<User> {
    return this.http.post<User>(this.url + '/login', data).pipe(tap(user => this.saveUser(user)));
  }
  saveUser(user: User): void { localStorage.setItem('universityUser', JSON.stringify(user)); }
  getUser(): User | null {
    const value = localStorage.getItem('universityUser');
    return value ? JSON.parse(value) : null;
  }
  logout(): void { localStorage.removeItem('universityUser'); }
}
