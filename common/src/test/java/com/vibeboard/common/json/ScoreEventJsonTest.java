package com.vibeboard.common.json;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vibeboard.common.model.LeaderboardScope;
import com.vibeboard.common.model.ScoreEvent;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class ScoreEventJsonTest {

    @Test
    void roundTrip() {
        ScoreEvent original = new ScoreEvent(
                "evt-1",
                "chess-blitz",
                "player-42",
                1840,
                Instant.parse("2026-05-20T12:00:00Z"),
                "Alice",
                LeaderboardScope.GAME);

        ScoreEvent restored = ScoreEventJson.fromJson(ScoreEventJson.toJson(original));

        assertEquals(original, restored);
    }
}
