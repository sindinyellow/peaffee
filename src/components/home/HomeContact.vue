<template>
  <section class="ml-newsletter" id="contact" data-od-id="newsletter">
    <div class="ml-newsletter-photo">
      <img :src="`${R2}/bath-asset-1.png`" :alt="i18n.t('A quiet bath ritual', '安静的沐浴时刻')" loading="lazy" />
      <div class="ml-newsletter-shade"></div>
    </div>
    <div class="ml-newsletter-inner">
      <p class="ml-eyebrow">{{ i18n.t('Stay in the Ritual', '保持这份仪式') }}</p>
      <h2>{{ i18n.t('Want 10% off your first order?', '首单想享 9 折优惠？') }}</h2>
      <p class="ml-newsletter-sub">
        {{ i18n.t('Subscribe for new botanical formulas, ritual stories and a little note from the atelier — plus 10% off your first order with code WELCOME10.', '订阅获取新配方、仪式灵感与工坊手记——并用优惠码 WELCOME10 享首单 9 折。') }}
      </p>
      <form class="ml-newsletter-form" @submit.prevent="subscribe">
        <input
          v-model="email"
          type="email"
          required
          :placeholder="i18n.t('Email address', '输入你的电子邮箱')"
          :aria-label="i18n.t('Email address', '电子邮箱')"
        />
        <button type="submit">{{ i18n.t('Subscribe', '立即订阅') }}</button>
      </form>
      <p v-if="done" class="ml-newsletter-done">
        {{ i18n.t('Thank you — your 10% off code is WELCOME10.', '感谢订阅——你的 9 折优惠码是 WELCOME10。') }}
      </p>
      <div class="ml-newsletter-socials">
        <a v-for="s in socials" :key="s.name" :href="s.url" target="_blank" rel="noopener" :aria-label="s.name" v-html="s.icon"></a>
      </div>
    </div>
  </section>
</template>

<script setup>
import { ref } from 'vue';
import { useI18n } from '../../stores/i18n';
import { useUiStore } from '../../stores/ui';
import { SITE } from '../../config/site';

const i18n = useI18n();
const ui = useUiStore();
const R2 = SITE.r2Domain || 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets';
const email = ref('');
const done = ref(false);

function subscribe() {
  if (!email.value) return;
  done.value = true;
  ui.showToast(i18n.t('Thank you for subscribing!', '🎉 感谢订阅！'));
  email.value = '';
}

// TODO: 官方账号确认后替换真实链接
const socials = [
  { name: 'Facebook', url: '#', icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M18 2h-3a5 5 0 0 0-5 5v3H7v4h3v8h4v-8h3l1-4h-4V7a1 1 0 0 1 1-1h3z"/></svg>' },
  { name: 'Instagram', url: '#', icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><rect x="2" y="2" width="20" height="20" rx="5"/><circle cx="12" cy="12" r="4"/><circle cx="17.5" cy="6.5" r="1" fill="currentColor" stroke="none"/></svg>' },
  { name: 'TikTok', url: '#', icon: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M19.59 6.69a4.83 4.83 0 0 1-3.77-4.25V2h-3.45v13.67a2.89 2.89 0 0 1-5.2 1.74 2.89 2.89 0 0 1 2.31-4.64 2.93 2.93 0 0 1 .88.13V9.4a6.84 6.84 0 0 0-1-.05A6.33 6.33 0 0 0 5 20.1a6.34 6.34 0 0 0 10.86-4.43v-7a8.16 8.16 0 0 0 4.77 1.52v-3.4a4.85 4.85 0 0 1-1-.1z"/></svg>' },
];
</script>
