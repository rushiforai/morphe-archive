/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.update;

/**
 * A semantic version such as {@code 1.9.0} or {@code 1.9.0-dev.3}, ordered by semver precedence:
 * {@code 1.9.0-dev.3 < 1.9.0-dev.4 < 1.9.0}. Build metadata ({@code +...}) is ignored.
 */
final class Version implements Comparable<Version> {
    private final int[] core;
    /** Dot-separated prerelease identifiers; empty for a release. */
    private final String[] prerelease;

    private Version(int[] core, String[] prerelease) {
        this.core = core;
        this.prerelease = prerelease;
    }

    /** Parses {@code value} (a leading {@code v} is allowed); null when it is not a version. */
    static Version parse(String value) {
        if (value == null) return null;
        String text = value.trim();
        if (text.startsWith("v") || text.startsWith("V")) text = text.substring(1);
        int plus = text.indexOf('+');
        if (plus >= 0) text = text.substring(0, plus);
        int dash = text.indexOf('-');
        String main = dash >= 0 ? text.substring(0, dash) : text;
        String pre = dash >= 0 ? text.substring(dash + 1) : "";
        String[] parts = main.split("\\.", -1);
        if (parts.length != 3) return null;
        int[] core = new int[3];
        for (int index = 0; index < 3; index++) {
            if (!isNumber(parts[index])) return null;
            try {
                core[index] = Integer.parseInt(parts[index]);
            } catch (NumberFormatException tooLarge) {
                return null;
            }
        }
        String[] identifiers = new String[0];
        if (dash >= 0) {
            identifiers = pre.split("\\.", -1);
            for (String identifier : identifiers) {
                if (identifier.isEmpty() || !identifier.matches("[0-9A-Za-z-]+")) return null;
            }
        }
        return new Version(core, identifiers);
    }

    /** True for a prerelease such as {@code 1.9.0-dev.3}. */
    boolean isPrerelease() {
        return prerelease.length > 0;
    }

    @Override
    public int compareTo(Version other) {
        for (int index = 0; index < 3; index++) {
            int result = Integer.compare(core[index], other.core[index]);
            if (result != 0) return result;
        }
        // A release outranks any of its prereleases.
        if (prerelease.length == 0) return other.prerelease.length == 0 ? 0 : 1;
        if (other.prerelease.length == 0) return -1;
        int shared = Math.min(prerelease.length, other.prerelease.length);
        for (int index = 0; index < shared; index++) {
            int result = compareIdentifier(prerelease[index], other.prerelease[index]);
            if (result != 0) return result;
        }
        return Integer.compare(prerelease.length, other.prerelease.length);
    }

    private static int compareIdentifier(String left, String right) {
        boolean leftNumber = isNumber(left);
        boolean rightNumber = isNumber(right);
        if (leftNumber && rightNumber) {
            int length = Integer.compare(stripZeros(left).length(), stripZeros(right).length());
            return length != 0 ? length : stripZeros(left).compareTo(stripZeros(right));
        }
        if (leftNumber) return -1;
        if (rightNumber) return 1;
        return left.compareTo(right);
    }

    private static String stripZeros(String number) {
        int start = 0;
        while (start < number.length() - 1 && number.charAt(start) == '0') start++;
        return number.substring(start);
    }

    private static boolean isNumber(String value) {
        if (value.isEmpty()) return false;
        for (int index = 0; index < value.length(); index++) {
            char c = value.charAt(index);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }
}
