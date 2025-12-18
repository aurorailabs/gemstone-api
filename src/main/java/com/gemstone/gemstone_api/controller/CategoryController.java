package com.gemstone.gemstone_api.controller;

import com.gemstone.gemstone_api.model.Category;
import com.gemstone.gemstone_api.repository.AttributeRepository;
import com.gemstone.gemstone_api.repository.CategoryRepository;
import com.gemstone.gemstone_api.repository.ProductRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/categories")
public class CategoryController {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private AttributeRepository attributeRepository;

    @ModelAttribute
    public void addActiveMenu(Model model, HttpServletRequest request) {
        model.addAttribute("activeMenu", "categories");
    }

    @GetMapping
    public String categories(Model model) {
        model.addAttribute("categories", categoryRepository.findAll());
        // IDs of categories that are linked to any product
        var idsWithProducts = categoryRepository.findAll().stream()
                .filter(cat -> productRepository.existsByCategories_Id(cat.getId()))
                .map(Category::getId)
                .collect(Collectors.toSet());
        model.addAttribute("categoriesWithProducts", idsWithProducts);
        return "categories";
    }

    @PostMapping
    public String addCategory(@ModelAttribute Category category, 
                             @RequestParam(required = false) String[] imageUrls,
                             @RequestParam(required = false) Long attributeId,
                             HttpServletRequest request,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        try {
            // SKU uniqueness guard
            if (category.getSku() != null && categoryRepository.existsBySku(category.getSku())) {
                // Retain all entered values, clear only SKU, and show error on same page
                category.setSku("");
                model.addAttribute("errorMessage", "SKU already exists. Please use a different SKU.");
                model.addAttribute("category", category);
                model.addAttribute("allAttributes", attributeRepository.findAll());
                // Retain already uploaded image URLs (if any)
                if (imageUrls != null && imageUrls.length > 0) {
                    List<String> allImages = new ArrayList<>();
                    for (String url : imageUrls) {
                        if (url != null && !url.trim().isEmpty()) {
                            allImages.add(url);
                        }
                    }
                    category.setImages(allImages);
                    model.addAttribute("categoryImages", allImages);
                } else {
                    model.addAttribute("categoryImages", new ArrayList<>());
                }
                return "category-form";
            }

            if (category.getStockAvailability() == null) {
                category.setStockAvailability(true);
            }
            if (category.getStatus() == null) {
                category.setStatus("Active");
            }

            // Attribute (dropdown)
            if (attributeId != null) {
                category.setAttribute(attributeRepository.findById(attributeId).orElse(null));
            } else {
                category.setAttribute(null);
            }
            
            // Images are now uploaded via AJAX, so we only need to handle URLs
            // Main image URL is already in category.mainImage from the form
            // Gallery image URLs are in imageUrls array
            
            // Handle gallery image URLs (uploaded via AJAX)
            List<String> allImages = new ArrayList<>();
            if (imageUrls != null && imageUrls.length > 0) {
                for (String url : imageUrls) {
                    if (url != null && !url.trim().isEmpty()) {
                        allImages.add(url);
                    }
                }
            }
            
            if (!allImages.isEmpty()) {
                category.setImages(allImages);
            }
            
            // Calculate offered price if percentage is provided
            if (category.getOfferedPercentage() != null && category.getPrice() != null) {
                double discount = category.getPrice() * (category.getOfferedPercentage() / 100.0);
                category.setOfferedPrice(category.getPrice() - discount);
            }
            
            categoryRepository.save(category);
            redirectAttributes.addFlashAttribute("successMessage", "Category saved successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMessage", "Error saving category: " + e.getMessage() + ". Please check all required fields are filled.");
            return "redirect:/admin/categories/add";
        }
        
        return "redirect:/admin/categories";
    }

    @GetMapping("/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (productRepository.existsByCategories_Id(id)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cannot delete category because it is associated with one or more products.");
            return "redirect:/admin/categories";
        }
        categoryRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Category deleted successfully.");
        return "redirect:/admin/categories";
    }

    @GetMapping("/add")
    public String showAddCategoryForm(Model model) {
        Category category = new Category();
        category.setStockAvailability(true);
        category.setStatus("Active");
        model.addAttribute("category", category);
        model.addAttribute("allAttributes", attributeRepository.findAll());
        return "category-form";
    }

    @GetMapping("/{id}/edit")
    public String editCategory(@PathVariable Long id, Model model) {
        Category category = categoryRepository.findById(id).orElseThrow();
        
        // Ensure images are loaded (debugging)
        if (category.getImages() == null) {
            category.setImages(new ArrayList<>());
        }
        
        // Force load images by accessing them (for lazy loading)
        List<String> images = category.getImages();
        if (images == null) {
            images = new ArrayList<>();
            category.setImages(images);
        }
        
        System.out.println("Category ID: " + category.getId());
        System.out.println("Category Images Count: " + images.size());
        images.forEach(img -> System.out.println("Image URL: " + img));
        
        // Explicitly add images to model to ensure they're available in template
        model.addAttribute("category", category);
        model.addAttribute("categoryImages", images); // Add as separate attribute for easier access
        model.addAttribute("allAttributes", attributeRepository.findAll());
        
        return "category-form";
    }

    @PostMapping("/{id}")
    public String updateCategory(@PathVariable Long id, 
                                @ModelAttribute Category category, 
                                @RequestParam(required = false) String[] imageUrls,
                                @RequestParam(required = false) Long attributeId,
                                HttpServletRequest request,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        try {
            // SKU uniqueness guard for update (exclude self)
            if (category.getSku() != null && categoryRepository.existsBySkuAndIdNot(category.getSku(), id)) {
                // Retain all entered values, clear only SKU, and show error on same page
                category.setId(id);
                category.setSku("");
                model.addAttribute("errorMessage", "SKU already exists. Please use a different SKU.");
                model.addAttribute("category", category);
                model.addAttribute("allAttributes", attributeRepository.findAll());

                // Retain uploaded images shown on the page
                List<String> allImages = new ArrayList<>();
                if (imageUrls != null && imageUrls.length > 0) {
                    for (String url : imageUrls) {
                        if (url != null && !url.trim().isEmpty()) {
                            allImages.add(url);
                        }
                    }
                } else {
                    // Fall back to existing images from DB if the request didn't contain imageUrls
                    Category existingCategory = categoryRepository.findById(id).orElseThrow();
                    if (existingCategory.getImages() != null) {
                        allImages.addAll(existingCategory.getImages());
                    }
                    // Preserve main image if form sent empty
                    if ((category.getMainImage() == null || category.getMainImage().trim().isEmpty())
                            && existingCategory.getMainImage() != null) {
                        category.setMainImage(existingCategory.getMainImage());
                    }
                }
                category.setImages(allImages);
                model.addAttribute("categoryImages", allImages);

                return "category-form";
            }

            // Load existing category to preserve existing data
            Category existingCategory = categoryRepository.findById(id).orElseThrow();
            
            // Update fields from form
            category.setId(id);
            
            if (category.getStockAvailability() == null) {
                category.setStockAvailability(true);
            }

            // Attribute (dropdown)
            if (attributeId != null) {
                category.setAttribute(attributeRepository.findById(attributeId).orElse(null));
            } else {
                category.setAttribute(null);
            }
            
            // Images are now uploaded via AJAX, so we only need to handle URLs
            // Main image URL is already in category.mainImage from the form
            // Gallery image URLs are in imageUrls array
            
            // Handle gallery image URLs (uploaded via AJAX)
            // Only update images if new URLs are provided
            if (imageUrls != null && imageUrls.length > 0) {
                List<String> allImages = new ArrayList<>();
                for (String url : imageUrls) {
                    if (url != null && !url.trim().isEmpty()) {
                        allImages.add(url);
                    }
                }
                category.setImages(allImages);
            } else {
                // Preserve existing images if no new images are provided
                if (existingCategory.getImages() != null) {
                    category.setImages(existingCategory.getImages());
                } else {
                    category.setImages(new ArrayList<>());
                }
            }
            
            // Calculate offered price if percentage is provided
            if (category.getOfferedPercentage() != null && category.getPrice() != null) {
                double discount = category.getPrice() * (category.getOfferedPercentage() / 100.0);
                category.setOfferedPrice(category.getPrice() - discount);
            }
            
            categoryRepository.save(category);
            redirectAttributes.addFlashAttribute("successMessage", "Category updated successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating category: " + e.getMessage() + ". Please check all required fields are filled.");
            return "redirect:/admin/categories/" + id + "/edit";
        }
        
        return "redirect:/admin/categories";
    }
}

