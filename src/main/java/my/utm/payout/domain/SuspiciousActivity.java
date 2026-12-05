package my.utm.payout.domain;

import java.time.LocalDateTime;

/** M7: a pattern flagged by the fraud rules. risk = Low / Medium / High; status = New, Investigating or Frozen. */
public record SuspiciousActivity(Long id, String accountName, String username, String pattern, String risk,
                                 int occurrences, LocalDateTime lastSeen, String status) {
}
