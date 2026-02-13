package com.notifyhub.exception;

/**
 * Excepción base para errores relacionados con notificaciones.
 */
public class NotificationException extends RuntimeException {

    private final String errorCode;
    public static final String DEFAULT_ERROR_CODE = "NOTIFICATION_ERROR";

    public NotificationException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = (errorCode != null) ? errorCode : DEFAULT_ERROR_CODE;
    }

    public NotificationException(String message) {
        this(DEFAULT_ERROR_CODE, message, null);
    }

    public NotificationException(String message, Throwable cause) {
        this(DEFAULT_ERROR_CODE, message, cause);
    }

    public NotificationException(String errorCode, String message) {
        this(errorCode, message, null);
    }

    public String getErrorCode() {
        return errorCode;
    }
}
