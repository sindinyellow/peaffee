/**
 * 把前端引用、但原先由 Nginx 提供的图片同步到 R2（保留目录结构）。部署前端之前运行。
 *   node scripts/sync-images-to-r2.js                          # 同步 public/assets 下的素材
 *   node scripts/sync-images-to-r2.js --uploads <上传目录>      # 迁移历史上传的商品图
 * 上传目录里只处理 product-*；wu-* 是付款凭证，绝不能进公开存储桶。
 * 已存在的同名文件会跳过，不覆盖（换图请用新文件名，因为缓存为一年）。
 */
import 'dotenv/config';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { S3Client, PutObjectCommand } from '@aws-sdk/client-s3';

const { R2_ENDPOINT, R2_BUCKET, R2_ACCESS_KEY_ID, R2_SECRET_ACCESS_KEY } = process.env;
if (!R2_ENDPOINT || !R2_BUCKET || !R2_ACCESS_KEY_ID || !R2_SECRET_ACCESS_KEY) {
  console.error('缺少 R2 配置：请在 .env 中设置 R2_ENDPOINT / R2_BUCKET / R2_ACCESS_KEY_ID / R2_SECRET_ACCESS_KEY');
  process.exit(1);
}

const MIME = { '.webp': 'image/webp', '.png': 'image/png', '.jpg': 'image/jpeg', '.jpeg': 'image/jpeg', '.gif': 'image/gif' };
const s3 = new S3Client({
  region: 'auto',
  endpoint: R2_ENDPOINT,
  forcePathStyle: true,
  requestChecksumCalculation: 'WHEN_REQUIRED',
  credentials: { accessKeyId: R2_ACCESS_KEY_ID, secretAccessKey: R2_SECRET_ACCESS_KEY },
});

const flag = process.argv.indexOf('--uploads');
let files;
if (flag > -1) {
  const dir = process.argv[flag + 1];
  if (!dir) {
    console.error('用法: --uploads <上传目录>');
    process.exit(1);
  }
  files = fs.readdirSync(dir).filter((f) => f.startsWith('product-')).map((f) => [path.join(dir, f), `uploads/${f}`]);
} else {
  const assets = path.join(path.dirname(fileURLToPath(import.meta.url)), '../public/assets');
  const names = fs.readdirSync(path.join(assets, 'rebrand')).map((f) => `rebrand/${f}`);
  names.push('generated/spa-routine-scene-2.jpg');
  files = names.map((f) => [path.join(assets, f), `assets/${f}`]);
}

let uploaded = 0;
let skipped = 0;
let failed = 0;
for (const [file, key] of files) {
  const type = MIME[path.extname(file).toLowerCase()];
  if (!type) continue;
  try {
    await s3.send(new PutObjectCommand({
      Bucket: R2_BUCKET,
      Key: key,
      Body: fs.readFileSync(file),
      ContentType: type,
      CacheControl: 'public, max-age=31536000, immutable',
      IfNoneMatch: '*',
    }));
    uploaded++;
    console.log(`✅ ${key}`);
  } catch (err) {
    if (err.$metadata?.httpStatusCode === 412) {
      skipped++;
    } else {
      failed++;
      console.error(`❌ ${key}: ${err.message}`);
    }
  }
}
console.log(`完成：上传 ${uploaded}，已存在跳过 ${skipped}，失败 ${failed}`);
process.exit(failed ? 1 : 0);
