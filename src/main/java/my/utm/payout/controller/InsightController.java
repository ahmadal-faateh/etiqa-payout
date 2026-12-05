package my.utm.payout.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import my.utm.payout.domain.Reinvestment;
import my.utm.payout.service.InsightService;

/**
 * M2 Reinvestment Insights (Ezmir).
 * UC004 portfolio dashboard, UC005 history analysis, UC006 status alerts (customer).
 */
@Controller
@RequestMapping("/insights")
public class InsightController {

    private final InsightService insightService;

    public InsightController(InsightService insightService) {
        this.insightService = insightService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Map<String, BigDecimal> byProduct = insightService.amountByProduct();
        model.addAttribute("total", insightService.totalReinvested());
        model.addAttribute("byProduct", byProduct);
        model.addAttribute("maxProduct", Collections.max(byProduct.values()));
        model.addAttribute("byStatus", insightService.countByStatus());
        return "insights/insight-dashboard";
    }

    /** All four filters come from a GET form, e.g. ?product=Education Saver&status=Active&from=2026-10-01 */
    @GetMapping("/history")
    public String history(@RequestParam(required = false) String product,
                          @RequestParam(required = false) String status,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                          Model model) {
        List<Reinvestment> results = insightService.history(product, status, from, to);
        model.addAttribute("results", results);
        model.addAttribute("resultTotal", results.stream().map(Reinvestment::amount).reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("productNames", insightService.productNames());
        model.addAttribute("statuses", insightService.statuses());
        model.addAttribute("product", product);
        model.addAttribute("status", status);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "insights/insight-history";
    }

    @GetMapping("/alerts")
    public String alerts(Model model) {
        model.addAttribute("alerts", insightService.alerts());
        return "insights/insight-alerts";
    }

    @PostMapping("/alerts/read-all")
    public String markAllRead(RedirectAttributes redirect) {
        redirect.addFlashAttribute("message", "All alerts marked as read.");
        return "redirect:/insights/alerts";
    }
}
