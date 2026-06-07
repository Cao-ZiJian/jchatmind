# Architecture

## Modules

- `controller`: REST and SSE entrypoints.
- `service`: workflows for agents, documents, RAG, storage, and SSE.
- `agent`: Agent Loop runtime and Spring AI tool callback wiring.
- `mapper`: MyBatis persistence layer.
- `model`: request, response, DTO, VO, and entity objects.
- `ui`: minimal interview demo frontend.

## Agent Loop

```mermaid
flowchart TD
    A["User message"] --> B["Persist user chat_message"]
    B --> C["Load Agent config"]
    C --> D["Load recent session memory"]
    D --> E["Build tool callbacks from tool instances"]
    E --> F["Think with ChatClient"]
    F --> G{"Tool calls?"}
    G -- "yes" --> H["Execute tools with ToolCallingManager"]
    H --> I["Persist tool_result"]
    I --> J["Push SSE message"]
    J --> F
    G -- "no" --> K["Persist final_answer"]
    K --> L["Push SSE message"]
```

## RAG

```mermaid
flowchart TD
    A["Upload Markdown"] --> B["Validate extension and size"]
    B --> C["Save file"]
    C --> D["Create document record"]
    D --> E["Parse Markdown sections"]
    E --> F["Call embedding service"]
    F --> G["Insert chunk_bge_m3 with vector"]
    H["User asks question"] --> I["Embed query"]
    I --> J["pgvector similarity search"]
    J --> K["Return context to Agent"]
```

## SSE

```mermaid
flowchart TD
    A["Browser opens /sse/connect/{sessionId}"] --> B["SseService stores emitter"]
    B --> C["Agent Loop creates assistant/tool message"]
    C --> D["SseService sends message event"]
    D --> E["UI classifies tool_call/tool_result/final_answer/error"]
    F["Client disconnects"] --> G["Emitter removed on completion timeout or error"]
```

## Database

PostgreSQL stores operational records. `pgvector` stores BGE-M3 embeddings in `chunk_bge_m3.embedding`.

```sql
ORDER BY embedding <-> :queryEmbedding::vector
LIMIT :limit
```

For larger data volumes, add the commented `ivfflat` or `hnsw` index in `schema.sql` after enough rows have been inserted.
