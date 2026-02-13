package com.notifyhub.slack.provider;

import com.notifyhub.slack.SlackNotification;

/**
 * Interfaz para proveedores de Slack (Slack Web API, Slack Incoming Webhooks, etc.).
 */
public interface SlackProvider {
    
    /**
     * Envía un mensaje a Slack a través del proveedor.
     * @param notification Notificación Slack a enviar
     * @return Timestamp del mensaje enviado (ts en formato Slack)
     */
    String send(SlackNotification notification);
    
    /**
     * Verifica si el proveedor está configurado correctamente.
     * @return true si está configurado, false en caso contrario
     */
    boolean isConfigured();
}
