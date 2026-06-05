package com.vibeboard.flink;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vibeboard.common.model.ScoreEvent;
import com.vibeboard.flink.model.LeaderboardUpdate;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.apache.flink.api.common.typeinfo.Types;
import org.apache.flink.api.java.tuple.Tuple2;
import org.apache.flink.streaming.util.KeyedOneInputStreamOperatorTestHarness;
import org.apache.flink.streaming.util.ProcessFunctionTestHarnesses;
import org.apache.flink.streaming.runtime.streamrecord.StreamRecord;
import org.junit.jupiter.api.Test;

class MaxScoreFunctionTest {

    @Test
    void emitsOnlyOnNewHighScore() throws Exception {
        // Fix applied here: Added <Tuple2<String, String>, ScoreEvent, LeaderboardUpdate>
        KeyedOneInputStreamOperatorTestHarness<Tuple2<String, String>, ScoreEvent, LeaderboardUpdate> harness =
            ProcessFunctionTestHarnesses.forKeyedProcessFunction(
                    new MaxScoreFunction(),
                    event -> Tuple2.of(event.gameId(), event.userId()),
                    Types.TUPLE(Types.STRING, Types.STRING));

        harness.open();

        ScoreEvent first = event("u1", 100);
        ScoreEvent lower = event("u1", 50);
        ScoreEvent higher = event("u1", 150);

        harness.processElement(first, 0);
        harness.processElement(lower, 1);
        harness.processElement(higher, 2);

        List<LeaderboardUpdate> outputs = new ArrayList<>();
        harness.getOutput().forEach(record -> {
            if (record instanceof StreamRecord<?> sr) {
                outputs.add((LeaderboardUpdate) sr.getValue());
            }
        });

        assertEquals(2, outputs.size());
        assertEquals(100, outputs.get(0).score());
        assertEquals(150, outputs.get(1).score());
        assertTrue(outputs.stream().noneMatch(u -> u.score() == 50));
        harness.close();
    }

    private static ScoreEvent event(String userId, int score) {
        return new ScoreEvent(
                "evt-" + score,
                "game-1",
                userId,
                score,
                Instant.parse("2026-05-20T12:00:00Z"),
                null,
                null);
    }
}
