# Demo Script

## Local Startup

1. Copy environment variables:

```bash
cp .env.example .env
```

2. Start PostgreSQL with pgvector:

```bash
docker compose up -d
```

3. Start the backend:

```bash
mvn -DskipTests package
mvn spring-boot:run
```

4. Start the UI:

```bash
cd ui
npm install
npm run dev
```

Open `http://localhost:5173`.

## Interview Flow

1. Create or select an Agent and KnowledgeBase from the backend API.
2. Paste `AgentId` and `KnowledgeBaseId` into the UI.
3. Upload a Markdown document.
4. Ask a question related to the uploaded document.
5. Show the message area and the SSE event stream.
6. Explain where tool calls, tool results, final answers, and errors appear.

## Talking Points

- Agent Loop keeps tool execution explicit instead of relying on hidden automatic execution.
- RAG ingestion parses Markdown, stores chunks, embeds them, and retrieves similar chunks through pgvector.
- SSE lets the frontend observe long-running agent progress without polling.
- Request validation and global exception handling keep API failures predictable.
