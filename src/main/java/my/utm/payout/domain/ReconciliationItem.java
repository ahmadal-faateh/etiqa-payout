package my.utm.payout.domain;

import java.math.BigDecimal;

/**
 * M4: one row of the reconciliation, comparing our ledger with the bank statement.
 * ledgerAmount or bankAmount is null when the record is missing on that side.
 * result = Matched, Amount Mismatch, Missing In Bank or Missing In Ledger.
 */
public record ReconciliationItem(String reference, String description, BigDecimal ledgerAmount,
                                 BigDecimal bankAmount, String result) {

    public boolean isGap() {
        return !result.equals("Matched");
    }
}
