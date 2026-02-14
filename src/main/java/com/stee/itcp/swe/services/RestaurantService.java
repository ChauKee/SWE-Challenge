package com.stee.itcp.swe.services;

import com.stee.itcp.swe.models.RestaurantDTO;
import com.stee.itcp.swe.models.ServiceResult;

public interface RestaurantService {

    /**
     * Create a restaurant submission record of a user/guest
     *
     * @param restaurant restaurant info (name, session id, ...)
     * @param requestorId a registered user or invited guest authorized to submit restaurant suggestion
     * @return basic restaurant info object (id, name, ...) created
     */
    ServiceResult<RestaurantDTO> createRestaurant(RestaurantDTO restaurant, String requestorId);

}
