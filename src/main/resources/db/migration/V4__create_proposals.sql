CREATE TABLE proposals (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    cover_letter TEXT NOT NULL,
    proposed_price NUMERIC(10,2) NOT NULL,
    estimated_days INTEGER,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    job_request_id UUID NOT NULL REFERENCES job_requests(id),
    hero_id UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE(job_request_id, hero_id)
);

CREATE INDEX idx_proposals_job_request_id ON proposals(job_request_id);
CREATE INDEX idx_proposals_hero_id ON proposals(hero_id);

ALTER TABLE job_requests ADD CONSTRAINT fk_job_requests_accepted_proposal FOREIGN KEY (accepted_proposal_id) REFERENCES proposals(id);
