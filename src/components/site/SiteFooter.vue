<template>
  <footer class="shop-footer">
    <!-- Trust Badges Bar -->
    <div class="footer-trust-bar">
      <div class="shop-container footer-trust-grid">
        <div class="trust-badge-item">
          <svg class="trust-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect><path d="M7 11V7a5 5 0 0 1 10 0v4"></path></svg>
          <span class="trust-text">{{ i18n.t('SSL Secure Checkout', '256位 SSL 安全加密') }}</span>
        </div>
        <div class="trust-badge-item">
          <svg class="trust-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"></path></svg>
          <span class="trust-text">{{ i18n.t('Natural Stone & Wood', '天然晶石与木材') }}</span>
        </div>
        <div class="trust-badge-item">
          <svg class="trust-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6"><rect x="1" y="3" width="15" height="13"></rect><polygon points="16 8 20 8 23 11 23 16 16 16 16 8"></polygon><circle cx="5.5" cy="18.5" r="2.5"></circle><circle cx="18.5" cy="18.5" r="2.5"></circle></svg>
          <span class="trust-text">{{ i18n.t('Global Tracked Shipping', '全球可追踪物流') }}</span>
        </div>
        <div class="trust-badge-item">
          <svg class="trust-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6"><circle cx="12" cy="12" r="10"></circle><polyline points="12 6 12 12 16 14"></polyline></svg>
          <span class="trust-text">{{ i18n.t('30-Day Guarantee', '30天无忧退换保障') }}</span>
        </div>
      </div>
    </div>

    <!-- Newsletter Subscribe Section -->
    <div class="footer-newsletter-section">
      <div class="shop-container footer-newsletter-inner">
        <div class="newsletter-copy">
          <h3>{{ i18n.t('Subscribe to Peaffee Journal', '订阅 Peaffee 手记') }}</h3>
          <p>{{ i18n.t('Get 10% off your first order, plus gua sha techniques and tool care notes.', '订阅即享首单 9 折（使用优惠码 WELCOME10），以及刮痧手法与器具养护知识。') }}</p>
        </div>
        <form class="newsletter-form" @submit.prevent="submitNewsletter">
          <div class="newsletter-input-wrap">
            <input
              v-model="newsletterEmail"
              type="email"
              required
              :placeholder="i18n.t('Your email address', '输入你的电子邮箱')"
              class="newsletter-input"
            >
            <button type="submit" class="newsletter-submit-btn">
              {{ i18n.t('Subscribe', '立即订阅') }}
            </button>
          </div>
          <p v-if="subscribed" class="newsletter-success-msg">
            {{ i18n.t('Thank you for subscribing!', '🎉 感谢订阅！首单优惠码为 WELCOME10') }}
          </p>
        </form>
      </div>
    </div>

    <!-- Main Footer -->
    <div class="shop-container shop-footer-inner">
      <div>
        <img src="https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets/peaffee-logo.svg" alt="PEAFFEE" width="120" height="30">
        <p class="shop-footer-tagline">{{ i18n.t('Natural crystal and handcrafted bath tools for a slower daily ritual.', '天然晶石与手工沐浴器具，让每天的护理慢下来。') }}</p>
      </div>
      <div class="shop-footer-links">
        <router-link to="/" class="footer-link">{{ i18n.t('Home', '首页') }}</router-link>
        <router-link to="/shop" class="footer-link">{{ i18n.t('Shop', '产品系列') }}</router-link>
        <router-link to="/about" class="footer-link">{{ i18n.t('Our Story', '品牌故事') }}</router-link>
        <button type="button" class="footer-link footer-chat-btn" @click="openLiveChat">{{ i18n.t('Live Support', '在线客服') }}</button>
        <router-link to="/terms" class="footer-link">{{ i18n.t('Terms', '服务条款') }}</router-link>
        <router-link to="/privacy" class="footer-link">{{ i18n.t('Privacy', '隐私政策') }}</router-link>
        <a :href="'mailto:' + SITE.email" class="footer-link">{{ SITE.email }}</a>
        <span>{{ SITE.copyright }}</span>
      </div>
    </div>
  </footer>
</template>

<script setup>
import { ref } from 'vue';
import { useI18n } from '../../stores/i18n';
import { useUiStore } from '../../stores/ui';
import { SITE } from '../../config/site';
import { openLiveChat } from '../../utils/chat';

const i18n = useI18n();
const ui = useUiStore();
const newsletterEmail = ref('');
const subscribed = ref(false);

function submitNewsletter() {
  if (!newsletterEmail.value) return;
  subscribed.value = true;
  ui.showToast(i18n.t('Thank you for subscribing!', '🎉 感谢订阅！首单优惠码为 WELCOME10'));
  newsletterEmail.value = '';
}
</script>

<style scoped>
.footer-trust-bar {
  border-bottom: 1px solid var(--shop-line);
  padding: 24px 0;
}
.footer-trust-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  align-items: center;
}
.trust-badge-item {
  display: flex;
  align-items: center;
  gap: 10px;
  justify-content: center;
  color: var(--shop-ink);
}
.trust-icon {
  width: 18px;
  height: 18px;
  flex-shrink: 0;
  color: #9a7b55;
}
.trust-text {
  font-size: 11px;
  letter-spacing: 0.04em;
  font-weight: 500;
}

.footer-newsletter-section {
  padding: 48px 0 36px;
  border-bottom: 1px solid var(--shop-line);
  margin-bottom: 42px;
}
.footer-newsletter-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 32px;
  flex-wrap: wrap;
}
.newsletter-copy h3 {
  font-family: var(--font-serif);
  font-size: 24px;
  color: var(--shop-ink);
  font-weight: 400;
  margin-bottom: 6px;
}
.newsletter-copy p {
  font-size: 13px;
  color: var(--shop-muted);
}
.newsletter-form {
  min-width: 320px;
  max-width: 440px;
  flex: 1;
}
.newsletter-input-wrap {
  display: flex;
  gap: 8px;
}
.newsletter-input {
  flex: 1;
  padding: 12px 16px;
  background: var(--shop-cream);
  border: 1px solid var(--shop-line);
  border-radius: 0;
  color: var(--shop-ink);
  font-size: 13px;
  outline: none;
  transition: border-color .2s;
}
.newsletter-input:focus {
  border-color: var(--shop-ink);
}
.newsletter-input::placeholder {
  color: var(--shop-muted);
}
.newsletter-submit-btn {
  padding: 12px 20px;
  background: var(--shop-ink);
  color: #fff;
  border: none;
  border-radius: 0;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: .06em;
  text-transform: uppercase;
  cursor: pointer;
  transition: opacity .2s;
  white-space: nowrap;
}
.newsletter-submit-btn:hover {
  opacity: 0.9;
}
.newsletter-success-msg {
  color: var(--shop-green);
  font-size: 12px;
  margin-top: 8px;
}

@media (max-width: 768px) {
  .footer-trust-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px 12px;
  }
  .footer-newsletter-inner {
    flex-direction: column;
    align-items: flex-start;
  }
  .newsletter-form {
    width: 100%;
    min-width: 0;
  }
}

.footer-chat-btn {
  background: transparent;
  border: none;
  cursor: pointer;
  padding: 0;
  font-family: inherit;
  /* match the router-link styling in .shop-footer-links a */
  color: var(--shop-muted);
  font-size: 11px;
  font-weight: 600;
  letter-spacing: .12em;
  text-transform: uppercase;
  transition: color .25s ease;
}
.footer-chat-btn:hover {
  color: var(--shop-green);
}
</style>
