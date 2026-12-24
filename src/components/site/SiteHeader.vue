<template>
  <header class="shop-header">
    <div class="shop-container shop-header-inner">
      <router-link class="shop-brand" to="/" aria-label="Peaffee home">
        <img :src="`${R2}/peaffee-logo.svg`" alt="PEAFFEE" width="148" height="36">
      </router-link>
      <nav class="shop-nav" aria-label="Site navigation">
        <router-link to="/" class="nav-link">{{ i18n.t('Home', '首页') }}</router-link>

        <router-link to="/shop" class="nav-link">{{ i18n.t('All Products', '全部产品') }}</router-link>

        <router-link to="/about" class="nav-link">{{ i18n.t('Our Story', '品牌故事') }}</router-link>
        <router-link to="/" class="nav-link" @click.prevent="goContact">{{ i18n.t('Contact', '联系我们') }}</router-link>
        <router-link to="/account" class="nav-link">{{ i18n.t('Account', '账户') }}</router-link>
        <router-link v-if="auth.user?.role === 'admin'" to="/admin" class="nav-link">Admin</router-link>
      </nav>
      <div class="shop-header-actions">
        <!-- Direct Mobile Shop Link (Visible on mobile header without opening menu) -->
        <router-link to="/shop" class="mobile-header-shop-btn">
          {{ i18n.t('All Products', '全部产品') }}
        </router-link>

        <!-- Multi-language Dropdown Selector -->
        <div class="lang-selector-dropdown" ref="langDropdownRef">
          <button class="shop-lang-button" type="button" @click.stop="toggleLangMenu" :aria-expanded="langMenuOpen">
            <span>{{ i18n.currentLangObj.label }}</span>
            <svg class="lang-arrow" :class="{ open: langMenuOpen }" width="10" height="6" viewBox="0 0 10 6" fill="none">
              <path d="M1 1L5 5L9 1" stroke="currentColor" stroke-width="1.2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
          </button>
          <ul v-if="langMenuOpen" class="lang-dropdown-menu" @click.stop>
            <li v-for="item in LANGUAGES" :key="item.code">
              <button
                type="button"
                class="lang-dropdown-item"
                :class="{ active: i18n.lang === item.code }"
                @click="selectLang(item.code)"
              >
                <span class="lang-code-badge">{{ item.label }}</span>
                <span class="lang-name">{{ item.name }}</span>
              </button>
            </li>
          </ul>
        </div>

        <!-- Multi-currency Dropdown Selector -->
        <div class="lang-selector-dropdown" ref="currencyDropdownRef">
          <button class="shop-lang-button" type="button" @click.stop="toggleCurrencyMenu" :aria-expanded="currencyMenuOpen">
            <span>{{ currencyStore.currency }}</span>
            <svg class="lang-arrow" :class="{ open: currencyMenuOpen }" width="10" height="6" viewBox="0 0 10 6" fill="none">
              <path d="M1 1L5 5L9 1" stroke="currentColor" stroke-width="1.2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
          </button>
          <ul v-if="currencyMenuOpen" class="lang-dropdown-menu" @click.stop>
            <li v-for="item in CURRENCIES" :key="item.code">
              <button
                type="button"
                class="lang-dropdown-item"
                :class="{ active: currencyStore.currency === item.code }"
                @click="selectCurrency(item.code)"
              >
                <span class="lang-code-badge">{{ item.flag }}</span>
                <span class="lang-name">{{ item.label }}</span>
              </button>
            </li>
          </ul>
        </div>

        <button
          type="button"
          class="bag-button"
          :class="{ bump: isBumping }"
          aria-label="Open shopping bag"
          @click="ui.openCart"
        >
          <span class="bag-text">{{ i18n.t('Bag', '购物袋') }}</span>
          <span class="bag-count">{{ cart.count }}</span>
        </button>

        <!-- Fixed PDP Close / Back to Shop Button inside Header -->
        <button
          v-if="isProductDetail"
          type="button"
          class="header-pdp-close-btn"
          :aria-label="i18n.t('Back to Shop', '返回商城')"
          :title="i18n.t('Back to Shop', '返回商城')"
          @click="handleClosePdp"
        >
          <span class="pdp-close-cross">✕</span>
          <span class="pdp-close-text">{{ i18n.t('Shop', '返回商城') }}</span>
        </button>

        <button ref="toggleBtnRef" class="mobile-nav-toggle" type="button" :class="{ active: menuOpen }"
                :aria-label="i18n.t('Toggle navigation menu', '切换导航菜单')" :aria-expanded="menuOpen" @click="menuOpen = !menuOpen">
          <span class="bar"></span><span class="bar"></span><span class="bar"></span>
        </button>
      </div>
    </div>

    <!-- Mobile full-screen navigation drawer -->
    <transition name="drawer">
      <div v-if="menuOpen" ref="drawerRef" class="mobile-drawer" role="dialog" aria-modal="true" aria-label="Menu" tabindex="-1" @click="closeMenu">
        <nav class="mobile-nav" aria-label="Mobile navigation">
          <router-link to="/" class="mobile-link" @click="closeMenu">{{ i18n.t('Home', '首页') }}</router-link>
          <router-link to="/shop" class="mobile-link" @click="closeMenu">{{ i18n.t('All Products', '全部产品') }}</router-link>
          <router-link to="/account" class="mobile-link" @click="closeMenu">{{ i18n.t('Account', '账户') }}</router-link>
          <router-link to="/about" class="mobile-link" @click="closeMenu">{{ i18n.t('Our Story', '品牌故事') }}</router-link>
          <router-link to="/" class="mobile-link" @click.prevent="goContact">{{ i18n.t('Contact', '联系我们') }}</router-link>
          <router-link v-if="auth.user?.role === 'admin'" to="/admin" class="mobile-link" @click="closeMenu">Admin</router-link>

          <div class="mobile-cat-block">
            <p class="mobile-cat-title">{{ i18n.t('Shop by category', '按类目选购') }}</p>
            <div class="mobile-cat-links">
              <router-link
                v-for="c in categories"
                :key="c.key"
                :to="{ path: '/shop', query: c.key === 'all' ? {} : { category: c.key } }"
                class="mobile-cat-link"
                @click="closeMenu"
              >{{ c.label }}</router-link>
            </div>
          </div>

          <!-- Mobile Language & Currency Selection -->
          <div class="mobile-locales-block">
            <div class="mobile-locale-row">
              <span class="mobile-locale-label">{{ i18n.t('Language', '语言') }}</span>
              <div class="mobile-locale-pills">
                <button
                  v-for="item in LANGUAGES"
                  :key="item.code"
                  type="button"
                  class="mobile-locale-pill"
                  :class="{ active: i18n.lang === item.code }"
                  @click="selectLang(item.code)"
                >{{ item.label }}</button>
              </div>
            </div>
            <div class="mobile-locale-row">
              <span class="mobile-locale-label">{{ i18n.t('Currency', '货币') }}</span>
              <div class="mobile-locale-pills">
                <button
                  v-for="item in CURRENCIES"
                  :key="item.code"
                  type="button"
                  class="mobile-locale-pill"
                  :class="{ active: currencyStore.currency === item.code }"
                  @click="selectCurrency(item.code)"
                >{{ item.code }}</button>
              </div>
            </div>
          </div>

          <div class="mobile-auth">
            <template v-if="auth.user">
              <span class="mobile-auth-email">{{ auth.user.email }}</span>
              <button type="button" class="mobile-auth-btn" @click="logout">{{ i18n.t('Sign out', '退出登录') }}</button>
            </template>
            <router-link v-else to="/account" class="mobile-auth-btn" @click="closeMenu">{{ i18n.t('Sign in', '登录') }}</router-link>
          </div>
        </nav>
      </div>
    </transition>
  </header>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted, nextTick } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useAuthStore } from '../../stores/auth';
import { useCartStore } from '../../stores/cart';
import { useCurrencyStore, CURRENCIES } from '../../stores/currency';
import { useI18n, LANGUAGES } from '../../stores/i18n';
import { useUiStore } from '../../stores/ui';
import { R2 } from '../../config/images';
import { isCategoryVisible } from '../../config/catalog';

const i18n = useI18n();
const cart = useCartStore();
const currencyStore = useCurrencyStore();
const auth = useAuthStore();
const ui = useUiStore();
const route = useRoute();
const router = useRouter();

const isProductDetail = computed(() => route.name === 'product-detail' || (route.path && route.path.startsWith('/product/')));

function handleClosePdp() {
  if (window.history.length > 1 && window.history.state?.back) {
    router.back();
  } else {
    router.push('/shop');
  }
}

const menuOpen = ref(false);
const langMenuOpen = ref(false);
const currencyMenuOpen = ref(false);
const langDropdownRef = ref(null);
const currencyDropdownRef = ref(null);
const toggleBtnRef = ref(null);
const drawerRef = ref(null);
const isBumping = ref(false);

watch(
  () => cart.count,
  (newVal, oldVal) => {
    if (newVal > (oldVal || 0)) {
      isBumping.value = true;
      setTimeout(() => {
        isBumping.value = false;
      }, 450);
    }
  }
);

const categories = computed(() => [
  { key: 'all', label: i18n.t('All products', '全部产品') },
  { key: 'tools', label: i18n.t('Body care tools', '护理器具') },
  { key: 'product', label: i18n.t('Body care product', '护理产品') },
  { key: 'hair', label: i18n.t('Hair care', '秀发护理') },
].filter((c) => isCategoryVisible(c.key)));

function toggleLangMenu() {
  langMenuOpen.value = !langMenuOpen.value;
  if (langMenuOpen.value) currencyMenuOpen.value = false;
}

function toggleCurrencyMenu() {
  currencyMenuOpen.value = !currencyMenuOpen.value;
  if (currencyMenuOpen.value) langMenuOpen.value = false;
}

function selectLang(code) {
  i18n.setLang(code);
  langMenuOpen.value = false;
}

function selectCurrency(code) {
  currencyStore.setCurrency(code);
  currencyMenuOpen.value = false;
}

function closeMenu() {
  menuOpen.value = false;
}

function goContact() {
  closeMenu();
  const scroll = () => {
    const el = document.getElementById('contact');
    if (el) el.scrollIntoView({ behavior: 'smooth' });
  };
  if (router.currentRoute.value.path === '/') {
    scroll();
  } else {
    router.push('/').then(() => setTimeout(scroll, 120));
  }
}

function onKeydown(e) {
  if (e.key === 'Escape' && menuOpen.value) closeMenu();
}

async function logout() {
  await auth.logout();
  closeMenu();
}

// Lock body scroll while the drawer is open, and move focus into it.
watch(menuOpen, (open) => {
  document.body.style.overflow = open ? 'hidden' : '';
  if (open) {
    nextTick(() => drawerRef.value?.focus());
  } else {
    toggleBtnRef.value?.focus();
  }
});

function handleClickOutside(event) {
  if (langDropdownRef.value && !langDropdownRef.value.contains(event.target)) {
    langMenuOpen.value = false;
  }
  if (currencyDropdownRef.value && !currencyDropdownRef.value.contains(event.target)) {
    currencyMenuOpen.value = false;
  }
}

// Close the drawer if navigation happens outside a drawer link (e.g. logo tap).
const removeAfterEach = router.afterEach(() => {
  if (menuOpen.value) menuOpen.value = false;
});

onMounted(() => {
  document.addEventListener('click', handleClickOutside);
  document.addEventListener('keydown', onKeydown);
});

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside);
  document.removeEventListener('keydown', onKeydown);
  removeAfterEach();
  document.body.style.overflow = '';
});
</script>

