import { defineStore } from 'pinia';
import api from '../api/client';
import { DEFAULT_CATALOG } from '../data/products';
import { SITE } from '../config/site';

const HIDDEN = new Set(SITE.hiddenProductSlugs || []);

export const useProductStore = defineStore('products', {
  state: () => ({
    list: DEFAULT_CATALOG,
    loading: false,
    loaded: false,
  }),
  getters: {
    // Full catalog lookup: carts/checkout may still reference hidden items.
    bySlug: (state) => new Map(state.list.map((p) => [p.slug, p])),
    // What the storefront shows (shop grid, home, related, product pages).
    visibleList: (state) => state.list.filter((p) => !HIDDEN.has(p.slug)),
  },
  actions: {
    async fetchProducts(force = false) {
      if (this.loaded && !force) return this.list;
      this.loading = true;
      try {
        const data = await api.get('/products');
        if (data?.products?.length) {
          this.list = data.products;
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
    isHidden(slug) {
      return HIDDEN.has(slug);
    },
  },
});
