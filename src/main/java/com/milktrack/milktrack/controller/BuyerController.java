
package com.milktrack.milktrack.controller;

import com.milktrack.milktrack.entity.Buyer;

import com.milktrack.milktrack.service.BuyerService;
import com.milktrack.milktrack.service.DailyBuyerPaymentService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
public class BuyerController {

    private final BuyerService buyerService;
    private final DailyBuyerPaymentService dailyPaymentService;

    public BuyerController(
            BuyerService buyerService,
            DailyBuyerPaymentService dailyPaymentService) {

        this.buyerService = buyerService;
        this.dailyPaymentService = dailyPaymentService;
    }

    // Display buyers page
    @GetMapping("/buyers")
    public String showBuyers(Model model) {

        model.addAttribute("buyer", new Buyer());

        model.addAttribute(
                "buyers",
                buyerService.getActiveBuyers()
        );

        model.addAttribute(
                "inactiveBuyers",
                buyerService.getInactiveBuyers()
        );

        model.addAttribute(
                "dailyPayments",
                dailyPaymentService.getAllPayments()
        );

        model.addAttribute(
                "todayDailyTotal",
                dailyPaymentService.getTodayTotal()
        );

        model.addAttribute("today", LocalDate.now());

        return "buyers";
    }

    // Register monthly buyer
    @PostMapping("/buyers/add")
    public String addBuyer(
            @ModelAttribute Buyer buyer,
            RedirectAttributes redirectAttributes) {

        try {

            buyerService.addBuyer(buyer);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Monthly buyer registered successfully!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/buyers";
    }

    // Display edit buyer page
    @GetMapping("/buyers/edit/{id}")
    public String showEditBuyer(
            @PathVariable Integer id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            model.addAttribute(
                    "buyer",
                    buyerService.getBuyerById(id)
            );

            return "edit-buyer";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/buyers";
        }
    }

    // Update buyer details
    @PostMapping("/buyers/update/{id}")
    public String updateBuyer(
            @PathVariable Integer id,
            @ModelAttribute Buyer buyer,
            RedirectAttributes redirectAttributes) {

        try {

            buyerService.updateBuyer(id, buyer);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Buyer details updated successfully!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/buyers/edit/" + id;
        }

        return "redirect:/buyers";
    }

    // Deactivate buyer
    @PostMapping("/buyers/deactivate/{id}")
    public String deactivateBuyer(
            @PathVariable Integer id,
            RedirectAttributes redirectAttributes) {

        try {

            buyerService.deactivateBuyer(id);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Buyer deactivated successfully!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/buyers";
    }

    // Activate buyer
    @PostMapping("/buyers/activate/{id}")
    public String activateBuyer(
            @PathVariable Integer id,
            RedirectAttributes redirectAttributes) {

        try {

            buyerService.activateBuyer(id);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Buyer activated successfully!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/buyers";
    }

    // Record daily buyer amount
    @PostMapping("/buyers/daily-payment")
    public String recordDailyPayment(
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) String paymentMode,
            @RequestParam(required = false) String remarks,
            RedirectAttributes redirectAttributes) {

        try {

            dailyPaymentService.recordPayment(
                    amount,
                    paymentMode,
                    remarks
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Daily buyer payment recorded successfully!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/buyers";
    }
}
