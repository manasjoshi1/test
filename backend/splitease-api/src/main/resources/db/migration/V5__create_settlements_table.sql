-- Settlements table
CREATE TABLE settlements (
    id UUID PRIMARY KEY,
    from_user_id UUID NOT NULL REFERENCES users(id),
    to_user_id UUID NOT NULL REFERENCES users(id),
    amount_minor BIGINT NOT NULL,
    currency VARCHAR(3) NOT NULL,
    group_id UUID REFERENCES groups(id),
    settlement_date DATE NOT NULL,
    notes VARCHAR(500),
    payment_method VARCHAR(20),
    created_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    version BIGINT DEFAULT 0
);

CREATE INDEX idx_settlement_group ON settlements(group_id);
CREATE INDEX idx_settlement_from ON settlements(from_user_id);
CREATE INDEX idx_settlement_to ON settlements(to_user_id);

-- Add foreign key constraint for settlement_id in ledger_entries
ALTER TABLE ledger_entries 
    ADD CONSTRAINT fk_ledger_settlement 
    FOREIGN KEY (settlement_id) REFERENCES settlements(id);
