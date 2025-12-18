package com.gemstone.gemstone_api.controller;

import com.gemstone.gemstone_api.model.PaymentMethod;
import com.gemstone.gemstone_api.repository.PaymentMethodRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/payment-methods")
public class PaymentMethodController {

    @Autowired
    private PaymentMethodRepository paymentMethodRepository;

    @ModelAttribute
    public void addActiveMenu(Model model, HttpServletRequest request) {
        model.addAttribute("activeMenu", "payment-methods");
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("paymentMethods", paymentMethodRepository.findAll());
        return "payment-methods";
    }

    @GetMapping("/add")
    public String add(Model model) {
        PaymentMethod pm = new PaymentMethod();
        pm.setStatus("Active");
        model.addAttribute("paymentMethod", pm);
        return "payment-method-form";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        PaymentMethod pm = paymentMethodRepository.findById(id).orElseThrow();
        model.addAttribute("paymentMethod", pm);
        return "payment-method-form";
    }

    @PostMapping
    public String save(@ModelAttribute PaymentMethod paymentMethod, RedirectAttributes redirectAttributes, Model model) {
        try {
            if (paymentMethod.getName() != null && paymentMethodRepository.existsByNameIgnoreCase(paymentMethod.getName().trim())) {
                paymentMethod.setName("");
                model.addAttribute("errorMessage", "Payment method name already exists. Please use a different name.");
                model.addAttribute("paymentMethod", paymentMethod);
                return "payment-method-form";
            }
            paymentMethodRepository.save(paymentMethod);
            redirectAttributes.addFlashAttribute("successMessage", "Payment method saved successfully.");
            return "redirect:/admin/payment-methods";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error saving payment method. Please contact the administrator.");
            return "redirect:/admin/payment-methods/add";
        }
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute PaymentMethod paymentMethod, RedirectAttributes redirectAttributes, Model model) {
        try {
            paymentMethod.setId(id);
            if (paymentMethod.getName() != null && paymentMethodRepository.existsByNameIgnoreCaseAndIdNot(paymentMethod.getName().trim(), id)) {
                paymentMethod.setName("");
                model.addAttribute("errorMessage", "Payment method name already exists. Please use a different name.");
                model.addAttribute("paymentMethod", paymentMethod);
                return "payment-method-form";
            }
            paymentMethodRepository.save(paymentMethod);
            redirectAttributes.addFlashAttribute("successMessage", "Payment method updated successfully.");
            return "redirect:/admin/payment-methods";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating payment method. Please contact the administrator.");
            return "redirect:/admin/payment-methods/" + id + "/edit";
        }
    }

    @GetMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            paymentMethodRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Payment method deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting payment method. Please contact the administrator.");
        }
        return "redirect:/admin/payment-methods";
    }
}


