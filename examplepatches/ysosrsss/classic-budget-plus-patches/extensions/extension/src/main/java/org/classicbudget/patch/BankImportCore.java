package org.classicbudget.patch;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure Java decisions for importing booked bank transactions into one budget account (no Android, no DB).
 * Mirrors Actual Budget: a bank id first, then the same amount within REGISTER_DAYS for a manual entry.
 */
public final class BankImportCore {
    private static String tr(String en, String pl) { return PlusLang.tr(en, pl); }
    /** Schedules, released holds and transfer peers: a short window. */
    public static final int MATCH_DAYS = 3;
    /**
     * Manual register entries: Actual Budget's window (7 days before or after). The nearest date wins, an entry with
     * the same payee first; one entry is linked to at most one bank row. The payee may differ (bank: full legal
     * name, register: the user's short name): linking keeps the user's payee, category and date.
     */
    public static final int REGISTER_DAYS = 7;
    /**
     * A notification about a scheduled payment: up to ALERT_EARLY_DAYS before the due date, up to ALERT_LATE_DAYS
     * after it (holidays and weekends move the booking later, rarely earlier). Wider than MATCH_DAYS because the user
     * always confirms the offer; bank import keeps MATCH_DAYS.
     */
    public static final int ALERT_EARLY_DAYS = 3;
    public static final int ALERT_LATE_DAYS = 7;
    /** "[bank:<10 hex>]" for booked lines, "[bank:<10 hex>~]" for lines imported while still pending. */
    private static final Pattern MARKER = Pattern.compile("\\[bank:([0-9a-f]{10})(~?)\\]");

    private BankImportCore() {
    }

    /**
     * UPDATE: a pending line imported earlier is now booked (same bank id): make it cleared, bank amount/date.
     * STALE: an imported pending line the bank no longer reports (hold released): offer deletion, never automatic.
     * SCHEDULE: no register entry yet, but a scheduled transaction of this account is due within MATCH_DAYS with
     * the same amount: enter that occurrence now (as the original scheduler would) and link it, so the scheduler
     * does not add a second copy later.
     */
    public enum Action { NEW, MATCH, ALREADY, AMBIGUOUS, UNSUPPORTED, UPDATE, STALE, SCHEDULE }

    /** A row of txnTable in the mapped account (top-level rows only; split children are not candidates). */
    public static final class Existing {
        public long id;
        public String date;
        public long amount;
        long categoryId;
        public String memo;
        public boolean deleted;
        public int cleared;
        public String payee;
        public boolean transfer;
        /** Parent of split lines. */
        public boolean split;
        /** A balance adjustment YNAB entered itself (reconciliation, manual or starting balance). */
        public boolean adjustment;
        /** Set only for entries of other accounts (a purchase typed into the wrong account). */
        public long accountId;
        public String accountName = "";
        /** Entered by a schedule (dateEnteredFromSchedule set): YNAB enters it in the morning, the bank charges later. */
        public boolean scheduled;
    }

    /**
     * YNAB 4 enters balance corrections under these fixed payee names. They have no bank operation behind them,
     * so they are never linked to a bank line nor reported as unconfirmed; the balance check shows their effect.
     */
    public static boolean isAdjustmentPayee(String payee) {
        return "Manual Balance Adjustment".equals(payee) || "Reconciliation Balance Adjustment".equals(payee)
            || "Starting Balance".equals(payee);
    }

    /**
     * A transfer, a split parent or a reconciled entry: linking only adds the marker (and cleared for an
     * uncleared entry). Its date is never changed and it is never linked without review.
     */
    public static boolean delicate(Existing e) {
        return e.transfer || e.split || e.cleared == 2;
    }

    /**
     * A booked hold is entered without asking, except when the bank changes the amount of a transfer, a split or a
     * reconciled entry: the other side, the parts or a closed reconciliation then need a person.
     */
    static boolean settlesQuietly(Decision d) {
        return !d.candidates.isEmpty() && (d.candidates.get(0).amount == d.amount || !delicate(d.candidates.get(0)));
    }

    /** The next due occurrence of a scheduled transaction of the mapped account (scheduledTxnTable top-level row). */
    public static final class Scheduled {
        public long id;
        public String guid;
        /** The occurrence that the original scheduler would enter next (YYYY-MM-DD). */
        public String date;
        public long amount;
        public String frequency;
        public String payee;
        public String memo;
        /** Single-entity scheduled transfer (targAccountId). */
        long sourceAccountId, targetAccountId;
        boolean reverse;
        public boolean transfer;
        public boolean split;

        /** Entered by the original form path without asking only when it is a plain one-account transaction. */
        public boolean simple() {
            return !transfer && !split;
        }
    }

    public static final class Decision {
        public BankRow row;
        int scale;
        public long amount;
        public String marker;
        public Action action;
        /** MATCH: the manual entry to update. AMBIGUOUS: candidates to choose from. */
        public final List<Existing> candidates = new ArrayList<>();
        /**
         * SCHEDULE: the occurrence to enter (first). NEW: due scheduled transactions to offer in the review
         * (same amount, or a different amount for a plain one, e.g. a utility bill); never chosen automatically.
         */
        public final List<Scheduled> schedules = new ArrayList<>();
        public String reason = "";

        Existing existing(long id) {
            for (Existing entry : candidates) if (entry.id == id) return entry;
            return null;
        }

        boolean updatesHold(long id) {
            Existing entry = existing(id);
            return action == Action.UPDATE || (action == Action.AMBIGUOUS && !row.pending && entry != null
                && !entry.transfer && !pendingMarkers(entry.memo).isEmpty());
        }
    }

    /** A purchase is normally booked within this many days; younger manual entries are not asked about yet. */
    public static final int BOOKING_DAYS = 4;
    /** Bank rows offered for an unconfirmed entry: this many days around the entry's date. */
    public static final int SUGGEST_DAYS = 5;

    /**
     * Manual entries the bank has not confirmed: uncleared, no bank id, not linked by this review, dated inside the
     * fetched period and old enough to be booked. Any mistake (amount, date, account, a duplicate) ends up here,
     * whatever its size. Ids in {@code linked} are entries that a review line links to or offers for a choice.
     */
    public static List<Existing> unconfirmed(List<Existing> existing, Set<Long> linked, String from, String until) {
        List<Existing> out = new ArrayList<>();
        for (Existing e : existing) {
            if (e.deleted || e.adjustment || e.cleared != 0 || e.amount == 0 || linked.contains(e.id) || !markers(e.memo).isEmpty()) continue;
            if (e.date.compareTo(from) < 0 || e.date.compareTo(until) > 0) continue;
            out.add(e);
        }
        java.util.Collections.sort(out, (a, b) -> a.date.equals(b.date) ? Long.compare(a.id, b.id) : a.date.compareTo(b.date));
        return out;
    }

    /**
     * An entry already confirmed by the bank that the unconfirmed one probably duplicates (typed by hand, then imported):
     * same direction within SUGGEST_DAYS, and the same payee with an amount within 10% or any payee within 2%.
     */
    public static Existing possibleDuplicate(Existing entry, List<Existing> existing) {
        Existing best = null;
        long bestDiff = Long.MAX_VALUE;
        long size = Math.abs(entry.amount);
        for (Existing e : existing) {
            if (e.id == entry.id || e.deleted || e.amount == 0 || (e.amount < 0) != (entry.amount < 0) || markers(e.memo).isEmpty()) continue;
            if (dayDistance(e.date, entry.date) > SUGGEST_DAYS) continue;
            long diff = Math.abs(e.amount - entry.amount);
            boolean same = specificPayee(e.payee) && specificPayee(entry.payee) && samePayee(e.payee, entry.payee);
            if (!(diff * 50 <= size || (same && diff * 10 <= size))) continue;
            if (diff < bestDiff) {
                best = e;
                bestDiff = diff;
            }
        }
        return best;
    }

    /**
     * A typo of the same amount: two digits swapped (10,42 / 10,24), one digit different (34,24 / 34,26) or a few
     * cents apart. Same direction only; exact amounts are not "similar" (they are matched or offered as equal).
     */
    public static boolean similarAmount(long a, long b) {
        if (a == b || a == 0 || b == 0 || (a < 0) != (b < 0)) return false;
        if (Math.abs(a - b) <= 5) return true;
        String x = Long.toString(Math.abs(a));
        String y = Long.toString(Math.abs(b));
        if (x.length() != y.length()) return false;
        int first = -1, second = -1, count = 0;
        for (int i = 0; i < x.length(); i++) {
            if (x.charAt(i) == y.charAt(i)) continue;
            if (++count > 2) return false;
            if (first < 0) first = i;
            else second = i;
        }
        if (count == 1) return true;
        return second == first + 1 && x.charAt(first) == y.charAt(second) && x.charAt(second) == y.charAt(first);
    }

    /**
     * Entries the user may have typed for this bank line by mistake: a similar amount in the same account, or the same
     * or a similar amount in another account (cash instead of the bank). Only plain entries the bank has not confirmed
     * (uncleared, no bank id, not a transfer, split or adjustment, not taken by another line). The same amount within
     * REGISTER_DAYS, a similar one within MATCH_DAYS. Order: equal amount, the same payee, the nearest date.
     */
    public static List<Existing> mistakes(Decision d, String payee, List<Existing> pool, Set<Long> taken, boolean otherAccount, int limit) {
        List<Object[]> scored = new ArrayList<>();
        for (Existing e : pool) {
            if (e.deleted || e.adjustment || e.transfer || e.split || e.cleared != 0 || taken.contains(e.id)
                || !markers(e.memo).isEmpty()) continue;
            boolean equal = e.amount == d.amount;
            if (equal ? !otherAccount : !similarAmount(e.amount, d.amount)) continue;
            int days = dayDistance(e.date, d.row.date);
            if (days > (equal ? REGISTER_DAYS : MATCH_DAYS)) continue;
            boolean same = specificPayee(payee) && specificPayee(e.payee) && samePayee(payee, e.payee);
            scored.add(new Object[] {e, (equal ? 0 : 2) + (same ? 0 : 1), days});
        }
        java.util.Collections.sort(scored, (a, b) -> {
            int c = Integer.compare((Integer) a[1], (Integer) b[1]);
            return c != 0 ? c : Integer.compare((Integer) a[2], (Integer) b[2]);
        });
        List<Existing> out = new ArrayList<>();
        for (Object[] s : scored) if (out.size() < limit) out.add((Existing) s[0]);
        return out;
    }

    /** The amount of an unconfirmed entry may be corrected to the bank's only for a plain one-account entry. */
    public static boolean correctable(Existing e) {
        return !e.transfer && !e.split && e.cleared == 0;
    }

    /**
     * Booked bank rows still to be entered that may be the same purchase as {@code entry}: same direction, within
     * SUGGEST_DAYS. Order: the same payee first, then the closest amount, then the closest date. names[i] is the
     * payee shown for free[i] (after rules and notifications).
     */
    public static List<Decision> suggestions(Existing entry, List<Decision> free, List<String> names, int limit) {
        List<Object[]> scored = new ArrayList<>();
        for (int i = 0; i < free.size(); i++) {
            Decision d = free.get(i);
            if (d.row.pending || d.amount == 0 || (d.amount < 0) != (entry.amount < 0)) continue;
            int days = dayDistance(entry.date, d.row.date);
            if (days > SUGGEST_DAYS) continue;
            String name = names.get(i);
            boolean same = specificPayee(name) && specificPayee(entry.payee) && samePayee(name, entry.payee);
            scored.add(new Object[] {d, same ? 0 : 1, Math.abs(d.amount - entry.amount), days});
        }
        java.util.Collections.sort(scored, (a, b) -> {
            int c = Integer.compare((Integer) a[1], (Integer) b[1]);
            if (c == 0) c = Long.compare((Long) a[2], (Long) b[2]);
            return c != 0 ? c : Integer.compare((Integer) a[3], (Integer) b[3]);
        });
        List<Decision> out = new ArrayList<>();
        for (Object[] s : scored) if (out.size() < limit) out.add((Decision) s[0]);
        return out;
    }

    /** At most this many bank lines are offered as one YNAB entry (two tickets, three parts of one payment). */
    public static final int GROUP_MAX = 3;

    /**
     * Bank lines that together are one YNAB entry typed as their sum (two monthly fees 100 + 100 entered as 200, two
     * 4,40 tickets as 8,80): 2..GROUP_MAX booked lines of the same direction within MATCH_DAYS of the entry whose
     * amounts add up exactly. The set with the nearest dates wins, then the smaller one; two different best sets
     * (an equal score) give null, so a guess is never offered. Only offered in the review, never saved on its own.
     */
    public static List<Decision> sumGroup(Existing entry, List<Decision> free) {
        List<Decision> pool = new ArrayList<>();
        for (Decision d : free) {
            if (d.row.pending || d.amount == 0 || (d.amount < 0) != (entry.amount < 0)) continue;
            if (Math.abs(d.amount) >= Math.abs(entry.amount)) continue;
            if (dayDistance(d.row.date, entry.date) > MATCH_DAYS) continue;
            pool.add(d);
        }
        List<Decision> best = null;
        int bestScore = Integer.MAX_VALUE;
        boolean tie = false;
        int n = pool.size();
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                long two = pool.get(i).amount + pool.get(j).amount;
                if (two == entry.amount) {
                    List<Decision> set = java.util.Arrays.asList(pool.get(i), pool.get(j));
                    int score = groupScore(entry, set);
                    if (score < bestScore) {
                        best = set;
                        bestScore = score;
                        tie = false;
                    } else if (score == bestScore) {
                        tie = !sameAmounts(best, set) || tie;
                    }
                }
                if (GROUP_MAX < 3) continue;
                for (int k = j + 1; k < n; k++) {
                    if (two + pool.get(k).amount != entry.amount) continue;
                    List<Decision> set = java.util.Arrays.asList(pool.get(i), pool.get(j), pool.get(k));
                    int score = groupScore(entry, set);
                    if (score < bestScore) {
                        best = set;
                        bestScore = score;
                        tie = false;
                    } else if (score == bestScore) {
                        tie = !sameAmounts(best, set) || tie;
                    }
                }
            }
        }
        return tie || best == null ? null : new ArrayList<>(best);
    }

    /** The furthest date first (×10), then the number of lines: lower is better. */
    private static int groupScore(Existing entry, List<Decision> set) {
        int far = 0;
        for (Decision d : set) far = Math.max(far, dayDistance(d.row.date, entry.date));
        return far * 10 + set.size();
    }

    /**
     * Two equally good sets of the same amounts (three 4,40 tickets for one 8,80 entry) differ only in which equal
     * lines are taken: any of them is right, so it is not a tie.
     */
    private static boolean sameAmounts(List<Decision> a, List<Decision> b) {
        if (a == null || a.size() != b.size()) return false;
        List<Long> x = new ArrayList<>();
        List<Long> y = new ArrayList<>();
        for (Decision d : a) x.add(d.amount);
        for (Decision d : b) y.add(d.amount);
        java.util.Collections.sort(x);
        java.util.Collections.sort(y);
        return x.equals(y);
    }

    /**
     * Two bank accounts mapped to the same YNAB account: a move between them ("Między Twoimi kontami") is +X on one
     * and −X on the other, within INTERNAL_DAYS. In one YNAB account it changes nothing, so neither side is entered.
     */
    public static final int INTERNAL_DAYS = 2;

    /** A short, stable marker kept in the memo: it travels with the budget to every device. */
    public static String marker(BankRow row) throws Exception {
        if (row.sourceId == null || row.sourceId.isEmpty()) return "";
        return "[bank:" + EnableBankingCore.sha256Hex(row.sourceId).substring(0, 10) + "]";
    }

    /** Bank ids in a memo, normalised to the booked form "[bank:…]" (pending and booked compare equal). */
    public static Set<String> markers(String memo) {
        Set<String> out = new HashSet<>();
        if (memo == null) return out;
        Matcher m = MARKER.matcher(memo);
        while (m.find()) out.add("[bank:" + m.group(1) + "]");
        return out;
    }

    /** Bank ids that were written while the line was pending (normalised form). */
    public static Set<String> pendingMarkers(String memo) {
        Set<String> out = new HashSet<>();
        if (memo == null) return out;
        Matcher m = MARKER.matcher(memo);
        while (m.find()) if (!m.group(2).isEmpty()) out.add("[bank:" + m.group(1) + "]");
        return out;
    }

    /** The marker to write for this row: the pending form while the bank has not booked it. */
    public static String writtenMarker(BankRow row, String marker) {
        return row.pending && !marker.isEmpty() ? marker.substring(0, marker.length() - 1) + "~]" : marker;
    }

    public static int dayDistance(String a, String b) {
        return Math.abs(day(a) - day(b));
    }

    private static int day(String date) {
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"), Locale.ROOT);
        c.clear();
        c.set(Integer.parseInt(date.substring(0, 4)), Integer.parseInt(date.substring(5, 7)) - 1, Integer.parseInt(date.substring(8, 10)));
        return (int) (c.getTimeInMillis() / 86400000L);
    }

    /**
     * One decision per bank row. Competing bank rows leave a shared candidate for explicit review.
     * Deleted rows with the marker still block a new import (deleted transactions do not come back).
     */
    public static List<Decision> plan(List<BankRow> rows, List<Existing> existing, String staleBefore,
                                      List<Scheduled> schedules, String currency, int scale) throws Exception {
        return plan(rows, existing, staleBefore, null, schedules, currency, scale);
    }

    /** {@code downloaded}: the day of the list; an entry dated after it cannot have vanished from it. */
    static List<Decision> plan(List<BankRow> downloadedRows, List<Existing> existing, String staleBefore, String downloaded,
                               List<Scheduled> schedules, String currency, int scale) throws Exception {
        List<BankRow> rows = withoutRepeats(downloadedRows);
        Map<String, Existing> byMarker = new HashMap<>();
        for (Existing e : existing) for (String m : markers(e.memo)) if (!byMarker.containsKey(m) || !e.deleted) byMarker.put(m, e);
        Set<String> reported = new HashSet<>();
        for (BankRow row : rows) {
            String m = marker(row);
            if (!m.isEmpty()) reported.add(m);
        }
        // Imported pending lines (uncleared, with a marker) whose bank id disappeared: either booked under a new id
        // (matched below) or released (STALE).
        List<Existing> orphans = new ArrayList<>();
        for (Existing e : existing) {
            if (e.deleted || e.transfer || e.cleared != 0) continue;
            Set<String> own = pendingMarkers(e.memo);
            if (!own.isEmpty() && java.util.Collections.disjoint(markers(e.memo), reported)) orphans.add(e);
        }
        Set<Long> retainedPending = new HashSet<>();
        Map<Long, List<Decision>> unmatched = new HashMap<>();
        boolean compatibleRows = true;
        List<Decision> out = new ArrayList<>();
        for (BankRow row : rows) {
            Decision d = new Decision();
            d.row = row;
            d.scale = scale;
            try {
                if (!currency.equals(row.currency)) throw new ArithmeticException();
                d.amount = new BigDecimal(row.amount).movePointRight(scale).longValueExact();
            } catch (ArithmeticException incompatible) {
                compatibleRows = false;
                d.action = Action.UNSUPPORTED;
                d.reason = tr("Currency or amount precision differs from the budget", "Waluta lub precyzja kwoty różni się od budżetu");
                out.add(d);
                continue;
            }
            d.marker = marker(row);
            Existing known = d.marker.isEmpty() ? null : byMarker.get(d.marker);
            if (row.reverted) {
                d.action = Action.UNSUPPORTED;
                d.reason = tr("reversed by the bank", "cofnięta przez bank");
            } else if (d.amount == 0) {
                // Card verification (a 0.00 authorization when a card is added to a service): no money moved.
                d.action = Action.UNSUPPORTED;
                d.reason = tr("0.00 — card verification, nothing to enter", "0,00 — weryfikacja karty, nic do wpisania");
            } else if (d.marker.isEmpty()) {
                // No stable bank id: importing could duplicate on the next run. Never silently.
                d.action = Action.UNSUPPORTED;
                d.reason = tr("the bank gave no transaction ID", "bank nie podał identyfikatora operacji");
            } else if (known != null) {
                if (!known.deleted && !row.pending && pendingMarkers(known.memo).contains(d.marker)) {
                    d.action = Action.UPDATE;
                    d.candidates.add(known);
                } else {
                    d.action = Action.ALREADY;
                    d.candidates.add(known);
                }
            } else {
                d.action = Action.NEW;
                List<Decision> sameAmount = unmatched.get(d.amount);
                if (sameAmount == null) {
                    sameAmount = new ArrayList<>();
                    unmatched.put(d.amount, sameAmount);
                }
                sameAmount.add(d);
            }
            out.add(d);
        }
        List<Decision> fuzzy = new ArrayList<>();
        for (Decision d : out) {
            if (d.action != Action.NEW) continue;
            List<Decision> sameAmount = unmatched.get(d.amount);
            if (compatibleRows && staleBefore != null && !d.row.pending) {
                // A disappeared hold also needs a unique booking. Keep it when in doubt.
                for (Existing e : orphans) {
                    if (e.amount != d.amount || dayDistance(e.date, d.row.date) > MATCH_DAYS) continue;
                    d.candidates.add(e);
                    retainedPending.add(e.id);
                }
            }
            if (!d.candidates.isEmpty()) {
                // A booked line for an earlier imported hold: same reviewed path as before (never a silent guess).
                for (Existing e : registerCandidates(d, existing)) d.candidates.add(e);
                matchCandidate(d, sameAmount, true);
                continue;
            }
            fuzzy.add(d);
        }
        assignRegisterEntries(fuzzy, existing);
        for (Decision d : fuzzy) {
            if (d.action == Action.NEW) schedule(d, schedules, unmatched.get(d.amount));
        }
        if (compatibleRows && staleBefore != null) {
            for (Existing e : orphans) {
                if (retainedPending.contains(e.id) || e.date.compareTo(staleBefore) < 0
                    || downloaded != null && e.date.compareTo(downloaded) > 0) continue;
                Decision d = new Decision();
                BankRow row = new BankRow();
                row.date = e.date;
                row.valueDate = e.date;
                row.amount = java.math.BigDecimal.valueOf(e.amount, scale).toPlainString();
                row.currency = "";
                row.payee = e.payee == null ? "" : e.payee;
                row.memo = e.memo == null ? "" : e.memo;
                row.sourceId = "";
                row.pending = true;
                d.row = row;
                d.amount = e.amount;
                d.marker = "";
                d.scale = scale;
                d.action = Action.STALE;
                d.reason = tr("pending item vanished from the bank (hold released?)", "oczekująca zniknęła z banku (blokada zwolniona?)");
                d.candidates.add(e);
                out.add(d);
            }
        }
        return out;
    }

    /**
     * A bank may give the same line twice in one download (on two pages, or a hold next to its booking under the same id):
     * both would be new and the expense would be entered twice. The booked one stays. Lines that share an id but differ in
     * the amount, or are booked on different days, are different transactions of a careless bank and all stay.
     */
    private static List<BankRow> withoutRepeats(List<BankRow> rows) {
        List<BankRow> out = new ArrayList<>();
        for (BankRow row : rows) {
            int same = -1;
            for (int i = 0; i < out.size() && same < 0; i++) {
                BankRow other = out.get(i);
                if (row.sourceId == null || row.sourceId.isEmpty() || !row.sourceId.equals(other.sourceId) || row.reverted || other.reverted
                    || !row.currency.equals(other.currency) || new BigDecimal(row.amount).compareTo(new BigDecimal(other.amount)) != 0) continue;
                if (row.pending != other.pending || row.date.equals(other.date)) same = i;
            }
            if (same < 0) out.add(row);
            else if (out.get(same).pending && !row.pending) out.set(same, row);
        }
        return out;
    }

    /** Register entries a bank row may be linked to: same amount within REGISTER_DAYS, not yet linked to a bank id. */
    private static List<Existing> registerCandidates(Decision d, List<Existing> existing) {
        List<Existing> out = new ArrayList<>();
        for (Existing e : existing) {
            // A transfer keeps the other feed's marker in its shared memo, so a marker does not rule it out.
            if (e.deleted || e.adjustment || e.amount != d.amount || (!e.transfer && !markers(e.memo).isEmpty())) continue;
            if (dayDistance(e.date, d.row.date) <= REGISTER_DAYS) out.add(e);
        }
        return out;
    }

    /**
     * Actual Budget's fuzzy matching (accounts/sync.ts): first pairs with the same payee, then any pair; each time the
     * nearest date first. A register entry is used once, so two equal bank payments and one entry give one link and
     * one new line. Unlike Actual, pairs are taken globally by distance, not in bank order, so a later row cannot
     * take an entry that is closer to an earlier one. The chosen entry is first in candidates, the rest stay for review.
     */
    private static void assignRegisterEntries(List<Decision> rows, List<Existing> existing) {
        List<Object[]> pairs = new ArrayList<>();
        for (Decision d : rows) {
            for (Existing e : registerCandidates(d, existing)) {
                d.candidates.add(e);
                pairs.add(new Object[] {d, e});
            }
        }
        java.util.Comparator<Object[]> nearest = (a, b) -> {
            int byDistance = Integer.compare(dayDistance(((Existing) a[1]).date, ((Decision) a[0]).row.date),
                dayDistance(((Existing) b[1]).date, ((Decision) b[0]).row.date));
            if (byDistance != 0) return byDistance;
            return ((Decision) a[0]).row.date.compareTo(((Decision) b[0]).row.date);
        };
        java.util.Collections.sort(pairs, nearest);
        Set<Long> used = new HashSet<>();
        Set<Decision> linked = new HashSet<>();
        for (int pass = 0; pass < 2; pass++) {
            for (Object[] pair : pairs) {
                Decision d = (Decision) pair[0];
                Existing e = (Existing) pair[1];
                if (linked.contains(d) || used.contains(e.id)) continue;
                boolean samePayee = specificPayee(d.row.payee) && specificPayee(e.payee) && samePayee(d.row.payee, e.payee);
                if (pass == 0 && !samePayee) continue;
                linked.add(d);
                used.add(e.id);
                d.action = Action.MATCH;
                d.candidates.remove(e);
                d.candidates.add(0, e);
            }
        }
        for (Decision d : rows) {
            if (linked.contains(d)) continue;
            // Every candidate is linked to a closer bank row: this one is new (Actual adds it as well).
            d.candidates.clear();
        }
    }

    private static void matchCandidate(Decision d, List<Decision> rows, boolean pendingUpdate) {
        d.action = Action.AMBIGUOUS;
        if (d.candidates.size() != 1) return;
        Existing candidate = d.candidates.get(0);
        if (candidate.transfer) {
            d.reason = tr("Confirm the match with the existing transfer", "Potwierdź połączenie z istniejącym transferem");
        } else if (competes(d, rows, candidate.date, pendingUpdate)) {
            d.reason = tr("Several bank transactions match this entry", "Kilka operacji banku pasuje do tego wpisu");
        } else if (specificPayee(d.row.payee) && specificPayee(candidate.payee) && !samePayee(d.row.payee, candidate.payee)) {
            d.reason = tr("The bank and YNAB show different payees", "Bank i YNAB podają różnych płatników");
        } else {
            d.action = pendingUpdate ? Action.UPDATE : Action.MATCH;
        }
    }

    private static boolean competes(Decision d, List<Decision> rows, String date, boolean bookedOnly) {
        for (Decision other : rows) {
            if (!d.marker.equals(other.marker) && (!bookedOnly || !other.row.pending)
                && dayDistance(other.row.date, date) <= MATCH_DAYS) return true;
        }
        return false;
    }

    static boolean specificPayee(String name) {
        String normalized = PayeeRules.normalize(name);
        return !normalized.isEmpty();
    }

    private static boolean samePayee(String first, String second) {
        return PayeeRules.normalize(first).equals(PayeeRules.normalize(second));
    }

    /**
     * An exact amount and date offer a schedule. Preselect only a unique occurrence with the same known payee.
     */
    private static void schedule(Decision d, List<Scheduled> schedules, List<Decision> rows) {
        List<Scheduled> exact = new ArrayList<>();
        List<Scheduled> other = new ArrayList<>();
        for (Scheduled s : schedules) {
            if (s.date == null || dayDistance(s.date, d.row.date) > MATCH_DAYS) continue;
            if (s.amount == d.amount) exact.add(s);
            else if (s.simple() && s.amount != 0 && (s.amount < 0) == (d.amount < 0)) other.add(s);
        }
        if (exact.size() == 1 && specificPayee(d.row.payee) && samePayee(d.row.payee, exact.get(0).payee)
            && !d.row.purchase && !d.row.genericPayee && !competes(d, rows, exact.get(0).date, false)) {
            d.action = Action.SCHEDULE;
            d.schedules.add(exact.get(0));
            return;
        }
        d.schedules.addAll(exact);
        d.schedules.addAll(other);
    }

    /** Words that say nothing about who was paid. */
    private static final Set<String> COMMON_WORDS = new HashSet<>(java.util.Arrays.asList(
        "spolka", "akcyjna", "polska", "polski", "zoo", "bank", "przelew", "sklep", "firma", "uslugi", "oddzial", "the", "ltd", "inc", "transfer", "payment"));

    /**
     * Whether a new bank line can be the payment of a nearby schedule, so that it needs the user's choice. The same
     * amount always can. A purchase (card, BLIK) with another amount is not a standing order. Any other line can when
     * the amount is within a quarter of the scheduled one (a bill that changes), when the payees are related, or when
     * one of them is unknown. {@code payee} is the name the entry would get (after the user's payee rules).
     */
    static boolean mayBeSchedule(Decision d, Scheduled s, String payee) {
        if (s.amount == d.amount) return true;
        if (d.row.purchase) return false;
        if (Math.abs(s.amount - d.amount) <= Math.abs(s.amount) / 4) return true;
        String bank = d.row.genericPayee ? "" : d.row.payee;
        boolean ruled = specificPayee(payee) && !samePayee(payee, d.row.payee);
        if (!specificPayee(s.payee) || !specificPayee(bank) && !ruled) return true;
        return relatedPayee(bank, s.payee) || ruled && relatedPayee(payee, s.payee);
    }

    /** The same name or a common word: "ORANGE POLSKA S.A." and "Orange". */
    static boolean relatedPayee(String first, String second) {
        if (!specificPayee(first) || !specificPayee(second)) return false;
        if (samePayee(first, second)) return true;
        for (String a : words(first)) for (String b : words(second)) {
            if (a.equals(b) || Math.min(a.length(), b.length()) >= 4 && (a.startsWith(b) || b.startsWith(a))) return true;
        }
        return false;
    }

    private static List<String> words(String name) {
        List<String> out = new ArrayList<>();
        for (String word : PayeeRules.normalize(name).split("[^\\p{L}\\p{N}]+")) {
            if (word.length() >= 3 && !COMMON_WORDS.contains(word) && !word.matches("\\d+")) out.add(word);
        }
        return out;
    }

    /**
     * Schedules a bank notification may be: the same signed amount on the same account, due at most ALERT_EARLY_DAYS
     * after or ALERT_LATE_DAYS before the notification, and not entered yet (readSchedules already skips entered
     * occurrences). Incoming scheduled transfers are left out: they are entered from the account they start in.
     */
    public static List<Scheduled> alertSchedules(List<Scheduled> schedules, long amount, String date) {
        List<Scheduled> out = new ArrayList<>();
        for (Scheduled s : schedules) {
            if (s.reverse || s.date == null || s.amount != amount) continue;
            int late = day(date) - day(s.date);
            if (late < -ALERT_EARLY_DAYS || late > ALERT_LATE_DAYS) continue;
            out.add(s);
        }
        return out;
    }

    /** The original scheduler's id for one occurrence (core.backend.q.c): schedule guid, date, "_0". */
    public static String occurrenceGuid(Scheduled s) {
        return s.guid + "_" + s.date + "_0";
    }

    /** Memo with the old bank markers removed, so an UPDATE under a new bank id keeps exactly one marker. */
    public static String withoutMarkers(String memo) {
        return memo == null ? "" : MARKER.matcher(memo).replaceAll("").replaceAll("\\s+", " ").trim();
    }

    /**
     * YNAB 4 keeps one memo for both sides of a transfer: saving one side's bank line writes its text and marker into
     * the other side as well. Such a change, only adding a marker (and the bank text to an empty memo), is not an edit
     * by the user and must not stop the other side's link in the same or a later save.
     */
    public static boolean onlyPeerMarkerAdded(String before, String now) {
        String b = before == null ? "" : before.trim();
        String n = now == null ? "" : now.trim();
        if (b.equals(n)) return true;
        if (!markers(n).containsAll(markers(b)) || markers(n).size() <= markers(b).size()) return false;
        String plainBefore = withoutMarkers(b);
        return plainBefore.isEmpty() || plainBefore.equals(withoutMarkers(n));
    }

    /** Memo for a new or matched transaction: the user's text stays first, bank text and marker after it. */
    public static String memo(String existingMemo, BankRow row, String marker) {
        String base = existingMemo == null ? "" : existingMemo.trim();
        if (base.isEmpty()) base = row.memo == null ? "" : row.memo.trim();
        String joined = base.isEmpty() ? marker : base + " " + marker;
        // The original memo column has no hard limit, but very long bank texts clutter the register.
        if (joined.length() > 200 && (existingMemo == null || existingMemo.trim().isEmpty())) joined = base.substring(0, Math.max(0, 200 - marker.length() - 2)).trim() + "… " + marker;
        return joined;
    }

    /** A bank text must never become the original app's transfer payee syntax. */
    public static String safePayee(String payee) {
        String p = payee == null ? "" : payee.trim();
        if (p.toLowerCase(Locale.ROOT).startsWith("transfer :") || p.toLowerCase(Locale.ROOT).startsWith("transfer:")) p = "(bank) " + p;
        return p.length() > 100 ? p.substring(0, 100).trim() : p;
    }
}
