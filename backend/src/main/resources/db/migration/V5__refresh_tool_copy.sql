-- One-time copy refresh for the crystal & bath tool line.
-- The product seeder is insert-only (see DataSeeder), so text rewritten in
-- seed-products.json does not reach existing rows on its own. This brings the
-- nine tool descriptions in line with the seed: material, shape and usage only,
-- without certification, percentage or efficacy claims.

UPDATE products SET
  active_cn = '天然粉晶',
  active_en = 'Natural rose quartz',
  desc_cn = '天然粉晶手工打磨，云朵弧线贴合下颌与颧骨轮廓，适合晨起轻柔消肿、舒缓面部紧绷。',
  desc_en = 'Hand-polished from natural rose quartz, with cloud-shaped curves that follow the jaw and cheekbones for gentle morning de-puffing and easing facial tension.',
  grid_desc_cn = '天然粉晶云朵弧线，贴合面部轮廓，舒缓紧绷、帮助晨起消肿。',
  ritual_desc_cn = '天然粉晶云朵流线，贴合面部轮廓，轻松完成日常推刮。',
  ritual_desc_en = 'Cloud-curved rose quartz that follows your contours for an easy daily sculpting routine.',
  skin_cn = '所有肤质，尤其适合晨起水肿与下颌紧绷时使用。',
  skin_en = 'All skin types; especially nice for morning puffiness and a tense jaw.',
  usage_cn = '洁面后取 3-5 滴面部油涂抹，将云朵凹弧沿下颌线向耳根提拉，凸弧沿颧骨向外舒展。',
  usage_en = 'Apply 3-5 drops of face oil. Glide the cloud curves upward from jawline to earlobes, and outward across the cheekbones.',
  updated_at = now()
WHERE slug = 'the-cloud-rose-quartz-sculptor';

UPDATE products SET
  active_cn = '天然粉晶',
  active_en = 'Natural rose quartz',
  desc_cn = '心形天然粉晶板：凹槽贴合下颌线，圆弧边缘用于面颊与额头，尖端可在眉骨与眼周轻柔按压。',
  desc_en = 'Heart-shaped natural rose quartz. The notch hugs the jawline, the rounded edges sweep the cheeks and forehead, and the tip works gently around the brow and under-eye.',
  grid_desc_cn = '经典心形凹槽贴合下颌线，圆弧与尖端兼顾全脸与局部。',
  ritual_desc_cn = '心形凹槽贴合下颌线条，尖端适合眼周轻柔按压。',
  ritual_desc_en = 'Heart-contour rose quartz for jawline strokes and gentle pressure around the eyes.',
  skin_cn = '所有肤质，尤其适合主要护理下颌线的使用者。',
  skin_en = 'All skin types; a good choice if you mostly work along the jawline.',
  updated_at = now()
WHERE slug = 'the-heart-rose-quartz-sculptor';

UPDATE products SET
  active_cn = '天然粉晶',
  active_en = 'Natural rose quartz',
  desc_cn = '经典翼型天然粉晶刮痧板，贴肤微凉顺滑，长边适合在颈部、下颌与额头大面积推刮。',
  desc_en = 'The classic wing-shaped gua sha in natural rose quartz. Cool and smooth against the skin, with long edges for broad strokes over the neck, jaw and forehead.',
  grid_desc_cn = '经典翼型粉晶刮痧板，适合全脸大面积推刮，贴肤微凉。',
  grid_desc_en = 'The classic wing-shaped rose quartz gua sha for all-over facial strokes.',
  ritual_desc_cn = '经典翼型粉晶，贴肤微凉，适合全脸日常护理。',
  ritual_desc_en = 'Classic cool rose quartz gua sha for a calm, all-over facial routine.',
  skin_cn = '所有肤质，适合第一次尝试刮痧的使用者。',
  skin_en = 'All skin types; a good first gua sha if you are new to the technique.',
  tag_cn = '经典翼型',
  tag_en = 'Classic Wing Shape',
  updated_at = now()
WHERE slug = 'the-rose-quartz-facial-guasha';

UPDATE products SET
  active_cn = '天然粉晶',
  active_en = 'Natural rose quartz',
  desc_cn = '两件粉晶器具组成的礼盒：心形板用于全脸大面积推刮，小巧的精细石用于眼周与眉骨等局部，附礼盒包装。',
  desc_en = 'Two rose quartz tools in one gift set: the heart sculptor for broad contour strokes and a small precision stone for detail work around the eyes and brow. Comes in a presentation box.',
  grid_desc_cn = '心形粉晶板配精细雕塑石，全脸与局部兼顾，附礼盒。',
  ritual_desc_cn = '两件式粉晶礼盒，兼顾全脸推刮与局部细节按压。',
  ritual_desc_en = 'A two-piece rose quartz set for full-face strokes and gentle detail work.',
  skin_cn = '所有肤质，送礼自用皆宜。',
  skin_en = 'All skin types; a thoughtful gift or a complete set for yourself.',
  usage_cn = '心形板用于全脸大面积推刮，精细石用于眼周、眉骨与鼻翼两侧的轻柔按压。',
  usage_en = 'Use the heart sculptor for broad strokes along the face, and the precision stone for gentle pressure around the eyes and brow.',
  updated_at = now()
WHERE slug = 'the-rose-quartz-ritual-set';

UPDATE products SET
  active_cn = '天然紫水晶',
  active_en = 'Natural amethyst',
  desc_cn = '天然深紫水晶整石切割，贴肤凉感明显，特别适合晨起消肿时使用。',
  desc_en = 'Cut from natural deep-violet amethyst. The stone stays noticeably cool against the skin, which makes it a favourite for morning de-puffing.',
  grid_desc_cn = '天然深紫水晶，贴肤凉感明显，适合晨起消肿。',
  grid_desc_en = 'Naturally cool amethyst, a favourite for morning de-puffing.',
  ritual_desc_cn = '天然紫晶贴肤微凉，适合清爽的晨间护理。',
  ritual_desc_en = 'Naturally cool amethyst for a refreshing morning routine.',
  skin_cn = '所有肤质，尤其适合天热或晨起浮肿时使用。',
  skin_en = 'All skin types; especially nice on warm mornings or puffy days.',
  usage_cn = '可冷藏（勿冷冻）5-10 分钟增强凉感，沿面颊轮廓由内向外、由下巴至耳后平缓刮拭。',
  usage_en = 'For extra coolness, chill in the fridge (not the freezer) for 5-10 minutes. Glide gently along the facial contours.',
  updated_at = now()
WHERE slug = 'the-amethyst-sculpting-board';

UPDATE products SET
  active_cn = '天然紫水晶',
  active_en = 'Natural amethyst',
  desc_cn = '天然紫水晶多弧度刮痧板：平滑边用于提拉推刮，波纹边适合沿咬肌与太阳穴梳理放松。',
  desc_en = 'Natural purple amethyst with several curves on one tool: a smooth edge for lifting strokes and a ridged edge for working along the jaw and temples.',
  grid_desc_cn = '多弧度紫水晶刮痧板，适合放松咬肌与太阳穴。',
  grid_desc_en = 'Multi-curve amethyst for easing tension along the jaw and temples.',
  ritual_desc_cn = '多角度紫水晶，舒缓咬肌与太阳穴的紧绷感。',
  ritual_desc_en = 'Multi-curve amethyst for relaxing tight jaw and temple muscles.',
  skin_cn = '所有肤质，尤其适合咬肌紧绷、容易疲劳的使用者。',
  skin_en = 'All skin types; good if you hold tension in your jaw or temples.',
  updated_at = now()
WHERE slug = 'the-amethyst-facial-guasha';

UPDATE products SET
  active_cn = '天然绿玉',
  active_en = 'Natural green jade',
  desc_cn = '天然绿玉手工打磨，传统刮痧最常用的石材。质地致密顺滑，握感沉稳。',
  desc_en = 'Hand-polished from natural green jade, the stone most associated with traditional gua sha. Dense and smooth, with a calm weight in the hand.',
  grid_desc_cn = '传统天然绿玉刮痧板，质地致密，握感沉稳。',
  grid_desc_en = 'Traditional green jade gua sha, dense and smooth in the hand.',
  ritual_desc_cn = '经典天然绿玉，适合温和的传统推刮手法。',
  ritual_desc_en = 'Classic green jade for gentle, traditional contour strokes.',
  skin_cn = '所有肤质，适合偏爱传统手法的温和日常护理。',
  skin_en = 'All skin types; a classic choice for a gentle, traditional routine.',
  tag_cn = '天然绿玉',
  tag_en = 'Natural Green Jade',
  updated_at = now()
WHERE slug = 'the-jade-facial-guasha';

UPDATE products SET
  active_cn = '荷木手柄、天然猪鬃毛',
  active_en = 'Lotus wood handle, natural boar bristles',
  desc_cn = '荷木弧形长柄沐浴刷，配天然猪鬃毛。长柄可轻松刷到背部中间，鬃毛温和去除干燥粗糙的角质。',
  desc_en = 'A curved lotus-wood bath brush with natural bristles. The long handle reaches the middle of your back, and the bristles gently polish away dry, rough skin.',
  grid_desc_cn = '荷木长柄配天然鬃毛，轻松刷到背部，温和去除粗糙角质。',
  ritual_desc_cn = '长柄荷木刷，轻松刷到背部，让身体肌肤更细滑。',
  ritual_desc_en = 'Long-reach lotus-wood brush for the back and smoother body skin.',
  skin_cn = '中性至粗糙的身体肌肤，尤其是干燥或粗糙的部位。',
  skin_en = 'Normal to rough body skin, especially dry or bumpy areas.',
  usage_cn = '可配合沐浴露湿刷起泡清洁，或沐浴前干刷，从四肢向心脏方向以画圈方式轻刷。',
  updated_at = now()
WHERE slug = 'the-botanical-bath-brush';

UPDATE products SET
  desc_cn = '超细高密软毛，触感轻柔，遇水快速打出绵密泡沫，温和清洁不刮擦。',
  desc_en = 'Ultra-dense, very soft microfilament bristles that whip body wash into a rich lather and clean gently, without scratching.',
  grid_desc_cn = '超柔高密软毛，快速打出绵密泡沫，温和清洁。',
  ritual_desc_cn = '绵密柔泡，温和清洁全身肌肤。',
  updated_at = now()
WHERE slug = 'the-soft-bristle-body-brush';
