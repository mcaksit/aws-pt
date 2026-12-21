CREATE TABLE platform_users (
    id UUID PRIMARY KEY,
    role VARCHAR(40) NOT NULL,
    display_name VARCHAR(120) NOT NULL,
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT chk_platform_users_role
        CHECK (role IN ('CUSTOMER', 'SERVICE_PROFESSIONAL', 'OPERATIONS_ADMIN'))
);

CREATE TABLE service_requests (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL,
    category VARCHAR(40) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    area VARCHAR(120) NOT NULL,
    status VARCHAR(40) NOT NULL,
    version BIGINT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    submitted_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT chk_service_requests_category
        CHECK (category IN ('PLUMBING', 'HEATING', 'ELECTRICAL', 'APPLIANCE', 'OTHER')),
    CONSTRAINT chk_service_requests_status
        CHECK (status IN ('DRAFT', 'OPEN', 'ASSIGNED', 'SCHEDULED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'))
);

CREATE INDEX idx_service_requests_status_category_created
    ON service_requests (status, category, created_at);

CREATE TABLE assignments (
    id UUID PRIMARY KEY,
    request_id UUID NOT NULL,
    active_request_id UUID,
    professional_id UUID NOT NULL,
    status VARCHAR(20) NOT NULL,
    claimed_at TIMESTAMP WITH TIME ZONE NOT NULL,
    released_at TIMESTAMP WITH TIME ZONE,
    version BIGINT NOT NULL,
    CONSTRAINT uk_assignments_active_request UNIQUE (active_request_id),
    CONSTRAINT chk_assignments_status CHECK (status IN ('ACTIVE', 'RELEASED'))
);

CREATE INDEX idx_assignments_request_id ON assignments (request_id);
CREATE INDEX idx_assignments_professional_id ON assignments (professional_id);
