-- Only explicitly non-shipping items may skip delivery. Snapshot the decision on each order.
ALTER TABLE products ADD COLUMN requires_shipping BOOLEAN NOT NULL DEFAULT TRUE;
UPDATE products SET requires_shipping = FALSE WHERE slug = 'paypal-test-1-usd';
ALTER TABLE orders
    ADD COLUMN requires_shipping BOOLEAN NOT NULL DEFAULT TRUE,
    ALTER COLUMN customer_name DROP NOT NULL,
    ALTER COLUMN country DROP NOT NULL,
    ALTER COLUMN shipping_address DROP NOT NULL,
    ADD CONSTRAINT orders_shipping_details CHECK (NOT requires_shipping OR
        (customer_name IS NOT NULL AND country IS NOT NULL AND shipping_address IS NOT NULL));

-- A PayPal popup is not an order. Bind its quote to a short-lived, private checkout key.
-- Only cart lines and prices are held here, never PayPal contact or card details.
CREATE TABLE paypal_checkouts (
    checkout_key UUID PRIMARY KEY,
    order_no TEXT NOT NULL UNIQUE,
    paypal_order_id TEXT NOT NULL UNIQUE,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    cart_json TEXT NOT NULL,
    total_cents INTEGER NOT NULL CHECK (total_cents > 0),
    requires_shipping BOOLEAN NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL DEFAULT (now() + INTERVAL '3 hours')
);
CREATE INDEX idx_paypal_checkouts_expires ON paypal_checkouts(expires_at);
