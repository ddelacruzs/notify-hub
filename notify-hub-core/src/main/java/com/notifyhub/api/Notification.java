package com.notifyhub.api;

import java.util.Map;

/**
 * Interfaz común para todas las notificaciones.
 */
public interface Notification {
    
    /**
     * Obtiene el destinatario de la notificación.
     * @return Dirección del destinatario (email, teléfono, token push, etc.)
     */
    String getRecipient();
    
    /**
     * Obtiene el contenido del mensaje.
     * @return Contenido de la notificación
     */
    String getContent();
    
    /**
     * Obtiene metadatos adicionales específicos del canal.
     * @return Mapa con metadatos adicionales
     */
    default Map<String, Object> getMetadata() {
        return Map.of();
    }
    
    /**
     * Obtiene el identificador único de la notificación.
     * @return ID de la notificación
     */
    String getId();
}
