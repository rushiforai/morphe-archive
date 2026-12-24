package fr.josselinonduty.snapchat.tools;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Offline password / credential audit used by the developer "SnapCrack audit" tool.
 * Purely local heuristics (no network, no login attempt, never stores the input): checks length,
 * character classes, common-password dictionary, sequences, repeats, years and estimates entropy
 * plus offline crack time at 1e10 guesses/second.
 */
public final class PasswordAudit {
    private static final String[] COMMON = {
            "password", "123456", "123456789", "12345678", "12345", "qwerty", "qwerty123", "abc123",
            "snapchat", "snap", "snapchatt", "iloveyou", "admin", "welcome", "letmein", "monkey",
            "dragon", "football", "baseball", "sunshine", "princess", "111111", "000000", "1q2w3e",
            "secret", "login", "passw0rd", "master", "superman", "batman", "trustno1", "whatever",
            "freedom", "hello", "charlie", "donald", "flower", "shadow", "michael", "jordan"
    };
    private static final String[] SEQUENCES = {
            "1234567890", "0987654321", "qwertyuiop", "asdfghjkl", "zxcvbnm", "abcdefghijklmnopqrstuvwxyz"
    };

    public static final class Result {
        public final int score; // 0..4
        public final String rating;
        public final double entropyBits;
        public final String crackTime;
        public final List<String> findings;

        Result(int score, String rating, double entropyBits, String crackTime, List<String> findings) {
            this.score = score;
            this.rating = rating;
            this.entropyBits = entropyBits;
            this.crackTime = crackTime;
            this.findings = findings;
        }
    }

    private PasswordAudit() {}

    public static Result analyze(String password) {
        String pw = password == null ? "" : password;
        List<String> findings = new ArrayList<>();
        int len = pw.length();
        boolean lower = false, upper = false, digit = false, symbol = false;
        int unique = 0;
        boolean[] seen = new boolean[128];
        for (int i = 0; i < len; i++) {
            char ch = pw.charAt(i);
            if (ch >= 'a' && ch <= 'z') lower = true;
            else if (ch >= 'A' && ch <= 'Z') upper = true;
            else if (ch >= '0' && ch <= '9') digit = true;
            else symbol = true;
            if (ch < 128) {
                if (!seen[ch]) {
                    seen[ch] = true;
                    unique++;
                }
            } else {
                unique++;
            }
        }
        int pool = 0;
        if (lower) pool += 26;
        if (upper) pool += 26;
        if (digit) pool += 10;
        if (symbol) pool += 33;
        if (pool == 0) pool = 1;
        double entropy = len * (Math.log(pool) / Math.log(2.0));
        double effectiveEntropy = entropy;

        if (len == 0) findings.add("Empty password");
        if (len > 0 && len < 8) findings.add("Short: under 8 characters");
        if (len >= 8 && len < 12) findings.add("Moderate length: 12+ is stronger");
        if (!upper) findings.add("No uppercase letters");
        if (!lower) findings.add("No lowercase letters");
        if (!digit) findings.add("No digits");
        if (!symbol) findings.add("No symbols");
        if (len > 0 && unique <= Math.max(2, len / 3)) findings.add("Heavy character repetition");

        String low = pw.toLowerCase(Locale.US);
        for (String c : COMMON) {
            if (low.contains(c)) {
                findings.add("Contains common word/password \"" + c + "\"");
                effectiveEntropy = Math.min(effectiveEntropy, 14.0);
                break;
            }
        }
        for (String seq : SEQUENCES) {
            for (int i = 0; i + 4 <= seq.length(); i++) {
                String chunk = seq.substring(i, i + 4);
                if (low.contains(chunk) || low.contains(new StringBuilder(chunk).reverse().toString())) {
                    findings.add("Contains sequence \"" + chunk + "\"");
                    effectiveEntropy = Math.min(effectiveEntropy, 16.0);
                    break;
                }
            }
        }
        if (low.matches(".*(19|20)\\d{2}.*")) {
            findings.add("Contains a year");
            effectiveEntropy = Math.min(effectiveEntropy, 24.0);
        }
        if (low.matches(".*(.)\\1{2,}.*")) {
            findings.add("Triple repeated character");
            effectiveEntropy = Math.min(effectiveEntropy, 22.0);
        }
        if (low.startsWith("snap") || low.contains("snap")) {
            findings.add("Uses app-related word (snap)");
            effectiveEntropy = Math.min(effectiveEntropy, 18.0);
        }

        // Offline crack time at 1e10 guesses/second (fast hash / offline attack).
        double seconds;
        if (effectiveEntropy >= 60) seconds = Double.MAX_VALUE;
        else {
            double guesses = Math.pow(2, effectiveEntropy - 1.0);
            seconds = guesses / 1e10;
        }
        String crackTime;
        if (seconds >= 3.15e9) crackTime = "centuries+";
        else if (seconds >= 3.15e7) crackTime = Math.max(1, Math.round(seconds / 3.15e7)) + " years";
        else if (seconds >= 86400) crackTime = Math.max(1, Math.round(seconds / 86400)) + " days";
        else if (seconds >= 3600) crackTime = Math.max(1, Math.round(seconds / 3600)) + " hours";
        else if (seconds >= 60) crackTime = Math.max(1, Math.round(seconds / 60)) + " minutes";
        else if (seconds >= 1) crackTime = Math.max(1, Math.round(seconds)) + " seconds";
        else crackTime = "instant";

        int score;
        if (len < 6 || effectiveEntropy < 20) score = 0;
        else if (effectiveEntropy < 35) score = 1;
        else if (effectiveEntropy < 55) score = 2;
        else if (effectiveEntropy < 75) score = 3;
        else score = 4;
        String rating = score == 0 ? "Very weak" : score == 1 ? "Weak" : score == 2 ? "Fair" : score == 3 ? "Strong" : "Very strong";
        if (findings.isEmpty()) findings.add("No weak patterns found");
        return new Result(score, rating, effectiveEntropy, crackTime, findings);
    }

    public static String report(String password) {
        Result r = analyze(password);
        StringBuilder sb = new StringBuilder();
        sb.append("Rating: ").append(r.rating).append(" (").append(r.score).append("/4)\n");
        sb.append(String.format(Locale.US, "Estimated entropy: %.1f bits\n", r.entropyBits));
        sb.append("Offline crack time @1e10/s: ").append(r.crackTime).append("\n\n");
        for (String f : r.findings) sb.append("- ").append(f).append("\n");
        sb.append("\nLocal heuristic only. Nothing sent anywhere, nothing stored.");
        return sb.toString();
    }
}
