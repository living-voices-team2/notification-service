package com.livingvoices.notificationservice.event;

import java.util.UUID;

public record TranscriptionCompleted(
        UUID eventId,
        Long recordingId
) {
}