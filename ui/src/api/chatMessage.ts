import { apiPath, http } from "./http";
import type { ChatMessage } from "../types";

export function getChatMessages(sessionId: string) {
  return http.get<unknown, { chatMessages: ChatMessage[] }>(
    apiPath(`/chat-messages/session/${sessionId}`)
  );
}

export function createChatMessage(data: {
  agentId: string;
  sessionId: string;
  role: "user";
  content: string;
  metadata: Record<string, unknown>;
}) {
  return http.post<unknown, { chatMessageId: string }>(apiPath("/chat-messages"), data);
}
