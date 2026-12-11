<template>
  <section class="section categories-section" id="collections">
    <div class="container">
      <div class="section-head">
        <div>
          <p class="eyebrow">{{ i18n.t('The Collections', '产品系列') }}</p>
          <h2>{{ i18n.t('Stone for the Face. Wood for the Bath.', '晶石塑颜，木刷沐浴。') }}</h2>
        </div>
        <p class="lead">{{ i18n.t('Natural crystal gua sha for the face and handcrafted brushes for the body: two simple lines, made for everyday use.', '面部用天然晶石刮痧板，身体用手工沐浴刷：两条简单的产品线，为每天使用而做。') }}</p>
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
    desc: i18n.t('Lotus wood with natural bristles, or ultra-soft microfilaments for gentle polish and rich lather.', '荷木手柄配天然猪鬃，或高密柔软细丝：温和去除角质，打出细密泡沫。'),
    tag: i18n.t('Lotus Wood', '荷木'),
    img: `${R2}/botanical-bath-brush.webp`,
  },
  {
    key: 'face',
    title: i18n.t('Sculpting Ritual Sets', '双效奢宠礼盒'),
    sub: i18n.t('Heart Contour · Precision Stone · Luxury Box', '心形板 · 局部精雕 · 礼盒装'),
    desc: i18n.t('Two rose quartz tools in a gift pouch: one for broad contour strokes, one for detail work.', '两件粉晶工具配礼袋：一件用于全脸大面积推刮，一件用于局部细节，自用送礼皆宜。'),
    tag: i18n.t('Ritual Suite', '双效礼盒'),
    img: `${R2}/rose-quartz-ritual-set.webp`,
  },
]);
</script>
