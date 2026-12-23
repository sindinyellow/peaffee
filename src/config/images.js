/**
 * 全站图片域名的唯一配置处（Cloudflare R2）。
 * 更换域名只改 IMAGE_BASE 这一行（不带结尾斜杠），index.html 由 vite.config.js 同步替换。
 */
// 旧域名，仅用于识别数据库里尚未迁移的地址。
const LEGACY_BASE = 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev';

export const IMAGE_BASE = 'https://img.peaffee.com';

/** R2 中静态素材的根路径。 */
export const R2 = `${IMAGE_BASE}/assets`;

/**
 * 把站内图片地址（/assets/...，或数据库里旧的 r2.dev 地址）转成当前图片域名。
 * /uploads/... 和其他外部地址原样返回。
 */
export function imageUrl(url) {
  if (!url) return url;
  let path = String(url);
  if (path.startsWith(`${LEGACY_BASE}/`)) path = path.slice(LEGACY_BASE.length);
  else if (!path.startsWith('/assets/')) return url;
  return IMAGE_BASE + path;
}
