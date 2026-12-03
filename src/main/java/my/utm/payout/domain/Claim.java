package my.utm.payout.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * M3: an insurance / takaful claim.
 * status = Under Review -> Approved / Rejected / Pending (waiting for documents), or Withdrawn by the customer.
 * decidedOn is null until the claims officer approves or rejects.
 */
public record Claim(Long id, String claimNo, String customerName, String policyNo, String claimType,
                    BigDecimal amount, LocalDate incidentDate, LocalDate submittedOn, LocalDate decidedOn,
                    String status, String description, List<ClaimDocument> documents) {

    /** The customer can only edit or withdraw a claim that has not been decided yet. */
    public boolean editable() {
        return status.equals("Under Review") || status.equals("Pending");
    }

    /** Days from submission until the decision (or until today if still open). */
    public long daysOpen() {
        LocalDate end = decidedOn != null ? decidedOn : LocalDate.now();
        return ChronoUnit.DAYS.between(submittedOn, end);
    }

    public boolean allDocumentsReceived() {
        return documents.stream().allMatch(ClaimDocument::received);
    }
}
