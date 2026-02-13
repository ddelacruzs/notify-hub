package com.notifyhub.email;

import com.notifyhub.model.*;
import com.notifyhub.exception.*;
import com.notifyhub.email.provider.EmailProvider;
import com.notifyhub.email.provider.EmailProviderException;
import com.notifyhub.email.exception.RecipientLimitExceededException;
import com.notifyhub.email.exception.EmailSizeExceededException;
import com.notifyhub.email.policy.DefaultEmailValidationPolicy;
import com.notifyhub.email.policy.EmailContentSanitizer;
import com.notifyhub.email.policy.EmailValidationPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EmailChannelTest {

    @Mock
    private EmailProvider emailProvider;

    private EmailChannel emailChannel;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        emailChannel = new EmailChannel(emailProvider);
        when(emailProvider.getMaxRecipients()).thenReturn(100);
        when(emailProvider.getMaxEmailSizeBytes()).thenReturn(10 * 1024 * 1024L);
    }

    private EmailNotification baseNotification() {
        return EmailNotification.builder()
                .to(List.of("test@example.com"))
                .subject("Test Subject")
                .content("Test Content")
                .build();
    }

    @Test
    void testSend_Success() throws Exception {
        EmailNotification notification = baseNotification();
        when(emailProvider.isConfigured()).thenReturn(true);
        when(emailProvider.send(any())).thenReturn("msg-123");

        NotificationResult result = emailChannel.send(notification);

        assertTrue(result.isSuccess());
        assertEquals(notification.getId(), result.getNotificationId());
        ArgumentCaptor<EmailNotification> captor = ArgumentCaptor.forClass(EmailNotification.class);
        verify(emailProvider, times(1)).send(captor.capture());
        assertEquals(List.of("test@example.com"), captor.getValue().getTo());
        assertEquals("Test Content", captor.getValue().getContent());
    }

    @Test
    void testSend_MultipleToCcBcc() throws Exception {
        EmailNotification notification = EmailNotification.builder()
                .to(List.of("a@example.com", "b@example.com"))
                .cc(List.of("c@example.com"))
                .bcc(List.of("d@example.com"))
                .subject("Test")
                .content("Body")
                .build();
        when(emailProvider.isConfigured()).thenReturn(true);
        when(emailProvider.send(any())).thenReturn("msg-456");

        NotificationResult result = emailChannel.send(notification);

        assertTrue(result.isSuccess());
        ArgumentCaptor<EmailNotification> captor = ArgumentCaptor.forClass(EmailNotification.class);
        verify(emailProvider).send(captor.capture());
        assertEquals(2, captor.getValue().getTo().size());
        assertEquals(1, captor.getValue().getCc().size());
        assertEquals(1, captor.getValue().getBcc().size());
    }

    @Test
    void testSend_InvalidEmail() {
        EmailNotification notification = EmailNotification.builder()
                .to(List.of("invalid-email"))
                .subject("Test Subject")
                .content("Test Content")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> emailChannel.send(notification));
        verify(emailProvider, never()).send(any());
    }

    @Test
    void testSend_NoToRecipients() {
        EmailNotification notification = EmailNotification.builder()
                .to(List.of())
                .subject("Test")
                .content("Body")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> emailChannel.send(notification));
        verify(emailProvider, never()).send(any());
    }

    @Test
    void testSend_RecipientLimitExceeded() {
        when(emailProvider.getMaxRecipients()).thenReturn(2);
        EmailNotification notification = EmailNotification.builder()
                .to(List.of("a@x.com", "b@x.com", "c@x.com"))
                .subject("Test")
                .content("Body")
                .build();

        assertThrows(RecipientLimitExceededException.class,
                () -> emailChannel.send(notification));
        verify(emailProvider, never()).send(any());
    }

    @Test
    void testSend_EmailSizeExceeded() {
        when(emailProvider.getMaxEmailSizeBytes()).thenReturn(10L);
        EmailNotification notification = EmailNotification.builder()
                .to(List.of("a@x.com"))
                .subject("Test")
                .content("This content is longer than ten bytes")
                .build();

        assertThrows(EmailSizeExceededException.class,
                () -> emailChannel.send(notification));
        verify(emailProvider, never()).send(any());
    }

    @Test
    void testSend_HtmlSanitized() {
        EmailNotification notification = EmailNotification.builder()
                .to(List.of("test@example.com"))
                .subject("Test")
                .content("<p>Hello</p><script>alert(1)</script>")
                .contentType(EmailContentType.HTML)
                .build();
        when(emailProvider.isConfigured()).thenReturn(true);
        when(emailProvider.send(any())).thenReturn("msg-123");

        emailChannel.send(notification);

        ArgumentCaptor<EmailNotification> captor = ArgumentCaptor.forClass(EmailNotification.class);
        verify(emailProvider).send(captor.capture());
        String body = captor.getValue().getContent();
        assertTrue(body.contains("<p>Hello</p>"));
        assertFalse(body.contains("<script>"));
    }

    @Test
    void testSend_ProviderException() {
        EmailNotification notification = baseNotification();
        when(emailProvider.isConfigured()).thenReturn(true);
        when(emailProvider.send(any())).thenThrow(
                new EmailProviderException("Provider error"));

        assertThrows(NotificationSendException.class,
                () -> emailChannel.send(notification));
    }

    @Test
    void testSendAsync() {
        EmailNotification notification = baseNotification();
        when(emailProvider.isConfigured()).thenReturn(true);
        when(emailProvider.send(any())).thenReturn("msg-123");

        CompletableFuture<NotificationResult> future = emailChannel.sendAsync(notification);
        NotificationResult result = future.join();

        assertTrue(result.isSuccess());
    }

    @Test
    void testSend_withInjectedPolicies_usesCustomSanitizer() {
        EmailValidationPolicy validationPolicy = DefaultEmailValidationPolicy.INSTANCE;
        EmailContentSanitizer customSanitizer = n -> (n.getContent() != null ? n.getContent() : "") + "-sanitized";
        emailChannel = new EmailChannel(emailProvider, validationPolicy, customSanitizer);

        EmailNotification notification = baseNotification();
        when(emailProvider.isConfigured()).thenReturn(true);
        when(emailProvider.send(any())).thenReturn("msg-456");

        emailChannel.send(notification);

        ArgumentCaptor<EmailNotification> captor = ArgumentCaptor.forClass(EmailNotification.class);
        verify(emailProvider).send(captor.capture());
        assertEquals("Test Content-sanitized", captor.getValue().getContent());
    }
}
