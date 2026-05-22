package com.notificationmatcher.admin.dto;

import com.notificationmatcher.admin.validation.EndTimeAfterStartTime;
import com.notificationmatcher.notification.NotificationLinkDto;
import com.notificationmatcher.notification.NotificationStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@EndTimeAfterStartTime
public class NotificationRequest {

    @NotBlank(message = "Title must not be blank")
    private String title;

    @NotBlank(message = "Body must not be blank")
    private String body;

    @NotNull(message = "Status must not be null")
    private NotificationStatus status;

    /**
     * Optional JSON string representing the targeting rule tree.
     * When null, the notification matches all customers.
     *
     * Example:
     * {
     *   "operator": "AND",
     *   "conditions": [
     *     { "field": "country", "op": "EQUALS", "value": "US" }
     *   ],
     *   "groups": []
     * }
     */
    private String targetingRules;

    /** Optional. When null, the notification is active immediately. */
    private LocalDateTime startTime;

    /** Optional. When null, the notification never expires. */
    private LocalDateTime endTime;

    @Valid
    private List<NotificationLinkDto> links = new ArrayList<>();
}
