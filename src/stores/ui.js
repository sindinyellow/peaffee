import { defineStore } from 'pinia';

/** Lightweight UI state — currently just a global toast message. */
export const useUiStore = defineStore('ui', {
  state: () => ({
    toast: null,
    toastAction: null,
    toastTimer: null,
    cartDrawerOpen: false,
  }),
  actions: {
    showToast(message, action = null) {
      this.toast = message;
      this.toastAction = action;
      clearTimeout(this.toastTimer);
      this.toastTimer = setTimeout(() => {
        this.toast = null;
        this.toastAction = null;
      }, 2600);
    },
    openCart() {
      this.cartDrawerOpen = true;
    },
    closeCart() {
      this.cartDrawerOpen = false;
    },
    toggleCart() {
      this.cartDrawerOpen = !this.cartDrawerOpen;
    },
  },
});
