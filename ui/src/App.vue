<template>
  <el-container class="page">
    <el-header class="app-header">JChatMind</el-header>
    <el-container>
      <el-aside class="app-aside" width="200px">
        <el-menu :default-active="activePage" @select="activePage = $event">
          <el-menu-item index="chat">聊天</el-menu-item>
          <el-menu-item index="agents">Agent 管理</el-menu-item>
          <el-menu-item index="knowledgeBases">知识库</el-menu-item>
        </el-menu>
      </el-aside>
      <el-main class="app-main">
        <ChatPage v-if="activePage === 'chat'" />
        <AgentPage v-else-if="activePage === 'agents'" />
        <KnowledgeBasePage v-else />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref } from "vue";
import AgentPage from "./pages/AgentPage.vue";
import ChatPage from "./pages/ChatPage.vue";
import KnowledgeBasePage from "./pages/KnowledgeBasePage.vue";

const activePage = ref("chat");
</script>
