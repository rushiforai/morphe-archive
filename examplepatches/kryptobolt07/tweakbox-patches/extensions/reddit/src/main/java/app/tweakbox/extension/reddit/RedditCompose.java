package app.tweakbox.extension.reddit;

import android.content.Context;
import android.view.View;

import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;

/**
 * Reddit's own Compose host and design-system components. Every method is replaced at patch time by the settings
 * patch, which every patch with UI depends on.
 */
final class RedditCompose {
    private RedditCompose() {}

    static Object unit() { throw new AssertionError(); }

    /** A view that draws Compose content inside Reddit's theme. */
    static View create(Context context) { throw new AssertionError(); }

    static void content(View host, Function2<Object, Integer, Object> slot) { throw new AssertionError(); }

    static void renderBadge(String text, boolean brand, Object composer) { throw new AssertionError(); }

    /** Reddit's list row with a switch at its end. */
    static void renderToggle(Function2<Object, Integer, Object> title, boolean checked,
                             Function1<Boolean, Object> change, Object composer) { throw new AssertionError(); }

    /** Reddit's checkbox with a label slot. */
    static void renderCheckbox(boolean checked, Function1<Boolean, Object> change,
                               Function2<Object, Integer, Object> label, Object composer) { throw new AssertionError(); }

    /** Reddit's icon, in the current content colour. */
    static void renderIcon(Object icon, Object composer) { throw new AssertionError(); }

    static void renderAndroidView(Function1<Context, View> factory, Function1<View, Object> update,
                                  Object composer) { throw new AssertionError(); }

    /** The row of Reddit's settings list, with an optional subtitle and leading icon slot. */
    static void renderEntry(String title, String subtitle, Function2<Object, Integer, Object> leading,
                            Function0<Object> click, Object composer) {
        throw new AssertionError();
    }
}
