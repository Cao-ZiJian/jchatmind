import { apiPath, http } from "./http";
import type { ChatSession } from "../types";

export function getChatSessions() {
  return http.get<unknown, { chatSessions: ChatSession[] }>(apiPath("/chat-sessions"));
}

export function getChatSessionsByAgent(agentId: string) {
  return http.get<unknown, { chatSessions: ChatSession[] }>(
    apiPath(`/chat-sessions/agent/${agentId}`)
  );
}

export function createChatSession(data: { agentId: string; title: string }) {
  return http.post<unknown, { chatSessionId: string }>(apiPath("/chat-sessions"), data);
}

export function deleteChatSession(chatSessionId: string) {
  return http.delete<unknown, void>(apiPath(`/chat-sessions/${chatSessionId}`));
}
