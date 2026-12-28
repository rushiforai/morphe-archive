package app.morphe.extension.shared.patches.backup.hold;

/**
 * Pure Java rules for Backup delay &amp; guards: which delays exist, when the guards block
 * automatic backup, and the text added to Photos' backup queue query. Zero Android dependencies.
 *
 * <p>Everything here narrows which items the automatic backup query selects. Nothing is
 * uploaded, deleted or rewritten, and with every setting off the query is returned untouched.
 */
public final class BackupHoldPlanner {

    /** Selectable delays in minutes; 0 is off. */
    public static final int[] DELAY_CHOICES = {0, 30, 60, 360, 1440};
    /** Appended when a guard blocks: the automatic queue selects nothing for now. */
    public static final String BLOCK_ALL = " AND 0";
    /**
     * Items stamped further in the future than this are not held. A wrong clock or time zone can
     * therefore delay an item by at most this much on top of the chosen delay, never forever.
     */
    public static final long FUTURE_SKEW_MS = 24L * 60L * 60L * 1000L;

    public static final String BLOCKED_WIFI = "waiting for Wi-Fi";
    public static final String BLOCKED_CHARGER = "waiting for the charger";
    public static final String BLOCKED_BOTH = "waiting for Wi-Fi and the charger";

    private BackupHoldPlanner() {}

    /** Any value that is not one of {@link #DELAY_CHOICES} is treated as off. */
    public static int normalizeDelayMinutes(int minutes) {
        for (int choice : DELAY_CHOICES) if (choice == minutes) return minutes;
        return 0;
    }

    public static boolean isActive(int delayMinutes, boolean wifiOnly, boolean chargingOnly) {
        return normalizeDelayMinutes(delayMinutes) > 0 || wifiOnly || chargingOnly;
    }

    /** Empty when nothing blocks automatic backup right now. */
    public static String blockedReason(boolean wifiOnly, boolean onWifi, boolean chargingOnly, boolean charging) {
        boolean needWifi = wifiOnly && !onWifi, needCharger = chargingOnly && !charging;
        if (needWifi && needCharger) return BLOCKED_BOTH;
        if (needWifi) return BLOCKED_WIFI;
        return needCharger ? BLOCKED_CHARGER : "";
    }

    /** Only a plain, optionally table-qualified column name may be placed in the query. */
    public static boolean isSafeColumn(String column) {
        if (column == null || column.isEmpty() || column.length() > 64) return false;
        for (int i = 0; i < column.length(); i++) {
            char c = column.charAt(i);
            if (!(c >= 'a' && c <= 'z') && c != '_' && c != '.') return false;
        }
        return column.charAt(0) != '.' && column.charAt(column.length() - 1) != '.';
    }

    /**
     * Query text that leaves out items newer than the delay. Rows with no timestamp, and rows
     * stamped more than {@link #FUTURE_SKEW_MS} ahead, are never held. The time is rounded down to
     * the minute so the query text does not change on every call. Empty when the delay is off or
     * the column is not usable.
     */
    public static String delaySuffix(int delayMinutes, String column, long nowMs) {
        int minutes = normalizeDelayMinutes(delayMinutes);
        if (minutes == 0 || nowMs <= 0L || !isSafeColumn(column)) return "";
        long now = nowMs - (nowMs % 60_000L);
        long cutoff = now - minutes * 60_000L, future = now + FUTURE_SKEW_MS;
        return " AND (" + column + " IS NULL OR " + column + " <= " + cutoff + " OR " + column + " > " + future + ")";
    }

    public static String formatDelay(int delayMinutes) {
        int minutes = normalizeDelayMinutes(delayMinutes);
        if (minutes == 0) return "Off";
        if (minutes < 60) return minutes + " min";
        return (minutes / 60) + " h";
    }

    /**
     * Short label for the five equal-width chips. "30 min" was too wide for one fifth of the dialog
     * on a phone and lost its last letter, so the chips use "30 m".
     */
    public static String chipLabel(int delayMinutes) {
        int minutes = normalizeDelayMinutes(delayMinutes);
        if (minutes == 0) return "Off";
        if (minutes < 60) return minutes + " m";
        return (minutes / 60) + " h";
    }

    /** One line for the settings row, for example "Hold new items 1 h · Wi-Fi only". */
    public static String summary(int delayMinutes, boolean wifiOnly, boolean chargingOnly) {
        if (!isActive(delayMinutes, wifiOnly, chargingOnly)) return "Off — Google Photos backs up as usual";
        StringBuilder sb = new StringBuilder();
        if (normalizeDelayMinutes(delayMinutes) > 0) sb.append("Hold new items ").append(formatDelay(delayMinutes));
        if (wifiOnly) sb.append(sb.length() > 0 ? " · " : "").append("Wi-Fi only");
        if (chargingOnly) sb.append(sb.length() > 0 ? " · " : "").append("Charging only");
        return sb.toString();
    }
}
