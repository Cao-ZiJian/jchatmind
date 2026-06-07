<template>
  <el-dialog v-model="visible" title="创建知识库" width="480px">
    <el-form label-width="100px">
      <el-form-item label="name">
        <el-input v-model="form.name" />
      </el-form-item>
      <el-form-item label="description">
        <el-input v-model="form.description" type="textarea" :rows="3" />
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

const props = defineProps<{ modelValue: boolean }>();

const emit = defineEmits<{
  "update:modelValue": [value: boolean];
  submit: [value: { name: string; description: string }];
}>();

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit("update:modelValue", value)
});

const form = reactive({
  name: "",
  description: ""
});

watch(
  () => props.modelValue,
  (value) => {
    if (value) {
      form.name = "";
      form.description = "";
    }
  }
);

function submit() {
  emit("submit", {
    name: form.name.trim(),
    description: form.description.trim()
  });
}
</script>
