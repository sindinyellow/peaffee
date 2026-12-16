<template>
  <section class="pdp-editorial-section" aria-label="Product ritual visual story">
    <!-- Full-Width Scene Banner -->
    <div v-if="editorial.banner" class="pdp-editorial-banner">
      <img
        :src="editorial.banner.image"
        :alt="bi(editorial.banner.titleEn, editorial.banner.titleCn) || productTitle"
        loading="lazy"
      />
      <div class="pdp-editorial-banner-scrim"></div>
      <div class="pdp-editorial-banner-copy">
        <span class="pdp-editorial-eyebrow">{{ bi(editorial.banner.eyebrowEn, editorial.banner.eyebrowCn) }}</span>
        <h2>{{ bi(editorial.banner.titleEn, editorial.banner.titleCn) }}</h2>
        <p>{{ bi(editorial.banner.descEn, editorial.banner.descCn) }}</p>
      </div>
    </div>

    <!-- Alternating Usage & Scene Stories -->
    <div v-if="editorial.stories && editorial.stories.length" class="pdp-editorial-stories">
      <article
        v-for="(story, idx) in editorial.stories"
        :key="story.step || idx"
        class="pdp-editorial-story"
        :class="{ 'is-reversed': idx % 2 === 1 }"
      >
        <div class="pdp-editorial-media">
          <img
            :src="story.image"
            :alt="bi(story.titleEn, story.titleCn)"
            loading="lazy"
          />
        </div>
        <div class="pdp-editorial-body">
          <span class="pdp-editorial-tag">
            {{ story.step ? `${story.step} · ` : '' }}{{ bi(story.tagEn, story.tagCn) }}
          </span>
          <h3>{{ bi(story.titleEn, story.titleCn) }}</h3>
          <p class="pdp-editorial-desc">{{ bi(story.descEn, story.descCn) }}</p>
          <ul v-if="pointsOf(story).length" class="pdp-editorial-points">
            <li v-for="(pt, pIdx) in pointsOf(story)" :key="pIdx">{{ pt }}</li>
          </ul>
        </div>
      </article>
    </div>
  </section>
</template>

<script setup>
import { useI18n } from '../../stores/i18n';

defineProps({
  editorial: { type: Object, required: true },
  productTitle: { type: String, default: '' },
});

const i18n = useI18n();
const bi = (en, cn) => (i18n.lang === 'cn' ? (cn || en) : (en || cn));
const pointsOf = (story) => (i18n.lang === 'cn' ? (story.pointsCn || story.pointsEn || []) : (story.pointsEn || story.pointsCn || []));
</script>
