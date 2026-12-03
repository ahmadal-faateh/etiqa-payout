package my.utm.payout.domain;

/** M3: a document attached to a claim. received = false means the officer is still waiting for it. */
public record ClaimDocument(String name, String fileName, boolean received) {
}
