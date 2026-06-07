import axios from "axios";
import { ElMessage } from "element-plus";
import type { ApiResponse } from "../types";

export const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";

export function apiPath(path: string) {
  return apiBaseUrl.endsWith("/api") ? path : `/api${path}`;
}

export const http = axios.create({
  baseURL: apiBaseUrl,
  timeout: 30000
});

http.interceptors.response.use(
  (response) => {
    const body = response.data as ApiResponse<unknown>;
    if (body && typeof body === "object" && "code" in body && "data" in body) {
      if (body.code !== 200) {
        ElMessage.error(body.message || "请求失败");
        return Promise.reject(new Error(body.message || "请求失败"));
      }
      return body.data;
    }
    return response.data;
  },
  (error) => {
    const message = error?.response?.data?.message || error?.message || "网络请求失败";
    ElMessage.error(message);
    return Promise.reject(error);
  }
);
