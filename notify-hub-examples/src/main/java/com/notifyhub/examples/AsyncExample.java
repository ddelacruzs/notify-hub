package com.notifyhub.examples;

import com.notifyhub.model.*;
import com.notifyhub.service.*;
import com.notifyhub.email.EmailChannel;
import com.notifyhub.email.EmailNotification;
import com.notifyhub.email.provider.SendGridProvider;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Ejemplo de uso asíncrono de notificaciones.
 * Usa AsyncNotificationService para operaciones asíncronas y en lote.
 */
public class AsyncExample {

    public static void main(String[] args) {
        System.out.println("=== Async Notification Example ===\n");

        // Configurar canal
        SendGridProvider sendGridProvider = new SendGridProvider(
                "SG.simulated_api_key_12345",
                "noreply@example.com",
                "Notifications Service"
        );

        EmailChannel emailChannel = new EmailChannel(sendGridProvider);

        // Crear servicio base (síncrono)
        NotificationService notificationService = NotificationService.builder()
                .channel(ChannelType.EMAIL, emailChannel)
                .build();

        // Usar AsyncNotificationService con try-with-resources para operaciones asíncronas
        try (AsyncNotificationService asyncService = new AsyncNotificationService(notificationService)) {

            // Enviar múltiples emails de forma asíncrona
            System.out.println("Sending multiple emails asynchronously...\n");

            EmailNotification email1 = EmailNotification.builder()
                    .to(List.of("user1@example.com"))
                    .subject("Email 1")
                    .content("First email")
                    .build();

            EmailNotification email2 = EmailNotification.builder()
                    .to(List.of("user2@example.com"))
                    .subject("Email 2")
                    .content("Second email")
                    .build();

            EmailNotification email3 = EmailNotification.builder()
                    .to(List.of("user3@example.com"))
                    .subject("Email 3")
                    .content("Third email")
                    .build();

            CompletableFuture<NotificationResult> future1 =
                    asyncService.sendAsync(ChannelType.EMAIL, email1);
            CompletableFuture<NotificationResult> future2 =
                    asyncService.sendAsync(ChannelType.EMAIL, email2);
            CompletableFuture<NotificationResult> future3 =
                    asyncService.sendAsync(ChannelType.EMAIL, email3);

            // Esperar a que todas completen
            CompletableFuture.allOf(future1, future2, future3).thenRun(() -> {
                System.out.println("All emails sent!");
                System.out.println("Email 1: " + future1.join().isSuccess());
                System.out.println("Email 2: " + future2.join().isSuccess());
                System.out.println("Email 3: " + future3.join().isSuccess());
            }).join();

            // Ejemplo de envío en lote
            System.out.println("\n=== Batch Example ===");
            CompletableFuture<BatchNotificationResult> batchFuture =
                    asyncService.sendBatch(ChannelType.EMAIL, email1, email2, email3);

            BatchNotificationResult batchResult = batchFuture.join();
            System.out.println("Batch sent: " + batchResult.getTotalCount() + " total, " +
                    batchResult.getSuccessCount() + " successful, " +
                    batchResult.getFailureCount() + " failed");

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("\n=== Example completed ===");
    }
}
