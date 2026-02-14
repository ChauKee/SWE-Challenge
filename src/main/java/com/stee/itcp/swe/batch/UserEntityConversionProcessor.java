package com.stee.itcp.swe.batch;

import com.stee.itcp.swe.constants.Authority;
import com.stee.itcp.swe.entities.User;
import com.stee.itcp.swe.utils.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;

import java.time.ZonedDateTime;
import java.util.UUID;

public class UserEntityConversionProcessor implements ItemProcessor<UserData, User> {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserEntityConversionProcessor.class);

    private static final String BATCH_JOB = "BATCH JOB";

    @Override
    public User process(UserData dto) throws Exception {
        User entity = new User();
        entity.setId(UUID.randomUUID().toString());
        entity.setName(dto.getUsername());
        entity.setPassword(SecurityUtils.getMd5Hash(dto.getPassword()));
        entity.setAuthorities(Authority.getNormalUserAuthorities());
        entity.setCreatedDate(ZonedDateTime.now());
        entity.setCreatedBy(BATCH_JOB);

        return entity;
    }

}
