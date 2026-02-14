package com.stee.itcp.swe.services.impl;

import com.stee.itcp.swe.models.ServiceResult;
import com.stee.itcp.swe.models.UserDTO;
import com.stee.itcp.swe.repositories.UserRepository;
import com.stee.itcp.swe.services.UserService;
import com.stee.itcp.swe.utils.UserUtils;
import io.micrometer.common.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

import static com.stee.itcp.swe.constants.ServiceError.MISSING_MANDATORY_FIELD;
import static com.stee.itcp.swe.constants.ServiceError.UNAUTHORIZED_ACTION;
import static com.stee.itcp.swe.models.ServiceResult.failure;

@Service
public class DefaultUserService implements UserService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultUserService.class);

    private final UserRepository userRepository;

    @Autowired
    public DefaultUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    @Override
    public ServiceResult<List<UserDTO>> getRegisteredUsers(String requestorId) {
        if (StringUtils.isBlank(requestorId)) {
            return failure(MISSING_MANDATORY_FIELD, "requestor id is mandatory");
        }

        boolean canInviteUser = userRepository.findById(requestorId)
                .map(UserUtils::canInviteUser)
                .orElse(false);
        if (!canInviteUser) {
            return failure(UNAUTHORIZED_ACTION, "Unauthorized to fetch user list");
        }

        List<UserDTO> registeredUsers = userRepository.findAllRegisteredUsers().stream()
                .filter(userEntity -> !Objects.equals(userEntity.getId(), requestorId))
                .map(userEntity -> {
                    UserDTO userDTO = new UserDTO();
                    userDTO.setId(userEntity.getId());
                    userDTO.setName(userEntity.getName());
                    return userDTO;
                }).toList();
        return ServiceResult.success(registeredUsers);
    }

}
