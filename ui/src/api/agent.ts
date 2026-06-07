import { apiPath, http } from "./http";
import type { Agent } from "../types";

export type AgentPayload = Omit<Agent, "id">;

export function getAgents() {
  return http.get<unknown, { agents: Agent[] }>(apiPath("/agents"));
}

export function createAgent(data: AgentPayload) {
  return http.post<unknown, { agentId: string }>(apiPath("/agents"), data);
}

export function updateAgent(agentId: string, data: Partial<AgentPayload>) {
  return http.patch<unknown, void>(apiPath(`/agents/${agentId}`), data);
}

export function deleteAgent(agentId: string) {
  return http.delete<unknown, void>(apiPath(`/agents/${agentId}`));
}
