package my.utm.payout.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import my.utm.payout.domain.Role;
import my.utm.payout.domain.SessionUser;

/**
 * Shared: landing page, login, logout and access denied. (The home page is in HomeController.)
 * Phase 1 uses four demo accounts; Phase 2 will check the users table (M1).
 */
@Controller
public class AuthController {

    /** One demo account per role. Any non-empty password is accepted in Phase 1. */
    private static final Map<String, SessionUser> DEMO_ACCOUNTS = new LinkedHashMap<>();

    static {
        DEMO_ACCOUNTS.put("admin", new SessionUser("admin", "Siti Rahman", Role.ADMIN));
        DEMO_ACCOUNTS.put("customer", new SessionUser("customer", "Nur Aisyah binti Kamal", Role.CUSTOMER));
        DEMO_ACCOUNTS.put("claims", new SessionUser("claims", "Daniel Wong", Role.CLAIMS_OFFICER));
        DEMO_ACCOUNTS.put("finance", new SessionUser("finance", "Priya Nair", Role.FINANCIAL_OFFICER));
    }

    /** Public landing page. Someone who is already logged in goes straight to their home page. */
    @GetMapping("/")
    public String landing(HttpSession session) {
        if (session.getAttribute("user") != null) {
            return "redirect:/home";
        }
        return "landing";
    }

    @GetMapping("/login")
    public String showLogin(Model model) {
        model.addAttribute("demoAccounts", DEMO_ACCOUNTS.values());
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password,
                        HttpSession session, Model model) {
        SessionUser user = DEMO_ACCOUNTS.get(username.trim().toLowerCase());
        if (user == null || password.isBlank()) {
            model.addAttribute("error", "Wrong username or password. Use one of the demo accounts below.");
            model.addAttribute("demoAccounts", DEMO_ACCOUNTS.values());
            return "auth/login";
        }
        session.setAttribute("user", user);
        return "redirect:/home";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }
}
