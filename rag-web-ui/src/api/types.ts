export interface ApiResult<T> {
  code: number;
  message: string;
  data: T;
}

export interface ChatRequestBody {
  conversationId: string;
  message: string;
}

export interface IngestPathBody {
  absolutePath: string;
}

export interface IngestionResult {
  recordId: number;
  chunkCount: number;
}

export interface TokenResponse {
  accessToken: string;
  tokenType: string;
  expiresInSeconds: number;
}
