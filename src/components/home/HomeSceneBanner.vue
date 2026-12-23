<template>
  <section class="ml-gallery ml-routine-scene" id="ritual-scene" data-od-id="ritual-scene">
    <div class="container">
      <div class="ml-section-head ml-section-head-center">
        <div>
          <p class="ml-eyebrow">{{ i18n.t('Learn with us', '与我们一起学习') }}</p>
          <h2>{{ i18n.t('How to use our tools', '如何使用我们的器具') }}</h2>
        </div>
      </div>
      <router-link to="/shop" class="ml-scene-banner">
        <img
          :src="`${R2}/rebrand/spa-routine-scene-v2.webp`"
          :alt="i18n.t('A serene spa bathroom with folded towels, a rose quartz gua sha and serum', '宁静的spa浴室：白毛巾、粉晶刮痧板与精华')"
          loading="lazy"
        />
        <div class="ml-scene-shade ml-scene-shade-center"></div>
        <div class="ml-scene-copy ml-scene-copy-center">
          <span class="ml-scene-kicker">{{ i18n.t('The Bath Ritual', '沐浴仪式') }}</span>
          <h3>{{ i18n.t('A few quiet minutes, just for you.', '留一段静谧时光，只属于你。') }}</h3>
          <span class="ml-scene-link">{{ i18n.t('Explore the collection', '探索系列') }} ↗</span>
        </div>
      </router-link>
    </div>
  </section>
</template>

<script setup>
import { useI18n } from '../../stores/i18n';
import { R2 } from '../../config/images';
const i18n = useI18n();
</script>
