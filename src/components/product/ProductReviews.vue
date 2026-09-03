<template>
  <section class="pdp-reviews-section" id="reviews">
    <div class="reviews-header">
      <div>
        <p class="eyebrow">{{ i18n.t('Customer Notes', '买家真实札记') }}</p>
        <h2>{{ i18n.t('Verified Experience Notes', '来自日常仪式的私人札记') }}</h2>
      </div>
      <div class="reviews-score-summary">
        <span class="big-score">4.9</span>
        <div class="big-stars-col">
          <span class="rating-stars">★★★★★</span>
          <span class="sub-score-text">120+ {{ i18n.t('Verified Purchases · 98% Recommend', '位真实购买者 · 98% 强烈推荐') }}</span>
        </div>
      </div>
    </div>

    <div class="reviews-grid">
      <article v-for="(rev, idx) in customerReviews" :key="idx" class="pdp-review-card">
        <div class="rev-card-top">
          <div class="rating-stars">★★★★★</div>
          <span class="rev-date">{{ rev.date }}</span>
        </div>
        <h4 class="rev-headline">“{{ rev.title }}”</h4>
        <p class="rev-body">{{ rev.body }}</p>
        <div class="rev-author-row">
          <div class="author-avatar">{{ rev.name.charAt(0) }}</div>
          <div class="author-info">
            <strong>{{ rev.name }}</strong>
            <span>{{ rev.skin }} · {{ rev.edition }}</span>
          </div>
        </div>
      </article>
    </div>
  </section>
</template>

<script setup>
import { useI18n } from '../../stores/i18n';

defineProps({
  customerReviews: { type: Array, default: () => [] },
});

const i18n = useI18n();
</script>
