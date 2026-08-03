package com.akshay.product.controllers.auth;

import com.akshay.product.dtos.ApiResponse;
import com.akshay.product.dtos.auth.*;
import com.akshay.product.exceptions.UserExceptions;
import com.akshay.product.model.user.User;
import com.akshay.product.services.auth.AuthService;
import org.antlr.v4.runtime.misc.Pair;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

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
        userSignupResponseDTO.setName(user.getName());
        userSignupResponseDTO.setEmail(user.getEmail());

         return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>(userSignupResponseDTO, "Signup Success", 200));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<UserLoginResponseDTO>> login(@RequestBody UserLoginRequestDTO userLoginRequestDTO)
        throws UserExceptions{
         Pair<User,String> response = authService.login(userLoginRequestDTO.getEmail(), userLoginRequestDTO.getPassword());
        User user = response.a;
        String token = response.b;


        UserLoginResponseDTO userLoginResponseDTO = new UserLoginResponseDTO();
        userLoginResponseDTO.setEmail(user.getEmail());
        userLoginResponseDTO.setName(user.getName());
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.SET_COOKIE,
                ResponseCookie.from("token", token)
                        .httpOnly(true)
                        .secure(true)
                        .path("/")
                        .sameSite("Strict")
                        .build()
                        .toString()
        );

        return ResponseEntity.status(HttpStatus.OK)
                .headers(headers)
                .body(new ApiResponse<>(userLoginResponseDTO, "User Login Success", 200));
    }


    @PostMapping("/validateToken")
    public ResponseEntity<ApiResponse<Boolean>> validateToken(@RequestBody ValidateTokenRequestDto req){
        Boolean response = authService.validationToken(req.getToken());

        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>(response, "Valid User", 200));
    }


}
