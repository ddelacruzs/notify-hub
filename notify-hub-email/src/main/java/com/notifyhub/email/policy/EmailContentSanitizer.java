package com.notifyhub.email.policy;

import com.notifyhub.email.EmailNotification;

/**
 * Política de sanitización del contenido del email (HTML o texto plano).
 */
@FunctionalInterface
public interface EmailContentSanitizer {

    /**
     * Devuelve el contenido del email ya sanitizado.
     *
     * @param notification notificación con el contenido a sanitizar
     * @return contenido listo para enviar (nunca null; vacío si el original es null)
     */
    String sanitize(EmailNotification notification);
}
