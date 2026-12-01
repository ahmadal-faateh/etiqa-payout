package my.utm.payout.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** M5: one line in the customer's eWallet history. Positive amount = money in, negative = money out. */
public record WalletTransaction(String reference, LocalDateTime time, String type, String description,
                                BigDecimal amount, String status) {
}
