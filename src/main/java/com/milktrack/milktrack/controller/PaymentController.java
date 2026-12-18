
package com.milktrack.milktrack.controller;

import com.milktrack.milktrack.service.PaymentService;
import com.milktrack.milktrack.service.VendorService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

@Controller
public class PaymentController {

    private final PaymentService paymentService;
    private final VendorService vendorService;

    public PaymentController(
            PaymentService paymentService,
            VendorService vendorService) {

        this.paymentService = paymentService;
        this.vendorService = vendorService;
    }

    // Display monthly payment dashboard
    @GetMapping("/payments")
    public String showPayments(
            @RequestParam(required = false) Integer vendorId,
            @RequestParam(required = false) String month,
            Model model) {

        YearMonth selectedMonth = (month == null || month.isBlank())
                ? YearMonth.now()
                : YearMonth.parse(month);

        LocalDate monthDate = selectedMonth.atDay(1);

        model.addAttribute("vendors", vendorService.getAllVendors());
        model.addAttribute("selectedMonth", selectedMonth.toString());

        model.addAttribute(
                "isCurrentMonth",
                selectedMonth.equals(YearMonth.now())
        );

        model.addAttribute("selectedVendorId", vendorId);

        if (vendorId != null) {

            model.addAttribute(
                    "selectedVendor",
                    vendorService.getVendorById(vendorId)
            );

            model.addAttribute(
                    "earnings",
                    paymentService.getMonthlyEarnings(vendorId, monthDate)
            );

            model.addAttribute(
                    "paid",
                    paymentService.getMonthlyPaidAmount(vendorId, monthDate)
            );

            model.addAttribute(
                    "pending",
                    paymentService.getPendingAmount(vendorId, monthDate)
            );

            model.addAttribute(
                    "paymentHistory",
                    paymentService.getMonthlyPaymentHistory(vendorId, monthDate)
            );
        }

        return "payments";
    }

    // Record a partial payment for the current month
    @PostMapping("/payments/add")
    public String addPayment(
            @RequestParam Integer vendorId,
            @RequestParam BigDecimal amount,
            @RequestParam String paymentMode,
            @RequestParam(required = false) String remarks,
            @RequestParam String month,
            RedirectAttributes redirectAttributes) {

        try {

            YearMonth selectedMonth = YearMonth.parse(month);

            if (!selectedMonth.equals(YearMonth.now())) {
                throw new IllegalArgumentException(
                        "New payments can only be recorded for the current month."
                );
            }

            paymentService.recordPayment(
                    vendorId,
                    amount,
                    paymentMode,
                    remarks
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Payment recorded successfully!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/payments?vendorId=" + vendorId
                + "&month=" + month;
    }
}
