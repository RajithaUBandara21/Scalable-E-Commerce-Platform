package com.Scalable.E_Commerce.Platform.Product.Catalog.Service.service;


import com.Scalable.E_Commerce.Platform.Product.Catalog.Service.dto.ProductDTO;

public interface ProductService {
ProductDTO addProduct(ProductDTO product);

ProductDTO getProduct(int id);
}

