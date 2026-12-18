
package com.milktrack.milktrack.controller;

import com.milktrack.milktrack.service.BuyerPaymentService;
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
public class BuyerPaymentController {

    private final BuyerPaymentService buyerPaymentService;
    private final BuyerService buyerService;

    public BuyerPaymentController(
            BuyerPaymentService buyerPaymentService,
            BuyerService buyerService) {

        this.buyerPaymentService = buyerPaymentService;
        this.buyerService = buyerService;
    }

    // Display monthly buyer billing page
    @GetMapping("/buyers/billing")
    public String showBillingPage(
            @RequestParam(required = false) Integer buyerId,
            @RequestParam(required = false) String month,
            Model model) {

        LocalDate selectedMonth;

        if (month == null || month.isBlank()) {
            selectedMonth = LocalDate.now().withDayOfMonth(1);
        } else {
            selectedMonth = LocalDate.parse(month + "-01");
        }

        model.addAttribute(
                "buyers",
                buyerService.getActiveBuyers()
        );

        model.addAttribute("selectedBuyerId", buyerId);

        model.addAttribute(
                "selectedMonth",
                selectedMonth.toString().substring(0, 7)
        );

        if (buyerId != null) {

            model.addAttribute(
                    "monthlyBill",
                    buyerPaymentService.getMonthlyBill(
                            buyerId,
                            selectedMonth
                    )
            );

            model.addAttribute(
                    "monthlyLitres",
                    buyerPaymentService.getMonthlyLitres(
                            buyerId,
                            selectedMonth
                    )
            );

            model.addAttribute(
                    "monthlyPaid",
                    buyerPaymentService.getMonthlyPaidAmount(
                            buyerId,
                            selectedMonth
                    )
            );

            model.addAttribute(
                    "pendingAmount",
                    buyerPaymentService.getPendingAmount(
                            buyerId,
                            selectedMonth
                    )
            );

            model.addAttribute(
                    "paymentHistory",
                    buyerPaymentService.getMonthlyPaymentHistory(
                            buyerId,
                            selectedMonth
                    )
            );
        }

        return "buyer-billing";
    }

    // Record monthly buyer payment
    @PostMapping("/buyers/billing/payment")
    public String recordPayment(
            @RequestParam Integer buyerId,
            @RequestParam String month,
            @RequestParam BigDecimal amount,
            @RequestParam String paymentMode,
            @RequestParam(required = false) String remarks,
            RedirectAttributes redirectAttributes) {

        try {

            LocalDate selectedMonth =
                    LocalDate.parse(month + "-01");

            buyerPaymentService.recordPayment(
                    buyerId,
                    amount,
                    paymentMode,
                    remarks,
                    selectedMonth
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Monthly buyer payment recorded successfully!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/buyers/billing?buyerId="
                + buyerId + "&month=" + month;
    }
}
