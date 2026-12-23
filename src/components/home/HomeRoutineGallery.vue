<template>
  <section class="ml-routine-split" id="routine-gallery" data-od-id="routine-gallery">
    <div class="ml-routine-inner">
      <div class="ml-routine-left">
        <p class="ml-eyebrow">{{ i18n.t('Shop the Routine', '构建你的仪式') }}</p>
        <h2>{{ i18n.t('Shop the Routine', '仪式随选') }}</h2>

        <div class="ml-routine-card">
          <button type="button" class="ml-routine-arrow" aria-label="Previous" @click="prev">
            ‹
          </button>
          <Transition name="ml-fade" mode="out-in">
            <router-link :key="idx" to="/shop" class="ml-routine-photo">
              <img :src="current.img" :alt="i18n.lang === 'cn' ? current.nameCn : current.nameEn" loading="lazy" />
            </router-link>
          </Transition>
          <button type="button" class="ml-routine-arrow" aria-label="Next" @click="next">
            ›
          </button>
        </div>

        <Transition name="ml-fade" mode="out-in">
          <div :key="idx" class="ml-routine-info">
            <p class="ml-routine-cat">{{ i18n.lang === 'cn' ? current.catCn : current.catEn }}</p>
            <h3 class="ml-routine-name">
              <router-link to="/shop">{{ i18n.lang === 'cn' ? current.nameCn : current.nameEn }}</router-link>
            </h3>
            <p class="ml-routine-price">{{ current.price }}</p>
          </div>
        </Transition>
      </div>

      <Transition name="ml-fade" mode="out-in">
        <div :key="idx" class="ml-routine-right">
          <img :src="current.scene" :alt="i18n.lang === 'cn' ? current.sceneAltCn : current.sceneAltEn" loading="lazy" />
        </div>
      </Transition>
    </div>
  </section>
</template>

<script setup>
import { computed, ref } from 'vue';
import { useI18n } from '../../stores/i18n';
import { SITE } from '../../config/site';

const i18n = useI18n();
const R2 = SITE.r2Domain || 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets';

// Two curated routine groups, matching the reference site's split layout:
// left = product card with carousel arrows, right = full-bleed scene photo.
const groups = [
  {
    img: '/assets/rebrand/cloud-sculptor-model-collarbone.webp',
    nameEn: 'Rose Quartz Ritual Set',
    nameCn: '粉色爱心刮痧板套装',
    catEn: 'Crystal Tools',
    catCn: '晶石器具',
    price: '$58.00',
    scene: `${R2}/bath-asset-2.png`,
    sceneAltEn: 'A serene spa bathroom with folded towels, rose quartz gua sha and serum',
    sceneAltCn: '宁静的spa浴室：白毛巾、粉晶刮痧板与精华',
  },
  {
    img: `${R2}/botanical-bath-brush.webp`,
    nameEn: 'Botanical Bath Brush',
    nameCn: '天然木柄沐浴刷',
    catEn: 'Body & Bath',
    catCn: '身体沐浴',
    price: '$28.00',
    scene: '/assets/generated/spa-routine-scene-2.jpg',
    sceneAltEn: 'A warm spa vanity with a wooden bath brush, linen towel and amber bottle',
    sceneAltCn: '温暖的spa洗手台：木柄沐浴刷、亚麻毛巾与琥珀瓶',
  },
];

const idx = ref(0);
const current = computed(() => groups[idx.value]);
const next = () => { idx.value = (idx.value + 1) % groups.length; };
const prev = () => { idx.value = (idx.value - 1 + groups.length) % groups.length; };
</script>
