<template>
  <aside class="selection-drawer" data-od-id="selection-drawer" :aria-hidden="!drawerOpen" :aria-label="i18n.t('Private Selection Bag', '私人选品单')">
    <button class="drawer-backdrop" type="button" :aria-label="i18n.t('Close Selection Bag', '关闭私人选品单')" @click="$emit('close')"></button>
    <div class="drawer-panel" role="dialog" aria-modal="true" aria-labelledby="drawer-title">
      <div class="drawer-head">
        <div>
          <p class="eyebrow">{{ i18n.t('Private Selection', '私人选品单') }}</p>
          <h2 id="drawer-title">{{ i18n.t('Your Bathware Suite.', '你的沐浴器具。') }}</h2>
        </div>
        <button class="drawer-close" data-od-id="drawer-close" type="button" :aria-label="i18n.t('Close Selection Bag', '关闭私人选品单')" @click="$emit('close')">×</button>
      </div>

      <ul v-if="selectedList.length" class="selection-list" data-od-id="selection-list">
        <li v-for="(item, idx) in selectedList" :key="item.id">
          <span class="item-num">{{ String(idx + 1).padStart(2, '0') }}</span>
          <div class="item-detail">
            <strong>{{ i18n.lang === 'cn' ? item.nameCn : item.nameEn }}</strong>
            <span class="item-meta">{{ i18n.lang === 'cn' ? item.metaCn : item.metaEn }}</span>
          </div>
          <button class="selection-remove" type="button" @click="$emit('toggleSelection', item.id)">
            {{ i18n.t('Remove', '移除') }}
          </button>
        </li>
      </ul>

      <div v-else class="empty-selection">
        <p>{{ i18n.t('No bath tools selected yet. Pick items from the 10-piece matrix to build your suite.', '尚未选择器具。你可以从十件浴具矩阵中建立自己的组合。') }}</p>
      </div>

      <div v-if="selectedList.length" class="drawer-actions">
        <button class="btn btn-primary" type="button" style="width: 100%" @click="$emit('addAllSelectedToCart')">
          {{ i18n.t('Add Selected to Shopping Bag', '将已选器具加入购物袋') }}
        </button>
        <router-link to="/shop" class="btn btn-secondary" style="width: 100%; margin-top: 10px; text-align: center;">
          {{ i18n.t('View All Products in Shop', '前往商城浏览全线产品') }}
        </router-link>
      </div>

      <p class="drawer-note">
        {{ i18n.t('Handcrafted in small batches with sustainable natural materials. Free shipping available on full suites.', '小批量手工制作，采用可持续天然材料。全套选配支持免费全球配送。') }}
      </p>
    </div>
  </aside>
</template>

<script setup>
import { useI18n } from '../../stores/i18n';

defineProps({
  drawerOpen: { type: Boolean, default: false },
  selectedList: { type: Array, default: () => [] },
});

defineEmits(['close', 'toggleSelection', 'addAllSelectedToCart']);

const i18n = useI18n();
</script>
