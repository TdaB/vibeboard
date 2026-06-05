package com.vibeboard.ingest.graphql;

import com.vibeboard.common.model.LeaderboardScope;
import com.vibeboard.common.model.ScoreEvent;
import com.vibeboard.ingest.kafka.ScoreEventProducer;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.stereotype.Controller;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Controller
public class ScoreMutationController {

    private static final int PUBLISH_TIMEOUT_SECONDS = 10;

    private final ScoreEventProducer producer;

    public ScoreMutationController(ScoreEventProducer producer) {
        this.producer = producer;
    }

    @MutationMapping
    public SubmitScorePayload submitScore(@Argument SubmitScoreInput input) {
        validate(input);
        String eventId = UUID.randomUUID().toString();
        ScoreEvent event = new ScoreEvent(
                eventId,
                input.gameId().trim(),
                input.userId().trim(),
                input.score(),
                Instant.now(),
                input.displayName(),
                LeaderboardScope.GAME);

        try {
            producer.publish(event).get(PUBLISH_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            return new SubmitScorePayload(true, eventId);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to publish score event: " + e.getMessage(), e);
        }
    }

    private static void validate(SubmitScoreInput input) {
        if (input.gameId() == null || input.gameId().isBlank()) {
            throw new IllegalArgumentException("gameId is required");
        }
        if (input.userId() == null || input.userId().isBlank()) {
            throw new IllegalArgumentException("userId is required");
        }
        if (input.score() < 0) {
            throw new IllegalArgumentException("score must be non-negative");
        }
    }
}
