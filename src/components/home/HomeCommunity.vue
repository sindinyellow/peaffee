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

      <div class="ml-community-social">
        <a
          v-for="s in socials"
          :key="s.name"
          :href="s.url"
          target="_blank"
          rel="noopener"
          class="ml-social-pill"
          :aria-label="s.name"
        ><span v-html="s.icon"></span>{{ s.name }}</a>
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed } from 'vue';
import { useI18n } from '../../stores/i18n';
import { SITE } from '../../config/site';
const i18n = useI18n();
const R2 = SITE.r2Domain || 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets';

const tiles = computed(() => [
  { src: '/assets/rebrand/rose-petal-brush-gift.webp', en: 'Rose Petal Detangling Brush', cn: '玫瑰花瓣镂空顺发梳' },
  { src: `${R2}/bath-asset-2.png`, en: 'Bath tools flat lay', cn: '沐浴器具平铺' },
  { src: `${R2}/jade-facial-guasha.webp`, en: 'Jade Gua Sha', cn: '玉石刮痧板' },
  { src: `${R2}/bath-asset-3.png`, en: 'Handcrafted brush', cn: '手工沐浴刷' },
  { src: `${R2}/amethyst-facial-guasha.webp`, en: 'Amethyst Gua Sha', cn: '紫晶刮痧板' },
  { src: `${R2}/botanical-bath-brush.webp`, en: 'Botanical Bath Brush', cn: '天然木柄沐浴刷' },
]);

// TODO: 官方账号确认后替换真实链接（当前为占位 #）
const socials = [
  { name: 'Instagram', url: '#', icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6"><rect x="2" y="2" width="20" height="20" rx="5"/><circle cx="12" cy="12" r="4"/><circle cx="17.5" cy="6.5" r="1" fill="currentColor" stroke="none"/></svg>' },
  { name: 'Facebook', url: '#', icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6"><path d="M18 2h-3a5 5 0 0 0-5 5v3H7v4h3v8h4v-8h3l1-4h-4V7a1 1 0 0 1 1-1h3z"/></svg>' },
  { name: 'TikTok', url: '#', icon: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M19.59 6.69a4.83 4.83 0 0 1-3.77-4.25V2h-3.45v13.67a2.89 2.89 0 0 1-5.2 1.74 2.89 2.89 0 0 1 2.31-4.64 2.93 2.93 0 0 1 .88.13V9.4a6.84 6.84 0 0 0-1-.05A6.33 6.33 0 0 0 5 20.1a6.34 6.34 0 0 0 10.86-4.43v-7a8.16 8.16 0 0 0 4.77 1.52v-3.4a4.85 4.85 0 0 1-1-.1z"/></svg>' },
];
</script>
