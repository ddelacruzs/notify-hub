package com.notifyhub.model;

import lombok.Builder;
import lombok.Value;

import java.util.List;

/**
 * Resultado de una operación de envío en lote.
 */
@Value
@Builder
public class BatchNotificationResult {
    
    /**
     * Lista de resultados individuales.
     */
    List<NotificationResult> results;
    
    /**
     * Número total de notificaciones enviadas.
     */
    int totalCount;
    
    /**
     * Número de notificaciones exitosas.
     */
    int successCount;
    
    /**
     * Número de notificaciones fallidas.
     */
    int failureCount;
    
    /**
     * Crea un resultado de lote a partir de una lista de resultados.
     */
    public static BatchNotificationResult fromResults(List<NotificationResult> results) {
        int successCount = (int) results.stream()
                .filter(NotificationResult::isSuccess)
                .count();
        
        return BatchNotificationResult.builder()
                .results(results)
                .totalCount(results.size())
                .successCount(successCount)
                .failureCount(results.size() - successCount)
                .build();
    }
}
