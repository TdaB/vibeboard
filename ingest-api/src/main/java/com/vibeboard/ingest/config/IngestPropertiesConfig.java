package com.vibeboard.ingest.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(VibeboardKafkaProperties.class)
public class IngestPropertiesConfig {}
