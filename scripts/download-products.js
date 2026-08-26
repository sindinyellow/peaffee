import fs from 'fs';
import path from 'path';
import https from 'https';

const PRODUCTS = [
  {
    id: 1,
    title_en: 'The Soft Bristle Body Brush',
    title_cn: '软毛身体刷',
    url: 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets/soft-bristle-body-brush.webp'
  },
  {
    id: 2,
    title_en: 'The Cloud Rose Quartz Sculptor',
    title_cn: '云朵粉晶焕肤板',
    url: 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets/cloud-rose-quartz-sculptor.webp'
  },
  {
    id: 3,
    title_en: 'The Heart Rose Quartz Sculptor',
    title_cn: '心形粉晶焕肤板',
    url: 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets/heart-rose-quartz-sculptor.webp'
  },
  {
    id: 4,
    title_en: 'The Rose Quartz Facial Gua Sha',
    title_cn: '粉水晶玉石面部刮痧板',
    url: 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets/rose-quartz-facial-guasha.webp'
  },
  {
    id: 5,
    title_en: 'The Rose Quartz Ritual Set',
    title_cn: '粉色爱心刮痧板套装',
    url: 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets/rose-quartz-ritual-set.webp'
  },
  {
    id: 6,
    title_en: 'The Amethyst Sculpting Board',
    title_cn: '天然紫晶焕肤板',
    url: 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets/amethyst-sculpting-board.webp'
  },
  {
    id: 7,
    title_en: 'The Multi-Curve Amethyst Sculptor',
    title_cn: '多曲线紫晶刮痧板',
    url: 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets/amethyst-facial-guasha.webp'
  },
  {
    id: 8,
    title_en: 'The Authentic Green Jade Sculptor',
    title_cn: '天然绿玉面部刮痧板',
    url: 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets/jade-facial-guasha.webp'
  },
  {
    id: 9,
    title_en: 'The Boar Bristle Botanical Body Brush',
    title_cn: '天然猪鬃植物木柄沐浴刷',
    url: 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets/botanical-bath-brush.webp'
  },
  {
    id: 10,
    title_en: 'The Amethyst Sculptor Ritual Detail',
    title_cn: '紫晶焕肤板场景细节大图',
    url: 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets/amethyst-rejuvenating-detail.webp'
  }
];

const outputDir = path.resolve('downloaded_product_images');
if (!fs.existsSync(outputDir)) {
  fs.mkdirSync(outputDir, { recursive: true });
}

function downloadFile(url, destPath) {
  return new Promise((resolve, reject) => {
    const file = fs.createWriteStream(destPath);
    https.get(url, (response) => {
      if (response.statusCode !== 200) {
        reject(new Error(`Failed to download ${url}: Status Code ${response.statusCode}`));
        return;
      }
      response.pipe(file);
      file.on('finish', () => {
        file.close(() => resolve(destPath));
      });
    }).on('error', (err) => {
      fs.unlink(destPath, () => {});
      reject(err);
    });
  });
}

async function main() {
  console.log(`🚀 开始下载产品高清图片到本地: ${outputDir}\n`);
  for (const item of PRODUCTS) {
    const safeEn = item.title_en.replace(/[^a-zA-Z0-9_-]/g, '_');
    const safeCn = item.title_cn.replace(/[^a-zA-Z0-9_\u4e00-\u9fa5-]/g, '_');
    const fileName = `${String(item.id).padStart(2, '0')}_${safeCn}_${safeEn}.webp`;
    const destPath = path.join(outputDir, fileName);

    try {
      await downloadFile(item.url, destPath);
      const stats = fs.statSync(destPath);
      console.log(`✅ [下载成功] ${fileName} (${(stats.size / 1024).toFixed(1)} KB)`);
    } catch (err) {
      console.error(`❌ [下载失败] ${item.title_cn}:`, err.message);
    }
  }

  console.log('\n🎉 所有产品图片已全部下载完成！');
  console.log(`📁 存放路径：${outputDir}`);
}

main();
