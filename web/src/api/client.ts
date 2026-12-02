const TOKEN_KEY = "testatlas.token";

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function setToken(token: string): void {
  localStorage.setItem(TOKEN_KEY, token);
}

export function clearToken(): void {
  localStorage.removeItem(TOKEN_KEY);
}

export class ApiError extends Error {
  readonly code: number;

  constructor(code: number, message: string) {
    super(message);
    this.code = code;
  }
}

interface Envelope<T> {
  code: number;
  message: string;
  data: T;
  traceId?: string;
}

export async function api<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers);
  headers.set("Content-Type", "application/json");

  const token = getToken();
  if (token) {
    headers.set("Authorization", `Bearer ${token}`);
  }

  const response = await fetch(path, { ...init, headers });
  const body = (await response.json().catch(() => null)) as Envelope<T> | null;

  if (response.status === 401 && !path.endsWith("/auth/login")) {
    clearToken();
    if (!location.pathname.startsWith("/login")) {
      location.href = "/login";
    }
  }

  if (!response.ok || !body || body.code !== 0) {
    throw new ApiError(body?.code ?? response.status, body?.message ?? `请求失败 (${response.status})`);
  }
  return body.data;
}
