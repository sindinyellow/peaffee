<template>
  <div>
    <!-- ===== Story & Provenance ===== -->
    <section id="story" data-od-id="artisan-story">
      <div class="story-grid">
        <div class="story-image">
          <img :src="`${R2}/bath-asset-3.png`" :alt="i18n.t('Handcrafted wooden bath brush on a workbench', '工作台上的手工木质沐浴刷')" loading="lazy" />
          <div class="story-caption">
            <p class="meta">{{ i18n.t('Hand-Finished', '手工完成') }}</p>
            <p>{{ i18n.t('“Every edge polished until it glides, never drags.”', '“每一道边缘都打磨到顺滑，不拉扯肌肤。”') }}</p>
          </div>
        </div>

        <div class="story-copy">
          <p class="eyebrow">{{ i18n.t('Materials', '材质') }}</p>
          <h2>{{ i18n.t('Materials Speak First. Design Follows.', '材料先开口，设计随后。') }}</h2>
          <p class="lead">{{ i18n.t('Each tool is cut from natural stone or wood, so colour, veining and grain differ slightly from piece to piece. That variance is not a flaw; it is what makes each one yours.', '每件器具都取自天然晶石或木材，颜色、纹理与木纹会略有不同。这种差异不是瑕疵，而是让每一件都独一无二的原因。') }}</p>

          <div class="material-list">
            <div class="material">
              <strong>{{ i18n.t('Rose Quartz', '粉晶') }}</strong>
              <span>{{ i18n.t('A soft pink crystal, smooth and slightly cool. Our most versatile everyday stone.', '柔和的粉色晶石，触感顺滑微凉，是最适合日常使用的一款。') }}</span>
            </div>
            <div class="material">
              <strong>{{ i18n.t('Amethyst', '紫晶') }}</strong>
              <span>{{ i18n.t('Deep violet with natural banding. Holds its coolness well, which feels good on morning puffiness.', '深紫色带天然纹理，凉感保持较久，适合晨起消肿时使用。') }}</span>
            </div>
            <div class="material">
              <strong>{{ i18n.t('Jade', '玉石') }}</strong>
              <span>{{ i18n.t('The traditional gua sha stone: dense, weighty and calm in the hand.', '传统刮痧用石：质地致密，握感沉稳。') }}</span>
            </div>
            <div class="material">
              <strong>{{ i18n.t('Lotus Wood', '荷木') }}</strong>
              <span>{{ i18n.t('Light, water-tolerant wood for our bath brush handles, paired with natural bristles.', '轻盈耐水的木材，用于沐浴刷手柄，配天然鬃毛。') }}</span>
            </div>
          </div>

          <div style="margin-top: 32px">
            <router-link to="/about" class="btn btn-secondary">
              {{ i18n.t('Read Our Full Story →', '了解更多品牌故事 →') }}
            </router-link>
          </div>
        </div>
      </div>
    </section>

    <!-- ===== Why Choose Us (Pillars) ===== -->
    <section class="section why-section">
      <div class="container">
        <div class="section-head">
          <div>
            <p class="eyebrow">{{ i18n.t('Why Choose Us', '为什么选择我们') }}</p>
            <h2>{{ i18n.t('Simple Tools, Honestly Made.', '简单的器具，用心地做。') }}</h2>
          </div>
          <p class="lead">{{ i18n.t('No ten-step routine. A stone, a few drops of your usual face oil, and five minutes.', '不需要十步流程。一块晶石、几滴你常用的面部油、五分钟就够了。') }}</p>
        </div>

        <div class="why-grid">
          <div class="why-card">
            <div class="why-icon">✦</div>
            <h3>{{ i18n.t('Natural Stone', '天然晶石') }}</h3>
            <p>{{ i18n.t('Rose quartz, amethyst and jade, cut from natural stone. Colour and inclusions vary slightly from piece to piece.', '粉晶、紫晶与玉石均取自天然石材，颜色与内含物会因每块石头略有不同。') }}</p>
          </div>

          <div class="why-card">
            <div class="why-icon">🛡</div>
            <h3>{{ i18n.t('Hand-Polished Edges', '手工打磨边缘') }}</h3>
            <p>{{ i18n.t('Curves and edges are rounded and polished by hand, so the stone glides over oiled skin without dragging.', '弧线与边缘经手工圆润打磨，配合面部油使用时顺滑不拉扯。') }}</p>
          </div>

          <div class="why-card">
            <div class="why-icon">⚖</div>
            <h3>{{ i18n.t('Made to Last', '经久耐用') }}</h3>
            <p>{{ i18n.t('No refills and no expiry date. Rinse the stone and let brushes air-dry, and they will last for years.', '无需补货，也没有保质期。晶石用后冲洗，木刷自然晾干，可以用上很多年。') }}</p>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { useI18n } from '../../stores/i18n';
import { SITE } from '../../config/site';

const i18n = useI18n();
const R2 = SITE.r2Domain || 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets';
</script>
