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
        <span class="pill">{{ i18n.t('Handcrafted Bathware & Botanical Skincare', '手工沐浴器具与纯素植萃') }}</span>
        <h1 data-od-id="hero-title">{{ i18n.t('Skin & Water as Daily Ritual.', '让水与肌肤，成为日常仪式。') }}</h1>
        <p class="lead">{{ i18n.t('From active botanical skincare to handcrafted bathware — formulated, tested, and delivered for keepable daily sanctuaries.', '从活性植萃配方到手工沐浴器具，自主研发、检测并配送至全球，让每一次相遇都值得长期坚持。') }}</p>
        
        <div class="hero-cta">
          <router-link to="/shop" class="btn btn-primary" data-od-id="hero-shop-btn">
            {{ i18n.t('Shop the Collection', '浏览产品系列') }}
          </router-link>
          <a class="btn btn-secondary" data-od-id="hero-matrix-cta" href="#matrix">
            {{ i18n.t('Explore 10 Bath Tools', '探索十件浴具') }}
          </a>
          <a class="btn btn-ghost btn-arrow" href="#contact">
            {{ i18n.t('Free Skin Consultation', '免费肌肤咨询') }}
          </a>
        </div>

        <p class="hero-trust">
          <b>17+</b> {{ i18n.t('Years R&D', '年研发经验') }} &nbsp;·&nbsp;
          <b>100%</b> {{ i18n.t('Vegan Formulas', '纯素配方') }} &nbsp;·&nbsp;
          <b>20+</b> {{ i18n.t('Countries Served', '个国家与地区') }}
        </p>
      </div>
      <span class="scroll-mark">{{ i18n.t('SCROLL DOWN', '向下探索') }}</span>
    </section>

    <!-- ===== Craft Ribbon ===== -->
    <section class="ribbon" data-od-id="craft-ribbon">
      <div class="container ribbon-track">
        <span><i>01</i> {{ i18n.t('FSC Certified Wood', 'FSC 认证木材') }}</span>
        <span><i>02</i> {{ i18n.t('Small Batch Handcraft', '小批量手工制作') }}</span>
        <span><i>03</i> {{ i18n.t('100% Vegan Skincare', '100% 纯素配方') }}</span>
        <span><i>04</i> {{ i18n.t('ISO 9001 & 14001', '国际双重认证') }}</span>
        <span><i>05</i> {{ i18n.t('Zero Plastic Packaging', '无塑料包装') }}</span>
      </div>
    </section>

    <!-- ===== Stats / Atelier Principles ===== -->
    <section class="stats" data-od-id="atelier-stats">
      <div class="grid-4">
        <article class="stat">
          <div class="stat-num num">17<em>+</em></div>
          <p class="stat-label">{{ i18n.t('Years of formulation & craft laboratory experience', '年配方研发与工坊器具经验') }}</p>
        </article>
        <article class="stat">
          <div class="stat-num num">50<em>+</em></div>
          <p class="stat-label">{{ i18n.t('Clinically proven plant actives & natural materials', '项临床验证植物活性与天然材质') }}</p>
        </article>
        <article class="stat">
          <div class="stat-num num">100<em>%</em></div>
          <p class="stat-label">{{ i18n.t('Sustainable, cruelty-free and skin barrier safe', '可持续、零残忍与皮脂膜友好') }}</p>
        </article>
        <article class="stat">
          <div class="stat-num num">20<em>+</em></div>
          <p class="stat-label">{{ i18n.t('Countries exported with tracked express delivery', '个国家地区支持全程追踪配送') }}</p>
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
