<template>
  <section class="ml-hero" data-od-id="hero">
    <div class="ml-hero-copy">
      <div class="ml-hero-copy-inner">
        <p class="ml-eyebrow">{{ i18n.t('A Ritual of Wellness', '一场身心疗愈的仪式') }}</p>
        <h1 data-od-id="hero-title">{{ i18n.t('Skincare, as a daily act of care.', '护肤，是每日对自己的温柔照料。') }}</h1>
        <p class="ml-hero-lead">
          {{ i18n.t('Botanical formulas and hand-finished crystal tools, rooted in time-honoured rituals — made to sculpt, calm and bring your skin back to balance.', '植萃配方与手工打磨的天然晶石器具，承袭古老的护理仪式——提拉、舒缓，让肌肤回归平衡。') }}
        </p>
        <router-link to="/shop" class="ml-btn ml-btn-dark" data-od-id="hero-shop-btn">
          {{ i18n.t('Shop the Collection', '浏览产品系列') }}
        </router-link>
        <p class="ml-hero-trust">
          <span>100% {{ i18n.t('Vegan', '纯素配方') }}</span>
          <span class="dot">·</span>
          <span>{{ i18n.t('Cruelty-Free', '零残忍') }}</span>
          <span class="dot">·</span>
          <span>{{ i18n.t('Hand-finished', '手工打磨') }}</span>
        </p>
      </div>
    </div>
    <div class="ml-hero-visual">
      <img
        class="ml-hero-media"
        :src="`${R2}/bath-asset-1.png`"
        :alt="i18n.t('Bath tools in soft morning light', '晨光中的沐浴器具')"
        fetchpriority="high"
      />
      <div class="ml-hero-visual-shade"></div>
      <div class="ml-hero-visual-word">
        <span>PEAFFEE</span>
        <small>{{ i18n.t('BOTANICAL RITUALS', '植萃护理仪式') }}</small>
      </div>
      <a class="ml-hero-scroll" href="#ritual">{{ i18n.t('Scroll to explore', '向下探索') }} ↓</a>
    </div>
  </section>
</template>

<script setup>
import { useI18n } from '../../stores/i18n';
import { SITE } from '../../config/site';

const i18n = useI18n();
const R2 = SITE.r2Domain || 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets';
</script>
