package com.notifyhub.examples;

import com.notifyhub.api.*;
import com.notifyhub.model.*;
import com.notifyhub.exception.*;
import com.notifyhub.service.*;
import com.notifyhub.email.EmailChannel;
import com.notifyhub.email.EmailNotification;
import com.notifyhub.email.provider.SendGridProvider;

import java.util.List;

/**
 * Ejemplo de uso de listeners para monitorear el estado de las notificaciones.
 */
public class StatusListenerExample {

    public static void main(String[] args) {
        System.out.println("=== Status Listener Example ===\n");

        SendGridProvider sendGridProvider = new SendGridProvider(
                "SG.simulated_api_key_12345",
                "noreply@example.com",
                "Notifications Service");

        EmailChannel emailChannel = new EmailChannel(sendGridProvider);

        // Añadir listener personalizado
        emailChannel.addStatusListener(new NotificationStatusListener() {
            @Override
            public void onStatusChanged(String notificationId, NotificationStatus oldStatus,
                    NotificationStatus newStatus, NotificationResult result) {
                System.out.println("Status changed for " + notificationId + ": " +
                        oldStatus + " -> " + newStatus);
            }

            @Override
            public void onSuccess(String notificationId, NotificationResult result) {
                System.out.println("✓ Success: " + notificationId + " - " + result.getMessage());
            }

            @Override
            public void onFailure(String notificationId, NotificationResult result) {
                String error = result.getErrorMessage() != null
                        ? result.getErrorMessage()
                        : "Unknown error";
                System.out.println("✗ Failure: " + notificationId + " - " + error);
            }
        });

        // Crear servicio (no requiere try-with-resources para envíos síncronos)
        NotificationService notificationService = NotificationService.builder()
                .channel(ChannelType.EMAIL, emailChannel)
                .build();

        try {
            EmailNotification email = EmailNotification.builder()
                    .to(List.of("user@example.com"))
                    .subject("Test with Listener")
                    .content("This email will trigger status updates")
                    .build();

            System.out.println("Sending email...");
            NotificationResult result = notificationService.send(ChannelType.EMAIL, email);
            System.out.println("Final result: " + result.isSuccess());

        } catch (NotificationException e) {
            System.err.println("Error: " + e.getMessage());
        }

        System.out.println("\n=== Example completed ===");
    }
}
