<template>
  <div class="muse-bath-root" ref="pageRoot">
    <SiteHeader />

    <main id="content">
      <HomeAnnouncement />
      <HomeHero />
      <HomeBelief />
      <HomeBathMatrix
        :bath-tools="bathTools"
        :selected-ids="selectedIds"
        @toggle-selection="toggleSelection"
        @open-drawer="drawerOpen = true"
      />
      <HomeSceneBanner />
      <HomeFeatured
        :featured-products="featuredProducts"
        @add-to-cart="addToCart"
      />
      <HomeRoutineGallery />
      <HomeResults />
      <HomePillars />
      <HomeCommunity />
      <HomeContact />
    </main>

    <HomeDrawer
      :drawer-open="drawerOpen"
      :selected-list="selectedList"
      @close="drawerOpen = false"
      @toggle-selection="toggleSelection"
      @add-all-selected-to-cart="addAllSelectedToCart"
    />

    <SiteFooter />

    <!-- WhatsApp Floating Quick Button -->
    <a
      v-if="SITE.whatsappLink"
      :href="SITE.whatsappLink"
      class="editorial-wa-float"
      target="_blank"
      rel="noopener"
      aria-label="Chat on WhatsApp"
    >
      <svg viewBox="0 0 24 24" fill="currentColor">
        <path d="M12 2a10 10 0 0 0-8.6 15.1L2 22l5.1-1.3A10 10 0 1 0 12 2zm5.5 14.1c-.23.65-1.35 1.24-1.86 1.28-.5.05-.98.23-3.27-.68-2.78-1.1-4.53-3.95-4.67-4.13-.13-.19-1.11-1.47-1.11-2.81 0-1.33.7-1.99.94-2.26.25-.28.54-.35.72-.35h.52c.17 0 .39-.06.61.46.23.56.78 1.93.85 2.07.07.14.11.3.02.49-.09.19-.14.3-.28.47l-.42.49c-.14.14-.28.3-.12.58.16.28.71 1.17 1.53 1.9 1.05.93 1.93 1.22 2.21 1.36.28.14.44.12.6-.07.16-.19.7-.81.88-1.09.19-.28.37-.23.63-.14.26.09 1.63.77 1.91.91.28.14.47.21.54.33.07.12.07.7-.16 1.35z"/>
      </svg>
    </a>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import SiteHeader from '../components/site/SiteHeader.vue';
import SiteFooter from '../components/site/SiteFooter.vue';
import HomeAnnouncement from '../components/home/HomeAnnouncement.vue';
import HomeHero from '../components/home/HomeHero.vue';
import HomeBelief from '../components/home/HomeBelief.vue';
import HomeBathMatrix from '../components/home/HomeBathMatrix.vue';
import HomeFeatured from '../components/home/HomeFeatured.vue';
import HomeRoutineGallery from '../components/home/HomeRoutineGallery.vue';
import HomeSceneBanner from '../components/home/HomeSceneBanner.vue';import HomeResults from '../components/home/HomeResults.vue';
import HomePillars from '../components/home/HomePillars.vue';
import HomeCommunity from '../components/home/HomeCommunity.vue';
import HomeContact from '../components/home/HomeContact.vue';
import HomeDrawer from '../components/home/HomeDrawer.vue';
import { useCartStore } from '../stores/cart';
import { useProductStore } from '../stores/products';
import { useUiStore } from '../stores/ui';
import { useI18n } from '../stores/i18n';
import { SITE } from '../config/site';
import { updateMeta } from '../utils/seo';

const cart = useCartStore();
const productStore = useProductStore();
const ui = useUiStore();
const i18n = useI18n();
const router = useRouter();

const pageRoot = ref(null);
const drawerOpen = ref(false);

const R2 = SITE.r2Domain || 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets';
const STORAGE_KEY = 'muse-skin-selection';

const bathTools = [
  {
    id: 'product-cloud-rose-quartz',
    slug: 'the-cloud-rose-quartz-sculptor',
    index: '01',
    nameCn: '云朵粉晶焕肤板',
    nameEn: 'Cloud Rose Quartz Sculptor',
    metaCn: '天然粉晶 · 云朵弧线',
    metaEn: 'Natural Rose Quartz · Cloud Contour',
    price: '$38.00',
    img: '/assets/rebrand/cloud-rose-quartz-sculptor-v2.webp',
    images: [
      '/assets/rebrand/cloud-rose-quartz-sculptor-v2.webp',
      '/assets/rebrand/cloud-rose-quartz-sculptor-2.webp',
      '/assets/rebrand/cloud-rose-quartz-sculptor-3.webp',
      '/assets/rebrand/cloud-rose-quartz-sculptor-hand.webp',
      '/assets/rebrand/cloud-rose-quartz-sculptor-duo.webp',
      '/assets/rebrand/cloud-sculptor-usage-face-v2.webp',
    ],
  },
  {
    id: 'product-heart-amethyst',
    slug: 'the-heart-amethyst-sculptor',
    index: '02',
    nameCn: '心形紫晶焕肤板',
    nameEn: 'Heart Amethyst Sculptor',
    metaCn: '天然紫水晶 · 心形精准提拉',
    metaEn: 'Natural Amethyst · Heart Contour',
    price: '$36.00',
    img: '/assets/rebrand/heart-amethyst-sculptor.webp',
    images: [
      '/assets/rebrand/heart-amethyst-sculptor.webp',
      '/assets/rebrand/heart-amethyst-sculptor-2.webp',
      '/assets/rebrand/heart-amethyst-sculptor-3.webp',
      '/assets/rebrand/heart-amethyst-sculptor-lifestyle.webp',
      '/assets/rebrand/heart-amethyst-sculptor-gift.webp',
    ],
  },
  {
    id: 'product-rose-quartz-guasha',
    slug: 'the-rose-quartz-facial-guasha',
    index: '03',
    nameCn: '粉晶滚轮金属刮痧板',
    nameEn: 'Rose Quartz Roller Gua Sha',
    metaCn: '天然粉晶滚轮 · 镜面金属二合一',
    metaEn: 'Rose Quartz Roller · Mirror Silver Gua Sha',
    price: '$32.00',
    img: '/assets/rebrand/rose-quartz-roller-guasha.webp',
    images: [
      '/assets/rebrand/rose-quartz-roller-guasha.webp',
      '/assets/rebrand/rose-quartz-roller-guasha-2.webp',
      '/assets/rebrand/rose-quartz-roller-guasha-3.webp',
      '/assets/rebrand/rose-quartz-roller-guasha-usage.webp',
    ],
  },
  {
    id: 'product-rose-petal-brush',
    slug: 'the-rose-petal-detangling-brush',
    index: '04',
    nameCn: '玫瑰花瓣镂空顺发梳',
    nameEn: 'Rose Petal Detangling Brush',
    metaCn: '10° 凹面弧度 · 弹性镂空气垫',
    metaEn: '10° Concave Curve · Hollow Cushion',
    price: '$32.00',
    img: '/assets/rebrand/rose-petal-brush.webp',
    images: [
      '/assets/rebrand/rose-petal-brush.webp',
      '/assets/rebrand/rose-petal-brush-2.webp',
      '/assets/rebrand/rose-petal-brush-3.webp',
      '/assets/rebrand/rose-petal-brush-lifestyle.webp',
      '/assets/rebrand/rose-petal-brush-gift.webp',
    ],
  },
  { id: 'product-amethyst-sculptor', slug: 'the-amethyst-sculpting-board', index: '05', nameCn: '天然紫晶焕肤板', nameEn: 'Amethyst Sculpting Board', metaCn: '天然深紫晶 · 恒温冰润', metaEn: 'Raw Amethyst · Sub-zero Cooling', price: '$48.00', img: `${R2}/amethyst-sculpting-board.webp` },
  { id: 'product-amethyst-guasha', slug: 'the-amethyst-facial-guasha', index: '06', nameCn: '天然紫水晶刮痧板', nameEn: 'Amethyst Facial Gua Sha', metaCn: '多弧度精雕 · 经络舒缓', metaEn: 'Multi-curve Gem · Meridian Relief', price: '$42.00', img: `${R2}/amethyst-facial-guasha.webp` },
  { id: 'product-sandalwood-guasha', slug: 'the-amethyst-facial-guasha', index: '07', nameCn: '檀木玉石经络焕肤板', nameEn: 'Sandalwood & Stone Board', metaCn: '天然木纹 · 穴位雕塑', metaEn: 'Natural Wood Grain · Acupressure', price: '$39.00', img: `${R2}/amethyst-rejuvenating-detail.webp` },
  { id: 'product-jade-guasha', slug: 'the-jade-facial-guasha', index: '08', nameCn: '天然玉石面部刮痧板', nameEn: 'Jade Facial Gua Sha', metaCn: '天然翡翠岫玉 · 调和气血', metaEn: 'Authentic Green Jade · Harmonizing', price: '$35.00', img: `${R2}/jade-facial-guasha.webp` },
  { id: 'product-bath-brush', slug: 'the-botanical-bath-brush', index: '09', nameCn: '天然木柄沐浴刷', nameEn: 'Botanical Bath Brush', metaCn: '环保荷木 · 天然猪鬃', metaEn: 'FSC Lotus Wood · Pure Bristles', price: '$28.00', img: `${R2}/botanical-bath-brush.webp` },
  { id: 'product-soft-brush', slug: 'the-soft-bristle-body-brush', index: '10', nameCn: '软毛身体舒活刷', nameEn: 'Soft Bristle Body Brush', metaCn: '高密柔丝 · 绵密起泡', metaEn: 'Cloud Microfilaments · Rich Foam', price: '$24.00', img: `${R2}/soft-bristle-body-brush.webp` },
];

const selectedIds = ref([]);

function loadSelection() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw);
      if (Array.isArray(parsed)) selectedIds.value = parsed;
    }
  } catch (e) {
    selectedIds.value = [];
  }
}

function saveSelection() {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(selectedIds.value));
  } catch (e) {}
}

function isSelected(id) {
  return selectedIds.value.includes(id);
}

function toggleSelection(id) {
  if (isSelected(id)) {
    selectedIds.value = selectedIds.value.filter((x) => x !== id);
  } else {
    selectedIds.value = [...selectedIds.value, id];
  }
  saveSelection();
}

const selectedList = computed(() => {
  return bathTools.filter((t) => selectedIds.value.includes(t.id));
});

// Featured (body care) section: skincare formulas only — tool items are shown in the matrix above
const featuredProducts = computed(() => {
  const toolSlugs = new Set(bathTools.map((t) => t.slug));
  const formulas = productStore.list.filter((p) => !toolSlugs.has(p.slug));
  // Curated 4 (one clean row, matching the reference site); full range on /shop.
  return (formulas.length ? formulas : productStore.list).slice(0, 4);
});

function addToCart(p) {
  cart.add(p.slug);
  ui.showToast(i18n.t('Added to shopping bag', '已成功加入购物袋'), {
    label: i18n.t('View Bag', '查看购物袋'),
    handler: () => ui.openCart(),
  });
}

function addAllSelectedToCart() {
  selectedList.value.forEach((item) => {
    if (item.slug) cart.add(item.slug);
  });
  drawerOpen.value = false;
  ui.showToast(i18n.t('Selected instruments added to bag', '已将所选器具加入购物袋'), {
    label: i18n.t('View Bag', '查看购物袋'),
    handler: () => ui.openCart(),
  });
}

function handleKeydown(e) {
  if (e.key === 'Escape' && drawerOpen.value) {
    drawerOpen.value = false;
  }
}

onMounted(async () => {
  updateMeta({
    title: 'PEAFFEE',
    description: 'Bespoke luxury botanical skincare and handcrafted bathware. Formulated for mindful daily rituals.',
  });
  loadSelection();
  window.addEventListener('keydown', handleKeydown);
  await productStore.fetchProducts();
});

onBeforeUnmount(() => {
  window.removeEventListener('keydown', handleKeydown);
});
</script>

<style>
@import '../styles/home-theme.css';
</style>
