-- V6__add_order_stock_reserved.sql
-- True while an unpaid order holds stock that was already deducted ahead of the PayPal capture.
ALTER TABLE orders ADD COLUMN IF NOT EXISTS stock_reserved BOOLEAN NOT NULL DEFAULT false;
