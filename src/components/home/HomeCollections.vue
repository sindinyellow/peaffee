<template>
  <section class="section categories-section" id="collections">
    <div class="container">
      <div class="section-head">
        <div>
          <p class="eyebrow">{{ i18n.t('The Collections', '产品系列') }}</p>
          <h2>{{ i18n.t('Complete Care for Every Skin.', '精研器具，回应每一种日常仪式。') }}</h2>
        </div>
        <p class="lead">{{ i18n.t('From natural gemstone sculpting tools to handcrafted botanical bath brushes — crafted for simple, daily keepable sanctuaries.', '从天然矿物晶石刮痧板到手工荷木沐浴刷——专为可以轻松坚持的日常仪式而调配。') }}</p>
      </div>

      <div class="cat-grid">
        <router-link
          v-for="c in collectionCards"
          :key="c.key"
          :to="{ path: '/shop', query: { category: c.key } }"
          class="cat-card"
        >
          <div class="cat-thumb" :style="{ backgroundImage: `url(${c.img})` }"></div>
          <div class="cat-shade"></div>
          <span class="cat-tag">{{ c.tag }}</span>
          <div class="cat-body">
            <h3>{{ c.title }}</h3>
            <span class="cat-sub">{{ c.sub }}</span>
            <p>{{ c.desc }}</p>
            <span class="cat-link">{{ i18n.t('Shop the line →', '查看系列 →') }}</span>
          </div>
        </router-link>
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed } from 'vue';
import { useI18n } from '../../stores/i18n';
import { SITE } from '../../config/site';

const i18n = useI18n();
const R2 = SITE.r2Domain || 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets';

const collectionCards = computed(() => [
  {
    key: 'face',
    title: i18n.t('Facial Sculpting', '面部刮痧塑颜'),
    sub: i18n.t('Rose Quartz · Amethyst · Jade', '天然粉晶 · 紫晶 · 岫玉'),
    desc: i18n.t('Hand-polished natural crystal tools to sculpt facial angles, relieve tension, and drain puffiness.', '天然A级矿物晶石手工打磨，贴合面部轮廓，提拉下颌线条，舒缓晨起水肿。'),
    tag: i18n.t('Natural Crystal', '天然晶石'),
    img: `${R2}/cloud-rose-quartz-sculptor.webp`,
  },
  {
    key: 'body',
    title: i18n.t('Body Care & Bathware', '身体沐浴器具'),
    sub: i18n.t('Lotus Wood Brush · Soft Foam Brush', '长柄荷木刷 · 软毛舒活刷'),
    desc: i18n.t('FSC certified wood and ultra-soft microfilaments for gentle polish and rich lather.', '长柄荷木天然猪鬃与高密云柔软丝，温和去除角质，深层净化肌肤毛孔。'),
    tag: i18n.t('Deep Cleanse', '深层净透'),
    img: `${R2}/botanical-bath-brush.webp`,
  },
  {
    key: 'face',
    title: i18n.t('Sculpting Ritual Sets', '双效奢宠礼盒'),
    sub: i18n.t('Heart Contour · Precision Stone · Luxury Box', '心形板 · 局部精雕 · 礼盒装'),
    desc: i18n.t('Complete dual-tool spa ritual collection for synchronized contour lifting and acupressure.', '院线级粉晶美肤礼盒，兼顾全脸紧致提拉与局部精细点穴，自用与送礼皆宜。'),
    tag: i18n.t('Ritual Suite', '双效礼盒'),
    img: `${R2}/rose-quartz-ritual-set.webp`,
  },
]);
</script>
