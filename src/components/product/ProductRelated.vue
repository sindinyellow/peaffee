<template>
  <div>
    <!-- Complete the Ritual Bundle Deal -->
    <section v-if="bundlePairProduct" class="pdp-bundle-section">
      <div class="bundle-head">
        <p class="eyebrow">{{ i18n.t('Complete The Ritual', '护肤仪式搭配') }}</p>
        <h2>{{ i18n.t('Pair Together & Save 10%', '黄金搭配组合 · 享 10% 礼遇') }}</h2>
      </div>

      <div class="bundle-card">
        <div class="bundle-items-row">
          <div class="bundle-item">
            <img :src="product.image_url" :alt="titleOf(product)" />
            <div class="bundle-item-info">
              <strong>{{ titleOf(product) }}</strong>
              <span>{{ money(product.price_cents) }}</span>
            </div>
          </div>

          <span class="bundle-plus">+</span>

          <div class="bundle-item">
            <img :src="bundlePairProduct.image_url" :alt="titleOf(bundlePairProduct)" />
            <div class="bundle-item-info">
              <strong>{{ titleOf(bundlePairProduct) }}</strong>
              <span>{{ money(bundlePairProduct.price_cents) }}</span>
            </div>
          </div>
        </div>

        <div class="bundle-action-box">
          <div class="bundle-price-wrap">
            <span class="bundle-combo-price">{{ money(bundleTotalDiscountedCents) }}</span>
            <span class="bundle-old-price">{{ money(bundleTotalRawCents) }}</span>
            <span class="bundle-save-tag">{{ i18n.t('Save 10%', '立省 10%') }}</span>
          </div>
          <button type="button" class="shop-button shop-button-dark" @click="$emit('addBundleToBag')">
            {{ i18n.t('Add Ritual Duo to Bag', '一键加购整套仪式') }}
          </button>
        </div>
      </div>
    </section>

    <!-- Related Products Recommendations -->
    <section v-if="relatedProducts.length" class="pdp-related-section">
      <div class="section-head-simple">
        <p class="eyebrow">{{ i18n.t('You May Also Like', '搭配推荐') }}</p>
        <h2>{{ i18n.t('Related Sanctuary Instruments', '猜你也会喜欢的仪式单品') }}</h2>
      </div>

      <div class="related-grid">
        <router-link
          v-for="rel in relatedProducts"
          :key="rel.slug"
          :to="`/product/${rel.slug}`"
          class="related-product-card"
        >
          <div class="related-img-box">
            <img :src="rel.image_url" :alt="titleOf(rel)" loading="lazy" />
          </div>
          <div class="related-info">
            <span class="related-tag">{{ tagOf(rel) }}</span>
            <h4>{{ titleOf(rel) }}</h4>
            <span class="related-price">{{ money(rel.price_cents) }}</span>
          </div>
        </router-link>
      </div>
    </section>
  </div>
</template>

<script setup>
import { useI18n } from '../../stores/i18n';

defineProps({
  product: { type: Object, required: true },
  bundlePairProduct: { type: Object, default: null },
  bundleTotalDiscountedCents: { type: Number, default: 0 },
  bundleTotalRawCents: { type: Number, default: 0 },
  relatedProducts: { type: Array, default: () => [] },
  titleOf: { type: Function, required: true },
  tagOf: { type: Function, required: true },
  money: { type: Function, required: true },
});

defineEmits(['addBundleToBag']);

const i18n = useI18n();
</script>
