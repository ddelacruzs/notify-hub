package com.notifyhub.template;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MessageTemplateTest {
    
    @Test
    void testRender_SimplePlaceholder() {
        MessageTemplate template = new MessageTemplate("Hello {{name}}!");
        String result = template.render(Map.of("name", "John"));
        assertEquals("Hello John!", result);
    }
    
    @Test
    void testRender_MultiplePlaceholders() {
        MessageTemplate template = new MessageTemplate(
                "Hello {{name}}, your order {{orderId}} is ready!");
        String result = template.render(Map.of("name", "Jane", "orderId", "12345"));
        assertEquals("Hello Jane, your order 12345 is ready!", result);
    }
    
    @Test
    void testRender_MissingPlaceholder() {
        MessageTemplate template = new MessageTemplate("Hello {{name}}!");
        String result = template.render(Map.of("other", "value"));
        assertEquals("Hello {{name}}!", result);
    }
    
    @Test
    void testRender_NoPlaceholders() {
        MessageTemplate template = new MessageTemplate("Hello World!");
        String result = template.render(Map.of("name", "John"));
        assertEquals("Hello World!", result);
    }
    
    @Test
    void testConstructor_NullTemplate() {
        assertThrows(IllegalArgumentException.class, () -> new MessageTemplate(null));
        assertThrows(IllegalArgumentException.class, () -> new MessageTemplate(""));
    }
}
