package com.stee.itcp.swe.services;

import com.stee.itcp.swe.models.RestaurantDTO;
import com.stee.itcp.swe.models.ServiceResult;
import com.stee.itcp.swe.models.SessionDTO;

import java.util.List;

public interface SessionService {

    /**
     * Retrieve complete info of a specific session for session info rendering
     *
     * @param sessionId id of the session requested
     * @param requestorId a registered user or invited guest authorized to retrieve the session
     * @return Complete info object of the requested session
     */
    ServiceResult<SessionDTO> getUserSession(String sessionId, String requestorId);

    /**
     * Retrieve list of brief info (id, name,...) of session object for session listing
     *
     * @param requestorId a registered user or invited guest authorized to retrieve all his/her owned sessions
     * @return List of basic info of session objects
     */
    ServiceResult<List<SessionDTO>> listSessions(String requestorId);

    /**
     * Create a new session to invite other registered users or guests
     *
     * @param sessionName name of the new session to be created
     * @param requestorId a registered user authorized to create a new session to invite others
     * @return identifier of the newly created session
     */
    ServiceResult<String> createSession(String sessionName, String requestorId);

//    ServiceResult<String> removeSession(String sessionId, String requestorId);

    /**
     * Invite other registered users into a specific session by the session owner
     *
     * @param sessionId identifier of the session for the invitation
     * @param userIds identifiers of users to be invited into the target session
     * @param requestorId a registered user authorized to invite other registered users into his/her owned session
     * @return identifier of the target session
     */
    ServiceResult<String> inviteUsers(String sessionId, List<String> userIds, String requestorId);

    /**
     * Invited guest into a specific session by the session owner
     *
     * @param sessionId identifier of the session for the invitation
     * @param guestName name of the guest to be invited into the specific session
     * @param requestorId a registered user authorized to invite guest into his/her owned session
     * @return identifier of the target session
     */
    ServiceResult<String> inviteGuest(String sessionId, String guestName, String requestorId);

    /**
     * Pick a random restaurant among the previously submitted restaurants
     *
     * @param sessionId sessionId identifier of the session for the submission
     * @param requestorId a registered user qualified (first submitter) to pick a random restaurant
     * @return basic info object of the restaurant randomly picked
     */
    ServiceResult<RestaurantDTO> getRestaurant(String sessionId, String requestorId);
}
