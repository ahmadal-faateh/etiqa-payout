package my.utm.payout.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import my.utm.payout.domain.Claim;
import my.utm.payout.domain.ClaimDocument;

/**
 * M3 Claims Management (Harith).
 * Phase 1: hard-coded sample claims. Phase 2: a ClaimDAO and the claims tables.
 */
@Service
public class ClaimService {

    /** The demo customer who is logged in as "customer". */
    public static final String DEMO_CUSTOMER = "Nur Aisyah binti Kamal";

    private final List<Claim> claims = List.of(
            claim(1L, "CLM-2026-0412", DEMO_CUSTOMER, "ETQ-MD-30215", "Medical", "2850.00", d(11, 2), d(11, 5), d(11, 25), "Approved", "Outpatient treatment for dengue fever", true),
            claim(2L, "CLM-2026-0447", DEMO_CUSTOMER, "ETQ-MD-30215", "Hospitalisation", "980.00", d(11, 14), d(11, 16), d(11, 27), "Approved", "Two nights in Hospital Sultanah Aminah", true),
            claim(3L, "CLM-2026-0463", DEMO_CUSTOMER, "ETQ-MT-55120", "Motor accident", "4200.00", d(11, 20), d(11, 22), null, "Under Review", "Rear-end collision at Jalan Skudai", true),
            claim(4L, "CLM-2026-0388", DEMO_CUSTOMER, "ETQ-TR-11873", "Travel", "650.00", d(10, 10), d(10, 15), d(10, 28), "Rejected", "Flight delay to Bangkok (under 6 hours)", true),
            claim(14L, "CLM-2026-0384", DEMO_CUSTOMER, "ETQ-MD-30215", "Medical", "200.00", d(10, 9), d(10, 12), null, "Withdrawn", "Clinic visit, claimed by employer instead", true),
            claim(5L, "CLM-2026-0431", "Lim Wei Jie", "ETQ-MD-40877", "Medical", "1240.00", d(11, 8), d(11, 12), d(11, 26), "Approved", "Specialist consultation and scan", true),
            claim(6L, "CLM-2026-0455", "Ahmad Faizal bin Osman", "ETQ-PR-77231", "Property damage", "7800.00", d(11, 15), d(11, 18), null, "Pending", "Roof damaged by storm", false),
            claim(7L, "CLM-2026-0458", "Kavitha Raman", "ETQ-HS-21002", "Hospitalisation", "3150.00", d(11, 16), d(11, 19), null, "Under Review", "Appendix surgery", true),
            claim(8L, "CLM-2026-0440", "Tan Mei Ling", "ETQ-MT-66310", "Motor accident", "5600.00", d(11, 11), d(11, 14), null, "Under Review", "Side collision, car towed", true),
            claim(9L, "CLM-2026-0419", "Lim Wei Jie", "ETQ-TR-41203", "Travel", "420.00", d(11, 4), d(11, 8), d(11, 14), "Approved", "Lost baggage in Singapore", true),
            claim(10L, "CLM-2026-0402", "Kavitha Raman", "ETQ-MD-58821", "Medical", "760.00", d(10, 30), d(11, 3), d(11, 20), "Rejected", "Cosmetic treatment (not covered)", true),
            claim(11L, "CLM-2026-0395", "Ahmad Faizal bin Osman", "ETQ-LF-10044", "Death benefit", "50000.00", d(10, 20), d(10, 25), d(11, 18), "Approved", "Death benefit for policyholder's father", true),
            claim(12L, "CLM-2026-0469", "Tan Mei Ling", "ETQ-MD-61002", "Medical", "310.00", d(11, 24), d(11, 26), null, "Under Review", "Physiotherapy sessions", true),
            claim(13L, "CLM-2026-0451", "Mohd Hafiz bin Yusof", "ETQ-PR-80312", "Property damage", "2300.00", d(11, 13), d(11, 17), null, "Pending", "Kitchen fire damage", false));

    public List<Claim> findAll() {
        return claims;
    }

    public List<Claim> findMine() {
        return claims.stream().filter(c -> c.customerName().equals(DEMO_CUSTOMER)).toList();
    }

    public Claim findById(Long id) {
        return claims.stream().filter(c -> c.id().equals(id)).findFirst().orElse(null);
    }

    /** Claims the officer still has to work on, oldest first. */
    public List<Claim> reviewQueue() {
        return claims.stream()
                .filter(c -> c.status().equals("Under Review") || c.status().equals("Pending"))
                .sorted(Comparator.comparing(Claim::submittedOn))
                .toList();
    }

    public List<String> claimTypes() {
        return List.of("Medical", "Hospitalisation", "Motor accident", "Property damage", "Travel", "Death benefit");
    }

    /** Policies of the demo customer, shown in the claim form. */
    public List<String> myPolicies() {
        return List.of("ETQ-MD-30215 (Takaful Medical Plus)", "ETQ-MT-55120 (Takaful Motor)", "ETQ-TR-11873 (Travel Care)");
    }

    // ---------- helpers that build the sample data ----------

    private static LocalDate d(int month, int day) {
        return LocalDate.of(2026, month, day);
    }

    private static Claim claim(Long id, String no, String customer, String policy, String type, String amount,
                               LocalDate incident, LocalDate submitted, LocalDate decided, String status,
                               String description, boolean allDocs) {
        return new Claim(id, no, customer, policy, type, new BigDecimal(amount), incident, submitted, decided,
                status, description, documentsFor(type, no, allDocs));
    }

    /** Required documents per claim type. If allDocs is false, the last one is still missing. */
    private static List<ClaimDocument> documentsFor(String type, String claimNo, boolean allDocs) {
        List<String> names = switch (type) {
            case "Motor accident" -> List.of("Claim form", "Police report", "Repair estimate", "Photos of damage");
            case "Property damage" -> List.of("Claim form", "Photos of damage", "Repair quotation");
            case "Travel" -> List.of("Claim form", "Boarding pass", "Airline / incident letter");
            case "Death benefit" -> List.of("Claim form", "Death certificate", "Beneficiary IC");
            default -> List.of("Claim form", "Medical report", "Hospital bill / receipt");
        };
        List<ClaimDocument> docs = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            boolean received = allDocs || i < names.size() - 1;
            String file = received ? claimNo + "-" + (i + 1) + ".pdf" : null;
            docs.add(new ClaimDocument(names.get(i), file, received));
        }
        return docs;
    }
}
