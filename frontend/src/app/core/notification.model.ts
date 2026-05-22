export type NotificationStatus = 'ACTIVE' | 'INACTIVE' | 'DRAFT';

export interface NotificationLink {
  label: string;
  url: string;
}

export interface Notification {
  id: string;
  title: string;
  body: string;
  status: NotificationStatus;
  targetingRules: string | null;
  links: NotificationLink[];
  imageUrl: string | null;
  startTime: string | null;
  endTime: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface NotificationRequest {
  title: string;
  body: string;
  status: NotificationStatus;
  targetingRules: string | null;
  links: NotificationLink[];
  startTime: string | null;
  endTime: string | null;
}
