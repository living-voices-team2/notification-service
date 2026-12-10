
package com.livingvoices.notificationservice.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class NotificationRepository {

    private final JdbcTemplate jdbcTemplate;

    public NotificationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void createNotification(Long recordingId, String type) {
        jdbcTemplate.update("""
                INSERT INTO notification (recording_id, notification_type)
                VALUES (?, ?)
                ON CONFLICT (recording_id, notification_type) DO NOTHING
                """, recordingId, type);
    }
}
