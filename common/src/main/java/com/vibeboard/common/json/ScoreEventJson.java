package com.vibeboard.common.json;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.vibeboard.common.model.ScoreEvent;

public final class ScoreEventJson {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private ScoreEventJson() {}

    public static String toJson(ScoreEvent event) {
        try {
            return MAPPER.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize ScoreEvent", e);
        }
    }

    public static ScoreEvent fromJson(String json) {
        try {
            return MAPPER.readValue(json, ScoreEvent.class);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to deserialize ScoreEvent", e);
        }
    }

    public static ObjectMapper mapper() {
        return MAPPER;
    }
}
