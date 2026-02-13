package com.notifyhub.sms.provider;

/**
 * Excepción lanzada por los proveedores de SMS.
 */
public class SmsProviderException extends RuntimeException {
    
    private final String errorCode;
    public static final String DEFAULT_ERROR_CODE = "SMS_PROVIDER_ERROR";

    public SmsProviderException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = (errorCode != null) ? errorCode : DEFAULT_ERROR_CODE;
    }
    
    public SmsProviderException(String message) {
        this(DEFAULT_ERROR_CODE, message, null);
    }
    
    public SmsProviderException(String message, Throwable cause) {
        this(DEFAULT_ERROR_CODE, message, cause);
    }
    
    public SmsProviderException(String errorCode, String message) {
        this(errorCode, message, null);
    }
    
    public String getErrorCode() {
        return errorCode;
    }
}
