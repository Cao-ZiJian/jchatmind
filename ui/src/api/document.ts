import { apiPath, http } from "./http";
import type { DocumentItem } from "../types";

export function getDocumentsByKb(kbId: string) {
  return http.get<unknown, { documents: DocumentItem[] }>(apiPath(`/documents/kb/${kbId}`));
}

export function uploadDocument(kbId: string, file: File) {
  const formData = new FormData();
  formData.append("kbId", kbId);
  formData.append("file", file);
  return http.post<unknown, { documentId: string }>(apiPath("/documents/upload"), formData);
}
