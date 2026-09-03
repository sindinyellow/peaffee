<template>
  <section class="pdp-faq-section">
    <div class="faq-head">
      <p class="eyebrow">FAQ</p>
      <h2>{{ i18n.t('Frequently Asked Questions', '关于该商品的常见疑问') }}</h2>
    </div>

    <div class="faq-list">
      <div
        v-for="(faq, fIdx) in faqs"
        :key="fIdx"
        class="faq-item"
        :class="{ open: openFaq === fIdx }"
      >
        <button type="button" class="faq-question" @click="openFaq = openFaq === fIdx ? null : fIdx">
          <span>{{ i18n.lang === 'cn' ? faq.qCn : faq.qEn }}</span>
          <span class="faq-icon">{{ openFaq === fIdx ? '−' : '+' }}</span>
        </button>
        <div v-if="openFaq === fIdx" class="faq-answer">
          <p>{{ i18n.lang === 'cn' ? faq.aCn : faq.aEn }}</p>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { ref } from 'vue';
import { useI18n } from '../../stores/i18n';

defineProps({
  faqs: { type: Array, default: () => [] },
});

const i18n = useI18n();
const openFaq = ref(0);
</script>
