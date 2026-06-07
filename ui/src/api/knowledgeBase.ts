import { apiPath, http } from "./http";
import type { KnowledgeBase } from "../types";

export function getKnowledgeBases() {
  return http.get<unknown, { knowledgeBases: KnowledgeBase[] }>(apiPath("/knowledge-bases"));
}

export function createKnowledgeBase(data: { name: string; description?: string }) {
  return http.post<unknown, { knowledgeBaseId: string }>(apiPath("/knowledge-bases"), data);
}

export function deleteKnowledgeBase(knowledgeBaseId: string) {
  return http.delete<unknown, void>(apiPath(`/knowledge-bases/${knowledgeBaseId}`));
}
