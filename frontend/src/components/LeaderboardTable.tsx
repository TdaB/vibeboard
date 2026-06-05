import { useEffect } from "react";
import { useQuery } from "@apollo/client";
import { POLL_INTERVAL_MS } from "../config";
import { LEADERBOARD } from "../graphql/read";

type Props = {
  gameId: string;
  refreshKey: number;
};

export function LeaderboardTable({ gameId, refreshKey }: Props) {
  const { data, loading, error, refetch } = useQuery(LEADERBOARD, {
    variables: { gameId, limit: 50, offset: 0 },
    pollInterval: POLL_INTERVAL_MS,
  });

  useEffect(() => {
    refetch();
  }, [refreshKey, gameId, refetch]);

  const board = data?.leaderboard;

  return (
    <section className="card">
      <h2>Leaderboard — {gameId}</h2>
      {loading && !board && <p>Loading…</p>}
      {error && <p className="err">{error.message}</p>}
      {board && (
        <>
          <p className="meta">({board.totalPlayers} players)</p>
          <table>
            <thead>
              <tr>
                <th>Rank</th>
                <th>User</th>
                <th>Score</th>
                <th>Name</th>
              </tr>
            </thead>
            <tbody>
              {board.entries.map((entry: any) => (
                <tr key={entry.userId}>
                  <td>{entry.rank}</td>
                  <td>{entry.userId}</td>
                  <td>{entry.score}</td>
                  <td>{entry.displayName ?? "—"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </>
      )}
    </section>
  );
}
