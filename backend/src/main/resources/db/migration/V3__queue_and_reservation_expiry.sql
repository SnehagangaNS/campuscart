-- Campus Cart PostgreSQL Schema (V3)
-- Controlled enhancement: FCFS multiple-buyer request queue + 48-hour reservation expiry

-- 1. Extend purchase_requests status CHECK constraint to include EXPIRED and CLOSED
ALTER TABLE purchase_requests
    DROP CONSTRAINT IF EXISTS purchase_requests_status_check;

ALTER TABLE purchase_requests
    ADD CONSTRAINT purchase_requests_status_check
    CHECK (status IN ('REQUESTED', 'ACCEPTED', 'REJECTED', 'CANCELLED', 'COMPLETED', 'EXPIRED', 'CLOSED'));

-- 2. Add reservation tracking columns (UTC TIMESTAMPTZ)
ALTER TABLE purchase_requests
    ADD COLUMN IF NOT EXISTS accepted_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS expires_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS expiry_warning_sent_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS promoted_from_queue BOOLEAN NOT NULL DEFAULT FALSE;

-- 3. Backfill accepted_at/expires_at safely for any pre-existing ACCEPTED requests
UPDATE purchase_requests
SET accepted_at = COALESCE(accepted_at, updated_at AT TIME ZONE 'UTC'),
    expires_at = COALESCE(expires_at, (updated_at AT TIME ZONE 'UTC') + INTERVAL '48 hours')
WHERE status = 'ACCEPTED' AND (accepted_at IS NULL OR expires_at IS NULL);

-- 4. Queue ordering and expiry lookup indexes
CREATE INDEX IF NOT EXISTS idx_pr_product_status_queue
    ON purchase_requests(product_id, status, created_at ASC, id ASC);

CREATE INDEX IF NOT EXISTS idx_pr_status_expires_at
    ON purchase_requests(status, expires_at)
    WHERE status = 'ACCEPTED';

-- 5. Database-level concurrency guards (partial unique indexes)
CREATE UNIQUE INDEX IF NOT EXISTS uq_pr_one_accepted_per_product
    ON purchase_requests(product_id)
    WHERE status = 'ACCEPTED';

CREATE UNIQUE INDEX IF NOT EXISTS uq_pr_one_active_per_buyer_product
    ON purchase_requests(product_id, buyer_id)
    WHERE status IN ('REQUESTED', 'ACCEPTED');

-- 6. Extend transactions status CHECK constraint to include EXPIRED
ALTER TABLE transactions
    DROP CONSTRAINT IF EXISTS transactions_status_check;

ALTER TABLE transactions
    ADD CONSTRAINT transactions_status_check
    CHECK (status IN ('PENDING_CONFIRMATION', 'COMPLETED', 'CANCELLED', 'EXPIRED'));
