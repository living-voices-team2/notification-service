
package com.livingvoices.notificationservice.service;

import com.livingvoices.notificationservice.messaging.TranscriptionEventPublisher;
import com.livingvoices.notificationservice.repository.NotificationRepository;
import com.livingvoices.notificationservice.repository.ProcessedEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.UUID;

@Service
public class NotificationEventService {

    private final ProcessedEventRepository processedEvents;
    private final NotificationRepository notifications;
    private final TranscriptionEventPublisher publisher;

    public NotificationEventService(
            ProcessedEventRepository processedEvents,
            NotificationRepository notifications,
            TranscriptionEventPublisher publisher) {
        this.processedEvents = processedEvents;
        this.notifications = notifications;
        this.publisher = publisher;
    }

    @Transactional
    public boolean processRecording(UUID eventId, Long recordingId) {
        if (!processedEvents.markProcessed(eventId)) {
            return false;
        }

        notifications.createNotification(recordingId, "TRANSCRIPTION");

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        publisher.publish(recordingId);
                    }
                }
        );

        return true;
    }

    @Transactional
    public boolean processTranscription(UUID eventId, Long recordingId) {
        if (!processedEvents.markProcessed(eventId)) {
            return false;
        }

        notifications.createNotification(recordingId, "TRANSLATION");
        return true;
    }
}
