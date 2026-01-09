<template>
  <div id="solutionDetailView">
    <a-spin :loading="loading" style="width: 100%; min-height: 100vh">
      <div v-if="solution" class="solution-container">
        <!-- 头部：标题和作者信息 -->
        <div class="solution-header">
          <h1 class="solution-title">{{ solution.title }}</h1>

          <div class="solution-meta">
            <!-- 作者信息 -->
            <div class="author-section">
              <a-avatar :size="40">
                {{ solution.user?.userName?.charAt(0)?.toUpperCase() || "?" }}
              </a-avatar>
              <div class="author-info">
                <div class="author-name">
                  {{ solution.user?.userName || "匿名用户" }}
                </div>
                <div class="publish-info">
                  <a-space :size="16">
                    <span>
                      <icon-clock-circle />
                      {{ formatTime(solution.createtime) }}
                    </span>
                    <span>
                      <icon-eye />
                      {{ solution.viewcount || 0 }} 浏览
                    </span>
                  </a-space>
                </div>
              </div>
            </div>

            <!-- 统计和操作 -->
            <div class="action-section">
              <a-space :size="16">
                <a-button
                  :type="solution.isLiked ? 'primary' : 'outline'"
                  @click="handleLike"
                >
                  <template #icon>
                    <icon-thumb-up />
                  </template>
                  {{ solution.likecount || 0 }}
                </a-button>
                <a-button
                  :type="solution.isCollected ? 'primary' : 'outline'"
                  @click="handleCollect"
                >
                  <template #icon>
                    <icon-star />
                  </template>
                  {{ solution.collectcount || 0 }}
                </a-button>
                <a-button type="outline">
                  <template #icon>
                    <icon-share-alt />
                  </template>
                  分享
                </a-button>
              </a-space>
            </div>
          </div>

          <!-- 标签信息 -->
          <div class="tags-section">
            <a-space :size="8">
              <a-tag v-if="solution.language" color="blue" size="medium">
                {{ solution.language }}
              </a-tag>
              <a-tag v-if="solution.timecomplexity" color="green" size="medium">
                时间: {{ solution.timecomplexity }}
              </a-tag>
              <a-tag
                v-if="solution.spacecomplexity"
                color="orange"
                size="medium"
              >
                空间: {{ solution.spacecomplexity }}
              </a-tag>
            </a-space>
          </div>
        </div>

        <!-- 主体内容 -->
        <div class="solution-content">
          <!-- Markdown 内容 -->
          <a-card title="题解内容" class="content-card">
            <MdViewer :value="solution.content || '暂无内容'" />
          </a-card>

          <!-- 代码示例 -->
          <a-card v-if="solution.code" title="代码示例" class="code-card">
            <div
              class="code-example-wrapper"
              :class="{ collapsed: codeCollapsed }"
            >
              <div class="code-toolbar-top">
                <span class="code-language-tag">{{
                  solution.language || "Java"
                }}</span>
                <a-button type="text" size="small" @click="copyCode">
                  <template #icon>
                    <icon-copy />
                  </template>
                  复制
                </a-button>
              </div>
              <div class="code-editor-container">
                <CodeEditor
                  :value="solution.code"
                  :language="solution.language?.toLowerCase() || 'java'"
                  :handle-change="() => {}"
                  :readonly="true"
                />
                <!-- 悬浮在底部中央的展开/收起按钮 -->
                <div
                  v-if="isCodeLong"
                  class="expand-button-wrapper"
                  @click="toggleCodeCollapse"
                >
                  <span class="expand-button-text">
                    {{ codeCollapsed ? "展开" : "收起" }}
                    <icon-down v-if="codeCollapsed" class="expand-icon" />
                    <icon-up v-else class="expand-icon" />
                  </span>
                </div>
              </div>
            </div>
          </a-card>
        </div>

        <!-- 底部：相关题解推荐 -->
        <div class="related-solutions">
          <h3>相关题解</h3>
          <a-empty v-if="!relatedSolutions.length" description="暂无相关题解" />
          <div v-else class="related-list">
            <div
              v-for="item in relatedSolutions"
              :key="item.id"
              class="related-item"
              @click="goToSolution(item.id)"
            >
              <div class="related-title">{{ item.title }}</div>
              <div class="related-meta">
                <span>{{ item.user?.userName }}</span>
                <span>👁 {{ item.viewcount }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 评论区（可选） -->
        <div class="comment-section">
          <a-card title="评论">
            <a-comment align="right">
              <template #avatar>
                <a-avatar>
                  {{ currentUser?.userName?.charAt(0)?.toUpperCase() || "?" }}
                </a-avatar>
              </template>
              <template #content>
                <a-input
                  v-model="commentText"
                  placeholder="写下你的评论..."
                  :max-length="500"
                />
              </template>
              <template #actions>
                <a-button type="primary" @click="handleComment">
                  发表评论
                </a-button>
              </template>
            </a-comment>

            <a-divider />

            <!-- 评论列表占位 -->
            <a-empty description="暂无评论" />
          </a-card>
        </div>
      </div>

      <!-- 加载失败 -->
      <a-result
        v-else-if="!loading"
        status="404"
        title="题解不存在"
        subtitle="该题解可能已被删除或不存在"
      >
        <template #extra>
          <a-button type="primary" @click="router.push('/')">
            返回首页
          </a-button>
        </template>
      </a-result>
    </a-spin>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useRouter, useRoute } from "vue-router";
import { SolutionControllerService, type SolutionVO } from "../../../generated";
import { Message } from "@arco-design/web-vue";
import MdViewer from "@/components/MdViewer.vue";
import CodeEditor from "@/components/CodeEditor.vue";
import {
  IconClockCircle,
  IconEye,
  IconThumbUp,
  IconStar,
  IconShareAlt,
  IconDown,
  IconUp,
  IconCopy,
} from "@arco-design/web-vue/es/icon";

const router = useRouter();
const route = useRoute();

// 题解数据
const solution = ref<SolutionVO | null>(null);
const loading = ref(true);

// 相关题解
const relatedSolutions = ref<SolutionVO[]>([]);

// 当前用户（从 store 获取，这里简化处理）
const currentUser = ref<any>(null);

// 评论文本
const commentText = ref("");

// 代码折叠状态
const codeCollapsed = ref(true); // 默认折叠
const isCodeLong = ref(false); // 代码是否较长

// 切换代码折叠
const toggleCodeCollapse = () => {
  codeCollapsed.value = !codeCollapsed.value;
};

// 复制代码
const copyCode = async () => {
  if (!solution.value?.code) return;

  try {
    await navigator.clipboard.writeText(solution.value.code);
    Message.success("复制成功");
  } catch (err) {
    console.error("复制失败", err);
    Message.error("复制失败");
  }
};

// 获取题解详情
const loadSolutionDetail = async () => {
  const id = route.params.id as string;
  if (!id) {
    Message.error("题解ID不存在");
    return;
  }

  loading.value = true;
  try {
    const res = await SolutionControllerService.getSolutionByIdUsingGet(
      Number(id)
    );

    if (res.code === 0 && res.data) {
      solution.value = res.data;

      // 检查代码是否较长（超过 10 行）
      if (res.data.code) {
        const lineCount = res.data.code.split("\n").length;
        isCodeLong.value = lineCount > 10;
        codeCollapsed.value = isCodeLong.value; // 如果代码长就默认折叠
      }

      // 加载相关题解
      loadRelatedSolutions(res.data.questionid);
    } else {
      Message.error(res.message || "加载失败");
    }
  } catch (error) {
    console.error("加载题解失败", error);
    Message.error("加载失败");
  } finally {
    loading.value = false;
  }
};

// 加载相关题解（同一题目的其他题解）
const loadRelatedSolutions = async (questionId: number | undefined) => {
  if (!questionId) return;

  try {
    const res = await SolutionControllerService.listSolutionByPageUsingPost({
      current: 1,
      pageSize: 5,
      questionid: questionId,
      sortField: "viewcount",
      sortOrder: "descend",
    });

    if (res.code === 0 && res.data) {
      // 过滤掉当前题解
      relatedSolutions.value = (res.data.records || []).filter(
        (item: SolutionVO) => item.id !== solution.value?.id
      );
    }
  } catch (error) {
    console.error("加载相关题解失败", error);
  }
};

// 格式化时间
const formatTime = (timeStr: string | undefined) => {
  if (!timeStr) return "未知时间";

  const time = new Date(timeStr).getTime();
  const now = Date.now();
  const diff = now - time;

  const minute = 60 * 1000;
  const hour = 60 * minute;
  const day = 24 * hour;

  if (diff < minute) return "刚刚";
  if (diff < hour) return Math.floor(diff / minute) + "分钟前";
  if (diff < day) return Math.floor(diff / hour) + "小时前";
  if (diff < day * 30) return Math.floor(diff / day) + "天前";

  return new Date(timeStr).toLocaleDateString("zh-CN");
};

// 点赞
const handleLike = () => {
  Message.info("点赞功能开发中...");
  // TODO: 调用点赞接口
};

// 收藏
const handleCollect = () => {
  Message.info("收藏功能开发中...");
  // TODO: 调用收藏接口
};

// 发表评论
const handleComment = () => {
  if (!commentText.value.trim()) {
    Message.warning("请输入评论内容");
    return;
  }
  Message.info("评论功能开发中...");
  // TODO: 调用评论接口
};

// 跳转到其他题解
const goToSolution = (id: number | undefined) => {
  if (id) {
    router.push(`/solution/${id}`);
    // 重新加载数据
    loadSolutionDetail();
  }
};

// 页面加载时获取数据
onMounted(() => {
  loadSolutionDetail();
});
</script>

<style scoped>
#solutionDetailView {
  min-height: 100vh;
  background: #f5f5f5;
}

.solution-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
}

/* 头部样式 */
.solution-header {
  background: white;
  padding: 20px 24px;
  border-radius: 8px;
  margin-bottom: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.solution-title {
  font-size: 28px;
  font-weight: 600;
  color: #1d1d1f;
  margin-bottom: 16px;
  line-height: 1.3;
}

.solution-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.author-section {
  display: flex;
  gap: 12px;
  align-items: center;
}

.author-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.author-name {
  font-size: 16px;
  font-weight: 500;
  color: #1d1d1f;
}

.publish-info {
  font-size: 14px;
  color: #86868b;
}

.action-section {
  display: flex;
  gap: 12px;
}

.tags-section {
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

/* 内容样式 */
.solution-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.content-card,
.code-card {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

:deep(.arco-card-header) {
  font-size: 20px;
  font-weight: 600;
}

:deep(.md-viewer),
:deep(.md-viewer-wrapper) {
  padding: 16px 0;
  font-size: 16px;
  line-height: 1.8;
  max-width: 100%;
  overflow: hidden;
}

/* 确保图片不会超出卡片容器 */
.content-card :deep(img) {
  max-width: 100% !important;
  height: auto !important;
  display: block;
  margin: 16px auto;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 内容区域防止溢出 */
.content-card :deep(.arco-card-body) {
  overflow: hidden;
  max-width: 100%;
}

/* 相关题解 */
.related-solutions {
  background: white;
  padding: 32px;
  border-radius: 8px;
  margin-top: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.related-solutions h3 {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 16px;
}

.related-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.related-item {
  padding: 16px;
  border: 1px solid #e5e5e7;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.related-item:hover {
  border-color: #0071e3;
  background: #f5f9ff;
  transform: translateX(4px);
}

.related-title {
  font-size: 16px;
  font-weight: 500;
  color: #1d1d1f;
  margin-bottom: 8px;
}

.related-meta {
  font-size: 14px;
  color: #86868b;
  display: flex;
  gap: 16px;
}

/* 代码示例折叠样式 */
.code-example-wrapper {
  position: relative;
}

.code-toolbar-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 16px;
  height: 40px;
  background: #21252b;
  border-radius: 8px 8px 0 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  margin-bottom: 0;
}

.code-language-tag {
  font-size: 12px;
  font-weight: 600;
  color: #61afef;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

/* 复制按钮样式 - 复用 MdViewer 的按钮样式 */
.code-toolbar-top .arco-btn {
  padding: 6px 12px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 4px;
  color: #abb2bf;
  font-size: 12px;
  transition: all 0.2s;
  height: auto;
}

.code-toolbar-top .arco-btn:hover {
  background: rgba(255, 255, 255, 0.15);
  border-color: rgba(255, 255, 255, 0.3);
  color: #ffffff;
}

.code-toolbar-top .arco-btn .arco-icon {
  color: #abb2bf;
}

.code-toolbar-top .arco-btn:hover .arco-icon {
  color: #ffffff;
}

.code-editor-container {
  transition: max-height 0.3s ease;
  overflow: hidden;
}

/* 折叠状态 */
.code-example-wrapper.collapsed .code-editor-container {
  max-height: 300px;
  position: relative;
  overflow: hidden !important; /* 禁用滚动 */
}

/* 折叠状态下禁用内部滚动 */
.code-example-wrapper.collapsed .code-editor-container :deep(*) {
  overflow: hidden !important;
}

/* 折叠状态下禁用 CodeEditor 的滚动 */
.code-example-wrapper.collapsed :deep(.monaco-editor),
.code-example-wrapper.collapsed :deep(.monaco-editor .overflow-guard),
.code-example-wrapper.collapsed :deep(.monaco-scrollable-element) {
  overflow: hidden !important;
}

/* 折叠状态的阴影加深效果 - 只用黑色阴影，不要白色遮罩 */
.code-example-wrapper.collapsed .code-editor-container::after {
  content: "";
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 200px;
  background: linear-gradient(
    to bottom,
    transparent 0%,
    rgba(0, 0, 0, 0.12) 12%,
    rgba(0, 0, 0, 0.28) 24%,
    rgba(0, 0, 0, 0.45) 36%,
    rgba(0, 0, 0, 0.62) 48%,
    rgba(0, 0, 0, 0.76) 58%,
    rgba(0, 0, 0, 0.87) 68%,
    rgba(0, 0, 0, 0.94) 78%,
    rgba(0, 0, 0, 0.98) 88%,
    rgba(0, 0, 0, 1) 100%
  );
  pointer-events: none;
  z-index: 10;
}

/* 展开状态 */
.code-example-wrapper:not(.collapsed) .code-editor-container {
  max-height: none;
}

/* 悬浮展开/收起按钮 */
.expand-button-wrapper {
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

.expand-button-text {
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

.expand-button-text:hover {
  background: rgba(0, 0, 0, 0.85);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.3);
  transform: translateY(-2px);
}

.expand-icon {
  font-size: 12px;
  transition: transform 0.3s ease;
}

/* 收起状态时按钮在渐变遮罩上方 */
.code-example-wrapper.collapsed .expand-button-wrapper {
  bottom: 16px;
}

/* 展开状态时按钮位置 */
.code-example-wrapper:not(.collapsed) .expand-button-wrapper {
  bottom: 16px;
}

/* 评论区 */
.comment-section {
  background: white;
  padding: 32px;
  border-radius: 8px;
  margin-top: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 响应式 */
@media (max-width: 768px) {
  .solution-container {
    padding: 16px;
  }

  .solution-header {
    padding: 24px 16px;
  }

  .solution-title {
    font-size: 24px;
  }

  .solution-meta {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
}
</style>
