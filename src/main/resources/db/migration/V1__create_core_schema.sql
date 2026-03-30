CREATE TABLE roles (
   id BIGSERIAL PRIMARY KEY,
   name VARCHAR(50) NOT NULL UNIQUE,
   created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE app_users (
   id BIGSERIAL PRIMARY KEY,
   username VARCHAR(100) NOT NULL UNIQUE,
   password_hash VARCHAR(255) NOT NULL,
   email VARCHAR(255) NOT NULL UNIQUE,
   active BOOLEAN NOT NULL DEFAULT TRUE,
   role_id BIGINT NOT NULL REFERENCES roles(id),
   manager_id BIGINT NULL REFERENCES app_users(id),
   created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
   updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE resources (
   id BIGSERIAL PRIMARY KEY,
   name VARCHAR(100) NOT NULL UNIQUE,
   description TEXT,
   approval_required BOOLEAN NOT NULL DEFAULT TRUE,
   default_expiry_days INTEGER NOT NULL,
   active BOOLEAN NOT NULL DEFAULT TRUE,
   created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
   updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE access_requests (
     id BIGSERIAL PRIMARY KEY,
     requestor_id BIGINT NOT NULL REFERENCES app_users(id),
     resource_id BIGINT NOT NULL REFERENCES resources(id),
     justification TEXT NOT NULL,
     status VARCHAR(30) NOT NULL,
     submitted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
     decided_at TIMESTAMPTZ NULL,
     provisioned_at TIMESTAMPTZ NULL,
     revoked_at TIMESTAMPTZ NULL,
     expiry_at TIMESTAMPTZ NULL,
     last_modified_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
     CONSTRAINT chk_access_requests_status
         CHECK (status IN ('SUBMITTED', 'APPROVED', 'REJECTED', 'PROVISIONED', 'REVOKED', 'EXPIRED'))
);

CREATE TABLE approvals (
   id BIGSERIAL PRIMARY KEY,
   access_request_id BIGINT NOT NULL UNIQUE REFERENCES access_requests(id) ON DELETE CASCADE,
   approver_id BIGINT NOT NULL REFERENCES app_users(id),
   decision VARCHAR(30) NOT NULL,
   decision_notes TEXT,
   decided_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
   CONSTRAINT chk_approvals_decision
       CHECK (decision IN ('APPROVED', 'REJECTED'))
);

CREATE TABLE provisioning_events (
     id BIGSERIAL PRIMARY KEY,
     access_request_id BIGINT NOT NULL REFERENCES access_requests(id) ON DELETE CASCADE,
     actor_id BIGINT NOT NULL REFERENCES app_users(id),
     action VARCHAR(30) NOT NULL,
     notes TEXT,
     event_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
     CONSTRAINT chk_provisioning_events_action
         CHECK (action IN ('PROVISIONED', 'REVOKED', 'EXPIRED'))
);

CREATE TABLE audit_logs (
    id BIGSERIAL PRIMARY KEY,
    actor_id BIGINT NULL REFERENCES app_users(id),
    action VARCHAR(100) NOT NULL,
    target_type VARCHAR(100),
    target_id BIGINT,
    details TEXT,
    success BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_app_users_role_id ON app_users(role_id);
CREATE INDEX idx_app_users_manager_id ON app_users(manager_id);

CREATE INDEX idx_access_requests_requestor_id ON access_requests(requestor_id);
CREATE INDEX idx_access_requests_resource_id ON access_requests(resource_id);
CREATE INDEX idx_access_requests_status ON access_requests(status);
CREATE INDEX idx_access_requests_submitted_at ON access_requests(submitted_at);

CREATE INDEX idx_provisioning_events_access_request_id ON provisioning_events(access_request_id);
CREATE INDEX idx_provisioning_events_actor_id ON provisioning_events(actor_id);

CREATE INDEX idx_audit_logs_actor_id ON audit_logs(actor_id);
CREATE INDEX idx_audit_logs_created_at ON audit_logs(created_at);
CREATE INDEX idx_audit_logs_action ON audit_logs(action);