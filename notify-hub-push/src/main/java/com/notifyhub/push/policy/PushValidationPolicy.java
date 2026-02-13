package com.notifyhub.push.policy;

import com.notifyhub.push.PushNotification;

/**
 * Política de validación para notificaciones Push.
 */
@FunctionalInterface
public interface PushValidationPolicy {

    /**
     * Valida la notificación Push.
     *
     * @param notification notificación a validar
     */
    void validate(PushNotification notification);
}
