package com.notifyhub.slack;

import com.notifyhub.api.*;
import com.notifyhub.channel.*;
import com.notifyhub.model.*;
import com.notifyhub.exception.*;
import com.notifyhub.slack.provider.SlackProvider;
import com.notifyhub.slack.provider.SlackProviderException;
import com.notifyhub.slack.policy.SlackValidationPolicy;
import com.notifyhub.slack.policy.DefaultSlackValidationPolicy;

/**
 * Implementación del canal de Slack.
 */
public class SlackChannel extends AbstractNotificationChannel {

    private final SlackProvider slackProvider;
    private final SlackValidationPolicy validationPolicy;

    /**
     * Canal con política de validación por defecto.
     */
    public SlackChannel(SlackProvider slackProvider) {
        this(slackProvider, DefaultSlackValidationPolicy.INSTANCE);
    }

    /**
     * Canal con política de validación inyectada.
     */
    public SlackChannel(SlackProvider slackProvider, SlackValidationPolicy validationPolicy) {
        super(ChannelType.SLACK);
        this.slackProvider = slackProvider;
        this.validationPolicy = validationPolicy != null ? validationPolicy : DefaultSlackValidationPolicy.INSTANCE;
    }
    
    @Override
    protected void validateNotification(Notification notification) {
        if (!(notification instanceof SlackNotification)) {
            throw new NotificationValidationException(
                    "Notification must be an instance of SlackNotification");
        }

        SlackNotification slackNotification = (SlackNotification) notification;
        validationPolicy.validate(slackNotification);
    }
    
    @Override
    protected NotificationResult doSend(Notification notification) {
        if (!slackProvider.isConfigured()) {
            throw new NotificationSendException("Slack provider is not configured");
        }
        
        SlackNotification slackNotification = (SlackNotification) notification;
        
        try {
            String timestamp = slackProvider.send(slackNotification);
            
            return NotificationResult.success(
                    slackNotification.getId(),
                    "Slack message sent successfully. Timestamp: " + timestamp
            );
            
        } catch (SlackProviderException e) {
            throw new NotificationSendException(
                    "Failed to send Slack message: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean isConfigured() {
        return slackProvider != null && slackProvider.isConfigured();
    }
}
