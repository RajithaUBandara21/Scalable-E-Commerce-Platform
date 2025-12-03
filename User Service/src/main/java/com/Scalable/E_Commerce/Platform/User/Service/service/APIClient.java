package com.Scalable.E_Commerce.Platform.User.Service.service;

import com.Scalable.E_Commerce.Platform.User.Service.dto.ProductDTO;
import com.Scalable.E_Commerce.Platform.User.Service.dto.UserProductDTO;
import org.springframework.cloud.openfeign.FeignClient;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

//@FeignClient(url = "http://localhost:8081" , value = "PRODUCT-CATALOG-SERVICE")
@FeignClient(name = "PRODUCT-CATALOG-SERVICE")
public interface APIClient {
    @GetMapping("api/product/getProduct/{userId}")
    ProductDTO getProduct(@PathVariable("userId") String userId);

}
