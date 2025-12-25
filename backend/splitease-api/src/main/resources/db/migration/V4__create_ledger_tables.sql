-- Ledger entries table
CREATE TABLE ledger_entries (
    id UUID PRIMARY KEY,
    from_user_id UUID NOT NULL REFERENCES users(id),
    to_user_id UUID NOT NULL REFERENCES users(id),
    amount_minor BIGINT NOT NULL,
    currency VARCHAR(3) NOT NULL,
    group_id UUID REFERENCES groups(id),
    expense_id UUID REFERENCES expenses(id),
    settlement_id UUID,
    type VARCHAR(20) NOT NULL,
    description VARCHAR(500),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    version BIGINT DEFAULT 0
);

CREATE INDEX idx_ledger_group ON ledger_entries(group_id);
CREATE INDEX idx_ledger_expense ON ledger_entries(expense_id);
CREATE INDEX idx_ledger_from_user ON ledger_entries(from_user_id);
CREATE INDEX idx_ledger_to_user ON ledger_entries(to_user_id);

-- Pair balances table (materialized view of pairwise debts)
CREATE TABLE pair_balances (
    id UUID PRIMARY KEY,
    user_a_id UUID NOT NULL REFERENCES users(id),
    user_b_id UUID NOT NULL REFERENCES users(id),
    group_id UUID REFERENCES groups(id),
    net_amount_minor BIGINT NOT NULL DEFAULT 0,
    currency VARCHAR(3) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    UNIQUE(user_a_id, user_b_id, group_id, currency)
);

CREATE INDEX idx_pair_balance_users ON pair_balances(user_a_id, user_b_id);
CREATE INDEX idx_pair_balance_group ON pair_balances(group_id);
