<template>
  <div class="product-detail-page">
    <SiteHeader />

    <!-- Skeleton Loading State -->
    <div v-if="loading" class="pdp-main pdp-skeleton-container">
      <div class="pdp-container">
        <div class="pdp-hero-grid">
          <div class="pdp-skeleton-gallery skeleton-box"></div>
          <div class="pdp-skeleton-info">
            <div class="skeleton-line skeleton-line-title"></div>
            <div class="skeleton-line skeleton-line-price"></div>
            <div class="skeleton-line skeleton-line-desc"></div>
            <div class="skeleton-line skeleton-line-btn"></div>
          </div>
        </div>
      </div>
    </div>

    <!-- Product Not Found -->
    <div v-else-if="!product" class="pdp-main pdp-not-found">
      <div class="pdp-container text-center">
        <p class="pdp-eyebrow">{{ i18n.t('Product Notice', '商品提示') }}</p>
        <h2>{{ i18n.t('Product Not Found', '未找到该商品') }}</h2>
        <p class="pdp-not-found-desc">{{ i18n.t('The product you are looking for might have been moved or updated.', '你所查找的单品可能已调整或更新。') }}</p>
        <router-link to="/shop" class="shop-button shop-button-dark">
          {{ i18n.t('Back to Shop Catalog', '返回全部商品目录') }}
        </router-link>
      </div>
    </div>

    <!-- Product Main Content -->
    <main v-else class="pdp-main">
      <div class="pdp-container">
        <!-- Breadcrumbs & Quick Navigation / Close -->
        <nav class="pdp-nav-bar" aria-label="Breadcrumb">
          <div class="pdp-breadcrumbs">
            <router-link to="/">{{ i18n.t('Home', '首页') }}</router-link>
            <span class="pdp-bc-sep">/</span>
            <router-link to="/shop">{{ i18n.t('Shop', '产品系列') }}</router-link>
            <span class="pdp-bc-sep">/</span>
            <router-link :to="{ path: '/shop', query: { category: product.category } }">
              {{ categoryOf(product) }}
            </router-link>
            <span class="pdp-bc-sep">/</span>
            <span class="pdp-bc-current" aria-current="page">{{ titleOf(product) }}</span>
          </div>

          <div class="pdp-nav-actions">
            <div class="pdp-quick-nav">
              <button v-if="prevProduct" type="button" class="pdp-nav-btn" :title="titleOf(prevProduct)" @click="goToProduct(prevProduct.slug)">
                ← {{ i18n.t('Prev', '上一件') }}
              </button>
              <span v-if="prevProduct && nextProduct" class="pdp-nav-divider">|</span>
              <button v-if="nextProduct" type="button" class="pdp-nav-btn" :title="titleOf(nextProduct)" @click="goToProduct(nextProduct.slug)">
                {{ i18n.t('Next', '下一件') }} →
              </button>
            </div>
            <button
              type="button"
              class="pdp-close-btn"
              :aria-label="i18n.t('Close details', '关闭详情并返回')"
              :title="i18n.t('Close details and return', '关闭详情并返回')"
              @click="handleClose"
            >
              <span class="pdp-close-icon" aria-hidden="true">✕</span>
              <span class="pdp-close-label">{{ i18n.t('Close', '关闭') }}</span>
            </button>
          </div>
        </nav>

        <!-- PDP Hero Grid: Gallery + Purchasing Info -->
        <div class="pdp-hero-grid" ref="heroGridRef">
          <!-- Left: Gallery -->
          <div class="pdp-gallery">
            <div class="pdp-main-image-wrap">
              <img
                class="pdp-main-image"
                :src="selectedImage || product.image_url"
                :alt="titleOf(product)"
                loading="eager"
              />
              <div class="pdp-image-badges">
                <span class="pdp-badge pdp-badge-tag">{{ tagOf(product) }}</span>
                <span v-if="product.featured" class="pdp-badge pdp-badge-gold">
                  ★ {{ i18n.t('Bestseller', '热销爆款') }}
                </span>
              </div>
            </div>

            <!-- Thumbnails Gallery -->
            <div v-if="galleryThumbnails.length > 1" class="pdp-thumbnails">
              <button
                v-for="(img, idx) in galleryThumbnails"
                :key="idx"
                type="button"
                class="pdp-thumb-btn"
                :class="{ active: (selectedImage || product.image_url) === img }"
                :aria-label="`View image ${idx + 1}`"
                @click="selectedImage = img"
              >
                <img :src="img" :alt="titleOf(product)" loading="lazy" />
              </button>
            </div>

            <!-- Trust Pills -->
            <div class="pdp-trust-pills">
              <div class="pdp-trust-pill">
                <span class="pill-icon">✦</span>
                <span>{{ i18n.t('100% Certified Natural', '100% 天然认证原材') }}</span>
              </div>
              <div class="pdp-trust-pill">
                <span class="pill-icon">🛡</span>
                <span>{{ i18n.t('Dermatologist Reviewed', '经皮肤科安全评审') }}</span>
              </div>
              <div class="pdp-trust-pill">
                <span class="pill-icon">🌿</span>
                <span>{{ i18n.t('Eco Luxury Packaging', '零塑料环保礼盒') }}</span>
              </div>
            </div>
          </div>

          <!-- Right: Summary & Purchasing Action Box -->
          <div class="pdp-summary">
            <div class="pdp-eyebrow-row">
              <span class="pdp-eyebrow">{{ categoryOf(product) }}</span>
              <span class="pdp-stock-badge">
                <span class="stock-dot"></span>
                {{ i18n.t('In Stock · Ready to Ship', '现货速发 · 顺丰/专线直邮') }}
              </span>
            </div>

            <h1 class="pdp-title">{{ titleOf(product) }}</h1>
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

            <p class="pdp-description">{{ descOf(product) }}</p>

            <!-- Key Highlights List -->
            <div class="pdp-key-highlights">
              <div class="pdp-highlight-item">
                <strong>{{ i18n.t('Active / Material', '核心质地/原材') }}：</strong>
                <span>{{ activeOf(product) }}</span>
              </div>
              <div class="pdp-highlight-item">
                <strong>{{ i18n.t('Skin Suitability', '适合肤质诉求') }}：</strong>
                <span>{{ skinOf(product) }}</span>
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
                  @click="selectedVariant = 'classic'"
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
                  @click="selectedVariant = 'gift'"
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
                  <button type="button" class="pdp-qty-btn" :disabled="quantity <= 1" @click="quantity = Math.max(1, quantity - 1)">−</button>
                  <span class="pdp-qty-value">{{ quantity }}</span>
                  <button type="button" class="pdp-qty-btn" @click="quantity++">+</button>
                </div>

                <button type="button" class="shop-button shop-button-dark pdp-btn-add" @click="handleAddToCart">
                  {{ i18n.t('Add to Shopping Bag', '加入购物袋') }} • {{ money(currentPriceCents * quantity) }}
                </button>
              </div>

              <button type="button" class="shop-button shop-button-gold pdp-btn-buy" @click="handleBuyNow">
                {{ i18n.t('Instant Checkout / Buy Now', '立即结算购买') }} →
              </button>

              <div class="pdp-meta-actions">
                <button type="button" class="pdp-meta-link" @click="toggleWishlist">
                  <span :style="{ color: isWishlisted ? '#e11d48' : 'inherit' }">{{ isWishlisted ? '♥' : '♡' }}</span>
                  {{ isWishlisted ? i18n.t('Saved in Wishlist', '已收藏') : i18n.t('Add to Wishlist', '收藏单品') }}
                </button>
                <span class="meta-dot">·</span>
                <button type="button" class="pdp-meta-link" @click="copyProductLink">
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
        </div>

        <!-- PDP Tabs Section (Rich Content) -->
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
                  <p class="lead-text">{{ activeOf(product) }}</p>
                  <p>{{ descOf(product) }}</p>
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
                  <p>{{ usageOf(product) }}</p>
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
                    <td>{{ titleOf(product) }} ({{ product.slug }})</td>
                  </tr>
                  <tr>
                    <th>{{ i18n.t('Category', '所属系列') }}</th>
                    <td>{{ categoryOf(product) }}</td>
                  </tr>
                  <tr>
                    <th>{{ i18n.t('Material / Ingredients', '材质与主要成分') }}</th>
                    <td>{{ activeOf(product) }}</td>
                  </tr>
                  <tr>
                    <th>{{ i18n.t('Skin Suitability', '适用肤质') }}</th>
                    <td>{{ skinOf(product) }}</td>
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

        <!-- Complete the Ritual Bundle Deal -->
        <section v-if="bundlePairProduct" class="pdp-bundle-section">
          <div class="bundle-head">
            <p class="eyebrow">{{ i18n.t('Complete The Ritual', '护肤仪式搭配') }}</p>
            <h2>{{ i18n.t('Pair Together & Save 10%', '黄金搭配组合 · 享 10% 礼遇') }}</h2>
          </div>

          <div class="bundle-card">
            <div class="bundle-items-row">
              <div class="bundle-item">
                <img :src="product.image_url" :alt="titleOf(product)" />
                <div class="bundle-item-info">
                  <strong>{{ titleOf(product) }}</strong>
                  <span>{{ money(product.price_cents) }}</span>
                </div>
              </div>

              <span class="bundle-plus">+</span>

              <div class="bundle-item">
                <img :src="bundlePairProduct.image_url" :alt="titleOf(bundlePairProduct)" />
                <div class="bundle-item-info">
                  <strong>{{ titleOf(bundlePairProduct) }}</strong>
                  <span>{{ money(bundlePairProduct.price_cents) }}</span>
                </div>
              </div>
            </div>

            <div class="bundle-action-box">
              <div class="bundle-price-wrap">
                <span class="bundle-combo-price">{{ money(bundleTotalDiscountedCents) }}</span>
                <span class="bundle-old-price">{{ money(bundleTotalRawCents) }}</span>
                <span class="bundle-save-tag">{{ i18n.t('Save 10%', '立省 10%') }}</span>
              </div>
              <button type="button" class="shop-button shop-button-dark" @click="addBundleToBag">
                {{ i18n.t('Add Ritual Duo to Bag', '一键加购整套仪式') }}
              </button>
            </div>
          </div>
        </section>

        <!-- Verified Reviews Section -->
        <section class="pdp-reviews-section" id="reviews">
          <div class="reviews-header">
            <div>
              <p class="eyebrow">{{ i18n.t('Customer Notes', '买家真实札记') }}</p>
              <h2>{{ i18n.t('Verified Experience Notes', '来自日常仪式的私人札记') }}</h2>
            </div>
            <div class="reviews-score-summary">
              <span class="big-score">4.9</span>
              <div class="big-stars-col">
                <span class="rating-stars">★★★★★</span>
                <span class="sub-score-text">120+ {{ i18n.t('Verified Purchases · 98% Recommend', '位真实购买者 · 98% 强烈推荐') }}</span>
              </div>
            </div>
          </div>

          <div class="reviews-grid">
            <article v-for="(rev, idx) in customerReviews" :key="idx" class="pdp-review-card">
              <div class="rev-card-top">
                <div class="rating-stars">★★★★★</div>
                <span class="rev-date">{{ rev.date }}</span>
              </div>
              <h4 class="rev-headline">“{{ rev.title }}”</h4>
              <p class="rev-body">{{ rev.body }}</p>
              <div class="rev-author-row">
                <div class="author-avatar">{{ rev.name.charAt(0) }}</div>
                <div class="author-info">
                  <strong>{{ rev.name }}</strong>
                  <span>{{ rev.skin }} · {{ rev.edition }}</span>
                </div>
              </div>
            </article>
          </div>
        </section>

        <!-- FAQ Section -->
        <section class="pdp-faq-section">
          <div class="faq-head">
            <p class="eyebrow">FAQ</p>
            <h2>{{ i18n.t('Frequently Asked Questions', '关于该商品的常见疑问') }}</h2>
          </div>

          <div class="faq-list">
            <div
              v-for="(faq, fIdx) in faqs"
              :key="fIdx"
              class="faq-item"
              :class="{ open: openFaq === fIdx }"
            >
              <button type="button" class="faq-question" @click="openFaq = openFaq === fIdx ? null : fIdx">
                <span>{{ i18n.lang === 'cn' ? faq.qCn : faq.qEn }}</span>
                <span class="faq-icon">{{ openFaq === fIdx ? '−' : '+' }}</span>
              </button>
              <div v-if="openFaq === fIdx" class="faq-answer">
                <p>{{ i18n.lang === 'cn' ? faq.aCn : faq.aEn }}</p>
              </div>
            </div>
          </div>
        </section>

        <!-- Related Products Recommendations -->
        <section v-if="relatedProducts.length" class="pdp-related-section">
          <div class="section-head-simple">
            <p class="eyebrow">{{ i18n.t('You May Also Like', '搭配推荐') }}</p>
            <h2>{{ i18n.t('Related Sanctuary Instruments', '猜你也会喜欢的仪式单品') }}</h2>
          </div>

          <div class="related-grid">
            <article v-for="rel in relatedProducts" :key="rel.slug" class="related-card" @click="goToProduct(rel.slug)">
              <div class="related-image-wrap">
                <img :src="rel.image_url" :alt="titleOf(rel)" loading="lazy" />
                <span class="related-tag">{{ tagOf(rel) }}</span>
              </div>
              <div class="related-info">
                <h4>{{ titleOf(rel) }}</h4>
                <span class="related-price">{{ money(rel.price_cents) }}</span>
              </div>
            </article>
          </div>
        </section>
      </div>
    </main>

    <!-- Sticky Bottom Purchasing Bar on Mobile / Scroll -->
    <transition name="fade">
      <div v-if="showStickyBar && product" class="sticky-purchase-bar" aria-label="Sticky purchase bar">
        <div class="pdp-container sticky-bar-inner">
          <div class="sticky-product-info">
            <img :src="product.image_url" :alt="titleOf(product)" />
            <div>
              <strong>{{ titleOf(product) }}</strong>
              <span class="sticky-price">{{ money(currentPriceCents) }}</span>
            </div>
          </div>
          <div class="sticky-actions">
            <button type="button" class="shop-button shop-button-dark" @click="handleAddToCart">
              {{ i18n.t('Add to Bag', '加入购物袋') }}
            </button>
            <button type="button" class="shop-button shop-button-gold" @click="handleBuyNow">
              {{ i18n.t('Buy Now', '立即购买') }}
            </button>
          </div>
        </div>
      </div>
    </transition>

    <SiteFooter />
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import SiteHeader from '../components/site/SiteHeader.vue';
import SiteFooter from '../components/site/SiteFooter.vue';
import { useCartStore } from '../stores/cart';
import { useI18n } from '../stores/i18n';
import { useUiStore } from '../stores/ui';
import { SITE } from '../config/site';
import { DEFAULT_CATALOG } from '../data/products';
import api from '../api/client';

const i18n = useI18n();
const cart = useCartStore();
const ui = useUiStore();
const route = useRoute();
const router = useRouter();

const loading = ref(true);
const product = ref(null);
const allProducts = ref(DEFAULT_CATALOG);
const selectedImage = ref('');
const selectedVariant = ref('classic');
const quantity = ref(1);
const activeTab = ref('actives');
const openFaq = ref(0);
const isWishlisted = ref(false);
const showStickyBar = ref(false);
const heroGridRef = ref(null);

const bi = (en, cn) => (i18n.lang === 'cn' ? (cn || en) : (en || cn));
const titleOf = (p) => (p ? bi(p.title_en, p.title_cn) : '');
const categoryOf = (p) => (p ? bi(p.category_en, p.category_cn) : '');
const tagOf = (p) => (p ? bi(p.tag_en, p.tag_cn) : '');
const descOf = (p) => (p ? bi(p.desc_en, p.desc_cn) : '');
const activeOf = (p) => (p ? bi(p.active_en, p.active_cn) : '');
const skinOf = (p) => (p ? bi(p.skin_en, p.skin_cn) : '');
const usageOf = (p) => (p ? bi(p.usage_en, p.usage_cn) : '');
const money = (cents) => `$${((cents || 0) / 100).toFixed(2)} USD`;

const currentPriceCents = computed(() => {
  if (!product.value) return 0;
  return selectedVariant.value === 'gift' ? product.value.price_cents + 2600 : product.value.price_cents;
});

const selectedVariantName = computed(() => {
  return selectedVariant.value === 'gift'
    ? i18n.t('Luxury Spa Gift Box (+$26)', '奢宠礼盒仪式装 (+¥180)')
    : i18n.t('Classic Ritual Edition', '经典单品装');
});

const galleryThumbnails = computed(() => {
  if (!product.value) return [];
  const list = [product.value.image_url];
  // Add secondary detail angles if applicable
  if (product.value.slug.includes('rose-quartz') || product.value.slug.includes('guasha')) {
    list.push('https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets/rose-quartz-ritual-set.webp');
  }
  if (product.value.slug.includes('brush')) {
    list.push('https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets/soft-bristle-body-brush.webp');
  }
  return [...new Set(list)];
});

const prevProduct = computed(() => {
  if (!product.value || !allProducts.value.length) return null;
  const idx = allProducts.value.findIndex((p) => p.slug === product.value.slug);
  return idx > 0 ? allProducts.value[idx - 1] : null;
});

const nextProduct = computed(() => {
  if (!product.value || !allProducts.value.length) return null;
  const idx = allProducts.value.findIndex((p) => p.slug === product.value.slug);
  return idx >= 0 && idx < allProducts.value.length - 1 ? allProducts.value[idx + 1] : null;
});

const tabs = computed(() => [
  { key: 'actives', label: i18n.t('Key Actives & Science', '核心成分与机理') },
  { key: 'ritual', label: i18n.t('How to Use & Ritual', '手法与护理仪式') },
  { key: 'results', label: i18n.t('Clinical Results (98%)', '实测功效数据') },
  { key: 'specs', label: i18n.t('Specs & Ingredients', '材质与全成分表') },
  { key: 'shipping', label: i18n.t('Shipping & Guarantees', '配送与售后保障') },
]);

const bundlePairProduct = computed(() => {
  if (!product.value || !allProducts.value.length) return null;
  if (product.value.slug.includes('brush') || product.value.category === 'body') {
    return allProducts.value.find((p) => p.slug === 'the-body-lotion') || allProducts.value[0];
  }
  return allProducts.value.find((p) => p.slug === 'the-active-serum') || allProducts.value[1];
});

const bundleTotalRawCents = computed(() => {
  if (!product.value || !bundlePairProduct.value) return 0;
  return product.value.price_cents + bundlePairProduct.value.price_cents;
});

const bundleTotalDiscountedCents = computed(() => {
  return Math.round(bundleTotalRawCents.value * 0.9);
});

const customerReviews = computed(() => [
  {
    name: i18n.lang === 'cn' ? '林宛如 (Wanru L.)' : 'Clara Beaumont',
    skin: i18n.lang === 'cn' ? '混合偏油 / 熬夜暗沉肌' : 'Sensitive / Combination (29 yrs)',
    title: i18n.lang === 'cn' ? '每天早起救急消水肿神器，下颌线明显紧致！' : 'The coolest, most luxurious crystal sculptor I have owned.',
    body: i18n.lang === 'cn'
      ? '手感极其温润，冰凉感持久。配合护肤精油刮完之后整个人神清气爽，去水肿效果立竿见影，非常推荐配合面霜或精华使用。'
      : 'The weight in hand is substantial and the cloud curves fit my cheekbones effortlessly. I use it every morning after serum — puffiness disappears in under 5 minutes!',
    date: '2026-08-18',
    edition: i18n.t('Classic Edition', '经典单品装'),
  },
  {
    name: i18n.lang === 'cn' ? '张欣 (Elena R.)' : 'Elena R.',
    skin: i18n.lang === 'cn' ? '干性偏敏 / 易水肿' : 'Dry & Prone to Tension (34 yrs)',
    title: i18n.lang === 'cn' ? '包装极其精致如诗，质感远超预期。' : 'Worth every penny. The packaging is pure poetry.',
    body: i18n.lang === 'cn'
      ? '收到礼盒装惊艳到了，烫金硬盒配丝绒袋非常有仪式感。用冷水微冰镇后按摩下颌与太阳穴，一整天的疲劳紧绷瞬间被抚平。'
      : 'Arrived in an exquisite eco box with velvet pouch. The cold stone sensation instantly relieves temple and jaw tightness after long screen hours.',
    date: '2026-08-14',
    edition: i18n.t('Luxury Spa Gift Box', '奢宠礼盒仪式装'),
  },
  {
    name: i18n.lang === 'cn' ? '陈子墨 (Marcus K.)' : 'Marcus K.',
    skin: i18n.lang === 'cn' ? '全肤质 / 追求生活品质' : 'All Skin Types (41 yrs)',
    title: i18n.lang === 'cn' ? '打磨工艺无可挑剔，触感圆润温和。' : 'Incredible craftsmanship and finish.',
    body: i18n.lang === 'cn'
      ? '整块天然宝石切割打磨，弧线非常顺滑没有丝毫毛刺。每天洗完澡后的身体与面部仪式已经离不开它。'
      : 'Smooth mirror finish without any sharp edges. A truly elevated self-care ritual tool for everyday sanctuary.',
    date: '2026-08-09',
    edition: i18n.t('Classic Edition', '经典单品装'),
  },
]);

const faqs = [
  {
    qCn: '为什么每件天然水晶玉石的纹理和色泽会有轻微不同？',
    qEn: 'Why are natural stone textures and shades slightly unique?',
    aCn: '因为每件产品均精选 100% 天然 A 级原矿宝石手工切割打磨而成。玉石内部天然生长的云雾纹理与自然色泽深浅恰是纯天然无注胶染色的真品印记，使得每一块都独一无二。',
    aEn: 'Because each piece is hand-carved from 100% natural Grade-A raw mineral gems. Natural internal crystalline veining and slight color gradients are proof of authenticity and make your tool one-of-a-kind.',
  },
  {
    qCn: '可以在使用前将玉石冷藏或温水预热吗？',
    qEn: 'Can I refrigerate or warm the stone before my ritual?',
    aCn: '完全可以！晨起可冷藏 5-10 分钟强化镇静消肿与收敛毛孔；睡前亦可用温水微温浸润，深层舒缓面部与颈部筋膜紧张。',
    aEn: 'Yes! You can chill it in the fridge for 5-10 mins for enhanced morning de-puffing, or warm it under tepid water to relax deep facial fascia tension before bedtime.',
  },
  {
    qCn: '使用后应如何清洁和消毒保养？',
    qEn: 'How do I clean and sanitize my ritual tool?',
    aCn: '每次使用后只需用温水与少量温和洁面泡沫轻轻冲洗，用柔软擦拭布擦干后放入专用丝绒袋中常温保存即可。',
    aEn: 'Simply wash with lukewarm water and a drop of gentle cleanser after each use. Gently pat dry with a soft microfiber cloth and store in the complimentary velvet pouch.',
  },
  {
    qCn: '敏感肌肤或局部有痘痘时可以使用吗？',
    qEn: 'Is it safe for sensitive skin and acne-prone areas?',
    aCn: '可以。使用时务必涂抹足量精华油以确保丝滑无摩擦拉扯；若面部有正在红肿发炎的痘痘，建议避开破损部位，在周围淋巴区域轻柔刮拭即可。',
    aEn: 'Yes. Always use generous botanical oil/serum to avoid skin drag. If you have active inflamed acne breakouts, gently glide around rather than directly over the irritated spot.',
  },
];

const relatedProducts = computed(() => {
  if (!product.value || !allProducts.value.length) return [];
  return allProducts.value
    .filter((p) => p.slug !== product.value.slug)
    .slice(0, 4);
});

function goToProduct(slug) {
  router.push(`/product/${slug}`);
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

function handleClose() {
  if (window.history.length > 1 && window.history.state?.back) {
    router.back();
  } else {
    router.push('/shop');
  }
}

function handleAddToCart() {
  if (!product.value) return;
  for (let i = 0; i < quantity.value; i++) {
    cart.add(product.value.slug);
  }
  ui.showToast(i18n.t('Added to shopping bag!', '已成功加入购物袋！'));
}

function handleBuyNow() {
  if (!product.value) return;
  for (let i = 0; i < quantity.value; i++) {
    cart.add(product.value.slug);
  }
  router.push('/cart');
}

function addBundleToBag() {
  if (!product.value || !bundlePairProduct.value) return;
  cart.add(product.value.slug);
  cart.add(bundlePairProduct.value.slug);
  ui.showToast(i18n.t('Ritual Duo added to bag with 10% combo discount!', '整套护肤仪式组合已加入购物袋！'));
}

function toggleWishlist() {
  isWishlisted.value = !isWishlisted.value;
  ui.showToast(
    isWishlisted.value
      ? i18n.t('Added to Wishlist ♥', '已收藏至心愿单 ♥')
      : i18n.t('Removed from Wishlist', '已从心愿单移除')
  );
}

function copyProductLink() {
  if (navigator.clipboard) {
    navigator.clipboard.writeText(window.location.href);
    ui.showToast(i18n.t('Product link copied to clipboard!', '商品链接已复制到剪贴板！'));
  }
}

async function loadProduct(slug) {
  loading.value = true;
  selectedImage.value = '';
  quantity.value = 1;
  selectedVariant.value = 'classic';

  try {
    const data = await api.get('/products');
    if (data?.products?.length) {
      allProducts.value = data.products;
    }
  } catch {
    allProducts.value = DEFAULT_CATALOG;
  }

  const found = allProducts.value.find((p) => p.slug === slug);
  product.value = found || null;
  loading.value = false;
}

function onScroll() {
  if (heroGridRef.value) {
    const rect = heroGridRef.value.getBoundingClientRect();
    showStickyBar.value = rect.bottom < 120;
  }
}

watch(
  () => route.params.slug,
  (newSlug) => {
    if (newSlug) loadProduct(newSlug);
  },
  { immediate: true }
);

onMounted(() => {
  window.addEventListener('scroll', onScroll, { passive: true });
});

onUnmounted(() => {
  window.removeEventListener('scroll', onScroll);
});
</script>

<style scoped>
.product-detail-page {
  background: var(--bg, #fbfaf8);
  color: var(--fg, #1a1a1a);
  min-height: 100vh;
}

.pdp-container {
  max-width: 1280px;
  margin-inline: auto;
  padding-inline: clamp(20px, 4vw, 48px);
}

.pdp-main {
  padding-top: 120px;
  padding-bottom: 96px;
}

/* Breadcrumbs */
.pdp-nav-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 36px;
  font-size: 13px;
  color: var(--muted, #666);
  gap: 16px;
}
.pdp-breadcrumbs {
  display: flex;
  gap: 8px;
  align-items: center;
  flex-wrap: wrap;
}
.pdp-bc-sep {
  opacity: 0.5;
}
.pdp-bc-current {
  color: var(--fg, #111);
  font-weight: 500;
}
.pdp-nav-actions {
  display: flex;
  gap: 16px;
  align-items: center;
  flex-shrink: 0;
}
.pdp-quick-nav {
  display: flex;
  gap: 12px;
  align-items: center;
}
.pdp-nav-divider {
  opacity: 0.3;
}
.pdp-nav-btn {
  background: transparent;
  border: 0;
  font-size: 13px;
  color: var(--muted, #666);
  cursor: pointer;
  padding: 0;
}
.pdp-nav-btn:hover {
  color: var(--fg, #111);
  text-decoration: underline;
}
.pdp-close-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px 6px 10px;
  background: rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(0, 0, 0, 0.1);
  border-radius: 999px;
  color: var(--fg, #1a1a1a);
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s cubic-bezier(0.16, 1, 0.3, 1);
  line-height: 1;
}
.pdp-close-btn:hover {
  background: var(--fg, #1a1a1a);
  color: #fff;
  border-color: var(--fg, #1a1a1a);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
}
.pdp-close-icon {
  font-size: 12px;
  font-weight: 700;
  display: inline-block;
  line-height: 1;
}
.pdp-close-label {
  letter-spacing: 0.02em;
}

/* Hero Grid */
.pdp-hero-grid {
  display: grid;
  grid-template-columns: 1.15fr 1fr;
  gap: clamp(36px, 6vw, 72px);
  align-items: start;
}

/* Left Gallery */
.pdp-gallery {
  position: sticky;
  top: 100px;
}
.pdp-main-image-wrap {
  position: relative;
  border-radius: 6px;
  overflow: hidden;
  background: #fff;
  border: 1px solid var(--border, #eee);
  aspect-ratio: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}
.pdp-main-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}
.pdp-main-image-wrap:hover .pdp-main-image {
  transform: scale(1.03);
}

.pdp-image-badges {
  position: absolute;
  top: 16px;
  left: 16px;
  display: flex;
  gap: 8px;
}
.pdp-badge {
  padding: 6px 12px;
  border-radius: 2px;
  font: 500 11px/1 var(--font-mono, monospace);
  letter-spacing: 0.06em;
  text-transform: uppercase;
}
.pdp-badge-tag {
  background: rgba(255, 255, 255, 0.9);
  color: #111;
  border: 1px solid rgba(0,0,0,0.08);
}
.pdp-badge-gold {
  background: #2D4C3A;
  color: #fff;
}

.pdp-thumbnails {
  display: flex;
  gap: 12px;
  margin-top: 16px;
}
.pdp-thumb-btn {
  width: 76px;
  height: 76px;
  border-radius: 4px;
  border: 2px solid transparent;
  padding: 0;
  overflow: hidden;
  background: #fff;
  cursor: pointer;
  transition: border-color 0.2s ease;
}
.pdp-thumb-btn img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.pdp-thumb-btn.active {
  border-color: #2D4C3A;
}

.pdp-trust-pills {
  display: flex;
  gap: 14px;
  margin-top: 24px;
  flex-wrap: wrap;
}
.pdp-trust-pill {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  background: #fff;
  border: 1px solid var(--border, #eee);
  border-radius: 4px;
  font-size: 12px;
  color: var(--muted, #555);
}
.pill-icon {
  color: #2D4C3A;
}

/* Right Summary */
.pdp-eyebrow-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.pdp-eyebrow {
  font: 600 11px/1 var(--font-mono, monospace);
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: #2D4C3A;
}
.pdp-stock-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #15803d;
}
.stock-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #22c55e;
}

.pdp-title {
  font-family: var(--font-display, Georgia, serif);
  font-size: clamp(28px, 4vw, 42px);
  line-height: 1.1;
  margin: 0 0 6px;
}
.pdp-sub-en-title {
  font: 500 14px/1 var(--font-mono, monospace);
  color: var(--muted, #777);
  margin-bottom: 14px;
}

.pdp-rating-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 20px;
  font-size: 13px;
}
.rating-stars {
  color: #f59e0b;
  letter-spacing: 2px;
}
.pdp-rating-jump {
  color: #2D4C3A;
  text-decoration: underline;
  margin-left: 8px;
}

.pdp-price-row {
  display: flex;
  align-items: baseline;
  gap: 14px;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--border, #eee);
  flex-wrap: wrap;
}
.pdp-current-price {
  font-size: 30px;
  font-weight: 600;
  font-family: var(--font-mono, monospace);
}
.pdp-original-price {
  font-size: 18px;
  color: #999;
  text-decoration: line-through;
  font-family: var(--font-mono, monospace);
}
.pdp-shipping-hint {
  font-size: 13px;
  color: #15803d;
  font-weight: 500;
}

.pdp-description {
  font-size: 15px;
  line-height: 1.65;
  color: var(--muted, #444);
  margin-bottom: 24px;
}

.pdp-key-highlights {
  background: #fff;
  border: 1px solid var(--border, #eee);
  border-radius: 6px;
  padding: 18px 20px;
  margin-bottom: 28px;
  display: grid;
  gap: 10px;
  font-size: 13px;
}
.pdp-highlight-item strong {
  color: #111;
}

/* Variant Selector */
.pdp-variant-block {
  margin-bottom: 28px;
}
.pdp-variant-label {
  display: block;
  font-size: 13px;
  font-weight: 500;
  margin-bottom: 12px;
}
.selected-variant-name {
  color: #2D4C3A;
  margin-left: 6px;
}
.pdp-variant-options {
  display: grid;
  gap: 12px;
}
.variant-btn {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 18px;
  background: #fff;
  border: 1px solid var(--border, #ddd);
  border-radius: 6px;
  text-align: left;
  cursor: pointer;
  transition: all 0.2s ease;
}
.variant-btn:hover {
  border-color: #2D4C3A;
}
.variant-btn.active {
  border-color: #2D4C3A;
  background: #f4f7f5;
  box-shadow: inset 0 0 0 1px #2D4C3A;
}
.variant-title {
  display: block;
  font-weight: 600;
  font-size: 14px;
  color: #111;
}
.variant-title-badge {
  background: #2D4C3A;
  color: #fff;
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 2px;
  margin-left: 6px;
}
.variant-desc {
  display: block;
  font-size: 12px;
  color: #666;
  margin-top: 2px;
}
.variant-price {
  font: 600 14px/1 var(--font-mono, monospace);
  color: #111;
}

/* Actions Block */
.pdp-qty-row {
  display: grid;
  grid-template-columns: 110px 1fr;
  gap: 12px;
  margin-bottom: 12px;
}
.pdp-qty-selector {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border: 1px solid var(--border, #ccc);
  border-radius: 4px;
  background: #fff;
  padding: 4px;
}
.pdp-qty-btn {
  width: 32px;
  height: 38px;
  background: transparent;
  border: 0;
  font-size: 18px;
  cursor: pointer;
  color: #111;
}
.pdp-qty-btn:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}
.pdp-qty-value {
  font-family: var(--font-mono, monospace);
  font-weight: 600;
}
.pdp-btn-add {
  width: 100%;
  min-height: 48px;
  font-size: 14px;
}
.pdp-btn-buy {
  width: 100%;
  min-height: 46px;
  margin-bottom: 16px;
}

.pdp-meta-actions {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 12px;
  font-size: 13px;
  color: var(--muted, #666);
  margin-bottom: 28px;
}
.pdp-meta-link {
  background: transparent;
  border: 0;
  color: inherit;
  cursor: pointer;
  padding: 0;
  display: inline-flex;
  align-items: center;
  gap: 4px;
}
.pdp-meta-link:hover {
  color: #111;
}

/* Guarantee Box */
.pdp-guarantee-card {
  background: #fff;
  border: 1px solid var(--border, #eee);
  border-radius: 6px;
  padding: 20px;
  display: grid;
  gap: 14px;
}
.pdp-guarantee-item strong {
  display: block;
  font-size: 13px;
  margin-bottom: 2px;
}
.pdp-guarantee-item span {
  font-size: 12px;
  color: #666;
  line-height: 1.4;
}

/* Tabs Section */
.pdp-tabs-section {
  margin-top: 80px;
  padding-top: 48px;
  border-top: 1px solid var(--border, #eee);
}
.pdp-tabs-header {
  display: flex;
  gap: 24px;
  border-bottom: 1px solid var(--border, #eee);
  overflow-x: auto;
  padding-bottom: 1px;
}
.pdp-tab-btn {
  background: transparent;
  border: 0;
  border-bottom: 2px solid transparent;
  padding: 12px 4px 16px;
  font-size: 15px;
  font-weight: 500;
  color: #777;
  cursor: pointer;
  white-space: nowrap;
}
.pdp-tab-btn.active {
  color: #111;
  border-bottom-color: #2D4C3A;
  font-weight: 600;
}
.pdp-tab-content {
  padding-top: 36px;
}
.tab-content-grid {
  display: grid;
  grid-template-columns: 1.3fr 0.8fr;
  gap: 48px;
}
.tab-copy h3 {
  font-size: 24px;
  margin-bottom: 12px;
}
.lead-text {
  font-size: 16px;
  color: #2D4C3A;
  font-weight: 500;
  margin-bottom: 14px;
}
.tab-feature-list {
  list-style: none;
  padding: 0;
  margin-top: 20px;
  display: grid;
  gap: 12px;
  font-size: 14px;
}
.tab-visual-card {
  background: #fff;
  border: 1px solid var(--border, #eee);
  border-radius: 6px;
  padding: 32px;
  display: grid;
  gap: 28px;
}
.tab-visual-stat strong {
  font: 400 48px/1 var(--font-display, Georgia);
  color: #2D4C3A;
}
.tab-visual-stat span {
  font-size: 28px;
}
.tab-visual-stat p {
  font-size: 13px;
  color: #666;
  margin-top: 6px;
}

.ritual-steps-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}
.ritual-step-card {
  background: #fff;
  border: 1px solid var(--border, #eee);
  border-radius: 6px;
  padding: 28px;
}
.step-badge {
  font: 600 11px/1 var(--font-mono, monospace);
  color: #2D4C3A;
  letter-spacing: 0.1em;
  display: block;
  margin-bottom: 12px;
}
.ritual-step-card h4 {
  font-size: 18px;
  margin-bottom: 8px;
}
.ritual-step-card p {
  font-size: 13px;
  color: #666;
  line-height: 1.6;
}

.results-stats-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}
.result-block {
  background: #fff;
  border: 1px solid var(--border, #eee);
  border-radius: 6px;
  padding: 32px 24px;
  text-align: center;
}
.result-number {
  font: 400 54px/1 var(--font-display, Georgia);
  color: #2D4C3A;
  display: block;
  margin-bottom: 12px;
}
.result-label {
  font-size: 14px;
  color: #555;
  line-height: 1.5;
}

.pdp-specs-table {
  width: 100%;
  border-collapse: collapse;
  background: #fff;
  border: 1px solid var(--border, #eee);
  border-radius: 6px;
  overflow: hidden;
}
.pdp-specs-table th, .pdp-specs-table td {
  padding: 14px 20px;
  border-bottom: 1px solid var(--border, #eee);
  font-size: 14px;
  text-align: left;
}
.pdp-specs-table th {
  width: 220px;
  background: #faf9f6;
  color: #555;
  font-weight: 500;
}

.shipping-info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}
.ship-card {
  background: #fff;
  border: 1px solid var(--border, #eee);
  border-radius: 6px;
  padding: 28px;
}
.ship-card h4 {
  font-size: 17px;
  margin-bottom: 8px;
}
.ship-card p {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

/* Bundle Section */
.pdp-bundle-section {
  margin-top: 80px;
  padding: 48px;
  background: #f4f7f5;
  border: 1px solid #d4dfd8;
  border-radius: 8px;
}
.bundle-head h2 {
  font-size: 28px;
  margin-top: 4px;
  margin-bottom: 24px;
}
.bundle-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 32px;
  background: #fff;
  padding: 28px;
  border-radius: 6px;
  border: 1px solid #e0e9e3;
  flex-wrap: wrap;
}
.bundle-items-row {
  display: flex;
  align-items: center;
  gap: 20px;
}
.bundle-item {
  display: flex;
  align-items: center;
  gap: 14px;
}
.bundle-item img {
  width: 72px;
  height: 72px;
  object-fit: cover;
  border-radius: 4px;
  border: 1px solid #eee;
}
.bundle-item-info strong {
  display: block;
  font-size: 15px;
}
.bundle-item-info span {
  font-size: 13px;
  color: #666;
}
.bundle-plus {
  font-size: 24px;
  color: #999;
}
.bundle-action-box {
  display: flex;
  align-items: center;
  gap: 20px;
}
.bundle-combo-price {
  font-size: 24px;
  font-weight: 600;
  font-family: var(--font-mono, monospace);
}
.bundle-old-price {
  font-size: 15px;
  color: #999;
  text-decoration: line-through;
  margin-left: 8px;
}
.bundle-save-tag {
  background: #15803d;
  color: #fff;
  font-size: 11px;
  padding: 3px 8px;
  border-radius: 2px;
  margin-left: 8px;
}

/* Reviews Section */
.pdp-reviews-section {
  margin-top: 80px;
}
.reviews-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 36px;
  flex-wrap: wrap;
  gap: 20px;
}
.reviews-header h2 {
  font-size: 32px;
  margin-top: 4px;
}
.reviews-score-summary {
  display: flex;
  align-items: center;
  gap: 16px;
}
.big-score {
  font: 400 48px/1 var(--font-display, Georgia);
  color: #111;
}
.big-stars-col {
  display: flex;
  flex-direction: column;
}
.sub-score-text {
  font-size: 12px;
  color: #666;
}

.reviews-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}
.pdp-review-card {
  background: #fff;
  border: 1px solid var(--border, #eee);
  border-radius: 6px;
  padding: 28px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}
.rev-card-top {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}
.rev-date {
  font-size: 12px;
  color: #999;
}
.rev-headline {
  font-size: 16px;
  margin-bottom: 10px;
}
.rev-body {
  font-size: 13px;
  color: #555;
  line-height: 1.6;
  margin-bottom: 20px;
  flex: 1;
}
.rev-author-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-top: 14px;
  border-top: 1px solid #f0f0f0;
}
.author-avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: #2D4C3A;
  color: #fff;
  display: grid;
  place-items: center;
  font-weight: 600;
  font-size: 14px;
}
.author-info strong {
  display: block;
  font-size: 13px;
}
.author-info span {
  font-size: 11px;
  color: #888;
}

/* FAQ Section */
.pdp-faq-section {
  margin-top: 80px;
  max-width: 860px;
  margin-inline: auto;
}
.faq-head {
  text-align: center;
  margin-bottom: 36px;
}
.faq-head h2 {
  font-size: 30px;
  margin-top: 4px;
}
.faq-list {
  display: grid;
  gap: 12px;
}
.faq-item {
  background: #fff;
  border: 1px solid var(--border, #eee);
  border-radius: 6px;
  overflow: hidden;
}
.faq-question {
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18px 24px;
  background: transparent;
  border: 0;
  text-align: left;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
}
.faq-icon {
  font-size: 20px;
  color: #2D4C3A;
}
.faq-answer {
  padding: 0 24px 20px;
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

/* Related Grid */
.pdp-related-section {
  margin-top: 80px;
}
.section-head-simple {
  margin-bottom: 32px;
}
.section-head-simple h2 {
  font-size: 28px;
  margin-top: 4px;
}
.related-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}
.related-card {
  background: #fff;
  border: 1px solid var(--border, #eee);
  border-radius: 6px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.related-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(0,0,0,0.06);
}
.related-image-wrap {
  position: relative;
  aspect-ratio: 1;
  background: #fafafa;
}
.related-image-wrap img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.related-tag {
  position: absolute;
  bottom: 10px;
  left: 10px;
  background: rgba(255,255,255,0.9);
  padding: 4px 8px;
  font: 500 10px/1 var(--font-mono, monospace);
  border-radius: 2px;
}
.related-info {
  padding: 16px;
}
.related-info h4 {
  font-size: 15px;
  margin: 0 0 6px;
}
.related-price {
  font: 600 13px/1 var(--font-mono, monospace);
}

/* Sticky Bottom Bar */
.sticky-purchase-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 90;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(12px);
  border-top: 1px solid rgba(0,0,0,0.08);
  box-shadow: 0 -8px 24px rgba(0,0,0,0.06);
  padding: 12px 0;
}
.sticky-bar-inner {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
}
.sticky-product-info {
  display: flex;
  align-items: center;
  gap: 14px;
}
.sticky-product-info img {
  width: 48px;
  height: 48px;
  border-radius: 4px;
  object-fit: cover;
  border: 1px solid #eee;
}
.sticky-product-info strong {
  display: block;
  font-size: 14px;
}
.sticky-price {
  font: 600 13px/1 var(--font-mono, monospace);
  color: #2D4C3A;
}
.sticky-actions {
  display: flex;
  gap: 12px;
}

/* Skeletons */
.skeleton-box {
  background: linear-gradient(90deg, #eee 25%, #f5f5f5 50%, #eee 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}
@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

/* Responsive */
@media (max-width: 990px) {
  .pdp-hero-grid, .tab-content-grid {
    grid-template-columns: 1fr;
  }
  .pdp-gallery {
    position: static;
  }
  .ritual-steps-grid, .results-stats-row, .reviews-grid {
    grid-template-columns: 1fr;
  }
  .related-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
@media (max-width: 600px) {
  .pdp-nav-bar {
    flex-direction: row;
    align-items: center;
  }
  .pdp-close-label {
    display: none;
  }
  .pdp-close-btn {
    padding: 6px;
    border-radius: 50%;
    width: 28px;
    height: 28px;
    justify-content: center;
  }
  .pdp-qty-row {
    grid-template-columns: 1fr;
  }
  .bundle-card {
    flex-direction: column;
    align-items: stretch;
  }
  .sticky-product-info {
    display: none;
  }
  .sticky-actions {
    width: 100%;
    justify-content: space-between;
  }
  .sticky-actions button {
    flex: 1;
  }
}
</style>
