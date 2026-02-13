package com.notifyhub.email;

import com.notifyhub.api.Notification;
import lombok.Builder;
import lombok.Value;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Implementación de Notification para el canal de Email.
 * Soporta múltiples destinatarios (TO, CC, CCO), contenido en texto plano o HTML,
 * y cero o más adjuntos.
 */
@Value
@Builder
public class EmailNotification implements Notification {

    /** Destinatarios principales (obligatorio, al menos uno). */
    @Builder.Default
    List<String> to = List.of();

    /** Destinatarios en copia (opcional). */
    @Builder.Default
    List<String> cc = List.of();

    /** Destinatarios en copia oculta (opcional). */
    @Builder.Default
    List<String> bcc = List.of();

    String subject;

    /** Cuerpo del mensaje (texto plano o HTML según contentType). */
    String content;

    /** Si el contenido es texto plano o HTML. */
    @Builder.Default
    EmailContentType contentType = EmailContentType.PLAIN_TEXT;

    /** Adjuntos (0 o más). */
    @Builder.Default
    List<EmailAttachment> attachments = List.of();

    @Builder.Default
    String id = UUID.randomUUID().toString();

    @Builder.Default
    Map<String, Object> metadata = Map.of();

    public List<String> getTo() {
        return to != null ? List.copyOf(to) : List.of();
    }

    public List<String> getCc() {
        return cc != null ? List.copyOf(cc) : List.of();
    }

    public List<String> getBcc() {
        return bcc != null ? List.copyOf(bcc) : List.of();
    }

    public List<EmailAttachment> getAttachments() {
        return attachments != null ? List.copyOf(attachments) : List.of();
    }

    /**
     * Compatibilidad con {@link Notification#getRecipient()}: devuelve el primer destinatario TO.
     */
    @Override
    public String getRecipient() {
        List<String> toList = getTo();
        return toList.isEmpty() ? "" : toList.get(0);
    }

    public String getSubject() {
        return subject;
    }

    /**
     * Total de destinatarios (TO + CC + BCC).
     */
    public int getTotalRecipientCount() {
        return getTo().size() + getCc().size() + getBcc().size();
    }

    /**
     * Tamaño estimado del mensaje en bytes (cuerpo + adjuntos).
     */
    public long getEstimatedSizeBytes() {
        long body = (content != null ? content.getBytes(StandardCharsets.UTF_8).length : 0);
        long att = getAttachments().stream().mapToLong(EmailAttachment::getSizeBytes).sum();
        return body + att;
    }
}
