package com.notifyhub.slack;

import com.notifyhub.api.NotificationStatusListener;
import com.notifyhub.exception.NotificationSendException;
import com.notifyhub.exception.NotificationValidationException;
import com.notifyhub.model.BatchNotificationResult;
import com.notifyhub.model.NotificationResult;
import com.notifyhub.slack.provider.SlackProvider;
import com.notifyhub.slack.provider.SlackProviderException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SlackChannelTest {

    @Mock
    private SlackProvider slackProvider;

    @Mock
    private NotificationStatusListener mockListener;

    private SlackChannel slackChannel;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        slackChannel = new SlackChannel(slackProvider);
    }

    @Test
    void testSend_Success() throws Exception {
        SlackNotification notification = SlackNotification.builder()
                .recipient("#general")
                .content("Test message")
                .build();

        when(slackProvider.isConfigured()).thenReturn(true);
        when(slackProvider.send(any())).thenReturn("1234567890.123456");

        NotificationResult result = slackChannel.send(notification);

        assertTrue(result.isSuccess());
        assertEquals(notification.getId(), result.getNotificationId());
        verify(slackProvider, times(1)).send(notification);
    }

    @Test
    void testSend_InvalidChannel() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("invalid-channel")
                .content("Test message")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> slackChannel.send(notification));
        verify(slackProvider, never()).send(any());
    }

    @Test
    void testSend_EmptyRecipient() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("")
                .content("Test message")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> slackChannel.send(notification));
    }

    @Test
    void testSend_ValidChannelFormats() throws Exception {
        when(slackProvider.isConfigured()).thenReturn(true);
        when(slackProvider.send(any())).thenReturn("1234567890.123456");

        // Canal público con #
        SlackNotification channelNotification = SlackNotification.builder()
                .recipient("#general")
                .content("Test")
                .build();
        assertDoesNotThrow(() -> slackChannel.send(channelNotification));

        // Usuario con @
        SlackNotification userNotification = SlackNotification.builder()
                .recipient("@username")
                .content("Test")
                .build();
        assertDoesNotThrow(() -> slackChannel.send(userNotification));

        // Channel ID
        SlackNotification channelIdNotification = SlackNotification.builder()
                .recipient("C1234567890")
                .content("Test")
                .build();
        assertDoesNotThrow(() -> slackChannel.send(channelIdNotification));

        // User ID
        SlackNotification userIdNotification = SlackNotification.builder()
                .recipient("U1234567890")
                .content("Test")
                .build();
        assertDoesNotThrow(() -> slackChannel.send(userIdNotification));
    }

    @Test
    void testSend_ProviderException() throws Exception {
        SlackNotification notification = SlackNotification.builder()
                .recipient("#general")
                .content("Test message")
                .build();

        when(slackProvider.isConfigured()).thenReturn(true);
        when(slackProvider.send(any())).thenThrow(
                new SlackProviderException("Provider error"));

        assertThrows(NotificationSendException.class,
                () -> slackChannel.send(notification));
    }

    @Test
    void testSendAsync() throws Exception {
        SlackNotification notification = SlackNotification.builder()
                .recipient("#general")
                .content("Test message")
                .build();

        when(slackProvider.isConfigured()).thenReturn(true);
        when(slackProvider.send(any())).thenReturn("1234567890.123456");

        CompletableFuture<NotificationResult> future = slackChannel.sendAsync(notification);
        NotificationResult result = future.join();

        assertTrue(result.isSuccess());
    }

    // ========== Batch ==========

    @Test
    void testSendBatch_MultipleNotifications() {
        SlackNotification notification1 = SlackNotification.builder()
                .recipient("#general")
                .content("Message 1")
                .build();

        SlackNotification notification2 = SlackNotification.builder()
                .recipient("@user")
                .content("Message 2")
                .build();

        when(slackProvider.isConfigured()).thenReturn(true);
        when(slackProvider.send(any())).thenReturn("1234567890.123456");

        CompletableFuture<BatchNotificationResult> future = slackChannel.sendBatch(notification1, notification2);
        BatchNotificationResult result = future.join();

        assertEquals(2, result.getTotalCount());
        assertEquals(2, result.getSuccessCount());
        assertEquals(0, result.getFailureCount());
    }

    @Test
    void testSendBatch_MixedValidInvalid() {
        SlackNotification validNotification = SlackNotification.builder()
                .recipient("#general")
                .content("Valid message")
                .build();

        SlackNotification invalidNotification = SlackNotification.builder()
                .recipient("invalid")  // No #, @, C, or U prefix
                .content("Invalid message")
                .build();

        when(slackProvider.isConfigured()).thenReturn(true);
        when(slackProvider.send(any())).thenReturn("1234567890.123456");

        CompletableFuture<BatchNotificationResult> future = slackChannel.sendBatch(validNotification, invalidNotification);
        BatchNotificationResult result = future.join();

        assertEquals(2, result.getTotalCount());
        assertEquals(1, result.getSuccessCount());
        assertEquals(1, result.getFailureCount());
    }

    @Test
    void testSendBatch_Empty() {
        CompletableFuture<BatchNotificationResult> future = slackChannel.sendBatch();
        BatchNotificationResult result = future.join();

        assertEquals(0, result.getTotalCount());
        assertEquals(0, result.getSuccessCount());
        assertEquals(0, result.getFailureCount());
    }

    // ========== Async con errores ==========

    @Test
    void testSendAsync_WithValidationError() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("invalid")  // No #, @, C, or U prefix
                .content("Test message")
                .build();

        CompletableFuture<NotificationResult> future = slackChannel.sendAsync(notification);
        NotificationResult result = future.join();

        assertFalse(result.isSuccess());
        assertEquals("VALIDATION_ERROR", result.getErrorCode());
        verify(slackProvider, never()).send(any());
    }

    @Test
    void testSendAsync_WithProviderException() throws Exception {
        SlackNotification notification = SlackNotification.builder()
                .recipient("#general")
                .content("Test message")
                .build();

        when(slackProvider.isConfigured()).thenReturn(true);
        when(slackProvider.send(any())).thenThrow(new SlackProviderException("Provider error"));

        CompletableFuture<NotificationResult> future = slackChannel.sendAsync(notification);
        NotificationResult result = future.join();

        assertFalse(result.isSuccess());
        assertTrue(result.getErrorCode().contains("ERROR"));
    }

    // ========== Validación completa ==========

    @Test
    void testSend_NullRecipient() {
        SlackNotification notification = SlackNotification.builder()
                .recipient(null)
                .content("Test message")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> slackChannel.send(notification));
        verify(slackProvider, never()).send(any());
    }

    @Test
    void testSend_BlankRecipient() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("   ")  // Only spaces
                .content("Test message")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> slackChannel.send(notification));
        verify(slackProvider, never()).send(any());
    }

    @Test
    void testSend_NullContent() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("#general")
                .content(null)
                .build();

        assertThrows(NotificationValidationException.class,
                () -> slackChannel.send(notification));
        verify(slackProvider, never()).send(any());
    }

    @Test
    void testSend_EmptyContent() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("#general")
                .content("")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> slackChannel.send(notification));
        verify(slackProvider, never()).send(any());
    }

    // ========== Provider ==========

    @Test
    void testSend_ProviderNotConfigured() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("#general")
                .content("Test message")
                .build();

        when(slackProvider.isConfigured()).thenReturn(false);

        assertThrows(NotificationSendException.class,
                () -> slackChannel.send(notification));
        verify(slackProvider, never()).send(any());
    }

    // ========== Listeners ==========

    @Test
    void testAddStatusListener_OnBatch() {
        SlackNotification notification1 = SlackNotification.builder()
                .recipient("#general")
                .content("Message 1")
                .build();

        SlackNotification notification2 = SlackNotification.builder()
                .recipient("@user")
                .content("Message 2")
                .build();

        when(slackProvider.isConfigured()).thenReturn(true);
        when(slackProvider.send(any())).thenReturn("1234567890.123456");

        slackChannel.addStatusListener(mockListener);
        CompletableFuture<BatchNotificationResult> future = slackChannel.sendBatch(notification1, notification2);
        future.join();

        verify(mockListener, atLeast(2)).onSuccess(any(), any(NotificationResult.class));
    }

    @Test
    void testRemoveStatusListener_NoNotifications() throws Exception {
        SlackNotification notification = SlackNotification.builder()
                .recipient("#general")
                .content("Test message")
                .build();

        when(slackProvider.isConfigured()).thenReturn(true);
        when(slackProvider.send(any())).thenReturn("1234567890.123456");

        slackChannel.addStatusListener(mockListener);
        slackChannel.removeStatusListener(mockListener);
        slackChannel.send(notification);

        verify(mockListener, never()).onSuccess(any(), any());
        verify(mockListener, never()).onFailure(any(), any());
    }
}
