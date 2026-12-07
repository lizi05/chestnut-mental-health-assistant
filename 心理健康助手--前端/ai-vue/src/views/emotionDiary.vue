<template>
  <div class="emotionDiary-container">
    <div class="header-section">
      <div class="header-content">
        <span class="page-icon"
          ><el-icon><Notebook /></el-icon
        ></span>
        <h1>情绪日记</h1>
      </div>
    </div>
    <div class="content">
      <!-- 情绪评分 -->
      <div class="diary-card">
        <div class="title">今日情绪评分</div>
        <div class="section">
          <p>您今天的整体情绪状态如何？(1-10分)</p>
          <div class="rate">
            <el-rate
              v-model="diaryForm.moodScore"
              :texts="emotionStatus"
              show-texts
              :max="10"
              size="large"
            />
          </div>
        </div>
      </div>
      <!-- 主要情绪 -->
      <div class="diary-card">
        <div class="title">主要情绪</div>
        <div class="emotion-grid">
          <div
            v-for="emotion in emotionOptions"
            :key="emotion.name"
            class="emotion-card"
            role="button"
            tabindex="0"
            :aria-pressed="emotion.name === diaryForm.dominantEmotion"
            @keydown.enter="selectEmotion(emotion.name)"
            @keydown.space.prevent="selectEmotion(emotion.name)"
            :class="{ selected: emotion.name === diaryForm.dominantEmotion }"
            @click="selectEmotion(emotion.name)"
          >
            <el-icon class="emotion-symbol"
              ><component
                :is="
                  {
                    开心: 'Sunny',
                    平静: 'Moon',
                    焦虑: 'Lightning',
                    悲伤: 'Drizzling',
                    兴奋: 'Sunrise',
                    疲惫: 'Cloudy',
                    惊讶: 'Star',
                    困惑: 'QuestionFilled',
                  }[emotion.name]
                "
            /></el-icon>
            <div class="emotion-name">{{ emotion.name }}</div>
          </div>
        </div>
      </div>
      <!-- 详细记录 -->
      <div class="diary-card">
        <div class="title">详细记录</div>
        <div class="detail-form">
          <div class="form-group">
            <div class="form-label">情绪触发因素</div>
            <el-input
              v-model="diaryForm.emotionTriggers"
              placeholder="今天什么事情影响了您的情绪？"
              type="textarea"
              :rows="3"
              maxLength="1000"
              show-word-limit
            ></el-input>
          </div>
          <div class="form-group">
            <div class="form-label">今日感想</div>
            <el-input
              v-model="diaryForm.diaryContent"
              placeholder="写下您今天的想法、感受或发生的有趣事情..."
              type="textarea"
              :rows="5"
              maxLength="2000"
              show-word-limit
            ></el-input>
          </div>
          <!-- 生活指标 -->
          <div class="life-indicators">
            <div class="indicator-group">
              <div class="form-label">睡眠质量</div>
              <el-select v-model="diaryForm.sleepQuality" placeholder="请选择">
                <el-option label="很差" :value="1"></el-option>
                <el-option label="较差" :value="2"></el-option>
                <el-option label="一般" :value="3"></el-option>
                <el-option label="良好" :value="4"></el-option>
                <el-option label="优秀" :value="5"></el-option>
              </el-select>
            </div>
            <div class="indicator-group">
              <div class="form-label">压力水平</div>
              <el-select v-model="diaryForm.stressLevel" placeholder="请选择">
                <el-option label="很低" :value="1"></el-option>
                <el-option label="较低" :value="2"></el-option>
                <el-option label="中等" :value="3"></el-option>
                <el-option label="较高" :value="4"></el-option>
                <el-option label="很高" :value="5"></el-option>
              </el-select>
            </div>
          </div>
          <div class="action-buttons">
            <el-button @click="resetForm">重置</el-button>
            <el-button type="primary" @click="submit">提交记录</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
<script setup>
import { dayjs, ElMessage } from "element-plus";
import { ref, reactive } from "vue";
import { addEmotionDiary } from "@/api/frontend";

// 情绪评分
const emotionStatus = [
  "绝望崩溃",
  "消沉抑郁",
  "焦虑烦躁",
  "低落不悦",
  "平静淡然",
  "轻松惬意",
  "愉悦舒心",
  "欢欣满足",
  "兴奋欣喜",
  "极致幸福",
];

// 情绪选项
const emotionOptions = [
  {
    name: "开心",
    url: new URL("@/assets/images/开心.png", import.meta.url).href,
  },
  {
    name: "平静",
    url: new URL("@/assets/images/平静.png", import.meta.url).href,
  },
  {
    name: "焦虑",
    url: new URL("@/assets/images/焦虑.png", import.meta.url).href,
  },
  {
    name: "悲伤",
    url: new URL("@/assets/images/悲伤.png", import.meta.url).href,
  },
  {
    name: "兴奋",
    url: new URL("@/assets/images/兴奋.png", import.meta.url).href,
  },
  {
    name: "疲惫",
    url: new URL("@/assets/images/疲惫.png", import.meta.url).href,
  },
  {
    name: "惊讶",
    url: new URL("@/assets/images/惊讶.png", import.meta.url).href,
  },
  {
    name: "困惑",
    url: new URL("@/assets/images/困惑.png", import.meta.url).href,
  },
];

const selectEmotion = (emotion) => {
  diaryForm.dominantEmotion = emotion;
};

const diaryForm = reactive({
  diaryDate: dayjs().format("YYYY-MM-DD"),
  moodScore: null,
  dominantEmotion: "",
  emotionTriggers: "",
  diaryContent: "",
  sleepQuality: null,
  stressLevel: null,
});

const resetForm = () => {
  Object.assign(diaryForm, {
    diaryDate: dayjs().format("YYYY-MM-DD"),
    moodScore: null,
    dominantEmotion: "",
    emotionTriggers: "",
    diaryContent: "",
    sleepQuality: null,
    stressLevel: null,
  });
};

const submit = () => {
  console.log(diaryForm);
  if (!diaryForm.moodScore) {
    ElMessage.error("请选择情绪评分");
    return;
  }
  addEmotionDiary(diaryForm).then((result) => {
    if (result.analysisStatus === "FAILED")
      ElMessage.warning(result.analysisMessage);
    else ElMessage.success("提交成功");
    resetForm();
  });
};

const iconUrl = new URL("@/assets/images/like.png", import.meta.url).href;
</script>
