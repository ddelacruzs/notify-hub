package com.notifyhub.examples;

import com.notifyhub.template.MessageTemplate;
import com.notifyhub.service.NotificationService;
import com.notifyhub.model.ChannelType;
import com.notifyhub.email.EmailChannel;
import com.notifyhub.email.EmailNotification;
import com.notifyhub.email.provider.SendGridProvider;

import java.util.List;
import java.util.Map;

/**
 * Ejemplo de uso de templates para notificaciones.
 */
public class TemplateExample {
    
    public static void main(String[] args) {
        System.out.println("=== Template Example ===\n");
        
        // Crear template
        MessageTemplate welcomeTemplate = new MessageTemplate(
                "Hello {{name}}, welcome to {{service}}! Your account has been created successfully."
        );
        
        MessageTemplate orderTemplate = new MessageTemplate(
                "Hi {{customerName}}, your order #{{orderId}} for {{amount}} has been confirmed. " +
                "It will be delivered to {{address}}."
        );
        
        // Renderizar templates
        String welcomeMessage = welcomeTemplate.render(Map.of(
                "name", "John Doe",
                "service", "MyApp"
        ));
        
        String orderMessage = orderTemplate.render(Map.of(
                "customerName", "Jane Smith",
                "orderId", "ORD-12345",
                "amount", "$99.99",
                "address", "123 Main St, City"
        ));
        
        System.out.println("Welcome message: " + welcomeMessage);
        System.out.println("\nOrder message: " + orderMessage);
        
        // Usar template en notificación
        SendGridProvider sendGridProvider = new SendGridProvider(
                "SG.simulated_api_key_12345",
                "noreply@example.com",
                "Notifications Service"
        );
        
        EmailChannel emailChannel = new EmailChannel(sendGridProvider);

        // Crear servicio (no requiere try-with-resources para envíos síncronos)
        NotificationService notificationService = NotificationService.builder()
                .channel(ChannelType.EMAIL, emailChannel)
                .build();

        try {
            EmailNotification email = EmailNotification.builder()
                    .to(List.of("customer@example.com"))
                    .subject("Order Confirmation")
                    .content(orderMessage)
                    .build();

            var result = notificationService.send(ChannelType.EMAIL, email);
            System.out.println("\nEmail sent: " + result.isSuccess());

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }

        System.out.println("\n=== Example completed ===");
    }
}
