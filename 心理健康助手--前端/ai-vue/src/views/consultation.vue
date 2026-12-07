<template>
  <div class="consultation-container" @keydown.esc="sidebarOpen = false">
    <el-button class="chat-sidebar-toggle" @click="sidebarOpen = true"
      >会话与心情</el-button
    >
    <button
      v-if="sidebarOpen"
      class="chat-overlay"
      aria-label="关闭会话与心情"
      @click="sidebarOpen = false"
    ></button>
    <aside
      class="sidebar"
      :class="{ 'mobile-open': sidebarOpen }"
      :inert="isMobile && !sidebarOpen"
      aria-label="会话与心情"
    >
      <el-button class="chat-sidebar-close" @click="sidebarOpen = false"
        >关闭</el-button
      >
      <!-- AI助手信息 -->
      <div class="ai-assistant-info">
        <div class="breathing-circle">
          <el-image
            :src="iconUrl"
            style="width: 25px; height: 25px"
            alt="AI助手"
          />
        </div>
        <h3 class="assistant-name">栗子 AI 助手</h3>
        <div class="online-status">
          <div class="status-dot"></div>
          在线服务中
        </div>
      </div>
      <!-- 情绪花园 -->
      <details class="emotion-garden">
        <summary>今日心情概览</summary>
        <div class="garden-header">
          <div class="garden-title">情绪花园</div>
        </div>
        <div class="emotion-info">
          <div class="emotion-name">{{ currentEmotion.primaryEmotion }}</div>
          <div class="emotion-score">{{ currentEmotion.emotionScore }}</div>
        </div>
        <div class="warm-tips">
          <div class="emotion-status-text">
            <span class="status-label">今天感觉</span>
            <span class="status-emotion">{{
              currentEmotion.isNegative ? "需要关注" : "很不错"
            }}</span>
          </div>
          <div class="emotion-intensity">
            <span class="intensity-dots">
              <span
                v-for="dot in 3"
                :key="dot"
                class="dot"
                :class="{
                  active: getIntensityClass(currentEmotion.emotionScore) >= dot,
                }"
              ></span>
            </span>
            <span class="intensity-text">
              {{ getRiskText(currentEmotion.riskLevel) }}
            </span>
          </div>
          <!-- 温暖建议卡片 -->
          <div class="warm-suggestion" v-if="currentEmotion.suggestion">
            <div class="suggestion-icon">💝</div>
            <div class="suggestion-content">
              <div class="suggestion-title">给你的小建议</div>
              <div class="suggestion-text">{{ currentEmotion.suggestion }}</div>
            </div>
          </div>
          <!-- 治愈行动 -->
          <div
            class="healing-actions"
            v-if="currentEmotion.improvementSuggestions.length > 0"
          >
            <div class="actions-title">治愈小行动</div>
            <div class="actions-list">
              <div
                v-for="action in currentEmotion.improvementSuggestions"
                :key="action"
                class="action-item"
              >
                <div class="action-icon">✨</div>
                <div class="action-text">{{ action }}</div>
              </div>
            </div>
          </div>
          <!-- 风险提示 -->
          <div
            class="risk-notice"
            v-if="currentEmotion.isNegative && currentEmotion.riskLevel > 1"
          >
            <div class="notice-icon">🤗</div>
            <div class="notice-content">
              <div class="notice-title">温馨提示</div>
              <div class="notice-text">
                {{ currentEmotion.riskDescription }}
              </div>
            </div>
          </div>
        </div>
      </details>
      <!-- 会话列表 -->
      <div class="session-history">
        <h4 class="section-title">会话列表</h4>
        <p v-if="!sessionList.length" class="no-sessions-text">
          还没有对话，和栗子聊聊吧。
        </p>
        <div class="session-list">
          <div
            v-for="session in sessionList"
            :key="session.id"
            @click="
              handleSessionClick(session);
              sidebarOpen = false;
            "
            @keydown.enter="
              handleSessionClick(session);
              sidebarOpen = false;
            "
            tabindex="0"
            role="button"
            :class="{
              active: currentSession?.sessionId === 'session_' + session.id,
            }"
            class="session-item"
          >
            <div class="session-info">
              <div class="session-title">
                <span>{{ session.sessionTitle }}</span>
                <div class="session-meta">
                  <span class="session-time">{{ session.startedAt }}</span>
                </div>
                <div class="session-preview">
                  {{ session.lastMessageContent }}
                </div>
                <div class="session-stats">
                  <span>
                    <el-icon>
                      <ChatRound />
                    </el-icon>
                    {{ session.messageCount || 0 }}
                  </span>
                  <span>
                    <el-icon>
                      <Clock />
                    </el-icon>
                    {{ session.durationMinutes || 0 }} 分钟
                  </span>
                </div>
              </div>
              <div class="session-actions">
                <el-button
                  text
                  type="danger"
                  size="mini"
                  @click.stop="handleDeleteSession(session.id)"
                >
                  <el-icon>
                    <DeleteFilled />
                  </el-icon>
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </aside>
    <div class="chat-main">
      <div class="chat-header">
        <div class="header-left">
          <div class="chat-avatar">
            <el-image :src="iconUrl1" style="width: 30px; height: 30px" />
          </div>
          <div class="chat-info">
            <h2>栗子 AI 助手</h2>
            <p>您的贴心AI心理健康助手</p>
          </div>
        </div>
        <el-button circle @click="createNewFrontendSession" title="新建会话">
          <el-icon>
            <Plus />
          </el-icon>
        </el-button>
      </div>
      <!-- 聊天消息区域 -->
      <div class="chat-messages">
        <!-- 欢迎用语 -->
        <div class="message-item ai-message" v-if="messages.length === 0">
          <div class="message-avatar">
            <el-image :src="iconUrl" style="width: 18px; height: 18px" />
          </div>
          <div class="message-content">
            <div class="message-bubble">
              <p>
                您好！我是栗子，您的AI心理健康助手。很高兴陪伴您，为您提供温暖的心理支持。请告诉我，今天您感觉怎么样？有什么想要分享的吗？
              </p>
            </div>
            <div class="message-time">刚刚</div>
          </div>
        </div>
        <!-- 消息列表 -->
        <div
          v-for="msg in messages"
          :key="msg.id"
          class="message-item"
          :class="msg.senderType === 1 ? 'user-message' : 'ai-message'"
        >
          <div class="message-avatar">
            <el-image
              v-if="msg.senderType === 1"
              style="width: 18px; height: 18px"
              :src="iconUrl2"
            ></el-image>
            <el-image
              v-if="msg.senderType === 2"
              style="width: 18px; height: 18px"
              :src="iconUrl"
            ></el-image>
          </div>
          <div class="message-content">
            <div class="message-bubble">
              <!-- AI正在思考中 -->
              <div
                v-if="msg.senderType === 2 && isAiTyping && !msg.content"
                class="typing-indicator"
              >
                <div class="typing-dot"></div>
                <div class="typing-dot"></div>
                <div class="typing-dot"></div>
              </div>
              <!-- AI错误提示 -->
              <div v-else-if="msg.isError" class="error-message">
                <p>{{ msg.content }}</p>
              </div>
              <!-- AI正常返回消息 -->
              <MarkdownRenderer
                v-else-if="msg.senderType === 2 && !msg.isError"
                :content="msg.content"
                :is-ai-message="true"
              />
              <p v-else-if="msg.content" style="white-space: pre-wrap">
                {{ msg.content }}
              </p>
            </div>
            <div class="message-time">
              {{
                msg.senderType === 2 && isAiTyping
                  ? "正在输入中..."
                  : msg.createdAt
              }}
            </div>
          </div>
        </div>
      </div>
      <!-- 消息输入区域 -->
      <div class="chat-input">
        <div class="input-container">
          <el-input
            v-model="userMessage"
            placeholder="请输入您想要分享的内容..."
            type="textarea"
            :rows="3"
            :disabled="isAiTyping"
            @keydown="handleKeyDown"
            aria-label="发送给栗子的消息"
            class="message-input"
            clearable
          />
          <div class="input-footer">
            <span>按Enter发送，Shift+Enter换行</span>
            <span>{{ userMessage.length }}/500</span>
          </div>
        </div>
        <el-button
          aria-label="发送消息"
          :disabled="
            isAiTyping ||
            isCreatingSession ||
            !userMessage.trim() ||
            userMessage.length > 500
          "
          type="primary"
          class="send-btn"
          @click="sendMessage"
        >
          <el-icon>
            <Promotion />
          </el-icon>
        </el-button>
      </div>
    </div>
  </div>
</template>
<script setup>
import { useMobileLayout } from "@/composables/useMobileLayout";
const isMobile = useMobileLayout();
const sidebarOpen = ref(false);
import { ref, onMounted, onBeforeUnmount } from "vue";
import {
  startSession,
  getSessionList,
  deleteSession,
  getSessionDetail,
  getSessionEmotion,
} from "@/api/frontend";
import { ElMessage } from "element-plus";
import { ChatRound, DeleteFilled } from "@element-plus/icons-vue";
import MarkdownRenderer from "@/components/MarkdownRenderer.vue";
import { fetchEventSource } from "@microsoft/fetch-event-source";

const iconUrl = `${import.meta.env.BASE_URL}chestnut.svg`;
const iconUrl1 = iconUrl;
const iconUrl2 = new URL("@/assets/images/users.png", import.meta.url).href;

// 新建会话
const createNewFrontendSession = () => {
  if (isAiTyping.value || isCreatingSession.value) return;
  messages.value = [];
  // 创建一个新的会话对象
  const newSession = {
    sessionId: `temp_${Date.now()}`,
    status: "TEMP",
    sessionTitle: "新对话",
  };
  currentSession.value = newSession;
};

// 定义一个当前会话对象
const currentSession = ref(null);
const sessionList = ref([]);
// Historical default titles still contain the former assistant name.
const displaySessionTitle = (title) =>
  typeof title === "string"
    ? title.replace(/^宁渡\s*AI\s*助手(?=\s*(?:-|$))/, "栗子")
    : "新对话";

// 定义对话消息
const messages = ref([]);
// 定义用户输入消息
const userMessage = ref("");
// 定义AI助手是否正在输入
const isAiTyping = ref(false);
const isCreatingSession = ref(false);

// 情绪花园
const currentEmotion = ref({
  primaryEmotion: "中性",
  emotionScore: 50,
  isNegative: false,
  riskLevel: 0,
  suggestion: "情绪状态平稳",
  improvementSuggestions: [],
});

const loadSessionEmotion = (sessionId) => {
  // 确保sessionID格式正确
  const id = sessionId.toString().startsWith("session_")
    ? sessionId
    : `session_${sessionId}`;

  getSessionEmotion(id)
    .then((res) => {
      console.log(res);
      currentEmotion.value = res;
    })
    .catch(() => {
      currentEmotion.value = {
        primaryEmotion: "暂未分析",
        emotionScore: 0,
        riskLevel: null,
        isNegative: false,
        improvementSuggestions: [],
      };
    });
};

const getIntensityClass = (score) => {
  if (score >= 61) {
    return 3;
  }
  if (score >= 31) {
    return 2;
  }
  return 1;
};

const getRiskText = (level) => {
  switch (level) {
    case 0:
      return "正常";
    case 1:
      return "关注";
    case 2:
      return "预警";
    case 3:
      return "危机";
    default:
      return "暂未分析";
  }
};

// 定义处理键盘事件
const handleKeyDown = (e) => {
  if (e.key === "Enter" && !e.shiftKey) {
    e.preventDefault();
    sendMessage();
  }
};

// 用户发送消息
const sendMessage = () => {
  if (!userMessage.value.trim() || userMessage.value.length > 500) return;

  if (isAiTyping.value || isCreatingSession.value) {
    ElMessage.error("AI助手正在输入中，请稍后");
    return;
  }

  const message = userMessage.value.trim();
  userMessage.value = "";

  // 如果没有会话或者是临时会话，就需要创建一个新的会话
  if (!currentSession.value || currentSession.value.status === "TEMP") {
    startNewSession(message);
  } else {
    // 继续现有会话
    messages.value.push({
      id: Date.now(),
      senderType: 1,
      content: message,
      createdAt: new Date().toISOString(),
    });
    startAIResponse(currentSession.value.sessionId, message);
  }
};

const startNewSession = (message) => {
  isCreatingSession.value = true;
  // 构建会话参数
  const sessionParams = {
    initialMessage: message,
  };
  if (!currentSession.value || currentSession.value.sessionTitle === "新对话") {
    sessionParams.sessionTitle = `栗子 - ${new Date().toLocaleString()}`;
  } else {
    // 如果历史会话记录
    sessionParams.sessionTitle = currentSession.value.sessionTitle;
  }
  // 调用后端接口创建新会话
  startSession(sessionParams)
    .then((res) => {
      console.log(res);
      // 将后端返回的数据转为前端会话格式
      const sessionData = {
        sessionId: res.sessionId,
        status: res.status,
        sessionTitle: sessionParams.sessionTitle,
      };
      // 如果当前是临时会话，更新数据
      if (currentSession.value && currentSession.value.status === "TEMP") {
        // 更新为正式会话
        Object.assign(currentSession.value, sessionData);
      } else {
        // 否则，创建一个新的会话
        currentSession.value = sessionData;
      }
      // 更新会话列表
      getSessionPage();

      // 添加初始用户消息
      messages.value.push({
        id: Date.now(),
        senderType: 1,
        content: message,
        createdAt: new Date().toISOString(),
      });

      // 开始流式对话
      isCreatingSession.value = false;
      startAIResponse(currentSession.value.sessionId, message);
    })
    .catch(() => {
      userMessage.value = message;
    })
    .finally(() => {
      isCreatingSession.value = false;
    });
};

let streamController = null;
const startAIResponse = async (sessionId, userMessage) => {
  if (isAiTyping.value || isCreatingSession.value) return;
  isAiTyping.value = true;
  const aiMessage = {
    id: "ai_" + Date.now(),
    senderType: 2,
    content: "",
    createdAt: new Date().toISOString(),
  };
  messages.value.push(aiMessage);
  const target = messages.value[messages.value.length - 1];
  const ctrl = new AbortController();
  streamController = ctrl;
  let completed = false;
  try {
    await fetchEventSource("/api/psychological-chat/stream", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: "Bearer " + localStorage.getItem("token"),
        Accept: "text/event-stream",
      },
      body: JSON.stringify({ sessionId, userMessage }),
      signal: ctrl.signal,
      openWhenHidden: true,
      async onopen(response) {
        if (
          !response.ok ||
          !response.headers.get("Content-Type")?.includes("text/event-stream")
        ) {
          const body = await response.json().catch(() => ({}));
          throw new Error(body.msg || "无法连接聊天服务，请检查登录状态");
        }
      },
      onmessage(event) {
        if (event.event === "done") {
          completed = true;
          ctrl.abort();
          return;
        }
        if (!event.data.trim()) return;
        const payload = JSON.parse(event.data);
        if (event.event === "error" || String(payload.code) !== "200")
          throw new Error(payload.msg || "AI回复失败");
        target.content += payload.data?.content || "";
      },
      onerror(error) {
        throw error;
      },
      onclose() {
        if (!completed) throw new Error("连接提前断开，请重试");
      },
    });
    if (completed) {
      getSessionPage();
      loadSessionEmotion(sessionId);
    }
  } catch (error) {
    if (!ctrl.signal.aborted) {
      target.isError = true;
      target.content = error.message || "AI回复失败，请重试";
      ElMessage.error(target.content);
    }
  } finally {
    isAiTyping.value = false;
    if (streamController === ctrl) streamController = null;
  }
};
onBeforeUnmount(() => streamController?.abort());

const getSessionPage = () => {
  getSessionList({
    pageNum: 1,
    pageSize: 10,
  })
    .then((res) => {
      console.log(res);
      sessionList.value = (res.records || []).map((session) => ({
        ...session,
        sessionTitle: displaySessionTitle(session.sessionTitle),
      }));
    })
    .catch(() => {});
};

// 获取会话数据
const handleSessionClick = (session) => {
  if (isAiTyping.value || isCreatingSession.value) return;
  console.log(session, "session");
  // 点击会话时，获取会话详情
  getSessionDetail(session.id).then((res) => {
    console.log(res);
    messages.value = res;
  });
  loadSessionEmotion(session.id);
  // 更新当前会话对象数据
  const sessionData = {
    sessionId: "session_" + session.id,
    status: "ACTIVE",
    sessionTitle: session.sessionTitle,
  };
  currentSession.value = sessionData;
};

const handleDeleteSession = (sessionId) => {
  if (isAiTyping.value || isCreatingSession.value) return;
  deleteSession(sessionId).then((res) => {
    ElMessage.success("删除成功");
    if (currentSession.value?.sessionId === "session_" + sessionId)
      createNewFrontendSession();
    getSessionPage();
  });
};

onMounted(() => {
  // 初始化时获取会话列表
  getSessionPage();
  // 初始化时创建一个新会话
  createNewFrontendSession();
});
</script>
<style scoped>
.consultation-container {
  max-width: 1200px;
  margin: auto;
  padding: 24px;
  display: flex;
  gap: 20px;
  height: calc(100dvh - 148px);
  min-height: 560px;
}
.sidebar {
  width: 280px;
  flex-shrink: 0;
  overflow: auto;
  scrollbar-width: thin;
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.ai-assistant-info,
.session-history,
.emotion-garden {
  flex-shrink: 0;
  background: white;
  border: 1px solid var(--line);
  border-radius: 16px;
  padding: 20px;
}
.ai-assistant-info {
  text-align: center;
}
.breathing-circle {
  display: flex;
  justify-content: center;
  margin-bottom: 10px;
}
.assistant-name {
  font-size: 16px;
  color: var(--primary);
  margin-bottom: 8px;
}
.online-status {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 6px;
  color: var(--muted);
  font-size: 12px;
}
.status-dot {
  width: 6px;
  height: 6px;
  background: #6c927d;
  border-radius: 50%;
}
.session-history {
  order: 1;
  flex: 1 0 auto;
  min-height: 160px;
}
.emotion-garden {
  order: 2;
  background: var(--sage);
}
.emotion-garden summary {
  cursor: pointer;
  font-size: 14px;
  font-weight: 600;
  color: var(--primary);
}
.garden-header {
  display: none;
}
.emotion-info {
  display: flex;
  justify-content: space-between;
  margin: 16px 0;
}
.emotion-score {
  font-size: 24px;
  color: var(--primary);
}
.emotion-status-text,
.emotion-intensity {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12px;
  margin: 12px 0;
}
.intensity-dots {
  display: flex;
  gap: 4px;
}
.dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #c9d4c5;
}
.dot.active {
  background: var(--primary);
}
.warm-suggestion,
.risk-notice {
  display: flex;
  gap: 8px;
  background: #fff9;
  padding: 12px;
  border-radius: 10px;
  margin-top: 12px;
  font-size: 12px;
  line-height: 1.8;
}
.risk-notice {
  background: #fff2df;
  color: #825723;
}
.suggestion-title,
.notice-title,
.actions-title {
  font-weight: 600;
  margin-bottom: 6px;
}
.actions-title {
  margin-top: 16px;
  font-size: 13px;
}
.action-item {
  display: flex;
  gap: 6px;
  font-size: 12px;
  margin-top: 8px;
}
.section-title {
  font-size: 14px;
  margin-bottom: 14px;
}
.session-item {
  border: 1px solid transparent;
  padding: 12px 30px 12px 12px;
  border-radius: 10px;
  position: relative;
  margin-bottom: 6px;
  cursor: pointer;
}
.session-item:hover,
.session-item.active {
  background: var(--sage);
  border-color: #ccdac7;
}
.session-title {
  font-size: 13px;
  overflow: hidden;
}
.session-title > span {
  display: block;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.session-meta,
.session-stats,
.session-preview {
  font-size: 11px;
  color: var(--muted);
  margin-top: 6px;
}
.session-preview {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.session-stats {
  display: flex;
  gap: 12px;
}
.session-actions {
  position: absolute;
  right: 4px;
  top: 10px;
}
.chat-main {
  flex: 1;
  min-width: 0;
  background: white;
  border: 1px solid var(--line);
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.chat-header {
  padding: 18px 24px;
  border-bottom: 1px solid var(--line);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}
.chat-avatar {
  background: var(--sage);
  padding: 6px;
  border-radius: 12px;
}
.chat-info h2 {
  font-size: 17px;
  font-weight: 600;
}
.chat-info p {
  font-size: 12px;
  color: var(--muted);
  margin-top: 4px;
}
.chat-messages {
  flex: 1;
  min-height: 0;
  overflow: auto;
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 22px;
  scrollbar-width: thin;
  background: #fafbf8;
}
.message-item {
  display: flex;
  gap: 10px;
  align-items: flex-start;
}
.message-avatar {
  width: 30px;
  height: 30px;
  flex-shrink: 0;
  display: grid;
  place-items: center;
  background: var(--sage);
  border-radius: 10px;
}
.message-content {
  max-width: 85%;
  min-width: 0;
}
.message-bubble {
  border: 1px solid var(--line);
  background: white;
  padding: 14px 16px;
  border-radius: 0 14px 14px 14px;
  font-size: 14px;
  line-height: 1.8;
  overflow-wrap: anywhere;
}
.user-message {
  flex-direction: row-reverse;
}
.user-message .message-bubble {
  background: var(--sage);
  border-color: #d9e4d3;
  border-radius: 14px 0 14px 14px;
}
.user-message .message-time {
  text-align: right;
}
.message-time {
  font-size: 11px;
  color: var(--muted);
  margin-top: 6px;
}
.chat-input {
  padding: 16px 20px;
  border-top: 1px solid var(--line);
  display: flex;
  align-items: flex-end;
  gap: 12px;
  background: white;
}
.input-container {
  flex: 1;
  min-width: 0;
}
.input-footer {
  display: flex;
  justify-content: space-between;
  font-size: 11px;
  color: var(--muted);
  margin-top: 8px;
  gap: 8px;
  flex-wrap: wrap;
}
.send-btn {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: var(--primary);
  color: white;
  border: 0;
}
.send-btn.is-disabled {
  background: #aebda8;
  color: white;
}
.error-message {
  color: #a43e3e;
  background: #fff1ef;
  padding: 10px;
  border-radius: 8px;
}
.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 6px;
}
.typing-dot {
  width: 6px;
  height: 6px;
  background: var(--primary);
  border-radius: 50%;
  animation: typing 1.2s infinite alternate;
}
.typing-dot:nth-child(2) {
  animation-delay: 0.2s;
}
.typing-dot:nth-child(3) {
  animation-delay: 0.4s;
}
@keyframes typing {
  to {
    opacity: 0.3;
  }
}
.chat-sidebar-toggle,
.chat-sidebar-close,
.chat-overlay {
  display: none;
}
@media (max-width: 767px) {
  .consultation-container {
    padding: 12px;
    gap: 10px;
    flex-direction: column;
    height: calc(100dvh - 72px);
    min-height: 480px;
  }
  .chat-sidebar-toggle {
    display: inline-flex;
    align-self: flex-start;
    flex-shrink: 0;
  }
  .sidebar {
    display: none;
  }
  .sidebar.mobile-open {
    display: flex;
    position: fixed;
    inset: 0 auto 0 0;
    width: min(300px, 85vw);
    z-index: 2101;
    padding: 20px;
    background: var(--paper);
    box-shadow: var(--shadow);
  }
  .chat-overlay {
    display: block;
    position: fixed;
    inset: 0;
    background: #29382f66;
    z-index: 2100;
    border: 0;
  }
  .chat-sidebar-close {
    display: inline-flex;
    align-self: flex-end;
  }
  .chat-header {
    padding: 14px;
  }
  .chat-info h2 {
    font-size: 16px;
  }
  .chat-messages {
    padding: 16px 12px;
  }
  .message-content {
    max-width: calc(100% - 40px);
  }
  .chat-input {
    padding: 12px;
  }
  .message-bubble {
    padding: 10px 12px;
  }
  .send-btn {
    width: 40px;
    height: 40px;
  }
}
</style>
