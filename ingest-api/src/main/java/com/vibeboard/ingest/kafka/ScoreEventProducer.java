package com.vibeboard.ingest.kafka;

import com.vibeboard.common.json.ScoreEventJson;
import com.vibeboard.common.model.ScoreEvent;
import com.vibeboard.ingest.config.VibeboardKafkaProperties;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class ScoreEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final VibeboardKafkaProperties properties;
    private final MeterRegistry meterRegistry;

    public ScoreEventProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            VibeboardKafkaProperties properties,
            MeterRegistry meterRegistry) {
        this.kafkaTemplate = kafkaTemplate;
        this.properties = properties;
        this.meterRegistry = meterRegistry;
    }

    public CompletableFuture<SendResult<String, String>> publish(ScoreEvent event) {
        String key = partitionKey(event.gameId(), event.userId());
        return kafkaTemplate.send(properties.topic(), key, ScoreEventJson.toJson(event))
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        meterRegistry.counter("scores.rejected").increment();
                    } else {
                        meterRegistry.counter("scores.submitted").increment();
                    }
                });
    }

    public static String partitionKey(String gameId, String userId) {
        return gameId + ":" + userId;
    }
}
