import { defineConfig } from 'vite';

export default defineConfig({
  root: 'src',
  build: {
    outDir: '../dist',
    emptyOutDir: true,
  },
  server: {
    port: 6173,
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
});
