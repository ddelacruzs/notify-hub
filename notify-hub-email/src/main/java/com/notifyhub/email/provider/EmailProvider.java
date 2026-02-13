package com.notifyhub.email.provider;

import com.notifyhub.email.EmailNotification;

/**
 * Interfaz para proveedores de email (SendGrid, Mailgun, etc.).
 */
public interface EmailProvider {

    /**
     * Envía un email a través del proveedor.
     * @param notification Notificación de email a enviar
     * @return ID del mensaje enviado (si el proveedor lo proporciona)
     */
    String send(EmailNotification notification);

    /**
     * Verifica si el proveedor está configurado correctamente.
     * @return true si está configurado, false en caso contrario
     */
    boolean isConfigured();

    /**
     * Límite máximo de destinatarios (TO + CC + BCC) para este proveedor.
     * @return Número máximo de destinatarios en total
     */
    int getMaxRecipients();

    /**
     * Tamaño máximo del email en bytes (cuerpo + adjuntos) para este proveedor.
     * @return Tamaño máximo en bytes
     */
    long getMaxEmailSizeBytes();
}
