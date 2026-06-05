package com.vibeboard.read.service;

import com.vibeboard.common.redis.RedisKeys;
import com.vibeboard.read.config.RedisCommandExecutor;
import com.vibeboard.read.service.LeaderboardModels.Leaderboard;
import com.vibeboard.read.service.LeaderboardModels.LeaderboardEntry;
import com.vibeboard.read.service.LeaderboardModels.PlayerRank;
import io.lettuce.core.ScoredValue;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class LeaderboardService {

    private final RedisCommandExecutor redis;
    private final MeterRegistry meterRegistry;

    public LeaderboardService(RedisCommandExecutor redis, MeterRegistry meterRegistry) {
        this.redis = redis;
        this.meterRegistry = meterRegistry;
    }

    @Cacheable(cacheNames = "leaderboard", key = "#gameId + ':' + #limit + ':' + #offset", sync = true)
    public Leaderboard leaderboard(String gameId, int limit, int offset) {
        meterRegistry.counter("leaderboard.requests").increment();
        String zsetKey = RedisKeys.leaderboardZset(gameId);
        Long total = redis.zcard(zsetKey);
        int totalPlayers = total == null ? 0 : total.intValue();

        long start = offset;
        long stop = offset + Math.max(limit, 1) - 1L;
        List<ScoredValue<String>> values = redis.zrevrangeWithScores(zsetKey, start, stop);

        List<LeaderboardEntry> entries = new ArrayList<>();
        int rank = offset + 1;
        for (ScoredValue<String> value : values) {
            String userId = value.getValue();
            int score = (int) Math.round(value.getScore());
            String displayName = loadDisplayName(gameId, userId);
            entries.add(new LeaderboardEntry(rank++, userId, score, displayName));
        }
        return new Leaderboard(gameId, entries, totalPlayers);
    }

    @Cacheable(cacheNames = "playerRank", key = "#gameId + ':' + #userId", sync = true)
    public PlayerRank playerRank(String gameId, String userId) {
        meterRegistry.counter("leaderboard.requests").increment();
        String zsetKey = RedisKeys.leaderboardZset(gameId);
        Long revRank = redis.zrevrank(zsetKey, userId);
        if (revRank == null) {
            return null;
        }
        List<ScoredValue<String>> score = redis.zrevrangeWithScores(zsetKey, revRank, revRank);
        int playerScore = score.isEmpty() ? 0 : (int) Math.round(score.get(0).getScore());
        return new PlayerRank(
                gameId,
                userId,
                (int) (revRank + 1),
                playerScore,
                loadDisplayName(gameId, userId));
    }

    private String loadDisplayName(String gameId, String userId) {
        Map<String, String> hash = redis.hgetall(RedisKeys.playerHash(gameId, userId));
        return hash.getOrDefault("displayName", null);
    }
}
