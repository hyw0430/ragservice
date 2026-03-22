import axios from "axios";
import type { ApiResult, ChatRequestBody, IngestPathBody, IngestionResult } from "./types";

const http = axios.create({
  baseURL: "",
  timeout: 600_000,
  headers: { "Content-Type": "application/json" },
});

export async function chat(body: ChatRequestBody): Promise<string> {
  const { data } = await http.post<ApiResult<string>>("/api/v1/chat", body);
  if (data.code !== 0) {
    throw new Error(data.message || "请求失败");
  }
  return data.data ?? "";
}

export async function ingestDocument(body: IngestPathBody): Promise<IngestionResult> {
  const { data } = await http.post<ApiResult<IngestionResult>>(
    "/api/v1/documents/ingest",
    body,
  );
  if (data.code !== 0) {
    throw new Error(data.message || "请求失败");
  }
  if (data.data == null) {
    throw new Error("响应数据为空");
  }
  return data.data;
}
