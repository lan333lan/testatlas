# TestAtlas · 测试知识库与项目档案

> 测试工程师的作战手册：选类型、选端、选难度，三分钟拿到一份测试清单；
> 把每个项目怎么测的、遇到哪些特殊场景记下来，下次遇到相似项目直接搜出来。

技术栈：`Java 21` · `Spring Boot 3.5` · `MyBatis` · `MySQL 8` · `React 18` · `TypeScript` · `Vite` · `TanStack Query`

---

## 现在能体验什么

| 模块 | 状态 | 说明 |
|---|---|---|
| 登录 / JWT | ✅ | 注册登录、token 鉴权、401 自动跳转 |
| 测试知识库 | ✅ | 18 个分类、170 条测试项（含 30 个端到端实战案例），按类型/端/难度/关键词筛选 |
| 测试向导 | ✅ | 选端 + 类型 + 难度上限，按由易到难生成清单，含难度分布统计 |
| 项目档案 | ✅ | 建项目、记录怎么测的、写项目特有的测试、标签相似项目推荐 |
| 需求分析 | ✅ | 贴需求 → 识别场景、测试范围、由易到难的流程、提测要素、风险点 |
| AI 增强 | ✅ | DeepSeek/OpenAI BYOK，Key 加密，本地库优先，失败自动降级 |
| 批量导入 | ✅ | 管理员接口，JSON 数组，按标题幂等 |

---

## 快速开始

### 1. 数据库

```sql
CREATE DATABASE IF NOT EXISTS testatlas DEFAULT CHARACTER SET utf8mb4;
CREATE USER IF NOT EXISTS 'app'@'%' IDENTIFIED BY 'app123456';
GRANT ALL PRIVILEGES ON testatlas.* TO 'app'@'%';
FLUSH PRIVILEGES;
```

表结构和种子数据在服务启动时自动执行（`schema.sql` + `data.sql`，可重复跑）。

### 2. 后端

```bash
cd server
mvn spring-boot:run
# 或 java -jar target/testatlas-server-0.0.1-SNAPSHOT.jar
```

默认 `http://127.0.0.1:8081`。

### 3. 前端

```bash
cd web
npm install
npm run dev
```

打开终端输出的地址（默认 `http://localhost:5175`）。
Vite 已把 `/api` 代理到 `8081`。

### 演示账号

| 账号 | 密码 |
|---|---|
| `demo` | `123456` |
| `admin` | `123456` |

---

## 接口

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/health` | 健康检查（免登录） |
| POST | `/api/auth/login` | 登录（免登录） |
| GET | `/api/me` | 当前用户 |
| GET | `/api/catalog/categories` | 场景分类 |
| GET | `/api/catalog/items` | 测试项列表（type/target/maxDifficulty/categoryId/keyword） |
| GET | `/api/catalog/items/{id}` | 测试项详情 |
| GET | `/api/catalog/wizard` | 向导：生成清单 + 难度分布 |
| POST | `/api/projects` | 新建项目 |
| GET | `/api/projects` | 项目列表（keyword） |
| GET | `/api/projects/{id}` | 项目详情 + 记录 |
| POST | `/api/projects/{id}/records` | 添加测试记录 |
| GET | `/api/projects/similar` | 相似项目（标签 Jaccard） |
| POST | `/api/requirements/analyze` | 需求 → 测试流程/要素 |
| GET | `/api/requirements/recent` | 最近分析记录 |
| GET | `/api/ai/config` | AI 配置（Key 掩码） |
| PUT | `/api/ai/config` | 保存 AI 配置（AES-GCM 加密） |
| DELETE | `/api/ai/config` | 删除配置 |
| POST | `/api/ai/ask` | 提问：本地建议 + AI 回答（失败降级） |
| POST | `/api/admin/import/items` | 批量导入测试项（仅 ADMIN） |

导入格式见 [docs/导入格式.md](docs/导入格式.md)。

统一返回 `{code, message, data, traceId}`；错误码 `401/403/404/409`。

---

## 数据模型

```
app_user           用户
category           场景分类（登录认证、支付退款、对账结算…）
test_item          测试项（类型 / 端 / 难度 / 优先级 / 步骤 JSON / 预期 / 工具 / 常见坑）
project            项目档案（标题 / 类型 / 描述 / 标签）
project_record     测试记录（关联测试项 / 结果 / 怎么测的 / 特殊测试）
requirement_analysis  需求分析结果（下一轮）
ai_config          AI Key（下一轮，AES 加密存储）
```

---

## 测试内容怎么扩

- **140 条通用测试点**：来自《100 个测试方案》文档，按场景/类型/端拆分，覆盖功能、接口、前端、数据库、性能、安全、兼容、专项。
- **30 个端到端实战案例**：电商秒杀、支付回调、对账、IM、外卖、网约车、WMS、多租户、审批流、缓存击穿等，每条平均 9 步，按「先测什么、再测什么」组织，每步带验证点。

新增一条：

```sql
INSERT INTO test_item(category_id, title, test_type, target, difficulty, priority,
                      scenario, tags, steps, expected, tools, pitfalls)
VALUES (3, '支付-退款回调', 'API', 'BACKEND', 3, 'P0', '支付退款', '退款,回调',
        '["发起退款","模拟退款回调","查订单与流水"]',
        '订单变为已退款，金额与原单一致', 'Postman', '退款回调也要验签');
```

---

## 设计取舍

- **单体 + MySQL**：数据量小、单人维护，不上 Redis/ES/微服务。
- **测试项 steps 用 JSON**：步骤长度不固定，前端直接渲染，不为它单独建表。
- **相似项目用 Jaccard**：标签重合度足够，数据量小，不需要向量检索。
- **AI 是可选项**：本地库永远可用，AI 失败/未配置不影响主流程（下一轮实现）。
- **权限**：项目按 user_id 隔离，接口层校验归属，不信任前端传的 id。

---

## 目录

```
TestAtlas/
├─ server/                     Spring Boot
│  └─ src/main/java/com/testatlas/
│     ├─ auth/                 登录、JWT
│     ├─ catalog/              分类、测试项、向导
│     ├─ project/              项目档案、记录、相似推荐
│     ├─ common/               统一返回、异常、traceId
│     └─ config/               拦截器、CORS
├─ web/                        React + TS
│  └─ src/
│     ├─ pages/                登录、知识库、向导、项目档案
│     ├─ api/                  请求封装
│     └─ styles/
└─ docs/                       截图
```
