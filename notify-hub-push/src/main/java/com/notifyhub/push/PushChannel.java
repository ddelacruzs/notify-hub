package com.notifyhub.push;

import com.notifyhub.api.*;
import com.notifyhub.channel.*;
import com.notifyhub.model.*;
import com.notifyhub.exception.*;
import com.notifyhub.push.provider.PushProvider;
import com.notifyhub.push.provider.PushProviderException;
import com.notifyhub.push.policy.PushValidationPolicy;
import com.notifyhub.push.policy.DefaultPushValidationPolicy;

/**
 * Implementación del canal de Push.
 */
public class PushChannel extends AbstractNotificationChannel {

    private final PushProvider pushProvider;
    private final PushValidationPolicy validationPolicy;

    /**
     * Canal con política de validación por defecto.
     */
    public PushChannel(PushProvider pushProvider) {
        this(pushProvider, DefaultPushValidationPolicy.INSTANCE);
    }

    /**
     * Canal con política de validación inyectada.
     */
    public PushChannel(PushProvider pushProvider, PushValidationPolicy validationPolicy) {
        super(ChannelType.PUSH);
        this.pushProvider = pushProvider;
        this.validationPolicy = validationPolicy != null ? validationPolicy : DefaultPushValidationPolicy.INSTANCE;
    }
    
    @Override
    protected void validateNotification(Notification notification) {
        if (!(notification instanceof PushNotification)) {
            throw new NotificationValidationException(
                    "Notification must be an instance of PushNotification");
        }

        PushNotification pushNotification = (PushNotification) notification;
        validationPolicy.validate(pushNotification);
    }
    
    @Override
    protected NotificationResult doSend(Notification notification) {
        if (!pushProvider.isConfigured()) {
            throw new NotificationSendException("Push provider is not configured");
        }
        
        PushNotification pushNotification = (PushNotification) notification;
        
        try {
            String messageId = pushProvider.send(pushNotification);
            
            return NotificationResult.success(
                    pushNotification.getId(),
                    "Push notification sent successfully. Message ID: " + messageId
            );
            
        } catch (PushProviderException e) {
            throw new NotificationSendException(
                    "Failed to send push notification: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean isConfigured() {
        return pushProvider != null && pushProvider.isConfigured();
    }
}
