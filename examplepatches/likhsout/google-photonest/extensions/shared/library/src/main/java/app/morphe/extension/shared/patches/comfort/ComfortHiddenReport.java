package app.morphe.extension.shared.patches.comfort;

import java.util.List;

/**
 * Pure Java text for the Comfort & Cleanup "What is hidden" view: which declutter filters are
 * switched on and for how long. Zero Android dependencies.
 *
 * <p>The filters work by setting a Google Photos flag, and Photos then leaves the surface out
 * by itself. Nothing in this bundle sees an individual card or banner being skipped, so this
 * report states which filters are on, never a number of removed views.
 */
public final class ComfortHiddenReport {

    public static final String NOTE = "This lists the filters that are switched on and for how long. "
            + "Google Photos applies them itself, so there is no count of individual cards or banners removed, "
            + "and a change on Google's side can bring a surface back.";

    private ComfortHiddenReport() {}

    public static final class Entry {
        public final String surface;
        public final boolean hidden;
        /** When the filter was switched on, or 0 when that was not recorded. */
        public final long sinceMs;

        public Entry(String surface, boolean hidden, long sinceMs) {
            this.surface = surface != null ? surface : "";
            this.hidden = hidden;
            this.sinceMs = Math.max(0L, sinceMs);
        }
    }

    public static int hiddenCount(List<Entry> entries) {
        int n = 0;
        if (entries != null) for (Entry e : entries) if (e != null && e.hidden) n++;
        return n;
    }

    /** "for 3 days", "for 5 hours", "for 12 minutes", "just now"; empty when the start is unknown or in the future. */
    public static String formatAge(long sinceMs, long nowMs) {
        if (sinceMs <= 0L || nowMs < sinceMs) return "";
        long minutes = (nowMs - sinceMs) / 60_000L;
        if (minutes < 1L) return "just now";
        if (minutes < 60L) return "for " + minutes + (minutes == 1L ? " minute" : " minutes");
        long hours = minutes / 60L;
        if (hours < 24L) return "for " + hours + (hours == 1L ? " hour" : " hours");
        long days = hours / 24L;
        return "for " + days + (days == 1L ? " day" : " days");
    }

    public static String describe(Entry e, long nowMs) {
        if (e == null || !e.hidden) return "shown (stock)";
        String age = formatAge(e.sinceMs, nowMs);
        return age.isEmpty() ? "hidden (start time not recorded)" : "hidden " + age;
    }

    public static String format(List<Entry> entries, long nowMs) {
        int total = entries != null ? entries.size() : 0, hidden = hiddenCount(entries);
        StringBuilder sb = new StringBuilder();
        sb.append(hidden == 0 ? "Nothing is hidden. Every surface is stock Google Photos."
                : hidden + " of " + total + (total == 1 ? " surface is" : " surfaces are") + " set to hidden.");
        if (entries != null) {
            sb.append('\n');
            for (Entry e : entries) {
                if (e == null) continue;
                sb.append("\n• ").append(e.surface).append(": ").append(describe(e, nowMs));
            }
        }
        return sb.append("\n\n").append(NOTE).toString();
    }
}
