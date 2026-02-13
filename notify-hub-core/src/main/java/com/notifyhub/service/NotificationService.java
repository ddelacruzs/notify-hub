package com.notifyhub.service;

import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

import com.notifyhub.api.Notification;
import com.notifyhub.api.NotificationChannel;
import com.notifyhub.api.NotificationStatusListener;
import com.notifyhub.channel.AbstractNotificationChannel;
import com.notifyhub.channel.RetryableNotificationChannel;
import com.notifyhub.model.ChannelType;
import com.notifyhub.model.NotificationResult;
import com.notifyhub.policy.RetryPolicy;

/**
 * Servicio principal para enviar notificaciones de forma síncrona.
 * Para operaciones asíncronas o en lote, usar AsyncNotificationService.
 */
@Getter
public class NotificationService {

    private final Map<ChannelType, NotificationChannel> channels;
    private final RetryPolicy defaultRetryPolicy;
    private final boolean enableRetries;

    /**
     * Constructor privado usado por el Builder.
     */
    private NotificationService(Map<ChannelType, NotificationChannel> channels,
                                RetryPolicy defaultRetryPolicy,
                                boolean enableRetries) {
        this.defaultRetryPolicy = defaultRetryPolicy != null ? defaultRetryPolicy : RetryPolicy.builder().build();
        this.enableRetries = enableRetries;
        this.channels = decorateChannels(channels);
    }

    /**
     * Decora los canales con RetryableNotificationChannel si los reintentos están habilitados.
     * Los reintentos serán síncronos (usando Thread.sleep).
     */
    private Map<ChannelType, NotificationChannel> decorateChannels(Map<ChannelType, NotificationChannel> originalChannels) {
        if (!enableRetries || originalChannels == null) {
            return originalChannels != null ? new HashMap<>(originalChannels) : new HashMap<>();
        }

        Map<ChannelType, NotificationChannel> decoratedChannels = new HashMap<>();
        for (Map.Entry<ChannelType, NotificationChannel> entry : originalChannels.entrySet()) {
            // Pasar null como scheduler para reintentos síncronos (Thread.sleep)
            NotificationChannel decoratedChannel = new RetryableNotificationChannel(
                    entry.getValue(),
                    defaultRetryPolicy,
                    null
            );
            decoratedChannels.put(entry.getKey(), decoratedChannel);
        }
        return decoratedChannels;
    }

    /**
     * Crea un nuevo builder para NotificationService.
     */
    public static NotificationServiceBuilder builder() {
        return new NotificationServiceBuilder();
    }

    /**
     * Builder para NotificationService.
     */
    public static class NotificationServiceBuilder {
        private Map<ChannelType, NotificationChannel> channels = new HashMap<>();
        private RetryPolicy defaultRetryPolicy;
        private boolean enableRetries = true;

        public NotificationServiceBuilder channel(ChannelType channelType, NotificationChannel channel) {
            this.channels.put(channelType, channel);
            return this;
        }

        public NotificationServiceBuilder channels(Map<ChannelType, NotificationChannel> channels) {
            this.channels = channels;
            return this;
        }

        public NotificationServiceBuilder defaultRetryPolicy(RetryPolicy defaultRetryPolicy) {
            this.defaultRetryPolicy = defaultRetryPolicy;
            return this;
        }

        public NotificationServiceBuilder enableRetries(boolean enableRetries) {
            this.enableRetries = enableRetries;
            return this;
        }

        public NotificationService build() {
            return new NotificationService(channels, defaultRetryPolicy, enableRetries);
        }
    }
    
    /**
     * Envía una notificación de forma síncrona a través del canal especificado.
     * @param channelType Tipo de canal a usar
     * @param notification Notificación a enviar
     * @return Resultado de la operación
     */
    public NotificationResult send(ChannelType channelType, Notification notification) {
        NotificationChannel channel = getChannel(channelType);
        return channel.send(notification);
    }
    
    /**
     * Añade un listener de estado para un canal específico.
     * @param channelType Tipo de canal
     * @param listener Listener a añadir
     */
    public void addStatusListener(ChannelType channelType, NotificationStatusListener listener) {
        NotificationChannel channel = getChannel(channelType);
        if (channel instanceof AbstractNotificationChannel) {
            ((AbstractNotificationChannel) channel).addStatusListener(listener);
        }
    }
    
    private NotificationChannel getChannel(ChannelType channelType) {
        NotificationChannel channel = channels.get(channelType);
        if (channel == null) {
            throw new IllegalArgumentException("Channel not configured: " + channelType);
        }
        if (!channel.isConfigured()) {
            throw new IllegalStateException("Channel not properly configured: " + channelType);
        }
        return channel;
    }
}
