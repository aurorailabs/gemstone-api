package com.gemstone.gemstone_api.repository;

import com.gemstone.gemstone_api.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsByCategories_Id(Long categoryId);

    long countByCategories_Id(Long categoryId);
}

