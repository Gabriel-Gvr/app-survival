import { defineConfig } from 'vite';

export default defineConfig({
  resolve: {
    dedupe: ['@capacitor/core', '@capacitor/app']
  }
});
