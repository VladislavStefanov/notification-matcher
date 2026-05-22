package com.notificationmatcher.customer.dto;

import com.notificationmatcher.customer.UserNotificationStatus;
import com.notificationmatcher.notification.Notification;
import com.notificationmatcher.notification.NotificationLinkDto;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class CustomerNotificationResponse {

    private UUID id;
    private String title;
    private String body;
    private List<NotificationLinkDto> links;
    private String imageUrl;
    private UserNotificationStatus status;

    public static CustomerNotificationResponse from(Notification notification, String imageUrl, UserNotificationStatus status) {
        CustomerNotificationResponse response = new CustomerNotificationResponse();
        response.setId(notification.getId());
        response.setTitle(notification.getTitle());
        response.setBody(notification.getBody());
        response.setLinks(notification.getLinks().stream().map(NotificationLinkDto::from).toList());
        response.setImageUrl(imageUrl);
        response.setStatus(status);
        return response;
    }
}
