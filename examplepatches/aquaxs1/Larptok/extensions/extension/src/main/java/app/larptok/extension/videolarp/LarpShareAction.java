package app.larptok.extension.videolarp;

import app.larptok.extension.i18n.Tr;
import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.larptok.extension.LarptokApp;
import app.larptok.extension.LarptokLog;
import app.larptok.extension.OwnUser;
import app.larptok.extension.badge.VerifiedAccounts;
import app.larptok.extension.Reflect;
import app.larptok.extension.hub.LarptokHub;

/**
 * The "Larp" button in the bottom row of TikTok's share sheet.
 *
 * TikTok only draws actions it built itself, so the button is a native Report action the patch
 * constructs (see {@link #newAction}), and the patched Report action asks here first for its
 * key, label, icon and click. A Report action this class didn't build gets null or false back
 * and stays TikTok's Report. The approach follows Hushfeed's owned share actions (GPLv3).
 */
@SuppressWarnings("unused")
public final class LarpShareAction {
    public static final String KEY = "larptok_video_larp";
    public static final String LABEL = "Larp";
    /** The key of TikTok's Report action, whose framed icon the button borrows. */
    private static final String FRAMED_KEY = "report";
    private static final String POST_PACKAGE = "AwemeSharePackage";
    private static final String PROFILE_PACKAGE = "UserSharePackage";
    /** The profile sheet's button: marks the account as larp-verified, or takes it back. */
    public static final String VERIFIED_KEY = "larptok_verified";

    /** What a built button is for: a video (Larp editor) or a profile (Larp Verified). */
    private static final class Target {
        final boolean profile;
        final WeakReference<Object> ref;

        Target(boolean profile, Object value) {
            this.profile = profile;
            this.ref = new WeakReference<Object>(value);
        }
    }

    /** Actions this class built, with what each one is for. */
    private static final Map<Object, Target> BUILT = new WeakHashMap<Object, Target>();

    private LarpShareAction() {
    }

    public static boolean owns(Object action) {
        if (action == null) return false;
        synchronized (BUILT) {
            return BUILT.containsKey(action);
        }
    }

    private static Target target(Object action) {
        if (action == null) return null;
        synchronized (BUILT) {
            return BUILT.get(action);
        }
    }

    public static String key(Object action) {
        Target target = target(action);
        if (target == null) return null;
        return target.profile ? VERIFIED_KEY : KEY;
    }

    public static String label(Object action) {
        Target target = target(action);
        if (target == null) return null;
        if (!target.profile) return LABEL;
        String uid = Reflect.string(target.ref.get(), "uid");
        return VerifiedAccounts.contains(uid) ? Tr.t("Verified entfernen") : "Larp Verified";
    }

    /** Read only for TikTok's "does this key get a framed icon" test. */
    public static String framedKey(Object action, String key) {
        return owns(action) ? FRAMED_KEY : key;
    }

    /** After TikTok stored its icon: swap the glyph inside TikTok's frame for ours. */
    public static void bindIcon(Object action, ImageView image) {
        if (image != null && image.getParent() instanceof android.view.View) {
            app.larptok.extension.tools.SharePins.attach((android.view.View) image.getParent());
        }
        Target target = target(action);
        if (target == null || image == null) return;
        try {
            Drawable icon = restyle(image.getDrawable(), target.profile);
            if (icon == null) {
                float stroke = image.getResources().getDisplayMetrics().density * 2;
                icon = target.profile ? new CheckDrawable(0xFF161823, stroke) : new SparkleDrawable(0xFF161823, stroke);
            }
            image.setImageDrawable(icon);
        } catch (Throwable t) {
            LarptokLog.e("Could not draw the Larp share icon", t);
        }
    }

    /** True for our button: TikTok's Report click must never run for it. */
    public static boolean click(Object action, Context context, Object sharePackage) {
        Target target = target(action);
        if (target == null) return false;
        if (target.profile) {
            Object user = target.ref.get();
            toggleVerified(user != null ? user : user(sharePackage), context);
            return true;
        }
        try {
            Object aweme = target.ref.get();
            if (aweme == null) aweme = aweme(sharePackage);
            if (aweme == null) {
                LarptokLog.w("Larp button pressed without a video");
                return true;
            }
            VideoLarp.linkNow(Reflect.get(aweme, "statistics"), aweme);
            Context from = context != null ? context : LarptokApp.visibleActivity();
            LarptokHub.openVideoLarp(from, editorExtras(aweme));
        } catch (Throwable t) {
            LarptokLog.e("Could not open the Larp editor", t);
        }
        return true;
    }

    /**
     * The share sheet's finished actions row: our button goes right after Report, or last when
     * the row has no Report. Buttons from an earlier sheet are dropped first.
     */
    public static List<?> actions(Object sharePackage, List<?> actions) {
        if (actions == null) return null;
        try {
            List<Object> row = new ArrayList<Object>(actions.size() + 1);
            for (Object item : actions) if (!owns(item)) row.add(item);
            Object aweme = LarpStore.enabled() ? aweme(sharePackage) : null;
            Object user = aweme == null ? user(sharePackage) : null;
            if (aweme == null && user == null) return row.size() == actions.size() ? actions : row;

            Activity activity = LarptokApp.visibleActivity();
            if (activity == null) return row;
            // On a profile the button rides on a Report action built without a video.
            Object action = newAction(activity, aweme);
            if (action == null) {
                LarptokLog.w("TikTok's Report action could not be built for the Larp button");
                return row;
            }
            synchronized (BUILT) {
                BUILT.put(action, aweme != null ? new Target(false, aweme) : new Target(true, user));
            }
            int report = indexOfReport(row);
            row.add(report >= 0 ? report + 1 : row.size(), action);
            return row;
        } catch (Throwable t) {
            LarptokLog.e("Could not add the Larp button", t);
            return actions;
        }
    }

    private static int indexOfReport(List<Object> row) {
        for (int i = 0; i < row.size(); i++) {
            try {
                Object key = row.get(i).getClass().getMethod("key").invoke(row.get(i));
                if (FRAMED_KEY.equals(key)) return i;
            } catch (Throwable ignored) {
            }
        }
        return -1;
    }

    /** The video a share package is for, or null for profiles, sounds, lives and the like. */
    static Object aweme(Object sharePackage) {
        if (sharePackage == null || !sharePackage.getClass().getName().endsWith(POST_PACKAGE)) return null;
        Object aweme = Reflect.get(sharePackage, "aweme");
        return aweme != null && Reflect.string(aweme, "aid") != null ? aweme : null;
    }

    /** The account a profile's share package is for, or null; your own profile is left out. */
    static Object user(Object sharePackage) {
        if (sharePackage == null || !sharePackage.getClass().getName().endsWith(PROFILE_PACKAGE)) return null;
        Object user = Reflect.get(sharePackage, "user");
        String uid = Reflect.string(user, "uid");
        if (uid == null || uid.isEmpty() || uid.equals(OwnUser.id())) return null;
        return user;
    }

    private static void toggleVerified(Object user, Context context) {
        try {
            String uid = Reflect.string(user, "uid");
            if (uid == null) return;
            String uniqueId = Reflect.string(user, "uniqueId");
            String name = uniqueId != null && !uniqueId.isEmpty() ? "@" + uniqueId : Reflect.string(user, "nickname");
            boolean now = !VerifiedAccounts.contains(uid);
            if (now) VerifiedAccounts.add(uid, uniqueId, Reflect.string(user, "nickname"));
            else VerifiedAccounts.remove(uid);
            LarptokLog.i("Larp Verified " + (now ? "added" : "removed") + ": " + name);
            app.larptok.extension.badge.FakeVerifiedBadge.refresh(uid);
            Context from = context != null ? context : LarptokApp.visibleActivity();
            if (from != null) {
                Tr.capture(from);
                Toast.makeText(from, Tr.f(now ? "%s ist jetzt Larp Verified" : "%s ist nicht mehr Larp Verified",
                        name != null ? name : "Account"), Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable t) {
            LarptokLog.e("Could not change Larp Verified", t);
        }
    }

    /** What the editor shows as TikTok's own values: the model's fields, never the larped getters. */
    static Bundle editorExtras(Object aweme) {
        Bundle extras = new Bundle();
        extras.putString(LarptokHub.EXTRA_AID, Reflect.string(aweme, "aid"));
        extras.putString(LarptokHub.EXTRA_CAPTION, Reflect.string(aweme, "desc"));
        Object author = Reflect.get(aweme, "author");
        String name = Reflect.string(author, "uniqueId");
        if (name != null && !name.isEmpty()) name = "@" + name;
        else name = Reflect.string(author, "nickname");
        if (name != null && name.isEmpty()) name = null;
        extras.putString(LarptokHub.EXTRA_AUTHOR, name);
        Object statistics = Reflect.get(aweme, "statistics");
        long[] real = new long[Larp.KINDS];
        for (int i = 0; i < Larp.KINDS; i++) real[i] = Reflect.longValue(statistics, Larp.FIELDS[i], -1);
        extras.putLongArray(LarptokHub.EXTRA_REAL, real);
        return extras;
    }

    /** Replaced by the patch with TikTok's Report action constructor, for [aweme] and [activity]. */
    static Object newAction(Activity activity, Object aweme) {
        return null;
    }

    /**
     * TikTok's share-grid icon is a LayerDrawable: its themed circle, then the glyph. Keeping
     * every layer but the last keeps TikTok's circle in light and dark mode; the sparkle takes
     * the glyph's place in the glyph's colour.
     */
    private static Drawable restyle(Drawable current, boolean profile) {
        if (!(current instanceof LayerDrawable)) return null;
        LayerDrawable layers = (LayerDrawable) current;
        int count = layers.getNumberOfLayers();
        if (count < 1) return null;
        int last = count - 1;
        Drawable glyph = layers.getDrawable(last);
        if (glyph == null) return null;
        int width = layers.getLayerWidth(last) > 0 ? layers.getLayerWidth(last) : glyph.getIntrinsicWidth();
        int height = layers.getLayerHeight(last) > 0 ? layers.getLayerHeight(last) : glyph.getIntrinsicHeight();
        int size = Math.min(width, height);
        if (size <= 0) return null;
        Integer ink = ink(glyph, size);
        if (ink == null) return null;

        Drawable[] parts = new Drawable[count];
        for (int i = 0; i < last; i++) parts[i] = layers.getDrawable(i);
        parts[last] = profile ? new CheckDrawable(ink, size / 12f) : new SparkleDrawable(ink, size / 12f);
        LayerDrawable styled = new LayerDrawable(parts);
        styled.setPaddingMode(layers.getPaddingMode());
        for (int i = 0; i < count; i++) {
            styled.setId(i, layers.getId(i));
            styled.setLayerInset(i, layers.getLayerInsetLeft(i), layers.getLayerInsetTop(i),
                    layers.getLayerInsetRight(i), layers.getLayerInsetBottom(i));
            styled.setLayerSize(i, layers.getLayerWidth(i), layers.getLayerHeight(i));
            styled.setLayerGravity(i, layers.getLayerGravity(i));
        }
        styled.setLayerGravity(last, Gravity.CENTER);
        return styled;
    }

    /** The most opaque colour [glyph] draws, or null when it draws nothing. */
    private static Integer ink(Drawable glyph, int size) {
        Bitmap bitmap = null;
        Rect bounds = glyph.copyBounds();
        try {
            bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            glyph.setBounds(0, 0, size, size);
            glyph.draw(new Canvas(bitmap));
            int[] pixels = new int[size * size];
            bitmap.getPixels(pixels, 0, size, 0, 0, size, size);
            int ink = 0;
            int alpha = 0;
            for (int pixel : pixels) {
                int a = pixel >>> 24;
                if (a > alpha) {
                    alpha = a;
                    ink = pixel;
                }
            }
            return alpha < 0x80 ? null : ink | 0xFF000000;
        } catch (Throwable t) {
            return null;
        } finally {
            glyph.setBounds(bounds);
            if (bitmap != null) bitmap.recycle();
        }
    }

    /** A ring with a check mark in it: the verified badge as a line icon. */
    static final class CheckDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        CheckDrawable(int color, float stroke) {
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(stroke);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            float size = Math.min(b.width(), b.height());
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            canvas.drawCircle(cx, cy, size * 0.36f, paint);
            path.reset();
            path.moveTo(cx - size * 0.16f, cy + size * 0.01f);
            path.lineTo(cx - size * 0.04f, cy + size * 0.13f);
            path.lineTo(cx + size * 0.17f, cy - size * 0.10f);
            canvas.drawPath(path, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** A four-pointed sparkle with a small one beside it: "make it shine". */
    static final class SparkleDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        SparkleDrawable(int color, float stroke) {
            paint.setColor(color);
            paint.setStyle(Paint.Style.FILL);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            float size = Math.min(b.width(), b.height());
            float cx = b.exactCenterX() - size * 0.06f;
            float cy = b.exactCenterY() + size * 0.04f;
            path.reset();
            star(cx, cy, size * 0.30f, size * 0.07f);
            star(cx + size * 0.27f, cy - size * 0.27f, size * 0.11f, size * 0.03f);
            canvas.drawPath(path, paint);
        }

        private void star(float cx, float cy, float outer, float inner) {
            path.moveTo(cx, cy - outer);
            path.quadTo(cx + inner, cy - inner, cx + outer, cy);
            path.quadTo(cx + inner, cy + inner, cx, cy + outer);
            path.quadTo(cx - inner, cy + inner, cx - outer, cy);
            path.quadTo(cx - inner, cy - inner, cx, cy - outer);
            path.close();
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
