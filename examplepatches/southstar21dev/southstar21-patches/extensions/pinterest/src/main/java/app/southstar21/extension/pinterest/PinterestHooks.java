package app.southstar21.extension.pinterest;

import android.app.Activity;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import app.southstar21.extension.pinterest.bar.ListRoom;
import app.southstar21.extension.pinterest.bar.PinterestApp;
import app.southstar21.extension.pinterest.bar.PinterestNavBar;
import app.southstar21.extension.shared.community.ThemeLinks;
import app.southstar21.extension.shared.menu.PatchesMenu;

/** What the patches call from Pinterest's own code. None of it may take the app down. */
@SuppressWarnings("unused")
public final class PinterestHooks {
    public static final String TAG = "southstar21";

    private PinterestHooks() {
    }

    /** The main activity has set its layout; nothing in it is in use yet. */
    public static void onPageSet(Activity activity) {
        try {
            PinterestNavBar.onPageSet(activity);
            ThemeLinks.follow(activity, (page, id) -> PatchesMenu.openTheme(page, PinterestApp.MENU, id));
        } catch (Throwable t) {
            Log.e(TAG, "Page hook failed", t);
        }
    }

    /** FloatingBottomNavBar is in the window: from the first frame, and again after a recreation. */
    public static void onBarAttached(ViewGroup bar) {
        try {
            PinterestNavBar.onAttached(bar);
        } catch (Throwable t) {
            Log.e(TAG, "Bar hook failed", t);
        }
    }

    /** The bar marked another tab as the selected one, by a tap or because a page asked for it. */
    public static void onTabSelected(ViewGroup bar) {
        try {
            PinterestNavBar.onSelected(bar);
        } catch (Throwable t) {
            Log.e(TAG, "Selection hook failed", t);
        }
    }

    /**
     * A touch on the bar, before Pinterest shares it out between the tabs and the page behind: -1 leaves
     * it to Pinterest, 0 or 1 is the answer the bar gives instead.
     */
    public static int onBarTouch(ViewGroup bar, MotionEvent event) {
        try {
            return PinterestNavBar.touch(bar, event);
        } catch (Throwable t) {
            Log.e(TAG, "Touch hook failed", t);
            return PinterestNavBar.THEIRS;
        }
    }

    /** Every background the bar gives itself, its tab row and its divider: a color or a scrim. */
    public static void setBarBackground(View view, Drawable background) {
        try {
            if (PinterestNavBar.keepBackground(view, background)) return;
        } catch (Throwable t) {
            Log.e(TAG, "Background hook failed", t);
        }
        view.setBackground(background);
    }

    /**
     * The height pages keep free at their end, from the bar's own height, in pixels. Everything
     * that asks Pinterest where the bar starts (lists, toasts, menus) gets its answer from this.
     */
    public static int reservedHeight(int height) {
        try {
            return PinterestNavBar.reserved(height);
        } catch (Throwable t) {
            Log.e(TAG, "Height hook failed", t);
            return height;
        }
    }

    /** A list's padding, which has the bar's height built in on some pages. */
    public static void setListPadding(View list, int start, int top, int end, int bottom) {
        try {
            ListRoom.setPadding(list, start, top, end, bottom);
        } catch (Throwable t) {
            Log.e(TAG, "List hook failed", t);
            list.setPaddingRelative(start, top, end, bottom);
        }
    }

    /** Any page has its views, before they are first laid out. */
    public static void onPageCreated(View page) {
        try {
            ListRoom.onPageCreated(page);
        } catch (Throwable t) {
            Log.e(TAG, "Page room hook failed", t);
        }
    }

    /** Pinterest is about to take its bar away because a page scrolls: true if it leaves that to ours. */
    public static boolean scrollIsOurs() {
        try {
            return PinterestNavBar.scrollIsOurs();
        } catch (Throwable t) {
            Log.e(TAG, "Scroll hook failed", t);
            return false;
        }
    }

    /** The gap under the banner with suggestions on a board, over Pinterest's bar or without it, in px. */
    public static float bannerGap(float gap) {
        try {
            return ListRoom.bannerGap(gap);
        } catch (Throwable t) {
            Log.e(TAG, "Banner hook failed", t);
            return gap;
        }
    }

    /** What Pinterest adds to that gap for its bar while there is one, in px. */
    public static float bannerBar(float height) {
        try {
            return ListRoom.bannerBar(height);
        } catch (Throwable t) {
            Log.e(TAG, "Banner hook failed", t);
            return height;
        }
    }

    /** How long Pinterest puts off filling its bar at a start, in ms: ours has no tabs to open until then. */
    public static long barDelay(long delay) {
        try {
            return PinterestNavBar.barDelay(delay);
        } catch (Throwable t) {
            Log.e(TAG, "Start hook failed", t);
            return delay;
        }
    }

    /** Pinterest's Settings page has its views. */
    public static void onSettingsPage(View page) {
        try {
            SettingsRow.add(page, Res.activity(page.getContext()));
        } catch (Throwable t) {
            Log.e(TAG, "Settings hook failed", t);
        }
    }
}
