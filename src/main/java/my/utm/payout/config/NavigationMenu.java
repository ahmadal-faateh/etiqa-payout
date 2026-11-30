package my.utm.payout.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import my.utm.payout.domain.MenuItem;
import my.utm.payout.domain.Role;

/**
 * The sidebar links for each role. The home page cards use the same list,
 * so a role only sees links it is allowed to open (see AuthInterceptor).
 *
 * Menu headings and our modules:
 *   Users = M1, Insights = M2, Claims = M3, Payout tracking / Payout analysis = M4,
 *   eWallet / Payouts = M5, Products / Reinvestment = M6, Security = M7, Claims analytics = M8
 */
@Component
public class NavigationMenu {

    public List<MenuItem> forRole(Role role) {
        List<MenuItem> menu = new ArrayList<>();
        menu.add(new MenuItem("General", "Home", "/home", "bi-house", "Your starting page"));

        switch (role) {
            case ADMIN -> {
                menu.add(new MenuItem("Users", "Users", "/users", "bi-people", "Create, edit, disable users and assign roles"));
                menu.add(new MenuItem("Products", "Products", "/products", "bi-box-seam", "Add, edit and retire takaful products"));
                menu.add(new MenuItem("Security", "Suspicious activity", "/security/suspicious", "bi-shield-exclamation", "Review flagged patterns and freeze risky accounts"));
                menu.add(new MenuItem("Security", "Security logs", "/security/logs", "bi-journal-text", "Filter, chart and export security logs"));
                menu.add(new MenuItem("Claims analytics", "Claims trend report", "/claims-analytics/trend", "bi-graph-up", "Monthly claim trends and approval rates"));
            }
            case CUSTOMER -> {
                menu.add(new MenuItem("eWallet", "My wallet", "/payouts/wallet", "bi-wallet2", "Balance and transaction history"));
                menu.add(new MenuItem("eWallet", "Bank accounts", "/payouts/banks", "bi-bank", "Manage linked bank accounts"));
                menu.add(new MenuItem("eWallet", "Withdraw", "/payouts/withdraw", "bi-box-arrow-up-right", "Withdraw to your bank with OTP"));
                menu.add(new MenuItem("Payout tracking", "Payout timeline", "/payout-analysis/timeline", "bi-signpost-split", "Follow a payout from approved to credited"));
                menu.add(new MenuItem("Claims", "My claims", "/claims", "bi-file-earmark-text", "Submit, edit or withdraw claims"));
                menu.add(new MenuItem("Reinvestment", "Reinvest", "/reinvestments/new", "bi-arrow-repeat", "Reinvest into a takaful product"));
                menu.add(new MenuItem("Reinvestment", "My reinvestments", "/reinvestments/my", "bi-collection", "View or cancel your reinvestments"));
                menu.add(new MenuItem("Insights", "Portfolio dashboard", "/insights/dashboard", "bi-pie-chart", "How much you reinvested per product"));
                menu.add(new MenuItem("Insights", "History analysis", "/insights/history", "bi-funnel", "Filter reinvestments by product, date and status"));
                menu.add(new MenuItem("Insights", "Status alerts", "/insights/alerts", "bi-bell", "Approved, active and cancelled alerts"));
                menu.add(new MenuItem("Security", "Login activity", "/security/login-activity", "bi-laptop", "Recent logins and devices"));
            }
            case CLAIMS_OFFICER -> {
                menu.add(new MenuItem("Claims", "Claims queue", "/claims/officer", "bi-inboxes", "Review documents and decide claims"));
                menu.add(new MenuItem("Claims analytics", "Claims dashboard", "/claims-analytics/dashboard", "bi-bar-chart", "Claim counts by status and type"));
                menu.add(new MenuItem("Claims analytics", "Processing time", "/claims-analytics/processing-time", "bi-stopwatch", "Average review time and overdue claims"));
            }
            case FINANCIAL_OFFICER -> {
                menu.add(new MenuItem("Payouts", "Payouts & transfers", "/payouts/officer", "bi-cash-stack", "Create payouts, credit wallets, process transfers"));
                menu.add(new MenuItem("Payout analysis", "Reconciliation", "/payout-analysis/reconciliation", "bi-check2-square", "Match the ledger with bank records"));
                menu.add(new MenuItem("Payout analysis", "Payout report", "/payout-analysis/report", "bi-file-earmark-bar-graph", "Monthly BNM / RMiT payout report"));
            }
        }

        menu.add(new MenuItem("Account", "My profile", "/profile", "bi-person-circle", "Update profile and password"));
        return menu;
    }

    /** Same links grouped by section heading (for the home page), without the "Home" link itself. */
    public Map<String, List<MenuItem>> groupedForRole(Role role) {
        Map<String, List<MenuItem>> groups = new LinkedHashMap<>();
        for (MenuItem item : forRole(role)) {
            if (!item.url().equals("/home")) {
                groups.computeIfAbsent(item.section(), key -> new ArrayList<>()).add(item);
            }
        }
        return groups;
    }
}
