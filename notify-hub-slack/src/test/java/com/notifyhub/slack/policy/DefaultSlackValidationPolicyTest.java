package com.notifyhub.slack.policy;

import com.notifyhub.slack.SlackNotification;
import com.notifyhub.exception.NotificationValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DefaultSlackValidationPolicyTest {

    private DefaultSlackValidationPolicy policy;

    @BeforeEach
    void setUp() {
        policy = DefaultSlackValidationPolicy.INSTANCE;
    }

    @Test
    void testValidate_Success_ChannelWithHash() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("#general")
                .content("Test message")
                .build();

        assertDoesNotThrow(() -> policy.validate(notification));
    }

    @Test
    void testValidate_Success_UserWithAt() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("@username")
                .content("Test message")
                .build();

        assertDoesNotThrow(() -> policy.validate(notification));
    }

    @Test
    void testValidate_Success_ChannelId() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("C1234567890")
                .content("Test message")
                .build();

        assertDoesNotThrow(() -> policy.validate(notification));
    }

    @Test
    void testValidate_Success_UserId() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("U1234567890")
                .content("Test message")
                .build();

        assertDoesNotThrow(() -> policy.validate(notification));
    }

    @Test
    void testValidate_InvalidRecipient_NoPrefix() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("invalid-channel")
                .content("Test message")
                .build();

        NotificationValidationException exception = assertThrows(
                NotificationValidationException.class,
                () -> policy.validate(notification));

        assertTrue(exception.getMessage().toLowerCase().contains("format"));
    }

    @Test
    void testValidate_NullRecipient() {
        SlackNotification notification = SlackNotification.builder()
                .recipient(null)
                .content("Test message")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> policy.validate(notification));
    }

    @Test
    void testValidate_EmptyRecipient() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("")
                .content("Test message")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> policy.validate(notification));
    }

    @Test
    void testValidate_BlankRecipient() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("   ")
                .content("Test message")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> policy.validate(notification));
    }

    @Test
    void testValidate_NullContent() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("#general")
                .content(null)
                .build();

        assertThrows(NotificationValidationException.class,
                () -> policy.validate(notification));
    }

    @Test
    void testValidate_EmptyContent() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("#general")
                .content("")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> policy.validate(notification));
    }

    @Test
    void testValidate_BlankContent() {
        SlackNotification notification = SlackNotification.builder()
                .recipient("#general")
                .content("   ")
                .build();

        assertThrows(NotificationValidationException.class,
                () -> policy.validate(notification));
    }
}
