package app.southstar21.extension.instagram.look;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.util.Log;
import android.view.View;
import android.view.ViewParent;
import android.widget.ImageView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.WeakHashMap;
import app.southstar21.extension.instagram.Health;

/**
 * Glow in chats: a photo or a video's picture in a direct message thread gets a soft light around
 * it in its own colors. The colors are 16 points of the bitmap Instagram already decoded, read
 * once when the picture is set and kept by bitmap. The light is a small texture drawn behind the
 * picture as the background of the message's row, so it is drawn with the row: it is made on the
 * row's first draw (and again if the row changes size), and costs nothing more while the thread
 * scrolls. It stays inside the row and fades out before its edge on each side.
 *
 * Only the thread's own list counts (its id is message_list, in the modal activity direct opens
 * in), and only pictures big enough to be media: a row gets the light only once one of its
 * pictures has been laid out at that size, so rows with just avatars or stickers keep Instagram's
 * background. A recycled row that no longer shows such a picture gets it back.
 */
final class ChatMediaGlow {
    private ChatMediaGlow() {
    }

    private static final String TAG = "southstar21/Look";
    /** Where it records that it stopped working. */
    private static final Health.Feature FEATURE = Health.feature("Look", "Glow in chats");
    private static final String ACTIVITY = "com.instagram.modal.ModalActivity";
    private static final int MAX_FAILURES = 5;
    /** Pictures at least this wide and tall get a light. */
    private static final float MIN_DP = 120;
    /** Reach from the picture in dp: base + span * spread (0 to 1), less where the row has less room. */
    private static final float REACH_BASE_DP = 14;
    private static final float REACH_SPAN_DP = 22;
    /** A side with less room than this in the row gets no light. */
    private static final float MIN_REACH_DP = 6;
    private static final float PEAK_BASE = 0.3f;
    private static final float PEAK_SPAN = 0.5f;
    /** Chats sit on the page: the light stays soft in daylight, where it shows on white. */
    private static final float DAY_SOFTER = 0.8f;
    private static final float CAP = 0.5f;

    private static boolean ready;
    private static boolean enabled;
    private static boolean failed;
    private static int failures;
    private static float strength;
    private static float spread;
    private static int idList;

    private static final WeakHashMap<Bitmap, Sampled> SAMPLED = new WeakHashMap<>();
    private static final WeakHashMap<View, RowLight> ROWS = new WeakHashMap<>();
    /** Pictures waiting for their first layout before they are measured against MIN_DP. */
    private static final WeakHashMap<View, Boolean> WAITING = new WeakHashMap<>();
    private static final int[] SCRATCH = new int[PostGlow.GRID * PostGlow.GRID];

    static boolean enabled() {
        if (!ready) init();
        return enabled && !failed;
    }

    private static void init() {
        ready = true;
        try {
            // The glow's strength and spread are read here, so the glow itself has to be on.
            if (!LookEngine.supported() || !LookPatch.SETTINGS.isActive()
                    || LookSettings.GLOW.get() == LookSettings.GLOW_OFF
                    || !LookSettings.GLOW_CHATS.get()) {
                return;
            }
            enabled = true;
            strength = LookSettings.GLOW_STRENGTH.get() / 100f;
            spread = LookSettings.GLOW_SPREAD.get() / 100f;
        } catch (Throwable t) {
            fail(t);
        }
    }

    private static void fail(Throwable t) {
        Health.report(FEATURE, t);
        failed = true;
        enabled = false;
    }

    private static void skip(Throwable t) {
        failures++;
        if (failures >= MAX_FAILURES) fail(t);
        else if (failures == 1) Log.w(TAG, "Chat glow skipped a picture: " + t);
    }

    /** Hook (from PostGlow.onImage): a picture was set on [view]. */
    static void onImage(final ImageView view) {
        if (!ready) init();
        if (!enabled || failed) return;
        try {
            if (!inThreadActivity(view.getContext())) return;
            if (idList == 0) {
                idList = view.getResources().getIdentifier("message_list", "id", view.getContext().getPackageName());
                if (idList == 0) {
                    fail(new IllegalStateException("no message_list id"));
                    return;
                }
            }
            View row = rowOf(view);
            if (row == null) {
                // Set while the row is still being bound, before the list has it: look again once it is in.
                if (view.getParent() == null || !view.isAttachedToWindow()) {
                    view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                        @Override
                        public void onViewAttachedToWindow(View v) {
                            v.removeOnAttachStateChangeListener(this);
                            v.post(new Runnable() {
                                @Override
                                public void run() {
                                    onImage(view);
                                }
                            });
                        }

                        @Override
                        public void onViewDetachedFromWindow(View v) {
                            v.removeOnAttachStateChangeListener(this);
                        }
                    });
                }
                return;
            }
            RowLight light = ROWS.get(row);
            Bitmap bitmap = PostGlow.bitmapOf(view);
            if (bitmap == null || bitmap.isRecycled()) {
                if (light != null) light.drop(view);
                return;
            }
            if (view.getWidth() == 0 || view.isLayoutRequested()) {
                // Not laid out at its new size yet: decide once it is.
                whenLaidOut(view);
                return;
            }
            float min = MIN_DP * view.getResources().getDisplayMetrics().density;
            if (view.getWidth() < min || view.getHeight() < min) {
                // An avatar, a sticker: no light, and a row that had one for an earlier message drops it.
                if (light != null) light.drop(view);
                return;
            }
            Sampled s = SAMPLED.get(bitmap);
            if (s == null || s.generation != bitmap.getGenerationId()) {
                if (!PostGlow.sample(bitmap, SCRATCH)) return;
                s = new Sampled(SCRATCH.clone(), bitmap.getGenerationId());
                SAMPLED.put(bitmap, s);
            }
            if (light == null) {
                light = new RowLight(row);
                ROWS.put(row, light);
            }
            light.set(view, bitmap, s.colors);
            light.install();
            row.invalidate();
        } catch (Throwable t) {
            skip(t);
        }
    }

    /** Calls onImage again for [view] after its next layout, once. */
    private static void whenLaidOut(final ImageView view) {
        if (WAITING.containsKey(view)) return;
        WAITING.put(view, Boolean.TRUE);
        view.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                v.removeOnLayoutChangeListener(this);
                WAITING.remove(v);
                // Not from inside the layout pass: the row's background may change.
                v.post(new Runnable() {
                    @Override
                    public void run() {
                        onImage(view);
                    }
                });
            }
        });
    }

    private static boolean inThreadActivity(Context c) {
        while (c instanceof ContextWrapper) {
            if (c instanceof Activity) return ACTIVITY.equals(c.getClass().getName());
            c = ((ContextWrapper) c).getBaseContext();
        }
        return false;
    }

    /** The row of the thread's list that holds [v], or null (also while the row isn't in the list yet). */
    private static View rowOf(View v) {
        View child = v;
        for (int level = 0; level < 24; level++) {
            ViewParent p = child.getParent();
            if (!(p instanceof View)) return null;
            if (((View) p).getId() == idList) return child;
            child = (View) p;
        }
        return null;
    }

    private static boolean night(Context c) {
        return (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    private static final class Sampled {
        final int[] colors;
        final int generation;

        Sampled(int[] colors, int generation) {
            this.colors = colors;
            this.generation = generation;
        }
    }

    /** One picture of a row, with its light once it has been drawn at a size. */
    private static final class Item {
        final WeakReference<ImageView> view;
        WeakReference<Bitmap> bitmap;
        int[] colors;
        Bitmap texture;
        long key;

        Item(ImageView view) {
            this.view = new WeakReference<>(view);
        }
    }

    /** The row's pictures and the light drawn for them, installed as the row's background. */
    private static final class RowLight extends Drawable {
        final WeakReference<View> row;
        final ArrayList<Item> items = new ArrayList<>(1);
        final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
        final RectF dest = new RectF();
        final float[] at = new float[2];
        Drawable installed;
        /** Instagram's own background of the row, put back when the row has no picture to light. */
        Drawable original;
        boolean checkPosted;
        final Runnable check = new Runnable() {
            @Override
            public void run() {
                checkPosted = false;
                try {
                    if (!lightsAny()) uninstall();
                } catch (Throwable t) {
                    skip(t);
                }
            }
        };

        RowLight(View row) {
            this.row = new WeakReference<>(row);
        }

        void set(ImageView view, Bitmap bitmap, int[] colors) {
            Item found = null;
            for (int i = items.size() - 1; i >= 0; i--) {
                ImageView v = items.get(i).view.get();
                if (v == null) items.remove(i);
                else if (v == view) found = items.get(i);
            }
            if (found == null) {
                found = new Item(view);
                items.add(found);
            }
            found.bitmap = new WeakReference<>(bitmap);
            found.colors = colors;
            found.texture = null;
        }

        /** [view] shows no picture to light any more. */
        void drop(ImageView view) {
            for (int i = items.size() - 1; i >= 0; i--) {
                ImageView v = items.get(i).view.get();
                if (v == null || v == view) items.remove(i);
            }
            if (!lightsAny()) uninstall();
        }

        /** Behind whatever background the row has, put back if the row loses it. */
        void install() {
            View r = row.get();
            if (r == null) return;
            Drawable current = r.getBackground();
            if (current != null && current == installed) return;
            original = current;
            if (current == null) installed = this;
            else installed = new LayerDrawable(new Drawable[]{this, current});
            r.setBackground(installed);
        }

        /** Instagram's background back on the row. */
        void uninstall() {
            View r = row.get();
            if (r == null || installed == null) return;
            if (r.getBackground() == installed) r.setBackground(original);
            installed = null;
            original = null;
            items.clear();
        }

        /** Whether one of the row's pictures still qualifies: shown, the same bitmap, big enough. */
        boolean lightsAny() {
            View r = row.get();
            if (r == null) return false;
            float min = MIN_DP * r.getResources().getDisplayMetrics().density;
            for (int i = 0; i < items.size(); i++) {
                if (lit(items.get(i), min) != null) return true;
            }
            return false;
        }

        /** [item]'s view if it is to be lit now, else null. A recycled row shows another message by now. */
        private ImageView lit(Item item, float min) {
            ImageView v = item.view.get();
            Bitmap b = item.bitmap == null ? null : item.bitmap.get();
            if (v == null || b == null || b.isRecycled() || !v.isAttachedToWindow() || !v.isShown()
                    || PostGlow.bitmapOf(v) != b || v.getWidth() < min || v.getHeight() < min) {
                return null;
            }
            return v;
        }

        @Override
        public void draw(Canvas canvas) {
            View r = row.get();
            if (r == null || failed) return;
            try {
                float density = r.getResources().getDisplayMetrics().density;
                float min = MIN_DP * density;
                boolean night = night(r.getContext());
                boolean any = false;
                for (int i = 0; i < items.size(); i++) {
                    Item item = items.get(i);
                    ImageView v = lit(item, min);
                    if (v == null) continue;
                    any = true;
                    int w = v.getWidth(), h = v.getHeight();
                    offset(v, r, at);
                    // Each side reaches as far as the row has room, and fades out by the row's edge.
                    float want = (REACH_BASE_DP + REACH_SPAN_DP * spread) * density;
                    float least = MIN_REACH_DP * density;
                    int rl = reach(want, at[0], least), rt = reach(want, at[1], least);
                    int rr = reach(want, r.getWidth() - at[0] - w, least);
                    int rb = reach(want, r.getHeight() - at[1] - h, least);
                    if (rl + rt + rr + rb == 0) continue;
                    long k = ((((((long) w * 8191 + h) * 1021 + rl) * 1021 + rt) * 1021 + rr) * 1021 + rb) * 2
                            + (night ? 1 : 0);
                    if (item.texture == null || item.key != k) {
                        float peak = (PEAK_BASE + PEAK_SPAN * strength) * (night ? 1f : DAY_SOFTER);
                        item.texture = GlowHalo.make(item.colors, rl, rt, rl + w, rt + h, rl + w + rr, rt + h + rb,
                                4 * density, rl, rt, rr, rb, peak, 0f, CAP, item.texture);
                        item.key = k;
                    }
                    dest.set(at[0] - rl, at[1] - rt, at[0] + w + rr, at[1] + h + rb);
                    canvas.drawBitmap(item.texture, null, dest, paint);
                }
                if (!any && !checkPosted) {
                    // Nothing here to light now: Instagram's background goes back, outside of drawing.
                    checkPosted = true;
                    r.post(check);
                }
            } catch (Throwable t) {
                skip(t);
            }
        }

        /** How far a side's light reaches: [want], no further than [room], none with less than [least]. */
        private static int reach(float want, float room, float least) {
            return room < least ? 0 : Math.round(Math.min(want, room));
        }

        /** [v]'s top left corner in [ancestor], with the translation and the parents' scroll on the way. */
        private static void offset(View v, View ancestor, float[] out) {
            float x = 0, y = 0;
            while (v != null && v != ancestor) {
                ViewParent p = v.getParent();
                x += v.getLeft() + v.getTranslationX();
                y += v.getTop() + v.getTranslationY();
                if (p instanceof View) {
                    x -= ((View) p).getScrollX();
                    y -= ((View) p).getScrollY();
                }
                v = p instanceof View ? (View) p : null;
            }
            out[0] = x;
            out[1] = y;
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
