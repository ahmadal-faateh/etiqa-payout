package my.utm.payout.domain;

/** M5: a bank account the customer links for withdrawals. */
public record BankAccount(Long id, String bankName, String accountHolder, String accountNumber, boolean primary) {

    /** Shows only the last 4 digits, e.g. "**** 4821" (misuse case MC04: masked account numbers). */
    public String maskedNumber() {
        String digits = accountNumber.replace(" ", "");
        return "**** " + digits.substring(digits.length() - 4);
    }
}
