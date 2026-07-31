package com.akshay.product.services.auth;

import com.akshay.product.exceptions.UserExceptions;
import com.akshay.product.model.user.User;
import org.antlr.v4.runtime.misc.Pair;

public interface AuthService {

    User signup(String name, String email, String passwpord) throws UserExceptions;
    Pair<User,String> login(String email, String password) throws UserExceptions;
    Boolean validationToken(String inputToken);
}
