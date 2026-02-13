# Notify Hub

Librería Java que permite el envío de notificaciones a través de múltiples canales y proveedores (Email, SMS, Push, Slack).

## Características

- ✅ **Multi-canal**: Soporta Email, SMS, Push y Slack Notifications
- ✅ **Extensible**: Permite agregar nuevos canales y proveedores
- ✅ **Asíncrono**: Soporte para envío asíncrono con `CompletableFuture`
- ✅ **Reintentos**: Números de reintentos configurables con backoff exponencial
- ✅ **Validación**: Validación por defecto de emails, teléfonos y tokens
- ✅ **Templates**: Template simple con placeholders
- ✅ **Estado**: Permite inyectar listeners para notificar estado de la notificación
- ✅ **Múltiples proveedores**: Permite implementar varios proveedores (SendGrid, Twilio, Firebase, etc.)

## Requisitos

- Java 21 o superior
- Maven 3.6+

## Instalación

### Maven

Agrega las dependencias necesarias a tu `pom.xml` según el canal que requieras:

```xml
<dependencies>
    <!-- Core (requerido) -->
    <dependency>
        <groupId>com.notifyhub</groupId>
        <artifactId>notify-hub-core</artifactId>
        <version>1.0.0</version>
    </dependency>
    
    <!-- Canales que necesites -->
    <dependency>
        <groupId>com.notifyhub</groupId>
        <artifactId>notify-hub-email</artifactId>
        <version>1.0.0</version>
    </dependency>
    
    <dependency>
        <groupId>com.notifyhub</groupId>
        <artifactId>notify-hub-sms</artifactId>
        <version>1.0.0</version>
    </dependency>
    
    <dependency>
        <groupId>com.notifyhub</groupId>
        <artifactId>notify-hub-push</artifactId>
        <version>1.0.0</version>
    </dependency>

    <dependency>
        <groupId>com.notifyhub</groupId>
        <artifactId>notify-hub-slack</artifactId>
        <version>1.0.0</version>
    </dependency>
</dependencies>
```

## Quick Start

### Ejemplo Básico - Envío Síncrono

```java
import com.notifyhub.model.*;
import com.notifyhub.service.*;
import com.notifyhub.email.*;
import com.notifyhub.email.provider.*;

// 1. Configurar proveedor
SendGridProvider sendGridProvider = new SendGridProvider(
    "SG.your_api_key",
    "noreply@example.com",
    "My App"
);

// 2. Crear canal
EmailChannel emailChannel = new EmailChannel(sendGridProvider);

// 3. Configurar servicio
NotificationService service = NotificationService.builder()
    .channel(ChannelType.EMAIL, emailChannel)
    .enableRetries(true)
    .build();

// 4. Enviar notificación de forma síncrona
EmailNotification email = EmailNotification.builder()
    .to(List.of("user@example.com"))
    .subject("Welcome!")
    .content("Welcome to our service!")
    .build();

NotificationResult result = service.send(ChannelType.EMAIL, email);
System.out.println("Success: " + result.isSuccess());
```

## Configuración

### Email con SendGrid

```java
SendGridProvider provider = new SendGridProvider(
    "SG.your_sendgrid_api_key",
    "from@example.com",
    "Sender Name"
);

EmailChannel emailChannel = new EmailChannel(provider);
```

### SMS con Twilio

```java
TwilioProvider provider = new TwilioProvider(
    "ACyour_account_sid",
    "your_auth_token",
    "+1234567890"  // Número de origen
);

SmsChannel smsChannel = new SmsChannel(provider);
```

### Push con Firebase

```java
FirebaseProvider provider = new FirebaseProvider(
    "AAAAserver_key",
    "your-project-id"
);

PushChannel pushChannel = new PushChannel(provider);
```

### Slack con SDK

```java
SlackApiProvider provider = new SlackApiProvider(
    "xoxb-simulated_bot_token_12345",
    "#general"
);

SlackChannel slackChannel = new SlackChannel(provider);
```

### Configuración Completa

```java
// Configurar servicio con múltiples canales y reintentos
NotificationService service = NotificationService.builder()
    .channel(ChannelType.EMAIL, emailChannel)
    .channel(ChannelType.SMS, smsChannel)
    .channel(ChannelType.PUSH, pushChannel)
    .channel(ChannelType.SLACK, slackChannel)
    .defaultRetryPolicy(RetryPolicy.exponentialBackoff(3, Duration.ofSeconds(1)))
    .enableRetries(true)
    .build();

// Uso síncrono
NotificationResult result = service.send(ChannelType.EMAIL, email);

// Uso asíncrono
try (AsyncNotificationService asyncService = new AsyncNotificationService(service)) {
    CompletableFuture<NotificationResult> future = asyncService.sendAsync(ChannelType.SMS, sms);
    future.get(); // Esperar resultado
}
```

### Políticas Personalizadas de Validación y Sanitización

Cada canal permite inyectar políticas personalizadas para validación y sanitización del contenido:

```java
// Usar políticas por defecto
EmailChannel emailChannel = new EmailChannel(emailProvider);

// O inyectar políticas personalizadas
EmailChannel emailChannel = new EmailChannel(
    emailProvider,
    customValidationPolicy,  // EmailValidationPolicy
    customContentSanitizer   // EmailContentSanitizer
);

// SMS con validación personalizada
SmsChannel smsChannel = new SmsChannel(smsProvider, customSmsValidationPolicy);

// Push con validación personalizada
PushChannel pushChannel = new PushChannel(pushProvider, customPushValidationPolicy);

// Slack con validación personalizada
SlackChannel slackChannel = new SlackChannel(slackProvider, customSlackValidationPolicy);
```

## Arquitectura

Para ver los diagramas completos de la arquitectura (clases, secuencia, estados, componentes y patrones de diseno), consulta [ARCHITECTURE.md](ARCHITECTURE.md).

## Uso Avanzado

### Envío Asíncrono

```java
import com.notifyhub.service.*;
import java.util.concurrent.CompletableFuture;

NotificationService service = NotificationService.builder()
    .channel(ChannelType.EMAIL, emailChannel)
    .build();

// Usar AsyncNotificationService para operaciones asíncronas
try (AsyncNotificationService asyncService = new AsyncNotificationService(service)) {
    CompletableFuture<NotificationResult> future =
        asyncService.sendAsync(ChannelType.EMAIL, email);

    future.thenAccept(result -> {
        System.out.println("Email sent: " + result.isSuccess());
    });

    // Esperar a que complete
    future.join();
}
```

### Envío en Lote

```java
import com.notifyhub.service.*;
import com.notifyhub.model.*;
import java.util.concurrent.CompletableFuture;

EmailNotification email1 = EmailNotification.builder()...build();
EmailNotification email2 = EmailNotification.builder()...build();

NotificationService service = NotificationService.builder()
    .channel(ChannelType.EMAIL, emailChannel)
    .build();

try (AsyncNotificationService asyncService = new AsyncNotificationService(service)) {
    CompletableFuture<BatchNotificationResult> batchFuture =
        asyncService.sendBatch(ChannelType.EMAIL, email1, email2);

    BatchNotificationResult batchResult = batchFuture.join();
    System.out.println("Sent: " + batchResult.getSuccessCount() +
                       " / " + batchResult.getTotalCount());
}
```

### Templates

```java
import com.notifyhub.template.MessageTemplate;
import java.util.List;
import java.util.Map;

MessageTemplate template = new MessageTemplate(
    "Hello {{name}}, your order {{orderId}} is ready!"
);

String message = template.render(Map.of(
    "name", "John Doe",
    "orderId", "12345"
));

EmailNotification email = EmailNotification.builder()
    .to(List.of("user@example.com"))
    .subject("Order Confirmation")
    .content(message)
    .build();
```

### Uso de Reintentos

```java
RetryPolicy retryPolicy = RetryPolicy.builder()
    .maxAttempts(5)
    .initialDelay(Duration.ofSeconds(1))
    .delayFunction(attempt -> Duration.ofSeconds(attempt * 2)) // Backoff exponencial
    .build();

NotificationService service = NotificationService.builder()
    .channel(ChannelType.EMAIL, emailChannel)
    .defaultRetryPolicy(retryPolicy)
    .enableRetries(true)
    .build();
```

### Listeners de Estado

```java
emailChannel.addStatusListener(new NotificationStatusListener() {
    @Override
    public void onSuccess(String notificationId, NotificationResult result) {
        System.out.println("Notification sent: " + notificationId);
    }
    
    @Override
    public void onFailure(String notificationId, NotificationResult result) {
        System.err.println("Notification failed: " + notificationId);
    }
});
```

## Proveedores soportados (simulados)

### Email
- **SendGrid** 

### SMS
- **Twilio**

### Push
- **Firebase Cloud Messaging**

### Slack
- **Slack API**

### API Reference

#### `NotificationService`
Servicio principal para enviar notificaciones de forma síncrona.

```java
NotificationService service = NotificationService.builder()
    .channel(ChannelType.EMAIL, emailChannel)
    .build();

// Envío síncrono
NotificationResult result = service.send(ChannelType.EMAIL, notification);
```

#### `AsyncNotificationService`
Servicio para operaciones asíncronas y en lote.

```java
NotificationService service = NotificationService.builder()
    .channel(ChannelType.EMAIL, emailChannel)
    .build();

// Usar con try-with-resources para gestionar recursos
try (AsyncNotificationService asyncService = new AsyncNotificationService(service)) {
    // Envío asíncrono
    CompletableFuture<NotificationResult> future =
        asyncService.sendAsync(ChannelType.EMAIL, notification);

    // Envío en lote
    CompletableFuture<BatchNotificationResult> batchFuture =
        asyncService.sendBatch(ChannelType.EMAIL, notification1, notification2);
}
```

#### `NotificationChannel`
Interfaz que implementan todos los canales.

```java
public interface NotificationChannel {
    NotificationResult send(Notification notification) throws NotificationException;
    CompletableFuture<NotificationResult> sendAsync(Notification notification);
    CompletableFuture<BatchNotificationResult> sendBatch(Notification... notifications);
    ChannelType getChannelType();
    boolean isConfigured();
}
```

#### `Notification`
Interfaz común para todas las notificaciones.

```java
public interface Notification {
    String getRecipient();
    String getContent();
    String getId();
}
```

#### `NotificationResult`
Resultado de una operación de notificación.

```java
NotificationResult result = service.send(ChannelType.EMAIL, email);
if (result.isSuccess()) {
    System.out.println(result.getMessage());
} else if (result.getErrorMessage() != null) {
    System.err.println(result.getErrorMessage());
}
```

### Excepciones

- `NotificationException`: Excepción base
- `NotificationValidationException`: Error de validación
- `NotificationSendException`: Error durante el envío

```java
try {
    service.send(ChannelType.EMAIL, email);
} catch (NotificationValidationException e) {
    // Error de validación (email inválido, etc.)
} catch (NotificationSendException e) {
    // Error durante el envío
} catch (NotificationException e) {
    // Otro error
}
```

## Extensión

### Agregar un Nuevo Canal

1. Crear la implementación de `Notification`:

```java
@Value
@Builder
public class SlackNotification implements Notification {
    String recipient; // Channel ID
    String content;
    String id;
}
```

2. Crear el proveedor:

```java
public interface SlackProvider {
    String send(SlackNotification notification) throws SlackProviderException;
    boolean isConfigured();
}
```

3. Crear el canal:

```java
public class SlackChannel extends AbstractNotificationChannel {
    private final SlackProvider provider;
    private final SlackValidationPolicy validationPolicy;

    public SlackChannel(SlackProvider provider) {
        this(provider, DefaultSlackValidationPolicy.INSTANCE);
    }

    public SlackChannel(SlackProvider provider, SlackValidationPolicy validationPolicy) {
        super(ChannelType.SLACK);
        this.provider = provider;
        this.validationPolicy = validationPolicy != null
            ? validationPolicy
            : DefaultSlackValidationPolicy.INSTANCE;
    }

    @Override
    protected void validateNotification(Notification notification)
            throws NotificationValidationException {
        if (!(notification instanceof SlackNotification)) {
            throw new NotificationValidationException(
                "Notification must be an instance of SlackNotification");
        }
        SlackNotification slackNotification = (SlackNotification) notification;
        validationPolicy.validate(slackNotification);
    }

    @Override
    protected NotificationResult doSend(Notification notification)
            throws NotificationException {
        if (!provider.isConfigured()) {
            throw new NotificationSendException("Slack provider is not configured");
        }

        SlackNotification slackNotification = (SlackNotification) notification;

        try {
            String timestamp = provider.send(slackNotification);
            return NotificationResult.success(
                slackNotification.getId(),
                "Slack message sent successfully. Timestamp: " + timestamp
            );
        } catch (SlackProviderException e) {
            throw new NotificationSendException(
                "Failed to send Slack message: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean isConfigured() {
        return provider != null && provider.isConfigured();
    }
}
```

### Agregar un Nuevo Proveedor

```java
public class MailgunProvider implements EmailProvider {
    private final String apiKey;
    private final String domain;
    
    @Override
    public String send(EmailNotification notification) throws EmailProviderException {
        // Implementación de la API de Mailgun
    }
    
    @Override
    public boolean isConfigured() {
        return apiKey != null && domain != null;
    }
}
```

## Seguridad

### Mejores Prácticas para Credenciales

1. **Nunca hardcodees credenciales en el código**
   ```java
   // ❌ MAL
   SendGridProvider provider = new SendGridProvider("SG.12345", ...);
   
   // ✅ BIEN
   String apiKey = System.getenv("SENDGRID_API_KEY");
   SendGridProvider provider = new SendGridProvider(apiKey, ...);
   ```

2. **Usa variables de entorno**
   ```bash
   export SENDGRID_API_KEY="SG.your_key"
   export TWILIO_ACCOUNT_SID="AC..."
   ```

3. **Usa un gestor de secretos** (AWS Secrets Manager, HashiCorp Vault, etc.)

4. **Valida credenciales al inicio**
   ```java
   if (!provider.isConfigured()) {
       throw new IllegalStateException("Provider not configured");
   }
   ```

### Sanitización de Contenido

La librería incluye utilidades para sanitizar contenido y prevenir XSS:

```java
import com.notifyhub.validation.ContentSanitizer;

// Sanitizar HTML (permite etiquetas seguras básicas)
String safeHtml = ContentSanitizer.sanitizeHtml(userInput);

// Sanitizar texto plano (elimina bytes nulos y normaliza saltos de línea)
String safePlainText = ContentSanitizer.sanitizePlainText(userInput);
```

**Nota**: El canal de Email aplica sanitización automática del contenido antes de enviar.

## Tests

Ejecutar tests:

```bash
mvn test
```

Los tests usan mocks para simular los proveedores.

**Nota**: La librería aún no cumple un porcentaje de coverage que supere el 90%

## Ejemplos

El módulo `notify-hub-examples` contiene ejemplos de uso:

- `SimpleExample`: Uso básico
- `AsyncExample`: Envío asíncrono y en lote
- `TemplateExample`: Uso de templates
- `StatusListenerExample`: Listeners de estado
- `RetryExample`: Configuración de reintentos
- `EarlyValidationExample`: Demuestra validación temprana en sendAsync y sendBatch

Ejecutar ejemplos:

```bash
# Compilar
mvn clean package

# Ejecutar ejemplo simple
java -cp notify-hub-examples/target/notify-hub-examples-1.0.0-fat.jar \
     com.notifyhub.examples.SimpleExample
```

## Docker

### Construir la imagen

```bash
docker build -t notify-hub .
```

### Ejecutar ejemplos

```bash
# Ejemplo simple
docker run --rm notify-hub

# Ejemplo asíncrono
docker run --rm notify-hub AsyncExample

# Ejemplo con templates
docker run --rm notify-hub TemplateExample

# Ejemplo con listeners
docker run --rm notify-hub StatusListenerExample

# Ejemplo con reintentos
docker run --rm notify-hub RetryExample

# Ejemplo de validación temprana en sendAsync y sendBatch
docker run --rm notify-hub EarlyValidationExample
```

El Dockerfile empaqueta toda la librería compilada y los ejemplos con sus dependencias, permitiendo ejecutar demos sin configurar Java localmente.

### Estructura de Módulos

```
notify-hub-parent/
├── notify-hub-core/          # Interfaces y abstracciones
├── notify-hub-email/         # Canal de Email
├── notify-hub-sms/            # Canal de SMS
├── notify-hub-push/           # Canal de Push
├── notify-hub-slack/          # Canal de Slack
└── notify-hub-examples/       # Ejemplos de uso
```

## Limitaciones Actuales

Características que **no están implementadas** en la librería:

- No hay almacenamiento de historial de notificaciones en base de datos
- No es posible recuperar el estado de notificaciones después de un reinicio
- No soporta RabbitMQ, Apache Kafka, etc para escalabilidad
- No permite enviar notificaciones en una fecha/hora futura
- Sin priorización de mensajes
- Sin rate limiting
- No cambia automáticamente a un proveedor alternativo si uno falla
- Sin logging estructurado (JSON logs), ni metricas
- El uso de templates no soporta condicionales, loops, filtros, funciones, etc
- No permite encriptar el contenido de las notificaciones

## Licencia

Este proyecto es una librería de ejemplo para fines educativos.

