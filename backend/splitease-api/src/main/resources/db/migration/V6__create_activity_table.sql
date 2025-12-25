-- Activity items table
CREATE TABLE activity_items (
    id UUID PRIMARY KEY,
    type VARCHAR(30) NOT NULL,
    user_id UUID NOT NULL REFERENCES users(id),
    group_id UUID REFERENCES groups(id),
    expense_id UUID REFERENCES expenses(id),
    settlement_id UUID REFERENCES settlements(id),
    description VARCHAR(500) NOT NULL,
    amount_minor BIGINT,
    currency VARCHAR(3),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    version BIGINT DEFAULT 0
);

CREATE INDEX idx_activity_group ON activity_items(group_id);
CREATE INDEX idx_activity_user ON activity_items(user_id);
CREATE INDEX idx_activity_created ON activity_items(created_at DESC);
