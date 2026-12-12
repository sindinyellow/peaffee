<template>
  <div>
    <!-- ===== Closing CTA ===== -->
    <section class="section cta-strip" data-od-id="cta-strip">
      <div class="container">
        <h2>{{ i18n.t('Save a Quiet Moment for Daily Life.', '为日常留一段缓慢。') }}</h2>
        <p class="lead">{{ i18n.t('Start with a single well-crafted instrument or botanical formula and establish your enduring sanctuary of water and body.', '从一件真正称手的浴具或一瓶植萃配方开始，建立属于你的水与身体仪式。') }}</p>
        <div class="cta-btns">
          <router-link to="/shop" class="btn btn-primary btn-lg" data-od-id="closing-shop-cta">
            {{ i18n.t('Explore the Collection', '浏览全线产品') }}
          </router-link>
          <a class="btn btn-secondary btn-lg" data-od-id="closing-cta" href="#matrix">
            {{ i18n.t('Select First Bath Tool', '挑选第一件浴具') }}
          </a>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { useI18n } from '../../stores/i18n';

const i18n = useI18n();
</script>
