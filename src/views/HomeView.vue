<template>
  <div class="muse-bath-root" ref="pageRoot">
    <SiteHeader />

    <main id="content">
      <!-- ===== Hero ===== -->
      <section class="hero" data-od-id="hero">
        <img class="hero-media" :src="`${R2}/bath-asset-1.png`" :alt="i18n.t('Morning light and steam on handcrafted wooden bath brush', '晨光与蒸汽中的手工木质沐浴刷')" />
        <div class="container hero-content">
          <span class="pill">{{ i18n.t('Handcrafted Bathware & Botanical Skincare', '手工沐浴器具与纯素植萃') }}</span>
          <h1 data-od-id="hero-title">{{ i18n.t('Skin & Water as Daily Ritual.', '让水与肌肤，成为日常仪式。') }}</h1>
          <p class="lead">{{ i18n.t('From active botanical skincare to handcrafted bathware — formulated, tested, and delivered for keepable daily sanctuaries.', '从活性植萃配方到手工沐浴器具，自主研发、检测并配送至全球，让每一次相遇都值得长期坚持。') }}</p>
          
          <div class="hero-cta">
            <router-link to="/shop" class="btn btn-primary" data-od-id="hero-shop-btn">
              {{ i18n.t('Shop the Collection', '浏览产品系列') }}
            </router-link>
            <a class="btn btn-secondary" data-od-id="hero-matrix-cta" href="#matrix">
              {{ i18n.t('Explore 10 Bath Tools', '探索十件浴具') }}
            </a>
            <a class="btn btn-ghost btn-arrow" href="#contact">
              {{ i18n.t('Free Skin Consultation', '免费肌肤咨询') }}
            </a>
          </div>

          <p class="hero-trust">
            <b>17+</b> {{ i18n.t('Years R&D', '年研发经验') }} &nbsp;·&nbsp;
            <b>100%</b> {{ i18n.t('Vegan Formulas', '纯素配方') }} &nbsp;·&nbsp;
            <b>20+</b> {{ i18n.t('Countries Served', '个国家与地区') }}
          </p>
        </div>
        <span class="scroll-mark">{{ i18n.t('SCROLL DOWN', '向下探索') }}</span>
      </section>

      <!-- ===== Craft Ribbon ===== -->
      <section class="ribbon" data-od-id="craft-ribbon">
        <div class="container ribbon-track">
          <span><i>01</i> {{ i18n.t('FSC Certified Wood', 'FSC 认证木材') }}</span>
          <span><i>02</i> {{ i18n.t('Small Batch Handcraft', '小批量手工制作') }}</span>
          <span><i>03</i> {{ i18n.t('100% Vegan Skincare', '100% 纯素配方') }}</span>
          <span><i>04</i> {{ i18n.t('ISO 9001 & 14001', '国际双重认证') }}</span>
          <span><i>05</i> {{ i18n.t('Zero Plastic Packaging', '无塑料包装') }}</span>
        </div>
      </section>

      <!-- ===== Stats / Atelier Principles ===== -->
      <section class="stats" data-od-id="atelier-stats">
        <div class="grid-4">
          <article class="stat">
            <div class="stat-num num">17<em>+</em></div>
            <p class="stat-label">{{ i18n.t('Years of formulation & craft laboratory experience', '年配方研发与工坊器具经验') }}</p>
          </article>
          <article class="stat">
            <div class="stat-num num">50<em>+</em></div>
            <p class="stat-label">{{ i18n.t('Clinically proven plant actives & natural materials', '项临床验证植物活性与天然材质') }}</p>
          </article>
          <article class="stat">
            <div class="stat-num num">100<em>%</em></div>
            <p class="stat-label">{{ i18n.t('Sustainable, cruelty-free and skin barrier safe', '可持续、零残忍与皮脂膜友好') }}</p>
          </article>
          <article class="stat">
            <div class="stat-num num">20<em>+</em></div>
            <p class="stat-label">{{ i18n.t('Countries exported with tracked express delivery', '个国家地区支持全程追踪配送') }}</p>
          </article>
        </div>
      </section>

      <!-- ===== Product Categories / Collections ===== -->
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

      <!-- ===== 10-Piece Bath Tool Matrix ===== -->
      <section class="section" id="matrix" data-od-id="bath-tool-matrix">
        <div class="container">
          <div class="section-head">
            <div>
              <p class="eyebrow">{{ i18n.t('10-Piece Bath Matrix', '十件浴具矩阵') }}</p>
              <h2 data-od-id="matrix-title">{{ i18n.t('Ten Tools, Full Response to Body.', '十件器具，完整回应身体。') }}</h2>
            </div>
            <div class="matrix-head-right">
              <p class="lead">{{ i18n.t('From circulation arousal and gentle polish to fascia release and post-bath care — each tool functions in solitude yet pairs in harmony.', '从唤醒循环、温和去角质，到舒缓筋膜与浴后整理；每件工具各司其职，也能自然组合。') }}</p>
              <div class="matrix-bag-hint">
                <button type="button" class="btn btn-secondary btn-sm" @click="drawerOpen = true">
                  {{ i18n.t('View Selection Bag', '打开私人选品单') }} ({{ selectedIds.length }})
                </button>
                <router-link to="/shop" class="btn btn-primary btn-sm">
                  {{ i18n.t('Shop All in Store', '在商店选购') }}
                </router-link>
              </div>
            </div>
          </div>

          <div class="matrix-grid">
            <article
              v-for="tool in bathTools"
              :key="tool.id"
              class="product-card"
              :data-od-id="tool.id"
              :aria-pressed="isSelected(tool.id)"
              role="button"
              tabindex="0"
              @click="toggleSelection(tool.id)"
              @keydown.enter.prevent="toggleSelection(tool.id)"
              @keydown.space.prevent="toggleSelection(tool.id)"
            >
              <span class="product-index meta">{{ tool.index }}</span>
              <div class="product-visual">
                <img :src="tool.img" :alt="i18n.lang === 'cn' ? tool.nameCn : tool.nameEn" loading="lazy" />
              </div>
              <div class="product-info">
                <div class="product-info-top">
                  <h3>{{ i18n.lang === 'cn' ? tool.nameCn : tool.nameEn }}</h3>
                  <span v-if="tool.price" class="product-price">{{ tool.price }}</span>
                </div>
                <p class="meta">{{ i18n.lang === 'cn' ? tool.metaCn : tool.metaEn }}</p>
              </div>
            </article>
          </div>
        </div>
      </section>

      <!-- ===== Featured Skincare & Bath Products Bento ===== -->
      <section class="section featured-products-section" id="featured">
        <div class="container">
          <div class="section-head">
            <div>
              <p class="eyebrow">{{ i18n.t('Bestsellers & Cult Formulas', '明星单品系列') }}</p>
              <h2>{{ i18n.t('The Formulas Everyone Re-buys.', '那些被反复回购的明星配方。') }}</h2>
            </div>
            <div class="featured-head-side">
              <p class="lead">{{ i18n.t('Clinical botanical actives crafted for barrier comfort, fast absorption and visible glow.', '以植物为本、经临床验证的护肤配方，温和强化屏障，赋予肌肤自然水润光泽。') }}</p>
              <router-link to="/shop" class="btn btn-secondary btn-sm">
                {{ i18n.t('Explore Full Catalog →', '浏览全部产品 →') }}
              </router-link>
            </div>
          </div>

          <div class="product-bento-grid">
            <article
              v-for="p in featuredProducts"
              :key="p.slug"
              class="bento-product-card"
            >
              <div class="bento-photo-wrap">
                <img :src="p.image_url" :alt="titleOf(p)" loading="lazy" />
                <span class="bento-tag">{{ ritualTagOf(p) }}</span>
              </div>
              <div class="bento-body">
                <div class="bento-title-row">
                  <h3>{{ titleOf(p) }}</h3>
                  <span class="bento-price">{{ money(p.price_cents) }}</span>
                </div>
                <p class="bento-desc">{{ descOf(p) }}</p>
                <div class="bento-actions">
                  <button type="button" class="btn btn-primary btn-sm" @click="addToCart(p)">
                    {{ i18n.t('Add to Bag', '加入购物袋') }}
                  </button>
                  <router-link :to="`/product/${p.slug}`" class="btn btn-ghost btn-sm">
                    {{ i18n.t('Details', '查看详情') }} ↗
                  </router-link>
                </div>
              </div>
            </article>
          </div>

          <div class="center-cta-wrap">
            <router-link to="/shop" class="btn btn-primary btn-lg">
              {{ i18n.t('Shop All Products', '查看全部产品系列') }}
            </router-link>
          </div>
        </div>
      </section>

      <!-- ===== Routine Builder ===== -->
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
                <button class="btn btn-primary" type="button" @click="addRoutineToBag">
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

      <!-- ===== Story & Provenance ===== -->
      <section id="story" data-od-id="artisan-story">
        <div class="story-grid">
          <div class="story-image">
            <img :src="`${R2}/bath-asset-3.png`" :alt="i18n.t('Artisan assembling natural fiber brush on cedar workbench', '工匠在雪松工作台上手工装配天然纤维浴刷')" />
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

      <!-- ===== Customer Reviews ===== -->
      <section class="section reviews" data-od-id="customer-reviews">
        <div class="container">
          <div class="section-head">
            <div>
              <p class="eyebrow">{{ i18n.t('Private Notes · Field Feedback', '体验札记 · 私人札记') }}</p>
              <h2>{{ i18n.t('Private Notes from Daily Rituals.', '来自日常仪式的私人札记。') }}</h2>
            </div>
            <p class="lead">{{ i18n.t('Authentic reflections from ritual seekers enjoying slow, unhurried body care in their private sanctuaries.', '来自真实体验者的安静回响，记录每一次水、木与身体温润相遇的时刻。') }}</p>
          </div>

          <div class="review-grid">
            <article class="review">
              <p class="quote">“{{ i18n.t('It never hurried me to do more. It simply made me want to take bath time a little slower. The Active Serum changed my skin.', '它没有催促我做更多，只是让我愿意把洗澡这件事做得更慢一些。活性精华真正改变了我的肤质。') }}”</p>
              <div class="review-author">
                <span class="verified">{{ i18n.t('Verified Experience', '已验证体验') }}</span>
                <strong>{{ i18n.t('Seeker A · Shanghai', '体验者 A · 上海') }}</strong>
                <span>{{ i18n.t('Ritual: Ten-Piece Bath Suite & Active Serum', '体验：十件浴具套装 · 活力精华液') }}</span>
              </div>
            </article>

            <article class="review">
              <p class="quote">“{{ i18n.t('The weight of the copper comb feels sublime. In steamy air, it never slips. Two months later, the patina is gorgeous.', '铜梳的重量恰好，水汽里也握得稳。两个月后，表面更好看了。') }}”</p>
              <div class="review-author">
                <span class="verified">{{ i18n.t('Verified Experience', '已验证体验') }}</span>
                <strong>{{ i18n.t('Seeker B · Hangzhou', '体验者 B · 杭州') }}</strong>
                <span>{{ i18n.t('Ritual: Forged Copper Comb & Luxury Cream', '体验：铜制按摩梳 · 奢华面霜') }}</span>
              </div>
            </article>

            <article class="review">
              <p class="quote">“{{ i18n.t('The linen and cedar feel deeply quiet. The bathroom finally feels like the sanctuary I always wanted.', '亚麻与木头的触感很安静，浴室终于像我想要的空间。') }}”</p>
              <div class="review-author">
                <span class="verified">{{ i18n.t('Verified Experience', '已验证体验') }}</span>
                <strong>{{ i18n.t('Seeker C · Shenzhen', '体验者 C · 深圳') }}</strong>
                <span>{{ i18n.t('Ritual: Nighttime Calming Trio', '体验：夜间舒缓组合 · 温和洁面') }}</span>
              </div>
            </article>
          </div>
        </div>
      </section>

      <!-- ===== Closing CTA ===== -->
      <section class="section cta-strip" data-od-id="cta-strip">
        <div class="container">
          <h2>{{ i18n.t('Save a Quiet Moment for Daily Life.', '为日常留一段缓慢。') }}</h2>
          <p class="lead">{{ i18n.t('Start with a single well-crafted instrument or botanical formula and establish your enduring sanctuary of water and body.', '从一件真正称手的浴具或一瓶植萃配方开始，建立属于你的水与身体仪式。') }}</p>
          <div class="cta-btns">
            <router-link to="/shop" class="btn btn-primary btn-lg" data-od-id="closing-shop-cta">
              {{ i18n.t('Explore the Collection', '浏览全线产品') }}
            </router-link>
            <a class="btn btn-secondary btn-lg" data-od-id="closing-cta" href="#matrix">
              {{ i18n.t('Select First Bath Tool', '挑选第一件浴具') }}
            </a>
          </div>
        </div>
      </section>

      <!-- ===== Consultation / Contact ===== -->
      <section class="section inquiry-section" id="contact">
        <div class="container">
          <div class="inquiry-grid">
            <div class="inquiry-card">
              <p class="eyebrow">{{ i18n.t('Private Consultation', '私人定制咨询') }}</p>
              <h3>{{ i18n.t('Tell us about your skin & sanctuary', '告诉我们你的肤质与护理偏好') }}</h3>
              <p class="lead-sm">{{ i18n.t('Share your inquiries and our care team will reply within 24 hours with tailored routine suggestions.', '描述你的需求与偏好，我们的护理与器具团队将在 24 小时内回复建议。') }}</p>

              <form @submit.prevent="submitContact" class="inquiry-form">
                <div class="form-row">
                  <div class="form-field">
                    <label>{{ i18n.t('Your Name *', '你的姓名 *') }}</label>
                    <input v-model="contact.name" type="text" required :placeholder="i18n.t('e.g. Alex', '例如：陈先生 / Alex')" />
                  </div>
                  <div class="form-field">
                    <label>Email *</label>
                    <input v-model="contact.email" type="email" required :placeholder="i18n.t('your@email.com', 'your@email.com')" />
                  </div>
                </div>

                <div class="form-field">
                  <label>{{ i18n.t('Topic of Inquiry', '咨询主题') }}</label>
                  <select v-model="contact.interest">
                    <option value="">{{ i18n.t('Choose a topic', '选择主题') }}</option>
                    <option value="routine">{{ i18n.t('Building Routine & Product Matching', '搭配护肤与沐浴方案') }}</option>
                    <option value="tools">{{ i18n.t('Bathware Tools & Care', '器具选配与养护') }}</option>
                    <option value="order">{{ i18n.t('Order & Global Delivery', '订单与全球物流') }}</option>
                    <option value="wholesale">{{ i18n.t('Spa / Hotel / Wholesale Project', '水疗 / 酒店 / 批发合作') }}</option>
                  </select>
                </div>

                <div class="form-field">
                  <label>{{ i18n.t('Message *', '留言内容 *') }}</label>
                  <textarea v-model="contact.message" rows="3" required :placeholder="i18n.t('Describe your skin, sanctuary space or requirements…', '描述你的空间、偏好或需求…')"></textarea>
                </div>

                <div v-if="contactError" class="form-error">{{ contactError }}</div>
                <button class="btn btn-primary" type="submit" :disabled="sending" style="width: 100%">
                  {{ sending ? i18n.t('Sending…', '发送中…') : i18n.t('Send Message', '发送咨询留言') }}
                </button>

                <div v-if="contactSuccess" class="form-success">
                  {{ i18n.t('Your message has been received. The team will be in touch soon.', '已收到你的留言，护理团队会尽快联系你。') }}
                </div>
              </form>
            </div>

            <aside class="inquiry-info-box">
              <p class="eyebrow">{{ i18n.t('Direct Connect', '即时联系') }}</p>
              <h3>{{ i18n.t('Prefer to talk directly?', '想直接沟通？') }}</h3>
              <p class="lead-sm">{{ i18n.t('Reach our atelier care desk on any channel.', '任一渠道联系我们，回复迅速。') }}</p>

              <div class="info-item">
                <span class="info-label">Email</span>
                <a :href="'mailto:' + SITE.email" class="info-val">{{ SITE.email }}</a>
              </div>

              <div v-if="SITE.whatsappLink" class="info-item">
                <span class="info-label">WhatsApp</span>
                <a :href="SITE.whatsappLink" target="_blank" rel="noopener" class="info-val btn-wa-link">
                  {{ i18n.t('Chat with care desk', '立即在线沟通') }} ↗
                </a>
              </div>

              <div class="info-item">
                <span class="info-label">{{ i18n.t('Location', '工坊地点') }}</span>
                <span class="info-val">{{ i18n.t('Kyoto North Atelier · Dispatch Worldwide', '京都以北工坊 · 全球配送') }}</span>
              </div>
            </aside>
          </div>
        </div>
      </section>
    </main>

    <!-- ===== Selection Drawer ===== -->
    <aside class="selection-drawer" data-od-id="selection-drawer" :aria-hidden="!drawerOpen" :aria-label="i18n.t('Private Selection Bag', '私人选品单')">
      <button class="drawer-backdrop" type="button" :aria-label="i18n.t('Close Selection Bag', '关闭私人选品单')" @click="drawerOpen = false"></button>
      <div class="drawer-panel" role="dialog" aria-modal="true" aria-labelledby="drawer-title">
        <div class="drawer-head">
          <div>
            <p class="eyebrow">{{ i18n.t('Private Selection', '私人选品单') }}</p>
            <h2 id="drawer-title">{{ i18n.t('Your Bathware Suite.', '你的沐浴器具。') }}</h2>
          </div>
          <button class="drawer-close" data-od-id="drawer-close" type="button" :aria-label="i18n.t('Close Selection Bag', '关闭私人选品单')" @click="drawerOpen = false">×</button>
        </div>

        <ul v-if="selectedList.length" class="selection-list" data-od-id="selection-list">
          <li v-for="(item, idx) in selectedList" :key="item.id">
            <span class="item-num">{{ String(idx + 1).padStart(2, '0') }}</span>
            <div class="item-detail">
              <strong>{{ i18n.lang === 'cn' ? item.nameCn : item.nameEn }}</strong>
              <span class="item-meta">{{ i18n.lang === 'cn' ? item.metaCn : item.metaEn }}</span>
            </div>
            <button class="selection-remove" type="button" @click="toggleSelection(item.id)">
              {{ i18n.t('Remove', '移除') }}
            </button>
          </li>
        </ul>

        <div v-else class="empty-selection">
          <p>{{ i18n.t('No bath tools selected yet. Pick items from the 10-piece matrix to build your suite.', '尚未选择器具。你可以从十件浴具矩阵中建立自己的组合。') }}</p>
        </div>

        <div v-if="selectedList.length" class="drawer-actions">
          <button class="btn btn-primary" type="button" style="width: 100%" @click="addAllSelectedToCart">
            {{ i18n.t('Add Selected to Shopping Bag', '将已选器具加入购物袋') }}
          </button>
          <router-link to="/shop" class="btn btn-secondary" style="width: 100%; margin-top: 10px; text-align: center;">
            {{ i18n.t('View All Products in Shop', '前往商城浏览全线产品') }}
          </router-link>
        </div>

        <p class="drawer-note">
          {{ i18n.t('Handcrafted in small batches with sustainable natural materials. Free shipping available on full suites.', '小批量手工制作，采用可持续天然材料。全套选配支持免费全球配送。') }}
        </p>
      </div>
    </aside>

    <SiteFooter />

    <!-- WhatsApp Floating Quick Button -->
    <a v-if="SITE.whatsappLink" :href="SITE.whatsappLink" class="editorial-wa-float" target="_blank" rel="noopener" aria-label="Chat on WhatsApp">
      <svg viewBox="0 0 24 24" fill="currentColor"><path d="M12 2a10 10 0 0 0-8.6 15.1L2 22l5.1-1.3A10 10 0 1 0 12 2zm5.5 14.1c-.23.65-1.35 1.24-1.86 1.28-.5.05-.98.23-3.27-.68-2.78-1.1-4.53-3.95-4.67-4.13-.13-.19-1.11-1.47-1.11-2.81 0-1.33.7-1.99.94-2.26.25-.28.54-.35.72-.35h.52c.17 0 .39-.06.61.46.23.56.78 1.93.85 2.07.07.14.11.3.02.49-.09.19-.14.3-.28.47l-.42.49c-.14.14-.28.3-.12.58.16.28.71 1.17 1.53 1.9 1.05.93 1.93 1.22 2.21 1.36.28.14.44.12.6-.07.16-.19.7-.81.88-1.09.19-.28.37-.23.63-.14.26.09 1.63.77 1.91.91.28.14.47.21.54.33.07.12.07.7-.16 1.35z"/></svg>
    </a>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import SiteHeader from '../components/site/SiteHeader.vue';
import SiteFooter from '../components/site/SiteFooter.vue';
import { useI18n } from '../stores/i18n';
import { useCartStore } from '../stores/cart';
import { SITE } from '../config/site';
import { DEFAULT_CATALOG } from '../data/products';
import api from '../api/client';

const i18n = useI18n();
const cart = useCartStore();
const router = useRouter();

const pageRoot = ref(null);
const drawerOpen = ref(false);
const products = ref([]);

const R2 = SITE.r2Domain || 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets';
const STORAGE_KEY = 'muse-skin-selection';

const bi = (en, cn) => (i18n.lang === 'cn' ? (cn || en) : (en || cn));
const titleOf = (p) => bi(p.title_en, p.title_cn);
const descOf = (p) => bi(p.grid_desc_en || p.desc_en, p.grid_desc_cn || p.desc_cn);
const ritualTagOf = (p) => (i18n.lang === 'cn' ? (p.ritual_tag_cn || p.tag_cn || p.ritual_tag_en || p.tag_en) : (p.ritual_tag_en || p.tag_en || p.ritual_tag_cn || p.tag_cn));
const money = (cents) => `$${(cents / 100).toFixed(2)} USD`;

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

const bathTools = [
  {
    id: 'product-cloud-rose-quartz',
    slug: 'the-cloud-rose-quartz-sculptor',
    index: '01',
    nameCn: '云朵粉晶焕肤板',
    nameEn: 'Cloud Rose Quartz Sculptor',
    metaCn: '天然粉晶 · 云朵弧线',
    metaEn: 'Natural Rose Quartz · Cloud Contour',
    price: '$38.00',
    img: `${R2}/cloud-rose-quartz-sculptor.webp`,
  },
  {
    id: 'product-heart-rose-quartz',
    slug: 'the-heart-rose-quartz-sculptor',
    index: '02',
    nameCn: '心形粉晶焕肤板',
    nameEn: 'Heart Rose Quartz Sculptor',
    metaCn: '经典心形 · 精准提拉',
    metaEn: 'Heart Contour · Jawline Sculpt',
    price: '$36.00',
    img: `${R2}/heart-rose-quartz-sculptor.webp`,
  },
  {
    id: 'product-rose-quartz-guasha',
    slug: 'the-rose-quartz-facial-guasha',
    index: '03',
    nameCn: '粉水晶玉石面部刮痧板',
    nameEn: 'Rose Quartz Facial Gua Sha',
    metaCn: '天然A级粉晶 · 经典翼型',
    metaEn: 'Grade-A Crystal · Wing Silhouette',
    price: '$32.00',
    img: `${R2}/rose-quartz-facial-guasha.webp`,
  },
  {
    id: 'product-rose-quartz-set',
    slug: 'the-rose-quartz-ritual-set',
    index: '04',
    nameCn: '粉色爱心刮痧板套装',
    nameEn: 'Rose Quartz Ritual Set',
    metaCn: '双效塑颜 · 奢宠礼盒',
    metaEn: 'Dual Sculptor · Luxury Set',
    price: '$58.00',
    img: `${R2}/rose-quartz-ritual-set.webp`,
  },
  {
    id: 'product-amethyst-sculptor',
    slug: 'the-amethyst-sculpting-board',
    index: '05',
    nameCn: '天然紫晶焕肤板',
    nameEn: 'Amethyst Sculpting Board',
    metaCn: '天然深紫晶 · 恒温冰润',
    metaEn: 'Raw Amethyst · Sub-zero Cooling',
    price: '$48.00',
    img: `${R2}/amethyst-sculpting-board.webp`,
  },
  {
    id: 'product-amethyst-guasha',
    slug: 'the-amethyst-facial-guasha',
    index: '06',
    nameCn: '天然紫水晶刮痧板',
    nameEn: 'Amethyst Facial Gua Sha',
    metaCn: '多弧度精雕 · 经络舒缓',
    metaEn: 'Multi-curve Gem · Meridian Relief',
    price: '$42.00',
    img: `${R2}/amethyst-facial-guasha.webp`,
  },
  {
    id: 'product-sandalwood-guasha',
    slug: 'the-amethyst-facial-guasha',
    index: '07',
    nameCn: '檀木玉石经络焕肤板',
    nameEn: 'Sandalwood & Stone Board',
    metaCn: '天然木纹 · 穴位雕塑',
    metaEn: 'Natural Wood Grain · Acupressure',
    price: '$39.00',
    img: `${R2}/amethyst-rejuvenating-detail.webp`,
  },
  {
    id: 'product-jade-guasha',
    slug: 'the-jade-facial-guasha',
    index: '08',
    nameCn: '天然玉石面部刮痧板',
    nameEn: 'Jade Facial Gua Sha',
    metaCn: '天然翡翠岫玉 · 调和气血',
    metaEn: 'Authentic Green Jade · Harmonizing',
    price: '$35.00',
    img: `${R2}/jade-facial-guasha.webp`,
  },
  {
    id: 'product-bath-brush',
    slug: 'the-botanical-bath-brush',
    index: '09',
    nameCn: '天然木柄沐浴刷',
    nameEn: 'Botanical Bath Brush',
    metaCn: '环保荷木 · 天然猪鬃',
    metaEn: 'FSC Lotus Wood · Pure Bristles',
    price: '$28.00',
    img: `${R2}/botanical-bath-brush.webp`,
  },
  {
    id: 'product-soft-brush',
    slug: 'the-soft-bristle-body-brush',
    index: '10',
    nameCn: '软毛身体舒活刷',
    nameEn: 'Soft Bristle Body Brush',
    metaCn: '高密柔丝 · 绵密起泡',
    metaEn: 'Cloud Microfilaments · Rich Foam',
    price: '$24.00',
    img: `${R2}/soft-bristle-body-brush.webp`,
  },
];

const selectedIds = ref([]);

function loadSelection() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw);
      if (Array.isArray(parsed)) selectedIds.value = parsed;
    }
  } catch (e) {
    selectedIds.value = [];
  }
}

function saveSelection() {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(selectedIds.value));
  } catch (e) {}
}

function isSelected(id) {
  return selectedIds.value.includes(id);
}

function toggleSelection(id) {
  if (isSelected(id)) {
    selectedIds.value = selectedIds.value.filter((x) => x !== id);
  } else {
    selectedIds.value = [...selectedIds.value, id];
  }
  saveSelection();
}

const selectedList = computed(() => {
  return bathTools.filter((t) => selectedIds.value.includes(t.id));
});

const featuredProducts = computed(() => {
  const list = products.value.length ? products.value : DEFAULT_CATALOG;
  return list.slice(0, 6);
});

function addToCart(p) {
  cart.add(p.slug);
}

function addAllSelectedToCart() {
  selectedList.value.forEach((item) => {
    if (item.slug) cart.add(item.slug);
  });
  drawerOpen.value = false;
  router.push('/cart');
}

// Routine Builder state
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

function addRoutineToBag() {
  const idsToAdd = routineResult.value.toolIds || [];
  const set = new Set([...selectedIds.value, ...idsToAdd]);
  selectedIds.value = Array.from(set);
  saveSelection();

  if (routineResult.value.productSlugs) {
    routineResult.value.productSlugs.forEach((slug) => cart.add(slug));
  }

  drawerOpen.value = true;
}

// Contact form
const contact = reactive({ name: '', email: '', interest: '', message: '' });
const contactError = ref('');
const contactSuccess = ref(false);
const sending = ref(false);

async function submitContact() {
  contactError.value = '';
  sending.value = true;
  try {
    await api.post('/inquiries', {
      name: contact.name,
      email: contact.email,
      interest: contact.interest,
      message: contact.message,
    });
    contactSuccess.value = true;
    contact.name = '';
    contact.email = '';
    contact.interest = '';
    contact.message = '';
  } catch (e) {
    contactError.value = e.message || i18n.t('Failed to send message.', '发送失败，请稍后重试。');
  } finally {
    sending.value = false;
  }
}

function handleKeydown(e) {
  if (e.key === 'Escape') {
    if (drawerOpen.value) drawerOpen.value = false;
  }
}

onMounted(async () => {
  loadSelection();
  window.addEventListener('keydown', handleKeydown);

  try {
    const data = await api.get('/products');
    products.value = data.products || [];
  } catch {
    products.value = DEFAULT_CATALOG;
  }
});

onBeforeUnmount(() => {
  window.removeEventListener('keydown', handleKeydown);
});
</script>

<style scoped>
/* ==================== MUSE SKIN BATH & SKINCARE THEME ==================== */
.muse-bath-root {
  --bg: oklch(96.8% 0.008 80);
  --surface: oklch(98.5% 0.004 80);
  --fg: oklch(20% 0.015 65);
  --muted: oklch(47% 0.025 65);
  --border: oklch(84.5% 0.025 75);
  --accent: oklch(70.5% 0.105 85);
  --accent-soft: color-mix(in oklch, var(--accent) 18%, transparent);
  --fg-soft: color-mix(in oklch, var(--fg) 7%, transparent);

  --font-display: 'Cormorant Garamond', 'Canela', 'Iowan Old Style', Georgia, serif;
  --font-body: 'Neue Haas Grotesk', 'Inter', 'Helvetica Neue', system-ui, sans-serif;
  --font-mono: 'JetBrains Mono', 'SFMono-Regular', Consolas, monospace;

  --fs-h1: clamp(54px, 8vw, 124px);
  --fs-h2: clamp(38px, 5vw, 70px);
  --fs-h3: 22px;
  --fs-lead: 19px;
  --fs-body: 16px;
  --fs-meta: 12px;

  --gap-xs: 8px;
  --gap-sm: 12px;
  --gap-md: 20px;
  --gap-lg: 32px;
  --gap-xl: 56px;
  --gap-2xl: 112px;

  --container: 1440px;
  --gutter: clamp(20px, 4vw, 64px);
  --radius: 2px;
  --radius-lg: 4px;

  background: var(--bg);
  color: var(--fg);
  font-family: var(--font-body);
  font-size: var(--fs-body);
  line-height: 1.55;
  text-rendering: optimizeLegibility;
  -webkit-font-smoothing: antialiased;
  min-height: 100vh;
  position: relative;
  overflow-x: hidden;
}

*, *::before, *::after {
  box-sizing: border-box;
}

img, svg {
  display: block;
  max-width: 100%;
}

a {
  color: inherit;
  text-decoration: none;
}

button {
  font: inherit;
  cursor: pointer;
}

p {
  margin: 0;
}

h1, h2, h3, h4 {
  font-family: var(--font-display);
  font-weight: 400;
  margin: 0;
}

.container {
  max-width: var(--container);
  margin-inline: auto;
  padding-inline: var(--gutter);
}

.section {
  padding-block: clamp(72px, 10vw, var(--gap-2xl));
}
.section + .section {
  border-top: 1px solid var(--border);
}

.grid-4 {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--gap-md);
}

.eyebrow {
  font: 500 11px/1.2 var(--font-mono);
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: color-mix(in oklch, var(--accent) 54%, var(--fg));
}

.meta {
  font: 500 var(--fs-meta)/1.5 var(--font-mono);
  letter-spacing: 0.06em;
  color: var(--muted);
}

.num {
  font-family: var(--font-mono);
  font-variant-numeric: tabular-nums;
}

/* ==================== BUTTONS ==================== */
.btn {
  display: inline-flex;
  min-height: 46px;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 13px 24px;
  border-radius: var(--radius);
  border: 1px solid transparent;
  font-size: 13px;
  letter-spacing: 0.06em;
  font-weight: 500;
  transition: transform 0.2s ease, background 0.2s ease, border-color 0.2s ease, color 0.2s ease;
}
.btn-sm {
  min-height: 38px;
  padding: 8px 16px;
  font-size: 12px;
}
.btn-lg {
  min-height: 52px;
  padding: 16px 36px;
  font-size: 14px;
}

.btn-primary {
  background: var(--fg);
  color: var(--surface);
  border-color: var(--fg);
}
.btn-primary:hover {
  background: color-mix(in oklch, var(--fg) 85%, var(--accent));
  color: var(--surface);
  transform: translateY(-2px);
}

.btn-secondary {
  background: transparent;
  color: var(--fg);
  border-color: var(--fg);
}
.btn-secondary:hover {
  background: var(--fg);
  color: var(--surface);
}

.btn-ghost {
  background: transparent;
  color: inherit;
  border-color: transparent;
  padding-inline: 0;
}
.btn-ghost:hover {
  border-bottom-color: currentColor;
}
.btn-arrow::after {
  content: '↗';
  font-size: 15px;
}

.pill {
  display: inline-flex;
  padding: 7px 12px;
  border: 1px solid color-mix(in oklch, var(--fg) 32%, transparent);
  background: color-mix(in oklch, var(--surface) 76%, transparent);
  backdrop-filter: blur(12px);
  font: 500 11px/1 var(--font-mono);
  letter-spacing: 0.13em;
  text-transform: uppercase;
  color: var(--fg);
}

/* ==================== HERO ==================== */
.hero {
  min-height: 100svh;
  position: relative;
  display: grid;
  align-items: end;
  color: var(--fg);
  background: var(--bg);
  overflow: hidden;
}

.hero-media {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  filter: saturate(0.62) brightness(1.06) contrast(0.92);
}

.hero::after {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(90deg, color-mix(in oklch, var(--bg) 92%, transparent) 0%, color-mix(in oklch, var(--bg) 75%, transparent) 46%, color-mix(in oklch, var(--surface) 20%, transparent) 100%), linear-gradient(0deg, color-mix(in oklch, var(--bg) 65%, transparent), transparent 48%);
}

.hero-content {
  position: relative;
  z-index: 2;
  padding-top: 170px;
  padding-bottom: clamp(60px, 8vw, 110px);
  max-width: 960px;
}

.hero h1 {
  font-size: clamp(52px, 8vw, 118px);
  line-height: 0.95;
  letter-spacing: -0.04em;
  max-width: 12ch;
  margin: 28px 0 24px;
}

.hero .lead {
  font-size: var(--fs-lead);
  line-height: 1.6;
  color: color-mix(in oklch, var(--fg) 80%, transparent);
  max-width: 48ch;
}

.hero-cta {
  display: flex;
  gap: 16px;
  align-items: center;
  margin-top: 36px;
  flex-wrap: wrap;
}

.hero-trust {
  margin-top: 32px;
  font-size: 13px;
  color: var(--muted);
  letter-spacing: 0.04em;
}
.hero-trust b {
  color: var(--fg);
  font-weight: 600;
}

.scroll-mark {
  position: absolute;
  right: var(--gutter);
  bottom: 48px;
  z-index: 3;
  font: 500 10px/1 var(--font-mono);
  letter-spacing: 0.16em;
  writing-mode: vertical-rl;
  color: var(--muted);
}

/* ==================== RIBBON ==================== */
.ribbon {
  background: var(--surface);
  color: var(--fg);
  border-block: 1px solid var(--border);
  padding: 18px 0;
}

.ribbon-track {
  display: flex;
  justify-content: center;
  gap: clamp(24px, 4.5vw, 68px);
  flex-wrap: wrap;
}

.ribbon span {
  font: 500 11px/1.5 var(--font-mono);
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.ribbon i {
  color: color-mix(in oklch, var(--accent) 54%, var(--fg));
  font-style: normal;
  margin-right: 6px;
}

/* ==================== STATS ==================== */
.stats {
  padding: 0;
  border-bottom: 1px solid var(--border);
}

.stat {
  padding: 52px var(--gutter);
  border-right: 1px solid var(--border);
}
.stat:last-child {
  border-right: 0;
}

.stat-num {
  font: 400 44px/1 var(--font-display);
  margin-bottom: 14px;
}
.stat-num em {
  font-style: normal;
  color: color-mix(in oklch, var(--accent) 60%, var(--fg));
  font-size: 32px;
}

.stat-label {
  font-size: 13px;
  color: var(--muted);
  max-width: 24ch;
  line-height: 1.45;
}

/* ==================== CATEGORIES ==================== */
.section-head {
  display: grid;
  grid-template-columns: 1fr 1.3fr;
  gap: var(--gap-xl);
  align-items: end;
  margin-bottom: 56px;
}
.section-head h2 {
  font-size: var(--fs-h2);
  line-height: 0.96;
  letter-spacing: -0.03em;
  margin-top: 12px;
}
.section-head .lead {
  font-size: var(--fs-lead);
  line-height: 1.55;
  color: var(--muted);
}

.cat-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--gap-lg);
}

.cat-card {
  position: relative;
  height: 460px;
  border-radius: var(--radius-lg);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  padding: 36px 30px;
  color: #fff;
  border: 1px solid var(--border);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}
.cat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 16px 40px rgba(0,0,0,0.12);
}

.cat-thumb {
  position: absolute;
  inset: 0;
  background-size: cover;
  background-position: center;
  transition: transform 0.6s ease;
}
.cat-card:hover .cat-thumb {
  transform: scale(1.05);
}

.cat-shade {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(0,0,0,0.1) 0%, rgba(0,0,0,0.78) 100%);
}

.cat-tag {
  position: absolute;
  top: 24px;
  left: 24px;
  z-index: 2;
  background: rgba(255,255,255,0.85);
  color: #111;
  padding: 4px 10px;
  border-radius: 2px;
  font: 500 10px/1 var(--font-mono);
  letter-spacing: 0.1em;
  text-transform: uppercase;
}

.cat-body {
  position: relative;
  z-index: 2;
}
.cat-body h3 {
  font-size: 28px;
  color: #fff;
  margin-bottom: 4px;
}
.cat-sub {
  font: 500 11px/1 var(--font-mono);
  color: rgba(255,255,255,0.8);
  letter-spacing: 0.08em;
  display: block;
  margin-bottom: 12px;
}
.cat-body p {
  font-size: 13px;
  color: rgba(255,255,255,0.88);
  line-height: 1.45;
  margin-bottom: 18px;
}
.cat-link {
  font: 500 12px/1 var(--font-mono);
  color: #fff;
  letter-spacing: 0.08em;
  text-decoration: underline;
  text-underline-offset: 4px;
}

/* ==================== MATRIX GRID ==================== */
.matrix-head-right {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.matrix-bag-hint {
  display: flex;
  gap: 12px;
  align-items: center;
}

.matrix-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  border-top: 1px solid var(--border);
  border-left: 1px solid var(--border);
}

.product-card {
  position: relative;
  min-height: 410px;
  border-right: 1px solid var(--border);
  border-bottom: 1px solid var(--border);
  overflow: hidden;
  background: var(--surface);
  cursor: pointer;
  transition: background 0.25s ease, box-shadow 0.25s ease;
}
.product-card:hover {
  background: var(--bg);
  box-shadow: inset 0 -3px 0 var(--accent);
}
.product-card[aria-pressed="true"] {
  box-shadow: inset 0 -3px 0 var(--accent);
}
.product-card[aria-pressed="true"]::after {
  content: '已选 · Selected';
  position: absolute;
  left: 14px;
  top: 14px;
  z-index: 3;
  background: var(--fg);
  color: var(--surface);
  padding: 6px 8px;
  font: 500 10px/1 var(--font-mono);
  letter-spacing: 0.08em;
}

.product-visual {
  height: 290px;
  overflow: hidden;
  background: var(--surface);
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}
.product-visual img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transform: scale(1);
  transition: transform 0.6s cubic-bezier(0.2, 0.7, 0.2, 1);
}
.product-card:hover .product-visual img {
  transform: scale(1.06);
}

.product-info {
  padding: 18px;
}
.product-info-top {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
}
.product-info h3 {
  font-size: 19px;
}
.product-price {
  font: 500 12px/1 var(--font-mono);
  color: var(--fg);
}
.product-info .meta {
  margin-top: 6px;
}

.product-index {
  position: absolute;
  right: 14px;
  top: 14px;
  z-index: 2;
  background: color-mix(in oklch, var(--surface) 78%, transparent);
  backdrop-filter: blur(10px);
  padding: 5px 7px;
}

/* ==================== FEATURED PRODUCTS BENTO ==================== */
.featured-products-section {
  background: var(--surface);
}
.featured-head-side {
  display: flex;
  flex-direction: column;
  gap: 16px;
  align-items: flex-start;
}

.product-bento-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--gap-lg);
  margin-top: 48px;
}

.bento-product-card {
  background: var(--bg);
  border: 1px solid var(--border);
  border-radius: var(--radius-lg);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}
.bento-product-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 12px 30px rgba(0,0,0,0.06);
}

.bento-photo-wrap {
  position: relative;
  height: 280px;
  overflow: hidden;
  background: var(--border);
}
.bento-photo-wrap img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}
.bento-product-card:hover .bento-photo-wrap img {
  transform: scale(1.06);
}

.bento-tag {
  position: absolute;
  bottom: 14px;
  left: 14px;
  background: rgba(255,255,255,0.9);
  color: var(--fg);
  padding: 4px 8px;
  font: 500 10px/1 var(--font-mono);
  border-radius: 2px;
  letter-spacing: 0.08em;
}

.bento-body {
  padding: 22px;
  display: flex;
  flex-direction: column;
  flex: 1;
}
.bento-title-row {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 8px;
}
.bento-title-row h3 {
  font-size: 22px;
}
.bento-price {
  font: 600 14px/1 var(--font-mono);
  color: var(--fg);
}
.bento-desc {
  font-size: 13px;
  color: var(--muted);
  line-height: 1.5;
  margin-bottom: 20px;
  flex: 1;
}
.bento-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.center-cta-wrap {
  display: flex;
  justify-content: center;
  margin-top: 56px;
}

/* ==================== ROUTINE BUILDER ==================== */
.routine {
  background: var(--bg);
  color: var(--fg);
}
.routine-shell {
  display: grid;
  grid-template-columns: 0.8fr 1.4fr;
  gap: clamp(40px, 8vw, 120px);
  align-items: start;
}
.routine-copy {
  position: sticky;
  top: 80px;
}
.routine-copy h2 {
  font-size: var(--fs-h2);
  line-height: 0.96;
  letter-spacing: -0.03em;
  margin: 18px 0 0;
  max-width: 8ch;
}
.routine-copy .lead {
  color: var(--muted);
  margin-top: 24px;
  font-size: var(--fs-lead);
}

.routine-panel {
  border-top: 1px solid var(--border);
}

.routine-step {
  display: grid;
  grid-template-columns: 54px 1fr;
  gap: 22px;
  padding: 26px 0;
  border-bottom: 1px solid var(--border);
}
.routine-step h3 {
  font-family: var(--font-body);
  font-size: 15px;
  font-weight: 500;
}

.choice-row {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-top: 16px;
}

.choice {
  min-height: 44px;
  border: 1px solid var(--border);
  color: var(--fg);
  background: var(--surface);
  padding: 10px 16px;
  transition: all 0.2s ease;
}
.choice:hover, .choice[aria-pressed="true"] {
  background: var(--fg);
  color: var(--surface);
  border-color: var(--fg);
}

.routine-result {
  margin-top: 28px;
  padding: 28px;
  border: 1px solid var(--accent);
  background: color-mix(in oklch, var(--accent) 12%, var(--surface));
  color: var(--fg);
}
.routine-result h3 {
  color: color-mix(in oklch, var(--accent) 54%, var(--fg));
  font-size: 24px;
  margin-bottom: 8px;
}
.routine-result p {
  font-size: 15px;
  margin-bottom: 20px;
}
.routine-actions {
  display: flex;
  gap: 16px;
  align-items: center;
  flex-wrap: wrap;
}

/* ==================== ARTISAN STORY ==================== */
.story-grid {
  display: grid;
  grid-template-columns: 1.18fr 0.82fr;
  min-height: 760px;
}

.story-image {
  position: relative;
  overflow: hidden;
}
.story-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  filter: saturate(0.74);
}

.story-caption {
  position: absolute;
  left: 28px;
  bottom: 28px;
  right: 28px;
  padding: 18px;
  background: color-mix(in oklch, var(--surface) 80%, transparent);
  backdrop-filter: blur(14px);
  box-shadow: 0 16px 40px color-mix(in oklch, var(--fg) 18%, transparent);
}
.story-caption p {
  font-size: 14px;
}

.story-copy {
  padding: clamp(56px, 8vw, 120px);
  display: flex;
  flex-direction: column;
  justify-content: center;
  background: var(--surface);
}
.story-copy h2 {
  font-size: var(--fs-h2);
  line-height: 0.96;
  letter-spacing: -0.03em;
  margin: 20px 0 26px;
}
.story-copy .lead {
  color: var(--muted);
  font-size: var(--fs-lead);
}

.material-list {
  margin-top: 48px;
}
.material {
  display: grid;
  grid-template-columns: 90px 1fr;
  gap: 22px;
  padding: 20px 0;
  border-top: 1px solid var(--border);
}
.material strong {
  font: 500 11px/1.5 var(--font-mono);
  letter-spacing: 0.08em;
}
.material span {
  color: var(--muted);
  font-size: 14px;
}

/* ==================== WHY CHOOSE US ==================== */
.why-section {
  background: var(--bg);
}
.why-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--gap-lg);
}
.why-card {
  background: var(--surface);
  border: 1px solid var(--border);
  padding: 36px 30px;
  border-radius: var(--radius-lg);
}
.why-icon {
  font-size: 26px;
  margin-bottom: 16px;
  color: color-mix(in oklch, var(--accent) 60%, var(--fg));
}
.why-card h3 {
  font-size: 22px;
  margin-bottom: 12px;
}
.why-card p {
  font-size: 14px;
  color: var(--muted);
  line-height: 1.6;
}

/* ==================== REVIEWS ==================== */
.reviews {
  overflow: hidden;
  background: var(--surface);
}
.review-grid {
  display: grid;
  grid-template-columns: 1.25fr 0.75fr 0.75fr;
  gap: 1px;
  background: var(--border);
  border: 1px solid var(--border);
}

.review {
  background: var(--bg);
  padding: clamp(28px, 4vw, 58px);
  min-height: 330px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.quote {
  font: 400 clamp(24px, 2.4vw, 34px)/1.25 var(--font-display);
  letter-spacing: -0.015em;
}
.review:first-child .quote {
  font-size: clamp(30px, 3.2vw, 48px);
}

.verified {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font: 500 10px/1 var(--font-mono);
  letter-spacing: 0.1em;
  text-transform: uppercase;
  color: var(--muted);
}
.verified::before {
  content: '✓';
  width: 18px;
  height: 18px;
  display: grid;
  place-items: center;
  border: 1px solid var(--muted);
  border-radius: 50%;
}

.review-author {
  margin-top: 30px;
}
.review-author strong {
  display: block;
  font-size: 13px;
  font-weight: 500;
}
.review-author span {
  font-size: 12px;
  color: var(--muted);
}

/* ==================== CTA STRIP ==================== */
.cta-strip {
  text-align: center;
  background: var(--surface);
}
.cta-strip h2 {
  font-size: var(--fs-h2);
  max-width: 12ch;
  margin: 0 auto;
}
.cta-strip .lead {
  font-size: var(--fs-lead);
  color: var(--muted);
  margin: 20px auto 34px;
}
.cta-btns {
  display: flex;
  justify-content: center;
  gap: 16px;
  flex-wrap: wrap;
}

/* ==================== INQUIRY / CONTACT ==================== */
.inquiry-section {
  background: var(--bg);
}
.inquiry-grid {
  display: grid;
  grid-template-columns: 1.4fr 0.8fr;
  gap: var(--gap-xl);
  align-items: start;
}
.inquiry-card {
  background: var(--surface);
  padding: clamp(32px, 5vw, 64px);
  border: 1px solid var(--border);
}
.inquiry-card h3 {
  font-size: clamp(28px, 3.5vw, 42px);
  margin: 12px 0 14px;
}
.lead-sm {
  color: var(--muted);
  font-size: 15px;
  margin-bottom: 28px;
}

.inquiry-form {
  display: grid;
  gap: 18px;
}
.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}
.form-field {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.form-field label {
  font: 500 11px/1 var(--font-mono);
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: var(--muted);
}
.form-field input, .form-field select, .form-field textarea {
  background: var(--bg);
  border: 1px solid var(--border);
  color: var(--fg);
  padding: 12px 14px;
  font-size: 14px;
  border-radius: var(--radius);
}
.form-field input:focus, .form-field select:focus, .form-field textarea:focus {
  border-color: var(--fg);
}
.form-error {
  color: #b91c1c;
  font-size: 13px;
}
.form-success {
  background: color-mix(in oklch, var(--accent) 15%, var(--surface));
  border: 1px solid var(--accent);
  padding: 14px;
  font-size: 13px;
  margin-top: 12px;
}

.inquiry-info-box {
  background: var(--surface);
  padding: clamp(32px, 5vw, 48px);
  border: 1px solid var(--border);
}
.inquiry-info-box h3 {
  font-size: 28px;
  margin: 12px 0 14px;
}
.info-item {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid var(--border);
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.info-label {
  font: 500 10px/1 var(--font-mono);
  letter-spacing: 0.1em;
  text-transform: uppercase;
  color: var(--muted);
}
.info-val {
  font-size: 15px;
}
.btn-wa-link {
  color: color-mix(in oklch, var(--accent) 64%, var(--fg));
  font-weight: 500;
}

/* ==================== SELECTION DRAWER ==================== */
.selection-drawer {
  position: fixed;
  inset: 0;
  z-index: 80;
  display: grid;
  grid-template-columns: 1fr minmax(320px, 480px);
  visibility: hidden;
  pointer-events: none;
}
.selection-drawer[aria-hidden="false"] {
  visibility: visible;
  pointer-events: auto;
}

.drawer-backdrop {
  border: 0;
  background: color-mix(in oklch, var(--fg) 32%, transparent);
  opacity: 0;
  transition: opacity 0.25s ease;
}
.selection-drawer[aria-hidden="false"] .drawer-backdrop {
  opacity: 1;
}

.drawer-panel {
  background: var(--surface);
  color: var(--fg);
  padding: clamp(28px, 5vw, 56px);
  transform: translateX(100%);
  transition: transform 0.32s cubic-bezier(0.2, 0.7, 0.2, 1);
  overflow-y: auto;
  display: flex;
  flex-direction: column;
}
.selection-drawer[aria-hidden="false"] .drawer-panel {
  transform: translateX(0);
}

.drawer-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24px;
  padding-bottom: 28px;
  border-bottom: 1px solid var(--border);
}
.drawer-head h2 {
  font-size: clamp(36px, 4vw, 54px);
}
.drawer-close {
  width: 44px;
  height: 44px;
  border: 1px solid var(--border);
  background: transparent;
  color: var(--fg);
  font-size: 22px;
}
.drawer-close:hover {
  background: var(--fg);
  color: var(--surface);
  border-color: var(--fg);
}

.selection-list {
  list-style: none;
  margin: 0;
  padding: 0;
}
.selection-list li {
  display: grid;
  grid-template-columns: 42px 1fr auto;
  gap: 16px;
  align-items: center;
  padding: 20px 0;
  border-bottom: 1px solid var(--border);
}
.item-num {
  font: 500 11px/1 var(--font-mono);
  color: var(--muted);
}
.item-detail strong {
  display: block;
  font-weight: 500;
  font-size: 15px;
}
.item-meta {
  font-size: 12px;
  color: var(--muted);
}

.selection-remove {
  min-height: 44px;
  border: 0;
  background: transparent;
  color: var(--fg);
  text-decoration: underline;
  text-underline-offset: 4px;
  font-size: 13px;
}
.selection-remove:hover {
  color: #b91c1c;
}

.empty-selection {
  padding: 52px 0;
  color: var(--muted);
  font-size: 14px;
}
.drawer-actions {
  margin-top: 32px;
}
.drawer-note {
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid var(--border);
  font-size: 13px;
  color: var(--muted);
  line-height: 1.5;
}

/* ==================== WHATSAPP FLOAT ==================== */
.editorial-wa-float {
  position: fixed;
  right: 24px;
  bottom: 24px;
  z-index: 40;
  width: 54px;
  height: 54px;
  border-radius: 50%;
  background: #25D366;
  color: #fff;
  display: grid;
  place-items: center;
  box-shadow: 0 8px 24px rgba(37, 211, 102, 0.35);
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}
.editorial-wa-float:hover {
  transform: scale(1.08);
  box-shadow: 0 12px 30px rgba(37, 211, 102, 0.45);
}
.editorial-wa-float svg {
  width: 28px;
  height: 28px;
}

/* ==================== RESPONSIVE ==================== */
@media (max-width: 1100px) {
  .cat-grid, .product-bento-grid, .why-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .matrix-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .review-grid {
    grid-template-columns: 1fr 1fr;
  }
  .review:first-child {
    grid-column: 1 / -1;
  }
  .story-grid {
    grid-template-columns: 1fr;
  }
  .story-image {
    min-height: 540px;
  }
}

@media (max-width: 920px) {
  .section-head, .routine-shell, .inquiry-grid {
    grid-template-columns: 1fr;
  }
  .grid-4 {
    grid-template-columns: 1fr 1fr;
  }
  .stat:nth-child(2) {
    border-right: 0;
  }
  .stat:nth-child(-n+2) {
    border-bottom: 1px solid var(--border);
  }
  .scroll-mark {
    display: none;
  }
}

@media (max-width: 600px) {
  :root {
    --gutter: 20px;
  }
  .hero-content {
    padding-top: 128px;
  }
  .hero h1 {
    font-size: clamp(44px, 14vw, 68px);
    max-width: 9ch;
  }
  .cat-grid, .product-bento-grid, .why-grid, .matrix-grid, .review-grid, .grid-4 {
    grid-template-columns: 1fr;
  }
  .product-card {
    min-height: 450px;
  }
  .product-visual {
    height: 340px;
  }
  .stat {
    border-right: 0;
    border-bottom: 1px solid var(--border);
  }
  .story-image {
    min-height: 440px;
  }
  .story-copy {
    padding: 64px 20px;
  }
  .form-row {
    grid-template-columns: 1fr;
  }
  .routine-step {
    grid-template-columns: 38px 1fr;
    gap: 14px;
  }
  .story-caption {
    left: 18px;
    right: 18px;
    bottom: 18px;
  }
  .selection-drawer {
    grid-template-columns: 1fr;
  }
  .drawer-backdrop {
    display: none;
  }
  .drawer-panel {
    padding: 28px 20px;
  }
}
</style>
