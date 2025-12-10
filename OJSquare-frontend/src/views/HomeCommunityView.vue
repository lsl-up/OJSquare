<template>
  <div id="homeCommunityView">
    <!-- Hero 横幅 -->
    <section class="hero">
      <!-- 背景光晕效果 -->
      <div class="hero-glow"></div>

      <div class="hero-inner">
        <!-- 左侧内容区 -->
        <div class="hero-left">
          <!-- 信任徽章 -->
          <div class="hero-badges">
            <span class="badge">精选题解平台</span>
            <span class="badge">百万开发者聚集</span>
          </div>

          <!-- 主标题 -->
          <h1 class="hero-title">
            <img
              src="https://www.oracle.com/a/ocom/img/cb71-java-logo.png"
              alt="Java"
              class="java-logo"
              onerror="this.style.display='none'"
            />
            <span class="highlight">Java</span> 题解社区
          </h1>

          <!-- 副标题 -->
          <p class="hero-subtitle">
            精选算法题解，百万开发者交流，提升你的代码实力！
          </p>

          <!-- 行动按钮 -->
          <div class="hero-actions">
            <a-button
              type="primary"
              size="large"
              class="btn-primary"
              @click="toSearch"
            >
              立即刷题
            </a-button>
            <a-button size="large" class="btn-secondary" @click="toQuestions">
              查看热门
            </a-button>
            <a-button type="primary" size="large" @click="toSolutionAdd">
              立即撰写
            </a-button>
          </div>
        </div>

        <!-- 右侧视觉区 -->
        <div class="hero-right">
          <!-- 发光的代码编辑器窗口 -->
          <div class="code-editor">
            <!-- 窗口控制点 -->
            <div class="editor-header">
              <div class="control-dots">
                <span class="dot red"></span>
                <span class="dot yellow"></span>
                <span class="dot green"></span>
              </div>
              <div class="editor-title">Solution.java</div>
            </div>

            <!-- 代码内容 -->
            <div class="editor-content">
              <pre><span class="line-num">1</span> <span class="keyword">public class</span> <span class="class-name">Solution</span> {
<span class="line-num">2</span>   <span class="keyword">public static void</span> <span class="method">main</span>(<span class="type">String</span>[] args) {
<span class="line-num">3</span>     <span class="type">System</span>.<span class="field">out</span>.<span class="method">println</span>(<span class="string">"Welcome!"</span>);
<span class="line-num">4</span>     <span class="comment">// 开启你的刷题之旅</span>
<span class="line-num">5</span>   }
<span class="line-num">6</span> }</pre>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 主要内容区域 - 左右两栏布局 -->
    <section class="main-content">
      <div class="content-container">
        <!-- 左侧：用户发布的题解文章 -->
        <div class="main-column">
          <!-- 加载状态 -->
          <a-spin :loading="loading" style="width: 100%; min-height: 400px">
            <!-- 题解列表 -->
            <div
              v-for="solution in solutions"
              :key="solution.id"
              class="article-card"
              @click="router.push(`/solution/${solution.id}`)"
              style="cursor: pointer"
            >
              <div class="article-header">
                <div class="author-info">
                  <span class="avatar">
                    {{
                      solution.user?.userName?.charAt(0)?.toUpperCase() || "👤"
                    }}
                  </span>
                  <div class="author-details">
                    <span class="author-name">
                      {{ solution.user?.userName || "匿名用户" }}
                    </span>
                    <span class="publish-time">
                      {{ formatTime(solution.createtime) }}
                    </span>
                  </div>
                </div>
                <span class="view-count">👁 {{ solution.viewcount || 0 }}</span>
              </div>

              <h3 class="article-title">{{ solution.title }}</h3>

              <p class="article-desc">
                {{ solution.content?.substring(0, 120) || "暂无内容" }}...
              </p>

              <div class="article-footer">
                <div class="tags">
                  <span v-if="solution.language" class="tag">
                    {{ solution.language }}
                  </span>
                  <span v-if="solution.timecomplexity" class="tag">
                    时间: {{ solution.timecomplexity }}
                  </span>
                  <span v-if="solution.spacecomplexity" class="tag">
                    空间: {{ solution.spacecomplexity }}
                  </span>
                </div>

                <div class="stats">
                  <span class="stat-item">
                    <span class="icon">👍</span>
                    {{ solution.likecount || 0 }}
                  </span>
                  <span class="stat-item">
                    <span class="icon">💬</span>
                    {{ solution.commentcount || 0 }}
                  </span>
                  <span class="stat-item">
                    <span class="icon">⭐</span>
                    {{ solution.collectcount || 0 }}
                  </span>
                </div>
              </div>
            </div>

            <!-- 空状态提示 -->
            <a-empty
              v-if="!loading && solutions.length === 0"
              description="暂无题解，快来发布第一篇吧！"
              style="margin-top: 100px"
            />
          </a-spin>
        </div>

        <!-- 右侧：排行榜等标签 -->
        <aside class="sidebar">
          <!-- 热门标签 -->
          <div class="section-card">
            <h3 class="card-title">📚 热门标签</h3>
            <div class="tags-list">
              <span
                v-for="tag in popularTags.slice(0, 12)"
                :key="tag.name"
                class="tag-item"
                @click="searchByTag(tag.name)"
              >
                {{ tag.name }}
              </span>
            </div>
          </div>

          <!-- 排行榜 -->
          <div class="section-card">
            <h3 class="card-title">🏆 排行榜</h3>
            <div class="ranking-list">
              <div
                v-for="(user, index) in rankingUsers"
                :key="index"
                class="ranking-item"
              >
                <span class="rank-badge" :class="getRankClass(index)">{{
                  getRankIcon(index)
                }}</span>
                <span class="avatar">👤</span>
                <span class="user-name">{{ user.name }}</span>
                <span class="score">{{ user.score }}</span>
              </div>
            </div>
          </div>

          <!-- 活跃用户 -->
          <div class="section-card">
            <h3 class="card-title">✨ 活跃用户</h3>
            <div class="active-users-list">
              <div
                v-for="(user, index) in activeUsers"
                :key="index"
                class="active-user-item"
              >
                <span class="avatar">👤</span>
                <span class="user-name">{{ user.name }}</span>
                <span class="days">{{ user.days }}天前</span>
              </div>
            </div>
          </div>
        </aside>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import { SolutionControllerService, type SolutionVO } from "../../generated";
import { Message } from "@arco-design/web-vue";

const router = useRouter();

// ========== 新增：题解列表数据 ==========
const solutions = ref<SolutionVO[]>([]);
const loading = ref(false);

// 加载题解列表
const loadSolutions = async () => {
  loading.value = true;
  try {
    const res = await SolutionControllerService.listSolutionByPageUsingPost({
      current: 1,
      pageSize: 10,
      sortField: "createtime",
      sortOrder: "descend",
    });

    if (res.code === 0 && res.data) {
      solutions.value = res.data.records || [];
    } else {
      Message.error(res.message || "加载失败");
    }
  } catch (error) {
    console.error("加载题解失败", error);
    Message.error("网络错误");
  } finally {
    loading.value = false;
  }
};

// 格式化时间
const formatTime = (timeStr: string | undefined) => {
  if (!timeStr) return "刚刚";

  const time = new Date(timeStr).getTime();
  const now = Date.now();
  const diff = now - time;

  const minute = 60 * 1000;
  const hour = 60 * minute;
  const day = 24 * hour;

  if (diff < minute) return "刚刚";
  if (diff < hour) return Math.floor(diff / minute) + "分钟前";
  if (diff < day) return Math.floor(diff / hour) + "小时前";
  return Math.floor(diff / day) + "天前";
};

// 页面加载时获取数据
onMounted(() => {
  loadSolutions();
});

// 跳转到发布题解
const toSolutionAdd = () => {
  router.push("/solution/add");
};

// 热门标签数据
const popularTags = [
  { name: "Java基础", icon: "📊", count: 245 },
  { name: "Kotlin基础", icon: "🧠", count: 189 },
  { name: "JavaScript", icon: "📝", count: 167 },
  { name: "C++", icon: "🌳", count: 134 },
  { name: "SpringBoot", icon: "🗂️", count: 128 },
  { name: "Vue", icon: "🎯", count: 98 },
  { name: "数据库", icon: "🕸️", count: 87 },
  { name: "Python", icon: "↩️", count: 76 },
  { name: "算法基础", icon: "📊", count: 156 },
  { name: "后端开发", icon: "🧠", count: 123 },
  { name: "前端开发", icon: "📝", count: 98 },
  { name: "DevOps", icon: "🌳", count: 67 },
];

// 排行榜数据
const rankingUsers = [
  { name: "蔡徐坤", score: 1026 },
  { name: "高铭", score: 959 },
  { name: "headerfoo", score: 733 },
  { name: "nwj君者", score: 680 },
];

// 活跃用户数据
const activeUsers = [
  { name: "cdsxvII", days: 28 },
  { name: "s1ngAtm3m", days: 12 },
  { name: "黑月", days: 12 },
  { name: "客户C", days: 10 },
  { name: "活跃用户", days: 5 },
];

// 获取排名徽章样式
const getRankClass = (index: number) => {
  if (index === 0) return "gold";
  if (index === 1) return "silver";
  if (index === 2) return "bronze";
  return "";
};

// 获取排名图标
const getRankIcon = (index: number) => {
  if (index === 0) return "🏆";
  if (index === 1) return "🥈";
  if (index === 2) return "🥉";
  return (index + 1).toString();
};

// 跳转到题目列表（刷题）
const toSearch = () => {
  router.push("/questions");
};

// 跳转到题目列表（查看热门）
const toQuestions = () => {
  router.push("/questions");
};

// 按标签搜索
const searchByTag = (tag: string) => {
  router.push({ path: "/questions", query: { tag } });
};
</script>

<style scoped>
/* ==================== 容器布局 ==================== */
#homeCommunityView {
  background: #f9fafb;
  position: relative;
  min-height: 100vh;
}

/* Hero 横幅区域 */
.hero {
  background: linear-gradient(180deg, #ff5f57 0%, #1d1d1f 105%);
  padding: 40px 0 48px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: relative;
}

/* 背景光晕效果 - 模拟右侧光源 */
.hero-glow {
  position: absolute;
  top: 50%;
  right: 15%;
  width: 400px;
  height: 400px;
  background: radial-gradient(
    circle,
    rgba(255, 255, 255, 0.15) 0%,
    rgba(255, 255, 255, 0.08) 30%,
    transparent 70%
  );
  transform: translate(50%, -50%);
  pointer-events: none;
  z-index: 0;
}

/* 内容容器 */
.hero-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 48px;
  position: relative;
  z-index: 1;
}

/* ==================== 左侧内容区 ==================== */
.hero-left {
  flex: 1;
  max-width: 560px;
}

/* 信任徽章 */
.hero-badges {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
}

.badge {
  display: inline-block;
  padding: 4px 12px;
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 16px;
  color: #ffffff;
  font-size: 12px;
  font-weight: 500;
}

/* 主标题 */
.hero-title {
  font-size: 36px;
  font-weight: 800;
  color: #ffffff;
  margin: 0 0 12px 0;
  line-height: 1.2;
  display: flex;
  align-items: center;
  gap: 12px;
}

.java-logo {
  width: 36px;
  height: 36px;
  object-fit: contain;
}

.hero-title .highlight {
  color: #f59e0b;
  text-shadow: 0 0 20px rgba(245, 158, 11, 0.3);
}

/* 副标题 */
.hero-subtitle {
  color: rgba(255, 255, 255, 0.9);
  font-size: 16px;
  line-height: 1.5;
  margin-bottom: 20px;
}

/* 按钮组 */
.hero-actions {
  display: flex;
  gap: 16px;
}

.btn-primary {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  border: none;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.4);
  transition: all 0.3s;
}

.btn-primary:hover {
  box-shadow: 0 6px 20px rgba(59, 130, 246, 0.6);
  transform: translateY(-2px);
}

.btn-secondary {
  background: rgba(255, 255, 255, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: #fff;
  transition: all 0.3s;
}

.btn-secondary:hover {
  background: rgba(255, 255, 255, 0.25);
  border-color: rgba(255, 255, 255, 0.5);
}

/* ==================== 右侧视觉区 ==================== */
.hero-right {
  flex: 1;
  display: flex;
  justify-content: flex-end;
  align-items: center;
}

/* 代码编辑器窗口 */
.code-editor {
  width: 100%;
  max-width: 420px;
  background: #1e1e1e;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.5), 0 0 30px rgba(59, 130, 246, 0.25);
  transform: perspective(1000px) rotateY(-5deg);
  transition: transform 0.3s;
}

.code-editor:hover {
  transform: perspective(1000px) rotateY(0deg);
}

/* 窗口标题栏 */
.editor-header {
  background: #2d2d30;
  padding: 10px 14px;
  display: flex;
  align-items: center;
  gap: 10px;
  border-bottom: 1px solid #3e3e42;
}

.control-dots {
  display: flex;
  gap: 8px;
}

.dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.dot.red {
  background: #ff5f57;
}

.dot.yellow {
  background: #ffbd2e;
}

.dot.green {
  background: #28c840;
}

.editor-title {
  color: rgba(255, 255, 255, 0.6);
  font-size: 13px;
  font-family: "Consolas", "Monaco", monospace;
}

/* 代码内容 */
.editor-content {
  padding: 16px;
  background: #1e1e1e;
}

.editor-content pre {
  margin: 0;
  color: #d4d4d4;
  font-family: "Consolas", "Monaco", "Courier New", monospace;
  font-size: 13px;
  line-height: 1.5;
}

/* 语法高亮 */
.line-num {
  display: inline-block;
  width: 30px;
  color: #858585;
  user-select: none;
}

.keyword {
  color: #569cd6;
  font-weight: 600;
}

.class-name {
  color: #4ec9b0;
}

.method {
  color: #dcdcaa;
}

.type {
  color: #4ec9b0;
}

.field {
  color: #9cdcfe;
}

.string {
  color: #ce9178;
}

.comment {
  color: #6a9955;
  font-style: italic;
}

/* ==================== 主要内容区 - 多栏布局 ==================== */
.main-content {
  background: #f9fafb;
  padding: 32px 0 60px;
}

.content-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  display: grid;
  grid-template-columns: 1fr 320px;
  gap: 32px;
}

/* ==================== 卡片通用样式 ==================== */
.section-card {
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  transition: all 0.3s;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.card-header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.section-card .card-title {
  font-size: 16px;
  font-weight: 700;
  color: #111827;
  margin: 0 0 16px 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.more-link {
  color: #60a5fa;
  font-size: 13px;
  cursor: pointer;
  transition: color 0.2s;
}

.more-link:hover {
  color: #3b82f6;
}

/* ==================== 代码预览通用样式 ==================== */
.code-preview {
  background: #1e1e1e;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 12px;
}

.code-dots {
  background: #2d2d30;
  padding: 10px 12px;
  display: flex;
  gap: 6px;
  border-bottom: 1px solid #3e3e42;
}

.dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.dot.red {
  background: #ff5f57;
}

.dot.yellow {
  background: #ffbd2e;
}

.dot.green {
  background: #28c840;
}

.code-block {
  margin: 0;
  padding: 16px;
  color: #d4d4d4;
  font-family: "Consolas", "Monaco", "Courier New", monospace;
  font-size: 13px;
  line-height: 1.5;
  overflow-x: auto;
}

/* ==================== 作者信息通用样式 ==================== */
.author-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.avatar {
  font-size: 18px;
}

.author-name {
  font-weight: 600;
  color: #111827;
}

.comment-count {
  color: #6b7280;
  font-size: 13px;
}

/* ==================== 主内容栏（左侧） ==================== */
.main-column {
}

/* 题解文章卡片 */
.article-card {
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.article-card:hover {
  background: #ffffff;
  border-color: #3b82f6;
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(59, 130, 246, 0.15);
}

.article-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.author-details {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.publish-time {
  color: #6b7280;
  font-size: 12px;
}

.view-count {
  font-size: 13px;
  color: #6b7280;
}

.article-title {
  font-size: 18px;
  font-weight: 700;
  color: #111827;
  margin: 0 0 12px 0;
  line-height: 1.4;
}

.article-desc {
  color: #6b7280;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 16px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.tags {
  display: flex;
  gap: 8px;
}

.tag {
  padding: 4px 12px;
  background: #eff6ff;
  border: 1px solid #bfdbfe;
  border-radius: 12px;
  color: #2563eb;
  font-size: 12px;
}

.tag.difficulty-easy {
  background: #f0fdf4;
  border-color: #bbf7d0;
  color: #16a34a;
}

.stats {
  display: flex;
  gap: 16px;
  color: #6b7280;
  font-size: 13px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #6b7280;
  font-size: 13px;
}

/* ==================== 侧边栏（右侧） ==================== */
.sidebar {
}

/* 热门标签 */
.tags-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag-item {
  padding: 6px 12px;
  background: #f3f4f6;
  border: 1px solid #e5e7eb;
  border-radius: 16px;
  color: #6b7280;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.tag-item:hover {
  background: #eff6ff;
  border-color: #3b82f6;
  color: #2563eb;
}

/* 排行榜 */
.ranking-list {
}

.ranking-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f9fafb;
  border-radius: 8px;
  margin-bottom: 8px;
  transition: background 0.2s;
}

.ranking-item:hover {
  background: #f3f4f6;
}

.rank-badge {
  font-size: 18px;
  min-width: 24px;
  text-align: center;
}

.rank-badge.gold {
  font-size: 20px;
}

.rank-badge.silver {
  font-size: 20px;
}

.rank-badge.bronze {
  font-size: 20px;
}

.user-name {
  flex: 1;
  color: #374151;
  font-size: 14px;
}

.score {
  color: #2563eb;
  font-weight: 600;
  font-size: 14px;
}

/* 活跃用户 */
.active-users-list {
}

.active-user-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f9fafb;
  border-radius: 8px;
  margin-bottom: 8px;
  transition: background 0.2s;
}

.active-user-item:hover {
  background: #f3f4f6;
}

.days {
  margin-left: auto;
  color: #9ca3af;
  font-size: 12px;
}
</style>
