<template>
  <div class="product-detail-page">
    <SiteHeader />

    <!-- Skeleton Loading State -->
    <div v-if="loading" class="pdp-main pdp-skeleton-container">
      <div class="pdp-container">
        <div class="pdp-hero-grid">
          <div class="pdp-skeleton-gallery skeleton-box"></div>
          <div class="pdp-skeleton-info">
            <div class="skeleton-line skeleton-line-title"></div>
            <div class="skeleton-line skeleton-line-price"></div>
            <div class="skeleton-line skeleton-line-desc"></div>
            <div class="skeleton-line skeleton-line-btn"></div>
          </div>
        </div>
      </div>
    </div>

    <!-- Product Not Found -->
    <div v-else-if="!product" class="pdp-main pdp-not-found">
      <div class="pdp-container text-center">
        <p class="pdp-eyebrow">{{ i18n.t('Product Notice', '商品提示') }}</p>
        <h2>{{ i18n.t('Product Not Found', '未找到该商品') }}</h2>
        <p class="pdp-not-found-desc">{{ i18n.t('The product you are looking for might have been moved or updated.', '你所查找的单品可能已调整或更新。') }}</p>
        <router-link to="/shop" class="shop-button shop-button-dark">
          {{ i18n.t('Back to Shop Catalog', '返回全部商品目录') }}
        </router-link>
      </div>
    </div>

    <!-- Product Main Content -->
    <main v-else class="pdp-main">
      <div class="pdp-container">
        <!-- Breadcrumbs & Quick Navigation / Close -->
        <nav class="pdp-nav-bar" aria-label="Breadcrumb">
          <div class="pdp-breadcrumbs">
            <router-link to="/">{{ i18n.t('Home', '首页') }}</router-link>
            <span class="pdp-bc-sep">/</span>
            <router-link to="/shop">{{ i18n.t('All Products', '全部产品') }}</router-link>
            <span class="pdp-bc-sep">/</span>
            <router-link :to="{ path: '/shop', query: { category: product.category } }">
              {{ categoryOf(product) }}
            </router-link>
            <span class="pdp-bc-sep">/</span>
            <span class="pdp-bc-current" aria-current="page">{{ titleOf(product) }}</span>
          </div>

          <div class="pdp-nav-actions">
            <div class="pdp-quick-nav">
              <button v-if="prevProduct" type="button" class="pdp-nav-btn" :title="titleOf(prevProduct)" @click="goToProduct(prevProduct.slug)">
                ← {{ i18n.t('Prev', '上一件') }}
              </button>
              <span v-if="prevProduct && nextProduct" class="pdp-nav-divider">|</span>
              <button v-if="nextProduct" type="button" class="pdp-nav-btn" :title="titleOf(nextProduct)" @click="goToProduct(nextProduct.slug)">
                {{ i18n.t('Next', '下一件') }} →
              </button>
            </div>
          </div>
        </nav>

        <!-- PDP Hero Grid: Gallery + Purchasing Info -->
        <div class="pdp-hero-grid" ref="heroGridRef">
          <ProductGallery
            :product="product"
            :selected-image="selectedImage"
            :thumbnails="galleryThumbnails"
            :title="titleOf(product)"
            :tag="tagOf(product)"
            @update:selected-image="selectedImage = $event"
          />

          <ProductPurchase
            :product="product"
            :title="titleOf(product)"
            :category="categoryOf(product)"
            :desc="descOf(product)"
            :active="activeOf(product)"
            :skin="skinOf(product)"
            :current-price-cents="currentPriceCents"
            :selected-variant="selectedVariant"
            :selected-variant-name="selectedVariantName"
            :quantity="quantity"
            :is-wishlisted="isWishlisted"
            :money="money"
            @update:selected-variant="selectedVariant = $event"
            @update:quantity="quantity = $event"
            @add-to-cart="handleAddToCart"
            @buy-now="handleBuyNow"
            @toggle-wishlist="toggleWishlist"
            @copy-link="copyProductLink"
          />
        </div>

        <!-- PDP Editorial Usage & Scene Showcase -->
        <ProductEditorial
          v-if="product.editorial"
          :editorial="product.editorial"
          :product-title="titleOf(product)"
        />

        <!-- PDP Deep Dive Tabs -->
        <ProductTabs
          :product="product"
          :title="titleOf(product)"
          :category="categoryOf(product)"
          :active="activeOf(product)"
          :desc="descOf(product)"
          :skin="skinOf(product)"
          :usage="usageOf(product)"
        />

        <!-- Complete the Ritual Bundle Deal & Related Products -->
        <ProductRelated
          :product="product"
          :bundle-pair-product="bundlePairProduct"
          :bundle-total-discounted-cents="bundleTotalDiscountedCents"
          :bundle-total-raw-cents="bundleTotalRawCents"
          :related-products="relatedProducts"
          :title-of="titleOf"
          :tag-of="tagOf"
          :money="money"
          @add-bundle-to-bag="addBundleToBag"
        />

        <!-- Customer Reviews -->
        <ProductReviews
          :customer-reviews="customerReviews"
        />

        <!-- FAQ Accordion -->
        <ProductFaq
          :faqs="faqs"
        />
      </div>
    </main>

    <!-- Sticky Bottom Purchasing Bar on Mobile / Scroll -->
    <transition name="fade">
      <div v-if="showStickyBar && product" class="sticky-purchase-bar" aria-label="Sticky purchase bar">
        <div class="pdp-container sticky-bar-inner">
          <div class="sticky-product-info">
            <img :src="product.image_url" :alt="titleOf(product)" />
            <div>
              <strong>{{ titleOf(product) }}</strong>
              <span class="sticky-price">{{ money(currentPriceCents) }}</span>
            </div>
          </div>
          <div class="sticky-actions">
            <button type="button" class="shop-button shop-button-dark" @click="handleAddToCart">
              {{ i18n.t('Add to Bag', '加入购物袋') }}
            </button>
            <button type="button" class="shop-button shop-button-gold" @click="handleBuyNow">
              {{ i18n.t('Buy Now', '立即购买') }}
            </button>
          </div>
        </div>
      </div>
    </transition>

    <SiteFooter />
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import SiteHeader from '../components/site/SiteHeader.vue';
import SiteFooter from '../components/site/SiteFooter.vue';
import ProductGallery from '../components/product/ProductGallery.vue';
import ProductPurchase from '../components/product/ProductPurchase.vue';
import ProductEditorial from '../components/product/ProductEditorial.vue';
import ProductTabs from '../components/product/ProductTabs.vue';
import ProductReviews from '../components/product/ProductReviews.vue';
import ProductFaq from '../components/product/ProductFaq.vue';
import ProductRelated from '../components/product/ProductRelated.vue';
import { useCartStore } from '../stores/cart';
import { useProductStore } from '../stores/products';
import { useI18n } from '../stores/i18n';
import { useUiStore } from '../stores/ui';
import { updateMeta } from '../utils/seo';

const i18n = useI18n();
const cart = useCartStore();
const productStore = useProductStore();
const ui = useUiStore();
const route = useRoute();
const router = useRouter();

const loading = ref(true);
const product = ref(null);
const selectedImage = ref('');
const selectedVariant = ref('classic');
const quantity = ref(1);
const isWishlisted = ref(false);
const showStickyBar = ref(false);
const heroGridRef = ref(null);

const bi = (en, cn) => (i18n.lang === 'cn' ? (cn || en) : (en || cn));
const titleOf = (p) => (p ? bi(p.title_en, p.title_cn) : '');
const categoryOf = (p) => (p ? bi(p.category_en, p.category_cn) : '');
const tagOf = (p) => (p ? bi(p.tag_en, p.tag_cn) : '');
const descOf = (p) => (p ? bi(p.desc_en, p.desc_cn) : '');
const activeOf = (p) => (p ? bi(p.active_en, p.active_cn) : '');
const skinOf = (p) => (p ? bi(p.skin_en, p.skin_cn) : '');
const usageOf = (p) => (p ? bi(p.usage_en, p.usage_cn) : '');
const money = (cents) => `$${((cents || 0) / 100).toFixed(2)} USD`;

const currentPriceCents = computed(() => {
  if (!product.value) return 0;
  return selectedVariant.value === 'gift' ? product.value.price_cents + 2600 : product.value.price_cents;
});

const selectedVariantName = computed(() => {
  return selectedVariant.value === 'gift'
    ? i18n.t('Luxury Spa Gift Box (+$26)', '奢宠礼盒仪式装 (+¥180)')
    : i18n.t('Classic Ritual Edition', '经典单品装');
});

const galleryThumbnails = computed(() => {
  if (!product.value) return [];
  if (Array.isArray(product.value.gallery_images) && product.value.gallery_images.length) {
    return [...new Set(product.value.gallery_images)];
  }
  const list = [product.value.image_url];
  if (product.value.slug.includes('rose-quartz') || product.value.slug.includes('guasha')) {
    list.push('https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets/rose-quartz-ritual-set.webp');
  }
  if (product.value.slug.includes('brush')) {
    list.push('https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets/soft-bristle-body-brush.webp');
  }
  return [...new Set(list)];
});

const prevProduct = computed(() => {
  const list = productStore.list;
  if (!product.value || !list.length) return null;
  const idx = list.findIndex((p) => p.slug === product.value.slug);
  return idx > 0 ? list[idx - 1] : null;
});

const nextProduct = computed(() => {
  const list = productStore.list;
  if (!product.value || !list.length) return null;
  const idx = list.findIndex((p) => p.slug === product.value.slug);
  return idx >= 0 && idx < list.length - 1 ? list[idx + 1] : null;
});

const bundlePairProduct = computed(() => {
  const list = productStore.list;
  if (!product.value || !list.length) return null;
  if (product.value.slug.includes('brush') || (product.value.category === 'product' && product.value.slug !== 'the-body-lotion')) {
    return list.find((p) => p.slug === 'the-body-lotion') || list[0];
  }
  return list.find((p) => p.slug === 'the-active-serum') || list[1];
});

const bundleTotalRawCents = computed(() => {
  if (!product.value || !bundlePairProduct.value) return 0;
  return product.value.price_cents + bundlePairProduct.value.price_cents;
});

const bundleTotalDiscountedCents = computed(() => {
  return Math.round(bundleTotalRawCents.value * 0.9);
});

const customerReviews = computed(() => [
  {
    name: i18n.lang === 'cn' ? '林宛如 (Wanru L.)' : 'Clara Beaumont',
    skin: i18n.lang === 'cn' ? '混合偏油 / 熬夜暗沉肌' : 'Sensitive / Combination (29 yrs)',
    title: i18n.lang === 'cn' ? '每天早起救急消水肿神器，下颌线明显紧致！' : 'The coolest, most luxurious crystal sculptor I have owned.',
    body: i18n.lang === 'cn'
      ? '手感极其温润，冰凉感持久。配合护肤精油刮完之后整个人神清气爽，去水肿效果立竿见影，非常推荐配合面霜或精华使用。'
      : 'The weight in hand is substantial and the cloud curves fit my cheekbones effortlessly. I use it every morning after serum — puffiness disappears in under 5 minutes!',
    date: '2026-08-18',
    edition: i18n.t('Classic Edition', '经典单品装'),
  },
  {
    name: i18n.lang === 'cn' ? '张欣 (Elena R.)' : 'Elena R.',
    skin: i18n.lang === 'cn' ? '干性偏敏 / 易水肿' : 'Dry & Prone to Tension (34 yrs)',
    title: i18n.lang === 'cn' ? '包装极其精致如诗，质感远超预期。' : 'Worth every penny. The packaging is pure poetry.',
    body: i18n.lang === 'cn'
      ? '收到礼盒装惊艳到了，烫金硬盒配丝绒袋非常有仪式感。用冷水微冰镇后按摩下颌与太阳穴，一整天的疲劳紧绷瞬间被抚平。'
      : 'Arrived in an exquisite eco box with velvet pouch. The cold stone sensation instantly relieves temple and jaw tightness after long screen hours.',
    date: '2026-08-14',
    edition: i18n.t('Luxury Spa Gift Box', '奢宠礼盒仪式装'),
  },
  {
    name: i18n.lang === 'cn' ? '陈子墨 (Marcus K.)' : 'Marcus K.',
    skin: i18n.lang === 'cn' ? '全肤质 / 追求生活品质' : 'All Skin Types (41 yrs)',
    title: i18n.lang === 'cn' ? '打磨工艺无可挑剔，触感圆润温和。' : 'Incredible craftsmanship and finish.',
    body: i18n.lang === 'cn'
      ? '整块天然宝石切割打磨，弧线非常顺滑没有丝毫毛刺。每天洗完澡后的身体与面部仪式已经离不开它。'
      : 'Smooth mirror finish without any sharp edges. A truly elevated self-care ritual tool for everyday sanctuary.',
    date: '2026-08-09',
    edition: i18n.t('Classic Edition', '经典单品装'),
  },
]);

const faqs = [
  {
    qCn: '为什么每件天然水晶玉石的纹理和色泽会有轻微不同？',
    qEn: 'Why are natural stone textures and shades slightly unique?',
    aCn: '因为每件产品均精选 100% 天然 A 级原矿宝石手工切割打磨而成。玉石内部天然生长的云雾纹理与自然色泽深浅恰是纯天然无注胶染色的真品印记，使得每一块都独一无二。',
    aEn: 'Because each piece is hand-carved from 100% natural Grade-A raw mineral gems. Natural internal crystalline veining and slight color gradients are proof of authenticity and make your tool one-of-a-kind.',
  },
  {
    qCn: '可以在使用前将玉石冷藏或温水预热吗？',
    qEn: 'Can I refrigerate or warm the stone before my ritual?',
    aCn: '完全可以！晨起可冷藏 5-10 分钟强化镇静消肿与收敛毛孔；睡前亦可用温水微温浸润，深层舒缓面部与颈部筋膜紧张。',
    aEn: 'Yes! You can chill it in the fridge for 5-10 mins for enhanced morning de-puffing, or warm it under tepid water to relax deep facial fascia tension before bedtime.',
  },
  {
    qCn: '使用后应如何清洁和消毒保养？',
    qEn: 'How do I clean and sanitize my ritual tool?',
    aCn: '每次使用后只需用温水与少量温和洁面泡沫轻轻冲洗，用柔软擦拭布擦干后放入专用丝绒袋中常温保存即可。',
    aEn: 'Simply wash with lukewarm water and a drop of gentle cleanser after each use. Gently pat dry with a soft microfiber cloth and store in the complimentary velvet pouch.',
  },
  {
    qCn: '敏感肌肤或局部有痘痘时可以使用吗？',
    qEn: 'Is it safe for sensitive skin and acne-prone areas?',
    aCn: '可以。使用时务必涂抹足量精华油以确保丝滑无摩擦拉扯；若面部有正在红肿发炎的痘痘，建议避开破损部位，在周围淋巴区域轻柔刮拭即可。',
    aEn: 'Yes. Always use generous botanical oil/serum to avoid skin drag. If you have active inflamed acne breakouts, gently glide around rather than directly over the irritated spot.',
  },
];

const relatedProducts = computed(() => {
  const list = productStore.list;
  if (!product.value || !list.length) return [];
  return list.filter((p) => p.slug !== product.value.slug).slice(0, 4);
});

function goToProduct(slug) {
  router.push(`/product/${slug}`);
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

function handleClose() {
  if (window.history.length > 1 && window.history.state?.back) {
    router.back();
  } else {
    router.push('/shop');
  }
}

function handleAddToCart() {
  if (!product.value) return;
  for (let i = 0; i < quantity.value; i++) {
    cart.add(product.value.slug);
  }
  ui.showToast(i18n.t('Added to shopping bag', '已成功加入购物袋'), {
    label: i18n.t('View Bag', '查看购物袋'),
    handler: () => ui.openCart(),
  });
}

function handleBuyNow() {
  if (!product.value) return;
  for (let i = 0; i < quantity.value; i++) {
    cart.add(product.value.slug);
  }
  router.push('/checkout');
}

function addBundleToBag() {
  if (!product.value || !bundlePairProduct.value) return;
  cart.add(product.value.slug);
  cart.add(bundlePairProduct.value.slug);
  ui.showToast(i18n.t('Ritual Duo added to bag!', '整套护肤仪式组合已加入购物袋！'), {
    label: i18n.t('View Bag', '查看购物袋'),
    handler: () => ui.openCart(),
  });
}

function toggleWishlist() {
  isWishlisted.value = !isWishlisted.value;
  ui.showToast(
    isWishlisted.value
      ? i18n.t('Added to Wishlist ♥', '已收藏至心愿单 ♥')
      : i18n.t('Removed from Wishlist', '已从心愿单移除')
  );
}

function copyProductLink() {
  if (navigator.clipboard) {
    navigator.clipboard.writeText(window.location.href);
    ui.showToast(i18n.t('Product link copied to clipboard!', '商品链接已复制到剪贴板！'));
  }
}

async function loadProduct(slug) {
  loading.value = true;
  selectedImage.value = '';
  quantity.value = 1;
  selectedVariant.value = 'classic';

  await productStore.fetchProducts();

  const found = productStore.getProduct(slug);
  product.value = found || null;
  loading.value = false;

  if (found) {
    updateMeta({
      title: titleOf(found),
      description: descOf(found),
      image: found.image_url,
      product: found,
    });
  }
}

function onScroll() {
  if (heroGridRef.value) {
    const rect = heroGridRef.value.getBoundingClientRect();
    showStickyBar.value = rect.bottom < 120;
  }
}

watch(
  () => route.params.slug,
  (newSlug) => {
    if (newSlug) loadProduct(newSlug);
  },
  { immediate: true }
);

onMounted(() => {
  window.addEventListener('scroll', onScroll, { passive: true });
});

onUnmounted(() => {
  window.removeEventListener('scroll', onScroll);
});
</script>

<style>
@import '../styles/pdp-theme.css';
</style>
