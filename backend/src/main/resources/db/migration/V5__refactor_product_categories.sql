-- V5__refactor_product_categories.sql
-- Refactor product categories from legacy (face / body / protection) to semantic
-- (tools / product / hair) and fix sort_order so tools (0..8) and products (9..20)
-- do not interleave.

-- 1. Assign canonical category and clean sort_order for all 21 catalog products
UPDATE products SET category = 'tools', sort_order = 0, updated_at = now() WHERE slug = 'the-cloud-rose-quartz-sculptor';
UPDATE products SET category = 'tools', sort_order = 1, updated_at = now() WHERE slug = 'the-heart-amethyst-sculptor';
UPDATE products SET category = 'tools', sort_order = 2, updated_at = now() WHERE slug = 'the-rose-quartz-facial-guasha';
UPDATE products SET category = 'hair',  sort_order = 3, updated_at = now() WHERE slug = 'the-rose-petal-detangling-brush';
UPDATE products SET category = 'tools', sort_order = 4, updated_at = now() WHERE slug = 'the-amethyst-sculpting-board';
UPDATE products SET category = 'tools', sort_order = 5, updated_at = now() WHERE slug = 'the-amethyst-facial-guasha';
UPDATE products SET category = 'tools', sort_order = 6, updated_at = now() WHERE slug = 'the-jade-facial-guasha';
UPDATE products SET category = 'tools', sort_order = 7, updated_at = now() WHERE slug = 'the-botanical-bath-brush';
UPDATE products SET category = 'tools', sort_order = 8, updated_at = now() WHERE slug = 'the-soft-bristle-body-brush';

UPDATE products SET category = 'product', sort_order = 9,  updated_at = now() WHERE slug = 'the-active-serum';
UPDATE products SET category = 'product', sort_order = 10, updated_at = now() WHERE slug = 'the-luxury-cream';
UPDATE products SET category = 'product', sort_order = 11, updated_at = now() WHERE slug = 'the-gentle-cleanser';
UPDATE products SET category = 'product', sort_order = 12, updated_at = now() WHERE slug = 'the-balancing-toner';
UPDATE products SET category = 'product', sort_order = 13, updated_at = now() WHERE slug = 'the-eye-cream';
UPDATE products SET category = 'product', sort_order = 14, updated_at = now() WHERE slug = 'the-protecting-spf-50';
UPDATE products SET category = 'product', sort_order = 15, updated_at = now() WHERE slug = 'the-body-lotion';
UPDATE products SET category = 'product', sort_order = 16, updated_at = now() WHERE slug = 'the-clay-mask';
UPDATE products SET category = 'product', sort_order = 17, updated_at = now() WHERE slug = 'the-botanical-essence';
UPDATE products SET category = 'product', sort_order = 18, updated_at = now() WHERE slug = 'the-peptide-lift';
UPDATE products SET category = 'product', sort_order = 19, updated_at = now() WHERE slug = 'the-body-elixir';
UPDATE products SET category = 'product', sort_order = 20, updated_at = now() WHERE slug = 'the-overnight-veil';

-- 2. Fallback mapping for any custom/extra rows still holding legacy values
UPDATE products SET category = 'tools',   updated_at = now() WHERE category = 'face';
UPDATE products SET category = 'product', updated_at = now() WHERE category = 'body';
UPDATE products SET category = 'hair',    updated_at = now() WHERE category = 'protection';

-- 3. Enforce canonical category constraint
ALTER TABLE products DROP CONSTRAINT IF EXISTS chk_products_category;
ALTER TABLE products ADD CONSTRAINT chk_products_category CHECK (category IN ('tools', 'product', 'hair'));
