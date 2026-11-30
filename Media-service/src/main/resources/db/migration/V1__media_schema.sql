CREATE TABLE media_asset (
                             id            uuid PRIMARY KEY,
                             owner_id      varchar(128) NOT NULL,
                             purpose       varchar(32)  NOT NULL,   -- AVATAR, LISTING_PHOTO, POSTAGE_PROOF, CATALOG_IMAGE
                             visibility    varchar(16)  NOT NULL,   -- PUBLIC, PRIVATE
                             status        varchar(16)  NOT NULL,   -- PENDING, READY
                             content_type  varchar(64)  NOT NULL,
                             size_bytes    bigint       NOT NULL,
                             storage_key   varchar(255) NOT NULL,
                             created_at    timestamptz  NOT NULL DEFAULT now()
);
CREATE INDEX idx_media_owner ON media_asset(owner_id);

CREATE TABLE media_grant (
                             asset_id uuid REFERENCES media_asset(id) ON DELETE CASCADE,
                             user_id  varchar(128) NOT NULL,
                             PRIMARY KEY (asset_id, user_id)
);