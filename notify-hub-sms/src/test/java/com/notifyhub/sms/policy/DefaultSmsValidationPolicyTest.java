package com.notifyhub.sms.policy;

import com.notifyhub.sms.SmsNotification;
import com.notifyhub.exception.NotificationValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DefaultSmsValidationPolicyTest {

    private DefaultSmsValidationPolicy policy;

    @BeforeEach
    void setUp() {
        policy = DefaultSmsValidationPolicy.INSTANCE;
    }

    @Test
    void testValidate_Success() {
        SmsNotification notification = SmsNotification.builder()
                .recipient("+1234567890")
                .content("Valid SMS message")
                .build();

        assertDoesNotThrow(() -> policy.validate(notification));
    }

    @Test
    void testValidate_InvalidPhone() {
        SmsNotification notification = SmsNotification.builder()
                .recipient("123")
                .content("Test message")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> policy.validate(notification));
    }

    @Test
    void testValidate_NullPhone() {
        SmsNotification notification = SmsNotification.builder()
                .recipient(null)
                .content("Test message")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> policy.validate(notification));
    }

    @Test
    void testValidate_EmptyPhone() {
        SmsNotification notification = SmsNotification.builder()
                .recipient("")
                .content("Test message")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> policy.validate(notification));
    }

    @Test
    void testValidate_NullContent() {
        SmsNotification notification = SmsNotification.builder()
                .recipient("+1234567890")
                .content(null)
                .build();

        assertThrows(NotificationValidationException.class,
                () -> policy.validate(notification));
    }

    @Test
    void testValidate_EmptyContent() {
        SmsNotification notification = SmsNotification.builder()
                .recipient("+1234567890")
                .content("")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> policy.validate(notification));
    }

    @Test
    void testValidate_ContentTooLong() {
        SmsNotification notification = SmsNotification.builder()
                .recipient("+1234567890")
                .content("x".repeat(161))
                .build();

        NotificationValidationException exception = assertThrows(
                NotificationValidationException.class,
                () -> policy.validate(notification));

        assertTrue(exception.getMessage().contains("160"));
    }

    @Test
    void testValidate_ContentAtMaxLength() {
        SmsNotification notification = SmsNotification.builder()
                .recipient("+1234567890")
                .content("x".repeat(160))
                .build();

        assertDoesNotThrow(() -> policy.validate(notification));
    }
}
