package com.Scalable.E_Commerce.Platform.User.Service.repository;

import com.Scalable.E_Commerce.Platform.User.Service.entity.Users;
import org.apache.catalina.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<Users, Integer> {

}
