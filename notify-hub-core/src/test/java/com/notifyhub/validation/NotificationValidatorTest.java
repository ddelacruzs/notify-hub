package com.notifyhub.validation;

import org.junit.jupiter.api.Test;

import com.notifyhub.exception.NotificationValidationException;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NotificationValidatorTest {
    
    @Test
    void testValidatePhone_ValidPhone() {
        assertDoesNotThrow(() -> NotificationValidator.validatePhone("+1234567890"));
        assertDoesNotThrow(() -> NotificationValidator.validatePhone("+1-555-123-4567"));
    }
    
    @Test
    void testValidatePhone_InvalidPhone() {
        assertThrows(NotificationValidationException.class, 
                () -> NotificationValidator.validatePhone("123"));
        assertThrows(NotificationValidationException.class, 
                () -> NotificationValidator.validatePhone(null));
    }
    
    @Test
    void testValidatePushToken_ValidToken() {
        assertDoesNotThrow(() -> NotificationValidator.validatePushToken(
                "a" + "b".repeat(50)));
    }
    
    @Test
    void testValidatePushToken_InvalidToken() {
        assertThrows(NotificationValidationException.class, 
                () -> NotificationValidator.validatePushToken("short"));
        assertThrows(NotificationValidationException.class, 
                () -> NotificationValidator.validatePushToken(null));
    }
    
    @Test
    void testValidateContent_ValidContent() {
        assertDoesNotThrow(() -> NotificationValidator.validateContent("Hello World"));
    }
    
    @Test
    void testValidateContent_InvalidContent() {
        assertThrows(NotificationValidationException.class, 
                () -> NotificationValidator.validateContent(null));
        assertThrows(NotificationValidationException.class, 
                () -> NotificationValidator.validateContent(""));
    }

    @Test
    void testValidateEmails_ValidList() {
        assertDoesNotThrow(() -> NotificationValidator.validateEmails(
                List.of("a@x.com", "b@y.co"), "TO"));
        assertDoesNotThrow(() -> NotificationValidator.validateEmails(
                List.of("test@example.com"), "TO"));
        assertDoesNotThrow(() -> NotificationValidator.validateEmails(
                List.of("user.name@domain.co.uk"), "TO"));
        assertDoesNotThrow(() -> NotificationValidator.validateEmails(null, "CC"));
        assertDoesNotThrow(() -> NotificationValidator.validateEmails(List.of(), "BCC"));
    }

    @Test
    void testValidateEmails_InvalidEmailInList() {
        assertThrows(NotificationValidationException.class,
                () -> NotificationValidator.validateEmails(List.of("good@x.com", "bad"), "TO"));
        assertThrows(NotificationValidationException.class,
                () -> NotificationValidator.validateEmails(List.of("invalid-email"), "TO"));
        assertThrows(NotificationValidationException.class,
                () -> NotificationValidator.validateEmails(List.of(""), "TO"));
        assertThrows(NotificationValidationException.class,
                () -> NotificationValidator.validateEmails(Arrays.asList((String) null), "TO"));
    }
}
