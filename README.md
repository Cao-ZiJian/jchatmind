# JChatMind

JChatMind 是一个基于 Spring Boot 3、Spring AI、PostgreSQL/pgvector 和 SSE 实现的智能体知识库问答系统。

系统提供 Agent 配置、会话管理、消息持久化、工具调用、Markdown 知识库上传、向量检索和 SSE 实时推送能力。前端位于 `ui/` 目录，提供一个基于 Vue 3 的本地控制台，用于管理 Agent、维护知识库并进行聊天联调。

## 项目简介

JChatMind 的核心流程是：用户发送消息后，后端将消息写入会话记录，加载 Agent 配置、最近上下文、可用工具和知识库信息，再通过 Spring AI 调用大模型完成回复生成。工具调用和最终回复会持久化到数据库，并通过 SSE 推送到前端。

知识库部分以 Markdown 文件作为输入，后端解析文档内容后调用 embedding 服务生成向量，并写入 PostgreSQL/pgvector。查询时根据问题向量检索相关片段，为 Agent 回复提供上下文。

## 技术栈

后端：

- Java 17
- Spring Boot 3
- Spring AI
- MyBatis
- PostgreSQL 16
- pgvector
- SSE
- Lombok

前端：

- Vue 3
- Vite
- TypeScript
- Element Plus
- axios
- EventSource

基础设施：

- Docker Compose
- PostgreSQL + pgvector

## 核心功能

- Agent 管理：维护 Agent 名称、描述、系统提示词、模型、可用工具、可访问知识库和对话参数。
- 工具列表：提供后端可选工具列表，用于 Agent 配置。
- 会话管理：按 Agent 创建和查询会话，维护会话内消息。
- 消息管理：持久化 user、assistant、system、tool 等不同角色消息。
- Tool Calling：通过 Spring AI 工具调用机制执行后端工具，并保存工具结果。
- 知识库管理：创建知识库，上传 Markdown 文档，查询知识库下的文档。
- RAG 检索：解析 Markdown、生成 embedding、写入 pgvector，并在问答时检索相关上下文。
- SSE 推送：后端生成 assistant 消息或 tool 消息后，通过 SSE 推送到前端。
- 前端控制台：支持 Agent 管理、知识库维护、Markdown 上传、会话创建和聊天。

## 项目结构

```text
.
|-- src/main/java/com/kama/jchatmind
|   |-- agent              # Agent 运行时与工具调用流程
|   |-- controller         # REST 与 SSE 接口
|   |-- converter          # DTO / VO / Entity 转换
|   |-- exception          # 业务异常与统一异常处理
|   |-- mapper             # MyBatis Mapper
|   |-- message            # SSE 消息结构
|   |-- model              # entity、dto、request、response、vo
|   `-- service            # 业务服务
|-- src/main/resources
|   |-- application.yaml   # 应用配置
|   `-- mapper             # MyBatis XML
|-- ui                     # Vue 前端控制台
|-- docs                   # 项目文档
|-- schema.sql             # 数据库初始化脚本
|-- docker-compose.yml     # 本地 PostgreSQL/pgvector
|-- .env.example           # 环境变量示例
`-- pom.xml
```

## 环境变量说明

复制 `.env.example` 后按本地环境填写：

```bash
cp .env.example .env
```

常用变量如下：

| 变量 | 说明 |
| --- | --- |
| `DB_URL` | PostgreSQL JDBC 地址 |
| `DB_USERNAME` | 数据库用户名 |
| `DB_PASSWORD` | 数据库密码 |
| `DEEPSEEK_API_KEY` | DeepSeek API Key |
| `DEEPSEEK_BASE_URL` | DeepSeek API 地址 |
| `DEEPSEEK_MODEL` | DeepSeek 模型名称 |
| `ZHIPUAI_API_KEY` | 智谱 API Key |
| `ZHIPUAI_BASE_URL` | 智谱 API 地址 |
| `ZHIPUAI_MODEL` | 智谱模型名称 |
| `MAIL_HOST` | 邮件服务地址 |
| `MAIL_PORT` | 邮件服务端口 |
| `MAIL_USERNAME` | 邮件用户名 |
| `MAIL_PASSWORD` | 邮件密码 |
| `DOCUMENT_STORAGE_BASE_PATH` | 文档本地保存目录 |
| `EMBEDDING_BASE_URL` | embedding 服务地址 |
| `EMBEDDING_MODEL` | embedding 模型名称 |
| `VITE_API_BASE_URL` | 前端 REST API 地址 |
| `VITE_SSE_BASE_URL` | 前端 SSE 地址 |

前端开发环境默认配置：

```text
VITE_API_BASE_URL=http://localhost:8080
VITE_SSE_BASE_URL=http://localhost:8080
```

## 本地启动步骤

启动数据库：

```bash
docker compose up -d
```

构建后端：

```bash
mvn -DskipTests package
```

启动后端：

```bash
mvn spring-boot:run
```

启动前端：

```bash
cd ui
npm install
npm run dev
```

## 数据库初始化说明

本地数据库由 `docker-compose.yml` 启动 PostgreSQL + pgvector。容器首次启动时会执行根目录下的 [schema.sql](schema.sql)。

初始化内容包括：

- `CREATE EXTENSION IF NOT EXISTS vector`
- `agent`
- `knowledge_base`
- `document`
- `chunk_bge_m3`
- `chat_session`
- `chat_message`
- uuid 主键
- jsonb 字段
- vector embedding 字段
- `session_id`、`kb_id`、`document_id` 相关索引
- pgvector 检索 SQL
- `ivfflat` / `hnsw` 向量索引说明

## 前后端访问地址

后端服务：

```text
http://localhost:8080
```

健康检查：

```bash
curl http://localhost:8080/health
```

前端控制台：

```text
http://localhost:5173
```

SSE 连接地址：

```text
http://localhost:8080/sse/connect/{chatSessionId}
```

## 接口模块概览

Agent：

- `GET /api/agents`
- `POST /api/agents`
- `PATCH /api/agents/{agentId}`
- `DELETE /api/agents/{agentId}`

Tool：

- `GET /api/tools`

KnowledgeBase：

- `GET /api/knowledge-bases`
- `POST /api/knowledge-bases`
- `DELETE /api/knowledge-bases/{knowledgeBaseId}`

Document：

- `GET /api/documents`
- `GET /api/documents/kb/{kbId}`
- `POST /api/documents`
- `POST /api/documents/upload`
- `DELETE /api/documents/{documentId}`
- `PATCH /api/documents/{documentId}`

ChatSession：

- `GET /api/chat-sessions`
- `GET /api/chat-sessions/{chatSessionId}`
- `GET /api/chat-sessions/agent/{agentId}`
- `POST /api/chat-sessions`
- `DELETE /api/chat-sessions/{chatSessionId}`
- `PATCH /api/chat-sessions/{chatSessionId}`

ChatMessage：

- `GET /api/chat-messages/session/{sessionId}`
- `POST /api/chat-messages`
- `DELETE /api/chat-messages/{chatMessageId}`
- `PATCH /api/chat-messages/{chatMessageId}`

SSE：

- `GET /sse/connect/{chatSessionId}`

## 系统流程

Agent Loop：

```mermaid
flowchart TD
    A["用户发送消息"] --> B["写入 chat_message"]
    B --> C["加载 Agent 配置"]
    C --> D["加载最近上下文"]
    D --> E["解析可用工具和知识库"]
    E --> F["调用 ChatClient"]
    F --> G{"是否存在 tool_call"}
    G -- "是" --> H["执行工具"]
    H --> I["保存 tool_result"]
    I --> J["SSE 推送"]
    J --> F
    G -- "否" --> K["保存 assistant 回复"]
    K --> L["SSE 推送"]
```

RAG：

```mermaid
flowchart TD
    A["上传 Markdown"] --> B["校验文件"]
    B --> C["保存文件"]
    C --> D["写入 document 记录"]
    D --> E["解析 Markdown 内容"]
    E --> F["调用 embedding 服务"]
    F --> G["写入 chunk_bge_m3 向量"]
    H["用户提问"] --> I["生成 query embedding"]
    I --> J["pgvector 相似度检索"]
    J --> K["召回上下文供 Agent 使用"]
```
