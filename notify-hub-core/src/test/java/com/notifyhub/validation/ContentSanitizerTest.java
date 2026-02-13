package com.notifyhub.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ContentSanitizerTest {

    @Test
    void sanitizeHtml_removesScripts() {
        String input = "<p>Hello</p><script>alert(1)</script>";
        String out = ContentSanitizer.sanitizeHtml(input);
        assertTrue(out.contains("<p>Hello</p>"));
        assertFalse(out.contains("<script>"));
        assertFalse(out.contains("alert"));
    }

    @Test
    void sanitizeHtml_allowsSafeTags() {
        String input = "<b>Bold</b> and <i>italic</i>";
        String out = ContentSanitizer.sanitizeHtml(input);
        assertTrue(out.contains("<b>Bold</b>"));
        assertTrue(out.contains("<i>italic</i>"));
    }

    @Test
    void sanitizeHtml_nullReturnsEmpty() {
        assertEquals("", ContentSanitizer.sanitizeHtml(null));
    }

    @Test
    void sanitizePlainText_removesNullBytes() {
        String input = "hello\u0000world";
        assertEquals("helloworld", ContentSanitizer.sanitizePlainText(input));
    }

    @Test
    void sanitizePlainText_normalizesLineEndings() {
        assertEquals("a\nb", ContentSanitizer.sanitizePlainText("a\r\nb"));
        assertEquals("a\nb", ContentSanitizer.sanitizePlainText("a\rb"));
    }

    @Test
    void sanitizePlainText_nullReturnsEmpty() {
        assertEquals("", ContentSanitizer.sanitizePlainText(null));
    }
}
