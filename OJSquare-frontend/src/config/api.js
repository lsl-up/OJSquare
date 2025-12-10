"use strict";
// // API配置文件
// export const API_CONFIG = {
//     // 开发环境
//     development: {
//         BASE_URL: "http://localhost:8101",
//     },
//     // 生产环境 - 需要根据你的后端服务地址修改
//     production: {
//         BASE_URL:
//             process.env.VUE_APP_API_BASE_URL ||
//             "https://lsl-oj-backend-171609-8-1349078179.sh.run.tcloudbase.com",
//     },
// };
//
// // 获取当前环境的配置
// export const getApiConfig = () => {
//     const env = process.env.NODE_ENV || "development";
//     return API_CONFIG[env as keyof typeof API_CONFIG] || API_CONFIG.development;
// };
//
// // 更新OpenAPI配置
// export const updateOpenAPIConfig = () => {
//     const config = getApiConfig();
//     // 这里会在运行时更新OpenAPI的BASE配置
//     return config.BASE_URL;
// };
//# sourceMappingURL=api.js.map