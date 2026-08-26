import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';

export default defineConfig({
  plugins: [vue()],
  server: {
    watch: {
      ignored: ['**/open-design/**', '**/dist_bak/**', '**/dist/**', '**/backend/**', '**/scripts/**', '**/*.sql'],
    },
    proxy: {
      // Forward API calls to backend (defaults to production backend https://yuki.sindir.cn during local dev).
      '/api': {
        target: process.env.VITE_API_TARGET || 'https://yuki.sindir.cn',
        changeOrigin: true,
        secure: false,
      },
      '/uploads': {
        target: process.env.VITE_API_TARGET || 'https://yuki.sindir.cn',
        changeOrigin: true,
        secure: false,
      },
    },
  },
  build: {
    sourcemap: false,
    minify: 'esbuild',
    cssMinify: true,
  },
});
