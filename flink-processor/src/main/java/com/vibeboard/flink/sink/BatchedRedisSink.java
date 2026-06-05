package com.vibeboard.flink.sink;

import com.vibeboard.common.redis.RedisKeys;
import com.vibeboard.flink.model.LeaderboardUpdate;
import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.ScriptOutputType;
import io.lettuce.core.cluster.RedisClusterClient;
import io.lettuce.core.cluster.api.sync.RedisAdvancedClusterCommands;
import io.lettuce.core.api.sync.RedisCommands;
import org.apache.flink.configuration.Configuration;
import org.apache.flink.streaming.api.functions.sink.RichSinkFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class BatchedRedisSink extends RichSinkFunction<LeaderboardUpdate> {

    private static final Logger LOG = LoggerFactory.getLogger(BatchedRedisSink.class);

    private static final String ZADD_GT_SCRIPT = """
            local key = KEYS[1]
            local member = ARGV[1]
            local score = tonumber(ARGV[2])
            return redis.call('ZADD', key, 'GT', score, member)
            """;

    private final String redisUri;
    private final boolean clusterEnabled;
    private final String clusterNodes;
    private final long flushIntervalMs;
    private final int maxBatchSize;

    private transient List<LeaderboardUpdate> buffer;
    private transient ScheduledExecutorService scheduler;
    private transient Object client;
    private transient boolean useCluster;
    private transient RedisCommands<String, String> standaloneCommands;
    private transient RedisAdvancedClusterCommands<String, String> clusterCommands;

    public BatchedRedisSink(String redisUri, boolean clusterEnabled, String clusterNodes,
                            long flushIntervalMs, int maxBatchSize) {
        this.redisUri = redisUri;
        this.clusterEnabled = clusterEnabled;
        this.clusterNodes = clusterNodes;
        this.flushIntervalMs = flushIntervalMs;
        this.maxBatchSize = maxBatchSize;
    }

    @Override
    public void open(Configuration parameters) {
        buffer = new ArrayList<>();
        if (clusterEnabled && clusterNodes != null && !clusterNodes.isBlank()) {
            List<RedisURI> uris = java.util.Arrays.stream(clusterNodes.split(","))
                    .map(String::trim)
                    .map(RedisURI::create)
                    .toList();
            RedisClusterClient clusterClient = RedisClusterClient.create(uris);
            client = clusterClient;
            useCluster = true;
            clusterCommands = clusterClient.connect().sync();
        } else {
            RedisClient standaloneClient = RedisClient.create(RedisURI.create(redisUri));
            client = standaloneClient;
            standaloneCommands = standaloneClient.connect().sync();
            useCluster = false;
        }
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "redis-sink-flush");
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(this::flushSafely, flushIntervalMs, flushIntervalMs, TimeUnit.MILLISECONDS);
    }

    @Override
    public void invoke(LeaderboardUpdate value, RichSinkFunction.Context context) {
        synchronized (buffer) {
            buffer.add(value);
            if (buffer.size() >= maxBatchSize) {
                flushBuffer();
            }
        }
    }

    @Override
    public void close() {
        flushSafely();
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
        if (client instanceof RedisClusterClient clusterClient) {
            clusterClient.shutdown();
        } else if (client instanceof RedisClient redisClient) {
            redisClient.shutdown();
        }
    }

    private void flushSafely() {
        try {
            synchronized (buffer) {
                flushBuffer();
            }
        } catch (Exception e) {
            LOG.error("Redis sink flush failed", e);
        }
    }

    private void flushBuffer() {
        if (buffer.isEmpty()) {
            return;
        }
        List<LeaderboardUpdate> batch = new ArrayList<>(buffer);
        buffer.clear();
        for (LeaderboardUpdate update : batch) {
            writeUpdate(update);
        }
    }

    private void writeUpdate(LeaderboardUpdate update) {
        String zsetKey = RedisKeys.leaderboardZset(update.gameId());
        if (useCluster) {
            clusterCommands.eval(ZADD_GT_SCRIPT, ScriptOutputType.INTEGER,
                    new String[]{zsetKey}, update.userId(), String.valueOf(update.score()));
            maybeWriteMetadata(update);
        } else {
            standaloneCommands.eval(ZADD_GT_SCRIPT, ScriptOutputType.INTEGER,
                    new String[]{zsetKey}, update.userId(), String.valueOf(update.score()));
            maybeWriteMetadata(update);
        }
    }

    private void maybeWriteMetadata(LeaderboardUpdate update) {
        if (update.displayName() == null || update.displayName().isBlank()) {
            return;
        }
        String hashKey = RedisKeys.playerHash(update.gameId(), update.userId());
        Map<String, String> fields = new HashMap<>();
        fields.put("displayName", update.displayName());
        fields.put("updatedAt",
                update.updatedAt() == null ? Instant.now().toString() : update.updatedAt().toString());
        if (useCluster) {
            clusterCommands.hset(hashKey, fields);
        } else {
            standaloneCommands.hset(hashKey, fields);
        }
    }
}