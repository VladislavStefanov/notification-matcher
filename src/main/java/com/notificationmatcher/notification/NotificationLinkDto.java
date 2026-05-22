package com.notificationmatcher.notification;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class NotificationLinkDto {

    @NotBlank(message = "Link label must not be blank")
    private String label;

    @NotBlank(message = "Link URL must not be blank")
    @Size(max = 2048, message = "Link URL must not exceed 2048 characters")
    private String url;

    public static NotificationLinkDto from(NotificationLink link) {
        NotificationLinkDto dto = new NotificationLinkDto();
        dto.setLabel(link.getLabel());
        dto.setUrl(link.getUrl());
        return dto;
    }
}
