package com.notificationmatcher.customer;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomerNotificationStatusRepository extends JpaRepository<CustomerNotificationStatus, UUID> {

    List<CustomerNotificationStatus> findByCustomerIdAndNotificationIdIn(String customerId, List<UUID> notificationIds);

    Optional<CustomerNotificationStatus> findByCustomerIdAndNotificationId(String customerId, UUID notificationId);
}
