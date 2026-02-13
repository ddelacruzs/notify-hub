package com.notifyhub.push.policy;

import com.notifyhub.push.PushNotification;
import com.notifyhub.exception.NotificationValidationException;
import com.notifyhub.validation.NotificationValidator;

/**
 * Política de validación por defecto para Push:
 * - Valida formato de push token
 * - Valida contenido no vacío
 * - Valida título obligatorio
 */
public final class DefaultPushValidationPolicy implements PushValidationPolicy {

    public static final DefaultPushValidationPolicy INSTANCE = new DefaultPushValidationPolicy();

    private DefaultPushValidationPolicy() {
    }

    @Override
    public void validate(PushNotification notification) {
        // Validar push token usando validador centralizado
        NotificationValidator.validatePushToken(notification.getRecipient());

        // Validar contenido usando validador centralizado
        NotificationValidator.validateContent(notification.getContent());

        // Validación específica de Push: título obligatorio
        if (notification.getTitle() == null || notification.getTitle().isBlank()) {
            throw new NotificationValidationException("Push notification title cannot be null or empty");
        }
    }
}
