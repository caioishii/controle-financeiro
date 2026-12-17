import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

export default defineConfig({
  plugins: [react()],
  server: {
    // Em desenvolvimento, as chamadas para /api vão para o backend.
    // Assim o navegador acha que é tudo o mesmo site e não precisa de CORS.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
