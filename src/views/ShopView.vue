<template>
  <div class="shop-page">
    <SiteHeader />

    <main id="shop-main">
      <section class="shop-collection" id="collection">
        <div class="shop-container">
          <div class="shop-section-heading">
            <div>
              <span class="shop-eyebrow">{{ i18n.t('Find your everyday formulas', '找到你的日常护理') }}</span>
              <h2>{{ i18n.t('The rituals you return to.', '值得反复使用的护理仪式。') }}</h2>
            </div>
          </div>

          <!-- Toolbar: Filters + Live Search -->
          <div class="shop-toolbar">
            <div class="shop-filters">
              <button
                v-for="f in filters"
                :key="f.key"
                type="button"
                :class="['filter-button', { active: filter === f.key }]"
                @click="setCategory(f.key)"
              >{{ f.label }}</button>
            </div>

            <div class="shop-search-box">
              <svg class="shop-search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="11" cy="11" r="8"></circle>
                <line x1="21" y1="21" x2="16.65" y2="16.65"></line>
              </svg>
              <input
                v-model="searchQuery"
                type="text"
                class="shop-search-input"
                :placeholder="i18n.t('Search products…', '搜索商品、成分…')"
                aria-label="Search products"
              >
              <button
                v-if="searchQuery"
                type="button"
                class="shop-search-clear"
                aria-label="Clear search"
                @click="searchQuery = ''"
              >×</button>
            </div>
          </div>

          <!-- Skeleton Loading State -->
          <div v-if="productStore.loading && !products.length" class="shop-grid">
            <div v-for="n in 8" :key="n" class="skeleton-card">
              <div class="skeleton-box skeleton-card-img"></div>
              <div class="skeleton-box skeleton-card-cat"></div>
              <div class="skeleton-box skeleton-card-title"></div>
              <div class="skeleton-box skeleton-card-desc"></div>
              <div class="skeleton-box skeleton-card-desc-2"></div>
              <div class="skeleton-box skeleton-card-btn"></div>
            </div>
          </div>

          <!-- No Search Results -->
          <div v-else-if="!visibleProducts.length" class="shop-no-search-results">
            <p>{{ i18n.t('No matching products found', '未找到匹配的商品') }}</p>
            <button type="button" class="shop-button shop-button-dark" @click="resetFilters">
              {{ i18n.t('Reset filters', '重置筛选') }}
            </button>
          </div>

          <!-- Product Grid -->
          <div v-else class="shop-grid">
            <article v-for="p in visibleProducts" :key="p.slug" class="product-card">
              <div class="product-card-image">
                <router-link :to="`/product/${p.slug}`" class="product-img-link" :aria-label="titleOf(p)">
                  <img
                    class="product-img-primary"
                    :src="p.image_url"
                    :alt="titleOf(p)"
                    loading="lazy"
                    decoding="async"
                    width="520"
                    height="580"
                  />
                  <img
                    v-if="secondaryImageOf(p)"
                    class="product-img-secondary"
                    :src="secondaryImageOf(p)"
                    :alt="titleOf(p)"
                    loading="lazy"
                    decoding="async"
                    width="520"
                    height="580"
                  />
                </router-link>
                <span class="product-tag">{{ tagOf(p) }}</span>

                <!-- Floating Quick Add Button on Hover -->
                <button
                  type="button"
                  class="quick-add-btn"
                  :aria-label="i18n.t('Quick Add to Bag', '快速加入购物袋')"
                  @click.prevent.stop="addToBag(p)"
                >
                  + {{ i18n.t('Quick Add', '快速加购') }}
                </button>
              </div>

              <div class="product-card-info">
                <span class="product-card-category">{{ categoryOf(p) }}</span>
                <div class="product-card-rating">
                  <span class="rating-stars">★★★★★</span>
                  <span class="rating-score">4.9</span>
                </div>
                <div class="product-card-title-row">
                  <router-link :to="`/product/${p.slug}`" class="product-card-title">{{ titleOf(p) }}</router-link>
                  <span class="product-card-price">{{ money(p.price_cents) }}</span>
                </div>
                <p class="product-card-description">{{ gridDesc(p) }}</p>
                <div class="product-card-actions">
                  <button class="shop-button shop-button-dark" type="button" @click="addToBag(p)">
                    {{ i18n.t('Add to bag', '加入购物袋') }}
                  </button>
                  <button class="product-detail-link" type="button" @click="openProduct(p)">
                    {{ i18n.t('Quick View', '快速预览') }}
                  </button>
                </div>
              </div>
            </article>
          </div>
        </div>
      </section>
    </main>

    <SiteFooter />

    <!-- Product Detail Modal -->
    <div v-if="activeProduct" class="shop-modal open" role="dialog" aria-modal="true" @click.self="closeProduct">
      <div class="shop-modal-card product-modal-card">
        <button class="icon-button modal-close" type="button" aria-label="Close product details" @click="closeProduct">×</button>
        <div class="product-modal-body">
          <img class="product-modal-image" :src="activeProduct.image_url" :alt="titleOf(activeProduct)" width="540" height="600">
          <div class="product-modal-info">
            <span class="shop-eyebrow">{{ categoryOf(activeProduct) }}</span>
            <h2>{{ titleOf(activeProduct) }}</h2>
            <div class="product-modal-rating-row">
              <span class="rating-stars">★★★★★</span>
              <span class="rating-score">4.9 / 5.0 (120+ {{ i18n.t('Customer Reviews', '买家真实口碑') }})</span>
            </div>
            <div class="product-modal-price">{{ money(activeProduct.price_cents) }}</div>
            <p class="product-modal-desc">{{ descOf(activeProduct) }}</p>
            <div class="product-facts">
              <div class="product-fact"><strong>{{ i18n.t('Key ingredients', '核心成分') }}</strong><span>{{ activeOf(activeProduct) }}</span></div>
              <div class="product-fact"><strong>{{ i18n.t('Best for', '适合肤质') }}</strong><span>{{ skinOf(activeProduct) }}</span></div>
              <div class="product-fact"><strong>{{ i18n.t('How to use', '使用方法') }}</strong><span>{{ usageOf(activeProduct) }}</span></div>
            </div>

            <!-- Modal Actions: Quantity Selector + Add To Bag Button -->
            <div class="modal-actions-row">
              <div class="modal-qty-control" aria-label="Select quantity">
                <button type="button" class="modal-qty-btn" @click="modalQty = Math.max(1, modalQty - 1)">−</button>
                <span class="modal-qty-val">{{ modalQty }}</span>
                <button type="button" class="modal-qty-btn" @click="modalQty = modalQty + 1">+</button>
              </div>
              <button class="shop-button shop-button-dark shop-button-full" type="button" @click="addAndClose(activeProduct)">
                {{ i18n.t('Add to bag', '加入购物袋') }} • {{ money(activeProduct.price_cents * modalQty) }}
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import SiteHeader from '../components/site/SiteHeader.vue';
import SiteFooter from '../components/site/SiteFooter.vue';
import { useCartStore } from '../stores/cart';
import { useProductStore } from '../stores/products';
import { isCategoryVisible } from '../config/catalog';
import { useCurrencyStore } from '../stores/currency';
import { useI18n } from '../stores/i18n';
import { R2 } from '../config/images';
import { useUiStore } from '../stores/ui';

const i18n = useI18n();
const cart = useCartStore();
const productStore = useProductStore();
const currencyStore = useCurrencyStore();
const ui = useUiStore();
const route = useRoute();
const router = useRouter();

const filter = ref('all');
const searchQuery = ref('');
const activeProduct = ref(null);
const modalQty = ref(1);

watch(
  () => route.query.category,
  (v) => {
    const mapped = { face: 'tools', body: 'product', protection: 'hair' }[v] || v;
    filter.value = ['all', 'tools', 'product', 'hair'].includes(mapped) && isCategoryVisible(mapped) ? mapped : 'all';
  },
  { immediate: true }
);

function setCategory(key) {
  filter.value = key;
  router.replace({
    path: '/shop',
    query: key === 'all' ? {} : { category: key },
  });
}

function resetFilters() {
  filter.value = 'all';
  searchQuery.value = '';
  router.replace({ path: '/shop' });
}

const filters = computed(() => [
  { key: 'all', label: i18n.t('All products', '全部产品') },
  { key: 'tools', label: i18n.t('Body care tools', '护理器具') },
  { key: 'product', label: i18n.t('Body care product', '护理产品') },
  { key: 'hair', label: i18n.t('Hair care', '秀发护理') },
].filter((f) => isCategoryVisible(f.key)));

const products = computed(() => productStore.list);

const visibleProducts = computed(() => {
  let list = products.value;
  if (filter.value !== 'all') {
    list = list.filter((p) => p.category === filter.value);
  }
  const q = searchQuery.value.trim().toLowerCase();
  if (q) {
    list = list.filter((p) => {
      const matchEn = (p.title_en + ' ' + p.desc_en + ' ' + p.active_en + ' ' + p.category_en).toLowerCase();
      const matchCn = ((p.title_cn || '') + ' ' + (p.desc_cn || '') + ' ' + (p.active_cn || '') + ' ' + (p.category_cn || '')).toLowerCase();
      return matchEn.includes(q) || matchCn.includes(q);
    });
  }
  return list;
});

// Multi-language text helpers
const titleOf = (p) => (p ? i18n.t(p.title_en, p.title_cn) : '');
const categoryOf = (p) => (p ? i18n.t(p.category_en, p.category_cn) : '');
const tagOf = (p) => (p ? i18n.t(p.tag_en, p.tag_cn) : '');
const descOf = (p) => (p ? i18n.t(p.desc_en, p.desc_cn) : '');
const gridDesc = (p) => (p ? i18n.t(p.grid_desc_en || p.desc_en, p.grid_desc_cn || p.desc_cn) : '');
const activeOf = (p) => (p ? i18n.t(p.active_en, p.active_cn) : '');
const skinOf = (p) => (p ? i18n.t(p.skin_en, p.skin_cn) : '');
const usageOf = (p) => (p ? i18n.t(p.usage_en, p.usage_cn) : '');
const money = (cents) => currencyStore.format(cents);

function secondaryImageOf(p) {
  if (!p) return null;
  if (p.secondary_image_url) return p.secondary_image_url;
  if (p.slug.includes('paypal-test') || p.requires_shipping === false) return null;
  if (p.slug.includes('rose-quartz')) return `${R2}/rose-quartz-ritual-set.webp`;
  if (p.slug.includes('amethyst')) return `${R2}/amethyst-rejuvenating-detail.webp`;
  if (p.slug.includes('jade')) return `${R2}/jade-facial-guasha.webp`;
  if (p.slug.includes('brush')) return `${R2}/soft-bristle-body-brush.webp`;
  if (p.category === 'tools') return `${R2}/bath-asset-3.png`;
  if (p.category === 'product') return `${R2}/bath-asset-2.png`;
  return null;
}

function openProduct(p) {
  activeProduct.value = p;
  modalQty.value = 1;
}

function closeProduct() {
  activeProduct.value = null;
}

function addToBag(p) {
  cart.add(p.slug);
  ui.showToast(i18n.t('Added to shopping bag', '已成功加入购物袋'), {
    label: i18n.t('View Bag', '查看购物袋'),
    handler: () => ui.openCart(),
  });
}

function addAndClose(p) {
  for (let i = 0; i < modalQty.value; i++) {
    cart.add(p.slug);
  }
  closeProduct();
  ui.showToast(i18n.t('Added to shopping bag', '已成功加入购物袋'), {
    label: i18n.t('View Bag', '查看购物袋'),
    handler: () => ui.openCart(),
  });
}

function handleKeydown(e) {
  if (e.key === 'Escape' && activeProduct.value) {
    closeProduct();
  }
}

onMounted(() => {
  productStore.fetchProducts();
  document.addEventListener('keydown', handleKeydown);
});

onUnmounted(() => {
  document.removeEventListener('keydown', handleKeydown);
});
</script>

<style scoped>
.product-card-image {
  position: relative;
  overflow: hidden;
  border-radius: 4px;
}

.product-img-link {
  display: block;
  position: relative;
  width: 100%;
  aspect-ratio: 1 / 1.12;
  overflow: hidden;
  background: #F4EFEA;
}

.product-img-primary,
.product-img-secondary {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s cubic-bezier(0.22, 1, 0.36, 1), opacity 0.5s ease;
}

.product-img-secondary {
  opacity: 0;
}

.product-card:hover .product-img-secondary {
  opacity: 1;
  transform: scale(1.045);
}

.product-card:hover .product-img-primary {
  transform: scale(1.045);
}

/* Floating Quick Add Button on hover */
.quick-add-btn {
  position: absolute;
  bottom: 12px;
  left: 50%;
  transform: translateX(-50%) translateY(12px);
  opacity: 0;
  background: rgba(250, 249, 246, 0.94);
  backdrop-filter: blur(8px);
  color: #1C1A17;
  border: 1px solid rgba(28, 26, 23, 0.14);
  padding: 8px 18px;
  border-radius: 20px;
  font-family: var(--font-sans, sans-serif);
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  cursor: pointer;
  white-space: nowrap;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  transition: all 0.28s cubic-bezier(0.22, 1, 0.36, 1);
  z-index: 2;
}

.quick-add-btn:hover {
  background: #1F3A2B;
  color: #FFF;
  border-color: #1F3A2B;
  transform: translateX(-50%) translateY(0) scale(1.03);
}

.product-card:hover .quick-add-btn {
  opacity: 1;
  transform: translateX(-50%) translateY(0);
}

.product-card-title {
  text-decoration: none;
  cursor: pointer;
  transition: color 0.2s ease;
}

.product-card-title:hover {
  color: #1F3A2B;
}

/* Modal Enhancements */
.product-modal-card {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 24px 64px rgba(0, 0, 0, 0.22);
}
</style>
