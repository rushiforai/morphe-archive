/*
 * Rambler Bangla - Fixed-layout smart Bengali typing engine (Probhat, Jatiya 2018 / UniJoy, Jatiya).
 *
 * Modeled on OpenBangla riti/src/fixed/method.rs (GPL-3.0).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

/**
 * Stateful per-word transformer for fixed Bengali layouts:
 * <ul>
 *   <li>Automatic Vowel Forming ({@code ্ + া → আ}, word-initial kar → independent vowel)</li>
 *   <li>Optional Bijoy/UniJoy pre-base Kar ordering ({@code ি/ে/ৈ} before consonant + {@code ে+া→ো}, {@code ে+ৗ→ৌ})</li>
 *   <li>Automatic Old-Style Reph ({@code ক + র্ → র্ক}, conjunct-aware)</li>
 *   <li>Zo-phola after র ({@code র + ্য → র‍্য} with ZWJ)</li>
 *   <li>Automatic Chandra placement ({@code ক + ঁ + া → কাঁ})</li>
 *   <li>Optional Traditional Kar joining (ZWNJ before {@code ু}, {@code ূ}, {@code ৃ})</li>
 * </ul>
 */
public final class RamblerFixedBanglaEngine {
    public static final String VARIANT_AVRO = "bengali_avro";
    public static final String VARIANT_PROBHAT = "bengali_probhat";
    public static final String VARIANT_JATIYA_2018 = "bengali_jatiya_2018";
    public static final String VARIANT_JATIYA = "bengali_jatiya";

    private static final char HASANTA = '\u09CD';
    private static final char ZWJ = '\u200D';
    private static final char ZWNJ = '\u200C';
    private static final char RA = '\u09B0';
    private static final char YA = '\u09AF';
    private static final char CHANDRA = '\u0981';

    private static final char KAR_AA = '\u09BE';
    private static final char KAR_I = '\u09BF';
    private static final char KAR_II = '\u09C0';
    private static final char KAR_U = '\u09C1';
    private static final char KAR_UU = '\u09C2';
    private static final char KAR_RRI = '\u09C3';
    private static final char KAR_E = '\u09C7';
    private static final char KAR_OI = '\u09C8';
    private static final char KAR_O = '\u09CB';
    private static final char KAR_OU = '\u09CC';
    private static final char KAR_AU_LENGTH = '\u09D7';

    private final StringBuilder buffer = new StringBuilder(32);
    private char pendingKar = 0;
    private boolean lastWasMovedPreBaseKar = false;

    public static boolean isFixedRidmikVariant(String variant) {
        return VARIANT_PROBHAT.equals(variant)
                || VARIANT_JATIYA_2018.equals(variant)
                || VARIANT_JATIYA.equals(variant);
    }

    public static boolean isRidmikVariant(String variant) {
        return VARIANT_AVRO.equals(variant) || isFixedRidmikVariant(variant);
    }

    public static boolean needsEngine(String variant, RamblerRidmikSettings.Config cfg) {
        return isFixedRidmikVariant(variant) && cfg != null && cfg.anyFixedTransformEnabled();
    }

    public void reset() {
        buffer.setLength(0);
        pendingKar = 0;
        lastWasMovedPreBaseKar = false;
    }

    public boolean isComposing() {
        return buffer.length() > 0 || pendingKar != 0;
    }

    /** Returns the visible composing string (including any buffered pre-base kar). */
    public String composingText() {
        if (pendingKar == 0) return buffer.toString();
        return buffer.toString() + pendingKar;
    }

    /** Finalizes the word (flushing any dangling pre-base kar as an independent vowel when enabled). */
    public String flushAndReset(RamblerRidmikSettings.Config cfg) {
        if (pendingKar != 0) {
            if (cfg != null && cfg.fixedAutoVowel && shouldFormIndependentVowel(lastChar())) {
                buffer.append(karToIndependent(pendingKar));
            } else {
                buffer.append(pendingKar);
            }
            pendingKar = 0;
        }
        String out = buffer.toString();
        buffer.setLength(0);
        lastWasMovedPreBaseKar = false;
        return out;
    }

    /** Pops pending kar or the last character from the word buffer. Returns true if consumed. */
    public boolean backspace() {
        lastWasMovedPreBaseKar = false;
        if (pendingKar != 0) {
            pendingKar = 0;
            return true;
        }
        if (buffer.length() > 0) {
            buffer.deleteCharAt(buffer.length() - 1);
            return true;
        }
        return false;
    }

    /** Feeds one pressed key string (usually 1 Bengali char, or 2 chars like {@code র্}, {@code ্র}, {@code ্য}). */
    public void input(String value, RamblerRidmikSettings.Config cfg) {
        if (value == null || value.isEmpty()) return;
        RamblerRidmikSettings.Config c = cfg != null ? cfg : RamblerRidmikSettings.Config.defaults();

        // Zo-phola insertion: র + ্য -> র‍্য (when র is not already part of ্র).
        if ("\u09CD\u09AF".equals(value)) {
            char rmc = lastChar();
            if (rmc == RA && secondLastChar() != HASANTA) {
                buffer.append(ZWJ);
            }
            if (c.fixedOldKarOrder && isLeftStandingKar(rmc)) {
                buffer.setCharAt(buffer.length() - 1, HASANTA);
                buffer.append(YA).append(rmc);
                lastWasMovedPreBaseKar = true;
                return;
            }
            buffer.append(value);
            lastWasMovedPreBaseKar = false;
            return;
        }

        // Ro-phola insertion: preserve Bijoy/UniJoy pre-base kar ordering (ি + ক + ্র -> ক্রি).
        if ("\u09CD\u09B0".equals(value)) {
            char rmc = lastChar();
            if (c.fixedOldKarOrder && isLeftStandingKar(rmc)) {
                buffer.setCharAt(buffer.length() - 1, HASANTA);
                buffer.append(RA).append(rmc);
                lastWasMovedPreBaseKar = true;
                return;
            }
            buffer.append(value);
            lastWasMovedPreBaseKar = false;
            return;
        }

        // Old-style Reph insertion: ক + র্ -> র্ক (or ক + ্ + ত + র্ -> র্ক্ত).
        if ("\u09B0\u09CD".equals(value) && c.fixedOldReph) {
            insertOldStyleReph();
            return;
        }

        if (value.length() == 1) {
            processSingleChar(value.charAt(0), c);
            return;
        }

        // 2-char NFC nukta consonant (ড় / ঢ় / য়) consumes pending pre-base kar cleanly.
        if (pendingKar != 0 && value.length() == 2 && isBnConsonant(value.charAt(0)) && value.charAt(1) == '\u09BC') {
            buffer.append(value).append(pendingKar);
            pendingKar = 0;
            lastWasMovedPreBaseKar = true;
            return;
        }

        // Multi-char sequences (e.g., ্র, ড+়, ঢ+়, য+়)
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (i == 0 && ch == HASANTA && pendingKar != 0) {
                // Attach pending kar right before a multi-char phola only after the phola finishes.
                buffer.append(value);
                flushPendingKarIfReady();
                return;
            }
            buffer.append(ch);
        }
        if (pendingKar != 0 && !endsWithHasanta()) {
            buffer.append(pendingKar);
            pendingKar = 0;
        }
    }

    private void processSingleChar(char ch, RamblerRidmikSettings.Config c) {
        char rmc = lastChar();

        // Automatic Chandra placement: if ch is a kar and previous char is ঁ after a consonant (or C+nukta), reorder to C + kar + ঁ.
        if (isKar(ch) && c.fixedAutoChandra && rmc == CHANDRA && hasConsonantBefore(buffer.length() - 1)) {
            buffer.deleteCharAt(buffer.length() - 1);
            processSingleChar(ch, c);
            buffer.append(CHANDRA);
            return;
        }

        if (isKar(ch)) {
            if (c.fixedOldKarOrder) {
                if (isLeftStandingKar(ch) && rmc != HASANTA && pendingKar == 0) {
                    pendingKar = ch;
                    return;
                }
                if (rmc == KAR_E && (ch == KAR_AA || ch == KAR_AU_LENGTH)) {
                    buffer.setCharAt(buffer.length() - 1, ch == KAR_AA ? KAR_O : KAR_OU);
                    return;
                }
                if (pendingKar != 0) {
                    if (rmc == HASANTA) {
                        buffer.setCharAt(buffer.length() - 1, pendingKar);
                        pendingKar = 0;
                        buffer.append(HASANTA);
                    } else {
                        char pk = pendingKar;
                        pendingKar = 0;
                        if (c.fixedAutoVowel && shouldFormIndependentVowel(rmc)) {
                            buffer.append(karToIndependent(pk));
                        } else {
                            buffer.append(pk);
                        }
                        processSingleChar(ch, c);
                        return;
                    }
                }
            }

            if (c.fixedAutoVowel) {
                if (rmc == HASANTA) {
                    buffer.setCharAt(buffer.length() - 1, karToIndependent(ch));
                    return;
                }
                if (shouldFormIndependentVowel(rmc)) {
                    buffer.append(karToIndependent(ch));
                    return;
                }
            }

            if (c.fixedTraditionalKar && isLigatureMakingKar(ch) && isBnConsonant(rmc)) {
                buffer.append(ZWNJ);
            }
            buffer.append(ch);
            return;
        }

        if (ch == HASANTA) {
            // Conjunct continuation after a pre-base kar (e.g., ি + ক -> কি, then ্ + ষ -> ক্ষি).
            if (c.fixedOldKarOrder && lastWasMovedPreBaseKar && isLeftStandingKar(rmc) && hasConsonantBefore(buffer.length() - 1)) {
                pendingKar = rmc;
                buffer.setCharAt(buffer.length() - 1, HASANTA);
                lastWasMovedPreBaseKar = false;
                return;
            }
            lastWasMovedPreBaseKar = false;
            buffer.append(HASANTA);
            return;
        }

        // Consonants / independent vowels / marks
        if (pendingKar != 0) {
            if (isBnConsonant(ch) || ch == '\u09BC') {
                buffer.append(ch);
                buffer.append(pendingKar);
                pendingKar = 0;
                lastWasMovedPreBaseKar = true;
                return;
            }
            // Non-consonant breaks pending pre-base kar.
            char pk = pendingKar;
            pendingKar = 0;
            lastWasMovedPreBaseKar = false;
            if (c.fixedAutoVowel && shouldFormIndependentVowel(rmc)) {
                buffer.append(karToIndependent(pk));
            } else {
                buffer.append(pk);
            }
            buffer.append(ch);
            return;
        }

        lastWasMovedPreBaseKar = false;
        buffer.append(ch);
    }

    private void flushPendingKarIfReady() {
        if (pendingKar != 0 && !endsWithHasanta()) {
            buffer.append(pendingKar);
            pendingKar = 0;
        }
    }

    private boolean endsWithHasanta() {
        return buffer.length() > 0 && buffer.charAt(buffer.length() - 1) == HASANTA;
    }

    private void insertOldStyleReph() {
        int len = buffer.length();
        if (len == 0) {
            buffer.append(RA).append(HASANTA);
            return;
        }
        int idx = len - 1;
        // Skip trailing chandra / nukta / kars.
        while (idx >= 0 && (buffer.charAt(idx) == CHANDRA || isKar(buffer.charAt(idx)) || buffer.charAt(idx) == '\u09BC')) {
            idx--;
        }
        if (idx < 0 || !isBnConsonant(buffer.charAt(idx))) {
            buffer.append(RA).append(HASANTA);
            return;
        }
        // Walk backwards through any joined consonant cluster (C[়] + ্ + C[়]...).
        int clusterStart = idx;
        while (clusterStart >= 2 && buffer.charAt(clusterStart - 1) == HASANTA) {
            int prev = clusterStart - 2;
            if (buffer.charAt(prev) == '\u09BC' && prev >= 1 && isBnConsonant(buffer.charAt(prev - 1))) {
                clusterStart = prev - 1;
            } else if (isBnConsonant(buffer.charAt(prev))) {
                clusterStart = prev;
            } else {
                break;
            }
        }
        buffer.insert(clusterStart, "\u09B0\u09CD");
    }

    private boolean hasConsonantBefore(int endExclusive) {
        if (endExclusive <= 0) return false;
        char c1 = buffer.charAt(endExclusive - 1);
        if (isBnConsonant(c1)) return true;
        return c1 == '\u09BC' && endExclusive >= 2 && isBnConsonant(buffer.charAt(endExclusive - 2));
    }

    private char lastChar() {
        return buffer.length() > 0 ? buffer.charAt(buffer.length() - 1) : 0;
    }

    private char secondLastChar() {
        return buffer.length() >= 2 ? buffer.charAt(buffer.length() - 2) : 0;
    }

    private static boolean shouldFormIndependentVowel(char prev) {
        return prev == 0 || isIndependentVowel(prev) || isKar(prev) || isPunctOrSpace(prev);
    }

    private static boolean isPunctOrSpace(char c) {
        return c == ' ' || c == '\t' || c == '\n' || c == '\u0964' || c == '\u0965'
                || "`~!@#$%^*()-_=+[]{}|;:'\",.<>?/\\".indexOf(c) >= 0;
    }

    private static boolean isLeftStandingKar(char c) {
        return c == KAR_I || c == KAR_E || c == KAR_OI;
    }

    private static boolean isLigatureMakingKar(char c) {
        return c == KAR_U || c == KAR_UU || c == KAR_RRI;
    }

    static boolean isKar(char c) {
        return (c >= KAR_AA && c <= KAR_OU) || c == KAR_AU_LENGTH;
    }

    private static boolean isIndependentVowel(char c) {
        return c >= '\u0985' && c <= '\u0994';
    }

    private static boolean isBnConsonant(char c) {
        return (c >= '\u0995' && c <= '\u09B9') || c == '\u09DC' || c == '\u09DD' || c == '\u09DF' || c == '\u09CE';
    }

    private static char karToIndependent(char kar) {
        return switch (kar) {
            case KAR_AA -> '\u0986';
            case KAR_I -> '\u0987';
            case KAR_II -> '\u0988';
            case KAR_U -> '\u0989';
            case KAR_UU -> '\u098A';
            case KAR_RRI -> '\u098B';
            case KAR_E -> '\u098F';
            case KAR_OI -> '\u0990';
            case KAR_O -> '\u0993';
            case KAR_OU -> '\u0994';
            default -> kar;
        };
    }
}
