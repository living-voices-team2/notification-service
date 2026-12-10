
package com.livingvoices.notificationservice.messaging;

import com.livingvoices.notificationservice.event.RecordingRegistered;
import com.livingvoices.notificationservice.event.TranscriptionCompleted;
import com.livingvoices.notificationservice.service.NotificationEventService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Consumer;

@Configuration
public class NotificationEventConsumers {

    private final NotificationEventService eventService;

    public NotificationEventConsumers(NotificationEventService eventService) {
        this.eventService = eventService;
    }

    @Bean
    public Consumer<RecordingRegistered> recordingRegistered() {
        return event -> {
            eventService.processRecording(
                    event.eventId(),
                    event.recordingId()
            );
        };
    }

    @Bean
    public Consumer<TranscriptionCompleted> transcriptionCompleted() {
        return event -> {
            eventService.processTranscription(
                    event.eventId(),
                    event.recordingId()
            );
        };
    }
}
