<template>
  <div>
    <!-- ===== Story & Provenance ===== -->
    <section id="story" data-od-id="artisan-story">
      <div class="story-grid">
        <div class="story-image">
          <img :src="`${R2}/bath-asset-3.png`" :alt="i18n.t('Artisan assembling natural fiber brush on cedar workbench', '工匠在雪松工作台上手工装配天然纤维浴刷')" loading="lazy" />
          <div class="story-caption">
            <p class="meta">{{ i18n.t('North of Kyoto · Small Batch Atelier', '京都以北 · 小批量工坊') }}</p>
            <p>{{ i18n.t('“Every grain polished along the wood, never against it.”', '“每一次打磨都顺着木纹，而不是对抗它。”') }}</p>
          </div>
        </div>

        <div class="story-copy">
          <p class="eyebrow">{{ i18n.t('Atelier / Provenance', '工坊 / 溯源') }}</p>
          <h2>{{ i18n.t('Materials Speak First. Design Follows.', '材料先开口，设计随后。') }}</h2>
          <p class="lead">{{ i18n.t('We collaborate with intimate ateliers, allowing timber, copper, stone and flax to preserve traces of time. Natural variance is never a flaw — it is each instrument’s signature.', '我们与小型工坊协作，让木材、金属、石与织物保留时间留下的痕迹。天然差异不是瑕疵，而是每件器具的签名。') }}</p>

          <div class="material-list">
            <div class="material">
              <strong>{{ i18n.t('Hinoki Wood', '桧木') }}</strong>
              <span>{{ i18n.t('Dense grain and soothing warmth, harvested from responsibly managed forests.', '细密木纹与温润握感，来自负责任管理林地。') }}</span>
            </div>
            <div class="material">
              <strong>{{ i18n.t('Forged Brass', '锻铜') }}</strong>
              <span>{{ i18n.t('Hand-brushed finish develops a soft, singular patina over years of use.', '手工拉丝表面会随使用形成柔和、独特的包浆。') }}</span>
            </div>
            <div class="material">
              <strong>{{ i18n.t('Basalt Stone', '火山石') }}</strong>
              <span>{{ i18n.t('Natural micro-pores deliver balanced friction; every piece uniquely formed.', '天然孔隙提供克制摩擦，每一枚形态略有不同。') }}</span>
            </div>
            <div class="material">
              <strong>{{ i18n.t('Flax Linen', '亚麻') }}</strong>
              <span>{{ i18n.t('Unbleached long-staple weave that breathes, dries swiftly, and softens with every wash.', '未经漂白的长纤维织物，吸水、快干，并随使用变柔。') }}</span>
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
            <h2>{{ i18n.t('Skincare & Bathware You Can Trust.', '值得信赖的护理之选。') }}</h2>
          </div>
          <p class="lead">{{ i18n.t('No 10-step overwhelm. Clean, vegan, dermatologist-reviewed textures designed to be kept, not abandoned.', '拒绝繁琐十步流程。纯净纯素、通过皮肤科评审，简单到可以持续坚持。') }}</p>
        </div>

        <div class="why-grid">
          <div class="why-card">
            <div class="why-icon">✦</div>
            <h3>{{ i18n.t('Botanical Actives', '植萃活性成分') }}</h3>
            <p>{{ i18n.t('Plant-first formulas backed by clinical actives — hyaluronic acid, bio-ceramides and green-tea antioxidants at effective concentrations.', '以植物为本、临床活性成分为支撑——多重玻尿酸、仿生神经酰胺与绿茶抗氧化因子，浓度有效、配比讲究。') }}</p>
          </div>

          <div class="why-card">
            <div class="why-icon">🛡</div>
            <h3>{{ i18n.t('Barrier-Safe by Design', '屏障友好设计') }}</h3>
            <p>{{ i18n.t('Every product is pH-balanced and dermatologist reviewed to respect your moisture barrier — even for sensitive skin days.', '每一款产品都经 pH 平衡调配并通过皮肤科评审，温和守护皮脂膜——敏感肌同样安心。') }}</p>
          </div>

          <div class="why-card">
            <div class="why-icon">⚖</div>
            <h3>{{ i18n.t('Sustainable Craft', '可持续工艺') }}</h3>
            <p>{{ i18n.t('FSC certified timber, recyclable glass containers, plastic-free packaging, and small-batch craftsmanship that lasts.', 'FSC 认证木材、可回收玻璃容器与无塑料包装，小批量工艺经久耐用。') }}</p>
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
