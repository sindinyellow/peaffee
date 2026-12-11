import { defineStore } from 'pinia';
import api from '../api/client';
import { DEFAULT_CATALOG } from '../data/products';
import { useCartStore } from './cart';

export const useProductStore = defineStore('products', {
  state: () => ({
    list: DEFAULT_CATALOG,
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
          this.list = data.products;
          this.loaded = true;
          // The API only returns active products: drop anything taken down
          // (e.g. the retired skincare line) from a visitor's saved bag so it
          // doesn't show as a blank line or fail at checkout.
          useCartStore().removeUnavailable(new Set(this.list.map((p) => p.slug)));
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
