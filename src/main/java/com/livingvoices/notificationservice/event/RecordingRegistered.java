package com.livingvoices.notificationservice.event;

import java.util.UUID;

public record RecordingRegistered(
        UUID eventId,
        Long recordingId
) {
}