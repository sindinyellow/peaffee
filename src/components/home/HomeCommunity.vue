<template>
  <section class="section ml-community" data-od-id="community">
    <div class="container">
      <div class="ml-section-head ml-section-head-center">
        <div>
          <p class="ml-eyebrow">{{ i18n.t('Join our Community', '加入我们的社区') }}</p>
          <h2>{{ i18n.t('Rituals, shared.', '让仪式，被分享。') }}</h2>
        </div>
        <p class="ml-heritage-intro">
          {{ i18n.t('Follow along for rituals, skincare notes and a little daily calm.', '关注我们，获取护理仪式、护肤笔记与一点日常的从容。') }}
        </p>
      </div>

      <div class="ml-community-grid">
        <div v-for="(img, i) in tiles" :key="i" class="ml-community-tile">
          <img :src="img.src" :alt="i18n.lang === 'cn' ? img.cn : img.en" loading="lazy" />
        </div>
      </div>

      <SocialLinks />
    </div>
  </section>
</template>

<script setup>
import { computed } from 'vue';
import { useI18n } from '../../stores/i18n';
import { R2 } from '../../config/images';
import SocialLinks from './SocialLinks.vue';
const i18n = useI18n();

const tiles = computed(() => [
  { src: `${R2}/rebrand/rose-petal-brush-gift.webp`, en: 'Rose Petal Detangling Brush', cn: '玫瑰花瓣镂空顺发梳' },
  { src: `${R2}/bath-asset-2.png`, en: 'Bath tools flat lay', cn: '沐浴器具平铺' },
  { src: `${R2}/jade-facial-guasha.webp`, en: 'Jade Gua Sha', cn: '玉石刮痧板' },
  { src: `${R2}/bath-asset-3.png`, en: 'Handcrafted brush', cn: '手工沐浴刷' },
  { src: `${R2}/amethyst-facial-guasha.webp`, en: 'Amethyst Gua Sha', cn: '紫晶刮痧板' },
  { src: `${R2}/botanical-bath-brush.webp`, en: 'Botanical Bath Brush', cn: '天然木柄沐浴刷' },
]);

</script>
