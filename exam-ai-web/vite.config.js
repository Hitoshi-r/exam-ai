import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    proxy: {
      '/user': 'http://localhost:8080',
      '/ai': 'http://localhost:8080',
      '/ocr': 'http://localhost:8080',
      '/practice': 'http://localhost:8080',
      '/question': 'http://localhost:8080',
      '/questions': 'http://localhost:8080',
      '/wrong': 'http://localhost:8080',
      '/study': 'http://localhost:8080',
      '/report': 'http://localhost:8080',
      '/corrections': 'http://localhost:8080'
    }
  }
})
