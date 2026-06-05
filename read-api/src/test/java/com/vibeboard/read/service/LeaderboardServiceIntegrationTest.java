package com.vibeboard.read.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.redis.testcontainers.RedisContainer;
import com.vibeboard.common.redis.RedisKeys;
import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.api.sync.RedisCommands;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
@SpringBootTest
class LeaderboardServiceIntegrationTest {

    @Container
    static RedisContainer redis = new RedisContainer(RedisContainer.DEFAULT_IMAGE_NAME);

    @DynamicPropertySource
    static void redisProperties(DynamicPropertyRegistry registry) {
        registry.add("vibeboard.redis.uri", () -> "redis://" + redis.getHost() + ":" + redis.getFirstMappedPort());
        registry.add("vibeboard.redis.cluster-enabled", () -> "false");
    }

    @Autowired
    private LeaderboardService leaderboardService;

    @BeforeEach
    void seed() {
        RedisClient client = RedisClient.create(RedisURI.create(
                "redis://" + redis.getHost() + ":" + redis.getFirstMappedPort()));
        RedisCommands<String, String> commands = client.connect().sync();
        String gameId = "game-1";
        commands.del(RedisKeys.leaderboardZset(gameId));
        commands.zadd(RedisKeys.leaderboardZset(gameId), 100, "u1");
        commands.zadd(RedisKeys.leaderboardZset(gameId), 200, "u2");
        commands.hset(RedisKeys.playerHash(gameId, "u2"), "displayName", "Bob");
        client.shutdown();
    }

    @Test
    void returnsRankedLeaderboard() {
        var board = leaderboardService.leaderboard("game-1", 10, 0);
        assertEquals(2, board.totalPlayers());
        assertEquals(2, board.entries().size());
        assertEquals("u2", board.entries().get(0).userId());
        assertEquals(1, board.entries().get(0).rank());
        assertEquals("Bob", board.entries().get(0).displayName());
    }

    @Test
    void returnsPlayerRank() {
        var rank = leaderboardService.playerRank("game-1", "u1");
        assertNotNull(rank);
        assertEquals(2, rank.rank());
        assertEquals(100, rank.score());
    }
}
