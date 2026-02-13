package com.notifyhub.push.provider;

import com.notifyhub.push.PushNotification;

/**
 * Interfaz para proveedores de Push (Firebase Cloud Messaging, Apple Push Notification Service, etc.).
 */
public interface PushProvider {
    
    /**
     * Envía una notificación push a través del proveedor.
     * @param notification Notificación push a enviar
     * @return ID del mensaje enviado
     */
    String send(PushNotification notification);
    
    /**
     * Verifica si el proveedor está configurado correctamente.
     * @return true si está configurado, false en caso contrario
     */
    boolean isConfigured();
}
