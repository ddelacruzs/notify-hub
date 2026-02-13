package com.notifyhub.email.policy;

import com.notifyhub.email.EmailNotification;
import com.notifyhub.exception.NotificationValidationException;
import com.notifyhub.validation.NotificationValidator;
import com.notifyhub.email.exception.RecipientLimitExceededException;
import com.notifyhub.email.exception.EmailSizeExceededException;

/**
 * Política de validación por defecto: formatos de email, subject, contenido,
 * límite de destinatarios y tamaño según el proveedor.
 */
public final class DefaultEmailValidationPolicy implements EmailValidationPolicy {

    public static final DefaultEmailValidationPolicy INSTANCE = new DefaultEmailValidationPolicy();

    public DefaultEmailValidationPolicy() {
    }

    @Override
    public void validate(EmailNotification notification, int maxRecipients, long maxSizeBytes) {
        if (notification.getTo() == null || notification.getTo().isEmpty()) {
            throw new NotificationValidationException("Email must have at least one TO recipient");
        }
        NotificationValidator.validateEmails(notification.getTo(), "TO");
        if (notification.getCc() != null && !notification.getCc().isEmpty()) {
            NotificationValidator.validateEmails(notification.getCc(), "CC");
        }
        if (notification.getBcc() != null && !notification.getBcc().isEmpty()) {
            NotificationValidator.validateEmails(notification.getBcc(), "BCC");
        }

        NotificationValidator.validateContent(notification.getContent());

        if (notification.getSubject() == null || notification.getSubject().isBlank()) {
            throw new NotificationValidationException("Email subject cannot be null or empty");
        }

        int totalRecipients = notification.getTotalRecipientCount();
        if (totalRecipients > maxRecipients) {
            throw new RecipientLimitExceededException(totalRecipients, maxRecipients);
        }

        long sizeBytes = notification.getEstimatedSizeBytes();
        if (sizeBytes > maxSizeBytes) {
            throw new EmailSizeExceededException(sizeBytes, maxSizeBytes);
        }
    }
}
