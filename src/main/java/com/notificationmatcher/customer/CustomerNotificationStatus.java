package com.notificationmatcher.customer;

import com.notificationmatcher.notification.Notification;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(
        name = "customer_notification_statuses",
        uniqueConstraints = @UniqueConstraint(columnNames = {"customer_id", "notification_id"})
)
@Getter
@Setter
@NoArgsConstructor
public class CustomerNotificationStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "customer_id", nullable = false)
    private String customerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "notification_id", nullable = false)
    private Notification notification;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserNotificationStatus status;

    public CustomerNotificationStatus(String customerId, Notification notification, UserNotificationStatus status) {
        this.customerId = customerId;
        this.notification = notification;
        this.status = status;
    }
}
