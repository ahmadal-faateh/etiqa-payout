package my.utm.payout.controller;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import my.utm.payout.domain.Product;
import my.utm.payout.domain.Reinvestment;
import my.utm.payout.service.PayoutService;
import my.utm.payout.service.ProductService;
import my.utm.payout.service.ReinvestmentService;

/**
 * M6 Takaful Product & Reinvestment, CUSTOMER pages (Ezmir).
 * UC017 submit a reinvestment, UC018 view and cancel pending reinvestments.
 */
@Controller
@RequestMapping("/reinvestments")
public class ReinvestmentController {

    private final ReinvestmentService reinvestmentService;
    private final ProductService productService;
    private final PayoutService payoutService;   // M5: to read the customer's eWallet balance

    public ReinvestmentController(ReinvestmentService reinvestmentService, ProductService productService,
                                  PayoutService payoutService) {
        this.reinvestmentService = reinvestmentService;
        this.productService = productService;
        this.payoutService = payoutService;
    }

    @GetMapping("/my")
    public String myReinvestments(Model model) {
        model.addAttribute("reinvestments", reinvestmentService.findMine());
        return "reinvestments/reinvest-list";
    }

    /** ?productId=2 pre-selects a product (used by the "Reinvest" buttons on the product cards). */
    @GetMapping("/new")
    public String reinvestForm(@RequestParam(required = false) Long productId, Model model) {
        model.addAttribute("products", productService.findActive());
        model.addAttribute("selectedId", productId);
        model.addAttribute("balance", payoutService.walletBalance());
        return "reinvestments/reinvest-form";
    }

    /**
     * Auto-approval rule: a reinvestment is approved straight away when the eWallet balance
     * covers the amount, and the amount is taken from the wallet.
     * Phase 1 only shows the result in a message; Phase 2 will save it and update the balance.
     */
    @PostMapping("/save")
    public String submitReinvestment(@RequestParam Long productId, @RequestParam BigDecimal amount,
                                     RedirectAttributes redirect) {
        Product product = productService.findById(productId);
        BigDecimal balance = payoutService.walletBalance();

        if (amount.compareTo(product.minAmount()) < 0) {
            redirect.addFlashAttribute("error", "The minimum for " + product.name() + " is RM " + product.minAmount() + ".");
            redirect.addAttribute("productId", productId);   // keep the chosen product selected
            return "redirect:/reinvestments/new";
        }
        if (amount.compareTo(balance) > 0) {
            redirect.addFlashAttribute("error", "Not enough in your eWallet. Your balance is " + rm(balance) + ".");
            redirect.addAttribute("productId", productId);
            return "redirect:/reinvestments/new";
        }

        BigDecimal newBalance = balance.subtract(amount);
        // Show the new reinvestment at the top of "My reinvestments" (Phase 1: for this page view only)
        redirect.addFlashAttribute("justAdded", new Reinvestment(0L, "RI-2026-0150", product.name(),
                product.category(), amount, LocalDate.now(), "Approved"));
        redirect.addFlashAttribute("message", "Reinvestment RI-2026-0150 into " + product.name()
                + " approved automatically. " + rm(amount) + " was taken from your eWallet; new balance " + rm(newBalance) + ".");
        return "redirect:/reinvestments/my";
    }

    /** Money as text, e.g. 1500 -> "RM 1,500.00" */
    private String rm(BigDecimal value) {
        return "RM " + String.format("%,.2f", value);
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, RedirectAttributes redirect) {
        redirect.addFlashAttribute("message", reinvestmentService.findById(id).reference()
                + " cancelled. The amount goes back to your eWallet.");
        return "redirect:/reinvestments/my";
    }
}
