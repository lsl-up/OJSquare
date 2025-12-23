import router from "@/router";
import store from "@/store";
import ACCESS_ENUM from "@/access/accessEnum";
import checkAccess from "@/access/checkAccess";

router.beforeEach(async (to, from, next) => {
  console.log("登陆用户信息", store.state.user.loginUser);
  let loginUser = store.state.user.loginUser;
  const needAccess = (to.meta?.access as string) ?? ACCESS_ENUM.NOT_LOGIN;

  // ✅ 优化：不需要权限的页面，直接放行，后台静默获取用户信息
  if (needAccess === ACCESS_ENUM.NOT_LOGIN) {
    // 后台静默获取用户信息（不阻塞页面渲染）
    if (!loginUser || !loginUser.userRole) {
      store.dispatch("user/getLoginUser");
    }
    next();
    return;
  }

  // 需要权限的页面，才等待用户信息
  if (!loginUser || !loginUser.userRole) {
    await store.dispatch("user/getLoginUser");
    loginUser = store.state.user.loginUser;
  }

  // 要跳转的页面必须要登陆
  // 如果没登陆，跳转到登录页面
  if (
    !loginUser ||
    !loginUser.userRole ||
    loginUser.userRole === ACCESS_ENUM.NOT_LOGIN
  ) {
    next(`/user/login?redirect=${to.fullPath}`);
    return;
  }
  // 如果已经登陆了，但是权限不足，那么跳转到无权限页面
  if (!checkAccess(loginUser, needAccess)) {
    next("/noAuth");
    return;
  }
  next();
});
