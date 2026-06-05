package com.vibeboard.flink.model;

import java.io.Serializable;
import java.time.Instant;

public final class LeaderboardUpdate implements Serializable {

    private final String gameId;
    private final String userId;
    private final int score;
    private final String displayName;
    private final Instant updatedAt;

    public LeaderboardUpdate(
            String gameId, String userId, int score, String displayName, Instant updatedAt) {
        this.gameId = gameId;
        this.userId = userId;
        this.score = score;
        this.displayName = displayName;
        this.updatedAt = updatedAt;
    }

    public String gameId() {
        return gameId;
    }

    public String userId() {
        return userId;
    }

    public int score() {
        return score;
    }

    public String displayName() {
        return displayName;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
