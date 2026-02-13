package com.notifyhub.push.provider;

import com.notifyhub.push.PushNotification;

import lombok.extern.slf4j.Slf4j;

/**
 * Implementación simulada del proveedor Firebase Cloud Messaging (FCM).
  */
@Slf4j
public class FirebaseProvider implements PushProvider {
        
    private final String serverKey;
    private final String projectId;
    
    public FirebaseProvider(String serverKey, String projectId) {
        if (serverKey == null || serverKey.isBlank()) {
            throw new IllegalArgumentException("Firebase Server Key cannot be null or empty");
        }
        // Simulación de validación de credenciales
        if (!serverKey.startsWith("AAAA")) {
            throw new PushProviderException("INVALID_SERVER_KEY", 
                    "Invalid Firebase Server Key format");
        }
        if (projectId == null || projectId.isBlank()) {
            throw new IllegalArgumentException("Firebase Project ID cannot be null or empty");
        }
        this.serverKey = serverKey;
        this.projectId = projectId;
    }
    
    @Override
    public String send(PushNotification notification) {
        log.info("Sending push notification via Firebase to device: {}", 
                notification.getRecipient().substring(0, Math.min(20, notification.getRecipient().length())) + "...");
        
        // Validar formato del token FCM
        if (notification.getRecipient().length() < 140 || notification.getRecipient().length() > 200) {
            throw new PushProviderException("INVALID_TOKEN", 
                    "Invalid FCM token format");
        }
        
        // Simulación de envío
        // En una implementación real, aquí se haría:
        // - Construcción del JSON según la API de FCM v1
        // - Llamada HTTP POST a https://fcm.googleapis.com/v1/projects/{projectId}/messages:send
        // - Autenticación con OAuth 2.0 usando el service account
        // - Manejo de respuestas y códigos de error
        
        try {
            // Simular latencia de red
            Thread.sleep(120);
            
            // Simular errores ocasionales (5% de probabilidad)
            if (Math.random() < 0.05) {
                throw new PushProviderException("FCM_ERROR", 
                        "Simulated FCM API error: Invalid registration token");
            }
            
            // Generar message ID simulado (formato FCM)
            String messageId = "projects/" + projectId + "/messages/" + 
                              Long.toHexString(System.currentTimeMillis());
            log.info("Push notification sent successfully via Firebase. Message ID: {}", messageId);
            
            return messageId;
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new PushProviderException("Send interrupted", e);
        }
    }
    
    @Override
    public boolean isConfigured() {
        return serverKey != null && !serverKey.isBlank() &&
               projectId != null && !projectId.isBlank();
    }
    
    public String getProjectId() {
        return projectId;
    }
}
