package com.vibeboard.ingest.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "vibeboard.kafka")
public record VibeboardKafkaProperties(String topic) {}
