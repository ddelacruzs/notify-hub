package com.notifyhub.api;

import java.util.concurrent.CompletableFuture;

import com.notifyhub.model.BatchNotificationResult;
import com.notifyhub.model.ChannelType;
import com.notifyhub.model.NotificationResult;

/**
 * Interfaz que define el contrato para todos los canales de notificación.
 */
public interface NotificationChannel {
    
    /**
     * Envía una notificación de forma síncrona.
     * @param notification La notificación a enviar
     * @return Resultado de la operación
     */
    NotificationResult send(Notification notification);
    
    /**
     * Envía una notificación de forma asíncrona.
     * @param notification La notificación a enviar
     * @return CompletableFuture con el resultado de la operación
     */
    CompletableFuture<NotificationResult> sendAsync(Notification notification);
    
    /**
     * Envía múltiples notificaciones en lote de forma asíncrona.
     * @param notifications Las notificaciones a enviar
     * @return CompletableFuture con los resultados de todas las operaciones
     */
    CompletableFuture<BatchNotificationResult> sendBatch(Notification... notifications);
    
    /**
     * Obtiene el tipo de canal.
     * @return Tipo del canal
     */
    ChannelType getChannelType();
    
    /**
     * Verifica si el canal está configurado correctamente.
     * @return true si está configurado, false en caso contrario
     */
    boolean isConfigured();
}
