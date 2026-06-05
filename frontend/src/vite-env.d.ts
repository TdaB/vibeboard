/// <reference types="vite/client" />

interface ImportMetaEnv {
  readonly VITE_INGEST_GRAPHQL_URL?: string;
  readonly VITE_READ_GRAPHQL_URL?: string;
}

interface ImportMeta {
  readonly env: ImportMetaEnv;
}
