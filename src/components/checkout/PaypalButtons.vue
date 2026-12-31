<template>
  <div class="wallet" :aria-busy="loading">
    <div ref="container" id="paypal-button-container"></div>
    <p v-if="loading" role="status">{{ i18n.t('Loading payment options…') }}</p>
    <div v-if="failed" class="checkout-error" role="alert">
      {{ i18n.t('Could not load PayPal.') }}
      <button type="button" @click="render">{{ i18n.t('Try again') }}</button>
    </div>
  </div>
</template>

<script>
let sdkPromise;
function loadSdk(clientId) {
  if (window.paypal?.Buttons) return Promise.resolve(window.paypal);
  if (!sdkPromise) {
    sdkPromise = new Promise((resolve, reject) => {
      const script = document.createElement('script');
      const query = new URLSearchParams({ 'client-id': clientId, currency: 'USD', intent: 'capture', commit: 'false' });
      script.src = 'https://www.paypal.com/sdk/js?' + query;
      const timer = setTimeout(fail, 20000);
      function fail() {
        clearTimeout(timer);
        script.remove();
        sdkPromise = null;
        reject(new Error('PayPal unavailable'));
      }
      script.onload = () => {
        clearTimeout(timer);
        if (window.paypal?.Buttons) resolve(window.paypal);
        else fail();
      };
      script.onerror = fail;
      document.head.appendChild(script);
    });
  }
  return sdkPromise;
}
</script>

<script setup>
import { onMounted, onBeforeUnmount, ref } from 'vue';
import { useI18n } from '../../stores/i18n';

const props = defineProps({
  clientId: { type: String, required: true },
  validate: { type: Function, required: true },
  createOrder: { type: Function, required: true },
  onApprove: { type: Function, required: true },
});
const emit = defineEmits(['cancel', 'error']);
const i18n = useI18n();
const container = ref(null);
const loading = ref(true);
const failed = ref(false);
let buttons;
let disposed = false;

async function render() {
  loading.value = true;
  failed.value = false;
  try {
    const paypal = await loadSdk(props.clientId);
    if (disposed) return;
    buttons = paypal.Buttons({
      style: { layout: 'vertical', shape: 'rect', height: 46, label: 'paypal' },
      onClick: (_, actions) => props.validate() ? actions.resolve() : actions.reject(),
      createOrder: () => props.createOrder(),
      onApprove: data => props.onApprove(data.orderID),
      onCancel: () => emit('cancel'),
      onError: () => emit('error'),
    });
    await buttons.render(container.value);
  } catch {
    if (!disposed) failed.value = true;
  } finally {
    loading.value = false;
  }
}

onMounted(render);
onBeforeUnmount(() => {
  disposed = true;
  buttons?.close?.();
});
</script>

<style scoped>
.wallet { position: relative; z-index: 0; min-height: 46px; }
.wallet p { padding: 14px; background: var(--shop-sand); font-size: 14px; text-align: center; }
.wallet button { background: none; text-decoration: underline; color: inherit; border: 0; }
</style>
