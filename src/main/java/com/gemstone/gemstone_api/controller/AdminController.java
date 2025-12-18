package com.gemstone.gemstone_api.controller;

import com.gemstone.gemstone_api.model.Category;
import com.gemstone.gemstone_api.repository.CategoryRepository;
import com.gemstone.gemstone_api.repository.ProductRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @ModelAttribute
    public void addActiveMenu(Model model, HttpServletRequest request) {
        String path = request.getRequestURI();
        if (path.equals("/admin") || path.equals("/admin/")) {
            model.addAttribute("activeMenu", "dashboard");
        } else if (path.contains("/products")) {
            model.addAttribute("activeMenu", "products");
        } else if (path.contains("/categories")) {
            model.addAttribute("activeMenu", "categories");
        } else if (path.contains("/attributes")) {
            model.addAttribute("activeMenu", "attributes");
        }
    }

    @GetMapping({"", "/"})
    public String dashboard(Model model) {
        // Total product count
        long totalProducts = productRepository.count();
        model.addAttribute("totalProducts", totalProducts);

        // Total category count
        long totalCategories = categoryRepository.count();
        model.addAttribute("totalCategories", totalCategories);

        // Get all categories with stock for chart
        List<Category> categories = categoryRepository.findAll();
        Map<String, Integer> categoryStockMap = new HashMap<>();
        int maxStock = 0;

        for (Category category : categories) {
            int stock = (category.getStock() != null) ? category.getStock() : 0;
            categoryStockMap.put(category.getName(), stock);
            if (stock > maxStock) {
                maxStock = stock;
            }
        }

        model.addAttribute("categoryStockMap", categoryStockMap);
        model.addAttribute("maxStock", maxStock);
        model.addAttribute("categories", categories);

        return "dashboard";
    }
}

