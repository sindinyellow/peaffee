<template>
  <div>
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
  </div>
</template>

<script setup>
import { useI18n } from '../../stores/i18n';

const i18n = useI18n();
</script>
