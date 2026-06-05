package com.vibeboard.flink;

import com.vibeboard.common.model.ScoreEvent;
import com.vibeboard.flink.model.LeaderboardUpdate;
import org.apache.flink.api.common.functions.OpenContext;
import org.apache.flink.api.common.state.ValueState;
import org.apache.flink.api.common.state.ValueStateDescriptor;
import org.apache.flink.api.common.typeinfo.Types;
import org.apache.flink.api.java.tuple.Tuple2;
import org.apache.flink.streaming.api.functions.KeyedProcessFunction;
import org.apache.flink.util.Collector;

public class MaxScoreFunction extends KeyedProcessFunction<Tuple2<String, String>, ScoreEvent, LeaderboardUpdate> {

    private transient ValueState<Integer> maxScoreState;

    @Override
    public void open(OpenContext openContext) {
        maxScoreState = getRuntimeContext().getState(new ValueStateDescriptor<>("maxScore", Types.INT));
    }

    @Override
    public void processElement(ScoreEvent event, Context ctx, Collector<LeaderboardUpdate> out) throws Exception {
        Integer current = maxScoreState.value();
        int previous = current == null ? Integer.MIN_VALUE : current;
        if (event.score() <= previous) {
            return;
        }
        maxScoreState.update(event.score());
        out.collect(new LeaderboardUpdate(
                event.gameId(),
                event.userId(),
                event.score(),
                event.displayNameOptional().orElse(null),
                event.occurredAt()));
    }
}
