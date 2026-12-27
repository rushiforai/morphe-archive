package dev.jason.gboardpatches.extension.vietextras;

import android.content.Context;
import android.graphics.Color;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

/**
 * Sticker button at the start of the emoji panel's category bar, before the recent emoji.
 *
 * <p>The whole bar gets a little smaller, just enough to leave room for one more icon at its start.
 * So no icon is pushed out, whether all of them fit in or the bar can be scrolled. Nothing else is
 * touched, since Gboard ignores or undoes changes to its layout. Everything is found by size and
 * place, since Gboard's names for it change. If it is not found, the panel stays as it is.
 */
final class EmojiBar {
    private static final int LOOK_MS = 90;
    private static final int LOOKS = 14;
    /** While the panel is on screen without the button, it is worth another look now and then. */
    private static final int AGAIN_MS = 400;

    private static final class Bar {
        ImageView button;
        ViewGroup host;
        int size;
    }

    private static final Map<View, Bar> BARS = new HashMap<>();
    private static final Map<Class<?>, Boolean> EMOJI_CLASSES = new HashMap<>();
    private static final int[] A = new int[2];
    private static final int[] B = new int[2];
    /** Changes with every panel, so that a search for an earlier one ends. */
    private static int session;
    /** A search is on its way, up to this time. */
    private static long searching;
    private static ImageView pressed;
    private static String status = "not looked for yet";
    /** What is around the place of the bar, for the check report. */
    private static String around = "";

    private EmojiBar() {
    }

    static String describe() {
        StringBuilder out = new StringBuilder(status);
        for (Map.Entry<View, Bar> entry : BARS.entrySet()) {
            View strip = entry.getKey();
            Bar bar = entry.getValue();
            if (!strip.isShown()) continue;
            strip.getLocationInWindow(A);
            bar.button.getLocationInWindow(B);
            out.append("; bar ").append(A[0]).append('+').append(strip.getWidth())
                    .append(" scale ").append(strip.getScaleX())
                    .append(" button ").append(B[0]).append(',').append(B[1])
                    .append('+').append(bar.size)
                    .append(bar.button.isShown() ? "" : " hidden");
        }
        return out.append(around).toString();
    }

    /** Another key area is shown, or the same one for another text field. Never while drawing. */
    static void show(View keys) {
        session++;
        for (Iterator<Map.Entry<View, Bar>> it = BARS.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<View, Bar> entry = it.next();
            if (!entry.getKey().isAttachedToWindow() && BARS.size() > 2) {
                remove(entry.getKey(), entry.getValue());
                it.remove();
            }
        }
        if (KeyboardHost.isLetters(keys)) return;
        boolean wanted = wanted(keys);
        for (Iterator<Map.Entry<View, Bar>> it = BARS.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<View, Bar> entry = it.next();
            if (!entry.getKey().isAttachedToWindow() || wanted) continue;
            remove(entry.getKey(), entry.getValue());
            it.remove();
        }
        if (wanted) look(keys, session, 0);
        else status = "switched off, or not a text field";
    }

    /** Also where the app takes no pictures: the panel says so, while a missing button does not. */
    private static boolean wanted(View keys) {
        return ExtrasSettings.emojiBar(keys.getContext())
                && KeyboardHost.isPlainText(KeyboardHost.editorInfo(keys));
    }

    /** The bar and the emoji appear a moment after the panel. */
    private static void look(View keys, int current, int looks) {
        if (current != session) return;
        searching = 0;
        if (!KeyboardHost.isKeyArea(keys)) return;
        if (KeyboardHost.isLetters(keys)) {
            status = "letters";
            return;
        }
        try {
            if (isEmoji(keys)) {
                View strip = findStrip(keys);
                if (strip != null) {
                    if (BARS.get(strip) == null) add(strip);
                    return;
                }
                status = "emoji, but no bar";
                if (looks == LOOKS && around.isEmpty()) around = describeTop(keys);
            } else {
                status = "no emoji panel";
            }
        } catch (RuntimeException e) {
            Diagnostics.error("emoji bar", e);
            return;
        }
        if (looks < LOOKS) {
            // Mostly it is there soon. Later on it is not worth many frames.
            long wait = looks < 6 ? LOOK_MS : LOOK_MS * 3;
            searching = SystemClock.uptimeMillis() + 2 * wait;
            KeyboardHost.MAIN.postDelayed(() -> look(keys, current, looks + 1), wait);
        } else {
            searching = SystemClock.uptimeMillis() + AGAIN_MS;
        }
    }

    /**
     * The panel can change without another key area coming up, as from GIF back to emoji. Cheap for
     * all frames but the few that have to look.
     */
    private static void lookAgain(View keys) {
        long now = SystemClock.uptimeMillis();
        if (now < searching) return;
        for (Map.Entry<View, Bar> entry : BARS.entrySet()) if (entry.getKey().isShown()) return;
        searching = now + 2 * AGAIN_MS;
        if (KeyboardHost.isLetters(keys) || !wanted(keys)) return;
        int current = ++session;
        // Not in the middle of drawing, and once more after what this frame has begun is done.
        KeyboardHost.MAIN.postDelayed(() -> look(keys, current, LOOKS - 1), AGAIN_MS / 4);
    }

    /** Everything as Gboard made it, for another mode. Never while drawing. */
    static void removeAll() {
        session++;
        for (Map.Entry<View, Bar> entry : BARS.entrySet()) remove(entry.getKey(), entry.getValue());
        BARS.clear();
        pressed = null;
    }

    /** The keyboard with these views is gone. */
    static void forget() {
        session++;
        BARS.clear();
        pressed = null;
    }

    // Finding

    private static boolean isEmoji(View keys) {
        return hasEmojiClass(keys, new int[]{500}) || countCells(keys, keys.getWidth(), 0) >= 18;
    }

    private static boolean hasEmojiClass(View view, int[] left) {
        if (view.getVisibility() != View.VISIBLE || left[0]-- <= 0) return false;
        Class<?> type = view.getClass();
        Boolean emoji = EMOJI_CLASSES.get(type);
        if (emoji == null) {
            String name = type.getName().toLowerCase(Locale.ROOT);
            emoji = name.contains("emoji") && !name.contains("kitchen");
            EMOJI_CLASSES.put(type, emoji);
        }
        if (emoji) return true;
        if (!(view instanceof ViewGroup)) return false;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            if (hasEmojiClass(group.getChildAt(i), left)) return true;
        }
        return false;
    }

    /** Small squares, 5 to 9 in a row. Stickers and GIFs are larger, emoticons wider. */
    private static int countCells(View view, int width, int depth) {
        if (view.getVisibility() != View.VISIBLE || depth > 12) return 0;
        int w = view.getWidth();
        int h = view.getHeight();
        if (w > width * 0.08f && w < width * 0.205f && Math.abs(w - h) < 0.45f * w) return 1;
        if (!(view instanceof ViewGroup)) return 0;
        ViewGroup group = (ViewGroup) view;
        int count = 0;
        for (int i = 0; i < group.getChildCount(); i++) {
            count += countCells(group.getChildAt(i), width, depth + 1);
        }
        return count;
    }

    /** The row of categories at the top of the keyboard that can be moved sideways. */
    private static View findStrip(View keys) {
        int top = KeyboardHost.toolbarTop(keys);
        View[] best = new View[1];
        findStrip(keys.getRootView(), top, keys.getWidth(), best, 0);
        return best[0];
    }

    private static void findStrip(View view, int top, int width, View[] best, int depth) {
        if (view.getVisibility() != View.VISIBLE || depth > 30 || !(view instanceof ViewGroup)) {
            return;
        }
        ViewGroup group = (ViewGroup) view;
        int height = view.getHeight();
        if (height >= KeyboardHost.dp(view, 24) && height <= KeyboardHost.dp(view, 72)
                && view.getWidth() >= width * 0.3f && isScroller(view)) {
            view.getLocationInWindow(A);
            int middle = A[1] + height / 2;
            if (middle > top && middle < top + KeyboardHost.dp(view, 72)) {
                int items = items(group).getChildCount();
                if (items >= 4 && (best[0] == null
                        || items > items((ViewGroup) best[0]).getChildCount())) {
                    best[0] = view;
                }
                return;
            }
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            findStrip(group.getChildAt(i), top, width, best, depth + 1);
        }
    }

    private static boolean isScroller(View view) {
        if (view instanceof HorizontalScrollView || view.canScrollHorizontally(1)
                || view.canScrollHorizontally(-1)) {
            return true;
        }
        for (Class<?> c = view.getClass(); c != null && c != View.class; c = c.getSuperclass()) {
            if (c.getSimpleName().equals("RecyclerView")) return true;
        }
        return false;
    }

    /** Names and places of what is in the row where the bar should be. Never what it shows. */
    private static String describeTop(View keys) {
        StringBuilder out = new StringBuilder("; top ");
        int top = KeyboardHost.toolbarTop(keys);
        out.append(top);
        describeTop(keys.getRootView(), top, new int[]{40}, 0, out);
        return out.toString();
    }

    private static void describeTop(
            View view, int top, int[] left, int depth, StringBuilder out) {
        if (view.getVisibility() != View.VISIBLE || depth > 30 || left[0] <= 0) return;
        int height = view.getHeight();
        if (height > 0 && height <= KeyboardHost.dp(view, 80)) {
            view.getLocationInWindow(A);
            if (A[1] + height < top || A[1] > top + KeyboardHost.dp(view, 80)) return;
            left[0]--;
            out.append("\n  ").append(depth).append(' ').append(view.getClass().getName())
                    .append(' ').append(A[0]).append(',').append(A[1]).append(' ')
                    .append(view.getWidth()).append('x').append(height)
                    .append(view instanceof ViewGroup
                            ? " holds " + ((ViewGroup) view).getChildCount() : "")
                    .append(isScroller(view) ? " scrolls" : "");
        }
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            describeTop(group.getChildAt(i), top, left, depth + 1, out);
        }
    }

    /** The view that holds the single icons. */
    private static ViewGroup items(ViewGroup strip) {
        ViewGroup group = strip;
        while (group.getChildCount() == 1 && group.getChildAt(0) instanceof ViewGroup) {
            group = (ViewGroup) group.getChildAt(0);
        }
        return group;
    }

    /** From one icon to the next. */
    private static int pitch(View strip) {
        ViewGroup items = items((ViewGroup) strip);
        int min = KeyboardHost.dp(strip, 26);
        int max = KeyboardHost.dp(strip, 60);
        int distance = Math.abs(items.getChildAt(2).getLeft() - items.getChildAt(1).getLeft());
        if (distance >= min && distance <= max) return distance;
        int width = items.getChildAt(1).getWidth();
        return width >= min && width <= max ? width : KeyboardHost.dp(strip, 32);
    }

    // Adding

    private static void add(View strip) {
        Bar bar = new Bar();
        bar.host = host(strip);
        if (bar.host == null) {
            status = "no place for the button in " + strip.getClass().getName();
            return;
        }
        Context context = strip.getContext();
        KeyboardTheme theme = KeyboardTheme.current(context);
        bar.size = pitch(strip);
        bar.button = PanelIcons.button(context, PanelIcons.glyph(PanelIcons.STICKER_FILLED,
                        KeyboardTheme.withAlpha(theme.text, 120), KeyboardHost.dp(strip, 17)),
                Color.TRANSPARENT, KeyboardTheme.withAlpha(theme.text, 40), "Sticker",
                v -> KeyboardHost.attempt("sticker button", StickerPanel::openSoon));
        // Constraint layouts insist on ids.
        bar.button.setId(View.generateViewId());
        bar.host.addView(bar.button, new ViewGroup.LayoutParams(bar.size, bar.size));
        bar.button.setVisibility(View.INVISIBLE);
        BARS.put(strip, bar);
        around = "";
        status = "in " + strip.getClass().getName() + " / " + bar.host.getClass().getName()
                + ", size " + bar.size;
        strip.invalidate();
    }

    private static void remove(View strip, Bar bar) {
        bar.host.removeView(bar.button);
        strip.setScaleX(1);
        strip.setScaleY(1);
    }

    /** Something around the bar that lets its children be placed freely. */
    private static ViewGroup host(View strip) {
        ViewGroup fallback = null;
        View view = strip;
        while (view.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) view.getParent();
            if (parent.getHeight() > KeyboardHost.dp(strip, 130)
                    || parent.getClass().getSimpleName().endsWith("Holder")) {
                break;
            }
            if (parent instanceof FrameLayout && !(parent instanceof HorizontalScrollView)) {
                return parent;
            }
            if (fallback == null && !(parent instanceof LinearLayout) && !isScroller(parent)) {
                fallback = parent;
            }
            view = parent;
        }
        return fallback;
    }

    // Following

    /** Before each frame: Gboard moves the bar, and hides it when the search field opens. */
    static void onFrame(View keys) {
        for (Map.Entry<View, Bar> entry : BARS.entrySet()) sync(entry.getKey(), entry.getValue());
        if (keys != null) lookAgain(keys);
    }

    private static void sync(View strip, Bar bar) {
        if (!strip.isAttachedToWindow() || !bar.button.isAttachedToWindow()) return;
        int width = strip.getWidth();
        boolean shown = strip.isShown() && width > bar.size * 2;
        int visibility = shown ? View.VISIBLE : View.INVISIBLE;
        if (bar.button.getVisibility() != visibility) bar.button.setVisibility(visibility);
        // Its right end stays where it is, and its left end moves by one icon.
        float scale = shown ? 1 - (float) bar.size / width : 1;
        if (strip.getScaleX() != scale) {
            strip.setPivotX(width);
            strip.setPivotY(strip.getHeight() / 2f);
            strip.setScaleX(scale);
            strip.setScaleY(scale);
        } else if (strip.getPivotX() != width) {
            strip.setPivotX(width);
        }
        if (!shown) return;
        strip.getLocationInWindow(A);
        bar.host.getLocationInWindow(B);
        float x = A[0] - bar.size - B[0];
        float y = A[1] - B[1] + (strip.getHeight() * scale - bar.size) / 2f;
        if (bar.button.getX() != x) bar.button.setX(x);
        if (bar.button.getY() != y) bar.button.setY(y);
        if (bar.button.getAlpha() != strip.getAlpha()) bar.button.setAlpha(strip.getAlpha());
    }

    /** Gboard handles all touches on its toolbar itself, so take ours first. True if it was. */
    static boolean onTouch(View view, MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            pressed = null;
            for (Bar bar : BARS.values()) if (isOn(bar.button, view, event)) pressed = bar.button;
            if (pressed != null) pressed.setPressed(true);
            return pressed != null;
        }
        if (pressed == null) return false;
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            ImageView button = pressed;
            pressed = null;
            button.setPressed(false);
            if (action == MotionEvent.ACTION_UP && isOn(button, view, event)) button.performClick();
        }
        return true;
    }

    private static boolean isOn(View button, View view, MotionEvent event) {
        if (!button.isShown() || button.getAlpha() < 0.5f
                || button.getRootView() != view.getRootView()) {
            return false;
        }
        view.getLocationInWindow(A);
        button.getLocationInWindow(B);
        float x = A[0] + event.getX() - B[0];
        float y = A[1] + event.getY() - B[1];
        return x >= 0 && y >= 0 && x < button.getWidth() && y < button.getHeight();
    }
}
