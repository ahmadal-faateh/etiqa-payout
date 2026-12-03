package my.utm.payout.domain;

import java.time.LocalDateTime;

/** M4: one step in a payout's journey. time is null for steps that have not happened yet. */
public record TimelineStep(String title, String detail, LocalDateTime time, boolean done) {
}
