package com.notifyhub.channel;


import com.notifyhub.api.Notification;
import com.notifyhub.api.NotificationChannel;
import com.notifyhub.api.NotificationStatusListener;
import com.notifyhub.exception.NotificationException;
import com.notifyhub.exception.NotificationValidationException;
import com.notifyhub.model.BatchNotificationResult;
import com.notifyhub.model.ChannelType;
import com.notifyhub.model.NotificationResult;
import com.notifyhub.model.NotificationStatus;

import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Clase abstracta base para implementaciones de canales de notificación.
 */
@Slf4j
public abstract class AbstractNotificationChannel implements NotificationChannel {
        
    private final List<NotificationStatusListener> listeners = new CopyOnWriteArrayList<>();
    private final ChannelType channelType;
    
    protected AbstractNotificationChannel(ChannelType channelType) {
        this.channelType = channelType;
    }
    
    /**
     * Añade un listener para cambios de estado.
     * @param listener Listener a añadir
     */
    public void addStatusListener(NotificationStatusListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }
    
    /**
     * Remueve un listener.
     * @param listener Listener a remover
     */
    public void removeStatusListener(NotificationStatusListener listener) {
        listeners.remove(listener);
    }
    
    /**
     * Notifica a todos los listeners sobre un cambio de estado.
     */
    protected void notifyStatusChange(String notificationId, NotificationStatus oldStatus, 
                                     NotificationStatus newStatus, NotificationResult result) {
        for (NotificationStatusListener listener : listeners) {
            try {
                listener.onStatusChanged(notificationId, oldStatus, newStatus, result);
            } catch (Exception e) {
                log.error("Error notifying status listener", e);
            }
        }
    }
    
    /**
     * Notifica éxito a los listeners.
     */
    protected void notifySuccess(String notificationId, NotificationResult result) {
        for (NotificationStatusListener listener : listeners) {
            try {
                listener.onSuccess(notificationId, result);
            } catch (Exception e) {
                log.error("Error notifying success to listener", e);
            }
        }
    }
    
    /**
     * Notifica fallo a los listeners.
     */
    protected void notifyFailure(String notificationId, NotificationResult result) {
        for (NotificationStatusListener listener : listeners) {
            try {
                listener.onFailure(notificationId, result);
            } catch (Exception e) {
                log.error("Error notifying failure to listener", e);
            }
        }
    }
    
    @Override
    public NotificationResult send(Notification notification) {
        validateNotification(notification);
        return sendInternal(notification);
    }

    @Override
    public CompletableFuture<NotificationResult> sendAsync(Notification notification) {
        try {
            validateNotification(notification);
        } catch (NotificationValidationException e) {
            NotificationResult failureResult = NotificationResult.failure(
                notification.getId(),
                e.getErrorCode(),
                e.getMessage()
            );
            notifyFailure(notification.getId(), failureResult);
            return CompletableFuture.completedFuture(failureResult);
        }

        return CompletableFuture.supplyAsync(() -> {
            try {
                return sendInternal(notification);
            } catch (NotificationException e) {
                return NotificationResult.failure(
                        notification.getId(),
                        e.getErrorCode(),
                        e.getMessage()
                );
            }
        });
    }

    /**
     * Método interno que realiza el envío SIN validación previa.
     *
     * @param notification Notificación ya validada
     * @return Resultado de la operación
     */
    private NotificationResult sendInternal(Notification notification) {
        try {
            notifyStatusChange(notification.getId(), null, NotificationStatus.PENDING, null);

            NotificationResult result = doSend(notification);

            if (result.isSuccess()) {
                notifySuccess(notification.getId(), result);
            } else {
                notifyFailure(notification.getId(), result);
            }

            return result;

        } catch (NotificationException e) {
            NotificationResult result = NotificationResult.failure(
                    notification.getId(),
                    e.getErrorCode(),
                    e.getMessage()
            );
            notifyFailure(notification.getId(), result);
            throw e;
        }
    }
    
    @Override
    public CompletableFuture<BatchNotificationResult> sendBatch(Notification... notifications) {
        List<CompletableFuture<NotificationResult>> futures = new ArrayList<>();

        for (Notification notification : notifications) {
            futures.add(sendAsync(notification));
        }

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> {
                    // Recolectar todos los resultados (éxitos y fallos)
                    List<NotificationResult> results = futures.stream()
                            .map(CompletableFuture::join)
                            .toList();
                    return BatchNotificationResult.fromResults(results);
                });
    }
    
    @Override
    public ChannelType getChannelType() {
        return channelType;
    }
    
    /**
     * Valida la notificación.
     * @param notification Notificación a validar
     */
    protected abstract void validateNotification(Notification notification);
    
    /**
     * Implementa el envío real de la notificación.
     * @param notification Notificación a enviar
     * @return Resultado de la operación
     */
    protected abstract NotificationResult doSend(Notification notification);
}
