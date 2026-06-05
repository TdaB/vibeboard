import { useMemo, useState } from "react";
import { ApolloClient, ApolloProvider, HttpLink, InMemoryCache } from "@apollo/client";
import { INGEST_GRAPHQL_URL, PRESET_GAMES, READ_GRAPHQL_URL } from "./config";
import { GamePicker } from "./components/GamePicker";
import { SubmitScoreForm } from "./components/SubmitScoreForm";
import { LeaderboardTable } from "./components/LeaderboardTable";

export function App() {
  const [gameId, setGameId] = useState(PRESET_GAMES[0]);
  const [refreshKey, setRefreshKey] = useState(0);

  const ingestClient = useMemo(
    () =>
      new ApolloClient({
        link: new HttpLink({ uri: INGEST_GRAPHQL_URL }),
        cache: new InMemoryCache(),
      }),
    []
  );

  const readClient = useMemo(
    () =>
      new ApolloClient({
        link: new HttpLink({ uri: READ_GRAPHQL_URL }),
        cache: new InMemoryCache(),
      }),
    []
  );

  return (
    <main className="layout">
      <header>
        <h1>Vibeboard</h1>
        <p>A live leaderboard with vibes.</p>
      </header>

      <GamePicker gameId={gameId} onChange={setGameId} />

      <ApolloProvider client={ingestClient}>
        <SubmitScoreForm
          gameId={gameId}
          onSubmitted={() => setRefreshKey((k) => k + 1)}
        />
      </ApolloProvider>

      <ApolloProvider client={readClient}>
        <LeaderboardTable gameId={gameId} refreshKey={refreshKey} />
      </ApolloProvider>
    </main>
  );
}
