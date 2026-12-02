package my.utm.payout.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import my.utm.payout.domain.AppUser;
import my.utm.payout.domain.Role;

/**
 * M1 User & Role Management (Hady).
 * Phase 1: hard-coded sample users. Phase 2: a UserDAO and the users table.
 */
@Service
public class UserService {

    private final List<AppUser> users = List.of(
            new AppUser(1L, "Siti Rahman", "admin", "siti.rahman@etiqa.demo", "012-334 5512", Role.ADMIN, "Active", LocalDate.of(2026, 1, 10)),
            new AppUser(2L, "Nur Aisyah binti Kamal", "customer", "aisyah.kamal@mail.demo", "017-882 1043", Role.CUSTOMER, "Active", LocalDate.of(2026, 3, 2)),
            new AppUser(3L, "Daniel Wong", "claims", "daniel.wong@etiqa.demo", "016-220 7781", Role.CLAIMS_OFFICER, "Active", LocalDate.of(2026, 1, 15)),
            new AppUser(4L, "Priya Nair", "finance", "priya.nair@etiqa.demo", "019-447 3320", Role.FINANCIAL_OFFICER, "Active", LocalDate.of(2026, 1, 15)),
            new AppUser(5L, "Lim Wei Jie", "weijie", "weijie.lim@mail.demo", "011-2398 4410", Role.CUSTOMER, "Active", LocalDate.of(2026, 4, 21)),
            new AppUser(6L, "Ahmad Faizal bin Osman", "faizal", "faizal.osman@mail.demo", "013-776 0921", Role.CUSTOMER, "Disabled", LocalDate.of(2026, 5, 8)),
            new AppUser(7L, "Kavitha Raman", "kavitha", "kavitha.r@mail.demo", "018-201 5567", Role.CUSTOMER, "Active", LocalDate.of(2026, 6, 30)),
            new AppUser(8L, "Tan Mei Ling", "meiling", "meiling.tan@mail.demo", "012-908 4432", Role.CUSTOMER, "Frozen", LocalDate.of(2026, 7, 19)));

    /** All users, or only one role when role is not null (used by the filter on the user list). */
    public List<AppUser> findAll(Role role) {
        return users.stream().filter(u -> role == null || u.role() == role).toList();
    }

    public AppUser findById(Long id) {
        return users.stream().filter(u -> u.id().equals(id)).findFirst().orElse(null);
    }

    public AppUser findByUsername(String username) {
        return users.stream().filter(u -> u.username().equals(username)).findFirst().orElse(null);
    }

    public long countByStatus(String status) {
        return users.stream().filter(u -> u.status().equals(status)).count();
    }
}
