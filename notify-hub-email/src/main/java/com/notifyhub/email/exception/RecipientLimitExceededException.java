package com.notifyhub.email.exception;

import com.notifyhub.exception.NotificationValidationException;

/**
 * Excepción cuando el total de destinatarios (TO + CC + CCO) excede
 * el límite configurado del proveedor.
 */
public class RecipientLimitExceededException extends NotificationValidationException {

    public static final String ERROR_CODE = "RECIPIENT_LIMIT_EXCEEDED";

    public RecipientLimitExceededException(int current, int max) {
        super(ERROR_CODE, String.format(
                "Total recipients (%d) exceed provider limit (%d). Consider TO, CC and BCC.",
                current, max));
    }

    public RecipientLimitExceededException(String message) {
        super(ERROR_CODE, message);
    }
}
