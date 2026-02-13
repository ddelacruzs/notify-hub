package com.notifyhub.policy;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class RetryPolicyTest {
    
    @Test
    void testDefaultRetryPolicy() {
        RetryPolicy policy = RetryPolicy.builder().build();
        assertEquals(3, policy.getMaxAttempts());
        assertEquals(Duration.ofSeconds(1), policy.getInitialDelay());
    }
    
    @Test
    void testExponentialBackoff() {
        RetryPolicy policy = RetryPolicy.exponentialBackoff(3, Duration.ofSeconds(1));
        assertEquals(3, policy.getMaxAttempts());
        
        Duration delay1 = policy.getDelayFunction().apply(1);
        Duration delay2 = policy.getDelayFunction().apply(2);
        Duration delay3 = policy.getDelayFunction().apply(3);
        
        assertEquals(Duration.ofSeconds(1), delay1);
        assertEquals(Duration.ofSeconds(2), delay2);
        assertEquals(Duration.ofSeconds(4), delay3);
    }
    
    @Test
    void testFixedDelay() {
        RetryPolicy policy = RetryPolicy.fixedDelay(5, Duration.ofSeconds(2));
        assertEquals(5, policy.getMaxAttempts());
        
        Duration delay1 = policy.getDelayFunction().apply(1);
        Duration delay2 = policy.getDelayFunction().apply(2);
        
        assertEquals(Duration.ofSeconds(2), delay1);
        assertEquals(Duration.ofSeconds(2), delay2);
    }
    
    @Test
    void testShouldRetry() {
        RetryPolicy policy = RetryPolicy.builder().build();
        assertTrue(policy.shouldRetry("SEND_ERROR"));
        assertFalse(policy.shouldRetry("VALIDATION_ERROR"));
    }
}
