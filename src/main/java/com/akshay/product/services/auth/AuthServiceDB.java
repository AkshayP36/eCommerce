package com.akshay.product.services.auth;

import com.akshay.product.exceptions.UserExceptions;
import com.akshay.product.model.user.Role;
import com.akshay.product.model.user.User;
import com.akshay.product.repositories.user.RoleRepository;
import com.akshay.product.repositories.auth.AuthRepository;
import com.akshay.product.services.cache.CacheService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AuthServiceDB implements AuthService {

    private AuthRepository authRepository;
    private CacheService cacheService;
    private RoleRepository roleRepository;
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    public AuthServiceDB(AuthRepository authRepository, RoleRepository roleRepository, CacheService cacheService, BCryptPasswordEncoder bCryptPasswordEncoder) {
        this.authRepository = authRepository;
        this.cacheService = cacheService;
        this.roleRepository = roleRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
    }

    @Override
    public User signup(String name, String email, String password) throws UserExceptions{
        Optional<User> userCheck = authRepository.findByEmail(email);
        if(userCheck.isPresent()){
            throw new UserExceptions("Email already exists. Please use different email id");
        }
        User newuser = new User();
        newuser.setName(name);
        newuser.setEmail(email);
//        newuser.setPassword(password);
        newuser.setPassword(bCryptPasswordEncoder.encode(password));

        Role role = null;
        Optional<Role> roleCheck = roleRepository.findByValue("NON_ADMIN");
        if(roleCheck.isEmpty()){
            role = new Role();
            role.setValue("NON_ADMION");
            roleRepository.save(role);
        }else{
            role = roleCheck.get();
        }
        List<Role> roles = new ArrayList<>();
        roles.add(role);
        newuser.setRoles(roles);

        return authRepository.save(newuser);
    }

    @Override
    public User login(String email, String password) throws UserExceptions{
        Optional<User> userCheck = authRepository.findByEmail(email);
        if(userCheck.isEmpty()){
            throw new UserExceptions("Email or password incorrect!!");
        }
        //check password
        User user = userCheck.get();
//        if(!user.getPassword().equals(password)){
        if(bCryptPasswordEncoder.matches(password, user.getPassword())){
            throw new UserExceptions("Password not matched!");
        }

        return user;
    }
}
