package com.notificationmatcher.notification;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "notification_links")
@Getter
@Setter
@NoArgsConstructor
public class NotificationLink {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "notification_id", nullable = false)
    private Notification notification;

    @Column(nullable = false)
    private String label;

    @Column(nullable = false, length = 2048)
    private String url;

    public NotificationLink(Notification notification, String label, String url) {
        this.notification = notification;
        this.label = label;
        this.url = url;
    }
}
