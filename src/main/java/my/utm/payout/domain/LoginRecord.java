package my.utm.payout.domain;

import java.time.LocalDateTime;

/** M7: one login attempt shown to the customer. result = Success or Failed. */
public record LoginRecord(LocalDateTime time, String device, String browser, String ipAddress,
                          String location, String result, boolean unusual) {
}
