<template>
  <section class="panel">
    <div class="toolbar">
      <h2 class="page-title">知识库</h2>
      <el-button type="primary" @click="dialogVisible = true">创建知识库</el-button>
    </div>

    <el-table :data="knowledgeBases" border @row-click="selectKb">
      <el-table-column prop="name" label="name" min-width="160" />
      <el-table-column prop="description" label="description" min-width="220" />
      <el-table-column prop="id" label="id" min-width="260" />
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button size="small" type="danger" @click.stop="remove(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="toolbar" style="margin-top: 16px">
      <el-select v-model="selectedKbId" placeholder="选择知识库" style="width: 320px" @change="loadDocuments">
        <el-option
          v-for="kb in knowledgeBases"
          :key="kb.id"
          :label="kb.name"
          :value="kb.id"
        />
      </el-select>
      <el-upload
        :auto-upload="false"
        :show-file-list="true"
        :limit="1"
        accept=".md,.markdown"
        :on-change="handleFileChange"
      >
        <el-button>选择 Markdown</el-button>
      </el-upload>
      <el-button type="primary" :disabled="!selectedKbId || !file" @click="upload">上传</el-button>
    </div>

    <el-table :data="documents" border>
      <el-table-column prop="filename" label="filename" min-width="220" />
      <el-table-column prop="filetype" label="filetype" width="120" />
      <el-table-column prop="size" label="size" width="120" />
      <el-table-column prop="id" label="id" min-width="260" />
    </el-table>

    <KnowledgeBaseDialog v-model="dialogVisible" @submit="create" />
  </section>
</template>

<script setup lang="ts">
import { ElMessage, ElMessageBox, type UploadFile } from "element-plus";
import { onMounted, ref } from "vue";
import { getDocumentsByKb, uploadDocument } from "../api/document";
import {
  createKnowledgeBase,
  deleteKnowledgeBase,
  getKnowledgeBases
} from "../api/knowledgeBase";
import KnowledgeBaseDialog from "../components/KnowledgeBaseDialog.vue";
import type { DocumentItem, KnowledgeBase } from "../types";

const knowledgeBases = ref<KnowledgeBase[]>([]);
const documents = ref<DocumentItem[]>([]);
const selectedKbId = ref("");
const dialogVisible = ref(false);
const file = ref<File | null>(null);

onMounted(loadKnowledgeBases);

async function loadKnowledgeBases() {
  const data = await getKnowledgeBases();
  knowledgeBases.value = data.knowledgeBases || [];
}

async function create(payload: { name: string; description?: string }) {
  await createKnowledgeBase(payload);
  dialogVisible.value = false;
  await loadKnowledgeBases();
}

async function remove(kbId: string) {
  await ElMessageBox.confirm("确认删除该知识库？", "提示", { type: "warning" });
  await deleteKnowledgeBase(kbId);
  if (selectedKbId.value === kbId) {
    selectedKbId.value = "";
    documents.value = [];
  }
  await loadKnowledgeBases();
}

function selectKb(row: KnowledgeBase) {
  selectedKbId.value = row.id;
  loadDocuments();
}

async function loadDocuments() {
  if (!selectedKbId.value) {
    documents.value = [];
    return;
  }
  const data = await getDocumentsByKb(selectedKbId.value);
  documents.value = data.documents || [];
}

function handleFileChange(uploadFile: UploadFile) {
  const raw = uploadFile.raw;
  if (!raw) {
    return;
  }
  const name = raw.name.toLowerCase();
  if (!name.endsWith(".md") && !name.endsWith(".markdown")) {
    file.value = null;
    ElMessage.error("只允许上传 .md 或 .markdown 文件");
    return;
  }
  file.value = raw;
}

async function upload() {
  if (!selectedKbId.value || !file.value) {
    return;
  }
  await uploadDocument(selectedKbId.value, file.value);
  file.value = null;
  await loadKnowledgeBases();
  await loadDocuments();
}
</script>
