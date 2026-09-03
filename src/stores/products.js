import { defineStore } from 'pinia';
import api from '../api/client';
import { DEFAULT_CATALOG } from '../data/products';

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
