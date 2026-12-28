<template>
  <div class="shop-page">
    <SiteHeader />

    <main>
      <div class="shop-container" style="max-width:620px;margin:40px auto;padding:0 20px">
        <!-- Unconfigured-payment notice -->
        <div v-if="!paypalConfigured && !order" class="checkout-error" style="margin-bottom:16px">
          {{ i18n.t('Online payment is being set up. You can still place an order and we will confirm it by email.',
                    '在线支付正在配置中。你仍可下单，我们会通过邮件与你确认。') }}
        </div>

        <!-- Order form -->
        <div v-if="!order && !success">
          <span class="shop-eyebrow">{{ i18n.t('Order details', '订单信息') }}</span>
          <h1 style="font-family:var(--font-serif);font-size:40px;font-weight:400;margin:8px 0 20px">
            {{ i18n.t('Complete your ritual.', '完成你的护理仪式。') }}
          </h1>

          <!-- Summary with Promo Discount -->
          <div class="checkout-summary" id="checkout-summary">
            <div v-for="e in cart.entries" :key="e.slug" class="checkout-summary-row">
              <span>{{ titleOf(productBySlug(e.slug)) }} × {{ e.quantity }}</span>
              <strong>{{ money((productBySlug(e.slug)?.price_cents || 0) * e.quantity) }}</strong>
            </div>

            <div class="checkout-summary-row" style="border-top: 1px dashed var(--shop-line); padding-top: 12px; margin-top: 8px;">
              <span>{{ i18n.t('Subtotal', '小计') }}</span>
              <span>{{ money(subtotal) }}</span>
            </div>

            <div v-if="discountCents > 0" class="checkout-summary-row" style="color: #2f7d4f;">
              <span>{{ i18n.t('Discount', '优惠抵扣') }} ({{ appliedPromo }})</span>
              <strong>−{{ money(discountCents) }}</strong>
            </div>

            <div class="checkout-summary-total">
              <span>{{ i18n.t('Total', '合计') }}</span>
              <strong>{{ money(finalTotal) }}</strong>
            </div>
          </div>

          <!-- Promo Code Section -->
          <div class="promo-code-wrap" style="margin: 16px 0 24px;">
            <div class="promo-input-row">
              <input
                v-model="promoInput"
                type="text"
                :placeholder="i18n.t('Promo code', '优惠折扣码')"
                class="promo-input"
                :disabled="appliedPromo"
              >
              <button
                v-if="!appliedPromo"
                type="button"
                class="promo-btn"
                @click="applyPromo"
              >{{ i18n.t('Apply', '使用') }}</button>
              <button
                v-else
                type="button"
                class="promo-btn promo-btn-remove"
                @click="removePromo"
              >×</button>
            </div>
            <p v-if="promoMessage" :class="['promo-msg', { error: promoIsError }]">{{ promoMessage }}</p>
          </div>

          <form id="checkout-form" @submit.prevent="placeOrder">
            <div class="checkout-form-grid">
              <label><span>{{ i18n.t('Full name', '姓名') }}</span><input v-model="form.name" type="text" required></label>
              <label><span>{{ i18n.t('Email address', '电子邮箱') }}</span><input v-model="form.email" type="email" required></label>
            </div>
            <label><span>{{ i18n.t('Country or region', '国家或地区') }}</span><input v-model="form.country" type="text" required></label>
            <label><span>{{ i18n.t('Shipping address', '收货地址') }}</span><textarea v-model="form.address" rows="3" required></textarea></label>

            <div class="payment-method" style="margin-bottom:16px">
              <span class="payment-method-body">
                <strong>{{ i18n.t('PayPal / Credit card', 'PayPal / 信用卡') }}</strong>
                <small>{{ i18n.t('Pay securely by card — no PayPal account needed.', '安全在线支付，直接用银行卡，无需 PayPal 账户。') }}</small>
              </span>
            </div>

            <div v-if="error" class="checkout-error">{{ error }}</div>
            <button class="shop-button shop-button-dark shop-button-full" type="submit" :disabled="placing">
              {{ placing ? i18n.t('Placing order…', '正在提交订单…') : i18n.t('Place order', '提交订单') }}
            </button>

            <!-- Trust Badges directly on checkout -->
            <div class="checkout-trust-badges">
              <span>🔒 {{ i18n.t('SSL Secure Checkout', '256位 SSL 安全加密') }}</span>
              <span>🛡️ {{ i18n.t('30-Day Guarantee', '30天无忧退换保障') }}</span>
            </div>
          </form>
        </div>

        <!-- Payment step -->
        <div v-else-if="order && !success">
          <span class="shop-eyebrow">{{ i18n.t('Payment', '支付') }}</span>
          <h1 style="font-family:var(--font-serif);font-size:34px;font-weight:400;margin:8px 0 16px">
            {{ i18n.t('Complete your payment.', '完成付款。') }}
          </h1>
          <p class="checkout-note">{{ i18n.t('Order number', '订单号') }}: <strong>{{ order.order_no }}</strong></p>
          <div class="checkout-summary">
            <div class="checkout-summary-row"><span>{{ i18n.t('Subtotal', '小计') }}</span><strong>{{ money(order.items_subtotal_cents) }}</strong></div>
            <div class="checkout-summary-row"><span>{{ i18n.t('Shipping', '运费') }}</span><strong>{{ money(order.shipping_cents) }}</strong></div>
            <div class="checkout-summary-total"><span>{{ i18n.t('Total', '合计') }}</span><strong>{{ money(order.total_cents) }}</strong></div>
          </div>

          <p v-if="paypalError" class="checkout-error">{{ paypalError }}</p>
          <div v-if="order.paypal_client_id" id="paypal-button-container"></div>
          <div v-else class="checkout-success" style="padding:0">
            <p>{{ i18n.t('Online payment is being set up. We will email you at ', '在线支付正在配置中，我们会通过邮件 ' ) }}{{ form.email || order.customer_email }}{{ i18n.t(' to confirm your order.', ' 与你确认订单。') }}</p>
            <p class="spam-note">{{ i18n.t('Didn\'t see the email? Check your spam or junk folder.', '没收到邮件？请检查垃圾邮件或广告邮件文件夹。') }}</p>
            <button class="shop-button shop-button-dark shop-button-full" @click="finishSuccess(order, i18n.t('Your order has been placed. We will email you to confirm.', '订单已提交，我们会邮件与你确认。'))">
              {{ i18n.t('I understand', '我知道了') }}
            </button>
          </div>
        </div>

        <!-- Success -->
        <div v-else class="checkout-success">
          <h3>{{ i18n.t('Thank you.', '谢谢你。') }}</h3>
          <p class="success-order-no">{{ i18n.t('Order number', '订单号') }}: {{ order?.order_no }}</p>
          <p>{{ successMessage }}</p>
          <p class="spam-note">{{ i18n.t('Didn\'t see the email? Check your spam or junk folder.', '没收到邮件？请检查垃圾邮件或广告邮件文件夹。') }}</p>
        </div>
      </div>
    </main>

    <SiteFooter />
  </div>
</template>

<script setup>
import { computed, onMounted, ref, nextTick, watch } from 'vue';
import SiteHeader from '../components/site/SiteHeader.vue';
import SiteFooter from '../components/site/SiteFooter.vue';
import { useCartStore } from '../stores/cart';
import { useProductStore } from '../stores/products';
import { useAuthStore } from '../stores/auth';
import { useCurrencyStore } from '../stores/currency';
import { useI18n } from '../stores/i18n';
import api from '../api/client';

const i18n = useI18n();
const cart = useCartStore();
const productStore = useProductStore();
const auth = useAuthStore();
const currencyStore = useCurrencyStore();

function productBySlug(slug) { return productStore.getProduct(slug); }
const titleOf = (p) => (p ? i18n.t(p.title_en, p.title_cn) : '');
const money = (cents) => currencyStore.format(cents);

const subtotal = computed(() =>
  cart.entries.reduce((sum, e) => sum + (productBySlug(e.slug)?.price_cents || 0) * e.quantity, 0)
);

// Promo Code Logic
const promoInput = ref('');
const appliedPromo = ref('');
const promoMessage = ref('');
const promoIsError = ref(false);

const discountCents = computed(() => {
  if (!appliedPromo.value) return 0;
  if (appliedPromo.value === 'WELCOME10') {
    return Math.round(subtotal.value * 0.10);
  }
  if (appliedPromo.value === 'PEAFFEE20') {
    return Math.round(subtotal.value * 0.20);
  }
  return 0;
});

const finalTotal = computed(() => Math.max(0, subtotal.value - discountCents.value));

function applyPromo() {
  const code = promoInput.value.trim().toUpperCase();
  if (code === 'WELCOME10' || code === 'PEAFFEE20') {
    appliedPromo.value = code;
    promoIsError.value = false;
    promoMessage.value = i18n.t('Promo applied', '优惠码已成功应用！');
  } else {
    promoIsError.value = true;
    promoMessage.value = i18n.t('Invalid promo code', '优惠码无效或已过期');
  }
}

function removePromo() {
  appliedPromo.value = '';
  promoInput.value = '';
  promoMessage.value = '';
}

const form = ref({
  name: auth.user?.name || '',
  email: auth.user?.email || '',
  country: '',
  address: '',
});
const order = ref(null);
const success = ref(false);
const successMessage = ref('');
const error = ref('');
const placing = ref(false);
const paypalError = ref('');
const paypalConfigured = ref(true);

// Each step replaces the previous one in place, so bring its heading back into view.
watch([order, success], () => window.scrollTo({ top: 0, behavior: 'instant' }), { flush: 'post' });

async function placeOrder() {
  error.value = '';
  placing.value = true;
  try {
    const data = await api.post('/orders', {
      payment_method: 'paypal',
      customer: { ...form.value },
      items: cart.entries,
      promo_code: appliedPromo.value || undefined,
    });
    order.value = data;
    if (data.paypal_client_id) {
      await nextTick(); // the button container must be in the DOM first
      mountPayPal(data);
    }
  } catch (e) {
    error.value = e.message;
  } finally {
    placing.value = false;
  }
}

function mountPayPal(orderData) {
  paypalError.value = '';
  if (window.paypal) {
    renderButtons(orderData);
    return;
  }
  const s = document.createElement('script');
  s.src = `https://www.paypal.com/sdk/js?client-id=${encodeURIComponent(orderData.paypal_client_id)}&currency=USD&intent=capture`;
  s.onload = () => renderButtons(orderData);
  s.onerror = () => { paypalError.value = 'Failed to load PayPal SDK'; };
  document.head.appendChild(s);
}

function renderButtons(orderData) {
  try {
    window.paypal.Buttons({
      createOrder: async () => {
        const res = await api.post('/payments/paypal/create-order', { order_id: orderData.id });
        return res.paypal_order_id;
      },
      onApprove: async (data) => {
        await api.post('/payments/paypal/capture', { order_no: orderData.order_no, paypal_order_id: data.orderID });
        finishSuccess(orderData, i18n.t('Payment successful. We are preparing your order.', '支付成功，我们正在为你准备包裹。'));
      },
      onError: (err) => {
        paypalError.value = err?.message || 'PayPal payment failed';
      },
    }).render('#paypal-button-container');
  } catch (e) {
    paypalError.value = e.message;
  }
}

function finishSuccess(orderData, message) {
  cart.clear();
  success.value = true;
  successMessage.value = message;
}

onMounted(async () => {
  productStore.fetchProducts();
  try {
    const config = await api.get('/config');
    paypalConfigured.value = !!config.paypalClientId;
  } catch {
    paypalConfigured.value = true;
  }
});
</script>

<style scoped>
/* PayPal gives its iframes a high z-index; contain it so they scroll under the sticky header. */
#paypal-button-container {
  position: relative;
  z-index: 0;
}
.promo-input-row {
  display: flex;
  gap: 8px;
}
.promo-input {
  flex: 1;
  padding: 10px 14px;
  border: 1px solid var(--shop-line);
  background: #fff;
  border-radius: 4px;
  font-size: 13px;
  text-transform: uppercase;
  letter-spacing: .05em;
  color: var(--shop-ink);
  outline: none;
}
.promo-input:focus {
  border-color: var(--shop-green);
}
.promo-btn {
  padding: 10px 16px;
  border: 1px solid var(--shop-ink);
  background: var(--shop-ink);
  color: #fff;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 600;
  letter-spacing: .08em;
  text-transform: uppercase;
  cursor: pointer;
}
.promo-btn-remove {
  background: transparent;
  color: var(--shop-muted);
  border-color: var(--shop-line);
  font-size: 16px;
  padding: 0 14px;
}
.promo-msg {
  font-size: 12px;
  margin-top: 6px;
  color: #2f7d4f;
}
.promo-msg.error {
  color: #a33;
}
.checkout-trust-badges {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 16px;
  font-size: 11px;
  color: var(--shop-muted);
  letter-spacing: .04em;
}
</style>
