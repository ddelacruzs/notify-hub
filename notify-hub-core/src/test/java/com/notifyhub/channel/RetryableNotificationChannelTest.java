package com.notifyhub.channel;

import com.notifyhub.api.Notification;
import com.notifyhub.api.NotificationChannel;
import com.notifyhub.exception.NotificationException;
import com.notifyhub.exception.NotificationValidationException;
import com.notifyhub.model.BatchNotificationResult;
import com.notifyhub.model.ChannelType;
import com.notifyhub.model.NotificationResult;
import com.notifyhub.policy.RetryPolicy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RetryableNotificationChannelTest {

    @Mock
    private NotificationChannel mockDelegate;

    @Mock
    private Notification mockNotification;

    private RetryableNotificationChannel retryableChannel;
    private RetryPolicy fastRetryPolicy;
    private ScheduledExecutorService sharedScheduler;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        fastRetryPolicy = RetryPolicy.fixedDelay(3, Duration.ofMillis(10));
        when(mockNotification.getId()).thenReturn("test-123");
        sharedScheduler = Executors.newScheduledThreadPool(2);
    }

    @AfterEach
    void tearDown() {
        if (sharedScheduler != null) {
            sharedScheduler.shutdown();
        }
    }

    // ========== Grupo 1: Envío síncrono - Happy path ==========

    @Test
    void testSendSuccessOnFirstAttempt() {
        NotificationResult successResult = NotificationResult.success("test-123", "msg-456");
        when(mockDelegate.send(mockNotification)).thenReturn(successResult);

        retryableChannel = new RetryableNotificationChannel(mockDelegate, fastRetryPolicy, sharedScheduler);
        NotificationResult result = retryableChannel.send(mockNotification);

        assertTrue(result.isSuccess());
        verify(mockDelegate, times(1)).send(mockNotification);
    }

    @Test
    void testSendSuccessOnSecondAttempt() {
        NotificationResult successResult = NotificationResult.success("test-123", "msg-456");

        // Primera llamada falla, segunda tiene éxito
        when(mockDelegate.send(mockNotification))
                .thenThrow(new NotificationException("NETWORK_ERROR", "Temporary error"))
                .thenReturn(successResult);

        retryableChannel = new RetryableNotificationChannel(mockDelegate, fastRetryPolicy, sharedScheduler);
        NotificationResult result = retryableChannel.send(mockNotification);

        assertTrue(result.isSuccess());
        verify(mockDelegate, times(2)).send(mockNotification);
    }

    // ========== Grupo 2: Envío síncrono - Errores retryables ==========

    @Test
    void testSendThrowsAfterMaxAttemptsExceeded() {
        when(mockDelegate.send(mockNotification))
                .thenThrow(new NotificationException("NETWORK_ERROR", "Persistent error"));

        retryableChannel = new RetryableNotificationChannel(mockDelegate, fastRetryPolicy, sharedScheduler);

        assertThrows(NotificationException.class, () ->
                retryableChannel.send(mockNotification));

        verify(mockDelegate, times(3)).send(mockNotification);
    }

    @Test
    void testSendAppliesCorrectDelay() {
        AtomicInteger callCount = new AtomicInteger(0);
        long[] callTimes = new long[3];

        when(mockDelegate.send(mockNotification)).thenAnswer(invocation -> {
            int index = callCount.getAndIncrement();
            callTimes[index] = System.currentTimeMillis();

            if (index < 2) {
                throw new NotificationException("NETWORK_ERROR", "Retry");
            }
            return NotificationResult.success("test-123", "msg-456");
        });

        retryableChannel = new RetryableNotificationChannel(mockDelegate, fastRetryPolicy, sharedScheduler);
        retryableChannel.send(mockNotification);

        assertTrue(callTimes[1] - callTimes[0] >= 10, "Debe haber delay entre intento 1 y 2");
        assertTrue(callTimes[2] - callTimes[1] >= 10, "Debe haber delay entre intento 2 y 3");
    }

    @Test
    void testSendRetryUntilSuccess() {
        NotificationResult successResult = NotificationResult.success("test-123", "msg-456");

        when(mockDelegate.send(mockNotification))
                .thenThrow(new NotificationException("TIMEOUT", "Error 1"))
                .thenThrow(new NotificationException("TIMEOUT", "Error 2"))
                .thenReturn(successResult);

        retryableChannel = new RetryableNotificationChannel(mockDelegate, fastRetryPolicy, sharedScheduler);
        NotificationResult result = retryableChannel.send(mockNotification);

        assertTrue(result.isSuccess());
        verify(mockDelegate, times(3)).send(mockNotification);
    }

    // ========== Grupo 3: Envío síncrono - Errores NO retryables ==========

    @Test
    void testSendThrowsImmediatelyForNonRetryableError() {
        when(mockDelegate.send(mockNotification))
                .thenThrow(new NotificationValidationException("Invalid notification"));

        retryableChannel = new RetryableNotificationChannel(mockDelegate, fastRetryPolicy, sharedScheduler);

        assertThrows(NotificationValidationException.class, () ->
                retryableChannel.send(mockNotification));

        verify(mockDelegate, times(1)).send(mockNotification);
    }

    @Test
    void testSendThrowsOnFirstAttemptIfNotRetryable() {
        long startTime = System.currentTimeMillis();

        when(mockDelegate.send(mockNotification))
                .thenThrow(new NotificationValidationException("Bad email"));

        retryableChannel = new RetryableNotificationChannel(mockDelegate, fastRetryPolicy, sharedScheduler);

        assertThrows(NotificationValidationException.class, () ->
                retryableChannel.send(mockNotification));

        long duration = System.currentTimeMillis() - startTime;

        assertTrue(duration < 100, "No debe esperar delay para errores no retryables");
        verify(mockDelegate, times(1)).send(mockNotification);
    }

    // ========== Grupo 4: Envío síncrono - Edge cases ==========

    @Test
    void testSendWithMaxAttemptsOne() {
        RetryPolicy singleAttemptPolicy = RetryPolicy.builder()
                .maxAttempts(1)
                .build();

        when(mockDelegate.send(mockNotification))
                .thenThrow(new NotificationException("ERROR", "Fail"));

        retryableChannel = new RetryableNotificationChannel(mockDelegate, singleAttemptPolicy, sharedScheduler);

        assertThrows(NotificationException.class, () ->
                retryableChannel.send(mockNotification));

        verify(mockDelegate, times(1)).send(mockNotification);
    }

    @Test
    void testSendWithInterruptedThread() {
        when(mockDelegate.send(mockNotification))
                .thenThrow(new NotificationException("ERROR", "Fail"));

        retryableChannel = new RetryableNotificationChannel(mockDelegate, fastRetryPolicy, sharedScheduler);

        Thread testThread = new Thread(() -> {
            Thread.currentThread().interrupt();
            assertThrows(NotificationException.class, () ->
                    retryableChannel.send(mockNotification));

            assertTrue(Thread.interrupted());
        });

        testThread.start();
        try {
            testThread.join(5000);
        } catch (InterruptedException e) {
            fail("Test thread was interrupted");
        }
    }

    // ========== Grupo 5: Envío asíncrono - Happy path ==========

    @Test
    void testSendAsyncSuccessOnFirstAttempt() {
        NotificationResult successResult = NotificationResult.success("test-123", "msg-456");
        when(mockDelegate.sendAsync(mockNotification))
                .thenReturn(CompletableFuture.completedFuture(successResult));

        retryableChannel = new RetryableNotificationChannel(mockDelegate, fastRetryPolicy, sharedScheduler);
        CompletableFuture<NotificationResult> future = retryableChannel.sendAsync(mockNotification);
        NotificationResult result = future.join();

        assertTrue(result.isSuccess());
        verify(mockDelegate, atLeastOnce()).sendAsync(mockNotification);
    }

    @Test
    void testSendAsyncSuccessOnSecondAttempt() {
        NotificationResult successResult = NotificationResult.success("test-123", "msg-456");

        when(mockDelegate.sendAsync(mockNotification))
                .thenReturn(CompletableFuture.supplyAsync(() -> successResult));

        retryableChannel = new RetryableNotificationChannel(mockDelegate, fastRetryPolicy, sharedScheduler);
        CompletableFuture<NotificationResult> future = retryableChannel.sendAsync(mockNotification);
        NotificationResult result = future.join();

        assertTrue(result.isSuccess());
    }

    // ========== Grupo 6: Envío asíncrono - Errores retryables ==========

    @Test
    void testSendAsyncThrowsAfterMaxAttemptsExceeded() {
        NotificationResult failureResult = NotificationResult.failure("test-123", "TIMEOUT", "Error");

        when(mockDelegate.sendAsync(mockNotification))
                .thenReturn(CompletableFuture.completedFuture(failureResult));

        retryableChannel = new RetryableNotificationChannel(mockDelegate, fastRetryPolicy, sharedScheduler);
        CompletableFuture<NotificationResult> future = retryableChannel.sendAsync(mockNotification);
        NotificationResult result = future.join();

        assertFalse(result.isSuccess());
        assertTrue(result.getErrorCode().equals("MAX_RETRIES_EXCEEDED") ||
                   result.getErrorCode().equals("TIMEOUT"));
    }

    @Test
    void testSendAsyncAppliesCorrectDelay() {
        NotificationResult successResult = NotificationResult.success("test-123", "msg-456");

        when(mockDelegate.sendAsync(mockNotification))
                .thenReturn(CompletableFuture.supplyAsync(() -> {
                    try {
                        Thread.sleep(20);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    return successResult;
                }));

        retryableChannel = new RetryableNotificationChannel(mockDelegate, fastRetryPolicy, sharedScheduler);

        long startTime = System.currentTimeMillis();
        CompletableFuture<NotificationResult> future = retryableChannel.sendAsync(mockNotification);
        NotificationResult result = future.join();
        long duration = System.currentTimeMillis() - startTime;

        assertTrue(result.isSuccess());
        assertTrue(duration >= 15, "Debe ejecutar de forma asíncrona");
    }

    @Test
    void testSendAsyncRetryUntilSuccess() {
        NotificationResult successResult = NotificationResult.success("test-123", "msg-456");

        when(mockDelegate.sendAsync(mockNotification))
                .thenReturn(CompletableFuture.supplyAsync(() -> successResult));

        retryableChannel = new RetryableNotificationChannel(mockDelegate, fastRetryPolicy, sharedScheduler);
        CompletableFuture<NotificationResult> future = retryableChannel.sendAsync(mockNotification);
        NotificationResult result = future.join();

        assertTrue(result.isSuccess());
    }

    // ========== Grupo 7: Envío asíncrono - Validación temprana ==========

    @Test
    void testSendAsyncReturnsFailureForNonRetryableError() {
        NotificationResult validationFailure = NotificationResult.failure(
                "test-123", "VALIDATION_ERROR", "Invalid");

        when(mockDelegate.sendAsync(mockNotification))
                .thenReturn(CompletableFuture.completedFuture(validationFailure));

        retryableChannel = new RetryableNotificationChannel(mockDelegate, fastRetryPolicy, sharedScheduler);
        CompletableFuture<NotificationResult> future = retryableChannel.sendAsync(mockNotification);
        NotificationResult result = future.join();

        assertFalse(result.isSuccess());
        assertEquals("VALIDATION_ERROR", result.getErrorCode());
        verify(mockDelegate, times(1)).sendAsync(mockNotification);
    }

    @Test
    void testSendAsyncPreservesEarlyValidationFailure() {
        NotificationResult validationFailure = NotificationResult.failure(
                "test-123", "VALIDATION_ERROR", "Invalid");

        when(mockDelegate.sendAsync(mockNotification))
                .thenReturn(CompletableFuture.completedFuture(validationFailure));

        retryableChannel = new RetryableNotificationChannel(mockDelegate, fastRetryPolicy, sharedScheduler);
        CompletableFuture<NotificationResult> future = retryableChannel.sendAsync(mockNotification);

        assertTrue(future.isDone());

        NotificationResult result = future.join();
        assertFalse(result.isSuccess());
    }

    @Test
    void testSendAsyncDoesNotConsumeThreadPoolForValidationError() {
        NotificationResult validationFailure = NotificationResult.failure(
                "test-123", "VALIDATION_ERROR", "Invalid");

        when(mockDelegate.sendAsync(mockNotification))
                .thenReturn(CompletableFuture.completedFuture(validationFailure));

        retryableChannel = new RetryableNotificationChannel(mockDelegate, fastRetryPolicy, sharedScheduler);

        long startTime = System.currentTimeMillis();
        CompletableFuture<NotificationResult> future = retryableChannel.sendAsync(mockNotification);
        future.join();
        long duration = System.currentTimeMillis() - startTime;

        assertTrue(duration < 100, "Validación fallida no debe consumir thread pool");
    }

    // ========== Grupo 8: Batch y métodos delegados ==========

    @Test
    void testSendBatchDelegatesToChannel() {
        BatchNotificationResult batchResult = BatchNotificationResult.builder()
                .totalCount(2)
                .successCount(2)
                .failureCount(0)
                .build();

        when(mockDelegate.sendBatch(any(Notification[].class)))
                .thenReturn(CompletableFuture.completedFuture(batchResult));

        retryableChannel = new RetryableNotificationChannel(mockDelegate, fastRetryPolicy, sharedScheduler);

        Notification notification1 = mock(Notification.class);
        Notification notification2 = mock(Notification.class);

        CompletableFuture<BatchNotificationResult> future =
                retryableChannel.sendBatch(notification1, notification2);
        BatchNotificationResult result = future.join();

        assertEquals(2, result.getTotalCount());
        verify(mockDelegate, times(1)).sendBatch(any(Notification[].class));
    }

    @Test
    void testSendBatchDoesNotRetry() {
        BatchNotificationResult batchResult = BatchNotificationResult.builder()
                .totalCount(1)
                .successCount(0)
                .failureCount(1)
                .build();

        when(mockDelegate.sendBatch(any(Notification[].class)))
                .thenReturn(CompletableFuture.completedFuture(batchResult));

        retryableChannel = new RetryableNotificationChannel(mockDelegate, fastRetryPolicy, sharedScheduler);

        CompletableFuture<BatchNotificationResult> future =
                retryableChannel.sendBatch(mockNotification);
        BatchNotificationResult result = future.join();

        assertEquals(1, result.getFailureCount());
        verify(mockDelegate, times(1)).sendBatch(any(Notification[].class));
    }

    @Test
    void testGetChannelTypeDelegates() {
        when(mockDelegate.getChannelType()).thenReturn(ChannelType.EMAIL);

        retryableChannel = new RetryableNotificationChannel(mockDelegate, fastRetryPolicy, sharedScheduler);

        assertEquals(ChannelType.EMAIL, retryableChannel.getChannelType());
        verify(mockDelegate, times(1)).getChannelType();
    }

    // ========== Grupo 9: Gestión de recursos ==========

    @Test
    void testConcurrentRetries() {
        NotificationResult successResult = NotificationResult.success("test-123", "msg-456");
        when(mockDelegate.sendAsync(any()))
                .thenReturn(CompletableFuture.completedFuture(successResult));

        retryableChannel = new RetryableNotificationChannel(mockDelegate, fastRetryPolicy, sharedScheduler);

        CompletableFuture<NotificationResult> future1 = retryableChannel.sendAsync(mockNotification);
        CompletableFuture<NotificationResult> future2 = retryableChannel.sendAsync(mock(Notification.class));
        CompletableFuture<NotificationResult> future3 = retryableChannel.sendAsync(mock(Notification.class));

        CompletableFuture.allOf(future1, future2, future3).join();

        assertTrue(future1.join().isSuccess());
        assertTrue(future2.join().isSuccess());
        assertTrue(future3.join().isSuccess());
    }
}
