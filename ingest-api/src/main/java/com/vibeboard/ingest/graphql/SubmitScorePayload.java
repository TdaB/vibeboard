package com.vibeboard.ingest.graphql;

public class SubmitScorePayload {
    private final boolean success;
    private final String scoreId;

    public SubmitScorePayload(boolean success, String scoreId) {
        this.success = success;
        this.scoreId = scoreId;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getScoreId() {
        return scoreId;
    }
}
