package app.voidhack.extension.applemusic.glass;

import android.content.res.Configuration;
import android.graphics.Rect;
import android.view.View;

import app.voidhack.extension.applemusic.immersive.ImmersivePlayerController;
import app.voidhack.extension.applemusic.tablet.SplitControls;
import app.voidhack.extension.applemusic.tablet.SplitControlsPolicy;

public final class PlayerCollapseDeadZone {
    private static final String SING_TAG = "app.voidhack.sing.controls";
    private static final String[] TRANSPORT = {"play_pause", "previous_rewind", "next_fast_forward"};
    private static final String[] ACTIONS = {"player_lyrics", "player_queue", "media_route_button"};
    private static final String[] SONG_EDGE_ACTIONS = {"voidhack_translations_button", "voidhack_sing_slot"};

    private PlayerCollapseDeadZone() {}

    /** Coordinates match View.getGlobalVisibleRect (the root view's origin). */
    public static boolean protects(View page, int x, int y) {
        return protects(page, null, x, y);
    }

    static boolean protects(View page, View controls, int x, int y) {
        if (page == null) return false;
        // Immersive and landscape players ask here before starting their own drag.
        if (app.voidhack.extension.applemusic.effects.ReverbUi.blocksAt(page, x, y)) return true;
        Rect hit = new Rect();
        boolean sing = visibleBounds(page.findViewWithTag(SING_TAG), hit) && hit.contains(x, y);
        Configuration config = page.getResources().getConfiguration();
        return SplitControlsPolicy.protectsCollapseStart(sing, config.smallestScreenWidthDp,
                config.orientation == Configuration.ORIENTATION_LANDSCAPE,
                () -> hitsLowerControls(page, controls, x, y, hit));
    }

    private static boolean hitsLowerControls(View page, View controls, int x, int y, Rect hit) {
        if (controls == null) controls = LiquidGlass.findVisible(page, "player_controls");
        Rect pageBounds = new Rect();
        if (!page.getGlobalVisibleRect(pageBounds) || !visibleBounds(controls, hit)) return false;
        SplitControlsPolicy.CollapseZone zone = new SplitControlsPolicy.CollapseZone(
                hit.left, hit.right, Math.max(hit.bottom, pageBounds.bottom));
        View column = LiquidGlass.findVisible(page, "controls");
        if (column instanceof SplitControls && visibleBounds(column, hit)) {
            // The split container ends at the zero-width guideline. Song also has a guideline,
            // but its controls are inset under the artwork and have no split container.
            zone.includeSplitColumn(page.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL,
                    pageBounds.left, pageBounds.right, hit.left, hit.right);
        } else {
            for (String name : SONG_EDGE_ACTIONS) {
                if (visibleBounds(LiquidGlass.findVisible(page, name), hit)) {
                    zone.includeHorizontalSpan(hit.left, hit.right);
                }
            }
        }
        for (String name : TRANSPORT) {
            if (visibleBounds(LiquidGlass.findVisible(controls, name), hit)) zone.includeTransportBottom(hit.bottom);
        }
        for (String name : ACTIONS) {
            if (visibleBounds(LiquidGlass.findVisible(controls, name), hit)) zone.includeActionTop(hit.top);
        }
        return zone.contains(x, y);
    }

    private static boolean visibleBounds(View view, Rect hit) {
        return view != null && view.isShown() && !ImmersivePlayerController.hidesChrome(view) && view.getGlobalVisibleRect(hit);
    }
}
