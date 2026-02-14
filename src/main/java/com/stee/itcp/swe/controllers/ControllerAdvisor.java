package com.stee.itcp.swe.controllers;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.stee.itcp.swe.constants.ServiceError;
import com.stee.itcp.swe.models.ServiceResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class ControllerAdvisor {

    private static final Logger LOGGER = LoggerFactory.getLogger(ControllerAdvisor.class);

    @ExceptionHandler
    public ResponseEntity<ServiceResult<Void>> handle(Exception e) {
        if (e instanceof HttpMessageNotReadableException) {
            return ResponseEntity.ok(ServiceResult.failure(ServiceError.INVALID_PAYLOAD, "Invalid request body payload"));
        }
        if (e instanceof HttpMediaTypeNotSupportedException) {
            return ResponseEntity.ok(ServiceResult.failure(ServiceError.INVALID_PAYLOAD, "Invalid request payload media type / format"));
        }
        if (e instanceof TokenExpiredException) {
            return ResponseEntity.ok(ServiceResult.failure(ServiceError.TOKEN_EXPIRED));
        }
        if (e instanceof JWTVerificationException) {
            return ResponseEntity.ok(ServiceResult.failure(ServiceError.INVALID_TOKEN));
        }
        if (e instanceof NoResourceFoundException) {
            return ResponseEntity.notFound().build();
        }

        LOGGER.error("Encountered error", e);
        return ResponseEntity.ok(ServiceResult.failure(ServiceError.INTERNAL_ERROR));
    }


}
