package my.utm.payout.domain;

import java.math.BigDecimal;

/** M4: monthly payout totals for one source type, e.g. ("2026-11", "Claim", 46, 128450.00). */
public record PayoutReportRow(String month, String sourceType, int count, BigDecimal total) {
}
