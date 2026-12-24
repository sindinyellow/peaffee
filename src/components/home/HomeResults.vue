<template>
  <section class="section ml-results" data-od-id="shop-by-result">
    <div class="container">
      <div class="ml-result-split">
        <Transition name="ml-fade" mode="out-in">
          <div :key="active" class="ml-result-photo-lg">
            <img :src="results[active].img" :alt="i18n.lang === 'cn' ? results[active].cn : results[active].en" loading="lazy" />
          </div>
        </Transition>
        <div class="ml-result-list">
          <p class="ml-eyebrow">{{ i18n.t('Shop by Result', '按功效选购') }}</p>
          <ul>
            <li v-for="(r, i) in results" :key="r.key">
              <button
                type="button"
                class="ml-result-item"
                :class="{ active: i === active }"
                @click="active = i"
              >{{ i18n.lang === 'cn' ? r.cn : r.en }}</button>
            </li>
          </ul>
          <router-link
            :to="{ path: '/shop', query: results[active].query ? { category: results[active].query } : {} }"
            class="ml-text-link"
          >{{ i18n.t('Shop this ritual', '浏览此系列') }} →</router-link>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed, ref } from 'vue';
import { useI18n } from '../../stores/i18n';
import { R2 } from '../../config/images';
import { isCategoryVisible } from '../../config/catalog';
const i18n = useI18n();

const results = computed(() => [
  { key: 'lift', en: 'Lift & Contour', cn: '提拉 · 轮廓', img: `${R2}/rebrand/cloud-rose-quartz-sculptor-stand.webp`, query: 'tools' },
  { key: 'depuff', en: 'De-Puff', cn: '消水肿 · 焕活', img: `${R2}/rebrand/rose-quartz-roller-guasha.webp`, query: 'tools' },
  { key: 'massage', en: 'Massage', cn: '按摩 · 舒缓', img: `${R2}/jade-facial-guasha.webp`, query: 'tools' },
  { key: 'body', en: 'Body Rituals', cn: '身体 · 沐浴', img: `${R2}/bath-asset-2.png`, query: isCategoryVisible('product') ? 'product' : 'tools' },
]);

const active = ref(0);
</script>
