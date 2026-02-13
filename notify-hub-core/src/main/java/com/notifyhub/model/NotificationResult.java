package com.notifyhub.model;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

/**
 * Resultado de una operación de notificación.
 */
@Value
@Builder
public class NotificationResult {
    
    /**
     * Indica si la operación fue exitosa.
     */
    boolean success;
    
    /**
     * ID de la notificación.
     */
    String notificationId;
    
    /**
     * Mensaje descriptivo del resultado.
     */
    String message;
    
    /**
     * Timestamp de cuando se completó la operación.
     */
    @Builder.Default
    LocalDateTime timestamp = LocalDateTime.now();
    
    /**
     * Código de error si la operación falló.
     * Puede ser null cuando la operación es exitosa.
     */
    String errorCode;
    
    /**
     * Mensaje de error detallado si la operación falló.
     * Puede ser null cuando la operación es exitosa.
     */
    String errorMessage;
    
    /**
     * Crea un resultado exitoso.
     */
    public static NotificationResult success(String notificationId, String message) {
        return NotificationResult.builder()
                .success(true)
                .notificationId(notificationId)
                .message(message)
                .build();
    }
    
    /**
     * Crea un resultado fallido.
     */
    public static NotificationResult failure(String notificationId, String errorCode, String errorMessage) {
        return NotificationResult.builder()
                .success(false)
                .notificationId(notificationId)
                .message("Notification failed")
                .errorCode(errorCode)
                .errorMessage(errorMessage)
                .build();
    }
}
