import { defineStore } from 'pinia';
import api from '../api/client';
import { DEFAULT_CATALOG } from '../data/products';

// Rebranded product photography (label text replaced with PEAFFEE, with new
// bathroom-scene backgrounds) is served from local /assets/rebrand/ instead
// of the R2 originals. Tools stay on their original photos.
const REBRANDED = new Set([
  'body-elixir', 'bodylotion', 'botanical-essence', 'cleanser', 'cloud-rose-quartz-sculptor',
  'cream', 'eyecream', 'hero', 'mask', 'overnight-veil', 'peptide-lift', 'rose-petal-brush',
  'sunscreen', 'toner',
]);

const PRODUCT_MEDIA = {
  'the-cloud-rose-quartz-sculptor': {
    image_url: '/assets/rebrand/cloud-rose-quartz-sculptor-v2.webp',
    secondary_image_url: '/assets/rebrand/cloud-rose-quartz-sculptor-2.webp',
    gallery_images: [
      '/assets/rebrand/cloud-rose-quartz-sculptor-v2.webp',
      '/assets/rebrand/cloud-rose-quartz-sculptor-2.webp',
      '/assets/rebrand/cloud-rose-quartz-sculptor-3.webp',
      '/assets/rebrand/cloud-sculptor-usage-face-v2.webp',
      '/assets/rebrand/cloud-sculptor-scene-gift.webp',
    ],
    editorial: {
      banner: {
        image: '/assets/rebrand/cloud-sculptor-scene-spa.webp',
        eyebrowEn: 'MORNING SANCTUARY RITUAL',
        eyebrowCn: '晨间浴室愈颜仪式',
        titleEn: 'Three quiet minutes to awaken your contours.',
        titleCn: '留三分钟静谧晨光，唤醒紧致通透轮廓。',
        descEn: 'Carved from Grade-A natural rose quartz, the Cloud Sculptor pairs cooling mineral density with fluid cloud-shaped curves made for serums and oils.',
        descCn: '整块天然 A 级粉水晶打磨而成，温润矿晶配合贴合面部曲度的云朵弧线，与植萃精华油相得益彰。',
      },
      stories: [
        {
          step: '01',
          image: '/assets/rebrand/cloud-sculptor-usage-face-v2.webp',
          tagEn: 'Facial Sculpting & De-Puffing',
          tagCn: '面部提拉 · 消肿塑颜',
          titleEn: 'Hug the cheekbones & lift the jawline.',
          titleCn: '云朵双弧贴合颧骨，清晰上扬下颌线。',
          descEn: 'Hold the stone at a gentle 15° angle after applying 3–5 drops of facial oil. Sweep the concave notch from chin to earlobe, then glide the long convex curve outward across the cheeks.',
          descCn: '涂抹 3–5 滴护理油或精华后，以约 15° 轻柔倾角贴合肌肤。先用云朵凹槽由下巴推向耳根，再用大弧面自鼻翼向太阳穴提拉。',
          pointsEn: [
            'Releases morning water retention in under 3 minutes',
            'Boosts botanical serum & facial oil absorption',
            'Mirror-polished bevels glide smoothly without tugging',
          ],
          pointsCn: [
            '3 分钟快速缓解晨起水肿与面部疲态',
            '辅助植萃精华油深层渗透，提升透亮光泽',
            '手工镜面抛光圆角，顺滑贴肤不拉扯角质层',
          ],
        },
        {
          step: '02',
          image: '/assets/rebrand/cloud-sculptor-usage-neck.webp',
          tagEn: 'Neck & Lymphatic Release',
          tagCn: '颈部淋巴 · 经络舒缓',
          titleEn: 'Ease screen tension from jaw to collarbone.',
          titleCn: '沿耳后下行至锁骨，释放肩颈紧绷压力。',
          descEn: 'Finish every facial ritual with slow, feather-light downward strokes along the side of the neck toward the collarbone to encourage healthy lymphatic flow and soften posture tension.',
          descCn: '面部刮拭完成后，顺耳后沿颈侧轻柔向下推至锁骨窝，帮助循环排浊，舒缓长时间伏案带来的颈部僵硬与紧绷感。',
          pointsEn: [
            'Naturally cool stone calms warmth and visible redness',
            'Gently sweeps downward along the sternocleidomastoid line',
            'Ideal pre-sleep tension release with warm or chilled stone',
          ],
          pointsCn: [
            '天然冰润石质即刻舒缓燥热泛红与微循环淤堵',
            '沿颈侧肌肉走向轻柔疏通，缓解筋膜紧张',
            '睡前温水微暖或晨起冷藏后使用，体验更佳',
          ],
        },
        {
          step: '03',
          image: '/assets/rebrand/cloud-sculptor-scene-gift.webp',
          tagEn: 'Craftsmanship & Gift Presentation',
          tagCn: '匠心材质 · 奢宠礼赠',
          titleEn: 'Natural rose quartz, ready to gift or keep.',
          titleCn: '天然粉晶原矿质感，附丝绒便携袋与环保礼盒。',
          descEn: 'Every Peaffee Cloud Sculptor is unique in internal crystalline veining and comes with a custom velvet travel pouch, bilingual ritual guide, and FSC-certified cream presentation box.',
          descCn: '每一块 Peaffee 云朵粉晶均拥有独一无二的天然云雾晶体纹理；出厂即配定制丝绒便携收纳袋与中英双语手法指南，自用或礼赠皆显格调。',
          pointsEn: [
            '100% Grade-A natural rose quartz — zero dyes or resin',
            'Includes brushed velvet drawstring pouch for safe storage',
            'Plastic-free cream rigid gift box option available above',
          ],
          pointsCn: [
            '100% 天然 A 级粉水晶原石切割，无注胶无染色',
            '随单附赠柔感丝绒抽绳保护袋，方便差旅随身携带',
            '支持上方勾选「奢宠礼盒仪式装」，配烫金硬盒与棉质丝带',
          ],
        },
      ],
    },
  },
  'the-rose-quartz-facial-guasha': {
    image_url: '/assets/rebrand/rose-quartz-roller-guasha.webp',
    secondary_image_url: '/assets/rebrand/rose-quartz-roller-guasha-2.webp',
    gallery_images: [
      '/assets/rebrand/rose-quartz-roller-guasha.webp',
      '/assets/rebrand/rose-quartz-roller-guasha-2.webp',
      '/assets/rebrand/rose-quartz-roller-guasha-3.webp',
      '/assets/rebrand/rose-quartz-roller-guasha-usage.webp',
    ],
  },
  'the-rose-petal-detangling-brush': {
    image_url: '/assets/rebrand/rose-petal-brush.webp',
    secondary_image_url: '/assets/rebrand/rose-petal-brush-2.webp',
    gallery_images: [
      '/assets/rebrand/rose-petal-brush.webp',
      '/assets/rebrand/rose-petal-brush-2.webp',
      '/assets/rebrand/rose-petal-brush-3.webp',
      '/assets/rebrand/rose-petal-brush-lifestyle.webp',
      '/assets/rebrand/rose-petal-brush-gift.webp',
    ],
    editorial: {
      banner: {
        image: '/assets/rebrand/rose-petal-brush-spa.webp',
        eyebrowEn: 'MORNING SANCTUARY RITUAL',
        eyebrowCn: '晨间浴室护发仪式',
        titleEn: 'Effortless root lift, wrapped in rose-petal calm.',
        titleCn: '玫瑰镂空轻抚发丝，晨起轻松梳出蓬松高颅顶。',
        descEn: 'Blending a breathable hollow rose-petal spiral with a 10° concave cushion and faceted center crystal, every stroke detangles smoothly without tugging or static.',
        descCn: '灵动花瓣镂空结构配合 10° 贴合凹面与弹性圆头梳齿，如轻风般舒缓发结与头皮紧绷，让每日梳发成为自在疗愈时刻。',
      },
      stories: [
        {
          step: '01',
          image: '/assets/rebrand/rose-petal-brush-lifestyle.webp',
          tagEn: '10° Concave Lift & Detangling',
          tagCn: '10° 凹面弧度 · 蓬松高颅顶',
          titleEn: 'Follows your natural crown curve for airy root volume.',
          titleCn: '专为头型曲线设计的 10° 凹面，轻梳发根即刻立体蓬松。',
          descEn: 'Engineered with a gentle 10° concave head that hugs the contour of your scalp, flexible ball-tipped bristles reach beneath the top layer to support roots and leave flat hair naturally lifted all day.',
          descCn: '贴合头部曲率的 10° 弧形梳面，使弹性梳齿深入发根支撑发丝；无论是细软扁塌还是厚重长发，都能轻松梳出自然空气感。',
          pointsEn: [
            'Detangles knots smoothly without snagging or breakage',
            'Lifts the crown naturally for lasting effortless volume',
            'Ideal for dry styling, blow-drying, or wet hair care',
          ],
          pointsCn: [
            '高弹圆齿遇结即松，大幅减少拉扯断发与毛躁静电',
            '贴合头顶弧度支撑发根，视觉增发更显轻盈脸小',
            '镂空透气风道设计，吹发造型受热更均匀省时',
          ],
        },
        {
          step: '02',
          image: '/assets/rebrand/rose-petal-brush-2.webp',
          tagEn: 'Hollow Rose Cushion & Scalp Relief',
          tagCn: '镂空花瓣气垫 · 温和舒压不积发',
          titleEn: 'Breathable spiral rebound that massages as it glides.',
          titleCn: '内置弹性镂空回弹结构，每一次梳理皆如轻柔头皮按摩。',
          descEn: 'Unlike stiff solid paddle brushes, the open rose-petal spiral flexes gently with every pass, cushioning pressure on sensitive scalps while staying airy, clean, and easy to rinse.',
          descCn: '开放式玫瑰花瓣镂空梳身具备独立回弹缓冲力，分散下压力度不刺痛敏感头皮，同时通透不易积发积尘，水洗一冲即净。',
          pointsEn: [
            'Flexible hollow spiral cushions sensitive scalp points',
            'Rounded bristle tips stimulate microcirculation gently',
            'Open-vent silhouette rinses clean in seconds',
          ],
          pointsCn: [
            '玫瑰螺旋镂空可随头皮起伏弹性缓冲，舒缓头部疲劳',
            '圆润触点轻揉头皮穴位，早晚梳理倍感放松解压',
            '通透不藏发丝，日常清理与水洗养护省心卫生',
          ],
        },
        {
          step: '03',
          image: '/assets/rebrand/rose-petal-brush-gift.webp',
          tagEn: 'Pearlescent Craft & Gift Presentation',
          tagCn: '珠光细节 · 奢宠礼盒随行',
          titleEn: 'Matte-shimmer dusty rose, crafted to keep or gift.',
          titleCn: '细腻珠光雾面粉与切面水晶点缀，附丝绒袋与环保礼盒。',
          descEn: 'Finished in soft pearlescent dusty rose with a faceted iridescent center crystal and ergonomic hanging handle, each brush pairs effortlessly with our velvet drawstring pouch and cream presentation box.',
          descCn: '温润细磨珠光粉握柄不硌手，背面镶嵌闪耀切面水晶与便捷挂孔；可搭配柔感丝绒收纳袋与烫金棉带礼盒，自用或礼赠皆出众。',
          pointsEn: [
            'Ergonomic contoured handle with integrated hanging loop',
            'Faceted iridescent crystal centerpiece catches morning light',
            'Pairs with brushed velvet pouch and rigid gift box option',
          ],
          pointsCn: [
            '符合人体工学圆润手柄与挂孔设计，久梳轻盈不累手',
            '花芯处镶嵌精致切面水晶，光影流转尽显仪式感',
            '支持上方勾选「奢宠礼盒仪式装」，配丝绒袋与棉带礼盒',
          ],
        },
      ],
    },
  },
};

export function rebrandImage(url) {
  if (!url) return url;
  const m = String(url).match(/\/assets\/([A-Za-z0-9_-]+)\.(webp|png|jpe?g)(?:[?#].*)?$/i);
  if (m && REBRANDED.has(m[1].toLowerCase())) {
    return `/assets/rebrand/${m[1]}.webp`;
  }
  return url;
}

function withRebrand(products) {
  return (products || []).map((p) => ({
    ...p,
    image_url: rebrandImage(p.image_url),
    ...(PRODUCT_MEDIA[p.slug] || {}),
  }));
}

export const useProductStore = defineStore('products', {
  state: () => ({
    list: withRebrand(DEFAULT_CATALOG),
    loading: false,
    loaded: false,
  }),
  getters: {
    bySlug: (state) => new Map(state.list.map((p) => [p.slug, p])),
  },
  actions: {
    async fetchProducts(force = false) {
      if (this.loaded && !force) return this.list;
      this.loading = true;
      try {
        const data = await api.get('/products');
        if (data?.products?.length) {
          this.list = withRebrand(data.products);
          this.loaded = true;
        }
      } catch (err) {
        console.warn('API unavailable, keeping default catalog fallback:', err.message);
      } finally {
        this.loading = false;
      }
      return this.list;
    },
    getProduct(slug) {
      return this.bySlug.get(slug);
    },
  },
});
