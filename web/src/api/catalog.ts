import { api } from "./client";
import type { Category, TestItem, WizardResult } from "../types";

export interface CatalogQuery {
  type?: string;
  target?: string;
  maxDifficulty?: number;
  categoryId?: number;
  keyword?: string;
}

function toQuery(params: Record<string, string | number | undefined>): string {
  const search = new URLSearchParams();
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== "") {
      search.set(key, String(value));
    }
  });
  const text = search.toString();
  return text ? `?${text}` : "";
}

export function fetchCategories(): Promise<Category[]> {
  return api<Category[]>("/api/catalog/categories");
}

export function fetchItems(query: CatalogQuery): Promise<TestItem[]> {
  return api<TestItem[]>(`/api/catalog/items${toQuery({ ...query })}`);
}

export function fetchItem(id: number): Promise<TestItem> {
  return api<TestItem>(`/api/catalog/items/${id}`);
}

export function fetchWizard(query: CatalogQuery): Promise<WizardResult> {
  return api<WizardResult>(`/api/catalog/wizard${toQuery({ ...query })}`);
}
