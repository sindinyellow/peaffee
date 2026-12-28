<template>
  <router-view />
  <Toast />
  <CartDrawer />
  <ContactHelp />
</template>

<script setup>
import { onMounted } from 'vue';
import Toast from './components/site/Toast.vue';
import CartDrawer from './components/site/CartDrawer.vue';
import ContactHelp from './components/site/ContactHelp.vue';
import { useAuthStore } from './stores/auth';
import { useCurrencyStore } from './stores/currency';

const auth = useAuthStore();
const currencyStore = useCurrencyStore();

onMounted(() => {
  auth.refresh();
  currencyStore.fetchLiveRates();
});
</script>
