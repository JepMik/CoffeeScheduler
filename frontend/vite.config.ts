import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    react({
      babel: {
        plugins: [['babel-plugin-react-compiler']],
      },
    }),
  ],
  server: {
    port: 5173,           // Specific port
    strictPort: true,     // Exit if port is in use (set to false to try next available port)
    host: true,           // Listen on all addresses
  },
})
