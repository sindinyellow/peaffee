<template>
  <section class="section" id="matrix" data-od-id="bath-tool-matrix">
    <div class="container">
      <div class="section-head">
        <div>
          <p class="eyebrow">{{ i18n.t('10-Piece Bath Matrix', '十件浴具矩阵') }}</p>
          <h2 data-od-id="matrix-title">{{ i18n.t('Ten Tools, Full Response to Body.', '十件器具，完整回应身体。') }}</h2>
        </div>
        <div class="matrix-head-right">
          <p class="lead">{{ i18n.t('From circulation arousal and gentle polish to fascia release and post-bath care — each tool functions in solitude yet pairs in harmony.', '从唤醒循环、温和去角质，到舒缓筋膜与浴后整理；每件工具各司其职，也能自然组合。') }}</p>
          <div class="matrix-bag-hint">
            <button type="button" class="btn btn-secondary btn-sm" @click="$emit('openDrawer')">
              {{ i18n.t('View Selection Bag', '打开私人选品单') }} ({{ selectedIds.length }})
            </button>
            <router-link to="/shop" class="btn btn-primary btn-sm">
              {{ i18n.t('Shop All in Store', '在商店选购') }}
            </router-link>
          </div>
        </div>
      </div>

      <div class="matrix-grid">
        <article
          v-for="tool in bathTools"
          :key="tool.id"
          class="product-card"
          :data-od-id="tool.id"
          :aria-pressed="isSelected(tool.id)"
          role="button"
          tabindex="0"
          @click="$emit('toggleSelection', tool.id)"
          @keydown.enter.prevent="$emit('toggleSelection', tool.id)"
          @keydown.space.prevent="$emit('toggleSelection', tool.id)"
        >
          <span class="product-index meta">{{ tool.index }}</span>
          <div class="product-visual">
            <img :src="tool.img" :alt="i18n.lang === 'cn' ? tool.nameCn : tool.nameEn" loading="lazy" />
          </div>
          <div class="product-info">
            <div class="product-info-top">
              <h3>{{ i18n.lang === 'cn' ? tool.nameCn : tool.nameEn }}</h3>
              <span v-if="tool.price" class="product-price">{{ tool.price }}</span>
            </div>
            <p class="meta">{{ i18n.lang === 'cn' ? tool.metaCn : tool.metaEn }}</p>
          </div>
        </article>
      </div>
    </div>
  </section>
</template>

<script setup>
import { useI18n } from '../../stores/i18n';

const props = defineProps({
  bathTools: { type: Array, required: true },
  selectedIds: { type: Array, default: () => [] },
});

defineEmits(['toggleSelection', 'openDrawer']);

const i18n = useI18n();

function isSelected(id) {
  return props.selectedIds.includes(id);
}
</script>
