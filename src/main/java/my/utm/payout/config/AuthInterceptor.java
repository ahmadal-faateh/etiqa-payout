package my.utm.payout.config;

import java.util.Set;

import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import my.utm.payout.domain.Role;
import my.utm.payout.domain.SessionUser;

/**
 * Runs before every controller (registered in WebConfig).
 * 1. Not logged in            -> redirect to /login
 * 2. Logged in, wrong role    -> redirect to /access-denied
 * 3. Otherwise                -> let the request continue to the controller
 */
public class AuthInterceptor implements HandlerInterceptor {

    private static final Set<Role> ALL_ROLES = Set.of(Role.values());

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        SessionUser user = (SessionUser) request.getSession().getAttribute("user");

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        if (!allowedRoles(path).contains(user.role())) {
            response.sendRedirect(request.getContextPath() + "/access-denied");
            return false;
        }
        return true;
    }

    /** Which roles may open a URL. More specific prefixes are checked first. */
    private Set<Role> allowedRoles(String path) {
        // M1 User & Role (Hady)
        if (under(path, "/users")) return Set.of(Role.ADMIN);
        // M7 Security & Fraud (Hady)
        if (under(path, "/security/login-activity")) return Set.of(Role.CUSTOMER);
        if (under(path, "/security")) return Set.of(Role.ADMIN);
        // M3 Claims (Harith)
        if (under(path, "/claims/officer")) return Set.of(Role.CLAIMS_OFFICER);
        if (under(path, "/claims")) return Set.of(Role.CUSTOMER);
        // M8 Claims Analytics (Harith)
        if (under(path, "/claims-analytics/trend")) return Set.of(Role.ADMIN);
        if (under(path, "/claims-analytics")) return Set.of(Role.CLAIMS_OFFICER);
        // M5 Payout & Withdrawal (Faateh)
        if (under(path, "/payouts/officer")) return Set.of(Role.FINANCIAL_OFFICER);
        if (under(path, "/payouts")) return Set.of(Role.CUSTOMER);
        // M4 Payout & Reconciliation Analysis (Faateh)
        if (under(path, "/payout-analysis/timeline")) return Set.of(Role.CUSTOMER);
        if (under(path, "/payout-analysis")) return Set.of(Role.FINANCIAL_OFFICER);
        // M6 Product & Reinvestment (Ezmir)
        if (under(path, "/products")) return Set.of(Role.ADMIN);
        if (under(path, "/reinvestments")) return Set.of(Role.CUSTOMER);
        // M2 Reinvestment Insights (Ezmir)
        if (under(path, "/insights")) return Set.of(Role.CUSTOMER);
        // Shared pages: /home, /profile, /access-denied
        return ALL_ROLES;
    }

    /** True for "/claims" and "/claims/..." but not for "/claims-analytics". */
    private boolean under(String path, String prefix) {
        return path.equals(prefix) || path.startsWith(prefix + "/");
    }
}
