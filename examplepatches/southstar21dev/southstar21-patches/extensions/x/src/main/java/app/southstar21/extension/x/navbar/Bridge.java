package app.southstar21.extension.x.navbar;

import android.content.Context;
import android.view.View;

import java.util.List;
import java.util.Map;
import java.util.Set;

import kotlin.jvm.functions.Function1;

/**
 * What we need of X's obfuscated code. The Navigation bar patch gives each method its body, with
 * the names X has in the version being patched; unpatched they answer nothing. Anything of X's own is
 * an Object here.
 */
@SuppressWarnings("unused")
public final class Bridge {
    private Bridge() {
    }

    /** Kotlin's Unit, which a Kotlin function without a result returns. X renames its field. */
    public static Object unit() {
        return null;
    }

    // region Compose

    /** A new Compose state holding {@code value}. */
    public static Object newState(Object value) {
        return null;
    }

    /** What a state holds. Read while X composes its bar, a later change composes the bar again. */
    public static Object readState(Object state) {
        return null;
    }

    public static void writeState(Object state, Object value) {
    }

    /**
     * X's own step from Compose's size to the height that {@code height} takes. The bar's height
     * listener can't be told a size itself: it casts what it gets to an Integer.
     */
    public static Function1<?, ?> sizeListener(Function1<?, ?> height) {
        return null;
    }

    /** Compose's modifier that changes nothing. */
    public static Object emptyModifier() {
        return null;
    }

    /** {@code modifier} that also tells {@code listener} the size (Compose's IntSize) of what it's put on. */
    public static Object onSized(Object modifier, Function1<?, ?> listener) {
        return modifier;
    }

    /** {@code modifier} with a layer of its own: drawing again what's in it leaves everything around it alone. */
    public static Object ownLayer(Object modifier, Function1<?, ?> nothing) {
        return modifier;
    }

    /** From inside such a layer's own function: how large and how clear what's in it is drawn. */
    public static void layer(Object layer, float scale, float alpha) {
    }

    /** {@code modifier} with {@code dp} of its end left free. */
    public static Object endPadding(Object modifier, float dp) {
        return modifier;
    }

    /** {@code modifier} one step further up among what overlaps it. */
    public static Object raised(Object modifier) {
        return modifier;
    }

    /** {@code modifier} with what X keeps free beside its own bar. */
    public static Object sides(Object modifier) {
        return modifier;
    }

    /**
     * Puts a view into the page X is composing. X keeps only those of Compose's defaults it uses itself, and the
     * one for {@code modifier} is gone: it's never null, and {@code defaults} is 0.
     */
    public static void androidView(Function1<?, ?> factory, Object modifier, Function1<?, ?> update,
                                   Object composer, int changed, int defaults) {
    }

    /** A view that X's composables can be shown in. It takes X's theme from the page it stands in. */
    public static View composeView(Context context) {
        return null;
    }

    /** Shows {@code content}, a composable, in a {@link #composeView}. */
    public static void setContent(View view, Object content) {
    }

    // endregion
    // region Tabs

    /** The tabs, in the bar's order, with each one's data. */
    public static Map<?, ?> tabData(Object badges) {
        return null;
    }

    public static int badge(Object data) {
        return 0;
    }

    public static boolean unread(Object data) {
        return false;
    }

    /** Every tab X knows, shown or not. */
    public static List<?> allTabs() {
        return null;
    }

    /** The string resource of a tab's name. */
    public static int label(Object tab) {
        return 0;
    }

    /** The drawable of a tab. */
    public static int icon(Object tab) {
        return 0;
    }

    public static int selectedIcon(Object tab) {
        return 0;
    }

    /** Grok's drawable in the glass bar, selected or not. */
    public static int grokIcon() {
        return 0;
    }

    /** The drawable of one of X's icon objects. */
    public static int iconId(Object icon) {
        return 0;
    }

    /** X's colors right now. Only while X composes. */
    public static Object palette(Object composer) {
        return null;
    }

    public static boolean isLight(Object palette) {
        return false;
    }

    // Compose packs a color into a long: see Packed.
    public static long ink(Object palette) {
        return 0;
    }

    public static long background(Object palette) {
        return 0;
    }

    public static long accent(Object palette) {
        return 0;
    }

    // endregion
    // region Backdrop

    /** What X records of the page for its glass. */
    public static List<?> areas(Object haze) {
        return null;
    }

    /** Who wants the page recorded at all: X does nothing for its glass while nobody does. */
    public static Set<Object> demand(Object haze) {
        return null;
    }

    /** Who shows an area. X records it only while someone does. */
    public static Set<Object> watchers(Object area) {
        return null;
    }

    /** An area's recording (an android.graphics.RenderNode), or null while there's none. */
    public static Object renderNode(Object area) {
        return null;
    }

    /** How often an area was recorded. */
    public static long recordings(Object area) {
        return 0;
    }

    // Compose packs two floats into a long: see Packed.
    public static long placeInPage(Object area) {
        return 0;
    }

    // endregion
}
