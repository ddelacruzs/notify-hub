package com.notifyhub.sms;

import com.notifyhub.api.NotificationStatusListener;
import com.notifyhub.model.*;
import com.notifyhub.exception.*;
import com.notifyhub.sms.provider.SmsProvider;
import com.notifyhub.sms.provider.SmsProviderException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class SmsChannelTest {
    
    @Mock
    private SmsProvider smsProvider;

    @Mock
    private NotificationStatusListener mockListener;

    private SmsChannel smsChannel;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        smsChannel = new SmsChannel(smsProvider);
    }
    
    @Test
    void testSend_Success() throws Exception {
        SmsNotification notification = SmsNotification.builder()
                .recipient("+1234567890")
                .content("Test SMS")
                .build();
        
        when(smsProvider.isConfigured()).thenReturn(true);
        when(smsProvider.send(any())).thenReturn("SM123456");
        
        NotificationResult result = smsChannel.send(notification);
        
        assertTrue(result.isSuccess());
        verify(smsProvider, times(1)).send(notification);
    }
    
    @Test
    void testSend_InvalidPhone() throws Exception {
        SmsNotification notification = SmsNotification.builder()
                .recipient("123")
                .content("Test SMS")
                .build();
        
        assertThrows(NotificationValidationException.class, 
                () -> smsChannel.send(notification));
        verify(smsProvider, never()).send(any());
    }
    
    @Test
    void testSend_ContentTooLong() {
        SmsNotification notification = SmsNotification.builder()
                .recipient("+1234567890")
                .content("x".repeat(161))
                .build();

        assertThrows(NotificationValidationException.class,
                () -> smsChannel.send(notification));
    }

    // ========== Async/Batch ==========

    @Test
    void testSendAsync_Success() {
        SmsNotification notification = SmsNotification.builder()
                .recipient("+1234567890")
                .content("Test SMS")
                .build();

        when(smsProvider.isConfigured()).thenReturn(true);
        when(smsProvider.send(any())).thenReturn("SM123456");

        CompletableFuture<NotificationResult> future = smsChannel.sendAsync(notification);
        NotificationResult result = future.join();

        assertTrue(result.isSuccess());
        verify(smsProvider, times(1)).send(notification);
    }

    @Test
    void testSendAsync_InvalidPhone() {
        SmsNotification notification = SmsNotification.builder()
                .recipient("123")
                .content("Test SMS")
                .build();

        CompletableFuture<NotificationResult> future = smsChannel.sendAsync(notification);
        NotificationResult result = future.join();

        assertFalse(result.isSuccess());
        assertEquals("VALIDATION_ERROR", result.getErrorCode());
        verify(smsProvider, never()).send(any());
    }

    @Test
    void testSendBatch_MultipleNotifications() {
        SmsNotification notification1 = SmsNotification.builder()
                .recipient("+1234567890")
                .content("SMS 1")
                .build();

        SmsNotification notification2 = SmsNotification.builder()
                .recipient("+5987654321")
                .content("SMS 2")
                .build();

        when(smsProvider.isConfigured()).thenReturn(true);
        when(smsProvider.send(any())).thenReturn("SM123");

        CompletableFuture<BatchNotificationResult> future = smsChannel.sendBatch(notification1, notification2);
        BatchNotificationResult result = future.join();

        assertEquals(2, result.getTotalCount());
        assertEquals(2, result.getSuccessCount());
        assertEquals(0, result.getFailureCount());
    }

    @Test
    void testSendBatch_MixedValidInvalid() {
        SmsNotification validNotification = SmsNotification.builder()
                .recipient("+1234567890")
                .content("Valid SMS")
                .build();

        SmsNotification invalidNotification = SmsNotification.builder()
                .recipient("123")  // Invalid phone
                .content("Invalid SMS")
                .build();

        when(smsProvider.isConfigured()).thenReturn(true);
        when(smsProvider.send(any())).thenReturn("SM123");

        CompletableFuture<BatchNotificationResult> future = smsChannel.sendBatch(validNotification, invalidNotification);
        BatchNotificationResult result = future.join();

        assertEquals(2, result.getTotalCount());
        assertEquals(1, result.getSuccessCount());
        assertEquals(1, result.getFailureCount());
    }

    @Test
    void testSendBatch_Empty() {
        CompletableFuture<BatchNotificationResult> future = smsChannel.sendBatch();
        BatchNotificationResult result = future.join();

        assertEquals(0, result.getTotalCount());
        assertEquals(0, result.getSuccessCount());
        assertEquals(0, result.getFailureCount());
    }

    // ========== Validación completa ==========

    @Test
    void testSend_NullRecipient() {
        SmsNotification notification = SmsNotification.builder()
                .recipient(null)
                .content("Test SMS")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> smsChannel.send(notification));
        verify(smsProvider, never()).send(any());
    }

    @Test
    void testSend_EmptyRecipient() {
        SmsNotification notification = SmsNotification.builder()
                .recipient("")
                .content("Test SMS")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> smsChannel.send(notification));
        verify(smsProvider, never()).send(any());
    }

    @Test
    void testSend_NullContent() {
        SmsNotification notification = SmsNotification.builder()
                .recipient("+1234567890")
                .content(null)
                .build();

        assertThrows(NotificationValidationException.class,
                () -> smsChannel.send(notification));
        verify(smsProvider, never()).send(any());
    }

    @Test
    void testSend_EmptyContent() {
        SmsNotification notification = SmsNotification.builder()
                .recipient("+1234567890")
                .content("")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> smsChannel.send(notification));
        verify(smsProvider, never()).send(any());
    }

    @Test
    void testSend_ContentExactlyAtLimit() throws Exception {
        SmsNotification notification = SmsNotification.builder()
                .recipient("+1234567890")
                .content("x".repeat(160))  // Exactamente en el límite
                .build();

        when(smsProvider.isConfigured()).thenReturn(true);
        when(smsProvider.send(any())).thenReturn("SM123");

        NotificationResult result = smsChannel.send(notification);

        assertTrue(result.isSuccess());
        verify(smsProvider, times(1)).send(notification);
    }

    // ========== Provider exceptions ==========

    @Test
    void testSend_ProviderException() throws Exception {
        SmsNotification notification = SmsNotification.builder()
                .recipient("+1234567890")
                .content("Test SMS")
                .build();

        when(smsProvider.isConfigured()).thenReturn(true);
        when(smsProvider.send(any())).thenThrow(new SmsProviderException("Provider error"));

        assertThrows(NotificationSendException.class,
                () -> smsChannel.send(notification));
    }

    @Test
    void testSend_ProviderNotConfigured() {
        SmsNotification notification = SmsNotification.builder()
                .recipient("+1234567890")
                .content("Test SMS")
                .build();

        when(smsProvider.isConfigured()).thenReturn(false);

        assertThrows(NotificationSendException.class,
                () -> smsChannel.send(notification));
        verify(smsProvider, never()).send(any());
    }

    // ========== Listeners ==========

    @Test
    void testAddStatusListener_OnSuccess() throws Exception {
        SmsNotification notification = SmsNotification.builder()
                .recipient("+1234567890")
                .content("Test SMS")
                .build();

        when(smsProvider.isConfigured()).thenReturn(true);
        when(smsProvider.send(any())).thenReturn("SM123");

        smsChannel.addStatusListener(mockListener);
        smsChannel.send(notification);

        verify(mockListener, atLeastOnce()).onSuccess(eq(notification.getId()), any(NotificationResult.class));
    }

    @Test
    void testAddStatusListener_OnFailure() throws Exception {
        SmsNotification notification = SmsNotification.builder()
                .recipient("+1234567890")
                .content("Test SMS")
                .build();

        when(smsProvider.isConfigured()).thenReturn(true);
        when(smsProvider.send(any())).thenThrow(new SmsProviderException("Error"));

        smsChannel.addStatusListener(mockListener);

        assertThrows(NotificationSendException.class,
                () -> smsChannel.send(notification));

        verify(mockListener, atLeastOnce()).onFailure(eq(notification.getId()), any(NotificationResult.class));
    }

    @Test
    void testRemoveStatusListener() throws Exception {
        SmsNotification notification = SmsNotification.builder()
                .recipient("+1234567890")
                .content("Test SMS")
                .build();

        when(smsProvider.isConfigured()).thenReturn(true);
        when(smsProvider.send(any())).thenReturn("SM123");

        smsChannel.addStatusListener(mockListener);
        smsChannel.removeStatusListener(mockListener);
        smsChannel.send(notification);

        verify(mockListener, never()).onSuccess(any(), any());
        verify(mockListener, never()).onFailure(any(), any());
    }
}
