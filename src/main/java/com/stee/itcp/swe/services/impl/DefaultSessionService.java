package com.stee.itcp.swe.services.impl;

import com.stee.itcp.swe.constants.Authority;
import com.stee.itcp.swe.entities.Restaurant;
import com.stee.itcp.swe.entities.Session;
import com.stee.itcp.swe.entities.SessionUser;
import com.stee.itcp.swe.entities.User;
import com.stee.itcp.swe.models.RestaurantDTO;
import com.stee.itcp.swe.models.ServiceResult;
import com.stee.itcp.swe.models.SessionDTO;
import com.stee.itcp.swe.models.UserDTO;
import com.stee.itcp.swe.repositories.RestaurantRepository;
import com.stee.itcp.swe.repositories.SessionRepository;
import com.stee.itcp.swe.repositories.SessionUserRepository;
import com.stee.itcp.swe.repositories.UserRepository;
import com.stee.itcp.swe.services.SessionService;
import com.stee.itcp.swe.utils.JwtUtils;
import com.stee.itcp.swe.utils.UserUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static com.stee.itcp.swe.constants.ServiceError.MISSING_MANDATORY_FIELD;
import static com.stee.itcp.swe.constants.ServiceError.UNAUTHORIZED_ACTION;
import static com.stee.itcp.swe.models.ServiceResult.failure;

import static com.stee.itcp.swe.constants.ServiceError.*;
import static com.stee.itcp.swe.models.ServiceResult.*;
import static  com.stee.itcp.swe.constants.Constants.PAYLOAD.*;

@Service
public class DefaultSessionService implements SessionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultSessionService.class);

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final SessionRepository sessionRepository;

    private final UserRepository userRepository;

    private final SessionUserRepository sessionUserRepository;

    private final RestaurantRepository restaurantRepository;

    private final SecureRandom random = new SecureRandom();

    @Autowired
    public DefaultSessionService(SessionRepository sessionRepository, UserRepository userRepository,
                                 SessionUserRepository sessionUserRepository,  RestaurantRepository restaurantRepository) {
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
        this.sessionUserRepository = sessionUserRepository;
        this.restaurantRepository = restaurantRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ServiceResult<SessionDTO> getUserSession(String sessionId, String requestorId) {
        if (StringUtils.isAnyBlank(sessionId, requestorId)) {
            return failure(MISSING_MANDATORY_FIELD, "Requestor is required");
        }

        Optional<SessionUser> sessionUserOptional = sessionUserRepository.findBySessionIdAndUserId(sessionId, requestorId);
        if (sessionUserOptional.isEmpty()) {
            // Missing session - user linkage
            return failure(UNAUTHORIZED_ACTION, "Unauthorized to get session info");
        }

        Session session = sessionRepository.findById(sessionId).orElseThrow(IllegalStateException::new);

        return success(convertEntityToDTO(session, requestorId));
    }

    @Override
    @Transactional(readOnly = true)
    public ServiceResult<List<SessionDTO>> listSessions(String requestorId){
        if (StringUtils.isBlank(requestorId)) {
            return failure(MISSING_MANDATORY_FIELD, "Requestor is required");
        }

        boolean isRequestorGuest = userRepository.findById(requestorId)
                .map(UserUtils::isGuest).orElse(true);
        if (isRequestorGuest) {
            // Guest only allowed to see owned session
            return failure(UNAUTHORIZED_ACTION, "Unauthorized to get session list");
        }

        List<String> sessionIdList = sessionUserRepository.findByUserId(requestorId)
                .stream().map(SessionUser::getSessionId).toList();

        return success(sessionRepository.findAllById(sessionIdList)
                .stream().parallel()
                .sorted(Comparator.comparing(Session::getCreatedDate).reversed())
                .map(session -> {
                    SessionDTO sessionDTO = new SessionDTO();
                    sessionDTO.setId(session.getId());
                    sessionDTO.setName(session.getName());
                    sessionDTO.setCreatedBy(session.getCreatedBy());
                    sessionDTO.setCreatedDate(session.getCreatedDate());
                    sessionDTO.setFirstSubmissionUser(session.getFirstSubmissionUser());
                    sessionDTO.setCanInviteUser(Strings.CS.equals(session.getCreatedBy(), requestorId));
                    return sessionDTO;
                })
                .toList());
    }

    protected SessionDTO convertEntityToDTO(Session session, String requestorId) {
        SessionDTO sessionDTO = new SessionDTO();
        sessionDTO.setId(session.getId());
        sessionDTO.setName(session.getName());
        sessionDTO.setCreatedBy(session.getCreatedBy());
        sessionDTO.setCreatedDate(session.getCreatedDate());
        sessionDTO.setFirstSubmissionUser(session.getFirstSubmissionUser());
        sessionDTO.setCanInviteUser(Strings.CS.equals(session.getCreatedBy(), requestorId));

        setRestaurantChosen(sessionDTO, session);
        setRestaurantSubmitted(sessionDTO, requestorId);

        boolean isRequestorBeingSessionOwner = Objects.equals(session.getCreatedBy(), requestorId);
        List<UserDTO> invitedUserList = sessionUserRepository.findBySessionId(session.getId())
                .stream().parallel()
                .sorted(Comparator.comparing(SessionUser::getCreatedDate).reversed())
                .map(sessionUserEntity -> {
                    UserDTO userDto = new UserDTO();

                    userRepository.findById(sessionUserEntity.getUserId())
                            .ifPresent(userEntity -> {
                                userDto.setId(userEntity.getId());
                                StringBuilder sb = new StringBuilder();
                                if (Objects.equals(requestorId, userEntity.getId())) {
                                    sb.append("(You)");
                                }
                                if (Objects.equals(session.getCreatedBy(), userEntity.getId())) {
                                    sb.append("(Inviter)");
                                } else {
                                    userDto.setInvitedOn(sessionUserEntity.getCreatedDate().format(DTF));
                                }
                                if (UserUtils.isGuest(userEntity)) {
                                    sb.append("(Guest)");
                                    if (isRequestorBeingSessionOwner) {
                                        userDto.setInvitationToken(sessionUserEntity.getToken());
                                    }
                                }
                                userDto.setName(String.format("%s %s", sb, userEntity.getName()));
                            });
                    return userDto;
                })
                .toList();
        sessionDTO.setInvitedUsers(invitedUserList);
        return sessionDTO;
    }

    protected void setRestaurantChosen(SessionDTO sessionDTO, Session session) {
        Optional.ofNullable(session.getRestaurantChosen()).flatMap(restaurantRepository::findById)
                .ifPresent(restaurantEntity -> {
                    RestaurantDTO restaurantDTO = new RestaurantDTO();
                    restaurantDTO.setName(restaurantEntity.getName());
                    userRepository.findById(restaurantEntity.getCreatedBy())
                            .ifPresent(userEntity -> restaurantDTO.setCreatedBy(userEntity.getName()));
                    restaurantDTO.setCreatedDate(restaurantEntity.getCreatedDate().format(DTF));

                    sessionDTO.setRestaurantChosen(restaurantDTO);
                });
    }

    protected void setRestaurantSubmitted(SessionDTO session, String requestorId) {
        restaurantRepository.findBySessionIdAndCreatedBy(session.getId(), requestorId)
                .ifPresent(restaurantEntity -> {
                    RestaurantDTO restaurantDTO = new RestaurantDTO();
                    restaurantDTO.setName(restaurantEntity.getName());
                    restaurantDTO.setCreatedBy(restaurantDTO.getCreatedBy());
                    restaurantDTO.setCreatedDate(restaurantEntity.getCreatedDate().format(DTF));
                    session.setRestaurantSubmitted(restaurantDTO);
                });
    }

    @Override
    @Transactional
    public ServiceResult<String> createSession(String sessionName, String requestorId) {
        if (StringUtils.isAnyBlank(sessionName, requestorId)) {
            return failure(MISSING_MANDATORY_FIELD, "Session name and requestor are required");
        }

        boolean canCreateSession = userRepository.findById(requestorId)
                .map(UserUtils::canCreateSession).orElse(false);
        if (!canCreateSession) {
            // User does not have authority to submit restaurant
            return failure(UNAUTHORIZED_ACTION, "Unauthorized to create session");
        }

        if (sessionName.length() > 50) {
            // truncate name if length > 50
            sessionName = sessionName.substring(0, 50);
        }

        Session entity = new Session();
        entity.setId(UUID.randomUUID().toString());
        entity.setName(sessionName);
        entity.setCreatedBy(requestorId);
        entity.setCreatedDate(ZonedDateTime.now());
        entity.setRestaurantChosen(null);

        SessionUser sessionUser = new SessionUser();
        sessionUser.setId(UUID.randomUUID().toString());
        sessionUser.setSessionId(entity.getId());
        sessionUser.setUserId(requestorId);
        sessionUser.setCreatedDate(ZonedDateTime.now());
        sessionUser.setCreatedBy(requestorId);
        sessionUser.setToken(null);

        sessionRepository.save(entity);
        sessionUserRepository.save(sessionUser);

        return success(entity.getId());
    }

    //@Override
    @Transactional
    public ServiceResult<String> removeSession(String sessionId, String requestorId) {
        if (StringUtils.isAnyBlank(sessionId, requestorId)) {
            return failure(MISSING_MANDATORY_FIELD, "Session id and requestor are required");
        }

        Optional<Session> sessionOptional = sessionRepository.findByIdAndCreatedBy(sessionId, requestorId);

        if (sessionOptional.isEmpty()) {
            // Missing session - requestor linkage
            return failure(UNAUTHORIZED_ACTION, "Unauthorized to remove session");
        }
        Session session = sessionOptional.get();
        // remove session
        sessionRepository.delete(session);

        for (SessionUser sessionUser : sessionUserRepository.findBySessionId(sessionId)) {
            // remove session - user linkage
            sessionUserRepository.delete(sessionUser);
            Optional<User> guestOptional = userRepository.findById(sessionUser.getUserId());
            if (guestOptional.isPresent()) {
                User guest = guestOptional.get();
                // remove session - restaurant linkage
                restaurantRepository.findBySessionIdAndCreatedBy(sessionId, guest.getId())
                        .ifPresent(restaurantRepository::delete);
                if (!UserUtils.canCreateSession(guest)) {
                    // remove guest invited
                    userRepository.delete(guest);
                }
            }
        }
        return success(sessionId);
    }

    @Override
    public ServiceResult<String> inviteUsers(String sessionId, List<String> userIds, String requestorId) {
        if (StringUtils.isAnyBlank(sessionId, requestorId)) {
            return failure(MISSING_MANDATORY_FIELD, "Session id and requestor are required");
        }

        if (StringUtils.isAnyBlank(userIds.toArray(new String[0]))) {
            return failure(MISSING_MANDATORY_FIELD, "Every user id cannot be empty");
        }

        Optional<Session> sessionOptional = sessionRepository.findByIdAndCreatedBy(sessionId, requestorId);

        if (sessionOptional.isEmpty()) {
            // Only session creator can invite other users
            return failure(UNAUTHORIZED_ACTION, "Unauthorized to invite users into session");
        }

        Session session = sessionOptional.get();
        if (Objects.nonNull(session.getRestaurantChosen())) {
            return failure(RESTAURANT_ALREADY_CHOSEN, "Restaurant has been chosen, refresh page to find out");
        }

        for (String userId : userIds) {
            Optional<SessionUser> sessionUserOptional = sessionUserRepository.findBySessionIdAndUserId(sessionId, userId);
            if (sessionUserOptional.isPresent()) {
                // Already invited into session
                continue;
            }
            SessionUser sessionUser = new SessionUser();
            sessionUser.setId(UUID.randomUUID().toString());
            sessionUser.setSessionId(sessionId);
            sessionUser.setUserId(userId);
            sessionUser.setCreatedDate(ZonedDateTime.now());
            sessionUser.setCreatedBy(requestorId);
            sessionUserRepository.save(sessionUser);
        }
        return success(sessionId);
    }

    @Override
    @Transactional
    public ServiceResult<String> inviteGuest(String sessionId, String guestName, String requestorId) {
        if (StringUtils.isAnyBlank(sessionId, guestName, requestorId)) {
            return failure(MISSING_MANDATORY_FIELD, "Session id, guest name, and requestor are required");
        }

        Optional<Session> sessionOptional = sessionRepository.findByIdAndCreatedBy(sessionId, requestorId);

        if (sessionOptional.isEmpty()) {
            // Only session creator can invite guest
            return failure(UNAUTHORIZED_ACTION, "Unauthorized to invite users into session");
        }

        Session session = sessionOptional.get();
        if (Objects.nonNull(session.getRestaurantChosen())) {
            return failure(RESTAURANT_ALREADY_CHOSEN, "Restaurant has been chosen, refresh page to find out");
        }

        if (guestName.length() > 50) {
            guestName = guestName.substring(0, 50);
        }

        User guestUser = new User();
        guestUser.setId(UUID.randomUUID().toString());
        guestUser.setName(guestName);
        guestUser.setAuthorities(Authority.getGuestUserAuthorities());
        guestUser.setCreatedDate(ZonedDateTime.now());
        guestUser.setCreatedBy(requestorId);
        guestUser.setPassword(null); // guests use jwt to login, there no password

        userRepository.save(guestUser);

        SessionUser sessionUser = new SessionUser();
        sessionUser.setId(UUID.randomUUID().toString());
        sessionUser.setSessionId(sessionId);
        sessionUser.setUserId(guestUser.getId());
        sessionUser.setCreatedDate(ZonedDateTime.now());
        sessionUser.setCreatedBy(requestorId);

        Map<String, String> payload = new HashMap<>();
        payload.put(ID, guestUser.getId());
        payload.put(NAME, guestName);
        payload.put(SESSION_ID, sessionId);

        String jwt = JwtUtils.createInvitationJwt(payload);
        sessionUser.setToken(jwt);

        sessionUserRepository.save(sessionUser);

        return success(sessionId);
    }

    @Override
    @Transactional
    public ServiceResult<RestaurantDTO> getRestaurant(String sessionId, String requestorId) {
        if (StringUtils.isAnyBlank(sessionId, requestorId)) {
            return failure(MISSING_MANDATORY_FIELD, "Session id and requestor are required");
        }

        boolean isRequestorTheFirstSubmitted = sessionRepository.findById(sessionId)
                .map(session -> Objects.equals(session.getFirstSubmissionUser(), requestorId)).orElse(false);

        if (!isRequestorTheFirstSubmitted) {
            // Only the first submission user gets to pick a random restaurant
            return failure(UNAUTHORIZED_ACTION, "Unauthorized to pick a restaurant");
        }

        List<Restaurant> restaurants = restaurantRepository.findBySessionId(sessionId);
        if (restaurants.isEmpty()) {
            // No restaurant suggestion submitted yet
            return failure(UNAUTHORIZED_ACTION, "Unauthorized to pick a restaurant");
        }

        Restaurant restaurantChosen = restaurants.get(random.nextInt(restaurants.size()));

        long modifiedRow = sessionRepository.updateRestaurantChosen(sessionId, restaurantChosen.getId());
        if (modifiedRow == 0) {
            return failure(RESTAURANT_ALREADY_CHOSEN);
        }

        RestaurantDTO restaurantDTO = new RestaurantDTO();
        restaurantDTO.setId(restaurantChosen.getId());
        restaurantDTO.setName(restaurantChosen.getName());
        restaurantDTO.setCreatedBy(restaurantChosen.getCreatedBy());
        restaurantDTO.setCreatedDate(restaurantChosen.getCreatedDate().format(DTF));
        return success(restaurantDTO);
    }

}
