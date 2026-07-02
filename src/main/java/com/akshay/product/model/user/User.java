package com.akshay.product.model.user;

import com.akshay.product.model.baseModel.BaseModel;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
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
@Entity
public class User extends BaseModel {

    private String name;
    private String emailId;
    private String password;
    @ManyToMany
    private List<Roles> roles = new ArrayList<>();

}
