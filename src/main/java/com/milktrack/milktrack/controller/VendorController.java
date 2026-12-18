
package com.milktrack.milktrack.controller;

import com.milktrack.milktrack.entity.Vendor;
import com.milktrack.milktrack.service.VendorService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class VendorController {

    private final VendorService vendorService;

    public VendorController(VendorService vendorService) {
        this.vendorService = vendorService;
    }

    // Display vendor registration page
    @GetMapping("/vendors")
    public String showVendors(Model model) {

        model.addAttribute("vendor", new Vendor());
        model.addAttribute("vendors", vendorService.getAllVendors());

        return "vendors";
    }

    // Register a new vendor
    @PostMapping("/vendors/add")
    public String addVendor(
            @ModelAttribute Vendor vendor,
            RedirectAttributes redirectAttributes) {

        try {
            vendorService.addVendor(vendor);

            redirectAttributes.addFlashAttribute(
                "success",
                "Vendor registered successfully!"
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/vendors";
    }

    // Display edit vendor page
    @GetMapping("/vendors/edit/{id}")
    public String showEditVendor(
            @PathVariable Integer id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            model.addAttribute("vendor", vendorService.getVendorById(id));
            return "edit-vendor";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/vendors";
        }
    }

    // Save edited vendor details
    @PostMapping("/vendors/update/{id}")
    public String updateVendor(
            @PathVariable Integer id,
            @ModelAttribute Vendor vendor,
            RedirectAttributes redirectAttributes) {

        try {
            vendorService.updateVendor(id, vendor);

            redirectAttributes.addFlashAttribute(
                "success",
                "Vendor details updated successfully!"
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/vendors/edit/" + id;
        }

        return "redirect:/vendors";
    }

    // Deactivate vendor
    @PostMapping("/vendors/deactivate/{id}")
    public String deactivateVendor(
            @PathVariable Integer id,
            RedirectAttributes redirectAttributes) {

        try {
            vendorService.deactivateVendor(id);

            redirectAttributes.addFlashAttribute(
                "success",
                "Vendor deactivated successfully!"
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/vendors";
    }

    // Activate vendor
    @PostMapping("/vendors/activate/{id}")
    public String activateVendor(
            @PathVariable Integer id,
            RedirectAttributes redirectAttributes) {

        try {
            vendorService.activateVendor(id);

            redirectAttributes.addFlashAttribute(
                "success",
                "Vendor activated successfully!"
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/vendors";
    }
}
