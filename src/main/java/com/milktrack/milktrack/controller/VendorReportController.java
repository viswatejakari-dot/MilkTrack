
package com.milktrack.milktrack.controller;

import com.milktrack.milktrack.entity.Vendor;

import com.milktrack.milktrack.service.MilkCollectionService;
import com.milktrack.milktrack.service.PaymentService;
import com.milktrack.milktrack.service.VendorService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

@Controller
public class VendorReportController {

    private final MilkCollectionService collectionService;
    private final PaymentService paymentService;
    private final VendorService vendorService;

    public VendorReportController(
            MilkCollectionService collectionService,
            PaymentService paymentService,
            VendorService vendorService) {

        this.collectionService = collectionService;
        this.paymentService = paymentService;
        this.vendorService = vendorService;
    }

    // Display vendor monthly report
    @GetMapping("/reports")
    public String showVendorReport(
            @RequestParam(required = false) Integer vendorId,
            @RequestParam(required = false) String month,
            Model model) {

        YearMonth selectedMonth =
                (month == null || month.isBlank())
                        ? YearMonth.now()
                        : YearMonth.parse(month);

        LocalDate monthDate = selectedMonth.atDay(1);

        // Load all vendors
        model.addAttribute(
                "vendors",
                vendorService.getAllVendors()
        );

        // Load all milk collections for management
        model.addAttribute(
                "allCollections",
                collectionService.getAllCollections()
        );

        model.addAttribute(
                "selectedMonth",
                selectedMonth.toString()
        );

        model.addAttribute(
                "selectedVendorId",
                vendorId
        );

        if (vendorId != null) {

            Vendor vendor = vendorService.getVendorById(vendorId);

            BigDecimal totalLitres =
                    collectionService.getMonthlyVendorLitres(
                            vendorId,
                            monthDate
                    );

            BigDecimal earnings =
                    paymentService.getMonthlyEarnings(
                            vendorId,
                            monthDate
                    );

            BigDecimal paid =
                    paymentService.getMonthlyPaidAmount(
                            vendorId,
                            monthDate
                    );

            BigDecimal pending = earnings.subtract(paid);

            model.addAttribute("selectedVendor", vendor);

            model.addAttribute("totalLitres", totalLitres);

            model.addAttribute("earnings", earnings);

            model.addAttribute("paid", paid);

            model.addAttribute("pending", pending);

            // Selected vendor's monthly milk collections
            model.addAttribute(
                    "collections",
                    collectionService.getMonthlyVendorCollections(
                            vendorId,
                            monthDate
                    )
            );

            // Selected vendor's monthly payment history
            model.addAttribute(
                    "paymentHistory",
                    paymentService.getMonthlyPaymentHistory(
                            vendorId,
                            monthDate
                    )
            );
        }

        return "reports";
    }
}
