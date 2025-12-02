package com.Scalable.E_Commerce.Platform.Product.Catalog.Service.controller;

import com.Scalable.E_Commerce.Platform.Product.Catalog.Service.dto.ProductDTO;
import com.Scalable.E_Commerce.Platform.Product.Catalog.Service.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/product")

public class ProductController {
    @Autowired
    private ProductService productService;

    @PostMapping("addProduct")
    public ResponseEntity<ProductDTO> saveProduct(@RequestBody ProductDTO productDTO) {
        ProductDTO productDTO1 = productService.addProduct(productDTO);
        return ResponseEntity.ok(productDTO1);
    }

    @GetMapping("getProduct/{id}")
    public ResponseEntity<ProductDTO> getUser(@PathVariable Integer id) {
        ProductDTO productDTO = productService.getProduct(id);
        return ResponseEntity.ok(productDTO);
    }
}
