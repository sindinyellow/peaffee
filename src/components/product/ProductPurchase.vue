<template>
  <div class="pdp-summary">
    <div class="pdp-eyebrow-row">
      <span class="pdp-eyebrow">{{ category }}</span>
      <span class="pdp-stock-badge">
        <span class="stock-dot"></span>
        {{ i18n.t('In Stock · Ready to Ship', '现货速发 · 顺丰/专线直邮') }}
      </span>
    </div>

    <h1 class="pdp-title">{{ title }}</h1>
    <p v-if="i18n.lang === 'cn' && product.title_en" class="pdp-sub-en-title">{{ product.title_en }}</p>

    <!-- Rating & Verified Reviews Jump -->
    <div class="pdp-rating-row">
      <div class="rating-stars" aria-label="5 stars rating">★★★★★</div>
      <span class="rating-score">4.9 / 5.0</span>
      <span class="pdp-rating-count">(120+ {{ i18n.t('Verified Reviews', '真实买家口碑') }})</span>
      <a href="#reviews" class="pdp-rating-jump">{{ i18n.t('Read Notes', '查看札记') }} ↓</a>
    </div>

    <!-- Pricing & Shipping Note -->
    <div class="pdp-price-row">
      <span class="pdp-current-price">{{ money(currentPriceCents) }}</span>
      <span v-if="selectedVariant === 'gift'" class="pdp-original-price">{{ money(product.price_cents + 3800) }}</span>
      <span class="pdp-shipping-hint">
        ✓ {{ i18n.t('Free worldwide express delivery', '享全球免运费全程追踪速递') }}
      </span>
    </div>

    <p class="pdp-description">{{ desc }}</p>

    <!-- Key Highlights List -->
    <div class="pdp-key-highlights">
      <div class="pdp-highlight-item">
        <strong>{{ i18n.t('Active / Material', '核心质地/原材') }}：</strong>
        <span>{{ active }}</span>
      </div>
      <div class="pdp-highlight-item">
        <strong>{{ i18n.t('Skin Suitability', '适合肤质诉求') }}：</strong>
        <span>{{ skin }}</span>
      </div>
      <div class="pdp-highlight-item">
        <strong>{{ i18n.t('Complimentary Gifts', '随单专属赠礼') }}：</strong>
        <span>{{ i18n.t('Velvet Travel Pouch + Meridian Guide', '定制丝绒便携保护袋 + 经络手法图谱') }}</span>
      </div>
    </div>

    <!-- Variant Selector -->
    <div class="pdp-variant-block">
      <label class="pdp-variant-label">
        {{ i18n.t('Edition & Presentation', '规格与装配版本') }}:
        <span class="selected-variant-name">{{ selectedVariantName }}</span>
      </label>
      <div class="pdp-variant-options">
        <button
          type="button"
          class="variant-btn"
          :class="{ active: selectedVariant === 'classic' }"
          @click="$emit('update:selectedVariant', 'classic')"
        >
          <div class="variant-info">
            <span class="variant-title">{{ i18n.t('Classic Edition', '经典单品装') }}</span>
            <span class="variant-desc">{{ i18n.t('Original Tool + Velvet Pouch', '正装单品 + 丝绒收纳袋') }}</span>
          </div>
          <span class="variant-price">{{ money(product.price_cents) }}</span>
        </button>

        <button
          type="button"
          class="variant-btn"
          :class="{ active: selectedVariant === 'gift' }"
          @click="$emit('update:selectedVariant', 'gift')"
        >
          <div class="variant-info">
            <span class="variant-title">
              {{ i18n.t('Luxury Spa Gift Box', '奢宠礼盒仪式装') }}
              <span class="variant-title-badge">+{{ i18n.t('Gift', '礼盒') }}</span>
            </span>
            <span class="variant-desc">{{ i18n.t('Luxury Presentation Box + Ribbon + Card', '烫金硬盒礼盒 + 丝带封签 + 定制手写贺卡') }}</span>
          </div>
          <span class="variant-price">{{ money(product.price_cents + 2600) }}</span>
        </button>
      </div>
    </div>

    <!-- Action Controls: Quantity + Add to Bag + Instant Checkout -->
    <div class="pdp-actions-block">
      <div class="pdp-qty-row">
        <div class="pdp-qty-selector" aria-label="Select quantity">
          <button type="button" class="pdp-qty-btn" :disabled="quantity <= 1" @click="$emit('update:quantity', Math.max(1, quantity - 1))">−</button>
          <span class="pdp-qty-value">{{ quantity }}</span>
          <button type="button" class="pdp-qty-btn" @click="$emit('update:quantity', quantity + 1)">+</button>
        </div>

        <button type="button" class="shop-button shop-button-dark pdp-btn-add" @click="$emit('addToCart')">
          {{ i18n.t('Add to Shopping Bag', '加入购物袋') }} • {{ money(currentPriceCents * quantity) }}
        </button>
      </div>

      <button type="button" class="shop-button shop-button-gold pdp-btn-buy" @click="$emit('buyNow')">
        {{ i18n.t('Instant Checkout / Buy Now', '立即结算购买') }} →
      </button>

      <div class="pdp-meta-actions">
        <button type="button" class="pdp-meta-link" @click="$emit('toggleWishlist')">
          <span :style="{ color: isWishlisted ? '#e11d48' : 'inherit' }">{{ isWishlisted ? '♥' : '♡' }}</span>
          {{ isWishlisted ? i18n.t('Saved in Wishlist', '已收藏') : i18n.t('Add to Wishlist', '收藏单品') }}
        </button>
        <span class="meta-dot">·</span>
        <button type="button" class="pdp-meta-link" @click="$emit('copyLink')">
          🔗 {{ i18n.t('Share Product', '分享商品') }}
        </button>
        <span class="meta-dot">·</span>
        <a :href="SITE.whatsappLink" target="_blank" rel="noopener" class="pdp-meta-link">
          💬 {{ i18n.t('Ask Concierge', '咨询顾问') }}
        </a>
      </div>
    </div>

    <!-- Guarantee Cards Box -->
    <div class="pdp-guarantee-card">
      <div class="pdp-guarantee-item">
        <strong>🚚 {{ i18n.t('Fast Worldwide Express', '全球极速直邮') }}</strong>
        <span>{{ i18n.t('Dispatched in 24h with tracked delivery & damage guarantee.', '24小时内顺丰/专线发货，全流程物流追踪，运输破损包赔。') }}</span>
      </div>
      <div class="pdp-guarantee-item">
        <strong>⚖ {{ i18n.t('30-Day Sanctuary Guarantee', '30天无忧质保') }}</strong>
        <span>{{ i18n.t('Authentic natural mineral materials backed by 30-day care policy.', '保证 100% 天然真品材质，支持 30 天无忧品质保障。') }}</span>
      </div>
      <div class="pdp-guarantee-item">
        <strong>💬 {{ i18n.t('1-on-1 Skin Guidance', '1对1专属护理咨询') }}</strong>
        <span>{{ i18n.t('Complimentary tailored routine advice from certified consultants.', '随时联系我们的护肤与器具顾问，获取定制手法与搭配方案。') }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useI18n } from '../../stores/i18n';
import { SITE } from '../../config/site';

defineProps({
  product: { type: Object, required: true },
  title: { type: String, default: '' },
  category: { type: String, default: '' },
  desc: { type: String, default: '' },
  active: { type: String, default: '' },
  skin: { type: String, default: '' },
  currentPriceCents: { type: Number, default: 0 },
  selectedVariant: { type: String, default: 'classic' },
  selectedVariantName: { type: String, default: '' },
  quantity: { type: Number, default: 1 },
  isWishlisted: { type: Boolean, default: false },
  money: { type: Function, required: true },
});

defineEmits(['update:selectedVariant', 'update:quantity', 'addToCart', 'buyNow', 'toggleWishlist', 'copyLink']);

const i18n = useI18n();
</script>
