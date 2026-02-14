package com.stee.itcp.swe.services;

import com.stee.itcp.swe.models.ServiceResult;
import com.stee.itcp.swe.models.UserDTO;

public interface LoginService {

    /**
     * Login user by username and password
     *
     * @param username username of a registered user
     * @param password in md5 hashed value of a registered user
     * @return basic user info object (id, name, ...)
     */
    ServiceResult<UserDTO> loginByUsernamePassword(String username, String password);

    /**
     * Login user by token (jwt)
     *
     * @param token (jwt) a guest invitation token or a user's previously login session token
     * @return basic user info object (id, name, ...)
     */
    ServiceResult<UserDTO> loginByToken(String token);

}
