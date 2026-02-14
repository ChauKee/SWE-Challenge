package com.stee.itcp.swe.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Date;
import java.util.Map;

@Component
public final class JwtUtils {

    private static Algorithm algorithm;
    private static Duration invitationTokenValidity;
    private static Duration loginTokenValidity;
    private static String issuer;
    private static String subject;

    JwtUtils(@Value("${jwt.secret}") String jwtSecret, @Value("${jwt.invitation.validity}") Duration jwtInvitationValidity,
             @Value("${jwt.login.validity}") Duration jwtLoginValidity, @Value("${jwt.issuer}") String jwtIssue,
             @Value("${jwt.subject}") String jwtSubject) {
        algorithm = Algorithm.HMAC256(jwtSecret);
        invitationTokenValidity = jwtInvitationValidity;
        loginTokenValidity = jwtLoginValidity;
        issuer = jwtIssue;
        subject = jwtSubject;
    }

    public static String createInvitationJwt(Map<String, String> payload) throws JWTCreationException {
        return createInvitationJwt(JsonUtils.convertJson(payload));
    }

    public static String createInvitationJwt(String payload) throws JWTCreationException {
        return JWT.create()
                .withIssuer(issuer)
                .withSubject(subject)
                .withExpiresAt(new Date(System.currentTimeMillis() + invitationTokenValidity.toMillis()))
                .withClaim("payload", payload)
                .sign(algorithm);
    }

    public static String createLoginJwt(Map<String, String> payload) throws JWTCreationException {
        return createLoginJwt(JsonUtils.convertJson(payload));
    }

    public static String createLoginJwt(String payload) throws JWTCreationException {
        return JWT.create()
                .withIssuer(issuer)
                .withSubject(subject)
                .withExpiresAt(new Date(System.currentTimeMillis() + loginTokenValidity.toMillis()))
                .withClaim("payload", payload)
                .sign(algorithm);
    }

    public static <T> T verifyJwt(String token, Class<T> clazz) throws TokenExpiredException, JWTDecodeException {
        return JsonUtils.parseJson(verifyJwt(token), clazz);
    }

    public static String verifyJwt(String token) throws TokenExpiredException, JWTDecodeException {
        JWTVerifier verifier = JWT.require(algorithm)
                .withIssuer(issuer)
                .withSubject(subject)
                .build();

        DecodedJWT decodedJWT = verifier.verify(token);
        return decodedJWT.getClaim("payload").asString();

    }

}
