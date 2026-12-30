package app.southstar21.extension.reddit;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;

import java.util.List;

import kotlin.jvm.functions.Function1;

/**
 * Reddit's own code, whose names differ from build to build: the patch fills each of these in with a
 * call to what it found. As they stand here they do nothing. Whoever calls one catches what it throws.
 */
@SuppressWarnings({"unused", "SameReturnValue"})
public final class Bridge {
    private Bridge() {
    }

    // region Compose

    /** A Compose state holding {@code value}. */
    public static Object newState(Object value) {
        return null;
    }

    public static Object readState(Object state) {
        return null;
    }

    public static void writeState(Object state, Object value) {
    }

    /** The same of any state, one that can't be written too. */
    public static Object value(Object state) {
        return null;
    }

    public static Object emptyModifier() {
        return null;
    }

    public static Object then(Object modifier, Object next) {
        return null;
    }

    /** {@code modifier}, telling {@code told} its coordinates whenever they change. */
    public static Object positioned(Object modifier, Function1<Object, Object> told) {
        return null;
    }

    /** {@code modifier} in a layer that {@code block} sets up. */
    public static Object layer(Object modifier, Function1<Object, Object> block) {
        return null;
    }

    public static void setAlpha(Object layer, float alpha) {
    }

    public static void setTranslationY(Object layer, float px) {
    }

    public static boolean isAttached(Object coordinates) {
        return false;
    }

    /** Width in the high half, height in the low one. */
    public static long size(Object coordinates) {
        return 0;
    }

    /** Where {@code offset} is in the whole of Compose: x's float bits in the high half, y's in the low one. */
    public static long toRoot(Object coordinates, long offset) {
        return 0;
    }

    /** Adds a row to a lazy list that is just being listed. {@code content} is composed for it. */
    public static void addRow(Object list, String key, Object content) {
    }

    /** Composes a view that {@code factory} makes. */
    public static void composeView(Function1<Context, View> factory, Object modifier, Object composer) {
    }

    // endregion

    // region Pages

    public static Object stackOfActivity(Object mainActivity) {
        return null;
    }

    public static Object stackOfScreen(Object bottomNavScreen) {
        return null;
    }

    public static List<?> pages(Object stack) {
        return null;
    }

    public static List<?> overlays(Object stack) {
        return null;
    }

    public static Object screenOf(Object page) {
        return null;
    }

    // endregion

    // region The sidebar

    /** A new row for the sidebar's list, of Reddit's kind with an icon and a line of text: by their ids. */
    public static Object newSidebarRow(int text, int icon) {
        return null;
    }

    /** What a composed row says: Reddit's text, or ours. */
    public static String sidebarText(Object composer, int id) {
        return null;
    }

    /** The painter of a composed row's icon: Reddit's, or the logo's. */
    public static Object sidebarIcon(int id, int changed, Object composer) {
        return null;
    }

    /** Closes the sidebar if {@code view} is what holds it, and says whether it is. */
    public static boolean closeDrawer(Object view) {
        return false;
    }

    // endregion

    // region Tabs

    /** The number of a badge, -1 for a dot, 0 for none. */
    public static int badge(Object badge) {
        return 0;
    }

    public static Object itemLabel(Object item) {
        return null;
    }

    public static Object listLabel(Object tabInList) {
        return null;
    }

    /** Which of Reddit's tabs a click opens, or null if it's none of them. */
    public static Object tabOf(Object click) {
        return null;
    }

    /** The drawable of one of Reddit's icon objects, or 0 for anything else. */
    public static int iconId(Object icon) {
        return 0;
    }

    // endregion

    // region The account's picture

    /** Null without an account, or without a picture. */
    public static Object userPicture(Object account) {
        return null;
    }

    public static Object snoovatar(Object account) {
        return null;
    }

    /** Loads the picture at {@code url}, the way Reddit loads its own. */
    public static void load(Context context, String url, ImageView into) {
    }

    // endregion
}
