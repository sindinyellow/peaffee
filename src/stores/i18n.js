import { defineStore } from 'pinia';

export const LANGUAGES = [
  { code: 'en', label: 'EN', name: 'English' },
  { code: 'cn', label: '中文', name: '简体中文' },
  { code: 'ja', label: 'JA', name: '日本語' },
  { code: 'fr', label: 'FR', name: 'Français' },
  { code: 'de', label: 'DE', name: 'Deutsch' },
  { code: 'es', label: 'ES', name: 'Español' },
];

const TRANSLATIONS = {
  // Navigation & Core
  'Home': { cn: '首页', ja: 'ホーム', fr: 'Accueil', de: 'Startseite', es: 'Inicio' },
  'Shop': { cn: '产品系列', ja: 'ショップ', fr: 'Boutique', de: 'Shop', es: 'Tienda' },
  'Account': { cn: '账户', ja: 'アカウント', fr: 'Compte', de: 'Konto', es: 'Cuenta' },
  'Bag': { cn: '购物袋', ja: 'バッグ', fr: 'Panier', de: 'Warenkorb', es: 'Bolsa' },
  'Add to bag': { cn: '加入购物袋', ja: 'カートに追加', fr: 'Ajouter au panier', de: 'In den Warenkorb', es: 'Añadir a la bolsa' },
  'Checkout': { cn: '结算', ja: 'チェックアウト', fr: 'Payer', de: 'Kasse', es: 'Pagar' },
  'Details': { cn: '查看详情', ja: '詳細を見る', fr: 'Détails', de: 'Details', es: 'Detalles' },
  'Legal': { cn: '法律', ja: '法的情報', fr: 'Mentions légales', de: 'Rechtliches', es: 'Legal' },
  'Terms': { cn: '服务条款', ja: '利用規約', fr: 'Conditions', de: 'AGB', es: 'Términos' },
  'Terms of Service': { cn: '服务条款', ja: '利用規約', fr: 'Conditions d\'utilisation', de: 'Nutzungsbedingungen', es: 'Términos de servicio' },
  'Privacy': { cn: '隐私政策', ja: 'プライバシーポリシー', fr: 'Confidentialité', de: 'Datenschutz', es: 'Privacidad' },
  'Privacy Policy': { cn: '隐私政策', ja: 'プライバシーポリシー', fr: 'Politique de confidentialité', de: 'Datenschutz-Bestimmungen', es: 'Política de privacidad' },
  'Our Story': { cn: '品牌故事', ja: 'ブランドストーリー', fr: 'Notre histoire', de: 'Unsere Geschichte', es: 'Nuestra historia' },
  'Contact': { cn: '联系我们', ja: 'お問い合わせ', fr: 'Contact', de: 'Kontakt', es: 'Contacto' },
  'Live Support': { cn: '在线客服', ja: 'オンラインサポート', fr: 'Support en direct', de: 'Live-Support', es: 'Soporte en vivo' },

  // Categories
  'All products': { cn: '全部产品', ja: 'すべての商品', fr: 'Tous les produits', de: 'Alle Produkte', es: 'Todos los productos' },
  'Face tools': {
    cn: '面部器具',
    ja: 'フェイスツール',
    fr: 'Outils visage',
    de: 'Gesichtstools',
    es: 'Herramientas faciales'
  },
  'Bath brushes': {
    cn: '沐浴刷',
    ja: 'バスブラシ',
    fr: 'Brosses de bain',
    de: 'Badebürsten',
    es: 'Cepillos de baño'
  },

  // Hero Section
  'Botanical skincare for daily rituals': { cn: '为日常仪式而生的植物护肤', ja: '日々のケアのための植物スキンケア', fr: 'Soins botaniques pour vos rituels quotidiens', de: 'Pflanzliche Hautpflege für tägliche Rituale', es: 'Cuidado botánico para tus rituales diarios' },
  'Shop this ritual': { cn: '查看这套仪式', ja: 'この儀式を見る', fr: 'Découvrir ce rituel', de: 'Dieses Ritual ansehen', es: 'Ver este ritual' },
  'Find Your Ritual': { cn: '找到你的护肤仪式', ja: 'あなたの儀式を見つける', fr: 'Trouvez votre rituel', de: 'Finden Sie Ihr Ritual', es: 'Encuentra tu ritual' },

  // Products
  'The Active Serum': { cn: '活力精华液', ja: 'アクティブセラム', fr: 'Le Sérum Actif', de: 'Das Aktiv-Serum', es: 'El Sérum Activo' },
  'Active Serum': { cn: '活力精华液', ja: 'アクティブセラム', fr: 'Sérum Actif', de: 'Aktiv-Serum', es: 'Sérum Activo' },
  'Multi-Molecular Hyaluronic Acid': { cn: '多重玻尿酸活性配方', ja: '多重分子ヒアルロン酸', fr: 'Acide Hyaluronique Multi-Moléculaire', de: 'Multi-Molekulare Hyaluronsäure', es: 'Ácido Hialurónico Multimolecular' },
  'A highly concentrated botanical elixir infused with multi-molecular hyaluronic acid and green tea antioxidants to deeply hydrate and plump the skin.': {
    cn: '高浓度植萃精华，富含多重玻尿酸与绿茶抗氧化因子，强力补水，令肌肤莹润充盈。',
    ja: '多重分子ヒアルロン酸と緑茶抗酸化物質を贅沢に配合し、肌深層まで潤いを与えてふっくらと整えます。',
    fr: 'Un élixir botanique concentré enrichi en acide hyaluronique multi-moléculaire et thé vert antioxydant pour hydrater et repulper la peau.',
    de: 'Ein hochkonzentriertes pflanzliches Elixier mit Hyaluronsäure und Grüntee-Antioxidantien für tiefenwirksame Feuchtigkeit und pralle Haut.',
    es: 'Un elixir botánico concentrado con ácido hialurónico multimolecular y antioxidantes de té verde para hidratar y revitalizar la piel.'
  },

  'The Luxury Cream': { cn: '奢华面霜', ja: 'ラグジュアリークリーム', fr: 'La Crème de Luxe', de: 'Die Luxuscreme', es: 'La Crema de Lujo' },
  'Luxury Cream': { cn: '奢华面霜', ja: 'ラグジュアリークリーム', fr: 'Crème de Luxe', de: 'Luxuscreme', es: 'Crema de Lujo' },
  'Organic Ceramide Lipid Complex': { cn: '有机神经酰胺屏障复合物', ja: 'オーガニックセラミド脂質複合体', fr: 'Complexe Lipidique aux Céramides Organiques', de: 'Organischer Ceramid-Lipid-Komplex', es: 'Complejo Lipídico de Ceramidas Orgánicas' },
  'A decadent, whipped facial cream featuring ceramides and botanical oils that mimic the skin’s natural lipid barrier.': {
    cn: '如丝绒般细腻润泽的护肤面霜，富含神经酰胺和天然果脂，强化皮脂屏障。',
    ja: '肌のバリア構造に着目したセラミドとボタニカルオイルを配合。贅沢で濃密な潤いヴェールで包み込みます。',
    fr: 'Une crème fouettée soyeuse aux céramides et huiles botaniques pour renforcer et protéger la barrière cutanée.',
    de: 'Eine samtig geschlagene Gesichtscreme mit Ceramiden und Pflanzenölen zur Stärkung der natürlichen Hautbarriere.',
    es: 'Una crema facial sedosa enriquecida con ceramidas y aceites botánicos para reparar y proteger la barrera de la piel.'
  },

  'The Gentle Cleanser': { cn: '温和洁面乳', ja: 'ジェントルクレンザー', fr: 'Le Nettoyant Doux', de: 'Der Sanfte Reiniger', es: 'El Limpiador Suave' },
  'Gentle Cleanser': { cn: '温和洁面乳', ja: 'ジェントルクレンザー', fr: 'Nettoyant Doux', de: 'Sanfter Reiniger', es: 'Limpiador Suave' },
  'Ultra-Gentle Amino Acid Care': { cn: '超温和氨基酸护理', ja: '超低刺激アミノ酸処方', fr: 'Soin Ultra-Doux aux Acides Aminés', de: 'Sanfte Aminosäuren-Pflege', es: 'Cuidado Ultra Suave con Aminoácidos' },
  'An ultra-gentle, non-foaming cream cleanser that lifts away makeup, SPF, and impurities while respecting the moisture barrier.': {
    cn: '极致温和且不起泡的洁面乳霜，安全洗去日常彩妆、防晒及脏污，同时细心守护皮脂层。',
    ja: 'メイクや汚れを優しくオフしながら、肌の潤いバリアを守るノンフォーム・クリームクレンザーです。',
    fr: 'Un nettoyant crémeux sans mousse qui élimine délicatement le maquillage et les impuretés tout en préservant l\'hydratation.',
    de: 'Ein ultra-sanfter, nicht schäumender Creme-Reiniger, der Make-up und Unreinheiten schonend entfernt.',
    es: 'Un limpiador en crema ultra suave sin espuma que elimina el maquillaje y las impurezas respetando la hidratación.'
  },

  // Stats Bar
  'Years Formulation R&D': { cn: '载护肤品研发生产经验', ja: '年以上の製法研究・開発実績', fr: 'Ans d\'expertise en R&D cosmétique', de: 'Jahre Expertise in Rezeptur & F&E', es: 'Años de I+D en formulaciones' },
  'Proven Actives Formulas': { cn: '项临床验证活性配方储备', ja: '種以上の臨床検証済みアクティブ処方', fr: 'Formules actives cliniquement prouvées', de: 'Klinisch erprobte Wirkstoffformeln', es: 'Fórmulas activas clínicamente probadas' },
  'Countries Exported': { cn: '个全球国家与地区出口', ja: 'カ国以上へのグローバル輸出実績', fr: 'Pays exportés à travers le monde', de: 'Länder weltweit beliefert', es: 'Países con envíos internacionales' },
  '9001 & 14001 Certified': { cn: '与 14001 国际双重认证', ja: '9001＆14001 国際品質認証取得', fr: 'Certifié ISO 9001 & 14001', de: 'ISO 9001 & 14001 Zertifiziert', es: 'Certificación ISO 9001 y 14001' },

  // Rituals Section
  'The Peaffee Ritual': { cn: 'Peaffee 护理仪式', ja: 'Peaffee ケアの儀式', fr: 'Le Rituel Peaffee', de: 'Das Peaffee Ritual', es: 'El Ritual Peaffee' },
  'The rituals you return to.': { cn: '值得反复使用的日常护理。', ja: '毎日続けたくなるスキンケア儀式。', fr: 'Les rituels auxquels vous revenez.', de: 'Rituale für jeden Tag.', es: 'Rituales que querrás repetir.' },
  'Explore the full collection': { cn: '浏览完整产品系列', ja: 'すべてのコレクションを見る', fr: 'Explorer toute la collection', de: 'Die gesamte Kollektion entdecken', es: 'Explorar toda la colección' },
  'Shop Now': { cn: '立即查看', ja: '今すぐ見る', fr: 'Découvrir', de: 'Jetzt entdecken', es: 'Comprar ahora' },

  // Reviews Section
  'Customer Reviews': { cn: '买家真实口碑', ja: 'お客様の声', fr: 'Avis Clients', de: 'Kundenbewertungen', es: 'Opiniones de Clientes' },
  'Real Results from Real Rituals': { cn: '来自全球用户的真实护肤见证', ja: '世界中から届いた本物の肌変化', fr: 'Des résultats réels issus de rituels réels', de: 'Echte Ergebnisse aus echten Ritualen', es: 'Resultados reales de rituales diarios' },
  'Verified Buyer': { cn: '已认证买家', ja: '認証済み購入者', fr: 'Acheteur Vérifié', de: 'Verifizierter Käufer', es: 'Comprador Verificado' },

  // FAQ Section
  'Frequently Asked Questions': { cn: '常见问题解答', ja: 'よくあるご質問', fr: 'Foire Aux Questions', de: 'Häufig Gestellte Fragen', es: 'Preguntas Frecuentes' },
  'Got questions? We are here to help.': { cn: '有任何疑问？我们随时为你提供解答。', ja: 'ご不明な点はお気軽にお尋ねください。', fr: 'Des questions ? Nous sommes là pour vous aider.', de: 'Haben Sie Fragen? Wir helfen gerne.', es: '¿Tienes preguntas? Estamos aquí para ayudarte.' },

  // Care Form
  'Peaffee Care': { cn: 'Peaffee 肌肤护理', ja: 'Peaffee スキンケア相談', fr: 'Soins Peaffee', de: 'Peaffee Pflegeberatung', es: 'Cuidado Peaffee' },
  'Need help choosing your ritual?': { cn: '需要帮助选择护肤仪式吗？', ja: 'スキンケア選びでお困りですか？', fr: 'Besoin d\'aide pour choisir votre rituel ?', de: 'Brauchen Sie Hilfe bei der Auswahl Ihres Rituals?', es: '¿Necesitas ayuda para elegir tu ritual?' },
  'Tell us what your skin needs and our care team will help you find a comfortable place to begin.': {
    cn: '告诉我们你的肌肤需求，Peaffee 护理团队会帮助你找到舒适的起点。',
    ja: 'あなたのお肌のお悩みをお聞かせください。専任ケアチームが最適なケアをご提案します。',
    fr: 'Partagez vos besoins cutanés, notre équipe vous guidera pour trouver le rituel idéal.',
    de: 'Teilen Sie uns Ihre Hautbedürfnisse mit, unser Beratungsteam hilft Ihnen gerne weiter.',
    es: 'Cuéntanos qué necesita tu piel y nuestro equipo te ayudará a encontrar el comienzo ideal.'
  },
  'Your name *': { cn: '你的姓名 *', ja: 'お名前 *', fr: 'Votre nom *', de: 'Ihr Name *', es: 'Tu nombre *' },
  'Email address *': { cn: '电子邮箱 *', ja: 'メールアドレス *', fr: 'Adresse e-mail *', de: 'E-Mail-Adresse *', es: 'Correo electrónico *' },
  'What can we help with?': { cn: '你需要哪方面的帮助？', ja: 'ご相談内容', fr: 'Comment pouvons-nous vous aider ?', de: 'Wie können wir Ihnen helfen?', es: '¿En qué podemos ayudarte?' },
  'Tell us what your skin needs *': { cn: '告诉我们你的肌肤需求 *', ja: 'お肌のお悩みやご要望 *', fr: 'Décrivez les besoins de votre peau *', de: 'Beschreiben Sie Ihre Hautbedürfnisse *', es: 'Cuéntanos qué necesita tu piel *' },
  'Sending…': { cn: '发送中…', ja: '送信中…', fr: 'Envoi en cours…', de: 'Wird gesendet…', es: 'Enviando…' },
  'Send a care question': { cn: '发送护理问题', ja: 'ケアについて質問する', fr: 'Envoyer une question', de: 'Pflegeanfrage senden', es: 'Enviar consulta de cuidado' },
  'Your message has been received. The Peaffee care team will be in touch soon.': {
    cn: '我们已经收到你的留言，Peaffee 护理团队会尽快联系你。',
    ja: 'お問い合わせを受け付けました。ケアチームより近日中にご連絡いたします。',
    fr: 'Votre message a bien été reçu. L\'équipe Peaffee vous répondra très rapidement.',
    de: 'Ihre Nachricht wurde empfangen. Das Peaffee-Team meldet sich in Kürze bei Ihnen.',
    es: 'Hemos recibido tu mensaje. El equipo de Peaffee se pondrá en contacto pronto.'
  },

  // Shop View
  'Natural crystal & bath tools': {
    cn: '天然晶石与沐浴器具',
    ja: '天然石とバスツール',
    fr: 'Cristaux naturels & outils de bain',
    de: 'Naturkristall & Badewerkzeuge',
    es: 'Cristal natural y herramientas de baño'
  },
  'Search products…': {
    cn: '搜索商品…',
    ja: '商品を検索…',
    fr: 'Rechercher des produits…',
    de: 'Produkte suchen…',
    es: 'Buscar productos…'
  },
  'No matching products found': { cn: '未找到匹配的商品', ja: '一致する商品が見つかりませんでした', fr: 'Aucun produit correspondant trouvé', de: 'Keine passenden Produkte gefunden', es: 'No se encontraron productos' },
  'Reset filters': { cn: '重置筛选', ja: 'フィルターをリセット', fr: 'Réinitialiser les filtres', de: 'Filter zurücksetzen', es: 'Restablecer filtros' },
  'Material': {
    cn: '材质',
    ja: '素材',
    fr: 'Matière',
    de: 'Material',
    es: 'Material'
  },
  'Best for': { cn: '适合肤质', ja: 'おすすめの肌質', fr: 'Recommandé pour', de: 'Empfohlen für', es: 'Recomendado para' },
  'How to use': { cn: '使用方法', ja: '使用方法', fr: 'Conseils d\'utilisation', de: 'Anwendung', es: 'Modo de uso' },
  'Added to bag': { cn: '已加入购物袋', ja: 'カートに追加されました', fr: 'Ajouté au panier', de: 'Zum Warenkorb hinzugefügt', es: 'Añadido a la bolsa' },

  // Cart & Checkout
  'Subtotal': { cn: '小计', ja: '小計', fr: 'Sous-total', de: 'Zwischensumme', es: 'Subtotal' },
  'Shipping': { cn: '运费', ja: '送料', fr: 'Frais de port', de: 'Versand', es: 'Envío' },
  'Total': { cn: '合计', ja: '合計', fr: 'Total', de: 'Gesamtsumme', es: 'Total' },
  'Order details': { cn: '订单信息', ja: '注文詳細', fr: 'Détails de la commande', de: 'Bestelldetails', es: 'Detalles del pedido' },
  'Complete your ritual.': { cn: '完成你的护理仪式。', ja: 'ご注文を完了する。', fr: 'Complétez votre rituel.', de: 'Schließen Sie Ihr Ritual ab.', es: 'Completa tu ritual.' },
  'Full name': { cn: '姓名', ja: 'お名前', fr: 'Nom complet', de: 'Vollständiger Name', es: 'Nombre completo' },
  'Email address': { cn: '电子邮箱', ja: 'メールアドレス', fr: 'Adresse e-mail', de: 'E-Mail-Adresse', es: 'Correo electrónico' },
  'Country or region': { cn: '国家或地区', ja: '国または地域', fr: 'Pays ou région', de: 'Land oder Region', es: 'País o región' },
  'Shipping address': { cn: '收货地址', ja: 'お届け先住所', fr: 'Adresse de livraison', de: 'Lieferadresse', es: 'Dirección de envío' },
  'Place order': { cn: '提交订单', ja: '注文を確定する', fr: 'Passer la commande', de: 'Bestellung aufgeben', es: 'Realizar pedido' },
  'Placing order…': { cn: '正在提交订单…', ja: '注文を処理中…', fr: 'Commande en cours…', de: 'Bestellung wird verarbeitet…', es: 'Procesando pedido…' },
  'Payment': { cn: '支付', ja: 'お支払い', fr: 'Paiement', de: 'Zahlung', es: 'Pago' },
  'Order number': { cn: '订单号', ja: '注文番号', fr: 'Numéro de commande', de: 'Bestellnummer', es: 'Número de pedido' },
  'Thank you.': { cn: '谢谢你。', ja: 'ご注文ありがとうございます。', fr: 'Merci.', de: 'Vielen Dank.', es: 'Gracias.' },

  // Promo Code
  'Promo code': { cn: '优惠折扣码', ja: 'プロモーションコード', fr: 'Code promo', de: 'Gutscheincode', es: 'Código promocional' },
  'Apply': { cn: '使用', ja: '適用', fr: 'Appliquer', de: 'Anwenden', es: 'Aplicar' },
  'Discount': { cn: '优惠抵扣', ja: '割引', fr: 'Remise', de: 'Rabatt', es: 'Descuento' },
  'Invalid promo code': { cn: '优惠码无效或已过期', ja: 'コードが無効または期限切れです', fr: 'Code promo invalide', de: 'Ungültiger Gutscheincode', es: 'Código promocional no válido' },
  'Promo applied': { cn: '优惠码已成功应用！', ja: 'プロモーションコードが適用されました！', fr: 'Code promo appliqué !', de: 'Gutschein erfolgreich angewendet!', es: '¡Código aplicado con éxito!' },

  // Free shipping progress
  'Free shipping': { cn: '免费包邮', ja: '送料無料', fr: 'Livraison gratuite', de: 'Kostenloser Versand', es: 'Envío gratis' },
  'Add ': { cn: '再买 ', ja: 'あと ', fr: 'Ajoutez ', de: 'Noch ', es: 'Añade ' },
  ' more for Free Shipping!': { cn: ' 即可享受免运费包邮！', ja: ' で送料無料！', fr: ' pour la livraison gratuite !', de: ' für kostenlosen Versand!', es: ' para envío gratis!' },
  'You unlocked Free Shipping!': { cn: '🎉 已达到包邮门槛，享受免运费！', ja: '🎉 条件達成！送料無料が適用されます', fr: '🎉 Vous bénéficiez de la livraison gratuite !', de: '🎉 Kostenloser Versand freigeschaltet!', es: '🎉 ¡Has desbloqueado el envío gratis!' },

  // Trust Badges
  'SSL Secure Checkout': { cn: '256位 SSL 安全加密', ja: '256ビット SSL 暗号化決済', fr: 'Paiement Sécurisé SSL 256 bits', de: '256-Bit SSL-gesicherte Kasse', es: 'Pago Seguro SSL de 256 bits' },
  'Natural Stone & Wood': {
    cn: '天然晶石与木材',
    ja: '天然石と木材',
    fr: 'Pierre et bois naturels',
    de: 'Naturstein & Holz',
    es: 'Piedra y madera naturales'
  },
  'Global Tracked Shipping': { cn: '全球可追踪物流', ja: '追跡番号付き世界配送', fr: 'Livraison Mondiale Suivie', de: 'Weltweiter Versicherter Versand', es: 'Envío Global con Seguimiento' },
  '30-Day Guarantee': { cn: '30天无忧退换保障', ja: '30日間満足保証', fr: 'Garantie Satisfait 30 Jours', de: '30 Tage Zufriedenheitsgarantie', es: 'Garantía de Satisfacción 30 Días' },

  // Footer & Newsletter
  'Natural crystal and handcrafted bath tools for a slower daily ritual.': {
    cn: '天然晶石与手工沐浴器具，让每天的护理慢下来。',
    ja: '天然石と手仕事のバスツールで、日々のケアをゆっくりと。',
    fr: 'Cristaux naturels et outils de bain artisanaux pour un rituel quotidien plus lent.',
    de: 'Naturkristalle und handgefertigte Badewerkzeuge für ein entschleunigtes Alltagsritual.',
    es: 'Cristal natural y herramientas de baño artesanales para un ritual diario más pausado.'
  },
  'Subscribe to Peaffee Journal': {
    cn: '订阅 Peaffee 手记',
    ja: 'Peaffee ジャーナルを購読',
    fr: 'S\'abonner au Journal Peaffee',
    de: 'Peaffee Journal abonnieren',
    es: 'Suscríbete al Journal de Peaffee'
  },
  'Get 10% off your first order, plus gua sha techniques and tool care notes.': {
    cn: '订阅即享首单 9 折（使用优惠码 WELCOME10），以及刮痧手法与器具养护知识。',
    ja: '初回注文10%OFF（コード WELCOME10）に加え、かっさの使い方やお手入れのヒントをお届けします。',
    fr: '10 % de remise sur votre première commande avec WELCOME10, plus des techniques de gua sha et des conseils d\'entretien.',
    de: '10 % Rabatt auf Ihre erste Bestellung mit WELCOME10, dazu Gua-Sha-Techniken und Pflegetipps.',
    es: '10 % de descuento en tu primer pedido con WELCOME10, además de técnicas de gua sha y consejos de cuidado.'
  },
  'Your email address': { cn: '输入你的电子邮箱', ja: 'メールアドレスを入力', fr: 'Votre adresse e-mail', de: 'Ihre E-Mail-Adresse', es: 'Tu correo electrónico' },
  'Subscribe': { cn: '立即订阅', ja: '購読する', fr: 'S\'abonner', de: 'Abonnieren', es: 'Suscribirse' },
  // About & Brand Story
  'Natural stone and wood, for the rituals you return to.': {
    cn: '天然晶石与木材，为值得反复的日常仪式而做。',
    ja: '何度でも戻りたくなる儀式のための、天然石と木。',
    fr: 'Pierre et bois naturels, pour les rituels auxquels on revient.',
    de: 'Naturstein und Holz für die Rituale, zu denen Sie immer wieder zurückkehren.',
    es: 'Piedra y madera naturales, para los rituales a los que siempre vuelves.'
  },
  'Peaffee began with a simple belief: caring for yourself should feel like a ritual, not a chore. A cool stone in the morning, a brush in the bath. A few unhurried minutes that are yours.': {
    cn: 'Peaffee 始于一个朴素的信念：照顾自己应当是一种仪式，而不是一件差事。清晨一块微凉的晶石，沐浴时一把木刷，几分钟只属于自己的从容时光。',
    ja: 'Peaffeeはシンプルな想いから始まりました。自分をいたわる時間は、義務ではなく儀式であるべきだと。朝はひんやりとした石を、バスタイムにはブラシを。あなただけの、急がない数分間を。',
    fr: 'Peaffee est né d\'une conviction simple : prendre soin de soi doit être un rituel, pas une corvée. Une pierre fraîche le matin, une brosse dans le bain. Quelques minutes sans hâte, rien qu\'à vous.',
    de: 'Peaffee entstand aus einer einfachen Überzeugung: Selbstfürsorge sollte sich wie ein Ritual anfühlen, nicht wie eine Pflicht. Ein kühler Stein am Morgen, eine Bürste im Bad. Ein paar ruhige Minuten nur für Sie.',
    es: 'Peaffee nació de una creencia simple: cuidarse debe sentirse como un ritual, no como una obligación. Una piedra fresca por la mañana, un cepillo en el baño. Unos minutos sin prisa, solo para ti.'
  },
  'Our philosophy': { cn: '我们的理念', ja: '私たちの哲学', fr: 'Notre philosophie', de: 'Unsere Philosophie', es: 'Nuestra filosofía' },
  'We make a small number of tools and try to make each one well: natural rose quartz, amethyst and jade for the face, and lotus-wood brushes for the body. No refills, no expiry date, just tools that get better with use.': {
    cn: '我们只做少数几件器具，并努力把每一件做好：面部用天然粉晶、紫晶与玉石，身体用荷木沐浴刷。无需补货，没有保质期，只有越用越顺手的器具。',
    ja: '私たちが作る道具はわずかですが、その一つひとつを丁寧に仕上げています。顔には天然のローズクォーツ、アメジスト、翡翠を、体には蓮の木のブラシを。詰め替えも使用期限もなく、使うほどに手になじむ道具です。',
    fr: 'Nous fabriquons peu d\'outils et nous efforçons de bien faire chacun : quartz rose, améthyste et jade naturels pour le visage, brosses en bois de lotus pour le corps. Pas de recharge, pas de date de péremption, seulement des outils qui s\'améliorent avec l\'usage.',
    de: 'Wir stellen nur wenige Werkzeuge her und versuchen, jedes gut zu machen: natürlicher Rosenquarz, Amethyst und Jade für das Gesicht, Bürsten aus Lotusholz für den Körper. Keine Nachfüllpackungen, kein Ablaufdatum – nur Werkzeuge, die mit der Zeit besser werden.',
    es: 'Hacemos pocas herramientas y procuramos que cada una esté bien hecha: cuarzo rosa, amatista y jade naturales para el rostro, y cepillos de madera de loto para el cuerpo. Sin recambios ni fecha de caducidad: solo herramientas que mejoran con el uso.'
  },
  'From our care team to our packaging, we try to treat every step the same way: gently, deliberately, and with the long view.': {
    cn: '从客服团队到产品包装，我们努力以同样的方式对待每一个环节：温柔、专注、着眼长远。',
    ja: 'ケアチームからパッケージまで、すべての工程に同じ姿勢で向き合います。やさしく、丁寧に、長い目で。',
    fr: 'De notre équipe à nos emballages, nous traitons chaque étape de la même façon : avec douceur, attention et sur le long terme.',
    de: 'Vom Beratungsteam bis zur Verpackung behandeln wir jeden Schritt gleich: sanft, bewusst und mit Weitblick.',
    es: 'Desde nuestro equipo hasta el empaque, tratamos cada paso de la misma manera: con suavidad, intención y visión a largo plazo.'
  },
  'Natural materials': {
    cn: '天然材质',
    ja: '天然素材',
    fr: 'Matières naturelles',
    de: 'Natürliche Materialien',
    es: 'Materiales naturales'
  },
  'Natural stone and wood, so every piece carries its own colour, veining and grain.': {
    cn: '取自天然晶石与木材，每一件都带着自己的颜色、纹理与木纹。',
    ja: '天然の石と木だから、一つひとつに異なる色、模様、木目があります。',
    fr: 'Pierre et bois naturels : chaque pièce a sa propre couleur, ses veines et son grain.',
    de: 'Naturstein und Holz – jedes Stück hat seine eigene Farbe, Maserung und Struktur.',
    es: 'Piedra y madera naturales: cada pieza tiene su propio color, vetas y grano.'
  },
  'Hand-finished': {
    cn: '手工打磨',
    ja: '手仕上げ',
    fr: 'Finition à la main',
    de: 'Von Hand veredelt',
    es: 'Acabado a mano'
  },
  'Edges and curves are polished by hand until they glide over the skin without dragging.': {
    cn: '边缘与弧线经手工打磨，直到能在肌肤上顺滑滑动、不拉扯。',
    ja: 'エッジと曲線は、肌の上をひっかかりなく滑るまで手で磨き上げています。',
    fr: 'Les bords et les courbes sont polis à la main jusqu\'à glisser sur la peau sans accrocher.',
    de: 'Kanten und Rundungen werden von Hand poliert, bis sie ohne Ziehen über die Haut gleiten.',
    es: 'Los bordes y curvas se pulen a mano hasta que se deslizan sobre la piel sin tirar.'
  },
  'Thoughtful care': { cn: '贴心护理', ja: '心通うケア', fr: 'Soins attentionnés', de: 'Achtsame Betreuung', es: 'Cuidado atento' },
  'A real person answers your questions about choosing a tool and how to use it.': {
    cn: '由真人解答你关于器具选择与使用手法的问题。',
    ja: '道具選びや使い方についてのご質問には、スタッフが直接お答えします。',
    fr: 'Une vraie personne répond à vos questions sur le choix et l\'utilisation de vos outils.',
    de: 'Ein echter Mensch beantwortet Ihre Fragen zur Auswahl und Anwendung.',
    es: 'Una persona real responde tus preguntas sobre cómo elegir y usar tu herramienta.'
  },
  'Begin your ritual.': { cn: '开启你的护理仪式。', ja: 'あなたの儀式をはじめましょう。', fr: 'Commencez votre rituel.', de: 'Beginnen Sie Ihr Ritual.', es: 'Comienza tu ritual.' },
  'Shop the collection': { cn: '查看产品系列', ja: 'コレクションを見る', fr: 'Découvrir la collection', de: 'Kollektion entdecken', es: 'Ver la colección' },
};

/** Multi-language store supporting EN, CN, JA, FR, DE, ES */
export const useI18n = defineStore('i18n', {
  state: () => ({
    lang: localStorage.getItem('peaffee-lang') || 'en',
  }),
  getters: {
    currentLangObj: (state) => LANGUAGES.find((l) => l.code === state.lang) || LANGUAGES[0],
  },
  actions: {
    setLang(lang) {
      if (LANGUAGES.some((l) => l.code === lang)) {
        this.lang = lang;
        localStorage.setItem('peaffee-lang', lang);
        document.documentElement.lang = lang === 'cn' ? 'zh-CN' : lang;
      }
    },
    t(en, cn) {
      if (!en) return cn || '';
      
      const dictMatch = TRANSLATIONS[en];
      if (dictMatch) {
        if (this.lang === 'en') return en;
        if (dictMatch[this.lang]) return dictMatch[this.lang];
      }
      
      if (this.lang === 'cn' && cn) return cn;
      return en;
    },
  },
});
