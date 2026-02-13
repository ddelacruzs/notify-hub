package com.notifyhub.slack.policy;

import com.notifyhub.slack.SlackNotification;
import com.notifyhub.exception.NotificationValidationException;
import com.notifyhub.validation.NotificationValidator;

/**
 * Política de validación por defecto para Slack:
 * - Valida formato de canal/usuario
 * - Valida contenido no vacío
 */
public final class DefaultSlackValidationPolicy implements SlackValidationPolicy {

    public static final DefaultSlackValidationPolicy INSTANCE = new DefaultSlackValidationPolicy();

    private DefaultSlackValidationPolicy() {
    }

    @Override
    public void validate(SlackNotification notification) {
        // Validar que el recipient no esté vacío
        if (notification.getRecipient() == null || notification.getRecipient().isBlank()) {
            throw new NotificationValidationException("Slack recipient (channel/user) cannot be null or empty");
        }

        // Validar formato básico del canal/usuario
        String recipient = notification.getRecipient();
        if (!recipient.startsWith("#") && !recipient.startsWith("@") &&
            !recipient.startsWith("C") && !recipient.startsWith("U")) {
            throw new NotificationValidationException(
                    "Invalid Slack channel/user format. Must start with #, @, C (channel ID), or U (user ID)");
        }

        // Validar contenido usando validador centralizado
        NotificationValidator.validateContent(notification.getContent());
    }
}
