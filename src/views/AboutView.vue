<template>
  <div class="shop-page">
    <SiteHeader />
    <main>
      <section class="about-hero">
        <div class="shop-container">
          <span class="shop-eyebrow">Peaffee</span>
          <h1 class="about-title">{{ i18n.t('Natural stone and wood, for the rituals you return to.', '天然晶石与木材，为值得反复的日常仪式而做。') }}</h1>
          <p class="about-lead">{{ i18n.t('Peaffee began with a simple belief: caring for yourself should feel like a ritual, not a chore. A cool stone in the morning, a brush in the bath. A few unhurried minutes that are yours.', 'Peaffee 始于一个朴素的信念：照顾自己应当是一种仪式，而不是一件差事。清晨一块微凉的晶石，沐浴时一把木刷，几分钟只属于自己的从容时光。') }}</p>
        </div>
      </section>

      <section class="about-section about-narrow">
        <div class="shop-container">
          <h2>{{ i18n.t('Our philosophy', '我们的理念') }}</h2>
          <p>{{ i18n.t('We make a small number of tools and try to make each one well: natural rose quartz, amethyst and jade for the face, and lotus-wood brushes for the body. No refills, no expiry date, just tools that get better with use.', '我们只做少数几件器具，并努力把每一件做好：面部用天然粉晶、紫晶与玉石，身体用荷木沐浴刷。无需补货，没有保质期，只有越用越顺手的器具。') }}</p>
          <p>{{ i18n.t('From our care team to our packaging, we try to treat every step the same way: gently, deliberately, and with the long view.', '从客服团队到产品包装，我们努力以同样的方式对待每一个环节：温柔、专注、着眼长远。') }}</p>
        </div>
      </section>

      <section class="about-section about-values">
        <div class="shop-container">
          <div class="about-values-grid">
            <div class="about-value">
              <h3>{{ i18n.t('Natural materials', '天然材质') }}</h3>
              <p>{{ i18n.t('Natural stone and wood, so every piece carries its own colour, veining and grain.', '取自天然晶石与木材，每一件都带着自己的颜色、纹理与木纹。') }}</p>
            </div>
            <div class="about-value">
              <h3>{{ i18n.t('Hand-finished', '手工打磨') }}</h3>
              <p>{{ i18n.t('Edges and curves are polished by hand until they glide over the skin without dragging.', '边缘与弧线经手工打磨，直到能在肌肤上顺滑滑动、不拉扯。') }}</p>
            </div>
            <div class="about-value">
              <h3>{{ i18n.t('Thoughtful care', '贴心护理') }}</h3>
              <p>{{ i18n.t('A real person answers your questions about choosing a tool and how to use it.', '由真人解答你关于器具选择与使用手法的问题。') }}</p>
            </div>
          </div>
        </div>
      </section>

      <section class="about-cta">
        <div class="shop-container">
          <h2>{{ i18n.t('Begin your ritual.', '开启你的护理仪式。') }}</h2>
          <router-link to="/shop" class="shop-button shop-button-dark">{{ i18n.t('Shop the collection', '查看产品系列') }}</router-link>
        </div>
      </section>
    </main>
    <SiteFooter />
  </div>
</template>

<script setup>
import SiteHeader from '../components/site/SiteHeader.vue';
import SiteFooter from '../components/site/SiteFooter.vue';
import { useI18n } from '../stores/i18n';

const i18n = useI18n();
</script>

<style scoped>
.about-hero {
    padding: 120px 0 72px;
    text-align: center;
    background: linear-gradient(to bottom, var(--shop-sand), transparent);
}
.about-title {
    font-family: var(--font-serif);
    font-size: 52px;
    font-weight: 400;
    line-height: 1.15;
    max-width: 760px;
    margin: 16px auto 0;
}
.about-lead {
    margin: 26px auto 0;
    max-width: 560px;
    font-size: 15px;
    line-height: 1.85;
    color: var(--shop-muted);
}
.about-narrow { max-width: 680px; }
.about-section { padding: 76px 0; }
.about-section h2 {
    font-family: var(--font-serif);
    font-size: 30px;
    font-weight: 400;
    margin: 0 0 22px;
}
.about-section p {
    font-size: 14px;
    line-height: 1.9;
    color: var(--shop-muted);
    margin: 0 0 16px;
}
.about-values { background: var(--shop-sand); }
.about-values-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 40px;
}
.about-value h3 {
    font-family: var(--font-serif);
    font-size: 20px;
    font-weight: 600;
    margin: 0 0 10px;
}
.about-value p {
    font-size: 13px;
    line-height: 1.7;
    color: var(--shop-muted);
    margin: 0;
}
.about-cta {
    text-align: center;
    padding: 96px 0 110px;
}
.about-cta h2 {
    font-family: var(--font-serif);
    font-size: 38px;
    font-weight: 400;
    margin: 0 0 28px;
}
@media (max-width: 700px) {
    .about-hero { padding: 84px 0 56px; }
    .about-title { font-size: 38px; }
    .about-section { padding: 56px 0; }
    .about-values-grid { grid-template-columns: 1fr; gap: 40px; }
    .about-cta { padding: 72px 0 90px; }
}
</style>
