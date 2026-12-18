
package com.milktrack.milktrack.controller;

import com.milktrack.milktrack.entity.Buyer;
import com.milktrack.milktrack.service.BuyerService;
import com.milktrack.milktrack.service.BuyerPaymentService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class BuyerReportController {

    private final BuyerService buyerService;
    private final BuyerPaymentService buyerPaymentService;

    public BuyerReportController(
            BuyerService buyerService,
            BuyerPaymentService buyerPaymentService) {

        this.buyerService = buyerService;
        this.buyerPaymentService = buyerPaymentService;
    }

    @GetMapping("/buyers/report")
    public String showBuyerReport(
            @RequestParam(required = false) String month,
            Model model) {

        LocalDate selectedMonth;

        if (month == null || month.isBlank()) {
            selectedMonth = LocalDate.now().withDayOfMonth(1);
        } else {
            selectedMonth = LocalDate.parse(month + "-01");
        }

        List<Buyer> buyers = buyerService.getActiveBuyers();

        List<Map<String, Object>> buyerReports = new ArrayList<>();

        BigDecimal totalLitres = BigDecimal.ZERO;
        BigDecimal totalBill = BigDecimal.ZERO;
        BigDecimal totalPaid = BigDecimal.ZERO;
        BigDecimal totalPending = BigDecimal.ZERO;

        for (Buyer buyer : buyers) {

            Integer buyerId = buyer.getBuyerId();

            BigDecimal litres =
                    buyerPaymentService.getMonthlyLitres(
                            buyerId, selectedMonth);

            BigDecimal bill =
                    buyerPaymentService.getMonthlyBill(
                            buyerId, selectedMonth);

            BigDecimal paid =
                    buyerPaymentService.getMonthlyPaidAmount(
                            buyerId, selectedMonth);

            BigDecimal pending = bill.subtract(paid);

            Map<String, Object> report = new LinkedHashMap<>();

            report.put("buyerId", buyerId);
            report.put("buyerName", buyer.getBuyerName());
            report.put("phoneNumber", buyer.getPhoneNumber());
            report.put("deliverySlot", buyer.getDeliverySlot());
            report.put("litres", litres);
            report.put("bill", bill);
            report.put("paid", paid);
            report.put("pending", pending);

            buyerReports.add(report);

            totalLitres = totalLitres.add(litres);
            totalBill = totalBill.add(bill);
            totalPaid = totalPaid.add(paid);
            totalPending = totalPending.add(pending);
        }

        model.addAttribute("buyerReports", buyerReports);
        model.addAttribute("selectedMonth",
                selectedMonth.toString().substring(0, 7));

        model.addAttribute("totalLitres", totalLitres);
        model.addAttribute("totalBill", totalBill);
        model.addAttribute("totalPaid", totalPaid);
        model.addAttribute("totalPending", totalPending);

        return "buyer-report";
    }
}
