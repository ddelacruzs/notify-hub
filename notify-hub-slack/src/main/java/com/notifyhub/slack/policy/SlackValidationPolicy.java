package com.notifyhub.slack.policy;

import com.notifyhub.slack.SlackNotification;

/**
 * Política de validación para notificaciones Slack.
 */
@FunctionalInterface
public interface SlackValidationPolicy {

    /**
     * Valida la notificación Slack.
     *
     * @param notification notificación a validar
     */
    void validate(SlackNotification notification);
}
