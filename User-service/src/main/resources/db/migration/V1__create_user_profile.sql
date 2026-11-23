CREATE TABLE user_profile (
                              id              BIGSERIAL    PRIMARY KEY,
                              auth0_id        VARCHAR(128) NOT NULL UNIQUE,
                              user_name       VARCHAR(60)  NOT NULL,
                              bio             VARCHAR(1000),
                              avatar_url      VARCHAR(512),
                              country         VARCHAR(2),
                              seller_verified BOOLEAN      NOT NULL DEFAULT FALSE,
                              created_at      TIMESTAMPTZ  NOT NULL,
                              updated_at      TIMESTAMPTZ  NOT NULL,
                              status          VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
                              status_changed_at TIMESTAMP WITH TIME ZONE,
                              status_changed_by VARCHAR(128),
                              status_reason VARCHAR(500)
);