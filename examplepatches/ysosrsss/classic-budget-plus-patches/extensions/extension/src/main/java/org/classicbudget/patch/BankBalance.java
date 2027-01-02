package org.classicbudget.patch;

import java.util.ArrayList;
import java.util.List;

/** Compares the balance of one YNAB account with the balances given by the bank. No screen and no network here. */
final class BankBalance {
    private BankBalance() {
    }

    /** One mapped YNAB account in the review: what the bank says its balance is, and what it has not confirmed. */
    static final class AccountCheck {
        long accountId;
        /** YNAB account guid and the bank accounts (identification hashes) feeding it. */
        String guid = "";
        List<String> hashes = new ArrayList<>();
        /** The account's newest YNAB balance adjustment, or null. */
        BankImportCore.Existing lastAdjustment;
        String budgetAccount, from, until, currency;
        /** Day of the download; a balance without its own date (PKO) is as of it, also when looked at later. */
        String downloadDay;
        int scale;
        List<EnableBankingCore.Balance> bank = new ArrayList<>();
        String bankProblem = "";
        /** Bank accounts feeding this YNAB account; above one the bank balance is their sum. */
        int feeds;
        List<BankImportCore.Existing> existing = new ArrayList<>();

        /** Everything is judged as of the download: a list opened again days later knows nothing of those days. */
        void asOf(String day) {
            downloadDay = day;
            until = BankImportStore.shift(day, -BankImportCore.BOOKING_DAYS);
        }
    }

    /** YNAB against the bank for one account; null without a comparable bank balance. */
    static final class BalanceCheck {
        String label;
        long diff, holds, waitingAmount, pendingAmount;
        /** The YNAB amount actually set against the bank: the balance minus pending or waiting entries. */
        long ynab;
        int pending;
        /** Recent YNAB entries the bank has not booked yet (typed in or from a notification): likely in the holds. */
        int waiting;
        /** The bank wrote more decimals than the budget keeps. */
        boolean precision;
        /** YNAB entries dated after the day of the bank's balance (e.g. a schedule entered today, balance from yesterday). */
        int later;
        long laterAmount;
        String balanceDate = "";
        /** Of those: entered by a schedule up to the balance's day, not shown by the bank yet (Spotify, 14.12). */
        int scheduledCount;
        /** Their payees, for the card ("Spotify"). */
        final List<String> scheduledPayees = new ArrayList<>();
        /** Their days, one for each payee above. */
        final List<String> scheduledDays = new ArrayList<>();
        /** The bank gave no date for its balance (PKO): the day of the download stands in. */
        boolean dateFromDownload;
    }

    static BalanceCheck compare(AccountCheck check, long ynab) {
        return compare(check, ynab, check.downloadDay == null ? BankImportStore.today(0) : check.downloadDay);
    }

    static BalanceCheck compare(AccountCheck check, long ynab, String downloadDay) {
        if (check.bank.isEmpty()) return null;
        EnableBankingCore.Balance available = null;
        EnableBankingCore.Balance booked = null;
        for (EnableBankingCore.Balance b : check.bank) {
            if (b.label.equals("dostępne") && available == null) available = b;
            if (b.label.equals("zaksięgowane") && booked == null) booked = b;
        }
        // Compare with the booked balance when the bank gives it: holds are not in it, and some banks
        // (PKO) never return pending lines, so the available balance can't match YNAB until they are booked.
        EnableBankingCore.Balance base = booked != null ? booked : check.bank.get(0);
        try {
            BalanceCheck all = against(check, check.existing, ynab, base, booked, available, downloadDay);
            if (all.diff == 0) return all;
            return withoutLater(all, check, ynab, base, booked, available, downloadDay);
        } catch (ArithmeticException tooPrecise) {
            return null;
        }
    }

    /** {@code ynab} (the sum of {@code entries} and everything older) against the bank's balances. */
    private static BalanceCheck against(AccountCheck check, List<BankImportCore.Existing> entries, long ynab,
                                        EnableBankingCore.Balance base, EnableBankingCore.Balance booked,
                                        EnableBankingCore.Balance available, String downloadDay) {
        BalanceCheck out = new BalanceCheck();
        out.label = base.label;
        long bank = new java.math.BigDecimal(base.amount).movePointRight(check.scale).longValueExact();
        long compared = ynab;
        if (base == booked) {
            // Pending lines already imported (e.g. Revolut) are in YNAB but not yet in the booked balance.
            for (BankImportCore.Existing e : entries) {
                if (e.deleted || BankImportCore.pendingMarkers(e.memo).isEmpty()) continue;
                compared -= e.amount;
                out.pendingAmount += e.amount;
                out.pending++;
            }
            // Entered in YNAB in the last days before the download and not booked in it (PKO gives no pending lines): a hold at most.
            String recent = BankImportStore.shift(downloadDay, -BankImportCore.BOOKING_DAYS);
            long waitingAmount = 0;
            int waiting = 0;
            for (BankImportCore.Existing e : entries) {
                if (e.deleted || e.adjustment || e.cleared != 0 || !BankImportCore.markers(e.memo).isEmpty()
                    || e.date.compareTo(recent) < 0) continue;
                waitingAmount += e.amount;
                waiting++;
            }
            // Only what the bank's holds can cover: once the purchase is booked the hold is gone, and a typo or a
            // duplicate left in YNAB shows as a difference at once.
            long holds = available == null ? Long.MAX_VALUE
                : bank - new java.math.BigDecimal(available.amount).movePointRight(check.scale).longValueExact();
            if (waiting > 0 && -waitingAmount <= Math.max(0, holds) && waitingAmount <= 0) {
                compared -= waitingAmount;
                out.waitingAmount = waitingAmount;
                out.waiting = waiting;
            }
        }
        out.diff = compared - bank;
        out.ynab = compared;
        if (base == booked && available != null) {
            long availableAmount = new java.math.BigDecimal(available.amount).movePointRight(check.scale).longValueExact();
            out.holds = bank - availableAmount;
            // YNAB has most of the holds already (entered by hand or from notifications) but not all, or not the
            // same recent entries the guess above took: the available balance is then the nearer, honest base,
            // and what is left is what YNAB really lacks (e.g. one payment whose notification was missed).
            // Equal to it, nothing is missing: adjusting to the booked balance would count the holds twice.
            if (out.diff != 0 && Math.abs(ynab - availableAmount) < Math.abs(out.diff)) {
                out.label = available.label;
                out.diff = ynab - availableAmount;
                out.ynab = ynab;
                out.pending = 0;
                out.pendingAmount = 0;
                out.waiting = 0;
                out.waitingAmount = 0;
            }
        }
        return out;
    }

    /**
     * The bank's balance is as of its reference date (Revolut 14.12: "13.12" while Spotify, entered by its schedule on
     * 14.12, was not charged yet): YNAB entries dated after that day cannot be in it. They are left out only when that
     * brings YNAB nearer to the bank.
     * A schedule of the balance's own day or up to BOOKING_DAYS before is left out too while the bank has not confirmed
     * it (no bank marker, uncleared): YNAB enters it in the morning, the bank charges it during the day, after a weekend
     * or after holidays, and Enable Banking shows it later still (Revolut 14.12 evening: "dostępne (14.12)" without
     * Spotify). Older ones are listed as "In YNAB but not at the bank". Other entries of those days are not left out: a
     * purchase from a notification is entered when the money moves. Without the bank's date (PKO) the download day
     * stands in.
     * They are taken out before the balance to compare with is chosen, and the whole comparison is made again without
     * them: taken out afterwards, a hold YNAB lacks showed as a difference (PKO 16.12). No entry counts twice.
     */
    private static BalanceCheck withoutLater(BalanceCheck all, AccountCheck check, long ynab, EnableBankingCore.Balance base,
                                             EnableBankingCore.Balance booked, EnableBankingCore.Balance available, String downloadDay) {
        boolean dated = base.date != null && base.date.length() >= 10;
        String day = dated ? base.date.substring(0, 10) : downloadDay;
        long laterAmount = 0;
        int later = 0;
        int scheduledCount = 0;
        List<String> payees = new ArrayList<>();
        List<String> days = new ArrayList<>();
        java.util.Set<String> named = new java.util.HashSet<>();
        String recent = BankImportStore.shift(day, -BankImportCore.BOOKING_DAYS);
        List<BankImportCore.Existing> rest = new ArrayList<>();
        for (BankImportCore.Existing e : check.existing) {
            if (e.deleted || e.adjustment || e.date == null || e.date.length() < 10) {
                rest.add(e);
                continue;
            }
            String entered = e.date.substring(0, 10);
            boolean after = entered.compareTo(day) > 0;
            boolean unseenSchedule = !after && entered.compareTo(recent) >= 0 && e.scheduled && e.cleared == 0
                && BankImportCore.markers(e.memo).isEmpty();
            if (!after && !unseenSchedule) {
                rest.add(e);
                continue;
            }
            laterAmount += e.amount;
            later++;
            if (unseenSchedule) {
                scheduledCount++;
                String payee = e.payee == null ? "" : e.payee;
                if (named.add(entered + payee)) {
                    payees.add(payee);
                    days.add(entered);
                }
            }
        }
        if (later == 0) return all;
        BalanceCheck out = against(check, rest, ynab - laterAmount, base, booked, available, downloadDay);
        if (Math.abs(out.diff) >= Math.abs(all.diff)) return all;
        out.later = later;
        out.laterAmount = laterAmount;
        out.balanceDate = day;
        out.scheduledCount = scheduledCount;
        out.scheduledPayees.addAll(payees);
        out.scheduledDays.addAll(days);
        out.dateFromDownload = !dated;
        return out;
    }

    /** Matching the booked balance: the part of the bank's holds that is not in YNAB yet. */
    static long holdsNotEntered(BalanceCheck balance) {
        if (balance.diff != 0 || !balance.label.equals("zaksięgowane")) return 0;
        return Math.max(0, balance.holds + balance.waitingAmount + balance.pendingAmount);
    }

    /**
     * Whether "Adjust to the bank" may be offered. Not when YNAB only lacks a part of the holds: the bank sends that
     * expense once it is booked, and with an adjustment it would count twice.
     */
    static boolean adjustable(BalanceCheck balance) {
        boolean missingHold = balance.label.equals("dostępne") && balance.diff > 0 && balance.diff <= balance.holds;
        return balance.diff != 0 && !missingHold;
    }
}
