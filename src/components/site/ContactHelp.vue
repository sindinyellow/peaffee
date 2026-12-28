<template>
  <aside v-if="note" class="contact-help" role="status">
    <button type="button" class="contact-help-close" :aria-label="i18n.t('Close', '关闭')" @click="close">×</button>
    <p class="contact-help-title">{{ note.title }}</p>
    <p class="contact-help-text">{{ note.text }}</p>
    <div class="contact-help-row">
      <strong ref="valueEl" class="contact-help-value">{{ note.value }}</strong>
      <button type="button" class="contact-help-copy" @click="copy">
        {{ copied ? i18n.t('Copied', '已复制') : note.copy }}
      </button>
    </div>
  </aside>
</template>

<script setup>
/**
 * Some mobile browsers don't hand wa.me links to the WhatsApp app and send people to the
 * App Store instead, losing the number. After any WhatsApp link is tapped on a touch device,
 * keep the number on the page so it is there when they come back.
 * Email links do nothing on devices without a mail app, so those show the address everywhere.
 */
import { computed, onBeforeUnmount, onMounted, ref } from 'vue';
import { useI18n } from '../../stores/i18n';
import { SITE } from '../../config/site';

const KEY = 'peaffee-wa-help';
const MAX_AGE = 10 * 60 * 1000;

const i18n = useI18n();
const kind = ref(''); // '', 'whatsapp' or 'email'
const copied = ref(false);
const valueEl = ref(null);

const note = computed(() => ({
  whatsapp: {
    title: i18n.t('Chat didn’t open?', '没有打开聊天？'),
    text: i18n.t('Add us on WhatsApp:', '在 WhatsApp 添加我们：'),
    value: SITE.whatsappDisplay,
    copy: i18n.t('Copy number', '复制号码'),
  },
  email: {
    title: i18n.t('Email app didn’t open?', '没有打开邮箱？'),
    text: i18n.t('Write to us at:', '请发邮件至：'),
    value: SITE.email,
    copy: i18n.t('Copy email', '复制邮箱'),
  },
}[kind.value]));

// The link may replace this page, so remember the tap for when it is loaded again.
function remember(value) {
  try {
    if (value) sessionStorage.setItem(KEY, value);
    else sessionStorage.removeItem(KEY);
  } catch { /* storage blocked: the note still works while the page stays open */ }
}

function show(value) {
  copied.value = false;
  kind.value = value;
}

function onClick(e) {
  if (e.target.closest?.(`a[href^="mailto:${SITE.email}"]`)) {
    show('email');
    remember(null);
  } else if (e.target.closest?.(`a[href^="${SITE.whatsappLink}"]`)
    && window.matchMedia('(pointer: coarse)').matches) {
    show('whatsapp');
    remember(String(Date.now()));
  }
}

function close() {
  kind.value = '';
  remember(null);
}

async function copy() {
  const value = kind.value === 'whatsapp' ? SITE.whatsappDisplay.replace(/[^+\d]/g, '') : note.value.value;
  try {
    await navigator.clipboard.writeText(value);
    copied.value = true;
  } catch {
    // No clipboard access: select the visible text, then try the legacy copy command.
    window.getSelection().selectAllChildren(valueEl.value);
    copied.value = document.execCommand('copy');
  }
}

onMounted(() => {
  document.addEventListener('click', onClick);
  try {
    if (Date.now() - Number(sessionStorage.getItem(KEY)) < MAX_AGE) kind.value = 'whatsapp';
  } catch { /* storage blocked */ }
});
onBeforeUnmount(() => document.removeEventListener('click', onClick));
</script>

<style scoped>
.contact-help {
  position: fixed;
  left: 16px;
  /* Sized from the screen, not the page: some pages are wider than the phone. */
  width: min(420px, calc(100vw - 32px));
  box-sizing: border-box;
  bottom: calc(92px + env(safe-area-inset-bottom, 0px));
  z-index: 95;
  padding: 16px 18px;
  background: #fffdf9;
  color: #2a2522;
  border: 1px solid #e2dcd0;
  border-radius: 8px;
  box-shadow: 0 12px 32px rgba(28, 26, 23, 0.18);
}
.contact-help-title { margin: 0 36px 4px 0; font-size: 16px; font-weight: 600; }
.contact-help-text { margin: 0 0 10px; font-size: 14px; color: #6b635b; }
.contact-help-row { display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 10px; }
.contact-help-value { font-size: 17px; white-space: nowrap; user-select: all; -webkit-user-select: all; }
.contact-help-copy {
  min-height: 44px;
  padding: 0 18px;
  border: 0;
  border-radius: 4px;
  background: #2a2522;
  color: #fff;
  font: inherit;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
}
.contact-help-close {
  position: absolute;
  top: 4px;
  right: 4px;
  width: 44px;
  height: 44px;
  border: 0;
  background: none;
  color: #6b635b;
  font-size: 24px;
  line-height: 1;
  cursor: pointer;
}
</style>
