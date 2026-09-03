import { createRouter, createWebHistory } from 'vue-router';
import { useAuthStore } from '../stores/auth';

const routes = [
  { path: '/', name: 'home', component: () => import('../views/HomeView.vue') },
  { path: '/shop', name: 'shop', component: () => import('../views/ShopView.vue') },
  { path: '/product/:slug', name: 'product-detail', component: () => import('../views/ProductDetailView.vue') },
  { path: '/cart', name: 'cart', component: () => import('../views/CartView.vue') },
  { path: '/checkout', name: 'checkout', component: () => import('../views/CheckoutView.vue') },
  { path: '/about', name: 'about', component: () => import('../views/AboutView.vue') },
  { path: '/account', name: 'account', component: () => import('../views/AccountView.vue') },
  { path: '/reset-password', name: 'reset-password', component: () => import('../views/ResetPasswordView.vue') },
  { path: '/terms', name: 'terms', component: () => import('../views/TermsView.vue') },
  { path: '/privacy', name: 'privacy', component: () => import('../views/PrivacyView.vue') },
  { path: '/admin', name: 'admin', component: () => import('../views/AdminView.vue'), meta: { admin: true } },
  { path: '/:pathMatch(.*)*', redirect: '/' },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 };
  },
});

// Admin routes require a logged-in admin.
router.beforeEach(async (to) => {
  if (to.meta.admin) {
    const auth = useAuthStore();
    if (!auth.user) {
      await auth.refresh();
    }
    if (!auth.user || auth.user.role !== 'admin') {
      return { name: 'home' };
    }
  }
  return true;
});

import { updateMeta } from '../utils/seo';

const pageTitles = {
  home: 'Botanical Skincare & Handcrafted Bathware',
  shop: 'Shop All Products & Bath Tools',
  cart: 'Your Shopping Bag',
  checkout: 'Secure Checkout',
  about: 'Our Story & Craft Atelier',
  account: 'My Account',
  'reset-password': 'Reset Password',
  terms: 'Terms of Service',
  privacy: 'Privacy Policy',
  admin: 'Store Management Console',
};

router.afterEach((to) => {
  if (to.name !== 'product-detail' && pageTitles[to.name]) {
    updateMeta({
      title: pageTitles[to.name],
    });
  }
});

export default router;
