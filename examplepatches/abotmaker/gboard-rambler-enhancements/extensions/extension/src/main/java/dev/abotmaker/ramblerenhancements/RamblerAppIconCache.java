package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Lightweight, bounded in-memory launcher icon cache for App Picker rows, per-app rule cards,
 * and Dictation History entries.
 *
 * <p>Shows a crisp rounded monogram fallback immediately so rows never jump during scroll,
 * then lazily loads the real app icon via {@link PackageManager#getApplicationIcon(String)} on a
 * background thread and swaps it in when still bound to the same package.</p>
 */
final class RamblerAppIconCache {
    private static final int MAX_CACHED_ICONS = 96;
    private static final int TAG_BOUND_PACKAGE = 0x52414D41;

    private static final LruCache<String, Drawable> ICON_CACHE =
            new LruCache<String, Drawable>(MAX_CACHED_ICONS);
    private static final Set<String> MISSING_PACKAGES =
            Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile ExecutorService loaderExecutor;

    private RamblerAppIconCache() {
    }

    static void clearForTesting() {
        ICON_CACHE.evictAll();
        MISSING_PACKAGES.clear();
    }

    static void putIconForTesting(String packageName, Drawable drawable) {
        if (packageName != null && !packageName.isEmpty() && drawable != null) {
            MISSING_PACKAGES.remove(packageName);
            ICON_CACHE.put(packageName, drawable);
        }
    }

    private static ExecutorService executor() {
        ExecutorService exec = loaderExecutor;
        if (exec == null || exec.isShutdown()) {
            synchronized (RamblerAppIconCache.class) {
                exec = loaderExecutor;
                if (exec == null || exec.isShutdown()) {
                    exec = Executors.newSingleThreadExecutor(r -> {
                        Thread t = new Thread(r, "RamblerAppIconLoader");
                        t.setDaemon(true);
                        return t;
                    });
                    loaderExecutor = exec;
                }
            }
        }
        return exec;
    }

    /** Creates an {@link ImageView} sized to {@code sizeDp} and binds the app icon lazily. */
    static ImageView createIconView(
            Context context, String packageName, String fallbackLabel, int sizeDp) {
        ImageView view = new ImageView(context);
        view.setScaleType(ImageView.ScaleType.FIT_CENTER);
        view.setAdjustViewBounds(false);
        view.setTag("app_icon_" + (packageName == null ? "" : packageName));
        bindIcon(view, packageName, fallbackLabel);
        int px = RamblerUiKit.dp(context, sizeDp);
        view.setLayoutParams(new LinearLayout.LayoutParams(px, px));
        return view;
    }

    /**
     * Binds the cached launcher icon immediately, or shows a rounded initial badge and fetches
     * the real icon in the background.
     */
    static void bindIcon(ImageView target, String packageName, String fallbackLabel) {
        if (target == null) {
            return;
        }
        String pkg = packageName == null ? "" : packageName.trim();
        target.setTag(TAG_BOUND_PACKAGE, pkg);

        Context ctx = target.getContext();
        if (pkg.isEmpty()) {
            target.setImageDrawable(createMonogramDrawable(ctx, fallbackLabel));
            return;
        }

        Drawable cached = ICON_CACHE.get(pkg);
        if (cached != null) {
            target.setImageDrawable(cached);
            return;
        }

        target.setImageDrawable(createMonogramDrawable(
                ctx, (fallbackLabel == null || fallbackLabel.trim().isEmpty()) ? pkg : fallbackLabel));

        if (MISSING_PACKAGES.contains(pkg)) {
            return;
        }

        final Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        final WeakReference<ImageView> targetRef = new WeakReference<ImageView>(target);
        try {
            executor().execute(() -> {
                Drawable loaded = loadFromPackageManager(appCtx, pkg);
                if (loaded == null) {
                    MISSING_PACKAGES.add(pkg);
                    return;
                }
                ICON_CACHE.put(pkg, loaded);
                MAIN.post(() -> {
                    ImageView iv = targetRef.get();
                    if (iv != null && pkg.equals(iv.getTag(TAG_BOUND_PACKAGE))) {
                        iv.setImageDrawable(loaded);
                    }
                });
            });
        } catch (Throwable ignored) {
            // Keep monogram fallback if executor cannot run.
        }
    }

    private static Drawable loadFromPackageManager(Context context, String packageName) {
        try {
            PackageManager pm = context.getPackageManager();
            if (pm == null) {
                return null;
            }
            return pm.getApplicationIcon(packageName);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Creates a compact horizontal strip of up to {@code maxIcons} real app icons (plus a
     * {@code +N} pill when more packages are configured). Returns {@code null} when {@code packages}
     * is empty.
     */
    static LinearLayout createIconStrip(
            Context context,
            List<String> packages,
            Map<String, String> labels,
            int maxIcons,
            int iconSizeDp) {
        if (packages == null || packages.isEmpty()) {
            return null;
        }
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(context);
        LinearLayout strip = new LinearLayout(context);
        strip.setTag("app_icon_strip");
        strip.setOrientation(LinearLayout.HORIZONTAL);
        strip.setGravity(Gravity.CENTER_VERTICAL);

        int count = Math.min(Math.max(1, maxIcons), packages.size());
        int iconPx = RamblerUiKit.dp(context, iconSizeDp);
        int gapPx = RamblerUiKit.dp(context, 5);
        for (int i = 0; i < count; i++) {
            String pkg = packages.get(i);
            String label = (labels != null && labels.containsKey(pkg)) ? labels.get(pkg) : pkg;
            ImageView iv = createIconView(context, pkg, label, iconSizeDp);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(iconPx, iconPx);
            if (i > 0) {
                lp.leftMargin = gapPx;
            }
            strip.addView(iv, lp);
        }

        int extra = packages.size() - count;
        if (extra > 0) {
            TextView more = new TextView(context);
            more.setText("+" + extra);
            more.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            more.setTypeface(Typeface.DEFAULT_BOLD);
            more.setTextColor(pal.accent);
            more.setGravity(Gravity.CENTER);
            more.setPadding(
                    RamblerUiKit.dp(context, 6), RamblerUiKit.dp(context, 1),
                    RamblerUiKit.dp(context, 6), RamblerUiKit.dp(context, 1));
            more.setBackground(RamblerUiKit.roundedBackground(context, 999, pal.selected, 0, 0));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.leftMargin = gapPx;
            strip.addView(more, lp);
        }
        return strip;
    }

    /** Crisp rounded-squircle fallback drawable showing the app's first letter. */
    static Drawable createMonogramDrawable(Context context, String label) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(context);
        String clean = label == null ? "" : label.trim();
        String letter = "?";
        for (int i = 0; i < clean.length(); i++) {
            char c = clean.charAt(i);
            if (Character.isLetterOrDigit(c)) {
                letter = String.valueOf(c).toUpperCase(Locale.getDefault());
                break;
            }
        }
        return new MonogramDrawable(pal.selected, pal.accent, letter);
    }

    private static final class MonogramDrawable extends Drawable {
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF boundsRect = new RectF();
        private final String letter;

        MonogramDrawable(int bgColor, int fgColor, String letter) {
            this.letter = letter;
            bgPaint.setStyle(Paint.Style.FILL);
            bgPaint.setColor(bgColor);
            textPaint.setColor(fgColor);
            textPaint.setTypeface(Typeface.DEFAULT_BOLD);
            textPaint.setTextAlign(Paint.Align.CENTER);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) {
                return;
            }
            boundsRect.set(b);
            float radius = Math.min(b.width(), b.height()) * 0.28f;
            canvas.drawRoundRect(boundsRect, radius, radius, bgPaint);

            textPaint.setTextSize(Math.min(b.width(), b.height()) * 0.48f);
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float textY = boundsRect.centerY() - (fm.ascent + fm.descent) * 0.5f;
            canvas.drawText(letter, boundsRect.centerX(), textY, textPaint);
        }

        @Override
        public void setAlpha(int alpha) {
            bgPaint.setAlpha(alpha);
            textPaint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            bgPaint.setColorFilter(colorFilter);
            textPaint.setColorFilter(colorFilter);
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
