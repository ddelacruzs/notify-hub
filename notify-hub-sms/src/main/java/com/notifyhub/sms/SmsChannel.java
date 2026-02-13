package com.notifyhub.sms;

import com.notifyhub.api.*;
import com.notifyhub.channel.*;
import com.notifyhub.model.*;
import com.notifyhub.exception.*;
import com.notifyhub.sms.provider.SmsProvider;
import com.notifyhub.sms.provider.SmsProviderException;
import com.notifyhub.sms.policy.SmsValidationPolicy;
import com.notifyhub.sms.policy.DefaultSmsValidationPolicy;

/**
 * Implementación del canal de SMS.
 */
public class SmsChannel extends AbstractNotificationChannel {

    private final SmsProvider smsProvider;
    private final SmsValidationPolicy validationPolicy;

    /**
     * Canal con política de validación por defecto.
     */
    public SmsChannel(SmsProvider smsProvider) {
        this(smsProvider, DefaultSmsValidationPolicy.INSTANCE);
    }

    /**
     * Canal con política de validación inyectada.
     */
    public SmsChannel(SmsProvider smsProvider, SmsValidationPolicy validationPolicy) {
        super(ChannelType.SMS);
        this.smsProvider = smsProvider;
        this.validationPolicy = validationPolicy != null ? validationPolicy : DefaultSmsValidationPolicy.INSTANCE;
    }
    
    @Override
    protected void validateNotification(Notification notification) {
        if (!(notification instanceof SmsNotification)) {
            throw new NotificationValidationException(
                    "Notification must be an instance of SmsNotification");
        }

        SmsNotification smsNotification = (SmsNotification) notification;
        validationPolicy.validate(smsNotification);
    }
    
    @Override
    protected NotificationResult doSend(Notification notification) {
        if (!smsProvider.isConfigured()) {
            throw new NotificationSendException("SMS provider is not configured");
        }
        
        SmsNotification smsNotification = (SmsNotification) notification;
        
        try {
            String messageSid = smsProvider.send(smsNotification);
            
            return NotificationResult.success(
                    smsNotification.getId(),
                    "SMS sent successfully. Message SID: " + messageSid
            );
            
        } catch (SmsProviderException e) {
            throw new NotificationSendException(
                    "Failed to send SMS: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean isConfigured() {
        return smsProvider != null && smsProvider.isConfigured();
    }
}
