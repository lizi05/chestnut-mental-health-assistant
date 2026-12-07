<template>
  <el-aside
    :width="isCollapse ? '72px' : '240px'"
    class="admin-sidebar"
    :class="{ 'mobile-open': store.mobileMenuOpen }"
    :inert="isMobile && !store.mobileMenuOpen"
  >
    <el-menu
      :collapse="isCollapse && !isMobile"
      :collapse-transition="false"
      :default-active="route.path.split('/').pop()"
      class="menu-style"
    >
      <router-link to="/back/dashboard" class="brand"
        ><BrandMark :compact="isCollapse && !isMobile" subtitle="管理后台"
      /></router-link>
      <el-menu-item
        @click="selectMenu"
        v-for="item in router.options.routes[0].children"
        :key="item.path"
        :index="item.path"
      >
        <el-icon><component :is="item.meta.icon" /></el-icon>
        <span>{{ item.meta.title }}</span>
      </el-menu-item>
    </el-menu>
  </el-aside>
</template>
<script setup>
import { computed } from "vue";
import BrandMark from "./BrandMark.vue";
import { useMobileLayout } from "@/composables/useMobileLayout";
const isMobile = useMobileLayout();
import { useRoute, useRouter } from "vue-router";
import { useAdminStore } from "@/stores/admin";
const router = useRouter();
const route = useRoute();
const store = useAdminStore();

const iconUrl = new URL("@/assets/images/机器人.png", import.meta.url).href;

const isCollapse = computed(() => useAdminStore().isCollapse);

const selectMenu = (key) => {
  store.mobileMenuOpen = false;
  const currentRoute = router.options.routes[0];
  router.push(`${currentRoute.path}/${key.index}`);
};
</script>
<style lang="scss" scoped>
.menu-style {
  height: 100%;
  .brand {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 10px;
    background-color: #fff;
    border-bottom: 1px solid #e5e7eb;
    .info-card {
      .brand-title {
        font-size: 20px;
        font-weight: bold;
        margin-bottom: 5px;
        color: #1f2937;
      }
      .brand-subtitle {
        font-size: 14px;
        color: #6b7280;
      }
    }
  }
}
</style>
