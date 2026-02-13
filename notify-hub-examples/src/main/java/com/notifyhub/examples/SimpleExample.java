package com.notifyhub.examples;

import com.notifyhub.service.*;
import com.notifyhub.model.*;
import com.notifyhub.exception.*;
import com.notifyhub.policy.*;
import com.notifyhub.email.EmailChannel;
import com.notifyhub.email.EmailNotification;
import com.notifyhub.email.provider.SendGridProvider;
import com.notifyhub.sms.SmsChannel;
import com.notifyhub.sms.SmsNotification;
import com.notifyhub.sms.provider.TwilioProvider;
import com.notifyhub.push.PushChannel;
import com.notifyhub.push.PushNotification;
import com.notifyhub.push.provider.FirebaseProvider;
import com.notifyhub.slack.SlackChannel;
import com.notifyhub.slack.SlackNotification;
import com.notifyhub.slack.provider.SlackApiProvider;

import java.util.List;

/**
 * Ejemplo simple de uso de la librería de notificaciones.
 */
public class SimpleExample {

        public static void main(String[] args) {
                System.out.println("=== Simple Notification Example ===\n");

                // Configurar proveedores
                SendGridProvider sendGridProvider = new SendGridProvider(
                                "SG.simulated_api_key_12345",
                                "noreply@example.com",
                                "Notifications Service");

                TwilioProvider twilioProvider = new TwilioProvider(
                                "ACsimulated_account_sid",
                                "simulated_auth_token",
                                "+1234567890");

                FirebaseProvider firebaseProvider = new FirebaseProvider(
                                "AAAAsimulated_server_key",
                                "my-project-id");

                SlackApiProvider slackProvider = new SlackApiProvider(
                                "xoxb-simulated_bot_token_12345",
                                "#general");

                // Crear canales
                EmailChannel emailChannel = new EmailChannel(sendGridProvider);
                SmsChannel smsChannel = new SmsChannel(twilioProvider);
                PushChannel pushChannel = new PushChannel(firebaseProvider);
                SlackChannel slackChannel = new SlackChannel(slackProvider);

                // Configurar servicio de notificaciones
                // Para envíos síncronos NO se requiere try-with-resources
                NotificationService notificationService = NotificationService.builder()
                                .channel(ChannelType.EMAIL, emailChannel)
                                .channel(ChannelType.SMS, smsChannel)
                                .channel(ChannelType.PUSH, pushChannel)
                                .channel(ChannelType.SLACK, slackChannel)
                                .enableRetries(true)
                                .defaultRetryPolicy(RetryPolicy.exponentialBackoff(3, java.time.Duration.ofSeconds(1)))
                                .build();

                try {
                        // Ejemplo 1: Enviar email
                        System.out.println("1. Sending email...");
                        EmailNotification email = EmailNotification.builder()
                                        .to(List.of("user@example.com"))
                                        .subject("Welcome!")
                                        .content("Welcome to our service!")
                                        .build();

                        NotificationResult emailResult = notificationService.send(ChannelType.EMAIL, email);
                        System.out.println(
                                        "Email result: " + emailResult.isSuccess() + " - " + emailResult.getMessage());

                        // Ejemplo 2: Enviar SMS
                        System.out.println("\n2. Sending SMS...");
                        SmsNotification sms = SmsNotification.builder()
                                        .recipient("+1234567890")
                                        .content("Your verification code is 123456")
                                        .build();

                        NotificationResult smsResult = notificationService.send(ChannelType.SMS, sms);
                        System.out.println("SMS result: " + smsResult.isSuccess() + " - " + smsResult.getMessage());

                        // Ejemplo 3: Enviar Push
                        System.out.println("\n3. Sending Push notification...");
                        PushNotification push = PushNotification.builder()
                                        .recipient("a".repeat(150)) // Simulated FCM token
                                        .title("New Message")
                                        .content("You have a new message")
                                        .build();

                        NotificationResult pushResult = notificationService.send(ChannelType.PUSH, push);
                        System.out.println("Push result: " + pushResult.isSuccess() + " - " + pushResult.getMessage());

                        // Ejemplo 4: Enviar mensaje a Slack
                        System.out.println("\n4. Sending Slack message...");
                        SlackNotification slack = SlackNotification.builder()
                                        .recipient("#general")
                                        .content("Hello from notifications library!")
                                        .build();

                        NotificationResult slackResult = notificationService.send(ChannelType.SLACK, slack);
                        System.out.println(
                                        "Slack result: " + slackResult.isSuccess() + " - " + slackResult.getMessage());

                } catch (NotificationException e) {
                        System.err.println("Error: " + e.getMessage());
                }

                System.out.println("\n=== Example completed ===");
        }
}
