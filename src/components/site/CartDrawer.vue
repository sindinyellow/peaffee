<template>
  <teleport to="body">
    <transition name="drawer-fade">
      <div
        v-if="ui.cartDrawerOpen"
        class="cart-drawer-overlay"
        role="dialog"
        aria-modal="true"
        aria-label="Shopping Bag Drawer"
        @click.self="ui.closeCart"
      >
        <div class="cart-drawer-panel">
          <!-- Header -->
          <div class="drawer-header">
            <div class="drawer-header-title">
              <span class="drawer-eyebrow">{{ i18n.t('Your Bag', '你的购物袋') }}</span>
              <h3>{{ i18n.t('Sanctuary Bag', '所选护理器具') }} ({{ cart.count }})</h3>
            </div>
            <button
              type="button"
              class="drawer-close-btn"
              :aria-label="i18n.t('Close Bag', '关闭购物袋')"
              @click="ui.closeCart"
            >
              ✕
            </button>
          </div>

          <!-- Free Shipping Progress Bar -->
          <div v-if="requiresShipping" class="drawer-shipping-bar">
            <div class="shipping-bar-text">
              <span v-if="remainingForFreeShipping > 0">
                {{ i18n.t('Add ', '再买 ') }}<strong>{{ money(remainingForFreeShipping) }}</strong>{{ i18n.t(' for Free Express Delivery', ' 即可享全球免运费直邮') }}
              </span>
              <span v-else class="shipping-unlocked">
                🎉 {{ i18n.t('You unlocked Free Worldwide Delivery!', '已达到包邮门槛，享免运费！') }}
              </span>
              <span class="shipping-pct">{{ Math.min(100, Math.round(shippingProgress)) }}%</span>
            </div>
            <div class="shipping-track">
              <div class="shipping-fill" :style="{ width: `${shippingProgress}%` }"></div>
            </div>
          </div>

          <!-- Content: Empty State or Items List -->
          <div class="drawer-body">
            <div v-if="!cart.entries.length" class="drawer-empty">
              <div class="empty-icon">✧</div>
              <h4>{{ i18n.t('Your bag is empty', '购物袋还是空的') }}</h4>
              <p>{{ i18n.t('Every thoughtful ritual begins with a single instrument.', '每一次身心仪式，都始于一件称手的器具。') }}</p>
              <router-link to="/shop" class="shop-button shop-button-dark" @click="ui.closeCart">
                {{ i18n.t('Explore Collection', '探索全线产品') }} →
              </router-link>
            </div>

            <div v-else class="drawer-items">
              <div
                v-for="e in cart.entries"
                :key="e.slug"
                class="drawer-item"
              >
                <img
                  :src="productBySlug(e.slug)?.image_url"
                  :alt="titleOf(productBySlug(e.slug))"
                  class="drawer-item-img"
                  width="72"
                  height="72"
                  loading="lazy"
                />
                <div class="drawer-item-details">
                  <div class="drawer-item-top">
                    <h4 class="drawer-item-title">{{ titleOf(productBySlug(e.slug)) }}</h4>
                    <span class="drawer-item-price">
                      {{ money((productBySlug(e.slug)?.price_cents || 0) * e.quantity) }}
                    </span>
                  </div>
                  <span class="drawer-item-unit">
                    {{ money(productBySlug(e.slug)?.price_cents || 0) }} / {{ i18n.t('each', '件') }}
                  </span>

                  <div class="drawer-item-bottom">
                    <div class="drawer-stepper">
                      <button
                        type="button"
                        aria-label="Decrease quantity"
                        @click="decreaseItem(e)"
                      >−</button>
                      <span>{{ e.quantity }}</span>
                      <button
                        type="button"
                        aria-label="Increase quantity"
                        @click="cart.setQuantity(e.slug, e.quantity + 1)"
                      >+</button>
                    </div>
                    <button
                      type="button"
                      class="drawer-item-remove"
                      @click="removeItem(e)"
                    >
                      {{ i18n.t('Remove', '移除') }}
                    </button>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- Footer -->
          <div v-if="cart.entries.length" class="drawer-footer">
            <div class="drawer-subtotal-row">
              <span>{{ i18n.t('Subtotal', '小计') }}</span>
              <strong>{{ money(subtotal) }}</strong>
            </div>
            <p v-if="requiresShipping" class="drawer-tax-note">
              {{ i18n.t('Taxes and express shipping calculated at checkout.', '税费与运费将在结算步骤最终确认。') }}
            </p>
            <p v-else class="drawer-tax-note">{{ i18n.t('No shipping required') }}</p>

            <button
              type="button"
              class="shop-button shop-button-gold drawer-checkout-btn"
              @click="goToCheckout"
            >
              {{ i18n.t('Proceed to Checkout', '去结算买单') }} • {{ money(subtotal) }} →
            </button>

            <div class="drawer-footer-links">
              <router-link to="/cart" class="drawer-view-cart" @click="ui.closeCart">
                {{ i18n.t('View full cart page', '查看完整购物袋页面') }}
              </router-link>
            </div>

            <div class="drawer-trust-badge">
              <span>🔒 {{ i18n.t('256-Bit SSL Encrypted', '256位 SSL 安全加密') }}</span>
              <span>·</span>
              <span>🛡️ {{ i18n.t('30-Day Guarantee', '30天无忧质保') }}</span>
            </div>
          </div>
        </div>
      </div>
    </transition>
  </teleport>
</template>

<script setup>
import { computed, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import { useCartStore } from '../../stores/cart';
import { useProductStore } from '../../stores/products';
import { useCurrencyStore } from '../../stores/currency';
import { useI18n } from '../../stores/i18n';
import { useUiStore } from '../../stores/ui';

const router = useRouter();
const cart = useCartStore();
const productStore = useProductStore();
const currencyStore = useCurrencyStore();
const i18n = useI18n();
const ui = useUiStore();

const FREE_SHIPPING_THRESHOLD_CENTS = 7500;

function productBySlug(slug) {
  return productStore.getProduct(slug);
}

const titleOf = (p) => (p ? i18n.t(p.title_en, p.title_cn) : '');
const money = (cents) => currencyStore.format(cents);

const requiresShipping = computed(() => cart.entries.some(e => productBySlug(e.slug)?.requires_shipping !== false));
const subtotal = computed(() =>
  cart.entries.reduce((sum, e) => sum + (productBySlug(e.slug)?.price_cents || 0) * e.quantity, 0)
);

const remainingForFreeShipping = computed(() =>
  Math.max(0, FREE_SHIPPING_THRESHOLD_CENTS - subtotal.value)
);

const shippingProgress = computed(() =>
  Math.min(100, (subtotal.value / FREE_SHIPPING_THRESHOLD_CENTS) * 100)
);

function removeItem(entry) {
  cart.setQuantity(entry.slug, 0);
  ui.showToast(i18n.t('Removed from bag', '已从购物袋移除'));
}

function decreaseItem(entry) {
  const next = entry.quantity - 1;
  cart.setQuantity(entry.slug, next);
  if (next <= 0) {
    ui.showToast(i18n.t('Removed from bag', '已从购物袋移除'));
  }
}

function goToCheckout() {
  ui.closeCart();
  router.push('/checkout');
}

function handleKeydown(e) {
  if (e.key === 'Escape' && ui.cartDrawerOpen) {
    ui.closeCart();
  }
}

onMounted(() => {
  window.addEventListener('keydown', handleKeydown);
  productStore.fetchProducts();
});

onUnmounted(() => {
  window.removeEventListener('keydown', handleKeydown);
});
</script>

<style scoped>
.cart-drawer-overlay {
  position: fixed;
  inset: 0;
  z-index: 10000;
  background: rgba(28, 26, 23, 0.45);
  backdrop-filter: blur(8px);
  display: flex;
  justify-content: flex-end;
}

.cart-drawer-panel {
  width: 100%;
  max-width: 440px;
  height: 100%;
  background: #FAF9F6;
  box-shadow: -8px 0 36px rgba(0, 0, 0, 0.16);
  display: flex;
  flex-direction: column;
  animation: drawerSlideIn 0.35s cubic-bezier(0.22, 1, 0.36, 1) forwards;
}

@keyframes drawerSlideIn {
  from {
    transform: translateX(100%);
  }
  to {
    transform: translateX(0);
  }
}

.drawer-fade-enter-active,
.drawer-fade-leave-active {
  transition: opacity 0.28s ease;
}

.drawer-fade-enter-from,
.drawer-fade-leave-to {
  opacity: 0;
}

/* Header */
.drawer-header {
  padding: 24px 28px 20px;
  border-bottom: 1px solid rgba(28, 26, 23, 0.08);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.drawer-eyebrow {
  font-family: var(--font-mono, monospace);
  font-size: 11px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: #B89C7E;
  display: block;
  margin-bottom: 4px;
}

.drawer-header h3 {
  font-family: var(--font-serif, serif);
  font-size: 24px;
  font-weight: 500;
  color: #1C1A17;
  margin: 0;
}

.drawer-close-btn {
  background: transparent;
  border: 1px solid rgba(28, 26, 23, 0.12);
  border-radius: 50%;
  width: 34px;
  height: 34px;
  display: grid;
  place-items: center;
  font-size: 14px;
  color: #1C1A17;
  cursor: pointer;
  transition: all 0.2s ease;
}

.drawer-close-btn:hover {
  background: #1C1A17;
  color: #FFF;
}

/* Free Shipping Bar */
.drawer-shipping-bar {
  padding: 14px 28px;
  background: #F3EFEA;
  border-bottom: 1px solid rgba(28, 26, 23, 0.06);
}

.shipping-bar-text {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #7A746B;
  margin-bottom: 8px;
}

.shipping-unlocked {
  color: #2F7D4F;
  font-weight: 600;
}

.shipping-pct {
  font-family: var(--font-mono, monospace);
  font-weight: 600;
}

.shipping-track {
  height: 4px;
  background: rgba(28, 26, 23, 0.1);
  border-radius: 2px;
  overflow: hidden;
}

.shipping-fill {
  height: 100%;
  background: #1F3A2B;
  transition: width 0.3s ease;
}

/* Body */
.drawer-body {
  flex: 1;
  overflow-y: auto;
  padding: 20px 28px;
}

.drawer-empty {
  text-align: center;
  padding: 60px 20px;
}

.empty-icon {
  font-size: 32px;
  color: #B89C7E;
  margin-bottom: 12px;
}

.drawer-empty h4 {
  font-family: var(--font-serif, serif);
  font-size: 26px;
  margin: 0 0 8px;
}

.drawer-empty p {
  font-size: 13.5px;
  color: #7A746B;
  margin-bottom: 24px;
  line-height: 1.6;
}

/* Item row */
.drawer-item {
  display: flex;
  gap: 16px;
  padding: 16px 0;
  border-bottom: 1px solid rgba(28, 26, 23, 0.08);
}

.drawer-item-img {
  width: 72px;
  height: 72px;
  border-radius: 6px;
  object-fit: cover;
  background: #EEE;
  border: 1px solid rgba(28, 26, 23, 0.06);
}

.drawer-item-details {
  flex: 1;
  min-width: 0;
}

.drawer-item-top {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  align-items: baseline;
}

.drawer-item-title {
  font-family: var(--font-serif, serif);
  font-size: 17px;
  font-weight: 500;
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.drawer-item-price {
  font-size: 14px;
  font-weight: 600;
  color: #1C1A17;
}

.drawer-item-unit {
  font-size: 11.5px;
  color: #7A746B;
  display: block;
  margin: 2px 0 10px;
}

.drawer-item-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.drawer-stepper {
  display: inline-flex;
  align-items: center;
  border: 1px solid rgba(28, 26, 23, 0.15);
  border-radius: 3px;
  background: #FFF;
}

.drawer-stepper button {
  width: 28px;
  height: 26px;
  background: transparent;
  border: 0;
  font-size: 13px;
  cursor: pointer;
  color: #1C1A17;
}

.drawer-stepper span {
  width: 24px;
  text-align: center;
  font-size: 12px;
  font-weight: 500;
}

.drawer-item-remove {
  background: transparent;
  border: 0;
  font-size: 11px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: #999;
  cursor: pointer;
  padding: 4px;
}

.drawer-item-remove:hover {
  color: #B91C1C;
}

/* Footer */
.drawer-footer {
  padding: 24px 28px 28px;
  border-top: 1px solid rgba(28, 26, 23, 0.08);
  background: #FAF9F6;
}

.drawer-subtotal-row {
  display: flex;
  justify-content: space-between;
  font-size: 15px;
  margin-bottom: 4px;
}

.drawer-subtotal-row strong {
  font-family: var(--font-serif, serif);
  font-size: 22px;
}

.drawer-tax-note {
  font-size: 11.5px;
  color: #7A746B;
  margin-bottom: 16px;
}

.drawer-checkout-btn {
  width: 100%;
  padding: 14px;
  font-size: 13.5px;
  letter-spacing: 0.04em;
  font-weight: 600;
  border-radius: 2px;
}

.drawer-footer-links {
  text-align: center;
  margin: 14px 0;
}

.drawer-view-cart {
  font-size: 12px;
  color: #7A746B;
  text-decoration: underline;
  text-underline-offset: 3px;
}

.drawer-trust-badge {
  display: flex;
  justify-content: center;
  gap: 8px;
  font-size: 11px;
  color: #7A746B;
  margin-top: 12px;
}
</style>
