package com.notifyhub.service;

import com.notifyhub.api.Notification;
import com.notifyhub.model.BatchNotificationResult;
import com.notifyhub.model.ChannelType;
import com.notifyhub.model.NotificationResult;

import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Servicio para enviar notificaciones de forma asíncrona y en lote.
 *
 */
@Slf4j
public class AsyncNotificationService implements AutoCloseable {

    private final NotificationService notificationService;
    private final ScheduledExecutorService scheduler;

    /**
     * Constructor que crea un AsyncNotificationService con un scheduler por defecto.
     * @param notificationService Servicio base de notificaciones
     */
    public AsyncNotificationService(NotificationService notificationService) {
        this(notificationService, Executors.newScheduledThreadPool(
            Math.max(2, Runtime.getRuntime().availableProcessors())
        ));
    }

    /**
     * Constructor que permite especificar un scheduler personalizado.
     * @param notificationService Servicio base de notificaciones
     * @param scheduler ScheduledExecutorService para operaciones asíncronas
     */
    public AsyncNotificationService(NotificationService notificationService,
                                    ScheduledExecutorService scheduler) {
        this.notificationService = notificationService;
        this.scheduler = scheduler;
    }

    /**
     * Envía una notificación de forma asíncrona.
     * Ejecuta el envío en un thread del pool del scheduler.
     * @param channelType Tipo de canal a usar
     * @param notification Notificación a enviar
     * @return CompletableFuture con el resultado
     */
    public CompletableFuture<NotificationResult> sendAsync(ChannelType channelType,
                                                           Notification notification) {
        return CompletableFuture.supplyAsync(
            () -> notificationService.send(channelType, notification),
            scheduler
        );
    }

    /**
     * Envía múltiples notificaciones en lote de forma asíncrona.
     * Cada notificación se procesa en paralelo en el pool del scheduler.
     * @param channelType Tipo de canal a usar
     * @param notifications Notificaciones a enviar
     * @return CompletableFuture con los resultados agregados
     */
    public CompletableFuture<BatchNotificationResult> sendBatch(ChannelType channelType,
                                                               Notification... notifications) {
        if (notifications == null || notifications.length == 0) {
            return CompletableFuture.completedFuture(
                BatchNotificationResult.builder()
                    .totalCount(0)
                    .successCount(0)
                    .failureCount(0)
                    .build()
            );
        }

        // Crear un CompletableFuture para cada notificación
        List<CompletableFuture<NotificationResult>> futures = new ArrayList<>(notifications.length);
        for (Notification notification : notifications) {
            futures.add(sendAsync(channelType, notification)
                .exceptionally(throwable -> {
                    log.error("Error sending notification {}: {}",
                        notification.getId(), throwable.getMessage());
                    return NotificationResult.failure(
                        notification.getId(),
                        "SEND_ERROR",
                        throwable.getMessage()
                    );
                }));
        }

        // Esperar a que todos terminen y agregar resultados
        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
            .thenApply(v -> {
                java.util.List<NotificationResult> results = futures.stream()
                    .map(CompletableFuture::join)
                    .toList();
                return BatchNotificationResult.fromResults(results);
            });
    }

    /**
     * Cierra el servicio y libera todos los recursos.
     * Espera hasta 5 segundos para que las tareas pendientes terminen.
     */
    @Override
    public void close() {
        log.debug("Shutting down AsyncNotificationService scheduler");
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                log.warn("Scheduler did not terminate gracefully, forcing shutdown");
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            log.error("Interrupted while waiting for scheduler termination", e);
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Obtiene el servicio base de notificaciones.
     * @return NotificationService base
     */
    public NotificationService getNotificationService() {
        return notificationService;
    }

    /**
     * Obtiene el scheduler usado para operaciones asíncronas.
     * @return ScheduledExecutorService
     */
    public ScheduledExecutorService getScheduler() {
        return scheduler;
    }
}
