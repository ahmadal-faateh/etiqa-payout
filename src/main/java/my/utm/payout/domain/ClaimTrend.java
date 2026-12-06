package my.utm.payout.domain;

/** M8: claim totals for one month. */
public record ClaimTrend(String month, int submitted, int approved, int rejected) {

    /** Approved as a percentage of decided claims (approved + rejected). */
    public int approvalRate() {
        int decided = approved + rejected;
        return decided == 0 ? 0 : Math.round(approved * 100f / decided);
    }
}
