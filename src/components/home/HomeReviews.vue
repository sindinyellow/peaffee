<template>
  <div>
    <!-- Customer reviews were removed: the previous quotes were placeholders that
         referenced products Peaffee doesn't sell. Add real, attributable reviews here. -->

    <!-- ===== Closing CTA ===== -->
    <section class="section cta-strip" data-od-id="cta-strip">
      <div class="container">
        <h2>{{ i18n.t('Save a Quiet Moment for Daily Life.', '为日常留一段缓慢。') }}</h2>
        <p class="lead">{{ i18n.t('Start with a single stone or brush, and five quiet minutes a day.', '从一块晶石或一把沐浴刷开始，每天留出安静的五分钟。') }}</p>
        <div class="cta-btns">
          <router-link to="/shop" class="btn btn-primary btn-lg" data-od-id="closing-shop-cta">
            {{ i18n.t('Explore the Collection', '浏览全线产品') }}
          </router-link>
          <a class="btn btn-secondary btn-lg" data-od-id="closing-cta" href="#matrix">
            {{ i18n.t('Choose Your First Tool', '挑选第一件器具') }}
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
