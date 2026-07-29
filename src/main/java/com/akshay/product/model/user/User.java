package com.akshay.product.model.user;

import com.akshay.product.model.baseModel.BaseModel;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class User extends BaseModel {

    @NotNull(message = "name required")
    private String name;
    @NotNull(message = "Email required")
    private String email;
    @NotNull(message = "Password required")
    private String password;
    @ManyToMany(cascade = CascadeType.PERSIST)
    @JoinTable(
            name="USER_ROLE",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private List<Role> roles = new ArrayList<>();

}
