/*
 * Deterministic, conservative, zero-false-positive Bangla Inverse Text Normalization (ITN).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package com.akshaykadam.pixelboard.extension.rambler;

import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.*;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Deterministic, conservative ITN for spoken Bengali clock times, decimals, percentages, dates, currency, and digit runs. */
public final class GboardRamblerBanglaITN {
    @FunctionalInterface private interface MatchReplacer { String replace(Matcher m); }

    private static final Map<String, Integer>
            CLOCK_HOURS = packedIntMap("এক=1|দুই=2|তিন=3|চার=4|পাঁচ=5|ছয়=6|সাত=7|আট=8|নয়=9|দশ=10|এগারো=11|এগার=11|বারো=12|বার=12"),
            CLOCK_FIVE_MINUTES = packedIntMap("পাঁচ=5|দশ=10|পনেরো=15|পনের=15|বিশ=20|পঁচিশ=25|ত্রিশ=30|পঁয়ত্রিশ=35|চল্লিশ=40|পঁয়তাল্লিশ=45|পঞ্চাশ=50|পঞ্চান্ন=55"),
            FUSED_HUNDREDS = packedIntMap("একশো=100|একশ=100|দেড়শো=150|দেড়শ=150|দুইশো=200|দুইশ=200|দুশো=200|দুশ=200|আড়াইশো=250|আড়াইশ=250|তিনশো=300|তিনশ=300|চারশো=400|চারশ=400|পাঁচশো=500|পাঁচশ=500|ছয়শো=600|ছয়শ=600|সাতশো=700|সাতশ=700|আটশো=800|আটশ=800|নয়শো=900|নয়শ=900"),
            SPOKEN_DIGITS = packedIntMap("জিরো=0|শূন্য=0|শুন্য=0|ওয়ান=1|এক=1|টু=2|দুই=2|থ্রি=3|তিন=3|ফোর=4|চার=4|ফাইভ=5|পাঁচ=5|সিক্স=6|ছয়=6|সেভেন=7|সাত=7|এইট=8|আট=8|নাইন=9|নয়=9"),
            SMALL_NUMS = buildSmallNumbers();
    private static final Map<String, String> DATE_ORDINALS = Collections.unmodifiableMap(packedMap(
            "পহেলা=1:লা|দোসরা=2:রা|তেসরা=3:রা|চৌঠা=4:ঠা|পাঁচই=5:ই|ছয়ই=6:ই|সাতই=7:ই|আটই=8:ই|নয়ই=9:ই|দশই=10:ই|এগারোই=11:ই|এগারই=11:ই|বারোই=12:ই|বারই=12:ই|তেরোই=13:ই|তেরই=13:ই|চৌদ্দই=14:ই|পনেরোই=15:ই|পনেরই=15:ই|ষোলই=16:ই|ষোলোই=16:ই|"
            + "সতেরোই=17:ই|সতেরই=17:ই|আঠারোই=18:ই|আঠারই=18:ই|উনিশে=19:শে|বিশে=20:শে|একুশে=21:শে|বাইশে=22:শে|তেইশে=23:শে|চব্বিশে=24:শে|পঁচিশে=25:শে|ছাব্বিশে=26:শে|সাতাশে=27:শে|আটাশে=28:শে|ঊনত্রিশে=29:শে|উনত্রিশে=29:শে|ত্রিশে=30:শে|তিরিশে=30:শে|একত্রিশে=31:শে"));
    private static final Set<String>
            SCALE_WORDS = Collections.unmodifiableSet(packedSet("শো|শত|শ|হাজার|লাখ|লক্ষ|কোটি")),
            BARE_CLOCK_FOLLOWERS = Collections.unmodifiableSet(packedSet("বাজে|বাজবে|বাজছে|বেজেছে|নাগাদ|থেকে|পর্যন্ত|অবধি|পিএম|এএম|রাত|দুপুর")),
            TIME_OF_DAY_PREFIXES = Collections.unmodifiableSet(packedSet("সকাল|সকালে|দুপুর|দুপুরে|বিকাল|বিকালে|বিকেল|বিকেলে|সন্ধ্যা|সন্ধ্যায়|রাত|রাতে|ভোর|ভোরে|বেলা")),
            GREGORIAN_MONTHS = Collections.unmodifiableSet(packedSet("জানুয়ারি|জানুয়ারী|ফেব্রুয়ারি|ফেব্রুয়ারী|মার্চ|এপ্রিল|মে|জুন|জুলাই|আগস্ট|সেপ্টেম্বর|অক্টোবর|নভেম্বর|ডিসেম্বর"));

    private static final Pattern
            FRACTIONAL_CLOCK_PATTERN = Pattern.compile("(?<![\\u0980-\\u09FF])(সাড়ে|সোয়া|পৌনে)[ \\t]+([^\\s,।.?!;:]+?)[ \\t]?(টা(?:য়|র|ও|ই|কে|তে)?)(?![\\u0980-\\u09FF])"),
            DER_ARAI_CLOCK_PATTERN = Pattern.compile("(?<![\\u0980-\\u09FF])(দেড়|আড়াই)(টা(?:য়|র)?)(?![\\u0980-\\u09FF])"),
            HOUR_MINUTE_CLOCK_PATTERN = Pattern.compile("(?<![\\u0980-\\u09FF])(এক|দুই|তিন|চার|পাঁচ|ছয়|সাত|আট|নয়|দশ|এগারো|এগার|বারো|বার)টা[ \\t]+([\\u0980-\\u09FF]+)(?:[ \\t]+(মিনিট(?:ে|ের)?))?(?![\\u0980-\\u09FF])"),
            EXPLICIT_CLOCK_VERB_PATTERN = Pattern.compile("(?<![\\u0980-\\u09FF])(এক|দুই|তিন|চার|পাঁচ|ছয়|সাত|আট|নয়|দশ|এগারো|এগার|বারো|বার)(টা)[ \\t]+(বাজে|বাজবে|বাজছে|বেজেছে|পিএম|এএম)(?![\\u0980-\\u09FF])"),
            DECIMAL_WORD_PATTERN = Pattern.compile("(?<![\\u0980-\\u09FF])দশমিক(?![\\u0980-\\u09FF])"),
            PERCENT_WORD_PATTERN = Pattern.compile("(?<![\\u0980-\\u09FF])(পার্সেন্ট|পারসেন্ট|শতাংশ)(?![\\u0980-\\u09FF])"),
            DATE_ORDINAL_MONTH_PATTERN = Pattern.compile("(?<![\\u0980-\\u09FF])([\\u0980-\\u09FF]+)[ \\t]+(জানুয়ারি|জানুয়ারী|ফেব্রুয়ারি|ফেব্রুয়ারী|মার্চ|এপ্রিল|মে|জুন|জুলাই|আগস্ট|সেপ্টেম্বর|অক্টোবর|নভেম্বর|ডিসেম্বর|বৈশাখ|জ্যৈষ্ঠ|আষাঢ়|শ্রাবণ|ভাদ্র|আশ্বিন|কার্তিক|অগ্রহায়ণ|পৌষ|মাঘ|ফাল্গুন|চৈত্র)(?![\\u0980-\\u09FF])"),
            TAKA_WORD_PATTERN = Pattern.compile("(?<![\\u0980-\\u09FF])টাকা(?:র|ও|ই)?(?![\\u0980-\\u09FF])"),
            SPOKEN_YEAR_2000_PATTERN = Pattern.compile("(?<![\\u0980-\\u09FF])(?:দুই|দু)[ \\t]+হাজার(?:[ \\t]+([\\u0980-\\u09FF]+))?[ \\t]+(সাল(?:েও|ের|টা|টি|কে|ে)?)(?![\\u0980-\\u09FF])"),
            SPOKEN_YEAR_CENTURY_PATTERN = Pattern.compile("(?<![\\u0980-\\u09FF])(উনিশ|আঠারো|আঠার)[ \\t]*(?:শো|শত|শ)[ \\t]+([\\u0980-\\u09FF]+)[ \\t]+(সাল(?:েও|ের|টা|টি|কে|ে)?)(?![\\u0980-\\u09FF])"),
            DIGIT_RUN_TRIGGER = Pattern.compile("(?:জিরো|শূন্য|শুন্য|ওয়ান|টু|থ্রি|ফোর|ফাইভ|সিক্স|সেভেন|এইট|নাইন|এক|দুই|তিন|চার|পাঁচ|ছয়|সাত|আট|নয়|ডাবল|ট্রিপল)");

    private GboardRamblerBanglaITN() {}
    public static String normalize(String text) { return normalize(text, true); }
    public static String normalize(String text, boolean bd) {
        if (text == null || text.isEmpty() || !containsBengali(text)) return text;
        String out = text;
        if (out.contains("সাড়ে") || out.contains("সোয়া") || out.contains("পৌনে") || out.contains("দেড়টা") || out.contains("আড়াইটা") || out.contains("টা ") || out.contains("টা\t")) out = normalizeClockTimes(out, bd);
        if (out.contains("দশমিক")) out = normalizeDecimals(out, bd);
        if (out.contains("পার্সেন্ট") || out.contains("পারসেন্ট") || out.contains("শতাংশ")) out = normalizePercentages(out, bd);
        if (out.indexOf(' ') >= 0 || out.indexOf('\t') >= 0) out = normalizeCalendarDates(out, bd);
        if (out.contains("টাকা")) out = normalizeCurrency(out, bd);
        if (out.contains("সাল")) out = normalizeSpokenYears(out, bd);
        if (DIGIT_RUN_TRIGGER.matcher(out).find()) out = normalizeSpokenDigitRuns(out, bd);
        return out;
    }

    private static String normalizeSpokenYears(String text, boolean bd) {
        String out = replaceMatches(text, SPOKEN_YEAR_2000_PATTERN, m -> {
            String tail = m.group(1);
            int year = 2000;
            if (tail != null) {
                Integer v = SMALL_NUMS.get(tail);
                if (v == null || v < 1 || v > 99) return null;
                year += v;
            }
            return formatNumber(year, bd) + ' ' + m.group(2);
        });
        return replaceMatches(out, SPOKEN_YEAR_CENTURY_PATTERN, m -> {
            Integer v = SMALL_NUMS.get(m.group(2));
            if (v == null || v < 1 || v > 99) return null;
            int base = "উনিশ".equals(m.group(1)) ? 1900 : 1800;
            return formatNumber(base + v, bd) + ' ' + m.group(3);
        });
    }

    private static String replaceMatches(String text, Pattern pattern, MatchReplacer replacer) {
        Matcher m = pattern.matcher(text); StringBuilder sb = null; int last = 0;
        while (m.find()) {
            if (m.start() < last || isInsideProtectedSpan(text, m.start(), m.end())) continue;
            String repl = replacer.replace(m); if (repl == null) continue;
            if (sb == null) sb = new StringBuilder(text.length()); sb.append(text, last, m.start()).append(repl); last = m.end();
        }
        return sb == null ? text : sb.append(text, last, text.length()).toString();
    }

    private static String normalizeClockTimes(String text, boolean bd) {
        String out = text;
        if (out.contains("সাড়ে") || out.contains("সোয়া") || out.contains("পৌনে")) out = replaceMatches(out, FRACTIONAL_CLOCK_PATTERN, m -> {
            Integer hour = parseClockHour(m.group(2)); if (hour == null) return null;
            String f = m.group(1); int h = hour, min = "সাড়ে".equals(f) ? 30 : ("সোয়া".equals(f) ? 15 : 45);
            if (min == 45) h = (h == 1) ? 12 : (h - 1); return formatNumber(h, bd) + ':' + formatTwoDigit(min, bd) + m.group(3);
        });
        if (out.contains("দেড়টা") || out.contains("আড়াইটা")) {
            final String cur = out;
            out = replaceMatches(out, DER_ARAI_CLOCK_PATTERN, m -> {
                String suf = m.group(2);
                return ("টা".equals(suf) && !BARE_CLOCK_FOLLOWERS.contains(extractWord(cur, m.end(), 1))) ? null : formatNumber("দেড়".equals(m.group(1)) ? 1 : 2, bd) + ':' + formatTwoDigit(30, bd) + suf;
            });
        }
        if (out.contains("টা ") || out.contains("টা\t")) {
            final String cur = out;
            out = replaceMatches(out, HOUR_MINUTE_CLOCK_PATTERN, m -> {
                Integer hour = CLOCK_HOURS.get(m.group(1)); if (hour == null) return null;
                String minWord = m.group(2), minUnit = m.group(3); Integer min = minUnit != null ? SMALL_NUMS.get(minWord) : CLOCK_FIVE_MINUTES.get(minWord);
                if (min == null || (minUnit != null && (min < 1 || min > 59)) || (hour == 1 && !TIME_OF_DAY_PREFIXES.contains(extractWord(cur, m.start(), -1)))) return null;
                String base = formatNumber(hour, bd) + ':' + formatTwoDigit(min, bd); return (minUnit != null && !"মিনিট".equals(minUnit)) ? (base + ' ' + minUnit) : base;
            });
            if (out.contains("টা ") || out.contains("টা\t")) out = replaceMatches(out, EXPLICIT_CLOCK_VERB_PATTERN, m -> {
                Integer hour = CLOCK_HOURS.get(m.group(1)); String marker = m.group(3);
                return (hour == null || (hour == 1 && "বাজে".equals(marker))) ? null : formatNumber(hour, bd) + "টা " + marker;
            });
        }
        return out;
    }

    private static String normalizeDecimals(String text, boolean bd) {
        Matcher m = DECIMAL_WORD_PATTERN.matcher(text); StringBuilder sb = null; int lastCopied = 0, n = text.length();
        while (m.find()) {
            int kwStart = m.start(), kwEnd = m.end(); if (kwStart < lastCopied || isInsideProtectedSpan(text, kwStart, kwEnd)) continue;
            int leftSpace = skipHorizWs(text, kwStart, lastCopied, -1); if (leftSpace == kwStart || leftSpace <= lastCopied) continue;
            int intStart = leftSpace; while (intStart > lastCopied && isBengaliWordOrDigitChar(text.charAt(intStart - 1))) intStart--;
            if (intStart == leftSpace || isInsideProtectedSpan(text, intStart, kwEnd) || (intStart > 0 && isBadNumericLeftBoundary(text.charAt(intStart - 1)))) continue;
            Long intVal = parseDecimalIntegerPart(text.substring(intStart, leftSpace)); if (intVal == null) continue;
            int pos = skipHorizWs(text, kwEnd, n, 1); if (pos == kwEnd || pos >= n) continue;
            int tok1Start = pos; while (pos < n && isBengaliWordOrDigitChar(text.charAt(pos))) pos++;
            if (pos == tok1Start || (pos < n && isBadNumericRightBoundary(text, pos))) continue;
            String fracTok1 = text.substring(tok1Start, pos), fracDigits = null; int spanEnd = pos;
            if (isAllAsciiOrBanglaDigits(fracTok1)) fracDigits = reformatDigits(fracTok1, bd);
            else {
                Integer d1 = parseZeroOrSpokenDigit(fracTok1);
                if (d1 != null) {
                    StringBuilder fd = new StringBuilder(4).append(digitChar(d1, bd)); int cur = pos;
                    for (int k = 1; k < 4; k++) {
                        int sp = cur; cur = skipHorizWs(text, cur, n, 1); if (cur == sp || cur >= n || !isBengaliWordChar(text.charAt(cur))) break;
                        int ne = cur; while (ne < n && isBengaliWordChar(text.charAt(ne))) ne++; if (ne < n && isBadNumericRightBoundary(text, ne)) break;
                        Integer dk = parseZeroOrSpokenDigit(text.substring(cur, ne)); if (dk == null) break;
                        fd.append(digitChar(dk, bd)); spanEnd = cur = ne;
                    }
                    fracDigits = fd.toString();
                } else { Integer num2 = SMALL_NUMS.get(fracTok1); if (num2 != null && num2 >= 10 && num2 <= 99) fracDigits = formatNumber(num2, bd); }
            }
            if (fracDigits == null || isInsideProtectedSpan(text, intStart, spanEnd) || "দশমিক".equals(extractWord(text, spanEnd, 1))) continue;
            if (sb == null) sb = new StringBuilder(n); sb.append(text, lastCopied, intStart).append(formatNumber(intVal, bd)).append('.').append(fracDigits); lastCopied = spanEnd;
        }
        return sb == null ? text : sb.append(text, lastCopied, n).toString();
    }

    private static String normalizePercentages(String text, boolean bd) {
        Matcher m = PERCENT_WORD_PATTERN.matcher(text); StringBuilder sb = null; int lastCopied = 0, n = text.length();
        while (m.find()) {
            int kwStart = m.start(), kwEnd = m.end(); if (kwStart < lastCopied || isInsideProtectedSpan(text, kwStart, kwEnd)) continue;
            boolean isShatangsho = "শতাংশ".equals(m.group(1));
            int tokEnd = skipHorizWs(text, kwStart, lastCopied, -1); if (tokEnd == kwStart || tokEnd <= lastCopied) continue;
            int tokStart = tokEnd; while (tokStart > lastCopied && (isBengaliWordOrDigitChar(text.charAt(tokStart - 1)) || text.charAt(tokStart - 1) == '.')) tokStart--;
            if (tokStart == tokEnd) continue;
            String tok = text.substring(tokStart, tokEnd), formattedNum = null; int spanStart = tokStart;
            if (isNumericOrDecimalToken(tok)) formattedNum = reformatDigits(tok, bd);
            else {
                String prevWord = extractWord(text, tokStart, -1);
                if (("শত".equals(tok) || "শো".equals(tok) || "শ".equals(tok)) && SMALL_NUMS.containsKey(prevWord)) {
                    int prevStart = skipHorizWs(text, tokStart, lastCopied, -1) - prevWord.length(); Integer mult = SMALL_NUMS.get(prevWord);
                    if (prevStart >= lastCopied && mult != null && mult >= 1 && mult <= 9) { spanStart = prevStart; formattedNum = formatNumber(mult * 100L, bd); }
                } else if (FUSED_HUNDREDS.containsKey(tok)) { if (!isApproximatePrefix(prevWord, tok)) formattedNum = formatNumber(FUSED_HUNDREDS.get(tok), bd); }
                else if (!isShatangsho) {
                    Integer small = SMALL_NUMS.get(tok);
                    if (small != null) {
                        Integer pf = FUSED_HUNDREDS.get(prevWord);
                        if (pf != null && pf % 100 == 0) { int ps = skipHorizWs(text, tokStart, lastCopied, -1) - prevWord.length(); if (ps >= lastCopied) { spanStart = ps; formattedNum = formatNumber(pf + small, bd); } }
                        else if (!isApproximatePrefix(prevWord, tok)) formattedNum = formatNumber(small, bd);
                    } else if (isZeroWord(tok)) formattedNum = formatNumber(0L, bd);
                }
            }
            if (formattedNum == null || isInsideProtectedSpan(text, spanStart, kwEnd) || (spanStart > 0 && isBadNumericLeftBoundary(text.charAt(spanStart - 1)))) continue;
            if (sb == null) sb = new StringBuilder(n); sb.append(text, lastCopied, spanStart).append(formattedNum).append('%'); lastCopied = kwEnd;
        }
        return sb == null ? text : sb.append(text, lastCopied, n).toString();
    }

    private static String normalizeCalendarDates(String text, boolean bd) {
        return replaceMatches(text, DATE_ORDINAL_MONTH_PATTERN, m -> {
            if (m.start() > 0 && isQuoteChar(text.charAt(m.start() - 1))) return null;
            String ord = m.group(1), mon = m.group(2); if ("পহেলা".equals(ord) && !GREGORIAN_MONTHS.contains(mon)) return null;
            String enc = DATE_ORDINALS.get(ord); int sep = enc == null ? -1 : enc.indexOf(':');
            return sep <= 0 ? null : reformatDigits(enc.substring(0, sep), bd) + enc.substring(sep + 1) + ' ' + mon;
        });
    }

    private static boolean isBadNumericLeftBoundary(char c) { return c == '.' || isAsciiLatin(c) || (c >= '0' && c <= '9'); }
    private static boolean isBadNumericRightBoundary(String text, int pos) { char c = text.charAt(pos); return isAsciiLatin(c) || (c >= '0' && c <= '9') || (c == '.' && pos + 1 < text.length() && isAsciiOrBanglaDigit(text.charAt(pos + 1))); }
    private static Integer parseClockHour(String tok) {
        if (tok == null || tok.isEmpty()) return null; Integer m = CLOCK_HOURS.get(tok); if (m != null) return m;
        if (tok.length() > 2 || !isAllAsciiOrBanglaDigits(tok)) return null; int v = (int) parseDigitsLong(tok); return (v >= 1 && v <= 12) ? v : null;
    }

    private static String normalizeCurrency(String text, boolean bd) {
        Matcher m = TAKA_WORD_PATTERN.matcher(text); StringBuilder sb = null; String[] words = new String[6]; int[] starts = new int[6]; int lastCopied = 0;
        while (m.find()) {
            int takaStart = m.start(), count = collectPrecedingTokens(text, takaStart, lastCopied, words, starts); if (count == 0) continue;
            int matchStart = -1; long matchAmount = -1L;
            for (int si = 0; si < count; si++) {
                String w = words[si];
                if ((si > 0 && isApproximatePrefix(words[si - 1], w)) || (si == count - 1 && ("একশো".equals(w) || "একশ".equals(w)))
                        || (si == count - 2 && "এক".equals(w) && ("শো".equals(words[si + 1]) || "শত".equals(words[si + 1])))
                        || (si > 0 && words[si - 1].equals(w) && SCALE_WORDS.contains(w))
                        || (si == 0 && starts[0] > 0 && isApproximatePrefix(extractWord(text, starts[0], -1), w))) continue;
                long val = parseScaleCurrencySpan(words, si, count); if (val > 0L) { matchStart = starts[si]; matchAmount = val; break; }
            }
            if (matchAmount <= 0L || isInsideProtectedSpan(text, matchStart, m.end())) continue;
            if (sb == null) sb = new StringBuilder(text.length()); sb.append(text, lastCopied, matchStart).append(formatNumber(matchAmount, bd)).append(' ').append(text, takaStart, m.end()); lastCopied = m.end();
        }
        return sb == null ? text : sb.append(text, lastCopied, text.length()).toString();
    }

    private static int collectPrecedingTokens(String text, int takaStart, int minBound, String[] words, int[] starts) {
        int count = 0, pos = takaStart;
        while (count < words.length && pos > minBound) {
            int sp = pos; pos = skipHorizWs(text, pos, minBound, -1); if (pos == sp || pos <= minBound || !isBengaliWordChar(text.charAt(pos - 1))) break;
            int tokEnd = pos; while (pos > minBound && isBengaliWordChar(text.charAt(pos - 1))) pos--; if (pos > minBound && isHyphen(text.charAt(pos - 1))) break;
            words[count] = text.substring(pos, tokEnd); starts[count++] = pos;
        }
        for (int l = 0, r = count - 1; l < r; l++, r--) { String sw = words[l]; words[l] = words[r]; words[r] = sw; int ss = starts[l]; starts[l] = starts[r]; starts[r] = ss; }
        return count;
    }

    private static boolean isApproximatePrefix(String prev, String first) {
        if (prev == null || prev.isEmpty() || first == null || first.isEmpty()) return false;
        boolean pOk = SMALL_NUMS.containsKey(prev) || FUSED_HUNDREDS.containsKey(prev) || SCALE_WORDS.contains(prev) || "দু".equals(prev) || "দেড়".equals(prev) || "আড়াই".equals(prev);
        return pOk && (SMALL_NUMS.containsKey(first) || FUSED_HUNDREDS.containsKey(first) || "দেড়".equals(first) || "আড়াই".equals(first));
    }

    private static long parseScaleCurrencySpan(String[] words, int start, int end) {
        int i = start; long total = 0L, maxScale = Long.MAX_VALUE; boolean sawScale = false;
        while (i < end) {
            String w = words[i];
            if ("দেড়".equals(w) || "আড়াই".equals(w)) {
                if (i + 1 >= end) return -1L; long us = parseScaleWord(words[i + 1]); if (us < 1000L || us >= maxScale) return -1L;
                total += ("দেড়".equals(w) ? 1L : 2L) * us + (us / 2L); maxScale = us / 10L; sawScale = true; i += 2; continue;
            }
            if ("সাড়ে".equals(w) || "সোয়া".equals(w) || "পৌনে".equals(w)) {
                if (i + 1 >= end) return -1L; String nx = words[i + 1]; Integer fusedH = FUSED_HUNDREDS.get(nx);
                if (fusedH != null && fusedH >= 100 && 100L < maxScale) {
                    if (fusedH == 150 || fusedH == 250 || ("পৌনে".equals(w) && fusedH < 200)) return -1L;
                    total += fusedH + ("সাড়ে".equals(w) ? 50L : ("সোয়া".equals(w) ? 25L : -25L)); maxScale = 1L; sawScale = true; i += 2; continue;
                }
                Integer mult = SMALL_NUMS.get(nx); if (mult == null || i + 2 >= end) return -1L;
                long us = parseScaleWord(words[i + 2]); if (us < 100L || us >= maxScale || ("পৌনে".equals(w) && mult < 2)) return -1L;
                long base = mult * us; total += "সাড়ে".equals(w) ? (base + us / 2L) : ("সোয়া".equals(w) ? (base + us / 4L) : (base - us / 4L));
                maxScale = 1L; sawScale = true; i += 3; continue;
            }
            Integer fusedH = FUSED_HUNDREDS.get(w);
            if (fusedH != null) { if (100L >= maxScale) return -1L; total += fusedH; maxScale = (fusedH % 100 != 0) ? 1L : 100L; sawScale = true; i++; continue; }
            Integer num = SMALL_NUMS.get(w);
            if (num != null) {
                long us = i + 1 < end ? parseScaleWord(words[i + 1]) : -1L;
                if (us > 0L) { if (us >= maxScale || (us == 100L && num > 9)) return -1L; total += num * us; maxScale = us; sawScale = true; i += 2; continue; }
                if (!sawScale || 1L >= maxScale) return -1L; total += num; maxScale = 1L; i++; continue;
            }
            return -1L;
        }
        return sawScale ? total : -1L;
    }

    private static long parseScaleWord(String w) {
        return ("শো".equals(w) || "শত".equals(w) || "শ".equals(w)) ? 100L : "হাজার".equals(w) ? 1_000L : ("লাখ".equals(w) || "লক্ষ".equals(w)) ? 100_000L : "কোটি".equals(w) ? 10_000_000L : -1L;
    }

    private static String normalizeSpokenDigitRuns(String text, boolean bd) {
        int n = text.length(), cap = 16, wn = 0; String[] words = new String[cap]; int[] starts = new int[cap], ends = new int[cap];
        for (int idx = 0; idx < n; ) {
            if (isBengaliWordChar(text.charAt(idx))) {
                int end = idx + 1; while (end < n && isBengaliWordChar(text.charAt(end))) end++;
                if (wn == cap) { cap <<= 1; words = Arrays.copyOf(words, cap); starts = Arrays.copyOf(starts, cap); ends = Arrays.copyOf(ends, cap); }
                words[wn] = text.substring(idx, end); starts[wn] = idx; ends[wn++] = end; idx = end;
            } else idx++;
        }
        if (wn < 3) return text;
        StringBuilder sb = null; int lastCopied = 0;
        for (int i = 0; i < wn; ) {
            String first = words[i];
            if (!(SPOKEN_DIGITS.containsKey(first) || "ডাবল".equals(first) || "ট্রিপল".equals(first)) || (starts[i] > 0 && isHyphen(text.charAt(starts[i] - 1)))) { i++; continue; }
            StringBuilder digits = new StringBuilder(16); int j = i, validEnd = -1;
            while (j < wn) {
                if (j > i && !isOnlyHorizontalSpace(text, ends[j - 1], starts[j])) break; String tok = words[j];
                if (("ডাবল".equals(tok) || "ট্রিপল".equals(tok)) && j + 1 < wn && isOnlyHorizontalSpace(text, ends[j], starts[j + 1])) {
                    Integer nd = SPOKEN_DIGITS.get(words[j + 1]); if (nd == null) break; char dc = digitChar(nd, bd);
                    for (int r = 0, rep = "ডাবল".equals(tok) ? 2 : 3; r < rep; r++) digits.append(dc);
                    validEnd = j + 1; j += 2; continue;
                }
                Integer dig = SPOKEN_DIGITS.get(tok); if (dig == null) break; digits.append(digitChar(dig, bd)); validEnd = j++;
            }
            if (validEnd >= i && digits.length() >= 5) {
                int spanStart = starts[i], spanEnd = ends[validEnd];
                boolean blocked = isInsideProtectedSpan(text, spanStart, spanEnd) || (validEnd + 1 < wn && isOnlyHorizontalSpace(text, spanEnd, starts[validEnd + 1]) && SCALE_WORDS.contains(words[validEnd + 1]));
                if (!blocked) { if (sb == null) sb = new StringBuilder(n); sb.append(text, lastCopied, spanStart).append(digits); lastCopied = spanEnd; i = validEnd + 1; continue; }
            }
            i = validEnd >= i ? (validEnd + 1) : (i + 1);
        }
        return sb == null ? text : sb.append(text, lastCopied, n).toString();
    }

    private static boolean isInsideProtectedSpan(String text, int start, int end) {
        int n = text.length();
        if (start > 0) { char p = text.charAt(start - 1); if (isHyphen(p) || p == '/' || p == '@' || p == '#' || p == '_') return true; }
        if (end < n) { char nx = text.charAt(end); if (isHyphen(nx) || nx == '/' || nx == '@' || nx == '_') return true; }
        int wsLeft = start, wsRight = end;
        while (wsLeft > 0 && !Character.isWhitespace(text.charAt(wsLeft - 1))) wsLeft--;
        while (wsRight < n && !Character.isWhitespace(text.charAt(wsRight))) wsRight++;
        for (int i = wsLeft; i < wsRight; i++) { char c = text.charAt(i); if (c == '/' || c == '@' || c == '#' || c == '_') return true; }
        return false;
    }

    private static boolean isZeroWord(String tok) { return "শূন্য".equals(tok) || "শুন্য".equals(tok) || "শূণ্য".equals(tok) || "জিরো".equals(tok); }
    private static Long parseDecimalIntegerPart(String tok) {
        if (tok == null || tok.isEmpty()) return null; if (isZeroWord(tok)) return 0L;
        Integer v = SMALL_NUMS.get(tok); if (v != null) return v.longValue(); if ((v = FUSED_HUNDREDS.get(tok)) != null) return v.longValue();
        return (isAllAsciiOrBanglaDigits(tok) && tok.length() <= 6) ? parseDigitsLong(tok) : null;
    }
    private static long parseDigitsLong(String tok) { long v = 0L; for (int i = 0, n = tok.length(); i < n; i++) { char c = tok.charAt(i); v = v * 10L + ((c >= '0' && c <= '9') ? (c - '0') : (c - '\u09e6')); } return v; }
    private static Integer parseZeroOrSpokenDigit(String tok) { return "শূণ্য".equals(tok) ? Integer.valueOf(0) : SPOKEN_DIGITS.get(tok); }
    private static boolean isBengaliWordOrDigitChar(char c) { return isBengaliWordChar(c) || isAsciiOrBanglaDigit(c); }
    private static boolean isAsciiOrBanglaDigit(char c) { return (c >= '0' && c <= '9') || isBengaliDigit(c); }
    private static boolean isAllAsciiOrBanglaDigits(String s) { if (s == null || s.isEmpty()) return false; for (int i = 0, n = s.length(); i < n; i++) if (!isAsciiOrBanglaDigit(s.charAt(i))) return false; return true; }
    private static boolean isNumericOrDecimalToken(String s) {
        if (s == null || s.isEmpty()) return false; int dots = 0, digits = 0;
        for (int i = 0, n = s.length(); i < n; i++) { char c = s.charAt(i); if (isAsciiOrBanglaDigit(c)) digits++; else if (c == '.' && i > 0 && i + 1 < n && ++dots <= 1) continue; else return false; }
        return digits > 0;
    }
    private static String reformatDigits(String numStr, boolean bd) {
        int n = numStr.length(), first = -1;
        for (int i = 0; i < n; i++) { char c = numStr.charAt(i); if ((bd && c >= '0' && c <= '9') || (!bd && isBengaliDigit(c))) { first = i; break; } }
        if (first < 0) return numStr; char[] out = numStr.toCharArray();
        for (int i = first; i < n; i++) { char c = out[i]; if (bd && c >= '0' && c <= '9') out[i] = (char) ('\u09e6' + (c - '0')); else if (!bd && isBengaliDigit(c)) out[i] = (char) ('0' + (c - '\u09e6')); }
        return new String(out);
    }
    private static boolean isQuoteChar(char c) { return c == '\'' || c == '"' || c == '\u2018' || c == '\u2019' || c == '\u201c' || c == '\u201d'; }
    private static int skipHorizWs(String text, int pos, int bound, int step) {
        if (step < 0) { while (pos > bound && (text.charAt(pos - 1) == ' ' || text.charAt(pos - 1) == '\t')) pos--; }
        else { while (pos < bound && (text.charAt(pos) == ' ' || text.charAt(pos) == '\t')) pos++; }
        return pos;
    }
    private static String extractWord(String text, int pos, int dir) {
        if (dir < 0) { int end = skipHorizWs(text, pos, 0, -1), j = end; while (j > 0 && isBengaliWordChar(text.charAt(j - 1))) j--; return end > j ? text.substring(j, end) : ""; }
        int n = text.length(), start = skipHorizWs(text, pos, n, 1), j = start; while (j < n && isBengaliWordChar(text.charAt(j))) j++; return j > start ? text.substring(start, j) : "";
    }
    private static boolean isOnlyHorizontalSpace(String s, int from, int to) { if (to <= from) return false; for (int i = from; i < to; i++) if (s.charAt(i) != ' ' && s.charAt(i) != '\t') return false; return true; }
    private static char digitChar(int d, boolean bd) { return (char) ((bd ? '\u09e6' : '0') + d); }
    private static String formatNumber(long value, boolean bd) { String ascii = Long.toString(value); if (!bd) return ascii; char[] c = ascii.toCharArray(); for (int i = 0; i < c.length; i++) if (c[i] >= '0' && c[i] <= '9') c[i] = (char) ('\u09e6' + (c[i] - '0')); return new String(c); }
    private static String formatTwoDigit(int v, boolean bd) { return new String(new char[]{digitChar((v / 10) % 10, bd), digitChar(v % 10, bd)}); }

    private static Map<String, Integer> buildSmallNumbers() {
        HashMap<String, Integer> m = new HashMap<>(packedIntMap("এগার=11|বার=12|তের=13|পনের=15|ষোল=16|সতের=17|আঠার=18|কুড়ি=20|উনত্রিশ=29|উনচল্লিশ=39|উনপঞ্চাশ=49|উনষাট=59|উনসত্তর=69|উনআশি=79|উননব্বই=89"));
        String seq = "এক|দুই|তিন|চার|পাঁচ|ছয়|সাত|আট|নয়|দশ|এগারো|বারো|তেরো|চৌদ্দ|পনেরো|ষোলো|সতেরো|আঠারো|উনিশ|বিশ|একুশ|বাইশ|তেইশ|চব্বিশ|পঁচিশ|ছাব্বিশ|সাতাশ|আটাশ|ঊনত্রিশ|ত্রিশ|একত্রিশ|বত্রিশ|তেত্রিশ|চৌত্রিশ|পঁয়ত্রিশ|ছত্রিশ|সাঁইত্রিশ|আটত্রিশ|ঊনচল্লিশ|চল্লিশ|একচল্লিশ|বিয়াল্লিশ|তেতাল্লিশ|চুয়াল্লিশ|পঁয়তাল্লিশ|ছেচল্লিশ|সাতচল্লিশ|আটচল্লিশ|ঊনপঞ্চাশ|পঞ্চাশ|"
                + "একান্ন|বায়ান্ন|তিপ্পান্ন|চুয়ান্ন|পঞ্চান্ন|ছাপ্পান্ন|সাতান্ন|আটান্ন|ঊনষাট|ষাট|একষট্টি|বাষট্টি|তেষট্টি|চৌষট্টি|পঁয়ষট্টি|ছেষট্টি|সাতষট্টি|আটষট্টি|ঊনসত্তর|সত্তর|একাত্তর|বাহাত্তর|তিয়াত্তর|চুয়াত্তর|পঁচাত্তর|ছিয়াত্তর|সাতাত্তর|আটাত্তর|ঊনআশি|আশি|একাশি|বিরাশি|তিরাশি|চুরাশি|পঁচাশি|ছিয়াশি|সাতাশি|আটাশি|ঊননব্বই|নব্বই|একানব্বই|বিরানব্বই|তিরানব্বই|চুরানব্বই|পঁচানব্বই|ছিয়ানব্বই|সাতানব্বই|আটানব্বই|নিরানব্বই";
        int idx = 1; for (int pos = 0, n = seq.length(); pos < n; ) { int bar = seq.indexOf('|', pos); if (bar < 0) bar = n; m.put(seq.substring(pos, bar), idx++); pos = bar + 1; }
        return Collections.unmodifiableMap(m);
    }
}
