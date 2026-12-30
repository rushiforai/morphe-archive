package app.southstar21.extension.shared.bar;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.util.Log;
import android.view.View;

import java.util.List;

/**
 * What the navigation bar kit has to know about the app it is in. One per app, handed to
 * {@link BarKit#init}. Only the first three have no answer of their own.
 */
public abstract class BarApp {
    /** The app's name as its users know it, for the kit's sentences. */
    public abstract String name();

    /**
     * The app's letter in shared codes (SS21-<b>R</b>G1-...), one of {@link LookCode#APPS}. It keeps
     * one app's looks out of another's garage.
     */
    public abstract char codeLetter();

    /**
     * The tabs the previews show: the app's own icons and names. Never anything of the user's: a
     * stand-in for a profile picture, and no badges, since people share pictures of their settings.
     */
    public abstract List<BarTab> previewTabs(Activity activity);

    /** Where the settings are kept. */
    public SharedPreferences settings(Context application) {
        return application.getSharedPreferences("southstar21_patches", Context.MODE_PRIVATE);
    }

    /** Where bookkeeping is kept (saved looks, what was seen), which a reset of the settings leaves alone. */
    public SharedPreferences state(Context application) {
        return application.getSharedPreferences("southstar21_patches_state", Context.MODE_PRIVATE);
    }

    /** Whether the app is dark now, if it has a theme setting of its own; the phone's by default. */
    public boolean dark(Context context) {
        int night = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return night == Configuration.UI_MODE_NIGHT_YES;
    }

    /**
     * Whether the garages and their cards are dark. As {@link #dark} by default, like the settings menu
     * they are opened from.
     */
    public boolean garageDark(Context context) {
        return dark(context);
    }

    /**
     * Whether the place the app gives the bar keeps its own distance to what's under it. The live bar then
     * stands at its host's very bottom, and the garage doesn't offer the space under it.
     */
    public boolean padsBelow() {
        return false;
    }

    /** The round button beside the bar in the previews, as the app would have it now, or null for none ({@link FloatingBar#setSide}). */
    public BarSide previewSide(Activity activity) {
        return null;
    }

    /** The app's own switches for what the bar does, after the kit's in the menu and with them in a reset. */
    public List<Setting> ownBehavior() {
        return java.util.Collections.emptyList();
    }

    /** The bar's color for badges. */
    public int badgeColor(boolean dark) {
        return 0xFFFF3B30;
    }

    /**
     * The bar's own color, opaque: the solid pill, and what the glass is tinted with. The user's Tint is
     * mixed into it. 0 for the kit's near black and near white. Asked while drawing: keep it quick, and call
     * {@link FloatingBar#refresh} when it changes.
     */
    public int surface(boolean dark) {
        return 0;
    }

    /**
     * The color of the app's pages at the bottom of the screen, opaque: what they fade to behind the bar. 0
     * for black and white. As {@link #surface}.
     */
    public int page(boolean dark) {
        return 0;
    }

    /** The icons' color on the solid and the glass bar, 0 for the kit's white or near black. As {@link #surface}. */
    public int ink(boolean dark, boolean selected) {
        return 0;
    }

    /** Whether the garage offers a setting (by key). One the app can't do is left out; codes still carry it. */
    public boolean offers(String settingKey) {
        return true;
    }

    /**
     * Whether the glass has to stand down for something else that is on in the app now, by its own
     * compatibility rules. The live bar is plain Solid then; previews still show what's picked.
     */
    public boolean glassYields() {
        return false;
    }

    /**
     * Whether {@code view} is a sheet or the dim area around one, over the page in the same window.
     * Scrolling in it doesn't shrink or hide the bar.
     */
    public boolean isSheet(View view) {
        return false;
    }

    /**
     * Whether {@code view} scrolls what it draws without moving a view or reporting a scroll, as
     * Compose does: over it the finger's travel alone shrinks or hides the bar. Compose is known by its
     * class name; an app whose build renamed it has to say so here (or call {@link FloatingBar#onScroll}).
     */
    public boolean scrollsInside(View view) {
        return view.getClass().getName().contains("ComposeView");
    }

    /**
     * Whether {@code view}, or what it draws under the finger, can scroll up or down at all. Asked at most
     * once a gesture and only on pages that scroll inside a view (see {@link #scrollsInside}): on a page too
     * short to scroll a swipe leaves the bar as it is. An app whose pages don't tell has to return true.
     */
    public boolean canScroll(View view) {
        return view.canScrollVertically(1) || view.canScrollVertically(-1);
    }

    /** A part of the bar stopped working and stands down ("Floating bar", "Refraction"...). */
    public void report(String part, Throwable error) {
        Log.e(BarKit.TAG, part + " stopped", error);
    }

    /** What glass is drawing now, in a few words, for a crash report. Only when it changes. */
    public void crashContext(String text) {
    }
}
