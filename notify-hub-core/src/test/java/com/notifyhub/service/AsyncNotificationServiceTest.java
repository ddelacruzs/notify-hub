package com.notifyhub.service;

import com.notifyhub.api.Notification;
import com.notifyhub.exception.NotificationException;
import com.notifyhub.model.BatchNotificationResult;
import com.notifyhub.model.ChannelType;
import com.notifyhub.model.NotificationResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AsyncNotificationServiceTest {

    @Mock
    private NotificationService mockNotificationService;

    @Mock
    private Notification mockNotification;

    private AsyncNotificationService asyncService;
    private ScheduledExecutorService customScheduler;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() {
        if (asyncService != null) {
            asyncService.close();
        }
        if (customScheduler != null) {
            customScheduler.shutdown();
        }
    }

    // ========== Grupo 1: Construcción ==========

    @Test
    void testConstructorWithDefaultScheduler() {
        asyncService = new AsyncNotificationService(mockNotificationService);

        assertNotNull(asyncService);
        assertNotNull(asyncService.getScheduler());
        assertNotNull(asyncService.getNotificationService());
        assertEquals(mockNotificationService, asyncService.getNotificationService());
    }

    @Test
    void testConstructorWithCustomScheduler() {
        customScheduler = Executors.newScheduledThreadPool(1);
        asyncService = new AsyncNotificationService(mockNotificationService, customScheduler);

        assertNotNull(asyncService);
        assertEquals(customScheduler, asyncService.getScheduler());
        assertEquals(mockNotificationService, asyncService.getNotificationService());
    }

    // ========== Grupo 2: Envío asíncrono ==========

    @Test
    void testSendAsyncReturnsCompletableFuture() {
        when(mockNotification.getId()).thenReturn("test-123");
        when(mockNotificationService.send(any(), any()))
                .thenReturn(NotificationResult.success("test-123", "msg-456"));

        asyncService = new AsyncNotificationService(mockNotificationService);

        CompletableFuture<NotificationResult> future = asyncService.sendAsync(
                ChannelType.EMAIL, mockNotification);

        assertNotNull(future);
        assertInstanceOf(CompletableFuture.class, future);
    }

    @Test
    void testSendAsyncCompletesFuture() throws ExecutionException, InterruptedException {
        when(mockNotification.getId()).thenReturn("test-123");
        NotificationResult expectedResult = NotificationResult.success("test-123", "msg-456");
        when(mockNotificationService.send(eq(ChannelType.EMAIL), eq(mockNotification)))
                .thenReturn(expectedResult);

        asyncService = new AsyncNotificationService(mockNotificationService);

        CompletableFuture<NotificationResult> future = asyncService.sendAsync(
                ChannelType.EMAIL, mockNotification);
        NotificationResult result = future.get();

        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals("test-123", result.getNotificationId());
        assertEquals("msg-456", result.getMessage());
        verify(mockNotificationService, times(1)).send(ChannelType.EMAIL, mockNotification);
    }

    @Test
    void testSendAsyncHandlesException() throws ExecutionException, InterruptedException {
        when(mockNotificationService.send(any(), any()))
                .thenThrow(new NotificationException("Send failed"));

        asyncService = new AsyncNotificationService(mockNotificationService);

        CompletableFuture<NotificationResult> future = asyncService.sendAsync(
                ChannelType.EMAIL, mockNotification);

        assertThrows(ExecutionException.class, future::get);
    }

    // ========== Grupo 3: Envío batch ==========

    @Test
    void testSendBatchReturnsCompletableFuture() {
        when(mockNotificationService.send(any(), any()))
                .thenReturn(NotificationResult.success("test-123", "msg-456"));

        asyncService = new AsyncNotificationService(mockNotificationService);

        CompletableFuture<BatchNotificationResult> future = asyncService.sendBatch(
                ChannelType.EMAIL, mockNotification, mockNotification);

        assertNotNull(future);
        assertInstanceOf(CompletableFuture.class, future);
    }

    @Test
    void testSendBatchProcessesMultipleNotifications() throws ExecutionException, InterruptedException {
        Notification notification1 = mock(Notification.class);
        Notification notification2 = mock(Notification.class);
        Notification notification3 = mock(Notification.class);

        when(notification1.getId()).thenReturn("id-1");
        when(notification2.getId()).thenReturn("id-2");
        when(notification3.getId()).thenReturn("id-3");

        when(mockNotificationService.send(eq(ChannelType.EMAIL), any()))
                .thenReturn(NotificationResult.success("id-1", "msg-1"))
                .thenReturn(NotificationResult.success("id-2", "msg-2"))
                .thenReturn(NotificationResult.success("id-3", "msg-3"));

        asyncService = new AsyncNotificationService(mockNotificationService);

        CompletableFuture<BatchNotificationResult> future = asyncService.sendBatch(
                ChannelType.EMAIL, notification1, notification2, notification3);
        BatchNotificationResult result = future.get();

        assertNotNull(result);
        assertEquals(3, result.getTotalCount());
        assertEquals(3, result.getSuccessCount());
        assertEquals(0, result.getFailureCount());
        verify(mockNotificationService, times(3)).send(eq(ChannelType.EMAIL), any());
    }

    @Test
    void testSendBatchHandlesPartialFailures() throws ExecutionException, InterruptedException {
        Notification notification1 = mock(Notification.class);
        Notification notification2 = mock(Notification.class);

        when(notification1.getId()).thenReturn("id-1");
        when(notification2.getId()).thenReturn("id-2");

        when(mockNotificationService.send(eq(ChannelType.EMAIL), eq(notification1)))
                .thenReturn(NotificationResult.success("id-1", "msg-1"));
        when(mockNotificationService.send(eq(ChannelType.EMAIL), eq(notification2)))
                .thenThrow(new NotificationException("Send failed"));

        asyncService = new AsyncNotificationService(mockNotificationService);

        CompletableFuture<BatchNotificationResult> future = asyncService.sendBatch(
                ChannelType.EMAIL, notification1, notification2);
        BatchNotificationResult result = future.get();

        assertNotNull(result);
        assertEquals(2, result.getTotalCount());
        assertEquals(1, result.getSuccessCount());
        assertEquals(1, result.getFailureCount());
    }

    @Test
    void testSendBatchWithEmptyArray() throws ExecutionException, InterruptedException {
        asyncService = new AsyncNotificationService(mockNotificationService);

        CompletableFuture<BatchNotificationResult> future = asyncService.sendBatch(
                ChannelType.EMAIL);
        BatchNotificationResult result = future.get();

        assertNotNull(result);
        assertEquals(0, result.getTotalCount());
        assertEquals(0, result.getSuccessCount());
        assertEquals(0, result.getFailureCount());
        verify(mockNotificationService, never()).send(any(), any());
    }

    @Test
    void testSendBatchWithNullArray() throws ExecutionException, InterruptedException {
        asyncService = new AsyncNotificationService(mockNotificationService);

        CompletableFuture<BatchNotificationResult> future = asyncService.sendBatch(
                ChannelType.EMAIL, (Notification[]) null);
        BatchNotificationResult result = future.get();

        assertNotNull(result);
        assertEquals(0, result.getTotalCount());
        verify(mockNotificationService, never()).send(any(), any());
    }

    // ========== Grupo 5: Cierre de recursos ==========

    @Test
    void testCloseShutdownsScheduler() {
        customScheduler = Executors.newScheduledThreadPool(1);
        asyncService = new AsyncNotificationService(mockNotificationService, customScheduler);

        assertFalse(customScheduler.isShutdown());

        asyncService.close();

        assertTrue(customScheduler.isShutdown());
    }

    @Test
    void testCloseCanBeCalledMultipleTimes() {
        asyncService = new AsyncNotificationService(mockNotificationService);

        assertDoesNotThrow(() -> {
            asyncService.close();
            asyncService.close();
            asyncService.close();
        });
    }

    @Test
    void testTryWithResourcesPattern() {
        when(mockNotificationService.send(any(), any()))
                .thenReturn(NotificationResult.success("test-123", "msg-456"));

        assertDoesNotThrow(() -> {
            try (AsyncNotificationService service = new AsyncNotificationService(mockNotificationService)) {
                service.sendAsync(ChannelType.EMAIL, mockNotification);
            }
        });
    }
}
