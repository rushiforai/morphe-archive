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
