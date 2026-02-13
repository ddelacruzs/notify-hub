package com.notifyhub.email.policy;

import com.notifyhub.email.EmailContentType;
import com.notifyhub.email.EmailNotification;
import com.notifyhub.validation.ContentSanitizer;

/**
 * Sanitizador por defecto: HTML vía OWASP, texto plano con normalización.
 */
public final class DefaultEmailContentSanitizer implements EmailContentSanitizer {

    public static final DefaultEmailContentSanitizer INSTANCE = new DefaultEmailContentSanitizer();

    public DefaultEmailContentSanitizer() {
    }

    @Override
    public String sanitize(EmailNotification notification) {
        if (notification.getContent() == null) {
            return "";
        }
        return notification.getContentType() == EmailContentType.HTML
                ? ContentSanitizer.sanitizeHtml(notification.getContent())
                : ContentSanitizer.sanitizePlainText(notification.getContent());
    }
}
