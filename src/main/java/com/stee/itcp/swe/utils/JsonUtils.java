package com.stee.itcp.swe.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public final class JsonUtils {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static String convertJson(Object input) {
        try {
            return mapper.writeValueAsString(input);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public static <T> T parseJson(String input, Class<T> type) {
        try {
            return mapper.readValue(input, type);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

}
