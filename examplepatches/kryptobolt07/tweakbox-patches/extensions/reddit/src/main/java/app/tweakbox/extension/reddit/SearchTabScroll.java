package app.tweakbox.extension.reddit;

import android.util.Log;

/**
 * Snaps Reddit's Search navigation tab strip straight to the initially selected tab on its first
 * layout instead of visibly panning from index 0 with a spring animation. Subsequent user taps
 * continue through Reddit's native animated scroll.
 */
@SuppressWarnings("unused")
public final class SearchTabScroll {
    private static final String TAG = "TweakboxSearchTab";

    private SearchTabScroll() {}

    /**
     * Matches Reddit's tab-centering formula:
     * {@code (tabLeft - (viewportWidth / 2 - tabWidth / 2)).coerceIn(0, maxScroll)}
     * where {@code viewportWidth = tabGroupWidth - maxScroll}.
     */
    static int centeredOffset(
            final int tabLeft,
            final int tabWidth,
            final int tabGroupWidth,
            final int maxScroll) {
        if (maxScroll <= 0 || tabGroupWidth <= 0) {
            return 0;
        }
        final int viewportWidth = tabGroupWidth - maxScroll;
        if (viewportWidth <= 0) {
            return 0;
        }
        final int safeTabWidth = Math.max(0, tabWidth);
        final int raw = tabLeft - (viewportWidth / 2 - safeTabWidth / 2);
        if (raw <= 0) {
            return 0;
        }
        return Math.min(raw, maxScroll);
    }

    /**
     * Applies the centered scroll offset synchronously on first layout.
     *
     * @return {@code true} when the initial scroll state is handled and Reddit's spring coroutine
     *     should be skipped; {@code false} to fall back to the native coroutine.
     */
    public static boolean snapInitial(
            final Object scroller,
            final Object tabInfo,
            final int tabGroupWidth,
            final Object density) {
        if (scroller == null || tabInfo == null || density == null || tabGroupWidth <= 0) {
            return false;
        }
        try {
            final Object state = scrollState(scroller);
            if (state == null) {
                return false;
            }
            final int max = maxScroll(state);
            if (max < 0 || max == Integer.MAX_VALUE) {
                return false;
            }
            final int target = centeredOffset(
                    tabLeftPx(tabInfo, density),
                    tabWidthPx(tabInfo, density),
                    tabGroupWidth,
                    max);
            if (target > 0) {
                setScrollValue(state, target);
            }
            return true;
        } catch (RuntimeException | LinkageError error) {
            Log.w(TAG, "Initial search tab snap failed; falling back to native scroll", error);
            return false;
        }
    }

    private static Object scrollState(final Object scroller) {
        throw new AssertionError("Patched at build time");
    }

    private static int maxScroll(final Object scrollState) {
        throw new AssertionError("Patched at build time");
    }

    private static int tabLeftPx(final Object tabInfo, final Object density) {
        throw new AssertionError("Patched at build time");
    }

    private static int tabWidthPx(final Object tabInfo, final Object density) {
        throw new AssertionError("Patched at build time");
    }

    private static void setScrollValue(final Object scrollState, final int value) {
        throw new AssertionError("Patched at build time");
    }
}
