<template>
  <div class="ml-announce" data-od-id="announcement">
    <div class="ml-announce-track">
      <span v-for="i in 4" :key="i">
        100% {{ i18n.t('VEGAN & CRUELTY-FREE', '纯素与零残忍') }}
        <b>✦</b>
        {{ i18n.t('HAND-FINISHED CRYSTAL TOOLS', '手工打磨天然晶石') }}
        <b>✦</b>
        WELCOME10 · {{ i18n.t('10% OFF YOUR FIRST ORDER', '首单立减 10%') }}
        <b>✦</b>
      </span>
    </div>
  </div>
</template>

<script setup>
import { useI18n } from '../../stores/i18n';
const i18n = useI18n();
</script>
