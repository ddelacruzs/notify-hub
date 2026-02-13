package com.notifyhub.email.exception;

import com.notifyhub.exception.NotificationValidationException;

/**
 * Excepción cuando el tamaño total del email (cuerpo + adjuntos) excede
 * el límite configurado del proveedor.
 */
public class EmailSizeExceededException extends NotificationValidationException {

    public static final String ERROR_CODE = "EMAIL_SIZE_EXCEEDED";

    public EmailSizeExceededException(long currentBytes, long maxBytes) {
        super(ERROR_CODE, String.format(
                "Email size (%d bytes) exceeds provider limit (%d bytes).",
                currentBytes, maxBytes));
    }

    public EmailSizeExceededException(String message) {
        super(ERROR_CODE, message);
    }
}
