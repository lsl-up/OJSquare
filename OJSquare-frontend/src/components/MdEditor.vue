<template>
  <Editor
    :value="value"
    :mode="mode"
    :plugins="plugins"
    :upload-images="uploadImages"
    @change="handleChange"
  />
</template>

<script setup lang="ts">
import gfm from "@bytemd/plugin-gfm";
import highlight from "@bytemd/plugin-highlight";
import { Editor } from "@bytemd/vue-next";
import { withDefaults, defineProps } from "vue";
import axios from "axios";
import { Message } from "@arco-design/web-vue";
import { OpenAPI } from "../../generated";

/**
 * 定义组件属性类型
 */
interface Props {
  value: string;
  mode?: string;
  handleChange: (v: string) => void;
}

const plugins = [
  gfm(),
  highlight(),
  // Add more plugins here
];

/**
 * 给组件指定初始值
 */
const props = withDefaults(defineProps<Props>(), {
  value: () => "",
  mode: () => "split",
  handleChange: (v: string) => {
    console.log(v);
  },
});

// 图片上传处理：调用后端题解图片上传接口
const uploadImages = async (files: File[]) => {
  const results: { url: string }[] = [];

  for (const file of files) {
    const formData = new FormData();
    formData.append("file", file);

    try {
      const res = await axios.post(
        `${OpenAPI.BASE}/api/community/solution/image/upload`,
        formData,
        {
          headers: {
            "Content-Type": "multipart/form-data",
          },
          withCredentials: true,
        }
      );

      const url = res.data?.data;
      if (typeof url === "string" && url) {
        // 后端返回的是 /api/community/solution-images/xxx 的相对路径
        // 这里加上网关 BASE，生成完整可访问的图片 URL
        const fullUrl = `${OpenAPI.BASE}${url}`;
        results.push({ url: fullUrl });
      }
    } catch (e) {
      console.error("上传图片失败", e);
      Message.error("上传图片失败");
    }
  }

  return results;
};
</script>

<style>
.bytemd-toolbar-icon.bytemd-tippy.bytemd-tippy-right:last-child {
  display: none;
}

/* ==================== 编辑器预览区域图片限制 ==================== */
/* 只限制预览区域的图片，不影响编辑区域 */
:deep(.bytemd-preview) img,
:deep(.bytemd-preview-body) img {
  max-width: 100% !important;
  height: auto !important;
  display: block;
  margin: 16px auto;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 确保预览区域内容不会溢出 */
:deep(.bytemd-preview),
:deep(.bytemd-preview-body) {
  max-width: 100%;
  overflow-x: auto;
  word-wrap: break-word;
  overflow-wrap: break-word;
}

/* 编辑区域保持原样，不做限制 */
:deep(.bytemd-editor) {
  /* 编辑区域不受影响 */
}
</style>
