import { apiPath, http } from "./http";
import type { Tool } from "../types";

export function getTools() {
  return http.get<unknown, Tool[]>(apiPath("/tools"));
}
