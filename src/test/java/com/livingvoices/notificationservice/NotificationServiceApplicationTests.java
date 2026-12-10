
package com.livingvoices.notificationservice;

import com.livingvoices.notificationservice.messaging.TranscriptionEventPublisher;
import com.livingvoices.notificationservice.service.NotificationEventService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@Testcontainers
class NotificationServiceApplicationTests {

	@Container
	@ServiceConnection
	static PostgreSQLContainer<?> postgres =
			new PostgreSQLContainer<>("postgres:17");

	@Container
	@ServiceConnection
	static RabbitMQContainer rabbitmq =
			new RabbitMQContainer("rabbitmq:4-management");

	@MockitoBean
	JwtDecoder jwtDecoder;

	@MockitoBean
	TranscriptionEventPublisher publisher;

	@Autowired
	NotificationEventService eventService;

	@Autowired
	JdbcTemplate jdbcTemplate;

	@BeforeEach
	void resetPublisher() {
		reset(publisher);
	}

	@Test
	void contextLoads() {
	}

	@Test
	void recordingRegisteredCreatesNotificationAndPublishes() {
		UUID eventId = UUID.randomUUID();
		Long recordingId = 2001L;

		assertTrue(eventService.processRecording(eventId, recordingId));

		assertEquals(1, countProcessedEvents(eventId));
		assertEquals(1, countNotifications(recordingId, "TRANSCRIPTION"));

		verify(publisher, times(1)).publish(recordingId);
	}

	@Test
	void duplicateRecordingEventIsIgnored() {
		UUID eventId = UUID.randomUUID();
		Long recordingId = 2002L;

		assertTrue(eventService.processRecording(eventId, recordingId));
		assertFalse(eventService.processRecording(eventId, recordingId));

		assertEquals(1, countProcessedEvents(eventId));
		assertEquals(1, countNotifications(recordingId, "TRANSCRIPTION"));

		verify(publisher, times(1)).publish(recordingId);
	}

	@Test
	void transcriptionCompletedCreatesTranslationNotification() {
		UUID eventId = UUID.randomUUID();
		Long recordingId = 2003L;

		assertTrue(eventService.processTranscription(eventId, recordingId));

		assertEquals(1, countProcessedEvents(eventId));
		assertEquals(1, countNotifications(recordingId, "TRANSLATION"));

		verifyNoInteractions(publisher);
	}

	@Test
	void duplicateTranscriptionEventIsIgnored() {
		UUID eventId = UUID.randomUUID();
		Long recordingId = 2004L;

		assertTrue(eventService.processTranscription(eventId, recordingId));
		assertFalse(eventService.processTranscription(eventId, recordingId));

		assertEquals(1, countProcessedEvents(eventId));
		assertEquals(1, countNotifications(recordingId, "TRANSLATION"));

		verifyNoInteractions(publisher);
	}

	@Test
	void differentEventsForSameRecordingDoNotCreateDuplicateNotifications() {
		Long recordingId = 2005L;

		assertTrue(eventService.processTranscription(
				UUID.randomUUID(), recordingId));

		assertTrue(eventService.processTranscription(
				UUID.randomUUID(), recordingId));

		assertEquals(1, countNotifications(recordingId, "TRANSLATION"));
	}

	@Test
	void recordingAndTranscriptionEventsCreateDifferentNotificationTypes() {
		Long recordingId = 2006L;

		assertTrue(eventService.processRecording(
				UUID.randomUUID(), recordingId));

		assertTrue(eventService.processTranscription(
				UUID.randomUUID(), recordingId));

		assertEquals(1, countNotifications(recordingId, "TRANSCRIPTION"));
		assertEquals(1, countNotifications(recordingId, "TRANSLATION"));

		verify(publisher, times(1)).publish(recordingId);
	}

	private int countProcessedEvents(UUID eventId) {
		Integer count = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM processed_event WHERE event_id = ?",
				Integer.class,
				eventId
		);

		return count == null ? 0 : count;
	}

	private int countNotifications(Long recordingId, String type) {
		Integer count = jdbcTemplate.queryForObject(
				"""
                SELECT COUNT(*)
                FROM notification
                WHERE recording_id = ?
                  AND notification_type = ?
                """,
				Integer.class,
				recordingId,
				type
		);

		return count == null ? 0 : count;
	}
}
