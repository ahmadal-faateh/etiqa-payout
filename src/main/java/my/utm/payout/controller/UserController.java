package my.utm.payout.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import my.utm.payout.domain.AppUser;
import my.utm.payout.domain.Role;
import my.utm.payout.domain.SessionUser;
import my.utm.payout.service.UserService;

/**
 * M1 User & Role Management (Hady).
 * UC001 manage user accounts, UC002 assign roles and status (admin), UC003 profile and password (all users).
 */
@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ---------- UC001 Manage user accounts (admin) ----------

    /** ?role=CUSTOMER filters the list; no parameter shows everyone. */
    @GetMapping("/users")
    public String userList(@RequestParam(required = false) Role role, Model model) {
        model.addAttribute("users", userService.findAll(role));
        model.addAttribute("roles", Role.values());
        model.addAttribute("selectedRole", role);
        model.addAttribute("totalUsers", userService.findAll(null).size());
        model.addAttribute("activeUsers", userService.countByStatus("Active"));
        model.addAttribute("blockedUsers", userService.countByStatus("Disabled") + userService.countByStatus("Frozen"));
        return "users/user-list";
    }

    @GetMapping("/users/new")
    public String newUser(Model model) {
        model.addAttribute("user", null);       // null = "create" mode
        model.addAttribute("roles", Role.values());
        return "users/user-form";
    }

    @GetMapping("/users/{id}/edit")
    public String editUser(@PathVariable Long id, Model model) {
        model.addAttribute("user", userService.findById(id));
        model.addAttribute("roles", Role.values());
        return "users/user-form";
    }

    @PostMapping("/users/save")
    public String saveUser(RedirectAttributes redirect) {
        redirect.addFlashAttribute("message", "User account saved.");
        return "redirect:/users";
    }

    @PostMapping("/users/{id}/toggle-status")
    public String toggleStatus(@PathVariable Long id, RedirectAttributes redirect) {
        AppUser user = userService.findById(id);
        String action = user.status().equals("Active") ? "disabled" : "re-activated";
        redirect.addFlashAttribute("message", user.fullName() + " has been " + action + ".");
        return "redirect:/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirect) {
        redirect.addFlashAttribute("message", userService.findById(id).fullName() + " has been deleted.");
        return "redirect:/users";
    }

    // ---------- UC002 Assign roles and status (admin) ----------

    @GetMapping("/users/{id}/role")
    public String roleForm(@PathVariable Long id, Model model) {
        model.addAttribute("user", userService.findById(id));
        model.addAttribute("roles", Role.values());
        return "users/user-role";
    }

    @PostMapping("/users/{id}/role")
    public String saveRole(@PathVariable Long id, @RequestParam Role role, @RequestParam String status,
                           RedirectAttributes redirect) {
        redirect.addFlashAttribute("message", userService.findById(id).fullName() + " is now "
                + role.getLabel() + " (" + status + ").");
        return "redirect:/users";
    }

    // ---------- UC003 Profile and password (every role) ----------

    /** @SessionAttribute reads the logged-in user that AuthController stored in the session. */
    @GetMapping("/profile")
    public String profile(@SessionAttribute("user") SessionUser user, Model model) {
        model.addAttribute("profile", userService.findByUsername(user.username()));
        return "users/profile";
    }

    @PostMapping("/profile")
    public String saveProfile(RedirectAttributes redirect) {
        redirect.addFlashAttribute("message", "Profile updated.");
        return "redirect:/profile";
    }

    @PostMapping("/profile/password")
    public String changePassword(@RequestParam String newPassword, @RequestParam String confirmPassword,
                                 RedirectAttributes redirect) {
        if (!newPassword.equals(confirmPassword)) {
            redirect.addFlashAttribute("error", "The new passwords do not match.");
        } else {
            redirect.addFlashAttribute("message", "Password changed.");
        }
        return "redirect:/profile";
    }
}
