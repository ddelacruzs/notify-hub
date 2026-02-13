package com.notifyhub.service;

import com.notifyhub.api.Notification;
import com.notifyhub.api.NotificationChannel;
import com.notifyhub.api.NotificationStatusListener;
import com.notifyhub.channel.AbstractNotificationChannel;
import com.notifyhub.exception.NotificationValidationException;
import com.notifyhub.model.ChannelType;
import com.notifyhub.model.NotificationResult;
import com.notifyhub.policy.RetryPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class NotificationServiceTest {

    @Mock
    private NotificationChannel mockChannel;

    @Mock
    private Notification mockNotification;

    @Mock
    private NotificationStatusListener mockListener;

    private NotificationService service;
    private TestAbstractChannel testAbstractChannel;

    private static class TestAbstractChannel extends AbstractNotificationChannel {
        private NotificationResult resultToReturn;

        public TestAbstractChannel(NotificationResult resultToReturn) {
            super(ChannelType.EMAIL);
            this.resultToReturn = resultToReturn;
        }

        @Override
        protected void validateNotification(Notification notification) {
            // No validación en test
        }

        @Override
        protected NotificationResult doSend(Notification notification) {
            return resultToReturn;
        }

        @Override
        public boolean isConfigured() {
            return true;
        }

    }

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        testAbstractChannel = new TestAbstractChannel(
                NotificationResult.success("test-123", "msg-456"));
    }

    // ========== Grupo 1: Obtención de canales ==========

    @Test
    void testSendWithRegisteredAndConfiguredChannel() {
        when(mockChannel.isConfigured()).thenReturn(true);
        when(mockNotification.getId()).thenReturn("test-123");
        when(mockChannel.send(any())).thenReturn(NotificationResult.success("test-123", "msg-456"));

        service = NotificationService.builder()
                .channel(ChannelType.EMAIL, mockChannel)
                .enableRetries(false)
                .build();

        NotificationResult result = service.send(ChannelType.EMAIL, mockNotification);

        assertTrue(result.isSuccess());
        verify(mockChannel, times(1)).send(mockNotification);
    }

    @Test
    void testSendWithUnregisteredChannel() {
        service = NotificationService.builder()
                .enableRetries(false)
                .build();

        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                service.send(ChannelType.EMAIL, mockNotification));

        assertTrue(exception.getMessage().contains("Channel not configured"));
    }

    @Test
    void testSendWithUnconfiguredChannel() {
        when(mockChannel.isConfigured()).thenReturn(false);

        service = NotificationService.builder()
                .channel(ChannelType.EMAIL, mockChannel)
                .enableRetries(false)
                .build();

        Exception exception = assertThrows(IllegalStateException.class, () ->
                service.send(ChannelType.EMAIL, mockNotification));

        assertTrue(exception.getMessage().contains("not properly configured"));
        verify(mockChannel, never()).send(any());
    }

    // ========== Grupo 2: Comportamiento con enableRetries ==========

    @Test
    void testSendWithRetriesEnabled() {
        when(mockChannel.isConfigured()).thenReturn(true);
        when(mockNotification.getId()).thenReturn("test-123");
        when(mockChannel.send(any())).thenReturn(NotificationResult.success("test-123", "msg-456"));

        RetryPolicy customPolicy = RetryPolicy.fixedDelay(3, Duration.ofMillis(10));
        service = NotificationService.builder()
                .channel(ChannelType.EMAIL, mockChannel)
                .enableRetries(true)
                .defaultRetryPolicy(customPolicy)
                .build();

        NotificationResult result = service.send(ChannelType.EMAIL, mockNotification);

        assertTrue(result.isSuccess());
        verify(mockChannel, times(1)).send(mockNotification);
    }

    @Test
    void testSendWithRetriesDisabled() {
        when(mockChannel.isConfigured()).thenReturn(true);
        when(mockNotification.getId()).thenReturn("test-123");
        when(mockChannel.send(any())).thenReturn(NotificationResult.success("test-123", "msg-456"));

        service = NotificationService.builder()
                .channel(ChannelType.EMAIL, mockChannel)
                .enableRetries(false)
                .build();

        NotificationResult result = service.send(ChannelType.EMAIL, mockNotification);

        assertTrue(result.isSuccess());
        verify(mockChannel, times(1)).send(mockNotification);
    }

    @Test
    void testDefaultRetryPolicyIsApplied() {
        service = NotificationService.builder()
                .channel(ChannelType.EMAIL, mockChannel)
                .enableRetries(true)
                .build();

        assertNotNull(service.getDefaultRetryPolicy());
        assertEquals(3, service.getDefaultRetryPolicy().getMaxAttempts());
        assertTrue(service.isEnableRetries());
    }

    // ========== Grupo 3: Envío síncrono ==========

    @Test
    void testSendReturnsSuccessfulResult() {
        when(mockChannel.isConfigured()).thenReturn(true);
        when(mockNotification.getId()).thenReturn("test-123");
        NotificationResult expectedResult = NotificationResult.success("test-123", "msg-456");
        when(mockChannel.send(any())).thenReturn(expectedResult);

        service = NotificationService.builder()
                .channel(ChannelType.EMAIL, mockChannel)
                .enableRetries(false)
                .build();

        NotificationResult result = service.send(ChannelType.EMAIL, mockNotification);

        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals("test-123", result.getNotificationId());
        assertEquals("msg-456", result.getMessage());
    }

    @Test
    void testSendPropagatesException() {
        when(mockChannel.isConfigured()).thenReturn(true);
        when(mockChannel.send(any())).thenThrow(
                new NotificationValidationException("Invalid notification"));

        service = NotificationService.builder()
                .channel(ChannelType.EMAIL, mockChannel)
                .enableRetries(false)
                .build();

        assertThrows(NotificationValidationException.class, () ->
                service.send(ChannelType.EMAIL, mockNotification));
    }

    // ========== Grupo 4: Listener management ==========

    @Test
    void testAddStatusListenerToAbstractChannel() {
        when(mockNotification.getId()).thenReturn("test-123");

        service = NotificationService.builder()
                .channel(ChannelType.EMAIL, testAbstractChannel)
                .enableRetries(false)
                .build();

        service.addStatusListener(ChannelType.EMAIL, mockListener);

        service.send(ChannelType.EMAIL, mockNotification);

        verify(mockListener, atLeastOnce()).onSuccess(eq("test-123"), any(NotificationResult.class));
    }

    @Test
    void testAddStatusListenerToNonAbstractChannel() {
        when(mockChannel.isConfigured()).thenReturn(true);

        service = NotificationService.builder()
                .channel(ChannelType.EMAIL, mockChannel)
                .enableRetries(false)
                .build();

        assertDoesNotThrow(() ->
                service.addStatusListener(ChannelType.EMAIL, mockListener));
    }

    @Test
    void testAddStatusListenerWithNullListener() {
        service = NotificationService.builder()
                .channel(ChannelType.EMAIL, testAbstractChannel)
                .enableRetries(false)
                .build();

        assertDoesNotThrow(() ->
                service.addStatusListener(ChannelType.EMAIL, null));
    }
}
