package my.utm.payout.domain;

import java.time.LocalDate;

/** M1: a user account managed by the administrator. status = Active, Disabled or Frozen. */
public record AppUser(Long id, String fullName, String username, String email, String phone,
                      Role role, String status, LocalDate createdOn) {
}
