package my.utm.payout.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import my.utm.payout.domain.Payout;
import my.utm.payout.domain.PayoutReportRow;
import my.utm.payout.domain.ReconciliationItem;
import my.utm.payout.domain.TimelineStep;

/**
 * M4 Payout & Reconciliation Analysis (Faateh).
 * Reads the payout data owned by M5 (same pair) and turns it into
 * timelines, reconciliation results and monthly reports.
 */
@Service
public class PayoutAnalysisService {

    private final PayoutService payoutService;

    public PayoutAnalysisService(PayoutService payoutService) {
        this.payoutService = payoutService;
    }

    // ---------- UC010 Payout timeline (customer) ----------

    public List<Payout> customerPayouts() {
        return payoutService.payoutsFor(PayoutService.DEMO_CUSTOMER);
    }

    /** Builds the 4 steps of a payout. Steps 3 and 4 are done only when the payout is Credited. */
    public List<TimelineStep> timeline(Payout payout) {
        LocalDateTime created = payout.createdOn().atTime(10, 0);
        boolean credited = payout.status().equals("Credited");
        boolean failed = payout.status().equals("Failed");

        List<TimelineStep> steps = new ArrayList<>();
        steps.add(new TimelineStep(payout.sourceType() + " approved",
                "Source reference " + payout.sourceRef(), created.minusDays(1).withHour(15), true));
        steps.add(new TimelineStep("Payout record created",
                payout.payoutNo() + " created by the finance team", created, true));
        steps.add(new TimelineStep("Credited to eWallet",
                credited ? "Money added to your eWallet balance"
                        : failed ? "Credit failed. The finance team will retry." : "Waiting for the finance team to credit",
                credited ? created.plusDays(1).withHour(9) : null, credited));
        steps.add(new TimelineStep("Ready to withdraw or reinvest",
                credited ? "You can now withdraw to your bank or reinvest" : "Available after the credit",
                credited ? created.plusDays(1).withHour(9) : null, credited));
        return steps;
    }

    // ---------- UC011 Reconciliation (financial officer) ----------

    public List<ReconciliationItem> reconciliation() {
        return List.of(
                new ReconciliationItem("PAY-2026-1108", "Claim payout credit", new BigDecimal("2850.00"), new BigDecimal("2850.00"), "Matched"),
                new ReconciliationItem("PAY-2026-1101", "Surplus sharing credit", new BigDecimal("95.40"), new BigDecimal("95.40"), "Matched"),
                new ReconciliationItem("PAY-2026-1090", "Surplus sharing credit", new BigDecimal("180.50"), new BigDecimal("180.50"), "Matched"),
                new ReconciliationItem("WD-2026-0381", "Withdrawal to Maybank", new BigDecimal("500.00"), new BigDecimal("500.00"), "Matched"),
                new ReconciliationItem("PAY-2026-1097", "Cashback credit", new BigDecimal("60.00"), new BigDecimal("6.00"), "Amount Mismatch"),
                new ReconciliationItem("WD-2026-0374", "Withdrawal to Hong Leong Bank", new BigDecimal("150.00"), null, "Missing In Bank"),
                new ReconciliationItem("BNK-88412", "Unknown bank credit", null, new BigDecimal("75.00"), "Missing In Ledger"));
    }

    // ---------- UC012 Monthly payout report (financial officer) ----------

    private final List<PayoutReportRow> reportRows = List.of(
            new PayoutReportRow("2026-09", "Claim", 38, new BigDecimal("98760.00")),
            new PayoutReportRow("2026-09", "Refund", 12, new BigDecimal("6430.00")),
            new PayoutReportRow("2026-09", "Surplus sharing", 25, new BigDecimal("2310.00")),
            new PayoutReportRow("2026-09", "Cashback", 70, new BigDecimal("4200.00")),
            new PayoutReportRow("2026-10", "Claim", 41, new BigDecimal("112300.00")),
            new PayoutReportRow("2026-10", "Refund", 15, new BigDecimal("8240.00")),
            new PayoutReportRow("2026-10", "Surplus sharing", 30, new BigDecimal("2850.00")),
            new PayoutReportRow("2026-10", "Cashback", 78, new BigDecimal("4680.00")),
            new PayoutReportRow("2026-11", "Claim", 46, new BigDecimal("128450.00")),
            new PayoutReportRow("2026-11", "Refund", 18, new BigDecimal("9870.00")),
            new PayoutReportRow("2026-11", "Surplus sharing", 120, new BigDecimal("11460.50")),
            new PayoutReportRow("2026-11", "Cashback", 85, new BigDecimal("5100.00")));

    public List<String> reportMonths() {
        return List.of("2026-11", "2026-10", "2026-09");
    }

    public List<PayoutReportRow> reportFor(String month) {
        return reportRows.stream().filter(r -> r.month().equals(month)).toList();
    }

    /** Total paid out per month, oldest first, for the column chart. */
    public Map<String, BigDecimal> monthlyTotals() {
        Map<String, BigDecimal> totals = new LinkedHashMap<>();
        for (PayoutReportRow row : reportRows) {
            totals.merge(row.month(), row.total(), BigDecimal::add);
        }
        return totals;
    }
}
