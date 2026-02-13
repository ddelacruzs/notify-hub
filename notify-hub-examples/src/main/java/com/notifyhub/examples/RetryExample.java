package com.notifyhub.examples;

import com.notifyhub.service.*;
import com.notifyhub.policy.*;
import com.notifyhub.model.*;
import com.notifyhub.exception.*;
import com.notifyhub.email.EmailChannel;
import com.notifyhub.email.EmailNotification;
import com.notifyhub.email.provider.SendGridProvider;

import java.time.Duration;
import java.util.List;

/**
 * Ejemplo de uso del sistema de reintentos.
 */
public class RetryExample {
    
    public static void main(String[] args) {
        System.out.println("=== Retry Example ===\n");
        
        SendGridProvider sendGridProvider = new SendGridProvider(
                "SG.simulated_api_key_12345",
                "noreply@example.com",
                "Notifications Service"
        );
        
        EmailChannel emailChannel = new EmailChannel(sendGridProvider);
        
        // Configurar política de reintentos personalizada
        RetryPolicy retryPolicy = RetryPolicy.builder()
                .maxAttempts(5)
                .initialDelay(Duration.ofSeconds(1))
                .delayFunction(attempt -> Duration.ofSeconds(attempt)) // Delay incremental: 1s, 2s, 3s...
                .build();

        // Crear servicio (no requiere try-with-resources para envíos síncronos)
        NotificationService notificationService = NotificationService.builder()
                .channel(ChannelType.EMAIL, emailChannel)
                .defaultRetryPolicy(retryPolicy)
                .enableRetries(true)
                .build();

        try {
            EmailNotification email = EmailNotification.builder()
                    .to(List.of("user@example.com"))
                    .subject("Test with Retries")
                    .content("This email will be retried if it fails")
                    .build();

            System.out.println("Sending email with retry policy (max 5 attempts)...");
            NotificationResult result = notificationService.send(ChannelType.EMAIL, email);
            System.out.println("Result: " + result.isSuccess());
            System.out.println("Message: " + result.getMessage());

        } catch (NotificationException e) {
            System.err.println("Error after retries: " + e.getMessage());
        }

        System.out.println("\n=== Example completed ===");
    }
}
