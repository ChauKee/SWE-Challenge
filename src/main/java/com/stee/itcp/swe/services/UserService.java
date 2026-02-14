package com.stee.itcp.swe.services;

import com.stee.itcp.swe.models.ServiceResult;
import com.stee.itcp.swe.models.UserDTO;

import java.util.List;

public interface UserService {

    /**
     * Retrieve list of all registered users (excluded guests) for session invitation
     *
     * @param requestorId a registered user authorized to fetch all registered users for session invitation
     * @return basic info object (id, name, ...) of users
     */
    ServiceResult<List<UserDTO>> getRegisteredUsers(String requestorId);

}
