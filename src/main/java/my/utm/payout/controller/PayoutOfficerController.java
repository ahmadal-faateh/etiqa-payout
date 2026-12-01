package my.utm.payout.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import my.utm.payout.domain.Payout;
import my.utm.payout.domain.Withdrawal;
import my.utm.payout.service.PayoutService;

/**
 * M5 Payout & Withdrawal, FINANCIAL OFFICER pages (Faateh).
 * UC015: create payout records, credit the wallet, process bank transfers.
 */
@Controller
@RequestMapping("/payouts/officer")
public class PayoutOfficerController {

    private final PayoutService payoutService;

    public PayoutOfficerController(PayoutService payoutService) {
        this.payoutService = payoutService;
    }

    @GetMapping
    public String payoutList(Model model) {
        model.addAttribute("payouts", payoutService.payouts());
        model.addAttribute("withdrawals", payoutService.withdrawals());
        model.addAttribute("pendingCredits", payoutService.payouts().stream().filter(p -> p.status().equals("Pending Credit")).count());
        model.addAttribute("pendingTransfers", payoutService.withdrawals().stream().filter(w -> w.status().equals("Pending Transfer")).count());
        return "payouts/payout-list";
    }

    @GetMapping("/new")
    public String newPayout(Model model) {
        model.addAttribute("sourceTypes", payoutService.sourceTypes());
        return "payouts/payout-form";
    }

    @PostMapping("/save")
    public String savePayout(RedirectAttributes redirect) {
        redirect.addFlashAttribute("message", "Payout record PAY-2026-1121 created with status Pending Credit.");
        return "redirect:/payouts/officer";
    }

    @PostMapping("/{id}/credit")
    public String creditWallet(@PathVariable Long id, RedirectAttributes redirect) {
        Payout payout = payoutService.findPayout(id);
        redirect.addFlashAttribute("message", payout.payoutNo() + " credited to " + payout.customerName() + "'s eWallet.");
        return "redirect:/payouts/officer";
    }

    @PostMapping("/withdrawals/{id}/transfer")
    public String processTransfer(@PathVariable Long id, RedirectAttributes redirect) {
        Withdrawal withdrawal = payoutService.findWithdrawal(id);
        redirect.addFlashAttribute("message", withdrawal.reference() + " sent to " + withdrawal.bankName() + ".");
        return "redirect:/payouts/officer";
    }
}
