package com.Scalable.E_Commerce.Platform.Product.Catalog.Service.service.impl;

import com.Scalable.E_Commerce.Platform.Product.Catalog.Service.dto.ProductDTO;
import com.Scalable.E_Commerce.Platform.Product.Catalog.Service.entity.Product;
import com.Scalable.E_Commerce.Platform.Product.Catalog.Service.repository.ProductRepository;
import com.Scalable.E_Commerce.Platform.Product.Catalog.Service.service.ProductService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ProductServiceImpl implements ProductService {

 //@Autowired
private ProductRepository productRepository;

/* Constructor create for use product repository but not need it create we can use @AllArgConstructor for do it
without all of this we can use @Autowired like top of this
    */
//public ProductServiceImpl(ProductRepository productRepository) {
//    this.productRepository = productRepository;
//}

    @Override
    public ProductDTO addProduct(ProductDTO productDTO) {
        Product product = new Product(
                productDTO.getId(),
                productDTO.getProductName()
        );
      Product product1 =  productRepository.save(product);
      ProductDTO productDTO1 = new ProductDTO(
        product1.getId(),
        productDTO.getProductName()
);
        return productDTO1;
    }

    @Override
    public ProductDTO getProduct(int id) {
        Product product = productRepository.getOne(id);
        ProductDTO productDTO = new ProductDTO(
                product.getId(),
                product.getProductName()
        );
        return productDTO;
    }
}
