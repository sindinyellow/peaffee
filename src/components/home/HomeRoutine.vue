<template>
  <section class="section routine" id="routine" data-od-id="routine-builder">
    <div class="container routine-shell">
      <div class="routine-copy">
        <p class="eyebrow">{{ i18n.t('Build Your Routine', '构建你的仪式') }}</p>
        <h2 data-od-id="routine-title">{{ i18n.t('Shape Your Bath Sanctuary.', '构建你的沐浴圣所。') }}</h2>
        <p class="lead">{{ i18n.t('Choose your timing, tactile preference and focus — we instantly curate a disciplined, complete daily routine.', '选择你的时间、肤感与目标，我们会即时组合一套克制而完整的日常仪式。') }}</p>
      </div>

      <div class="routine-panel">
        <div class="routine-step">
          <span class="meta num">01</span>
          <div>
            <h3>{{ i18n.t('When do you usually bathe?', '你通常在什么时候沐浴？') }}</h3>
            <div class="choice-row">
              <button
                class="choice"
                type="button"
                :aria-pressed="routineState.time === 'morning'"
                @click="routineState.time = 'morning'"
              >{{ i18n.t('Morning Awakening', '晨间唤醒') }}</button>
              <button
                class="choice"
                type="button"
                :aria-pressed="routineState.time === 'night'"
                @click="routineState.time = 'night'"
              >{{ i18n.t('Night Unwind', '夜间放松') }}</button>
            </div>
          </div>
        </div>

        <div class="routine-step">
          <span class="meta num">02</span>
          <div>
            <h3>{{ i18n.t('Preferred tactile sensation?', '你偏好的触感？') }}</h3>
            <div class="choice-row">
              <button
                class="choice"
                type="button"
                :aria-pressed="routineState.touch === 'gentle'"
                @click="routineState.touch = 'gentle'"
              >{{ i18n.t('Gentle & Delicate', '温和细腻') }}</button>
              <button
                class="choice"
                type="button"
                :aria-pressed="routineState.touch === 'deep'"
                @click="routineState.touch = 'deep'"
              >{{ i18n.t('Deep & Invigorating', '深层有力') }}</button>
            </div>
          </div>
        </div>

        <div class="routine-step">
          <span class="meta num">03</span>
          <div>
            <h3>{{ i18n.t('Focus of this ritual?', '本次仪式的重点？') }}</h3>
            <div class="choice-row">
              <button
                class="choice"
                type="button"
                :aria-pressed="routineState.goal === 'circulation'"
                @click="routineState.goal = 'circulation'"
              >{{ i18n.t('Circulation', '循环唤醒') }}</button>
              <button
                class="choice"
                type="button"
                :aria-pressed="routineState.goal === 'exfoliation'"
                @click="routineState.goal = 'exfoliation'"
              >{{ i18n.t('Exfoliation', '去角质') }}</button>
              <button
                class="choice"
                type="button"
                :aria-pressed="routineState.goal === 'relief'"
                @click="routineState.goal = 'relief'"
              >{{ i18n.t('Muscle Relief', '肌肉舒缓') }}</button>
            </div>
          </div>
        </div>

        <div class="routine-result" aria-live="polite" data-od-id="routine-result">
          <h3>{{ routineResult.title }}</h3>
          <p>{{ routineResult.itemsText }}</p>
          <div class="routine-actions">
            <button class="btn btn-primary" type="button" @click="$emit('addRoutineToBag', routineResult)">
              {{ i18n.t('Add Ritual Trio to Bag', '一键添加此组合至选品单') }}
            </button>
            <router-link to="/shop" class="btn btn-ghost btn-arrow">
              {{ i18n.t('Explore in Shop', '在商店选购完整系列') }}
            </router-link>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed, reactive } from 'vue';
import { useI18n } from '../../stores/i18n';

defineEmits(['addRoutineToBag']);

const i18n = useI18n();

const routineState = reactive({
  time: 'morning',
  touch: 'gentle',
  goal: 'circulation',
});

const routineResult = computed(() => {
  const isCn = i18n.lang === 'cn';
  const { time, touch, goal } = routineState;

  if (time === 'morning' && touch === 'gentle' && goal === 'circulation') {
    return {
      title: isCn ? '你的晨间唤醒仪式' : 'Your Morning Awakening Ritual',
      itemsText: isCn ? '云朵粉晶焕肤板 · 天然木柄沐浴刷 · 软毛身体舒活刷' : 'Cloud Rose Quartz Sculptor · Botanical Bath Brush · Soft Bristle Brush',
      toolIds: ['product-cloud-rose-quartz', 'product-bath-brush', 'product-soft-brush'],
      productSlugs: ['the-active-serum', 'the-gentle-cleanser'],
    };
  }

  if (time === 'morning' && touch === 'deep' && goal === 'exfoliation') {
    return {
      title: isCn ? '你的深层净化仪式' : 'Your Deep Clarifying Ritual',
      itemsText: isCn ? '天然紫晶焕肤板 · 天然紫水晶刮痧板 · 天然木柄沐浴刷' : 'Amethyst Sculpting Board · Amethyst Gua Sha · Botanical Bath Brush',
      toolIds: ['product-amethyst-sculptor', 'product-amethyst-guasha', 'product-bath-brush'],
      productSlugs: ['the-clay-mask', 'the-active-serum'],
    };
  }

  if (time === 'night' && touch === 'gentle' && goal === 'relief') {
    return {
      title: isCn ? '你的夜间舒缓仪式' : 'Your Nighttime Calming Ritual',
      itemsText: isCn ? '心形粉晶焕肤板 · 天然玉石刮痧板 · 檀木玉石经络焕肤板' : 'Heart Rose Quartz · Jade Facial Gua Sha · Sandalwood Stone Board',
      toolIds: ['product-heart-rose-quartz', 'product-jade-guasha', 'product-sandalwood-guasha'],
      productSlugs: ['the-luxury-cream', 'the-overnight-veil'],
    };
  }

  const timeName = time === 'morning' ? (isCn ? '晨间' : 'Morning') : (isCn ? '夜间' : 'Evening');
  const goalName = goal === 'circulation' ? (isCn ? '唤醒' : 'Wake') : goal === 'exfoliation' ? (isCn ? '净化' : 'Clarify') : (isCn ? '舒缓' : 'Calm');

  if (touch === 'gentle') {
    return {
      title: `${timeName} · ${goalName} ${isCn ? '定制组合' : 'Ritual'}`,
      itemsText: isCn ? '粉水晶玉石面部刮痧板 · 云朵粉晶焕肤板 · 软毛身体舒活刷' : 'Rose Quartz Gua Sha · Cloud Rose Quartz · Soft Bristle Brush',
      toolIds: ['product-rose-quartz-guasha', 'product-cloud-rose-quartz', 'product-soft-brush'],
      productSlugs: ['the-active-serum', 'the-luxury-cream'],
    };
  }

  return {
    title: `${timeName} · ${goalName} ${isCn ? '深层组合' : 'Ritual'}`,
    itemsText: isCn ? '天然紫晶焕肤板 · 天然紫水晶刮痧板 · 天然木柄沐浴刷' : 'Amethyst Sculpting Board · Amethyst Gua Sha · Botanical Bath Brush',
    toolIds: ['product-amethyst-sculptor', 'product-amethyst-guasha', 'product-bath-brush'],
    productSlugs: ['the-active-serum', 'the-luxury-cream'],
  };
});
</script>
