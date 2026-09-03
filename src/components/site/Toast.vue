<template>
  <transition name="toast-fade">
    <div v-if="ui.toast" class="site-toast" role="status">
      <svg class="toast-check" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
        <polyline points="20 6 9 17 4 12"></polyline>
      </svg>
      <span class="toast-text">{{ ui.toast }}</span>
      <button
        v-if="ui.toastAction"
        type="button"
        class="toast-action-btn"
        @click="handleAction"
      >
        {{ ui.toastAction.label }} →
      </button>
    </div>
  </transition>
</template>

<script setup>
import { useUiStore } from '../../stores/ui';
const ui = useUiStore();

function handleAction() {
  if (ui.toastAction && typeof ui.toastAction.handler === 'function') {
    ui.toastAction.handler();
  }
  ui.toast = null;
  ui.toastAction = null;
}
</script>

<style scoped>
.site-toast {
  position: fixed;
  top: 92px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 1000;
  display: flex;
  align-items: center;
  gap: 12px;
  background: #1F3A2B;
  color: #FFF;
  padding: 12px 24px;
  border-radius: 999px;
  font-size: 14px;
  font-weight: 500;
  letter-spacing: 0.02em;
  box-shadow: 0 12px 32px rgba(31, 58, 43, 0.28);
  white-space: nowrap;
}
.toast-check {
  width: 18px;
  height: 18px;
  flex-shrink: 0;
  color: #B89C7E;
}
.toast-text {
  line-height: 1;
}
.toast-action-btn {
  background: rgba(255, 255, 255, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.28);
  color: #FFF;
  border-radius: 999px;
  padding: 4px 12px;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  margin-left: 6px;
  transition: all 0.2s ease;
  line-height: 1.2;
}
.toast-action-btn:hover {
  background: #FFF;
  color: #1F3A2B;
}
.toast-fade-enter-active,
.toast-fade-leave-active { transition: all 0.28s cubic-bezier(0.22, 1, 0.36, 1); }
.toast-fade-enter-from,
.toast-fade-leave-to { opacity: 0; transform: translateX(-50%) translateY(-12px); }
</style>
