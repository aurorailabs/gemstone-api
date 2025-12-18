package com.gemstone.gemstone_api.controller;

import com.gemstone.gemstone_api.model.Attribute;
import com.gemstone.gemstone_api.repository.AttributeRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/admin/attributes")
public class AttributeController {

    @Autowired
    private AttributeRepository attributeRepository;

    @ModelAttribute
    public void addActiveMenu(Model model, HttpServletRequest request) {
        model.addAttribute("activeMenu", "attributes");
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("attributes", attributeRepository.findAll());
        return "attributes";
    }

    @GetMapping("/add")
    public String add(Model model) {
        Attribute attribute = new Attribute();
        attribute.setStatus("Active");
        model.addAttribute("attribute", attribute);
        return "attribute-form";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        Attribute attribute = attributeRepository.findById(id).orElseThrow();
        model.addAttribute("attribute", attribute);
        return "attribute-form";
    }

    @PostMapping
    public String save(@ModelAttribute Attribute attribute,
                       @RequestParam(value = "attrKey", required = false) String[] keys,
                       @RequestParam(value = "attrValue", required = false) String[] values,
                       RedirectAttributes redirectAttributes) {
        try {
            attribute.setKeyValues(buildMap(keys, values));
            attributeRepository.save(attribute);
            redirectAttributes.addFlashAttribute("successMessage", "Attribute saved successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error saving attribute: " + e.getMessage());
            return "redirect:/admin/attributes/add";
        }
        return "redirect:/admin/attributes";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute Attribute attribute,
                         @RequestParam(value = "attrKey", required = false) String[] keys,
                         @RequestParam(value = "attrValue", required = false) String[] values,
                         RedirectAttributes redirectAttributes) {
        try {
            attribute.setId(id);
            attribute.setKeyValues(buildMap(keys, values));
            attributeRepository.save(attribute);
            redirectAttributes.addFlashAttribute("successMessage", "Attribute updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating attribute: " + e.getMessage());
            return "redirect:/admin/attributes/" + id + "/edit";
        }
        return "redirect:/admin/attributes";
    }

    @GetMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        attributeRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Attribute deleted successfully.");
        return "redirect:/admin/attributes";
    }

    private Map<String, String> buildMap(String[] keys, String[] values) {
        Map<String, String> map = new LinkedHashMap<>();
        if (keys != null && values != null) {
            int len = Math.min(keys.length, values.length);
            for (int i = 0; i < len; i++) {
                String k = keys[i] != null ? keys[i].trim() : "";
                String v = values[i] != null ? values[i].trim() : "";
                if (!k.isEmpty() || !v.isEmpty()) {
                    map.put(k, v);
                }
            }
        }
        return map;
    }
}


