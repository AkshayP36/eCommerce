package com.akshay.product.model.auth;

import com.akshay.product.model.baseModel.BaseModel;
import com.akshay.product.model.user.User;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Getter
@Setter
@NoArgsConstructor
public class UserSession extends BaseModel {
    private String token;
    @ManyToOne
    private User user;
}
