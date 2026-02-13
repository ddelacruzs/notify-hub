package com.notifyhub.sms.policy;

import com.notifyhub.sms.SmsNotification;

/**
 * Política de validación para notificaciones SMS.
 */
@FunctionalInterface
public interface SmsValidationPolicy {

    /**
     * Valida la notificación SMS.
     *
     * @param notification notificación a validar
     */
    void validate(SmsNotification notification);
}
