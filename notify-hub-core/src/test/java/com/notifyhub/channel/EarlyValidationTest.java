package com.notifyhub.channel;

import com.notifyhub.api.Notification;
import com.notifyhub.exception.NotificationValidationException;
import com.notifyhub.model.BatchNotificationResult;
import com.notifyhub.model.ChannelType;
import com.notifyhub.model.NotificationResult;
import lombok.Value;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests para verificar el comportamiento de validación temprana en sendAsync y sendBatch.
 */
class EarlyValidationTest {

    @Value
    static class TestNotification implements Notification {
        String id;
        String recipient;
        String content;
        boolean valid;
    }

    /**
     * Canal de prueba que cuenta cuántas veces se llama a validateNotification y doSend.
     */
    static class TestChannel extends AbstractNotificationChannel {
        final AtomicInteger validationCount = new AtomicInteger(0);
        final AtomicInteger sendCount = new AtomicInteger(0);

        public TestChannel() {
            super(ChannelType.EMAIL);
        }

        @Override
        protected void validateNotification(Notification notification) {
            validationCount.incrementAndGet();

            if (notification instanceof TestNotification testNotif) {
                if (!testNotif.valid) {
                    throw new NotificationValidationException("Invalid notification: " + testNotif.id);
                }
            }
        }

        @Override
        protected NotificationResult doSend(Notification notification) {
            sendCount.incrementAndGet();

            // Simular envío exitoso
            return NotificationResult.success(
                notification.getId(),
                "Test notification sent"
            );
        }

        @Override
        public boolean isConfigured() {
            return true;
        }

        public void resetCounters() {
            validationCount.set(0);
            sendCount.set(0);
        }
    }

    @Test
    void testSend_ValidatesOnce() {
        // Given
        TestChannel channel = new TestChannel();
        TestNotification notification = new TestNotification("1", "test@example.com", "Test", true);

        // When
        NotificationResult result = channel.send(notification);

        // Then
        assertTrue(result.isSuccess());
        assertEquals(1, channel.validationCount.get(), "Validación debe ejecutarse 1 vez");
        assertEquals(1, channel.sendCount.get(), "Envío debe ejecutarse 1 vez");
    }

    @Test
    void testSendAsync_ValidatesOnce() {
        // Given
        TestChannel channel = new TestChannel();
        TestNotification notification = new TestNotification("1", "test@example.com", "Test", true);

        // When
        CompletableFuture<NotificationResult> future = channel.sendAsync(notification);
        NotificationResult result = future.join();

        // Then
        assertTrue(result.isSuccess());
        assertEquals(1, channel.validationCount.get(), "Validación debe ejecutarse 1 vez (temprana)");
        assertEquals(1, channel.sendCount.get(), "Envío debe ejecutarse 1 vez");
    }

    @Test
    void testSendAsync_InvalidNotification_FailsFast() {
        // Given
        TestChannel channel = new TestChannel();
        TestNotification invalidNotif = new TestNotification("1", "invalid", "Test", false);

        // When
        CompletableFuture<NotificationResult> future = channel.sendAsync(invalidNotif);

        // El future debe completarse inmediatamente (fail-fast)
        assertTrue(future.isDone(), "Future debe completarse inmediatamente");

        NotificationResult result = future.join();

        // Then
        assertFalse(result.isSuccess(), "Resultado debe ser fallido");
        assertEquals(1, channel.validationCount.get(), "Validación debe ejecutarse 1 vez");
        assertEquals(0, channel.sendCount.get(), "Envío NO debe ejecutarse para notificación inválida");
    }

    @Test
    void testSendBatch_MixedValidAndInvalid() {
        // Given
        TestChannel channel = new TestChannel();
        List<TestNotification> notifications = new ArrayList<>();

        // 98 válidas
        for (int i = 0; i < 98; i++) {
            notifications.add(new TestNotification(
                "valid-" + i,
                "user" + i + "@example.com",
                "Content " + i,
                true
            ));
        }

        // 2 inválidas
        notifications.add(new TestNotification("invalid-1", "bad1", "Test", false));
        notifications.add(new TestNotification("invalid-2", "bad2", "Test", false));

        // When
        CompletableFuture<BatchNotificationResult> batchFuture =
            channel.sendBatch(notifications.toArray(new Notification[0]));

        BatchNotificationResult batchResult = batchFuture.join();

        // Then
        assertEquals(100, batchResult.getTotalCount(), "Total debe ser 100");
        assertEquals(98, batchResult.getSuccessCount(), "98 deben ser exitosas");
        assertEquals(2, batchResult.getFailureCount(), "2 deben fallar");

        assertEquals(100, channel.validationCount.get(), "Validación debe ejecutarse 100 veces (1 por notificación)");
        assertEquals(98, channel.sendCount.get(), "Envío debe ejecutarse solo 98 veces (las válidas)");
    }

    @Test
    void testSendBatch_AllInvalid() {
        // Given
        TestChannel channel = new TestChannel();
        TestNotification[] notifications = {
            new TestNotification("1", "bad1", "Test", false),
            new TestNotification("2", "bad2", "Test", false),
            new TestNotification("3", "bad3", "Test", false)
        };

        // When
        CompletableFuture<BatchNotificationResult> batchFuture = channel.sendBatch(notifications);
        BatchNotificationResult batchResult = batchFuture.join();

        // Then
        assertEquals(3, batchResult.getTotalCount());
        assertEquals(0, batchResult.getSuccessCount(), "Ninguna debe ser exitosa");
        assertEquals(3, batchResult.getFailureCount(), "Todas deben fallar");

        assertEquals(3, channel.validationCount.get(), "Validación debe ejecutarse 3 veces");
        assertEquals(0, channel.sendCount.get(), "Envío NO debe ejecutarse (todas inválidas)");
    }

    @Test
    void testSendBatch_AllValid() {
        // Given
        TestChannel channel = new TestChannel();
        TestNotification[] notifications = {
            new TestNotification("1", "user1@example.com", "Test 1", true),
            new TestNotification("2", "user2@example.com", "Test 2", true),
            new TestNotification("3", "user3@example.com", "Test 3", true)
        };

        // When
        CompletableFuture<BatchNotificationResult> batchFuture = channel.sendBatch(notifications);
        BatchNotificationResult batchResult = batchFuture.join();

        // Then
        assertEquals(3, batchResult.getTotalCount());
        assertEquals(3, batchResult.getSuccessCount(), "Todas deben ser exitosas");
        assertEquals(0, batchResult.getFailureCount(), "Ninguna debe fallar");

        assertEquals(3, channel.validationCount.get(), "Validación debe ejecutarse 3 veces");
        assertEquals(3, channel.sendCount.get(), "Envío debe ejecutarse 3 veces");
    }

    @Test
    void testValidationNotDuplicated_WhenUsingSend() {
        // Given
        TestChannel channel = new TestChannel();
        TestNotification notification = new TestNotification("1", "test@example.com", "Test", true);

        // When
        channel.send(notification);

        // Then
        assertEquals(1, channel.validationCount.get(),
            "send() debe validar exactamente 1 vez (sin duplicidad)");
    }

    @Test
    void testValidationNotDuplicated_WhenUsingSendAsync() {
        // Given
        TestChannel channel = new TestChannel();
        TestNotification notification = new TestNotification("1", "test@example.com", "Test", true);

        // When
        channel.sendAsync(notification).join();

        // Then
        assertEquals(1, channel.validationCount.get(),
            "sendAsync() debe validar exactamente 1 vez (sin duplicidad)");
    }
}
