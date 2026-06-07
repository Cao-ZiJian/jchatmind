export type ApiResponse<T> = {
  code: number;
  message: string;
  data: T;
};

export type ChatOptions = {
  temperature?: number;
  topP?: number;
  messageLength?: number;
};

export type Agent = {
  id: string;
  name: string;
  description?: string;
  systemPrompt: string;
  model: string;
  allowedTools: string[];
  allowedKbs: string[];
  chatOptions: ChatOptions;
};

export type Tool = {
  name: string;
  description: string;
  type: "FIXED" | "OPTIONAL";
};

export type ChatSession = {
  id: string;
  agentId: string;
  title: string;
};

export type ChatMessage = {
  id?: string;
  sessionId?: string;
  role: "user" | "assistant" | "system" | "tool";
  content?: string;
  metadata?: {
    toolResponse?: {
      name?: string;
      responseData?: string;
    };
    toolCalls?: Array<{
      name?: string;
      arguments?: string;
    }>;
  };
};

export type KnowledgeBase = {
  id: string;
  name: string;
  description?: string;
};

export type DocumentItem = {
  id: string;
  kbId: string;
  filename: string;
  filetype: string;
  size: number;
};

export type SseEnvelope = {
  type?: string;
  payload?: {
    message?: ChatMessage;
    statusText?: string;
    done?: boolean;
  };
  metadata?: {
    chatMessageId?: string;
  };
};
