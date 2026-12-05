package org.ungoogled.car;

import android.graphics.Rect;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Fits the speedometer in projection-window coordinates. Used only by the drawing thread. */
final class SpeedometerPlacement {
    /** Wide Maps layouts put a column of map controls along the left edge. */
    static int leftInsetDp(float mapWidthDp) {
        return mapWidthDp >= 720 ? 112 : 12;
    }

    private Rect previousViewport, previousRequest;
    private List<Rect> previousCards;
    private boolean previousRight;
    private float previousMinimum;
    private int previousGap;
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
        if (viewport.equals(previousViewport) && requested.equals(previousRequest) && cards == previousCards
                && right == previousRight && minimum == previousMinimum && gap == previousGap) {
            return previousResult;
        }
        previousViewport = viewport;
        previousRequest = requested;
        previousCards = cards;
        previousRight = right;
        previousMinimum = minimum;
        previousGap = gap;
        previousResult = find(viewport, requested, right, minimum, gap, cards);
        return previousResult;
    }

    private static Result find(Rect viewport, Rect requested, boolean right, float minimum, int gap, List<Rect> cards) {
        if (viewport.isEmpty() || requested.isEmpty()) return null;
        List<Rect> obstacles = new ArrayList<>(cards.size());
        for (Rect card : cards) {
            Rect padded = new Rect(card);
            padded.inset(-gap, -gap);
            if (padded.intersect(viewport)) obstacles.add(padded);
        }
        obstacles.sort(Comparator.comparingInt(r -> r.top));

        Rect full = place(viewport, requested, right, obstacles, 1);
        if (full != null) return new Result(full, 1);
        if (minimum >= 1) return null;

        Rect smallest = place(viewport, requested, right, obstacles, minimum);
        if (smallest == null) return null;
        Result best = new Result(smallest, minimum);
        float low = minimum;
        float high = Math.min(1f, Math.min((float) viewport.width() / requested.width(),
                (float) viewport.height() / requested.height()));
        // A space that holds one size also holds any smaller size. Find the largest that fits.
        for (int i = 0; i < 10; i++) {
            float middle = (low + high) / 2;
            Rect candidate = place(viewport, requested, right, obstacles, middle);
            if (candidate == null) {
                high = middle;
            } else {
                low = middle;
                best = new Result(candidate, middle);
            }
        }
        return best;
    }

    private static Rect place(Rect viewport, Rect requested, boolean right, List<Rect> obstacles, float scale) {
        int width = (int) Math.ceil(requested.width() * scale);
        int height = (int) Math.ceil(requested.height() * scale);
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
