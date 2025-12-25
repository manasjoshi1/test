-- Expenses table
CREATE TABLE expenses (
    id UUID PRIMARY KEY,
    description VARCHAR(200) NOT NULL,
    total_amount_minor BIGINT NOT NULL,
    currency VARCHAR(3) NOT NULL,
    expense_date DATE NOT NULL,
    group_id UUID REFERENCES groups(id),
    created_by UUID NOT NULL REFERENCES users(id),
    split_type VARCHAR(20) NOT NULL,
    category VARCHAR(50),
    notes VARCHAR(500),
    receipt_file_id UUID,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    version BIGINT DEFAULT 0
);

CREATE INDEX idx_expense_group ON expenses(group_id);
CREATE INDEX idx_expense_created_by ON expenses(created_by);
CREATE INDEX idx_expense_date ON expenses(expense_date);

-- Expense shares table
CREATE TABLE expense_shares (
    id UUID PRIMARY KEY,
    expense_id UUID NOT NULL REFERENCES expenses(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id),
    paid_amount_minor BIGINT NOT NULL DEFAULT 0,
    owed_amount_minor BIGINT NOT NULL DEFAULT 0,
    percentage INTEGER,
    share_count INTEGER
);

CREATE INDEX idx_expense_shares_expense ON expense_shares(expense_id);
CREATE INDEX idx_expense_shares_user ON expense_shares(user_id);
