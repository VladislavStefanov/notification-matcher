package com.notificationmatcher.customer;

import com.notificationmatcher.customer.client.CustomerServiceClient;
import com.notificationmatcher.customer.dto.CustomerNotificationResponse;
import com.notificationmatcher.matching.MatchingEngine;
import com.notificationmatcher.notification.Notification;
import com.notificationmatcher.notification.NotificationRepository;
import com.notificationmatcher.notification.NotificationStatus;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerNotificationService {

    private final CustomerServiceClient customerServiceClient;
    private final NotificationRepository notificationRepository;
    private final CustomerNotificationStatusRepository statusRepository;
    private final MatchingEngine matchingEngine;

    @Value("${app.base-url}")
    private String baseUrl;

    @Transactional
    public List<CustomerNotificationResponse> getNotificationsForCustomer(String customerId) {
        List<Notification> matched = getMatchingActiveNotifications(customerId);

        List<UUID> notificationIds = matched.stream().map(Notification::getId).toList();
        Map<UUID, CustomerNotificationStatus> existingStatuses = statusRepository
                .findByCustomerIdAndNotificationIdIn(customerId, notificationIds)
                .stream()
                .collect(Collectors.toMap(s -> s.getNotification().getId(), Function.identity()));

        return matched.stream().map(notification -> {
            CustomerNotificationStatus record = existingStatuses.get(notification.getId());
            UserNotificationStatus resolved;
            if (record == null) {
                record = new CustomerNotificationStatus(customerId, notification, UserNotificationStatus.UNREAD);
                statusRepository.save(record);
                resolved = UserNotificationStatus.UNREAD;
            } else if (record.getStatus() == UserNotificationStatus.UNSHOWN) {
                record.setStatus(UserNotificationStatus.UNREAD);
                resolved = UserNotificationStatus.UNREAD;
            } else {
                resolved = record.getStatus();
            }
            return CustomerNotificationResponse.from(notification, buildImageUrl(notification), resolved);
        }).toList();
    }

    @Transactional
    public CustomerNotificationResponse getNotificationForCustomer(String customerId, UUID notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new EntityNotFoundException("Notification not found: " + notificationId));

        Map<String, Object> customerAttributes = customerServiceClient.getCustomerAttributes(customerId);
        LocalDateTime now = LocalDateTime.now();

        boolean eligible = notification.getStatus() == NotificationStatus.ACTIVE
                && (notification.getStartTime() == null || !now.isBefore(notification.getStartTime()))
                && (notification.getEndTime() == null || !now.isAfter(notification.getEndTime()))
                && !matchingEngine.filterMatching(List.of(notification), customerAttributes).isEmpty();

        if (!eligible) {
            throw new EntityNotFoundException("Notification not found: " + notificationId);
        }

        CustomerNotificationStatus record = statusRepository
                .findByCustomerIdAndNotificationId(customerId, notificationId)
                .orElseGet(() -> new CustomerNotificationStatus(customerId, notification, UserNotificationStatus.UNSHOWN));

        record.setStatus(UserNotificationStatus.READ);
        statusRepository.save(record);

        return CustomerNotificationResponse.from(notification, buildImageUrl(notification), UserNotificationStatus.READ);
    }

    public long getUnshownCountForCustomer(String customerId) {
        List<Notification> matched = getMatchingActiveNotifications(customerId);
        if (matched.isEmpty()) {
            return 0;
        }

        List<UUID> notificationIds = matched.stream().map(Notification::getId).toList();
        Map<UUID, UserNotificationStatus> existingStatuses = statusRepository
                .findByCustomerIdAndNotificationIdIn(customerId, notificationIds)
                .stream()
                .collect(Collectors.toMap(s -> s.getNotification().getId(), CustomerNotificationStatus::getStatus));

        return matched.stream()
                .filter(n -> {
                    UserNotificationStatus s = existingStatuses.get(n.getId());
                    return s == null || s == UserNotificationStatus.UNSHOWN;
                })
                .count();
    }

    private List<Notification> getMatchingActiveNotifications(String customerId) {
        Map<String, Object> customerAttributes = customerServiceClient.getCustomerAttributes(customerId);
        LocalDateTime now = LocalDateTime.now();

        List<Notification> activeNotifications = notificationRepository.findByStatus(NotificationStatus.ACTIVE)
                .stream()
                .filter(n -> n.getStartTime() == null || !now.isBefore(n.getStartTime()))
                .filter(n -> n.getEndTime() == null || !now.isAfter(n.getEndTime()))
                .toList();

        return matchingEngine.filterMatching(activeNotifications, customerAttributes);
    }

    private String buildImageUrl(Notification notification) {
        return notification.getImageFilename() != null
                ? baseUrl + "/images/" + notification.getImageFilename()
                : null;
    }
}
