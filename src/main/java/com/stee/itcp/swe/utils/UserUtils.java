package com.stee.itcp.swe.utils;

import com.stee.itcp.swe.constants.Authority;
import com.stee.itcp.swe.entities.User;

public final class UserUtils {

    public static boolean canCreateSession(User user) {

        return user != null && user.getAuthorities().contains(Authority.CREATE_SESSION.toString());
    }

    public static boolean canInviteUser(User user) {

        return canCreateSession(user);
    }

    public static boolean isGuest(User user) {

        return !canCreateSession(user);
    }

    public static boolean canSubmitRestaurant(User user) {

        return user != null && user.getAuthorities().contains(Authority.SUBMIT_RESTAURANT.toString());
    }

    public static boolean canImportUser(User user) {

        return user != null && user.getAuthorities().contains(Authority.IMPORT_USERS.toString());
    }
}
