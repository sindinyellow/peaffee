import { DEFAULT_CATALOG } from '../data/products';

// Categories hidden from the storefront (no stock yet). The admin panel still
// lists them. To bring a category back, remove its key: new Set([]).
export const HIDDEN_CATEGORIES = new Set(['product']);

export const isCategoryVisible = (key) => !HIDDEN_CATEGORIES.has(key);

// Slugs of hidden built-in products, used to drop them from saved carts.
export const HIDDEN_SLUGS = new Set(
  DEFAULT_CATALOG.filter((p) => !isCategoryVisible(p.category)).map((p) => p.slug)
);
