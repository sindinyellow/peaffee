<template>
  <div>
    <!-- ===== Hero ===== -->
    <section class="hero" data-od-id="hero">
      <img
        class="hero-media"
        :src="`${R2}/bath-asset-1.png`"
        :alt="i18n.t('Morning light and steam on handcrafted wooden bath brush', '晨光与蒸汽中的手工木质沐浴刷')"
        fetchpriority="high"
      />
      <div class="container hero-content">
        <span class="pill">{{ i18n.t('Natural Crystal & Handcrafted Bath Tools', '天然晶石与手工沐浴器具') }}</span>
        <h1 data-od-id="hero-title">{{ i18n.t('Skin & Water as Daily Ritual.', '让水与肌肤，成为日常仪式。') }}</h1>
        <p class="lead">{{ i18n.t('Hand-polished rose quartz, amethyst and jade for the face; lotus-wood brushes for the bath. Simple tools, made to be kept for years.', '面部用天然粉晶、紫晶与玉石，手工打磨；沐浴用荷木刷与软毛刷。简单的器具，值得用上很多年。') }}</p>
        
        <div class="hero-cta">
          <router-link to="/shop" class="btn btn-primary" data-od-id="hero-shop-btn">
            {{ i18n.t('Shop the Collection', '浏览产品系列') }}
          </router-link>
          <a class="btn btn-secondary" data-od-id="hero-matrix-cta" href="#matrix">
            {{ i18n.t('Explore the Tools', '探索全部器具') }}
          </a>
          <a class="btn btn-ghost btn-arrow" href="#contact">
            {{ i18n.t('Ask How to Use', '咨询使用方法') }}
          </a>
        </div>

        <p class="hero-trust">
          <b>{{ i18n.t('Natural stone', '天然晶石') }}</b> {{ i18n.t('rose quartz, amethyst & jade', '粉晶、紫晶与玉石') }} &nbsp;·&nbsp;
          <b>{{ i18n.t('Lotus wood', '荷木') }}</b> {{ i18n.t('bath brushes', '沐浴刷') }}
        </p>
      </div>
      <span class="scroll-mark">{{ i18n.t('SCROLL DOWN', '向下探索') }}</span>
    </section>

    <!-- ===== Craft Ribbon ===== -->
    <section class="ribbon" data-od-id="craft-ribbon">
      <div class="container ribbon-track">
        <span><i>01</i> {{ i18n.t('Natural Rose Quartz', '天然粉晶') }}</span>
        <span><i>02</i> {{ i18n.t('Amethyst & Jade', '紫晶与玉石') }}</span>
        <span><i>03</i> {{ i18n.t('Hand-Polished Edges', '手工打磨边缘') }}</span>
        <span><i>04</i> {{ i18n.t('Lotus Wood Brushes', '荷木沐浴刷') }}</span>
        <span><i>05</i> {{ i18n.t('Velvet Pouch Included', '附赠丝绒收纳袋') }}</span>
      </div>
    </section>

    <!-- ===== Stats / Atelier Principles ===== -->
    <section class="stats" data-od-id="atelier-stats">
      <div class="grid-4">
        <article class="stat">
          <div class="stat-num">{{ i18n.t('Rose Quartz', '粉晶') }}</div>
          <p class="stat-label">{{ i18n.t('Soft pink stone for everyday facial gliding and morning de-puffing.', '柔粉色晶石，适合日常面部推刮与晨起消肿。') }}</p>
        </article>
        <article class="stat">
          <div class="stat-num">{{ i18n.t('Amethyst', '紫晶') }}</div>
          <p class="stat-label">{{ i18n.t('Deep violet stone that feels naturally cool against the skin.', '深紫色晶石，贴肤自然微凉。') }}</p>
        </article>
        <article class="stat">
          <div class="stat-num">{{ i18n.t('Jade', '玉石') }}</div>
          <p class="stat-label">{{ i18n.t('The traditional green stone of classic gua sha.', '传统刮痧最常用的经典绿玉。') }}</p>
        </article>
        <article class="stat">
          <div class="stat-num">{{ i18n.t('Lotus Wood', '荷木') }}</div>
          <p class="stat-label">{{ i18n.t('Wooden handles with natural bristles, for dry or wet brushing.', '木质手柄配天然鬃毛，干刷湿刷皆宜。') }}</p>
        </article>
      </div>
    </section>
  </div>
</template>

<script setup>
import { useI18n } from '../../stores/i18n';
import { SITE } from '../../config/site';

const i18n = useI18n();
const R2 = SITE.r2Domain || 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets';
</script>
