package my.utm.payout.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import my.utm.payout.domain.Reinvestment;
import my.utm.payout.domain.ReinvestmentAlert;

/**
 * M2 Reinvestment Insights (Ezmir).
 * Reads the reinvestments owned by M6 (same pair) and summarises them for the customer.
 */
@Service
public class InsightService {

    private final ReinvestmentService reinvestmentService;

    public InsightService(ReinvestmentService reinvestmentService) {
        this.reinvestmentService = reinvestmentService;
    }

    /** Cancelled reinvestments are not counted as money invested. */
    private List<Reinvestment> notCancelled() {
        return reinvestmentService.findMine().stream().filter(r -> !r.status().equals("Cancelled")).toList();
    }

    // ---------- UC004 Portfolio dashboard ----------

    public BigDecimal totalReinvested() {
        return notCancelled().stream().map(Reinvestment::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<String, BigDecimal> amountByProduct() {
        Map<String, BigDecimal> totals = new LinkedHashMap<>();
        for (Reinvestment r : notCancelled()) {
            totals.merge(r.productName(), r.amount(), BigDecimal::add);
        }
        return totals;
    }

    public Map<String, Long> countByStatus() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (String status : reinvestmentService.statuses()) {
            counts.put(status, reinvestmentService.findMine().stream().filter(r -> r.status().equals(status)).count());
        }
        return counts;
    }

    // ---------- UC005 History analysis ----------

    /** Every filter is optional: null or blank means "no filter". */
    public List<Reinvestment> history(String product, String status, LocalDate from, LocalDate to) {
        return reinvestmentService.findMine().stream()
                .filter(r -> product == null || product.isBlank() || r.productName().equals(product))
                .filter(r -> status == null || status.isBlank() || r.status().equals(status))
                .filter(r -> from == null || !r.requestedOn().isBefore(from))
                .filter(r -> to == null || !r.requestedOn().isAfter(to))
                .toList();
    }

    public List<String> productNames() {
        return reinvestmentService.findMine().stream().map(Reinvestment::productName).distinct().sorted().toList();
    }

    public List<String> statuses() {
        return reinvestmentService.statuses();
    }

    // ---------- UC006 Status alerts ----------

    /** One alert for every reinvestment that is approved, active or cancelled. The two newest are unread. */
    public List<ReinvestmentAlert> alerts() {
        List<ReinvestmentAlert> alerts = new ArrayList<>();
        for (Reinvestment r : reinvestmentService.findMine()) {
            String amount = "RM " + r.amount();
            String message = switch (r.status()) {
                case "Approved" -> "Your reinvestment of " + amount + " into " + r.productName() + " was approved.";
                case "Active" -> "Your " + r.productName() + " reinvestment of " + amount + " is now active. Coverage has started.";
                case "Cancelled" -> "Your reinvestment into " + r.productName() + " was cancelled. " + amount + " returned to your eWallet.";
                default -> null;
            };
            if (message != null) {
                alerts.add(new ReinvestmentAlert(r.requestedOn().plusDays(2).atTime(9, 30), r.reference(), r.status(), message, false));
            }
        }
        alerts.sort(Comparator.comparing(ReinvestmentAlert::time).reversed());
        for (int i = 0; i < Math.min(2, alerts.size()); i++) {
            ReinvestmentAlert a = alerts.get(i);
            alerts.set(i, new ReinvestmentAlert(a.time(), a.reference(), a.status(), a.message(), true));
        }
        return alerts;
    }
}
