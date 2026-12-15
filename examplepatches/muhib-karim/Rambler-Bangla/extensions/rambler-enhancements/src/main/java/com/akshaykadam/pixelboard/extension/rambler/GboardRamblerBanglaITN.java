/*
 * Deterministic, conservative, zero-false-positive Bangla Inverse Text Normalization (ITN).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package com.akshaykadam.pixelboard.extension.rambler;

import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.containsBengali;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.isAsciiLatin;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.isBengaliDigit;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.isBengaliWordChar;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.isHyphen;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.stringMap;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.stringSet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Deterministic, conservative, zero-false-positive Inverse Text Normalization (ITN) for spoken
 * Bengali: clock times, decimals, percentages, calendar dates, scale-bearing currency, and
 * &ge;5-digit phone/OTP runs. All transforms are word-bounded, protected-span safe, and idempotent.
 */
public final class GboardRamblerBanglaITN {

    @FunctionalInterface
    private interface MatchReplacer {
        String replace(Matcher m);
    }

    private static final Map<String, Integer> CLOCK_HOURS = intMap(
            "এক", 1, "দুই", 2, "তিন", 3, "চার", 4, "পাঁচ", 5, "ছয়", 6,
            "সাত", 7, "আট", 8, "নয়", 9, "দশ", 10, "এগারো", 11, "এগার", 11, "বারো", 12, "বার", 12);

    private static final Map<String, Integer> CLOCK_FIVE_MINUTES = intMap(
            "পাঁচ", 5, "দশ", 10, "পনেরো", 15, "পনের", 15, "বিশ", 20, "পঁচিশ", 25,
            "ত্রিশ", 30, "পঁয়ত্রিশ", 35, "চল্লিশ", 40, "পঁয়তাল্লিশ", 45, "পঞ্চাশ", 50, "পঞ্চান্ন", 55);

    private static final Map<String, Integer> FUSED_HUNDREDS = intMap(
            "একশো", 100, "একশ", 100, "দেড়শো", 150, "দেড়শ", 150, "দুইশো", 200, "দুইশ", 200,
            "দুশো", 200, "দুশ", 200, "আড়াইশো", 250, "আড়াইশ", 250, "তিনশো", 300, "তিনশ", 300,
            "চারশো", 400, "চারশ", 400, "পাঁচশো", 500, "পাঁচশ", 500, "ছয়শো", 600, "ছয়শ", 600,
            "সাতশো", 700, "সাতশ", 700, "আটশো", 800, "আটশ", 800, "নয়শো", 900, "নয়শ", 900);

    private static final Map<String, Integer> SPOKEN_DIGITS = intMap(
            "জিরো", 0, "শূন্য", 0, "শুন্য", 0, "ওয়ান", 1, "এক", 1, "টু", 2, "দুই", 2,
            "থ্রি", 3, "তিন", 3, "ফোর", 4, "চার", 4, "ফাইভ", 5, "পাঁচ", 5, "সিক্স", 6, "ছয়", 6,
            "সেভেন", 7, "সাত", 7, "এইট", 8, "আট", 8, "নাইন", 9, "নয়", 9);

    private static final Map<String, String> DATE_ORDINALS = Collections.unmodifiableMap(stringMap(
            "পহেলা", "1:লা", "দোসরা", "2:রা", "তেসরা", "3:রা", "চৌঠা", "4:ঠা",
            "পাঁচই", "5:ই", "ছয়ই", "6:ই", "সাতই", "7:ই", "আটই", "8:ই", "নয়ই", "9:ই", "দশই", "10:ই",
            "এগারোই", "11:ই", "এগারই", "11:ই", "বারোই", "12:ই", "বারই", "12:ই",
            "তেরোই", "13:ই", "তেরই", "13:ই", "চৌদ্দই", "14:ই", "পনেরোই", "15:ই", "পনেরই", "15:ই",
            "ষোলই", "16:ই", "ষোলোই", "16:ই", "সতেরোই", "17:ই", "সতেরই", "17:ই",
            "আঠারোই", "18:ই", "আঠারই", "18:ই", "উনিশে", "19:শে", "বিশে", "20:শে",
            "একুশে", "21:শে", "বাইশে", "22:শে", "তেইশে", "23:শে", "চব্বিশে", "24:শে",
            "পঁচিশে", "25:শে", "ছাব্বিশে", "26:শে", "সাতাশে", "27:শে", "আটাশে", "28:শে",
            "ঊনত্রিশে", "29:শে", "উনত্রিশে", "29:শে", "ত্রিশে", "30:শে", "তিরিশে", "30:শে", "একত্রিশে", "31:শে"));

    private static final Map<String, Integer> SMALL_NUMS = buildSmallNumbers();
    private static final Set<String> SCALE_WORDS = Collections.unmodifiableSet(stringSet(
            "শো", "শত", "শ", "হাজার", "লাখ", "লক্ষ", "কোটি"));
    private static final Set<String> BARE_CLOCK_FOLLOWERS = Collections.unmodifiableSet(stringSet(
            "বাজে", "বাজবে", "বাজছে", "বেজেছে", "নাগাদ", "থেকে", "পর্যন্ত", "অবধি", "পিএম", "এএম", "রাত", "দুপুর"));
    private static final Set<String> TIME_OF_DAY_PREFIXES = Collections.unmodifiableSet(stringSet(
            "সকাল", "সকালে", "দুপুর", "দুপুরে", "বিকাল", "বিকালে", "বিকেল", "বিকেলে",
            "সন্ধ্যা", "সন্ধ্যায়", "রাত", "রাতে", "ভোর", "ভোরে", "বেলা"));
    private static final Set<String> GREGORIAN_MONTHS = Collections.unmodifiableSet(stringSet(
            "জানুয়ারি", "জানুয়ারী", "ফেব্রুয়ারি", "ফেব্রুয়ারী", "মার্চ", "এপ্রিল",
            "মে", "জুন", "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"));

    private static final Pattern FRACTIONAL_CLOCK_PATTERN = Pattern.compile(
            "(?<![\\u0980-\\u09FF])(সাড়ে|সোয়া|পৌনে)[ \\t]+([^\\s,।.?!;:]+?)[ \\t]?(টা(?:য়|র|ও|ই|কে|তে)?)(?![\\u0980-\\u09FF])");
    private static final Pattern DER_ARAI_CLOCK_PATTERN = Pattern.compile(
            "(?<![\\u0980-\\u09FF])(দেড়|আড়াই)(টা(?:য়|র)?)(?![\\u0980-\\u09FF])");
    private static final Pattern HOUR_MINUTE_CLOCK_PATTERN = Pattern.compile(
            "(?<![\\u0980-\\u09FF])(এক|দুই|তিন|চার|পাঁচ|ছয়|সাত|আট|নয়|দশ|এগারো|এগার|বারো|বার)টা[ \\t]+([\\u0980-\\u09FF]+)(?:[ \\t]+(মিনিট(?:ে|ের)?))?(?![\\u0980-\\u09FF])");
    private static final Pattern EXPLICIT_CLOCK_VERB_PATTERN = Pattern.compile(
            "(?<![\\u0980-\\u09FF])(এক|দুই|তিন|চার|পাঁচ|ছয়|সাত|আট|নয়|দশ|এগারো|এগার|বারো|বার)(টা)[ \\t]+(বাজে|বাজবে|বাজছে|বেজেছে|পিএম|এএম)(?![\\u0980-\\u09FF])");
    private static final Pattern DECIMAL_WORD_PATTERN = Pattern.compile("(?<![\\u0980-\\u09FF])দশমিক(?![\\u0980-\\u09FF])");
    private static final Pattern PERCENT_WORD_PATTERN = Pattern.compile("(?<![\\u0980-\\u09FF])(পার্সেন্ট|পারসেন্ট|শতাংশ)(?![\\u0980-\\u09FF])");
    private static final Pattern DATE_ORDINAL_MONTH_PATTERN = Pattern.compile(
            "(?<![\\u0980-\\u09FF])([\\u0980-\\u09FF]+)[ \\t]+(জানুয়ারি|জানুয়ারী|ফেব্রুয়ারি|ফেব্রুয়ারী|মার্চ|এপ্রিল|মে|জুন|জুলাই|আগস্ট|সেপ্টেম্বর|অক্টোবর|নভেম্বর|ডিসেম্বর|বৈশাখ|জ্যৈষ্ঠ|আষাঢ়|শ্রাবণ|ভাদ্র|আশ্বিন|কার্তিক|অগ্রহায়ণ|পৌষ|মাঘ|ফাল্গুন|চৈত্র)(?![\\u0980-\\u09FF])");
    private static final Pattern TAKA_WORD_PATTERN = Pattern.compile("(?<![\\u0980-\\u09FF])টাকা(?:র|ও|ই)?(?![\\u0980-\\u09FF])");
    private static final Pattern DIGIT_RUN_TRIGGER = Pattern.compile(
            "(?:জিরো|শূন্য|শুন্য|ওয়ান|টু|থ্রি|ফোর|ফাইভ|সিক্স|সেভেন|এইট|নাইন|এক|দুই|তিন|চার|পাঁচ|ছয়|সাত|আট|নয়|ডাবল|ট্রিপল)");

    private GboardRamblerBanglaITN() {}

    public static String normalize(String text) {
        return normalize(text, true);
    }

    public static String normalize(String text, boolean banglaDigits) {
        if (text == null || text.isEmpty() || !containsBengali(text)) return text;
        String out = text;
        if (out.contains("সাড়ে") || out.contains("সোয়া") || out.contains("পৌনে")
                || out.contains("দেড়টা") || out.contains("আড়াইটা")
                || out.contains("টা ") || out.contains("টা\t")) {
            out = normalizeClockTimes(out, banglaDigits);
        }
        if (out.contains("দশমিক")) out = normalizeDecimals(out, banglaDigits);
        if (out.contains("পার্সেন্ট") || out.contains("পারসেন্ট") || out.contains("শতাংশ")) {
            out = normalizePercentages(out, banglaDigits);
        }
        out = normalizeCalendarDates(out, banglaDigits);
        if (out.contains("টাকা")) out = normalizeCurrency(out, banglaDigits);
        if (DIGIT_RUN_TRIGGER.matcher(out).find()) out = normalizeSpokenDigitRuns(out, banglaDigits);
        return out;
    }

    private static String replaceMatches(String text, Pattern pattern, MatchReplacer replacer) {
        Matcher m = pattern.matcher(text);
        StringBuilder sb = null;
        int last = 0;
        while (m.find()) {
            if (m.start() < last || isInsideProtectedSpan(text, m.start(), m.end())) continue;
            String repl = replacer.replace(m);
            if (repl == null) continue;
            if (sb == null) sb = new StringBuilder(text.length());
            sb.append(text, last, m.start()).append(repl);
            last = m.end();
        }
        return sb == null ? text : sb.append(text, last, text.length()).toString();
    }

    private static String normalizeClockTimes(String text, boolean banglaDigits) {
        String out = text;
        if (out.contains("সাড়ে") || out.contains("সোয়া") || out.contains("পৌনে")) {
            out = replaceMatches(out, FRACTIONAL_CLOCK_PATTERN, m -> {
                Integer hour = parseClockHour(m.group(2));
                if (hour == null) return null;
                String frac = m.group(1);
                int h = hour, min;
                if ("সাড়ে".equals(frac)) min = 30;
                else if ("সোয়া".equals(frac)) min = 15;
                else { h = (h == 1) ? 12 : (h - 1); min = 45; }
                return formatNumber(h, banglaDigits) + ':' + formatTwoDigit(min, banglaDigits) + m.group(3);
            });
        }
        if (out.contains("দেড়টা") || out.contains("আড়াইটা")) {
            final String cur = out;
            out = replaceMatches(out, DER_ARAI_CLOCK_PATTERN, m -> {
                String suffix = m.group(2);
                if ("টা".equals(suffix) && !BARE_CLOCK_FOLLOWERS.contains(extractWord(cur, m.end(), 1))) return null;
                int h = "দেড়".equals(m.group(1)) ? 1 : 2;
                return formatNumber(h, banglaDigits) + ':' + formatTwoDigit(30, banglaDigits) + suffix;
            });
        }
        if (out.contains("টা ") || out.contains("টা\t")) {
            final String cur = out;
            out = replaceMatches(out, HOUR_MINUTE_CLOCK_PATTERN, m -> {
                Integer hour = CLOCK_HOURS.get(m.group(1));
                if (hour == null) return null;
                String minWord = m.group(2), minUnit = m.group(3);
                Integer min = minUnit != null ? SMALL_NUMS.get(minWord) : CLOCK_FIVE_MINUTES.get(minWord);
                if (min == null || (minUnit != null && (min < 1 || min > 59))) return null;
                if (hour == 1 && !TIME_OF_DAY_PREFIXES.contains(extractWord(cur, m.start(), -1))) return null;
                String base = formatNumber(hour, banglaDigits) + ':' + formatTwoDigit(min, banglaDigits);
                return (minUnit != null && !"মিনিট".equals(minUnit)) ? (base + ' ' + minUnit) : base;
            });
        }
        if (out.contains("টা ") || out.contains("টা\t")) {
            out = replaceMatches(out, EXPLICIT_CLOCK_VERB_PATTERN, m -> {
                Integer hour = CLOCK_HOURS.get(m.group(1));
                String marker = m.group(3);
                if (hour == null || (hour == 1 && "বাজে".equals(marker))) return null;
                return formatNumber(hour, banglaDigits) + "টা " + marker;
            });
        }
        return out;
    }

    private static String normalizeDecimals(String text, boolean banglaDigits) {
        Matcher m = DECIMAL_WORD_PATTERN.matcher(text);
        StringBuilder sb = null;
        int lastCopied = 0, n = text.length();
        while (m.find()) {
            int kwStart = m.start(), kwEnd = m.end();
            if (kwStart < lastCopied || isInsideProtectedSpan(text, kwStart, kwEnd)) continue;
            int leftSpace = skipHorizWsBack(text, kwStart, lastCopied);
            if (leftSpace == kwStart || leftSpace <= lastCopied) continue;
            int intStart = leftSpace;
            while (intStart > lastCopied && isBengaliWordOrDigitChar(text.charAt(intStart - 1))) intStart--;
            if (intStart == leftSpace || isInsideProtectedSpan(text, intStart, kwEnd)
                    || (intStart > 0 && isBadNumericLeftBoundary(text.charAt(intStart - 1)))) continue;
            Long intVal = parseDecimalIntegerPart(text.substring(intStart, leftSpace));
            if (intVal == null) continue;

            int pos = skipHorizWsForward(text, kwEnd, n);
            if (pos == kwEnd || pos >= n) continue;
            int tok1Start = pos;
            while (pos < n && isBengaliWordOrDigitChar(text.charAt(pos))) pos++;
            if (pos == tok1Start || (pos < n && isBadNumericRightBoundary(text, pos))) continue;
            String fracTok1 = text.substring(tok1Start, pos);
            int spanEnd = pos;
            String fracDigits = null;

            if (isAllAsciiOrBanglaDigits(fracTok1)) {
                fracDigits = reformatDigits(fracTok1, banglaDigits);
            } else {
                Integer d1 = parseZeroOrSpokenDigit(fracTok1);
                if (d1 != null) {
                    StringBuilder fd = new StringBuilder(4).append(digitChar(d1, banglaDigits));
                    int cur = pos;
                    for (int k = 1; k < 4; k++) {
                        int sp = cur;
                        cur = skipHorizWsForward(text, cur, n);
                        if (cur == sp || cur >= n || !isBengaliWordChar(text.charAt(cur))) break;
                        int nextEnd = cur;
                        while (nextEnd < n && isBengaliWordChar(text.charAt(nextEnd))) nextEnd++;
                        if (nextEnd < n && isBadNumericRightBoundary(text, nextEnd)) break;
                        Integer dk = parseZeroOrSpokenDigit(text.substring(cur, nextEnd));
                        if (dk == null) break;
                        fd.append(digitChar(dk, banglaDigits));
                        spanEnd = nextEnd;
                        cur = nextEnd;
                    }
                    fracDigits = fd.toString();
                } else {
                    Integer num2 = SMALL_NUMS.get(fracTok1);
                    if (num2 != null && num2 >= 10 && num2 <= 99) fracDigits = formatNumber(num2, banglaDigits);
                }
            }
            if (fracDigits == null || isInsideProtectedSpan(text, intStart, spanEnd)
                    || "দশমিক".equals(extractWord(text, spanEnd, 1))) continue;
            if (sb == null) sb = new StringBuilder(n);
            sb.append(text, lastCopied, intStart).append(formatNumber(intVal, banglaDigits)).append('.').append(fracDigits);
            lastCopied = spanEnd;
        }
        return sb == null ? text : sb.append(text, lastCopied, n).toString();
    }

    private static String normalizePercentages(String text, boolean banglaDigits) {
        Matcher m = PERCENT_WORD_PATTERN.matcher(text);
        StringBuilder sb = null;
        int lastCopied = 0, n = text.length();
        while (m.find()) {
            int kwStart = m.start(), kwEnd = m.end();
            if (kwStart < lastCopied || isInsideProtectedSpan(text, kwStart, kwEnd)) continue;
            boolean isShatangsho = "শতাংশ".equals(m.group(1));
            int tokEnd = skipHorizWsBack(text, kwStart, lastCopied);
            if (tokEnd == kwStart || tokEnd <= lastCopied) continue;
            int tokStart = tokEnd;
            while (tokStart > lastCopied && isPercentNumTokenChar(text.charAt(tokStart - 1))) tokStart--;
            if (tokStart == tokEnd) continue;
            String tok = text.substring(tokStart, tokEnd);
            int spanStart = tokStart;
            String formattedNum = null;

            if (isNumericOrDecimalToken(tok)) {
                formattedNum = reformatDigits(tok, banglaDigits);
            } else {
                String prevWord = extractWord(text, tokStart, -1);
                if (("শত".equals(tok) || "শো".equals(tok) || "শ".equals(tok)) && SMALL_NUMS.containsKey(prevWord)) {
                    int prevStart = skipHorizWsBack(text, tokStart, lastCopied) - prevWord.length();
                    Integer mult = SMALL_NUMS.get(prevWord);
                    if (prevStart >= lastCopied && mult != null && mult >= 1 && mult <= 9) {
                        spanStart = prevStart;
                        formattedNum = formatNumber(mult * 100L, banglaDigits);
                    }
                } else if (FUSED_HUNDREDS.containsKey(tok)) {
                    if (!isApproximatePrefix(prevWord, tok)) {
                        formattedNum = formatNumber(FUSED_HUNDREDS.get(tok), banglaDigits);
                    }
                } else if (!isShatangsho) {
                    Integer small = SMALL_NUMS.get(tok);
                    if (small != null) {
                        Integer prevFused = FUSED_HUNDREDS.get(prevWord);
                        if (prevFused != null && prevFused % 100 == 0) {
                            int prevStart = skipHorizWsBack(text, tokStart, lastCopied) - prevWord.length();
                            if (prevStart >= lastCopied) {
                                spanStart = prevStart;
                                formattedNum = formatNumber(prevFused + small, banglaDigits);
                            }
                        } else if (!isApproximatePrefix(prevWord, tok)) {
                            formattedNum = formatNumber(small, banglaDigits);
                        }
                    } else if (isZeroWord(tok)) {
                        formattedNum = formatNumber(0L, banglaDigits);
                    }
                }
            }

            if (formattedNum == null || isInsideProtectedSpan(text, spanStart, kwEnd)
                    || (spanStart > 0 && isBadNumericLeftBoundary(text.charAt(spanStart - 1)))) continue;
            if (sb == null) sb = new StringBuilder(n);
            sb.append(text, lastCopied, spanStart).append(formattedNum).append('%');
            lastCopied = kwEnd;
        }
        return sb == null ? text : sb.append(text, lastCopied, n).toString();
    }

    private static String normalizeCalendarDates(String text, boolean banglaDigits) {
        return replaceMatches(text, DATE_ORDINAL_MONTH_PATTERN, m -> {
            if (m.start() > 0 && isQuoteChar(text.charAt(m.start() - 1))) return null;
            String ordWord = m.group(1), monthWord = m.group(2);
            if ("পহেলা".equals(ordWord) && !GREGORIAN_MONTHS.contains(monthWord)) return null;
            String encoded = DATE_ORDINALS.get(ordWord);
            int sep = encoded == null ? -1 : encoded.indexOf(':');
            if (sep <= 0) return null;
            return reformatDigits(encoded.substring(0, sep), banglaDigits)
                    + encoded.substring(sep + 1) + ' ' + monthWord;
        });
    }

    private static boolean isBadNumericLeftBoundary(char c) {
        return c == '.' || isAsciiLatin(c) || (c >= '0' && c <= '9');
    }

    private static boolean isBadNumericRightBoundary(String text, int pos) {
        char c = text.charAt(pos);
        if (isAsciiLatin(c) || (c >= '0' && c <= '9')) return true;
        return c == '.' && pos + 1 < text.length() && isAsciiOrBanglaDigit(text.charAt(pos + 1));
    }

    private static Integer parseClockHour(String token) {
        if (token == null || token.isEmpty()) return null;
        Integer mapped = CLOCK_HOURS.get(token);
        if (mapped != null) return mapped;
        if (token.length() > 2 || !isAllAsciiOrBanglaDigits(token)) return null;
        int val = (int) parseDigitsLong(token);
        return (val >= 1 && val <= 12) ? val : null;
    }

    private static String normalizeCurrency(String text, boolean banglaDigits) {
        Matcher m = TAKA_WORD_PATTERN.matcher(text);
        StringBuilder sb = null;
        int lastCopied = 0;
        while (m.find()) {
            int takaStart = m.start();
            TokenSpan[] prev = collectPrecedingTokens(text, takaStart, lastCopied, 6);
            if (prev.length == 0) continue;
            CurrencyMatch match = parseBestCurrencyAmount(text, prev);
            if (match == null || isInsideProtectedSpan(text, match.startChar, m.end())) continue;
            if (sb == null) sb = new StringBuilder(text.length());
            sb.append(text, lastCopied, match.startChar)
                    .append(formatNumber(match.amount, banglaDigits)).append(' ')
                    .append(text, takaStart, m.end());
            lastCopied = m.end();
        }
        return sb == null ? text : sb.append(text, lastCopied, text.length()).toString();
    }

    private static final class TokenSpan {
        final String word;
        final int start;
        TokenSpan(String word, int start) { this.word = word; this.start = start; }
    }

    private static final class CurrencyMatch {
        final int startChar;
        final long amount;
        CurrencyMatch(int startChar, long amount) { this.startChar = startChar; this.amount = amount; }
    }

    private static TokenSpan[] collectPrecedingTokens(String text, int takaStart, int minBound, int maxTokens) {
        TokenSpan[] rev = new TokenSpan[maxTokens];
        int count = 0, pos = takaStart;
        while (count < maxTokens && pos > minBound) {
            int spaceEnd = pos;
            pos = skipHorizWsBack(text, pos, minBound);
            if (pos == spaceEnd || pos <= minBound || !isBengaliWordChar(text.charAt(pos - 1))) break;
            int tokEnd = pos;
            while (pos > minBound && isBengaliWordChar(text.charAt(pos - 1))) pos--;
            if (pos > minBound && isHyphen(text.charAt(pos - 1))) break;
            rev[count++] = new TokenSpan(text.substring(pos, tokEnd), pos);
        }
        TokenSpan[] ordered = new TokenSpan[count];
        for (int i = 0; i < count; i++) ordered[i] = rev[count - 1 - i];
        return ordered;
    }

    private static CurrencyMatch parseBestCurrencyAmount(String fullText, TokenSpan[] tokens) {
        int n = tokens.length;
        for (int startIdx = 0; startIdx < n; startIdx++) {
            String w = tokens[startIdx].word;
            if (startIdx > 0 && isApproximatePrefix(tokens[startIdx - 1].word, w)) continue;
            if (startIdx == n - 1 && ("একশো".equals(w) || "একশ".equals(w))) continue;
            if (startIdx == n - 2 && "এক".equals(w)
                    && ("শো".equals(tokens[startIdx + 1].word) || "শত".equals(tokens[startIdx + 1].word))) continue;
            if (startIdx > 0 && tokens[startIdx - 1].word.equals(w) && SCALE_WORDS.contains(w)) continue;
            if (startIdx == 0 && tokens[0].start > 0
                    && isApproximatePrefix(extractWord(fullText, tokens[0].start, -1), w)) continue;
            long val = parseScaleCurrencySpan(tokens, startIdx, n);
            if (val > 0L) return new CurrencyMatch(tokens[startIdx].start, val);
        }
        return null;
    }

    private static boolean isApproximatePrefix(String prevWord, String firstWord) {
        if (prevWord == null || prevWord.isEmpty() || firstWord == null || firstWord.isEmpty()) return false;
        boolean prevApprox = SMALL_NUMS.containsKey(prevWord) || FUSED_HUNDREDS.containsKey(prevWord)
                || SCALE_WORDS.contains(prevWord) || "দু".equals(prevWord) || "দেড়".equals(prevWord) || "আড়াই".equals(prevWord);
        return prevApprox && (SMALL_NUMS.containsKey(firstWord) || FUSED_HUNDREDS.containsKey(firstWord)
                || "দেড়".equals(firstWord) || "আড়াই".equals(firstWord));
    }

    private static long parseScaleCurrencySpan(TokenSpan[] tokens, int start, int end) {
        int i = start;
        long total = 0L, maxAllowedScale = Long.MAX_VALUE;
        boolean sawScale = false;
        while (i < end) {
            String w = tokens[i].word;
            if ("দেড়".equals(w) || "আড়াই".equals(w)) {
                if (i + 1 >= end) return -1L;
                long unitScale = parseScaleWord(tokens[i + 1].word);
                if (unitScale < 1000L || unitScale >= maxAllowedScale) return -1L;
                total += ("দেড়".equals(w) ? 1L : 2L) * unitScale + (unitScale / 2L);
                maxAllowedScale = unitScale / 10L;
                sawScale = true;
                i += 2;
                continue;
            }
            if ("সাড়ে".equals(w) || "সোয়া".equals(w) || "পৌনে".equals(w)) {
                if (i + 1 >= end) return -1L;
                String next = tokens[i + 1].word;
                Integer fusedH = FUSED_HUNDREDS.get(next);
                if (fusedH != null && fusedH >= 100 && 100L < maxAllowedScale) {
                    if (fusedH == 150 || fusedH == 250) return -1L;
                    long base = fusedH;
                    if ("সাড়ে".equals(w)) total += base + 50L;
                    else if ("সোয়া".equals(w)) total += base + 25L;
                    else { if (base < 200L) return -1L; total += base - 25L; }
                    maxAllowedScale = 1L;
                    sawScale = true;
                    i += 2;
                    continue;
                }
                Integer mult = SMALL_NUMS.get(next);
                if (mult == null || i + 2 >= end) return -1L;
                long unitScale = parseScaleWord(tokens[i + 2].word);
                if (unitScale < 100L || unitScale >= maxAllowedScale) return -1L;
                long base = mult * unitScale;
                if ("সাড়ে".equals(w)) total += base + (unitScale / 2L);
                else if ("সোয়া".equals(w)) total += base + (unitScale / 4L);
                else { if (mult < 2) return -1L; total += base - (unitScale / 4L); }
                maxAllowedScale = 1L;
                sawScale = true;
                i += 3;
                continue;
            }
            Integer fusedH = FUSED_HUNDREDS.get(w);
            if (fusedH != null) {
                if (100L >= maxAllowedScale) return -1L;
                total += fusedH;
                maxAllowedScale = (fusedH % 100 != 0) ? 1L : 100L;
                sawScale = true;
                i++;
                continue;
            }
            Integer num = SMALL_NUMS.get(w);
            if (num != null) {
                if (i + 1 < end) {
                    long unitScale = parseScaleWord(tokens[i + 1].word);
                    if (unitScale > 0L) {
                        if (unitScale >= maxAllowedScale || (unitScale == 100L && num > 9)) return -1L;
                        total += num * unitScale;
                        maxAllowedScale = unitScale;
                        sawScale = true;
                        i += 2;
                        continue;
                    }
                }
                if (!sawScale || 1L >= maxAllowedScale) return -1L;
                total += num;
                maxAllowedScale = 1L;
                i++;
                continue;
            }
            return -1L;
        }
        return sawScale ? total : -1L;
    }

    private static long parseScaleWord(String w) {
        if ("শো".equals(w) || "শত".equals(w) || "শ".equals(w)) return 100L;
        if ("হাজার".equals(w)) return 1_000L;
        if ("লাখ".equals(w) || "লক্ষ".equals(w)) return 100_000L;
        return "কোটি".equals(w) ? 10_000_000L : -1L;
    }

    private static String normalizeSpokenDigitRuns(String text, boolean banglaDigits) {
        int n = text.length();
        ArrayList<String> words = new ArrayList<>();
        ArrayList<Integer> starts = new ArrayList<>();
        ArrayList<Integer> ends = new ArrayList<>();
        for (int idx = 0; idx < n; ) {
            if (isBengaliWordChar(text.charAt(idx))) {
                int end = idx + 1;
                while (end < n && isBengaliWordChar(text.charAt(end))) end++;
                words.add(text.substring(idx, end));
                starts.add(idx);
                ends.add(end);
                idx = end;
            } else {
                idx++;
            }
        }
        int wn = words.size();
        if (wn < 3) return text;

        StringBuilder sb = null;
        int lastCopied = 0;
        for (int i = 0; i < wn; ) {
            String first = words.get(i);
            if (!(SPOKEN_DIGITS.containsKey(first) || "ডাবল".equals(first) || "ট্রিপল".equals(first))
                    || (starts.get(i) > 0 && isHyphen(text.charAt(starts.get(i) - 1)))) {
                i++;
                continue;
            }
            StringBuilder digits = new StringBuilder(16);
            int j = i, validEndWord = -1;
            while (j < wn) {
                if (j > i && !isOnlyHorizontalSpace(text, ends.get(j - 1), starts.get(j))) break;
                String tok = words.get(j);
                if (("ডাবল".equals(tok) || "ট্রিপল".equals(tok))
                        && j + 1 < wn && isOnlyHorizontalSpace(text, ends.get(j), starts.get(j + 1))) {
                    Integer nextDig = SPOKEN_DIGITS.get(words.get(j + 1));
                    if (nextDig == null) break;
                    char dc = digitChar(nextDig, banglaDigits);
                    for (int r = 0, rep = "ডাবল".equals(tok) ? 2 : 3; r < rep; r++) digits.append(dc);
                    validEndWord = j + 1;
                    j += 2;
                    continue;
                }
                Integer dig = SPOKEN_DIGITS.get(tok);
                if (dig == null) break;
                digits.append(digitChar(dig, banglaDigits));
                validEndWord = j++;
            }
            if (validEndWord >= i && digits.length() >= 5) {
                int spanStart = starts.get(i), spanEnd = ends.get(validEndWord);
                boolean blocked = isInsideProtectedSpan(text, spanStart, spanEnd)
                        || (validEndWord + 1 < wn && isOnlyHorizontalSpace(text, spanEnd, starts.get(validEndWord + 1))
                                && SCALE_WORDS.contains(words.get(validEndWord + 1)));
                if (!blocked) {
                    if (sb == null) sb = new StringBuilder(n);
                    sb.append(text, lastCopied, spanStart).append(digits);
                    lastCopied = spanEnd;
                    i = validEndWord + 1;
                    continue;
                }
            }
            i = validEndWord >= i ? (validEndWord + 1) : (i + 1);
        }
        return sb == null ? text : sb.append(text, lastCopied, n).toString();
    }

    private static boolean isInsideProtectedSpan(String text, int start, int end) {
        int n = text.length();
        if (start > 0) {
            char p = text.charAt(start - 1);
            if (isHyphen(p) || p == '/' || p == '@' || p == '#' || p == '_') return true;
        }
        if (end < n) {
            char nx = text.charAt(end);
            if (isHyphen(nx) || nx == '/' || nx == '@' || nx == '_') return true;
        }
        int wsLeft = start, wsRight = end;
        while (wsLeft > 0 && !Character.isWhitespace(text.charAt(wsLeft - 1))) wsLeft--;
        while (wsRight < n && !Character.isWhitespace(text.charAt(wsRight))) wsRight++;
        for (int i = wsLeft; i < wsRight; i++) {
            char c = text.charAt(i);
            if (c == '/' || c == '@' || c == '#' || c == '_') return true;
        }
        return false;
    }

    private static boolean isZeroWord(String tok) {
        return "শূন্য".equals(tok) || "শুন্য".equals(tok) || "শূণ্য".equals(tok) || "জিরো".equals(tok);
    }

    private static Long parseDecimalIntegerPart(String tok) {
        if (tok == null || tok.isEmpty()) return null;
        if (isZeroWord(tok)) return 0L;
        Integer small = SMALL_NUMS.get(tok);
        if (small != null) return small.longValue();
        Integer fused = FUSED_HUNDREDS.get(tok);
        if (fused != null) return fused.longValue();
        return (isAllAsciiOrBanglaDigits(tok) && tok.length() <= 6) ? parseDigitsLong(tok) : null;
    }

    private static long parseDigitsLong(String tok) {
        long val = 0L;
        for (int i = 0; i < tok.length(); i++) {
            char c = tok.charAt(i);
            val = val * 10L + ((c >= '0' && c <= '9') ? (c - '0') : (c - '\u09e6'));
        }
        return val;
    }

    private static Integer parseZeroOrSpokenDigit(String tok) {
        return "শূণ্য".equals(tok) ? Integer.valueOf(0) : SPOKEN_DIGITS.get(tok);
    }

    private static boolean isBengaliWordOrDigitChar(char c) { return isBengaliWordChar(c) || isAsciiOrBanglaDigit(c); }
    private static boolean isPercentNumTokenChar(char c) { return isBengaliWordOrDigitChar(c) || c == '.'; }
    private static boolean isAsciiOrBanglaDigit(char c) { return (c >= '0' && c <= '9') || isBengaliDigit(c); }

    private static boolean isAllAsciiOrBanglaDigits(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) if (!isAsciiOrBanglaDigit(s.charAt(i))) return false;
        return true;
    }

    private static boolean isNumericOrDecimalToken(String s) {
        if (s == null || s.isEmpty()) return false;
        int dots = 0, digits = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (isAsciiOrBanglaDigit(c)) digits++;
            else if (c == '.' && i > 0 && i + 1 < s.length() && ++dots <= 1) continue;
            else return false;
        }
        return digits > 0;
    }

    private static String reformatDigits(String numStr, boolean banglaDigits) {
        StringBuilder sb = new StringBuilder(numStr.length());
        for (int i = 0; i < numStr.length(); i++) {
            char c = numStr.charAt(i);
            if (c >= '0' && c <= '9') sb.append(banglaDigits ? (char) ('\u09e6' + (c - '0')) : c);
            else if (isBengaliDigit(c)) sb.append(banglaDigits ? c : (char) ('0' + (c - '\u09e6')));
            else sb.append(c);
        }
        return sb.toString();
    }

    private static boolean isQuoteChar(char c) {
        return c == '\'' || c == '"' || c == '\u2018' || c == '\u2019' || c == '\u201c' || c == '\u201d';
    }

    private static int skipHorizWsBack(String text, int pos, int minBound) {
        while (pos > minBound && (text.charAt(pos - 1) == ' ' || text.charAt(pos - 1) == '\t')) pos--;
        return pos;
    }

    private static int skipHorizWsForward(String text, int pos, int maxBound) {
        while (pos < maxBound && (text.charAt(pos) == ' ' || text.charAt(pos) == '\t')) pos++;
        return pos;
    }

    private static String extractWord(String text, int pos, int dir) {
        if (dir < 0) {
            int end = skipHorizWsBack(text, pos, 0), j = end;
            while (j > 0 && isBengaliWordChar(text.charAt(j - 1))) j--;
            return end > j ? text.substring(j, end) : "";
        }
        int n = text.length(), start = skipHorizWsForward(text, pos, n), j = start;
        while (j < n && isBengaliWordChar(text.charAt(j))) j++;
        return j > start ? text.substring(start, j) : "";
    }

    private static boolean isOnlyHorizontalSpace(String s, int from, int to) {
        if (to <= from) return false;
        for (int i = from; i < to; i++) if (s.charAt(i) != ' ' && s.charAt(i) != '\t') return false;
        return true;
    }

    private static char digitChar(int d, boolean banglaDigits) {
        return (char) ((banglaDigits ? '\u09e6' : '0') + d);
    }

    private static String formatNumber(long value, boolean banglaDigits) {
        String ascii = Long.toString(value);
        return banglaDigits ? reformatDigits(ascii, true) : ascii;
    }

    private static String formatTwoDigit(int value, boolean banglaDigits) {
        return new String(new char[]{digitChar((value / 10) % 10, banglaDigits), digitChar(value % 10, banglaDigits)});
    }

    private static Map<String, Integer> intMap(Object... kv) {
        HashMap<String, Integer> m = new HashMap<>(kv.length);
        for (int i = 0; i + 1 < kv.length; i += 2) m.put((String) kv[i], (Integer) kv[i + 1]);
        return Collections.unmodifiableMap(m);
    }

    private static Map<String, Integer> buildSmallNumbers() {
        HashMap<String, Integer> m = new HashMap<>(160);
        String[] words = {
            null,
            "এক", "দুই", "তিন", "চার", "পাঁচ", "ছয়", "সাত", "আট", "নয়", "দশ",
            "এগারো", "বারো", "তেরো", "চৌদ্দ", "পনেরো", "ষোলো", "সতেরো", "আঠারো", "উনিশ", "বিশ",
            "একুশ", "বাইশ", "তেইশ", "চব্বিশ", "পঁচিশ", "ছাব্বিশ", "সাতাশ", "আটাশ", "ঊনত্রিশ", "ত্রিশ",
            "একত্রিশ", "বত্রিশ", "তেত্রিশ", "চৌত্রিশ", "পঁয়ত্রিশ", "ছত্রিশ", "সাঁইত্রিশ", "আটত্রিশ", "ঊনচল্লিশ", "চল্লিশ",
            "একচল্লিশ", "বিয়াল্লিশ", "তেতাল্লিশ", "চুয়াল্লিশ", "পঁয়তাল্লিশ", "ছেচল্লিশ", "সাতচল্লিশ", "আটচল্লিশ", "ঊনপঞ্চাশ", "পঞ্চাশ",
            "একান্ন", "বায়ান্ন", "তিপ্পান্ন", "চুয়ান্ন", "পঞ্চান্ন", "ছাপ্পান্ন", "সাতান্ন", "আটান্ন", "ঊনষাট", "ষাট",
            "একষট্টি", "বাষট্টি", "তেষট্টি", "চৌষট্টি", "পঁয়ষট্টি", "ছেষট্টি", "সাতষট্টি", "আটষট্টি", "ঊনসত্তর", "সত্তর",
            "একাত্তর", "বাহাত্তর", "তিয়াত্তর", "চুয়াত্তর", "পঁচাত্তর", "ছিয়াত্তর", "সাতাত্তর", "আটাত্তর", "ঊনআশি", "আশি",
            "একাশি", "বিরাশি", "তিরাশি", "চুরাশি", "পঁচাশি", "ছিয়াশি", "সাতাশি", "আটাশি", "ঊননব্বই", "নব্বই",
            "একানব্বই", "বিরানব্বই", "তিরানব্বই", "চুরানব্বই", "পঁচানব্বই", "ছিয়ানব্বই", "সাতানব্বই", "আটানব্বই", "নিরানব্বই"
        };
        for (int i = 1; i < words.length; i++) m.put(words[i], i);
        m.putAll(intMap(
                "এগার", 11, "বার", 12, "তের", 13, "পনের", 15, "ষোল", 16, "সতের", 17, "আঠার", 18, "কুড়ি", 20,
                "উনত্রিশ", 29, "উনচল্লিশ", 39, "উনপঞ্চাশ", 49, "উনষাট", 59, "উনসত্তর", 69, "উনআশি", 79, "উননব্বই", 89));
        return Collections.unmodifiableMap(m);
    }
}
