package com.stee.itcp.swe.batch;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.HashSet;
import java.util.Set;

public class UserDataValidationProcessor implements ItemProcessor<UserData, UserData> {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserDataValidationProcessor.class);

    private final Set<String> usernameRegistry = new HashSet<>();

    private final Set<String> existingUsernames;

    private int rowCount = 0;


    public UserDataValidationProcessor(JdbcTemplate jdbcTemplate) {
        existingUsernames = new HashSet<>(jdbcTemplate.queryForList("select distinct name from worker where authorities like '%CREATE_SESSION%'",
                String.class));
    }

    @Override
    public UserData process(UserData data) throws Exception {
        rowCount++;
        String username = data.getUsername();
        String password = data.getPassword();

        if (StringUtils.isBlank(username)) {
            LOGGER.info("Row {} was excluded due to empty username", rowCount);
            return null;
        }
        if (StringUtils.isBlank(username)) {
            LOGGER.info("Row {} [username={}] was excluded due to empty password", rowCount, username);
            return null;
        }
        if (username.length() < 4) {
            LOGGER.info("Row {} was excluded due to length of username {} less than 5", rowCount, username);
            return null;
        }
        if (password.length() < 6) {
            LOGGER.info("Row {} was excluded due to length of username {} less than 5", rowCount, username);
            return null;
        }
        if (!usernameRegistry.add(username)) {
            LOGGER.info("Row {} was excluded due to duplicated username {}", rowCount, username);
            return null;
        }
        if (existingUsernames.contains(username)) {
            LOGGER.info("Row {} was excluded due to username {} already exists", rowCount, username);
            return null;
        }
        return data;
    }

}
