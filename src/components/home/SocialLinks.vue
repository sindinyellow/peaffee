<template>
  <div class="social-links" :class="{ 'social-links-dark': dark }">
    <a v-if="SITE.social.instagram" :href="SITE.social.instagram" target="_blank" rel="noopener" aria-label="Instagram">
      <svg class="social-logo social-instagram" viewBox="0 0 48 48" fill="none" stroke="#fff" stroke-width="3" aria-hidden="true">
        <rect x="10.5" y="10.5" width="27" height="27" rx="8" />
        <circle cx="24" cy="24" r="6.5" />
        <circle cx="31.7" cy="16.3" r="1.8" fill="#fff" stroke="none" />
      </svg>
      <span v-if="!dark" class="social-name">Instagram</span>
    </a>
    <a v-if="SITE.social.facebook" :href="SITE.social.facebook" target="_blank" rel="noopener" aria-label="Facebook">
      <svg class="social-logo social-facebook" viewBox="0 0 48 48" fill="#fff" aria-hidden="true">
        <path transform="translate(1.9 6.2) scale(1.9)" d="M14 13.5h2.500l1-4H14v-2c0-1.030 0-2 2-2h1.500V2.140C17.174 2.097 15.943 2 14.643 2 11.928 2 10 3.657 10 6.700v2.800H7v4h3V22h4z" />
      </svg>
      <span v-if="!dark" class="social-name">Facebook</span>
    </a>
    <a v-if="SITE.social.tiktok" :href="SITE.social.tiktok" target="_blank" rel="noopener" aria-label="TikTok">
      <svg class="social-logo social-tiktok" viewBox="0 0 48 48" aria-hidden="true">
        <g v-for="layer in TIKTOK_LAYERS" :key="layer.fill" :fill="layer.fill" :transform="`translate(${layer.at}) scale(1.35)`">
          <path :d="TIKTOK_NOTE" />
        </g>
      </svg>
      <span v-if="!dark" class="social-name">TikTok</span>
    </a>
    <a v-if="SITE.email" :href="`mailto:${SITE.email}`" :aria-label="`Email ${SITE.email}`" :title="SITE.email">
      <svg class="social-logo social-email" viewBox="0 0 48 48" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
        <rect x="9.5" y="13.5" width="29" height="21" rx="4" />
        <path d="M11 16.500 24 26l13-9.500" />
      </svg>
      <span v-if="!dark" class="social-name">Email</span>
    </a>
  </div>
</template>

<script setup>
// 链接统一在 src/config/site.js 的 social 里修改；留空则不显示该图标；邮箱用 SITE.email
import { SITE } from '../../config/site';

defineProps({ dark: { type: Boolean, default: false } });

const TIKTOK_NOTE = 'M19.59 6.69a4.83 4.83 0 0 1-3.77-4.25V2h-3.45v13.67a2.89 2.89 0 0 1-5.2 1.74 2.89 2.89 0 0 1 2.31-4.64 2.93 2.93 0 0 1 .88.13V9.4a6.84 6.84 0 0 0-1-.05A6.33 6.33 0 0 0 5 20.1a6.34 6.34 0 0 0 10.86-4.43v-7a8.16 8.16 0 0 0 4.77 1.52v-3.4a4.85 4.85 0 0 1-1-.1z';
// The cyan and red edges of the TikTok mark sit behind the white note.
const TIKTOK_LAYERS = [
  { fill: '#25f4ee', at: '7 6.700' },
  { fill: '#fe2c55', at: '9 8.500' },
  { fill: '#fff', at: '8 7.600' },
];
</script>

<style scoped>
.social-links { display: flex; justify-content: center; gap: 36px; margin-top: 44px; }
.social-links a { display: flex; flex-direction: column; align-items: center; gap: 12px; color: #2b2723; text-decoration: none; }
.social-logo { display: block; width: 56px; height: 56px; border-radius: 23%; transition: transform 0.25s ease; }
.social-instagram { background: radial-gradient(circle at 30% 107%, #fdf497 0%, #fdf497 5%, #fd5949 45%, #d6249f 60%, #285aeb 90%); }
.social-facebook { background: #0866ff; }
.social-tiktok { background: #000; }
.social-email { background: #1f3a2b; color: #fff; }
.social-name { font: 500 14px/1.2 var(--font-body); }
.social-links a:hover .social-logo { transform: translateY(-3px); }
.social-links a:focus-visible { outline: none; }
.social-links a:focus-visible .social-logo { outline: 2px solid currentColor; outline-offset: 3px; }

.social-links-dark { gap: 20px; margin-top: 32px; }
.social-links-dark a { color: #f5efe4; }
.social-links-dark .social-logo { width: 44px; height: 44px; }
.social-links-dark .social-email { background: #f5efe4; color: #1f3a2b; }

@media (prefers-reduced-motion: reduce) {
  .social-logo { transition: none; }
}
</style>
