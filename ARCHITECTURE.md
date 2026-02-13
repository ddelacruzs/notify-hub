# Arquitectura de Notify Hub

## Diagrama de Clases

Debido a la extensión del proyecto, el diagrama de clases se divide en secciones lógicas para mejor legibilidad.

### Core - Interfaces, Modelos y Servicios

```mermaid
classDiagram
    direction TB

    class Notification {
        <<interface>>
        +getRecipient() String
        +getContent() String
        +getId() String
        +getMetadata() Map~String, Object~
    }

    class NotificationChannel {
        <<interface>>
        +send(Notification) NotificationResult
        +sendAsync(Notification) CompletableFuture~NotificationResult~
        +sendBatch(Notification...) CompletableFuture~BatchNotificationResult~
        +getChannelType() ChannelType
        +isConfigured() boolean
    }

    class NotificationStatusListener {
        <<interface>>
        +onStatusChanged(String, NotificationStatus, NotificationStatus, NotificationResult) void
        +onSuccess(String, NotificationResult) void
        +onFailure(String, NotificationResult) void
    }

    class ChannelType {
        <<enumeration>>
        EMAIL
        SMS
        PUSH
        SLACK
    }

    class NotificationStatus {
        <<enumeration>>
        PENDING
        SENT
        FAILED
        RETRYING
    }

    class NotificationResult {
        <<immutable>>
        -boolean success
        -String notificationId
        -String message
        -LocalDateTime timestamp
        -String errorCode
        -String errorMessage
        +success(String, String)$ NotificationResult
        +failure(String, String, String)$ NotificationResult
    }

    class BatchNotificationResult {
        <<immutable>>
        -List~NotificationResult~ results
        -int totalCount
        -int successCount
        -int failureCount
        +fromResults(List~NotificationResult~)$ BatchNotificationResult
    }

    class AbstractNotificationChannel {
        <<abstract>>
        -List~NotificationStatusListener~ listeners
        -ChannelType channelType
        #AbstractNotificationChannel(ChannelType)
        +addStatusListener(NotificationStatusListener) void
        +removeStatusListener(NotificationStatusListener) void
        #notifyStatusChange(String, NotificationStatus, NotificationStatus, NotificationResult) void
        #notifySuccess(String, NotificationResult) void
        #notifyFailure(String, NotificationResult) void
        +send(Notification) NotificationResult
        +sendAsync(Notification) CompletableFuture~NotificationResult~
        +sendBatch(Notification...) CompletableFuture~BatchNotificationResult~
        #validateNotification(Notification)* void
        #doSend(Notification)* NotificationResult
    }

    class RetryableNotificationChannel {
        -NotificationChannel delegate
        -RetryPolicy retryPolicy
        -ScheduledExecutorService scheduler
        +send(Notification) NotificationResult
        +sendAsync(Notification) CompletableFuture~NotificationResult~
        +sendBatch(Notification...) CompletableFuture~BatchNotificationResult~
        -retryAsync(Notification, int) CompletableFuture~NotificationResult~
    }

    class RetryPolicy {
        <<immutable>>
        -int maxAttempts
        -Duration initialDelay
        -Function~Integer, Duration~ delayFunction
        +shouldRetry(String) boolean
        +exponentialBackoff(int, Duration)$ RetryPolicy
        +fixedDelay(int, Duration)$ RetryPolicy
    }

    class NotificationService {
        -Map~ChannelType, NotificationChannel~ channels
        -RetryPolicy defaultRetryPolicy
        -boolean enableRetries
        +builder()$ NotificationServiceBuilder
        +send(ChannelType, Notification) NotificationResult
        +addStatusListener(ChannelType, NotificationStatusListener) void
    }

    class AsyncNotificationService {
        -NotificationService notificationService
        -ScheduledExecutorService scheduler
        +sendAsync(ChannelType, Notification) CompletableFuture~NotificationResult~
        +sendBatch(ChannelType, Notification...) CompletableFuture~BatchNotificationResult~
        +close() void
    }

    class MessageTemplate {
        -String template
        -Pattern PLACEHOLDER_PATTERN$
        +render(Map~String, Object~) String
        +getTemplate() String
    }

    class NotificationValidator {
        <<utility>>
        +validatePhone(String)$ void
        +validatePushToken(String)$ void
        +validateContent(String)$ void
        +validateEmails(List~String~, String)$ void
    }

    class ContentSanitizer {
        <<utility>>
        +sanitizeHtml(String)$ String
        +sanitizePlainText(String)$ String
    }

    NotificationChannel <|.. AbstractNotificationChannel : implements
    NotificationChannel <|.. RetryableNotificationChannel : implements
    RetryableNotificationChannel o-- NotificationChannel : delegate
    RetryableNotificationChannel o-- RetryPolicy
    AbstractNotificationChannel o-- NotificationStatusListener : listeners *
    AbstractNotificationChannel --> NotificationResult : creates
    AbstractNotificationChannel --> ChannelType
    NotificationService *-- NotificationChannel : channels
    NotificationService o-- RetryPolicy : defaultRetryPolicy
    AsyncNotificationService o-- NotificationService
    BatchNotificationResult *-- NotificationResult : results
    NotificationResult --> NotificationStatus
    NotificationChannel ..> Notification : receives
    NotificationService ..> Notification : receives
    AsyncNotificationService ..> Notification : receives
```

### Canal Email

```mermaid
classDiagram
    direction TB

    class Notification {
        <<interface>>
    }

    class AbstractNotificationChannel {
        <<abstract>>
    }

    class EmailNotification {
        <<immutable>>
        -List~String~ to
        -List~String~ cc
        -List~String~ bcc
        -String subject
        -String content
        -EmailContentType contentType
        -List~EmailAttachment~ attachments
        -String id
        -Map~String, Object~ metadata
        +getRecipient() String
        +getTotalRecipientCount() int
        +getEstimatedSizeBytes() long
    }

    class EmailAttachment {
        <<immutable>>
        -String filename
        -byte[] content
        -String contentType
        +getSizeBytes() long
    }

    class EmailContentType {
        <<enumeration>>
        PLAIN_TEXT
        HTML
    }

    class EmailChannel {
        -EmailProvider emailProvider
        -EmailValidationPolicy validationPolicy
        -EmailContentSanitizer contentSanitizer
        +EmailChannel(EmailProvider)
        +EmailChannel(EmailProvider, EmailValidationPolicy, EmailContentSanitizer)
        #validateNotification(Notification) void
        #doSend(Notification) NotificationResult
        +isConfigured() boolean
    }

    class EmailProvider {
        <<interface>>
        +send(EmailNotification) String
        +isConfigured() boolean
        +getMaxRecipients() int
        +getMaxEmailSizeBytes() long
    }

    class SendGridProvider {
        -String apiKey
        -String fromEmail
        -String fromName
        -int maxRecipients
        -long maxEmailSizeBytes
        +send(EmailNotification) String
        +isConfigured() boolean
    }

    class EmailValidationPolicy {
        <<interface>>
        +validate(EmailNotification, int, long) void
    }

    class DefaultEmailValidationPolicy {
        +INSTANCE$ DefaultEmailValidationPolicy
        +validate(EmailNotification, int, long) void
    }

    class EmailContentSanitizer {
        <<interface>>
        +sanitize(EmailNotification) String
    }

    class DefaultEmailContentSanitizer {
        +INSTANCE$ DefaultEmailContentSanitizer
        +sanitize(EmailNotification) String
    }

    class EmailProviderException {
        -String errorCode
    }

    class RecipientLimitExceededException {
        +ERROR_CODE$ String
    }

    class EmailSizeExceededException {
        +ERROR_CODE$ String
    }

    Notification <|.. EmailNotification : implements
    AbstractNotificationChannel <|-- EmailChannel : extends
    EmailProvider <|.. SendGridProvider : implements
    EmailValidationPolicy <|.. DefaultEmailValidationPolicy : implements
    EmailContentSanitizer <|.. DefaultEmailContentSanitizer : implements
    EmailChannel o-- EmailProvider
    EmailChannel o-- EmailValidationPolicy
    EmailChannel o-- EmailContentSanitizer
    EmailNotification *-- EmailAttachment : attachments
    EmailNotification --> EmailContentType
    SendGridProvider ..> EmailProviderException : throws
    RuntimeException <|-- EmailProviderException
    NotificationValidationException <|-- RecipientLimitExceededException
    NotificationValidationException <|-- EmailSizeExceededException
```

### Canal SMS

```mermaid
classDiagram
    direction TB

    class Notification {
        <<interface>>
    }

    class AbstractNotificationChannel {
        <<abstract>>
    }

    class SmsNotification {
        <<immutable>>
        -String recipient
        -String content
        -String id
        -Map~String, Object~ metadata
    }

    class SmsChannel {
        -SmsProvider smsProvider
        -SmsValidationPolicy validationPolicy
        +SmsChannel(SmsProvider)
        +SmsChannel(SmsProvider, SmsValidationPolicy)
        #validateNotification(Notification) void
        #doSend(Notification) NotificationResult
        +isConfigured() boolean
    }

    class SmsProvider {
        <<interface>>
        +send(SmsNotification) String
        +isConfigured() boolean
    }

    class TwilioProvider {
        -String accountSid
        -String authToken
        -String fromNumber
        +send(SmsNotification) String
        +isConfigured() boolean
    }

    class SmsValidationPolicy {
        <<interface>>
        +validate(SmsNotification) void
    }

    class DefaultSmsValidationPolicy {
        +INSTANCE$ DefaultSmsValidationPolicy
        +validate(SmsNotification) void
    }

    class SmsProviderException {
        -String errorCode
    }

    Notification <|.. SmsNotification : implements
    AbstractNotificationChannel <|-- SmsChannel : extends
    SmsProvider <|.. TwilioProvider : implements
    SmsValidationPolicy <|.. DefaultSmsValidationPolicy : implements
    SmsChannel o-- SmsProvider
    SmsChannel o-- SmsValidationPolicy
    TwilioProvider ..> SmsProviderException : throws
    RuntimeException <|-- SmsProviderException
```

### Canal Push

```mermaid
classDiagram
    direction TB

    class Notification {
        <<interface>>
    }

    class AbstractNotificationChannel {
        <<abstract>>
    }

    class PushNotification {
        <<immutable>>
        -String recipient
        -String content
        -String title
        -String id
        -Map~String, Object~ metadata
    }

    class PushChannel {
        -PushProvider pushProvider
        -PushValidationPolicy validationPolicy
        +PushChannel(PushProvider)
        +PushChannel(PushProvider, PushValidationPolicy)
        #validateNotification(Notification) void
        #doSend(Notification) NotificationResult
        +isConfigured() boolean
    }

    class PushProvider {
        <<interface>>
        +send(PushNotification) String
        +isConfigured() boolean
    }

    class FirebaseProvider {
        -String serverKey
        -String projectId
        +send(PushNotification) String
        +isConfigured() boolean
    }

    class PushValidationPolicy {
        <<interface>>
        +validate(PushNotification) void
    }

    class DefaultPushValidationPolicy {
        +INSTANCE$ DefaultPushValidationPolicy
        +validate(PushNotification) void
    }

    class PushProviderException {
        -String errorCode
    }

    Notification <|.. PushNotification : implements
    AbstractNotificationChannel <|-- PushChannel : extends
    PushProvider <|.. FirebaseProvider : implements
    PushValidationPolicy <|.. DefaultPushValidationPolicy : implements
    PushChannel o-- PushProvider
    PushChannel o-- PushValidationPolicy
    FirebaseProvider ..> PushProviderException : throws
    RuntimeException <|-- PushProviderException
```

### Canal Slack

```mermaid
classDiagram
    direction TB

    class Notification {
        <<interface>>
    }

    class AbstractNotificationChannel {
        <<abstract>>
    }

    class SlackNotification {
        <<immutable>>
        -String recipient
        -String content
        -String id
        -Map~String, Object~ metadata
    }

    class SlackChannel {
        -SlackProvider slackProvider
        -SlackValidationPolicy validationPolicy
        +SlackChannel(SlackProvider)
        +SlackChannel(SlackProvider, SlackValidationPolicy)
        #validateNotification(Notification) void
        #doSend(Notification) NotificationResult
        +isConfigured() boolean
    }

    class SlackProvider {
        <<interface>>
        +send(SlackNotification) String
        +isConfigured() boolean
    }

    class SlackApiProvider {
        -String botToken
        -String defaultChannel
        +send(SlackNotification) String
        +isConfigured() boolean
        -isValidSlackChannelOrUser(String) boolean
    }

    class SlackValidationPolicy {
        <<interface>>
        +validate(SlackNotification) void
    }

    class DefaultSlackValidationPolicy {
        +INSTANCE$ DefaultSlackValidationPolicy
        +validate(SlackNotification) void
    }

    class SlackProviderException {
        -String errorCode
    }

    Notification <|.. SlackNotification : implements
    AbstractNotificationChannel <|-- SlackChannel : extends
    SlackProvider <|.. SlackApiProvider : implements
    SlackValidationPolicy <|.. DefaultSlackValidationPolicy : implements
    SlackChannel o-- SlackProvider
    SlackChannel o-- SlackValidationPolicy
    SlackApiProvider ..> SlackProviderException : throws
    RuntimeException <|-- SlackProviderException
```