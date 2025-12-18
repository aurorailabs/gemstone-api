package com.gemstone.gemstone_api.controller;

import com.gemstone.gemstone_api.model.Category;
import com.gemstone.gemstone_api.repository.CategoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/categories")
public class CategoryApiController {

    private static final Logger log = LoggerFactory.getLogger(CategoryApiController.class);

    @Autowired
    private CategoryRepository categoryRepository;

    @GetMapping("/search")
    public List<CategoryResponse> searchCategories(@RequestParam(value = "term", required = false, defaultValue = "") String term) {
        String query = term == null ? "" : term.trim();
        try {
            List<Category> categories;
            if (query.isEmpty()) {
                categories = categoryRepository.findAll();
            } else {
                categories = categoryRepository.findByNameContainingIgnoreCaseOrTitleContainingIgnoreCase(query, query);
            }
            log.info("Category search term='{}' -> {} result(s)", query, categories.size());

            return categories.stream()
                    .map(c -> new CategoryResponse(c.getId(), c.getName(), c.getTitle()))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error during category search. term='{}'", query, e);
            return Collections.emptyList();
        }
    }

    public record CategoryResponse(Long id, String name, String title) {}
}

