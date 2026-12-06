package my.utm.payout.service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import my.utm.payout.domain.Claim;
import my.utm.payout.domain.ClaimTrend;

/**
 * M8 Claims Analytics (Harith).
 * Reads the claims owned by M3 (same pair) and calculates counts, review times and trends.
 */
@Service
public class ClaimsAnalyticsService {

    /** A claim still open after this many days is overdue. */
    public static final int SLA_DAYS = 7;

    private final ClaimService claimService;

    public ClaimsAnalyticsService(ClaimService claimService) {
        this.claimService = claimService;
    }

    // ---------- UC022 Status dashboard ----------

    public Map<String, Long> countByStatus() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (String status : List.of("Under Review", "Pending", "Approved", "Rejected", "Withdrawn")) {
            counts.put(status, claimService.findAll().stream().filter(c -> c.status().equals(status)).count());
        }
        return counts;
    }

    public Map<String, Long> countByType() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (Claim c : claimService.findAll()) {
            counts.merge(c.claimType(), 1L, Long::sum);
        }
        return counts;
    }

    // ---------- UC023 Processing time ----------

    /** Average days from submission to decision, for decided claims only. */
    public double averageReviewDays() {
        return decidedClaims().stream().mapToLong(Claim::daysOpen).average().orElse(0);
    }

    public Map<String, Double> averageDaysByType() {
        Map<String, Double> result = new LinkedHashMap<>();
        for (String type : claimService.claimTypes()) {
            decidedClaims().stream().filter(c -> c.claimType().equals(type))
                    .mapToLong(Claim::daysOpen).average()
                    .ifPresent(avg -> result.put(type, Math.round(avg * 10) / 10.0));
        }
        return result;
    }

    /** Open claims older than the SLA, oldest first. */
    public List<Claim> overdueClaims() {
        return claimService.reviewQueue().stream()
                .filter(c -> c.daysOpen() > SLA_DAYS)
                .sorted(Comparator.comparing(Claim::daysOpen).reversed())
                .toList();
    }

    private List<Claim> decidedClaims() {
        return claimService.findAll().stream().filter(c -> c.decidedOn() != null).toList();
    }

    // ---------- UC024 Monthly trend (admin) ----------

    /** Phase 1: six months of summary figures. Phase 2: grouped from the claims table by month. */
    public List<ClaimTrend> monthlyTrend() {
        return List.of(
                new ClaimTrend("Jun 2026", 182, 141, 29),
                new ClaimTrend("Jul 2026", 205, 160, 31),
                new ClaimTrend("Aug 2026", 198, 149, 38),
                new ClaimTrend("Sep 2026", 221, 177, 30),
                new ClaimTrend("Oct 2026", 236, 190, 33),
                new ClaimTrend("Nov 2026", 251, 196, 27));
    }
}
