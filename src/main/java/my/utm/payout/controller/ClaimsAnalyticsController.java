package my.utm.payout.controller;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import my.utm.payout.domain.ClaimTrend;
import my.utm.payout.service.ClaimService;
import my.utm.payout.service.ClaimsAnalyticsService;

/**
 * M8 Claims Analytics (Harith).
 * UC022 status dashboard and UC023 processing time (claims officer), UC024 trend report (admin).
 */
@Controller
@RequestMapping("/claims-analytics")
public class ClaimsAnalyticsController {

    private final ClaimsAnalyticsService analyticsService;
    private final ClaimService claimService;

    public ClaimsAnalyticsController(ClaimsAnalyticsService analyticsService, ClaimService claimService) {
        this.analyticsService = analyticsService;
        this.claimService = claimService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Map<String, Long> byStatus = analyticsService.countByStatus();
        Map<String, Long> byType = analyticsService.countByType();
        model.addAttribute("byStatus", byStatus);
        model.addAttribute("byType", byType);
        model.addAttribute("maxStatus", Collections.max(byStatus.values()));
        model.addAttribute("maxType", Collections.max(byType.values()));
        model.addAttribute("totalClaims", claimService.findAll().size());
        model.addAttribute("openClaims", claimService.reviewQueue().size());
        return "claims-analytics/claims-dashboard";
    }

    @GetMapping("/processing-time")
    public String processingTime(Model model) {
        Map<String, Double> byType = analyticsService.averageDaysByType();
        model.addAttribute("averageDays", analyticsService.averageReviewDays());
        model.addAttribute("byType", byType);
        model.addAttribute("maxDays", Collections.max(byType.values()));
        model.addAttribute("overdue", analyticsService.overdueClaims());
        model.addAttribute("slaDays", ClaimsAnalyticsService.SLA_DAYS);
        return "claims-analytics/processing-time";
    }

    @GetMapping("/trend")
    public String trend(Model model) {
        List<ClaimTrend> trend = analyticsService.monthlyTrend();
        model.addAttribute("trend", trend);
        model.addAttribute("maxSubmitted", trend.stream().mapToInt(ClaimTrend::submitted).max().orElse(1));
        model.addAttribute("totalSubmitted", trend.stream().mapToInt(ClaimTrend::submitted).sum());
        model.addAttribute("latest", trend.get(trend.size() - 1));
        return "claims-analytics/claims-trend";
    }

    @GetMapping("/trend/export")
    public String exportTrend(RedirectAttributes redirect) {
        redirect.addFlashAttribute("message", "Export is not available yet.");
        return "redirect:/claims-analytics/trend";
    }
}
