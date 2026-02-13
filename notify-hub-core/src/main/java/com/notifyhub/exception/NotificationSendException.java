package com.notifyhub.exception;

/**
 * Excepción lanzada cuando falla el envío de una notificación.
 */
public class NotificationSendException extends NotificationException {
    
    public static final String DEFAULT_ERROR_CODE = "SEND_ERROR";

    public NotificationSendException(String message) {
        super(DEFAULT_ERROR_CODE, message);
    }
    
    public NotificationSendException(String message, Throwable cause) {
        super(DEFAULT_ERROR_CODE, message, cause);
    }
}
