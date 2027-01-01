package app.voidhack.extension.applemusic.shared;

import android.content.res.Configuration;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import java.lang.reflect.Method;
import java.util.function.Function;

/** Optional hooks and shared geometry for independently packaged player extensions. */
public final class PlayerUiBridge {
    private static final String SING_TAG = "app.voidhack.sing.controls";
    private static final String[] TRANSPORT = {"play_pause", "previous_rewind", "next_fast_forward"};
    private static final String[] ACTIONS = {"player_lyrics", "player_queue", "media_route_button"};
    private static final String[] SONG_EDGE_ACTIONS = {"voidhack_translations_button", "voidhack_sing_slot"};
    private static volatile Function<View, Boolean> chromeHider;

    private PlayerUiBridge() {}

    public interface SplitControlsColumn {}

    public static void registerChromeHider(Function<View, Boolean> hook) { chromeHider = hook; }

    public static boolean hidesChrome(View view) {
        Function<View, Boolean> hook = chromeHider;
        return hook != null && Boolean.TRUE.equals(hook.apply(view));
    }

    /** Coordinates use the root view's global-visible-rect origin. */
    public static boolean protects(View page, View controls, int x, int y) {
        if (page == null) return false;
        Rect hit = new Rect();
        boolean sing = visibleBounds(page.findViewWithTag(SING_TAG), hit) && hit.contains(x, y);
        Configuration config = page.getResources().getConfiguration();
        if (sing) return true;
        if (config.smallestScreenWidthDp < 600
                || config.orientation != Configuration.ORIENTATION_LANDSCAPE) return false;
        return hitsLowerControls(page, controls, x, y, hit);
    }

    private static boolean hitsLowerControls(View page, View controls, int x, int y, Rect hit) {
        if (controls == null) controls = findVisible(page, "player_controls");
        Rect pageBounds = new Rect();
        if (!page.getGlobalVisibleRect(pageBounds) || !visibleBounds(controls, hit)) return false;
        CollapseZone zone = new CollapseZone(hit.left, hit.right, Math.max(hit.bottom, pageBounds.bottom));
        View column = findVisible(page, "controls");
        if (column instanceof SplitControlsColumn && visibleBounds(column, hit)) {
            zone.includeSplitColumn(page.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL,
                    pageBounds.left, pageBounds.right, hit.left, hit.right);
        } else {
            for (String name : SONG_EDGE_ACTIONS) {
                if (visibleBounds(findVisible(page, name), hit)) zone.includeHorizontalSpan(hit.left, hit.right);
            }
        }
        for (String name : TRANSPORT) {
            if (visibleBounds(findVisible(controls, name), hit)) zone.includeTransportBottom(hit.bottom);
        }
        for (String name : ACTIONS) {
            if (visibleBounds(findVisible(controls, name), hit)) zone.includeActionTop(hit.top);
        }
        return zone.contains(x, y);
    }

    private static boolean visibleBounds(View view, Rect hit) {
        return view != null && view.isShown() && !hidesChrome(view) && view.getGlobalVisibleRect(hit);
    }

    public static View currentPlayerPage(View host) {
        if (host instanceof ViewGroup pages) {
            for (int i = pages.getChildCount() - 1; i >= 0; i--) {
                View page = pages.getChildAt(i);
                if (page instanceof ViewGroup && page.isShown()) return page;
            }
        }
        return null;
    }

    public static View findVisible(View root, String name) {
        if (root == null || !root.isShown()) return null;
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        if (id == 0) return null;
        View first = root.findViewById(id);
        return first == null || first.isShown() ? first : findVisible(root, id);
    }

    private static View findVisible(View root, int id) {
        if (root == null || !root.isShown()) return null;
        if (root.getId() == id) return root;
        if (root instanceof ViewGroup group) {
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                View found = findVisible(group.getChildAt(i), id);
                if (found != null) return found;
            }
        }
        return null;
    }

    public static boolean isLandscapeLyricsPreview(Bundle args) {
        return args != null && args.getBoolean("voidhack_preview");
    }

    public static boolean isSplitControlsInstalled(View root) {
        if (root == null) return false;
        int id = root.getResources().getIdentifier("controls", "id", root.getContext().getPackageName());
        return id != 0 && root.findViewById(id) instanceof SplitControlsColumn;
    }

    public static void syncSplitPill(View root, boolean visible, boolean alwaysVisible) {
        try {
            Class<?> type = Class.forName("app.voidhack.extension.applemusic.tablet.SplitControls");
            Method method = type.getMethod("syncSplitPill", View.class, boolean.class, boolean.class);
            method.invoke(null, root, visible, alwaysVisible);
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    public static void addLandscapeLyricSizeSlider(LinearLayout parent, int accent) {
        try {
            Class<?> type = Class.forName("app.voidhack.extension.applemusic.tablet.TabletLyricTextView");
            MusicReflection.call(type, "addSizeSlider", parent, accent);
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    /** Bounds of the lower controls area that must remain owned by the player. */
    public static final class CollapseZone {
        private int left;
        private int right;
        private final int bottom;
        private int transportBottom = Integer.MIN_VALUE;
        private int actionTop = Integer.MAX_VALUE;

        public CollapseZone(int left, int right, int bottom) {
            this.left = left;
            this.right = right;
            this.bottom = bottom;
        }

        public void includeHorizontalSpan(int left, int right) {
            this.left = Math.min(this.left, left);
            this.right = Math.max(this.right, right);
        }

        public void includeSplitColumn(boolean rtl, int pageLeft, int pageRight,
                                       int columnLeft, int columnRight) {
            includeHorizontalSpan(rtl ? columnLeft : pageLeft, rtl ? pageRight : columnRight);
        }

        public void includeTransportBottom(int bottom) {
            transportBottom = Math.max(transportBottom, bottom);
        }

        public void includeActionTop(int top) {
            actionTop = Math.min(actionTop, top);
        }

        public boolean contains(int x, int y) {
            int top = transportBottom == Integer.MIN_VALUE ? actionTop : transportBottom;
            return x >= left && x < right && y >= top && y < bottom;
        }
    }
}
