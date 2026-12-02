import { api } from "./client";
import type { AiConfigView, AskResult } from "../types";

export function fetchAiConfig(): Promise<AiConfigView> {
  return api<AiConfigView>("/api/ai/config");
}

export function saveAiConfig(body: {
  provider: string;
  baseUrl: string;
  apiKey: string;
  model: string;
}): Promise<void> {
  return api<void>("/api/ai/config", { method: "PUT", body: JSON.stringify(body) });
}

export function deleteAiConfig(): Promise<void> {
  return api<void>("/api/ai/config", { method: "DELETE" });
}

export function askAi(question: string): Promise<AskResult> {
  return api<AskResult>("/api/ai/ask", {
    method: "POST",
    body: JSON.stringify({ question }),
  });
}
