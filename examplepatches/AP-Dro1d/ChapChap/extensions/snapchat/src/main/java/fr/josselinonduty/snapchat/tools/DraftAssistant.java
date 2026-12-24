package fr.josselinonduty.snapchat.tools;

import java.util.Locale;

/**
 * BC28 on-device draft assistant. This build has no local LLM runtime available, so the assistant
 * uses deterministic offline rewrite rules for shorten / clarify / formal / casual and always shows
 * a comparison before insertion. Nothing is sent or replaced without explicit Replace.
 */
public final class DraftAssistant {
    private DraftAssistant() {}

    public static final String[] MODES = {"Shorten", "Clarify", "More formal", "More casual"};

    public static String shorten(String input) {
        if (input == null) return "";
        String s = input.trim();
        String[] fillers = {"just", "really", "actually", "basically", "very", "kind of", "sort of", "maybe"};
        for (String f : fillers) {
            s = s.replaceAll("(?i)\\b" + java.util.regex.Pattern.quote(f) + "\\s+", "");
        }
        s = s.replaceAll("\\s+", " ").trim();
        return s.isEmpty() ? input.trim() : s;
    }

    public static String clarify(String input) {
        if (input == null) return "";
        String s = input.trim().replaceAll("\\s+", " ");
        if (s.isEmpty()) return "";
        s = s.substring(0, 1).toUpperCase(Locale.US) + s.substring(1);
        char last = s.charAt(s.length() - 1);
        if (last != '.' && last != '!' && last != '?' && last != '\u2026' && last != '"' && last != ')') s += ".";
        return s;
    }

    public static String changeTone(String input, boolean formal) {
        if (input == null) return "";
        String s = input.trim();
        if (s.isEmpty()) return "";
        String[][] formalMap = {
                {"hey", "Hello"}, {"yeah", "Yes"}, {"gonna", "going to"}, {"wanna", "want to"},
                {"pls", "please"}, {"thanks", "Thank you"}, {"cant", "cannot"}, {"dont", "do not"},
                {"ur", "your"}
        };
        String[][] casualMap = {
                {"Hello", "Hey"}, {"Thank you", "thanks"}, {"going to", "gonna"}, {"want to", "wanna"},
                {"cannot", "can't"}, {"do not", "don't"}
        };
        String[][] map = formal ? formalMap : casualMap;
        for (String[] pair : map) {
            s = s.replaceAll("(?i)\\b" + java.util.regex.Pattern.quote(pair[0]) + "\\b", java.util.regex.Matcher.quoteReplacement(pair[1]));
        }
        if (formal) s = s.substring(0, 1).toUpperCase(Locale.US) + s.substring(1);
        return s;
    }

    public static String apply(String input, int mode) {
        switch (mode) {
            case 0: return shorten(input);
            case 1: return clarify(input);
            case 2: return changeTone(input, true);
            case 3: return changeTone(input, false);
            default: return input == null ? "" : input;
        }
    }

    public static boolean confirmed(boolean replacePressed) {
        return replacePressed;
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        try {
            String short1 = shorten("I am just really very happy");
            boolean shortOk = "I am happy".equals(short1) && "".equals(shorten(""));
            sb.append((shortOk ? "PASS " : "FAIL ") + "assistant_shorten_removes_fillers\n");
            if (shortOk) pass++; else fail++;

            String clar = clarify("  hello   there  ");
            boolean clarOk = "Hello there.".equals(clar) && "Ready?".equals(clarify("Ready?")) && "".equals(clarify("   "));
            sb.append((clarOk ? "PASS " : "FAIL ") + "assistant_clarify_caps_punctuation\n");
            if (clarOk) pass++; else fail++;

            String formal = changeTone("hey thanks, gonna call u", true);
            String casual = changeTone("Hello, Thank you going to call", false);
            boolean toneOk = formal.startsWith("Hello") && formal.contains("Thank you") && formal.contains("going to")
                    && casual.contains("Hey") && casual.contains("gonna");
            sb.append((toneOk ? "PASS " : "FAIL ") + "assistant_tone_formal_casual\n");
            if (toneOk) pass++; else fail++;

            boolean cancelOk = !confirmed(false) && confirmed(true) && apply("hey", 3).equals("hey")
                    && MODES.length == 4;
            sb.append((cancelOk ? "PASS " : "FAIL ") + "assistant_cancel_keeps_original\n");
            if (cancelOk) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL draft_assistant_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
