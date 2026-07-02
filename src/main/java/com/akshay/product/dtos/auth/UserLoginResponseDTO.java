package com.akshay.product.dtos.auth;

import com.akshay.product.model.user.Roles;
import jakarta.persistence.ManyToMany;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginResponseDTO {
    private Long id;
    private String name;
    private String emailId;
    private List<Roles> roles = new ArrayList<>();
}
