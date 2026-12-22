/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.extension.pinedrama.featuregatelab;

/**
 * Exact, prefix, substring, and bounded Damerau-Levenshtein fuzzy search ranking for Feature
 * Gate Lab catalog entries.
 */
final class FeatureGateSearchRanker {
    private FeatureGateSearchRanker() {}

    static int searchRank(
            FeatureGateCatalog.Entry entry,
            String query,
            String[] queryTokens,
            boolean fuzzy
    ) {
        String key = entry.normalizedKey;
        String title = entry.normalizedTitle;
        if (key.equals(query)) return 0;
        if (title.equals(query)) return 1;
        if (key.startsWith(query)) return 2;
        if (title.startsWith(query)) return 3;
        if (key.contains(query)) return 4;
        if (title.contains(query)) return 5;
        if (!fuzzy) return -1;

        int score = 10;
        for (String queryToken : queryTokens) {
            int bestTokenScore = Integer.MAX_VALUE;
            for (String candidateToken : entry.searchTokens) {
                bestTokenScore = Math.min(
                        bestTokenScore,
                        tokenMatchScore(queryToken, candidateToken)
                );
                if (bestTokenScore == 0) break;
            }
            if (bestTokenScore == Integer.MAX_VALUE) return -1;
            score += bestTokenScore;
        }
        return score;
    }

    static String normalizeSearchText(String text) {
        return FeatureGateCatalog.normalizeSearchText(text);
    }

    static int tokenMatchScore(String queryToken, String candidateToken) {
        if (queryToken.equals(candidateToken)) return 0;
        if (candidateToken.startsWith(queryToken)) return 1;
        if (queryToken.length() >= 3 && queryToken.startsWith(candidateToken)) return 2;
        if (queryToken.length() >= 4 && candidateToken.contains(queryToken)) return 3;

        int allowedDistance;
        if (queryToken.length() >= 7) {
            allowedDistance = 2;
        } else if (queryToken.length() >= 4) {
            allowedDistance = 1;
        } else {
            return Integer.MAX_VALUE;
        }
        int distance = editDistanceWithin(queryToken, candidateToken, allowedDistance);
        return distance < 0 ? Integer.MAX_VALUE : 4 + distance;
    }

    static int editDistanceWithin(String left, String right, int maximum) {
        if (Math.abs(left.length() - right.length()) > maximum) return -1;

        int[] previousPrevious = new int[right.length() + 1];
        int[] previous = new int[right.length() + 1];
        int[] current = new int[right.length() + 1];
        for (int column = 0; column <= right.length(); column++) previous[column] = column;

        for (int row = 1; row <= left.length(); row++) {
            current[0] = row;
            int rowMinimum = current[0];
            for (int column = 1; column <= right.length(); column++) {
                int substitutionCost = left.charAt(row - 1) == right.charAt(column - 1) ? 0 : 1;
                current[column] = Math.min(
                        Math.min(current[column - 1] + 1, previous[column] + 1),
                        previous[column - 1] + substitutionCost
                );
                if (row > 1
                        && column > 1
                        && left.charAt(row - 1) == right.charAt(column - 2)
                        && left.charAt(row - 2) == right.charAt(column - 1)) {
                    current[column] = Math.min(
                            current[column],
                            previousPrevious[column - 2] + 1
                    );
                }
                rowMinimum = Math.min(rowMinimum, current[column]);
            }
            if (rowMinimum > maximum) return -1;
            int[] reusable = previousPrevious;
            previousPrevious = previous;
            previous = current;
            current = reusable;
        }
        return previous[right.length()] <= maximum ? previous[right.length()] : -1;
    }
}
