package my.utm.payout.domain;

/** One link in the sidebar. "section" is the heading it is grouped under. */
public record MenuItem(String section, String label, String url, String icon, String description) {
}
