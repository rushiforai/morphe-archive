/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/maps/src/main/java/app/zaxor/extension/maps/MapsVietmapWidgetReader.java
// Java / Android API 26+ / 100% Clean-Room KazeXor RemoteViews Speed & Alert Snapshot Extractor

package app.zaxor.extension.maps;

import android.content.res.Resources;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.Locale;

/**
 * 100% clean-room KazeXor extractor for VIETMAP LIVE's public Android home-screen widget view tree.
 *
 * <p>Resolves view IDs dynamically via {@link Resources#getIdentifier} (zero hardcoded numeric IDs,
 * zero root, zero third-party code reuse) and extracts current speed (km/h), posted speed limit
 * (km/h), overspeed flag, and nearest upcoming camera or speed-zone warning distance.
 */
public final class MapsVietmapWidgetReader {
    private static final String[] ALERT_SLOT_LEFT_IDS = {
        "al_upcoming_alert_left",
        "h_upcoming_alert_left",
        "u_upcoming_alert_left",
        "sq_upcoming_alert_left",
        "v_upcoming_alert_left",
    };
    private static final String[] ALERT_SLOT_RIGHT_IDS = {
        "al_upcoming_alert_right",
        "h_upcoming_alert_right",
        "u_upcoming_alert_right",
        "sq_upcoming_alert_right",
        "v_upcoming_alert_right",
    };

    /** Immutable telemetry frame extracted from an Android AppWidgetHostView update. */
    public static final class Snapshot {
        public final int speedKmh;
        public final int speedLimitKmh;
        public final boolean overspeed;
        public final int alertDistanceM;
        public final int upcomingLimitKmh;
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
            StringBuilder sb = new StringBuilder(32);
            if (speedLimitKmh > 0) {
                if (overspeed) {
                    sb.append("VML !");
                    if (speedKmh >= 0) {
                        sb.append(speedKmh).append('/').append(speedLimitKmh);
                    } else {
                        sb.append(speedLimitKmh);
                    }
                } else {
                    sb.append("VML ").append(speedLimitKmh);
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

    private final int currentSpeedViewId;
    private final int speedLimitViewId;
    private final int warningDistanceViewId;
    private final int warningLimitViewId;
    private final int warningIconViewId;
    private final int[] leftSlotViewIds;
    private final int[] rightSlotViewIds;

    public MapsVietmapWidgetReader(Resources targetResources) {
        this.currentSpeedViewId = lookupViewId(targetResources, "current_speed_textview");
        this.speedLimitViewId = lookupViewId(targetResources, "speed_limit_widget_text_view");
        this.warningDistanceViewId = lookupViewId(targetResources, "warning_speed_distance_text_view");
        this.warningLimitViewId = lookupViewId(targetResources, "warning_speed_limit_widget_text_view");
        this.warningIconViewId = lookupViewId(targetResources, "warning_alert_image");
        this.leftSlotViewIds = lookupViewIds(targetResources, ALERT_SLOT_LEFT_IDS);
        this.rightSlotViewIds = lookupViewIds(targetResources, ALERT_SLOT_RIGHT_IDS);
    }

    /** Returns true when at least one known widget text resource ID is present in the target package. */
    public boolean hasRecognizedIds() {
        return currentSpeedViewId != 0
                || speedLimitViewId != 0
                || warningDistanceViewId != 0
                || warningLimitViewId != 0;
    }

    /** Extracts an immutable {@link Snapshot} from an inflated widget root view. */
    public Snapshot read(View root, long nowElapsedMs) {
        if (root == null) return null;
        int curSpeed = parseSpeed(extractVisibleText(root, currentSpeedViewId), 0, 250);
        int postedLimit = parseSpeed(extractVisibleText(root, speedLimitViewId), 10, 160);

        View leftSlot = findFirstMatch(root, leftSlotViewIds);
        View rightSlot = findFirstMatch(root, rightSlotViewIds);
        View[] scanRoots = (leftSlot != null || rightSlot != null)
                ? new View[] { leftSlot, rightSlot }
                : new View[] { root };

        int nearestDist = -1;
        int nearestLimit = -1;
        boolean nearestHasIcon = false;

        for (View slot : scanRoots) {
            if (slot == null) continue;
            int distM = parseMeters(extractVisibleText(slot, warningDistanceViewId));
            if (distM < 0) continue;
            int nextLimit = parseSpeed(extractVisibleText(slot, warningLimitViewId), 10, 160);
            View iconView = findVisibleChild(slot, warningIconViewId);
            boolean hasIcon = (iconView instanceof ImageView) && ((ImageView) iconView).getDrawable() != null;
            if (nextLimit <= 0 && !hasIcon) continue;
            if (nearestDist < 0 || distM < nearestDist) {
                nearestDist = distM;
                nearestLimit = nextLimit;
                nearestHasIcon = hasIcon;
            }
        }

        if (curSpeed < 0 && postedLimit < 0 && nearestDist < 0) return null;
        boolean isOver = postedLimit > 0 && curSpeed > postedLimit;
        return new Snapshot(curSpeed, postedLimit, isOver, nearestDist, nearestLimit, nearestHasIcon, nowElapsedMs);
    }

    /** Parses a pure 1-to-3 digit integer within [min, max], returning -1 on invalid input. */
    public static int parseSpeed(String raw, int min, int max) {
        if (raw == null) return -1;
        String s = raw.trim();
        int len = s.length();
        if (len == 0 || len > 3) return -1;
        int acc = 0;
        for (int i = 0; i < len; i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') return -1;
            acc = acc * 10 + (c - '0');
        }
        return (acc >= min && acc <= max) ? acc : -1;
    }

    /**
     * Parses metric warning distances such as {@code "350 m"}, {@code "350m"}, {@code "1.2 km"},
     * {@code "1,25 km"}, or grouped-thousands meters {@code "1.500"} into integer meters.
     */
    public static int parseMeters(String raw) {
        if (raw == null) return -1;
        String cleaned = raw.replace('\u00A0', ' ').trim();
        if (cleaned.isEmpty()) return -1;

        String lower = cleaned.toLowerCase(Locale.ROOT);
        boolean isKm = false;
        String numPart = lower;
        if (lower.endsWith("km")) {
            isKm = true;
            numPart = lower.substring(0, lower.length() - 2).trim();
        } else if (lower.endsWith("m")) {
            numPart = lower.substring(0, lower.length() - 1).trim();
        }
        if (numPart.isEmpty()) return -1;

        int sepIdx = -1;
        for (int i = 0; i < numPart.length(); i++) {
            char c = numPart.charAt(i);
            if (c == '.' || c == ',') {
                if (sepIdx >= 0) return -1;
                sepIdx = i;
            } else if (c < '0' || c > '9') {
                return -1;
            }
        }

        try {
            if (sepIdx < 0) {
                if (numPart.length() > 5) return -1;
                int whole = Integer.parseInt(numPart);
                return isKm ? whole * 1000 : whole;
            }
            String intStr = numPart.substring(0, sepIdx);
            String fracStr = numPart.substring(sepIdx + 1);
            if (intStr.isEmpty() || intStr.length() > 5 || fracStr.isEmpty() || fracStr.length() > 3) {
                return -1;
            }
            int whole = Integer.parseInt(intStr);
            if (isKm) {
                int frac = Integer.parseInt(fracStr);
                if (fracStr.length() == 1) frac *= 100;
                else if (fracStr.length() == 2) frac *= 10;
                return whole * 1000 + frac;
            }
            // Without "km", allow only exact 3-digit thousand-grouped meters (e.g. "1.500" -> 1500m).
            return fracStr.length() == 3 ? (whole * 1000 + Integer.parseInt(fracStr)) : -1;
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    /** Formats integer meters compactly for HUD badges (e.g. {@code 450m} or {@code 1.3km}). */
    public static String formatDistance(int meters) {
        if (meters < 0) return "";
        if (meters >= 1000) {
            return String.format(Locale.US, "%.1fkm", meters / 1000.0);
        }
        return meters + "m";
    }

    private static String extractVisibleText(View root, int id) {
        View target = findVisibleChild(root, id);
        if (target instanceof TextView) {
            CharSequence cs = ((TextView) target).getText();
            return cs != null ? cs.toString().trim() : "";
        }
        return "";
    }

    private static View findVisibleChild(View root, int id) {
        if (root == null || id == 0) return null;
        View target = root.findViewById(id);
        View cursor = target;
        while (cursor != null) {
            if (cursor.getVisibility() != View.VISIBLE) return null;
            if (cursor == root) break;
            cursor = (cursor.getParent() instanceof View) ? (View) cursor.getParent() : null;
        }
        return target;
    }

    private static View findFirstMatch(View root, int[] ids) {
        if (root == null || ids == null) return null;
        for (int id : ids) {
            if (id == 0) continue;
            View v = root.findViewById(id);
            if (v != null) return v;
        }
        return null;
    }

    private static int[] lookupViewIds(Resources res, String[] names) {
        int[] resolved = new int[names.length];
        for (int i = 0; i < names.length; i++) {
            resolved[i] = lookupViewId(res, names[i]);
        }
        return resolved;
    }

    private static int lookupViewId(Resources res, String name) {
        if (res == null || name == null) return 0;
        try {
            return res.getIdentifier(name, "id", MapsVietnamAlerts.PKG_VIETMAP);
        } catch (Throwable ignored) {
            return 0;
        }
    }
}
