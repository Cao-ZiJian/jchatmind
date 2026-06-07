<template>
  <div class="message-row" :class="message.role">
    <el-card class="message-card" shadow="never">
      <div class="message-role">{{ label }}</div>
      <div class="message-content">{{ message.content || metadataText }}</div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed } from "vue";
import type { ChatMessage } from "../types";

const props = defineProps<{
  message: ChatMessage;
}>();

const label = computed(() => {
  if (props.message.role === "tool") {
    return "tool";
  }
  if (props.message.role === "assistant") {
    return "assistant";
  }
  return props.message.role;
});

const metadataText = computed(() => {
  return props.message.metadata ? JSON.stringify(props.message.metadata, null, 2) : "";
});
</script>
