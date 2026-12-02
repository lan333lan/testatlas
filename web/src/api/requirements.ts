import { api } from "./client";
import type { AnalysisResult } from "../types";

export function analyzeRequirement(text: string): Promise<AnalysisResult> {
  return api<AnalysisResult>("/api/requirements/analyze", {
    method: "POST",
    body: JSON.stringify({ text }),
  });
}
