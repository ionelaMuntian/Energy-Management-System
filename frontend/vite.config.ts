// vite.config.ts
import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

export default defineConfig({
  plugins: [react()],

  server: {
    port: 5173,

    proxy: {
      /**
       * REST API → Traefik
       */
      "/api": {
        target: "http://localhost:80",
        changeOrigin: true,
        secure: false,
      },

      /**
       * WebSocket / SockJS → Traefik (NOT 8086)
       */
      "/ws": {
        target: "http://localhost:80",
        ws: true,
        changeOrigin: true,
        secure: false,
      },
    },
  },

  define: {
    global: "globalThis",
  },
});
