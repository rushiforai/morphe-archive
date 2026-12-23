package app.tikkamasalla.stremio.introskip;

import android.text.TextPaint;
import android.view.View;
import android.view.ViewGroup;

import androidx.media3.common.text.Cue;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.List;

/**
 * UI-16: is something else in the button's resting place? Either a subtitle that reaches under it (the cues come from
 * the SubtitleView.setCues hook of the subtitle patch, Stremio TV 1.6.12) or Stremio's own "Cancel | Skip CREDITS"
 * popup, which 1.6.12 puts in the same spot. Unknown means no: the button stays. Main thread only, fail-soft.
 */
public final class ButtonLane {
    private static List<?> cues, seenCues;
    private static float seenLeft;
    private static boolean seenResult;
    private static int popupId = -1;
    private static WeakReference<View> subtitleView = new WeakReference<View>(null);

    private ButtonLane() {
    }

    /** The cues now on screen. */
    public static void note(List<?> shown) {
        cues = shown;
    }

    static boolean taken(ViewGroup host, SkipButton button) {
        return popup(host) || subtitle(host, button);
    }

    private static boolean popup(ViewGroup host) {
        try {
            if (popupId < 0) {
                popupId = host.getResources().getIdentifier("skip_chapter_frame", "id", host.getContext().getPackageName());
            }
            View v = popupId == 0 ? null : host.findViewById(popupId);
            return v != null && v.isShown() && v.getAlpha() > 0.05f && v.getHeight() > 0;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean subtitle(ViewGroup host, SkipButton button) {
        try {
            List<?> now = cues;
            if (now == null || now.isEmpty() || button.getWidth() == 0) return false;
            if (now == seenCues && button.capsuleLeft() == seenLeft) return seenResult; // measured once per line, not per tick
            View v = subtitleView.get();
            if (v == null || !v.isAttachedToWindow()) {
                v = find(host);
                subtitleView = new WeakReference<View>(v);
            }
            if (v == null || !v.isShown()) return false;
            seenCues = now;
            seenLeft = button.capsuleLeft();
            seenResult = false;
            TextPaint p = new TextPaint();
            p.setTextSize(textSize(v));
            float widest = 0f;
            for (Object o : now) {
                if (!(o instanceof Cue) || ((Cue) o).text == null || !low((Cue) o)) continue;
                for (String line : ((Cue) o).text.toString().split("\n")) widest = Math.max(widest, p.measureText(line));
            }
            int[] at = new int[2], from = new int[2];
            v.getLocationInWindow(at);
            host.getLocationInWindow(from);
            return seenResult = reaches(at[0] - from[0], v.getWidth(), widest, seenLeft,
                    12 * host.getResources().getDisplayMetrics().density);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** A centred line of {@code widest} (it wraps at the view's width) against the button's left edge. Pure. */
    static boolean reaches(float viewLeft, float viewWidth, float widest, float buttonLeft, float gap) {
        if (widest <= 0f) return false;
        return viewLeft + (viewWidth + Math.min(widest, viewWidth)) / 2f + gap > buttonLeft;
    }

    /** Signs placed higher up are not in the way: no line of its own, counted from the bottom, or in the lowest part. */
    private static boolean low(Cue c) {
        if (c.line == Cue.DIMEN_UNSET) return true;
        return c.lineType == Cue.LINE_TYPE_FRACTION ? c.line > 0.7f : c.line < 0f;
    }

    private static float textSize(View v) {
        try {
            float size = (Float) read(v, "defaultTextSize");
            return (Integer) read(v, "defaultTextSizeType") == Cue.TEXT_SIZE_TYPE_ABSOLUTE ? size : size * v.getHeight();
        } catch (Throwable ignored) {
            return 0.0533f * v.getHeight(); // Media3's default
        }
    }

    private static Object read(Object o, String name) throws Exception {
        Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(o);
    }

    private static View find(ViewGroup g) {
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            if ("SubtitleView".equals(c.getClass().getSimpleName())) return c;
            View in = c instanceof ViewGroup ? find((ViewGroup) c) : null;
            if (in != null) return in;
        }
        return null;
    }
}
