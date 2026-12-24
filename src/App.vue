<template>
  <router-view />
  <Toast />
  <CartDrawer />
  <WhatsAppHelp />
</template>

<script setup>
import { onMounted } from 'vue';
import Toast from './components/site/Toast.vue';
import CartDrawer from './components/site/CartDrawer.vue';
import WhatsAppHelp from './components/site/WhatsAppHelp.vue';
import { useAuthStore } from './stores/auth';
import { useCurrencyStore } from './stores/currency';

const auth = useAuthStore();
const currencyStore = useCurrencyStore();

onMounted(() => {
  auth.refresh();
  currencyStore.fetchLiveRates();
});
</script>
