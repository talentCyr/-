import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export default defineConfig({
    plugins: [vue()],
    resolve: {
        alias: {
            '@': resolve(__dirname, 'src'),
            '@api': resolve(__dirname, 'src/api'),
            '@views': resolve(__dirname, 'src/views'),
            '@components': resolve(__dirname, 'src/components'),
            '@utils': resolve(__dirname, 'src/utils'),
            '@assets': resolve(__dirname, 'src/assets'),
            '@stores': resolve(__dirname, 'src/stores'),
            '@router': resolve(__dirname, 'src/router')
        }
    },
    server: {
        port: 3000,
        host: true,
        open: true,
        proxy: {
            '/api': {
                target: 'http://localhost:8080',  // ✅ 后端地址
                changeOrigin: true,               // ✅ 允许跨域
                secure: false,                    // ✅ 允许 HTTP
                // 不需要 rewrite，因为后端 context-path 已经是 /api
            }
        }
    }
})
