package com.vibeboard.common.redis;

public final class RedisKeys {

    private RedisKeys() {}

    /** Hash-tagged leaderboard ZSET for cluster slot co-location per game. */
    public static String leaderboardZset(String gameId) {
        return "{" + gameId + "}:leaderboard";
    }

    public static String playerHash(String gameId, String userId) {
        return "{" + gameId + "}:player:" + userId;
    }
}
