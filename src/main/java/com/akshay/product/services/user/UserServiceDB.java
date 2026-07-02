package com.akshay.product.services.user;

import com.akshay.product.dtos.auth.UserLoginResponseDTO;
import com.akshay.product.dtos.auth.UserSignupResponseDTO;
import com.akshay.product.model.user.User;
import com.akshay.product.repositories.UserRepository;
import com.akshay.product.services.cache.CacheService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceDB implements UserService{

    private UserRepository userRepository;
    private CacheService cacheService;

    public UserServiceDB(UserRepository userRepository, CacheService cacheService) {
        this.userRepository = userRepository;
        this.cacheService = cacheService;
    }

    @Override
    public UserSignupResponseDTO signup(String name, String email, String passwpord) {
        User newuser = new User(name, email, passwpord, null);
        User user = userRepository.save(newuser);
//        UserSignupResponseDTO userSignupResponseDTO =
//        return userSignupResponseDTO;
        return null;
    }

    @Override
    public UserLoginResponseDTO login(String email, String password) {
        return null;
    }
}
