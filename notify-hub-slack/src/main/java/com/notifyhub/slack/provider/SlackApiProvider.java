package com.notifyhub.slack.provider;

import com.notifyhub.slack.SlackNotification;
import lombok.extern.slf4j.Slf4j;

/**
 * Implementación simulada del proveedor Slack Web API.
 */
@Slf4j
public class SlackApiProvider implements SlackProvider {
    
    private final String botToken;
    private final String defaultChannel;
    
    public SlackApiProvider(String botToken, String defaultChannel) {
        if (botToken == null || botToken.isBlank()) {
            throw new IllegalArgumentException("Slack Bot Token cannot be null or empty");
        }
        // Simulación de validación de formato de token (xoxb- para bot tokens)
        if (!botToken.startsWith("xoxb-") && !botToken.startsWith("xoxp-")) {
            throw new SlackProviderException("INVALID_TOKEN", 
                    "Invalid Slack token format. Expected xoxb- or xoxp-");
        }
        if (defaultChannel == null || defaultChannel.isBlank()) {
            throw new IllegalArgumentException("Default channel cannot be null or empty");
        }
        this.botToken = botToken;
        this.defaultChannel = defaultChannel;
    }
    
    @Override
    public String send(SlackNotification notification) {
        String channel = notification.getRecipient();
        log.info("Sending Slack message to channel: {}", channel);
        
        // Validar formato del canal/usuario
        if (!isValidSlackChannelOrUser(channel)) {
            throw new SlackProviderException("INVALID_CHANNEL", 
                    "Invalid Slack channel or user format: " + channel);
        }
        
        // Simulación de envío
        // En una implementación real, aquí se haría:
        // - Construcción del JSON según la API de Slack (chat.postMessage)
        // - Llamada HTTP POST a https://slack.com/api/chat.postMessage
        // - Autenticación con Bearer token (Authorization: Bearer xoxb-...)
        // - Manejo de respuestas y códigos de error (ok: false, error: "channel_not_found", etc.)
        
        try {
            // Simular latencia de red
            Thread.sleep(150);
            
            // Simular errores ocasionales (7% de probabilidad)
            if (Math.random() < 0.07) {
                throw new SlackProviderException("SLACK_API_ERROR", 
                        "Simulated Slack API error: channel_not_found");
            }
            
            String timestamp = System.currentTimeMillis() / 1000 + "." + 
                             (System.currentTimeMillis() % 1000);
            log.info("Slack message sent successfully. Timestamp: {}", timestamp);
            
            return timestamp;
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SlackProviderException("Send interrupted", e);
        }
    }
    
    @Override
    public boolean isConfigured() {
        return botToken != null && !botToken.isBlank() &&
               defaultChannel != null && !defaultChannel.isBlank();
    }
    
    /**
     * Valida el formato de un canal o usuario de Slack.
     * Slack acepta: #channel-name, @username, C1234567890 (channel ID), U1234567890 (user ID)
     */
    private boolean isValidSlackChannelOrUser(String channel) {
        if (channel == null || channel.isBlank()) {
            return false;
        }
        
        // Formato de canal público: #nombre-canal
        if (channel.startsWith("#")) {
            return channel.length() > 1 && channel.length() <= 80;
        }
        
        // Formato de mención: @username
        if (channel.startsWith("@")) {
            return channel.length() > 1 && channel.length() <= 80;
        }
        
        // Formato de ID: C1234567890 (channel) o U1234567890 (user)
        if (channel.length() >= 9 && (channel.startsWith("C") || channel.startsWith("U"))) {
            return channel.substring(1).chars().allMatch(Character::isDigit);
        }
        
        return false;
    }
    
    public String getDefaultChannel() {
        return defaultChannel;
    }
}
