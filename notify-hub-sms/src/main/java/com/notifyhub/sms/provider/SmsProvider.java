package com.notifyhub.sms.provider;

import com.notifyhub.sms.SmsNotification;

/**
 * Interfaz para proveedores de SMS (Twilio, AWS SNS, etc.).
 */
public interface SmsProvider {
    
    /**
     * Envía un SMS a través del proveedor.
     * @param notification Notificación SMS a enviar
     * @return ID del mensaje enviado (SID en Twilio)
     */
    String send(SmsNotification notification);
    
    /**
     * Verifica si el proveedor está configurado correctamente.
     * @return true si está configurado, false en caso contrario
     */
    boolean isConfigured();
}
