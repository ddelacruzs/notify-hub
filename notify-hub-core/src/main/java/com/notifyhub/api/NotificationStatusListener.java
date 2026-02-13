package com.notifyhub.api;

import com.notifyhub.model.NotificationResult;
import com.notifyhub.model.NotificationStatus;

/**
 * Interfaz para escuchar cambios de estado de las notificaciones.
 */
public interface NotificationStatusListener {
    
    /**
     * Se invoca cuando cambia el estado de una notificación.
     * @param notificationId ID de la notificación
     * @param oldStatus Estado anterior
     * @param newStatus Nuevo estado
     * @param result Resultado de la operación (puede ser null)
     */
    void onStatusChanged(String notificationId, NotificationStatus oldStatus, 
                        NotificationStatus newStatus, NotificationResult result);
    
    /**
     * Se invoca cuando una notificación se envía exitosamente.
     * @param notificationId ID de la notificación
     * @param result Resultado exitoso
     */
    default void onSuccess(String notificationId, NotificationResult result) {
        onStatusChanged(notificationId, NotificationStatus.PENDING, NotificationStatus.SENT, result);
    }
    
    /**
     * Se invoca cuando una notificación falla.
     * @param notificationId ID de la notificación
     * @param result Resultado fallido
     */
    default void onFailure(String notificationId, NotificationResult result) {
        onStatusChanged(notificationId, NotificationStatus.PENDING, NotificationStatus.FAILED, result);
    }
}
