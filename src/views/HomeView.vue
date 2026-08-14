<template>
  <div class="home-page">
    <SiteHeader />

    <!-- Hero slider -->
    <section class="slider-section">
      <div class="slider-container">
        <div class="slide-content-grid">
          <div class="slide-text-side">
            <div class="slider-tag-pill">
              <span class="pill-dot"></span>
              <span>{{ slides[index].pill }}</span>
            </div>
            <span class="slider-subtitle">{{ i18n.t('Botanical skincare for daily rituals', '为日常仪式而生的植物护肤') }}</span>
            <h1 class="slider-title">{{ slides[index].title }}</h1>
            <p class="slider-desc">{{ slides[index].desc }}</p>
            <div class="slider-actions">
              <router-link to="/shop" class="btn btn-primary">{{ i18n.t('Shop this ritual', '查看这套仪式') }}</router-link>
              <a href="#rituals" class="btn btn-secondary">{{ i18n.t('Find Your Ritual', '找到你的护肤仪式') }}</a>
            </div>
          </div>
          <div class="slide-image-side">
            <div class="slide-image-aura"></div>
            <div class="slide-image-frame">
              <img :src="slides[index].img" :alt="slides[index].title" class="slider-image" width="600" height="600" fetchpriority="high" decoding="async">
            </div>
          </div>
        </div>

        <div class="slider-tabs">
          <div v-for="(s, i) in slides" :key="i" class="slider-tab" :class="{ active: index === i }" @click="index = i">
            <div class="tab-header">
              <span class="tab-number">{{ String(i + 1).padStart(2, '0') }}</span>
              <span class="tab-label">{{ s.short }}</span>
            </div>
            <div class="tab-progress-line"><span class="tab-progress-fill"></span></div>
          </div>
        </div>
        <div class="slider-controls">
          <button class="slider-arrow" type="button" aria-label="Previous slide" @click="prev">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><line x1="19" y1="12" x2="5" y2="12"></line><polyline points="12 19 5 12 12 5"></polyline></svg>
          </button>
          <div class="slider-progress-counter">
            <span class="counter-num">{{ String(index + 1).padStart(2, '0') }}</span>
            <span class="counter-divider">/</span>
            <span class="counter-total">03</span>
          </div>
          <button class="slider-arrow" type="button" aria-label="Next slide" @click="next">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><line x1="5" y1="12" x2="19" y2="12"></line><polyline points="12 5 19 12 12 19"></polyline></svg>
          </button>
        </div>
      </div>
    </section>

    <!-- Stats Bar with Counter Animation -->
    <section ref="statsRef" class="stats-bar-section">
      <div class="container">
        <div class="stats-bar">
          <div class="stat-item">
            <span class="stat-number">{{ statCounts.years }}+</span>
            <span class="stat-label">{{ i18n.t('Years Formulation R&D', '载护肤品研发生产经验') }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-number">{{ statCounts.formulas }}+</span>
            <span class="stat-label">{{ i18n.t('Proven Actives Formulas', '项临床验证活性配方储备') }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-number">{{ statCounts.countries }}+</span>
            <span class="stat-label">{{ i18n.t('Countries Exported', '个全球国家与地区出口') }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-number">ISO</span>
            <span class="stat-label">{{ i18n.t('9001 & 14001 Certified', '与 14001 国际双重认证') }}</span>
          </div>
        </div>
      </div>
    </section>

    <!-- Rituals / products -->
    <section class="rituals-section" id="rituals">
      <div class="container">
        <div class="section-header">
          <span class="section-subtitle">{{ i18n.t('The Peaffee Ritual', 'Peaffee 护理仪式') }}</span>
          <h2 class="section-title">{{ i18n.t('The rituals you return to.', '值得反复使用的日常护理。') }}</h2>
        </div>
        <div v-if="productStore.loading && !products.length" class="rituals-grid">
          <div v-for="n in 3" :key="n" class="skeleton-card" style="background:#fff;padding:24px;border-radius:12px;">
            <div class="skeleton-box skeleton-card-img" style="aspect-ratio:1;border-radius:8px;"></div>
            <div class="skeleton-box skeleton-card-cat" style="width:40%;margin:14px 0 8px;"></div>
            <div class="skeleton-box skeleton-card-title" style="width:75%;height:22px;margin-bottom:10px;"></div>
            <div class="skeleton-box skeleton-card-desc" style="width:90%;"></div>
            <div class="skeleton-box skeleton-card-desc-2" style="width:60%;margin-bottom:20px;"></div>
            <div class="skeleton-box skeleton-card-btn" style="height:42px;border-radius:6px;"></div>
          </div>
        </div>
        <div v-else-if="ritualProducts.length" class="rituals-grid">
          <div v-for="p in ritualProducts" :key="p.slug" class="ritual-card">
            <div class="ritual-image-wrapper">
              <img :src="p.image_url" :alt="titleOf(p)" class="ritual-image" width="300" height="300" loading="lazy" decoding="async">
              <span class="ritual-active-tag">{{ ritualTagOf(p) }}</span>
            </div>
            <div class="ritual-info">
              <h3 class="ritual-title">{{ titleOf(p) }}</h3>
              <span class="ritual-price">{{ money(p.price_cents) }}</span>
              <p class="ritual-description">{{ ritualDesc(p) }}</p>
              <router-link :to="{ path: '/shop', query: { product: p.slug } }" class="ritual-cta-btn">
                {{ i18n.t('Shop Now', '立即查看') }}
              </router-link>
            </div>
          </div>
        </div>
        <div v-if="products.length" class="rituals-cta">
          <router-link to="/shop" class="btn btn-primary">{{ i18n.t('Explore the full collection', '浏览完整产品系列') }}</router-link>
        </div>
      </div>
    </section>

    <!-- Customer Reviews / Testimonials -->
    <section class="reviews-section">
      <div class="container">
        <div class="section-header">
          <span class="section-subtitle">{{ i18n.t('Customer Reviews', '买家真实口碑') }}</span>
          <h2 class="section-title">{{ i18n.t('Real Results from Real Rituals', '来自全球用户的真实护肤见证') }}</h2>
        </div>
        <div class="reviews-grid">
          <div v-for="(rev, idx) in customerReviews" :key="idx" class="review-card">
            <div class="review-stars">★★★★★</div>
            <p class="review-quote">“{{ rev.quote }}”</p>
            <div class="review-footer">
              <div class="review-author">
                <strong>{{ rev.author }}</strong>
                <span class="review-location">{{ rev.location }}</span>
              </div>
              <span class="verified-badge">✓ {{ i18n.t('Verified Buyer', '已认证买家') }}</span>
            </div>
            <div class="review-product-tag">{{ rev.product }}</div>
          </div>
        </div>
      </div>
    </section>

    <!-- FAQ Accordion -->
    <section class="faq-section">
      <div class="container">
        <div class="section-header">
          <span class="section-subtitle">{{ i18n.t('Frequently Asked Questions', '常见问题解答') }}</span>
          <h2 class="section-title">{{ i18n.t('Got questions? We are here to help.', '有任何疑问？我们随时为你提供解答。') }}</h2>
        </div>
        <div class="faq-accordion">
          <div v-for="(f, i) in faqs" :key="i" class="faq-item" :class="{ open: openFaq === i }">
            <button type="button" class="faq-question" @click="openFaq = openFaq === i ? null : i" :aria-expanded="openFaq === i">
              <span>{{ f.q }}</span>
              <span class="faq-icon">{{ openFaq === i ? '−' : '+' }}</span>
            </button>
            <div v-if="openFaq === i" class="faq-answer">
              <p>{{ f.a }}</p>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Contact -->
    <section class="connect-section" id="contact">
      <div class="container">
        <div class="section-header">
          <span class="section-subtitle">{{ i18n.t('Peaffee Care', 'Peaffee 肌肤护理') }}</span>
          <h2 class="section-title">{{ i18n.t('Need help choosing your ritual?', '需要帮助选择护肤仪式吗？') }}</h2>
          <p class="section-desc">{{ i18n.t('Tell us what your skin needs and our care team will help you find a comfortable place to begin.', '告诉我们你的肌肤需求，Peaffee 护理团队会帮助你找到舒适的起点。') }}</p>
        </div>
        <form id="contact-form" class="contact-form" @submit.prevent="submitContact">
          <div class="form-row">
            <div class="form-field">
              <label>{{ i18n.t('Your name *', '你的姓名 *') }}</label>
              <input v-model="contact.name" type="text" required class="form-input">
            </div>
            <div class="form-field">
              <label>{{ i18n.t('Email address *', '电子邮箱 *') }}</label>
              <input v-model="contact.email" type="email" required class="form-input">
            </div>
          </div>
          <div class="form-field">
            <label>{{ i18n.t('What can we help with?', '你需要哪方面的帮助？') }}</label>
            <input v-model="contact.interest" type="text" class="form-input">
          </div>
          <div class="form-field">
            <label>{{ i18n.t('Tell us what your skin needs *', '告诉我们你的肌肤需求 *') }}</label>
            <textarea v-model="contact.message" rows="4" required class="form-textarea"></textarea>
          </div>
          <div v-if="contactError" class="form-error-msg visible">{{ contactError }}</div>
          <button class="btn btn-primary" type="submit" :disabled="sending">
            {{ sending ? i18n.t('Sending…', '发送中…') : i18n.t('Send a care question', '发送护理问题') }}
          </button>
          <div v-if="contactSuccess" class="form-feedback success-message">
            {{ i18n.t('Your message has been received. The Peaffee care team will be in touch soon.', '我们已经收到你的留言，Peaffee 护理团队会尽快联系你。') }}
          </div>
        </form>
      </div>
    </section>

    <SiteFooter />
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue';
import SiteHeader from '../components/site/SiteHeader.vue';
import SiteFooter from '../components/site/SiteFooter.vue';
import { useI18n } from '../stores/i18n';
import { useProductStore } from '../stores/products';
import { useCurrencyStore } from '../stores/currency';
import api from '../api/client';

const i18n = useI18n();
const productStore = useProductStore();
const currencyStore = useCurrencyStore();

const index = ref(0);
const products = computed(() => productStore.list);
const openFaq = ref(0);
let timer = null;

// Stats counter animation state
const statsRef = ref(null);
const statCounts = reactive({ years: 17, formulas: 50, countries: 20 });
let hasAnimatedStats = false;

function animateStats() {
  if (hasAnimatedStats) return;
  hasAnimatedStats = true;
  const duration = 1200;
  const start = performance.now();
  statCounts.years = 0;
  statCounts.formulas = 0;
  statCounts.countries = 0;
  const tick = (now) => {
    const elapsed = now - start;
    const p = Math.min(1, elapsed / duration);
    const ease = 1 - Math.pow(1 - p, 3);
    statCounts.years = Math.round(ease * 17);
    statCounts.formulas = Math.round(ease * 50);
    statCounts.countries = Math.round(ease * 20);
    if (p < 1) requestAnimationFrame(tick);
  };
  requestAnimationFrame(tick);
}

const slides = computed(() => [
  {
    title: i18n.t('The Active Serum', '活力精华液'),
    short: i18n.t('Active Serum', '活力精华液'),
    pill: i18n.t('Multi-Molecular Hyaluronic Acid', '多重玻尿酸活性配方'),
    desc: i18n.t(
      'A highly concentrated botanical elixir infused with multi-molecular hyaluronic acid and green tea antioxidants to deeply hydrate and plump the skin.',
      '高浓度植萃精华，富含多重玻尿酸与绿茶抗氧化因子，强力补水，令肌肤莹润充盈。'
    ),
    img: 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets/hero.webp'
  },
  {
    title: i18n.t('The Luxury Cream', '奢华面霜'),
    short: i18n.t('Luxury Cream', '奢华面霜'),
    pill: i18n.t('Organic Ceramide Lipid Complex', '有机神经酰胺屏障复合物'),
    desc: i18n.t(
      'A decadent, whipped facial cream featuring ceramides and botanical oils that mimic the skin’s natural lipid barrier.',
      '如丝绒般细腻润泽的护肤面霜，富含神经酰胺和天然果脂，强化皮脂屏障。'
    ),
    img: 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets/cream.webp'
  },
  {
    title: i18n.t('The Gentle Cleanser', '温和洁面乳'),
    short: i18n.t('Gentle Cleanser', '温和洁面乳'),
    pill: i18n.t('Ultra-Gentle Amino Acid Care', '超温和氨基酸护理'),
    desc: i18n.t(
      'An ultra-gentle, non-foaming cream cleanser that lifts away makeup, SPF, and impurities while respecting the moisture barrier.',
      '极致温和且不起泡的洁面乳霜，安全洗去日常彩妆、防晒及脏污，同时细心守护皮脂层。'
    ),
    img: 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets/cleanser.webp'
  },
]);

// Real Reviews Data across all languages
const customerReviews = computed(() => {
  const l = i18n.lang;
  return [
    {
      author: 'Elena R.',
      location: 'New York, US',
      quote: l === 'cn'
        ? '连续使用三周活力精华液，干渴紧绷的脸颊彻底被安抚了，上妆再也没有起皮卡粉。'
        : l === 'ja'
        ? 'アクティブセラムを使い始めて3週間、乾燥によるつっぱり感が解消され、メイクノリが劇的に変わりました。'
        : l === 'fr'
        ? 'Le Sérum Actif a complètement transformé ma texture de peau en 3 semaines. Plus aucune zone de sécheresse.'
        : l === 'de'
        ? 'Das Aktiv-Serum hat mein Hautbild in 3 Wochen völlig verändert. Keine trockenen Stellen mehr.'
        : l === 'es'
        ? 'El Sérum Activo transformó la textura de mi piel en 3 semanas. Se acabaron las zonas secas.'
        : 'The Active Serum completely transformed my skin texture in 3 weeks. No more dry patches under makeup.',
      product: i18n.t('The Active Serum', '活力精华液'),
    },
    {
      author: 'Camille L.',
      location: 'Paris, FR',
      quote: l === 'cn'
        ? '如丝绒般的滋润质地，却毫无油腻厚重感。在欧洲干燥的秋冬里它就是我的护肤救星。'
        : l === 'ja'
        ? 'ベルベットのように濃厚なのにベタつきゼロ。乾燥する季節のデイリーケアに手放せない救世主です。'
        : l === 'fr'
        ? 'Une texture veloutée ultra-riche qui pénètre en quelques secondes sans fini gras. Mon indispensable pour l\'hiver.'
        : l === 'de'
        ? 'Samtig reichhaltig und zieht sekundenschnell ohne Fettfilm ein. Mein absoluter Favorit für den Winter.'
        : l === 'es'
        ? 'Textura aterciopelada y rica que se absorbe al instante sin sensación grasa. Mi imprescindible de invierno.'
        : 'Velvety rich yet absorbs in seconds with zero greasy residue. A true holy grail for winter months.',
      product: i18n.t('The Luxury Cream', '奢华面霜'),
    },
    {
      author: 'Yuka M.',
      location: 'Tokyo, JP',
      quote: l === 'cn'
        ? '极其温和的无泡洁面乳，洗完脸完全不紧绷，敏感肌终于找到了可以长期回购的日常安心款。'
        : l === 'ja'
        ? 'これまで試した中で一番優しい泡立たないクレンザー。洗い上がりのつっぱり感が一切なく、敏感肌でも安心です。'
        : l === 'fr'
        ? 'Le nettoyant sans mousse le plus doux que j\'aie jamais essayé. Zéro tiraillement sur ma peau sensible.'
        : l === 'de'
        ? 'Der sanfteste nicht-schäumende Reiniger aller Zeiten. Absolut kein Spannungsgefühl bei empfindlicher Haut.'
        : l === 'es'
        ? 'El limpiador sin espuma más suave que he probado. Cero tirantez o irritación en mi piel sensible.'
        : 'The gentlest non-foaming cleanser I have ever tried. Zero tightness or irritation on sensitive skin.',
      product: i18n.t('The Gentle Cleanser', '温和洁面乳'),
    },
  ];
});

// FAQ Data across all languages
const faqs = computed(() => {
  const l = i18n.lang;
  return [
    {
      q: l === 'cn' ? 'Peaffee 产品适合敏感肌或孕妇使用吗？'
        : l === 'ja' ? 'Peaffeeの製品は敏感肌や妊娠中でも使用できますか？'
        : l === 'fr' ? 'Les formules Peaffee conviennent-elles aux peaux sensibles ?'
        : l === 'de' ? 'Sind die Peaffee-Formeln für empfindliche Haut geeignet?'
        : l === 'es' ? '¿Son las fórmulas de Peaffee aptas para pieles sensibles?'
        : 'Are Peaffee formulas suitable for sensitive skin?',
      a: l === 'cn' ? '是的。Peaffee 全线配方坚持 100% 植物纯素（Vegan）与零残忍，不含酒精、人工香精、对羟基苯甲酸酯（Parabens）等刺激成分，专为脆弱及敏感屏障调配。'
        : l === 'ja' ? 'はい。全製品が100%ヴィーガン＆クルエルティフリー処方です。アルコールや合成香料、パラベンを使用せず、デリケートな肌にも安心してお使いいただけます。'
        : l === 'fr' ? 'Oui. Toutes nos formules sont 100% véganes, sans cruauté et testées sous contrôle dermatologique, sans parfums synthétiques ni parabènes.'
        : l === 'de' ? 'Ja. Alle Formeln sind dermatologisch getestet, 100% vegan, tierversuchsfrei und frei von synthetischen Duftstoffen oder Parabenen.'
        : l === 'es' ? 'Sí. Todas las fórmulas están testadas dermatológicamente, son 100% veganas, libres de crueldad y sin fragancias sintéticas.'
        : 'Yes. All formulas are dermatologically tested, 100% vegan, cruelty-free, and formulated without synthetic fragrance, parabens, or harsh sulfates.',
    },
    {
      q: l === 'cn' ? '全球发货物流与时效如何？'
        : l === 'ja' ? '世界配送の配送期間と追跡はどうなっていますか？'
        : l === 'fr' ? 'Quels sont les délais et le suivi pour la livraison internationale ?'
        : l === 'de' ? 'Wie funktionieren weltweiter Versand und Sendungsverfolgung?'
        : l === 'es' ? '¿Cómo funciona el envío internacional y su seguimiento?'
        : 'How does global shipping and tracking work?',
      a: l === 'cn' ? '我们支持全球直邮，订单出库后会即时向你的邮箱发送全程物流追踪号。大部分地区在 4-8 个工作日内妥投。满 $75 即享免费包邮。'
        : l === 'ja' ? '追跡番号付きで世界中へ迅速にお届けします。通常4〜8営業日でお手元に到着します。75米ドル以上で送料無料です。'
        : l === 'fr' ? 'Nous livrons dans le monde entier avec un suivi complet. La plupart des commandes arrivent sous 4 à 8 jours ouvrés. Livraison gratuite dès 75 $.'
        : l === 'de' ? 'Wir versenden weltweit mit Sendungsverfolgung. Die Zustellung erfolgt in der Regel innerhalb von 4-8 Werktagen. Kostenloser Versand ab 75 $.'
        : l === 'es' ? 'Enviamos a todo el mundo con seguimiento completo. La mayoría de pedidos llegan en 4-8 días laborables. Envío gratis a partir de 75 $.'
        : 'We ship worldwide with fully tracked courier services. Most orders arrive within 4-8 business days. Free standard shipping is automatically unlocked on orders over $75 USD.',
    },
    {
      q: l === 'cn' ? '购买后如果不满意可以退换吗？'
        : l === 'ja' ? '購入後の返品や交換の保証はありますか？'
        : l === 'fr' ? 'Quelle est votre politique de retour et de garantie ?'
        : l === 'de' ? 'Wie lautet Ihre Rückgabe- und Zufriedenheitsgarantie?'
        : l === 'es' ? '¿Cuál es la política de devoluciones y garantía?'
        : 'What is your return & guarantee policy?',
      a: l === 'cn' ? '我们提供 30 天无忧退换保障。如果您在体验后感到不适合，可随时通过联系页面或邮件联系我们的客服团队申请退换。'
        : l === 'ja' ? '30日間の満足保証をご用意しております。万一お肌に合わない場合は、いつでもサポートチームまでご連絡ください。'
        : l === 'fr' ? 'Nous proposons une garantie de satisfaction de 30 jours. Contactez simplement notre équipe pour un retour simplifié.'
        : l === 'de' ? 'Wir bieten eine 30-tägige Zufriedenheitsgarantie. Wenden Sie sich einfach an unseren Kundenservice.'
        : l === 'es' ? 'Ofrecemos una garantía de satisfacción de 30 días. Si una fórmula no es la adecuada, contacta con nuestro equipo.'
        : 'We offer a 30-Day Happiness Guarantee. If a formula isn’t the right fit for your skin, simply reach out to concierge@peaffee.com for a hassle-free return.',
    },
    {
      q: l === 'cn' ? '日常护肤仪式的建议使用顺序是？'
        : l === 'ja' ? 'おすすめのスキンケア使用順序を教えてください。'
        : l === 'fr' ? 'Quel est l\'ordre d\'application recommandé pour le rituel ?'
        : l === 'de' ? 'In welcher Reihenfolge sollten die Produkte angewendet werden?'
        : l === 'es' ? '¿Cuál es el orden recomendado para el ritual diario?'
        : 'What is the recommended ritual sequence?',
      a: l === 'cn' ? '建议按「温和洁面乳 Cleanse」→「活力精华液 Hydrate」→「奢华面霜 Nourish」的顺序进行早晚护理，锁水滋润效果更持久。'
        : l === 'ja' ? '1. クレンザー（洗顔）→ 2. アクティブセラム（水分補給）→ 3. ラグジュアリークリーム（濃密保湿）の順がおすすめです。'
        : l === 'fr' ? 'Appliquez dans l\'ordre : 1. Nettoyant Doux (Nettoyer) → 2. Sérum Actif (Hydrater) → 3. Crème de Luxe (Nourrir).'
        : l === 'de' ? 'Empfohlene Routine: 1. Sanfter Reiniger → 2. Aktiv-Serum (Hydratisierung) → 3. Luxuscreme (Pflege & Schutz).'
        : l === 'es' ? 'Sigue este orden: 1. Limpiador Suave → 2. Sérum Activo (Hidratar) → 3. Crema de Lujo (Nutrir y Proteger).'
        : 'For optimal results, follow: 1. Gentle Cleanser (Cleanse) → 2. Active Serum (Hydrate) → 3. Luxury Cream (Nourish & Lock Moisture).',
    },
  ];
});

function next() { index.value = (index.value + 1) % 3; }
function prev() { index.value = (index.value + 2) % 3; }

const titleOf = (p) => (p ? i18n.t(p.title_en, p.title_cn) : '');
const ritualTagOf = (p) => (p ? i18n.t(p.ritual_tag_en || p.tag_en, p.ritual_tag_cn || p.tag_cn) : '');
const ritualDesc = (p) => (p ? i18n.t(p.ritual_desc_en || p.desc_en, p.ritual_desc_cn || p.desc_cn) : '');
const money = (cents) => currencyStore.format(cents);

const FALLBACK_RITUAL_SLUGS = ['the-active-serum', 'the-luxury-cream', 'the-gentle-cleanser'];
const ritualProducts = computed(() => {
  const featured = products.value
    .filter((p) => p.featured)
    .sort((a, b) => (a.sort_order ?? 0) - (b.sort_order ?? 0));
  if (featured.length) return featured;
  return FALLBACK_RITUAL_SLUGS
    .map((slug) => products.value.find((p) => p.slug === slug))
    .filter(Boolean);
});

const contact = reactive({ name: '', email: '', interest: '', message: '' });
const contactError = ref('');
const contactSuccess = ref(false);
const sending = ref(false);

async function submitContact() {
  contactError.value = '';
  sending.value = true;
  try {
    await api.post('/inquiries', {
      name: contact.name, email: contact.email, interest: contact.interest, message: contact.message,
    });
    contactSuccess.value = true;
    contact.name = ''; contact.email = ''; contact.interest = ''; contact.message = '';
  } catch (e) {
    contactError.value = e.message;
  } finally {
    sending.value = false;
  }
}

let observer = null;

onMounted(() => {
  timer = setInterval(next, 5000);
  productStore.fetchProducts();

  if (statsRef.value && 'IntersectionObserver' in window) {
    observer = new IntersectionObserver(
      (entries) => {
        if (entries[0].isIntersecting) {
          animateStats();
          observer.disconnect();
        }
      },
      { threshold: 0.3 }
    );
    observer.observe(statsRef.value);
  } else {
    animateStats();
  }
});

onBeforeUnmount(() => {
  clearInterval(timer);
  if (observer) observer.disconnect();
});
</script>
