package my.utm.payout.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/** M6: a customer's request to reinvest eWallet money. Approved automatically when the eWallet covers the amount, then Active; or Cancelled. */
public record Reinvestment(Long id, String reference, String productName, String category,
                           BigDecimal amount, LocalDate requestedOn, String status) {

    /** An approved reinvestment can still be cancelled until it becomes Active (UC018). */
    public boolean cancellable() {
        return status.equals("Approved");
    }
}
