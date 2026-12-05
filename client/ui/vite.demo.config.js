import { defineConfig } from "vite";
import { fileURLToPath } from "node:url";

export default defineConfig({
  build: {
    outDir: "dist-demo",
    rolldownOptions: {
      input: ["index.html", "acceso.html", "gestion-demo.html"].map(pagina => fileURLToPath(new URL(pagina, import.meta.url))),
    },
  },
});
