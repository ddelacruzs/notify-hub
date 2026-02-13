package com.notifyhub.slack.provider;

/**
 * Excepción lanzada por los proveedores de Slack.
 */
public class SlackProviderException extends RuntimeException {
    
    private final String errorCode;
    public static final String DEFAULT_ERROR_CODE = "SLACK_PROVIDER_ERROR";

    public SlackProviderException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = (errorCode != null) ? errorCode : DEFAULT_ERROR_CODE;
    }
    
    public SlackProviderException(String message) {
        this(DEFAULT_ERROR_CODE, message, null);
    }
    
    public SlackProviderException(String message, Throwable cause) {
        this(DEFAULT_ERROR_CODE, message, cause);
    }
    
    public SlackProviderException(String errorCode, String message) {
        this(errorCode, message, null);
    }
    
    public String getErrorCode() {
        return errorCode;
    }
}
