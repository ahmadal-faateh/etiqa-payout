package my.utm.payout.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import my.utm.payout.domain.BankAccount;
import my.utm.payout.domain.Payout;
import my.utm.payout.domain.WalletTransaction;
import my.utm.payout.domain.Withdrawal;

/**
 * M5 Payout & Withdrawal (Faateh).
 * Phase 1: returns hard-coded sample data so the pages have something to show.
 * Phase 2: these lists will come from a DAO / database instead.
 */
@Service
public class PayoutService {

    /** The demo customer who is logged in as "customer". */
    public static final String DEMO_CUSTOMER = "Nur Aisyah binti Kamal";

    private final List<BankAccount> bankAccounts = List.of(
            new BankAccount(1L, "Maybank", DEMO_CUSTOMER, "1142 8833 4821", true),
            new BankAccount(2L, "CIMB Bank", DEMO_CUSTOMER, "7012 3456 9930", false));

    private final List<WalletTransaction> transactions = List.of(
            new WalletTransaction("TXN-24011", LocalDateTime.of(2026, 11, 27, 10, 15), "Credit", "Claim payout CLM-2026-0412 (Medical)", new BigDecimal("2850.00"), "Completed"),
            new WalletTransaction("TXN-24007", LocalDateTime.of(2026, 11, 20, 16, 40), "Withdrawal", "Withdraw to Maybank **** 4821", new BigDecimal("-500.00"), "Completed"),
            new WalletTransaction("TXN-23990", LocalDateTime.of(2026, 11, 12, 9, 5), "Reinvestment", "Reinvest into Takaful Family Protect", new BigDecimal("-1200.00"), "Completed"),
            new WalletTransaction("TXN-23952", LocalDateTime.of(2026, 11, 3, 11, 30), "Credit", "Surplus sharing 2025 (Takaful Motor)", new BigDecimal("180.50"), "Completed"),
            new WalletTransaction("TXN-23911", LocalDateTime.of(2026, 10, 21, 14, 22), "Credit", "Cashback for Driving Less", new BigDecimal("150.00"), "Completed"),
            new WalletTransaction("TXN-23870", LocalDateTime.of(2026, 10, 8, 8, 50), "Credit", "Refund: policy ETQ-MT-55120 overpayment", new BigDecimal("2000.00"), "Completed"));

    private final List<Payout> payouts = List.of(
            new Payout(7L, "PAY-2026-1120", DEMO_CUSTOMER, "Claim", "CLM-2026-0447", new BigDecimal("980.00"), LocalDate.of(2026, 11, 28), "Pending Credit"),
            new Payout(3L, "PAY-2026-1115", "Ahmad Faizal bin Osman", "Refund", "POL-HL-20981", new BigDecimal("320.00"), LocalDate.of(2026, 11, 28), "Pending Credit"),
            new Payout(2L, "PAY-2026-1112", "Lim Wei Jie", "Claim", "CLM-2026-0431", new BigDecimal("1240.00"), LocalDate.of(2026, 11, 27), "Pending Credit"),
            new Payout(1L, "PAY-2026-1108", DEMO_CUSTOMER, "Claim", "CLM-2026-0412", new BigDecimal("2850.00"), LocalDate.of(2026, 11, 26), "Credited"),
            new Payout(4L, "PAY-2026-1101", "Kavitha Raman", "Surplus sharing", "SUR-2025-TM", new BigDecimal("95.40"), LocalDate.of(2026, 11, 20), "Credited"),
            new Payout(5L, "PAY-2026-1097", "Tan Mei Ling", "Cashback", "CBD-2026-0711", new BigDecimal("60.00"), LocalDate.of(2026, 11, 18), "Failed"),
            new Payout(6L, "PAY-2026-1090", DEMO_CUSTOMER, "Surplus sharing", "SUR-2025-TM", new BigDecimal("180.50"), LocalDate.of(2026, 11, 2), "Credited"));

    private final List<Withdrawal> withdrawals = List.of(
            new Withdrawal(2L, "WD-2026-0390", "Lim Wei Jie", "Public Bank", "**** 2210", new BigDecimal("300.00"), LocalDateTime.of(2026, 11, 28, 9, 12), "Pending Transfer"),
            new Withdrawal(3L, "WD-2026-0391", "Kavitha Raman", "RHB Bank", "**** 7781", new BigDecimal("95.40"), LocalDateTime.of(2026, 11, 28, 15, 47), "Pending Transfer"),
            new Withdrawal(1L, "WD-2026-0381", DEMO_CUSTOMER, "Maybank", "**** 4821", new BigDecimal("500.00"), LocalDateTime.of(2026, 11, 20, 16, 40), "Transferred"),
            new Withdrawal(4L, "WD-2026-0374", "Tan Mei Ling", "Hong Leong Bank", "**** 0456", new BigDecimal("150.00"), LocalDateTime.of(2026, 11, 15, 10, 3), "Failed"));

    // ---------- Customer side ----------

    /** Balance = sum of all wallet transactions (credits are positive, withdrawals negative). */
    public BigDecimal walletBalance() {
        return transactions.stream().map(WalletTransaction::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<WalletTransaction> transactions() {
        return transactions;
    }

    public List<BankAccount> bankAccounts() {
        return bankAccounts;
    }

    public BankAccount findBankAccount(Long id) {
        return bankAccounts.stream().filter(b -> b.id().equals(id)).findFirst().orElse(null);
    }

    public List<String> bankNames() {
        return List.of("Maybank", "CIMB Bank", "Public Bank", "RHB Bank", "Hong Leong Bank", "AmBank", "Bank Islam", "Bank Rakyat");
    }

    // ---------- Financial officer side ----------

    public List<Payout> payouts() {
        return payouts;
    }

    public List<Payout> payoutsFor(String customerName) {
        return payouts.stream().filter(p -> p.customerName().equals(customerName)).toList();
    }

    public Payout findPayout(Long id) {
        return payouts.stream().filter(p -> p.id().equals(id)).findFirst().orElse(null);
    }

    public List<Withdrawal> withdrawals() {
        return withdrawals;
    }

    public Withdrawal findWithdrawal(Long id) {
        return withdrawals.stream().filter(w -> w.id().equals(id)).findFirst().orElse(null);
    }

    public List<String> sourceTypes() {
        return List.of("Claim", "Refund", "Surplus sharing", "Cashback");
    }
}
