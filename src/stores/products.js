import { defineStore } from 'pinia';
import api from '../api/client';

export const useProductStore = defineStore('products', {
  state: () => ({
    list: [],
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
        this.list = data.products || [];
        this.loaded = true;
      } catch (err) {
        console.error('Failed to fetch products:', err);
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
