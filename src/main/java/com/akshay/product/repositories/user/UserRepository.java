package com.akshay.product.repositories.user;


import com.akshay.product.model.user.User;
import io.lettuce.core.models.role.RedisInstance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

}
