package com.notificationmatcher.admin;

import com.notificationmatcher.admin.dto.NotificationRequest;
import com.notificationmatcher.admin.dto.NotificationResponse;
import com.notificationmatcher.config.ImageStorageService;
import com.notificationmatcher.notification.Notification;
import com.notificationmatcher.notification.NotificationLink;
import com.notificationmatcher.notification.NotificationRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminNotificationService {

    private final NotificationRepository notificationRepository;
    private final ImageStorageService imageStorageService;

    @Value("${app.base-url}")
    private String baseUrl;

    @Transactional
    public NotificationResponse create(NotificationRequest request, MultipartFile image) {
        Notification notification = new Notification();
        applyRequest(notification, request);
        saveImage(notification, image);
        return toResponse(notificationRepository.saveAndFlush(notification));
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> findAll() {
        return notificationRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public NotificationResponse findById(UUID id) {
        return notificationRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Notification not found: " + id));
    }

    @Transactional
    public NotificationResponse update(UUID id, NotificationRequest request, MultipartFile image, boolean removeImage) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Notification not found: " + id));
        applyRequest(notification, request);
        if (removeImage) {
            imageStorageService.delete(notification.getImageFilename());
            notification.setImageFilename(null);
            notification.setImageOriginalName(null);
        } else if (image != null && !image.isEmpty()) {
            imageStorageService.delete(notification.getImageFilename());
            saveImage(notification, image);
        }
        return toResponse(notificationRepository.saveAndFlush(notification));
    }

    @Transactional
    public void delete(UUID id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Notification not found: " + id));
        imageStorageService.delete(notification.getImageFilename());
        notificationRepository.delete(notification);
    }

    private void applyRequest(Notification notification, NotificationRequest request) {
        notification.setTitle(request.getTitle());
        notification.setBody(request.getBody());
        notification.setStatus(request.getStatus());
        notification.setTargetingRules(request.getTargetingRules());
        notification.setStartTime(request.getStartTime());
        notification.setEndTime(request.getEndTime());

        notification.getLinks().clear();
        if (request.getLinks() != null) {
            request.getLinks().forEach(dto ->
                    notification.getLinks().add(new NotificationLink(notification, dto.getLabel(), dto.getUrl()))
            );
        }
    }

    private void saveImage(Notification notification, MultipartFile image) {
        if (image != null && !image.isEmpty()) {
            String filename = imageStorageService.save(image);
            notification.setImageFilename(filename);
            notification.setImageOriginalName(image.getOriginalFilename());
        }
    }

    private NotificationResponse toResponse(Notification notification) {
        String imageUrl = notification.getImageFilename() != null
                ? baseUrl + "/images/" + notification.getImageFilename()
                : null;
        return NotificationResponse.from(notification, imageUrl);
    }
}
