package com.vibeboard.ingest.kafka;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.vibeboard.common.json.ScoreEventJson;
import com.vibeboard.common.model.ScoreEvent;
import com.vibeboard.ingest.config.VibeboardKafkaProperties;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.Properties;
import java.util.UUID;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@EmbeddedKafka(partitions = 1, topics = {"game.score.events"})
@TestPropertySource(properties = "vibeboard.kafka.topic=game.score.events")
class ScoreEventProducerIntegrationTest {

    @Autowired
    private ScoreEventProducer producer;

    @Autowired
    private VibeboardKafkaProperties properties;

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Test
    void publishesToKafkaWithPartitionKey() {
        ScoreEvent event = new ScoreEvent(
                UUID.randomUUID().toString(),
                "chess-blitz",
                "player-1",
                900,
                Instant.now(),
                "Alice",
                null);

        producer.publish(event).join();

        Properties consumerProps = new Properties();
        consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        consumerProps.put(ConsumerConfig.GROUP_ID_CONFIG, "test-consumer");
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());

        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(consumerProps)) {
            consumer.subscribe(Collections.singletonList(properties.topic()));
            ConsumerRecord<String, String> record = null;
            long deadline = System.currentTimeMillis() + 10_000;
            while (record == null && System.currentTimeMillis() < deadline) {
                var records = consumer.poll(Duration.ofMillis(200));
                if (!records.isEmpty()) {
                    record = records.iterator().next();
                }
            }
            assertNotNull(record);
            assertEquals(ScoreEventProducer.partitionKey("chess-blitz", "player-1"), record.key());
            ScoreEvent consumed = ScoreEventJson.fromJson(record.value());
            assertEquals(event.eventId(), consumed.eventId());
            assertEquals(900, consumed.score());
        }
    }
}
