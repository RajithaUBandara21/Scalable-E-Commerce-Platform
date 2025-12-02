package com.Scalable.E_Commerce.Platform.User.Service.service;

import com.Scalable.E_Commerce.Platform.User.Service.dto.UserProductDTO;
import com.Scalable.E_Commerce.Platform.User.Service.dto.UsersDTO;

public interface UserService {

    UsersDTO addUser(UsersDTO usersDTO);

    UserProductDTO getUserProduct(Integer id);
}
