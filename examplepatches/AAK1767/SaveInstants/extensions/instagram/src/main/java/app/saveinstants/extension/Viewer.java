/*
 * Copyright 2026 Save Instants contributors
 *
 * A download button over Instagram's Instants viewer.
 *
 * The viewer is drawn in Jetpack Compose, so a button can't be added to its top bar. This one is an
 * ordinary view laid over the screen, next to the bar's own icons, shown only while the viewer's
 * view model is alive. The patch tells this class when that view model is created and cleared, and
 * writes the body of {@link #currentItem}, which asks the view model which Instant is on top.
 *
 * All of it is best effort. When the patch could not find its anchors in an Instagram build,
 * {@link #available} stays false, nothing here is ever called, and the rest of Save Instants is
 * unaffected.
 */
package app.saveinstants.extension;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageButton;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Date;

public final class Viewer {
    static final String BUTTON_TAG = "save_instants_viewer_button";

    /** The button is 40 dp across, like the icons beside it. */
    static final int SIZE_DP = 40;

    /**
     * How far the button's end edge sits from the screen's end edge: far enough to clear the viewer's
     * camera and grid icons. These two numbers place the button by eye on one phone, and are the ones to
     * change if it sits wrong on another. They are not found in Instagram's code.
     */
    static final int END_OFFSET_DP = 110;

    /** How far below the status bar the button's top edge sits, to line it up with the bar's icons. */
    static final int TOP_OFFSET_DP = 8;

    /** While the viewer is up, how often to check that there is still an Instant to save. */
    private static final long POLL_MS = 700;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Runnable POLL = new Runnable() {
        @Override
        public void run() {
            polling = false;
            refresh();
        }
    };

    private static WeakReference<Object> model = new WeakReference<>(null);
    private static WeakReference<Activity> resumed = new WeakReference<>(null);
    private static boolean polling;
    private static boolean watching;

    private static Class<?> itemClass;
    private static Field mediaField;

    private Viewer() {
    }

    // ---- Written by the patch -------------------------------------------------------------------

    /** Whether the patch found the viewer in this Instagram build. The patch rewrites this to answer true. */
    public static boolean available() {
        return false;
    }

    /**
     * The Instant now on top of the viewer, from its view model, or null. The patch rewrites this to
     * call the view model's own accessor for it.
     */
    static Object currentItem(Object viewModel) {
        return null;
    }

    /** The media class found by the patch in this Instagram build. */
    static Class<?> mediaClass() {
        return null;
    }

    static Activity foregroundActivity() {
        return resumed.get();
    }

    // ---- Called from Instagram's code by the patch ---------------------------------------------

    /** The viewer's view model has been created. */
    public static void onOpened(Object viewModel) {
        try {
            model = new WeakReference<>(viewModel);
            // After the constructor returns: the view model is not yet fully built inside it.
            MAIN.post(Viewer::refresh);
        } catch (Throwable failure) {
            Logger.printException(() -> "Save Instants: viewer open failed", failure);
        }
    }

    /** The viewer's view model has been cleared: the viewer is closed. */
    public static void onClosed(Object viewModel) {
        try {
            if (model.get() == viewModel) model = new WeakReference<>(null);
            MAIN.post(Viewer::refresh);
        } catch (Throwable failure) {
            Logger.printException(() -> "Save Instants: viewer close failed", failure);
        }
    }

    // ---- Following the screen --------------------------------------------------------------------

    /** Starts following which activity is in front, so the button can sit on it. Called once. */
    static synchronized void watch(Application application) {
        if (watching) return;
        watching = true;
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                resumed = new WeakReference<>(activity);
                refresh();
            }

            @Override
            public void onActivityPaused(Activity activity) {
                if (resumed.get() == activity) resumed = new WeakReference<>(null);
                remove(activity);
            }

            @Override public void onActivityCreated(Activity activity, Bundle state) { }
            @Override public void onActivityStarted(Activity activity) { }
            @Override public void onActivityStopped(Activity activity) { }
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
            @Override public void onActivityDestroyed(Activity activity) { }
        });
    }

    private static boolean enabled() {
        return Utils.settingsReady() && Settings.SHOW_VIEWER_BUTTON.get();
    }

    /** Puts the button where it belongs right now: on the front activity while the viewer is up, nowhere else. */
    private static void refresh() {
        try {
            Activity activity = resumed.get();
            Object viewModel = model.get();
            if (activity == null || viewModel == null || !enabled() || !available()) {
                if (activity != null) remove(activity);
                return;
            }
            View button = ensureButton(activity);
            button.setVisibility(item(viewModel) != null ? View.VISIBLE : View.GONE);
            if (!polling) {
                polling = true;
                MAIN.postDelayed(POLL, POLL_MS);
            }
        } catch (Throwable failure) {
            Logger.printException(() -> "Save Instants: could not place the viewer button", failure);
        }
    }

    private static Object item(Object viewModel) {
        try {
            return currentItem(viewModel);
        } catch (Throwable failure) {
            return null;
        }
    }

    private static void remove(Activity activity) {
        try {
            View decor = activity.getWindow().peekDecorView();
            if (!(decor instanceof ViewGroup)) return;
            View button = decor.findViewWithTag(BUTTON_TAG);
            if (button != null && button.getParent() instanceof ViewGroup) {
                ((ViewGroup) button.getParent()).removeView(button);
            }
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("deprecation") // getSystemWindowInsetTop is the one that exists before Android 11.
    private static View ensureButton(Activity activity) {
        ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
        View button = decor.findViewWithTag(BUTTON_TAG);
        if (button == null) {
            ImageButton created = new ImageButton(activity);
            created.setTag(BUTTON_TAG);
            created.setImageDrawable(SettingsIcons.icon(activity, SettingsIcons.DOWNLOADS, Color.WHITE));
            created.setContentDescription(L10n.t(activity, "Download this Instant"));
            created.setScaleType(ImageButton.ScaleType.CENTER_INSIDE);
            int pad = Dim.dp(8);
            created.setPadding(pad, pad, pad, pad);
            GradientDrawable disc = new GradientDrawable();
            disc.setShape(GradientDrawable.OVAL);
            disc.setColor(0x33FFFFFF);
            created.setBackground(disc);
            created.setOnClickListener(v -> download(v.getContext()));
            decor.addView(created, new FrameLayout.LayoutParams(Dim.dp(SIZE_DP), Dim.dp(SIZE_DP),
                    Gravity.TOP | Gravity.END));
            button = created;
        }
        // The insets are not known until the window has been laid out, so the top is set on every look.
        WindowInsets insets = decor.getRootWindowInsets();
        int top = (insets != null ? insets.getSystemWindowInsetTop() : Dim.dp(24)) + Dim.dp(TOP_OFFSET_DP);
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) button.getLayoutParams();
        if (params.topMargin != top || params.getMarginEnd() != Dim.dp(END_OFFSET_DP)) {
            params.topMargin = top;
            params.setMarginEnd(Dim.dp(END_OFFSET_DP));
            button.setLayoutParams(params);
        }
        button.bringToFront();
        return button;
    }

    // ---- Saving ------------------------------------------------------------------------------------

    private static void download(Context context) {
        try {
            Object viewModel = model.get();
            Object item = viewModel == null ? null : item(viewModel);
            InstantsVault.Snapshot snapshot = InstantsVault.snapshot(mediaOf(item));
            if (snapshot == null) {
                Utils.showToastShort(L10n.t("Couldn't find this Instant's media"));
                return;
            }
            PostDetails details = PostDetails.of(snapshot.id, snapshot.username,
                    snapshot.takenAtMs == null ? null : new Date(snapshot.takenAtMs));
            if (snapshot.videoUrl != null) {
                MediaSave.saveVideo(context, Collections.singletonList(MediaSave.Rendition.of(snapshot.videoUrl)),
                        null, details);
            } else {
                MediaSave.savePhoto(context, Collections.singletonList(MediaSave.Rendition.of(snapshot.imageUrl)),
                        details);
            }
        } catch (Throwable failure) {
            Logger.printException(() -> "Save Instants: the viewer download failed", failure);
            Utils.showToastShort(L10n.t("Couldn't save this Instant"));
        }
    }

    /**
     * The Media an Instant item holds, found by its type in this build.
     */
    private static Object mediaOf(Object item) throws IllegalAccessException {
        if (item == null) return null;
        Class<?> type = item.getClass();
        if (type != itemClass) {
            Class<?> media = mediaClass();
            if (media == null) return null;
            Field found = null;
            for (Class<?> c = type; c != null && c != Object.class && found == null; c = c.getSuperclass()) {
                for (Field field : c.getDeclaredFields()) {
                    if (media.isAssignableFrom(field.getType())) {
                        field.setAccessible(true);
                        found = field;
                        break;
                    }
                }
            }
            mediaField = found;
            itemClass = type;
        }
        return mediaField == null ? null : mediaField.get(item);
    }
}
