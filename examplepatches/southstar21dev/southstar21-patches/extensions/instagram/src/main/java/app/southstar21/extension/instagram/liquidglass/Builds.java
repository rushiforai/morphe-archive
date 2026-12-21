package app.southstar21.extension.instagram.liquidglass;

import android.app.Activity;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.view.Choreographer;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.SystemColors;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Builds, for the rest of the extension (Community themes): codes, the real stage to show one
 * on, the saved builds and the garage. Everything else about the glass stays in this package.
 */
public final class Builds {
    private Builds() {
    }

    /** The code written the one way, or null if {@code text} holds no build code that reads. */
    public static String canonical(String text) {
        try {
            return BuildCode.encode(BuildCode.decode(text));
        } catch (BuildCode.BadCode e) {
            return null;
        }
    }

    /** Why {@code text} doesn't read as a build, or null if it does. */
    public static String problem(String text) {
        try {
            BuildCode.decode(text);
            return null;
        } catch (BuildCode.BadCode e) {
            return e.getMessage();
        }
    }

    /** Whether {@code text} has something that looks like a code in it (SS21-G...). */
    public static boolean looksLikeCode(String text) {
        return BuildCode.find(text) != null;
    }

    /**
     * How wide the real bar's screen is, in dp. Pictures of a build are laid out this wide, so
     * margins, insets and the selection look as they will on the bar.
     */
    /** The garage's starter builds, as codes: real themes to show when none from Community are at hand. */
    public static java.util.List<String> starterCodes() {
        java.util.List<String> out = new java.util.ArrayList<>();
        for (Map<String, Integer> preset : NavbarStyle.PRESETS.values()) {
            Map<String, Integer> values = NavbarStyle.defaultValues();
            values.putAll(preset);
            try {
                out.add(BuildCode.encode(values));
            } catch (Throwable ignored) {
                // Left out.
            }
        }
        return out;
    }

    public static float barWidthDp(Activity activity) {
        android.util.DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
        return metrics.widthPixels / metrics.density;
    }

    /** The real stage, as the garage shows it, with a build on it. */
    public static final class Stage {
        public final View view;
        NavbarPreview preview;
        private int kind;
        private int palette = -1;
        private boolean dark = true;

        Stage(View view) {
            this.view = view;
        }

        /** What the bar sits over: 0 photos, 1 text, 2 colors; in dark or light mode. */
        public void backdrop(int kind, boolean dark) {
            this.kind = kind;
            this.dark = dark;
            if (preview == null) return;
            preview.garageTheme(dark);
            preview.garageBackdrop(kind);
        }

        /**
         * Where the bar's pill is in {@link #view}, into {@code out}, and its corner radius; -1 until
         * the stage is built and laid out.
         */
        public float barShape(android.graphics.RectF out) {
            if (preview == null || preview.bar.getWidth() == 0) return -1f;
            View bar = preview.bar;
            float r;
            android.graphics.Outline o = new android.graphics.Outline();
            Rect rect = new Rect();
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S && bar.getOutlineProvider() != null) {
                bar.getOutlineProvider().getOutline(bar, o);
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S && o.getRect(rect) && !rect.isEmpty()) {
                r = o.getRadius();
            } else {
                rect.set(0, 0, bar.getWidth(), bar.getHeight());
                r = bar.getHeight() / 2f;
            }
            // Through the bar's own transform (it is scaled and moved about its middle), then the stage's.
            out.set(rect);
            bar.getMatrix().mapRect(out);
            out.offset(bar.getLeft(), bar.getTop());
            float s = preview.getScaleX();
            out.set(preview.getLeft() + out.left * s, preview.getTop() + out.top * s,
                    preview.getLeft() + out.right * s, preview.getTop() + out.bottom * s);
            return r * Math.abs(bar.getScaleY()) * s;
        }

        /** A poster behind the bar instead of a feed, its gradient picked by {@code palette}. */
        public void poster(int palette) {
            this.palette = palette;
            if (preview != null) preview.garagePoster(palette);
        }
    }

    /** Stills waiting to be built, one a frame so a page of them doesn't stall. */
    private static final ArrayDeque<Runnable> queue = new ArrayDeque<>();
    private static boolean draining;

    private static void enqueue(Runnable build) {
        queue.add(build);
        if (draining) return;
        draining = true;
        Choreographer.getInstance().postFrameCallback(new Choreographer.FrameCallback() {
            @Override
            public void doFrame(long frameTimeNanos) {
                Runnable next = queue.poll();
                if (next != null) next.run();
                if (queue.isEmpty()) {
                    draining = false;
                } else {
                    Choreographer.getInstance().postFrameCallback(this);
                }
            }
        });
    }

    /**
     * The real stage with {@code code} on it, laid out {@code virtualDp} wide and scaled to fit
     * whatever size it's given. A live one keeps the feed moving. A still (for lists) is built
     * once it scrolls into view, draws until its glass settles, then is kept as a picture, so a
     * page can hold many. Null if the code doesn't read.
     */
    public static Stage stage(Activity activity, String code, float virtualDp, float cornerPx, boolean live) {
        Map<String, Integer> values;
        try {
            values = BuildCode.decode(code);
        } catch (BuildCode.BadCode e) {
            return null;
        }
        float density = activity.getResources().getDisplayMetrics().density;
        int virtualW = Dims.dp(density, virtualDp);
        NavbarPreview[] made = new NavbarPreview[1];
        FrameLayout box = new FrameLayout(activity) {
            @Override
            public boolean onInterceptTouchEvent(MotionEvent e) {
                // A still is a picture: touches go to what holds it.
                return !live;
            }

            @Override
            public boolean onTouchEvent(MotionEvent e) {
                return false;
            }

            @Override
            protected void onSizeChanged(int w, int h, int oldW, int oldH) {
                super.onSizeChanged(w, h, oldW, oldH);
                fit(this, made[0], virtualW);
            }
        };
        // A picture of the bar, placed by its top left corner: left to right whatever the page is.
        box.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        // Until its stage is built: the stage's own backdrop.
        GradientDrawable round = new GradientDrawable();
        round.setCornerRadius(cornerPx);
        box.setBackground(round);
        box.setClipToOutline(true);
        box.setClipChildren(true);
        box.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        Stage stage = new Stage(box);
        // Light or dark with the system, like the menu around it.
        stage.dark = app.southstar21.extension.shared.settings.Fluid.Palette.of(activity).dark;
        round.setColor(stage.dark ? SystemColors.PREVIEW_DARK : 0xFFEDEEF2);

        Runnable build = () -> {
            if (made[0] != null) return;
            NavbarStyle style = GlassGarage.look(values);
            NavbarPreview preview = NavbarPreview.standalone(activity, () -> style);
            preview.garageTheme(stage.dark);
            if (stage.palette >= 0) preview.garagePoster(stage.palette);
            else preview.garageBackdrop(stage.kind);
            preview.setPivotX(0);
            preview.setPivotY(0);
            made[0] = preview;
            stage.preview = preview;
            if (!live) {
                preview.still();
                preview.setAlpha(0f);
                preview.animate().alpha(1f).setDuration(Motion.SHORT).start();
            }
            box.addView(preview, new FrameLayout.LayoutParams(virtualW, Math.round(virtualW * 0.55f)));
            fit(box, preview, virtualW);
        };
        if (live) {
            build.run();
            return stage;
        }
        // Kept as a picture: scrolling the page moves it without drawing the glass again.
        box.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        ViewTreeObserver.OnPreDrawListener[] watch = new ViewTreeObserver.OnPreDrawListener[1];
        Rect seen = new Rect();
        watch[0] = () -> {
            if (made[0] == null && box.isAttachedToWindow() && box.getWidth() > 0 && box.getGlobalVisibleRect(seen)) {
                box.getViewTreeObserver().removeOnPreDrawListener(watch[0]);
                // Gone from the window by its turn: it watches again once it's back (see below).
                enqueue(() -> {
                    if (box.isAttachedToWindow()) build.run();
                });
            }
            return true;
        };
        box.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                if (made[0] == null) v.getViewTreeObserver().addOnPreDrawListener(watch[0]);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                v.getViewTreeObserver().removeOnPreDrawListener(watch[0]);
            }
        });
        return stage;
    }

    /**
     * A live stage with the user's glass as it is stored now (changes show at once), laid out
     * {@code virtualDp} wide and scaled to fit. {@code backdrop}: 0 photos, 6 Instagram's home.
     */
    static Stage live(Activity activity, float virtualDp, int backdrop, boolean dark) {
        float density = activity.getResources().getDisplayMetrics().density;
        int virtualW = Dims.dp(density, virtualDp);
        NavbarPreview preview = NavbarPreview.standalone(activity, NavbarStyle::get);
        FrameLayout box = new FrameLayout(activity) {
            @Override
            public boolean onInterceptTouchEvent(MotionEvent e) {
                return true;
            }

            @Override
            protected void onSizeChanged(int w, int h, int oldW, int oldH) {
                super.onSizeChanged(w, h, oldW, oldH);
                fit(this, preview, virtualW);
            }
        };
        box.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        box.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        preview.garageTheme(dark);
        preview.garageBackdrop(backdrop);
        // With Lighter menu on, drawn once and kept.
        if (!app.southstar21.extension.instagram.preview.Hero.lively()) preview.still();
        preview.setPivotX(0);
        preview.setPivotY(0);
        box.addView(preview, new FrameLayout.LayoutParams(virtualW, Math.round(virtualW * 0.55f)));
        Stage stage = new Stage(box);
        stage.preview = preview;
        return stage;
    }

    /** Shows {@code avatar} (the user's own picture, from their bar) on the stages' profile tab. */
    public static void useAvatar(android.graphics.Bitmap avatar) {
        if (avatar != null) NavbarPreview.realAvatar = avatar;
    }

    /** Scales the stage to the box's width, and makes it as tall as the box at that scale. */
    private static void fit(FrameLayout box, NavbarPreview preview, int virtualW) {
        int w = box.getWidth(), h = box.getHeight();
        if (preview == null || w == 0) return;
        float s = w / (float) virtualW;
        preview.setScaleX(s);
        preview.setScaleY(s);
        int virtualH = (int) Math.ceil(h / s);
        ViewGroup.LayoutParams lp = preview.getLayoutParams();
        if (lp != null && lp.height != virtualH) {
            lp.height = virtualH;
            box.post(() -> preview.setLayoutParams(lp));
        }
    }

    /**
     * Up to {@code n} of {@code codes} that look as unlike each other as they can: the squarest
     * first, then each time the one furthest from those picked (corners count most).
     */
    public static List<String> mostDifferent(List<String> codes, int n) {
        List<String> seen = new ArrayList<>();
        List<Map<String, Integer>> values = new ArrayList<>();
        for (String code : codes) {
            if (code == null || seen.contains(code)) continue;
            try {
                values.add(BuildCode.decode(code));
                seen.add(code);
            } catch (BuildCode.BadCode ignored) {
                // Not a code: left out.
            }
        }
        List<String> out = new ArrayList<>();
        if (seen.isEmpty()) return out;
        String round = NavbarStyle.ROUNDNESS.key;
        boolean[] taken = new boolean[seen.size()];
        int first = 0;
        for (int i = 1; i < seen.size(); i++) {
            if (value(values.get(i), round) < value(values.get(first), round)) first = i;
        }
        taken[first] = true;
        out.add(seen.get(first));
        while (out.size() < n && out.size() < seen.size()) {
            int best = -1;
            float bestDistance = -1f;
            for (int i = 0; i < seen.size(); i++) {
                if (taken[i]) continue;
                float nearest = Float.MAX_VALUE;
                for (int j = 0; j < seen.size(); j++) {
                    if (taken[j]) nearest = Math.min(nearest, distance(values.get(i), values.get(j), round));
                }
                if (nearest > bestDistance) {
                    bestDistance = nearest;
                    best = i;
                }
            }
            taken[best] = true;
            out.add(seen.get(best));
        }
        return out;
    }

    private static int value(Map<String, Integer> v, String key) {
        Integer x = v.get(key);
        return x == null ? 100 : x;
    }

    private static float distance(Map<String, Integer> a, Map<String, Integer> b, String round) {
        float d = 0f;
        java.util.Set<String> keys = new java.util.HashSet<>(a.keySet());
        keys.addAll(b.keySet());
        for (String k : keys) {
            int x = a.containsKey(k) ? a.get(k) : 0, y = b.containsKey(k) ? b.get(k) : 0;
            float part = Math.abs(x - y) / (1f + Math.max(Math.abs(x), Math.abs(y)));
            d += k.equals(round) ? part * 4f : part;
        }
        return d;
    }

    /** Whether a build with this code is among the saved ones. */
    public static boolean isSaved(String code) {
        String c = canonical(code);
        return c != null && SavedBuilds.withCode(c) != null;
    }

    /**
     * Saves a build, at the top of the garage's builds; nothing if it's saved already. Returns the
     * name of the oldest build that made room for it (there are 40 at most), or null.
     */
    public static String save(String name, String code) {
        String c = canonical(code);
        if (c == null || SavedBuilds.withCode(c) != null) return null;
        List<SavedBuilds.Build> added = SavedBuilds.add(name, c);
        return added.size() > 1 ? added.get(added.size() - 1).name : null;
    }

    /** The saved builds, newest first, as {name, code} pairs. */
    public static List<String[]> saved() {
        List<String[]> out = new ArrayList<>();
        for (SavedBuilds.Build b : SavedBuilds.all()) {
            if (canonical(b.code) != null) out.add(new String[]{b.name, b.code});
        }
        return out;
    }

    /**
     * Holds the live bar previews on {@code page} still ({@code hold}), e.g. while the page is
     * dragged or slid away, or lets them go on again.
     */
    public static void hold(View page, boolean hold) {
        if (page instanceof NavbarPreview) {
            if (hold) ((NavbarPreview) page).hold();
            else ((NavbarPreview) page).letGo();
        } else if (page instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) page;
            for (int i = 0; i < group.getChildCount(); i++) hold(group.getChildAt(i), hold);
        }
    }

    /** The code of the look on your bar now. */
    public static String barCode() {
        return BuildCode.encode(NavbarStyle.storedValues());
    }

    /** Opens the garage with the build in it as the draft: nothing changes until Apply. */
    public static void tryInGarage(Activity activity, String name, String code, Runnable onClose) {
        GlassGarage.openWithBuild(activity, name, code, onClose);
    }
}
