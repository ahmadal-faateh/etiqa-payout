package my.utm.payout.domain;

/** The logged-in user, stored in the HTTP session under the name "user". */
public record SessionUser(String username, String fullName, Role role) {
}
