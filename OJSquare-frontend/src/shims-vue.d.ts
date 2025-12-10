/* eslint-disable */
declare module "*.vue" {
  import type { DefineComponent } from "vue";
  const component: DefineComponent<{}, {}, any>;
  export default component;
}
// 添加 SVG 模块类型声明
declare module "*.svg" {
  const content: string;
  export default content;
}
