package app.southstar21.extension.youtubemusic.player;

import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import java.util.Map;
import java.util.WeakHashMap;

import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.litho.LithoPaths;
import app.southstar21.extension.youtubemusic.settings.Settings;

/** Player tweaks: the buttons under the song with only their icons, and dislike left out. */
final class IconOnlyButtons {
    private IconOnlyButtons() {
    }

    private static final String ACTION_BAR_PATH = LithoPaths.VIDEO_ACTION_BAR;

    /** Icons this moved to their button's middle. */
    private static final Map<View, Boolean> centered = new WeakHashMap<>();

    /**
     * Without its label a button keeps more padding after the icon than before it (room YouTube
     * Music leaves for the label), which leaves the icon left of the middle: each icon is moved
     * over to its button's middle.
     */
    static void centerIcons(View view, boolean on) {
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        if (view.isClickable() && group.getChildCount() > 0) {
            View icon = group.getChildAt(0);
            // Only once the label is gone: YouTube Music builds the button again for that (on
            // the next song), and until then the label is still beside the icon. Without it,
            // what's right of the icon is its padding plus the label's small margin.
            int after = view.getWidth() - icon.getRight();
            float density = view.getResources().getDisplayMetrics().density;
            boolean labelGone = after - icon.getLeft() < 16 * density;
            if (on && labelGone) {
                float shift = (view.getWidth() - icon.getWidth()) / 2f - icon.getLeft();
                if (icon.getTranslationX() != shift) icon.setTranslationX(shift);
                centered.put(icon, Boolean.TRUE);
            } else if (centered.remove(icon) != null) {
                icon.setTranslationX(0f);
            }
            return;
        }
        for (int i = 0; i < group.getChildCount(); i++) centerIcons(group.getChildAt(i), on);
    }

    /** The context of the text being built on this thread (Litho builds on several). */
    private static final ThreadLocal<Object> textContext = new ThreadLocal<>();

    /** Called by the patch right before a Litho text component builds its text. */
    static void lithoTextContext(Object context) {
        textContext.set(context);
    }

    /**
     * Called by the patch with the text a Litho text component just built. Returns what to show:
     * nothing for the buttons under the song with icon-only buttons on, so YouTube Music lays
     * each button out around its icon alone.
     */
    static CharSequence lithoText(CharSequence text) {
        try {
            if (!PlayerTweaksPatch.isIncluded() || text == null || text.length() == 0 || !Settings.iconOnlyButtons()) return text;
            Object context = textContext.get();
            if (context == null) return text;
            CharSequence path = LithoPaths.path(context);
            // The buttons under the song, labels and counts alike; the bar is its own component.
            return path != null && startsWith(path, ACTION_BAR_PATH) ? "" : text;
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Litho text", t);
            return text;
        }
    }

    private static String[] getters;
    /** An icon's size in the button bar, as the server gives it (an ImageType's width). */
    private static volatile Object iconSize;

    /**
     * Called by the patch with the layout style YouTube Music is about to give a component, the
     * component's context set just before, and the component's layout node. Returns the style
     * to use, or null for none. With icon-only buttons, under the button bar: no style for the
     * labels (their margin goes), no minimum width for the buttons, and the like button's
     * animation in a box the size of the other icons (the animation is drawn larger than its box,
     * centered, as before).
     */
    static Object layoutStyle(Object original, Object node) {
        Object style = original;
        try {
            if (PlayerTweaksPatch.isIncluded() && style != null) {
                Object context = textContext.get();
                ButtonOrder.styling(context == null ? null : LithoPaths.path(context), node);
            }
            return iconOnlyStyle(style);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Layout style", t);
            return style;
        }
    }

    private static Object iconOnlyStyle(Object style) {
        try {
            if (!PlayerTweaksPatch.isIncluded() || style == null || !Settings.iconOnlyButtons()) return style;
            Object context = textContext.get();
            CharSequence path = context == null ? null : LithoPaths.path(context);
            if (path == null || !startsWith(path, ACTION_BAR_PATH)) return style;
            if (endsWith(path, "|TextType|")) return null;
            if (getters == null) {
                String names = PlayerTweaksPatch.layoutStyleGetters();
                getters = names.isEmpty() ? new String[0] : names.split(",");
            }
            if (getters.length != 5) return style;
            boolean image = endsWith(path, "|ImageType|");
            boolean likeBox = !image && isLikeBox(path.toString());
            Class<?>[] interfaces = style.getClass().getInterfaces();
            if (interfaces.length == 0) return style;
            return java.lang.reflect.Proxy.newProxyInstance(style.getClass().getClassLoader(), interfaces,
                    (proxy, method, args) -> {
                        String name = method.getName();
                        if (args == null || args.length == 0) {
                            if (name.equals(getters[4])) return false;
                            if (likeBox && iconSize != null) {
                                if (name.equals(getters[0]) || name.equals(getters[2])) return true;
                                if (name.equals(getters[1]) || name.equals(getters[3])) return iconSize;
                            }
                        }
                        Object result = method.invoke(style, args);
                        if (image && name.equals(getters[1]) && result != null) iconSize = result;
                        return result;
                    });
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Layout style", t);
            return style;
        }
    }

    private static final String LIKE_ICON_PATH = "|" + LithoPaths.ANIMATED_LIKE_ICON;
    /** The like and dislike pill's halves: "...|video_action_button_pill.eml-fe|id|" and three containers. */
    private static final String PILL_PATH = "|" + LithoPaths.VIDEO_ACTION_BUTTON_PILL;
    private static final String HALF_SUFFIX = "|ContainerType|ContainerType|ContainerType|";
    private static final byte[] THUMB_DOWN = "thumb_down".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);

    /**
     * Called by the component filter for each Litho component built. True for the halves of the
     * like and dislike pill, while the dislike button is hidden: {@link #hide} tells them apart
     * by their data (their paths are the same).
     */
    static boolean mayHide(Object context) {
        try {
            if (!PlayerTweaksPatch.isIncluded() || !Settings.hideDislike()) return false;
            CharSequence path = LithoPaths.path(context);
            if (path == null || !startsWith(path, ACTION_BAR_PATH) || !endsWith(path, HALF_SUFFIX)) return false;
            String text = path.toString();
            int pill = text.lastIndexOf(PILL_PATH);
            if (pill < 0) return false;
            // Right under the pill: its name, its id, then the three containers.
            int bars = 0;
            for (int i = pill + 1; i < text.length(); i++) if (text.charAt(i) == '|') bars++;
            return bars == 5;
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Hide dislike", t);
            return false;
        }
    }

    /**
     * The dislike half: its data names its icon (thumb_down, outlined or filled), and unlike the
     * like half (whose data names it too) it has no like animation. The line between the halves
     * goes too: the only one with next to no data.
     */
    static boolean hide(Object context, byte[] data) {
        try {
            if (data == null || !mayHide(context)) return false;
            if (contains(data, LIKE_ANIMATION)) return false;
            return contains(data, THUMB_DOWN) || data.length <= DIVIDER_MAX_BYTES;
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Hide dislike", t);
            return false;
        }
    }

    private static final byte[] LIKE_ANIMATION =
            "like-button-animation".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);
    /** The line between the halves has only its size and color (42 bytes on 9.46.51). */
    private static final int DIVIDER_MAX_BYTES = 64;

    private static boolean contains(byte[] data, byte[] wanted) {
        outer:
        for (int i = 0; i <= data.length - wanted.length; i++) {
            for (int k = 0; k < wanted.length; k++) {
                if (data[i + k] != wanted[k]) continue outer;
            }
            return true;
        }
        return false;
    }

    private static boolean endsWith(CharSequence text, String suffix) {
        int start = text.length() - suffix.length();
        if (start < 0) return false;
        for (int i = 0; i < suffix.length(); i++) {
            if (text.charAt(start + i) != suffix.charAt(i)) return false;
        }
        return true;
    }

    /** The like animation's box: the container right under animated_like_icon ("...eml-fe|id|ContainerType|"). */
    private static boolean isLikeBox(String path) {
        int start = path.lastIndexOf(LIKE_ICON_PATH);
        if (start < 0) return false;
        String rest = path.substring(start + 1);
        int bars = 0;
        for (int i = 0; i < rest.length(); i++) if (rest.charAt(i) == '|') bars++;
        return bars == 3 && rest.endsWith("|ContainerType|");
    }

    /** Without copying the path: this runs for every text YouTube Music builds. */
    private static boolean startsWith(CharSequence text, String prefix) {
        if (text.length() < prefix.length()) return false;
        for (int i = 0; i < prefix.length(); i++) {
            if (text.charAt(i) != prefix.charAt(i)) return false;
        }
        return true;
    }
}
