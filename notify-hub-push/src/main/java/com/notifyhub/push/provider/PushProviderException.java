package com.notifyhub.push.provider;

/**
 * Excepción lanzada por los proveedores de Push.
 */
public class PushProviderException extends RuntimeException {
    
    private final String errorCode;
    public static final String DEFAULT_ERROR_CODE = "PUSH_PROVIDER_ERROR";

    public PushProviderException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = (errorCode != null) ? errorCode : DEFAULT_ERROR_CODE;
    }
    
    public PushProviderException(String message) {
        this(DEFAULT_ERROR_CODE, message, null);
    }
    
    public PushProviderException(String message, Throwable cause) {
        this(DEFAULT_ERROR_CODE, message, cause);
    }
    
    public PushProviderException(String errorCode, String message) {
        this(errorCode, message, null);
    }
    
    public String getErrorCode() {
        return errorCode;
    }
}
