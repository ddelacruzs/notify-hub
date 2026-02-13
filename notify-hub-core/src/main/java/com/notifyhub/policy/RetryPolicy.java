package com.notifyhub.policy;

import lombok.Builder;
import lombok.Value;

import java.time.Duration;
import java.util.function.Function;

import com.notifyhub.exception.NotificationValidationException;

/**
 * Política de reintentos para operaciones de notificación.
 */
@Value
@Builder
public class RetryPolicy {
    
    /**
     * Número máximo de intentos (incluyendo el intento inicial).
     */
    @Builder.Default
    int maxAttempts = 3;
    
    /**
     * Duración inicial del delay entre intentos.
     */
    @Builder.Default
    Duration initialDelay = Duration.ofSeconds(1);
    
    /**
     * Función para calcular el delay entre intentos.
     * Recibe el número de intento (empezando en 1) y devuelve la duración del delay.
     */
    @Builder.Default
    Function<Integer, Duration> delayFunction = attempt -> {
        // Backoff exponencial: 1s, 2s, 4s, 8s...
        long seconds = (long) Math.pow(2, attempt - 1);
        return Duration.ofSeconds(seconds);
    };
    
    /**
     * Indica si se debe reintentar para un tipo de error específico.
     * @param errorCode Código de error
     * @return true si se debe reintentar, false en caso contrario
     */
    public boolean shouldRetry(String errorCode) {
        return !NotificationValidationException.DEFAULT_ERROR_CODE.equals(errorCode);
    }
    
    /**
     * Crea una política de reintentos con backoff exponencial.
     */
    public static RetryPolicy exponentialBackoff(int maxAttempts, Duration initialDelay) {
        return RetryPolicy.builder()
                .maxAttempts(maxAttempts)
                .initialDelay(initialDelay)
                .delayFunction(attempt -> {
                    long seconds = initialDelay.getSeconds() * (long) Math.pow(2, attempt - 1);
                    return Duration.ofSeconds(seconds);
                })
                .build();
    }
    
    /**
     * Crea una política de reintentos con delay fijo.
     */
    public static RetryPolicy fixedDelay(int maxAttempts, Duration delay) {
        return RetryPolicy.builder()
                .maxAttempts(maxAttempts)
                .initialDelay(delay)
                .delayFunction(attempt -> delay)
                .build();
    }
}
