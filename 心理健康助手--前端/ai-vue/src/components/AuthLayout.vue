<template>
  <div class="auth-layout">
    <aside class="auth-intro">
      <router-link to="/"><BrandMark /></router-link>
      <div class="auth-message">
        <p class="eyebrow">给自己一点温柔的时间</p>
        <h1>在这里，<br />安心做你自己。</h1>
        <p>那些还没说出口的心事，<br />栗子愿意慢慢听。</p>
        <img :src="logo" alt="栗子" width="120" height="120" />
      </div>
      <p class="auth-footnote">每一种心情，都值得被认真对待。</p>
    </aside>
    <main class="auth-form"><router-view /></main>
  </div>
</template>
<script setup>
import BrandMark from "./BrandMark.vue";
const logo = `${import.meta.env.BASE_URL}chestnut.svg`;
</script>
<style scoped>
.auth-layout {
  min-height: 100dvh;
  display: grid;
  grid-template-columns: 1fr 1fr;
}
.auth-intro {
  background: var(--sage);
  padding: 40px 12%;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 40px;
}
.auth-message h1 {
  font-size: 42px;
  line-height: 1.5;
  font-weight: 600;
  margin: 16px 0;
  color: var(--primary);
}
.auth-message p {
  color: var(--muted);
  line-height: 1.9;
}
.auth-message img {
  margin-top: 32px;
}
.eyebrow,
.auth-footnote {
  font-size: 12px;
  letter-spacing: 1px;
  color: var(--muted);
}
.auth-form {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 28px;
  background: var(--paper);
}
@media (max-width: 767px) {
  .auth-layout {
    grid-template-columns: 1fr;
  }
  .auth-intro {
    padding: 24px;
    gap: 0;
  }
  .auth-message,
  .auth-footnote {
    display: none;
  }
  .auth-form {
    padding: 28px 20px;
    align-items: flex-start;
  }
}
</style>
