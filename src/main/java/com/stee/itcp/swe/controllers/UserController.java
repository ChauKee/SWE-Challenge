package com.stee.itcp.swe.controllers;

import com.stee.itcp.swe.models.ServiceResult;
import com.stee.itcp.swe.models.UserDTO;
import com.stee.itcp.swe.services.ImportUserService;
import com.stee.itcp.swe.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;

import static com.stee.itcp.swe.constants.ServiceError.MISSING_MANDATORY_FIELD;
import static com.stee.itcp.swe.models.ServiceResult.failure;

@RestController
@CrossOrigin(origins = "http://localhost:8080")
public class UserController extends BaseController {

    private final UserService userService;
    private final ImportUserService importUserService;

    @Autowired
    public UserController(UserService userService, ImportUserService importUserService) {
        this.userService = userService;
        this.importUserService = importUserService;
    }

    @GetMapping("user/getRegisteredUsers")
    @Operation(summary = "Retrieve all sessions or specific session (if sessionId passed in) of current logged in user",
            parameters = {@Parameter(name = "Authorization", in = ParameterIn.HEADER, required = true, description = "Auth token of current logged in user",
                    example = "Bearer <Json Web Token(JWT)>")})
    public ResponseEntity<ServiceResult<List<UserDTO>>> getRegisteredUsers() {
        return ResponseEntity.ok(userService.getRegisteredUsers(extractLoggedUserId()));
    }

    @PostMapping(value = "user/importByCsv", consumes = "multipart/form-data")
    @Operation(summary = "Import users by uploading csv file",
            parameters = {@Parameter(name = "Authorization", in = ParameterIn.HEADER, required = true, description = "Auth token of current logged in user",
                    example = "Bearer <Json Web Token(JWT)>"),
                    @Parameter(name = "file", content = @Content(mediaType = "multipart/form-data"), required = true, example = "default_users.csv",
                            description = "CSV file contains usernames and passwords to be imported")})
    public ResponseEntity<ServiceResult<Set<String>>> importByCsv(MultipartFile file) throws Exception {
        ServiceResult<Set<String>> result = importUserService.importByCsv(file.getInputStream(), extractLoggedUserId());
        return ResponseEntity.ok(result);
    }

    @PostMapping(value = "user/importByExcel", consumes = "multipart/form-data")
    @Operation(summary = "Import users by uploading excel file",
            parameters = {@Parameter(name = "Authorization", in = ParameterIn.HEADER, required = true, description = "Auth token of current logged in user",
                    example = "Bearer <Json Web Token(JWT)>"),
                    @Parameter(name = "file", content = @Content(mediaType = "multipart/form-data"), required = true, example = "default_users.xlxs",
                            description = "Excel file contains usernames and passwords to be imported")})
    public ResponseEntity<ServiceResult<Set<String>>> importByExcel(MultipartFile file) throws Exception {
        if (file == null) return ResponseEntity.ok(failure(MISSING_MANDATORY_FIELD));
        ServiceResult<Set<String>> result = importUserService.importByExcel(file.getInputStream(), extractLoggedUserId());
        return ResponseEntity.ok(result);
    }
}
