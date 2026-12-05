package my.utm.payout.controller;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import my.utm.payout.domain.SecurityLog;
import my.utm.payout.service.SecurityService;

/**
 * M7 Security & Fraud Analysis (Hady).
 * UC019 login activity (customer), UC020 suspicious activity and UC021 security logs (admin).
 */
@Controller
@RequestMapping("/security")
public class SecurityController {

    private final SecurityService securityService;

    public SecurityController(SecurityService securityService) {
        this.securityService = securityService;
    }

    @GetMapping("/login-activity")
    public String loginActivity(Model model) {
        model.addAttribute("logins", securityService.myLoginActivity());
        return "security/login-activity";
    }

    @PostMapping("/login-activity/report")
    public String reportLogin(RedirectAttributes redirect) {
        redirect.addFlashAttribute("message", "Thank you. Our security team will review this login and contact you. Please change your password.");
        return "redirect:/security/login-activity";
    }

    @GetMapping("/suspicious")
    public String suspicious(Model model) {
        model.addAttribute("activities", securityService.suspiciousActivities());
        return "security/suspicious-activity";
    }

    @PostMapping("/suspicious/{id}/freeze")
    public String freeze(@PathVariable Long id, RedirectAttributes redirect) {
        redirect.addFlashAttribute("message", securityService.findSuspicious(id).accountName() + "'s account has been frozen.");
        return "redirect:/security/suspicious";
    }

    @PostMapping("/suspicious/{id}/dismiss")
    public String dismiss(@PathVariable Long id, RedirectAttributes redirect) {
        redirect.addFlashAttribute("message", "Alert for " + securityService.findSuspicious(id).accountName() + " dismissed as safe.");
        return "redirect:/security/suspicious";
    }

    /** ?severity=Warning&event=Login failed filters the logs; the chart and counts follow the filter. */
    @GetMapping("/logs")
    public String logs(@RequestParam(required = false) String severity, @RequestParam(required = false) String event,
                       Model model) {
        List<SecurityLog> logs = securityService.findLogs(severity, event);
        Map<String, Long> byEvent = securityService.countByEvent(logs);
        model.addAttribute("logs", logs);
        model.addAttribute("severity", severity);
        model.addAttribute("event", event);
        model.addAttribute("severities", securityService.severities());
        model.addAttribute("eventTypes", securityService.eventTypes());
        model.addAttribute("byEvent", byEvent);
        model.addAttribute("maxEvent", byEvent.isEmpty() ? 1L : Collections.max(byEvent.values()));
        model.addAttribute("infoCount", securityService.countBySeverity(logs, "Info"));
        model.addAttribute("warningCount", securityService.countBySeverity(logs, "Warning"));
        model.addAttribute("criticalCount", securityService.countBySeverity(logs, "Critical"));
        return "security/security-logs";
    }

    @GetMapping("/logs/export")
    public String exportLogs(RedirectAttributes redirect) {
        redirect.addFlashAttribute("message", "Export is not available yet.");
        return "redirect:/security/logs";
    }
}
