package my.utm.payout.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * M5: a payout record created by the financial officer.
 * sourceType = Claim, Refund, Surplus sharing or Cashback.
 * status     = Pending Credit, Credited or Failed.
 */
public record Payout(Long id, String payoutNo, String customerName, String sourceType, String sourceRef,
                     BigDecimal amount, LocalDate createdOn, String status) {
}
