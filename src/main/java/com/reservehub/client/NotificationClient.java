package com.reservehub.client;

import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Component;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;

@Component
public class NotificationClient {

	private final AtomicInteger remainingFailures = new AtomicInteger(5);

	@Retry(name = "notificationRetry")
	@CircuitBreaker(name = "notificationCircuitBreaker")
	@RateLimiter(name = "notificationRateLimiter")
	public void sendReservationNotification(Integer reservationId) {

		System.out.println("Sending notification for reservation: " + reservationId);

		int remaining = remainingFailures.getAndUpdate(count -> Math.max(count - 1, 0));

		if (remaining > 0) {
			System.out.println("Notification failed. Temporary error.");
			throw new RuntimeException("Notification service unavailable");
		}

		System.out.println("Notification sent successfully!");
	}
}