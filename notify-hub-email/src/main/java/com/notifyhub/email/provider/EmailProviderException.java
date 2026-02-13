package com.notifyhub.email.provider;

/**
 * Excepción lanzada por los proveedores de email.
 */
public class EmailProviderException extends RuntimeException {
    
    private final String errorCode;
    public static final String DEFAULT_ERROR_CODE = "EMAIL_PROVIDER_ERROR";
    
    public EmailProviderException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = (errorCode != null) ? errorCode : DEFAULT_ERROR_CODE;
    }

    public EmailProviderException(String message) {
        this(DEFAULT_ERROR_CODE, message, null);
    }
    
    public EmailProviderException(String message, Throwable cause) {
        this(DEFAULT_ERROR_CODE, message, cause);
    }
    
    public EmailProviderException(String errorCode, String message) {
        this(errorCode, message, null);
    }
    
    public String getErrorCode() {
        return errorCode;
    }
}
