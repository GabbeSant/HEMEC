import { defineConfig, loadEnv } from "vite";

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), "HEMEC_");
  return {
    server: { proxy: { "/api": env.HEMEC_PROXY_TARGET || "http://127.0.0.1:8080" } },
  };
});
