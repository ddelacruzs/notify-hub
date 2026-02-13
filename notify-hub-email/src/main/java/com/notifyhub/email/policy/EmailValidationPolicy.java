package com.notifyhub.email.policy;

import com.notifyhub.email.EmailNotification;

/**
 * Política de validación para notificaciones de email.
 */
@FunctionalInterface
public interface EmailValidationPolicy {

    /**
     * Valida la notificación según los límites del proveedor.
     *
     * @param notification  notificación a validar
     * @param maxRecipients límite máximo de destinatarios (TO + CC + BCC)
     * @param maxSizeBytes  límite máximo de tamaño del email en bytes
     */
    void validate(EmailNotification notification, int maxRecipients, long maxSizeBytes);
}
