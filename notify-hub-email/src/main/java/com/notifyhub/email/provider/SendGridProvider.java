package com.notifyhub.email.provider;

import com.notifyhub.email.EmailNotification;

import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * Implementación del proveedor SendGrid.
 * Límites por defecto: 1000 destinatarios (TO+CC+BCC), 30 MB de tamaño total.
 */
@Slf4j
public class SendGridProvider implements EmailProvider {

    /** Límite por defecto SendGrid: 1000 destinatarios por envío. */
    public static final int DEFAULT_MAX_RECIPIENTS = 1000;

    /** Límite por defecto SendGrid: 30 MB. */
    public static final long DEFAULT_MAX_EMAIL_SIZE_BYTES = 30L * 1024 * 1024;

    private final String apiKey;
    private final String fromEmail;
    private final String fromName;
    private final int maxRecipients;
    private final long maxEmailSizeBytes;

    public SendGridProvider(String apiKey, String fromEmail, String fromName) {
        this(apiKey, fromEmail, fromName, DEFAULT_MAX_RECIPIENTS, DEFAULT_MAX_EMAIL_SIZE_BYTES);
    }

    public SendGridProvider(String apiKey, String fromEmail, String fromName,
                            int maxRecipients, long maxEmailSizeBytes) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("SendGrid API key cannot be null or empty");
        }
        if (!apiKey.startsWith("SG.")) {
            throw new EmailProviderException("INVALID_API_KEY", "Invalid SendGrid API key format");
        }
        if (fromEmail == null || fromEmail.isBlank()) {
            throw new IllegalArgumentException("From email cannot be null or empty");
        }
        if (maxRecipients < 1) {
            throw new IllegalArgumentException("maxRecipients must be at least 1");
        }
        if (maxEmailSizeBytes < 1) {
            throw new IllegalArgumentException("maxEmailSizeBytes must be positive");
        }

        this.apiKey = apiKey;
        this.fromEmail = fromEmail;
        this.fromName = fromName != null ? fromName : "Notifications";
        this.maxRecipients = maxRecipients;
        this.maxEmailSizeBytes = maxEmailSizeBytes;
    }

    @Override
    public String send(EmailNotification notification) {
        List<String> toList = notification.getTo();
        log.info("Sending email via SendGrid to: {}", toList.size() == 1 ? toList.get(0) : toList);

        try {
            // Simulación de envío. En implementación real:
            // - Personalizations con to, cc, bcc
            // - Content según notification.getContentType() (text/plain o text/html)
            // - Attachments desde notification.getAttachments()
            Thread.sleep(100);

            if (Math.random() < 0.1) {
                throw new EmailProviderException("SENDGRID_ERROR",
                        "Simulated SendGrid API error: Rate limit exceeded");
            }

            String messageId = "sg-" + System.currentTimeMillis();
            log.info("Email sent successfully via SendGrid. Message ID: {}", messageId);
            return messageId;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new EmailProviderException("Send interrupted", e);
        }
    }

    @Override
    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank()
                && fromEmail != null && !fromEmail.isBlank();
    }

    @Override
    public int getMaxRecipients() {
        return maxRecipients;
    }

    @Override
    public long getMaxEmailSizeBytes() {
        return maxEmailSizeBytes;
    }

    public String getFromEmail() {
        return fromEmail;
    }

    public String getFromName() {
        return fromName;
    }
}
