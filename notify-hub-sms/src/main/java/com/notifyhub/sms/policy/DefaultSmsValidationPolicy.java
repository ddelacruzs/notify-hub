package com.notifyhub.sms.policy;

import com.notifyhub.sms.SmsNotification;
import com.notifyhub.exception.NotificationValidationException;
import com.notifyhub.validation.NotificationValidator;

/**
 * Política de validación por defecto para SMS:
 * - Valida formato de teléfono (E.164)
 * - Valida contenido no vacío
 * - Valida longitud máxima de 160 caracteres
 */
public final class DefaultSmsValidationPolicy implements SmsValidationPolicy {

    public static final DefaultSmsValidationPolicy INSTANCE = new DefaultSmsValidationPolicy();

    private static final int MAX_SMS_LENGTH = 160;

    private DefaultSmsValidationPolicy() {
    }

    @Override
    public void validate(SmsNotification notification) {
        // Validar teléfono usando validador centralizado
        NotificationValidator.validatePhone(notification.getRecipient());

        // Validar contenido usando validador centralizado
        NotificationValidator.validateContent(notification.getContent());

        // Validación específica de SMS: longitud máxima
        if (notification.getContent().length() > MAX_SMS_LENGTH) {
            throw new NotificationValidationException(
                    "SMS content cannot exceed " + MAX_SMS_LENGTH + " characters");
        }
    }
}
