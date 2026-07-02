package com.akshay.product.controllers.user;

import com.akshay.product.dtos.ApiResponse;
import com.akshay.product.dtos.auth.UserLoginRequestDTO;
import com.akshay.product.dtos.auth.UserLoginResponseDTO;
import com.akshay.product.dtos.auth.UserSignupRequestDTO;
import com.akshay.product.dtos.auth.UserSignupResponseDTO;
import com.akshay.product.services.user.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/ecommerce/auth")
public class AuthController_DB {

    private UserService userService;

    public AuthController_DB(UserService userService) {
        this.userService = userService;
    }


    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<UserSignupResponseDTO>> signup(@RequestBody UserSignupRequestDTO userSignupRequestDTO){
        UserSignupResponseDTO userSignupResponseDTO = userService.signup(userSignupRequestDTO.getName(),
                userSignupRequestDTO.getEmailId(), userSignupRequestDTO.getPassword());
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>(userSignupResponseDTO, "Signup Success", 200));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<UserLoginResponseDTO>> login(@RequestBody UserLoginRequestDTO userLoginRequestDTO){
        UserLoginResponseDTO userLoginResponseDTO = userService.login(userLoginRequestDTO.getEmailId(), userLoginRequestDTO.getPassword());


        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>(userLoginResponseDTO, "PRODUCT FOUND", 200));
    }
}
