package com.akshay.product.services.auth;

import com.akshay.product.exceptions.UserExceptions;
import com.akshay.product.model.user.User;

public interface AuthService {

    User signup(String name, String email, String passwpord) throws UserExceptions;
    User login(String email, String password) throws UserExceptions;

}
