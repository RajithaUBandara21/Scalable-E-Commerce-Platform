package com.Scalable.E_Commerce.Platform.User.Service.controller;

import com.Scalable.E_Commerce.Platform.User.Service.dto.UserProductDTO;
import com.Scalable.E_Commerce.Platform.User.Service.dto.UsersDTO;
import com.Scalable.E_Commerce.Platform.User.Service.service.UserService;
import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/users")
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping("addUsers")
    public ResponseEntity<UsersDTO> addUser(@RequestBody UsersDTO usersDTO) {
        UsersDTO newUser = userService.addUser(usersDTO);
        return ResponseEntity.ok(newUser);
    }

    @GetMapping("getUserWithProduct/{userId}")
    public ResponseEntity<UserProductDTO> getUserWithProduct(@PathVariable Integer userId) {
        UserProductDTO userProduct = userService.getUserProduct(userId);
        return ResponseEntity.ok(userProduct);
    }
}
