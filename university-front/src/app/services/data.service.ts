import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { AuthService } from './auth.service';

@Injectable({ providedIn: 'root' })
export class DataService {
  private url = 'http://localhost:8080/api';
  constructor(private http: HttpClient, private auth: AuthService) {}
  private options() {
    const user = this.auth.getUser();
    return { headers: new HttpHeaders({ 'X-User-Id': String(user ? user.id : '') }) };
  }
  getCategories() { return this.http.get<any[]>(this.url + '/categories'); }
  getReports() { return this.http.get<any[]>(this.url + '/reports', this.options()); }
  addReport(data: any) { return this.http.post<any>(this.url + '/reports', data, this.options()); }
  updateReport(id: number, data: any) { return this.http.put<any>(this.url + '/reports/' + id, data, this.options()); }
  deleteReport(id: number) { return this.http.delete(this.url + '/reports/' + id, this.options()); }
  getComments(reportId: number) { return this.http.get<any[]>(this.url + '/comments/report/' + reportId, this.options()); }
  addComment(data: any) { return this.http.post<any>(this.url + '/comments', data, this.options()); }
  updateComment(id: number, data: any) { return this.http.put<any>(this.url + '/comments/' + id, data, this.options()); }
  deleteComment(id: number) { return this.http.delete(this.url + '/comments/' + id, this.options()); }
}
