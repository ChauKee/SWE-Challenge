package com.stee.itcp.swe.constants;

import java.util.Arrays;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum Authority {

    CREATE_SESSION,
    SUBMIT_RESTAURANT,
    IMPORT_USERS;

    public static String getSuperUserAuthorities() {
        return Arrays.stream(Authority.values())
                .map(Enum::toString)
                .collect(Collectors.joining(","));
    }

    public static String getNormalUserAuthorities() {
        return Stream.of(CREATE_SESSION, SUBMIT_RESTAURANT)
                .map(Enum::toString)
                .collect(Collectors.joining(","));
    }

    public static String getGuestUserAuthorities() {
        return SUBMIT_RESTAURANT.toString();
    }
}
