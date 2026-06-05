const ingestDefault =
  import.meta.env.DEV ? "/graphql/ingest" : import.meta.env.VITE_INGEST_GRAPHQL_URL;
const readDefault =
  import.meta.env.DEV ? "/graphql/read" : import.meta.env.VITE_READ_GRAPHQL_URL;

export const INGEST_GRAPHQL_URL =
  import.meta.env.VITE_INGEST_GRAPHQL_URL ?? ingestDefault ?? "http://localhost:8080/graphql";

export const READ_GRAPHQL_URL =
  import.meta.env.VITE_READ_GRAPHQL_URL ?? readDefault ?? "http://localhost:8082/graphql";

export const POLL_INTERVAL_MS = 3000;

export const PRESET_GAMES = ["Elden Ring", "Hollow Knight", "The Talos Principle", "Counterstrike 2"];
