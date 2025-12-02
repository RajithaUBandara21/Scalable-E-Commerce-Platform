package com.Scalable.E_Commerce.Platform.User.Service.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserProductDTO {
    UsersDTO user;
    ProductDTO product;
}
