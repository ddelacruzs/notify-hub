package com.notifyhub.push;

import com.notifyhub.api.Notification;
import lombok.Builder;
import lombok.Value;

import java.util.Map;
import java.util.UUID;

/**
 * Implementación de Notification para el canal de Push.
 */
@Value
@Builder
public class PushNotification implements Notification {
    
    String recipient; // Device token
    String content; // Mensaje de la notificación
    String title; // Título de la notificación
    @Builder.Default
    String id = UUID.randomUUID().toString();
    @Builder.Default
    Map<String, Object> metadata = Map.of();
    
}
