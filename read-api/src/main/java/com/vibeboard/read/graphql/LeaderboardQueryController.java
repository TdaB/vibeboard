package com.vibeboard.read.graphql;

import com.vibeboard.read.service.LeaderboardModels.Leaderboard;
import com.vibeboard.read.service.LeaderboardModels.PlayerRank;
import com.vibeboard.read.service.LeaderboardService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class LeaderboardQueryController {

    private final LeaderboardService leaderboardService;

    public LeaderboardQueryController(LeaderboardService leaderboardService) {
        this.leaderboardService = leaderboardService;
    }

    @QueryMapping
    public Leaderboard leaderboard(
            @Argument String gameId,
            @Argument Integer limit,
            @Argument Integer offset) {
        int safeLimit = limit == null ? 50 : Math.min(Math.max(limit, 1), 500);
        int safeOffset = offset == null ? 0 : Math.max(offset, 0);
        return leaderboardService.leaderboard(gameId, safeLimit, safeOffset);
    }

    @QueryMapping
    public PlayerRank playerRank(@Argument String gameId, @Argument String userId) {
        return leaderboardService.playerRank(gameId, userId);
    }
}
