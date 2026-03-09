-- Cases table
CREATE TABLE cases (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    client_id UUID NOT NULL, -- References auth.users.id
    case_type_id UUID NOT NULL, -- References profile.casetypes.id
    case_number VARCHAR(255) UNIQUE NOT NULL, -- Auto Generated: CASE-2024-000001
    title VARCHAR(255) NOT NULL,
    description TEXT,
    urgency_level VARCHAR(20) NOT NULL CHECK (urgency_level IN ('LOW', 'MEDIUM', 'HIGH', 'URGENT')),
    budget_min DECIMAL(10, 2),
    budget_max DECIMAL(10, 2),
    preferred_language VARCHAR(255),
    location_city VARCHAR(255),
    location_country VARCHAR(255),
    is_remote_ok BOOLEAN DEFAULT FALSE,
    case_status VARCHAR(20) DEFAULT 'DRAFT' CHECK (case_status IN ('DRAFT', 'OPEN', 'IN_REVIEW', 'ASSIGNED', 'IN_PROGRESS', 'RESOLVED', 'CLOSED', 'REJECTED')),
    is_anonymous BOOLEAN DEFAULT FALSE,
    published_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CHECK (budget_max >= budget_min)
);

CREATE INDEX idx_case_client ON cases(client_id);
CREATE INDEX idx_case_type ON cases(case_type_id);
CREATE INDEX idx_case_number ON cases(case_number);
CREATE INDEX idx_case_status ON cases(case_status);
CREATE INDEX idx_case_urgency ON cases(urgency_level);
CREATE INDEX idx_case_location ON cases(location_city, location_country);
CREATE INDEX idx_case_published ON cases(published_at);

-- Case Documents
CREATE TABLE case_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    case_id UUID NOT NULL REFERENCES cases(id) ON DELETE CASCADE,
    document_name VARCHAR(255) NOT NULL,
    document_url VARCHAR(255) NOT NULL,
    document_type VARCHAR(50), -- CONTRACT, EVIDENCE, COURT_ORDER etc
    file_size_bytes BIGINT,
    mime_type VARCHAR(100),
    uploaded_by UUID, --userId (Case owner)
    is_confidential BOOLEAN DEFAULT TRUE,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_case_doc_case ON case_documents(case_id);
CREATE INDEX idx_case_doc_uploader ON case_documents(uploaded_by);

-- Case applications (lawyers applying to cases)
CREATE TABLE case_applications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    case_id UUID NOT NULL REFERENCES cases(id) ON DELETE CASCADE,
    applicant_id UUID NOT NULL, -- Lawyer or Law Firm id
    applicant_type VARCHAR(20) NOT NULL CHECK (applicant_type IN ('LAWYER', 'LAW_FIRM')),
    proposed_fee DECIMAL(10, 2) NOT NULL,
    cover_letter TEXT NOT NULL,
    estimated_duration_days INTEGER,
    application_status VARCHAR(20) DEFAULT 'PENDING' CHECK (application_status IN ('PENDING', 'ACCEPTED', 'REJECTED', 'WITHDRAWN')),
    rejection_reason TEXT,
    applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    responded_at TIMESTAMP,
    withdrawn_at TIMESTAMP
);

CREATE INDEX idx_application_case ON case_applications(case_id);
CREATE INDEX idx_application_applicant ON case_applications(applicant_id);
CREATE INDEX idx_application_status ON case_applications(application_status);
CREATE UNIQUE INDEX idx_unique_application ON case_applications(case_id, applicant_id) WHERE application_status != 'WITHDRAWN';

-- Case assignments
CREATE TABLE case_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    case_id UUID NOT NULL REFERENCES cases(id) ON DELETE CASCADE,
    application_id UUID NOT NULL REFERENCES case_applications(id),
    lawyer_id UUID,
    law_firm_id UUID,
    assigned_type VARCHAR(20) NOT NULL CHECK (assigned_type IN ('LAWYER', 'LAW_FIRM')),
    agreed_fee DECIMAL(10, 2) NOT NULL,
    contract_terms TEXT,
    start_date DATE NOT NULL,
    expected_end_date DATE NOT NULL,
    assignment_status VARCHAR(20) DEFAULT 'ACTIVE' CHECK (assignment_status IN ('ACTIVE', 'COMPLETED', 'TERMINATED', 'DISPUTED')),
    completion_notes TEXT,
    termination_reason TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(case_id) -- One assignment per case
);

CREATE INDEX idx_assignment_case ON case_assignments(case_id);
CREATE INDEX idx_assignment_lawyer ON case_assignments(lawyer_id);
CREATE INDEX idx_assignment_firm ON case_assignments(law_firm_id);
CREATE INDEX idx_assignment_status ON case_assignments(assignment_status);

-- Case status history (audit trail)
CREATE TABLE case_status_history (
     id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
     case_id UUID NOT NULL REFERENCES cases(id) ON DELETE CASCADE,
     previous_status VARCHAR(20),
     new_status VARCHAR(20) NOT NULL,
     changed_by UUID NOT NULL, -- User ID
     notes TEXT,
     changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_status_history_case ON case_status_history(case_id);
CREATE INDEX idx_status_history_changed_at ON case_status_history(changed_at);

-- Case activity log
CREATE TABLE case_activity_log (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    case_id UUID NOT NULL REFERENCES cases(id) ON DELETE CASCADE,
    activity_type VARCHAR(50) NOT NULL, -- CREATED, UPDATED, DOCUMENT_UPLOADED, APPLICATION_RECEIVED, etc.
    performed_by UUID NOT NULL,
    activity_details TEXT, -- JSON format
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_activity_case ON case_activity_log(case_id);
CREATE INDEX idx_activity_type ON case_activity_log(activity_type);
CREATE INDEX idx_activity_created ON case_activity_log(created_at);