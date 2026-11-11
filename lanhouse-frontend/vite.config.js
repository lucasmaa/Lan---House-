import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    // 127.0.0.1 e não localhost: mantém a sessão do usuário separada da do painel
    // do operador (ver src/api/client.js). Abrir por localhost:5174 ainda funciona,
    // e o index.html redireciona para 127.0.0.1.
    host: '127.0.0.1',
    port: 5174,
    strictPort: true,
  }
})
