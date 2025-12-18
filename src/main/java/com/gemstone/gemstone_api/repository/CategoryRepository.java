package com.gemstone.gemstone_api.repository;

import com.gemstone.gemstone_api.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    // Used for category search in product screen (matches by title or name, case-insensitive)
    List<Category> findByNameContainingIgnoreCaseOrTitleContainingIgnoreCase(String name, String title);

    boolean existsBySku(String sku);

    boolean existsBySkuAndIdNot(String sku, Long id);
}

