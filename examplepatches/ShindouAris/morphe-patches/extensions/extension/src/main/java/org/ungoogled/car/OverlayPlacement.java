package org.ungoogled.car;

import android.graphics.Rect;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/** Fits an overlay inside its viewport. Each instance is used by a single drawing or layout thread. */
final class OverlayPlacement {
    private Rect previousViewport, previousRequest;
    private List<Rect> previousCards;
    private Rect previousOccupied;
    private boolean previousRight;
    private float previousMinimum;
    private int previousGap;
    private int previousFooterWidth, previousFooterHeight;
    private Result previousResult;

    static final class Result {
        final Rect bounds;
        final float scale;

        Result(Rect bounds, float scale) {
            this.bounds = bounds;
            this.scale = scale;
        }
    }

    Result fit(Rect viewport, Rect requested, boolean right, float minimum, int gap, List<Rect> cards) {
        return fit(viewport, requested, right, minimum, gap, cards, null);
    }

    Result fit(Rect viewport, Rect requested, boolean right, float minimum, int gap, List<Rect> cards, Rect occupied) {
        return fit(viewport, requested, right, minimum, gap, cards, occupied, 0, 0);
    }

    /** Fits a scalable overlay with an optional fixed-size footer below it. */
    Result fit(Rect viewport, Rect requested, boolean right, float minimum, int gap, List<Rect> cards, Rect occupied,
               int footerWidth, int footerHeight) {
        if (viewport.equals(previousViewport) && requested.equals(previousRequest) && cards == previousCards
                && Objects.equals(occupied, previousOccupied) && right == previousRight
                && minimum == previousMinimum && gap == previousGap
                && footerWidth == previousFooterWidth && footerHeight == previousFooterHeight) {
            return previousResult;
        }
        previousViewport = viewport;
        previousRequest = requested;
        previousCards = cards;
        previousOccupied = occupied;
        previousRight = right;
        previousMinimum = minimum;
        previousGap = gap;
        previousFooterWidth = footerWidth;
        previousFooterHeight = footerHeight;
        previousResult = find(viewport, requested, right, minimum, gap, cards, occupied, footerWidth, footerHeight);
        return previousResult;
    }

    private static Result find(Rect viewport, Rect requested, boolean right, float minimum, int gap,
                               List<Rect> cards, Rect occupied, int footerWidth, int footerHeight) {
        if (viewport.isEmpty() || requested.isEmpty()) return null;
        List<Rect> obstacles = new ArrayList<>(cards.size() + 1);
        for (Rect card : cards) addObstacle(obstacles, viewport, card, gap);
        if (occupied != null) addObstacle(obstacles, viewport, occupied, gap);
        obstacles.sort(Comparator.comparingInt(r -> r.top));

        Rect full = place(viewport, requested, right, obstacles, 1, footerWidth, footerHeight);
        if (full != null) return new Result(full, 1);
        if (minimum >= 1) return null;

        Rect smallest = place(viewport, requested, right, obstacles, minimum, footerWidth, footerHeight);
        if (smallest == null) return null;
        Result best = new Result(smallest, minimum);
        float low = minimum;
        float high = Math.min(1f, Math.min((float) viewport.width() / requested.width(),
                (float) (viewport.height() - footerHeight) / requested.height()));
        // A space that holds one size also holds any smaller size. Find the largest that fits.
        for (int i = 0; i < 10; i++) {
            float middle = (low + high) / 2;
            Rect candidate = place(viewport, requested, right, obstacles, middle, footerWidth, footerHeight);
            if (candidate == null) {
                high = middle;
            } else {
                low = middle;
                best = new Result(candidate, middle);
            }
        }
        return best;
    }

    private static void addObstacle(List<Rect> obstacles, Rect viewport, Rect bounds, int gap) {
        Rect padded = new Rect(bounds);
        padded.inset(-gap, -gap);
        if (padded.intersect(viewport)) obstacles.add(padded);
    }

    private static Rect place(Rect viewport, Rect requested, boolean right, List<Rect> obstacles, float scale,
                              int footerWidth, int footerHeight) {
        int width = Math.max(footerWidth, (int) Math.ceil(requested.width() * scale));
        int height = (int) Math.ceil(requested.height() * scale) + footerHeight;
        if (width > viewport.width() || height > viewport.height()) return null;
        int preferredX = right ? requested.right - width : requested.left;
        int preferredY = requested.top;
        int rightmost = viewport.right - width;
        int[] columns = new int[1 + obstacles.size() * 2];
        columns[0] = clamp(preferredX, viewport.left, rightmost);
        for (int i = 0; i < obstacles.size(); i++) {
            Rect obstacle = obstacles.get(i);
            columns[2 * i + 1] = obstacle.left - width;
            columns[2 * i + 2] = obstacle.right;
        }

        Rect best = null;
        long bestDistance = Long.MAX_VALUE;
        for (int left : columns) {
            if (left < viewport.left || left > rightmost) continue;
            int top = nearestGap(viewport, obstacles, left, width, height, preferredY);
            if (top == Integer.MIN_VALUE) continue;
            long dx = (long) left - preferredX;
            long dy = (long) top - preferredY;
            long distance = dx * dx + dy * dy;
            if (distance >= bestDistance) continue;
            best = new Rect(left, top, left + width, top + height);
            bestDistance = distance;
            if (distance == 0) break;
        }
        return best;
    }

    /** Finds the nearest vertical gap in a column, scanning the obstacles from top to bottom. */
    private static int nearestGap(Rect viewport, List<Rect> obstacles, int left, int width, int height, int preferredY) {
        int start = viewport.top;
        int best = Integer.MIN_VALUE;
        int bestDistance = Integer.MAX_VALUE;
        for (Rect obstacle : obstacles) {
            if (obstacle.right <= left || obstacle.left >= left + width || obstacle.bottom <= start) continue;
            if (obstacle.top - start >= height) {
                int y = clamp(preferredY, start, obstacle.top - height);
                int distance = Math.abs(y - preferredY);
                if (distance < bestDistance) {
                    best = y;
                    bestDistance = distance;
                }
            }
            start = obstacle.bottom;
        }
        if (viewport.bottom - start >= height) {
            int y = clamp(preferredY, start, viewport.bottom - height);
            if (Math.abs(y - preferredY) < bestDistance) return y;
        }
        return best;
    }

    private static int clamp(int value, int low, int high) {
        return Math.max(low, Math.min(high, value));
    }
}
