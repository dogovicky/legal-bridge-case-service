-- Add case_handle_requests for requesting case handling

CREATE TABLE case_handle_requests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    case_id UUID NOT NULL REFERENCES cases(id) ON DELETE CASCADE,
    client_id UUID NOT NULL,
    target_id UUID NOT NULL,
    case_type_id UUID NOT NULL,
    status VARCHAR(50) DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED', 'CANCELLED', 'EXPIRED')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP,
    UNIQUE (case_id, target_id)
);

CREATE INDEX idx_case_handle_requests_status ON case_handle_requests(status);
CREATE INDEX idx_case_handle_requests_case_target ON case_handle_requests(case_id, target_id);