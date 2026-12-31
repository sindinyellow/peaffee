import { defineStore } from 'pinia';
import checkoutMessages from './checkoutMessages';

export const LANGUAGES = [
  { code: 'en', label: 'EN', name: 'English' },
  { code: 'cn', label: '中文', name: '简体中文' },
  { code: 'ja', label: 'JA', name: '日本語' },
  { code: 'fr', label: 'FR', name: 'Français' },
  { code: 'de', label: 'DE', name: 'Deutsch' },
  { code: 'es', label: 'ES', name: 'Español' },
];

const TRANSLATIONS = {
  ...checkoutMessages,
  // Navigation & Core
  'Home': { cn: '首页', ja: 'ホーム', fr: 'Accueil', de: 'Startseite', es: 'Inicio' },
  'Shop': { cn: '产品系列', ja: 'ショップ', fr: 'Boutique', de: 'Shop', es: 'Tienda' },
  'All Products': { cn: '全部产品', ja: 'すべての商品', fr: 'Tous les produits', de: 'Alle Produkte', es: 'Todos los productos' },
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

  // WhatsApp and email help
  'Email app didn’t open?': { cn: '没有打开邮箱？', ja: 'メールアプリが開きませんか？', fr: 'La messagerie ne s’est pas ouverte ?', de: 'E-Mail-App nicht geöffnet?', es: '¿No se abrió el correo?' },
  'Write to us at:': { cn: '请发邮件至：', ja: 'こちらへメールをお送りください：', fr: 'Écrivez-nous à :', de: 'Schreiben Sie uns an:', es: 'Escríbenos a:' },
  'Copy email': { cn: '复制邮箱', ja: 'アドレスをコピー', fr: 'Copier l’e-mail', de: 'E-Mail kopieren', es: 'Copiar correo' },
  'Chat didn’t open?': { cn: '没有打开聊天？', ja: 'チャットが開きませんか？', fr: 'La discussion ne s’ouvre pas ?', de: 'Chat nicht geöffnet?', es: '¿No se abrió el chat?' },
  'Add us on WhatsApp:': { cn: '在 WhatsApp 添加我们：', ja: 'WhatsAppで追加してください：', fr: 'Ajoutez-nous sur WhatsApp :', de: 'Fügen Sie uns auf WhatsApp hinzu:', es: 'Agréganos en WhatsApp:' },
  'Copy number': { cn: '复制号码', ja: '番号をコピー', fr: 'Copier le numéro', de: 'Nummer kopieren', es: 'Copiar número' },
  'Copied': { cn: '已复制', ja: 'コピーしました', fr: 'Copié', de: 'Kopiert', es: 'Copiado' },
  'Close': { cn: '关闭', ja: '閉じる', fr: 'Fermer', de: 'Schließen', es: 'Cerrar' },

  // Categories
  'All products': { cn: '全部产品', ja: 'すべての商品', fr: 'Tous les produits', de: 'Alle Produkte', es: 'Todos los productos' },
  'Body care tools': { cn: '护理器具', ja: 'ボディケアツール', fr: 'Outils de soin', de: 'Pflege-Tools', es: 'Herramientas de cuidado' },
  'Body care product': { cn: '护理产品', ja: 'ボディケア製品', fr: 'Produits de soin', de: 'Pflegeprodukte', es: 'Productos de cuidado' },
  'Hair care': { cn: '秀发护理', ja: 'ヘアケア', fr: 'Soins capillaires', de: 'Haarpflege', es: 'Cuidado capilar' },
  'Face care': { cn: '面部护理', ja: 'フェイスケア', fr: 'Soins du visage', de: 'Gesichtspflege', es: 'Cuidado facial' },
  'Body care': { cn: '身体护理', ja: 'ボディケア', fr: 'Soins du corps', de: 'Körperpflege', es: 'Cuidado corporal' },
  'Daily protection': { cn: '日间防护', ja: 'デイリープロテクション', fr: 'Protection quotidienne', de: 'Täglicher Schutz', es: 'Protección diaria' },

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
  'Find your everyday formulas': { cn: '找到你的日常护理', ja: '毎日のフォーミュラを見つける', fr: 'Trouvez vos formules quotidiennes', de: 'Finden Sie Ihre tägliche Pflege', es: 'Encuentra tus fórmulas diarias' },
  'Search products…': { cn: '搜索商品、成分…', ja: '商品や成分を検索…', fr: 'Rechercher un produit…', de: 'Produkte durchsuchen…', es: 'Buscar productos…' },
  'No matching products found': { cn: '未找到匹配的商品', ja: '一致する商品が見つかりませんでした', fr: 'Aucun produit correspondant trouvé', de: 'Keine passenden Produkte gefunden', es: 'No se encontraron productos' },
  'Reset filters': { cn: '重置筛选', ja: 'フィルターをリセット', fr: 'Réinitialiser les filtres', de: 'Filter zurücksetzen', es: 'Restablecer filtros' },
  'Key ingredients': { cn: '核心成分', ja: '主な成分', fr: 'Ingrédients clés', de: 'Hauptinhaltsstoffe', es: 'Ingredientes clave' },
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
  'Confirming your payment': { cn: '正在确认付款', ja: 'お支払いを確認中です', fr: 'Confirmation du paiement en cours', de: 'Zahlung wird geprüft', es: 'Confirmando tu pago' },
  'Please do not pay again. We’ll email you when payment is confirmed.': {
    cn: '请勿重复付款。确认收款后，我们会发送邮件通知你。',
    ja: '再度お支払いにならないでください。確認が取れ次第、メールでお知らせします。',
    fr: 'Ne payez pas une deuxième fois. Vous recevrez un e-mail dès que le paiement sera confirmé.',
    de: 'Bitte zahle nicht erneut. Wir bestätigen dir die Zahlung per E-Mail.',
    es: 'No vuelvas a pagar. Te enviaremos un correo cuando se confirme el pago.'
  },
  'Checking…': { cn: '正在查询…', ja: '確認中…', fr: 'Vérification…', de: 'Wird geprüft…', es: 'Comprobando…' },
  'Check payment status': { cn: '查询付款状态', ja: 'お支払い状況を確認', fr: 'Vérifier le paiement', de: 'Zahlungsstatus prüfen', es: 'Consultar el pago' },
  'Look up your order': { cn: '查询订单', ja: '注文を確認', fr: 'Consulter la commande', de: 'Bestellung ansehen', es: 'Consultar tu pedido' },
  'Payment was not completed. Please try again.': { cn: '未完成付款，请重试。', ja: 'お支払いが完了しませんでした。もう一度お試しください。', fr: 'Le paiement a échoué. Veuillez réessayer.', de: 'Zahlung nicht abgeschlossen. Bitte erneut versuchen.', es: 'El pago no se completó. Vuelve a intentarlo.' },
  'This order is closed.': { cn: '此订单已关闭。', ja: 'この注文は終了しました。', fr: 'Cette commande est clôturée.', de: 'Diese Bestellung ist abgeschlossen.', es: 'Este pedido está cerrado.' },
  'Payment successful. We are preparing your order.': { cn: '支付成功，我们正在为你准备包裹。', ja: 'お支払いが完了しました。発送準備中です。', fr: 'Paiement confirmé. Nous préparons votre commande.', de: 'Zahlung erfolgreich. Wir bereiten deine Bestellung vor.', es: 'Pago confirmado. Estamos preparando tu pedido.' },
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
  '100% Vegan & Cruelty-Free': { cn: '纯素与零残忍配方', ja: '100% ヴィーガン＆クルエルティフリー', fr: '100% Végétalien & Sans Cruauté', de: '100% Vegan & Tierversuchsfrei', es: '100% Vegano y Libre de Crueldad' },
  'Global Tracked Shipping': { cn: '全球可追踪物流', ja: '追跡番号付き世界配送', fr: 'Livraison Mondiale Suivie', de: 'Weltweiter Versicherter Versand', es: 'Envío Global con Seguimiento' },
  '30-Day Guarantee': { cn: '30天无忧退换保障', ja: '30日間満足保証', fr: 'Garantie Satisfait 30 Jours', de: '30 Tage Zufriedenheitsgarantie', es: 'Garantía de Satisfacción 30 Días' },

  // Footer & Newsletter
  'Botanical skincare for a slower, more thoughtful daily ritual.': {
    cn: '植物护肤，让每天的护理更从容、更有意识。',
    ja: '日々の暮らしを整える、丁寧で上質なボタニカルスキンケア。',
    fr: 'Des soins botaniques pour un rituel quotidien apaisé et conscient.',
    de: 'Pflanzliche Hautpflege für ein achtsames, entschleunigtes Pflegeritual.',
    es: 'Cuidado botánico para un ritual diario pausado y consciente.'
  },
  'Subscribe to Peaffee Journal': { cn: '订阅 Peaffee 植物护肤周刊', ja: 'Peaffee ニュースレターを購読', fr: 'Abonnez-vous au Journal Peaffee', de: 'Peaffee Journal abonnieren', es: 'Suscríbete al boletín de Peaffee' },
  'Get 10% off your first ritual order + botanical skincare notes.': {
    cn: '订阅即享首单 9 折（使用优惠码 WELCOME10）与护肤知识。',
    ja: '初回注文10%OFFコード（WELCOME10）と植物美容のお便りをお届け。',
    fr: 'Bénéficiez de 10% de réduction sur votre première commande avec WELCOME10.',
    de: 'Erhalten Sie 10% Rabatt auf Ihre erste Bestellung mit WELCOME10.',
    es: 'Obtén un 10% de descuento en tu primer pedido con el código WELCOME10.'
  },
  'Your email address': { cn: '输入你的电子邮箱', ja: 'メールアドレスを入力', fr: 'Votre adresse e-mail', de: 'Ihre E-Mail-Adresse', es: 'Tu correo electrónico' },
  'Subscribe': { cn: '立即订阅', ja: '購読する', fr: 'S\'abonner', de: 'Abonnieren', es: 'Suscribirse' },
  // About & Brand Story
  'Botanical skincare for the rituals you return to.': {
    cn: '为值得反复使用的日常仪式而生的植物护肤。',
    ja: '毎日続けたくなるスキンケアのために生まれたボタニカル処方。',
    fr: 'Des soins botaniques pour vos rituels quotidiens les plus précieux.',
    de: 'Pflanzliche Pflege für die Rituale, zu denen Sie immer wieder zurückkehren.',
    es: 'Cuidado botánico para los rituales que siempre quieres repetir.'
  },
  'Peaffee began with a simple belief: skincare should feel like a ritual, not a routine. We grow what we can, source what we cannot, and let the botanicals speak for themselves.': {
    cn: 'Peaffee 始于一个朴素的信念：护肤应当是一种仪式，而非一项流程。我们能种的就自己种，种不了的就精心挑选，让植物本身说话。',
    ja: 'Peaffeeはシンプルな想いから始まりました。スキンケアは単なる作業ではなく、心を整える儀式であるべきです。',
    fr: 'Peaffee est né d\'une conviction simple : les soins de la peau doivent être un rituel, pas une corvée.',
    de: 'Peaffee entstand aus der Überzeugung: Hautpflege sollte sich wie ein Ritual anfühlen, nicht wie eine Pflicht.',
    es: 'Peaffee nació de una creencia simple: el cuidado de la piel debe ser un ritual, no una rutina.'
  },
  'Our philosophy': { cn: '我们的理念', ja: '私たちの哲学', fr: 'Notre philosophie', de: 'Unsere Philosophie', es: 'Nuestra filosofía' },
  'Every formula is built around a single intention — skin that feels calm, hydrated, and alive. We keep our ingredient lists short, our batches small, and our standards uncompromising.': {
    cn: '每一支配方都围绕一个纯粹的目的——让肌肤感到平静、水润、有生命力。我们把成分表做短，把批次做小，把标准做到不妥协。',
    ja: 'すべての処方はひとつの目的に向かっています。肌が穏やかで、潤いに満ち、生き生きとすること。',
    fr: 'Chaque formule a une intention : une peau apaisée, hydratée et vivante. Des formules courtes et des exigences sans compromis.',
    de: 'Jede Formel hat ein Ziel: Haut, die sich beruhigt, hydratisiert und lebendig anfühlt.',
    es: 'Cada fórmula tiene un único propósito: una piel tranquila, hidratada y llena de vida.'
  },
  'From our care team to our packaging, we try to treat every step the way we treat skin: gently, deliberately, and with the long view.': {
    cn: '从护理团队到产品包装，我们努力以对待肌肤的方式来对待每一个环节：温柔、专注、着眼长远。',
    ja: 'ケアチームからパッケージに至るまで、肌を慈しむのと同じように、優しく、丁寧に、長い視点でお届けします。',
    fr: 'De notre équipe à nos emballages, nous soignons chaque détail avec douceur et bienveillance.',
    de: 'Von unserem Beratungsteam bis zur Verpackung: Wir behandeln jeden Schritt wie die Haut – sanft und achtsam.',
    es: 'Desde nuestro equipo hasta el empaque, cuidamos cada paso como cuidamos la piel: con calma y delicadeza.'
  },
  'Botanical-first': { cn: '植物为本', ja: '植物ファースト', fr: 'Le végétal d\'abord', de: 'Pflanzen im Mittelpunkt', es: 'Primero lo botánico' },
  'Skin care rooted in plants — extracted gently, blended honestly, never over-formulated.': {
    cn: '以植物为核心的护肤——温和萃取、坦诚配比、拒绝过度添加。',
    ja: '植物の力に根ざしたスキンケア。穏やかな抽出と誠実な配合で、過剰な添加を行いません。',
    fr: 'Des soins ancrés dans les plantes — extraits en douceur, formulés avec intégrité.',
    de: 'Pflanzenbasierte Hautpflege – schonend extrahiert, ehrlich gemischt, nie überformuliert.',
    es: 'Cuidado arraigado en las plantas: extractos suaves, formulación honesta y sin excesos.'
  },
  'Small-batch': { cn: '小批量精制', ja: 'スモールバッチ製法', fr: 'Petits lots', de: 'Kleine Chargen', es: 'Pequeños lotes' },
  'Made in small batches so every jar leaves our studio at the peak of freshness.': {
    cn: '小批量制作，确保每一瓶都带着最新鲜的状态离开我们的工作室。',
    ja: '作りたての新鮮な状態でお届けできるよう、小ロット生産にこだわっています。',
    fr: 'Fabriqué en petits lots pour que chaque flacon vous parvienne à sa fraîcheur maximale.',
    de: 'In kleinen Chargen gefertigt, damit jedes Glas in maximaler Frische zu Ihnen gelangt.',
    es: 'Elaborado en lotes pequeños para que cada envase llegue con la máxima frescura.'
  },
  'Thoughtful care': { cn: '贴心护理', ja: '心通うケア', fr: 'Soins attentionnés', de: 'Achtsame Betreuung', es: 'Cuidado atento' },
  'A real human care team helps you find your ritual — because skin is personal.': {
    cn: '真人护理团队帮你找到属于自己的仪式——因为肌肤是私人的。',
    ja: '肌は一人ひとり違うから。専門のスタッフがあなたにぴったりの儀式を見つけます。',
    fr: 'Une vraie équipe humaine vous aide à trouver votre rituel — car votre peau est unique.',
    de: 'Ein persönliches Team hilft Ihnen, Ihr Ritual zu finden – denn Haut ist individuell.',
    es: 'Un equipo real te ayuda a encontrar tu ritual: porque cada piel es única.'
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
