<template>
  <section class="section ml-formulas" id="featured">
    <div class="container">
      <div class="ml-section-head">
        <div>
          <p class="ml-eyebrow">{{ i18n.t('Botanical Skincare', '植萃护肤') }}</p>
          <h2>{{ i18n.t('Formulas that follow the ritual.', '循着仪式而生的配方。') }}</h2>
        </div>
        <router-link to="/shop" class="ml-text-link">
          {{ i18n.t('Shop all skincare', '浏览全部护肤产品') }} ↗
        </router-link>
      </div>

      <div class="ml-product-grid">
        <article
          v-for="p in featuredProducts"
          :key="p.slug"
          class="ml-product-card"
        >
          <div class="ml-product-photo">
            <img :src="p.image_url" :alt="titleOf(p)" loading="lazy" />
          </div>
          <div class="ml-product-meta">{{ i18n.t('Type:', '类型：') }} {{ ritualTagOf(p) }}</div>
          <h3 class="ml-product-title">{{ titleOf(p) }}</h3>
          <div class="ml-product-foot">
            <span class="ml-product-price">{{ money(p.price_cents) }}</span>
            <button type="button" class="ml-add-btn" @click="$emit('addToCart', p)">
              {{ i18n.t('Add to Bag', '加入购物袋') }}
            </button>
          </div>
        </article>
      </div>
    </div>
  </section>
</template>

<script setup>
import { useI18n } from '../../stores/i18n';

defineProps({
  featuredProducts: { type: Array, default: () => [] },
});
defineEmits(['addToCart']);

const i18n = useI18n();
const bi = (en, cn) => (i18n.lang === 'cn' ? (cn || en) : (en || cn));
const titleOf = (p) => bi(p.title_en, p.title_cn);
const ritualTagOf = (p) => (i18n.lang === 'cn' ? (p.ritual_tag_cn || p.tag_cn || p.ritual_tag_en || p.tag_en) : (p.ritual_tag_en || p.tag_en || p.ritual_tag_cn || p.tag_cn));
const money = (cents) => `$${(cents / 100).toFixed(2)}`;
</script>
