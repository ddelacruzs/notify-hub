package com.notifyhub.push;

import com.notifyhub.api.NotificationStatusListener;
import com.notifyhub.model.*;
import com.notifyhub.exception.*;
import com.notifyhub.push.provider.PushProvider;
import com.notifyhub.push.provider.PushProviderException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class PushChannelTest {

    @Mock
    private PushProvider pushProvider;

    @Mock
    private NotificationStatusListener mockListener;

    private PushChannel pushChannel;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        pushChannel = new PushChannel(pushProvider);
    }

    @Test
    void testSend_Success() throws Exception {
        PushNotification notification = PushNotification.builder()
                .recipient("a".repeat(150))
                .title("Test Title")
                .content("Test Content")
                .build();

        when(pushProvider.isConfigured()).thenReturn(true);
        when(pushProvider.send(any())).thenReturn("msg-123");

        NotificationResult result = pushChannel.send(notification);

        assertTrue(result.isSuccess());
        verify(pushProvider, times(1)).send(notification);
    }

    @Test
    void testSend_InvalidToken() throws Exception {
        PushNotification notification = PushNotification.builder()
                .recipient("short")
                .title("Test Title")
                .content("Test Content")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> pushChannel.send(notification));
        verify(pushProvider, never()).send(any());
    }

    @Test
    void testSend_MissingTitle() {
        PushNotification notification = PushNotification.builder()
                .recipient("a".repeat(150))
                .title("")
                .content("Test Content")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> pushChannel.send(notification));
    }

    // ========== Async/Batch ==========

    @Test
    void testSendAsync_Success() {
        PushNotification notification = PushNotification.builder()
                .recipient("validtoken123")
                .title("Test Title")
                .content("Test Content")
                .build();

        when(pushProvider.isConfigured()).thenReturn(true);
        when(pushProvider.send(any())).thenReturn("msg-123");

        CompletableFuture<NotificationResult> future = pushChannel.sendAsync(notification);
        NotificationResult result = future.join();

        assertTrue(result.isSuccess());
        verify(pushProvider, times(1)).send(notification);
    }

    @Test
    void testSendAsync_InvalidToken() {
        PushNotification notification = PushNotification.builder()
                .recipient("short")
                .title("Test Title")
                .content("Test Content")
                .build();

        CompletableFuture<NotificationResult> future = pushChannel.sendAsync(notification);
        NotificationResult result = future.join();

        assertFalse(result.isSuccess());
        assertEquals("VALIDATION_ERROR", result.getErrorCode());
        verify(pushProvider, never()).send(any());
    }

    @Test
    void testSendAsync_MissingTitle() {
        PushNotification notification = PushNotification.builder()
                .recipient("validtoken123")
                .title("")
                .content("Test Content")
                .build();

        CompletableFuture<NotificationResult> future = pushChannel.sendAsync(notification);
        NotificationResult result = future.join();

        assertFalse(result.isSuccess());
        assertEquals("VALIDATION_ERROR", result.getErrorCode());
        verify(pushProvider, never()).send(any());
    }

    @Test
    void testSendBatch_MultipleNotifications() {
        PushNotification notification1 = PushNotification.builder()
                .recipient("validtoken123")
                .title("Title 1")
                .content("Content 1")
                .build();

        PushNotification notification2 = PushNotification.builder()
                .recipient("validtoken456")
                .title("Title 2")
                .content("Content 2")
                .build();

        when(pushProvider.isConfigured()).thenReturn(true);
        when(pushProvider.send(any())).thenReturn("msg-123");

        CompletableFuture<BatchNotificationResult> future = pushChannel.sendBatch(notification1, notification2);
        BatchNotificationResult result = future.join();

        assertEquals(2, result.getTotalCount());
        assertEquals(2, result.getSuccessCount());
        assertEquals(0, result.getFailureCount());
    }

    @Test
    void testSendBatch_MixedValidInvalid() {
        PushNotification validNotification = PushNotification.builder()
                .recipient("validtoken123")
                .title("Valid Title")
                .content("Valid Content")
                .build();

        PushNotification invalidNotification = PushNotification.builder()
                .recipient("bad")  // Token too short
                .title("Invalid Title")
                .content("Invalid Content")
                .build();

        when(pushProvider.isConfigured()).thenReturn(true);
        when(pushProvider.send(any())).thenReturn("msg-123");

        CompletableFuture<BatchNotificationResult> future = pushChannel.sendBatch(validNotification, invalidNotification);
        BatchNotificationResult result = future.join();

        assertEquals(2, result.getTotalCount());
        assertEquals(1, result.getSuccessCount());
        assertEquals(1, result.getFailureCount());
    }

    @Test
    void testSendBatch_Empty() {
        CompletableFuture<BatchNotificationResult> future = pushChannel.sendBatch();
        BatchNotificationResult result = future.join();

        assertEquals(0, result.getTotalCount());
        assertEquals(0, result.getSuccessCount());
        assertEquals(0, result.getFailureCount());
    }

    // ========== Validación de token ==========

    @Test
    void testSend_NullToken() {
        PushNotification notification = PushNotification.builder()
                .recipient(null)
                .title("Test Title")
                .content("Test Content")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> pushChannel.send(notification));
        verify(pushProvider, never()).send(any());
    }

    @Test
    void testSend_EmptyToken() {
        PushNotification notification = PushNotification.builder()
                .recipient("")
                .title("Test Title")
                .content("Test Content")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> pushChannel.send(notification));
        verify(pushProvider, never()).send(any());
    }

    @Test
    void testSend_ValidTokenAtLimit() throws Exception {
        PushNotification notification = PushNotification.builder()
                .recipient("a".repeat(10))  // Exactly 10 characters (minimum)
                .title("Test Title")
                .content("Test Content")
                .build();

        when(pushProvider.isConfigured()).thenReturn(true);
        when(pushProvider.send(any())).thenReturn("msg-123");

        NotificationResult result = pushChannel.send(notification);

        assertTrue(result.isSuccess());
        verify(pushProvider, times(1)).send(notification);
    }

    @Test
    void testSend_TokenBelowLimit() {
        PushNotification notification = PushNotification.builder()
                .recipient("a".repeat(9))  // 9 characters (below limit)
                .title("Test Title")
                .content("Test Content")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> pushChannel.send(notification));
        verify(pushProvider, never()).send(any());
    }

    // ========== Validación de contenido ==========

    @Test
    void testSend_NullTitle() {
        PushNotification notification = PushNotification.builder()
                .recipient("validtoken123")
                .title(null)
                .content("Test Content")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> pushChannel.send(notification));
        verify(pushProvider, never()).send(any());
    }

    @Test
    void testSend_NullContent() {
        PushNotification notification = PushNotification.builder()
                .recipient("validtoken123")
                .title("Test Title")
                .content(null)
                .build();

        assertThrows(NotificationValidationException.class,
                () -> pushChannel.send(notification));
        verify(pushProvider, never()).send(any());
    }

    @Test
    void testSend_BlankTitle() {
        PushNotification notification = PushNotification.builder()
                .recipient("validtoken123")
                .title("   ")
                .content("Test Content")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> pushChannel.send(notification));
        verify(pushProvider, never()).send(any());
    }

    @Test
    void testSend_BlankContent() {
        PushNotification notification = PushNotification.builder()
                .recipient("validtoken123")
                .title("Test Title")
                .content("   ")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> pushChannel.send(notification));
        verify(pushProvider, never()).send(any());
    }

    // ========== Provider exceptions ==========

    @Test
    void testSend_ProviderException() throws Exception {
        PushNotification notification = PushNotification.builder()
                .recipient("validtoken123")
                .title("Test Title")
                .content("Test Content")
                .build();

        when(pushProvider.isConfigured()).thenReturn(true);
        when(pushProvider.send(any())).thenThrow(new PushProviderException("Provider error"));

        assertThrows(NotificationSendException.class,
                () -> pushChannel.send(notification));
    }

    @Test
    void testSend_ProviderNotConfigured() {
        PushNotification notification = PushNotification.builder()
                .recipient("validtoken123")
                .title("Test Title")
                .content("Test Content")
                .build();

        when(pushProvider.isConfigured()).thenReturn(false);

        assertThrows(NotificationSendException.class,
                () -> pushChannel.send(notification));
        verify(pushProvider, never()).send(any());
    }

    // ========== Listeners ==========

    @Test
    void testAddStatusListener_NotificationsReceived() throws Exception {
        PushNotification notification = PushNotification.builder()
                .recipient("validtoken123")
                .title("Test Title")
                .content("Test Content")
                .build();

        when(pushProvider.isConfigured()).thenReturn(true);
        when(pushProvider.send(any())).thenReturn("msg-123");

        pushChannel.addStatusListener(mockListener);
        pushChannel.send(notification);

        verify(mockListener, atLeastOnce()).onSuccess(eq(notification.getId()), any(NotificationResult.class));
    }

    @Test
    void testRemoveStatusListener_NoNotifications() throws Exception {
        PushNotification notification = PushNotification.builder()
                .recipient("validtoken123")
                .title("Test Title")
                .content("Test Content")
                .build();

        when(pushProvider.isConfigured()).thenReturn(true);
        when(pushProvider.send(any())).thenReturn("msg-123");

        pushChannel.addStatusListener(mockListener);
        pushChannel.removeStatusListener(mockListener);
        pushChannel.send(notification);

        verify(mockListener, never()).onSuccess(any(), any());
        verify(mockListener, never()).onFailure(any(), any());
    }
}
