package com.notifyhub.template;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Sistema simple de templates para mensajes.
 * Soporta placeholders en formato {{variable}}.
 */
public class MessageTemplate {
    
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{\\{([^}]+)\\}\\}");
    
    private final String template;
    
    public MessageTemplate(String template) {
        if (template == null || template.isBlank()) {
            throw new IllegalArgumentException("Template cannot be null or empty");
        }
        this.template = template;
    }
    
    /**
     * Renderiza el template reemplazando los placeholders con los valores proporcionados.
     * @param variables Mapa de variables para reemplazar
     * @return Mensaje renderizado
     */
    public String render(Map<String, Object> variables) {
        if (variables == null || variables.isEmpty()) {
            return template;
        }
        
        String result = template;
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(template);
        
        while (matcher.find()) {
            String placeholder = matcher.group(0);
            String variableName = matcher.group(1).trim();
            
            Object value = variables.get(variableName);
            String replacement = value != null ? value.toString() : placeholder;
            
            result = result.replace(placeholder, replacement);
        }
        
        return result;
    }
    
    /**
     * Obtiene el template original.
     * @return Template sin renderizar
     */
    public String getTemplate() {
        return template;
    }
}
