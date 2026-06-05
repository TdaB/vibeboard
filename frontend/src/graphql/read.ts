import { gql } from "@apollo/client";

export const LEADERBOARD = gql`
  query Leaderboard($gameId: ID!, $limit: Int, $offset: Int) {
    leaderboard(gameId: $gameId, limit: $limit, offset: $offset) {
      gameId
      totalPlayers
      entries {
        rank
        userId
        score
        displayName
      }
    }
  }
`;

export const PLAYER_RANK = gql`
  query PlayerRank($gameId: ID!, $userId: ID!) {
    playerRank(gameId: $gameId, userId: $userId) {
      gameId
      userId
      rank
      score
      displayName
    }
  }
`;
