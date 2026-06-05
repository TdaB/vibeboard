package com.vibeboard.read.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "vibeboard.redis")
public record VibeboardRedisProperties(String uri, boolean clusterEnabled, String clusterNodes) {}
