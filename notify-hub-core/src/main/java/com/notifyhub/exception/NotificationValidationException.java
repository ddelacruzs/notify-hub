package com.notifyhub.exception;

/**
 * Excepción lanzada cuando falla la validación de una notificación.
 */
public class NotificationValidationException extends NotificationException {

    public static final String DEFAULT_ERROR_CODE = "VALIDATION_ERROR";

    public NotificationValidationException(String message) {
        super(DEFAULT_ERROR_CODE, message);
    }

    public NotificationValidationException(String errorCode, String message) {
        super(errorCode != null ? errorCode : DEFAULT_ERROR_CODE, message);
    }

    public NotificationValidationException(String message, Throwable cause) {
        super(DEFAULT_ERROR_CODE, message, cause);
    }
}
