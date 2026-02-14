package com.stee.itcp.swe.services.impl;

import com.stee.itcp.swe.entities.Restaurant;
import com.stee.itcp.swe.entities.Session;
import com.stee.itcp.swe.entities.SessionUser;
import com.stee.itcp.swe.models.RestaurantDTO;
import com.stee.itcp.swe.models.ServiceResult;
import com.stee.itcp.swe.repositories.RestaurantRepository;
import com.stee.itcp.swe.repositories.SessionRepository;
import com.stee.itcp.swe.repositories.SessionUserRepository;
import com.stee.itcp.swe.repositories.UserRepository;
import com.stee.itcp.swe.services.RestaurantService;
import com.stee.itcp.swe.utils.UserUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import static com.stee.itcp.swe.constants.ServiceError.*;
import static com.stee.itcp.swe.models.ServiceResult.*;

@Service
public class DefaultRestaurantService implements RestaurantService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultRestaurantService.class);

    private final UserRepository userRepository;

    private final SessionRepository sessionRepository;

    private final SessionUserRepository sessionUserRepository;

    private final RestaurantRepository restaurantRepository;

    // Application level mutual exclusive lock
    private final Object mutex = new Object();

    @Autowired
    public DefaultRestaurantService(SessionRepository sessionRepository, SessionUserRepository sessionUserRepository,
                                    RestaurantRepository restaurantRepository, UserRepository userRepository) {
        this.sessionRepository = sessionRepository;
        this.sessionUserRepository = sessionUserRepository;
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public ServiceResult<RestaurantDTO> createRestaurant(RestaurantDTO restaurant, String requestorId) {
        if (restaurant == null || StringUtils.isAnyBlank(restaurant.getName(),
                restaurant.getSessionId(), requestorId)) {
            return failure(MISSING_MANDATORY_FIELD, "session id. restaurant name, and requestor are required");
        }

        Optional<SessionUser> sessionUserOptional = sessionUserRepository.findBySessionIdAndUserId(restaurant.getSessionId(), requestorId);
        if (sessionUserOptional.isEmpty()) {
            // Invalid session id or user not belonged to the session
            return failure(UNAUTHORIZED_ACTION, "Unauthorized to add restaurant");
        }

        boolean canSubmitRestaurant = userRepository.findById(requestorId)
                .map(UserUtils::canSubmitRestaurant).orElse(false);
        if (!canSubmitRestaurant) {
            // User does not have authority to submit restaurant
            return failure(UNAUTHORIZED_ACTION, "Unauthorized to add restaurant");
        }

        Session session = sessionRepository.findById(restaurant.getSessionId()).orElseThrow(IllegalStateException::new);
        if (Objects.nonNull(session.getRestaurantChosen())) {
            return failure(RESTAURANT_ALREADY_CHOSEN, "Restaurant already chosen, refresh the page to find out");
        }

        Optional<Restaurant> submittedOptional = restaurantRepository.findBySessionIdAndCreatedBy(restaurant.getSessionId(), requestorId);
        if (submittedOptional.isPresent()) {
            return failure(RESTAURANT_ALREADY_SUBMITTED);
        }

        if (restaurant.getName().length() > 50) {
            restaurant.setName(restaurant.getName().substring(0, 50));
        }

        Restaurant entity = new Restaurant();
        entity.setId(UUID.randomUUID().toString());
        entity.setName(restaurant.getName());
        entity.setSessionId(restaurant.getSessionId());
        entity.setCreatedBy(requestorId);
        entity.setCreatedDate(ZonedDateTime.now());

        restaurantRepository.save(entity);

        synchronized (mutex) { // application level mutual exclusive lock
            long modifiedRow = sessionRepository.updateFirstSubmissionUser(restaurant.getSessionId(), requestorId);
            if (modifiedRow > 0) {
                // In the scenario where multiple app instances deployed, multiple threads might races for becoming the first restaurant
                // submission, but only one, however, will be successfully and returned modifiedRow == 1
                LOGGER.info("User [{}] became the first restaurant submission for session [{}]", entity.getCreatedBy(), entity.getSessionId());
            }
        }

        RestaurantDTO dto = new RestaurantDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());

        return success(dto);
    }
}
