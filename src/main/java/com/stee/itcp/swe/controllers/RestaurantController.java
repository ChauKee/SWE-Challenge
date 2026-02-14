package com.stee.itcp.swe.controllers;

import com.stee.itcp.swe.models.RestaurantDTO;
import com.stee.itcp.swe.models.ServiceResult;
import com.stee.itcp.swe.services.RestaurantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RestaurantController extends BaseController {

    private final RestaurantService restaurantService;

    @Autowired
    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @PostMapping("restaurant")
    @Operation(summary = "Submit a restaurant of logged user's choice for a specific session",
            parameters = {@Parameter(name = "Authorization", in = ParameterIn.HEADER, required = true, description = "Auth token of current logged in user",
                    example = "Bearer <Json Web Token(JWT)>")})
    public ResponseEntity<ServiceResult<RestaurantDTO>> createRestaurant(@RequestBody RestaurantDTO restaurantDTO) {
        ServiceResult<RestaurantDTO> result = restaurantService.createRestaurant(restaurantDTO, extractLoggedUserId());
        return ResponseEntity.ok(result);
    }
}
