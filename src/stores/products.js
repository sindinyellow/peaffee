import { defineStore } from 'pinia';
import api from '../api/client';
import { DEFAULT_CATALOG } from '../data/products';

// Rebranded product photography (label text replaced with PEAFFEE, with new
// bathroom-scene backgrounds) is served from local /assets/rebrand/ instead
// of the R2 originals. Tools stay on their original photos.
const REBRANDED = new Set([
  'body-elixir', 'bodylotion', 'botanical-essence', 'cleanser', 'cream',
  'eyecream', 'hero', 'mask', 'overnight-veil', 'peptide-lift', 'sunscreen', 'toner',
]);

export function rebrandImage(url) {
  if (!url) return url;
  const m = String(url).match(/\/assets\/([A-Za-z0-9_-]+)\.(webp|png|jpe?g)$/i);
  if (m && REBRANDED.has(m[1].toLowerCase())) {
    return `/assets/rebrand/${m[1]}.webp`;
  }
  return url;
}

function withRebrand(products) {
  return (products || []).map((p) => ({ ...p, image_url: rebrandImage(p.image_url) }));
}

export const useProductStore = defineStore('products', {
  state: () => ({
    list: withRebrand(DEFAULT_CATALOG),
    loading: false,
    loaded: false,
  }),
  getters: {
    bySlug: (state) => new Map(state.list.map((p) => [p.slug, p])),
  },
  actions: {
    async fetchProducts(force = false) {
      if (this.loaded && !force) return this.list;
      this.loading = true;
      try {
        const data = await api.get('/products');
        if (data?.products?.length) {
          this.list = withRebrand(data.products);
          this.loaded = true;
        }
      } catch (err) {
        console.warn('API unavailable, keeping default catalog fallback:', err.message);
      } finally {
        this.loading = false;
      }
      return this.list;
    },
    getProduct(slug) {
      return this.bySlug.get(slug);
    },
  },
});
