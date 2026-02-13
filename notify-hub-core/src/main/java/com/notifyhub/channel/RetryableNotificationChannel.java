package com.notifyhub.channel;

import com.notifyhub.api.Notification;
import com.notifyhub.api.NotificationChannel;
import com.notifyhub.exception.NotificationException;
import com.notifyhub.model.BatchNotificationResult;
import com.notifyhub.model.ChannelType;
import com.notifyhub.model.NotificationResult;
import com.notifyhub.policy.RetryPolicy;

import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Decorador que añade funcionalidad de reintentos a un canal de notificación.
 */
@Slf4j
public class RetryableNotificationChannel implements NotificationChannel {

    private final NotificationChannel delegate;
    private final RetryPolicy retryPolicy;
    private final ScheduledExecutorService scheduler;

    /**
     * Constructor que acepta un scheduler compartido.
     * @param delegate Canal delegado
     * @param retryPolicy Política de reintentos
     * @param scheduler ScheduledExecutorService compartido para reintentos asíncronos
     */
    public RetryableNotificationChannel(NotificationChannel delegate, RetryPolicy retryPolicy, ScheduledExecutorService scheduler) {
        this.delegate = delegate;
        this.retryPolicy = retryPolicy;
        this.scheduler = scheduler;
    }
    
    @Override
    public NotificationResult send(Notification notification) {
        int attempt = 1;
        NotificationException lastException = null;
        
        while (attempt <= retryPolicy.getMaxAttempts()) {
            try {
                log.debug("Sending notification {} (attempt {}/{})", 
                        notification.getId(), attempt, retryPolicy.getMaxAttempts());
                
                return delegate.send(notification);
                
            } catch (NotificationException e) {
                lastException = e;
                
                if (!retryPolicy.shouldRetry(e.getErrorCode()) || attempt >= retryPolicy.getMaxAttempts()) {
                    log.warn("Notification {} failed after {} attempts: {}", 
                            notification.getId(), attempt, e.getMessage());
                    throw e;
                }
                
                Duration delay = retryPolicy.getDelayFunction().apply(attempt);
                log.debug("Retrying notification {} after {}ms", notification.getId(), delay.toMillis());
                
                try {
                    Thread.sleep(delay.toMillis());
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new NotificationException("Retry interrupted", ie);
                }
                
                attempt++;
            }
        }
        
        throw lastException != null ? lastException : 
                new NotificationException("Failed to send notification after " + retryPolicy.getMaxAttempts() + " attempts");
    }
    
    @Override
    public CompletableFuture<NotificationResult> sendAsync(Notification notification) {
        CompletableFuture<NotificationResult> delegateFuture = delegate.sendAsync(notification);

        if (delegateFuture.isDone()) {
            return delegateFuture;
        }

        return delegateFuture.thenCompose(result -> {
            if (!result.isSuccess() && retryPolicy.shouldRetry(result.getErrorCode())) {
                return retryAsync(notification, 2);
            }
            return CompletableFuture.completedFuture(result);
        });
    }

    /**
     * Reintenta el envío de forma asíncrona.
     */
    private CompletableFuture<NotificationResult> retryAsync(Notification notification, int attempt) {
        if (attempt > retryPolicy.getMaxAttempts()) {
            return CompletableFuture.completedFuture(
                NotificationResult.failure(
                    notification.getId(),
                    "MAX_RETRIES_EXCEEDED",
                    "Failed after " + retryPolicy.getMaxAttempts() + " attempts"
                )
            );
        }

        Duration delay = retryPolicy.getDelayFunction().apply(attempt - 1);
        CompletableFuture<NotificationResult> future = new CompletableFuture<>();

        scheduler.schedule(() -> {
            try {
                log.debug("Retrying notification {} (attempt {}/{})",
                    notification.getId(), attempt, retryPolicy.getMaxAttempts());

                delegate.sendAsync(notification).thenAccept(result -> {
                    if (!result.isSuccess() && retryPolicy.shouldRetry(result.getErrorCode())) {
                        retryAsync(notification, attempt + 1).thenAccept(future::complete);
                    } else {
                        future.complete(result);
                    }
                }).exceptionally(ex -> {
                    future.completeExceptionally(ex);
                    return null;
                });
            } catch (Exception e) {
                future.completeExceptionally(e);
            }
        }, delay.toMillis(), java.util.concurrent.TimeUnit.MILLISECONDS);

        return future;
    }
    
    @Override
    public CompletableFuture<BatchNotificationResult> sendBatch(Notification... notifications) {
        return delegate.sendBatch(notifications);
    }
    
    @Override
    public ChannelType getChannelType() {
        return delegate.getChannelType();
    }
    
    @Override
    public boolean isConfigured() {
        return delegate.isConfigured();
    }
}
