package com.akshay.product.controllers.user;

import com.akshay.product.dtos.ApiResponse;
import com.akshay.product.dtos.auth.UserLoginRequestDTO;
import com.akshay.product.dtos.auth.UserLoginResponseDTO;
import com.akshay.product.dtos.auth.UserSignupRequestDTO;
import com.akshay.product.dtos.auth.UserSignupResponseDTO;
import com.akshay.product.exceptions.UserExceptions;
import com.akshay.product.model.user.User;
import com.akshay.product.services.auth.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/ecommerce/auth")
public class AuthController_DB {

    private AuthService authService;

    public AuthController_DB(AuthService authService) {
        this.authService = authService;
    }


    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<UserSignupResponseDTO>> signup(@RequestBody UserSignupRequestDTO userSignupRequestDTO)
        throws UserExceptions {
        User user = authService.signup(userSignupRequestDTO.getName(),
                userSignupRequestDTO.getEmail(), userSignupRequestDTO.getPassword());
        UserSignupResponseDTO userSignupResponseDTO = new UserSignupResponseDTO();

        userSignupResponseDTO.setToken("user");

         return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>(userSignupResponseDTO, "Signup Success", 200));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<UserLoginResponseDTO>> login(@RequestBody UserLoginRequestDTO userLoginRequestDTO)
        throws UserExceptions{
         User user = authService.login(userLoginRequestDTO.getEmail(), userLoginRequestDTO.getPassword());

        UserLoginResponseDTO userLoginResponseDTO = new UserLoginResponseDTO();
        userLoginResponseDTO.setToken("user_abcd");
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>(userLoginResponseDTO, "User Login Success", 200));
    }


}
