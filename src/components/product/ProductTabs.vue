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
      <!-- Tab 1: Material -->
      <div v-if="activeTab === 'actives'" class="tab-pane">
        <div class="tab-content-grid">
          <div class="tab-copy">
            <h3>{{ i18n.t('About the Material', '关于材质') }}</h3>
            <p class="lead-text">{{ active }}</p>
            <p>{{ desc }}</p>
            <ul class="tab-feature-list">
              <li><strong>{{ i18n.t('Natural Material', '天然材质') }}：</strong>{{ i18n.t('Cut from natural stone or wood and polished by hand, so colour, veining and grain vary slightly from piece to piece.', '取自天然晶石或木材并经手工打磨，颜色、纹理与木纹会因每件略有不同。') }}</li>
              <li><strong>{{ i18n.t('Cool to the Touch', '贴肤微凉') }}：</strong>{{ i18n.t('Natural stone stays cool against the skin, which feels especially good in the morning.', '天然晶石贴肤自然微凉，晨间使用尤其舒适。') }}</li>
              <li><strong>{{ i18n.t('Handle with Care', '小心轻放') }}：</strong>{{ i18n.t('Natural stone can chip if dropped on hard surfaces. Store it in the pouch between uses.', '天然晶石跌落在硬质地面可能磕损，不用时请放回收纳袋。') }}</li>
            </ul>
          </div>
          <div class="tab-visual-card">
            <div class="tab-visual-stat">
              <strong>{{ i18n.t('5 min', '5 分钟') }}</strong>
              <p>{{ i18n.t('A short, gentle session is enough. Light pressure works better than force.', '每次几分钟就够了。轻柔的力度比用力按压更好。') }}</p>
            </div>
            <div class="tab-visual-stat">
              <strong>{{ i18n.t('+ Oil', '+ 面油') }}</strong>
              <p>{{ i18n.t('Always glide over a few drops of face oil so the stone never drags the skin.', '使用时务必先涂几滴面部油，避免晶石拉扯肌肤。') }}</p>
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
            <p>{{ i18n.t('Cleanse your face with warm water, then apply 3-5 drops of your usual face oil so the tool glides without friction.', '温水洁面后，均匀涂抹 3-5 滴你常用的面部油，确保刮拭顺滑不拉扯。') }}</p>
          </div>
          <div class="ritual-step-card">
            <span class="step-badge">STEP 02</span>
            <h4>{{ i18n.t('Sculpt & Drain', '提拉与经络梳理') }}</h4>
            <p>{{ usage }}</p>
          </div>
          <div class="ritual-step-card">
            <span class="step-badge">STEP 03</span>
            <h4>{{ i18n.t('Finish & Care', '收尾与器具养护') }}</h4>
            <p>{{ i18n.t('Finish with your usual moisturiser. Rinse the tool under lukewarm water, pat dry, and store it in the velvet pouch.', '最后使用你日常的保湿产品。用温水冲洗器具并用柔布擦干，放回丝绒袋中常温保存。') }}</p>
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
              <th>{{ i18n.t('Material', '材质') }}</th>
              <td>{{ active }}</td>
            </tr>
            <tr>
              <th>{{ i18n.t('Skin Suitability', '适用肤质') }}</th>
              <td>{{ skin }}</td>
            </tr>
            <tr>
              <th>{{ i18n.t('Recommended Usage', '建议频次') }}</th>
              <td>{{ i18n.t('Daily, morning or evening, for 5-10 minutes.', '每日早晚均可，每次 5-10 分钟。') }}</td>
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
            <p>{{ i18n.t('Each order is wrapped in unbleached tissue inside a corrugated protective box, tied with cotton ribbon, without plastic bubble wrap.', '每份订单均采用环保纸盒与纯棉丝带打包，不使用一次性塑料气泡膜。') }}</p>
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
  { key: 'actives', label: i18n.t('Material', '材质') },
  { key: 'ritual', label: i18n.t('How to Use / Ritual', '使用仪式与手法') },
  { key: 'specs', label: i18n.t('Specifications', '规格参数') },
  { key: 'shipping', label: i18n.t('Shipping & Returns', '配送与售后') },
]);
</script>
