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

    /** The real stage, as the garage shows it, with a build on it. */
    public static final class Stage {
        public final View view;
        private NavbarPreview preview;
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
        int virtualW = Math.round(virtualDp * density);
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
        // Until its stage is built: the stage's own dark backdrop.
        GradientDrawable round = new GradientDrawable();
        round.setColor(0xFF0B0F14);
        round.setCornerRadius(cornerPx);
        box.setBackground(round);
        box.setClipToOutline(true);
        box.setClipChildren(true);
        box.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        Stage stage = new Stage(box);

        Runnable build = () -> {
            if (made[0] != null) return;
            NavbarStyle style = NavbarStyle.withOverrides(values);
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
                preview.animate().alpha(1f).setDuration(180).start();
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
                enqueue(() -> {
                    if (box.isAttachedToWindow()) build.run();
                    else box.getViewTreeObserver().addOnPreDrawListener(watch[0]);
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

    /** Whether a build with this code is among the saved ones. */
    public static boolean isSaved(String code) {
        String c = canonical(code);
        return c != null && SavedBuilds.withCode(c) != null;
    }

    /** Saves a build, at the top of the garage's builds; nothing if it's saved already. */
    public static void save(String name, String code) {
        String c = canonical(code);
        if (c == null || SavedBuilds.withCode(c) != null) return;
        SavedBuilds.add(name, c);
    }

    public static void unsave(String code) {
        String c = canonical(code);
        if (c != null) SavedBuilds.remove(c);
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
