/**
 * Central site / business configuration.
 * ⚠️ Replace the placeholders below with your REAL business information before launch.
 */
export const SITE = {
  brand: 'PEAFFEE',
  tagline: 'Natural crystal and handcrafted bath tools for a slower daily ritual.',

  // ---- Contact (TODO: replace with real values) ----
  email: 'concierge@peaffee.com',
  phone: '+1 (234) 567-890',
  whatsappLink: 'https://wa.me/1234567890',
  social: {
    instagram: 'https://instagram.com',
    pinterest: 'https://pinterest.com',
  },

  // ---- Business ----
  currency: 'USD',
  domain: 'https://sindir.cn',
  copyright: '© 2026 Peaffee',

  // ---- Catalog ----
  // The brand now focuses on natural crystal tools and bath brushes. The legacy
  // skincare line is still in the database but hidden from the storefront
  // (shop, home, recommendations, product pages). Remove a slug here to show it again.
  hiddenProductSlugs: [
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
    'the-overnight-veil',
  ],
};
