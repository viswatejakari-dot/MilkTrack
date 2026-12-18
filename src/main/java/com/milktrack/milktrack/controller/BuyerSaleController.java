
package com.milktrack.milktrack.controller;

import com.milktrack.milktrack.service.BuyerSaleService;
import com.milktrack.milktrack.service.BuyerService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
public class BuyerSaleController {

    private final BuyerSaleService buyerSaleService;
    private final BuyerService buyerService;

    public BuyerSaleController(
            BuyerSaleService buyerSaleService,
            BuyerService buyerService) {

        this.buyerSaleService = buyerSaleService;
        this.buyerService = buyerService;
    }

    @GetMapping("/buyers/sales")
    public String showBuyerSales(Model model) {

        model.addAttribute("buyers", buyerService.getActiveBuyers());

        model.addAttribute("sales", buyerSaleService.getAllSales());

        model.addAttribute("today", LocalDate.now());

        model.addAttribute("fixedRate", new BigDecimal("90.00"));

        return "buyer-sales";
    }

    @PostMapping("/buyers/sales/add")
    public String addBuyerSale(
            @RequestParam Integer buyerId,
            @RequestParam BigDecimal litres,
            @RequestParam LocalDate saleDate,
            @RequestParam(required = false) BigDecimal adjustedAmount,
            RedirectAttributes redirectAttributes) {

        try {

            buyerSaleService.recordSale(
                    buyerId,
                    litres,
                    saleDate,
                    adjustedAmount
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Monthly buyer milk sale recorded successfully!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/buyers/sales";
    }
}
