package my.utm.payout.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import my.utm.payout.domain.Reinvestment;

/**
 * M6 Reinvestment (Ezmir). The demo customer's reinvestments, newest first.
 * Phase 2: a ReinvestmentDAO and the reinvestments table.
 */
@Service
public class ReinvestmentService {

    private final List<Reinvestment> reinvestments = List.of(
            new Reinvestment(3L, "RI-2026-0149", "Education Saver", "Investment-linked", new BigDecimal("500.00"), LocalDate.of(2026, 11, 28), "Approved"),
            new Reinvestment(2L, "RI-2026-0141", "Takaful Medical Plus", "Medical", new BigDecimal("300.00"), LocalDate.of(2026, 11, 24), "Approved"),
            new Reinvestment(1L, "RI-2026-0127", "Takaful Family Protect", "Family Takaful", new BigDecimal("1200.00"), LocalDate.of(2026, 11, 12), "Active"),
            new Reinvestment(5L, "RI-2026-0102", "Takaful Motor Top-up", "General Takaful", new BigDecimal("60.00"), LocalDate.of(2026, 10, 9), "Cancelled"),
            new Reinvestment(4L, "RI-2026-0098", "Retirement Growth", "Investment-linked", new BigDecimal("800.00"), LocalDate.of(2026, 10, 2), "Active"),
            new Reinvestment(7L, "RI-2026-0083", "Education Saver", "Investment-linked", new BigDecimal("250.00"), LocalDate.of(2026, 9, 22), "Active"),
            new Reinvestment(6L, "RI-2026-0076", "Takaful Family Protect", "Family Takaful", new BigDecimal("400.00"), LocalDate.of(2026, 9, 15), "Active"));

    public List<Reinvestment> findMine() {
        return reinvestments;
    }

    public Reinvestment findById(Long id) {
        return reinvestments.stream().filter(r -> r.id().equals(id)).findFirst().orElse(null);
    }

    public List<String> statuses() {
        return List.of("Approved", "Active", "Cancelled");
    }
}
