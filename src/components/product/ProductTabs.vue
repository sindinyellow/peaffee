<template>
  <section class="pdp-tabs-section" id="details">
    <div class="pdp-tabs-header" role="tablist">
      <button
        v-for="t in tabs"
        :key="t.key"
        type="button"
        class="pdp-tab-btn"
        :class="{ active: activeTab === t.key }"
        role="tab"
        :aria-selected="activeTab === t.key"
        @click="activeTab = t.key"
      >
        {{ t.label }}
      </button>
    </div>

    <div class="pdp-tab-content">
      <!-- Tab 1: Key Actives & Material Craft -->
      <div v-if="activeTab === 'actives'" class="tab-pane">
        <div class="tab-content-grid">
          <div class="tab-copy">
            <h3>{{ i18n.t('Botanical & Mineral Authenticity', '天然成分与材质机理') }}</h3>
            <p class="lead-text">{{ active }}</p>
            <p>{{ desc }}</p>
            <ul class="tab-feature-list">
              <li><strong>{{ i18n.t('Sourcing', '产地溯源') }}：</strong>{{ i18n.t('Selected Grade-A natural crystals and responsibly managed FSC timber.', '甄选 A 级高透天然矿晶与 FSC 认证责任管理天然木材。') }}</li>
              <li><strong>{{ i18n.t('Thermal Properties', '恒温热学表现') }}：</strong>{{ i18n.t('Maintains cool contact to immediately calm redness, shrink pores and tone facial texture.', '天然晶石独特的微孔与晶体结构，能持久维持冰凉触感，瞬间镇静紧致。') }}</li>
              <li><strong>{{ i18n.t('Clean Formulation', '纯净承诺') }}：</strong>{{ i18n.t('100% free of synthetic dyes, plastics, mineral oils and harsh additives.', '100% 无人工色素、无注胶、无塑料成分与刺激性添加物。') }}</li>
            </ul>
          </div>
          <div class="tab-visual-card">
            <div class="tab-visual-stat">
              <strong>98<span>%</span></strong>
              <p>{{ i18n.t('Felt immediate de-puffing and facial contour definition after first use.', '体验者反馈首次使用后即可见明显消肿与下颌线条紧致。') }}</p>
            </div>
            <div class="tab-visual-stat">
              <strong>100<span>%</span></strong>
              <p>{{ i18n.t('Pure natural origin certified safe for delicate skin barriers.', '纯天然原矿与植物来源，温和呵护敏弱皮脂膜。') }}</p>
            </div>
          </div>
        </div>
      </div>

      <!-- Tab 2: How to Use & Rituals -->
      <div v-if="activeTab === 'ritual'" class="tab-pane">
        <div class="ritual-steps-grid">
          <div class="ritual-step-card">
            <span class="step-badge">STEP 01</span>
            <h4>{{ i18n.t('Prepare & Lubricate', '净化与润滑') }}</h4>
            <p>{{ i18n.t('Cleanse face with warm water. Apply 3-5 drops of botanical serum or facial oil evenly to ensure fluid glide without skin friction.', '温水洁面后，均匀涂抹 3-5 滴活性精华液或修护面油，使角质层处于充盈润泽状态，确保刮拭顺滑不拉扯。') }}</p>
          </div>
          <div class="ritual-step-card">
            <span class="step-badge">STEP 02</span>
            <h4>{{ i18n.t('Sculpt & Drain', '提拉与经络梳理') }}</h4>
            <p>{{ usage }}</p>
          </div>
          <div class="ritual-step-card">
            <span class="step-badge">STEP 03</span>
            <h4>{{ i18n.t('Seal & Preserve', '锁水与器具养护') }}</h4>
            <p>{{ i18n.t('Press luxury cream to seal hydration. Rinse your tool under tepid water, gently pat dry, and store in the velvet pouch.', '轻按面霜锁水固本。使用后用温水清洗器具并用柔布擦干，放回专用丝绒袋中常温保存。') }}</p>
          </div>
        </div>
      </div>

      <!-- Tab 3: Clinical Results -->
      <div v-if="activeTab === 'results'" class="tab-pane">
        <div class="results-stats-row">
          <div class="result-block">
            <span class="result-number">98%</span>
            <p class="result-label">{{ i18n.t('Agreed skin puffiness and morning water retention visibly decreased within 5 minutes.', '98% 体验者认同使用 5 分钟内晨起水肿明显消退') }}</p>
          </div>
          <div class="result-block">
            <span class="result-number">95%</span>
            <p class="result-label">{{ i18n.t('Reported sharpened jawline and firmer contour definition after 14 days of daily ritual.', '95% 体验者连续使用 14 天后下颌线轮廓更清晰立体') }}</p>
          </div>
          <div class="result-block">
            <span class="result-number">100%</span>
            <p class="result-label">{{ i18n.t('Would recommend MuseSkin ritual tools to close friends and sanctuary seekers.', '100% 体验者愿意向朋友与家人推荐此护理器具') }}</p>
          </div>
        </div>
      </div>

      <!-- Tab 4: Specs & Full Details -->
      <div v-if="activeTab === 'specs'" class="tab-pane">
        <table class="pdp-specs-table">
          <tbody>
            <tr>
              <th>{{ i18n.t('Product Name', '商品全称') }}</th>
              <td>{{ title }} ({{ product.slug }})</td>
            </tr>
            <tr>
              <th>{{ i18n.t('Category', '所属系列') }}</th>
              <td>{{ category }}</td>
            </tr>
            <tr>
              <th>{{ i18n.t('Material / Ingredients', '材质与主要成分') }}</th>
              <td>{{ active }}</td>
            </tr>
            <tr>
              <th>{{ i18n.t('Skin Suitability', '适用肤质') }}</th>
              <td>{{ skin }}</td>
            </tr>
            <tr>
              <th>{{ i18n.t('Recommended Usage', '建议频次') }}</th>
              <td>{{ i18n.t('Daily morning / evening ritual or 3-4 times per week as deep spa therapy.', '日常早晚护理，或每周 3-4 次深度 SPA 理疗。') }}</td>
            </tr>
            <tr>
              <th>{{ i18n.t('Package Contents', '包装内含') }}</th>
              <td>{{ i18n.t('Authentic tool, velvet travel pouch, bilingual user manual, gift presentation sleeve.', '正品单品、定制丝绒收纳袋、中英双语手法指南、烫金封套。') }}</td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- Tab 5: Shipping & Guarantees -->
      <div v-if="activeTab === 'shipping'" class="tab-pane">
        <div class="shipping-info-grid">
          <div class="ship-card">
            <h4>✈ {{ i18n.t('Worldwide Express Shipping', '全球直邮专线') }}</h4>
            <p>{{ i18n.t('Orders placed before 2 PM are dispatched same day. Delivery takes 2-4 business days for domestic orders, and 5-8 business days for international express.', '每日 14:00 前订单当日发出。国内顺丰速运 1-2 日达，国际专线 5-8 个工作日全程追踪送达。') }}</p>
          </div>
          <div class="ship-card">
            <h4>🎁 {{ i18n.t('Plastic-Free Eco Packaging', '零塑料环保礼盒包装') }}</h4>
            <p>{{ i18n.t('Each order arrives safely wrapped in FSC-certified unbleached tissue, corrugated protective box, and cotton ribbon without plastic bubble wraps.', '每份订单均采用 FSC 认证环保纸盒与纯棉丝带精致打包，杜绝一次性塑料气泡膜。') }}</p>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed, ref } from 'vue';
import { useI18n } from '../../stores/i18n';

defineProps({
  product: { type: Object, required: true },
  title: { type: String, default: '' },
  category: { type: String, default: '' },
  active: { type: String, default: '' },
  desc: { type: String, default: '' },
  skin: { type: String, default: '' },
  usage: { type: String, default: '' },
});

const i18n = useI18n();
const activeTab = ref('actives');

const tabs = computed(() => [
  { key: 'actives', label: i18n.t('Material & Science', '材质与科技') },
  { key: 'ritual', label: i18n.t('How to Use / Ritual', '使用仪式与手法') },
  { key: 'results', label: i18n.t('Clinical Results', '实测效果') },
  { key: 'specs', label: i18n.t('Specifications', '规格参数') },
  { key: 'shipping', label: i18n.t('Shipping & Returns', '配送与售后') },
]);
</script>
