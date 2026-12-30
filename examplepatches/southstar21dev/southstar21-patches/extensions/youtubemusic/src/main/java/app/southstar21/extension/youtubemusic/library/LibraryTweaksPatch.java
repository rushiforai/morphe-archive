package app.southstar21.extension.youtubemusic.library;

import android.app.Activity;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.accessibility.AccessibilityEvent;

import java.lang.ref.WeakReference;
import java.util.List;

import app.southstar21.extension.youtubemusic.Pages;
import app.southstar21.extension.youtubemusic.Res;
import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * Library tweaks.
 * <p>
 * Search in downloads: YouTube Music can search your downloads itself (a Downloads tab in search,
 * from an index of the downloads kept on the phone), behind a server setting that's off for most
 * accounts. The patch passes that setting through here. Online, YouTube Music only fills in a
 * Downloads tab its servers sent, which they don't for everyone, while offline it adds its own: so
 * for results that came without that tab, it's told to add its own too.
 * <p>
 * Remember the filter: YouTube Music keeps the Library's page while it runs, but after a restart
 * the Library opens unfiltered. The chips at its top are Litho views in a horizontal strip, so
 * this notes which one is tapped (by its label, and where it sits along the strip for a pick noted
 * before labels were) and taps it again once the Library opened from its tab has its chips. Taps
 * are noticed through each chip's accessibility delegate, which a click always reports to. The
 * chips a page shows first may not take a tap yet: until the filter shows, the tap is tried again.
 * After a restart the Library may first show a strip of its own (downloads and device files):
 * without the chip picked, that strip is left alone until the Library's chips come. Only the
 * chips of the Library's page count, told by the page they're on (see {@link Pages}), however
 * the Library came back (its tab, or Back from a page opened from it). From the tap until the
 * filter shows, what's under the chips stays out of sight: the unfiltered Library never flashes by.
 */
@SuppressWarnings("unused")
public final class LibraryTweaksPatch {
    private static final String LIBRARY = Pages.LIBRARY;
    private static final String OFFLINE = Pages.OFFLINE;
    private static final String LITHO_HOST = "com.facebook.litho.ComponentHost";
    /** How long after the Library opens its chips may still come. */
    private static final long WAIT_MS = 15_000;

    private static WeakReference<Activity> watched = new WeakReference<>(null);
    /** The layout listener runs on every layout, so it logs a failure once. */
    private static boolean layoutFailureLogged;
    private static int headerId;
    /** When the Library was opened from its tab, until its chip is tapped again; 0 otherwise. */
    private static volatile long openedAt;
    /** Scrolls made to bring the chip in, for this opening. */
    private static int scrolls;
    /** Taps this made on the chip, for this opening, and when it made the last one (uptime ms). */
    private static int taps;
    private static long lastTap;
    /** Set while this taps a chip itself: that tap isn't the user's pick. */
    private static boolean replaying;
    /** How long a tap may take to show the filter before it's tried again, and how many tries. */
    private static final long TAP_RETRY_MS = 800;
    private static final int MAX_TAPS = 3;
    private static final int MAX_SCROLLS = 4;
    /** What's under the chips, unseen until the filter shows, and what alpha each view had. */
    private static final java.util.Map<View, Float> covered = new java.util.WeakHashMap<>();
    private static long coveredAt, filteredAt;
    private static final android.os.Handler MAIN = new android.os.Handler(android.os.Looper.getMainLooper());
    private static final Runnable UNCOVER = LibraryTweaksPatch::uncover;

    private LibraryTweaksPatch() {
    }

    /** The patch makes this return true. */
    public static boolean isIncluded() {
        return false;
    }

    /**
     * Replaced by the patch: a command's browse id, or null if it isn't a browse command. The
     * other parameters are registers for the patch's code.
     */
    public static String browseId(Object command, Object unused, int unusedToo) {
        return null;
    }

    /** Called by the patch with the server's setting for searching downloads. */
    public static boolean searchDownloads(boolean original) {
        try {
            if (!isIncluded()) return original;
            return original || Settings.searchDownloads();
        } catch (Throwable t) {
            return original;
        }
    }

    /** Replaced by the patch: whether these search results have this tab. */
    public static boolean hasSearchTab(Object results, Object tab) {
        return false;
    }

    /** Replaced by the patch: YouTube Music's name for search's Downloads tab, one of an enum. */
    public static Object downloadsTab() {
        return null;
    }

    /**
     * Called by the patch with how a search went (LOADED, ERROR...), where YouTube Music adds its own
     * Downloads tab if it failed. Results with tabs, but not that one, go the same way.
     */
    public static Object searchTabState(Object state, Object failed, Object results) {
        try {
            if (state == failed || !isIncluded() || !Settings.searchDownloads()) return state;
            if (!(state instanceof Enum) || !"LOADED".equals(((Enum<?>) state).name())) return state;
            Object downloads = downloadsTab();
            if (downloads == null || hasSearchTab(results, downloads)) return state;
            // Without tabs of their own (the results of a filter), a tab added would take their place.
            for (java.lang.reflect.Field field : downloads.getClass().getFields()) {
                if (field.getType() != downloads.getClass()) continue;
                Object tab = field.get(null);
                if (tab instanceof Enum && "MUSIC_SEARCH_CATALOG".equals(((Enum<?>) tab).name())) {
                    return hasSearchTab(results, tab) ? failed : state;
                }
            }
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Downloads tab", t);
        }
        return state;
    }

    /** Called by the patch with the items of a page's list or grid, as YouTube Music puts them together. */
    public static List<?> pageItems(List<?> items) {
        try {
            if (isIncluded() && Settings.hideLikedSongs() && items != null) LikedSongs.remove(items);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Liked songs", t);
        }
        return items;
    }

    /** Applies a change to what search shows as it opens. */
    public static void refresh() {
        Activity activity = watched.get();
        if (activity != null) SearchStart.onLayout(activity);
    }

    /** Called by the patch as a page opens from a tab or a link. */
    public static void onNavigate(Object command) {
        try {
            if (!isIncluded() || command == null) return;
            String id = browseId(command, null, 0);
            scrolls = 0;
            taps = 0;
            MAIN.post(UNCOVER);
            openedAt = LIBRARY.equals(id) && Settings.rememberLibraryFilter() && Settings.libraryChip() >= 0
                    ? System.currentTimeMillis() : 0;
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Library filter", t);
        }
    }

    /** Watches the activity's layouts for the Library's chips. */
    public static void onMainActivityReady(Activity activity) {
        if (watched.get() == activity) return;
        watched = new WeakReference<>(activity);
        View decor = activity.getWindow().getDecorView();
        headerId = Res.id(activity, "header_container");
        ViewTreeObserver.OnGlobalLayoutListener listener = () -> {
            try {
                SearchStart.onLayout(activity);
                if (headerId != 0) onLayout(activity);
            } catch (Throwable t) {
                openedAt = 0;
                uncover();
                if (!layoutFailureLogged) {
                    layoutFailureLogged = true;
                    Log.e(YouTubeMusicHooks.TAG, "Library filter", t);
                }
            }
        };
        decor.getViewTreeObserver().addOnGlobalLayoutListener(listener);
        // Chips scrolled into view come without a layout of the whole window.
        decor.getViewTreeObserver().addOnScrollChangedListener(listener::onGlobalLayout);
    }

    /**
     * The Library's page that shows: the Library itself, or its downloads (its X clears the
     * filter), which is already filtered.
     */
    private static ViewGroup libraryPage(Activity activity) {
        ViewGroup page = Pages.shown(activity, LIBRARY);
        return page != null ? page : Pages.shown(activity, OFFLINE);
    }

    private static boolean isLibrary(String page) {
        return LIBRARY.equals(page) || OFFLINE.equals(page);
    }

    private static void onLayout(Activity activity) {
        ViewGroup page = libraryPage(activity);
        ViewGroup strip = page == null ? null : findStrip(page);
        boolean filtered = strip != null && isFiltered(strip);
        if (strip != null) onStrip(activity, strip, filtered);
        // Whatever came of it: what was hidden shows again unless the filter is still to come.
        if (covered.isEmpty()) return;
        long now = android.os.SystemClock.uptimeMillis();
        if (filtered && filteredAt == 0) {
            // The chip is ahead of its list, which still has to take the old one's place.
            filteredAt = now;
            MAIN.postDelayed(UNCOVER, FilterWait.FADE_MS);
        }
        if (FilterWait.over(coveredAt, now, filteredAt, page != null && (openedAt != 0 || filteredAt != 0))) uncover();
    }

    private static void onStrip(Activity activity, ViewGroup strip, boolean filtered) {
        for (int i = 0; i < strip.getChildCount(); i++) {
            View chip = chipOf(strip.getChildAt(i));
            if (chip != null && !(chip.getAccessibilityDelegate() instanceof ChipWatcher)) {
                chip.setAccessibilityDelegate(new ChipWatcher(chip.getAccessibilityDelegate()));
            }
        }
        if (openedAt == 0) return;
        if (System.currentTimeMillis() - openedAt > WAIT_MS || !Settings.rememberLibraryFilter()) {
            openedAt = 0;
            return;
        }
        int target = Settings.libraryChip();
        if (target < 0) {
            openedAt = 0;
            return;
        }
        // Filtered: the tap took, or YouTube Music kept the Library's page as it was.
        if (filtered) {
            openedAt = 0;
            return;
        }
        if (taps > 0) {
            // Not yet: a look again once it had time, then another tap.
            if (android.os.SystemClock.uptimeMillis() - lastTap < TAP_RETRY_MS) return;
            if (taps >= MAX_TAPS) {
                openedAt = 0;
                return;
            }
        }
        // The chip with the label picked. Not in the strip (after a look further along): the
        // strip may be one YouTube Music shows before the Library's own chips come (just
        // downloads and device files), so this waits for it to change. Its place along the strip
        // is only for a pick noted without its label: here it would pick another chip.
        String label = Settings.libraryChipLabel();
        if (label != null) {
            // The label itself first: another chip's may only end with it ("Saved podcasts").
            for (int pass = 0; pass < 2; pass++) {
                for (int i = 0; i < strip.getChildCount(); i++) {
                    View chip = chipOf(strip.getChildAt(i));
                    if (chip != null && sameLabel(chip.getContentDescription(), label, pass == 0)) {
                        tap(activity, strip, chip);
                        return;
                    }
                }
            }
            // Further along, maybe: the strip only has the chips on screen.
            if (strip.canScrollHorizontally(1) && scrolls < MAX_SCROLLS) {
                scroll(activity, strip, strip.getWidth() * 2 / 3);
                return;
            }
            // Not in this strip at all: back to its start, to look again once it changes.
            int offset = scrollOffset(strip);
            if (scrolls > 0 && offset > 0) {
                scrolls = MAX_SCROLLS;
                strip.scrollBy(-offset, 0);
            }
            return;
        }
        int offset = scrollOffset(strip);
        if (target < offset || target >= offset + strip.getWidth()) {
            // Off screen: bring it in, and look again once it has scrolled. A strip that doesn't
            // reach it yet may still grow.
            int dx = target - offset - strip.getWidth() / 2;
            if (scrolls < MAX_SCROLLS && strip.canScrollHorizontally(dx > 0 ? 1 : -1)) scroll(activity, strip, dx);
            return;
        }
        for (int i = 0; i < strip.getChildCount(); i++) {
            View wrapper = strip.getChildAt(i);
            if (target >= wrapper.getLeft() + offset && target < wrapper.getRight() + offset) {
                View chip = chipOf(wrapper);
                if (chip != null) tap(activity, strip, chip);
                return;
            }
        }
    }

    /**
     * Scrolls the strip, and looks again once it has. Only a scroll that moved it counts
     * towards the limit (a strip that can't scroll yet hasn't been looked along).
     */
    private static void scroll(Activity activity, ViewGroup strip, int dx) {
        int before = scrollOffset(strip);
        strip.scrollBy(dx, 0);
        if (scrollOffset(strip) == before) return;
        scrolls++;
        strip.post(() -> lookAgain(activity));
    }

    /** Taps the chip (soon, as a tap would), then looks whether it took. */
    private static void tap(Activity activity, ViewGroup strip, View chip) {
        if (taps++ == 0) cover(strip, libraryPage(activity));
        lastTap = android.os.SystemClock.uptimeMillis();
        chip.post(() -> {
            // Gone meanwhile (its strip changed): nothing to wait for unseen.
            if (!chip.isAttachedToWindow()) {
                uncover();
                return;
            }
            replaying = true;
            try {
                if (!chip.performClick()) uncover();
            } catch (Throwable t) {
                openedAt = 0;
                uncover();
                Log.e(YouTubeMusicHooks.TAG, "Library filter", t);
            } finally {
                replaying = false;
            }
        });
        // The chips may not lay out again if the tap didn't take.
        strip.postDelayed(() -> lookAgain(activity), TAP_RETRY_MS + 50);
    }

    /** Hides what the page shows under the strip: the views beside the ones the strip is in, below it. */
    private static void cover(ViewGroup strip, View page) {
        if (page == null) return;
        // First, and not on the page's views: it shows again whatever becomes of them.
        MAIN.removeCallbacks(UNCOVER);
        MAIN.postDelayed(UNCOVER, FilterWait.MAX_MS);
        filteredAt = 0;
        int[] location = new int[2];
        strip.getLocationOnScreen(location);
        int bottom = location[1] + strip.getHeight();
        View inside = strip;
        for (int depth = 0; depth < 12 && inside.getParent() instanceof ViewGroup; depth++) {
            ViewGroup parent = (ViewGroup) inside.getParent();
            for (int i = 0; i < parent.getChildCount(); i++) {
                View child = parent.getChildAt(i);
                if (child == inside || child.getVisibility() != View.VISIBLE || covered.containsKey(child)) continue;
                child.getLocationOnScreen(location);
                // A list may start above the chips, padded to begin under them.
                if (location[1] + child.getHeight() <= bottom || !(child instanceof ViewGroup)) continue;
                covered.put(child, child.getAlpha());
                child.setAlpha(0f);
            }
            if (parent == page) break;
            inside = parent;
        }
        coveredAt = android.os.SystemClock.uptimeMillis();
    }

    private static void uncover() {
        if (covered.isEmpty()) return;
        for (java.util.Map.Entry<View, Float> entry : covered.entrySet()) {
            // YouTube Music faded it itself since: that's its own.
            if (entry.getKey().getAlpha() == 0f) entry.getKey().setAlpha(entry.getValue());
        }
        covered.clear();
    }

    private static void lookAgain(Activity activity) {
        try {
            if (openedAt != 0) onLayout(activity);
            else uncover();
        } catch (Throwable t) {
            openedAt = 0;
            uncover();
            Log.e(YouTubeMusicHooks.TAG, "Library filter", t);
        }
    }

    /**
     * Whether a chip's label is the one noted. YouTube Music labels a chip with its name at first
     * ("Downloads") and with what it does once it's ready ("Show downloads"): either matches.
     */
    private static boolean sameLabel(CharSequence label, String noted, boolean exactly) {
        if (label == null || noted == null) return false;
        String a = label.toString().trim().toLowerCase(java.util.Locale.ROOT);
        String b = noted.trim().toLowerCase(java.util.Locale.ROOT);
        if (a.isEmpty() || b.isEmpty()) return false;
        return a.equals(b) || !exactly && (a.endsWith(" " + b) || b.endsWith(" " + a));
    }

    /** The Library's chip strip: under the header shown, a row of views each with a Litho chip. */
    private static ViewGroup findStrip(ViewGroup root) {
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (!(child instanceof ViewGroup) || child.getVisibility() != View.VISIBLE) continue;
            if (child.getId() == headerId) {
                if (!child.isShown()) continue;
                ViewGroup strip = stripIn((ViewGroup) child);
                if (strip != null) return strip;
                continue;
            }
            ViewGroup found = findStrip((ViewGroup) child);
            if (found != null) return found;
        }
        return null;
    }

    private static ViewGroup stripIn(ViewGroup group) {
        int chips = 0;
        for (int i = 0; i < group.getChildCount(); i++) if (chipOf(group.getChildAt(i)) != null) chips++;
        if (chips >= 2) return group;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof ViewGroup) {
                ViewGroup strip = stripIn((ViewGroup) child);
                if (strip != null) return strip;
            }
        }
        return null;
    }

    /** A chip's clickable Litho host, right under its own view in the strip. */
    private static View chipOf(View wrapper) {
        if (!(wrapper instanceof ViewGroup) || ((ViewGroup) wrapper).getChildCount() != 1) return null;
        View host = ((ViewGroup) wrapper).getChildAt(0);
        return host.isClickable() && LITHO_HOST.equals(host.getClass().getName()) ? host : null;
    }

    /** With a filter on, the strip starts with the clear button: a square chip. */
    private static boolean isFiltered(ViewGroup strip) {
        if (strip.getChildCount() == 0) return false;
        View first = chipOf(strip.getChildAt(0));
        if (first == null || first.getHeight() == 0) return false;
        return Math.abs(first.getWidth() - first.getHeight()) < first.getHeight() / 4;
    }

    private static int scrollOffset(ViewGroup strip) {
        try {
            return (Integer) strip.getClass().getMethod("computeHorizontalScrollOffset").invoke(strip);
        } catch (Throwable t) {
            return strip.getScrollX();
        }
    }

    /** Whether the view is in a page's header (where the Library has its chips). */
    private static boolean inHeader(View view) {
        for (View v = view; v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            if (v.getId() == headerId) return true;
        }
        return false;
    }

    /** Notes the chip tapped: one from the unfiltered row, or the clear button. */
    private static void onChipClicked(View chip) {
        // This one's own tap, which may land on another chip if the strip changed meanwhile.
        if (replaying) return;
        if (!(chip.getParent() instanceof View) || !(((View) chip.getParent()).getParent() instanceof ViewGroup)) return;
        View wrapper = (View) chip.getParent();
        ViewGroup strip = (ViewGroup) wrapper.getParent();
        // Only the chips at the top of the Library's page that shows: not Home's, nor another
        // page's, nor those of a page on its way out.
        if (!strip.isShown() || !isLibrary(Pages.of(strip)) || !inHeader(strip)) return;
        // A pick of the user's ends any tap of this one's still to come.
        openedAt = 0;
        uncover();
        if (isFiltered(strip)) {
            // The clear button: the Library opens on everything again.
            if (strip.getChildAt(0) == wrapper) Settings.setLibraryChip(-1, null);
            return;
        }
        CharSequence label = chip.getContentDescription();
        Settings.setLibraryChip(scrollOffset(strip) + (wrapper.getLeft() + wrapper.getRight()) / 2,
                label == null ? null : label.toString());
    }

    /** Passes everything to the chip's own delegate (or the default) and notes its clicks. */
    private static final class ChipWatcher extends View.AccessibilityDelegate {
        private final View.AccessibilityDelegate original;

        ChipWatcher(View.AccessibilityDelegate original) {
            this.original = original;
        }

        @Override
        public void sendAccessibilityEvent(View host, int eventType) {
            if (eventType == AccessibilityEvent.TYPE_VIEW_CLICKED) {
                try {
                    onChipClicked(host);
                } catch (Throwable t) {
                    Log.e(YouTubeMusicHooks.TAG, "Library filter", t);
                }
            }
            if (original != null) original.sendAccessibilityEvent(host, eventType);
            else super.sendAccessibilityEvent(host, eventType);
        }

        @Override
        public boolean performAccessibilityAction(View host, int action, android.os.Bundle args) {
            return original != null ? original.performAccessibilityAction(host, action, args)
                    : super.performAccessibilityAction(host, action, args);
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(View host, android.view.accessibility.AccessibilityNodeInfo info) {
            if (original != null) original.onInitializeAccessibilityNodeInfo(host, info);
            else super.onInitializeAccessibilityNodeInfo(host, info);
        }

        @Override
        public void onInitializeAccessibilityEvent(View host, AccessibilityEvent event) {
            if (original != null) original.onInitializeAccessibilityEvent(host, event);
            else super.onInitializeAccessibilityEvent(host, event);
        }

        @Override
        public void onPopulateAccessibilityEvent(View host, AccessibilityEvent event) {
            if (original != null) original.onPopulateAccessibilityEvent(host, event);
            else super.onPopulateAccessibilityEvent(host, event);
        }

        @Override
        public boolean dispatchPopulateAccessibilityEvent(View host, AccessibilityEvent event) {
            return original != null ? original.dispatchPopulateAccessibilityEvent(host, event)
                    : super.dispatchPopulateAccessibilityEvent(host, event);
        }

        @Override
        public void sendAccessibilityEventUnchecked(View host, AccessibilityEvent event) {
            if (original != null) original.sendAccessibilityEventUnchecked(host, event);
            else super.sendAccessibilityEventUnchecked(host, event);
        }

        @Override
        public boolean onRequestSendAccessibilityEvent(ViewGroup host, View child, AccessibilityEvent event) {
            return original != null ? original.onRequestSendAccessibilityEvent(host, child, event)
                    : super.onRequestSendAccessibilityEvent(host, child, event);
        }

        @Override
        public void addExtraDataToAccessibilityNodeInfo(View host, android.view.accessibility.AccessibilityNodeInfo info,
                String extraDataKey, android.os.Bundle arguments) {
            if (original != null) original.addExtraDataToAccessibilityNodeInfo(host, info, extraDataKey, arguments);
            else super.addExtraDataToAccessibilityNodeInfo(host, info, extraDataKey, arguments);
        }

        @Override
        public android.view.accessibility.AccessibilityNodeProvider getAccessibilityNodeProvider(View host) {
            return original != null ? original.getAccessibilityNodeProvider(host)
                    : super.getAccessibilityNodeProvider(host);
        }
    }
}
