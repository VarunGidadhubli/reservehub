package com.reservehub.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.reservehub.client.NotificationClient;

@Component
public class ReservationNotificationListener {

	private static final Logger logger = LoggerFactory.getLogger(ReservationNotificationListener.class);

	private final NotificationClient notificationClient;

	public ReservationNotificationListener(NotificationClient notificationClient) {
		this.notificationClient = notificationClient;
	}

	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void handleReservationCreated(ReservationCreatedEvent event) {

		try {
			notificationClient.sendReservationNotification(event.reservationId());

		} catch (Exception e) {
			logger.error("Notification failed for reservation {} after retries", event.reservationId(), e);
		}
	}
}