<template>
  <section class="panel">
    <div class="toolbar">
      <h2 class="page-title">Agent 管理</h2>
      <el-button type="primary" @click="openCreate">新增 Agent</el-button>
    </div>
    <el-table :data="agents" border>
      <el-table-column prop="name" label="name" min-width="140" />
      <el-table-column prop="model" label="model" width="140" />
      <el-table-column prop="description" label="description" min-width="180" />
      <el-table-column label="allowedTools" min-width="180">
        <template #default="{ row }">{{ JSON.stringify(row.allowedTools || []) }}</template>
      </el-table-column>
      <el-table-column label="allowedKbs" min-width="180">
        <template #default="{ row }">{{ JSON.stringify(row.allowedKbs || []) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="remove(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <AgentDialog
      v-model="dialogVisible"
      :agent="editingAgent"
      :tools="tools"
      :knowledge-bases="knowledgeBases"
      @submit="save"
    />
  </section>
</template>

<script setup lang="ts">
import { ElMessageBox } from "element-plus";
import { onMounted, ref } from "vue";
import {
  createAgent,
  deleteAgent,
  getAgents,
  updateAgent,
  type AgentPayload
} from "../api/agent";
import { getKnowledgeBases } from "../api/knowledgeBase";
import { getTools } from "../api/tool";
import AgentDialog from "../components/AgentDialog.vue";
import type { Agent, KnowledgeBase, Tool } from "../types";

const agents = ref<Agent[]>([]);
const tools = ref<Tool[]>([]);
const knowledgeBases = ref<KnowledgeBase[]>([]);
const dialogVisible = ref(false);
const editingAgent = ref<Agent | null>(null);

onMounted(async () => {
  await Promise.all([loadAgents(), loadTools(), loadKnowledgeBases()]);
});

async function loadAgents() {
  const data = await getAgents();
  agents.value = data.agents || [];
}

async function loadTools() {
  tools.value = await getTools();
}

async function loadKnowledgeBases() {
  const data = await getKnowledgeBases();
  knowledgeBases.value = data.knowledgeBases || [];
}

function openCreate() {
  editingAgent.value = null;
  loadTools();
  loadKnowledgeBases();
  dialogVisible.value = true;
}

function openEdit(agent: Agent) {
  editingAgent.value = agent;
  loadTools();
  loadKnowledgeBases();
  dialogVisible.value = true;
}

async function save(payload: AgentPayload) {
  if (editingAgent.value) {
    await updateAgent(editingAgent.value.id, payload);
  } else {
    await createAgent(payload);
  }
  dialogVisible.value = false;
  await loadAgents();
}

async function remove(agentId: string) {
  await ElMessageBox.confirm("确认删除该 Agent？", "提示", { type: "warning" });
  await deleteAgent(agentId);
  await loadAgents();
}
</script>
