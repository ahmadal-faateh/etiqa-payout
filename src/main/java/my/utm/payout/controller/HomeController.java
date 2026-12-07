package my.utm.payout.controller;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

import my.utm.payout.config.NavigationMenu;
import my.utm.payout.domain.Claim;
import my.utm.payout.domain.Payout;
import my.utm.payout.domain.ReconciliationItem;
import my.utm.payout.domain.SessionUser;
import my.utm.payout.domain.Withdrawal;
import my.utm.payout.service.ClaimService;
import my.utm.payout.service.ClaimsAnalyticsService;
import my.utm.payout.service.InsightService;
import my.utm.payout.service.PayoutAnalysisService;
import my.utm.payout.service.PayoutService;
import my.utm.payout.service.ProductService;
import my.utm.payout.service.SecurityService;
import my.utm.payout.service.UserService;

/**
 * Shared: the home page after login. It is an overview of "what needs my attention",
 * different for each role. It only READS from the module services (no changes),
 * and every page is still reachable from the shortcuts at the bottom.
 */
@Controller
public class HomeController {

    private final NavigationMenu navigationMenu;
    private final PayoutService payoutService;
    private final PayoutAnalysisService payoutAnalysisService;
    private final ClaimService claimService;
    private final ClaimsAnalyticsService claimsAnalyticsService;
    private final InsightService insightService;
    private final SecurityService securityService;
    private final UserService userService;
    private final ProductService productService;

    public HomeController(NavigationMenu navigationMenu, PayoutService payoutService,
                          PayoutAnalysisService payoutAnalysisService, ClaimService claimService,
                          ClaimsAnalyticsService claimsAnalyticsService, InsightService insightService,
                          SecurityService securityService, UserService userService, ProductService productService) {
        this.navigationMenu = navigationMenu;
        this.payoutService = payoutService;
        this.payoutAnalysisService = payoutAnalysisService;
        this.claimService = claimService;
        this.claimsAnalyticsService = claimsAnalyticsService;
        this.insightService = insightService;
        this.securityService = securityService;
        this.userService = userService;
        this.productService = productService;
    }

    @GetMapping("/home")
    public String home(@SessionAttribute("user") SessionUser user, Model model) {
        // Shortcuts to every page of this role (same links as the sidebar)
        model.addAttribute("groups", navigationMenu.groupedForRole(user.role()));

        switch (user.role()) {
            case CUSTOMER -> addCustomerOverview(model);
            case CLAIMS_OFFICER -> addClaimsOfficerOverview(model);
            case FINANCIAL_OFFICER -> addFinancialOfficerOverview(model);
            case ADMIN -> addAdminOverview(model);
        }
        return "home";
    }

    /** Customer: balance, the payout on its way, open claims, recent activity, unread alerts. */
    private void addCustomerOverview(Model model) {
        model.addAttribute("balance", payoutService.walletBalance());
        model.addAttribute("recent", payoutService.transactions().subList(0, 4));

        // the newest payout that has not reached the wallet yet (null if there is none)
        Payout onTheWay = payoutAnalysisService.customerPayouts().stream()
                .filter(p -> !p.status().equals("Credited")).findFirst().orElse(null);
        model.addAttribute("onTheWay", onTheWay);
        if (onTheWay != null) {
            model.addAttribute("onTheWaySteps", payoutAnalysisService.timeline(onTheWay));
        }

        List<Claim> openClaims = claimService.findMine().stream().filter(Claim::editable).toList();
        model.addAttribute("openClaims", openClaims);
        model.addAttribute("unreadAlerts", insightService.alerts().stream().filter(a -> a.unread()).count());
    }

    /** Claims officer: queue size, overdue claims, average review time, oldest claims first. */
    private void addClaimsOfficerOverview(Model model) {
        List<Claim> queue = claimService.reviewQueue();   // already oldest first
        model.addAttribute("queueCount", queue.size());
        model.addAttribute("queueTop", queue.subList(0, Math.min(5, queue.size())));
        model.addAttribute("overdueCount", claimsAnalyticsService.overdueClaims().size());
        model.addAttribute("averageDays", claimsAnalyticsService.averageReviewDays());
        Map<String, Long> byStatus = claimsAnalyticsService.countByStatus();
        model.addAttribute("byStatus", byStatus);
        model.addAttribute("maxStatus", Collections.max(byStatus.values()));
    }

    /** Financial officer: payouts waiting to credit, transfers to process, reconciliation gaps. */
    private void addFinancialOfficerOverview(Model model) {
        List<Payout> toCredit = payoutService.payouts().stream().filter(p -> !p.status().equals("Credited")).toList();
        List<Withdrawal> toTransfer = payoutService.withdrawals().stream().filter(w -> !w.status().equals("Transferred")).toList();
        model.addAttribute("toCredit", toCredit);
        model.addAttribute("toCreditTotal", toCredit.stream().map(Payout::amount).reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("toTransfer", toTransfer);
        model.addAttribute("gapCount", payoutAnalysisService.reconciliation().stream().filter(ReconciliationItem::isGap).count());
    }

    /** Administrator: new fraud alerts, user and product counts, latest security events. */
    private void addAdminOverview(Model model) {
        model.addAttribute("newAlerts", securityService.suspiciousActivities().stream().filter(s -> !s.status().equals("Frozen")).toList());
        model.addAttribute("userCount", userService.findAll(null).size());
        model.addAttribute("blockedCount", userService.countByStatus("Disabled") + userService.countByStatus("Frozen"));
        model.addAttribute("activeProducts", productService.findActive().size());
        model.addAttribute("latestLogs", securityService.findLogs(null, null).subList(0, 5));
    }
}
