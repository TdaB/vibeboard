package com.vibeboard.flink;

import com.vibeboard.common.json.ScoreEventJson;
import com.vibeboard.common.model.ScoreEvent;
import com.vibeboard.flink.model.LeaderboardUpdate;
import com.vibeboard.flink.sink.BatchedRedisSink;
import org.apache.flink.api.common.eventtime.WatermarkStrategy;
import org.apache.flink.api.common.serialization.SimpleStringSchema;
import org.apache.flink.api.java.tuple.Tuple2;
import org.apache.flink.connector.kafka.source.KafkaSource;
import org.apache.flink.connector.kafka.source.enumerator.initializer.OffsetsInitializer;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;

public class HighScoreLeaderboardJob {

    public static void main(String[] args) throws Exception {
        String kafkaBootstrap = env("KAFKA_BOOTSTRAP", "localhost:9092");
        String topic = env("KAFKA_SCORE_TOPIC", "game.score.events");
        String groupId = env("FLINK_CONSUMER_GROUP", "flink-leaderboard");
        String redisUri = env("REDIS_URI", "redis://localhost:6379");
        boolean redisCluster = Boolean.parseBoolean(env("REDIS_CLUSTER_ENABLED", "false"));
        String redisClusterNodes = env("REDIS_CLUSTER_NODES", "");
        long flushMs = Long.parseLong(env("REDIS_SINK_FLUSH_MS", "100"));
        int maxBatch = Integer.parseInt(env("REDIS_SINK_MAX_BATCH", "200"));
        String offsetMode = env("KAFKA_OFFSET_MODE", "latest");

        StreamExecutionEnvironment executionEnvironment = StreamExecutionEnvironment.getExecutionEnvironment();
        executionEnvironment.enableCheckpointing(60_000);

        OffsetsInitializer offsets = "earliest".equalsIgnoreCase(offsetMode)
                ? OffsetsInitializer.earliest()
                : OffsetsInitializer.latest();

        KafkaSource<String> kafkaSource = KafkaSource.<String>builder()
                .setBootstrapServers(kafkaBootstrap)
                .setTopics(topic)
                .setGroupId(groupId)
                .setStartingOffsets(offsets)
                .setValueOnlyDeserializer(new SimpleStringSchema())
                .build();

        DataStream<ScoreEvent> events = executionEnvironment
                .fromSource(kafkaSource, WatermarkStrategy.noWatermarks(), "score-events")
                .map(ScoreEventJson::fromJson)
                .name("parse-json");

        DataStream<LeaderboardUpdate> updates = events
                .keyBy(new org.apache.flink.api.java.functions.KeySelector<ScoreEvent, Tuple2<String, String>>() {
                    @Override
                    public Tuple2<String, String> getKey(ScoreEvent event) {
                        return Tuple2.of(event.gameId(), event.userId());
                    }
                })
                .process(new MaxScoreFunction())
                .name("max-score");

        updates
            .addSink(new BatchedRedisSink(redisUri, redisCluster, redisClusterNodes, flushMs, maxBatch))
            .name("redis-sink");

        executionEnvironment.execute("HighScoreLeaderboardJob");
    }

    private static String env(String key, String defaultValue) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
