/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import app.zaxor.aurora.AuroraI18n;

/** Runtime contract shared by the stock camera button and its accessibility semantics. */
public final class LocketZoomRuntime {
    private static final float NEUTRAL = 1f;
    private static final int MAX_PROFILE_LENGTH = 256;
    private static final int MAX_STOPS = 16;
    private static final Pattern RATIO = Pattern.compile("(?:[0-9]+(?:\\.[0-9]{1,3})?|\\.[0-9]{1,3})[xX]?");
    private static volatile ParsedStops cachedStops;

    private LocketZoomRuntime() {}

    public static float select(float stock, float minimum, float maximum, float current) {
        List<Float> stops = activeStops();
        return stops == null ? stock : selectFromModel(stops, stock, minimum, maximum, current);
    }

    public static void recordTapRequest(float chosen) {
        if (LocketSettings.isActive(LocketPatchFeature.ZOOM_TAP_STOPS) && Float.isFinite(chosen)) {
            android.util.Log.d("LocketZoom", "LocketZoomTapRequested");
        }
    }

    /** Matches the stock cmpg-float result unless a usable custom destination enables the tap. */
    public static int eligibility(float baseline, float minimum, float maximum, float current) {
        int stock = minimum < baseline ? -1 : minimum == baseline ? 0 : 1;
        if (stock < 0) return stock;
        List<Float> stops = activeStops();
        if (stops == null) return stock;
        float target = selectFromModel(stops, Float.NaN, minimum, maximum, current);
        return Float.isFinite(target) && Math.abs(target - current) > LocketZoomTargets.CURRENT_RATIO_TOLERANCE
                ? -1 : stock;
    }

    private static List<Float> activeStops() {
        if (!LocketSettings.isActive(LocketPatchFeature.ZOOM_TAP_STOPS)) return null;
        String csv = LocketSettings.getZoomStops();
        if (csv == null || csv.length() > MAX_PROFILE_LENGTH) return null;
        ParsedStops cached = cachedStops;
        if (cached != null && csv.equals(cached.csv)) return cached.ratios;
        List<Float> ratios = parseProfile(csv);
        cachedStops = new ParsedStops(csv, ratios);
        return ratios;
    }

    static float selectFromModel(List<Float> stops, float stock, float minimum, float maximum, float current) {
        if (!Float.isFinite(minimum) || !Float.isFinite(maximum)
                || minimum <= 0f || maximum < minimum || !Float.isFinite(current)) return stock;
        // On 688 the displayed maximum can come from the main lens. While the
        // ultra-wide lens is active, only use the observed range from its entry
        // point to the current ratio until the live lens bounds are available.
        float activeMin = minimum;
        float activeMax = maximum;
        float otherEndpoint = Float.NaN;
        if (minimum < NEUTRAL && maximum >= NEUTRAL) {
            if (current >= NEUTRAL) {
                activeMin = NEUTRAL;
                otherEndpoint = minimum;
            } else {
                activeMax = current;
                otherEndpoint = NEUTRAL;
            }
        }
        float chosen = LocketZoomTargets.next(stops, current, activeMin, activeMax, otherEndpoint, otherEndpoint);
        return Float.isFinite(chosen) ? chosen : stock;
    }

    public static String actionLabel(String stockLabel, float stock, float chosen) {
        if (!LocketSettings.isActive(LocketPatchFeature.ZOOM_TAP_STOPS)
                || !Float.isFinite(chosen) || chosen <= 0f || chosen == stock) return stockLabel;
        NumberFormat number = NumberFormat.getNumberInstance();
        number.setMaximumFractionDigits(3);
        return AuroraI18n.localize("Zoom to", "Thu phóng đến") + " " + number.format(chosen) + "×";
    }

    static boolean validEditorInput(String csv) {
        return parseProfile(csv) != null;
    }

    private static List<Float> parseProfile(String csv) {
        if (csv == null || csv.isEmpty() || csv.length() > MAX_PROFILE_LENGTH) return null;
        String[] values = csv.split(",", -1);
        if (values.length > MAX_STOPS) return null;
        Set<Float> unique = new HashSet<>();
        List<Float> ratios = new ArrayList<>(values.length);
        for (String value : values) {
            String token = value.trim();
            if (!RATIO.matcher(token).matches()) return null;
            char suffix = token.charAt(token.length() - 1);
            if (suffix == 'x' || suffix == 'X') token = token.substring(0, token.length() - 1);
            float ratio = Float.parseFloat(token);
            if (ratio < .5f || ratio > 10f || !unique.add(ratio)) return null;
            ratios.add(ratio);
        }
        return Collections.unmodifiableList(ratios);
    }

    private static final class ParsedStops {
        final String csv;
        final List<Float> ratios;

        ParsedStops(String csv, List<Float> ratios) {
            this.csv = csv;
            this.ratios = ratios;
        }
    }
}
