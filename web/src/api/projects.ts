import { api } from "./client";
import type { Project, ProjectDetail, RecordItem } from "../types";

export interface CreateProjectBody {
  title: string;
  productType?: string;
  description?: string;
  tags?: string;
}

export interface CreateRecordBody {
  testItemId?: number;
  result?: string;
  howTested?: string;
  specialTest?: string;
}

export function fetchProjects(keyword?: string): Promise<Project[]> {
  const query = keyword ? `?keyword=${encodeURIComponent(keyword)}` : "";
  return api<Project[]>(`/api/projects${query}`);
}

export function createProject(body: CreateProjectBody): Promise<Project> {
  return api<Project>("/api/projects", { method: "POST", body: JSON.stringify(body) });
}

export function fetchProject(id: number): Promise<ProjectDetail> {
  return api<ProjectDetail>(`/api/projects/${id}`);
}

export function addRecord(id: number, body: CreateRecordBody): Promise<RecordItem> {
  return api<RecordItem>(`/api/projects/${id}/records`, { method: "POST", body: JSON.stringify(body) });
}

export function fetchSimilar(tags: string, excludeId?: number): Promise<Project[]> {
  const query = new URLSearchParams({ tags });
  if (excludeId !== undefined) {
    query.set("excludeId", String(excludeId));
  }
  return api<Project[]>(`/api/projects/similar?${query.toString()}`);
}
