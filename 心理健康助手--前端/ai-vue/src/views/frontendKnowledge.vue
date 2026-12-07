<template>
  <div class="knowledge-container">
    <div class="header-section">
      <div class="header-content">
        <span class="page-icon"
          ><el-icon><Reading /></el-icon
        ></span>
        <h1>心理知识库</h1>
      </div>
    </div>
    <div class="content">
      <!-- 左侧菜单 -->
      <div class="recommend-section">
        <div class="section-title">推荐阅读</div>
        <p v-if="!recommendList.length" class="empty-hint">暂无推荐文章</p>
        <div class="recommend-list">
          <div
            v-for="item in recommendList"
            :key="item.id"
            class="recommend-item"
            tabindex="0"
            role="link"
            @keydown.enter="goToArticle(item.id)"
            @click="goToArticle(item.id)"
          >
            <h4>{{ item.title }}</h4>
            <p class="read-count">
              <el-icon><Histogram /></el-icon>
              阅读量 {{ item.readCount }}
            </p>
          </div>
        </div>
      </div>
      <!-- 右侧内容 -->
      <div class="article-list" v-loading="loading">
        <el-empty
          v-if="!loading && !articleList.length"
          :description="
            loadFailed
              ? '暂时无法获取文章，请稍后重试'
              : '文章正在整理中，稍后再来看看吧'
          "
          ><el-button v-if="loadFailed" @click="getPageList"
            >重新加载</el-button
          ></el-empty
        >
        <div
          v-for="item in articleList"
          :key="item.id"
          class="article-item"
          tabindex="0"
          role="link"
          @keydown.enter="goToArticle(item.id)"
          @click="goToArticle(item.id)"
        >
          <el-image
            style="width: 240px; height: 150px"
            :src="getImage(item.coverImage)"
          ></el-image>
          <div class="info">
            <div class="title">
              <h3>{{ item.title }}</h3>
              <el-tag Plain type="primary">{{ item.categoryName }}</el-tag>
            </div>
            <div :style="{ marginTop: '10px' }">
              <div class="flex-box">
                <el-icon><Avatar /></el-icon>
                <span>{{ item.authorName }}</span>
              </div>
              <div class="flex-box">
                <el-icon><List /></el-icon>
                <span>{{ dayjs(item.updatedAt).format("YYYY-MM-DD") }}</span>
              </div>
            </div>
            <div :style="{ marginTop: '10px' }">
              <div class="flex-box">
                <el-icon><Platform /></el-icon>
                <span>观看人数 {{ item.readCount }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    <!-- 分页 -->
    <div class="pagination-wrapper">
      <el-pagination
        style="margin-top: 25px"
        :page-size="pagination.size"
        layout="prev, pager, next"
        :total="pagination.total"
        @change="handleChange"
      />
    </div>
  </div>
</template>
<script setup>
import { dayjs, ElMessage } from "element-plus";
import { ref, reactive, onMounted } from "vue";
import { getKnowledgeList } from "@/api/frontend";
import { useRouter } from "vue-router";
import { fileBaseUrl } from "@/config";

const router = useRouter();

import iconUrl from "@/assets/images/book.png";
import { Platform } from "@element-plus/icons-vue";

// 推荐阅读列表
const recommendList = ref([]);

// 右侧列表数据
const pagination = reactive({
  currentPage: 1,
  size: 10,
  total: 0,
});

const articleList = ref([]);
const loading = ref(false);
const loadFailed = ref(false);
// 获取列表数据
const getPageList = () => {
  loading.value = true;
  loadFailed.value = false;
  const params = {
    sortField: "publishedAt",
    sortDirection: "desc",
    ...pagination,
  };
  getKnowledgeList(params)
    .then((res) => {
      articleList.value = res.records;
      pagination.total = res.total;
    })
    .catch(() => {
      loadFailed.value = true;
    })
    .finally(() => {
      loading.value = false;
    });
};
// 获取封面图片
const getImage = (url) => {
  return url ? fileBaseUrl + url : iconUrl;
};

const handleChange = (page) => {
  pagination.currentPage = page;
  getPageList();
};

// 跳转到详情
const goToArticle = (id) => {
  router.push(`/knowledge/article/${id}`);
};

onMounted(() => {
  // 获取推荐阅读列表
  const params = {
    sortField: "readCount",
    sortDirection: "desc",
    currentPage: 1,
    size: 5,
  };
  getPageList();
  getKnowledgeList(params)
    .then((res) => {
      // console.log(res)
      recommendList.value = res.records;
    })
    .catch(() => {
      recommendList.value = [];
    });
});
</script>
