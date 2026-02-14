package com.stee.itcp.swe.constants;

public enum ServiceError {
    MISSING_MANDATORY_FIELD(""),
    INVALID_USERNAME("Invalid username"),
    INVALID_PASSWORD("Invalid password"),
    INVALID_USERNAME_PASSWORD("Invalid username/password"),
    INVALID_PAYLOAD("Invalid payload data"),
    INVALID_TOKEN("Invalid token"),
    GENERATE_TOKEN_FAILURE("Failed to generate token"),
    TOKEN_EXPIRED("Token expired"),
    UNAUTHORIZED_ACTION("Unauthorized action"),
    RESTAURANT_ALREADY_SUBMITTED("Restaurant has been submitted for this session"),
    RESTAURANT_ALREADY_CHOSEN("Restaurant has been chosen"),
    INTERNAL_ERROR("Internal error occurred. Please try again later"),
    IMPORT_USER_ERROR("Encountered error while import users")
    ;
    final String message;

    ServiceError(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
