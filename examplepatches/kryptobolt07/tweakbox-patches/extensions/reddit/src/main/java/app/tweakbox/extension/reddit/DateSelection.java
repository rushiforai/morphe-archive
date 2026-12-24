package app.tweakbox.extension.reddit;

import java.time.LocalDate;
import java.util.TreeSet;

/**
 * What the calendar has picked so far, and how a tap changes it. No views, so the rules for days, before, after and
 * ranges can be tested alone. {@link DateSheet} draws it and turns it into a {@link DateSheet.Choice}.
 */
final class DateSelection {
    DateSheet.Mode mode = DateSheet.Mode.ON;
    /** The one day, the first of a range, or the first picked day. Null until something is picked. */
    LocalDate primary;
    /** The end of a range. */
    LocalDate secondary;
    final TreeSet<LocalDate> picked = new TreeSet<>();

    /** {@code current} may be null. */
    DateSelection(DateSheet.Choice current) {
        if (current == null) return;
        mode = current.mode;
        primary = current.first();
        secondary = current.end;
        if (current.mode == DateSheet.Mode.ON) picked.addAll(current.days);
    }

    /** A day was tapped. Days toggle on ON, a range grows or restarts, and BEFORE and AFTER move their day. */
    void tap(LocalDate day) {
        if (mode == DateSheet.Mode.ON) {
            if (!picked.add(day)) picked.remove(day);
            primary = picked.isEmpty() ? null : picked.first();
        } else if (mode == DateSheet.Mode.BETWEEN) {
            if (primary == null || secondary != null) {
                primary = day;
                secondary = null;
            } else if (day.isBefore(primary)) {
                secondary = primary;
                primary = day;
            } else {
                secondary = day;
            }
        } else {
            primary = day;
            secondary = null;
        }
    }

    /** A mode button was tapped. Going to ON keeps the day that was picked. */
    void switchTo(DateSheet.Mode target) {
        if (target == DateSheet.Mode.ON && mode != DateSheet.Mode.ON) {
            if (picked.isEmpty() && primary != null) picked.add(primary);
            primary = picked.isEmpty() ? null : picked.first();
        }
        mode = target;
        if (target != DateSheet.Mode.BETWEEN) secondary = null;
    }

    /** Whether the day is where the choice starts or ends, drawn as a filled circle. */
    boolean endpoint(LocalDate day) {
        boolean first = mode == DateSheet.Mode.ON ? picked.contains(day) : day.equals(primary);
        boolean last = mode == DateSheet.Mode.BETWEEN && day.equals(secondary);
        return first || last;
    }

    /** Whether the day is between the ends, or beyond the one end of BEFORE and AFTER, within the allowed days. */
    boolean inRange(LocalDate day, boolean outside) {
        if (mode == DateSheet.Mode.BETWEEN && primary != null && secondary != null) {
            return day.isAfter(primary) && day.isBefore(secondary);
        } else if (mode == DateSheet.Mode.BEFORE && primary != null) {
            return day.isBefore(primary) && !outside;
        } else if (mode == DateSheet.Mode.AFTER && primary != null) {
            return day.isAfter(primary) && !outside;
        }
        return false;
    }

    /** What Apply returns, or null while nothing is picked. */
    DateSheet.Choice choice() {
        if (primary == null) return null;
        return mode == DateSheet.Mode.BEFORE ? DateSheet.Choice.before(primary)
                : mode == DateSheet.Mode.AFTER ? DateSheet.Choice.after(primary)
                : mode == DateSheet.Mode.ON ? DateSheet.Choice.on(picked)
                : DateSheet.Choice.between(primary, secondary != null ? secondary : primary);
    }
}
