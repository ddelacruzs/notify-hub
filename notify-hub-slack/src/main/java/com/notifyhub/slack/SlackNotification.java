package com.notifyhub.slack;

import com.notifyhub.api.Notification;
import lombok.Builder;
import lombok.Value;

import java.util.Map;
import java.util.UUID;

/**
 * Implementación de Notification para el canal de Slack.
 * Slack permite enviar mensajes a canales (#channel) o usuarios (@user).
 */
@Value
@Builder
public class SlackNotification implements Notification {
    
    /**
     * ID del canal o usuario de Slack (ej: "#general" o "U1234567890" o "@username").
     */
    String recipient;
    
    /**
     * Contenido del mensaje de texto.
     */
    String content;
    
    /**
     * ID único de la notificación.
     */
    @Builder.Default
    String id = UUID.randomUUID().toString();
    
    /**
     * Metadatos adicionales para Slack (thread_ts, blocks, attachments, etc.).
     */
    @Builder.Default
    Map<String, Object> metadata = Map.of();
}
