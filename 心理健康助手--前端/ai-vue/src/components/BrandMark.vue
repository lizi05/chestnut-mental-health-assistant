<template>
  <span class="brand-mark"
    ><img :src="logo" alt="" width="40" height="40" /><span v-if="!compact"
      ><strong>栗子</strong><small>{{ subtitle }}</small></span
    ></span
  >
</template>
<script setup>
const logo = `${import.meta.env.BASE_URL}chestnut.svg`;
defineProps({
  compact: Boolean,
  subtitle: { type: String, default: "你的日常心理陪伴助手" },
});
</script>
<style scoped>
.brand-mark {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  color: var(--ink);
  white-space: nowrap;
}
.brand-mark strong {
  display: block;
  font-size: 23px;
  letter-spacing: 2px;
  line-height: 1.2;
}
.brand-mark small {
  display: block;
  font-size: 11px;
  color: var(--muted);
  margin-top: 4px;
  font-weight: 400;
}
</style>
