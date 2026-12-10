
package com.livingvoices.notificationservice.messaging;

import com.livingvoices.notificationservice.event.TranscriptionRequested;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TranscriptionEventPublisher {

    private final StreamBridge streamBridge;

    public TranscriptionEventPublisher(StreamBridge streamBridge) {
        this.streamBridge = streamBridge;
    }

    public void publish(Long recordingId) {
        var event = new TranscriptionRequested(
                UUID.randomUUID(),
                recordingId
        );

        boolean sent = streamBridge.send(
                "transcriptionRequested-out-0",
                event
        );

        if (!sent) {
            throw new IllegalStateException(
                    "Failed to publish TranscriptionRequested"
            );
        }
    }
}
