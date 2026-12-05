package my.utm.payout.domain;

import java.time.LocalDateTime;

/** M2: a status-change notification for one reinvestment. */
public record ReinvestmentAlert(LocalDateTime time, String reference, String status, String message, boolean unread) {
}
