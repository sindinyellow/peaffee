<template>
  <div class="pdp-gallery">
    <div class="pdp-main-image-wrap">
      <img
        class="pdp-main-image"
        :src="selectedImage || thumbnails[0] || product.image_url"
        :alt="title"
        loading="eager"
      />
      <div class="pdp-image-badges">
        <span class="pdp-badge pdp-badge-tag">{{ tag }}</span>
        <span v-if="product.featured" class="pdp-badge pdp-badge-gold">
          ★ {{ i18n.t('Bestseller', '热销爆款') }}
        </span>
      </div>
    </div>

    <!-- Thumbnails Gallery -->
    <div v-if="thumbnails.length > 1" class="pdp-thumbnails">
      <button
        v-for="(img, idx) in thumbnails"
        :key="idx"
        type="button"
        class="pdp-thumb-btn"
        :class="{ active: (selectedImage || thumbnails[0] || product.image_url) === img }"
        :aria-label="`View image ${idx + 1}`"
        @click="$emit('update:selectedImage', img)"
      >
        <img :src="img" :alt="title" loading="lazy" />
      </button>
    </div>

    <!-- Trust Pills -->
    <div class="pdp-trust-pills">
      <div class="pdp-trust-pill">
        <span class="pill-icon">✦</span>
        <span>{{ i18n.t('100% Certified Natural', '100% 天然认证原材') }}</span>
      </div>
      <div class="pdp-trust-pill">
        <span class="pill-icon">🛡</span>
        <span>{{ i18n.t('Dermatologist Reviewed', '经皮肤科安全评审') }}</span>
      </div>
      <div class="pdp-trust-pill">
        <span class="pill-icon">🌿</span>
        <span>{{ i18n.t('Eco Luxury Packaging', '零塑料环保礼盒') }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useI18n } from '../../stores/i18n';

defineProps({
  product: { type: Object, required: true },
  selectedImage: { type: String, default: '' },
  thumbnails: { type: Array, default: () => [] },
  title: { type: String, default: '' },
  tag: { type: String, default: '' },
});

defineEmits(['update:selectedImage']);

const i18n = useI18n();
</script>
