<template>
  <div id="globalHeader">
    <div class="navbar-container">
      <!-- 左侧：品牌 + 核心导航 + 搜索 -->
      <div class="navbar-left">
        <!-- Logo 品牌区 -->
        <div class="brand" @click="goHome">
          <img class="logo" :src="javaLogo" alt="Java Logo" />
          <span class="brand-name">Java 题解社区</span>
        </div>

        <!-- 核心导航链接 -->
        <nav class="nav-links">
          <a
            v-for="item in visibleRoutes"
            :key="item.path"
            :class="['nav-link', { active: isActive(item.path) }]"
            @click="doMenuClick(item.path)"
          >
            {{ item.name }}
          </a>
        </nav>

        <!-- 搜索框 -->
        <div class="search-box">
          <input
            type="text"
            class="search-input"
            placeholder="输入题目、算法或用户..."
            v-model="searchQuery"
            @keyup.enter="handleSearch"
          />
        </div>
      </div>

      <!-- 右侧：用户功能区 -->
      <div class="navbar-right">
        <!-- 通知图标 -->
        <div class="icon-btn" title="通知">
          <icon-notification class="icon" />
          <span class="badge" v-if="hasNotification"></span>
        </div>

        <!-- 未登录：显示登录/注册按钮 -->
        <template v-if="!isLoggedIn">
          <a-button
            type="primary"
            size="medium"
            class="login-btn"
            @click="goToLogin"
          >
            登录 / 注册
          </a-button>
        </template>

        <!-- 已登录：显示用户头像 + 下拉菜单 -->
        <template v-else>
          <a-dropdown trigger="hover">
            <div class="user-avatar">
              <img
                v-if="loginUser.userAvatar"
                :src="loginUser.userAvatar"
                alt="Avatar"
              />
              <span v-else class="avatar-text">{{ userInitial }}</span>
            </div>
            <template #content>
              <a-doption @click="goToProfile">个人中心</a-doption>
              <a-doption @click="handleLogout">退出登录</a-doption>
            </template>
          </a-dropdown>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from "vue";
import { useRouter, useRoute } from "vue-router";
import { useStore } from "vuex";
import javaLogo from "@/assets/java-logo_svgstack_com_28601764926050.svg";
import checkAccess from "@/access/checkAccess";
import { IconNotification } from "@arco-design/web-vue/es/icon";
import { routes } from "@/router/routes";

const router = useRouter();
const route = useRoute();
const store = useStore();

// 搜索关键词
const searchQuery = ref("");

// 是否有新通知
const hasNotification = ref(false);

// 当前登录用户
const loginUser = computed(() => store.state.user?.loginUser || {});

// 是否已登录
const isLoggedIn = computed(() => {
  return loginUser.value.userName && loginUser.value.userName !== "未登录";
});

// 用户名首字母（用于默认头像）
const userInitial = computed(() => {
  const name = loginUser.value.userName || "U";
  return name.charAt(0).toUpperCase();
});

// 展示在菜单的路由数组
const visibleRoutes = computed(() => {
  return routes.filter((item) => {
    if (item.meta?.hideInMenu) {
      return false;
    }
    // 根据权限过滤菜单
    if (!checkAccess(loginUser.value, item?.meta?.access as string)) {
      return false;
    }
    return true;
  });
});

// 判断当前路由是否激活
const isActive = (path: string) => {
  return route.path === path;
};

// 回到首页
const goHome = () => {
  router.push("/");
};

// 菜单点击
const doMenuClick = (path: string) => {
  router.push({ path });
};

// 搜索功能
const handleSearch = () => {
  if (searchQuery.value.trim()) {
    router.push({
      path: "/questions",
      query: { title: searchQuery.value },
    });
  }
};

// 跳转到登录页
const goToLogin = () => {
  router.push("/user/login");
};

// 跳转到个人中心
const goToProfile = () => {
  router.push("/user/profile");
};

// 退出登录
const handleLogout = () => {
  store.dispatch("user/logout");
  router.push("/");
};
</script>

<style scoped>
/* ==================== 容器 ==================== */
#globalHeader {
  height: 64px;
  background: #ffffff;
  border-bottom: 1px solid #e5e7eb;
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.navbar-container {
  max-width: 1200px;
  height: 100%;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 32px;
}

/* ==================== 左侧：品牌 + 导航 + 搜索 ==================== */
.navbar-left {
  display: flex;
  align-items: center;
  gap: 24px;
  flex: 1;
  min-width: 0;
}

/* 品牌区 */
.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  transition: opacity 0.2s;
}

.brand:hover {
  opacity: 0.85;
}

.logo {
  height: 36px;
  width: auto;
  flex-shrink: 0;
  object-fit: contain;
}

.brand-name {
  font-size: 18px;
  font-weight: 700;
  color: #111827;
  white-space: nowrap;
}

/* 核心导航链接 */
.nav-links {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}

.nav-link {
  position: relative;
  padding: 8px 16px;
  font-size: 14px;
  font-weight: 500;
  color: #6b7280;
  cursor: pointer;
  transition: color 0.2s;
  white-space: nowrap;
}

.nav-link:hover {
  color: #111827;
}

/* 激活状态：文字高亮 + 下划线 */
.nav-link.active {
  color: #60a5fa;
}

.nav-link.active::after {
  content: "";
  position: absolute;
  bottom: -15px;
  left: 50%;
  transform: translateX(-50%);
  width: 24px;
  height: 3px;
  background: #60a5fa;
  border-radius: 2px;
}

/* 搜索框（在左侧区域内） */
.search-box {
  position: relative;
  width: 260px;
  margin-left: 0;
}

.search-input {
  width: 100%;
  height: 36px;
  padding: 0 14px;
  background: #f3f4f6;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  color: #111827;
  font-size: 13px;
  outline: none;
  transition: all 0.2s;
}

.search-input::placeholder {
  color: #9ca3af;
}

.search-input:focus {
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
  background: #ffffff;
}

/* ==================== 右侧：用户功能区 ==================== */
.navbar-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

/* 图标按钮 */
.icon-btn {
  position: relative;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.2s;
}

.icon-btn:hover {
  background: #f3f4f6;
}

.icon-btn .icon {
  font-size: 20px;
  color: #6b7280;
}

/* 通知小红点 */
.icon-btn .badge {
  position: absolute;
  top: 8px;
  right: 8px;
  width: 8px;
  height: 8px;
  background: #ef4444;
  border-radius: 50%;
  border: 2px solid #ffffff;
}

/* 登录按钮 */
.login-btn {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  border: none;
  color: #ffffff;
  font-weight: 600;
  padding: 0 24px;
  height: 40px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.3);
  transition: all 0.2s;
}

.login-btn:hover {
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.4);
  transform: translateY(-1px);
}

/* 用户头像 */
.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  overflow: hidden;
  cursor: pointer;
  border: 2px solid #e5e7eb;
  transition: border-color 0.2s;
}

.user-avatar:hover {
  border-color: #3b82f6;
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-text {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #3b82f6 0%, #8b5cf6 100%);
  color: #ffffff;
  font-size: 16px;
  font-weight: 700;
}
</style>
