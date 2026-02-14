package com.stee.itcp.swe.controllers;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.stee.itcp.swe.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Map;
import java.util.Optional;

import static  com.stee.itcp.swe.constants.Constants.PAYLOAD.*;

public abstract class BaseController {

    protected String extractLoggedUserId() {
        return Optional.ofNullable(getServletRequest().getHeader("Authorization"))
                .filter(bearerToken -> bearerToken.startsWith("Bearer"))
                .filter(bearerToken -> bearerToken.length() > 7)
                .map(bearToken -> bearToken.substring(7))
                .map(jwt -> JwtUtils.verifyJwt(jwt, Map.class))
                .map(payload -> (String) payload.get(ID))
                .filter(userId -> userId.length() == 36)
                .orElseThrow(() -> new JWTVerificationException("Failed to obtain and verify JWT"));
    }

    protected HttpServletRequest getServletRequest() {
        return ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
    }

}
