package nl.johninnl.soundcloud;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.BlendMode;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.method.SingleLineTransformationMethod;
import android.util.Log;
import android.util.TypedValue;
import android.view.Choreographer;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.WeakHashMap;

@SuppressLint({"NewApi", "ClickableViewAccessibility"})
public final class LiquidGlassTabBar {

    private static final String TAG = "LiquidGlass";

    private static final float CAPSULE_INNER_PAD_DP = 6f;
    private static final float MENU_HEIGHT_DP = 56f;
    private static final float MAX_LENS_WIDTH_DP = 104f;
    private static final float LENS_OVERFLOW_DP = 24f;
    private static final float REFRACTION_DP = 28f;

    private static final long TAB_RESCAN_INTERVAL_MS = 220L;
    private static final long MINI_DISCOVERY_INTERVAL_MS = 120L;
    private static final long ANCESTOR_RESCAN_INTERVAL_MS = 400L;
    private static final long BACKDROP_IDLE_REFRESH_MS = 200L;
    private static final long RESUME_GAP_THRESHOLD_MS = 350L;
    private static final long FOCUS_HARD_RESET_MS = 800L;
    private static final long HARD_RESET_COOLDOWN_MS = 1500L;
    private static final float PLAY_GLYPH_SCALE = 1.3f;
    private static final float HEART_SCALE = 0.9f;
    private static final float HEART_WIDTH_SCALE = 0.9f;
    private static final long INSTALL_BOOST_MS = 900L;

    private static final float SWIPE_NEXT_TRIGGER_DP = 46f;
    private static final float SWIPE_NAV_GUARD_DP = 1.5f;
    private static final float SWIPE_MAX_PULL_DP = 18f;
    private static final long MINI_LONG_PRESS_MS = 380L;
    private static final long MINI_HOLD_SCALE_DELAY_MS = 95L;

    private static final int KIND_UNKNOWN = 0;
    private static final int KIND_HOME = 1;
    private static final int KIND_FEED = 2;
    private static final int KIND_PLUS = 3;
    private static final int KIND_SEARCH = 4;
    private static final int KIND_LIBRARY = 5;

    private static final WeakHashMap<View, Boolean> ATTACHED = new WeakHashMap<>();
    private static final WeakHashMap<View, MiniPlayState> MINI_PLAY_STATES = new WeakHashMap<>();
    private static final WeakHashMap<View, MiniPlayPauseDrawable> MINI_PLAY_DRAWABLES = new WeakHashMap<>();
    private static final WeakHashMap<View, MiniHeartDrawable> MINI_HEART_DRAWABLES = new WeakHashMap<>();
    private static WeakReference<Controller> ACTIVE_CONTROLLER = new WeakReference<>(null);
    private static volatile WeakReference<Object> QUEUE_MANAGER_REF = new WeakReference<>(null);

    private static volatile HashMap<Integer, Integer> NAV_KIND_BY_INDEX = new HashMap<>();
    private static volatile HashMap<Integer, Integer> NAV_KIND_BY_NAME_RES = new HashMap<>();
    private static volatile HashMap<Integer, Integer> NAV_KIND_BY_ICON_RES = new HashMap<>();

    private static final String INTERACTIVE_HIGHLIGHT_SHADER =
            "uniform float2 size;\n" +
            "layout(color) uniform half4 color;\n" +
            "uniform float radius;\n" +
            "uniform float2 position;\n" +
            "half4 main(float2 coord) {\n" +
            "    float dist = distance(coord, position);\n" +
            "    float intensity = smoothstep(radius, radius * 0.5, dist);\n" +
            "    return color * intensity;\n" +
            "}\n";

    private LiquidGlassTabBar() {
    }

    public static void setQueueManager(Object queueManager) {
        if (queueManager != null) {
            QUEUE_MANAGER_REF = new WeakReference<>(queueManager);
        }
    }

    // Replaced in bytecode by LiquidGlassTabBarPatch.kt.
    public static boolean enqueueCurrentTrackNext(Object queueManager) {
        if (queueManager == null) return false;
        return System.nanoTime() == 0L && queueManager.hashCode() == Integer.MIN_VALUE;
    }

    public static void attach(View view) {
        try {
            MorphePrefs.init(view.getContext());
            if (!(view instanceof ViewGroup)) return;
            synchronized (ATTACHED) {
                if (ATTACHED.containsKey(view)) return;
                ATTACHED.put(view, Boolean.TRUE);
            }
            if (view.isAttachedToWindow()) {
                installNow((ViewGroup) view);
                return;
            }
            view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    v.removeOnAttachStateChangeListener(this);
                    installNow((ViewGroup) v);
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                }
            });
        } catch (Throwable t) {
            Log.e(TAG, "attach failed", t);
        }
    }

    public static boolean isActive() {
    Controller ctrl = ACTIVE_CONTROLLER.get();
    return ctrl != null && ctrl.attached && LiquidGlassConfig.get().enabled;
    }

    public static void wakeMiniPlayerVisualizer() {
    Controller ctrl = ACTIVE_CONTROLLER.get();
    if (ctrl != null) ctrl.wakeMiniVisualizer();
    StandaloneMiniPlayerVisualizer.wake();
    }

    public static void onNavigationItems(List<?> items) {
        if (items == null) return;
        try {
            HashMap<Integer, Integer> byIndex = new HashMap<>();
            HashMap<Integer, Integer> byName = new HashMap<>();
            HashMap<Integer, Integer> byIcon = new HashMap<>();
            for (int i = 0; i < items.size(); i++) {
                Object target = items.get(i);
                if (target == null) continue;
                int kind = classifyTargetObject(target);
                if (kind == KIND_UNKNOWN) continue;
                byIndex.put(i, kind);
                try {
                    Object nameObj = target.getClass().getMethod("getName").invoke(target);
                    if (nameObj instanceof Integer && (Integer) nameObj != 0) byName.put((Integer) nameObj, kind);
                } catch (Throwable ignored) {}
                try {
                    Object iconObj = target.getClass().getMethod("getIcon").invoke(target);
                    if (iconObj instanceof Integer && (Integer) iconObj != 0) byIcon.put((Integer) iconObj, kind);
                } catch (Throwable ignored) {}
            }
            NAV_KIND_BY_INDEX = byIndex;
            NAV_KIND_BY_NAME_RES = byName;
            NAV_KIND_BY_ICON_RES = byIcon;
            Controller ctrl = ACTIVE_CONTROLLER.get();
            if (ctrl != null) ctrl.onNavModelUpdated();
        } catch (Throwable t) {
            Log.e(TAG, "onNavigationItems failed", t);
        }
    }

    private static int classifyTargetObject(Object target) {
        String cls = target.getClass().getSimpleName();
        if (cls.contains("HomeNavigationTarget") || cls.contains("DiscoveryNavigationTarget")) return KIND_HOME;
        if (cls.contains("FeedNavigationTarget") || cls.contains("StreamNavigationTarget")) return KIND_FEED;
        if (cls.contains("PlusButtonNavigationTarget")) return KIND_PLUS;
        if (cls.contains("SearchNavigationTarget")) return KIND_SEARCH;
        if (cls.contains("LibraryNavigationTarget") || cls.contains("CollectionNavigationTarget")) return KIND_LIBRARY;
        try {
            Object screen = target.getClass().getMethod("getScreen").invoke(target);
            if (screen != null) {
                String s = screen.toString().toUpperCase(Locale.ROOT);
                if (s.contains("CREATE_BUTTON") || s.contains("UPLOAD")) return KIND_PLUS;
                if (s.contains("HOME") || s.contains("DISCOVER")) return KIND_HOME;
                if (s.contains("STREAM") || s.contains("FEED")) return KIND_FEED;
                if (s.contains("SEARCH")) return KIND_SEARCH;
                if (s.contains("COLLECTION") || s.contains("LIBRARY")) return KIND_LIBRARY;
            }
        } catch (Throwable ignored) {}
        return KIND_UNKNOWN;
    }

    public static void onMiniPlayPauseState(View btn, boolean isPlaying) {
        if (btn == null) return;
        MiniPlayState state;
        MiniPlayPauseDrawable drawable;
        synchronized (MINI_PLAY_STATES) {
            state = MINI_PLAY_STATES.get(btn);
            if (state == null) {
                state = new MiniPlayState();
                MINI_PLAY_STATES.put(btn, state);
            }
            state.isPlaying = isPlaying;
            state.hasPlayState = true;
            drawable = MINI_PLAY_DRAWABLES.get(btn);
        }
        if (drawable != null) drawable.setPlaying(isPlaying, true);
    }

    public static void onMiniPlayPauseEnabled(View btn, boolean enabled) {
        if (btn == null) return;
        MiniPlayState state;
        MiniPlayPauseDrawable drawable;
        synchronized (MINI_PLAY_STATES) {
            state = MINI_PLAY_STATES.get(btn);
            if (state == null) {
                state = new MiniPlayState();
                MINI_PLAY_STATES.put(btn, state);
            }
            state.isEnabled = enabled;
            drawable = MINI_PLAY_DRAWABLES.get(btn);
        }
        if (drawable != null) drawable.setEnabledState(enabled);
    }

    public static void onMiniPlayPauseProgress(View btn, float progress) {
        if (btn == null) return;
        float clamped = Math.max(0f, Math.min(1f, progress));
        MiniPlayState state;
        MiniPlayPauseDrawable drawable;
        synchronized (MINI_PLAY_STATES) {
            state = MINI_PLAY_STATES.get(btn);
            if (state == null) {
                state = new MiniPlayState();
                MINI_PLAY_STATES.put(btn, state);
            }
            state.progress = clamped;
            drawable = MINI_PLAY_DRAWABLES.get(btn);
        }
        if (drawable != null) drawable.setProgress(clamped);
    }

    private static void installNow(ViewGroup view) {
        Controller controller = null;
        try {
            controller = new Controller(view);
            controller.install();
            ACTIVE_CONTROLLER = new WeakReference<>(controller);
        } catch (Throwable t) {
            Log.e(TAG, "install failed, falling back to the stock tab bar", t);
            if (controller != null) controller.teardown();
            synchronized (ATTACHED) {
                ATTACHED.remove(view);
            }
        }
    }

    private static final class MiniPlayState {
        boolean isPlaying = false;
        boolean hasPlayState = false;
        boolean isEnabled = true;
        float progress = 0f;
    }

    private static final InputFilter ZALGO_FILTER = (source, start, end, dest, dstart, dend) -> {
        if (source == null || start >= end) return null;
        if (dstart == 0 && dend == (dest != null ? dest.length() : 0)) {
            return sanitizeZalgo(source.subSequence(start, end));
        }
        return null;
    };

    private static boolean isGlitchOrCombiningMark(int cp) {
        if (cp == 0x0488 || cp == 0x0489 || (cp >= 0xA670 && cp <= 0xA672)) return true;
        int type = Character.getType(cp);
        return type == Character.NON_SPACING_MARK || type == Character.ENCLOSING_MARK;
    }

    private static boolean isZalgoBlock(int cp) {
        return (cp >= 0x0300 && cp <= 0x036F) || (cp >= 0x0483 && cp <= 0x0489)
                || (cp >= 0x1AB0 && cp <= 0x1AFF) || (cp >= 0x1DC0 && cp <= 0x1DFF)
                || (cp >= 0x20D0 && cp <= 0x20FF) || (cp >= 0xFE20 && cp <= 0xFE2F)
                || (cp >= 0xA670 && cp <= 0xA672);
    }

    private static CharSequence sanitizeZalgo(CharSequence input) {
        if (input == null || input.length() == 0) return null;
        boolean suspicious = false;
        int run = 0, totalMarks = 0;
        for (int i = 0; i < input.length(); ) {
            int cp = Character.codePointAt(input, i);
            i += Character.charCount(cp);
            if (cp == 0x0488 || cp == 0x0489 || (cp >= 0xA670 && cp <= 0xA672)) {
                suspicious = true;
                break;
            }
            if (isGlitchOrCombiningMark(cp)) {
                run++;
                totalMarks++;
                if (run >= 2 || totalMarks >= 4) {
                    suspicious = true;
                    break;
                }
            } else {
                run = 0;
            }
        }
        if (!suspicious) return null;

        String normalized = Normalizer.normalize(input, Normalizer.Form.NFC);
        boolean hasZalgoCluster = false;
        int clusterCount = 0, normMarks = 0, baseChars = 0;
        for (int i = 0; i < normalized.length(); ) {
            int cp = Character.codePointAt(normalized, i);
            i += Character.charCount(cp);
            if (cp == 0x0488 || cp == 0x0489 || (cp >= 0xA670 && cp <= 0xA672)) {
                hasZalgoCluster = true;
                break;
            }
            if (isGlitchOrCombiningMark(cp)) {
                clusterCount++;
                normMarks++;
                if ((clusterCount >= 2 && isZalgoBlock(cp)) || clusterCount >= 3) {
                    hasZalgoCluster = true;
                    break;
                }
            } else {
                clusterCount = 0;
                baseChars++;
            }
        }
        if (!hasZalgoCluster && (normMarks <= 4 || normMarks * 3 <= Math.max(1, baseChars))) return null;

        StringBuilder sb = new StringBuilder(normalized.length());
        int keptMarks = 0;
        for (int i = 0; i < normalized.length(); ) {
            int cp = Character.codePointAt(normalized, i);
            i += Character.charCount(cp);
            if (cp == 0x0488 || cp == 0x0489 || (cp >= 0xA670 && cp <= 0xA672)) continue;
            if (isGlitchOrCombiningMark(cp)) {
                if (isZalgoBlock(cp)) continue;
                if (keptMarks < 1) {
                    sb.appendCodePoint(cp);
                    keptMarks++;
                }
            } else {
                keptMarks = 0;
                sb.appendCodePoint(cp);
            }
        }
        return sb.toString();
    }

    /** Bold centered "+" glyph inside a clean 54x38dp frosted glass pill. */
    private static final class PlusIconDrawable extends Drawable {
        final boolean dark;
        final boolean showChip;
        private final float density;
        private final Paint glyph = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint chipFill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint chipRim = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF chip = new RectF();

        PlusIconDrawable(float density, boolean dark, boolean showChip) {
            this.density = density;
            this.dark = dark;
            this.showChip = showChip;
            int base = dark ? 255 : 0;
            glyph.setStyle(Paint.Style.STROKE);
            glyph.setStrokeCap(Paint.Cap.ROUND);
            glyph.setStrokeWidth(2.0f * density);
            glyph.setColor(Color.argb(235, base, base, base));
            chipFill.setStyle(Paint.Style.FILL);
            chipFill.setColor(Color.argb(dark ? 32 : 20, base, base, base));
            chipRim.setStyle(Paint.Style.STROKE);
            chipRim.setStrokeWidth(0.85f * density);
            chipRim.setColor(Color.argb(dark ? 92 : 64, base, base, base));
        }

        @Override public int getIntrinsicWidth() { return Math.round(54f * density); }
        @Override public int getIntrinsicHeight() { return Math.round(38f * density); }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            float pad = 0.5f * density;
            chip.set(b.left + pad, b.top + pad, b.right - pad, b.bottom - pad);
            float r = Math.min(chip.width(), chip.height()) * 0.5f;
            if (showChip) {
                canvas.drawRoundRect(chip, r, r, chipFill);
                canvas.drawRoundRect(chip, r, r, chipRim);
            }
            float arm = 8.4f * density;
            canvas.drawLine(cx - arm, cy, cx + arm, cy, glyph);
            canvas.drawLine(cx, cy - arm, cx, cy + arm, glyph);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** Minimalist, enlarged liquid-glass tab icons. */
    private static final class GlassTabIconDrawable extends Drawable {
        final int kind;
        boolean active;
        boolean dark;
        private final float density;

        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint hairlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path shapePath = new Path();
        private final Path auxPath = new Path();
        private final RectF tmpR = new RectF();
        private final Matrix tmpMat = new Matrix();

        private int cachedW = -1, cachedH = -1;
        private boolean cachedActive = false, cachedDark = true;
        private boolean shaderDirty = true;

        GlassTabIconDrawable(int kind, float density, boolean active, boolean dark) {
            this.kind = kind;
            this.density = density;
            this.active = active;
            this.dark = dark;
            fillPaint.setStyle(Paint.Style.FILL);
            hairlinePaint.setStyle(Paint.Style.STROKE);
            hairlinePaint.setStrokeCap(Paint.Cap.ROUND);
            hairlinePaint.setStrokeJoin(Paint.Join.ROUND);
        }

        void setState(boolean active, boolean dark) {
            if (this.active != active || this.dark != dark) {
                this.active = active;
                this.dark = dark;
                this.shaderDirty = true;
                invalidateSelf();
            }
        }

        @Override public int getIntrinsicWidth() { return Math.round(LiquidGlassConfig.get().iconSizeDp * density); }
        @Override public int getIntrinsicHeight() { return Math.round(LiquidGlassConfig.get().iconSizeDp * density); }

        private void rebuildGeometry(int w, int h) {
            cachedW = w;
            cachedH = h;
            shaderDirty = true;

            float s = Math.min(w, h) / 24f;
            float ox = (w - 24f * s) * 0.5f;
            float oy = (h - 24f * s) * 0.5f;
            shapePath.reset();
            auxPath.reset();

            if (kind == KIND_HOME) {
                shapePath.moveTo(ox + 11.2f * s, oy + 2.8f * s);
                shapePath.quadTo(ox + 12.0f * s, oy + 2.1f * s, ox + 12.8f * s, oy + 2.8f * s);
                shapePath.lineTo(ox + 19.7f * s, oy + 8.6f * s);
                shapePath.quadTo(ox + 20.4f * s, oy + 9.2f * s, ox + 20.4f * s, oy + 10.2f * s);
                shapePath.lineTo(ox + 20.4f * s, oy + 19.6f * s);
                shapePath.quadTo(ox + 20.4f * s, oy + 21.2f * s, ox + 18.8f * s, oy + 21.2f * s);
                shapePath.lineTo(ox + 5.2f * s, oy + 21.2f * s);
                shapePath.quadTo(ox + 3.6f * s, oy + 21.2f * s, ox + 3.6f * s, oy + 19.6f * s);
                shapePath.lineTo(ox + 3.6f * s, oy + 10.2f * s);
                shapePath.quadTo(ox + 3.6f * s, oy + 9.2f * s, ox + 4.3f * s, oy + 8.6f * s);
                shapePath.close();

                auxPath.moveTo(ox + 10.3f * s, oy + 21.4f * s);
                auxPath.lineTo(ox + 10.3f * s, oy + 16.8f * s);
                auxPath.quadTo(ox + 10.3f * s, oy + 14.8f * s, ox + 12.0f * s, oy + 14.8f * s);
                auxPath.quadTo(ox + 13.7f * s, oy + 14.8f * s, ox + 13.7f * s, oy + 16.8f * s);
                auxPath.lineTo(ox + 13.7f * s, oy + 21.4f * s);
                auxPath.close();
                shapePath.op(auxPath, Path.Op.DIFFERENCE);
            } else if (kind == KIND_FEED) {
                tmpR.set(ox + 4.2f * s, oy + 9.2f * s, ox + 19.8f * s, oy + 21.2f * s);
                shapePath.addRoundRect(tmpR, 2.5f * s, 2.5f * s, Path.Direction.CW);
                tmpR.set(ox + 6.2f * s, oy + 5.8f * s, ox + 17.8f * s, oy + 7.6f * s);
                shapePath.addRoundRect(tmpR, 0.9f * s, 0.9f * s, Path.Direction.CW);
                tmpR.set(ox + 8.4f * s, oy + 2.8f * s, ox + 15.6f * s, oy + 4.5f * s);
                shapePath.addRoundRect(tmpR, 0.85f * s, 0.85f * s, Path.Direction.CW);
            } else if (kind == KIND_SEARCH) {
                float cx = ox + 10.0f * s;
                float cy = oy + 10.0f * s;
                shapePath.addCircle(cx, cy, 7.2f * s, Path.Direction.CW);
                auxPath.addCircle(cx, cy, 5.0f * s, Path.Direction.CW);
                shapePath.op(auxPath, Path.Op.DIFFERENCE);

                auxPath.reset();
                tmpR.set(ox + 15.9f * s, oy + 8.9f * s, ox + 23.6f * s, oy + 11.1f * s);
                auxPath.addRoundRect(tmpR, 1.1f * s, 1.1f * s, Path.Direction.CW);
                tmpMat.reset();
                tmpMat.setRotate(45f, cx, cy);
                auxPath.transform(tmpMat);
                shapePath.op(auxPath, Path.Op.UNION);
            } else if (kind == KIND_LIBRARY) {
                tmpR.set(ox + 3.8f * s, oy + 3.8f * s, ox + 6.8f * s, oy + 20.2f * s);
                shapePath.addRoundRect(tmpR, 1.0f * s, 1.0f * s, Path.Direction.CW);
                tmpR.set(ox + 8.8f * s, oy + 3.8f * s, ox + 11.8f * s, oy + 20.2f * s);
                shapePath.addRoundRect(tmpR, 1.0f * s, 1.0f * s, Path.Direction.CW);

                tmpR.set(ox + 14.6f * s, oy + 3.8f * s, ox + 17.6f * s, oy + 20.2f * s);
                auxPath.addRoundRect(tmpR, 1.0f * s, 1.0f * s, Path.Direction.CW);
                tmpMat.reset();
                tmpMat.setRotate(-14f, ox + 16.1f * s, oy + 12.0f * s);
                auxPath.transform(tmpMat);
                shapePath.op(auxPath, Path.Op.UNION);
            }
        }

        private void rebuildShaders(int w, int h) {
            cachedActive = active;
            cachedDark = dark;
            shaderDirty = false;
            float hf = Math.max(1f, h);

            if (active) {
                if (dark) {
                    fillPaint.setColor(Color.WHITE);
                    fillPaint.setShader(new LinearGradient(0f, 0f, 0f, hf, new int[]{0xFFFFFFFF, 0xFFECEFF4}, null, Shader.TileMode.CLAMP));
                    hairlinePaint.setColor(Color.WHITE);
                    hairlinePaint.setStrokeWidth(0.45f * density);
                    hairlinePaint.setShader(new LinearGradient(0f, 0f, 0f, hf, new int[]{0x66FFFFFF, 0x00FFFFFF}, null, Shader.TileMode.CLAMP));
                } else {
                    fillPaint.setColor(Color.WHITE);
                    fillPaint.setShader(new LinearGradient(0f, 0f, 0f, hf, new int[]{0xFF1A1C22, 0xFF282B34}, null, Shader.TileMode.CLAMP));
                    hairlinePaint.setStrokeWidth(0f);
                    hairlinePaint.setShader(null);
                }
            } else {
                if (dark) {
                    fillPaint.setColor(Color.WHITE);
                    fillPaint.setShader(new LinearGradient(0f, 0f, 0f, hf, new int[]{0xADFFFFFF, 0x6BFFFFFF}, null, Shader.TileMode.CLAMP));
                    hairlinePaint.setColor(Color.WHITE);
                    hairlinePaint.setStrokeWidth(0.45f * density);
                    hairlinePaint.setShader(new LinearGradient(0f, 0f, 0f, hf, new int[]{0x48FFFFFF, 0x00FFFFFF}, null, Shader.TileMode.CLAMP));
                } else {
                    fillPaint.setColor(Color.WHITE);
                    fillPaint.setShader(new LinearGradient(0f, 0f, 0f, hf, new int[]{0x94000000, 0x5C000000}, null, Shader.TileMode.CLAMP));
                    hairlinePaint.setStrokeWidth(0f);
                    hairlinePaint.setShader(null);
                }
            }
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            int w = b.width(), h = b.height();
            if (w <= 0 || h <= 0) return;
            if (w != cachedW || h != cachedH) rebuildGeometry(w, h);
            if (shaderDirty || cachedActive != active || cachedDark != dark) rebuildShaders(w, h);
            int save = canvas.save();
            canvas.translate(b.left, b.top);
            canvas.drawPath(shapePath, fillPaint);
            if (dark && hairlinePaint.getStrokeWidth() > 0f) canvas.drawPath(shapePath, hairlinePaint);
            canvas.restoreToCount(save);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** Minimalist Liquid Glass Play/Pause button with progress ring and smooth Play <-> Pause morphing. */
    private static final class MiniPlayPauseDrawable extends Drawable {
        private static final long MORPH_DURATION_MS = 240L;
        private final View host;
        private final float density;
        private boolean isPlaying, isEnabled = true, dark = true, morphActive = false;
        private float progress = 0f, morphFrom = 0f, morphTo = 0f, morphT = 0f;
        private long morphStartMs = 0L;

        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint arcGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint discFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint discRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glyphFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF ringRect = new RectF(), barRectA = new RectF(), barRectB = new RectF();
        private final Path pathA = new Path(), pathB = new Path(), playPath = new Path();
        private float lastCx = -1f, lastCy = -1f, lastRingR = -1f, lastDiscR = -1f, lastGlyphD = -1f;
        private boolean lastDark = true;
        private boolean showGlow = true;
        private int accentColor = 0xFFFF5500;

        MiniPlayPauseDrawable(View host, float density, MiniPlayState initial, boolean dark) {
            this.host = host;
            this.density = density;
            this.dark = dark;
            if (initial != null) {
                this.isPlaying = initial.hasPlayState && initial.isPlaying;
                this.isEnabled = initial.isEnabled;
                this.progress = initial.progress;
            }
            this.morphT = this.morphFrom = this.morphTo = this.isPlaying ? 1f : 0f;

            trackPaint.setStyle(Paint.Style.STROKE);
            trackPaint.setStrokeWidth(2.3f * density);
            arcGlowPaint.setStyle(Paint.Style.STROKE);
            arcGlowPaint.setStrokeCap(Paint.Cap.ROUND);
            arcGlowPaint.setStrokeWidth(4.2f * density);
            arcGlowPaint.setColor(0x26FF5500);
            arcPaint.setStyle(Paint.Style.STROKE);
            arcPaint.setStrokeCap(Paint.Cap.ROUND);
            arcPaint.setStrokeWidth(2.3f * density);
            discFillPaint.setStyle(Paint.Style.FILL);
            discRimPaint.setStyle(Paint.Style.STROKE);
            discRimPaint.setStrokeWidth(0.65f * density);
            glyphFillPaint.setStyle(Paint.Style.FILL);
        }

        void setPlaying(boolean playing, boolean animate) {
            if (this.isPlaying == playing && animate) return;
            this.isPlaying = playing;
            float target = playing ? 1f : 0f;
            if (!animate) {
                morphActive = false;
                morphFrom = morphTo = morphT = target;
            } else {
                morphFrom = morphT;
                morphTo = target;
                morphStartMs = SystemClock.uptimeMillis();
                morphActive = true;
            }
            host.postInvalidateOnAnimation();
        }

        void setEnabledState(boolean enabled) {
            if (this.isEnabled != enabled) {
                this.isEnabled = enabled;
                host.postInvalidateOnAnimation();
            }
        }

        void setProgress(float progress) {
            if (Math.abs(this.progress - progress) > 0.001f) {
                this.progress = progress;
                host.postInvalidateOnAnimation();
            }
        }

        void setStyleOptions(boolean dark, boolean showGlow, int accentColor) {
            if (this.dark != dark || this.showGlow != showGlow || this.accentColor != accentColor) {
                this.dark = dark;
                this.showGlow = showGlow;
                this.accentColor = accentColor;
                lastDark = !dark;
                host.postInvalidateOnAnimation();
            }
        }

        void setDark(boolean dark) {
            if (this.dark != dark) {
                this.dark = dark;
                lastDark = !dark;
                host.postInvalidateOnAnimation();
            }
        }

        private void ensureShaders(float cx, float cy, float ringR, float discR, float glyphD) {
            if (Math.abs(cx - lastCx) < 0.25f && Math.abs(cy - lastCy) < 0.25f
                    && Math.abs(ringR - lastRingR) < 0.25f && Math.abs(discR - lastDiscR) < 0.25f
                    && Math.abs(glyphD - lastGlyphD) < 0.01f && lastDark == dark) return;
            lastGlyphD = glyphD;
            lastCx = cx;
            lastCy = cy;
            lastRingR = ringR;
            lastDiscR = discR;
            lastDark = dark;

            trackPaint.setColor(dark ? 0x2EFFFFFF : 0x1C000000);
            boolean stock = accentColor == 0xFFFF5500;
            int light = stock ? 0xFFFF6D24 : VisualizerConfig.lerpColor(accentColor, Color.WHITE, 0.14f);
            int deep = stock ? 0xFFE64300 : VisualizerConfig.lerpColor(accentColor, Color.BLACK, 0.10f);
            arcGlowPaint.setColor(WidgetPaletteExtractor.withAlpha(accentColor, 0x26));
            SweepGradient sg = new SweepGradient(cx, cy, new int[]{light, accentColor, deep, light}, new float[]{0f, 0.35f, 0.72f, 1f});
            Matrix m = new Matrix();
            m.setRotate(-90f, cx, cy);
            sg.setLocalMatrix(m);
            arcPaint.setShader(sg);

            discFillPaint.setColor(Color.WHITE);
            discFillPaint.setShader(new LinearGradient(cx, cy - discR, cx, cy + discR,
                    dark ? new int[]{0x26FFFFFF, 0x12FFFFFF} : new int[]{0x88FFFFFF, 0x44FFFFFF}, null, Shader.TileMode.CLAMP));
            discRimPaint.setColor(Color.WHITE);
            discRimPaint.setShader(new LinearGradient(cx - discR * 0.75f, cy - discR * 0.75f, cx + discR * 0.75f, cy + discR * 0.75f,
                    dark ? new int[]{0x74FFFFFF, 0x1CFFFFFF, 0x40FFFFFF} : new int[]{0xB8FFFFFF, 0x24000000, 0x48FFFFFF},
                    new float[]{0f, 0.52f, 1f}, Shader.TileMode.CLAMP));
            float gh = 7.2f * glyphD;
            glyphFillPaint.setColor(Color.WHITE);
            glyphFillPaint.setShader(new LinearGradient(0f, -gh, 0f, gh,
                    dark ? new int[]{0xFFFFFFFF, 0xFFE6EBF2} : new int[]{0xFF1E2128, 0xFF12141A}, null, Shader.TileMode.CLAMP));
        }

        private static float lerp(float a, float b, float t) { return a + (b - a) * t; }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            if (morphActive) {
                float u = Math.max(0f, Math.min(1f, (SystemClock.uptimeMillis() - morphStartMs) / (float) MORPH_DURATION_MS));
                float eased = u < 0.5f ? 4f * u * u * u : 1f - (float) Math.pow(-2f * u + 2f, 3) * 0.5f;
                morphT = lerp(morphFrom, morphTo, eased);
                if (u >= 1f) { morphT = morphTo; morphActive = false; }
                else host.postInvalidateOnAnimation();
            }

            float cx = b.exactCenterX(), cy = b.exactCenterY();
            float maxR = Math.min(b.width(), b.height()) * 0.5f;
            float ringR = Math.min(maxR - 1.0f * density, 20.0f * density);
            float discR = Math.max(6f * density, ringR - 3.0f * density);
            float d = Math.max(density, Math.min(density * PLAY_GLYPH_SCALE, discR / 12.5f));
            ensureShaders(cx, cy, ringR, discR, d);

            int save = canvas.save();
            if (!isEnabled) canvas.saveLayerAlpha(b.left, b.top, b.right, b.bottom, 108);

            ringRect.set(cx - ringR, cy - ringR, cx + ringR, cy + ringR);
            canvas.drawCircle(cx, cy, ringR, trackPaint);
            float sweep = 360f * Math.max(0f, Math.min(1f, progress));
            if (sweep > 0.5f) {
                if (showGlow) canvas.drawArc(ringRect, -90f, sweep, false, arcGlowPaint);
                canvas.drawArc(ringRect, -90f, sweep, false, arcPaint);
            }
            canvas.drawCircle(cx, cy, discR, discFillPaint);
            canvas.drawCircle(cx, cy, discR, discRimPaint);

            float t = morphT;
            canvas.save();
            canvas.translate(cx, cy);
            float r = 7.8f * d;
            float h = 6.755f * d;
            float bx = -3.9f * d;
            float tx = r;
            float u = 0.185f;
            float crL = 2.5f * d;
            float dxSide = tx - bx;

            float pTopInX = bx + dxSide * u, pTopInY = -h + h * u;
            float pTipTopX = tx - dxSide * u, pTipTopY = -h * u;
            float pTipCtrlX = (pTipTopX + tx) * 0.5f, pTipCtrlY = pTipTopY * 0.5f;
            float pTipMidX = pTipCtrlX;
            float pTipBotX = pTipTopX, pTipBotY = -pTipTopY;
            float pTipBotCtrlX = pTipCtrlX, pTipBotCtrlY = -pTipTopY * 0.5f;
            float pBotInX = pTopInX, pBotInY = -pTopInY;

            if (t <= 0.005f) {
                playPath.reset();
                playPath.moveTo(bx, -(h - crL));
                playPath.quadTo(bx, -h, pTopInX, pTopInY);
                playPath.lineTo(pTipTopX, pTipTopY);
                playPath.quadTo(tx, 0f, pTipBotX, pTipBotY);
                playPath.lineTo(pBotInX, pBotInY);
                playPath.quadTo(bx, h, bx, h - crL);
                playPath.close();
                canvas.drawPath(playPath, glyphFillPaint);
            } else if (t >= 0.995f) {
                float outerX = 5.2f * d, innerX = 1.5f * d, halfH = 6.6f * d, c = 1.65f * d;
                barRectA.set(-outerX, -halfH, -innerX, halfH);
                barRectB.set(innerX, -halfH, outerX, halfH);
                canvas.drawRoundRect(barRectA, c, c, glyphFillPaint);
                canvas.drawRoundRect(barRectB, c, c, glyphFillPaint);
            } else {
                float outerX = 5.2f * d, innerX = 1.5f * d, halfH = 6.6f * d, c = 1.65f * d;
                float midX = (bx + tx) * 0.5f;
                float ov = 1.2f * d;
                float xA = midX + ov, yA = h * (tx - xA) / dxSide;
                float xB = midX - ov, yB = h * (tx - xB) / dxSide;

                pathA.reset();
                pathA.moveTo(lerp(bx, -outerX, t), lerp(-(h - crL), -halfH + c, t));
                pathA.quadTo(lerp(bx, -outerX, t), lerp(-h, -halfH, t), lerp(pTopInX, -outerX + c, t), lerp(pTopInY, -halfH, t));
                pathA.lineTo(lerp(xA, -innerX - c, t), lerp(-yA, -halfH, t));
                pathA.quadTo(lerp(xA, -innerX, t), lerp(-yA, -halfH, t), lerp(xA, -innerX, t), lerp(-yA, -halfH + c, t));
                pathA.lineTo(lerp(xA, -innerX, t), lerp(yA, halfH - c, t));
                pathA.quadTo(lerp(xA, -innerX, t), lerp(yA, halfH, t), lerp(xA, -innerX - c, t), lerp(yA, halfH, t));
                pathA.lineTo(lerp(pBotInX, -outerX + c, t), lerp(pBotInY, halfH, t));
                pathA.quadTo(lerp(bx, -outerX, t), lerp(h, halfH, t), lerp(bx, -outerX, t), lerp(h - crL, halfH - c, t));
                pathA.close();

                pathB.reset();
                pathB.moveTo(lerp(xB, innerX, t), lerp(-yB, -halfH + c, t));
                pathB.quadTo(lerp(xB, innerX, t), lerp(-yB, -halfH, t), lerp(xB, innerX + c, t), lerp(-yB, -halfH, t));
                pathB.lineTo(lerp(pTipTopX, outerX - c, t), lerp(pTipTopY, -halfH, t));
                pathB.quadTo(lerp(pTipCtrlX, outerX, t), lerp(pTipCtrlY, -halfH, t), lerp(pTipMidX, outerX, t), lerp(0f, -halfH + c, t));
                pathB.lineTo(lerp(pTipMidX, outerX, t), lerp(0f, halfH - c, t));
                pathB.quadTo(lerp(pTipBotCtrlX, outerX, t), lerp(pTipBotCtrlY, halfH, t), lerp(pTipBotX, outerX - c, t), lerp(pTipBotY, halfH, t));
                pathB.lineTo(lerp(xB, innerX + c, t), lerp(yB, halfH, t));
                pathB.quadTo(lerp(xB, innerX, t), lerp(yB, halfH, t), lerp(xB, innerX, t), lerp(yB, halfH - c, t));
                pathB.close();

                canvas.drawPath(pathA, glyphFillPaint);
                canvas.drawPath(pathB, glyphFillPaint);
            }
            canvas.restore();
            canvas.restoreToCount(save);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** Enlarged minimalist SoundCloud-themed heart (solid #FF5500 when liked, clean glass outline when unliked). */
    private static final class MiniHeartDrawable extends Drawable {
        private final View host;
        private final float density;
        private boolean liked, enabled, dark, popActive = false;
        private float popScale = 1f;
        private long popStartMs = 0L;

        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint outlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path heartPath = new Path();
        private final Matrix heartMat = new Matrix();
        private int cachedW = -1, cachedH = -1;
        private boolean cachedLiked = false, cachedDark = true, shaderDirty = true;
        private int accentColor = 0xFFFF5500;

        MiniHeartDrawable(View host, float density, boolean liked, boolean enabled, boolean dark) {
            this.host = host;
            this.density = density;
            this.liked = liked;
            this.enabled = enabled;
            this.dark = dark;
            glowPaint.setStyle(Paint.Style.STROKE);
            glowPaint.setStrokeWidth(3.4f * density);
            glowPaint.setStrokeJoin(Paint.Join.ROUND);
            glowPaint.setColor(0x22FF5500);
            fillPaint.setStyle(Paint.Style.FILL);
            outlinePaint.setStyle(Paint.Style.STROKE);
            outlinePaint.setStrokeJoin(Paint.Join.ROUND);
            outlinePaint.setStrokeCap(Paint.Cap.ROUND);
        }

        void syncState(boolean liked, boolean enabled, boolean dark, int accentColor) {
            if (this.accentColor != accentColor) {
                this.accentColor = accentColor;
                this.shaderDirty = true;
                host.postInvalidateOnAnimation();
            }
            if (enabled && this.liked != liked) {
                this.liked = liked;
                this.shaderDirty = true;
                this.popStartMs = SystemClock.uptimeMillis();
                this.popActive = true;
                host.postInvalidateOnAnimation();
            }
            if (this.enabled != enabled) {
                this.enabled = enabled;
                host.postInvalidateOnAnimation();
            }
            if (this.dark != dark) {
                this.dark = dark;
                this.shaderDirty = true;
                host.postInvalidateOnAnimation();
            }
        }

        private void rebuildPath(int w, int h) {
            cachedW = w;
            cachedH = h;
            shaderDirty = true;
            float cx = w * 0.5f, cy = h * 0.5f + 0.5f * density;
            float k = Math.min(Math.min(w, h) / 21f, density * 1.18f) * HEART_SCALE;
            heartPath.reset();
            heartPath.moveTo(cx, cy + 7.4f * k);
            heartPath.cubicTo(cx - 4.2f * k, cy + 4.7f * k, cx - 9.8f * k, cy + 0.8f * k, cx - 9.8f * k, cy - 3.2f * k);
            heartPath.cubicTo(cx - 9.8f * k, cy - 6.4f * k, cx - 7.3f * k, cy - 8.5f * k, cx - 4.5f * k, cy - 8.5f * k);
            heartPath.cubicTo(cx - 2.1f * k, cy - 8.5f * k, cx - 0.7f * k, cy - 7.1f * k, cx, cy - 5.6f * k);
            heartPath.cubicTo(cx + 0.7f * k, cy - 7.1f * k, cx + 2.1f * k, cy - 8.5f * k, cx + 4.5f * k, cy - 8.5f * k);
            heartPath.cubicTo(cx + 7.3f * k, cy - 8.5f * k, cx + 9.8f * k, cy - 6.4f * k, cx + 9.8f * k, cy - 3.2f * k);
            heartPath.cubicTo(cx + 9.8f * k, cy + 0.8f * k, cx + 4.2f * k, cy + 4.7f * k, cx, cy + 7.4f * k);
            heartPath.close();
            heartMat.setScale(HEART_WIDTH_SCALE, 1f, cx, cy);
            heartPath.transform(heartMat);
        }

        private void rebuildShaders(int w, int h) {
            cachedLiked = liked;
            cachedDark = dark;
            shaderDirty = false;
            float cy = h * 0.5f, r = 11f * density;
            if (liked) {
                fillPaint.setColor(Color.WHITE);
                fillPaint.setShader(new LinearGradient(0f, cy - r, 0f, cy + r,
                        new int[]{VisualizerConfig.lerpColor(accentColor, Color.WHITE, 0.14f), accentColor,
                                VisualizerConfig.lerpColor(accentColor, Color.BLACK, 0.14f)}, new float[]{0f, 0.52f, 1f}, Shader.TileMode.CLAMP));
                glowPaint.setColor(WidgetPaletteExtractor.withAlpha(accentColor, 0x22));
                outlinePaint.setColor(Color.WHITE);
                outlinePaint.setStrokeWidth(0.55f * density);
                outlinePaint.setShader(new LinearGradient(0f, cy - r, 0f, cy + r,
                        new int[]{0x48FFFFFF, 0x00FFFFFF}, null, Shader.TileMode.CLAMP));
            } else {
                fillPaint.setShader(null);
                fillPaint.setColor(dark ? 0x16FFFFFF : 0x0D000000);
                outlinePaint.setShader(null);
                outlinePaint.setStrokeWidth(1.75f * density);
                outlinePaint.setColor(dark ? 0xCCFFFFFF : 0x99000000);
            }
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            int w = b.width(), h = b.height();
            if (w <= 0 || h <= 0) return;
            if (w != cachedW || h != cachedH) rebuildPath(w, h);
            if (shaderDirty || cachedLiked != liked || cachedDark != dark) rebuildShaders(w, h);
            if (popActive) {
                float u = Math.max(0f, Math.min(1f, (SystemClock.uptimeMillis() - popStartMs) / 200f));
                popScale = 1f + 0.14f * (float) Math.sin(u * Math.PI);
                if (u >= 1f) { popScale = 1f; popActive = false; }
                else host.postInvalidateOnAnimation();
            }
            int save = canvas.save();
            canvas.translate(b.left, b.top);
            if (Math.abs(popScale - 1f) > 0.002f) canvas.scale(popScale, popScale, w * 0.5f, h * 0.5f);
            if (liked) canvas.drawPath(heartPath, glowPaint);
            canvas.drawPath(heartPath, fillPaint);
            canvas.drawPath(heartPath, outlinePaint);
            canvas.restoreToCount(save);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static final class BloomRimCache {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int[] colors = new int[3];
        private final float[] stops = new float[]{0f, 0.55f, 1f};
        private LinearGradient shader;
        private float lastL, lastT, lastR, lastB, lastAlpha, lastDeg;

        BloomRimCache() { paint.setStyle(Paint.Style.STROKE); }

        void draw(Canvas canvas, RectF rect, float radius, float strokePx, float alphaScale, float extraDegrees) {
            if (alphaScale <= 0.01f) return;
            if (shader == null || Math.abs(rect.left - lastL) > 0.25f || Math.abs(rect.top - lastT) > 0.25f
                    || Math.abs(rect.right - lastR) > 0.25f || Math.abs(rect.bottom - lastB) > 0.25f
                    || Math.abs(alphaScale - lastAlpha) > 0.015f || Math.abs(extraDegrees - lastDeg) > 0.2f) {
                lastL = rect.left; lastT = rect.top; lastR = rect.right; lastB = rect.bottom;
                lastAlpha = alphaScale; lastDeg = extraDegrees;
                double rad = extraDegrees * Math.PI / 180.0;
                float c = (float) Math.cos(rad), s = (float) Math.sin(rad);
                float cx = rect.centerX(), cy = rect.centerY(), hw = rect.width() * 0.5f, hh = rect.height() * 0.5f;
                colors[0] = Color.argb(Math.min(255, Math.round(220 * alphaScale)), 255, 255, 255);
                colors[1] = Color.argb(Math.min(255, Math.round(32 * alphaScale)), 255, 255, 255);
                colors[2] = Color.argb(Math.min(255, Math.round(98 * alphaScale)), 255, 255, 255);
                shader = new LinearGradient(cx + s * hw, cy - c * hh, cx - s * hw, cy + c * hh, colors, stops, Shader.TileMode.CLAMP);
            }
            paint.setStrokeWidth(strokePx);
            paint.setShader(shader);
            canvas.drawRoundRect(rect, radius, radius, paint);
        }
    }

    private static final class GlassSheenCache {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int[] colors = new int[3];
        private final float[] stops = new float[]{0f, 0.42f, 1f};
        private LinearGradient shader;
        private float lastTop, lastBottom;
        private boolean lastDark;

        GlassSheenCache() { paint.setStyle(Paint.Style.FILL); }

        void draw(Canvas canvas, RectF rect, float radius, boolean dark) {
            if (shader == null || Math.abs(rect.top - lastTop) > 0.25f
                    || Math.abs(rect.bottom - lastBottom) > 0.25f || lastDark != dark) {
                lastTop = rect.top; lastBottom = rect.bottom; lastDark = dark;
                colors[0] = dark ? 0x20FFFFFF : 0x36FFFFFF;
                colors[1] = 0x05FFFFFF;
                colors[2] = dark ? 0x18000000 : 0x08000000;
                shader = new LinearGradient(rect.centerX(), rect.top, rect.centerX(), rect.bottom, colors, stops, Shader.TileMode.CLAMP);
            }
            paint.setShader(shader);
            canvas.drawRoundRect(rect, radius, radius, paint);
        }
    }

    private static final class Controller implements
            View.OnAttachStateChangeListener,
            View.OnLayoutChangeListener,
            ViewTreeObserver.OnPreDrawListener,
            ViewTreeObserver.OnScrollChangedListener,
            ViewTreeObserver.OnGlobalLayoutListener,
            ViewTreeObserver.OnWindowFocusChangeListener,
            Choreographer.FrameCallback,
            MorphePrefs.Listener {

        private static final int MINI_MODE_UNDECIDED = 0;
        private static final int MINI_MODE_SWIPE_DOWN = 1;
        private static final int MINI_MODE_LONG_PRESS_FIRED = 2;
        private static final int MINI_MODE_PASSED = 3;

        private final ViewGroup bar;
        private final float density;
        private final float touchSlop;
        private final float touchSlopSq;

        private final GlassBackgroundDrawable bgDrawable;
        private final GlassOverlayDrawable fgDrawable;

        private RuntimeShader barShader, pillDispersionShader, highlightShader, miniLensShader;
        private RenderNode backdropNode, barGlassNode, pillCombinedNode, pillGlassNode;
        private RenderEffect baseEffect;
        private float baseEffectBlurPx = -1f;
        private float baseEffectSat = -1f;
        private int lastLgVersion = -1;
        private final float[] barKey = new float[8], barKeyLast = new float[8];
        private final float[] capsuleRadii = new float[4], pillRadii = new float[4], miniRadii = new float[4];
        private boolean barValid = false;

        private final ArrayList<View> visibleTabs = new ArrayList<>();
        private final ArrayList<RectF> tabRects = new ArrayList<>(), rectPool = new ArrayList<>();
        private float tabsTop = 0f, tabsBottom = 0f, tabsCenterY = 0f;
        private final boolean isRailClass;
        private float tabsLeft = 0f, tabsRight = 0f, tabsCenterX = 0f;
        private float capFrozenW = -1f;
        private final float[] menuOffset = new float[2];
        private final float[] tmpCY = new float[1], tmpH = new float[1];
        private View plusTabView;
        private long lastPlusScanMs = 0L, lastTabScanMs = 0L;
        private int lastTabCount = -1;
        private boolean tabsDirty = true;

        private Class<?> cachedTabClass, cachedItemDataClass;
        private Method cachedGetItemData, cachedGetItemId, cachedIsChecked, cachedMatGetIcon;
        private boolean cachedMatGetIconTried = false, cachedThemeDark;
        private long lastThemeCheckMs;

        private final RectF outerRect = new RectF(), pillRect = new RectF();
        private final Path clipPath = new Path(), capsulePath = new Path();
        private float capsuleRadius = 0f, capFrozenH = -1f, capFrozenBarW = -1f, capFrozenBarH = -1f;
        private final BloomRimCache barBloom = new BloomRimCache(), pillBloom = new BloomRimCache();
        private final GlassSheenCache barSheen = new GlassSheenCache();
        private final float[] tmpCX = new float[1], tmpW = new float[1];

        private final HashSet<View> ancestorSet = new HashSet<>();
        private final ArrayList<View> baseChain = new ArrayList<>();
        private final int[] tmpLoc3 = new int[2];
        private Drawable themeWindowBg;
        private long lastAncestorMs = 0L;
        private int lastAncestorMiniCount = -1;

        private boolean barBackdropDirty = true, miniBackdropDirty = true;
        private long lastBarCaptureMs = 0L, lastMiniCaptureMs = 0L, lastPreDrawMs = 0L;
        private boolean wasBarShown = false;
        private int lastBarWinX = Integer.MIN_VALUE, lastBarWinY = Integer.MIN_VALUE, lastSheetTop = Integer.MIN_VALUE;

        private final WeakHashMap<View, Drawable> miniOriginalBg = new WeakHashMap<>();
        private final WeakHashMap<View, MiniPlayerGlassDrawable> miniDrawables = new WeakHashMap<>();
        private final WeakHashMap<View, MiniPageViews> miniPageViews = new WeakHashMap<>();
        private final ArrayList<View> miniPagesList = new ArrayList<>(4);
        private ViewGroup miniPager;
        private View miniPageRoot;
        private int lastMiniPagerChildCount = -1;
        private long lastPageScanMs = 0L, lastMiniDiscoveryMs = 0L;

        private int idFollowBtn = -1, idLikeBtn = -1, idPlayPauseBtn = -1;
        private int idFooterTitle = -1, idFooterUser = -1, idFooterControls = -1;
        private int idPlayerRoot = -1, idTrackPageMore = -1;
        private boolean miniIdsResolved = false;

        private final ArrayList<ViewGroup> clipTouched = new ArrayList<>();
        private final ArrayList<Boolean> clipPrev = new ArrayList<>();
        private boolean overflowOn = false;
        private final int[] tmpLoc = new int[2], tmpLoc2 = new int[2], tmpLocMini = new int[2];
        private final int[] tmpRowA = new int[2], tmpRowB = new int[2];
        private final Rect tmpVisRect = new Rect();

        private boolean attached = false, capturing = false, barCaptured = false;
        private long lastHardResetMs = 0L, boostUntilMs = 0L, lastMiniSlowSearchMs = 0L, focusLostAtMs = 0L;
        private boolean activityWasStopped = false;
        private Application lifecycleApp;
        private Activity lifecycleActivity;
        private boolean frameScheduled = false, failureLogged = false, followSkipArmed = false;
        private int failureCount = 0;
        private long lastFrameNs = 0L, lastMiniSearchMs = 0L;

        private View miniPlayerPill, miniPlayerSheet;

        // Mini-player gesture state (swipe-down Play Next + long-press track menu)
        private View miniGesturePage;
        private boolean miniTouchActive = false;
        private boolean sendingSyntheticCancel = false;
        private int miniMode = MINI_MODE_UNDECIDED;
        private float miniDownRawX, miniDownRawY, miniMaxPullPx = 0f;
        private boolean miniThresholdCrossed = false;
        private boolean miniHoldCompressed = false;
        private ValueAnimator miniBounceAnim;
        private TextView toastPillView;
        private final Runnable toastHideRunnable = this::hideMiniToast;

        private final Runnable miniHoldScaleRunnable = new Runnable() {
            @Override
            public void run() {
                if (!miniTouchActive || miniMode != MINI_MODE_UNDECIDED || miniGesturePage == null) return;
                if (isPlayerExpanded() || !miniGesturePage.isAttachedToWindow()) return;
                miniHoldCompressed = true;
                resetMiniPivotCenter(miniGesturePage);
                miniGesturePage.animate().cancel();
                miniGesturePage.animate().scaleX(0.965f).scaleY(0.965f)
                        .setDuration(140L).setInterpolator(new DecelerateInterpolator()).start();
            }
        };

        private final Runnable miniLongPressRunnable = new Runnable() {
            @Override
            public void run() {
                if (!miniTouchActive || miniMode != MINI_MODE_UNDECIDED || miniGesturePage == null) return;
                View page = miniGesturePage;
                if (isPlayerExpanded() || !page.isAttachedToWindow() || !page.isShown()) return;
                miniMode = MINI_MODE_LONG_PRESS_FIRED;
                miniHoldCompressed = false;
                if (lastDownEv != null) {
                    sendSyntheticCancel(lastDownEv);
                }
                performHaptic(page, HapticFeedbackConstants.LONG_PRESS);
                animateMiniPopBounce(page);
                openTrackMoreMenu(page);
            }
        };
        private MotionEvent lastDownEv;

        private Window hookedWindow;
        private Window.Callback origWindowCallback, proxyWindowCallback;
        private volatile boolean hookActive = false;
        private boolean windowHooked = false;
        private ViewTreeObserver registeredObserver;

        private int currentIndex = 0;
        private float springValue = 0f, springVel = 0f, springTarget = 0f;
        private float pressProgress = 0f, pressVel = 0f, pressTarget = 0f;
        private float scaleX = 1f, scaleXVel = 0f, scaleXTarget = 1f;
        private float scaleY = 1f, scaleYVel = 0f, scaleYTarget = 1f;
        private float dragVelocity = 0f, spX = 0f, spV = 0f;

        private boolean directBarCapture = false, trackingTouch = false, isDragging = false;
        private float downX, downY, lastTouchX;
        private float lastTouchY;
        private int touchStartIndex = 0, touchDownTargetIndex = 0;

        private static final class MiniPageViews {
            boolean scanned;
            int lastChildCount = -1;
            View followBtn, likeBtn, playPauseBtn;
            TextView titleTv, userTv;
            boolean followHidden;
        }

        Controller(ViewGroup bar) {
            this.bar = bar;
            this.isRailClass = bar.getClass().getName().endsWith(".RailTabBar")
                    || bar.getClass().getName().contains("NavigationRail");
            this.density = bar.getResources().getDisplayMetrics().density;
            this.touchSlop = ViewConfiguration.get(bar.getContext()).getScaledTouchSlop();
            this.touchSlopSq = touchSlop * touchSlop;
            this.bgDrawable = new GlassBackgroundDrawable();
            this.fgDrawable = new GlassOverlayDrawable();
            if (Build.VERSION.SDK_INT >= 33) {
                barShader = safeShader(LiquidGlassControls.PILL_REFRACTION_DISPERSION_SHADER);
                pillDispersionShader = safeShader(LiquidGlassControls.PILL_REFRACTION_DISPERSION_SHADER);
                miniLensShader = safeShader(LiquidGlassControls.PILL_REFRACTION_DISPERSION_SHADER);
                highlightShader = safeShader(INTERACTIVE_HIGHLIGHT_SHADER);
            }
        }

        private RuntimeShader safeShader(String src) {
            try { return new RuntimeShader(src); }
            catch (Throwable t) { logOnce(t); return null; }
        }

        private void logOnce(Throwable t) {
            if (failureCount >= 5) return;
            failureCount++;
            failureLogged = true;
            Log.e(TAG, "liquid glass failure", t);
        }

        private static boolean isViewPagerClass(Class<?> cls) {
            Class<?> c = cls;
            int guard = 0;
            while (c != null && c != Object.class && guard++ < 8) {
                String n = c.getName();
                if (n.contains("ViewPager") || n.contains("TrackPager")) return true;
                c = c.getSuperclass();
            }
            return false;
        }

        private void performHaptic(View v, int code) {
            if (v == null || !LiquidGlassConfig.get().haptics) return;
            try { v.performHapticFeedback(code); } catch (Throwable ignored) {}
        }

        private void resetMiniPivotCenter(View v) {
            if (v.getWidth() > 0) v.setPivotX(v.getWidth() * 0.5f);
            if (v.getHeight() > 0) v.setPivotY(v.getHeight() * 0.5f);
        }

        private void clearLastDownEv() {
            if (lastDownEv != null) {
                lastDownEv.recycle();
                lastDownEv = null;
            }
        }

        private void cancelMiniGestureTimers() {
            bar.removeCallbacks(miniLongPressRunnable);
            bar.removeCallbacks(miniHoldScaleRunnable);
        }

        private void sendSyntheticCancel(MotionEvent src) {
            if (origWindowCallback == null || src == null) return;
            MotionEvent cancel = MotionEvent.obtain(src);
            cancel.setAction(MotionEvent.ACTION_CANCEL);
            sendingSyntheticCancel = true;
            try {
                origWindowCallback.dispatchTouchEvent(cancel);
            } catch (Throwable ignored) {
            } finally {
                sendingSyntheticCancel = false;
                cancel.recycle();
            }
        }

        private boolean isVerticalLayout() {
            return isRailClass || (bar.getWidth() > 0 && bar.getHeight() > bar.getWidth() * 1.4f);
        }

        private float computeMiniMaxDownTravelPx(View page) {
            updateGeometry();
            page.getLocationOnScreen(tmpLocMini);
            float miniRestBottom = tmpLocMini[1] + page.getHeight() - page.getTranslationY();
            float avail;
            if (isVerticalLayout()) {
                View root = bar.getRootView();
                int rootH = root != null ? root.getHeight() : 0;
                avail = rootH > 0 ? (rootH - miniRestBottom - dpf(8f)) : dpf(SWIPE_MAX_PULL_DP);
            } else {
                bar.getLocationOnScreen(tmpLoc);
                float navTop = tmpLoc[1] + outerRect.top;
                avail = navTop - miniRestBottom - dpf(SWIPE_NAV_GUARD_DP);
            }
            if (avail <= dpf(1f)) return 0f;
            return Math.min(avail, dpf(SWIPE_MAX_PULL_DP));
        }

        private ViewGroup getOverlayHost() {
            View root = bar.getRootView();
            if (root == null) return null;
            View content = root.findViewById(android.R.id.content);
            if (content instanceof ViewGroup) return (ViewGroup) content;
            return root instanceof ViewGroup ? (ViewGroup) root : null;
        }

        private void showMiniToast(View page) {
            ViewGroup host = getOverlayHost();
            if (host == null) return;
            Context ctx = host.getContext();
            String msg = "Play next";
            try {
                int id = ctx.getResources().getIdentifier("menu_play_first", "string", ctx.getPackageName());
                if (id != 0) {
                    String s = ctx.getResources().getString(id);
                    if (s != null && !s.isEmpty()) msg = s;
                }
            } catch (Throwable ignored) {}

            boolean dark = isDarkTheme();
            if (toastPillView == null) {
                toastPillView = new TextView(ctx);
                toastPillView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                toastPillView.setTypeface(Typeface.DEFAULT_BOLD);
                toastPillView.setGravity(Gravity.CENTER);
                toastPillView.setPadding(dp(14f), dp(7f), dp(14f), dp(7f));
                toastPillView.setElevation(dpf(64f));
                toastPillView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                toastPillView.setVisibility(View.GONE);
            }
            if (toastPillView.getParent() != host) {
                if (toastPillView.getParent() instanceof ViewGroup) {
                    ((ViewGroup) toastPillView.getParent()).removeView(toastPillView);
                }
                host.addView(toastPillView, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dpf(18f));
            bg.setColor(dark ? 0xE61A1A20 : 0xF2F5F7FC);
            LiquidGlassConfig.Snapshot lg = LiquidGlassConfig.get();
            bg.setStroke(dp(1f), WidgetPaletteExtractor.withAlpha(
                    lg.accentControls ? MorpheSettingsMenu.resolveAccentColor(ctx) : 0xFFFF5500, 0xB3));
            toastPillView.setBackground(bg);
            toastPillView.setTextColor(dark ? 0xFFFFFFFF : 0xFF14161C);
            toastPillView.setText(msg);
            toastPillView.measure(
                    View.MeasureSpec.makeMeasureSpec(host.getWidth(), View.MeasureSpec.AT_MOST),
                    View.MeasureSpec.makeMeasureSpec(host.getHeight(), View.MeasureSpec.AT_MOST));
            int tw = toastPillView.getMeasuredWidth();
            int th = toastPillView.getMeasuredHeight();

            page.getLocationOnScreen(tmpLocMini);
            host.getLocationOnScreen(tmpLoc2);
            float cx = (tmpLocMini[0] - tmpLoc2[0]) + page.getWidth() * 0.5f;
            float topY = (tmpLocMini[1] - tmpLoc2[1]) - page.getTranslationY();
            toastPillView.setX(Math.max(dpf(12f), Math.min(host.getWidth() - tw - dpf(12f), cx - tw * 0.5f)));
            toastPillView.setY(topY - th - dpf(10f));

            bar.removeCallbacks(toastHideRunnable);
            toastPillView.animate().cancel();
            toastPillView.setVisibility(View.VISIBLE);
            toastPillView.setAlpha(0f);
            toastPillView.setScaleX(0.75f);
            toastPillView.setScaleY(0.75f);
            toastPillView.setTranslationY(dpf(10f));
            toastPillView.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
                    .setDuration(240L).setInterpolator(new OvershootInterpolator(2.0f)).start();
            bar.postDelayed(toastHideRunnable, 1250L);
        }

        private void hideMiniToast() {
            if (toastPillView == null || toastPillView.getVisibility() != View.VISIBLE) return;
            toastPillView.animate().cancel();
            toastPillView.animate().alpha(0f).scaleX(0.88f).scaleY(0.88f)
                    .translationY(dpf(6f)).setDuration(200L)
                    .withEndAction(() -> {
                        if (toastPillView != null) toastPillView.setVisibility(View.GONE);
                    }).start();
        }

        private void animateMiniPopBounce(final View page) {
            if (miniBounceAnim != null) miniBounceAnim.cancel();
            page.animate().cancel();
            resetMiniPivotCenter(page);
            final float startSx = page.getScaleX();
            final float startSy = page.getScaleY();
            miniBounceAnim = ValueAnimator.ofFloat(0f, 1f);
            miniBounceAnim.setDuration(260L);
            miniBounceAnim.setInterpolator(new OvershootInterpolator(1.35f));
            miniBounceAnim.addUpdateListener(anim -> {
                float f = (Float) anim.getAnimatedValue();
                page.setScaleX(startSx + (1f - startSx) * f);
                page.setScaleY(startSy + (1f - startSy) * f);
                miniBackdropDirty = true;
                page.invalidate();
            });
            miniBounceAnim.addListener(new AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(Animator animation) {
                    page.setScaleX(1f);
                    page.setScaleY(1f);
                    miniBounceAnim = null;
                }
            });
            miniBounceAnim.start();
        }

        private void animateMiniSwipeBounceBack(final View page, final boolean triggeredSuccess) {
            if (miniBounceAnim != null) miniBounceAnim.cancel();
            page.animate().cancel();
            final float startTy = page.getTranslationY();
            final float startSx = page.getScaleX();
            final float startSy = page.getScaleY();
            final MiniPlayerGlassDrawable md = miniDrawables.get(page);
            final float startGlow = md != null ? md.pullGlow : 0f;
            miniBounceAnim = ValueAnimator.ofFloat(0f, 1f);
            miniBounceAnim.setDuration(triggeredSuccess ? 320L : 260L);
            // Мягкий невысокий bounce вверх без провала к навбару.
            miniBounceAnim.setInterpolator(new OvershootInterpolator(triggeredSuccess ? 1.15f : 0.85f));
            miniBounceAnim.addUpdateListener(anim -> {
                float f = (Float) anim.getAnimatedValue();
                float ty = startTy * (1f - f);
                if (ty > startTy + dpf(0.2f)) ty = startTy;
                page.setTranslationY(ty);
                page.setScaleX(startSx + (1f - startSx) * f);
                page.setScaleY(startSy + (1f - startSy) * f);
                if (md != null) md.pullGlow = startGlow * Math.max(0f, 1f - f);
                miniBackdropDirty = true;
                page.invalidate();
            });
            miniBounceAnim.addListener(new AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(Animator animation) {
                    page.setTranslationY(0f);
                    page.setScaleX(1f);
                    page.setScaleY(1f);
                    if (md != null) md.pullGlow = 0f;
                    resetMiniPivotCenter(page);
                    miniBackdropDirty = true;
                    page.invalidate();
                    miniBounceAnim = null;
                }
            });
            miniBounceAnim.start();
        }

        private void animateMiniShakeReject(final View page) {
            animateMiniSwipeBounceBack(page, false);
            page.postDelayed(() -> {
                if (!page.isAttachedToWindow()) return;
                page.animate().translationX(dpf(6f)).setDuration(45L)
                        .withEndAction(() -> page.animate().translationX(-dpf(5f)).setDuration(60L)
                                .withEndAction(() -> page.animate().translationX(0f).setDuration(65L).start())
                                .start()).start();
            }, 60L);
        }

        private void openTrackMoreMenu(View miniPage) {
            resolveMiniIds(miniPage.getContext());
            if (idTrackPageMore <= 0) return;
            ViewParent p = miniPage.getParent();
            int hops = 0;
            while (p instanceof ViewGroup && hops < 8) {
                ViewGroup vg = (ViewGroup) p;
                if (vg == miniPager || (idPlayerRoot > 0 && vg.getId() == idPlayerRoot)) break;
                View moreBtn = vg.findViewById(idTrackPageMore);
                if (moreBtn != null) {
                    moreBtn.performClick();
                    return;
                }
                p = vg.getParent();
                hops++;
            }
        }

        private void detachMiniGestureOverlays() {
            bar.removeCallbacks(toastHideRunnable);
            if (toastPillView != null && toastPillView.getParent() instanceof ViewGroup) {
                ((ViewGroup) toastPillView.getParent()).removeView(toastPillView);
            }
        }

        private void setMiniPullGlow(View page, float glow) {
            MiniPlayerGlassDrawable d = miniDrawables.get(page);
            if (d != null) {
                float g = Math.max(0f, Math.min(1f, glow));
                if (Math.abs(d.pullGlow - g) > 0.002f) {
                    d.pullGlow = g;
                    page.invalidate();
                }
            }
        }

        private void resetMiniTransform(View page) {
            if (miniBounceAnim != null) {
                miniBounceAnim.cancel();
                miniBounceAnim = null;
            }
            if (page != null) {
                page.animate().cancel();
                page.setTranslationY(0f);
                page.setTranslationX(0f);
                page.setScaleX(1f);
                page.setScaleY(1f);
                setMiniPullGlow(page, 0f);
            }
        }

        private boolean isTouchOnMiniExcludedControl(View page, float rawX, float rawY) {
            MiniPageViews views = miniPageViews.get(page);
            if (views != null) {
                if (views.playPauseBtn != null && isTouchInsideView(views.playPauseBtn, rawX, rawY)) return true;
                if (views.likeBtn != null && isTouchInsideView(views.likeBtn, rawX, rawY)) return true;
            }
            return false;
        }

        private boolean handleMiniPlayerTouch(MotionEvent ev) {
            int action = ev.getActionMasked();
            float rawX = ev.getRawX();
            float rawY = ev.getRawY();

            if (action == MotionEvent.ACTION_DOWN) {
                cancelMiniGestureTimers();
                clearLastDownEv();
                miniTouchActive = false;
                miniMode = MINI_MODE_UNDECIDED;
                miniThresholdCrossed = false;
                miniHoldCompressed = false;
                miniGesturePage = null;

                if (isPlayerExpanded() || !isMiniPlayerCollapsedAndVisible()) return false;
                View target = pickPageFromPager();
                if (target == null || target.getAlpha() < 0.5f || !isTouchInsideView(target, rawX, rawY)) return false;
                if (isTouchOnMiniExcludedControl(target, rawX, rawY)) return false;

                miniGesturePage = target;
                miniDownRawX = rawX;
                miniDownRawY = rawY;
                miniMaxPullPx = computeMiniMaxDownTravelPx(target);
                miniTouchActive = true;
                lastDownEv = MotionEvent.obtain(ev);
                bar.postDelayed(miniHoldScaleRunnable, MINI_HOLD_SCALE_DELAY_MS);
                if (LiquidGlassConfig.get().miniLongPressMenu) bar.postDelayed(miniLongPressRunnable, MINI_LONG_PRESS_MS);
                return false;
            }

            if (!miniTouchActive || miniGesturePage == null) return false;
            View page = miniGesturePage;

            if (action == MotionEvent.ACTION_MOVE) {
                if (miniMode == MINI_MODE_LONG_PRESS_FIRED) return true;
                if (miniMode == MINI_MODE_PASSED) return false;

                float dx = rawX - miniDownRawX;
                float dy = rawY - miniDownRawY;
                if (miniMode == MINI_MODE_UNDECIDED) {
                    if (dx * dx + dy * dy <= touchSlopSq) return false;
                    cancelMiniGestureTimers();
                    if (miniHoldCompressed) {
                        miniHoldCompressed = false;
                        page.animate().scaleX(1f).scaleY(1f).setDuration(120L).start();
                    }
                    if (dy > 0f && dy > Math.abs(dx) * 1.25f) {
                        if (!LiquidGlassConfig.get().miniSwipeNext) {
                            miniMode = MINI_MODE_PASSED;
                            return false;
                        }
                        miniMode = MINI_MODE_SWIPE_DOWN;
                        miniMaxPullPx = computeMiniMaxDownTravelPx(page);
                        if (lastDownEv != null) sendSyntheticCancel(lastDownEv);
                        if (page.getHeight() > 0) {
                            page.setPivotX(page.getWidth() * 0.5f);
                            page.setPivotY(page.getHeight());
                        }
                        page.animate().cancel();
                    } else {
                        miniMode = MINI_MODE_PASSED;
                        return false;
                    }
                }

                // Swipe-down active: rubber-band travel strictly clamped above navbar + subtle squish + glass glow.
                float pull = Math.max(0f, dy);
                float rubber = 1f - (float) Math.exp(-pull / dpf(75f));
                float ty = miniMaxPullPx * rubber;
                page.setTranslationY(ty);
                page.setScaleY(1f - 0.055f * rubber);
                page.setScaleX(1f + 0.016f * rubber);
                miniBackdropDirty = true;
                page.invalidate();

                float triggerPx = dpf(SWIPE_NEXT_TRIGGER_DP);
                float progress = Math.min(1f, pull / triggerPx);
                if (!miniThresholdCrossed && pull >= triggerPx) {
                    miniThresholdCrossed = true;
                    performHaptic(page, Build.VERSION.SDK_INT >= 30
                            ? HapticFeedbackConstants.GESTURE_THRESHOLD_ACTIVATE
                            : HapticFeedbackConstants.CLOCK_TICK);
                } else if (miniThresholdCrossed && pull < triggerPx * 0.85f) {
                    miniThresholdCrossed = false;
                    if (Build.VERSION.SDK_INT >= 30) {
                        performHaptic(page, HapticFeedbackConstants.GESTURE_THRESHOLD_DEACTIVATE);
                    }
                }
                setMiniPullGlow(page, progress);
                return true;
            }

            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                cancelMiniGestureTimers();
                clearLastDownEv();
                int mode = miniMode;
                boolean crossed = miniThresholdCrossed;
                miniTouchActive = false;
                miniMode = MINI_MODE_UNDECIDED;
                miniThresholdCrossed = false;
                miniGesturePage = null;

                if (mode == MINI_MODE_SWIPE_DOWN) {
                    if (action == MotionEvent.ACTION_UP && crossed) {
                        Object qm = QUEUE_MANAGER_REF.get();
                        boolean added = false;
                        try { added = qm != null && enqueueCurrentTrackNext(qm); }
                        catch (Throwable t) { logOnce(t); }
                        if (added) {
                            performHaptic(page, Build.VERSION.SDK_INT >= 30
                                    ? HapticFeedbackConstants.CONFIRM
                                    : HapticFeedbackConstants.VIRTUAL_KEY);
                            animateMiniSwipeBounceBack(page, true);
                            showMiniToast(page);
                        } else {
                            performHaptic(page, Build.VERSION.SDK_INT >= 30
                                    ? HapticFeedbackConstants.REJECT
                                    : HapticFeedbackConstants.LONG_PRESS);
                            animateMiniShakeReject(page);
                        }
                    } else {
                        animateMiniSwipeBounceBack(page, false);
                    }
                    return true;
                }
                if (mode == MINI_MODE_LONG_PRESS_FIRED) {
                    return true;
                }
                if (miniHoldCompressed) {
                    miniHoldCompressed = false;
                    page.animate().scaleX(1f).scaleY(1f).setDuration(120L).start();
                }
                return false;
            }
            return false;
        }

        private void applyBarMaterialOverrides() {
            try { bar.getClass().getMethod("setItemActiveIndicatorEnabled", boolean.class).invoke(bar, false); } catch (Throwable ignored) {}
            try { bar.getClass().getMethod("setItemHorizontalTranslationEnabled", boolean.class).invoke(bar, false); } catch (Throwable ignored) {}
            try { bar.getClass().getMethod("setItemIconTintList", ColorStateList.class).invoke(bar, (Object) null); } catch (Throwable ignored) {}
            try { bar.getClass().getMethod("setItemIconSize", int.class).invoke(bar, dp(LiquidGlassConfig.get().iconSizeDp)); } catch (Throwable ignored) {}
            try {
                bar.getClass().getMethod("setItemPaddingTop", int.class).invoke(bar, dp(6f));
                bar.getClass().getMethod("setItemPaddingBottom", int.class).invoke(bar, dp(6f));
            } catch (Throwable ignored) {}
        }

        private void ensureBarDecorationsAttached(boolean forceReattach) {
            if (!LiquidGlassConfig.get().enabled) return;
            boolean bgReplaced = bar.getBackground() != bgDrawable;
            if (bgReplaced) {
                bar.setBackground(bgDrawable);
                barValid = false;
                barBackdropDirty = true;
            }
            if (bar.willNotDraw()) bar.setWillNotDraw(false);
            int bw = bar.getWidth(), bh = bar.getHeight();
            if (bw > 0 && bh > 0) {
                Rect fb = fgDrawable.getBounds();
                if (fb.width() != bw || fb.height() != bh) fgDrawable.setBounds(0, 0, bw, bh);
            }
            if (forceReattach || bgReplaced) {
                try {
                    bar.getOverlay().remove(fgDrawable);
                    bar.getOverlay().add(fgDrawable);
                } catch (Throwable ignored) {}
                applyBarMaterialOverrides();
            }
        }

        private void softRefresh() {
            if (!attached) return;
            barCaptured = false;
            barValid = false;
            barBackdropDirty = true;
            miniBackdropDirty = true;
            tabsDirty = true;
            for (int i = 0; i < miniPagesList.size(); i++) {
                MiniPlayerGlassDrawable md = miniDrawables.get(miniPagesList.get(i));
                if (md != null) {
                    md.valid = false;
                    md.captured = false;
                    md.lastRenderedBackdropGen = -1;
                    md.lastWinX = Integer.MIN_VALUE;
                }
            }
        }

        private void recoverAfterResume() {
            if (!LiquidGlassConfig.get().enabled) return;
            if (!attached) return;
            long now = SystemClock.uptimeMillis();
            lastHardResetMs = now;
            boostUntilMs = now + INSTALL_BOOST_MS;
            lastMiniDiscoveryMs = 0L;
            lastMiniPagerChildCount = -1;
            barCaptured = false;
            barValid = false;
            barBackdropDirty = true;
            miniBackdropDirty = true;
            tabsDirty = true;
            baseEffect = null;
            backdropNode = null;
            barGlassNode = null;
            pillCombinedNode = null;
            pillGlassNode = null;
            for (int i = 0; i < miniPagesList.size(); i++) {
                MiniPlayerGlassDrawable md = miniDrawables.get(miniPagesList.get(i));
                if (md != null) {
                    md.valid = false;
                    md.captured = false;
                    md.lastRenderedBackdropGen = -1;
                    md.lastWinX = Integer.MIN_VALUE;
                    md.glassNode = null;
                    md.backdropNode = null;
                }
            }
            if (hookedWindow == null || hookedWindow.getCallback() != proxyWindowCallback) {
                windowHooked = false;
                hookWindowTouch();
            }
            ensureBarDecorationsAttached(true);
            syncTabState(true);
            bar.invalidate();
        }

        private final Application.ActivityLifecycleCallbacks lifecycleCallbacks =
                new Application.ActivityLifecycleCallbacks() {
                    @Override public void onActivityCreated(Activity a, android.os.Bundle b) {}
                    @Override public void onActivityStarted(Activity a) {}
                    @Override public void onActivityResumed(Activity a) {
                        if (a != lifecycleActivity || !activityWasStopped) return;
                        activityWasStopped = false;
                        bar.post(() -> { if (attached) recoverAfterResume(); });
                    }
                    @Override public void onActivityPaused(Activity a) {}
                    @Override public void onActivityStopped(Activity a) {
                        if (a == lifecycleActivity) activityWasStopped = true;
                    }
                    @Override public void onActivitySaveInstanceState(Activity a, android.os.Bundle b) {}
                    @Override public void onActivityDestroyed(Activity a) {}
                };

        private void registerLifecycle() {
            if (lifecycleApp != null) return;
            try {
                Activity act = findActivity(bar.getContext());
                if (act == null) return;
                Application app = act.getApplication();
                if (app == null) return;
                lifecycleActivity = act;
                activityWasStopped = false;
                app.registerActivityLifecycleCallbacks(lifecycleCallbacks);
                lifecycleApp = app;
            } catch (Throwable t) { logOnce(t); }
        }

        private void unregisterLifecycle() {
            Application app = lifecycleApp;
            lifecycleApp = null;
            lifecycleActivity = null;
            activityWasStopped = false;
            if (app == null) return;
            try { app.unregisterActivityLifecycleCallbacks(lifecycleCallbacks); } catch (Throwable ignored) {}
        }

        private Drawable origBarBg;

        void install() {
            origBarBg = bar.getBackground();
            bar.addOnAttachStateChangeListener(this);
            bar.addOnLayoutChangeListener(this);
            if (LiquidGlassConfig.get().enabled) {
                bar.setWillNotDraw(false);
                bar.setBackground(bgDrawable);
                bar.getOverlay().add(fgDrawable);
                applyBarMaterialOverrides();
            }
            if (bar.isAttachedToWindow()) onViewAttachedToWindow(bar);
        }

        void onNavModelUpdated() {
            tabsDirty = true;
            barBackdropDirty = true;
            bar.post(() -> {
                if (!attached) return;
                tabsDirty = true;
                barBackdropDirty = true;
                ensureBarDecorationsAttached(false);
                syncTabState(false);
                bar.invalidate();
            });
        }

        void wakeMiniVisualizer() {
            if (!attached) return;
            bar.post(() -> {
                if (!attached || isMiniVisualizerBlocked()) return;
                for (int i = 0; i < miniPagesList.size(); i++) {
                    View page = miniPagesList.get(i);
                    if (page != null && page.isAttachedToWindow() && page.isShown()) page.postInvalidateOnAnimation();
                }
            });
        }

        private int lensPad() { return Math.round(dpf(LENS_OVERFLOW_DP)); }

        private void setLensOverflow(boolean on) {
            if (on == overflowOn) return;
            overflowOn = on;
            if (on) {
                clipTouched.clear();
                clipPrev.clear();
                ViewParent p = bar.getParent();
                for (int i = 0; i < 4 && p instanceof ViewGroup; i++) {
                    ViewGroup vg = (ViewGroup) p;
                    clipTouched.add(vg);
                    clipPrev.add(vg.getClipChildren());
                    vg.setClipChildren(false);
                    p = vg.getParent();
                }
            } else {
                for (int i = 0; i < clipTouched.size(); i++) clipTouched.get(i).setClipChildren(clipPrev.get(i));
                clipTouched.clear();
                clipPrev.clear();
            }
        }

        @Override
        public void onMorphePrefChanged(String key) {
            if (key == null || !key.startsWith(LiquidGlassConfig.KEY_PREFIX)) return;
            if (LiquidGlassConfig.K_ENABLED.equals(key)) {
                bar.post(() -> {
                    if (!attached) return;
                    if (!LiquidGlassConfig.get().enabled) {
                        cancelMiniGestureTimers();
                        clearLastDownEv();
                        resetMiniTransform(miniGesturePage);
                        detachMiniGestureOverlays();
                        setLensOverflow(false);
                        directBarCapture = false;
                        try { bar.getOverlay().remove(fgDrawable); } catch (Throwable ignored) {}
                        if (bar.getBackground() == bgDrawable) bar.setBackground(origBarBg);
                        restoreAllMiniStyles();
                        unhookWindowTouch();
                        bar.invalidate();
                        StandaloneMiniPlayerVisualizer.wake();
                    } else {
                        // панель могла стартовать выключенной, тогда наблюдатели ещё не подписаны
                        if (registeredObserver == null) startGlass();
                        ensureBarDecorationsAttached(true);
                        hookWindowTouch();
                        softRefresh();
                        lastMiniDiscoveryMs = 0L;
                        lastMiniSearchMs = 0L;
                        syncTabState(true);
                        locateAndStyleMiniPlayer();
                        bar.invalidate();
                    }
                });
                return;
            }
            bar.post(() -> {
                if (!attached || !LiquidGlassConfig.get().enabled) return;
                baseEffect = null;
                capFrozenH = -1f;
                capFrozenW = -1f;
                barValid = false;
                barBackdropDirty = true;
                miniBackdropDirty = true;
                tabsDirty = true;
                for (int i = 0; i < miniPagesList.size(); i++) {
                    View page = miniPagesList.get(i);
                    MiniPlayerGlassDrawable md = miniDrawables.get(page);
                    if (md != null) { md.valid = false; md.lastRenderedBackdropGen = -1; }
                    if (page != null) page.invalidate();
                }
                applyBarMaterialOverrides();
                syncTabState(true);
                if (refreshTrackedMiniPages()) bar.requestLayout();
                bar.invalidate();
            });
        }

        void teardown() {
            attached = false;
            MorphePrefs.removeListener(this);
            cancelMiniGestureTimers();
            clearLastDownEv();
            resetMiniTransform(miniGesturePage);
            detachMiniGestureOverlays();
            setLensOverflow(false);
            try {
                bar.removeOnAttachStateChangeListener(this);
                bar.removeOnLayoutChangeListener(this);
                if (registeredObserver != null && registeredObserver.isAlive()) {
                    registeredObserver.removeOnPreDrawListener(this);
                    registeredObserver.removeOnScrollChangedListener(this);
                    registeredObserver.removeOnGlobalLayoutListener(this);
                    registeredObserver.removeOnWindowFocusChangeListener(this);
                }
                registeredObserver = null;
                bar.getOverlay().remove(fgDrawable);
                if (bar.getBackground() == bgDrawable) bar.setBackground(origBarBg);
            } catch (Throwable ignored) {}
            if (frameScheduled) {
                Choreographer.getInstance().removeFrameCallback(this);
                frameScheduled = false;
            }
            restoreAllMiniStyles();
            unhookWindowTouch();
            unregisterLifecycle();
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            if (attached) return;
            attached = true;
            MorphePrefs.addListener(this);
            if (!LiquidGlassConfig.get().enabled) return;
            startGlass();
        }

        private void startGlass() {
            barCaptured = false;
            boostUntilMs = SystemClock.uptimeMillis() + INSTALL_BOOST_MS;
            tabsDirty = true;
            barValid = false;
            barBackdropDirty = true;
            miniBackdropDirty = true;
            lastPreDrawMs = SystemClock.uptimeMillis();
            wasBarShown = bar.isShown();
            try {
                hookWindowTouch();
                registerLifecycle();
                ensureBarDecorationsAttached(true);
                registeredObserver = bar.getViewTreeObserver();
                registeredObserver.addOnPreDrawListener(this);
                registeredObserver.addOnScrollChangedListener(this);
                registeredObserver.addOnGlobalLayoutListener(this);
                registeredObserver.addOnWindowFocusChangeListener(this);
                syncTabState(true);
                locateAndStyleMiniPlayer();
                scheduleFrame();
            } catch (Throwable t) { logOnce(t); }
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            attached = false;
            MorphePrefs.removeListener(this);
            cancelMiniGestureTimers();
            clearLastDownEv();
            resetMiniTransform(miniGesturePage);
            detachMiniGestureOverlays();
            try {
                if (registeredObserver != null && registeredObserver.isAlive()) {
                    registeredObserver.removeOnPreDrawListener(this);
                    registeredObserver.removeOnScrollChangedListener(this);
                    registeredObserver.removeOnGlobalLayoutListener(this);
                    registeredObserver.removeOnWindowFocusChangeListener(this);
                }
            } catch (Throwable ignored) {}
            registeredObserver = null;
            if (frameScheduled) {
                Choreographer.getInstance().removeFrameCallback(this);
                frameScheduled = false;
            }
            unhookWindowTouch();
            unregisterLifecycle();
            setLensOverflow(false);
            barValid = false;
        }

        @Override
        public void onWindowFocusChanged(boolean hasFocus) {
            long now = SystemClock.uptimeMillis();
            if (!hasFocus) {
                focusLostAtMs = now;
                cancelMiniGestureTimers();
                return;
            }
            if (!attached) return;
            long lostFor = focusLostAtMs == 0L ? 0L : now - focusLostAtMs;
            focusLostAtMs = 0L;
            if (lostFor >= FOCUS_HARD_RESET_MS && now - lastHardResetMs > HARD_RESET_COOLDOWN_MS) recoverAfterResume();
            else softRefresh();
        }

        @Override public void onScrollChanged() { barBackdropDirty = true; miniBackdropDirty = true; }

        @Override
        public void onGlobalLayout() {
            barBackdropDirty = true;
            miniBackdropDirty = true;
            tabsDirty = true;
            lastMiniDiscoveryMs = 0L;
            lastMiniPagerChildCount = -1;
            if (miniPlayerPill == null || !miniPlayerPill.isAttachedToWindow()) lastMiniSearchMs = 0L;
        }

        @Override
        public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                   int oldLeft, int oldTop, int oldRight, int oldBottom) {
            try {
                int nw = right - left, nh = bottom - top;
                if (nw != (oldRight - oldLeft) || nh != (oldBottom - oldTop)) {
                    capFrozenH = -1f;
                    capFrozenW = -1f;
                    backdropNode = null;
                    barGlassNode = null;
                    pillCombinedNode = null;
                    pillGlassNode = null;
                    barValid = false;
                    barCaptured = false;
                }
                ensureBarDecorationsAttached(false);
                fgDrawable.setBounds(0, 0, nw, nh);
                tabsDirty = true;
                barBackdropDirty = true;
                miniBackdropDirty = true;
                syncTabState(false);
            } catch (Throwable t) { logOnce(t); }
        }

        private Activity findActivity(Context ctx) {
            Context cur = ctx;
            int guard = 0;
            while (cur instanceof ContextWrapper && guard < 12) {
                if (cur instanceof Activity) return (Activity) cur;
                cur = ((ContextWrapper) cur).getBaseContext();
                guard++;
            }
            return null;
        }

        private void hookWindowTouch() {
            if (windowHooked) return;
            Activity act = findActivity(bar.getContext());
            if (act == null) return;
            final Window win = act.getWindow();
            if (win == null) return;
            final Window.Callback orig = win.getCallback();
            if (orig == null) return;
            try {
                ClassLoader loader = orig.getClass().getClassLoader();
                if (loader == null) loader = Window.Callback.class.getClassLoader();
                Window.Callback proxy = (Window.Callback) Proxy.newProxyInstance(
                        loader,
                        new Class<?>[]{Window.Callback.class},
                        (p, method, args) -> {
                            if (hookActive && !sendingSyntheticCancel && args != null && args.length == 1
                                    && "dispatchTouchEvent".equals(method.getName())
                                    && args[0] instanceof MotionEvent) {
                                try {
                                    if (interceptWindowTouch((MotionEvent) args[0])) return Boolean.TRUE;
                                } catch (Throwable t) { logOnce(t); }
                            }
                            try { return method.invoke(orig, args); }
                            catch (InvocationTargetException e) { throw e.getCause() != null ? e.getCause() : e; }
                        }
                );
                win.setCallback(proxy);
                hookedWindow = win;
                origWindowCallback = orig;
                proxyWindowCallback = proxy;
                hookActive = true;
                windowHooked = true;
            } catch (Throwable ignored) {}
        }

        private void unhookWindowTouch() {
            hookActive = false;
            Window w = hookedWindow;
            try {
                if (w != null && proxyWindowCallback != null && w.getCallback() == proxyWindowCallback) {
                    w.setCallback(origWindowCallback);
                }
            } catch (Throwable ignored) {}
            hookedWindow = null;
            proxyWindowCallback = null;
            origWindowCallback = null;
            windowHooked = false;
            directBarCapture = false;
        }

        private boolean isTouchInsideView(View v, float rawX, float rawY) {
            if (v == null || !v.isAttachedToWindow() || !v.isShown() || v.getWidth() <= 0) return false;
            v.getLocationOnScreen(tmpLoc2);
            return rawX >= tmpLoc2[0] && rawX <= tmpLoc2[0] + v.getWidth()
                    && rawY >= tmpLoc2[1] && rawY <= tmpLoc2[1] + v.getHeight();
        }

        private boolean interceptWindowTouch(MotionEvent ev) {
            if (!LiquidGlassConfig.get().enabled) return false;
            if (!attached || !bar.isShown() || bar.getWidth() <= 0) return false;
            if (directBarCapture) {
                bar.getLocationOnScreen(tmpLoc);
                int action = ev.getActionMasked();
                handleDirectBarTouch(action, ev.getRawX() - tmpLoc[0], ev.getRawY() - tmpLoc[1]);
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) directBarCapture = false;
                return true;
            }
            if (handleMiniPlayerTouch(ev)) return true;

            float rawX = ev.getRawX(), rawY = ev.getRawY();
            if (ev.getActionMasked() == MotionEvent.ACTION_DOWN && !isPlayerExpanded()) {
                bar.getLocationOnScreen(tmpLoc);
                float localX = rawX - tmpLoc[0], localY = rawY - tmpLoc[1];
                if (isVerticalLayout()) {
                    tabsDirty = true;
                    syncTabState(false);
                    if (visibleTabs.isEmpty()) return false;
                }
                updateGeometry();
                if (outerRect.width() > 0f
                        && localX >= outerRect.left - dpf(6f) && localX <= outerRect.right + dpf(6f)
                        && localY >= outerRect.top - dpf(8f) && localY <= outerRect.bottom + dpf(8f)
                        && isTouchInsideView(bar, rawX, rawY)) {
                    directBarCapture = true;
                    handleDirectBarTouch(MotionEvent.ACTION_DOWN, localX, localY);
                    return true;
                }
            }
            return false;
        }

        private void handleDirectBarTouch(int action, float x, float y) {
            tabsDirty = true;
            syncTabState(false);
            int count = visibleTabs.size();
            if (count <= 0) return;
            boolean vertical = isVerticalLayout();
            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    setLensOverflow(true);
                    trackingTouch = true;
                    isDragging = false;
                    downX = x; downY = y; lastTouchX = x; lastTouchY = y;
                    touchStartIndex = currentIndex;
                    touchDownTargetIndex = indexAt(x, y);
                    springTarget = touchDownTargetIndex;
                    pressTarget = 1f;
                    float ps = LiquidGlassConfig.get().lensPressScale;
                    scaleXTarget = ps;
                    scaleYTarget = ps;
                    scheduleFrame();
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (!trackingTouch) return;
                    float dx = x - downX, dy = y - downY;
                    if (!isDragging && (dx * dx + dy * dy) > touchSlopSq) isDragging = true;
                    if (isDragging) {
                        float deltaIdx;
                        if (vertical) {
                            deltaIdx = (y - lastTouchY) / avgTabHeight();
                        } else {
                            float stepDx = x - lastTouchX;
                            boolean isLtr = bar.getLayoutDirection() == View.LAYOUT_DIRECTION_LTR;
                            deltaIdx = (stepDx / avgTabWidth()) * (isLtr ? 1f : -1f);
                        }
                        springTarget = Math.max(0f, Math.min(count - 1f, springTarget + deltaIdx));
                        dragVelocity = deltaIdx * 12f;
                        scheduleFrame();
                    }
                    lastTouchX = x; lastTouchY = y;
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (!trackingTouch) return;
                    trackingTouch = false;
                    int target = action == MotionEvent.ACTION_CANCEL ? touchStartIndex
                            : Math.max(0, Math.min(count - 1, Math.round(springTarget)));
                    pressTarget = 0f; scaleXTarget = 1f; scaleYTarget = 1f; dragVelocity = 0f;
                    if (action == MotionEvent.ACTION_UP) {
                        int clickIdx = isDragging ? target : touchDownTargetIndex;
                        currentIndex = clickIdx;
                        springTarget = clickIdx;
                        dispatchTabClick(clickIdx);
                    } else {
                        springTarget = touchStartIndex;
                    }
                    isDragging = false;
                    scheduleFrame();
                    break;
                default:
                    break;
            }
        }

        private ViewGroup getMenuView() {
            ViewGroup first = (bar.getChildCount() > 0 && bar.getChildAt(0) instanceof ViewGroup)
                    ? (ViewGroup) bar.getChildAt(0) : null;
            if (!isVerticalLayout()) return first;
            // в рейле первым потомком может быть не меню (header, обёртка): ищем контейнер с вкладками
            ViewGroup found = findTabContainer(bar, true, 0);
            if (found == null) found = findTabContainer(bar, false, 0);
            return found != null ? found : first;
        }

        // Позиция меню в координатах панели: одна и та же для вкладок и для картинки в линзе
        private void menuOffsetInBar(View menu, float[] out) {
            out[0] = 0f;
            out[1] = 0f;
            if (menu == bar) return;
            if (menu.getParent() == bar) {
                out[0] = menu.getLeft() + menu.getTranslationX();
                out[1] = menu.getTop() + menu.getTranslationY();
                return;
            }
            View p = menu;
            while (p != null && p != bar) {
                out[0] += p.getLeft() + p.getTranslationX() - p.getScrollX();
                out[1] += p.getTop() + p.getTranslationY() - p.getScrollY();
                p = p.getParent() instanceof View ? (View) p.getParent() : null;
            }
        }

        private ViewGroup findTabContainer(ViewGroup group, boolean byItemData, int depth) {
            int tabs = 0;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child.getVisibility() != View.VISIBLE) continue;
                if (byItemData ? invokeItemData(child) != null : child.isClickable()) tabs++;
            }
            if (tabs >= (byItemData ? 2 : 3)) return group;
            if (depth >= 4) return null;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child instanceof ViewGroup) {
                    ViewGroup found = findTabContainer((ViewGroup) child, byItemData, depth + 1);
                    if (found != null) return found;
                }
            }
            return null;
        }

        private Object invokeItemData(View child) {
            try {
                Class<?> cls = child.getClass();
                if (cachedTabClass != cls) {
                    cachedTabClass = cls;
                    cachedGetItemData = cls.getMethod("getItemData");
                }
                return cachedGetItemData != null ? cachedGetItemData.invoke(child) : null;
            } catch (Throwable ignored) { return null; }
        }

        private int getTabItemId(View child) {
            if (child == null) return View.NO_ID;
            try {
                Object itemData = invokeItemData(child);
                if (itemData != null) {
                    Class<?> cls = itemData.getClass();
                    if (cachedItemDataClass != cls) {
                        cachedItemDataClass = cls;
                        cachedGetItemId = cls.getMethod("getItemId");
                        cachedIsChecked = cls.getMethod("isChecked");
                    }
                    Object idObj = cachedGetItemId != null ? cachedGetItemId.invoke(itemData) : null;
                    if (idObj instanceof Integer) return (Integer) idObj;
                }
            } catch (Throwable ignored) {}
            return child.getId();
        }

        private boolean isTabViewSelected(View child) {
            if (child == null) return false;
            if (child.isSelected() || child.isActivated()) return true;
            try {
                Object itemData = invokeItemData(child);
                if (itemData != null) {
                    Class<?> cls = itemData.getClass();
                    if (cachedItemDataClass != cls) {
                        cachedItemDataClass = cls;
                        cachedGetItemId = cls.getMethod("getItemId");
                        cachedIsChecked = cls.getMethod("isChecked");
                    }
                    Object checked = cachedIsChecked != null ? cachedIsChecked.invoke(itemData) : null;
                    if (checked instanceof Boolean && (Boolean) checked) return true;
                }
            } catch (Throwable ignored) {}
            return false;
        }

        private static boolean isSearchToken(String s) {
            return s.contains("search") || s.contains("поиск") || s.contains("tìm kiếm") || s.contains("tim kiem") || s.contains("検索");
        }

        private static boolean isPlusToken(String s) {
            return s.contains("upload") || s.contains("create") || s.contains("plus") || s.contains("record")
                    || s.contains("compose") || s.contains("tạo") || s.contains("tao moi")
                    || s.contains("создат") || s.contains("создай") || s.contains("загруз") || s.contains("добавить")
                    || s.contains("作成") || s.contains("アップロード") || s.contains("レコード") || s.contains("追加");
        }

        private static boolean isHomeToken(String s) {
            return s.contains("home") || s.contains("discover") || s.contains("главная") || s.contains("trang chủ") || s.contains("ホーム");
        }

        private static boolean isFeedToken(String s) {
            return s.contains("feed") || s.contains("stream") || s.contains("лента") || s.contains("bảng tin") || s.contains("フィード");
        }

        private static boolean isLibraryToken(String s) {
            return s.contains("library") || s.contains("collection") || s.contains("архив") || s.contains("библиот") || s.contains("thư viện") || s.contains("ライブラリ");
        }

        private int classifyTextDeep(View v) {
            if (v instanceof TextView) {
                CharSequence t = ((TextView) v).getText();
                if (t != null && t.length() > 0) {
                    String s = t.toString().toLowerCase(Locale.ROOT);
                    if (isPlusToken(s)) return KIND_PLUS;
                    if (isHomeToken(s)) return KIND_HOME;
                    if (isFeedToken(s)) return KIND_FEED;
                    if (isSearchToken(s)) return KIND_SEARCH;
                    if (isLibraryToken(s)) return KIND_LIBRARY;
                }
            } else if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    int r = classifyTextDeep(vg.getChildAt(i));
                    if (r != KIND_UNKNOWN) return r;
                }
            }
            return KIND_UNKNOWN;
        }

        private int classifyTabView(View child, int childIndex) {
            if (child == null) return KIND_UNKNOWN;
            int itemId = getTabItemId(child);
            HashMap<Integer, Integer> byIdx = NAV_KIND_BY_INDEX;
            if (!byIdx.isEmpty()) {
                Integer k = byIdx.get(itemId);
                if (k != null) return k;
            }
            if (itemId != View.NO_ID && itemId != 0) {
                Integer k = NAV_KIND_BY_NAME_RES.get(itemId);
                if (k != null) return k;
                k = NAV_KIND_BY_ICON_RES.get(itemId);
                if (k != null) return k;
                try {
                    String entry = child.getResources().getResourceEntryName(itemId).toLowerCase(Locale.ROOT);
                    if (isPlusToken(entry)) return KIND_PLUS;
                    if (isHomeToken(entry)) return KIND_HOME;
                    if (isFeedToken(entry)) return KIND_FEED;
                    if (isSearchToken(entry)) return KIND_SEARCH;
                    if (isLibraryToken(entry)) return KIND_LIBRARY;
                } catch (Throwable ignored) {}
            }
            CharSequence cd = child.getContentDescription();
            if (cd != null && cd.length() > 0) {
                String s = cd.toString().toLowerCase(Locale.ROOT);
                if (isPlusToken(s)) return KIND_PLUS;
                if (isHomeToken(s)) return KIND_HOME;
                if (isFeedToken(s)) return KIND_FEED;
                if (isSearchToken(s)) return KIND_SEARCH;
                if (isLibraryToken(s)) return KIND_LIBRARY;
            }
            int fromText = classifyTextDeep(child);
            if (fromText != KIND_UNKNOWN) return fromText;
            if (!byIdx.isEmpty()) {
                Integer k = byIdx.get(childIndex);
                if (k != null) return k;
            }
            return KIND_UNKNOWN;
        }

        private void dispatchTabClick(int visibleIndex) {
            if (visibleIndex < 0 || visibleIndex >= visibleTabs.size()) return;
            final View tabView = visibleTabs.get(visibleIndex);
            boolean beforeSelected = isTabViewSelected(tabView);
            boolean handled = false;
            try { handled = tabView.performClick(); } catch (Throwable ignored) {}
            if (!handled && tabView != plusTabView && !beforeSelected && !isTabViewSelected(tabView)) {
                int itemId = getTabItemId(tabView);
                if (itemId != View.NO_ID) {
                    try { bar.getClass().getMethod("setSelectedItemId", int.class).invoke(bar, itemId); } catch (Throwable ignored) {}
                }
            }
            if (!beforeSelected && tabView != plusTabView && classifyTabView(tabView, visibleIndex) == KIND_SEARCH) {
                final long startMs = SystemClock.uptimeMillis();
                final long[] lastLayout = {startMs};
                final View root = bar.getRootView();
                final ViewTreeObserver.OnGlobalLayoutListener ll = () -> lastLayout[0] = SystemClock.uptimeMillis();
                root.getViewTreeObserver().addOnGlobalLayoutListener(ll);
                bar.postOnAnimation(new Runnable() {
                    @Override public void run() {
                        long now = SystemClock.uptimeMillis();
                        boolean timeout = now - startMs > 600L;
                        boolean settled = now - startMs >= 120L && now - lastLayout[0] >= 60L;
                        boolean alive = attached && tabView.isAttachedToWindow();
                        if (!alive || timeout || settled) {
                            ViewTreeObserver vto = root.getViewTreeObserver();
                            if (vto.isAlive()) vto.removeOnGlobalLayoutListener(ll);
                            if (alive) try { tabView.performClick(); } catch (Throwable ignored) {}
                            return;
                        }
                        bar.postOnAnimation(this);
                    }
                });
            }
        }

        private int indexAt(float x, float y) {
            int count = tabRects.size();
            if (count <= 0) return 0;
            boolean vertical = isVerticalLayout();
            int bestIdx = 0;
            float bestDist = Float.MAX_VALUE;
            for (int i = 0; i < count; i++) {
                RectF r = tabRects.get(i);
                if (vertical) {
                    if (y >= r.top && y <= r.bottom) return i;
                    float dist = Math.abs(y - r.centerY());
                    if (dist < bestDist) { bestDist = dist; bestIdx = i; }
                } else {
                    if (x >= r.left && x <= r.right) return i;
                    float dist = Math.abs(x - r.centerX());
                    if (dist < bestDist) { bestDist = dist; bestIdx = i; }
                }
            }
            return bestIdx;
        }

        private float avgTabWidth() {
            int div = Math.max(1, visibleTabs.size());
            if (tabRects.isEmpty()) return Math.max(1f, bar.getWidth() / (float) div);
            float sum = 0f;
            for (RectF r : tabRects) sum += r.width();
            return Math.max(1f, sum / tabRects.size());
        }

        private float avgTabHeight() {
            int div = Math.max(1, visibleTabs.size());
            if (tabRects.isEmpty()) return Math.max(1f, bar.getHeight() / (float) div);
            float sum = 0f;
            for (RectF r : tabRects) sum += r.height();
            return Math.max(1f, sum / tabRects.size());
        }

        private RectF obtainRect(int index) {
            while (rectPool.size() <= index) rectPool.add(new RectF());
            return rectPool.get(index);
        }

        private void clearBackground(View v) {
            Drawable bg = v.getBackground();
            if (bg == null || (bg instanceof ColorDrawable && ((ColorDrawable) bg).getColor() == Color.TRANSPARENT)) return;
            v.setBackgroundColor(Color.TRANSPARENT);
        }

        private void clearBackgroundsDeep(View v) {
            clearBackground(v);
            if (v.getClass().getName().contains("CardView")) {
                try {
                    v.getClass().getMethod("setCardBackgroundColor", int.class).invoke(v, Color.TRANSPARENT);
                    v.getClass().getMethod("setCardElevation", float.class).invoke(v, 0f);
                } catch (Throwable ignored) {}
            }
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) clearBackgroundsDeep(vg.getChildAt(i));
            }
        }

        private void hideLabelsDeep(View v) {
            if (v instanceof TextView) {
                if (v.getVisibility() != View.GONE) v.setVisibility(View.GONE);
            } else if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) hideLabelsDeep(vg.getChildAt(i));
            }
        }

        private ImageView findIcon(View v) {
            if (v instanceof ImageView) return (ImageView) v;
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    ImageView r = findIcon(vg.getChildAt(i));
                    if (r != null) return r;
                }
            }
            return null;
        }

        private void ensureIconBoxSize(ImageView icon, View tab, int targetPx) {
            ViewGroup.LayoutParams raw = icon.getLayoutParams();
            if (raw != null && (raw.width != targetPx || raw.height != targetPx)) {
                raw.width = targetPx;
                raw.height = targetPx;
                icon.setLayoutParams(raw);
            }
            ViewParent p = icon.getParent();
            while (p instanceof ViewGroup && p != tab) {
                ViewGroup vg = (ViewGroup) p;
                if (vg.getClipChildren()) vg.setClipChildren(false);
                if (vg.getClipToPadding()) vg.setClipToPadding(false);
                p = vg.getParent();
            }
        }

        private void centerPlusIconView(ImageView icon, View tab) {
            if (tab.getPaddingTop() != 0 || tab.getPaddingBottom() != 0) tab.setPadding(tab.getPaddingLeft(), 0, tab.getPaddingRight(), 0);
            if (tab instanceof ViewGroup && ((ViewGroup) tab).getClipChildren()) ((ViewGroup) tab).setClipChildren(false);
            if (icon.getScaleType() != ImageView.ScaleType.CENTER) icon.setScaleType(ImageView.ScaleType.CENTER);
            if (icon.getPaddingTop() != 0 || icon.getPaddingBottom() != 0 || icon.getPaddingLeft() != 0 || icon.getPaddingRight() != 0) {
                icon.setPadding(0, 0, 0, 0);
            }
            boolean lpChanged = false;
            View cur = icon;
            while (cur != null && cur != tab) {
                ViewParent p = cur.getParent();
                if (p instanceof LinearLayout && ((LinearLayout) p).getGravity() != Gravity.CENTER) {
                    ((LinearLayout) p).setGravity(Gravity.CENTER);
                }
                if (p instanceof ViewGroup && ((ViewGroup) p).getClipChildren()) ((ViewGroup) p).setClipChildren(false);
                ViewGroup.LayoutParams raw = cur.getLayoutParams();
                if (raw instanceof FrameLayout.LayoutParams) {
                    FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) raw;
                    boolean needSize = cur == icon && (lp.width != ViewGroup.LayoutParams.WRAP_CONTENT || lp.height != ViewGroup.LayoutParams.WRAP_CONTENT);
                    if (lp.gravity != Gravity.CENTER || lp.topMargin != 0 || lp.bottomMargin != 0 || needSize) {
                        lp.gravity = Gravity.CENTER; lp.topMargin = 0; lp.bottomMargin = 0;
                        if (needSize) { lp.width = ViewGroup.LayoutParams.WRAP_CONTENT; lp.height = ViewGroup.LayoutParams.WRAP_CONTENT; }
                        cur.setLayoutParams(lp);
                        lpChanged = true;
                    }
                } else if (raw instanceof LinearLayout.LayoutParams) {
                    LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) raw;
                    boolean needSize = cur == icon && (lp.width != ViewGroup.LayoutParams.WRAP_CONTENT || lp.height != ViewGroup.LayoutParams.WRAP_CONTENT);
                    if (lp.gravity != Gravity.CENTER || lp.topMargin != 0 || lp.bottomMargin != 0 || needSize) {
                        lp.gravity = Gravity.CENTER; lp.topMargin = 0; lp.bottomMargin = 0;
                        if (needSize) { lp.width = ViewGroup.LayoutParams.WRAP_CONTENT; lp.height = ViewGroup.LayoutParams.WRAP_CONTENT; }
                        cur.setLayoutParams(lp);
                        lpChanged = true;
                    }
                } else if (raw instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) raw;
                    if (lp.topMargin != 0 || lp.bottomMargin != 0) {
                        lp.topMargin = 0; lp.bottomMargin = 0; cur.setLayoutParams(lp); lpChanged = true;
                    }
                }
                if (p instanceof View && p != tab) {
                    View pv = (View) p;
                    if (pv.getPaddingTop() != 0 || pv.getPaddingBottom() != 0) pv.setPadding(pv.getPaddingLeft(), 0, pv.getPaddingRight(), 0);
                    cur = pv;
                } else break;
            }
            if (!lpChanged && tab.getHeight() > 0 && icon.getHeight() > 0) {
                float iconY = 0f;
                View w = icon;
                while (w != null && w != tab) {
                    iconY += w.getTop();
                    ViewParent par = w.getParent();
                    if (par instanceof View && par != tab) { iconY += ((View) par).getTranslationY(); w = (View) par; }
                    else break;
                }
                float ty = tab.getHeight() * 0.5f - (iconY + icon.getHeight() * 0.5f);
                if (Math.abs(ty - icon.getTranslationY()) > 0.5f) icon.setTranslationY(ty);
            }
        }

        private void stylePlusTab(View tab) {
            clearBackgroundsDeep(tab);
            hideLabelsDeep(tab);
            ImageView icon = findIcon(tab);
            if (icon != null) {
                if (icon.getImageTintList() != null) icon.setImageTintList(null);
                centerPlusIconView(icon, tab);
                boolean dark = isDarkTheme();
                Drawable cur = icon.getDrawable();
                boolean showChip = LiquidGlassConfig.get().showPlusChip;
                if (!(cur instanceof PlusIconDrawable) || ((PlusIconDrawable) cur).dark != dark
                        || ((PlusIconDrawable) cur).showChip != showChip) {
                    icon.setImageDrawable(new PlusIconDrawable(density, dark, showChip));
                }
            }
        }

        private void styleRegularTab(View tab, int kind, boolean selected, boolean dark) {
            ImageView icon = findIcon(tab);
            if (icon != null) {
                ensureIconBoxSize(icon, tab, dp(LiquidGlassConfig.get().iconSizeDp));
                if (kind == KIND_HOME || kind == KIND_FEED || kind == KIND_SEARCH || kind == KIND_LIBRARY) {
                    if (icon.getImageTintList() != null) icon.setImageTintList(null);
                    Drawable cur = icon.getDrawable();
                    if (cur instanceof GlassTabIconDrawable && ((GlassTabIconDrawable) cur).kind == kind) {
                        ((GlassTabIconDrawable) cur).setState(selected, dark);
                    } else {
                        icon.setImageDrawable(new GlassTabIconDrawable(kind, density, selected, dark));
                    }
                } else {
                    int tint = selected ? (dark ? 0xFFFFFFFF : 0xFF141418) : (dark ? 0x99FFFFFF : 0x80000000);
                    ColorStateList curTint = icon.getImageTintList();
                    if (curTint == null || curTint.getDefaultColor() != tint) icon.setImageTintList(ColorStateList.valueOf(tint));
                }
            }
            int labelColor = selected ? (dark ? 0xFFFFFFFF : 0xFF141418) : (dark ? 0xFFAAB0BA : 0xFF5A5E66);
            styleTabLabels(tab, labelColor);
        }

        private void styleTabLabels(View v, int textColor) {
            if (v instanceof TextView) {
                TextView tv = (TextView) v;
                float wantPx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 9.5f, tv.getResources().getDisplayMetrics());
                if (Math.abs(tv.getTextSize() - wantPx) > 0.05f) tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
                if (tv.getMaxLines() != 1 || !(tv.getTransformationMethod() instanceof SingleLineTransformationMethod)) tv.setSingleLine(true);
                if (tv.getCurrentTextColor() != textColor) tv.setTextColor(textColor);
            } else if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) styleTabLabels(vg.getChildAt(i), textColor);
            }
        }

        private void ensureMenuBounds(ViewGroup menu) {
            int barW = bar.getWidth();
            if (barW <= 0) return;
            if (isVerticalLayout()) {
                if (menu.getPaddingTop() != 0 || menu.getPaddingBottom() != 0) {
                    menu.setPadding(menu.getPaddingLeft(), 0, menu.getPaddingRight(), 0);
                }
                return;
            }
            if (menu.getPaddingLeft() != 0 || menu.getPaddingRight() != 0) menu.setPadding(0, menu.getPaddingTop(), 0, menu.getPaddingBottom());
            int availW = Math.max(dp(120f), barW - bar.getPaddingLeft() - bar.getPaddingRight());
            int menuMargin = dp(LiquidGlassConfig.get().capsuleMarginDp) + dp(CAPSULE_INNER_PAD_DP);
            int targetW = Math.max(dp(120f), availW - 2 * menuMargin);
            int targetH = dp(MENU_HEIGHT_DP);
            ViewGroup.LayoutParams raw = menu.getLayoutParams();
            if (raw instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) raw;
                int g = Gravity.LEFT | Gravity.CENTER_VERTICAL;
                if (lp.width != targetW || lp.height != targetH || lp.leftMargin != menuMargin || lp.rightMargin != 0 || lp.gravity != g) {
                    lp.width = targetW; lp.height = targetH; lp.leftMargin = menuMargin; lp.rightMargin = 0; lp.gravity = g;
                    menu.setLayoutParams(lp);
                }
            } else if (raw instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) raw;
                if (lp.width != targetW || lp.height != targetH || lp.leftMargin != menuMargin || lp.rightMargin != menuMargin) {
                    lp.width = targetW; lp.height = targetH; lp.leftMargin = menuMargin; lp.rightMargin = menuMargin;
                    menu.setLayoutParams(lp);
                }
            }
        }

        private void syncTabState(boolean snap) {
            if (!LiquidGlassConfig.get().enabled) return;
            long nowMs = SystemClock.uptimeMillis();
            if (!snap && !tabsDirty && !trackingTouch && (nowMs - lastTabScanMs) < TAB_RESCAN_INTERVAL_MS) return;
            tabsDirty = false;
            lastTabScanMs = nowMs;

            ViewGroup menu = getMenuView();
            if (menu == null) return;
            clearBackground(menu);
            ensureMenuBounds(menu);

            int rawCount = menu.getChildCount();
            if (rawCount <= 0) return;

            visibleTabs.clear();
            tabRects.clear();
            boolean scanPlus = snap || nowMs - lastPlusScanMs > 500L;
            if (scanPlus) { lastPlusScanMs = nowMs; plusTabView = null; }

            boolean dark = isDarkTheme();
            int selected = -1;
            menuOffsetInBar(menu, menuOffset);
            float menuLeft = menuOffset[0], menuTop = menuOffset[1];
            if (menu.getParent() == bar) {
                menuLeft = menu.getLeft();
                menuTop = menu.getTop();
            }
            float minTop = Float.MAX_VALUE, maxBottom = -Float.MAX_VALUE;
            float minLeft = Float.MAX_VALUE, maxRight = -Float.MAX_VALUE;

            for (int i = 0; i < rawCount; i++) {
                View child = menu.getChildAt(i);
                clearBackground(child);
                int kind = classifyTabView(child, i);
                if (kind == KIND_PLUS || (!scanPlus && child == plusTabView)) {
                    plusTabView = child;
                    stylePlusTab(child);
                } else {
                    styleRegularTab(child, kind, isTabViewSelected(child), dark);
                }
                if (child.getVisibility() == View.VISIBLE && child.getWidth() > 0 && child.getHeight() > 0) {
                    int visIdx = visibleTabs.size();
                    visibleTabs.add(child);
                    RectF r = obtainRect(visIdx);
                    r.set(menuLeft + child.getLeft(), menuTop + child.getTop(), menuLeft + child.getRight(), menuTop + child.getBottom());
                    tabRects.add(r);
                    if (r.top < minTop) minTop = r.top;
                    if (r.bottom > maxBottom) maxBottom = r.bottom;
                    if (r.left < minLeft) minLeft = r.left;
                    if (r.right > maxRight) maxRight = r.right;
                    if (isTabViewSelected(child)) selected = visIdx;
                }
            }

            int count = visibleTabs.size();
            if (count <= 0) return;
            tabsTop = minTop;
            tabsBottom = maxBottom;
            float sum = 0f;
            for (int i = 0; i < tabRects.size(); i++) sum += tabRects.get(i).centerY();
            tabsCenterY = sum / tabRects.size();
            tabsLeft = minLeft;
            tabsRight = maxRight;
            float sumX = 0f;
            for (int i = 0; i < tabRects.size(); i++) sumX += tabRects.get(i).centerX();
            tabsCenterX = sumX / tabRects.size();

            boolean countChanged = count != lastTabCount;
            lastTabCount = count;
            if (currentIndex >= count) currentIndex = count - 1;
            if (selected >= 0 && !trackingTouch && (selected != currentIndex || snap || countChanged)) {
                currentIndex = Math.max(0, Math.min(count - 1, selected));
                springTarget = currentIndex;
                if (snap || countChanged) { springValue = springTarget; springVel = 0f; bar.invalidate(); }
                else triggerTapPulse();
                scheduleFrame();
            } else if (countChanged) {
                springTarget = currentIndex;
                springValue = springTarget;
                bar.invalidate();
            }
        }

        private void triggerTapPulse() {
            float ps = LiquidGlassConfig.get().lensPressScale;
            pressTarget = 1f; scaleXTarget = ps; scaleYTarget = ps;
            bar.postDelayed(() -> {
                if (!trackingTouch) { pressTarget = 0f; scaleXTarget = 1f; scaleYTarget = 1f; scheduleFrame(); }
            }, 140L);
        }

        private void scheduleFrame() {
            if (!frameScheduled && attached) {
                frameScheduled = true;
                lastFrameNs = SystemClock.elapsedRealtimeNanos();
                Choreographer.getInstance().postFrameCallback(this);
            }
        }

        @Override
        public void doFrame(long frameTimeNanos) {
            frameScheduled = false;
            if (!attached) return;
            try { stepAnimations(frameTimeNanos); } catch (Throwable t) { logOnce(t); }
        }

        private void stepAnimations(long frameTimeNanos) {
            float dt = (frameTimeNanos - lastFrameNs) / 1_000_000_000f;
            lastFrameNs = frameTimeNanos;
            if (dt <= 0f || dt > 0.05f) dt = 0.016f;
            boolean moving = false;

            spring(springValue, springVel, springTarget, 650f, 1.0f, dt);
            springValue = spX; springVel = spV;
            if (Math.abs(springValue - springTarget) > 0.001f || Math.abs(springVel) > 0.005f) moving = true;

            spring(pressProgress, pressVel, pressTarget, 850f, 1.0f, dt);
            pressProgress = Math.max(0f, Math.min(1f, spX)); pressVel = spV;
            if (Math.abs(pressProgress - pressTarget) > 0.002f || Math.abs(pressVel) > 0.005f) moving = true;

            spring(scaleX, scaleXVel, scaleXTarget, 250f, 0.6f, dt);
            scaleX = spX; scaleXVel = spV;
            if (Math.abs(scaleX - scaleXTarget) > 0.002f || Math.abs(scaleXVel) > 0.005f) moving = true;

            spring(scaleY, scaleYVel, scaleYTarget, 250f, 0.7f, dt);
            scaleY = spX; scaleYVel = spV;
            if (Math.abs(scaleY - scaleYTarget) > 0.002f || Math.abs(scaleYVel) > 0.005f) moving = true;

            setLensOverflow(trackingTouch || pressTarget > 0f || pressProgress > 0.005f);
            bar.invalidate();
            if (moving || trackingTouch) scheduleFrame();
        }

        private void spring(float x, float v, float target, float stiffness, float dampingRatio, float dt) {
            float c = 2f * dampingRatio * (float) Math.sqrt(stiffness);
            spV = v + (-stiffness * (x - target) - c * v) * dt;
            spX = x + spV * dt;
        }

        private boolean hasVisibleMiniPill() {
            for (int i = 0; i < miniPagesList.size(); i++) {
                View v = miniPagesList.get(i);
                if (v != null && v.isAttachedToWindow() && v.isShown()
                        && v.getAlpha() > 0.08f && v.getWidth() > 0 && v.getHeight() > 0
                        && v.getGlobalVisibleRect(tmpVisRect)) {
                    return true;
                }
            }
            return miniPlayerPill != null && miniPlayerPill.isAttachedToWindow()
                    && miniPlayerPill.isShown() && miniPlayerPill.getAlpha() > 0.08f
                    && miniPlayerPill.getWidth() > 0 && miniPlayerPill.getHeight() > 0
                    && miniPlayerPill.getGlobalVisibleRect(tmpVisRect);
        }

        private boolean isLandscapeWindow() {
            return bar.getResources().getConfiguration().orientation
                    == android.content.res.Configuration.ORIENTATION_LANDSCAPE;
        }

        private boolean isPlayerExpanded() {
            if (isLandscapeWindow() && hasVisibleMiniPill()) return false;
            if (miniPlayerSheet == null || !miniPlayerSheet.isShown()) return false;
            View root = bar.getRootView();
            int rootH = root != null ? root.getHeight() : 0;
            return rootH > 0 && miniPlayerSheet.getTop() < rootH * 0.52f;
        }

        private boolean isMiniVisualizerBlocked() {
            if (isLandscapeWindow()) return !hasVisibleMiniPill();
            if (miniPlayerSheet == null || !miniPlayerSheet.isShown()) return true;
            View root = bar.getRootView();
            int rootH = root != null ? root.getHeight() : 0;
            return rootH > 0 && miniPlayerSheet.getTop() < rootH * 0.45f;
        }

        private boolean isMiniPlayerCollapsedAndVisible() {
            if (isPlayerExpanded()) return false;
            for (int i = 0; i < miniPagesList.size(); i++) {
                View v = miniPagesList.get(i);
                if (v != null && v.isAttachedToWindow() && v.isShown() && v.getAlpha() > 0.05f && v.getWidth() > 0) return true;
            }
            return miniPlayerPill != null && miniPlayerPill.isShown() && miniPlayerPill.getAlpha() > 0.05f && miniPlayerPill.getWidth() > 0;
        }

        private void resolveMiniIds(Context ctx) {
            if (miniIdsResolved || ctx == null) return;
            miniIdsResolved = true;
            try {
                String pkg = ctx.getPackageName();
                idFollowBtn = ctx.getResources().getIdentifier("footer_follow_button", "id", pkg);
                idLikeBtn = ctx.getResources().getIdentifier("footer_like_button", "id", pkg);
                idPlayPauseBtn = ctx.getResources().getIdentifier("footer_play_pause", "id", pkg);
                idFooterTitle = ctx.getResources().getIdentifier("footer_title", "id", pkg);
                idFooterUser = ctx.getResources().getIdentifier("footer_user", "id", pkg);
                idFooterControls = ctx.getResources().getIdentifier("footer_controls", "id", pkg);
                idPlayerRoot = ctx.getResources().getIdentifier("player_root", "id", pkg);
                idTrackPageMore = ctx.getResources().getIdentifier("track_page_more", "id", pkg);
            } catch (Throwable ignored) {}
        }

        private Drawable getMaterialButtonIcon(View btn) {
            if (btn instanceof TextView) {
                for (Drawable d : ((TextView) btn).getCompoundDrawablesRelative()) if (d != null) return d;
                for (Drawable d : ((TextView) btn).getCompoundDrawables()) if (d != null) return d;
            }
            if (!cachedMatGetIconTried) {
                cachedMatGetIconTried = true;
                try { cachedMatGetIcon = btn.getClass().getMethod("getIcon"); } catch (Throwable ignored) {}
            }
            if (cachedMatGetIcon != null) {
                try {
                    Object res = cachedMatGetIcon.invoke(btn);
                    if (res instanceof Drawable) return (Drawable) res;
                } catch (Throwable ignored) {}
            }
            return null;
        }

        private void applyZalgoProtection(TextView tv) {
            if (tv == null) return;
            tv.setIncludeFontPadding(false);
            if (Build.VERSION.SDK_INT >= 28 && tv.isFallbackLineSpacing()) tv.setFallbackLineSpacing(false);
            InputFilter[] cur = tv.getFilters();
            boolean has = false;
            if (cur != null) for (InputFilter f : cur) if (f == ZALGO_FILTER) { has = true; break; }
            if (!has) {
                int len = cur != null ? cur.length : 0;
                InputFilter[] next = new InputFilter[len + 1];
                if (len > 0) System.arraycopy(cur, 0, next, 0, len);
                next[len] = ZALGO_FILTER;
                tv.setFilters(next);
                CharSequence cleaned = sanitizeZalgo(tv.getText());
                if (cleaned != null) tv.setText(cleaned);
            }
        }

        private void findMiniPageWidgets(View page, MiniPageViews out) {
            resolveMiniIds(page.getContext());
            if (idFollowBtn > 0) out.followBtn = page.findViewById(idFollowBtn);
            if (idLikeBtn > 0) out.likeBtn = page.findViewById(idLikeBtn);
            if (idPlayPauseBtn > 0) out.playPauseBtn = page.findViewById(idPlayPauseBtn);
            if (idFooterTitle > 0) {
                View v = page.findViewById(idFooterTitle);
                if (v instanceof TextView) out.titleTv = (TextView) v;
            }
            if (idFooterUser > 0) {
                View v = page.findViewById(idFooterUser);
                if (v instanceof TextView) out.userTv = (TextView) v;
            }
            if (out.playPauseBtn == null || out.titleTv == null || out.userTv == null) scanMiniSubtree(page, out);
            out.scanned = true;
            out.lastChildCount = page instanceof ViewGroup ? ((ViewGroup) page).getChildCount() : 0;
        }

        private void scanMiniSubtree(View v, MiniPageViews out) {
            if (out.playPauseBtn == null && v.getClass().getName().endsWith("PlayPauseButton")) out.playPauseBtn = v;
            else if (v instanceof TextView && !v.getClass().getName().contains("Button")) {
                TextView tv = (TextView) v;
                if (out.titleTv == null) out.titleTv = tv;
                else if (out.userTv == null && tv != out.titleTv) out.userTv = tv;
            }
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) scanMiniSubtree(vg.getChildAt(i), out);
            }
        }

        private boolean enforceMiniPageControls(View page, boolean dark) {
            boolean needRelayout = false;
            MiniPageViews views = miniPageViews.get(page);
            int childCount = page instanceof ViewGroup ? ((ViewGroup) page).getChildCount() : 0;
            if (views == null) {
                views = new MiniPageViews();
                findMiniPageWidgets(page, views);
                miniPageViews.put(page, views);
            } else if (!views.scanned || views.lastChildCount != childCount) {
                findMiniPageWidgets(page, views);
            }

            LiquidGlassConfig.Snapshot lg = LiquidGlassConfig.get();
            int uiAccent = lg.accentControls ? MorpheSettingsMenu.resolveAccentColor(page.getContext()) : 0xFFFF5500;
            if (views.followBtn != null) {
                if (lg.miniHideFollow) {
                    if (views.followBtn.getVisibility() != View.GONE) {
                        views.followBtn.setVisibility(View.GONE);
                        views.followHidden = true;
                        needRelayout = true;
                    }
                } else if (views.followHidden) {
                    // Возвращаем только ту кнопку, которую скрыли сами.
                    views.followBtn.setVisibility(View.VISIBLE);
                    views.followHidden = false;
                    needRelayout = true;
                }
            }
            if (lg.zalgoFilter) {
                if (views.titleTv != null) applyZalgoProtection(views.titleTv);
                if (views.userTv != null) applyZalgoProtection(views.userTv);
            }

            View playBtn = views.playPauseBtn;
            if (playBtn != null && playBtn.isAttachedToWindow()) {
                if (playBtn instanceof ViewGroup) {
                    ViewGroup vg = (ViewGroup) playBtn;
                    for (int i = 0; i < vg.getChildCount(); i++) {
                        View c = vg.getChildAt(i);
                        if (c.getAlpha() != 0f) c.setAlpha(0f);
                    }
                }
                MiniPlayPauseDrawable pd;
                synchronized (MINI_PLAY_STATES) {
                    pd = MINI_PLAY_DRAWABLES.get(playBtn);
                    if (pd == null) {
                        MiniPlayState st = MINI_PLAY_STATES.get(playBtn);
                        if (st == null) {
                            st = new MiniPlayState();
                            CharSequence cd = playBtn.getContentDescription();
                            if (cd != null) {
                                String s = cd.toString().toLowerCase(Locale.ROOT);
                                if (s.contains("pause") || s.contains("пауз") || s.contains("tạm dừng") || s.contains("一時停止")) {
                                    st.isPlaying = true; st.hasPlayState = true;
                                }
                            }
                            MINI_PLAY_STATES.put(playBtn, st);
                        }
                        pd = new MiniPlayPauseDrawable(playBtn, density, st, dark);
                        MINI_PLAY_DRAWABLES.put(playBtn, pd);
                        playBtn.getOverlay().add(pd);
                    }
                    pd.setStyleOptions(dark, lg.playRingGlow, uiAccent);
                }
                int pw = playBtn.getWidth(), ph = playBtn.getHeight();
                if (pw > 0 && ph > 0 && (pd.getBounds().width() != pw || pd.getBounds().height() != ph)) pd.setBounds(0, 0, pw, ph);
            }

            View likeBtn = views.likeBtn;
            if (likeBtn != null && likeBtn.isAttachedToWindow()) {
                Drawable nativeIcon = getMaterialButtonIcon(likeBtn);
                if (nativeIcon != null && nativeIcon.getAlpha() != 0) nativeIcon.setAlpha(0);
                boolean liked = false;
                if (likeBtn instanceof TextView) {
                    int tc = ((TextView) likeBtn).getCurrentTextColor();
                    liked = Color.red(tc) > Color.blue(tc) + 50;
                }
                float likeAlpha = likeBtn.getAlpha();
                if (liked && likeAlpha < 0.99f && likeAlpha > 0.15f) likeBtn.setAlpha(1f);
                MiniHeartDrawable hd;
                synchronized (MINI_HEART_DRAWABLES) {
                    hd = MINI_HEART_DRAWABLES.get(likeBtn);
                    if (hd == null) {
                        hd = new MiniHeartDrawable(likeBtn, density, liked, likeBtn.isEnabled(), dark);
                        MINI_HEART_DRAWABLES.put(likeBtn, hd);
                        likeBtn.getOverlay().add(hd);
                    }
                    hd.syncState(liked, likeBtn.isEnabled(), dark, uiAccent);
                }
                int lw = likeBtn.getWidth(), lh = likeBtn.getHeight();
                if (lw > 0 && lh > 0 && (hd.getBounds().width() != lw || hd.getBounds().height() != lh)) hd.setBounds(0, 0, lw, lh);
            }
            return needRelayout;
        }

        private void applyMiniStyle(View page) {
            if (page == null) return;
            MiniPlayerGlassDrawable d = miniDrawables.get(page);
            if (d == null) { d = new MiniPlayerGlassDrawable(); miniDrawables.put(page, d); }
            if (!miniPagesList.contains(page)) { miniPagesList.add(page); miniBackdropDirty = true; }
            Drawable current = page.getBackground();
            if (current != d) { miniOriginalBg.put(page, current); page.setBackground(d); page.invalidate(); }
            page.setWillNotDraw(false);
        }

        private boolean refreshTrackedMiniPages() {
            boolean needRelayout = false, dark = isDarkTheme();
            for (int i = miniPagesList.size() - 1; i >= 0; i--) {
                View page = miniPagesList.get(i);
                if (page == null || !page.isAttachedToWindow()) { miniPagesList.remove(i); continue; }
                MiniPlayerGlassDrawable d = miniDrawables.get(page);
                if (d != null && page.getBackground() != d) {
                    miniOriginalBg.put(page, page.getBackground());
                    page.setBackground(d);
                    page.invalidate();
                }
                if (enforceMiniPageControls(page, dark)) needRelayout = true;
            }
            return needRelayout;
        }

        private void restoreMiniStyle(View page) {
            if (page == null) return;
            MiniPlayerGlassDrawable d = miniDrawables.get(page);
            if (d != null && page.getBackground() == d) page.setBackground(miniOriginalBg.remove(page));
        }

        private void restoreAllMiniStyles() {
            for (int i = 0; i < miniPagesList.size(); i++) restoreMiniStyle(miniPagesList.get(i));
            miniPagesList.clear();
        }

        private boolean isPageLike(View c, View ref) {
            return c.getClass() == ref.getClass() && c.getWidth() > 0
                    && Math.abs(c.getHeight() - ref.getHeight()) <= dp(8f)
                    && Math.abs(c.getWidth() - ref.getWidth()) <= dp(24f);
        }

        private View findCapsule(View container, View pill, int depth) {
            if (idFooterControls > 0) {
                View byId = container.findViewById(idFooterControls);
                if (byId != null) return byId;
            }
            if (isPageLike(container, pill)) return container;
            if (depth <= 0 || !(container instanceof ViewGroup)) return null;
            ViewGroup vg = (ViewGroup) container;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View r = findCapsule(vg.getChildAt(i), pill, depth - 1);
                if (r != null) return r;
            }
            return null;
        }

        private void discoverPager(View pill) {
            miniPager = null;
            miniPageRoot = null;
            View cur = pill;
            ViewParent pp = cur.getParent();
            int level = 0;
            while (pp instanceof ViewGroup && level < 10) {
                ViewGroup par = (ViewGroup) pp;
                if (isViewPagerClass(par.getClass())) { miniPager = par; miniPageRoot = cur; return; }
                if (idPlayerRoot > 0 && par.getId() == idPlayerRoot) return;
                cur = par;
                pp = par.getParent();
                level++;
            }
        }

        private boolean sameRow(View a, View b) {
            a.getLocationInWindow(tmpRowA);
            b.getLocationInWindow(tmpRowB);
            return Math.abs(tmpRowA[1] - tmpRowB[1]) <= dp(10f);
        }

        private void scanForPages(View v, View pill, int[] budget) {
            if (budget[0]-- <= 0 || v.getVisibility() == View.GONE) return;
            if (v != pill && ((idFooterControls > 0 && v.getId() == idFooterControls)
                    || (isPageLike(v, pill) && sameRow(v, pill)))) {
                applyMiniStyle(v);
                return;
            }
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) scanForPages(vg.getChildAt(i), pill, budget);
            }
        }

        private void styleMiniPages() {
            View pill = miniPlayerPill;
            if (pill == null) return;
            resolveMiniIds(pill.getContext());
            for (int i = miniPagesList.size() - 1; i >= 0; i--) {
                View known = miniPagesList.get(i);
                if (known == null || !known.isAttachedToWindow()) { miniPagesList.remove(i); continue; }
                if (known != pill) applyMiniStyle(known);
            }
            if (miniPager == null || !miniPager.isAttachedToWindow()) discoverPager(pill);
            if (miniPager != null) {
                int count = miniPager.getChildCount();
                lastMiniPagerChildCount = count;
                for (int i = 0; i < count; i++) {
                    View cap = findCapsule(miniPager.getChildAt(i), pill, 5);
                    if (cap != null) applyMiniStyle(cap);
                }
            } else {
                lastMiniPagerChildCount = -1;
                long now = SystemClock.uptimeMillis();
                if (now - lastPageScanMs > 200L) {
                    lastPageScanMs = now;
                    View scope = miniPlayerSheet != null ? miniPlayerSheet
                            : (pill.getParent() instanceof View ? (View) pill.getParent() : null);
                    if (scope != null) scanForPages(scope, pill, new int[]{800});
                }
            }
            if (pill.isAttachedToWindow()) applyMiniStyle(pill);
        }

        private View pickPageFromPager() {
            View root = bar.getRootView();
            float center = root != null ? root.getWidth() * 0.5f : 0f;
            View best = null;
            float bestDist = Float.MAX_VALUE;
            for (int i = 0; i < miniPagesList.size(); i++) {
                View v = miniPagesList.get(i);
                if (v == null || !v.isAttachedToWindow() || !v.isShown() || v.getWidth() <= 0) continue;
                v.getLocationInWindow(tmpLoc2);
                float d = Math.abs(tmpLoc2[0] + v.getWidth() * 0.5f - center);
                if (d < bestDist) { bestDist = d; best = v; }
            }
            return best;
        }

        private boolean locateAndStyleMiniPlayer() {
            long now = SystemClock.uptimeMillis();
            if (miniPlayerPill == null || !miniPlayerPill.isAttachedToWindow()) {
                View alt = pickPageFromPager();
                if (alt != null) miniPlayerPill = alt;
            }
            if (miniPlayerPill != null && miniPlayerPill.isAttachedToWindow()) {
                boolean pagerChanged = miniPager != null && miniPager.isAttachedToWindow()
                        && miniPager.getChildCount() != lastMiniPagerChildCount;
                if (pagerChanged || (now - lastMiniDiscoveryMs) >= MINI_DISCOVERY_INTERVAL_MS) {
                    lastMiniDiscoveryMs = now;
                    styleMiniPages();
                }
                return refreshTrackedMiniPages();
            }
            if (now - lastMiniSearchMs < 100L) return false;
            lastMiniSearchMs = now;
            View root = bar.getRootView();
            if (root == null) return false;
            View content = root.findViewById(android.R.id.content);
            if (content == null) content = root;
            View anchor = findMiniAnchorFast(content);
            if (anchor == null) {
                if (now - lastMiniSlowSearchMs < 400L) return false;
                lastMiniSlowSearchMs = now;
                anchor = findMiniPlayerAnchor(content);
            }
            if (anchor == null) return false;
            View pill = (idFooterControls > 0 && anchor.getId() == idFooterControls) ? anchor : null;
            if (pill == null) {
                ViewParent p = anchor.getParent();
                while (p instanceof View) {
                    View pv = (View) p;
                    if (idFooterControls > 0 && pv.getId() == idFooterControls) { pill = pv; break; }
                    int h = pv.getHeight();
                    if (h >= dp(40f) && h <= dp(96f) && pv.getWidth() > dp(200f)) {
                        pill = pv;
                        if (pv.getBackground() != null) break;
                    }
                    if (h > dp(120f)) break;
                    p = pv.getParent();
                }
            }
            if (pill == null || pill == bar) return false;
            View sheet = null;
            if (idPlayerRoot > 0) {
                ViewParent sp = pill.getParent();
                for (int d = 0; sp instanceof View && d < 14; d++, sp = sp.getParent()) {
                    if (((View) sp).getId() == idPlayerRoot) { sheet = (View) sp; break; }
                }
            }
            if (sheet == null) {
                sheet = pill;
                ViewParent barParent = bar.getParent(), sp = pill.getParent();
                for (int d = 0; sp instanceof View && d < 12; d++, sp = sp.getParent()) {
                    View sv = (View) sp;
                    if (sv.getParent() == barParent) { sheet = sv; break; }
                    if (sv.getClass().getName().contains("CoordinatorLayout")) break;
                    sheet = sv;
                }
            }
            miniPlayerPill = pill;
            miniPlayerSheet = sheet;
            miniBackdropDirty = true;
            lastMiniDiscoveryMs = now;
            styleMiniPages();
            return refreshTrackedMiniPages();
        }

        private View findMiniAnchorFast(View content) {
            resolveMiniIds(content.getContext());
            View v = idFooterControls > 0 ? content.findViewById(idFooterControls) : null;
            if (v != null && v.isShown()) return v;
            v = idPlayPauseBtn > 0 ? content.findViewById(idPlayPauseBtn) : null;
            if (v != null && v.isShown()) return v;
            v = idLikeBtn > 0 ? content.findViewById(idLikeBtn) : null;
            if (v != null && v.isShown()) return v;
            v = idFollowBtn > 0 ? content.findViewById(idFollowBtn) : null;
            return (v != null && v.isShown()) ? v : null;
        }

        private View findMiniPlayerAnchor(View v) {
            if (v == null || v == bar) return null;
            if (v.getClass().getName().endsWith("PlayPauseButton") && v.isShown()) {
                v.getLocationOnScreen(tmpLoc);
                View root = bar.getRootView();
                int rootH = root != null ? root.getHeight() : 0;
                if (rootH > 0 && tmpLoc[1] > rootH * (isLandscapeWindow() ? 0.45f : 0.65f)) return v;
            }
            int id = v.getId();
            if (id != View.NO_ID) {
                try {
                    String name = v.getResources().getResourceEntryName(id);
                    if ("footer_controls".equals(name) || "footer_follow_button".equals(name) || "footer_like_button".equals(name)) return v;
                } catch (Throwable ignored) {}
            }
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    View res = findMiniPlayerAnchor(vg.getChildAt(i));
                    if (res != null) return res;
                }
            }
            return null;
        }

        @Override
        public boolean onPreDraw() {
            if (!LiquidGlassConfig.get().enabled) return true;
            if (capturing || !attached) return true;
            try {
                long now = SystemClock.uptimeMillis();
                boolean shown = bar.isShown();
                if ((shown && !wasBarShown) || (lastPreDrawMs != 0L && (now - lastPreDrawMs) > RESUME_GAP_THRESHOLD_MS)) softRefresh();
                ensureBarDecorationsAttached(false);
                wasBarShown = shown;
                lastPreDrawMs = now;
                if (now < boostUntilMs) { barBackdropDirty = true; miniBackdropDirty = true; bar.postInvalidateOnAnimation(); }
                else if (boostUntilMs != 0L) boostUntilMs = 0L;

                syncTabState(false);
                boolean followJustHidden = locateAndStyleMiniPlayer();
                if (followJustHidden && !followSkipArmed) { followSkipArmed = true; return false; }
                followSkipArmed = false;

                if (Build.VERSION.SDK_INT < 29) return true;
                if (ancestorSet.isEmpty() || lastAncestorMiniCount != miniPagesList.size()
                        || (now - lastAncestorMs) >= ANCESTOR_RESCAN_INTERVAL_MS) {
                    lastAncestorMs = now;
                    lastAncestorMiniCount = miniPagesList.size();
                    buildAncestorSet();
                }

                if (miniPlayerSheet != null && miniPlayerSheet.isShown()) {
                    int st = miniPlayerSheet.getTop();
                    if (st != lastSheetTop) {
                        lastSheetTop = st;
                        if (now - lastBarCaptureMs >= 80L) {
                            barBackdropDirty = true;
                        }
                        if (now - lastMiniCaptureMs >= 80L) {
                            miniBackdropDirty = true;
                        }
                    }
                }

                if (bar.getWidth() > 0 && bar.getHeight() > 0 && shown) {
                    bar.getLocationInWindow(tmpLoc);
                    if (tmpLoc[0] != lastBarWinX || tmpLoc[1] != lastBarWinY) {
                        lastBarWinX = tmpLoc[0]; lastBarWinY = tmpLoc[1]; barBackdropDirty = true;
                    }
                    if (!isPlayerExpanded() && (barBackdropDirty || trackingTouch || !barCaptured
                            || backdropNode == null || !backdropNode.hasDisplayList()
                            || (now - lastBarCaptureMs) >= BACKDROP_IDLE_REFRESH_MS)) {
                        captureBarBackdrop();
                        barBackdropDirty = false;
                        lastBarCaptureMs = now;
                    }
                }

                if (isMiniPlayerCollapsedAndVisible()) {
                    boolean miniMoved = miniPagesMoved();
                    if (miniBackdropDirty || miniMoved || miniBackdropMissing()
                            || (now - lastMiniCaptureMs) >= BACKDROP_IDLE_REFRESH_MS) {
                        captureMiniPages();
                        miniBackdropDirty = false;
                        lastMiniCaptureMs = now;
                    }
                }
            } catch (Throwable t) {
                capturing = false;
                logOnce(t);
            }
            return true;
        }

        private boolean miniPagesMoved() {
            boolean moved = false;
            for (int i = 0; i < miniPagesList.size(); i++) {
                View p = miniPagesList.get(i);
                MiniPlayerGlassDrawable d = miniDrawables.get(p);
                if (d == null || p == null || !p.isAttachedToWindow()) continue;
                p.getLocationInWindow(tmpLocMini);
                int x = tmpLocMini[0], y = tmpLocMini[1], a = Math.round(p.getAlpha() * 100f);
                if (x != d.lastWinX || y != d.lastWinY || a != d.lastAlphaPct) {
                    d.lastWinX = x; d.lastWinY = y; d.lastAlphaPct = a;
                    moved = true;
                }
            }
            return moved;
        }

        private boolean miniBackdropMissing() {
            View root = bar.getRootView();
            int rootW = root != null ? root.getWidth() : 0, rootH = root != null ? root.getHeight() : 0;
            for (int i = 0; i < miniPagesList.size(); i++) {
                View p = miniPagesList.get(i);
                MiniPlayerGlassDrawable d = miniDrawables.get(p);
                if (d == null || d.captured || p == null || !p.isAttachedToWindow() || !p.isShown()
                        || p.getAlpha() <= 0.05f || p.getWidth() <= 0 || !p.getGlobalVisibleRect(tmpVisRect)) continue;
                p.getLocationInWindow(tmpLocMini);
                if (rootW > 0 && (tmpLocMini[0] + p.getWidth() <= 0 || tmpLocMini[0] >= rootW)) continue;
                if (rootH > 0 && tmpLocMini[1] >= rootH) continue;
                return true;
            }
            return false;
        }

        private void ensureRecorded(RenderNode node, int w, int h) {
            if (node.hasDisplayList()) return;
            node.setPosition(0, 0, w, h);
            node.beginRecording(w, h);
            node.endRecording();
        }

        private void buildAncestorSet() {
            ancestorSet.clear();
            collectAncestors(bar);
            collectAncestors(miniPlayerSheet);
            collectAncestors(miniPlayerPill);
            for (int i = 0; i < miniPagesList.size(); i++) collectAncestors(miniPagesList.get(i));
        }

        private void collectAncestors(View target) {
            if (target == null) return;
            for (ViewParent p = target.getParent(); p instanceof View; p = p.getParent()) ancestorSet.add((View) p);
        }

        private boolean isScrim(View v, int rootW, int rootH) {
            if (v instanceof ViewGroup || v.getWidth() < rootW * 0.9f || v.getHeight() < rootH * 0.9f) return false;
            Drawable bg = v.getBackground();
            if (!(bg instanceof ColorDrawable)) return false;
            int c = ((ColorDrawable) bg).getColor(), a = Color.alpha(c);
            if (a <= 0 || (a >= 255 && v.getAlpha() >= 0.99f)) return false;
            return Math.max(Color.red(c), Math.max(Color.green(c), Color.blue(c))) < 80;
        }

        private void drawViewExcludingTargets(Canvas c, View view, float rl, float rt, float rr, float rb, int rootW, int rootH) {
            if (!ancestorSet.contains(view)) { view.draw(c); return; }
            if (!(view instanceof ViewGroup)) return;
            ViewGroup vg = (ViewGroup) view;
            Drawable bg = vg.getBackground();
            if (bg != null) bg.draw(c);
            float margin = dpf(18f);
            for (int i = 0; i < vg.getChildCount(); i++) {
                View child = vg.getChildAt(i);
                if (child == bar || child == miniPlayerSheet || child == miniPlayerPill
                        || child == toastPillView
                        || child.getVisibility() != View.VISIBLE || miniDrawables.containsKey(child) || vg == miniPager) continue;
                float alpha = child.getAlpha();
                if (alpha <= 0f || isScrim(child, rootW, rootH)) continue;
                float ox = child.getLeft() + child.getTranslationX() - vg.getScrollX();
                float oy = child.getTop() + child.getTranslationY() - vg.getScrollY();
                float cl = rl - ox, ct = rt - oy, cr = rr - ox, cb = rb - oy;
                if (cr < -margin || cl > child.getWidth() + margin || cb < -margin || ct > child.getHeight() + margin) continue;
                int save = c.save();
                try {
                    c.translate(ox, oy);
                    float sx = child.getScaleX(), sy = child.getScaleY(), rot = child.getRotation();
                    if (sx != 1f || sy != 1f || rot != 0f) {
                        float px = child.getPivotX(), py = child.getPivotY();
                        c.translate(px, py);
                        if (rot != 0f) c.rotate(rot);
                        c.scale(sx, sy);
                        c.translate(-px, -py);
                    }
                    if (alpha < 0.999f) {
                        c.saveLayerAlpha(-margin, -margin, child.getWidth() + margin, child.getHeight() + margin, Math.round(alpha * 255f));
                    }
                    drawViewExcludingTargets(c, child, cl, ct, cr, cb, rootW, rootH);
                } catch (Throwable t) {
                    if (!failureLogged) { failureLogged = true; Log.e(TAG, "backdrop failed: " + child.getClass().getName(), t); }
                } finally { c.restoreToCount(save); }
            }
        }

        private RenderEffect getBaseEffect() {
            LiquidGlassConfig.Snapshot lg = LiquidGlassConfig.get();
            float blurPx = lg.blurDp > 0.2f ? dpf(lg.blurDp) : 0f;
            float sat = lg.saturation;
            if (baseEffect == null || baseEffectBlurPx != blurPx || baseEffectSat != sat) {
                ColorMatrix cm = new ColorMatrix();
                cm.setSaturation(sat);
                RenderEffect chain = RenderEffect.createColorFilterEffect(new ColorMatrixColorFilter(cm));
                if (blurPx > 0f) chain = RenderEffect.createChainEffect(RenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP), chain);
                baseEffect = chain;
                baseEffectBlurPx = blurPx;
                baseEffectSat = sat;
            }
            return baseEffect;
        }

        private void captureBarBackdrop() {
            View root = bar.getRootView();
            if (root == null) return;
            int rootW = root.getWidth(), rootH = root.getHeight();
            bar.getLocationInWindow(tmpLoc);
            if (rootH > 0 && tmpLoc[1] >= rootH) return;
            if (backdropNode == null) backdropNode = new RenderNode("sc_liquid_backdrop");
            int padTop = lensPad();
            int padRight = isVerticalLayout() ? lensPad() : 0;
            int padBottom = isVerticalLayout() ? lensPad() : 0;
            captureBackdrop(backdropNode, tmpLoc[0], tmpLoc[1] - padTop,
                    bar.getWidth() + padRight, bar.getHeight() + padTop + padBottom, root, rootW, rootH);
            barCaptured = true;
        }

        private void captureMiniPages() {
            View pill = miniPlayerPill;
            if (pill == null) return;
            View root = pill.getRootView();
            if (root == null) return;
            int rootW = root.getWidth(), rootH = root.getHeight();
            if (rootW <= 0 || rootH <= 0) return;
            for (int i = 0; i < miniPagesList.size(); i++) {
                View page = miniPagesList.get(i);
                MiniPlayerGlassDrawable d = miniDrawables.get(page);
                if (d == null || page == null || !page.isAttachedToWindow() || !page.isShown() || page.getAlpha() <= 0.05f) continue;
                int w = page.getWidth(), h = page.getHeight();
                if (w <= 0 || h <= 0 || !page.getGlobalVisibleRect(tmpVisRect)) continue;
                page.getLocationInWindow(tmpLoc);
                if (tmpLoc[0] + w <= 0 || tmpLoc[0] >= rootW || tmpLoc[1] >= rootH) continue;
                if (d.backdropNode == null) d.backdropNode = new RenderNode("sc_mini_backdrop");
                captureBackdrop(d.backdropNode, tmpLoc[0], tmpLoc[1], w, h, root, rootW, rootH);
                d.captured = true;
                d.backdropGen++;
                page.invalidate();
            }
        }

        private void drawBackdropBase(Canvas c, View content, int winLeft, int winTop, int rootW, int rootH) {
            baseChain.clear();
            for (ViewParent p = content.getParent(); p instanceof View; p = p.getParent()) baseChain.add((View) p);
            boolean any = false;
            for (int i = baseChain.size() - 1; i >= 0; i--) {
                View a = baseChain.get(i);
                Drawable d = a.getBackground();
                if (d == null || d.getBounds().isEmpty()) continue;
                a.getLocationInWindow(tmpLoc3);
                int save = c.save();
                c.translate(tmpLoc3[0] - winLeft, tmpLoc3[1] - winTop);
                d.draw(c);
                c.restoreToCount(save);
                any = true;
            }
            if (!any) {
                if (themeWindowBg == null) {
                    try {
                        TypedValue tv = new TypedValue();
                        Context ctx = content.getContext();
                        if (ctx.getTheme().resolveAttribute(android.R.attr.windowBackground, tv, true)) {
                            if (tv.type >= TypedValue.TYPE_FIRST_COLOR_INT && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                                themeWindowBg = new ColorDrawable(tv.data);
                            } else if (tv.resourceId != 0) themeWindowBg = ctx.getDrawable(tv.resourceId);
                        }
                    } catch (Throwable ignored) {}
                }
                if (themeWindowBg != null) {
                    themeWindowBg.setBounds(0, 0, rootW, rootH);
                    int save = c.save();
                    c.translate(-winLeft, -winTop);
                    themeWindowBg.draw(c);
                    c.restoreToCount(save);
                }
            }
        }

        private void captureBackdrop(RenderNode node, int winLeft, int winTop, int w, int h, View root, int rootW, int rootH) {
            if (w <= 0 || h <= 0) return;
            View content = root.findViewById(android.R.id.content);
            if (content == null) content = root;
            content.getLocationInWindow(tmpLoc2);
            float dx = tmpLoc2[0] - winLeft, dy = tmpLoc2[1] - winTop;
            node.setPosition(0, 0, w, h);
            capturing = true;
            Canvas c = null;
            try {
                c = node.beginRecording(w, h);
                drawBackdropBase(c, content, winLeft, winTop, rootW, rootH);
                c.translate(dx, dy);
                drawViewExcludingTargets(c, content, -dx, -dy, -dx + w, -dy + h, rootW, rootH);
            } catch (Throwable t) { logOnce(t); }
            finally {
                if (c != null) try { node.endRecording(); } catch (Throwable t2) { logOnce(t2); }
                capturing = false;
            }
        }

        private void updateGeometry() {
            float barW = bar.getWidth(), barH = bar.getHeight();
            if (barW <= 0f || barH <= 0f) return;
            if (isVerticalLayout()) {
                float margin = dpf(LiquidGlassConfig.get().capsuleMarginDp), innerPad = dpf(CAPSULE_INNER_PAD_DP);
                boolean haveTabs = !tabRects.isEmpty();
                if (haveTabs && (capFrozenW < 0f || barW != capFrozenBarW || barH != capFrozenBarH)) {
                    capFrozenW = Math.min(barW - dpf(8f), Math.max(tabsRight - tabsLeft, dpf(52f)));
                    capFrozenBarW = barW; capFrozenBarH = barH;
                }
                float capW = capFrozenW > 0f ? capFrozenW : Math.min(dpf(64f), barW - dpf(8f));
                float cx = haveTabs ? tabsCenterX : barW * 0.5f;
                float left = cx - capW * 0.5f, right = left + capW;
                if (left < dpf(4f)) { right += (dpf(4f) - left); left = dpf(4f); }
                if (right > barW - dpf(4f)) { left = Math.max(dpf(4f), left - (right - (barW - dpf(4f)))); right = barW - dpf(4f); }

                float top = haveTabs ? Math.max(dpf(6f), tabsTop - innerPad) : margin;
                float bottom = haveTabs ? Math.min(barH - dpf(6f), tabsBottom + innerPad) : Math.max(top + 1f, barH - margin);
                if (bottom <= top) { top = margin; bottom = Math.max(top + 1f, barH - margin); }

                if (outerRect.left != left || outerRect.top != top || outerRect.right != right || outerRect.bottom != bottom) {
                    outerRect.set(left, top, right, bottom);
                    capsuleRadius = Math.min(outerRect.width(), outerRect.height()) * 0.5f;
                    capsuleRadii[0] = capsuleRadii[1] = capsuleRadii[2] = capsuleRadii[3] = capsuleRadius;
                    capsulePath.reset();
                    capsulePath.addRoundRect(outerRect, capsuleRadius, capsuleRadius, Path.Direction.CW);
                }
                return;
            }

            ViewGroup menu = getMenuView();
            float margin = dpf(LiquidGlassConfig.get().capsuleMarginDp), innerPad = dpf(CAPSULE_INNER_PAD_DP);
            float left = bar.getPaddingLeft() + margin, right = barW - bar.getPaddingRight() - margin;
            if (menu != null && menu.getWidth() > 0) {
                left = Math.max(bar.getPaddingLeft() + margin, menu.getLeft() - innerPad);
                right = Math.min(barW - bar.getPaddingRight() - margin, menu.getRight() + innerPad);
            }
            if (right <= left) { left = margin; right = Math.max(left + 1f, barW - margin); }

            boolean haveTabs = !tabRects.isEmpty();
            if (haveTabs && (capFrozenH < 0f || barW != capFrozenBarW || barH != capFrozenBarH)) {
                capFrozenH = Math.min(Math.min(dpf(64f), barH), Math.max(tabsBottom - tabsTop, dpf(44f)));
                capFrozenBarW = barW; capFrozenBarH = barH;
            }
            float capH = capFrozenH > 0f ? capFrozenH : Math.min(dpf(64f), barH);
            float cy = haveTabs ? tabsCenterY : barH * 0.5f;
            float top = cy - capH * 0.5f, bottom = top + capH;
            if (top < 0f) { bottom -= top; top = 0f; }
            if (bottom > barH) { top = Math.max(0f, top - (bottom - barH)); bottom = barH; }
            if (outerRect.left != left || outerRect.top != top || outerRect.right != right || outerRect.bottom != bottom) {
                outerRect.set(left, top, right, bottom);
                capsuleRadius = outerRect.height() * 0.5f;
                capsuleRadii[0] = capsuleRadii[1] = capsuleRadii[2] = capsuleRadii[3] = capsuleRadius;
                capsulePath.reset();
                capsulePath.addRoundRect(outerRect, capsuleRadius, capsuleRadius, Path.Direction.CW);
            }
        }

        private void computeInterpolatedPillBounds(float indexFloat, float[] outCX, float[] outW, float[] outCY, float[] outH) {
            int count = tabRects.size();
            if (count <= 0) {
                outCX[0] = outerRect.centerX(); outW[0] = outerRect.width();
                outCY[0] = outerRect.centerY(); outH[0] = outerRect.height();
                return;
            }
            float clamped = Math.max(0f, Math.min(count - 1f, indexFloat));
            int i0 = (int) Math.floor(clamped), i1 = Math.min(count - 1, i0 + 1);
            float t = clamped - i0;
            RectF r0 = tabRects.get(i0), r1 = tabRects.get(i1);
            outCX[0] = r0.centerX() + (r1.centerX() - r0.centerX()) * t;
            outW[0] = r0.width() + (r1.width() - r0.width()) * t;
            outCY[0] = r0.centerY() + (r1.centerY() - r0.centerY()) * t;
            outH[0] = r0.height() + (r1.height() - r0.height()) * t;
        }

        private int computeSurfaceTintAlpha(boolean dark) {
            float op = Math.max(0f, Math.min(1f, 1f - LiquidGlassConfig.get().transparencyPct / 100f));
            return Math.round(28f + op * (dark ? 190f : 196f));
        }

        private boolean isDarkTheme() {
            long now = SystemClock.uptimeMillis();
            if (lastThemeCheckMs != 0L && (now - lastThemeCheckMs) < 1000L) return cachedThemeDark;
            lastThemeCheckMs = now;
            TypedValue tv = new TypedValue();
            if (bar.getContext().getTheme().resolveAttribute(android.R.attr.colorBackground, tv, true)
                    && tv.type >= TypedValue.TYPE_FIRST_COLOR_INT && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                int c = tv.data;
                cachedThemeDark = (0.299 * Color.red(c) + 0.587 * Color.green(c) + 0.114 * Color.blue(c)) < 128.0;
                return cachedThemeDark;
            }
            cachedThemeDark = (bar.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            return cachedThemeDark;
        }

        private int dp(float v) { return Math.round(v * density); }
        private float dpf(float v) { return v * density; }

        private final class MiniPlayerGlassDrawable extends Drawable {
            private final Paint surfacePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final MiniPlayerVisualizer visualizer = new MiniPlayerVisualizer();
            private final BloomRimCache miniBloom = new BloomRimCache();
            private final GlassSheenCache miniSheen = new GlassSheenCache();
            private final RectF rect = new RectF();
            private final Path path = new Path();
            private final float[] key = new float[16], keyLast = new float[16];
            private boolean valid = false, captured = false;
            private int backdropGen = 0, lastRenderedBackdropGen = -1;
            private int lastWinX = Integer.MIN_VALUE, lastWinY = Integer.MIN_VALUE, lastAlphaPct = -1;
            private RenderNode glassNode, backdropNode;
            private final Paint pullGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private float pullGlow = 0f;

            MiniPlayerGlassDrawable() {
                pullGlowPaint.setStyle(Paint.Style.FILL);
                if (Build.VERSION.SDK_INT >= 29) {
                    pullGlowPaint.setBlendMode(BlendMode.PLUS);
                }
            }

            @Override public void draw(Canvas canvas) {
                int saved = canvas.save();
                try { drawImpl(canvas); } catch (Throwable t) { logOnce(t); } finally { canvas.restoreToCount(saved); }
            }

            private void drawImpl(Canvas canvas) {
                Callback cb = getCallback();
                if (capturing || !(cb instanceof View)) return;
                View page = (View) cb;
                int w = page.getWidth(), h = page.getHeight();
                if (w <= 0 || h <= 0) return;

                LiquidGlassConfig.Snapshot lg = LiquidGlassConfig.get();
                boolean dark = isDarkTheme();
                rect.set(dpf(2f), dpf(2f), w - dpf(2f), h - dpf(2f));
                float radius = rect.height() * 0.5f;
                path.reset();
                path.addRoundRect(rect, radius, radius, Path.Direction.CW);
                canvas.clipPath(path);

                if (Build.VERSION.SDK_INT >= 33 && miniLensShader != null && canvas.isHardwareAccelerated()) {
                    if (backdropNode == null) backdropNode = new RenderNode("sc_mini_backdrop");
                    ensureRecorded(backdropNode, w, h);
                    float refPx = dpf(lg.refractionDp * lg.miniRefractionScale);
                    float[] k = key;
                    k[0] = w; k[1] = h; k[2] = rect.left; k[3] = rect.top;
                    k[4] = rect.width(); k[5] = rect.height(); k[6] = radius; k[7] = refPx; k[8] = density; k[9] = lg.version;
                    if (glassNode == null) glassNode = new RenderNode("sc_mini_glass");
                    if (!valid || lastRenderedBackdropGen != backdropGen || !Arrays.equals(k, keyLast) || !glassNode.hasDisplayList()) {
                        glassNode.setPosition(0, 0, w, h);
                        miniRadii[0] = miniRadii[1] = miniRadii[2] = miniRadii[3] = radius;
                        miniLensShader.setFloatUniform("size", rect.width(), rect.height());
                        miniLensShader.setFloatUniform("offset", -rect.left, -rect.top);
                        miniLensShader.setFloatUniform("cornerRadii", miniRadii);
                        miniLensShader.setFloatUniform("refractionHeight", refPx);
                        miniLensShader.setFloatUniform("refractionAmount", -refPx);
                        miniLensShader.setFloatUniform("depthEffect", lg.depthEffect);
                        miniLensShader.setFloatUniform("chromaticAberration", lg.dispersion * 0.45f);
                        glassNode.setRenderEffect(RenderEffect.createChainEffect(
                                RenderEffect.createRuntimeShaderEffect(miniLensShader, "content"), getBaseEffect()));
                        Canvas gc = glassNode.beginRecording(w, h);
                        try { gc.drawRenderNode(backdropNode); } finally { glassNode.endRecording(); }
                        System.arraycopy(k, 0, keyLast, 0, k.length);
                        lastRenderedBackdropGen = backdropGen;
                        valid = true;
                    }
                    canvas.drawRenderNode(glassNode);
                }

                int surfAlpha = computeSurfaceTintAlpha(dark);
                surfacePaint.setColor(dark ? Color.argb(surfAlpha, 18, 18, 22) : Color.argb(surfAlpha, 244, 246, 252));
                canvas.drawRoundRect(rect, radius, radius, surfacePaint);
                if (lg.sheenEnabled) miniSheen.draw(canvas, rect, radius, dark);
                if (lg.miniPullGlow && pullGlow > 0.005f) {
                    int glowAlpha = Math.round(255f * (dark ? 0.14f : 0.22f) * pullGlow);
                    pullGlowPaint.setColor(Color.argb(glowAlpha, 255, 255, 255));
                    canvas.drawRoundRect(rect, radius, radius, pullGlowPaint);
                }
                if (VisualizerConfig.get().enabled && !isMiniVisualizerBlocked()
                        && visualizer.draw(canvas, page, rect, radius, density)) {
                    page.postInvalidateOnAnimation();
                }
                miniBloom.draw(canvas, rect, radius, dpf(1f + 0.35f * pullGlow), (0.78f + 0.22f * pullGlow) * lg.rimAlpha, -45f);
            }

            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(ColorFilter colorFilter) {}
            @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        }

        private final class GlassBackgroundDrawable extends Drawable {
            private final Paint tintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

            @Override public void draw(Canvas canvas) {
                int saved = canvas.save();
                try { drawImpl(canvas); } catch (Throwable t) { logOnce(t); } finally { canvas.restoreToCount(saved); }
            }

            private void drawImpl(Canvas canvas) {
                if (capturing) return;
                int w = bar.getWidth(), h = bar.getHeight();
                if (w <= 0 || h <= 0) return;
                LiquidGlassConfig.Snapshot lg = LiquidGlassConfig.get();
                updateGeometry();
                if (outerRect.width() <= 0f || outerRect.height() <= 0f) return;
                boolean dark = isDarkTheme();
                canvas.clipPath(capsulePath);

                if (Build.VERSION.SDK_INT >= 33 && barShader != null && canvas.isHardwareAccelerated()) {
                    if (backdropNode == null) backdropNode = new RenderNode("sc_liquid_backdrop");
                    final int padTop = lensPad();
                    final int padRight = isVerticalLayout() ? lensPad() : 0;
                    final int padBottom = isVerticalLayout() ? lensPad() : 0;
                    ensureRecorded(backdropNode, w + padRight, h + padTop + padBottom);
                    float refPx = dpf(lg.refractionDp);
                    float[] k = barKey;
                    k[0] = w; k[1] = h; k[2] = refPx; k[3] = density;
                    k[4] = outerRect.left; k[5] = outerRect.top; k[6] = outerRect.width(); k[7] = outerRect.height();
                    if (!barValid || lastLgVersion != lg.version || !Arrays.equals(k, barKeyLast) || barGlassNode == null || !barGlassNode.hasDisplayList()) {
                        if (barGlassNode == null) barGlassNode = new RenderNode("sc_bar_glass");
                        barGlassNode.setPosition(0, -padTop, w + padRight, h + padBottom);
                        barShader.setFloatUniform("size", outerRect.width(), outerRect.height());
                        barShader.setFloatUniform("offset", -outerRect.left, -(outerRect.top + padTop));
                        barShader.setFloatUniform("cornerRadii", capsuleRadii);
                        barShader.setFloatUniform("refractionHeight", refPx);
                        barShader.setFloatUniform("refractionAmount", -refPx);
                        barShader.setFloatUniform("depthEffect", lg.depthEffect);
                        barShader.setFloatUniform("chromaticAberration", lg.dispersion * 0.45f);
                        barGlassNode.setRenderEffect(RenderEffect.createChainEffect(
                                RenderEffect.createRuntimeShaderEffect(barShader, "content"), getBaseEffect()));
                        Canvas gc = barGlassNode.beginRecording(w + padRight, h + padTop + padBottom);
                        try { gc.drawRenderNode(backdropNode); } finally { barGlassNode.endRecording(); }
                        System.arraycopy(k, 0, barKeyLast, 0, k.length);
                        barValid = true;
                        lastLgVersion = lg.version;
                    }
                    canvas.drawRenderNode(barGlassNode);
                }

                int surfAlpha = computeSurfaceTintAlpha(dark);
                tintPaint.setColor(dark ? Color.argb(surfAlpha, 18, 18, 22) : Color.argb(surfAlpha, 244, 246, 252));
                canvas.drawRoundRect(outerRect, capsuleRadius, capsuleRadius, tintPaint);
                if (lg.sheenEnabled) barSheen.draw(canvas, outerRect, capsuleRadius, dark);
                barBloom.draw(canvas, outerRect, capsuleRadius, dpf(1f), 0.78f * lg.rimAlpha, -45f);
            }

            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(ColorFilter colorFilter) {}
            @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        }

        private final class GlassOverlayDrawable extends Drawable {
            private final Paint highlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint pillSurfacePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint pillRestRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint innerShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint accentMatrixPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final ColorFilter whiteFilterDark, whiteFilterLight;
            private boolean lastFilterDark = true;

            GlassOverlayDrawable() {
                whiteFilterDark = new ColorMatrixColorFilter(new ColorMatrix(new float[]{
                        0.18f, 0.34f, 0.06f, 0f, 150f,
                        0.18f, 0.34f, 0.06f, 0f, 150f,
                        0.18f, 0.34f, 0.06f, 0f, 150f,
                        0f,    0f,    0f,    1f, 0f
                }));
                whiteFilterLight = new ColorMatrixColorFilter(new ColorMatrix(new float[]{
                        0.22f, 0.42f, 0.08f, 0f, 10f,
                        0.22f, 0.42f, 0.08f, 0f, 10f,
                        0.22f, 0.42f, 0.08f, 0f, 10f,
                        0f,    0f,    0f,    1f, 0f
                }));
                accentMatrixPaint.setColorFilter(whiteFilterDark);
                pillRestRimPaint.setStyle(Paint.Style.STROKE);
            }

            @Override public void draw(Canvas canvas) {
                int saved = canvas.save();
                try { drawImpl(canvas); } catch (Throwable t) { logOnce(t); } finally { canvas.restoreToCount(saved); }
            }

            private void drawImpl(Canvas canvas) {
                if (capturing || tabRects.isEmpty()) return;
                int w = bar.getWidth(), h = bar.getHeight();
                if (w <= 0 || h <= 0) return;
                LiquidGlassConfig.Snapshot lg = LiquidGlassConfig.get();
                updateGeometry();
                boolean dark = isDarkTheme();
                if (lastFilterDark != dark) {
                    lastFilterDark = dark;
                    accentMatrixPaint.setColorFilter(dark ? whiteFilterDark : whiteFilterLight);
                }

                final boolean vertical = isVerticalLayout();
                final int padTop = lensPad();
                final int padRight = vertical ? lensPad() : 0;
                final int padBottom = vertical ? lensPad() : 0;
                canvas.clipRect(0f, -padTop, w + padRight, h + padBottom);
                computeInterpolatedPillBounds(springValue, tmpCX, tmpW, tmpCY, tmpH);
                float centerX = vertical ? outerRect.centerX() : tmpCX[0];
                float centerY = vertical ? tmpCY[0] : outerRect.centerY();
                float tabW = tmpW[0], tabH = tmpH[0];

                if (lg.lensHighlight && Build.VERSION.SDK_INT >= 33 && pressProgress > 0.005f && highlightShader != null) {
                    canvas.save();
                    canvas.clipPath(capsulePath);
                    highlightPaint.setBlendMode(BlendMode.PLUS);
                    highlightPaint.setShader(null);
                    highlightPaint.setColor(Color.argb((int) (255 * 0.08f * pressProgress), 255, 255, 255));
                    canvas.drawRect(outerRect, highlightPaint);
                    highlightShader.setFloatUniform("size", outerRect.width(), outerRect.height());
                    highlightShader.setColorUniform("color", Color.argb((int) (255 * 0.18f * pressProgress), 255, 255, 255));
                    highlightShader.setFloatUniform("radius", outerRect.height() * 1.2f);
                    highlightShader.setFloatUniform("position", centerX, centerY);
                    highlightPaint.setShader(highlightShader);
                    canvas.drawRect(outerRect, highlightPaint);
                    highlightPaint.setShader(null);
                    highlightPaint.setBlendMode(null);
                    canvas.restore();
                }

                float velNorm = dragVelocity / 10f;
                float pw, ph;
                if (vertical) {
                    float innerTop = outerRect.top + dpf(CAPSULE_INNER_PAD_DP);
                    float innerBottom = outerRect.bottom - dpf(CAPSULE_INNER_PAD_DP);
                    float maxBaseH = (innerBottom - innerTop) / Math.max(1, tabRects.size());
                    float baseH = Math.min(tabH, maxBaseH);
                    float baseW = Math.max(dpf(36f), outerRect.width() - dpf(8f));
                    float dynScaleY = scaleY / (1f - Math.max(-0.2f, Math.min(0.2f, velNorm * 0.75f)));
                    float dynScaleX = scaleX * (1f - Math.max(-0.2f, Math.min(0.2f, velNorm * 0.25f)));
                    // слева от панели ничего не рисуется, поэтому нажатая линза не должна выходить за край
                    pw = Math.min(baseW * dynScaleX, 2f * Math.min(centerX, w - centerX));
                    ph = baseH * dynScaleY;
                    if (pressProgress <= 0.01f) {
                        float halfPh = ph * 0.5f;
                        centerY = Math.max(innerTop + halfPh, Math.min(innerBottom - halfPh, centerY));
                    }
                } else {
                    float innerLeft = outerRect.left + dpf(CAPSULE_INNER_PAD_DP);
                    float innerRight = outerRect.right - dpf(CAPSULE_INNER_PAD_DP);
                    float maxBaseW = (innerRight - innerLeft) / Math.max(1, tabRects.size());
                    float baseW = Math.min(tabW, Math.min(maxBaseW, dpf(MAX_LENS_WIDTH_DP)));
                    float pillH = Math.min(dpf(52f), Math.max(dpf(36f), outerRect.height() - dpf(8f)));
                    float dynScaleX = scaleX / (1f - Math.max(-0.2f, Math.min(0.2f, velNorm * 0.75f)));
                    float dynScaleY = scaleY * (1f - Math.max(-0.2f, Math.min(0.2f, velNorm * 0.25f)));
                    pw = baseW * dynScaleX;
                    ph = pillH * dynScaleY;
                    if (pressProgress <= 0.01f) {
                        float halfPw = pw * 0.5f;
                        centerX = Math.max(innerLeft + halfPw, Math.min(innerRight - halfPw, centerX));
                    }
                }

                pillRect.set(centerX - pw * 0.5f, centerY - ph * 0.5f, centerX + pw * 0.5f, centerY + ph * 0.5f);
                float pillRadius = (vertical ? Math.min(pw, ph) : ph) * 0.5f;

                canvas.save();
                clipPath.reset();
                clipPath.addRoundRect(pillRect, pillRadius, pillRadius, Path.Direction.CW);
                canvas.clipPath(clipPath);

                ViewGroup menu = getMenuView();
                if (Build.VERSION.SDK_INT >= 33 && barGlassNode != null && barGlassNode.hasDisplayList()
                        && canvas.isHardwareAccelerated()) {
                    if (pillCombinedNode == null) pillCombinedNode = new RenderNode("sc_pill_combined");
                    if (pillGlassNode == null) pillGlassNode = new RenderNode("sc_pill_glass");

                    pillCombinedNode.setPosition(0, -padTop, w + padRight, h + padBottom);
                    pillGlassNode.setPosition(0, -padTop, w + padRight, h + padBottom);

                    Canvas cc = pillCombinedNode.beginRecording(w + padRight, h + padTop + padBottom);
                    try {
                        cc.translate(0f, padTop);
                        cc.drawRenderNode(barGlassNode);
                        if (menu != null) {
                            float tabScale = 1f + 0.14f * pressProgress;
                            cc.save();
                            cc.scale(tabScale, tabScale, centerX, centerY);
                            menuOffsetInBar(menu, menuOffset);
                            cc.translate(menuOffset[0], menuOffset[1]);
                            int layer = cc.saveLayer(0f, 0f, menu.getWidth(), menu.getHeight(), accentMatrixPaint);
                            menu.draw(cc);
                            cc.restoreToCount(layer);
                            cc.restore();
                        }
                    } finally {
                        pillCombinedNode.endRecording();
                    }

                    if (pressProgress > 0.01f && pillDispersionShader != null
                            && (lg.refractionDp > 0.5f || lg.dispersion > 0.01f)) {
                        float pRefH = dpf(lg.refractionDp * 0.45f) * pressProgress;
                        float pRefA = dpf(lg.refractionDp * 0.62f) * pressProgress;
                        pillRadii[0] = pillRadii[1] = pillRadii[2] = pillRadii[3] = pillRadius;
                        pillDispersionShader.setFloatUniform("size", pillRect.width(), pillRect.height());
                        pillDispersionShader.setFloatUniform("offset", -pillRect.left, -(pillRect.top + padTop));
                        pillDispersionShader.setFloatUniform("cornerRadii", pillRadii);
                        pillDispersionShader.setFloatUniform("refractionHeight", Math.max(1f, pRefH));
                        pillDispersionShader.setFloatUniform("refractionAmount", -Math.max(1f, pRefA));
                        pillDispersionShader.setFloatUniform("depthEffect", 1f);
                        pillDispersionShader.setFloatUniform("chromaticAberration", lg.dispersion * lg.lensDispersionScale);
                        pillGlassNode.setRenderEffect(RenderEffect.createRuntimeShaderEffect(pillDispersionShader, "content"));
                    } else {
                        pillGlassNode.setRenderEffect(null);
                    }

                    Canvas pg = pillGlassNode.beginRecording(w + padRight, h + padTop + padBottom);
                    try {
                        pg.translate(0f, padTop);
                        pg.drawRenderNode(pillCombinedNode);
                    } finally {
                        pillGlassNode.endRecording();
                    }
                    canvas.drawRenderNode(pillGlassNode);
                }

                int restAlpha = Math.round(38f * (1f - pressProgress));
                pillSurfacePaint.setColor(dark
                        ? Color.argb(restAlpha, 255, 255, 255)
                        : Color.argb(Math.round(28f * (1f - pressProgress)), 0, 0, 0));
                canvas.drawRoundRect(pillRect, pillRadius, pillRadius, pillSurfacePaint);

                if (pressProgress <= 0.05f) {
                    pillRestRimPaint.setStrokeWidth(dpf(0.95f));
                    pillRestRimPaint.setColor(dark ? 0x36FFFFFF : 0x22000000);
                    canvas.drawRoundRect(pillRect, pillRadius, pillRadius, pillRestRimPaint);
                }

                if (pressProgress > 0.01f) {
                    pillSurfacePaint.setColor(Color.argb(Math.round(26f * pressProgress), 255, 255, 255));
                    canvas.drawRoundRect(pillRect, pillRadius, pillRadius, pillSurfacePaint);

                    innerShadowPaint.setStyle(Paint.Style.STROKE);
                    innerShadowPaint.setStrokeWidth(dpf(6f) * pressProgress);
                    innerShadowPaint.setColor(Color.argb(Math.round(28f * pressProgress), 255, 255, 255));
                    canvas.drawRoundRect(pillRect, pillRadius, pillRadius, innerShadowPaint);
                }
                canvas.restore();

                if (pressProgress > 0.01f) {
                    pillBloom.draw(canvas, pillRect, pillRadius, dpf(1.15f), pressProgress * lg.rimAlpha, 90f);
                }
            }

            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(ColorFilter colorFilter) {}
            @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        }
    }
}
