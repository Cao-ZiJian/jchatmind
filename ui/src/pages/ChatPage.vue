<template>
  <div class="chat-layout">
    <section class="panel chat-sidebar">
      <h2 class="page-title">聊天</h2>
      <el-form label-position="top">
        <el-form-item label="Agent">
          <el-select v-model="selectedAgentId" placeholder="选择 Agent" filterable @change="loadSessions">
            <el-option
              v-for="agent in agents"
              :key="agent.id"
              :label="agent.name"
              :value="agent.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <div class="toolbar">
        <el-button type="primary" :disabled="!selectedAgentId" @click="createSession">创建会话</el-button>
        <span class="muted">{{ sseStatus }}</span>
      </div>
      <div class="session-list">
        <div
          v-for="session in sessions"
          :key="session.id"
          class="session-item"
          :class="{ active: session.id === selectedSessionId }"
          @click="selectSession(session.id)"
        >
          <div>{{ session.title }}</div>
          <div class="muted">{{ session.id }}</div>
        </div>
      </div>
    </section>

    <section class="panel chat-room">
      <div class="message-list">
        <div v-if="messages.length === 0" class="muted">暂无消息</div>
        <MessageBubble v-for="(message, index) in messages" :key="message.id || index" :message="message" />
      </div>
      <div class="chat-input">
        <el-input
          v-model="input"
          type="textarea"
          :autosize="{ minRows: 2, maxRows: 5 }"
          placeholder="输入消息"
          @keydown.enter.exact.prevent="send"
        />
        <el-button type="primary" :loading="sending" @click="send">发送</el-button>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ElMessage } from "element-plus";
import { onMounted, onUnmounted, ref } from "vue";
import { getAgents } from "../api/agent";
import { createChatMessage, getChatMessages } from "../api/chatMessage";
import { createChatSession, getChatSessionsByAgent } from "../api/chatSession";
import MessageBubble from "../components/MessageBubble.vue";
import { createSseClient, type SseClient } from "../sse/sseClient";
import type { Agent, ChatMessage, ChatSession } from "../types";

const agents = ref<Agent[]>([]);
const sessions = ref<ChatSession[]>([]);
const messages = ref<ChatMessage[]>([]);
const selectedAgentId = ref("");
const selectedSessionId = ref("");
const input = ref("");
const sending = ref(false);
const sseStatus = ref("SSE disconnected");
let sseClient: SseClient | null = null;

onMounted(async () => {
  await loadAgents();
});

onUnmounted(() => {
  closeSse();
});

async function loadAgents() {
  const data = await getAgents();
  agents.value = data.agents || [];
  if (!selectedAgentId.value && agents.value.length > 0) {
    selectedAgentId.value = agents.value[0].id;
    await loadSessions();
  }
}

async function loadSessions() {
  closeSse();
  selectedSessionId.value = "";
  messages.value = [];
  if (!selectedAgentId.value) {
    sessions.value = [];
    return;
  }
  const data = await getChatSessionsByAgent(selectedAgentId.value);
  sessions.value = data.chatSessions || [];
}

async function createSession() {
  if (!selectedAgentId.value) {
    ElMessage.warning("请先选择 Agent");
    return;
  }
  const data = await createChatSession({
    agentId: selectedAgentId.value,
    title: `Chat ${new Date().toLocaleString()}`
  });
  await loadSessions();
  await selectSession(data.chatSessionId);
}

async function selectSession(sessionId: string) {
  selectedSessionId.value = sessionId;
  const data = await getChatMessages(sessionId);
  messages.value = data.chatMessages || [];
  connectSse(sessionId);
}

function connectSse(sessionId: string) {
  closeSse();
  sseStatus.value = "SSE connecting";
  sseClient = createSseClient(sessionId, {
    onInit: () => {
      sseStatus.value = "SSE connected";
    },
    onMessage: (envelope) => {
      const message = envelope.payload?.message;
      if (message) {
        messages.value.push(message);
      }
    },
    onError: () => {
      sseStatus.value = "SSE error";
    }
  });
}

function closeSse() {
  if (sseClient) {
    sseClient.close();
    sseClient = null;
  }
  sseStatus.value = "SSE disconnected";
}

async function send() {
  const content = input.value.trim();
  if (!content || !selectedAgentId.value || !selectedSessionId.value) {
    ElMessage.warning("请选择 Agent 和会话后再发送");
    return;
  }
  sending.value = true;
  messages.value.push({
    role: "user",
    content,
    sessionId: selectedSessionId.value
  });
  input.value = "";
  try {
    await createChatMessage({
      agentId: selectedAgentId.value,
      sessionId: selectedSessionId.value,
      role: "user",
      content,
      metadata: {}
    });
  } finally {
    sending.value = false;
  }
}
</script>
