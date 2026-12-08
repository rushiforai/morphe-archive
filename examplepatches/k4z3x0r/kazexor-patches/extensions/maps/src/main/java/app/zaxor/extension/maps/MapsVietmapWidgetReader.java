package app.zaxor.extension.maps;

import android.content.res.Resources;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure parser for VIETMAP LIVE's official home-screen widget RemoteViews hierarchy
 * (adapted from ShindouAris/morphe-patches GPL-3.0 commit c1c222e, 2026-12-07).
 *
 * Extracts current speed (km/h), road speed limit (km/h), overspeed status, and
 * upcoming camera/speed-limit warning distance in meters without root or VietMap patching.
 */
public final class MapsVietmapWidgetReader {
    private static final Pattern SPEED_PATTERN = Pattern.compile("[0-9]{1,3}");
    private static final Pattern DISTANCE_PATTERN = Pattern.compile(
            "([0-9]{1,5})(?:[.,]([0-9]{1,3}))?\\s*(km|m)?",
            Pattern.CASE_INSENSITIVE);

    /** Immutable snapshot read from a live VIETMAP LIVE widget frame. */
    public static final class Snapshot {
        public final int speedKmh;        // -1 if absent
        public final int speedLimitKmh;   // -1 if absent
        public final boolean overspeed;
        public final int alertDistanceM;  // -1 if no upcoming alert
        public final int upcomingLimitKmh; // -1 if camera/generic warning without new limit
        public final boolean hasIconAlert;
        public final long updatedElapsedMs;

        public Snapshot(
                int speedKmh,
                int speedLimitKmh,
                boolean overspeed,
                int alertDistanceM,
                int upcomingLimitKmh,
                boolean hasIconAlert,
                long updatedElapsedMs
        ) {
            this.speedKmh = speedKmh;
            this.speedLimitKmh = speedLimitKmh;
            this.overspeed = overspeed;
            this.alertDistanceM = alertDistanceM;
            this.upcomingLimitKmh = upcomingLimitKmh;
            this.hasIconAlert = hasIconAlert;
            this.updatedElapsedMs = updatedElapsedMs;
        }

        public String formatHudBadge() {
            StringBuilder sb = new StringBuilder();
            if (speedLimitKmh > 0) {
                sb.append(overspeed ? "VML !" : "VML ");
                if (speedKmh >= 0 && overspeed) {
                    sb.append(speedKmh).append('/').append(speedLimitKmh);
                } else {
                    sb.append(speedLimitKmh);
                }
            }
            if (alertDistanceM >= 0) {
                if (sb.length() > 0) sb.append(' ');
                if (upcomingLimitKmh > 0) {
                    sb.append('\u2192').append(upcomingLimitKmh).append(' ');
                } else if (hasIconAlert) {
                    sb.append("CAM ");
                }
                sb.append(formatDistance(alertDistanceM));
            }
            return sb.toString();
        }
    }

    private final int speedId;
    private final int limitId;
    private final int distanceId;
    private final int warningLimitId;
    private final int warningIconId;
    private final int[] firstAlertIds;
    private final int[] secondAlertIds;

    public MapsVietmapWidgetReader(Resources resources) {
        this.speedId = resolveId(resources, "current_speed_textview");
        this.limitId = resolveId(resources, "speed_limit_widget_text_view");
        this.distanceId = resolveId(resources, "warning_speed_distance_text_view");
        this.warningLimitId = resolveId(resources, "warning_speed_limit_widget_text_view");
        this.warningIconId = resolveId(resources, "warning_alert_image");
        this.firstAlertIds = resolveIds(resources,
                "al_upcoming_alert_left", "h_upcoming_alert_left", "u_upcoming_alert_left",
                "sq_upcoming_alert_left", "v_upcoming_alert_left");
        this.secondAlertIds = resolveIds(resources,
                "al_upcoming_alert_right", "h_upcoming_alert_right", "u_upcoming_alert_right",
                "sq_upcoming_alert_right", "v_upcoming_alert_right");
    }

    /** True if the installed VIETMAP LIVE package exposes at least one recognized widget resource ID. */
    public boolean hasRecognizedIds() {
        return speedId != 0 || limitId != 0 || distanceId != 0 || warningLimitId != 0;
    }

    public Snapshot read(View root, long nowElapsedMs) {
        if (root == null) return null;
        int current = parseSpeed(readVisibleText(root, speedId), 0, 250);
        int limit = parseSpeed(readVisibleText(root, limitId), 10, 160);

        int bestDist = -1;
        int bestUpcomingLimit = -1;
        boolean bestHasIcon = false;

        View first = findFirst(root, firstAlertIds);
        View second = findFirst(root, secondAlertIds);
        View[] containers = (first != null || second != null)
                ? new View[]{first, second}
                : new View[]{root};
        for (View c : containers) {
            if (c == null) continue;
            int dist = parseMeters(readVisibleText(c, distanceId));
            if (dist < 0) continue;
            int upLim = parseSpeed(readVisibleText(c, warningLimitId), 10, 160);
            View icon = findVisible(c, warningIconId);
            boolean hasIcon = (icon instanceof ImageView) && ((ImageView) icon).getDrawable() != null;
            if (upLim <= 0 && !hasIcon) continue;
            if (bestDist < 0 || dist < bestDist) {
                bestDist = dist;
                bestUpcomingLimit = upLim;
                bestHasIcon = hasIcon;
            }
        }
        if (current < 0 && limit < 0 && bestDist < 0) return null;
        boolean overspeed = limit > 0 && current > limit;
        return new Snapshot(current, limit, overspeed, bestDist, bestUpcomingLimit, bestHasIcon, nowElapsedMs);
    }

    public static int parseSpeed(String raw, int min, int max) {
        if (raw == null) return -1;
        String trimmed = raw.trim();
        if (!SPEED_PATTERN.matcher(trimmed).matches()) return -1;
        try {
            int val = Integer.parseInt(trimmed);
            return (val >= min && val <= max) ? val : -1;
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    public static int parseMeters(String raw) {
        if (raw == null) return -1;
        String normalized = raw.replace('\u00A0', ' ').trim();
        Matcher m = DISTANCE_PATTERN.matcher(normalized);
        if (!m.matches()) return -1;
        try {
            int whole = Integer.parseInt(m.group(1));
            String frac = m.group(2);
            String unit = m.group(3);
            if ("km".equalsIgnoreCase(unit)) {
                int fracMeters = frac == null ? 0 : Integer.parseInt((frac + "000").substring(0, 3));
                return whole * 1000 + fracMeters;
            }
            if (frac == null) return whole;
            return frac.length() == 3 ? (whole * 1000 + Integer.parseInt(frac)) : -1;
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    public static String formatDistance(int meters) {
        if (meters < 0) return "";
        if (meters >= 1000) {
            return String.format(Locale.US, "%.1fkm", meters / 1000.0);
        }
        return meters + "m";
    }

    private static String readVisibleText(View root, int id) {
        View v = findVisible(root, id);
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            return cs != null ? cs.toString().trim() : "";
        }
        return "";
    }

    private static View findVisible(View root, int id) {
        if (id == 0 || root == null) return null;
        View v = root.findViewById(id);
        for (View cur = v; cur != null; ) {
            if (cur.getVisibility() != View.VISIBLE) return null;
            if (cur == root) break;
            cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
        }
        return v;
    }

    private static View findFirst(View root, int[] ids) {
        if (root == null || ids == null) return null;
        for (int id : ids) {
            if (id == 0) continue;
            View v = root.findViewById(id);
            if (v != null) return v;
        }
        return null;
    }

    private static int[] resolveIds(Resources res, String... names) {
        int[] out = new int[names.length];
        for (int i = 0; i < names.length; i++) {
            out[i] = resolveId(res, names[i]);
        }
        return out;
    }

    private static int resolveId(Resources res, String name) {
        if (res == null || name == null) return 0;
        try {
            return res.getIdentifier(name, "id", MapsVietnamAlerts.PKG_VIETMAP);
        } catch (Throwable ignored) {
            return 0;
        }
    }
}
