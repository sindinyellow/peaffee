<template>
  <section class="section featured-products-section" id="featured">
    <div class="container">
      <div class="section-head">
        <div>
          <p class="eyebrow">{{ i18n.t('Bestsellers & Cult Formulas', '明星单品系列') }}</p>
          <h2>{{ i18n.t('The Formulas Everyone Re-buys.', '那些被反复回购的明星配方。') }}</h2>
        </div>
        <div class="featured-head-side">
          <p class="lead">{{ i18n.t('Clinical botanical actives crafted for barrier comfort, fast absorption and visible glow.', '以植物为本、经临床验证的护肤配方，温和强化屏障，赋予肌肤自然水润光泽。') }}</p>
          <router-link to="/shop" class="btn btn-secondary btn-sm">
            {{ i18n.t('Explore Full Catalog →', '浏览全部产品 →') }}
          </router-link>
        </div>
      </div>

      <div class="product-bento-grid">
        <article
          v-for="p in featuredProducts"
          :key="p.slug"
          class="bento-product-card"
        >
          <div class="bento-photo-wrap">
            <img :src="p.image_url" :alt="titleOf(p)" loading="lazy" />
            <span class="bento-tag">{{ ritualTagOf(p) }}</span>
          </div>
          <div class="bento-body">
            <div class="bento-title-row">
              <h3>{{ titleOf(p) }}</h3>
              <span class="bento-price">{{ money(p.price_cents) }}</span>
            </div>
            <p class="bento-desc">{{ descOf(p) }}</p>
            <div class="bento-actions">
              <button type="button" class="btn btn-primary btn-sm" @click="$emit('addToCart', p)">
                {{ i18n.t('Add to Bag', '加入购物袋') }}
              </button>
              <router-link :to="`/product/${p.slug}`" class="btn btn-ghost btn-sm">
                {{ i18n.t('Details', '查看详情') }} ↗
              </router-link>
            </div>
          </div>
        </article>
      </div>

      <div class="center-cta-wrap">
        <router-link to="/shop" class="btn btn-primary btn-lg">
          {{ i18n.t('Shop All Products', '查看全部产品系列') }}
        </router-link>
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
const descOf = (p) => bi(p.grid_desc_en || p.desc_en, p.grid_desc_cn || p.desc_cn);
const ritualTagOf = (p) => (i18n.lang === 'cn' ? (p.ritual_tag_cn || p.tag_cn || p.ritual_tag_en || p.tag_en) : (p.ritual_tag_en || p.tag_en || p.ritual_tag_cn || p.tag_cn));
const money = (cents) => `$${(cents / 100).toFixed(2)} USD`;
</script>
