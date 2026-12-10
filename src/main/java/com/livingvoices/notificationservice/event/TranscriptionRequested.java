package com.livingvoices.notificationservice.event;

import java.util.UUID;

public record TranscriptionRequested(
        UUID eventId,
        Long recordingId
) {
}