import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import { NotificationApiService } from '../../../core/notification-api.service';
import { Notification } from '../../../core/notification.model';
import { ConfirmDialogComponent } from '../confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'app-notifications-list',
  templateUrl: './notifications-list.component.html',
  styleUrls: ['./notifications-list.component.scss'],
})
export class NotificationsListComponent implements OnInit {
  notifications: Notification[] = [];
  loading = false;
  displayedColumns = ['title', 'status', 'startTime', 'endTime', 'createdAt', 'actions'];

  constructor(
    private api: NotificationApiService,
    private router: Router,
    private snackBar: MatSnackBar,
    private dialog: MatDialog
  ) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.api.findAll().subscribe({
      next: (data) => {
        this.notifications = data;
        this.loading = false;
      },
      error: () => {
        this.snackBar.open('Failed to load notifications', 'Close', { duration: 4000 });
        this.loading = false;
      },
    });
  }

  create(): void {
    this.router.navigate(['/notifications/new']);
  }

  edit(id: string): void {
    this.router.navigate(['/notifications', id, 'edit']);
  }

  confirmDelete(notification: Notification): void {
    const ref = this.dialog.open(ConfirmDialogComponent, {
      width: '380px',
      data: { title: notification.title },
    });
    ref.afterClosed().subscribe((confirmed) => {
      if (confirmed) {
        this.api.delete(notification.id).subscribe({
          next: () => {
            this.snackBar.open('Notification deleted', 'Close', { duration: 3000 });
            this.load();
          },
          error: () => {
            this.snackBar.open('Failed to delete notification', 'Close', { duration: 4000 });
          },
        });
      }
    });
  }

  statusClass(status: string): string {
    const map: Record<string, string> = {
      ACTIVE: 'badge-active',
      INACTIVE: 'badge-inactive',
      DRAFT: 'badge-draft',
    };
    return map[status] ?? '';
  }

  formatDate(value: string | null): string {
    if (!value) return '—';
    return new Date(value).toLocaleString();
  }
}
