import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Notification, NotificationRequest } from './notification.model';

@Injectable({ providedIn: 'root' })
export class NotificationApiService {
  private readonly base = '/api/admin/notifications';

  constructor(private http: HttpClient) {}

  findAll(): Observable<Notification[]> {
    return this.http.get<Notification[]>(this.base);
  }

  findById(id: string): Observable<Notification> {
    return this.http.get<Notification>(`${this.base}/${id}`);
  }

  create(request: NotificationRequest, image?: File): Observable<Notification> {
    const form = this.buildFormData(request, image);
    return this.http.post<Notification>(this.base, form);
  }

  update(
    id: string,
    request: NotificationRequest,
    image?: File,
    removeImage = false
  ): Observable<Notification> {
    const form = this.buildFormData(request, image);
    const params = new HttpParams().set('removeImage', String(removeImage));
    return this.http.put<Notification>(`${this.base}/${id}`, form, { params });
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }

  private buildFormData(request: NotificationRequest, image?: File): FormData {
    const form = new FormData();
    form.append(
      'notification',
      new Blob([JSON.stringify(request)], { type: 'application/json' })
    );
    if (image) {
      form.append('image', image);
    }
    return form;
  }
}
