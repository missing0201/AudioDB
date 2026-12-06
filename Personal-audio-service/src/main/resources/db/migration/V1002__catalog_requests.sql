-- Requests from users to add a missing model or fix an existing one; admins approve or reject them
CREATE TABLE public.catalog_request (
    id            BIGSERIAL PRIMARY KEY,
    kind          VARCHAR(10)   NOT NULL,             -- IEM, HEADPHONE, PLAYER
    request_type  VARCHAR(10)   NOT NULL,             -- ADD, CHANGE
    product_id    BIGINT,                             -- the model to change (CHANGE only)
    brand         VARCHAR(60),
    model         VARCHAR(60),
    msrp          NUMERIC(12, 2),
    details       VARCHAR(2000) NOT NULL,
    requester_id  VARCHAR(128)  NOT NULL,
    status        VARCHAR(10)   NOT NULL,             -- PENDING, APPROVED, REJECTED
    admin_note    VARCHAR(1000),
    reviewer_id   VARCHAR(128),
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL,
    reviewed_at   TIMESTAMP WITH TIME ZONE
);
CREATE INDEX idx_catalog_request_status ON public.catalog_request (status, created_at);
CREATE INDEX idx_catalog_request_requester ON public.catalog_request (requester_id, created_at);
