<template>
  <div class="shop-page">
    <SiteHeader />
    <main class="checkout">
      <div v-if="pending" class="checkout-success status" aria-live="polite">
        <h1>{{ t('Confirming your payment') }}</h1>
        <p>{{ t('Order number') }} · {{ pending.order_no }}</p>
        <p>{{ t('Please do not pay again. We’ll email you when payment is confirmed.') }}</p>
        <button type="button" class="shop-button shop-button-dark shop-button-full" :disabled="checking" @click="check()">
          {{ checking ? t('Checking…') : t('Check payment status') }}
        </button>
        <RouterLink to="/account">{{ t('Look up your order') }}</RouterLink>
      </div>
      <div v-else-if="receipt" class="checkout-success status" aria-live="polite">
        <h1>{{ t('Thank you.') }}</h1>
        <p>{{ t('Order number') }} · {{ receipt.order_no }}</p>
        <p>{{ receiptMessage }}</p>
        <RouterLink to="/account">{{ t('Look up your order') }}</RouterLink>
      </div>
      <div v-else-if="!cart.entries.length" class="status">
        <h1>{{ t('Your bag is empty') }}</h1>
        <RouterLink to="/shop">{{ t('Explore products') }}</RouterLink>
      </div>
      <div v-else-if="loading || failed" class="status" role="status">
        <p>{{ loading ? t('Loading payment options…') : t('Could not load checkout.') }}</p>
        <button v-if="!loading" class="text-link" @click="load">{{ t('Try again') }}</button>
      </div>

      <template v-else>
        <header class="heading">
          <h1>{{ t('Review your order') }}</h1>
          <RouterLink v-if="canEdit" to="/cart">{{ t('Edit bag') }}</RouterLink>
        </header>
        <div class="layout">
          <aside class="summary">
            <div v-for="item in cart.entries" :key="item.slug" class="item">
              <img v-if="product(item.slug)?.image_url" :src="product(item.slug).image_url" alt="" width="54" height="54">
              <span>{{ titleOf(product(item.slug)) || item.slug }} <small>× {{ item.quantity }}</small></span>
              <strong>{{ usd(price(item)) }}</strong>
            </div>
            <details v-if="canEdit && !unavailable" class="promo">
              <summary>{{ t('Promo code') }}<span>{{ promo || '+' }}</span></summary>
              <form @submit.prevent="promo ? removePromo() : applyPromo()">
                <input v-model.trim="promoInput" :aria-label="t('Promo code')" maxlength="60" :disabled="!!promo" required>
                <button>{{ promo ? t('Remove') : t('Apply') }}</button>
              </form>
              <p v-if="promoInvalid" role="alert">{{ t('Invalid promo code') }}</p>
            </details>
            <template v-if="!unavailable">
              <div v-if="discount > 0 || shippingCents" class="amount">
                <span>{{ t('Subtotal') }}</span><span>{{ usd(subtotal) }}</span>
              </div>
              <div v-if="discount > 0" class="amount">
                <span>{{ t('Discount') }} · {{ promo }}</span><span>−{{ usd(discount) }}</span>
              </div>
              <div v-if="shippingCents" class="amount">
                <span>{{ t('Shipping') }}</span><span>{{ usd(shippingCents) }}</span>
              </div>
              <div class="amount total">
                <strong>{{ t('Total') }}</strong>
                <strong>{{ usd(total) }}</strong>
              </div>
              <p v-if="currency.current.code !== 'USD'" class="equivalent">≈ {{ currency.format(total) }}</p>
            </template>
          </aside>

          <section class="payment">
            <div v-if="unavailable" role="alert">
              <p class="checkout-error">{{ t('An item is unavailable. Please update your bag.') }}</p>
              <RouterLink to="/cart">{{ t('Edit bag') }}</RouterLink>
            </div>
            <template v-else>
              <div v-if="error" class="checkout-error" role="alert">{{ error }}</div>
              <div v-show="step === 'choose'">
                <h2 v-if="!manual && online">{{ t('Express checkout') }}</h2>
                <h2 v-else-if="requiresShipping">{{ t('Shipping address') }}</h2>
                <h2 v-else>{{ t('Order details') }}</h2>
                <p v-if="!online" class="hint">{{ t('Online payment is unavailable. We will confirm your order by email.') }}</p>
                <p v-if="!requiresShipping" class="hint">{{ t(online ? 'No shipping required. Confirm here after PayPal to complete payment.' : 'No shipping required') }}</p>
                <p v-else-if="online && !manual" class="hint">{{ t('Choose your shipping address in PayPal. Review it here before paying.') }}</p>
                <button v-if="online && manual" type="button" class="text-link" @click="useWallet" :disabled="starting">
                  {{ t('Use my PayPal address') }}
                </button>
                <form v-if="manual || !online" ref="manualForm" @submit.prevent="placeOffline">
                  <ShippingFields v-if="requiresShipping" v-model="address" :config="config" />
                  <template v-if="!online">
                    <label class="email">{{ t('Order notification email') }}
                      <input v-model.trim="email" type="email" maxlength="254" required autocomplete="email">
                    </label>
                    <button class="shop-button shop-button-dark shop-button-full" :disabled="placing">
                      {{ placing ? t('Placing order…') : t('Place order') }}
                    </button>
                  </template>
                </form>

                <template v-if="online">
                  <PaypalButtons :client-id="config.paypalClientId" :validate="canStart" :create-order="startCheckout"
                    :on-approve="approved" @cancel="cancelCheckout" @error="walletError" />
                  <template v-if="requiresShipping && !manual">
                    <div class="divider">{{ t('Or') }}</div>
                    <button class="manual-toggle" type="button" :disabled="starting" @click="showManual()">
                      {{ t('Enter shipping address manually') }}
                    </button>
                  </template>
                </template>
              </div>

              <div v-if="step === 'loading'" role="status">{{ t('Checking your order…') }}</div>
              <div v-else-if="step === 'retry'">
                <button class="shop-button shop-button-dark shop-button-full" @click="readApproval">{{ t('Try again') }}</button>
                <button class="text-link" @click="resetCheckout">{{ t('Back to payment options') }}</button>
              </div>
              <form v-else-if="step === 'review'" @submit.prevent="confirmOrder">
                <h2>{{ t('Confirm and pay') }}</h2>
                <div v-if="review.requires_shipping" class="recipient">
                  <div class="amount">
                    <strong>{{ t('Shipping address') }}</strong>
                    <button type="button" class="text-link" :disabled="placing" @click="showManual(review.shipping)">
                      {{ t('Edit') }}
                    </button>
                  </div>
                  <p>{{ review.shipping.name }}</p>
                  <p>{{ formattedAddress(review.shipping) }}</p>
                </div>
                <p v-else class="hint">{{ t('No shipping required') }}</p>
                <label class="email">{{ t('Order notification email') }}
                  <input v-model.trim="email" type="email" required maxlength="254" autocomplete="email" :disabled="placing">
                </label>
                <button type="submit" class="shop-button shop-button-dark shop-button-full" :disabled="placing">
                  {{ placing ? t('Placing order…') : t('Pay now') + ' · ' + usd(review.total_cents) }}
                </button>
                <button type="button" class="text-link" :disabled="placing" @click="resetCheckout">
                  {{ t('Back to payment options') }}
                </button>
              </form>
            </template>
          </section>
        </div>
      </template>
    </main>
    <SiteFooter />
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, onUnmounted, ref, watch } from 'vue';
import SiteHeader from '../components/site/SiteHeader.vue';
import SiteFooter from '../components/site/SiteFooter.vue';
import ShippingFields from '../components/checkout/ShippingFields.vue';
import PaypalButtons from '../components/checkout/PaypalButtons.vue';
import { usePaypalConfirmation } from '../composables/usePaypalConfirmation';
import { useCartStore } from '../stores/cart';
import { useProductStore } from '../stores/products';
import { useAuthStore } from '../stores/auth';
import { useCurrencyStore } from '../stores/currency';
import { useI18n } from '../stores/i18n';
import api from '../api/client';

const i18n = useI18n();
const t = key => i18n.t(key);
const cart = useCartStore();
const products = useProductStore();
const auth = useAuthStore();
const currency = useCurrencyStore();
const product = slug => products.getProduct(slug);
const titleOf = p => p && i18n.t(p.title_en, p.title_cn);
const price = item => (product(item.slug)?.price_cents || 0) * item.quantity;
const usd = cents => '$' + (cents / 100).toFixed(2) + ' USD';

const loading = ref(true);
const failed = ref(false);
const config = ref({});
const online = computed(() => !!config.value.paypalClientId);
const unavailable = computed(() => cart.entries.some(item => {
  const p = product(item.slug);
  return !p || p.stock < item.quantity || !Number.isInteger(item.quantity) || item.quantity > 99;
}));
const requiresShipping = computed(() => cart.entries.some(item => product(item.slug)?.requires_shipping !== false));
const subtotal = computed(() => cart.entries.reduce((sum, item) => sum + price(item), 0));
const promoInput = ref('');
const promo = ref('');
const promoInvalid = ref(false);
const rates = { WELCOME10: 0.1, PEAFFEE20: 0.2 };
const discount = computed(() => Math.round(subtotal.value * (rates[promo.value] || 0)));
const shippingCents = computed(() => {
  const { flat_cents = 0, free_threshold_cents = 0 } = config.value.shipping || {};
  if (!requiresShipping.value || (free_threshold_cents > 0 && subtotal.value - discount.value >= free_threshold_cents)) return 0;
  return Math.max(0, flat_cents);
});
const total = computed(() => subtotal.value - discount.value + shippingCents.value);

function applyPromo() {
  const code = promoInput.value.toUpperCase();
  promoInvalid.value = !rates[code];
  if (!promoInvalid.value) promo.value = code;
}

function removePromo() {
  promo.value = promoInput.value = '';
  promoInvalid.value = false;
}

const step = ref('choose');
const manual = ref(false);
const manualForm = ref(null);
const email = ref('');
const blankAddress = () => ({ name: '', line1: '', line2: '', city: '', region: '', postal_code: '', country_code: '' });
const address = ref(blankAddress());
const starting = ref(false);
const placing = ref(false);
const canEdit = computed(() => step.value === 'choose' && !starting.value && !placing.value);
const error = ref('');
const review = ref(null);
const receipt = ref(null);
const receiptMessage = ref('');
let approval;
let snapshot;
let disposed = false;

const { pending, checking, restore, capture, check } = usePaypalConfirmation({
  onPaid(result, items) {
    finish(result, items, t(result.requires_shipping === false
      ? 'Payment successful. No shipping required.'
      : 'Payment successful. We are preparing your order.'));
  },
  onRetry(closed) {
    resetCheckout();
    error.value = t(closed ? 'This order is closed.' : 'Payment was not completed. Please try again.');
  },
});

function finish(result, items, message) {
  if (JSON.stringify(cart.entries) === JSON.stringify(items)) cart.clear();
  receipt.value = result;
  receiptMessage.value = message;
}

function formattedAddress(a, includeCountry = true) {
  return [a.line1, a.line2, a.city, a.region, a.postal_code, includeCountry && a.country_code].filter(Boolean).join(', ');
}

function resetCheckout() {
  approval = snapshot = undefined;
  starting.value = false;
  error.value = '';
  review.value = null;
  step.value = 'choose';
}

function useWallet() {
  resetCheckout();
  manual.value = false;
}

async function showManual(prefill) {
  resetCheckout();
  manual.value = true;
  if (prefill) address.value = { ...blankAddress(), ...prefill };
  if (!prefill && !address.value.name) address.value.name = auth.user?.full_name || auth.user?.name || '';
  await nextTick();
  const form = manualForm.value;
  (form?.querySelector(':invalid') || form?.querySelector('input'))?.focus();
}

function canStart() {
  if (!canEdit.value || unavailable.value || !cart.entries.length || receipt.value || pending.value) return false;
  return !manual.value || manualForm.value?.reportValidity();
}

function cancelCheckout() {
  if (step.value === 'choose' && !pending.value) resetCheckout();
}

function walletError() {
  if (step.value !== 'choose' || pending.value || receipt.value) return;
  starting.value = false;
  if (!error.value) error.value = t('Could not start PayPal checkout. Please try again.');
}

function cartUnchanged() {
  return snapshot && snapshot.total === total.value && snapshot.promo === promo.value
    && JSON.stringify(snapshot.items) === JSON.stringify(cart.entries);
}

async function startCheckout() {
  if (!canStart()) throw new Error('Checkout unavailable');
  starting.value = true;
  error.value = '';
  approval = null;
  const current = { items: cart.entries, total: total.value, promo: promo.value };
  snapshot = current;
  try {
    const result = await api.post('/payments/paypal/checkout', {
      items: current.items, promo_code: current.promo || undefined, expected_total_cents: current.total,
      shipping: manual.value && requiresShipping.value ? { ...address.value } : undefined,
    }, { timeout: 30000 });
    if (disposed || current !== snapshot || !cartUnchanged() || !result.checkout_key || !result.paypal_order_id) {
      throw new Error('Checkout changed');
    }
    approval = result;
    return result.paypal_order_id;
  } catch (e) {
    if (current === snapshot) {
      starting.value = false;
      error.value = t('Could not start PayPal checkout. Please try again.');
      products.fetchProducts(true);
    }
    throw e;
  }
}

async function approved(paypalId) {
  if (disposed || step.value !== 'choose' || pending.value || receipt.value) return;
  if (!approval || approval.paypal_order_id !== paypalId) {
    walletError();
    return;
  }
  starting.value = false;
  await readApproval();
}

async function readApproval() {
  if (!approval || disposed || step.value === 'loading') return;
  step.value = 'loading';
  error.value = '';
  try {
    const info = await api.post('/payments/paypal/review', approval, { timeout: 30000 });
    if (disposed) return;
    if (!cartUnchanged() || info.total_cents !== total.value || info.requires_shipping !== requiresShipping.value) {
      resetCheckout();
      error.value = t('Your bag changed. Please review it again.');
      return;
    }
    email.value = email.value || auth.user?.email || info.email || '';
    if (info.requires_shipping && !info.shipping_complete) {
      // Keep the fields PayPal returned. A corrected address must also be confirmed in PayPal.
      const prefill = { ...(manual.value ? address.value : {}) };
      for (const [key, value] of Object.entries(info.shipping || {})) {
        if (value) prefill[key] = value;
      }
      await showManual(prefill);
      error.value = t('Complete the missing address details and confirm them in PayPal. You have not been charged.');
      return;
    }
    review.value = info;
    step.value = 'review';
  } catch {
    step.value = 'retry';
    error.value = t('Could not verify your PayPal details. You have not been charged.');
  }
}

// PayPal uses CONTINUE / commit=false. A single explicit click here authorizes the site's capture.
async function confirmOrder() {
  if (placing.value || step.value !== 'review' || pending.value || receipt.value || !approval) return;
  if (!cartUnchanged()) {
    resetCheckout();
    error.value = t('Your bag changed. Please review it again.');
    return;
  }
  placing.value = true;
  error.value = '';
  try {
    const prepared = await api.post('/payments/paypal/prepare', {
      approval, email: email.value, shipping: review.value.shipping,
    }, { timeout: 30000 });
    if (disposed) return;
    if (!prepared.order_no || prepared.paypal_order_id !== approval.paypal_order_id) throw new Error('Invalid order');
    await capture(prepared, snapshot.items);
  } catch {
    // Preparation never submits a capture. Once capture starts the status composable owns the outcome.
    if (!pending.value) {
      step.value = 'retry';
      error.value = t('Could not verify your PayPal details. You have not been charged.');
      products.fetchProducts(true);
    }
  } finally {
    placing.value = false;
  }
}

async function placeOffline() {
  if (online.value || placing.value) return;
  placing.value = true;
  error.value = '';
  const items = cart.entries;
  const a = address.value;
  try {
    const customer = { email: email.value };
    if (requiresShipping.value) {
      Object.assign(customer, { name: a.name, country: a.country_code, address: formattedAddress(a, false) });
    }
    const result = await api.post('/orders', { payment_method: 'paypal', customer, items, promo_code: promo.value || undefined });
    finish(result, items, t('Your order has been placed. We will email you to confirm.'));
  } catch (e) {
    error.value = e.message;
  } finally {
    placing.value = false;
  }
}

async function load() {
  loading.value = true;
  failed.value = false;
  try {
    const [settings] = await Promise.all([
      api.get('/config', { timeout: 15000 }),
      products.fetchProducts(true),
    ]);
    if (!products.loaded || !settings || !Object.hasOwn(settings, 'paypalClientId')) throw new Error('Unavailable');
    config.value = settings;
    if (!online.value) email.value = auth.user?.email || '';
  } catch {
    failed.value = true;
  } finally {
    loading.value = false;
  }
}

watch([step, pending, receipt], () => window.scrollTo({ top: 0, behavior: 'instant' }), { flush: 'post' });
watch(() => auth.user?.email, value => {
  if (value && !email.value) email.value = value;
});
watch(requiresShipping, required => {
  if (!required) manual.value = false;
});
onMounted(() => {
  restore();
  load();
});
onUnmounted(() => { disposed = true; });
</script>

<style scoped>
.checkout {
  width: min(990px, calc(100% - 48px));
  margin: clamp(30px, 5vw, 68px) auto 90px;
  min-height: 54vh;
  color: var(--shop-ink);
  font-size: 15px;
  line-height: 1.55;
}
.heading, .amount, .promo summary, .item { display: flex; align-items: center; justify-content: space-between; gap: 16px; }
.heading { margin-bottom: 30px; }
h1 { font: 400 clamp(33px, 4vw, 47px)/1.14 var(--font-serif); letter-spacing: -.02em; }
h2 { font-size: 21px; font-weight: 550; line-height: 1.35; margin: 0 0 10px; }
.checkout .text-link, .checkout a {
  display: inline-block; color: var(--shop-green); font-size: 14px; text-decoration: underline;
  text-underline-offset: 4px; background: none; border: none; padding: 0; line-height: 1.6;
}
.heading a { flex-shrink: 0; }
.layout { display: grid; grid-template-columns: 1fr minmax(0, .96fr); grid-template-areas: "pay bag"; gap: clamp(34px, 6vw, 78px); align-items: start; }
.summary { grid-area: bag; background: var(--shop-sand); padding: 22px 24px; border-radius: 12px; }
.item { margin-bottom: 14px; font-size: 14px; gap: 12px; }
.item img { border-radius: 6px; background: #fff; object-fit: cover; }
.item span { flex: 1; overflow-wrap: anywhere; }
.item small { font-size: 13px; color: var(--shop-muted); white-space: nowrap; }
.item strong { font-size: 13px; white-space: nowrap; font-weight: 500; }
.promo { border-top: 1px solid var(--shop-line); padding: 12px 0; font-size: 14px; }
.promo summary { list-style: none; color: var(--shop-green); font-weight: 500; cursor: pointer; }
.promo summary::-webkit-details-marker { display: none; }
.promo summary span { font-size: 16px; }
.promo form { display: flex; gap: 8px; margin: 12px 0 4px; }
.promo button { flex-shrink: 0; padding: 8px 16px; font-size: 14px; background: var(--shop-green); color: white; border: none; border-radius: 6px; }
.promo p { color: #912d21; margin-top: 8px; }
.amount { padding: 5px 0; font-size: 14px; }
.total { font-size: 18px; border-top: 1px solid var(--shop-line); padding: 14px 0 0; }
.equivalent { text-align: right; font-size: 13px; color: var(--shop-muted); }
.payment { grid-area: pay; min-width: 0; padding-top: 6px; }
.hint { color: #635f57; font-size: 14px; margin: 6px 0 20px; }
.checkout-error { font-size: 14px; }
.divider { display: flex; align-items: center; gap: 16px; color: var(--shop-muted); font-size: 13px; margin: 16px 0; }
.divider::before, .divider::after { content: ''; flex: 1; height: 1px; background: var(--shop-line); }
.manual-toggle {
  display: block; width: 100%; min-height: 46px; color: var(--shop-green); border: 1px solid #b2bbb2;
  font-size: 15px; border-radius: 6px; background: transparent; padding: 10px 12px;
}
.manual-toggle:hover { background: #efefe8; }
.recipient { padding: 14px 0; border-bottom: 1px solid var(--shop-line); overflow-wrap: anywhere; }
.recipient p { margin: 4px 0; font-size: 15px; color: #514d46; }
.email { display: grid; gap: 7px; font-size: 14px; margin: 18px 0 22px; }
.checkout input {
  width: 100%; min-width: 0; height: 46px; padding: 10px 12px; border: 1px solid #cbc7bf;
  color: var(--shop-ink); background: white; border-radius: 6px; font-size: 16px;
}
.checkout :is(input,button,summary,a):focus-visible { outline: 2px solid var(--shop-green); outline-offset: 3px; }
.checkout .shop-button { margin: 4px 0 14px; border-radius: 6px; min-height: 48px; text-transform: none; font-size: 15px; letter-spacing: .015em; }
.checkout :disabled { opacity: .65; cursor: wait; }
.status { max-width: 520px; margin: 60px auto; text-align: center; }
.status p { margin: 14px 0 18px; font-size: 15px; }
@media (max-width: 780px) {
  .checkout { width: min(510px, calc(100% - 36px)); margin-top: 25px; }
  .heading { margin-bottom: 20px; }
  .layout { grid-template-columns: minmax(0, 1fr); grid-template-areas: "bag" "pay"; gap: 22px; }
  .summary { padding: 16px; }
  .payment { padding: 0; }
  .item img { width: 44px; height: 44px; }
  .item { font-size: 13px; gap: 10px; }
  .promo { padding: 10px 0; }
  .total { padding-top: 10px; font-size: 16px; }
  h2 { font-size: 19px; }
  .hint { margin-bottom: 15px; }
}
</style>
