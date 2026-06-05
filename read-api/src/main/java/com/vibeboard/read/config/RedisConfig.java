package com.vibeboard.read.config;

import io.lettuce.core.ReadFrom;
import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.cluster.ClusterClientOptions;
import io.lettuce.core.cluster.ClusterTopologyRefreshOptions;
import io.lettuce.core.cluster.RedisClusterClient;
import io.lettuce.core.cluster.api.StatefulRedisClusterConnection;
import io.lettuce.core.cluster.api.sync.RedisAdvancedClusterCommands;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.api.sync.RedisCommands;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

@Configuration
@EnableConfigurationProperties(VibeboardRedisProperties.class)
public class RedisConfig {

    @Bean
    public RedisResources redisResources(VibeboardRedisProperties properties) {
        if (properties.clusterEnabled()) {
            List<RedisURI> nodes = parseClusterNodes(properties);
            RedisClusterClient clusterClient = RedisClusterClient.create(nodes);
            clusterClient.setOptions(ClusterClientOptions.builder()
                    .topologyRefreshOptions(ClusterTopologyRefreshOptions.builder()
                            .enablePeriodicRefresh(Duration.ofMinutes(5))
                            .build())
                    .build());
            StatefulRedisClusterConnection<String, String> connection = clusterClient.connect();
            connection.setReadFrom(ReadFrom.REPLICA_PREFERRED);
            RedisAdvancedClusterCommands<String, String> commands = connection.sync();
            return new RedisResources((Object)clusterClient, connection, null, new RedisCommandExecutor.Cluster(commands));
        }

        RedisClient client = RedisClient.create(RedisURI.create(properties.uri()));
        StatefulRedisConnection<String, String> connection = client.connect();
        RedisCommands<String, String> commands = connection.sync();
        return new RedisResources((Object)client, null, connection, new RedisCommandExecutor.Standalone(commands));
    }

    @Bean
    public RedisCommandExecutor redisCommandExecutor(RedisResources resources) {
        return resources.executor();
    }

    private static List<RedisURI> parseClusterNodes(VibeboardRedisProperties properties) {
        String nodes = properties.clusterNodes();
        if (nodes == null || nodes.isBlank()) {
            throw new IllegalStateException("REDIS_CLUSTER_NODES required when cluster is enabled");
        }
        return Arrays.stream(nodes.split(","))
                .map(String::trim)
                .map(RedisURI::create)
                .toList();
    }

    public record RedisResources(
            Object client,
            StatefulRedisClusterConnection<String, String> clusterConnection,
            StatefulRedisConnection<String, String> standaloneConnection,
            RedisCommandExecutor executor) {

        @PreDestroy
        public void shutdown() {
            if (clusterConnection != null) {
                clusterConnection.close();
            }
            if (standaloneConnection != null) {
                standaloneConnection.close();
            }
            if (client instanceof RedisClusterClient clusterClient) {
                clusterClient.shutdown();
            } else if (client instanceof RedisClient redisClient) {
                redisClient.shutdown();
            }
        }
    }
}
