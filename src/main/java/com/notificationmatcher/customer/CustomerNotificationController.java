package com.notificationmatcher.customer;

import com.notificationmatcher.customer.dto.CustomerNotificationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerNotificationController {

    private final CustomerNotificationService customerNotificationService;

    @GetMapping("/{customerId}/notifications")
    public List<CustomerNotificationResponse> getNotifications(@PathVariable String customerId) {
        return customerNotificationService.getNotificationsForCustomer(customerId);
    }

    @GetMapping("/{customerId}/notifications/count")
    public Map<String, Long> getUnshownCount(@PathVariable String customerId) {
        return Map.of("count", customerNotificationService.getUnshownCountForCustomer(customerId));
    }

    @GetMapping("/{customerId}/notifications/{notificationId}")
    public CustomerNotificationResponse getNotification(
            @PathVariable String customerId,
            @PathVariable UUID notificationId) {
        return customerNotificationService.getNotificationForCustomer(customerId, notificationId);
    }
}
