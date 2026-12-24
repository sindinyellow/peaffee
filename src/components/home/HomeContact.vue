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
      <SocialLinks dark />
    </div>
  </section>
</template>

<script setup>
import { ref } from 'vue';
import { useI18n } from '../../stores/i18n';
import { useUiStore } from '../../stores/ui';
import { R2 } from '../../config/images';
import SocialLinks from './SocialLinks.vue';

const i18n = useI18n();
const ui = useUiStore();
const email = ref('');
const done = ref(false);

function subscribe() {
  if (!email.value) return;
  done.value = true;
  ui.showToast(i18n.t('Thank you for subscribing!', '🎉 感谢订阅！'));
  email.value = '';
}

</script>
