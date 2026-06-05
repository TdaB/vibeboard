package com.vibeboard.common.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ScoreEvent(
        String eventId,
        String gameId,
        String userId,
        int score,
        Instant occurredAt,
        String displayName,
        LeaderboardScope scope) {

    public ScoreEvent {
        Objects.requireNonNull(eventId, "eventId");
        Objects.requireNonNull(gameId, "gameId");
        Objects.requireNonNull(userId, "userId");
        Objects.requireNonNull(occurredAt, "occurredAt");
        if (scope == null) {
            scope = LeaderboardScope.GAME;
        }
    }

    public Optional<String> displayNameOptional() {
        return Optional.ofNullable(displayName).filter(name -> !name.isBlank());
    }
}
