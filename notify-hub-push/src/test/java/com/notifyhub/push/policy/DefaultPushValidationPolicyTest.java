package com.notifyhub.push.policy;

import com.notifyhub.push.PushNotification;
import com.notifyhub.exception.NotificationValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DefaultPushValidationPolicyTest {

    private DefaultPushValidationPolicy policy;

    @BeforeEach
    void setUp() {
        policy = DefaultPushValidationPolicy.INSTANCE;
    }

    @Test
    void testValidate_Success() {
        PushNotification notification = PushNotification.builder()
                .recipient("validtoken123")
                .title("Test Title")
                .content("Test Content")
                .build();

        assertDoesNotThrow(() -> policy.validate(notification));
    }

    @Test
    void testValidate_InvalidToken_TooShort() {
        PushNotification notification = PushNotification.builder()
                .recipient("short")
                .title("Test Title")
                .content("Test Content")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> policy.validate(notification));
    }

    @Test
    void testValidate_NullToken() {
        PushNotification notification = PushNotification.builder()
                .recipient(null)
                .title("Test Title")
                .content("Test Content")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> policy.validate(notification));
    }

    @Test
    void testValidate_EmptyToken() {
        PushNotification notification = PushNotification.builder()
                .recipient("")
                .title("Test Title")
                .content("Test Content")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> policy.validate(notification));
    }

    @Test
    void testValidate_NullContent() {
        PushNotification notification = PushNotification.builder()
                .recipient("validtoken123")
                .title("Test Title")
                .content(null)
                .build();

        assertThrows(NotificationValidationException.class,
                () -> policy.validate(notification));
    }

    @Test
    void testValidate_EmptyContent() {
        PushNotification notification = PushNotification.builder()
                .recipient("validtoken123")
                .title("Test Title")
                .content("")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> policy.validate(notification));
    }

    @Test
    void testValidate_NullTitle() {
        PushNotification notification = PushNotification.builder()
                .recipient("validtoken123")
                .title(null)
                .content("Test Content")
                .build();

        NotificationValidationException exception = assertThrows(
                NotificationValidationException.class,
                () -> policy.validate(notification));

        assertTrue(exception.getMessage().toLowerCase().contains("title"));
    }

    @Test
    void testValidate_EmptyTitle() {
        PushNotification notification = PushNotification.builder()
                .recipient("validtoken123")
                .title("")
                .content("Test Content")
                .build();

        NotificationValidationException exception = assertThrows(
                NotificationValidationException.class,
                () -> policy.validate(notification));

        assertTrue(exception.getMessage().toLowerCase().contains("title"));
    }

    @Test
    void testValidate_BlankTitle() {
        PushNotification notification = PushNotification.builder()
                .recipient("validtoken123")
                .title("   ")
                .content("Test Content")
                .build();

        NotificationValidationException exception = assertThrows(
                NotificationValidationException.class,
                () -> policy.validate(notification));

        assertTrue(exception.getMessage().toLowerCase().contains("title"));
    }

    @Test
    void testValidate_TokenAtMinimumLength() {
        PushNotification notification = PushNotification.builder()
                .recipient("a".repeat(10))
                .title("Test Title")
                .content("Test Content")
                .build();

        assertDoesNotThrow(() -> policy.validate(notification));
    }
}
