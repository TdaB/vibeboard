package com.vibeboard.read.service;

import java.util.List;

public final class LeaderboardModels {

    private LeaderboardModels() {}

    public record LeaderboardEntry(int rank, String userId, int score, String displayName) {}

    public record Leaderboard(String gameId, List<LeaderboardEntry> entries, int totalPlayers) {}

    public record PlayerRank(String gameId, String userId, int rank, int score, String displayName) {}
}
