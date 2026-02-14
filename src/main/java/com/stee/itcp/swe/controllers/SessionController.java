package com.stee.itcp.swe.controllers;

import com.stee.itcp.swe.models.*;
import com.stee.itcp.swe.services.SessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class SessionController extends BaseController {

    @Autowired
    private SessionService sessionService;

    @GetMapping("session")
    @Operation(summary = "Retrieve all sessions belonged to current logged in user",
            parameters = {@Parameter(name = "Authorization", in = ParameterIn.HEADER, required = true, description = "Auth token of current logged in user",
                    example = "Bearer <Json Web Token(JWT)>")})
    public ResponseEntity<ServiceResult<List<SessionDTO>>> getSessions() {
        return ResponseEntity.ok(sessionService.listSessions(extractLoggedUserId()));
    }

    @GetMapping("session/{sessionId}")
    @Operation(summary = "Retrieve a specific session with id of the session of current logged in user",
            parameters = {@Parameter(name = "Authorization", in = ParameterIn.HEADER, required = true, description = "Auth token of current logged in user",
                    example = "Bearer <Json Web Token(JWT)>"),
                    @Parameter(name = "id", in = ParameterIn.PATH, required = true, example = "2ea75296-376c-4b1e-80ef-3317409680c4",
                            description = "Identifier (UUID) of a specific session belonged to current logged in user")})
    public ResponseEntity<ServiceResult<SessionDTO>> getSession(
            @PathVariable(value = "sessionId") String sessionId) {
        ServiceResult<SessionDTO> result = sessionService.getUserSession(sessionId,
                extractLoggedUserId());
        return ResponseEntity.ok(result);
    }

    @PostMapping("session")
    @Operation(summary = "Create a new session, returns id of session created",
            parameters = {@Parameter(name = "Authorization", in = ParameterIn.HEADER, required = true, description = "Auth token of current logged in user",
                    example = "Bearer <Json Web Token(JWT)>")})
    public ResponseEntity<ServiceResult<String>> createSession(@RequestBody SessionDTO session) {
        ServiceResult<String> result = sessionService.createSession(session.getName(),
                extractLoggedUserId());
        return ResponseEntity.ok(result);
    }

    @PostMapping("session/inviteUsers")
    @Operation(summary = "Invite other registered users to a session so that they can submit their restaurant choices",
            parameters = {@Parameter(name = "Authorization", in = ParameterIn.HEADER, required = true, description = "Auth token of current logged in user",
                    example = "Bearer <Json Web Token(JWT)>")})
    public ResponseEntity<ServiceResult<String>> inviteUsers(@RequestBody Invitation invitation) {
        ServiceResult<String> result = sessionService.inviteUsers(invitation.getSessionId(),
                invitation.getUserIds(), extractLoggedUserId());
        return ResponseEntity.ok(result);
    }

    @PostMapping("session/inviteGuest")
    @Operation(summary = "Invite guest to a session so that guest can submit his/her restaurant choice",
            parameters = {@Parameter(name = "Authorization", in = ParameterIn.HEADER, required = true, description = "Auth token of current logged in user",
                    example = "Bearer <Json Web Token(JWT)>")})
    public ResponseEntity<ServiceResult<String>> inviteGuest(@RequestBody Invitation invitation) {
        ServiceResult<String> result = sessionService.inviteGuest(invitation.getSessionId(),
                invitation.getGuestName(), extractLoggedUserId());
        return ResponseEntity.ok(result);
    }

    @PostMapping("session/getRestaurant")
    @Operation(summary = "Pick a random restaurant among the previous restaurant submissions",
            parameters = {@Parameter(name = "Authorization", in = ParameterIn.HEADER, required = true, description = "Auth token of current logged in user",
                    example = "Bearer <Json Web Token(JWT)>")})
    public ResponseEntity<ServiceResult<RestaurantDTO>> getRestaurant(
            @RequestBody RandomPickRestaurant randomPickRestaurant) {
        ServiceResult<RestaurantDTO> restaurantChosen = sessionService.getRestaurant(
                randomPickRestaurant.getSessionId(), extractLoggedUserId());
        return ResponseEntity.ok(restaurantChosen);
    }

}
