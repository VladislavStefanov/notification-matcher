package com.notificationmatcher.admin.validation;

import com.notificationmatcher.admin.dto.NotificationRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class EndTimeAfterStartTimeValidator
        implements ConstraintValidator<EndTimeAfterStartTime, NotificationRequest> {

    @Override
    public boolean isValid(NotificationRequest request, ConstraintValidatorContext context) {
        if (request.getStartTime() == null || request.getEndTime() == null) {
            return true;
        }
        return request.getEndTime().isAfter(request.getStartTime());
    }
}
