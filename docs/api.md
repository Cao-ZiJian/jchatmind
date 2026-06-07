# API Reference

Base URL: `http://localhost:8080`

## Health

`GET /health`

## Agents

`GET /api/agents`

`POST /api/agents`

```json
{
  "name": "Demo Agent",
  "description": "Assistant for local demo",
  "systemPrompt": "Answer with concise reasoning.",
  "model": "deepseek-chat",
  "allowedTools": ["knowledge_search"],
  "allowedKbs": ["<knowledgeBaseId>"],
  "chatOptions": {
    "messageLength": 20
  }
}
```

`PATCH /api/agents/{agentId}`

`DELETE /api/agents/{agentId}`

## Knowledge Bases

`GET /api/knowledge-bases`

`POST /api/knowledge-bases`

```json
{
  "name": "Demo KB",
  "description": "Markdown documents for interview demo"
}
```

## Documents

`GET /api/documents`

`GET /api/documents/kb/{kbId}`

`POST /api/documents/upload`

Multipart form fields:

- `kbId`: knowledge base UUID
- `file`: `.md` or `.markdown` file

## Chat Sessions

`POST /api/chat-sessions`

```json
{
  "agentId": "<agentId>",
  "title": "Demo Session"
}
```

## Chat Messages

`GET /api/chat-messages/session/{sessionId}`

`POST /api/chat-messages`

```json
{
  "agentId": "<agentId>",
  "sessionId": "<sessionId>",
  "role": "user",
  "content": "Summarize the uploaded document.",
  "metadata": {}
}
```

## SSE

`GET /sse/connect/{chatSessionId}`

The server emits `init` and `message` events.
