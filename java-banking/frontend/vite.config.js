import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import { homedir } from 'node:os'
import { resolve } from 'node:path'

export default defineConfig({
  plugins: [react()],

  cacheDir: resolve(
    homedir(),
    '.cache',
    'novaledger',
    'vite'
  ),

  server: {
    host: '127.0.0.1',
    port: 5173,
    strictPort: true,

    proxy: {
      '/api': {
        target: 'http://127.0.0.1:9091',
        changeOrigin: true
      },
      '/transaction': {
        target: 'http://127.0.0.1:9091',
        changeOrigin: true
      },
      '/health': {
        target: 'http://127.0.0.1:9091',
        changeOrigin: true
      }
    }
  }
})
