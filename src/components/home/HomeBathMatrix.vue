<template>
  <section class="section ml-ritual" id="matrix" data-od-id="bath-tool-matrix">
    <div class="container">
      <div class="ml-ritual-head">
        <div class="ml-ritual-head-main">
          <p class="ml-eyebrow">{{ i18n.t('Shop by Ritual', '按仪式选购') }}</p>
          <h2>{{ i18n.t('Tools & formulas, made for each other.', '器具与配方，天生一对。') }}</h2>
        </div>
        <p class="ml-ritual-head-side">
          {{ i18n.t('Hand-polished crystal sculptors and botanical formulas — each powerful alone, beautiful together.', '手工打磨的晶石器具与植萃配方，单独使用各有其效，搭配相成更见美好。') }}
        </p>
      </div>

      <div class="ml-tabs" role="tablist" aria-label="Shop by ritual">
        <button
          v-for="tab in tabs"
          :key="tab.key"
          type="button"
          role="tab"
          class="ml-tab"
          :class="{ active: activeTab === tab.key }"
          :aria-selected="activeTab === tab.key"
          @click="activeTab = tab.key"
        >{{ tab.label }}</button>
      </div>

      <div class="ml-product-grid">
        <article
          v-for="tool in visibleTools"
          :key="tool.id"
          class="ml-product-card"
          :data-od-id="tool.id"
        >
          <div class="ml-product-photo">
            <router-link :to="`/product/${tool.slug}`" class="ml-product-photo-link">
              <Transition name="ml-fade" mode="out-in">
                <img
                  :key="currentImageOf(tool)"
                  :src="currentImageOf(tool)"
                  :alt="i18n.lang === 'cn' ? tool.nameCn : tool.nameEn"
                  loading="lazy"
                />
              </Transition>
            </router-link>
            <template v-if="imagesOf(tool).length > 1">
              <button
                type="button"
                class="ml-card-arrow ml-card-arrow-prev"
                aria-label="Previous image"
                @click.prevent.stop="stepImage(tool, -1)"
              >‹</button>
              <button
                type="button"
                class="ml-card-arrow ml-card-arrow-next"
                aria-label="Next image"
                @click.prevent.stop="stepImage(tool, 1)"
              >›</button>
              <div class="ml-card-dots" role="tablist" aria-label="Product images">
                <button
                  v-for="(imgUrl, idx) in imagesOf(tool)"
                  :key="imgUrl"
                  type="button"
                  class="ml-card-dot"
                  :class="{ active: activeIndexOf(tool) === idx }"
                  :aria-label="`Image ${idx + 1}`"
                  :aria-selected="activeIndexOf(tool) === idx"
                  @click.prevent.stop="setImage(tool, idx)"
                ></button>
              </div>
            </template>
          </div>
          <div class="ml-product-meta">{{ i18n.t('Type:', '类型：') }} {{ i18n.lang === 'cn' ? tool.catCn : tool.catEn }}</div>
          <h3 class="ml-product-title">
            <router-link :to="`/product/${tool.slug}`">{{ i18n.lang === 'cn' ? tool.nameCn : tool.nameEn }}</router-link>
          </h3>
          <div class="ml-product-foot">
            <span class="ml-product-price">{{ tool.price }}</span>
            <button
              type="button"
              class="ml-add-btn"
              :class="{ added: isSelected(tool.id) }"
              @click="$emit('toggleSelection', tool.id)"
            >{{ isSelected(tool.id) ? i18n.t('Added ✓', '已加入 ✓') : i18n.t('Add to Bag', '加入购物袋') }}</button>
          </div>
        </article>
      </div>

      <div class="ml-ritual-cta">
        <button type="button" class="ml-btn ml-btn-outline" @click="$emit('openDrawer')">
          {{ i18n.t('View Your Selection', '查看我的选品单') }} ({{ selectedIds.length }})
        </button>
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed, ref } from 'vue';
import { useI18n } from '../../stores/i18n';

const props = defineProps({
  bathTools: { type: Array, required: true },
  selectedIds: { type: Array, default: () => [] },
});

defineEmits(['toggleSelection', 'openDrawer']);

const i18n = useI18n();
const activeTab = ref('all');

// Category tags added on top of the existing bathTools data (no product data changed).
const CATS = {
  'product-cloud-rose-quartz': { key: 'gua-sha', cn: '刮痧板', en: 'Gua Sha Tools' },
  'product-heart-rose-quartz': { key: 'gua-sha', cn: '刮痧板', en: 'Gua Sha Tools' },
  'product-rose-quartz-guasha': { key: 'gua-sha', cn: '刮痧板', en: 'Gua Sha Tools' },
  'product-rose-petal-brush': { key: 'brushes', cn: '玫瑰顺发梳', en: 'Detangling Brushes' },
  'product-amethyst-sculptor': { key: 'gua-sha', cn: '刮痧板', en: 'Gua Sha Tools' },
  'product-amethyst-guasha': { key: 'gua-sha', cn: '刮痧板', en: 'Gua Sha Tools' },
  'product-sandalwood-guasha': { key: 'gua-sha', cn: '刮痧板', en: 'Gua Sha Tools' },
  'product-jade-guasha': { key: 'gua-sha', cn: '刮痧板', en: 'Gua Sha Tools' },
  'product-bath-brush': { key: 'brushes', cn: '身体刷', en: 'Body Brushes' },
  'product-soft-brush': { key: 'brushes', cn: '身体刷', en: 'Body Brushes' },
};

const toolsWithCat = computed(() =>
  props.bathTools.map((t) => ({ ...t, ...(CATS[t.id] || { key: 'other', cn: '器具', en: 'Tools' }) }))
);

const tabs = computed(() => [
  { key: 'all', label: i18n.t('All Tools', '全部器具') },
  { key: 'gua-sha', label: i18n.t('Gua Sha', '刮痧板') },
  { key: 'brushes', label: i18n.t('Brushes', '梳刷器具') },
  { key: 'sets', label: i18n.t('Gift Sets', '礼盒套装') },
]);

// Show only a curated set of 4 per row — matches the reference site's
// clean 4-across product display. Full catalogue lives on /shop.
const visibleTools = computed(() => {
  const list = activeTab.value === 'all'
    ? toolsWithCat.value
    : toolsWithCat.value.filter((t) => t.key === activeTab.value);
  return list.slice(0, 4);
});

const activeImageMap = ref({});

function imagesOf(tool) {
  if (Array.isArray(tool.images) && tool.images.length) return tool.images;
  return tool.img ? [tool.img] : [];
}

function activeIndexOf(tool) {
  const imgs = imagesOf(tool);
  if (!imgs.length) return 0;
  const idx = activeImageMap.value[tool.id] || 0;
  return ((idx % imgs.length) + imgs.length) % imgs.length;
}

function currentImageOf(tool) {
  const imgs = imagesOf(tool);
  return imgs[activeIndexOf(tool)] || tool.img;
}

function stepImage(tool, delta) {
  const imgs = imagesOf(tool);
  if (imgs.length <= 1) return;
  const next = ((activeIndexOf(tool) + delta) % imgs.length + imgs.length) % imgs.length;
  activeImageMap.value = { ...activeImageMap.value, [tool.id]: next };
}

function setImage(tool, idx) {
  activeImageMap.value = { ...activeImageMap.value, [tool.id]: idx };
}

function isSelected(id) {
  return props.selectedIds.includes(id);
}
</script>
