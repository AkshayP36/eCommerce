package com.akshay.product.services.auth;

import com.akshay.product.exceptions.UserExceptions;
import com.akshay.product.model.user.User;
import com.akshay.product.repositories.user.RoleRepository;
import com.akshay.product.repositories.auth.AuthRepository;
import com.akshay.product.services.cache.CacheService;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthServiceDB implements AuthService {

    private AuthRepository authRepository;
    private CacheService cacheService;
    private RoleRepository roleRepository;

    public AuthServiceDB(AuthRepository authRepository, RoleRepository roleRepository, CacheService cacheService) {
        this.authRepository = authRepository;
        this.cacheService = cacheService;
        this.roleRepository = roleRepository;
    }

    @Override
    public User signup(String name, String email, String password) {
        User newuser = new User(name, email, password, null);
        User user = authRepository.save(newuser);
        return user;
    }

    @Override
    public User login(String email, String password) throws UserExceptions{
        Optional<User> userCheck = authRepository.findByEmail(email);
        if(userCheck.isEmpty()){
            throw new UserExceptions("Invalid userId or Password");
        }
        //check password
        return userCheck.get();
    }
}
