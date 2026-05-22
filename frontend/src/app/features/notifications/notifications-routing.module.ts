import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { NotificationsListComponent } from './list/notifications-list.component';
import { NotificationFormComponent } from './form/notification-form.component';

const routes: Routes = [
  { path: '', component: NotificationsListComponent },
  { path: 'new', component: NotificationFormComponent },
  { path: ':id/edit', component: NotificationFormComponent },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class NotificationsRoutingModule {}
