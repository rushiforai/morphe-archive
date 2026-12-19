package org.classicbudget.patch;

import java.util.List;

final class BankRow {
    boolean purchase, genericPayee;
    /** Bank's own operation type (bank_transaction_code.code or a known remittance code) and its readable label. */
    String typeCode = "", typeLabel = "";
    /** The payee was taken from the bank's description because the profile says that type carries the shop there. */
    boolean payeeFromDescription;
    public String date;
    public String valueDate;
    /**
     * The day the purchase was made (Enable Banking transaction_date), written to YNAB for a new entry: the user
     * wants to know when they bought something, not when the bank booked it. Matching, checkpoints and windows
     * keep the booking date (date). Null or empty: the booking date.
     */
    public String purchaseDate;

    /** The date a new YNAB entry gets: the purchase day when the bank gave one, else the booking day. */
    String writeDate() {
        return purchaseDate != null && purchaseDate.matches("\\d{4}-\\d{2}-\\d{2}") ? purchaseDate : date;
    }
    public String kind;
    public String amount;
    public String currency;
    public String payee;
    public String memo;
    List<String> bankRemittance;
    public String sourceId;
    public boolean pending;
    /** Cancelled by the bank: money did not move, so it must never become a transaction. */
    public boolean reverted;
}
