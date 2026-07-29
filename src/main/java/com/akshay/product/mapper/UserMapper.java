package com.akshay.product.mapper;

import com.akshay.product.dtos.auth.UserLoginResponseDTO;
import com.akshay.product.dtos.auth.UserSignupResponseDTO;
import com.akshay.product.model.user.User;

public class UserMapper {

    public static UserSignupResponseDTO userMapperSignup(User user){
        UserSignupResponseDTO userSignupResponseDTO = new UserSignupResponseDTO();
//        userSignupResponseDTO.setId(user.getId());
//        userSignupResponseDTO.setName(user.getName());
//        userSignupResponseDTO.setEmailId(user.getEmailId());
        return userSignupResponseDTO;
    }

    public static UserLoginResponseDTO userMapperLogin(User user){
        UserLoginResponseDTO userLoginResponseDTO = new UserLoginResponseDTO();
//        userLoginResponseDTO.setId(user.getId());
//        userLoginResponseDTO.setName(user.getName());
//        userLoginResponseDTO.setEmailId(user.getEmailId());
//        userLoginResponseDTO.setRoles(user);
        return userLoginResponseDTO;
    }
}
