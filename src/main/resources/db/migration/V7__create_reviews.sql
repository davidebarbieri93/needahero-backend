CREATE TABLE reviews (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    rating INTEGER NOT NULL CHECK (rating >= 1 AND rating <= 5),
    comment TEXT,
    job_request_id UUID NOT NULL REFERENCES job_requests(id),
    reviewer_id UUID NOT NULL REFERENCES users(id),
    hero_id UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE(job_request_id, reviewer_id)
);

CREATE INDEX idx_reviews_hero_id ON reviews(hero_id);
