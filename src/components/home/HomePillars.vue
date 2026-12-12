<template>
  <section class="section ml-heritage" data-od-id="heritage-pillars">
    <div class="container">
      <div class="ml-section-head ml-section-head-center">
        <div>
          <p class="ml-eyebrow">{{ i18n.t('Our Philosophy', '品牌理念') }}</p>
          <h2>{{ i18n.t('From ancestral wisdom to the modern day.', '古老智慧，走进当代生活。') }}</h2>
        </div>
        <p class="ml-heritage-intro">
          {{ i18n.t('We bring time-honoured rituals into modern skincare — with care for where ingredients come from, how tools are made, and the results you can feel.', '我们将源远流长的护理仪式带入现代护肤——在意成分来源、器具的制作方式，以及你能真切感受到的效果。') }}
        </p>
      </div>

      <div class="ml-pillar-grid">
        <article v-for="p in pillars" :key="p.key" class="ml-pillar">
          <div class="ml-pillar-mark" aria-hidden="true" v-html="p.icon"></div>
          <h3>{{ i18n.t(p.en, p.cn) }}</h3>
          <p>{{ i18n.t(p.enText, p.cnText) }}</p>
        </article>
      </div>

      <div class="ml-heritage-cta">
        <router-link to="/about" class="ml-text-link">{{ i18n.t('Read our story', '了解品牌故事') }} ↗</router-link>
      </div>
    </div>
  </section>
</template>

<script setup>
import { useI18n } from '../../stores/i18n';
const i18n = useI18n();

const pillars = [
  {
    key: 'heritage',
    en: 'Celebrate heritage',
    cn: '传承古老智慧',
    enText: 'Inspired by time-honoured beauty rituals passed down through generations, reimagined for the skin you live in today.',
    cnText: '灵感源自代代相传的古老美容仪式，为今天的肌肤重新演绎。',
    icon: '<svg viewBox="0 0 40 40" fill="none" stroke="currentColor" stroke-width="1"><path d="M20 4v32M6 12l14 8 14-8M6 28l14-8 14 8"/></svg>',
  },
  {
    key: 'clean',
    en: 'Clean ingredients',
    cn: '纯净成分',
    enText: 'Vegan, cruelty-free formulas made without harsh chemicals — because nature is our best ally for healthy skin.',
    cnText: '纯素、零残忍配方，不含刺激性化学成分——因为自然，是健康肌肤最好的盟友。',
    icon: '<svg viewBox="0 0 40 40" fill="none" stroke="currentColor" stroke-width="1"><path d="M20 34C10 34 6 26 6 18 14 18 20 22 20 34ZM20 34c10 0 14-8 14-16-8 0-14 4-14 16ZM20 34V16"/></svg>',
  },
  {
    key: 'results',
    en: 'Visible results',
    cn: '看得见的效果',
    enText: 'Tools and formulas designed to work together — sculpting, de-puffing and restoring a calm, healthy glow.',
    cnText: '器具与配方协同设计——提拉紧致、消除水肿，重焕平和健康的光采。',
    icon: '<svg viewBox="0 0 40 40" fill="none" stroke="currentColor" stroke-width="1"><path d="M8 28l8-10 6 6 10-14"/><path d="M26 10h6v6"/></svg>',
  },
  {
    key: 'sustainable',
    en: 'Sustainable craft',
    cn: '可持续工艺',
    enText: 'Natural crystal, FSC-certified wood and recyclable packaging — made to be kept, and kinder to the planet.',
    cnText: '天然晶石、FSC 认证木材与可回收包装——经久耐用，也对地球更温柔。',
    icon: '<svg viewBox="0 0 40 40" fill="none" stroke="currentColor" stroke-width="1"><circle cx="20" cy="20" r="14"/><path d="M20 6v28M6 20h28M10 10l20 20M30 10L10 30"/></svg>',
  },
];
</script>
