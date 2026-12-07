<template>
  <div class="frontend-layout">
    <header class="site-header">
      <div class="site-nav">
        <router-link to="/" aria-label="栗子首页"><BrandMark /></router-link>
        <el-button
          class="mobile-menu-toggle"
          :aria-expanded="menuOpen"
          aria-controls="site-links"
          @click="menuOpen = !menuOpen"
          >{{ menuOpen ? "收起导航" : "菜单" }}</el-button
        >
        <nav
          id="site-links"
          class="site-links"
          :class="{ open: menuOpen }"
          aria-label="主导航"
        >
          <router-link to="/" exact-active-class="selected">首页</router-link
          ><router-link to="/consultation" active-class="selected"
            >AI 咨询</router-link
          ><router-link to="/emotion-diary" active-class="selected"
            >情绪日记</router-link
          ><router-link to="/knowledge" active-class="selected"
            >知识库</router-link
          >
          <el-button v-if="isLoggedIn" @click="handleLogout">退出登录</el-button
          ><template v-else
            ><router-link to="/auth/login">登录</router-link
            ><router-link class="nav-register" to="/auth/register"
              >开始体验</router-link
            ></template
          >
        </nav>
      </div>
    </header>
    <main class="site-main"><router-view /></main>
    <footer class="site-footer">
      <span>栗子 · 给心情一点呼吸的空间</span><span>© 2026 栗子</span>
    </footer>
  </div>
</template>
<script setup>
import { ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { logout } from "@/api/admin";
import BrandMark from "./BrandMark.vue";
const route = useRoute(),
  router = useRouter(),
  menuOpen = ref(false),
  isLoggedIn = ref(false);
watch(
  () => route.fullPath,
  () => {
    menuOpen.value = false;
    isLoggedIn.value = !!localStorage.getItem("token");
  },
  { immediate: true },
);
const handleLogout = async () => {
  await logout();
  localStorage.removeItem("token");
  localStorage.removeItem("userInfo");
  router.push("/auth/login");
};
</script>
<style scoped>
.frontend-layout {
  min-height: 100dvh;
  display: flex;
  flex-direction: column;
}
.site-header {
  background: #ffffffed;
  border-bottom: 1px solid var(--line);
}
.site-nav {
  max-width: 1200px;
  margin: auto;
  min-height: 80px;
  padding: 16px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 24px;
}
.site-links {
  display: flex;
  align-items: center;
  gap: 28px;
}
.site-links a {
  font-size: 14px;
  color: var(--muted);
  padding: 9px 0;
}
.site-links a:hover,
.site-links a.selected {
  color: var(--primary);
}
.site-links a.selected {
  box-shadow: 0 2px var(--primary);
}
.site-links .nav-register {
  background: var(--primary);
  color: white;
  padding: 10px 18px;
  border-radius: 10px;
}
.site-main {
  flex: 1;
  min-width: 0;
}
.site-footer {
  max-width: 1200px;
  width: 100%;
  margin: auto;
  padding: 24px;
  display: flex;
  justify-content: space-between;
  gap: 12px;
  font-size: 12px;
  color: var(--muted);
  border-top: 1px solid var(--line);
}
.mobile-menu-toggle {
  display: none;
}
@media (max-width: 767px) {
  .site-nav {
    flex-wrap: wrap;
    padding: 12px 20px;
    min-height: 72px;
  }
  .mobile-menu-toggle {
    display: inline-flex;
  }
  .site-links {
    display: none;
    width: 100%;
    flex-wrap: wrap;
    gap: 16px;
  }
  .site-links.open {
    display: flex;
  }
  .site-footer {
    flex-wrap: wrap;
    padding: 20px;
  }
}
</style>
