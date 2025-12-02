package com.Scalable.E_Commerce.Platform.Product.Catalog.Service.repository;

import com.Scalable.E_Commerce.Platform.Product.Catalog.Service.entity.Product;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Integer> {


}
