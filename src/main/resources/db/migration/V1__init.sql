-- =====================================================================
-- V1__init.sql  |  GymPay - multi-tenant gym management (v1)
-- Scope: members, plans, subscriptions, payments, multiple gyms.
-- Not in v1: check-in / QR / fingerprint, discounts, debt ("fiado").
--
-- Golden rules:
--   * EVERY sale is a subscription (one purchased period). A renewal is a
--     NEW subscription row, never an update of the old one.
--   * Prices are fixed: subscriptions.price is the plan price frozen at sale.
--   * Every sale is paid IN FULL at the moment of sale (enforce in service):
--     subscription + payment are created in the same transaction.
--   * Payments are immutable (INSERT only) - enforced by a trigger below.
--   * Money in whole pesos (BIGINT): COP has no decimals.
--   * Tenant isolation is enforced by composite FKs (tenant_id, id),
--     including the created_by / "who did it" columns.
--   * "Today" is always computed in the app with the tenant timezone,
--     never with CURRENT_DATE (that one uses the DB server timezone).
-- =====================================================================

-- 1. Gyms (tenants) + basic branding
CREATE TABLE tenants
(
    id              UUID PRIMARY KEY      DEFAULT gen_random_uuid(),
    name            VARCHAR(100) NOT NULL,
    slug            VARCHAR(50)  NOT NULL UNIQUE CHECK (slug ~ '^[a-z0-9-]{3,50}$'), -- URL / gym code at login
    timezone        VARCHAR(50)  NOT NULL DEFAULT 'America/Bogota',
    -- branding
    logo_url        VARCHAR(500),                                                    -- file lives in storage, only URL here
    primary_color   VARCHAR(7)   NOT NULL DEFAULT '#2563EB' CHECK (primary_color ~ '^#[0-9A-Fa-f]{6}$'),
    secondary_color VARCHAR(7) CHECK (secondary_color ~ '^#[0-9A-Fa-f]{6}$'),
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. Staff users (admin, receptionist)
--    Same email may exist in different tenants, never twice in the same one.
CREATE TABLE users
(
    id            UUID PRIMARY KEY      DEFAULT gen_random_uuid(),
    tenant_id     UUID         NOT NULL REFERENCES tenants (id),
    email         VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN', 'RECEPTIONIST')),
    is_active     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (tenant_id, id)
);
CREATE UNIQUE INDEX uq_users_tenant_email ON users (tenant_id, lower(email));

-- 3. Members, registered by an admin or receptionist. No member login in v1.
--    archived_at instead of DELETE (payment history must be kept). If the same
--    document registers again, reactivate the archived row.
CREATE TABLE members
(
    id              UUID PRIMARY KEY     DEFAULT gen_random_uuid(),
    tenant_id       UUID        NOT NULL REFERENCES tenants (id),
    document_number VARCHAR(20) NOT NULL,
    first_name      VARCHAR(50) NOT NULL,
    last_name       VARCHAR(50) NOT NULL,
    phone           VARCHAR(20),
    created_by      UUID,
    archived_at     TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (tenant_id, id), -- enables composite FKs
    UNIQUE (tenant_id, document_number),
    FOREIGN KEY (tenant_id, created_by) REFERENCES users (tenant_id, id)
);

-- 4. Plan catalog: e.g. Day Pass (1), Weekly (7), Monthly (30)
CREATE TABLE plans
(
    id            UUID PRIMARY KEY     DEFAULT gen_random_uuid(),
    tenant_id     UUID        NOT NULL REFERENCES tenants (id),
    name          VARCHAR(50) NOT NULL,
    price         BIGINT      NOT NULL CHECK (price > 0),
    duration_days INT         NOT NULL CHECK (duration_days > 0),
    is_active     BOOLEAN     NOT NULL DEFAULT TRUE, -- retire a plan without deleting it
    UNIQUE (tenant_id, id)
);

-- 5. Subscriptions = one sold period of a plan
--    member_id NULL => anonymous day pass: no member data is stored.
--                      (service rule: only plans with duration_days = 1)
--    price          => plan price frozen at sale time, so changing the plan
--                      price later never alters past sales.
--    Calendar-day validity: end_date is INCLUSIVE (valid until 23:59 of that
--    day in the tenant timezone).
--      Day pass: start_date = end_date = today
--      Weekly:   end_date = start_date + 6
--      Monthly:  end_date = start_date + 29
--    Renewal: if the member has active subscriptions, the new one starts the
--    day after the MAX(end_date) of them (not just the latest one created);
--    if everything already expired, it starts today.
CREATE TABLE subscriptions
(
    id           UUID PRIMARY KEY     DEFAULT gen_random_uuid(),
    tenant_id    UUID        NOT NULL REFERENCES tenants (id),
    member_id    UUID,
    plan_id      UUID        NOT NULL,
    price        BIGINT      NOT NULL CHECK (price > 0),
    start_date   DATE        NOT NULL,
    end_date     DATE        NOT NULL,
    status       VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'CANCELLED')),
    cancelled_at TIMESTAMPTZ,
    created_by   UUID,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (end_date >= start_date),
    CHECK ((status = 'CANCELLED') = (cancelled_at IS NOT NULL)),
    CHECK (member_id IS NOT NULL OR start_date = end_date),
    UNIQUE (tenant_id, id),
    FOREIGN KEY (tenant_id, member_id) REFERENCES members (tenant_id, id),
    FOREIGN KEY (tenant_id, plan_id) REFERENCES plans (tenant_id, id),
    FOREIGN KEY (tenant_id, created_by) REFERENCES users (tenant_id, id)
);
-- "Expired" is NOT stored: it is end_date < today (in the tenant timezone).
-- Income reports: a CANCELLED subscription still has its payment row (payments
-- are immutable), so reports must JOIN subscriptions and filter status = 'ACTIVE'.
-- Real refunds (money going back out) are a v2 feature.

-- 6. Payments: money that actually came in. Immutable.
--    Reaches the plan through its subscription (payment -> subscription -> plan).
--    v1 creates exactly one payment per subscription, for the full price.
--    (No UNIQUE on subscription_id, so partial payments remain possible in v2.)
CREATE TABLE payments
(
    id              UUID PRIMARY KEY     DEFAULT gen_random_uuid(),
    tenant_id       UUID        NOT NULL REFERENCES tenants (id),
    subscription_id UUID        NOT NULL,
    amount          BIGINT      NOT NULL CHECK (amount > 0),
    payment_method  VARCHAR(20) NOT NULL CHECK (payment_method IN
                                                ('CASH', 'TRANSFER', 'NEQUI', 'DAVIPLATA', 'BREB', 'PSE',
                                                 'MERCADO_PAGO', 'CARD')),
    reference       VARCHAR(100),
    notes           VARCHAR(255),
    created_by      UUID,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (tenant_id, subscription_id) REFERENCES subscriptions (tenant_id, id),
    FOREIGN KEY (tenant_id, created_by) REFERENCES users (tenant_id, id)
);

CREATE FUNCTION prevent_payment_changes() RETURNS trigger AS
$$
BEGIN
    RAISE EXCEPTION 'payments are immutable (% not allowed)', TG_OP;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_payments_immutable
    BEFORE UPDATE OR DELETE
    ON payments
    FOR EACH ROW
EXECUTE FUNCTION prevent_payment_changes();

-- Indexes for the dashboard and reception lookups
CREATE INDEX idx_payments_tenant_date ON payments (tenant_id, created_at);
CREATE INDEX idx_payments_subscription ON payments (tenant_id, subscription_id);
CREATE INDEX idx_subs_tenant_end ON subscriptions (tenant_id, end_date);
CREATE INDEX idx_subs_member ON subscriptions (tenant_id, member_id, end_date);
CREATE INDEX idx_members_name ON members (tenant_id, last_name, first_name);
