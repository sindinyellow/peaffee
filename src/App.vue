<template>
  <router-view />
  <Toast />
</template>

<script setup>
import { onMounted } from 'vue';
import Toast from './components/site/Toast.vue';
import { useAuthStore } from './stores/auth';
import { useCurrencyStore } from './stores/currency';

const auth = useAuthStore();
const currencyStore = useCurrencyStore();

onMounted(() => {
  auth.refresh();
  currencyStore.fetchLiveRates();
});
</script>
