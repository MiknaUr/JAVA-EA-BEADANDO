import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

export default defineConfig({
  plugins: [react()],
  base: '/react/',
  build: {
    outDir: '../src/main/resources/static/react',
    emptyOutDir: true,
    rollupOptions: {
      input: 'src/main.jsx',
      output: {
        entryFileNames: 'ermek.js',
        chunkFileNames: 'ermek-[name].js',
        assetFileNames: 'ermek-[name][extname]',
      },
    },
  },
  server: {
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
