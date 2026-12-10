/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketZoomStopsParser.java
// Java / Android API 26+ / Parser, validator, and formatter for customizable camera zoom tap stops

package app.zaxor.extension.locket;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Parses, validates, deduplicates, and formats user-configured camera zoom tap stops
 * (e.g. {@code "0.5, 1, 3"} or {@code "0.5x 1x 2x 3x"}) for both Settings UI display and the
 * Hermes {@code RNFBConfigModule["maxZoom"]} JSON wire array ({@code "[0.5,1,3]"}).
 */
public final class LocketZoomStopsParser {

    public static final int MIN_STOPS = 2;
    public static final int MAX_STOPS = 8;
    public static final double MIN_ZOOM = 0.5d;
    public static final double MAX_ZOOM = 10.0d;
    public static final String DEFAULT_EDITABLE = "0.5, 1, 2, 3";

    private LocketZoomStopsParser() {
    }

    /**
     * Parses [raw] into a sorted, deduplicated list of 1-decimal-rounded zoom stops.
     * Throws {@link IllegalArgumentException} on empty, malformed, out-of-range, or too few/many stops.
     */
    public static List<Double> parseStops(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Enter at least " + MIN_STOPS + " zoom stops (e.g. 0.5, 1, 3).");
        }
        String cleaned = raw
                .replace('×', ' ')
                .replace('x', ' ')
                .replace('X', ' ')
                .replace('·', ' ')
                .replace(',', ' ')
                .replace(';', ' ')
                .replace('|', ' ')
                .replace('[', ' ')
                .replace(']', ' ')
                .trim();
        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException("Enter at least " + MIN_STOPS + " zoom stops (e.g. 0.5, 1, 3).");
        }
        String[] tokens = cleaned.split("\\s+");
        List<Double> parsed = new ArrayList<>(tokens.length);
        for (String tok : tokens) {
            if (tok.isEmpty()) {
                continue;
            }
            double v;
            try {
                v = Double.parseDouble(tok);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Invalid zoom value '" + tok + "'. Use numbers like 0.5, 1, 3.");
            }
            if (Double.isNaN(v) || Double.isInfinite(v) || v < MIN_ZOOM || v > MAX_ZOOM) {
                throw new IllegalArgumentException(
                        "Zoom values must be between " + formatNumber(MIN_ZOOM) + "× and " + formatNumber(MAX_ZOOM) + "×.");
            }
            double rounded = Math.round(v * 10.0d) / 10.0d;
            if (!containsApprox(parsed, rounded)) {
                parsed.add(Double.valueOf(rounded));
            }
        }
        Collections.sort(parsed);
        if (parsed.size() < MIN_STOPS) {
            throw new IllegalArgumentException("Enter at least " + MIN_STOPS + " distinct zoom stops (e.g. 0.5, 1, 3).");
        }
        if (parsed.size() > MAX_STOPS) {
            throw new IllegalArgumentException("At most " + MAX_STOPS + " zoom stops are allowed.");
        }
        return parsed;
    }

    /** Returns {@code null} when [raw] is valid, or an inline validation message otherwise. */
    public static String validateMessage(String raw) {
        try {
            parseStops(raw);
            return null;
        } catch (IllegalArgumentException ex) {
            return ex.getMessage();
        }
    }

    /** Formats stops for compact Settings chips & summary strips: {@code "0.5× · 1× · 3×"}. */
    public static String toDisplayString(String raw) {
        List<Double> stops = parseStops(raw);
        StringBuilder sb = new StringBuilder(stops.size() * 6);
        for (int i = 0; i < stops.size(); i++) {
            if (i > 0) {
                sb.append(" · ");
            }
            sb.append(formatNumber(stops.get(i).doubleValue())).append('×');
        }
        return sb.toString();
    }

    /** Formats stops into canonical comma-separated editable form: {@code "0.5, 1, 3"}. */
    public static String toEditableString(String raw) {
        List<Double> stops = parseStops(raw);
        StringBuilder sb = new StringBuilder(stops.size() * 5);
        for (int i = 0; i < stops.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(formatNumber(stops.get(i).doubleValue()));
        }
        return sb.toString();
    }

    /** Formats stops as a compact JSON numeric array for Hermes {@code JSON.parse}: {@code "[0.5,1,3]"}. */
    public static String toWireJsonArray(String raw) {
        List<Double> stops = parseStops(raw);
        StringBuilder sb = new StringBuilder(stops.size() * 4 + 2);
        sb.append('[');
        for (int i = 0; i < stops.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(formatNumber(stops.get(i).doubleValue()));
        }
        sb.append(']');
        return sb.toString();
    }

    static String formatNumber(double value) {
        long asLong = Math.round(value);
        if (Math.abs(value - asLong) < 0.0001d) {
            return Long.toString(asLong);
        }
        return String.format(Locale.US, "%.1f", value);
    }

    private static boolean containsApprox(List<Double> list, double candidate) {
        for (Double existing : list) {
            if (Math.abs(existing.doubleValue() - candidate) < 0.0001d) {
                return true;
            }
        }
        return false;
    }
}
