<template>
  <div class="fields">
    <label class="wide">
      <span>{{ i18n.t('Full name') }}</span>
      <input v-model.trim="address.name" required autocomplete="shipping name" maxlength="300">
    </label>
    <label class="wide">
      <span>{{ i18n.t('Country or region') }}</span>
      <select v-model="address.country_code" required autocomplete="shipping country">
        <option disabled value="">{{ i18n.t('Choose a country or region') }}</option>
        <option v-for="country in countries" :key="country.code" :value="country.code">{{ country.name }}</option>
      </select>
    </label>
    <label class="wide">
      <span>{{ i18n.t('Street address') }}</span>
      <input v-model.trim="address.line1" required autocomplete="shipping address-line1" maxlength="300">
    </label>
    <label class="wide">
      <span>{{ i18n.t('Apartment, suite, etc. (optional)') }}</span>
      <input v-model.trim="address.line2" autocomplete="shipping address-line2" maxlength="300">
    </label>
    <label class="wide">
      <span>{{ i18n.t('City') }}</span>
      <input v-model.trim="address.city" required autocomplete="shipping address-level2" maxlength="120">
    </label>
    <label>
      <span>{{ i18n.t('State or province') }}<small v-if="!regionRequired"> ({{ i18n.t('Optional') }})</small></span>
      <input v-model.trim="address.region" :required="regionRequired" autocomplete="shipping address-level1" maxlength="300">
    </label>
    <label>
      <span>{{ i18n.t('Postal code') }}<small v-if="!postalRequired"> ({{ i18n.t('Optional') }})</small></span>
      <input v-model.trim="address.postal_code" :required="postalRequired" autocomplete="shipping postal-code" maxlength="60">
    </label>
  </div>
</template>

<script setup>
import { computed } from 'vue';
import { useI18n } from '../../stores/i18n';

const props = defineProps({ config: { type: Object, required: true } });
const address = defineModel({ required: true });
const i18n = useI18n();
const regionRequired = computed(() => props.config.regionRequired?.includes(address.value.country_code));
const postalRequired = computed(() => props.config.postalRequired?.includes(address.value.country_code));
const countries = computed(() => {
  const locale = i18n.lang === 'cn' ? 'zh-CN' : i18n.lang;
  const names = Intl.DisplayNames ? new Intl.DisplayNames([locale], { type: 'region' }) : null;
  return (props.config.countryCodes || []).map(code => ({ code, name: names?.of(code) || code }))
    .sort((a, b) => a.name.localeCompare(b.name, locale));
});
</script>

<style scoped>
.fields { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 14px; margin: 18px 0; }
label { display: flex; flex-direction: column; justify-content: space-between; gap: 6px; font-size: 13px; font-weight: 500; }
.wide { grid-column: 1 / -1; }
small { color: var(--shop-muted); font-size: inherit; }
.fields input, .fields select {
  width: 100%; min-width: 0; height: 46px; padding: 10px 12px; border: 1px solid #cbc7bf;
  color: var(--shop-ink); background: white; border-radius: 6px; font: inherit; font-size: 16px;
}
.fields :is(input,select):focus { outline: 2px solid var(--shop-green); outline-offset: 1px; }
</style>
