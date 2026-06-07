import type { SseEnvelope } from "../types";

export type SseClient = {
  close: () => void;
};

export function createSseClient(
  chatSessionId: string,
  handlers: {
    onInit?: () => void;
    onMessage?: (envelope: SseEnvelope) => void;
    onError?: () => void;
  }
): SseClient {
  const baseUrl = import.meta.env.VITE_SSE_BASE_URL ?? "http://localhost:8080";
  const source = new EventSource(`${baseUrl}/sse/connect/${chatSessionId}`);

  source.addEventListener("init", () => {
    handlers.onInit?.();
  });

  source.addEventListener("message", (event) => {
    const envelope = JSON.parse(event.data) as SseEnvelope;
    handlers.onMessage?.(envelope);
  });

  source.onerror = () => {
    handlers.onError?.();
  };

  return {
    close: () => source.close()
  };
}
