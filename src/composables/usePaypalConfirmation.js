import { onUnmounted, ref } from 'vue';
import api from '../api/client';

export function usePaypalConfirmation({ onPaid, onRetry }) {
  const pendingPayment = ref(null);
  const checking = ref(false);
  const pendingKey = 'peaffee-paypal-pending';
  const checkDelays = [2000, 4000, 8000];
  let checkoutItems;
  let checkTimer;
  let disposed = false;

  onUnmounted(() => {
    disposed = true;
    clearTimeout(checkTimer);
  });

  // Only a confirmed order can enter capture. Refreshes and retries only check the original transaction.
  async function capture({ order_no: orderNo, paypal_order_id: paypalOrderId }, items) {
    if (pendingPayment.value || disposed || !orderNo || !paypalOrderId) return;
    checkoutItems = items;
    const request = { order_no: orderNo, paypal_order_id: paypalOrderId };
    pendingPayment.value = request;
    try {
      sessionStorage.setItem(pendingKey, JSON.stringify({ request, items: checkoutItems }));
    } catch { /* Storage may be disabled. Keep checking in this tab. */ }
    checking.value = true;
    try {
      const result = await api.post('/payments/paypal/capture', request, { timeout: 45000 });
      if (applyConfirmation(result)) return;
    } catch {
      // A lost response is not proof of a failed charge. Check our server before showing a retry.
    }
    scheduleCheck(0);
  }

  function scheduleCheck(attempt) {
    if (disposed) return;
    if (attempt >= checkDelays.length) {
      checking.value = false;
      return;
    }
    checkTimer = setTimeout(() => checkPayment(attempt + 1), checkDelays[attempt]);
  }

  async function checkPayment(attempt = checkDelays.length) {
    if (!pendingPayment.value || disposed) return;
    checking.value = true;
    try {
      const result = await api.post('/payments/paypal/status', pendingPayment.value, { timeout: 20000 });
      if (applyConfirmation(result)) return;
    } catch { /* Keep the payment pending until the server confirms the outcome. */ }
    scheduleCheck(attempt);
  }

  function applyConfirmation(result) {
    if (disposed || result?.order_no !== pendingPayment.value?.order_no) return false;
    const paid = result.payment_status === 'paid' && result.ok === true;
    const closed = ['refunded', 'cancelled'].includes(result.payment_status);
    if (!paid && !closed && !(result.payment_status === 'pending' && result.can_retry === true)) return false;

    pendingPayment.value = null;
    checking.value = false;
    try { sessionStorage.removeItem(pendingKey); } catch { /* No session storage. */ }
    if (paid) onPaid(result, checkoutItems);
    else onRetry(closed);
    return true;
  }

  function restore() {
    try {
      const saved = JSON.parse(sessionStorage.getItem(pendingKey));
      if (saved?.request?.order_no && saved.request.paypal_order_id) {
        pendingPayment.value = saved.request;
        checkoutItems = saved.items;
        checkPayment(0);
      }
    } catch { /* No saved payment. */ }
  }

  return { pending: pendingPayment, checking, capture, check: checkPayment, restore };
}
