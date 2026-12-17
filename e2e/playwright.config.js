import { defineConfig } from '@playwright/test'

// Os testes usam o sistema rodando: backend + front-end.
// Por padrão, o front do Vite (npm run dev). Para testar o Docker, use E2E_URL=http://localhost:3000
export default defineConfig({
  testDir: './tests',
  use: {
    baseURL: process.env.E2E_URL || 'http://localhost:5173',
    browserName: 'chromium',
  },
})
