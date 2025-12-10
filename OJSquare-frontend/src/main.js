import { createApp } from "vue";
import App from "./App.vue";
import ArcoVue from "@arco-design/web-vue";
import "@arco-design/web-vue/dist/arco.css";
import router from "./router";
import store from "./store";
import "@/plugins/axios";
import "@/access";
import "bytemd/dist/index.css";
// import { getApiConfig } from "@/config/api";
// 配置API基础URL
// const apiConfig = getApiConfig();
// 动态更新OpenAPI配置
if (typeof window !== "undefined") {
    // 在浏览器环境中动态更新API配置
    import("../generated/core/OpenAPI").then(({ OpenAPI }) => {
        // OpenAPI.BASE = apiConfig.BASE_URL;
    });
}
createApp(App).use(ArcoVue).use(store).use(router).mount("#app");
//# sourceMappingURL=main.js.map