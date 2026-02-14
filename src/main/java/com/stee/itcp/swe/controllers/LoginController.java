package com.stee.itcp.swe.controllers;

import com.stee.itcp.swe.models.ServiceResult;
import com.stee.itcp.swe.models.UserDTO;
import com.stee.itcp.swe.services.LoginService;
import io.micrometer.common.util.StringUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Base64;

import static com.stee.itcp.swe.constants.ServiceError.INVALID_TOKEN;
import static com.stee.itcp.swe.models.ServiceResult.failure;

@RestController
public class LoginController extends BaseController {

    private final LoginService loginService;

    @Autowired
    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    @PostMapping("login")
    @Operation(summary = "Login by username and password (registered user) or by invitation token (guest login)",
            parameters = {@Parameter(name = "Authorization", in = ParameterIn.HEADER, required = true, description = "Basic or bearer auth header of registered user",
                    example = "Basic <base64(username:password)> / Bearer <Json Web Token(JWT)>"),},
            responses = {@ApiResponse(description = "Return token back in response auth header after user successfully logged in",
                    headers = {@Header(name = "Authorization", required = true, example = "Bearer <Json Web Token(JWT)>",
                            description = "Bearer auth token for subsequent endpoint invocation")})})
    public ResponseEntity<ServiceResult<UserDTO>> login(HttpServletResponse response) {

        String auth = getServletRequest().getHeader("Authorization");
        if (StringUtils.isBlank(auth)) {
            return ResponseEntity.ok(failure(INVALID_TOKEN));
        }
        if (auth.startsWith("Basic")) {
            String decoded = new String(Base64.getDecoder().decode(auth.substring(6)));

            String[] fragments = decoded.split(":");
            String username = fragments[0];
            String password = fragments[1];

            ServiceResult<UserDTO> result = loginService.loginByUsernamePassword(username, password);
            if (result.isFailure()) {
                return ResponseEntity.ok(result);
            }
            UserDTO user = result.getData();
            response.addHeader("Authorization", "Bearer " + user.getJwt());
            user.setJwt(null);
            return ResponseEntity.ok(result);
        }

        if (auth.startsWith("Bearer")) {
            String jwt = auth.substring(7);
            ServiceResult<UserDTO> result = loginService.loginByToken(jwt);
            if (result.isFailure()) {
                return ResponseEntity.ok(result);
            }
            UserDTO user = result.getData();
            response.addHeader("Authorization", "Bearer " + user.getJwt());
            user.setJwt(null);
            return ResponseEntity.ok(result);
        }
        return ResponseEntity.ok(failure(INVALID_TOKEN));
    }
}
