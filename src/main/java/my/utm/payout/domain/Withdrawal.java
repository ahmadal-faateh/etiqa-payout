package my.utm.payout.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** M5: a customer's request to move eWallet money to a bank. status = Pending Transfer, Transferred or Failed. */
public record Withdrawal(Long id, String reference, String customerName, String bankName, String maskedAccount,
                         BigDecimal amount, LocalDateTime requestedAt, String status) {
}
