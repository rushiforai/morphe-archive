package app.shinicell.morphepatches.extension.citymapper;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@SuppressWarnings("unused")
public final class LiveUpdateChipFormatter {
    private static final int MAX_LEN = 7;

    private static final Pattern FREQ_PATTERN =
        Pattern.compile("\\bEvery\\s+(\\d+)(?:[\\u2013-](\\d+))?\\s*min\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern IMMINENT_TURN_PATTERN =
        Pattern.compile("^In\\s+(\\d+)\\s*(m|ft)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern STOPS_PATTERN =
        Pattern.compile("^(\\d+)\\s*stops?$", Pattern.CASE_INSENSITIVE);
    private static final Pattern MIN_EXACT_PATTERN =
        Pattern.compile("^(\\d+)\\s*min$", Pattern.CASE_INSENSITIVE);
    private static final Pattern MIN_ANY_PATTERN =
        Pattern.compile("\\b(\\d+)\\s*min\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern TIME_PATTERN =
        Pattern.compile("^\\d{1,2}:\\d{2}$");
    private static final Pattern PLATFORM_PATTERN =
        Pattern.compile("\\bPlat\\.\\s*([A-Za-z0-9]+)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern LINE_IN_TEXT_PATTERN =
        Pattern.compile("(?:^|\\u2022|\\|)\\s*([A-Za-z0-9]{1,4})\\s+-\\s+");

    private LiveUpdateChipFormatter() {
    }

    public static String format(String rawChip, CharSequence titleCs, CharSequence textCs) {
        String raw = rawChip != null ? rawChip.trim() : "";
        String title = titleCs != null ? titleCs.toString().trim() : "";
        String text = textCs != null ? textCs.toString().trim() : "";

        // 1. Arrived at destination
        if (title.startsWith("Arrived")) {
            return "Arrived";
        }

        // 2. Get off now
        if (raw.equalsIgnoreCase("Now") || title.startsWith("Get off now")) {
            return "Now";
        }

        // 3. On-demand / rideshare / unlock cues
        if (title.endsWith("has arrived") || title.equalsIgnoreCase("Driver is here")) {
            return "Here";
        }
        if (title.startsWith("Confirming")) {
            return "Book\u2026";
        }
        if (title.startsWith("Unlock")) {
            return "Unlock";
        }

        // 4. Turn-by-turn walk / cycle maneuver
        Matcher turnMatcher = IMMINENT_TURN_PATTERN.matcher(title);
        if (turnMatcher.find()) {
            // If walking to a transit stop with a live/scheduled departure, prefer next transit chip.
            String transitChip = formatNextTransitFromText(raw, text);
            if (transitChip != null) {
                return transitChip;
            }
            int dist = parseIntSafe(turnMatcher.group(1));
            String unit = turnMatcher.group(2).toLowerCase();
            if ((unit.equals("m") && dist <= 200) || (unit.equals("ft") && dist <= 600)) {
                return dist + unit;
            }
        }

        // 5. Frequency-based wait (e.g. "14 - Piccadilly Every 10 min", "East-West Line - ... Every 4 min")
        Matcher freqMatcher = FREQ_PATTERN.matcher(title);
        if (freqMatcher.find()) {
            String freq = freqMatcher.group(1);
            String line = extractShortLineFromTitle(title);
            if (line != null) {
                String withFreq = line + " ~" + freq + "m";
                return withFreq.length() <= MAX_LEN ? withFreq : line;
            }
            return "~" + freq + "m";
        }

        // 6. Live or scheduled transit wait (with optional bus number or rail platform)
        String compactWait = compactWaitTime(raw);
        if (compactWait != null && (title.contains(" - ") || title.contains("Plat."))) {
            Matcher platMatcher = PLATFORM_PATTERN.matcher(title);
            if (platMatcher.find()) {
                String withPlat = "P" + platMatcher.group(1) + " " + compactWait;
                if (withPlat.length() <= MAX_LEN) {
                    return withPlat;
                }
            }
            String line = extractShortLineFromTitle(title);
            if (line != null) {
                String withLine = line + " " + compactWait;
                if (withLine.length() <= MAX_LEN) {
                    return withLine;
                }
            }
            return compactWait;
        }

        // 7. Riding transit (stops remaining)
        Matcher stopsMatcher = STOPS_PATTERN.matcher(raw);
        if (stopsMatcher.matches()) {
            int stops = parseIntSafe(stopsMatcher.group(1));
            // For 1-stop long express/ferry legs (not get-off-soon), show ETA minutes instead of "1 stp".
            if (stops == 1 && !text.contains("Get off soon")) {
                Matcher textMin = MIN_ANY_PATTERN.matcher(text);
                if (textMin.find()) {
                    int mins = parseIntSafe(textMin.group(1));
                    if (mins >= 10) {
                        return mins + "m";
                    }
                }
            }
            return stops + " stp";
        }

        // 8. General minutes ("4 min" -> "4m")
        Matcher minExact = MIN_EXACT_PATTERN.matcher(raw);
        if (minExact.matches()) {
            return minExact.group(1) + "m";
        }

        // 9. Any other non-empty chip text
        if (!raw.isEmpty()) {
            return raw.length() <= MAX_LEN ? raw : raw.substring(0, MAX_LEN);
        }

        // 10. Fallback when rawChip is null/empty (mid-trip walk, generic oxg, etc.)
        Matcher titleMin = MIN_ANY_PATTERN.matcher(title);
        if (titleMin.find()) {
            return titleMin.group(1) + "m";
        }
        Matcher textMin = MIN_ANY_PATTERN.matcher(text);
        if (textMin.find()) {
            return textMin.group(1) + "m";
        }
        return "Go";
    }

    private static String formatNextTransitFromText(String raw, String text) {
        String compactWait = compactWaitTime(raw);
        if (compactWait == null || !text.contains(" - ")) {
            return null;
        }
        Matcher lineMatcher = LINE_IN_TEXT_PATTERN.matcher(text);
        if (lineMatcher.find()) {
            String line = lineMatcher.group(1);
            String withLine = line + " " + compactWait;
            if (withLine.length() <= MAX_LEN) {
                return withLine;
            }
        }
        return compactWait;
    }

    private static String compactWaitTime(String raw) {
        if (raw.equalsIgnoreCase("Due")) {
            return "Due";
        }
        Matcher min = MIN_EXACT_PATTERN.matcher(raw);
        if (min.matches()) {
            return min.group(1) + "m";
        }
        if (TIME_PATTERN.matcher(raw).matches()) {
            return raw;
        }
        return null;
    }

    private static String extractShortLineFromTitle(String title) {
        int dash = title.indexOf(" - ");
        if (dash <= 0) {
            return null;
        }
        String candidate = title.substring(0, dash).trim();
        if (candidate.isEmpty() || candidate.length() > 4 || candidate.indexOf(' ') >= 0) {
            return null;
        }
        return candidate;
    }

    private static int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
