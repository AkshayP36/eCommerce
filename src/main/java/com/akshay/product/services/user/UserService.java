package com.akshay.product.services.user;

import com.akshay.product.dtos.auth.UserLoginResponseDTO;
import com.akshay.product.dtos.auth.UserSignupResponseDTO;

public interface UserService {

    public UserSignupResponseDTO signup(String name, String email, String passwpord);
    public UserLoginResponseDTO login(String email, String password);

}
