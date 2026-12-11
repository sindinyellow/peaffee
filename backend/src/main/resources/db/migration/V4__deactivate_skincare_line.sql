-- The brand now focuses on natural crystal tools and bath brushes.
-- Take the legacy skincare line off the storefront. Rows are kept (order
-- history references them); re-activate a product from the admin console.
UPDATE products
SET status = 'inactive', updated_at = now()
WHERE slug IN (
  'the-active-serum',
  'the-luxury-cream',
  'the-gentle-cleanser',
  'the-balancing-toner',
  'the-eye-cream',
  'the-protecting-spf-50',
  'the-body-lotion',
  'the-clay-mask',
  'the-botanical-essence',
  'the-peptide-lift',
  'the-body-elixir',
  'the-overnight-veil'
);
