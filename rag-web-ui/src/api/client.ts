import axios from "axios";
import type {
  ApiResult,
  ChatRequestBody,
  IngestPathBody,
  IngestionResult,
  TokenResponse,
} from "./types";

const TOKEN_KEY = "rag_access_token";

const http = axios.create({
  baseURL: "",
  timeout: 600_000,
  headers: { "Content-Type": "application/json" },
});

http.interceptors.request.use((config) => {
  const t = localStorage.getItem(TOKEN_KEY);
  if (t) {
    config.headers.Authorization = `Bearer ${t}`;
  }
  return config;
});

http.interceptors.response.use(
  (res) => res,
  (err: unknown) => {
    const ax = err as { response?: { status?: number; data?: ApiResult<unknown> } };
    const status = ax.response?.status;
    const body = ax.response?.data;
    if (status === 401) {
      localStorage.removeItem(TOKEN_KEY);
      window.dispatchEvent(new Event("rag-auth-expired"));
    }
    if (body && typeof body.message === "string" && body.message.length > 0) {
      return Promise.reject(new Error(body.message));
    }
    return Promise.reject(err);
  },
);

export function getStoredToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function setStoredToken(token: string | null) {
  if (token) {
    localStorage.setItem(TOKEN_KEY, token);
  } else {
    localStorage.removeItem(TOKEN_KEY);
  }
}

export async function login(username: string, password: string): Promise<TokenResponse> {
  const { data } = await http.post<ApiResult<TokenResponse>>("/api/v1/auth/login", {
    username,
    password,
  });
  if (data.code !== 0 || data.data == null) {
    throw new Error(data.message || "登录失败");
  }
  setStoredToken(data.data.accessToken);
  return data.data;
}

export async function register(username: string, password: string): Promise<void> {
  const { data } = await http.post<ApiResult<void>>("/api/v1/auth/register", {
    username,
    password,
  });
  if (data.code !== 0) {
    throw new Error(data.message || "注册失败");
  }
}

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

export function logout() {
  setStoredToken(null);
}
