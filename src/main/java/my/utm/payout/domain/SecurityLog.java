package my.utm.payout.domain;

import java.time.LocalDateTime;

/** M7: one audit log entry. severity = Info, Warning or Critical. */
public record SecurityLog(Long id, LocalDateTime time, String username, String event, String severity,
                          String ipAddress, String detail) {
}
