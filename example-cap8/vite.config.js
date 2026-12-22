import { fileURLToPath } from 'node:url';
import { defineConfig } from 'vite';

const here = path => fileURLToPath(new URL(path, import.meta.url));

export default defineConfig({
  root: here('../example'),
  build: {
    outDir: here('./dist'),
    emptyOutDir: true
  },
  resolve: {
    alias: {
      '@capacitor/core': here('./node_modules/@capacitor/core'),
      '@capacitor/app': here('./node_modules/@capacitor/app'),
      '@capacitor/camera': here('./node_modules/@capacitor/camera'),
      'capacitor-app-survival': here('./node_modules/capacitor-app-survival')
    }
  }
});
