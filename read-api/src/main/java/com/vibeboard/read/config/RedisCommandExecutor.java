package com.vibeboard.read.config;

import io.lettuce.core.ScoredValue;
import io.lettuce.core.cluster.api.sync.RedisAdvancedClusterCommands;
import io.lettuce.core.api.sync.RedisCommands;

import java.util.List;
import java.util.Map;

public sealed interface RedisCommandExecutor {

    Long zcard(String key);

    List<ScoredValue<String>> zrevrangeWithScores(String key, long start, long stop);

    Long zrevrank(String key, String member);

    Map<String, String> hgetall(String key);

    record Standalone(RedisCommands<String, String> commands) implements RedisCommandExecutor {
        @Override
        public Long zcard(String key) {
            return commands.zcard(key);
        }

        @Override
        public List<ScoredValue<String>> zrevrangeWithScores(String key, long start, long stop) {
            return commands.zrevrangeWithScores(key, start, stop);
        }

        @Override
        public Long zrevrank(String key, String member) {
            return commands.zrevrank(key, member);
        }

        @Override
        public Map<String, String> hgetall(String key) {
            return commands.hgetall(key);
        }
    }

    record Cluster(RedisAdvancedClusterCommands<String, String> commands) implements RedisCommandExecutor {
        @Override
        public Long zcard(String key) {
            return commands.zcard(key);
        }

        @Override
        public List<ScoredValue<String>> zrevrangeWithScores(String key, long start, long stop) {
            return commands.zrevrangeWithScores(key, start, stop);
        }

        @Override
        public Long zrevrank(String key, String member) {
            return commands.zrevrank(key, member);
        }

        @Override
        public Map<String, String> hgetall(String key) {
            return commands.hgetall(key);
        }
    }
}
