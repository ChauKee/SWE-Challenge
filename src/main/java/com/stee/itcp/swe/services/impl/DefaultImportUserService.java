package com.stee.itcp.swe.services.impl;

import com.stee.itcp.swe.constants.Authority;
import com.stee.itcp.swe.entities.User;
import com.stee.itcp.swe.models.ServiceResult;
import com.stee.itcp.swe.repositories.UserRepository;
import com.stee.itcp.swe.services.ImportUserService;
import com.stee.itcp.swe.utils.ExcelUtils;
import com.stee.itcp.swe.utils.SecurityUtils;
import com.stee.itcp.swe.utils.UserUtils;
import io.micrometer.common.util.StringUtils;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.util.*;

import static com.stee.itcp.swe.constants.ServiceError.*;
import static com.stee.itcp.swe.models.ServiceResult.failure;
import static com.stee.itcp.swe.models.ServiceResult.success;

@Service
public class DefaultImportUserService implements ImportUserService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultImportUserService.class);

    private static final String HEADER_USERNAME = "Username";
    private static final String HEADER_PASSWORD = "Password";

    private final UserRepository userRepository;

    @Autowired
    public DefaultImportUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public ServiceResult<Set<String>> importByCsv(InputStream csvFileInputStream, String requestorId) {

        if (Objects.isNull(csvFileInputStream) || StringUtils.isBlank(requestorId)) {
            return failure(MISSING_MANDATORY_FIELD, "csv file input stream and requestor are mandatory");
        }

        boolean canImportUser = userRepository.findById(requestorId)
                .map(UserUtils::canImportUser)
                .orElse(false);
        if (!canImportUser) {
            return failure(UNAUTHORIZED_ACTION, "Unauthorized to import user data");
        }

        CSVFormat csvFormat = CSVFormat.DEFAULT.builder()
                .setHeader(HEADER_USERNAME, HEADER_PASSWORD)
                .setSkipHeaderRecord(true)
                .build();

        try (final CSVParser csvParser = CSVParser.parse(csvFileInputStream, StandardCharsets.UTF_8, csvFormat)) {

            Set<String> usernameRegistry = new HashSet<>();

            List<User> userList = new ArrayList<>();
            for (CSVRecord csvRecord : csvParser) {

                String username = csvRecord.get(HEADER_USERNAME);
                String password = csvRecord.get(HEADER_PASSWORD);

                ServiceResult<Void> validationResult = validate(username, password, usernameRegistry);
                if (validationResult.isFailure()) return (ServiceResult) validationResult;

                User user = new User();
                user.setId(UUID.randomUUID().toString());
                user.setName(username.trim());
                user.setPassword(SecurityUtils.getMd5Hash(password.trim()));
                user.setAuthorities(Authority.getNormalUserAuthorities());
                user.setCreatedDate(ZonedDateTime.now());
                user.setCreatedBy(requestorId);
                userList.add(user);
            }
            Set<String> allRegisteredUsernames = userRepository.findAllRegisteredUsername();
            for (User user : userList) {
                if (allRegisteredUsernames.contains(user.getName())) {
                    return failure(INVALID_USERNAME, String.format("Username %s already exists", user.getName()));
                }
            }
            userRepository.saveAll(userList);

            return success(usernameRegistry);
        } catch (Exception e) {
            LOGGER.error("Encountered error while importing users", e);
            return failure(IMPORT_USER_ERROR);
        }
    }

    @Override
    @Transactional
    public ServiceResult<Set<String>> importByExcel(InputStream excelFileInputStream, String requestorId) {
        if (Objects.isNull(excelFileInputStream) || StringUtils.isBlank(requestorId)) {
            return failure(MISSING_MANDATORY_FIELD, "excel file input stream and requestor are mandatory");
        }

        boolean canImportUser = userRepository.findById(requestorId)
                .map(UserUtils::canImportUser)
                .orElse(false);
        if (!canImportUser) {
            return failure(UNAUTHORIZED_ACTION, "Unauthorized to import user data");
        }

        try (final Workbook workbook = new XSSFWorkbook(excelFileInputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            boolean skipHeader = true;

            Set<String> usernameRegistry = new HashSet<>();

            List<User> userList = new ArrayList<>();
            for (Row row : sheet) {
                if (skipHeader) {
                    skipHeader = false;
                    continue;
                }

                String username = (String) ExcelUtils.getCellValue(row.getCell(0));
                String password = (String) ExcelUtils.getCellValue(row.getCell(1));

                ServiceResult<Void> validationResult = validate(username, password, usernameRegistry);
                if (validationResult.isFailure()) return (ServiceResult) validationResult;

                User user = new User();
                user.setId(UUID.randomUUID().toString());
                user.setName(username.trim());
                user.setPassword(SecurityUtils.getMd5Hash(password.trim()));
                user.setAuthorities(Authority.getNormalUserAuthorities());
                user.setCreatedDate(ZonedDateTime.now());
                user.setCreatedBy(requestorId);
                userList.add(user);
            }

            Set<String> allRegisteredUsernames = userRepository.findAllRegisteredUsername();
            for (User user : userList) {
                if (allRegisteredUsernames.contains(user.getName())) {
                    return failure(INVALID_USERNAME, String.format("Username %s already exists", user.getName()));
                }
            }
            userRepository.saveAll(userList);

            return success(usernameRegistry);
        } catch (Exception e) {
            LOGGER.error("Encountered error while importing users", e);
            return failure(IMPORT_USER_ERROR);
        }
    }

    protected ServiceResult<Void> validate(String username, String password, Set<String> usernameRegistry) {
        if (username.trim().length() < 4)
            return failure(INVALID_USERNAME, String.format("Username %s must be at least 4 characters", username));
        if (password.trim().length() < 6)
            return failure(INVALID_USERNAME, String.format("Password for username %s must be at least 6 characters", username));

        if (!usernameRegistry.add(username)) return failure(INVALID_USERNAME, String.format("Duplicate username %s", username));

        return success(null);
    }

}
