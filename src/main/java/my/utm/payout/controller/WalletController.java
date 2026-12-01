package my.utm.payout.controller;

import java.math.BigDecimal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import my.utm.payout.service.PayoutService;

/**
 * M5 Payout & Withdrawal, CUSTOMER pages (Faateh).
 * UC013 manage bank accounts, UC014 withdraw to bank with OTP, plus the wallet page.
 */
@Controller
@RequestMapping("/payouts")
public class WalletController {

    /** Phase 1 demo OTP. Phase 2 would generate and send a real one. */
    private static final String DEMO_OTP = "123456";

    private final PayoutService payoutService;

    public WalletController(PayoutService payoutService) {
        this.payoutService = payoutService;
    }

    // ---------- Wallet ----------

    @GetMapping("/wallet")
    public String wallet(Model model) {
        model.addAttribute("balance", payoutService.walletBalance());
        model.addAttribute("transactions", payoutService.transactions());
        return "payouts/wallet";
    }

    // ---------- UC013 Bank accounts ----------

    @GetMapping("/banks")
    public String bankList(Model model) {
        model.addAttribute("bankAccounts", payoutService.bankAccounts());
        return "payouts/bank-list";
    }

    @GetMapping("/banks/new")
    public String newBank(Model model) {
        model.addAttribute("bank", null);              // null = "add" mode in the form
        model.addAttribute("bankNames", payoutService.bankNames());
        return "payouts/bank-form";
    }

    @GetMapping("/banks/{id}/edit")
    public String editBank(@PathVariable Long id, Model model) {
        model.addAttribute("bank", payoutService.findBankAccount(id));
        model.addAttribute("bankNames", payoutService.bankNames());
        return "payouts/bank-form";
    }

    @PostMapping("/banks/save")
    public String saveBank(RedirectAttributes redirect) {
        redirect.addFlashAttribute("message", "Bank account saved.");
        return "redirect:/payouts/banks";
    }

    @PostMapping("/banks/{id}/delete")
    public String deleteBank(@PathVariable Long id, RedirectAttributes redirect) {
        redirect.addFlashAttribute("message", "Bank account removed.");
        return "redirect:/payouts/banks";
    }

    // ---------- UC014 Withdraw: form -> OTP -> result ----------

    @GetMapping("/withdraw")
    public String withdrawForm(Model model) {
        model.addAttribute("balance", payoutService.walletBalance());
        model.addAttribute("bankAccounts", payoutService.bankAccounts());
        return "payouts/withdraw-form";
    }

    @PostMapping("/withdraw")
    public String submitWithdraw(@RequestParam Long bankId, @RequestParam BigDecimal amount,
                                 RedirectAttributes redirect) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0 || amount.compareTo(payoutService.walletBalance()) > 0) {
            redirect.addFlashAttribute("error", "Enter an amount between RM 0.01 and your wallet balance.");
            return "redirect:/payouts/withdraw";
        }
        // addAttribute puts the values in the URL: /payouts/withdraw/otp?bankId=1&amount=500
        redirect.addAttribute("bankId", bankId);
        redirect.addAttribute("amount", amount);
        return "redirect:/payouts/withdraw/otp";
    }

    @GetMapping("/withdraw/otp")
    public String otpForm(@RequestParam Long bankId, @RequestParam BigDecimal amount, Model model) {
        model.addAttribute("bank", payoutService.findBankAccount(bankId));
        model.addAttribute("amount", amount);
        model.addAttribute("demoOtp", DEMO_OTP);
        return "payouts/withdraw-otp";
    }

    @PostMapping("/withdraw/otp")
    public String verifyOtp(@RequestParam Long bankId, @RequestParam BigDecimal amount, @RequestParam String otp,
                            RedirectAttributes redirect) {
        redirect.addAttribute("bankId", bankId);
        redirect.addAttribute("amount", amount);
        if (!DEMO_OTP.equals(otp.trim())) {
            redirect.addFlashAttribute("error", "Wrong OTP. Please try again.");
            return "redirect:/payouts/withdraw/otp";
        }
        return "redirect:/payouts/withdraw/done";
    }

    @GetMapping("/withdraw/done")
    public String withdrawDone(@RequestParam Long bankId, @RequestParam BigDecimal amount, Model model) {
        model.addAttribute("bank", payoutService.findBankAccount(bankId));
        model.addAttribute("amount", amount);
        model.addAttribute("reference", "WD-2026-0392");
        model.addAttribute("newBalance", payoutService.walletBalance().subtract(amount));
        return "payouts/withdraw-result";
    }
}
