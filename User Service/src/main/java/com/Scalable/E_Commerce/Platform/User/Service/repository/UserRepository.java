package com.Scalable.E_Commerce.Platform.User.Service.repository;

import com.Scalable.E_Commerce.Platform.User.Service.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<Users, Integer> {
    Optional<Users> findByUserName(String userName);
}
