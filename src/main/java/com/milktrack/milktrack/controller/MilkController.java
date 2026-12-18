
package com.milktrack.milktrack.controller;

import com.milktrack.milktrack.entity.MilkCollection;

import com.milktrack.milktrack.service.MilkCalculationService;
import com.milktrack.milktrack.service.MilkCollectionService;
import com.milktrack.milktrack.service.VendorService;
import com.milktrack.milktrack.service.PaymentService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;

@Controller
public class MilkController {

    private final MilkCalculationService calculationService;
    private final MilkCollectionService collectionService;
    private final VendorService vendorService;
    private final PaymentService paymentService;

    public MilkController(
            MilkCalculationService calculationService,
            MilkCollectionService collectionService,
            VendorService vendorService,
            PaymentService paymentService) {

        this.calculationService = calculationService;
        this.collectionService = collectionService;
        this.vendorService = vendorService;
        this.paymentService = paymentService;
    }

    // Add common dashboard data
    private void addDashboardData(Model model) {

        model.addAttribute("vendors", vendorService.getActiveVendors());

        model.addAttribute("collections", collectionService.getTodayCollections());

        model.addAttribute("todayLitres",
                collectionService.getTodayTotalLitres());

        model.addAttribute("todayAmount",
                collectionService.getTodayTotalAmount());

        model.addAttribute("totalVendors",
                vendorService.getAllVendors().size());

        BigDecimal pendingPayments =
                paymentService.getTotalPendingForCurrentMonth();

        model.addAttribute("pendingPayments", pendingPayments);

        model.addAttribute("maxCollectionDate", LocalDate.now());
    }

    // Add daily milk report data
    private void addDailyReportData(Model model, LocalDate selectedDate) {

        BigDecimal morningLitres =
                collectionService.getDailySessionLitres(
                        selectedDate, "Morning");

        BigDecimal morningAmount =
                collectionService.getDailySessionAmount(
                        selectedDate, "Morning");

        BigDecimal eveningLitres =
                collectionService.getDailySessionLitres(
                        selectedDate, "Evening");

        BigDecimal eveningAmount =
                collectionService.getDailySessionAmount(
                        selectedDate, "Evening");

        BigDecimal totalLitres =
                morningLitres.add(eveningLitres);

        BigDecimal totalAmount =
                morningAmount.add(eveningAmount);

        model.addAttribute("selectedReportDate", selectedDate);
        model.addAttribute("maxReportDate", LocalDate.now());

        model.addAttribute("morningLitres", morningLitres);
        model.addAttribute("morningAmount", morningAmount);

        model.addAttribute("eveningLitres", eveningLitres);
        model.addAttribute("eveningAmount", eveningAmount);

        model.addAttribute("dailyTotalLitres", totalLitres);
        model.addAttribute("dailyTotalAmount", totalAmount);
    }

    // Dashboard
    @GetMapping("/")
    public String home(
            @RequestParam(required = false) String reportDate,
            Model model) {

        addDashboardData(model);

        LocalDate selectedDate = LocalDate.now();

        if (reportDate != null && !reportDate.isBlank()) {

            try {
                selectedDate = LocalDate.parse(reportDate);

                if (selectedDate.isAfter(LocalDate.now())) {
                    selectedDate = LocalDate.now();
                }

            } catch (Exception e) {
                selectedDate = LocalDate.now();
            }
        }

        addDailyReportData(model, selectedDate);

        return "index";
    }

    // Existing milk calculation
    @PostMapping("/calculate")
    public String calculate(
            @RequestParam String vendorName,
            @RequestParam String session,
            @RequestParam double litres,
            @RequestParam double fat,
            Model model) {

        addDashboardData(model);
        addDailyReportData(model, LocalDate.now());

        if (vendorName.isBlank() || litres <= 0 || fat <= 0) {

            model.addAttribute(
                    "error",
                    "Please enter valid collection details."
            );

            return "index";
        }

        double rate = calculationService.calculateRate(fat);

        double total = calculationService.calculateTotal(litres, rate);

        model.addAttribute("vendorName", vendorName);
        model.addAttribute("session", session);
        model.addAttribute("litres", litres);
        model.addAttribute("fat", fat);
        model.addAttribute("rate", rate);
        model.addAttribute("total", total);

        return "index";
    }

    // Save new milk collection with selected date
    @PostMapping("/collections/add")
    public String saveCollection(
            @RequestParam Integer vendorId,
            @RequestParam String session,
            @RequestParam BigDecimal litres,
            @RequestParam BigDecimal fat,
            @RequestParam String collectionDate,
            Model model) {

        try {

            LocalDateTime dateTime =
                    LocalDate.parse(collectionDate).atStartOfDay();

            MilkCollection collection =
                    collectionService.saveCollection(
                            vendorId,
                            session,
                            litres,
                            fat,
                            dateTime
                    );

            model.addAttribute(
                    "vendorName",
                    collection.getVendor().getName()
            );

            model.addAttribute("session", collection.getSession());
            model.addAttribute("litres", collection.getLitres());
            model.addAttribute("fat", collection.getFat());
            model.addAttribute("rate", collection.getRate());
            model.addAttribute("total", collection.getTotalAmount());

            model.addAttribute(
                    "success",
                    "Milk collection saved successfully!"
            );

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());

        } catch (Exception e) {

            model.addAttribute(
                    "error",
                    "Invalid collection date. Please try again."
            );
        }

        addDashboardData(model);
        addDailyReportData(model, LocalDate.now());

        return "index";
    }

    // Display collection editing page
    @GetMapping("/collections/edit/{id}")
    public String showEditCollection(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            MilkCollection collection =
                    collectionService.getCollectionById(id);

            model.addAttribute("collection", collection);

            model.addAttribute("vendors", vendorService.getAllVendors());

            return "edit-collection";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/";
        }
    }

    // Update existing collection
    @PostMapping("/collections/update/{id}")
    public String updateCollection(
            @PathVariable Long id,
            @RequestParam String session,
            @RequestParam BigDecimal litres,
            @RequestParam BigDecimal fat,
            @RequestParam String collectionDate,
            @RequestParam(required = false) Integer vendorId,
            @RequestParam(required = false) String month,
            RedirectAttributes redirectAttributes) {

        try {

            LocalDateTime dateTime =
                    LocalDate.parse(collectionDate).atStartOfDay();

            collectionService.updateCollection(
                    id,
                    session,
                    litres,
                    fat,
                    dateTime
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Milk collection updated successfully!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/collections/edit/" + id;

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Invalid collection date. Please try again."
            );

            return "redirect:/collections/edit/" + id;
        }

        // Return to the same vendor's monthly report
        if (vendorId != null && month != null && !month.isBlank()) {

            try {

                YearMonth selectedMonth = YearMonth.parse(month);

                return "redirect:/reports?vendorId="
                        + vendorId
                        + "&month="
                        + selectedMonth;

            } catch (Exception e) {
                // Invalid report parameters: return to dashboard.
            }
        }

        return "redirect:/";
    }

    // Delete milk collection
    @PostMapping("/collections/delete/{id}")
    public String deleteCollection(
            @PathVariable Long id,
            @RequestParam(required = false) Integer vendorId,
            @RequestParam(required = false) String month,
            RedirectAttributes redirectAttributes) {

        try {

            collectionService.deleteCollection(id);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Milk collection deleted successfully!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        // Return to the same monthly vendor report
        if (vendorId != null && month != null && !month.isBlank()) {

            try {

                YearMonth selectedMonth = YearMonth.parse(month);

                return "redirect:/reports?vendorId="
                        + vendorId
                        + "&month="
                        + selectedMonth;

            } catch (Exception e) {
                // Invalid report parameters: return to dashboard.
            }
        }

        return "redirect:/";
    }
}
