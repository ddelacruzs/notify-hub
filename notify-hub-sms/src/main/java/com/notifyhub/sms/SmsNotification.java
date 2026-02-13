package com.notifyhub.sms;

import com.notifyhub.api.Notification;
import lombok.Builder;
import lombok.Value;

import java.util.Map;
import java.util.UUID;

/**
 * Implementación de Notification para el canal de SMS.
 */
@Value
@Builder
public class SmsNotification implements Notification {
    
    String recipient;
    String content;
    @Builder.Default
    String id = UUID.randomUUID().toString();
    @Builder.Default
    Map<String, Object> metadata = Map.of();
    
}
