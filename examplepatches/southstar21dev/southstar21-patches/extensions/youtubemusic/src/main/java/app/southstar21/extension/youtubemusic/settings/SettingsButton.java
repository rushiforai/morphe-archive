package app.southstar21.extension.youtubemusic.settings;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.RippleDrawable;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageButton;
import android.widget.ImageView;

import java.lang.ref.WeakReference;

import app.southstar21.extension.youtubemusic.Pages;
import app.southstar21.extension.youtubemusic.Res;
import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.logo.CustomLogoPatch;
import app.southstar21.extension.shared.settings.Tr;

/**
 * A button in YouTube Music's top bar, left of the notifications bell, that opens the
 * southstar21 Patches menu. It's a custom view of the bar (a Toolbar) placed at its end, so the
 * Toolbar lays it out next to its menu and never removes it; the menu items themselves are
 * rebuilt by YouTube Music now and then. It only goes in Home's top bar: every page has a bar
 * of its own (New releases, Charts, a playlist...), so the bar is looked for in Home's page.
 * <p>
 * Long-pressing the YouTube Music logo at the bar's start opens the menu too, so the button can
 * be switched off to save room (see {@link Settings#menuButton()}).
 */
@SuppressLint("ViewConstructor")
public final class SettingsButton extends View {
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;

    private static WeakReference<ViewGroup> watchedToolbar = new WeakReference<>(null);
    private static WeakReference<Activity> watchedActivity = new WeakReference<>(null);
    private static int toolbarId;
    private static WeakReference<SettingsButton> current = new WeakReference<>(null);
    /** Every button added, to take one out of a bar that isn't Home's. */
    private static final java.util.Map<SettingsButton, Boolean> buttons = new java.util.WeakHashMap<>();

    /** The button in the top bar, or null if there's none. */
    static SettingsButton current() {
        SettingsButton button = current.get();
        return button != null && button.isAttachedToWindow() ? button : null;
    }

    private SettingsButton(Activity activity) {
        super(activity);
        density = activity.getResources().getDisplayMetrics().density;
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setStrokeWidth(2f * density);
        line.setColor(Color.WHITE);
        setContentDescription(Tr.t("southstar21 Patches"));
        setClickable(true);
        setFocusable(true);
        setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), null, null));
        setOnClickListener(v -> SettingsMenu.show(activity, v));
    }

    /** Adds the button to the top bar if it isn't there. Cheap enough to call on every layout. */
    public static void ensureInstalled(Activity activity) {
        try {
            if (watchedActivity.get() != activity) {
                watchedActivity = new WeakReference<>(activity);
                // YouTube Music builds a new top bar when a page comes back (Home after a
                // playlist, say), so each layout pass checks the bar that's there now.
                ViewTreeObserver observer = activity.getWindow().getDecorView().getViewTreeObserver();
                observer.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        if (watchedActivity.get() != activity) {
                            activity.getWindow().getDecorView().getViewTreeObserver()
                                    .removeOnGlobalLayoutListener(this);
                            return;
                        }
                        install(activity);
                    }
                });
            }
            install(activity);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Settings button failed", t);
        }
    }

    private static void install(Activity activity) {
        try {
            if (toolbarId == 0) toolbarId = Res.id(activity, "toolbar");
            if (toolbarId == 0) return;
            View found;
            if (Pages.available(activity)) {
                // Home's bar, not the first bar in the window: that may be another page's.
                ViewGroup home = Pages.shown(activity, Pages.HOME);
                found = home == null ? null : home.findViewById(toolbarId);
            } else {
                found = activity.findViewById(toolbarId);
            }
            if (!(found instanceof ViewGroup)) return;
            ViewGroup toolbar = (ViewGroup) found;
            if (watchedToolbar.get() != toolbar) watchedToolbar = new WeakReference<>(toolbar);
            removeElsewhere(toolbar);
            sync(activity, toolbar);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Settings button failed", t);
        }
    }

    /** Re-checks the button and the logo after the setting changed. */
    public static void refresh(Activity activity) {
        ViewGroup toolbar = watchedToolbar.get();
        if (toolbar != null) sync(activity, toolbar);
    }

    /** The button there or not, as set; the logo opening the menu on a long press either way. */
    private static void sync(Activity activity, ViewGroup toolbar) {
        boolean shown = Settings.menuButton();
        boolean has = hasButton(toolbar);
        if (shown && !has) add(activity, toolbar);
        else if (!shown && has) remove(toolbar);
        hookLogo(activity, toolbar);
    }

    /** Takes the button out of any bar but Home's it may be in. */
    private static void removeElsewhere(ViewGroup toolbar) {
        for (SettingsButton button : new java.util.ArrayList<>(buttons.keySet())) {
            if (button.getParent() instanceof ViewGroup && button.getParent() != toolbar
                    && !Pages.HOME.equals(Pages.of(button))) {
                ((ViewGroup) button.getParent()).removeView(button);
            }
        }
    }

    private static void remove(ViewGroup toolbar) {
        for (int i = toolbar.getChildCount() - 1; i >= 0; i--) {
            if (toolbar.getChildAt(i) instanceof SettingsButton) toolbar.removeViewAt(i);
        }
    }

    /**
     * The Toolbar's logo: an image without an id among the bar's own children (the up button is
     * an ImageButton). A long press on it opens the menu.
     */
    private static void hookLogo(Activity activity, ViewGroup toolbar) {
        for (int i = 0; i < toolbar.getChildCount(); i++) {
            View child = toolbar.getChildAt(i);
            if (!(child instanceof ImageView) || child instanceof ImageButton || child.getId() != View.NO_ID) continue;
            CustomLogoPatch.apply(child);
            if (hookedLogos.containsKey(child)) return;
            hookedLogos.put(child, Boolean.TRUE);
            child.setOnLongClickListener(v -> {
                v.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                SettingsMenu.show(activity, v);
                return true;
            });
            // TalkBack: the long press is announced as an action of the logo.
            child.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityNodeInfo(View host, android.view.accessibility.AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.addAction(new android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction(
                            android.view.accessibility.AccessibilityNodeInfo.ACTION_LONG_CLICK, "Open the patches' settings"));
                    info.setLongClickable(true);
                }
            });
            return;
        }
    }

    /** Logos whose long press is set. */
    private static final java.util.Map<View, Boolean> hookedLogos = new java.util.WeakHashMap<>();

    private static boolean hasButton(ViewGroup toolbar) {
        for (int i = 0; i < toolbar.getChildCount(); i++) {
            if (toolbar.getChildAt(i) instanceof SettingsButton) return true;
        }
        return false;
    }

    private static void add(Activity activity, ViewGroup toolbar) {
        SettingsButton button = new SettingsButton(activity);
        current = new WeakReference<>(button);
        buttons.put(button, Boolean.TRUE);
        // As wide as YouTube Music's own top bar buttons (48dp).
        int size = Math.round(48 * button.density);
        toolbar.addView(button);
        ViewGroup.LayoutParams lp = button.getLayoutParams();
        lp.width = size;
        lp.height = size;
        setGravity(lp, Gravity.END | Gravity.CENTER_VERTICAL);
        button.setLayoutParams(lp);
    }

    /**
     * Toolbar.LayoutParams: at the end, next to the menu, centered vertically. YouTube Music's
     * Toolbar is obfuscated, field names included, so its gravity field is the int field that
     * holds the default a new custom view gets, START | CENTER_VERTICAL.
     */
    private static void setGravity(ViewGroup.LayoutParams lp, int gravity) {
        int start = Gravity.START | Gravity.CENTER_VERTICAL;
        for (Class<?> c = lp.getClass(); c != null && c != ViewGroup.MarginLayoutParams.class
                && c != ViewGroup.LayoutParams.class; c = c.getSuperclass()) {
            for (java.lang.reflect.Field field : c.getDeclaredFields()) {
                if (field.getType() != int.class || java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
                try {
                    field.setAccessible(true);
                    if (field.getInt(lp) == start) {
                        field.setInt(lp, gravity);
                        return;
                    }
                } catch (Throwable ignored) {
                    // Try the next field.
                }
            }
        }
        // No such field (a new YouTube Music build): the button stays where the bar puts it.
        Log.w(YouTubeMusicHooks.TAG, "Settings button: the toolbar's gravity field wasn't found");
    }

    /**
     * A "sliders" icon: three lines with a knob on each, laid out like Instagram's, but in a 22dp
     * box so it doesn't read heavier than the bar's own icons.
     */
    @Override
    protected void onDraw(Canvas canvas) {
        float size = 22 * density;
        float left = (getWidth() - size) / 2f;
        float top = (getHeight() - size) / 2f;
        float r = 2.6f * density;
        float[] rows = {0.22f, 0.5f, 0.78f};
        float[] knobs = {0.68f, 0.32f, 0.58f};
        for (int i = 0; i < rows.length; i++) {
            float y = top + size * rows[i];
            float kx = left + size * knobs[i];
            canvas.drawLine(left + 2 * density, y, kx - r, y, line);
            canvas.drawLine(kx + r, y, left + size - 2 * density, y, line);
            canvas.drawCircle(kx, y, r, line);
        }
    }
}
