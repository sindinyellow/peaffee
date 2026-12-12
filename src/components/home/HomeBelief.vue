<template>
  <section class="ml-belief" data-od-id="brand-belief">
    <div class="ml-belief-icon" aria-hidden="true">
      <svg viewBox="0 0 64 64" fill="none" stroke="currentColor" stroke-width="1.1">
        <path d="M32 6c3 10 3 14 0 20-3-6-3-10 0-20Z"/>
        <path d="M32 58c-3-10-3-14 0-20 3 6 3 10 0 20Z"/>
        <path d="M6 32c10-3 14-3 20 0-6 3-10 3-20 0Z"/>
        <path d="M58 32c-10 3-14 3-20 0 6-3 10-3 20 0Z"/>
        <circle cx="32" cy="32" r="6"/>
        <path d="M14 14c6 2 10 5 13 9M50 14c-6 2-10 5-13 9M14 50c6-2 10-5 13-9M50 50c-6-2-10-5-13-9"/>
      </svg>
    </div>
    <h2>{{ i18n.t('We believe that self-care is a ritual of wellness and healing.', '我们相信，自我呵护是一场关于身心疗愈的仪式。') }}</h2>
    <p class="ml-eyebrow">PEAFFEE · {{ i18n.t('BOTANICAL SKINCARE & CRYSTAL TOOLS', '植萃护肤与天然晶石器具') }}</p>
  </section>
</template>

<script setup>
import { useI18n } from '../../stores/i18n';
const i18n = useI18n();
</script>
