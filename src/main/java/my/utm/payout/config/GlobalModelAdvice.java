package my.utm.payout.config;

import java.util.List;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import my.utm.payout.domain.MenuItem;
import my.utm.payout.domain.SessionUser;

/**
 * Adds the same three values to the Model of EVERY page, so the shared
 * header and sidebar (fragments/layout.html) can use them:
 *   currentUser - the logged-in user (null on the login page)
 *   menu        - the sidebar links for the user's role
 *   currentPath - the URL being opened, used to highlight the active link
 */
@ControllerAdvice
public class GlobalModelAdvice {

    private final NavigationMenu navigationMenu;

    public GlobalModelAdvice(NavigationMenu navigationMenu) {
        this.navigationMenu = navigationMenu;
    }

    @ModelAttribute("currentUser")
    public SessionUser currentUser(HttpSession session) {
        return (SessionUser) session.getAttribute("user");
    }

    @ModelAttribute("menu")
    public List<MenuItem> menu(HttpSession session) {
        SessionUser user = (SessionUser) session.getAttribute("user");
        return user == null ? List.of() : navigationMenu.forRole(user.role());
    }

    @ModelAttribute("currentPath")
    public String currentPath(HttpServletRequest request) {
        return request.getRequestURI().substring(request.getContextPath().length());
    }
}
