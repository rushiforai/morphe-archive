package app.morphe.extension.syncforreddit.ui.glass;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ImageView;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Sync's buttons whose icon is swapped for another, turned into icons that morph instead.
 *
 * <p>Sync goes on swapping the picture as it always has. On the next frame the button is found
 * wearing Sync's picture rather than ours, which says the state has just changed, and which
 * state it changed to is read off the picture Sync chose. The button is then given the morphing
 * icon back, moving to that state.
 */
final class GlassMorph {
    /** The drawables that mean the second state of each kind. */
    static final String[] CLOSED = {"ic_close_white_24dp", "outline_close_24",
            "ic_close_activity_white_24dp"};
    static final String[] PLAY = {"ic_play_arrow_white_24dp", "outline_play_arrow_24",
            "ic_play_circle_outline_white_24dp"};
    static final String[] MUTED = {"ic_volume_mute_white_24dp", "ic_volume_off_white_24dp",
            "outline_volume_off_24"};

    private static final Map<ImageView, MorphIcon> icons = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private GlassMorph() {}

    static boolean on() {
        return GlassConfig.on && GlassConfig.motion && GlassConfig.morphs;
    }

    /** Has this button morph between its two states. */
    static void follow(View view, int kind, String[] second) {
        if (!(view instanceof ImageView) || !on()) {
            return;
        }
        ImageView button = (ImageView) view;
        Drawable now = button.getDrawable();
        MorphIcon ours = icons.get(button);
        if (now == null || now == ours) {
            return;
        }
        boolean isSecond = matches(button.getContext(), now, second);
        int color = button.getImageTintList() != null
                ? button.getImageTintList().getDefaultColor() : Color.WHITE;
        if (ours == null) {
            int size = now.getIntrinsicWidth() > 0 ? now.getIntrinsicWidth()
                    : Math.round(24 * button.getResources().getDisplayMetrics().density);
            ours = new MorphIcon(kind, color, size);
            ours.become(isSecond, false);
            icons.put(button, ours);
        } else {
            ours.setColor(color);
            ours.become(isSecond, true);
        }
        button.setImageDrawable(ours);
    }

    /** Holds this button's morph part of the way between its states, where it has one. */
    static void hold(View view, float at) {
        if (!(view instanceof ImageView) || !on()) return;
        MorphIcon ours = icons.get(view);
        if (ours != null && ((ImageView) view).getDrawable() == ours) {
            ours.hold(at);
        }
    }

    /**
     * Whether Sync's picture is one of these, told by what it looks like. Comparing a drawable's
     * state does not work here: AppCompat builds the picture afresh each time it is set, so the
     * same icon is never the same state twice. Each is drawn into a small mask instead, and two
     * pictures are the same where their masks are.
     */
    private static boolean matches(Context context, Drawable picture, String[] names) {
        long[] mask = maskOf(picture);
        if (mask == null) return false;
        for (String name : names) {
            long[] known = known(context, name);
            if (known != null && similar(mask, known)) {
                return true;
            }
        }
        return false;
    }

    private static final Map<String, long[]> masks = new HashMap<>();

    private static long[] known(Context context, String name) {
        if (masks.containsKey(name)) return masks.get(name);
        long[] mask = null;
        // Some of these the shrinker emptied, and loading one of those throws.
        try {
            int id = context.getResources().getIdentifier(name, "drawable", context.getPackageName());
            Drawable drawable = id == 0 ? null : context.getDrawable(id);
            mask = drawable == null ? null : maskOf(drawable.mutate());
        } catch (Throwable ex) {
            mask = null;
        }
        masks.put(name, mask);
        return mask;
    }

    private static final int SIDE = 16;

    /** @return Which of a 16 by 16 grid the picture covers, as four longs, or null. */
    private static long[] maskOf(Drawable picture) {
        try {
            android.graphics.Bitmap small = android.graphics.Bitmap.createBitmap(SIDE, SIDE,
                    android.graphics.Bitmap.Config.ARGB_8888);
            android.graphics.Canvas canvas = new android.graphics.Canvas(small);
            android.graphics.Rect was = new android.graphics.Rect(picture.getBounds());
            picture.setBounds(0, 0, SIDE, SIDE);
            picture.draw(canvas);
            picture.setBounds(was);
            long[] mask = new long[SIDE * SIDE / 64];
            for (int at = 0; at < SIDE * SIDE; at++) {
                if (Color.alpha(small.getPixel(at % SIDE, at / SIDE)) > 96) {
                    mask[at / 64] |= 1L << (at % 64);
                }
            }
            small.recycle();
            return mask;
        } catch (Throwable ex) {
            return null;
        }
    }

    /** Two masks differing in only a few cells are the same picture, drawn a little apart. */
    private static boolean similar(long[] a, long[] b) {
        int differ = 0;
        int set = 0;
        for (int at = 0; at < a.length; at++) {
            differ += Long.bitCount(a[at] ^ b[at]);
            set += Long.bitCount(a[at] | b[at]);
        }
        return set > 0 && differ * 5 <= set;
    }
}
