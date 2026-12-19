package org.classicbudget.patch;

import java.util.Calendar;
import java.util.Locale;
import java.util.Objects;

/**
 * Three-way merge of one schedule definition changed on two devices that did not know of each other's change.
 * Pure Java: references are GUIDs, amounts are in the database's integer unit. Database side: ScheduleConflict.
 *
 * Typical case: one phone sets an end date, the other enters the due payment and moves the schedule to its next
 * date. Compared with the last version both devices knew (the base), these are changes of different fields, so both
 * are kept. Every device computes the same result from the same three versions.
 */
final class ScheduleMerge {
    private ScheduleMerge() { }

    static final class Def {
        boolean deleted;
        String date, account, payee, category, target, memo, frequency;
        long amount;
        int twiceDay;

        Def copy() {
            Def d = new Def();
            d.deleted = deleted;
            d.date = date;
            d.account = account;
            d.payee = payee;
            d.category = category;
            d.target = target;
            d.memo = memo;
            d.frequency = frequency;
            d.amount = amount;
            d.twiceDay = twiceDay;
            return d;
        }
    }

    /** Both devices changed the same field differently: nothing here can tell which one the user wants. */
    static final class Clash extends Exception {
        Clash(String field) { super(field); }
    }

    /** The same schedule for the user; the language of the end marker does not matter. */
    static boolean same(Def a, Def b) {
        if (a.deleted || b.deleted) return a.deleted && b.deleted;
        return Objects.equals(a.date, b.date) && sameTerms(a, b);
    }

    /** Everything except the next date. */
    static boolean sameTerms(Def a, Def b) {
        return a.amount == b.amount
            && sameRepeat(a, b)
            && Objects.equals(a.account, b.account)
            && Objects.equals(a.payee, b.payee)
            && Objects.equals(a.category, b.category)
            && Objects.equals(a.target, b.target)
            && note(a.memo).equals(note(b.memo))
            && Objects.equals(ScheduleEnd.parse(a.memo), ScheduleEnd.parse(b.memo));
    }

    private static boolean sameRepeat(Def a, Def b) {
        return Objects.equals(a.frequency, b.frequency) && a.twiceDay == b.twiceDay;
    }

    private static String note(String memo) {
        String text = ScheduleEnd.strip(memo);
        return text == null ? "" : text;
    }

    static Def merge(Def base, Def local, Def incoming) throws Clash {
        if (same(local, incoming)) return local.copy();
        if (base == null || base.deleted) throw new Clash("base");
        if (local.deleted || incoming.deleted) {
            Def alive = local.deleted ? incoming : local;
            // Deleted on one device, only moved to the next date on the other: the deletion is the user's decision.
            if (!sameTerms(base, alive) || !entered(base, alive.date)) throw new Clash("deleted");
            return (local.deleted ? local : incoming).copy();
        }
        Def out = local.copy();
        out.amount = pick("amount", base.amount, local.amount, incoming.amount);
        out.account = pick("account", base.account, local.account, incoming.account);
        out.payee = pick("payee", base.payee, local.payee, incoming.payee);
        out.category = pick("category", base.category, local.category, incoming.category);
        out.target = pick("target", base.target, local.target, incoming.target);
        out.frequency = pick("frequency", base.frequency, local.frequency, incoming.frequency);
        out.twiceDay = pick("twiceDay", base.twiceDay, local.twiceDay, incoming.twiceDay);
        out.memo = memo(base.memo, local.memo, incoming.memo);
        date(base, local, incoming, out);
        return out;
    }

    private static <T> T pick(String field, T base, T local, T incoming) throws Clash {
        if (Objects.equals(local, incoming) || Objects.equals(incoming, base)) return local;
        if (Objects.equals(local, base)) return incoming;
        throw new Clash(field);
    }

    /** The note and the end date live in one text but are two decisions. */
    private static String memo(String base, String local, String incoming) throws Clash {
        String text = pick("memo", note(base), note(local), note(incoming));
        String end = pick("end", ScheduleEnd.parse(base), ScheduleEnd.parse(local), ScheduleEnd.parse(incoming));
        for (String whole : new String[] {local, incoming}) {
            if (text.equals(note(whole)) && Objects.equals(end, ScheduleEnd.parse(whole))) return whole;
        }
        String source = Objects.equals(end, ScheduleEnd.parse(local)) ? local : incoming;
        boolean polish = source != null && source.toLowerCase(Locale.ROOT).contains("[koniec");
        return ScheduleEnd.with(text, end == null ? "" : end, polish);
    }

    private static void date(Def base, Def local, Def incoming, Def out) throws Clash {
        boolean sameRepeat = sameRepeat(out, base);
        if (sameRepeat) {
            if (local.date.equals(incoming.date) || incoming.date.equals(base.date)) {
                out.date = local.date;
                return;
            }
            if (local.date.equals(base.date)) {
                out.date = incoming.date;
                return;
            }
        } else {
            // The side that changed how often it repeats chose its own date; keep it when the other entered nothing.
            Def changed = sameRepeat(local, base) ? incoming : local;
            Def other = changed == local ? incoming : local;
            if (other.date.equals(base.date)) {
                out.date = changed.date;
                return;
            }
        }
        // Moved by hand on one device, already entered on the other: the user has to decide.
        if (!entered(base, local.date) || !entered(base, incoming.date)) throw new Clash("date");
        String later = local.date.compareTo(incoming.date) > 0 ? local.date : incoming.date;
        if (sameRepeat) {
            out.date = later;
            return;
        }
        // Repeats differently now (or only once more): the first date after the last entered payment.
        String paid = before(base, later);
        Calendar c = ReportData.day(base.date);
        int firstDay = c.get(Calendar.DAY_OF_MONTH);
        for (int i = 0; c != null && i < ScheduleEnd.LIMIT; i++) {
            String next = ReportData.iso(c);
            if (paid == null || next.compareTo(paid) > 0) {
                out.date = next;
                return;
            }
            c = ReportData.next(c, out.frequency, out.twiceDay, firstDay);
        }
        // "Once" that the other device has already entered: nothing is left to pay.
        out.deleted = true;
    }

    /** True when "date" is the base date or one the scheduler reaches from it by entering payments. */
    static boolean entered(Def base, String date) {
        return base.date.equals(date) || before(base, date) != null;
    }

    /** The occurrence right before "date" in the base's own sequence; null when "date" is not a later occurrence. */
    private static String before(Def base, String date) {
        if (date == null) return null;
        // The phone's scheduler steps from the last date (31 Jan, 28 Feb, 28 Mar); the desktop may keep the day.
        for (boolean keepDay : new boolean[] {false, true}) {
            Calendar c = ReportData.day(base.date);
            int firstDay = c.get(Calendar.DAY_OF_MONTH);
            String last = null;
            for (int i = 0; c != null && i < ScheduleEnd.LIMIT; i++) {
                Calendar shown = c;
                if (keepDay && base.frequency.matches("Monthly|Every.*Month.*|TwiceAYear")) {
                    shown = (Calendar) c.clone();
                    shown.set(Calendar.DAY_OF_MONTH, Math.min(firstDay, c.getActualMaximum(Calendar.DAY_OF_MONTH)));
                }
                String at = ReportData.iso(shown);
                if (at.equals(date)) return last;
                if (at.compareTo(date) > 0) break;
                last = at;
                c = ReportData.next(c, base.frequency, base.twiceDay, firstDay);
            }
        }
        return null;
    }
}
