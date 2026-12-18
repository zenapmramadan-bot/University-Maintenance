import { Component, OnInit } from '@angular/core';
import { AuthService, User } from './services/auth.service';
import { DataService } from './services/data.service';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements OnInit {

  user: User | null = null;
  mode = 'login';
  activePage = 'dashboard';
  loading = false;
  message = '';
  error = '';

  authForm: any = {
    name: '',
    email: '',
    password: '',
    role: 'STUDENT'
  };

  reports: any[] = [];
  categories: any[] = [];

  newReport: any = {
    title: '',
    description: '',
    location: '',
    category: null
  };

  selectedReport: any = null;
  comments: any[] = [];
  commentText = '';

  constructor(
    private auth: AuthService,
    private data: DataService
  ) {}

  ngOnInit(): void {
    this.user = this.auth.getUser();

    if (this.user) {
      this.loadData();
    }
  }

  switchMode(mode: string): void {
    this.mode = mode;
    this.error = '';
    this.message = '';
  }

  submitAuth(): void {
    this.loading = true;
    this.error = '';

    const request = this.mode === 'register'
      ? this.auth.register(this.authForm)
      : this.auth.login(this.authForm);

    request.subscribe({
      next: user => {
        this.user = user;
        this.loading = false;
        this.loadData();
      },
      error: err => {
        this.loading = false;
        this.error = typeof err.error === 'string'
          ? err.error
          : 'Unable to connect. Check that the backend is running.';
      }
    });
  }

  loadData(): void {
    this.data.getCategories().subscribe({
      next: rows => this.categories = rows,
      error: () => this.error = 'Could not load categories.'
    });

    this.refreshReports();
  }

  refreshReports(): void {
    this.data.getReports().subscribe({
      next: rows => this.reports = rows,
      error: () => this.error = 'Could not load reports. Check backend and database.'
    });
  }

  setPage(page: string): void {
    this.activePage = page;
    this.message = '';
    this.error = '';
  }

  createReport(): void {
    if (!this.newReport.category) {
      this.error = 'Choose a category.';
      return;
    }

    const body = {
      title: this.newReport.title,
      description: this.newReport.description,
      location: this.newReport.location,
      category: {
        id: Number(this.newReport.category)
      }
    };

    this.data.addReport(body).subscribe({
      next: () => {
        this.newReport = {
          title: '',
          description: '',
          location: '',
          category: null
        };

        this.message = 'Report saved to database.';
        this.activePage = 'reports';
        this.refreshReports();
      },
      error: () => this.error = 'Could not save report.'
    });
  }

  updateStatus(report: any, status: string): void {
    const body = {
      ...report,
      status
    };

    this.data.updateReport(report.id, body).subscribe({
      next: updated => {
        report.status = updated.status;
        this.message = 'Report updated in database.';
      },
      error: () => this.error = 'Could not update report.'
    });
  }

  deleteReport(report: any): void {
    if (!confirm('Delete this report?')) {
      return;
    }

    this.data.deleteReport(report.id).subscribe({
      next: () => {
        this.reports = this.reports.filter(x => x.id !== report.id);
        this.message = 'Report deleted from database.';
      },
      error: () => this.error = 'Could not delete report. It may have comments linked to it.'
    });
  }

  openComments(report: any): void {
    this.selectedReport = report;
    this.comments = [];

    this.data.getComments(report.id).subscribe({
      next: rows => this.comments = rows,
      error: () => this.error = 'Could not load comments.'
    });
  }

  addComment(): void {
    if (!this.selectedReport || !this.commentText.trim()) {
      return;
    }

    this.data.addComment({
      content: this.commentText,
      report: {
        id: this.selectedReport.id
      }
    }).subscribe({
      next: row => {
        this.comments.push(row);
        this.commentText = '';
        this.message = 'Comment saved.';
      },
      error: () => this.error = 'Could not save comment.'
    });
  }

  editComment(comment: any): void {
    const content = prompt('Edit comment', comment.content);

    if (content === null || !content.trim()) {
      return;
    }

    this.data.updateComment(comment.id, { content }).subscribe({
      next: updated => {
        comment.content = updated.content;
        this.message = 'Comment updated.';
      },
      error: () => this.error = 'Could not update comment.'
    });
  }

  deleteComment(comment: any): void {
    if (!confirm('Delete this comment?')) {
      return;
    }

    this.data.deleteComment(comment.id).subscribe({
      next: () => {
        this.comments = this.comments.filter(x => x.id !== comment.id);
        this.message = 'Comment deleted.';
      },
      error: () => this.error = 'Could not delete comment.'
    });
  }

  logout(): void {
    this.auth.logout();
    this.user = null;
    this.reports = [];
    this.mode = 'login';
    this.activePage = 'dashboard';
  }

  get isAdmin(): boolean {
    return !!this.user && this.user.role === 'ADMIN';
  }

  get pendingCount(): number {
    return this.reports.filter(r => r.status === 'PENDING').length;
  }

  get progressCount(): number {
    return this.reports.filter(r => r.status === 'IN_PROGRESS').length;
  }

  get resolvedCount(): number {
    return this.reports.filter(r => r.status === 'RESOLVED').length;
  }
}