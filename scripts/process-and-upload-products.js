import 'dotenv/config';
import fs from 'fs';
import path from 'path';
import sharp from 'sharp';
import { S3Client, PutObjectCommand, HeadObjectCommand } from '@aws-sdk/client-s3';

const { R2_ENDPOINT, R2_BUCKET, R2_ACCESS_KEY_ID, R2_SECRET_ACCESS_KEY, R2_CUSTOM_DOMAIN } = process.env;

if (!R2_ENDPOINT || !R2_BUCKET || !R2_ACCESS_KEY_ID || !R2_SECRET_ACCESS_KEY) {
  console.error('❌ 缺少 R2 配置：请在 .env 中设置 R2_ENDPOINT / R2_BUCKET / R2_ACCESS_KEY_ID / R2_SECRET_ACCESS_KEY');
  process.exit(1);
}

const s3 = new S3Client({
  region: 'auto',
  endpoint: R2_ENDPOINT,
  credentials: { accessKeyId: R2_ACCESS_KEY_ID, secretAccessKey: R2_SECRET_ACCESS_KEY },
});

const IMAGE_MAPPINGS = [
  { src: '云朵粉晶焕肤板.jpg', targetName: 'cloud-rose-quartz-sculptor' },
  { src: '心形粉晶焕肤板.jpg', targetName: 'heart-rose-quartz-sculptor' },
  { src: '粉水晶玉石面部刮痧板.jpg', targetName: 'rose-quartz-facial-guasha' },
  { src: '粉色爱心刮痧板套装.jpg', targetName: 'rose-quartz-ritual-set' },
  { src: '紫晶焕肤板.jpg', targetName: 'amethyst-sculpting-board' },
  { src: '紫色刮痧板.jpg', targetName: 'amethyst-facial-guasha' },
  { src: '紫色换肤板详情图.jpg', targetName: 'amethyst-rejuvenating-detail' },
  { src: '面部刮痧板.jpg', targetName: 'jade-facial-guasha' },
  { src: '沐浴刷.jpg', targetName: 'botanical-bath-brush' },
  { src: '软毛身体刷.jpg', targetName: 'soft-bristle-body-brush' }
];

const pictureDir = path.resolve('../picture');
const assetsDir = path.resolve('assets');

if (!fs.existsSync(assetsDir)) {
  fs.mkdirSync(assetsDir, { recursive: true });
}

async function isObjectOnR2(key) {
  try {
    await s3.send(new HeadObjectCommand({ Bucket: R2_BUCKET, Key: key }));
    return true;
  } catch (e) {
    return false;
  }
}

async function processAndUpload() {
  console.log('🚀 开始处理并上传新产品图片至 Cloudflare R2 对象存储...\n');
  console.log(`存储桶: ${R2_BUCKET}`);
  console.log(`CDN 域名: ${R2_CUSTOM_DOMAIN}\n`);

  const results = [];

  for (const item of IMAGE_MAPPINGS) {
    const inputPath = path.join(pictureDir, item.src);
    if (!fs.existsSync(inputPath)) {
      console.error(`❌ 文件不存在: ${inputPath}`);
      continue;
    }

    const webpKey = `assets/${item.targetName}.webp`;
    const localWebpPath = path.join(assetsDir, `${item.targetName}.webp`);

    // 1. 生成高质量 WebP 格式
    const webpBuffer = await sharp(inputPath)
      .resize(1200, 1200, { fit: 'inside', withoutEnlargement: true })
      .webp({ quality: 82, effort: 6 })
      .toBuffer();

    fs.writeFileSync(localWebpPath, webpBuffer);

    // 2. 检查并上传 WebP 到 R2
    const alreadyUploaded = await isObjectOnR2(webpKey);
    if (!alreadyUploaded) {
      console.log(`📸 上传中: ${item.src} -> ${webpKey} (${(webpBuffer.length / 1024).toFixed(1)} KB)`);
      await s3.send(new PutObjectCommand({
        Bucket: R2_BUCKET,
        Key: webpKey,
        Body: webpBuffer,
        ContentType: 'image/webp',
        CacheControl: 'public, max-age=31536000, immutable'
      }));
      console.log(`  ✅ [R2 WebP 上传成功] ${R2_CUSTOM_DOMAIN}/${webpKey}`);
    } else {
      console.log(`⚡ [已存在跳过] ${webpKey}`);
    }

    const webpUrl = `${R2_CUSTOM_DOMAIN}/${webpKey}`;
    results.push({
      src: item.src,
      targetName: item.targetName,
      webpUrl,
      webpSizeKb: (webpBuffer.length / 1024).toFixed(1)
    });
  }

  console.log('\n----------------------------------------------------');
  console.log(`🎉 全部 ${results.length} 张产品 WebP 图片确认完毕！`);
  console.log('----------------------------------------------------\n');

  // 验证 CDN URL 可访问性
  console.log('🔍 验证 CDN 图片公网访问连通性...');
  for (const r of results) {
    try {
      const res = await fetch(r.webpUrl, { method: 'HEAD' });
      if (res.ok) {
        console.log(`✅ [HTTP ${res.status}] 连通正常 (${r.webpSizeKb} KB): ${r.webpUrl}`);
      } else {
        console.warn(`⚠️ [HTTP ${res.status}] 访问状态非 200: ${r.webpUrl}`);
      }
    } catch (e) {
      console.error(`❌ 请求错误: ${r.webpUrl}`, e.message);
    }
  }
}

processAndUpload().catch(err => {
  console.error('❌ 执行失败:', err);
  process.exit(1);
});
