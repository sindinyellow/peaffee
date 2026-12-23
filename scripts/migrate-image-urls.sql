-- 把数据库里的图片地址统一到新图片域名。先备份数据库，并先运行
-- `node scripts/sync-images-to-r2.js` 和 `--uploads <上传目录>`，确认图片已在 R2。
-- 用法: psql -v ON_ERROR_STOP=1 -v base=https://img.example.com -f scripts/migrate-image-urls.sql
BEGIN;

UPDATE products SET image_url = :'base' || regexp_replace(image_url, '^https://pub-[0-9a-f]+\.r2\.dev', '')
WHERE image_url ~ '^(https://pub-[0-9a-f]+\.r2\.dev)?/(assets/|uploads/product-)';

UPDATE order_items SET image_url = :'base' || regexp_replace(image_url, '^https://pub-[0-9a-f]+\.r2\.dev', '')
WHERE image_url ~ '^(https://pub-[0-9a-f]+\.r2\.dev)?/(assets/|uploads/product-)';

COMMIT;
