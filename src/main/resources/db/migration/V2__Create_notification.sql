
CREATE TABLE notification (
                              id BIGSERIAL PRIMARY KEY,
                              recording_id BIGINT NOT NULL,
                              notification_type VARCHAR(50) NOT NULL,
                              created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
                              UNIQUE (recording_id, notification_type)
);
