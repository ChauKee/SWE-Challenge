package com.stee.itcp.swe.services.impl;

import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.stee.itcp.swe.entities.User;
import com.stee.itcp.swe.models.ServiceResult;
import com.stee.itcp.swe.models.UserDTO;
import com.stee.itcp.swe.repositories.UserRepository;
import com.stee.itcp.swe.services.LoginService;
import com.stee.itcp.swe.utils.JsonUtils;
import com.stee.itcp.swe.utils.JwtUtils;
import com.stee.itcp.swe.utils.SecurityUtils;
import com.stee.itcp.swe.utils.UserUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static com.stee.itcp.swe.constants.ServiceError.*;
import static com.stee.itcp.swe.models.ServiceResult.*;
import static  com.stee.itcp.swe.constants.Constants.PAYLOAD.*;

@Service
public class DefaultLoginService implements LoginService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultLoginService.class);

    private final UserRepository userRepository;

    @Autowired
    public DefaultLoginService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public ServiceResult<UserDTO> loginByUsernamePassword(String username, String password) {
        if (StringUtils.isAnyBlank(username, password)) {
            return failure(MISSING_MANDATORY_FIELD, "Username and password are mandatory");
        }

        String digested = SecurityUtils.getMd5Hash(password);
        Optional<User> userOptional = userRepository.findByNameAndPassword(username, digested);
        if (userOptional.isEmpty()) {
            return failure(INVALID_USERNAME_PASSWORD);
        }

        User entity = userOptional.get();
        Map<String, String> payload = new HashMap<>();
        payload.put(ID, entity.getId());
        payload.put(NAME, entity.getName());

        String jwt;
        try {
            jwt = JwtUtils.createLoginJwt(JsonUtils.convertJson(payload));
        } catch (JWTCreationException e) {
            return failure(GENERATE_TOKEN_FAILURE);
        }

        UserDTO user = new UserDTO();
        user.setId(entity.getId());
        user.setName(entity.getName());
        user.setJwt(jwt);
        user.setIsGuest(UserUtils.isGuest(entity));
        user.setCanCreateSession(UserUtils.canCreateSession(entity));

        return success(user);
    }

    @Override
    public ServiceResult<UserDTO> loginByToken(String token) {
        if (StringUtils.isBlank(token)) {
            return failure(MISSING_MANDATORY_FIELD, "Token required.");
        }

        Map<String, String> payload;
        try {
            payload = JwtUtils.verifyJwt(token, Map.class);
        } catch (TokenExpiredException e) {
            return failure(TOKEN_EXPIRED);
        } catch (JWTDecodeException e) {
            return failure(INVALID_TOKEN);
        }

        String userId = payload.get(ID);

        String sessionId = payload.get(SESSION_ID);

        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isEmpty()) {
            return failure(UNAUTHORIZED_ACTION, "User not found or has been removed.");
        }

        User entity = userOptional.get();
        String jwt = JwtUtils.createLoginJwt(payload);
        UserDTO user = new UserDTO();
        user.setId(entity.getId());
        user.setName(entity.getName());
        user.setJwt(jwt);
        user.setSessionId(sessionId);
        user.setIsGuest(UserUtils.isGuest(entity));
        user.setCanCreateSession(UserUtils.canCreateSession(entity));

        return success(user);

    }

}
