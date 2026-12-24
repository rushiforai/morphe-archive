package dev.jason.gboardpatches.extension.vietextras;

import android.content.Context;
import android.graphics.Color;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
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
 * <p>The whole bar moves aside by one icon, wherever Gboard puts it: the search field before it grows
 * and shrinks. Nothing else is touched, since Gboard ignores or undoes changes to its layout. At its
 * end the bar moves back, or the last icon could not be reached. Everything is found by size and
 * place, since Gboard's names for it change. If it is not found, the panel stays as it is.
 */
final class EmojiBar {
    private static final int LOOK_MS = 90;
    private static final int LOOKS = 14;
    /** The bar has to rest this long at its end before it moves back. */
    private static final int REST_MS = 100;
    private static final int SLIDE_MS = 140;

    private static final class Bar {
        ImageView button;
        ViewGroup host;
        int size;
        /** Where Gboard wants the bar, and where it was put instead. */
        float natural;
        float set = Float.NaN;
        /** From 0, where Gboard wants it, to 1, with room for the button. */
        float aside = 1;
        boolean wanted = true;
        long frameAt;
        int restingAt = Integer.MIN_VALUE;
        long restingSince;
        boolean checking;
        /** False if all icons just fit in, so that the button would push one out. */
        boolean room = true;
    }

    private static final Map<View, Bar> BARS = new HashMap<>();
    private static final Map<Class<?>, Boolean> EMOJI_CLASSES = new HashMap<>();
    private static final int[] A = new int[2];
    private static final int[] B = new int[2];
    /** Changes with every panel, so that a search for an earlier one ends. */
    private static int session;
    private static long lookedAgain;
    private static ImageView pressed;
    /** A finger on the bar would feel it move. */
    private static boolean touching;
    private static String status = "not looked for yet";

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
            out.append("; bar ").append(A[0]).append('+').append(strip.getWidth()).append(" left ")
                    .append(strip.getLeft()).append(" moved ").append(bar.natural).append('>')
                    .append(strip.getTranslationX()).append(" button ").append(B[0])
                    .append(bar.button.isShown() ? "" : " hidden").append(bar.room ? "" : ", no room");
        }
        return out.toString();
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
        else status = "field takes no pictures, or switched off";
    }

    private static boolean wanted(View keys) {
        EditorInfo info = KeyboardHost.editorInfo(keys);
        return ExtrasSettings.emojiBar(keys.getContext()) && info != null
                && StickerStore.acceptsImages(info.contentMimeTypes);
    }

    /** The bar and the emoji appear a moment after the panel. */
    private static void look(View keys, int current, int looks) {
        if (current != session || !KeyboardHost.isKeyArea(keys)) return;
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
            } else {
                status = "no emoji panel";
            }
        } catch (RuntimeException e) {
            Diagnostics.error("emoji bar", e);
            return;
        }
        if (looks < LOOKS) {
            // Mostly it is there soon. Later on it is not worth many frames.
            KeyboardHost.MAIN.postDelayed(() -> look(keys, current, looks + 1),
                    looks < 6 ? LOOK_MS : LOOK_MS * 3);
        }
    }

    /** From GIF back to emoji it can be a new bar in the same key area. */
    private static void lookAgain(View touched) {
        View keys = KeyboardHost.anchor();
        long now = SystemClock.uptimeMillis();
        if (keys == null || now - lookedAgain < 1000 || keys.getRootView() != touched.getRootView()
                || KeyboardHost.isLetters(keys) || !wanted(keys)) {
            return;
        }
        for (Map.Entry<View, Bar> entry : BARS.entrySet()) {
            if (entry.getKey().isShown()) return;
        }
        lookedAgain = now;
        int current = ++session;
        KeyboardHost.MAIN.postDelayed(() -> look(keys, current, LOOKS - 3), 300);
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
        status = "in " + strip.getClass().getName() + " / " + bar.host.getClass().getName()
                + ", size " + bar.size;
        strip.invalidate();
    }

    private static void remove(View strip, Bar bar) {
        bar.host.removeView(bar.button);
        if (strip.getTranslationX() == bar.set) strip.setTranslationX(bar.natural);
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
    static void onFrame() {
        for (Map.Entry<View, Bar> entry : BARS.entrySet()) sync(entry.getKey(), entry.getValue());
    }

    private static void sync(View strip, Bar bar) {
        if (!strip.isAttachedToWindow() || !bar.button.isAttachedToWindow()) return;
        if (!strip.isShown() || strip.getWidth() <= bar.size * 2) {
            show(bar, false);
            return;
        }
        float now = strip.getTranslationX();
        if (now != bar.set) bar.natural = now;
        long time = SystemClock.uptimeMillis();
        decide(strip, bar, time);
        float goal = bar.wanted ? 1 : 0;
        if (bar.aside != goal && !touching) {
            float step = Math.min(1, (time - bar.frameAt) / (float) SLIDE_MS);
            bar.aside = goal > bar.aside ? Math.min(goal, bar.aside + step)
                    : Math.max(goal, bar.aside - step);
            strip.postInvalidateOnAnimation();
        }
        bar.frameAt = time;
        bar.set = bar.natural + bar.size * bar.aside;
        if (now != bar.set) strip.setTranslationX(bar.set);
        show(bar, bar.aside > 0.02f);
        strip.getLocationInWindow(A);
        bar.host.getLocationInWindow(B);
        float x = A[0] - bar.size - B[0];
        float y = A[1] - B[1] + (strip.getHeight() - bar.size) / 2f;
        if (bar.button.getX() != x) bar.button.setX(x);
        if (bar.button.getY() != y) bar.button.setY(y);
        // On its way back the bar covers the place of the button.
        float alpha = strip.getAlpha() * Math.max(0, 2 * bar.aside - 1);
        if (bar.button.getAlpha() != alpha) bar.button.setAlpha(alpha);
    }

    private static void show(Bar bar, boolean shown) {
        int visibility = shown ? View.VISIBLE : View.INVISIBLE;
        if (bar.button.getVisibility() != visibility) bar.button.setVisibility(visibility);
    }

    /** Whether the bar can stay aside, or has to go back for its last icon to be seen. */
    private static void decide(View strip, Bar bar, long time) {
        ViewGroup items = items((ViewGroup) strip);
        int count = items.getChildCount();
        if (count == 0) return;
        strip.getLocationInWindow(A);
        int from = A[0];
        int start = Integer.MAX_VALUE;
        int end = Integer.MIN_VALUE;
        for (int i = 0; i < count; i++) {
            View item = items.getChildAt(i);
            if (item.getVisibility() != View.VISIBLE || item.getWidth() == 0) continue;
            item.getLocationInWindow(A);
            start = Math.min(start, A[0] - from);
            end = Math.max(end, A[0] - from + item.getWidth());
        }
        if (start != bar.restingAt) {
            bar.restingAt = start;
            bar.restingSince = time;
        }
        // What of the bar is on the keyboard when it is aside.
        View holder = KeyboardParts.holder(strip);
        View frame = holder == null ? strip.getRootView() : holder;
        frame.getLocationInWindow(A);
        int right = A[0] + frame.getWidth();
        int visible = Math.min(strip.getWidth(),
                right - Math.round(from - strip.getTranslationX() + bar.natural) - bar.size);
        boolean wanted = end <= visible + 3 || end > strip.getWidth() + 3
                || strip.canScrollHorizontally(1);
        bar.room = wanted || start < -3;
        if (wanted == bar.wanted) return;
        if (!touching && time - bar.restingSince >= REST_MS) {
            bar.wanted = wanted;
            bar.frameAt = time;
            strip.postInvalidateOnAnimation();
        } else if (!bar.checking) {
            // Nothing is drawn while nothing moves.
            bar.checking = true;
            KeyboardHost.MAIN.postDelayed(() -> {
                bar.checking = false;
                strip.invalidate();
            }, REST_MS);
        }
    }

    /** Gboard handles all touches on its toolbar itself, so take ours first. True if it was. */
    static boolean onTouch(View view, MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            touching = true;
            pressed = null;
            for (Bar bar : BARS.values()) if (isOn(bar.button, view, event)) pressed = bar.button;
            if (pressed == null) {
                lookAgain(view);
                return false;
            }
            pressed.setPressed(true);
            return true;
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            touching = false;
            for (View strip : BARS.keySet()) strip.invalidate();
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
        if (!button.isShown() || button.getAlpha() < 0.5f || button.getRootView() != view.getRootView()) return false;
        view.getLocationInWindow(A);
        button.getLocationInWindow(B);
        float x = A[0] + event.getX() - B[0];
        float y = A[1] + event.getY() - B[1];
        return x >= 0 && y >= 0 && x < button.getWidth() && y < button.getHeight();
    }
}
