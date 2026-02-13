package com.notifyhub.sms.provider;

import com.notifyhub.sms.SmsNotification;

import lombok.extern.slf4j.Slf4j;

/**
 * Implementación simulada del proveedor Twilio.
 */
@Slf4j
public class TwilioProvider implements SmsProvider {

    private final String accountSid;
    private final String authToken;
    private final String fromNumber;
    
    public TwilioProvider(String accountSid, String authToken, String fromNumber) {
        if (accountSid == null || accountSid.isBlank()) {
            throw new IllegalArgumentException("Twilio Account SID cannot be null or empty");
        }
        // Simulación de validación de credenciales
        if (!accountSid.startsWith("AC")) {
            throw new SmsProviderException("INVALID_ACCOUNT_SID", 
                    "Invalid Twilio Account SID format");
        }
        if (authToken == null || authToken.isBlank()) {
            throw new IllegalArgumentException("Twilio Auth Token cannot be null or empty");
        }
        if (fromNumber == null || fromNumber.isBlank()) {
            throw new IllegalArgumentException("From phone number cannot be null or empty");
        }
        this.accountSid = accountSid;
        this.authToken = authToken;
        this.fromNumber = fromNumber;
    }
    
    @Override
    public String send(SmsNotification notification) {
        log.info("Sending SMS via Twilio to: {}", notification.getRecipient());
        
        // Validar longitud del mensaje (SMS tiene límite de 160 caracteres para un mensaje simple)
        if (notification.getContent().length() > 160) {
            throw new SmsProviderException("MESSAGE_TOO_LONG", 
                    "SMS message exceeds maximum length (160 characters)");
        }
        
        // Simulación de envío
        // En una implementación real, aquí se haría:
        // - Construcción de la petición según la API de Twilio
        // - Llamada HTTP POST a https://api.twilio.com/2010-04-01/Accounts/{AccountSid}/Messages.json
        // - Autenticación básica con AccountSid:AuthToken
        // - Manejo de respuestas y códigos de error
        
        try {
            // Simular latencia de red
            Thread.sleep(150);
            
            // Simular errores ocasionales (8% de probabilidad)
            if (Math.random() < 0.08) {
                throw new SmsProviderException("TWILIO_ERROR", 
                        "Simulated Twilio API error: Invalid phone number");
            }
            
            // Generar SID simulado (formato: SM + 32 caracteres hexadecimales)
            String messageSid = "SM" + Long.toHexString(System.currentTimeMillis()) + 
                               Long.toHexString(notification.getRecipient().hashCode());
            log.info("SMS sent successfully via Twilio. Message SID: {}", messageSid);
            
            return messageSid;
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SmsProviderException("Send interrupted", e);
        }
    }
    
    @Override
    public boolean isConfigured() {
        return accountSid != null && !accountSid.isBlank() &&
               authToken != null && !authToken.isBlank() &&
               fromNumber != null && !fromNumber.isBlank();
    }
    
    public String getFromNumber() {
        return fromNumber;
    }
}
