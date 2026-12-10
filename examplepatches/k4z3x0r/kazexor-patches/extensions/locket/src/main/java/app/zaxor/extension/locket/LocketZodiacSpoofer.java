/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketZodiacSpoofer.java
// Java / Android API 26+ / 12-Zodiac Star Sign Season Override MMDD Mapper

package app.zaxor.extension.locket;

/**
 * Maps all 12 Zodiac star signs onto their exact mid-season {@code month * 100 + day} integer
 * expected by Locket's native {@code getStarSignSeason(date)} lookup table, unlocking any of the
 * 12 seasonal Zodiac overlays year-round with official Locket gradients and artwork.
 */
@SuppressWarnings("unused")
public final class LocketZodiacSpoofer {

    public static final String SIGN_AUTO = "auto";

    public static final String[] ALL_SIGNS = {
            SIGN_AUTO,
            "aries", "taurus", "gemini", "cancer", "leo", "virgo",
            "libra", "scorpio", "sagittarius", "capricorn", "aquarius", "pisces",
    };

    private LocketZodiacSpoofer() {
    }

    /** Returns {@code month * 100 + day} (e.g. {@code 1025} for Scorpio), or {@code 0} for Auto. */
    public static int resolveMmddForSign(String rawSign) {
        if (rawSign == null) {
            return 0;
        }
        String s = rawSign.trim().toLowerCase(java.util.Locale.ROOT);
        switch (s) {
            case "aries": return 325;       // Mar 21 - Apr 19
            case "taurus": return 425;      // Apr 20 - May 20
            case "gemini": return 525;      // May 21 - Jun 20
            case "cancer": return 625;      // Jun 21 - Jul 22
            case "leo": return 725;         // Jul 23 - Aug 22
            case "virgo": return 825;       // Aug 23 - Sep 22
            case "libra": return 925;       // Sep 23 - Oct 22
            case "scorpio": return 1025;    // Oct 23 - Nov 21
            case "sagittarius": return 1125;// Nov 22 - Dec 21
            case "capricorn": return 1225;  // Dec 22 - Jan 19
            case "aquarius": return 125;    // Jan 20 - Feb 18
            case "pisces": return 225;      // Feb 19 - Mar 20
            default: return 0;
        }
    }

    public static String normalizeSign(String rawSign) {
        if (rawSign == null) {
            return SIGN_AUTO;
        }
        String s = rawSign.trim().toLowerCase(java.util.Locale.ROOT);
        for (String sign : ALL_SIGNS) {
            if (sign.equals(s)) {
                return sign;
            }
        }
        return SIGN_AUTO;
    }
}
