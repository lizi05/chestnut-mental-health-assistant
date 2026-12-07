<template>
  <div class="backend-layout" @keydown.esc="store.mobileMenuOpen = false">
    <el-container class="main-container">
      <Sidebar />
      <button
        v-if="store.mobileMenuOpen"
        class="admin-overlay"
        aria-label="关闭导航"
        @click="store.mobileMenuOpen = false"
      ></button>
      <el-container>
        <el-header>
          <Navbar />
        </el-header>
        <el-main class="main-content">
          <router-view class="content-container"></router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>
<script setup>
import { useAdminStore } from "@/stores/admin";
const store = useAdminStore();
import Sidebar from "./Sidebar.vue";
import Navbar from "./Navbar.vue";
</script>
<style lang="scss" scoped>
.backend-layout {
  height: 100vh;
  .el-header {
    height: 74px !important;
  }
  .main-container {
    height: 100%;
    .content-container {
      padding: 20px;
      background-color: #fff;
      min-height: calc(100% - 74px);
    }
  }
}
</style>
