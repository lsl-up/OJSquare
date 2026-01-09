<template>
  <div class="md-viewer-wrapper">
    <Viewer :value="value" :plugins="plugins" />
  </div>
</template>

<script setup lang="ts">
import gfm from "@bytemd/plugin-gfm";
import highlight from "@bytemd/plugin-highlight";
import { Viewer } from "@bytemd/vue-next";
import { withDefaults, defineProps, onMounted, nextTick, watch } from "vue";
import { Message } from "@arco-design/web-vue";

interface Props {
  value: string;
}

const plugins = [gfm(), highlight()];

const props = withDefaults(defineProps<Props>(), {
  value: () => "",
});

// 添加代码块工具栏
const enhanceCodeBlocks = () => {
  // 延迟执行，确保 bytemd 已经渲染完成
  setTimeout(() => {
    // 尝试多个选择器
    let codeBlocks = document.querySelectorAll(".md-viewer-wrapper pre");

    if (codeBlocks.length === 0) {
      codeBlocks = document.querySelectorAll(".bytemd pre");
    }

    if (codeBlocks.length === 0) {
      codeBlocks = document.querySelectorAll(".markdown-body pre");
    }

    if (codeBlocks.length === 0) {
      codeBlocks = document.querySelectorAll(".bytemd-preview pre");
    }

    if (codeBlocks.length === 0) {
      // 使用全局选择器作为降级方案，但要确保只处理 md-viewer-wrapper 内的
      const wrapper = document.querySelector(".md-viewer-wrapper");
      if (wrapper) {
        codeBlocks = wrapper.querySelectorAll("pre");
      }
    }

    codeBlocks.forEach((pre) => {
      // ✅ 类型断言：将 Element 转换为 HTMLPreElement
      const preElement = pre as HTMLPreElement;

      // 避免重复添加工具栏
      if (preElement.querySelector(".code-toolbar")) {
        return;
      }

      const codeElement = preElement.querySelector("code");
      if (!codeElement) {
        return;
      }

      // 获取语言标识
      const className = codeElement.className || "";
      const languageMatch = className.match(/language-(\w+)/);
      const language = languageMatch ? languageMatch[1] : "text";

      // 检查代码块高度是否超过限制
      const maxHeight = 300; // 最大高度 300px
      const codeHeight = codeElement.scrollHeight;
      const needExpand = codeHeight > maxHeight;

      // 创建工具栏容器
      const toolbar = document.createElement("div");
      toolbar.className = "code-toolbar";
      toolbar.innerHTML = `
        <div class="code-toolbar-left">
          <span class="code-language">${language}</span>
        </div>
        <div class="code-toolbar-right">
          <button class="code-btn copy-btn" title="复制代码">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="9" y="9" width="13" height="13" rx="2" ry="2"></rect>
              <path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"></path>
            </svg>
            <span>复制</span>
          </button>
        </div>
      `;

      preElement.style.position = "relative";
      preElement.insertBefore(toolbar, preElement.firstChild);

      // 如果需要折叠，创建悬浮的展开/收起按钮
      if (needExpand) {
        const floatingBtn = document.createElement("div");
        floatingBtn.className = "floating-expand-btn";
        floatingBtn.innerHTML = `
          <span class="floating-btn-text">
            展开
            <svg class="floating-icon" width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="6 9 12 15 18 9"></polyline>
            </svg>
          </span>
        `;
        preElement.appendChild(floatingBtn);
      }

      // 如果需要折叠，设置初始状态
      if (needExpand) {
        preElement.classList.add("code-collapsed");
        // 直接设置 inline 样式，确保生效
        preElement.style.maxHeight = "300px";
        preElement.style.overflow = "hidden";
      }

      // 悬浮展开/收起按钮功能
      const floatingBtn = preElement.querySelector(".floating-expand-btn");
      if (floatingBtn) {
        floatingBtn.addEventListener("click", () => {
          const isCollapsed = preElement.classList.contains("code-collapsed");
          const btnText = floatingBtn.querySelector(
            ".floating-btn-text"
          ) as HTMLElement;
          const icon = floatingBtn.querySelector(
            ".floating-icon"
          ) as SVGElement;

          if (isCollapsed) {
            // 展开
            preElement.classList.remove("code-collapsed");
            preElement.classList.add("code-expanded");
            preElement.style.maxHeight = "none";
            preElement.style.overflow = "auto";
            if (btnText) {
              btnText.innerHTML = `
                收起
                <svg class="floating-icon" width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="18 15 12 9 6 15"></polyline>
                </svg>
              `;
            }
          } else {
            // 收起
            preElement.classList.add("code-collapsed");
            preElement.classList.remove("code-expanded");
            preElement.style.maxHeight = "300px";
            preElement.style.overflow = "hidden";
            if (btnText) {
              btnText.innerHTML = `
                展开
                <svg class="floating-icon" width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="6 9 12 15 18 9"></polyline>
                </svg>
              `;
            }
          }
        });
      }

      // 复制功能
      const copyBtn = toolbar.querySelector(".copy-btn");
      if (copyBtn) {
        copyBtn.addEventListener("click", async () => {
          const code = codeElement.textContent || "";
          try {
            await navigator.clipboard.writeText(code);
            Message.success("复制成功");

            // 修改按钮状态
            const span = copyBtn.querySelector("span") as HTMLElement;
            if (span) {
              const originalText = span.textContent;
              span.textContent = "已复制";
              setTimeout(() => {
                span.textContent = originalText;
              }, 2000);
            }
          } catch (err) {
            console.error("复制失败", err);
            Message.error("复制失败");
          }
        });
      }
    });
  }, 300); // 延迟 300ms 执行
};

// 监听内容变化
watch(
  () => props.value,
  () => {
    enhanceCodeBlocks();
  },
  { flush: "post" }
);

onMounted(() => {
  enhanceCodeBlocks();
});
</script>

<style scoped>
.md-viewer-wrapper {
  width: 100%;
  overflow: hidden; /* 防止内容溢出 */
}

/* ==================== 图片样式限制 ==================== */
.md-viewer-wrapper :deep(img) {
  max-width: 100% !important;
  height: auto !important;
  display: block;
  margin: 16px auto;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 确保图片容器也不会溢出 */
.md-viewer-wrapper :deep(p),
.md-viewer-wrapper :deep(div),
.md-viewer-wrapper :deep(.bytemd),
.md-viewer-wrapper :deep(.markdown-body) {
  max-width: 100%;
  overflow-x: auto;
  word-wrap: break-word;
  overflow-wrap: break-word;
}

/* 代码块容器样式 - 使用多个选择器确保能匹配到 */
/* ✅ 所有选择器都限定在 .md-viewer-wrapper 内，避免影响编辑器 */
.md-viewer-wrapper :deep(pre),
.md-viewer-wrapper :deep(.bytemd pre),
.md-viewer-wrapper :deep(.markdown-body pre),
.md-viewer-wrapper :deep(.bytemd-preview pre) {
  position: relative;
  background: #282c34 !important;
  border-radius: 8px;
  padding: 48px 16px 16px 16px !important;
  margin: 16px 0;
  overflow-x: auto;
  transition: max-height 0.3s ease;
}

/* 折叠状态 */
.md-viewer-wrapper :deep(pre.code-collapsed) {
  max-height: 300px;
  overflow: hidden;
  position: relative;
}

/* 折叠状态的阴影加深效果 - 只用黑色阴影 */
.md-viewer-wrapper :deep(pre.code-collapsed::after) {
  content: "";
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 180px;
  background: linear-gradient(
    to bottom,
    transparent 0%,
    rgba(0, 0, 0, 0.15) 14%,
    rgba(0, 0, 0, 0.32) 26%,
    rgba(0, 0, 0, 0.5) 38%,
    rgba(0, 0, 0, 0.66) 50%,
    rgba(0, 0, 0, 0.78) 61%,
    rgba(0, 0, 0, 0.88) 72%,
    rgba(0, 0, 0, 0.95) 82%,
    rgba(0, 0, 0, 0.98) 91%,
    rgba(0, 0, 0, 1) 100%
  );
  pointer-events: none;
  z-index: 5;
}

/* 展开状态 */
.md-viewer-wrapper :deep(pre.code-expanded) {
  max-height: none;
  overflow-x: auto;
}

/* ✅ 确保所有样式都限定在 .md-viewer-wrapper 内 */

.md-viewer-wrapper :deep(pre code) {
  background: transparent !important;
  color: #abb2bf;
  font-size: 14px;
  line-height: 1.6;
  font-family: "Consolas", "Monaco", "Courier New", monospace;
}

/* 工具栏样式 */
.md-viewer-wrapper :deep(.code-toolbar) {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 40px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 16px;
  background: #21252b;
  border-radius: 8px 8px 0 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  z-index: 1;
}

.md-viewer-wrapper :deep(.code-toolbar-left) {
  display: flex;
  align-items: center;
}

.md-viewer-wrapper :deep(.code-language) {
  font-size: 12px;
  color: #61afef;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.md-viewer-wrapper :deep(.code-lines-info) {
  margin-left: 12px;
  font-size: 11px;
  color: #5c6370;
  font-style: italic;
}

.md-viewer-wrapper :deep(.code-toolbar-right) {
  display: flex;
  gap: 8px;
}

.md-viewer-wrapper :deep(.code-btn) {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 4px;
  color: #abb2bf;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.md-viewer-wrapper :deep(.code-btn:hover) {
  background: rgba(255, 255, 255, 0.15);
  border-color: rgba(255, 255, 255, 0.3);
  color: #ffffff;
}

.md-viewer-wrapper :deep(.code-btn svg) {
  width: 14px;
  height: 14px;
}

.md-viewer-wrapper :deep(.copy-btn:hover) {
  background: rgba(97, 175, 239, 0.2);
  border-color: #61afef;
  color: #61afef;
}

/* 悬浮展开/收起按钮样式 */
.md-viewer-wrapper :deep(.floating-expand-btn) {
  position: absolute;
  bottom: 16px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 20;
  cursor: pointer;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateX(-50%) translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateX(-50%) translateY(0);
  }
}

.md-viewer-wrapper :deep(.floating-btn-text),
:deep(.floating-btn-text) {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 20px;
  background: rgba(0, 0, 0, 0.75);
  color: #fff;
  font-size: 14px;
  border-radius: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
  transition: all 0.3s ease;
  backdrop-filter: blur(4px);
}

.md-viewer-wrapper :deep(.floating-btn-text:hover),
:deep(.floating-btn-text:hover) {
  background: rgba(0, 0, 0, 0.85);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.3);
  transform: translateY(-2px);
}

.md-viewer-wrapper :deep(.floating-icon),
:deep(.floating-icon) {
  font-size: 12px;
  transition: transform 0.3s ease;
}

/* 语法高亮颜色调整（Atom One Dark 主题） */
.md-viewer-wrapper :deep(.hljs-keyword),
.md-viewer-wrapper :deep(.hljs-selector-tag),
.md-viewer-wrapper :deep(.hljs-built_in) {
  color: #c678dd;
}

.md-viewer-wrapper :deep(.hljs-string),
.md-viewer-wrapper :deep(.hljs-attr) {
  color: #98c379;
}

.md-viewer-wrapper :deep(.hljs-number) {
  color: #d19a66;
}

.md-viewer-wrapper :deep(.hljs-comment) {
  color: #5c6370;
  font-style: italic;
}

.md-viewer-wrapper :deep(.hljs-title),
.md-viewer-wrapper :deep(.hljs-function) {
  color: #61afef;
}

.md-viewer-wrapper :deep(.hljs-type) {
  color: #e5c07b;
}

/* 行内代码样式 */
.md-viewer-wrapper :deep(code:not(pre code)) {
  background: rgba(135, 131, 120, 0.15);
  color: #e96900;
  padding: 2px 6px;
  border-radius: 3px;
  font-size: 0.9em;
  font-family: "Consolas", "Monaco", "Courier New", monospace;
}

/* 响应式 */
@media (max-width: 768px) {
  .md-viewer-wrapper :deep(.code-toolbar) {
    padding: 0 12px;
  }

  .md-viewer-wrapper :deep(.code-btn span) {
    display: none;
  }

  .md-viewer-wrapper :deep(.code-btn) {
    padding: 6px;
  }
}
</style>
