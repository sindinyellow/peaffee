<template>
  <section class="section inquiry-section" id="contact">
    <div class="container">
      <div class="inquiry-grid">
        <div class="inquiry-card">
          <p class="eyebrow">{{ i18n.t('Private Consultation', '私人定制咨询') }}</p>
          <h3>{{ i18n.t('Tell us about your skin & sanctuary', '告诉我们你的肤质与护理偏好') }}</h3>
          <p class="lead-sm">{{ i18n.t('Share your inquiries and our care team will reply within 24 hours with tailored routine suggestions.', '描述你的需求与偏好，我们的护理与器具团队将在 24 小时内回复建议。') }}</p>

          <form @submit.prevent="submitContact" class="inquiry-form">
            <div class="form-row">
              <div class="form-field">
                <label>{{ i18n.t('Your Name *', '你的姓名 *') }}</label>
                <input v-model="contact.name" type="text" required :placeholder="i18n.t('e.g. Alex', '例如：陈先生 / Alex')" />
              </div>
              <div class="form-field">
                <label>Email *</label>
                <input v-model="contact.email" type="email" required :placeholder="i18n.t('your@email.com', 'your@email.com')" />
              </div>
            </div>

            <div class="form-field">
              <label>{{ i18n.t('Topic of Inquiry', '咨询主题') }}</label>
              <select v-model="contact.interest">
                <option value="">{{ i18n.t('Choose a topic', '选择主题') }}</option>
                <option value="routine">{{ i18n.t('Building Routine & Product Matching', '搭配护肤与沐浴方案') }}</option>
                <option value="tools">{{ i18n.t('Bathware Tools & Care', '器具选配与养护') }}</option>
                <option value="order">{{ i18n.t('Order & Global Delivery', '订单与全球物流') }}</option>
                <option value="wholesale">{{ i18n.t('Spa / Hotel / Wholesale Project', '水疗 / 酒店 / 批发合作') }}</option>
              </select>
            </div>

            <div class="form-field">
              <label>{{ i18n.t('Message *', '留言内容 *') }}</label>
              <textarea v-model="contact.message" rows="3" required :placeholder="i18n.t('Describe your skin, sanctuary space or requirements…', '描述你的空间、偏好或需求…')"></textarea>
            </div>

            <div v-if="contactError" class="form-error">{{ contactError }}</div>
            <button class="btn btn-primary" type="submit" :disabled="sending" style="width: 100%">
              {{ sending ? i18n.t('Sending…', '发送中…') : i18n.t('Send Message', '发送咨询留言') }}
            </button>

            <div v-if="contactSuccess" class="form-success">
              {{ i18n.t('Your message has been received. The team will be in touch soon.', '已收到你的留言，护理团队会尽快联系你。') }}
            </div>
          </form>
        </div>

        <aside class="inquiry-info-box">
          <p class="eyebrow">{{ i18n.t('Direct Connect', '即时联系') }}</p>
          <h3>{{ i18n.t('Prefer to talk directly?', '想直接沟通？') }}</h3>
          <p class="lead-sm">{{ i18n.t('Reach our atelier care desk on any channel.', '任一渠道联系我们，回复迅速。') }}</p>

          <div class="info-item">
            <span class="info-label">Email</span>
            <a :href="'mailto:' + SITE.email" class="info-val">{{ SITE.email }}</a>
          </div>

          <div v-if="SITE.whatsappLink" class="info-item">
            <span class="info-label">WhatsApp</span>
            <a :href="SITE.whatsappLink" target="_blank" rel="noopener" class="info-val btn-wa-link">
              {{ i18n.t('Chat with care desk', '立即在线沟通') }} ↗
            </a>
          </div>

          <div class="info-item">
            <span class="info-label">{{ i18n.t('Location', '工坊地点') }}</span>
            <span class="info-val">{{ i18n.t('Kyoto North Atelier · Dispatch Worldwide', '京都以北工坊 · 全球配送') }}</span>
          </div>
        </aside>
      </div>
    </div>
  </section>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { useI18n } from '../../stores/i18n';
import { SITE } from '../../config/site';
import api from '../../api/client';

const i18n = useI18n();

const contact = reactive({ name: '', email: '', interest: '', message: '' });
const contactError = ref('');
const contactSuccess = ref(false);
const sending = ref(false);

async function submitContact() {
  contactError.value = '';
  contactSuccess.value = false;
  sending.value = true;
  try {
    await api.post('/inquiries', {
      name: contact.name,
      email: contact.email,
      interest: contact.interest || 'general',
      message: contact.message,
    });
    contactSuccess.value = true;
    contact.name = '';
    contact.email = '';
    contact.interest = '';
    contact.message = '';
  } catch (e) {
    contactError.value = e.message || i18n.t('Failed to send message.', '发送失败，请稍后重试。');
  } finally {
    sending.value = false;
  }
}
</script>
