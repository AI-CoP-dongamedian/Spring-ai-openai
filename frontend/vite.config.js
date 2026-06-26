import {defineConfig} from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig({
    plugins: [react()],
    server: {
        port: 5173,
        proxy: {
            // 브라우저가 /chat 으로 요청하면 Vite가 8080 백엔드로 대신 전달 → CORS 불필요
            '/chat': 'http://localhost:8080',
        },
    },
});
