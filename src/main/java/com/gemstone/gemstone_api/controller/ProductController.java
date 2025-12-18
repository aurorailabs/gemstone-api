package com.gemstone.gemstone_api.controller;

import com.gemstone.gemstone_api.model.Category;
import com.gemstone.gemstone_api.model.Product;
import com.gemstone.gemstone_api.repository.AttributeRepository;
import com.gemstone.gemstone_api.repository.CategoryRepository;
import com.gemstone.gemstone_api.repository.PaymentMethodRepository;
import com.gemstone.gemstone_api.repository.ProductRepository;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/products")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private AttributeRepository attributeRepository;

    @Autowired
    private PaymentMethodRepository paymentMethodRepository;

    @ModelAttribute
    public void addActiveMenu(Model model, HttpServletRequest request) {
        model.addAttribute("activeMenu", "products");
    }

    @GetMapping
    public String products(Model model) {
        model.addAttribute("products", productRepository.findAll());
        return "products";
    }

    @PostMapping
    public String addProduct(@ModelAttribute Product product,
                             @RequestParam(required = false) Long[] categoryIds,
                             @RequestParam(required = false) Long attributeId,
                             @RequestParam(required = false) Long paymentMethodId) {
        if (product.getFeaturedProduct() == null) {
            product.setFeaturedProduct(true);
        }

        // Attribute (dropdown)
        if (attributeId != null) {
            product.setAttribute(attributeRepository.findById(attributeId).orElse(null));
        } else {
            product.setAttribute(null);
        }

        // Payment Method (dropdown)
        if (paymentMethodId != null) {
            product.setPaymentMethod(paymentMethodRepository.findById(paymentMethodId).orElse(null));
        } else {
            product.setPaymentMethod(null);
        }

        if (categoryIds != null && categoryIds.length > 0) {
            Set<Category> categories = Arrays.stream(categoryIds)
                    .map(id -> categoryRepository.findById(id).orElse(null))
                    .filter(cat -> cat != null)
                    .collect(Collectors.toSet());
            product.setCategories(categories);
        } else {
            product.setCategories(new HashSet<>());
        }
        productRepository.save(product);
        return "redirect:/admin/products";
    }

    @GetMapping("/{id}/delete")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Product product = productRepository.findById(id).orElse(null);
        if (product != null && product.getCategories() != null && !product.getCategories().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cannot delete product because it has associated categories.");
            return "redirect:/admin/products";
        }
        productRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Product deleted successfully.");
        return "redirect:/admin/products";
    }

    @GetMapping("/add")
    public String showAddProductForm(Model model) {
        Product product = new Product();
        product.setFeaturedProduct(true);
        product.setStatus("Active");
        model.addAttribute("product", product);
        model.addAttribute("allCategories", categoryRepository.findAll());
        model.addAttribute("allCategoriesJson", serializeCategories());
        model.addAttribute("allAttributes", attributeRepository.findAll());
        model.addAttribute("allPaymentMethods", paymentMethodRepository.findAll());
        return "product-form";
    }

    @GetMapping("/{id}/edit")
    public String editProduct(@PathVariable Long id, Model model) {
        Product product = productRepository.findById(id).orElseThrow();
        model.addAttribute("product", product);
        model.addAttribute("allCategories", categoryRepository.findAll());
        model.addAttribute("allCategoriesJson", serializeCategories());
        model.addAttribute("allAttributes", attributeRepository.findAll());
        model.addAttribute("allPaymentMethods", paymentMethodRepository.findAll());
        return "product-form";
    }

    private String serializeCategories() {
        try {
            List<Category> list = categoryRepository.findAll();
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                Category c = list.get(i);
                sb.append("{")
                  .append("\"id\":").append(c.getId() == null ? "null" : c.getId()).append(",")
                  .append("\"name\":").append(quoteJson(c.getName())).append(",")
                  .append("\"title\":").append(quoteJson(getTitleSafe(c)))
                  .append("}");
                if (i < list.size() - 1) {
                    sb.append(",");
                }
            }
            sb.append("]");
            return sb.toString();
        } catch (Exception e) {
            return "[]";
        }
    }

    private String quoteJson(String value) {
        if (value == null) {
            return "null";
        }
        String escaped = value.replace("\\", "\\\\").replace("\"", "\\\"");
        return "\"" + escaped + "\"";
    }

    private String getTitleSafe(Category c) {
        try {
            return c.getTitle();
        } catch (Exception e) {
            return null;
        }
    }

    @PostMapping("/{id}")
    public String updateProduct(@PathVariable Long id,
                                @ModelAttribute Product product,
                                @RequestParam(required = false) Long[] categoryIds,
                                @RequestParam(required = false) Long attributeId,
                                @RequestParam(required = false) Long paymentMethodId) {
        product.setId(id);
        
        if (product.getFeaturedProduct() == null) {
            product.setFeaturedProduct(true);
        }

        // Attribute (dropdown)
        if (attributeId != null) {
            product.setAttribute(attributeRepository.findById(attributeId).orElse(null));
        } else {
            product.setAttribute(null);
        }

        // Payment Method (dropdown)
        if (paymentMethodId != null) {
            product.setPaymentMethod(paymentMethodRepository.findById(paymentMethodId).orElse(null));
        } else {
            product.setPaymentMethod(null);
        }
        
        if (categoryIds != null && categoryIds.length > 0) {
            Set<Category> categories = Arrays.stream(categoryIds)
                    .map(catId -> categoryRepository.findById(catId).orElse(null))
                    .filter(cat -> cat != null)
                    .collect(Collectors.toSet());
            product.setCategories(categories);
        } else {
            product.setCategories(new HashSet<>());
        }
        
        productRepository.save(product);
        return "redirect:/admin/products";
    }
}

