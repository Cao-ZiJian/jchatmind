CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS agent (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name varchar(128) NOT NULL,
    description text,
    system_prompt text NOT NULL,
    model varchar(64) NOT NULL,
    allowed_tools jsonb NOT NULL DEFAULT '[]'::jsonb,
    allowed_kbs jsonb NOT NULL DEFAULT '[]'::jsonb,
    chat_options jsonb NOT NULL DEFAULT '{}'::jsonb,
    created_at timestamp NOT NULL DEFAULT now(),
    updated_at timestamp NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS knowledge_base (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name varchar(128) NOT NULL,
    description text,
    metadata jsonb,
    created_at timestamp NOT NULL DEFAULT now(),
    updated_at timestamp NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS document (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    kb_id uuid NOT NULL REFERENCES knowledge_base(id) ON DELETE CASCADE,
    filename varchar(255) NOT NULL,
    filetype varchar(32) NOT NULL,
    size bigint NOT NULL DEFAULT 0,
    metadata jsonb,
    created_at timestamp NOT NULL DEFAULT now(),
    updated_at timestamp NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS chunk_bge_m3 (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    kb_id uuid NOT NULL REFERENCES knowledge_base(id) ON DELETE CASCADE,
    doc_id uuid NOT NULL REFERENCES document(id) ON DELETE CASCADE,
    content text NOT NULL,
    metadata jsonb,
    embedding vector(1024) NOT NULL,
    created_at timestamp NOT NULL DEFAULT now(),
    updated_at timestamp NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS chat_session (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    agent_id uuid NOT NULL REFERENCES agent(id) ON DELETE CASCADE,
    title varchar(255) NOT NULL,
    metadata jsonb,
    created_at timestamp NOT NULL DEFAULT now(),
    updated_at timestamp NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS chat_message (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id uuid NOT NULL REFERENCES chat_session(id) ON DELETE CASCADE,
    role varchar(32) NOT NULL,
    content text NOT NULL,
    metadata jsonb,
    created_at timestamp NOT NULL DEFAULT now(),
    updated_at timestamp NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_document_kb_id ON document(kb_id);
CREATE INDEX IF NOT EXISTS idx_chunk_bge_m3_kb_id ON chunk_bge_m3(kb_id);
CREATE INDEX IF NOT EXISTS idx_chunk_bge_m3_doc_id ON chunk_bge_m3(doc_id);
CREATE INDEX IF NOT EXISTS idx_chat_session_agent_id ON chat_session(agent_id);
CREATE INDEX IF NOT EXISTS idx_chat_message_session_id ON chat_message(session_id);
CREATE INDEX IF NOT EXISTS idx_chat_message_session_created_at ON chat_message(session_id, created_at);

-- pgvector retrieval used by ChunkBgeM3Mapper.similaritySearch:
-- SELECT * FROM chunk_bge_m3
-- WHERE kb_id = CAST(:kbId AS uuid)
-- ORDER BY embedding <-> :queryEmbedding::vector
-- LIMIT :limit;
--
-- For larger datasets, create one of the following after loading enough rows:
-- CREATE INDEX idx_chunk_bge_m3_embedding_ivfflat ON chunk_bge_m3 USING ivfflat (embedding vector_l2_ops) WITH (lists = 100);
-- CREATE INDEX idx_chunk_bge_m3_embedding_hnsw ON chunk_bge_m3 USING hnsw (embedding vector_l2_ops);
