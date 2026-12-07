<template>
  <div class="home-page">
    <section class="home-hero">
      <div class="hero-copy">
        <p class="eyebrow">栗子 · 温柔陪伴每一天</p>
        <h1>把心事放下，<br /><span>让自己慢慢舒展。</span></h1>
        <p class="hero-description">
          无论今天是晴天，还是心里下着小雨，<br
            class="desktop-break"
          />栗子都在这里，听你说，陪你一起整理心情。
        </p>
        <div class="hero-actions">
          <router-link class="primary-link" to="/consultation"
            >和栗子聊聊 <span>↗</span></router-link
          ><router-link class="secondary-link" to="/emotion-diary"
            >记录今日心情</router-link
          >
        </div>
        <p class="hero-note">不用急着变好，从一次倾诉开始。</p>
      </div>
      <div class="hero-art" aria-hidden="true">
        <span class="art-caption">TAKE A LITTLE BREATH</span>
        <div class="art-orbit"><img :src="logo" alt="" /></div>
        <div class="art-note">
          <span class="note-dot"></span> 每一种心情，都值得被看见
        </div>
        <span class="art-leaf">✦</span>
      </div>
    </section>
    <section class="home-tools" aria-label="陪伴工具">
      <router-link
        v-for="item in entries"
        :key="item.to"
        :to="item.to"
        class="tool-card"
        ><span class="tool-icon"
          ><el-icon><component :is="item.icon" /></el-icon
        ></span>
        <h2>{{ item.title }} <span>↗</span></h2>
        <p>{{ item.description }}</p></router-link
      >
    </section>
  </div>
</template>
<script setup>
const logo = `${import.meta.env.BASE_URL}chestnut.svg`;
const entries = [
  {
    to: "/consultation",
    icon: "ChatDotRound",
    title: "找个地方，说说心事",
    description: "和栗子开启一段对话，给纷乱的思绪一个出口。",
  },
  {
    to: "/emotion-diary",
    icon: "Notebook",
    title: "留下一点，今天的心情",
    description: "记录感受与日常，在点滴之间更了解自己。",
  },
  {
    to: "/knowledge",
    icon: "Reading",
    title: "读一点，照顾自己的方法",
    description: "从心理知识中获得启发，慢慢找到自己的节奏。",
  },
];
</script>
<style scoped>
.home-page {
  max-width: 1200px;
  margin: auto;
  padding: 60px 24px 48px;
}
.home-hero {
  display: grid;
  grid-template-columns: 1.15fr 1fr;
  align-items: center;
  gap: 64px;
  min-height: 430px;
}
.eyebrow {
  color: var(--primary);
  letter-spacing: 2px;
  font-size: 13px;
  margin-bottom: 24px;
}
.hero-copy h1 {
  font-size: clamp(32px, 3.6vw, 50px);
  line-height: 1.45;
  font-weight: 600;
  letter-spacing: -1px;
}
.hero-copy h1 span {
  color: var(--primary);
}
.hero-description {
  font-size: 16px;
  line-height: 1.9;
  color: var(--muted);
  margin-top: 22px;
}
.hero-actions {
  display: flex;
  gap: 14px;
  margin-top: 30px;
  flex-wrap: wrap;
}
.primary-link,
.secondary-link {
  padding: 13px 21px;
  border-radius: 12px;
  font-size: 14px;
  display: inline-flex;
  gap: 26px;
  align-items: center;
}
.primary-link {
  background: var(--primary);
  color: white;
}
.primary-link:hover {
  background: #36513f;
}
.secondary-link {
  border: 1px solid var(--line);
  background: white;
  color: var(--ink);
}
.hero-note {
  font-size: 12px;
  color: var(--muted);
  margin-top: 18px;
}
.hero-art {
  height: 360px;
  background: #e8efe5;
  border-radius: 46% 46% 24px 24px;
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 24px;
}
.art-caption {
  font-size: 10px;
  letter-spacing: 3px;
  color: #61765c;
}
.art-orbit {
  border: 1px solid #cbd9c6;
  border-radius: 50%;
  padding: 20px;
}
.art-orbit img {
  width: 148px;
  height: 148px;
  transform: rotate(-8deg);
}
.art-note {
  padding: 12px 18px;
  border-radius: 12px;
  background: #ffffffdc;
  font-size: 12px;
  color: var(--primary);
  display: flex;
  gap: 8px;
  align-items: center;
}
.note-dot {
  width: 6px;
  height: 6px;
  background: var(--primary);
  border-radius: 50%;
}
.art-leaf {
  position: absolute;
  right: 36px;
  top: 64px;
  font-size: 35px;
  color: var(--accent);
}
.home-tools {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-top: 48px;
}
.tool-card {
  padding: 26px;
  background: white;
  border: 1px solid var(--line);
  border-radius: 16px;
  transition:
    transform 0.2s,
    border-color 0.2s;
}
.tool-card:hover {
  transform: translateY(-3px);
  border-color: #9aaf94;
}
.tool-icon {
  display: inline-flex;
  background: var(--sage);
  padding: 11px;
  border-radius: 12px;
  color: var(--primary);
  font-size: 22px;
}
.tool-card:nth-child(2) .tool-icon {
  background: #f4eddf;
  color: var(--accent);
}
.tool-card h2 {
  font-size: 17px;
  margin: 20px 0 10px;
  color: var(--ink);
  display: flex;
  justify-content: space-between;
  gap: 8px;
}
.tool-card h2 span {
  color: var(--muted);
}
.tool-card p {
  font-size: 13px;
  line-height: 1.8;
  color: var(--muted);
}
@media (max-width: 900px) {
  .home-hero {
    gap: 28px;
  }
  .home-tools {
    gap: 12px;
  }
  .tool-card {
    padding: 20px;
  }
  .tool-card h2 {
    font-size: 15px;
  }
}
@media (max-width: 767px) {
  .home-page {
    padding: 36px 20px;
  }
  .home-hero {
    grid-template-columns: 1fr;
    gap: 30px;
  }
  .home-hero h1 {
    font-size: 34px;
  }
  .hero-art {
    height: 250px;
    border-radius: 24px;
    gap: 12px;
  }
  .art-orbit {
    padding: 8px;
  }
  .art-orbit img {
    width: 100px;
    height: 100px;
  }
  .home-tools {
    grid-template-columns: 1fr;
    margin-top: 24px;
  }
  .desktop-break {
    display: none;
  }
  .tool-card h2 {
    margin-top: 14px;
  }
}
</style>
