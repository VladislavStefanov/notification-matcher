package com.notificationmatcher.admin;

import com.notificationmatcher.admin.dto.NotificationRequest;
import com.notificationmatcher.admin.dto.NotificationResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/notifications")
@RequiredArgsConstructor
public class AdminNotificationController {

    private final AdminNotificationService adminNotificationService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public NotificationResponse create(
            @RequestPart("notification") @Valid NotificationRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image) {
        return adminNotificationService.create(request, image);
    }

    @GetMapping
    public List<NotificationResponse> findAll() {
        return adminNotificationService.findAll();
    }

    @GetMapping("/{id}")
    public NotificationResponse findById(@PathVariable UUID id) {
        return adminNotificationService.findById(id);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public NotificationResponse update(
            @PathVariable UUID id,
            @RequestPart("notification") @Valid NotificationRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image,
            @RequestParam(value = "removeImage", defaultValue = "false") boolean removeImage) {
        return adminNotificationService.update(id, request, image, removeImage);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        adminNotificationService.delete(id);
    }
}
