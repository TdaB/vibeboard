#!/usr/bin/env bash
set -euo pipefail

INGEST_URL="${INGEST_URL:-http://localhost:8080/graphql}"
READ_URL="${READ_URL:-http://localhost:8082/graphql}"
GAME_ID="smoke-game-$(date +%s)"
USER_ID="smoke-player-1"

echo "Submitting score to ${INGEST_URL}..."
curl -sf "${INGEST_URL}" \
  -H 'Content-Type: application/json' \
  -d "{\"query\":\"mutation { submitScore(input: { gameId: \\\"${GAME_ID}\\\", userId: \\\"${USER_ID}\\\", score: 420, displayName: \\\"Smoke\\\" }) { accepted eventId } }\"}"

echo ""
echo "Waiting for pipeline..."
sleep 5

echo "Querying leaderboard from ${READ_URL}..."
for i in {1..12}; do
  RESPONSE=$(curl -sf "${READ_URL}" \
    -H 'Content-Type: application/json' \
    -d "{\"query\":\"{ leaderboard(gameId: \\\"${GAME_ID}\\\", limit: 10) { totalPlayers entries { userId score rank } } }\"}")
  if echo "${RESPONSE}" | grep -q '"userId":"'"${USER_ID}"'"'; then
    echo "Smoke E2E passed:"
    echo "${RESPONSE}"
    exit 0
  fi
  sleep 2
done

echo "Smoke E2E failed — player not on leaderboard yet"
echo "${RESPONSE:-empty}"
exit 1
