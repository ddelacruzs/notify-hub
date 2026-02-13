package com.notifyhub.validation;

import java.util.List;
import java.util.regex.Pattern;

import com.notifyhub.exception.NotificationValidationException;

/**
 * Validador de notificaciones.
 * Proporciona métodos para validar diferentes tipos de destinatarios.
 */
public class NotificationValidator {
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^\\+[1-9]\\d{9,14}$"
    );
    
    /**
     * Valida un número de teléfono en formato E.164.
     * Debe comenzar con + y tener entre 10 y 15 dígitos totales.
     * Ejemplos válidos: +593987654321, +15551234567
     * 
     * @param phone Teléfono a validar
     */
    public static void validatePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new NotificationValidationException("Phone number cannot be null or empty");
        }
        
        // Remover espacios y guiones para validación
        String cleanedPhone = phone.replaceAll("[\\s-]", "");
        
        if (!PHONE_PATTERN.matcher(cleanedPhone).matches()) {
            throw new NotificationValidationException("Invalid phone number format: " + phone);
        }
    }
    
    /**
     * Valida un token de push notification.
     * @param token Token a validar
     */
    public static void validatePushToken(String token) {
        if (token == null || token.isBlank()) {
            throw new NotificationValidationException("Push token cannot be null or empty");
        }
        
        if (token.length() < 10) {
            throw new NotificationValidationException("Push token is too short: " + token);
        }
    }
    
    /**
     * Valida que el contenido de la notificación no esté vacío.
     * @param content Contenido a validar
     */
    public static void validateContent(String content) {
        if (content == null || content.isBlank()) {
            throw new NotificationValidationException("Notification content cannot be null or empty");
        }
    }

    /**
     * Valida una lista de direcciones de email (puede ser null o vacía para CC/CCO).
     * @param emails Lista de emails a validar
     * @param fieldName Nombre del campo para mensajes de error (ej: "TO", "CC")
     */
    public static void validateEmails(List<String> emails, String fieldName) {
        if (emails == null) {
            return;
        }
        for (String email : emails) {
            if (email == null || email.isBlank()) {
                throw new NotificationValidationException(
                    (fieldName != null ? fieldName + ": " : "") + "Email address cannot be null or empty");
            }
            if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
                throw new NotificationValidationException(
                    (fieldName != null ? fieldName + ": " : "") + "Invalid email format: " + email);
            }
        }
    }
}
