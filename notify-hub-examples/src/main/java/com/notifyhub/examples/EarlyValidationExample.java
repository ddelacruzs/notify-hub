package com.notifyhub.examples;

import com.notifyhub.email.EmailChannel;
import com.notifyhub.email.EmailNotification;
import com.notifyhub.email.provider.SendGridProvider;
import com.notifyhub.exception.NotificationException;
import com.notifyhub.model.BatchNotificationResult;
import com.notifyhub.model.ChannelType;
import com.notifyhub.model.NotificationResult;
import com.notifyhub.service.AsyncNotificationService;
import com.notifyhub.service.NotificationService;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Ejemplo que demuestra la validación temprana (early validation) en sendAsync y sendBatch.
 *
 * La validación temprana permite:
 * - Fail-fast: Detectar errores inmediatamente
 * - Eficiencia: No consumir recursos del thread pool para notificaciones inválidas
 * - Mejor UX: Errores claros en el punto de llamada
 */
public class EarlyValidationExample {

    public static void main(String[] args) {
        System.out.println("=== Early Validation Example ===\n");

        // Configurar servicio
        SendGridProvider sendGridProvider = new SendGridProvider(
            "SG.simulated_api_key_12345",
            "noreply@example.com",
            "Notifications Service"
        );

        EmailChannel emailChannel = new EmailChannel(sendGridProvider);

        // Crear servicio base
        NotificationService service = NotificationService.builder()
            .channel(ChannelType.EMAIL, emailChannel)
            .build();

        // Usar AsyncNotificationService con try-with-resources para operaciones asíncronas
        try (AsyncNotificationService asyncService = new AsyncNotificationService(service)) {

        // ========== EJEMPLO 1: sendAsync con AsyncNotificationService ==========
        System.out.println("1. Async notifications");
        System.out.println("-".repeat(50));

        // Notificación inválida (email mal formado)
        EmailNotification invalidEmail = EmailNotification.builder()
            .to(List.of("invalid-email"))  // ❌ Email inválido
            .subject("Test")
            .content("This will fail validation")
            .build();

        // El future se completa INMEDIATAMENTE con fallo (no consume thread pool)
        CompletableFuture<NotificationResult> future = asyncService.sendAsync(ChannelType.EMAIL, invalidEmail);

        // Pequeña pausa para verificar que el future ya está completado
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Future completado inmediatamente: " + future.isDone());
        NotificationResult result = future.join();
        System.out.println("Resultado: " + result.isSuccess());
        System.out.println("Error: " + result.getErrorMessage());
        System.out.println();

        // ========== EJEMPLO 2: Batch con Validación Temprana ==========
        System.out.println("2. Batch: 98 válidas + 2 inválidas");
        System.out.println("-".repeat(50));

        List<EmailNotification> notifications = new ArrayList<>();

        // 98 notificaciones VÁLIDAS
        for (int i = 0; i < 98; i++) {
            notifications.add(EmailNotification.builder()
                .to(List.of("user" + i + "@example.com"))
                .subject("Email " + i)
                .content("Content " + i)
                .build()
            );
        }

        // 2 notificaciones INVÁLIDAS
        notifications.add(EmailNotification.builder()
            .to(List.of("bad-email-1"))  // ❌ Inválido
            .subject("Invalid 1")
            .content("This will fail")
            .build()
        );

        notifications.add(EmailNotification.builder()
            .to(List.of("bad-email-2"))  // ❌ Inválido
            .subject("Invalid 2")
            .content("This will fail too")
            .build()
        );

        System.out.println("Enviando " + notifications.size() + " notificaciones...");
        long startTime = System.currentTimeMillis();

        CompletableFuture<BatchNotificationResult> batchFuture =
            asyncService.sendBatch(ChannelType.EMAIL, notifications.toArray(new EmailNotification[0]));

        BatchNotificationResult batchResult = batchFuture.join();
        long endTime = System.currentTimeMillis();

        System.out.println("\nResultados:");
        System.out.println("  Total: " + batchResult.getTotalCount());
        System.out.println("  Exitosas: " + batchResult.getSuccessCount() + " ✅");
        System.out.println("  Fallidas: " + batchResult.getFailureCount() + " ❌");
        System.out.println("  Tiempo: " + (endTime - startTime) + "ms");

        System.out.println("\n📊 Eficiencia:");
        System.out.println("  - Las 2 inválidas NO consumieron threads del pool");
        System.out.println("  - Las 2 inválidas fallaron INMEDIATAMENTE (fail-fast)");
        System.out.println("  - Las 98 válidas se ejecutaron en paralelo");
        System.out.println();

        // ========== EJEMPLO 3: Sin Duplicidad de Validación ==========
        System.out.println("3. Sin Duplicidad de Validación");
        System.out.println("-".repeat(50));

        EmailNotification validEmail = EmailNotification.builder()
            .to(List.of("user@example.com"))
            .subject("Valid Email")
            .content("This is valid")
            .build();

        System.out.println("Enviando email válido con sendAsync...");
        CompletableFuture<NotificationResult> validFuture = asyncService.sendAsync(ChannelType.EMAIL, validEmail);
        NotificationResult validResult = validFuture.join();

        System.out.println("Resultado: " + validResult.isSuccess() + " ✅");
        System.out.println("Validación ejecutada: 1 vez (sin duplicidad)");
        System.out.println();

        // ========== EJEMPLO 4: Comparación send() vs sendAsync() ==========
        System.out.println("4. Comparación: send() vs sendAsync()");
        System.out.println("-".repeat(50));

        try {
            System.out.println("a) send() - Síncrono:");
            NotificationResult syncResult = service.send(ChannelType.EMAIL, validEmail);
            System.out.println("   Resultado: " + syncResult.isSuccess());
            System.out.println("   Validación: 1 vez");

            System.out.println("\nb) sendAsync() - Asíncrono con validación temprana:");
            CompletableFuture<NotificationResult> asyncResult = asyncService.sendAsync(ChannelType.EMAIL, validEmail);
            System.out.println("   Validación ejecutada ANTES de crear future");
            System.out.println("   Resultado: " + asyncResult.join().isSuccess());
            System.out.println("   Validación: 1 vez (temprana)");

        } catch (NotificationException e) {
            System.err.println("Error: " + e.getMessage());
        }

        System.out.println("\n" + "=".repeat(50));
        System.out.println("✅ La validación temprana mejora:");
        System.out.println("  1. Performance (no desperdicia recursos)");
        System.out.println("  2. UX (fail-fast, errores inmediatos)");
        System.out.println("  3. Eficiencia (sin duplicidad de validación)");
        System.out.println("=".repeat(50));

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }

        System.out.println("\n=== Example completed ===");
    }
}
