package com.notificationmatcher.admin.dto;

import com.notificationmatcher.notification.Notification;
import com.notificationmatcher.notification.NotificationLinkDto;
import com.notificationmatcher.notification.NotificationStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class NotificationResponse {

    private UUID id;
    private String title;
    private String body;
    private NotificationStatus status;
    private String targetingRules;
    private List<NotificationLinkDto> links;
    private String imageUrl;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static NotificationResponse from(Notification notification, String imageUrl) {
        NotificationResponse response = new NotificationResponse();
        response.setId(notification.getId());
        response.setTitle(notification.getTitle());
        response.setBody(notification.getBody());
        response.setStatus(notification.getStatus());
        response.setTargetingRules(notification.getTargetingRules());
        response.setLinks(notification.getLinks().stream().map(NotificationLinkDto::from).toList());
        response.setImageUrl(imageUrl);
        response.setStartTime(notification.getStartTime());
        response.setEndTime(notification.getEndTime());
        response.setCreatedAt(notification.getCreatedAt());
        response.setUpdatedAt(notification.getUpdatedAt());
        return response;
    }
}
