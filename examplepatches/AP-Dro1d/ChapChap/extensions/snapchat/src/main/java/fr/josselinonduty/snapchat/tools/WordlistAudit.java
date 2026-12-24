package fr.josselinonduty.snapchat.tools;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Offline wordlist weakness report for the developer tools. Purely local heuristics: splits the
 * pasted text into entries, runs PasswordAudit.analyze on each, and aggregates counts, duplicates,
 * average entropy and the most common weak-pattern findings. No network, no login attempts, never
 * stores the input, never prints the raw entries.
 */
public final class WordlistAudit {
    private static final int MAX_ENTRIES = 2000;

    private WordlistAudit() {}

    public static String report(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "No entries pasted. Paste one candidate per line (or space-separated) for a local strength summary.\n\nLocal heuristic only. Nothing sent anywhere, nothing stored.";
        }
        String[] parts = text.trim().split("\\s+");
        int total = 0;
        int weak = 0, fair = 0, strong = 0;
        int truncated = 0;
        double sumEntropy = 0.0;
        Set<String> unique = new HashSet<>();
        Map<String, Integer> issueCounts = new HashMap<>();
        List<String> weakest = new ArrayList<>(); // line index + summary
        List<Double> weakEntropy = new ArrayList<>();
        for (int i = 0; i < parts.length; i++) {
            String entry = parts[i];
            if (entry.isEmpty()) continue;
            if (total >= MAX_ENTRIES) {
                truncated = parts.length - i;
                break;
            }
            total++;
            unique.add(entry.toLowerCase(Locale.US));
            PasswordAudit.Result r = PasswordAudit.analyze(entry);
            sumEntropy += r.entropyBits;
            if (r.score <= 1) weak++;
            else if (r.score == 2) fair++;
            else strong++;
            for (String f : r.findings) {
                if (f == null || f.startsWith("No weak patterns")) continue;
                Integer c = issueCounts.get(f);
                issueCounts.put(f, c == null ? 1 : c + 1);
            }
            if (r.score <= 1 && weakest.size() < 8) {
                weakest.add("entry #" + total + ": " + r.rating + " (" + r.score + "/4), "
                        + String.format(Locale.US, "%.1f bits", r.entropyBits));
                weakEntropy.add(r.entropyBits);
            }
        }
        if (total == 0) {
            return "No entries found. Paste one candidate per line for a local strength summary.";
        }
        int duplicates = total - unique.size();
        double avg = sumEntropy / total;
        StringBuilder sb = new StringBuilder();
        sb.append("Entries: ").append(total)
                .append(" (").append(unique.size()).append(" unique, ").append(duplicates).append(" duplicates)\n");
        if (truncated > 0) sb.append("Capped at ").append(MAX_ENTRIES).append(" entries; ").append(truncated).append(" skipped\n");
        sb.append("Weak (0-1): ").append(weak)
                .append(" | Fair: ").append(fair)
                .append(" | Strong+: ").append(strong).append("\n");
        sb.append(String.format(Locale.US, "Average entropy: %.1f bits\n", avg));
        if (duplicates > 0) sb.append("Duplicate entries reduce effective list diversity\n");

        List<Map.Entry<String, Integer>> issues = new ArrayList<>(issueCounts.entrySet());
        Collections.sort(issues, (a, b) -> Integer.compare(b.getValue(), a.getValue()));
        if (!issues.isEmpty()) {
            sb.append("\nTop findings:\n");
            int n = Math.min(6, issues.size());
            for (int i = 0; i < n; i++) {
                sb.append("- ").append(issues.get(i).getKey()).append(": ").append(issues.get(i).getValue()).append("\n");
            }
        }
        if (!weakest.isEmpty()) {
            sb.append("\nWeakest entries:\n");
            for (String w : weakest) sb.append("- ").append(w).append("\n");
        }
        sb.append("\nLocal heuristic only. Nothing sent anywhere, nothing stored.");
        return sb.toString();
    }
}
