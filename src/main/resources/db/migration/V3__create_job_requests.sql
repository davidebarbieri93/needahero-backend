CREATE TABLE job_requests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    city VARCHAR(100),
    province VARCHAR(100),
    remote BOOLEAN NOT NULL DEFAULT FALSE,
    budget_min NUMERIC(10,2),
    budget_max NUMERIC(10,2),
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    customer_id UUID NOT NULL REFERENCES users(id),
    category_id UUID NOT NULL REFERENCES categories(id),
    accepted_proposal_id UUID,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE job_request_skills (
    job_request_id UUID NOT NULL REFERENCES job_requests(id) ON DELETE CASCADE,
    skill_id UUID NOT NULL REFERENCES skills(id) ON DELETE CASCADE,
    PRIMARY KEY (job_request_id, skill_id)
);

CREATE INDEX idx_job_requests_status ON job_requests(status);
CREATE INDEX idx_job_requests_customer_id ON job_requests(customer_id);
CREATE INDEX idx_job_requests_category_id ON job_requests(category_id);
