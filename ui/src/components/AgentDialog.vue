<template>
  <el-dialog v-model="visible" :title="agent ? '编辑 Agent' : '新增 Agent'" width="680px">
    <el-form label-width="120px">
      <el-form-item label="name">
        <el-input v-model="form.name" />
      </el-form-item>
      <el-form-item label="description">
        <el-input v-model="form.description" />
      </el-form-item>
      <el-form-item label="systemPrompt">
        <el-input v-model="form.systemPrompt" type="textarea" :rows="4" />
      </el-form-item>
      <el-form-item label="model">
        <el-select v-model="form.model">
          <el-option label="deepseek-chat" value="deepseek-chat" />
          <el-option label="glm-4.6" value="glm-4.6" />
        </el-select>
      </el-form-item>
      <el-form-item label="allowedTools">
        <el-select v-model="form.allowedTools" multiple filterable>
          <el-option
            v-for="tool in tools"
            :key="tool.name"
            :label="`${tool.name} (${tool.type})`"
            :value="tool.name"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="allowedKbs">
        <el-select v-model="form.allowedKbs" multiple filterable>
          <el-option
            v-for="kb in knowledgeBases"
            :key="kb.id"
            :label="kb.name"
            :value="kb.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="temperature">
        <el-input-number v-model="form.temperature" :min="0" :max="2" :step="0.1" />
      </el-form-item>
      <el-form-item label="topP">
        <el-input-number v-model="form.topP" :min="0" :max="1" :step="0.1" />
      </el-form-item>
      <el-form-item label="messageLength">
        <el-input-number v-model="form.messageLength" :min="1" :step="1" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="submit">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { computed, reactive, watch } from "vue";
import type { Agent, KnowledgeBase, Tool } from "../types";
import type { AgentPayload } from "../api/agent";

const props = defineProps<{
  modelValue: boolean;
  agent: Agent | null;
  tools: Tool[];
  knowledgeBases: KnowledgeBase[];
}>();

const emit = defineEmits<{
  "update:modelValue": [value: boolean];
  submit: [value: AgentPayload];
}>();

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit("update:modelValue", value)
});

const form = reactive({
  name: "",
  description: "",
  systemPrompt: "",
  model: "deepseek-chat",
  allowedTools: [] as string[],
  allowedKbs: [] as string[],
  temperature: 0.7,
  topP: 1,
  messageLength: 10
});

watch(
  () => [props.modelValue, props.agent] as const,
  () => {
    const agent = props.agent;
    form.name = agent?.name || "";
    form.description = agent?.description || "";
    form.systemPrompt = agent?.systemPrompt || "";
    form.model = agent?.model || "deepseek-chat";
    form.allowedTools = [...(agent?.allowedTools || [])];
    form.allowedKbs = [...(agent?.allowedKbs || [])];
    form.temperature = agent?.chatOptions?.temperature ?? 0.7;
    form.topP = agent?.chatOptions?.topP ?? 1;
    form.messageLength = agent?.chatOptions?.messageLength ?? 10;
  },
  { immediate: true }
);

function submit() {
  emit("submit", {
    name: form.name.trim(),
    description: form.description.trim(),
    systemPrompt: form.systemPrompt,
    model: form.model,
    allowedTools: form.allowedTools,
    allowedKbs: form.allowedKbs,
    chatOptions: {
      temperature: form.temperature,
      topP: form.topP,
      messageLength: form.messageLength
    }
  });
}
</script>
