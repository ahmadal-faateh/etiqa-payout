package my.utm.payout.domain;

/** The four roles from the slides. The label is what the pages display. */
public enum Role {
    ADMIN("Administrator"),
    CUSTOMER("Customer"),
    CLAIMS_OFFICER("Claims Officer"),
    FINANCIAL_OFFICER("Financial Officer");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
