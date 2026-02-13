package com.notifyhub.email;

import com.notifyhub.api.*;
import com.notifyhub.channel.*;
import com.notifyhub.exception.*;
import com.notifyhub.model.*;
import com.notifyhub.email.policy.EmailContentSanitizer;
import com.notifyhub.email.policy.EmailValidationPolicy;
import com.notifyhub.email.policy.DefaultEmailContentSanitizer;
import com.notifyhub.email.policy.DefaultEmailValidationPolicy;
import com.notifyhub.email.provider.EmailProvider;
import com.notifyhub.email.provider.EmailProviderException;

/**
 * Implementación del canal de Email.
 */
public class EmailChannel extends AbstractNotificationChannel {

    private final EmailProvider emailProvider;
    private final EmailValidationPolicy validationPolicy;
    private final EmailContentSanitizer contentSanitizer;

    /**
     * Canal con políticas por defecto (validación y sanitización estándar).
     */
    public EmailChannel(EmailProvider emailProvider) {
        this(emailProvider, DefaultEmailValidationPolicy.INSTANCE, DefaultEmailContentSanitizer.INSTANCE);
    }

    /**
     * Canal con políticas de validación y sanitización inyectadas.
     */
    public EmailChannel(EmailProvider emailProvider,
                        EmailValidationPolicy validationPolicy,
                        EmailContentSanitizer contentSanitizer) {
        super(ChannelType.EMAIL);
        this.emailProvider = emailProvider;
        this.validationPolicy = validationPolicy != null ? validationPolicy : DefaultEmailValidationPolicy.INSTANCE;
        this.contentSanitizer = contentSanitizer != null ? contentSanitizer : DefaultEmailContentSanitizer.INSTANCE;
    }

    @Override
    protected void validateNotification(Notification notification) {
        if (!(notification instanceof EmailNotification)) {
            throw new NotificationValidationException(
                    "Notification must be an instance of EmailNotification");
        }
        EmailNotification emailNotification = (EmailNotification) notification;
        validationPolicy.validate(
                emailNotification,
                emailProvider.getMaxRecipients(),
                emailProvider.getMaxEmailSizeBytes()
        );
    }

    @Override
    protected NotificationResult doSend(Notification notification) {
        if (!emailProvider.isConfigured()) {
            throw new NotificationSendException("Email provider is not configured");
        }

        EmailNotification emailNotification = (EmailNotification) notification;
        String sanitizedContent = contentSanitizer.sanitize(emailNotification);
        EmailNotification toSend = EmailNotification.builder()
                .to(emailNotification.getTo())
                .cc(emailNotification.getCc())
                .bcc(emailNotification.getBcc())
                .subject(emailNotification.getSubject())
                .content(sanitizedContent)
                .contentType(emailNotification.getContentType())
                .attachments(emailNotification.getAttachments())
                .id(emailNotification.getId())
                .metadata(emailNotification.getMetadata())
                .build();

        try {
            String messageId = emailProvider.send(toSend);
            return NotificationResult.success(
                    emailNotification.getId(),
                    "Email sent successfully. Message ID: " + messageId
            );
        } catch (EmailProviderException e) {
            throw new NotificationSendException(
                    "Failed to send email: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean isConfigured() {
        return emailProvider != null && emailProvider.isConfigured();
    }
}
