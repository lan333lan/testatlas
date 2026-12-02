export interface User {
  id: number;
  username: string;
  nickname: string;
  role: string;
}

export interface LoginResponse {
  token: string;
  user: User;
}

export interface Category {
  id: number;
  code: string;
  name: string;
  sort: number;
}

export interface TestItem {
  id: number;
  categoryName: string;
  title: string;
  testType: string;
  target: string;
  difficulty: number;
  priority: string;
  scenario: string;
  tags: string[];
  steps: string[];
  expected: string;
  tools: string;
  pitfalls: string;
}

export interface WizardResult {
  total: number;
  distribution: Record<string, number>;
  items: TestItem[];
}

export interface Project {
  id: number;
  title: string;
  productType: string;
  description: string;
  tags: string[];
  recordCount: number;
  createdAt: string;
}

export interface RecordItem {
  id: number;
  testItemId: number | null;
  testItemTitle: string | null;
  result: string;
  howTested: string;
  specialTest: string;
  createdAt: string;
}

export interface ProjectDetail {
  project: Project;
  records: RecordItem[];
}

export interface FlowStep {
  order: number;
  level: string;
  title: string;
  detail: string;
}

export interface AnalysisResult {
  scenes: string[];
  scope: string[];
  flow: FlowStep[];
  elements: string[];
  risks: string[];
  relatedItemTitles: string[];
}

export interface AiConfigView {
  configured: boolean;
  provider: string;
  baseUrl: string;
  model: string;
  enabled: boolean;
  keyMasked: string;
}

export interface LocalHint {
  id: number;
  title: string;
  expected: string;
}

export interface AskResult {
  question: string;
  localHints: LocalHint[];
  aiAnswer: string | null;
  degraded: boolean;
  reason: string;
}

export const TEST_TYPES: Record<string, string> = {
  FUNCTION: "功能",
  API: "接口",
  PERFORMANCE: "性能",
  SECURITY: "安全",
  COMPATIBILITY: "兼容",
  DATA: "数据",
  STABILITY: "稳定",
  RECOVERY: "恢复",
  USABILITY: "易用",
  AUTOMATION: "自动化",
};

export const TARGETS: Record<string, string> = {
  FRONTEND: "前端",
  BACKEND: "后端",
  MIDDLEWARE: "中间件",
  DATABASE: "数据库",
  MOBILE: "移动端",
  DEPLOY: "部署",
};

export function stars(level: number): string {
  return "★".repeat(level) + "☆".repeat(Math.max(0, 5 - level));
}

export function starParts(level: number): { filled: string; empty: string } {
  return {
    filled: "★".repeat(Math.max(0, Math.min(5, level))),
    empty: "☆".repeat(Math.max(0, 5 - level)),
  };
}
