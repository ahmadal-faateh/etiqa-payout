package my.utm.payout.controller;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import my.utm.payout.domain.Payout;
import my.utm.payout.domain.PayoutReportRow;
import my.utm.payout.domain.ReconciliationItem;
import my.utm.payout.service.PayoutAnalysisService;

/**
 * M4 Payout & Reconciliation Analysis (Faateh).
 * UC010 payout timeline (customer), UC011 reconciliation and UC012 payout report (financial officer).
 */
@Controller
@RequestMapping("/payout-analysis")
public class PayoutAnalysisController {

    private final PayoutAnalysisService analysisService;

    public PayoutAnalysisController(PayoutAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    /** ?id=7 selects a payout; without it the newest payout is shown. */
    @GetMapping("/timeline")
    public String timeline(@RequestParam(required = false) Long id, Model model) {
        List<Payout> payouts = analysisService.customerPayouts();
        Payout selected = payouts.stream().filter(p -> p.id().equals(id)).findFirst().orElse(payouts.get(0));
        model.addAttribute("payouts", payouts);
        model.addAttribute("selected", selected);
        model.addAttribute("steps", analysisService.timeline(selected));
        return "payout-analysis/payout-timeline";
    }

    @GetMapping("/reconciliation")
    public String reconciliation(Model model) {
        List<ReconciliationItem> items = analysisService.reconciliation();
        model.addAttribute("items", items);
        model.addAttribute("matched", items.stream().filter(i -> !i.isGap()).count());
        model.addAttribute("gaps", items.stream().filter(ReconciliationItem::isGap).count());
        model.addAttribute("ledgerTotal", items.stream().map(ReconciliationItem::ledgerAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("bankTotal", items.stream().map(ReconciliationItem::bankAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add));
        return "payout-analysis/reconciliation";
    }

    @PostMapping("/reconciliation/run")
    public String runReconciliation(RedirectAttributes redirect) {
        redirect.addFlashAttribute("message", "Reconciliation finished: ledger compared with the bank statement. Gaps are flagged below.");
        return "redirect:/payout-analysis/reconciliation";
    }

    @PostMapping("/reconciliation/{reference}/investigate")
    public String investigate(@PathVariable String reference, RedirectAttributes redirect) {
        redirect.addFlashAttribute("message", reference + " marked for investigation.");
        return "redirect:/payout-analysis/reconciliation";
    }

    @GetMapping("/report")
    public String report(@RequestParam(defaultValue = "2026-11") String month, Model model) {
        List<PayoutReportRow> rows = analysisService.reportFor(month);
        Map<String, BigDecimal> monthlyTotals = analysisService.monthlyTotals();
        model.addAttribute("month", month);
        model.addAttribute("months", analysisService.reportMonths());
        model.addAttribute("rows", rows);
        model.addAttribute("totalCount", rows.stream().mapToInt(PayoutReportRow::count).sum());
        model.addAttribute("totalAmount", rows.stream().map(PayoutReportRow::total).reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("monthlyTotals", monthlyTotals);
        model.addAttribute("maxMonthly", Collections.max(monthlyTotals.values()));
        return "payout-analysis/payout-report";
    }

    @GetMapping("/report/export")
    public String exportReport(@RequestParam String month, RedirectAttributes redirect) {
        redirect.addFlashAttribute("message", "Export is not available yet.");
        redirect.addAttribute("month", month);
        return "redirect:/payout-analysis/report";
    }
}
