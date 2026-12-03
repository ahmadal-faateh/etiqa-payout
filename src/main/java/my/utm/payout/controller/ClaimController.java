package my.utm.payout.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import my.utm.payout.domain.Claim;
import my.utm.payout.service.ClaimService;

/**
 * M3 Claims Management (Harith).
 * Customer: UC007 submit, edit or withdraw a claim (/claims/...).
 * Claims officer: UC008 review documents, UC009 approve / reject (/claims/officer/...).
 */
@Controller
@RequestMapping("/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    // ---------- UC007 Customer ----------

    @GetMapping
    public String myClaims(Model model) {
        model.addAttribute("claims", claimService.findMine());
        return "claims/claim-list";
    }

    @GetMapping("/new")
    public String newClaim(Model model) {
        model.addAttribute("claim", null);     // null = "submit new" mode
        model.addAttribute("claimTypes", claimService.claimTypes());
        model.addAttribute("policies", claimService.myPolicies());
        return "claims/claim-form";
    }

    @GetMapping("/{id}/edit")
    public String editClaim(@PathVariable Long id, Model model) {
        model.addAttribute("claim", claimService.findById(id));
        model.addAttribute("claimTypes", claimService.claimTypes());
        model.addAttribute("policies", claimService.myPolicies());
        return "claims/claim-form";
    }

    /** Phase 1: the uploaded files are not stored yet; we only show a confirmation. */
    @PostMapping("/save")
    public String saveClaim(RedirectAttributes redirect) {
        redirect.addFlashAttribute("message", "Claim submitted. Status: Under Review. We will notify you of the decision.");
        return "redirect:/claims";
    }

    @PostMapping("/{id}/withdraw")
    public String withdrawClaim(@PathVariable Long id, RedirectAttributes redirect) {
        redirect.addFlashAttribute("message", "Claim " + claimService.findById(id).claimNo() + " withdrawn.");
        return "redirect:/claims";
    }

    // ---------- UC008 / UC009 Claims officer ----------

    @GetMapping("/officer")
    public String queue(Model model) {
        List<Claim> queue = claimService.reviewQueue();
        model.addAttribute("claims", queue);
        model.addAttribute("underReview", queue.stream().filter(c -> c.status().equals("Under Review")).count());
        model.addAttribute("pending", queue.stream().filter(c -> c.status().equals("Pending")).count());
        return "claims/claim-queue";
    }

    @GetMapping("/officer/{id}/review")
    public String review(@PathVariable Long id, Model model) {
        model.addAttribute("claim", claimService.findById(id));
        return "claims/claim-review";
    }

    @PostMapping("/officer/{id}/request-documents")
    public String requestDocuments(@PathVariable Long id, @RequestParam(required = false) List<String> missing,
                                   RedirectAttributes redirect) {
        Claim claim = claimService.findById(id);
        if (missing == null || missing.isEmpty()) {
            redirect.addFlashAttribute("error", "Tick at least one missing document.");
            return "redirect:/claims/officer/" + id + "/review";
        }
        redirect.addFlashAttribute("message", "Customer asked for " + String.join(", ", missing)
                + ". " + claim.claimNo() + " is now Pending.");
        return "redirect:/claims/officer";
    }

    @GetMapping("/officer/{id}/decision")
    public String decisionForm(@PathVariable Long id, Model model) {
        Claim claim = claimService.findById(id);
        model.addAttribute("claim", claim);
        // Two policy rules the system can check by itself; the rest the officer ticks
        model.addAttribute("docsComplete", claim.allDocumentsReceived());
        model.addAttribute("withinDeadline", !claim.submittedOn().isAfter(claim.incidentDate().plusDays(30)));
        return "claims/claim-decision";
    }

    @PostMapping("/officer/{id}/decision")
    public String decide(@PathVariable Long id, @RequestParam String decision, RedirectAttributes redirect) {
        Claim claim = claimService.findById(id);
        if (decision.equals("APPROVE")) {
            // Approving a claim creates its payout record automatically (shown as a message in Phase 1;
            // Phase 2 will save the new payout so it appears in the finance officer's list).
            redirect.addFlashAttribute("message", claim.claimNo() + " approved. Payout record PAY-2026-1121 for RM "
                    + String.format("%,.2f", claim.amount()) + " was created for " + claim.customerName()
                    + " (Pending Credit) and is ready for the finance team to credit.");
        } else {
            redirect.addFlashAttribute("message", claim.claimNo() + " rejected. The customer will be notified with your remarks.");
        }
        return "redirect:/claims/officer";
    }
}
