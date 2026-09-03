/**
 * SEO, Open Graph & Structured Data helper for Peaffee / MuseSkin SPA
 */
export function updateMeta({
  title,
  description,
  image,
  url,
  type = 'website',
  product = null,
} = {}) {
  const siteTitle = 'PEAFFEE | Botanical Skincare & Daily Rituals';
  const finalTitle = title ? `${title} | PEAFFEE` : siteTitle;
  document.title = finalTitle;

  const defaultDesc = 'Peaffee botanical skincare for simple, thoughtful daily rituals. Explore active serums, barrier care, gentle cleansers, and handcrafted bathware.';
  const finalDesc = description || defaultDesc;

  const defaultImage = 'https://pub-43406c238a96463d95e2178d10ae1446.r2.dev/assets/hero.webp';
  const finalImage = image || defaultImage;

  const currentUrl = url || (typeof window !== 'undefined' ? window.location.href : 'https://sindir.cn');

  setMeta('description', finalDesc);
  setMeta('og:title', finalTitle, 'property');
  setMeta('og:description', finalDesc, 'property');
  setMeta('og:image', finalImage, 'property');
  setMeta('og:url', currentUrl, 'property');
  setMeta('og:type', type, 'property');
  setMeta('twitter:title', finalTitle);
  setMeta('twitter:description', finalDesc);
  setMeta('twitter:image', finalImage);

  // Schema.org JSON-LD Structured Data
  let scriptEl = document.getElementById('schema-product-jsonld');
  if (product) {
    if (!scriptEl) {
      scriptEl = document.createElement('script');
      scriptEl.id = 'schema-product-jsonld';
      scriptEl.type = 'application/ld+json';
      document.head.appendChild(scriptEl);
    }
    const schemaData = {
      '@context': 'https://schema.org/',
      '@type': 'Product',
      name: product.title_en || product.title_cn || title,
      image: [finalImage],
      description: finalDesc,
      brand: {
        '@type': 'Brand',
        name: 'Peaffee',
      },
      offers: {
        '@type': 'Offer',
        url: currentUrl,
        priceCurrency: 'USD',
        price: product.price_cents ? (product.price_cents / 100).toFixed(2) : '0.00',
        availability: 'https://schema.org/InStock',
        itemCondition: 'https://schema.org/NewCondition',
      },
    };
    scriptEl.textContent = JSON.stringify(schemaData);
  } else if (scriptEl) {
    scriptEl.remove();
  }
}

function setMeta(name, content, attr = 'name') {
  if (!content || typeof document === 'undefined') return;
  let el = document.querySelector(`meta[${attr}="${name}"]`);
  if (!el) {
    el = document.createElement('meta');
    el.setAttribute(attr, name);
    document.head.appendChild(el);
  }
  el.setAttribute('content', content);
}
