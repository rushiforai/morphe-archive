package app.template.extension;

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.WeakHashMap;

/**
 * Minimal, reversible Full Player surface styling for Samsung Music 16.2.46.0.
 *
 * The extension does not move, resize, re-chain, recolour or replace any native
 * playback button. It draws one compact glass capsule behind the existing
 * transport buttons and gives the song title a medium typeface. Native click
 * listeners, touch targets, playback callbacks and seek handling are untouched.
 */
@SuppressWarnings({"unused", "WeakerAccess"})
public final class FullPlayerLayoutRefinementExtension {
    private static final String TAG = "FullPlayerLayout";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static final int FULL_PLAYER_CONTENT_ROOT_ID = 0x7f0b01b7;
    private static final int TITLE_ID = 0x7f0b062d;
    private static final int SEEK_BAR_ID = 0x7f0b04f2;
    private static final int SHUFFLE_ID = 0x7f0b055b;
    private static final int PREVIOUS_ID = 0x7f0b0470;
    private static final int PLAY_PAUSE_ID = 0x7f0b045e;
    private static final int NEXT_ID = 0x7f0b0409;
    private static final int REPEAT_ID = 0x7f0b04b0;

    private static final WeakHashMap<ViewGroup, PlayerState> STATES = new WeakHashMap<>();
    private static PlayerState activeState;
    private static volatile long attachGeneration;

    private FullPlayerLayoutRefinementExtension() {
    }

    private static final class PlayerState {
        final WeakReference<ViewGroup> root;
        final WeakReference<Object> controller;
        final ArrayList<Runnable> pending = new ArrayList<>();

        WeakReference<TextView> title = new WeakReference<>(null);
        android.graphics.Typeface originalTitleTypeface;
        boolean titleTypefaceCaptured;

        ViewGroup transportParent;
        Drawable originalTransportBackground;
        Drawable appliedTransportBackground;
        float originalTransportElevation;
        boolean transportBackgroundCaptured;
        int originalTransportPaddingStart;
        int originalTransportPaddingTop;
        int originalTransportPaddingEnd;
        int originalTransportPaddingBottom;
        boolean transportPaddingCaptured;

        View.OnLayoutChangeListener rootLayoutListener;
        boolean active = true;

        PlayerState(ViewGroup root, Object controller) {
            this.root = new WeakReference<>(root);
            this.controller = new WeakReference<>(controller);
        }
    }

    /** Called at the beginning of Samsung's Full Player scene setup. */
    public static void attachAfter(Object controller, ViewGroup sceneHost) {
        if (controller == null || sceneHost == null) return;
        final long generation = ++attachGeneration;
        MAIN.post(() -> resolveAndAttach(controller, sceneHost, generation, 0));
    }

    private static void resolveAndAttach(
        Object controller, ViewGroup sceneHost, long generation, int attempt
    ) {
        if (generation != attachGeneration) return;
        View candidate = sceneHost.getId() == FULL_PLAYER_CONTENT_ROOT_ID
            ? sceneHost
            : sceneHost.findViewById(FULL_PLAYER_CONTENT_ROOT_ID);
        if (candidate instanceof ViewGroup) {
            ViewGroup playerRoot = (ViewGroup) candidate;
            int sceneHeight = sceneHost.getHeight();
            boolean expanded = sceneHeight > 0 && playerRoot.getHeight() >= sceneHeight * 0.60f;
            if (expanded) {
                attachOnMain(controller, playerRoot);
                return;
            }
        }
        if (attempt < 24) {
            MAIN.postDelayed(
                () -> resolveAndAttach(controller, sceneHost, generation, attempt + 1), 120L
            );
        } else {
            Log.w(TAG, "Could not resolve controller_root; skipping Full Player styling "
                + "instead of touching duplicate Mini Player views");
        }
    }

    private static void attachOnMain(Object controller, ViewGroup root) {
        if (Looper.myLooper() != Looper.getMainLooper()) return;

        PlayerState state = STATES.get(root);
        if (state != null && state.controller.get() != controller) {
            clearState(state);
            state = null;
        }

        if (activeState != null && activeState != state) {
            ViewGroup previousRoot = activeState.root.get();
            if (previousRoot != root) clearState(activeState);
        }

        if (state == null) {
            state = new PlayerState(root, controller);
            STATES.put(root, state);
        }
        activeState = state;

        if (state.rootLayoutListener == null) {
            PlayerState attachedState = state;
            state.rootLayoutListener = (view, left, top, right, bottom,
                oldLeft, oldTop, oldRight, oldBottom) ->
                scheduleRefresh(attachedState, 90L);
            root.addOnLayoutChangeListener(state.rootLayoutListener);
        }

        applyRefinement(state);
        scheduleRefresh(state, 220L);
        scheduleRefresh(state, 620L);
        scheduleRefresh(state, 1100L);
    }

    /** Called before Samsung processes metadata for a new track. */
    public static void onTrackChanged(Object controller) {
        MAIN.post(() -> {
            PlayerState state = activeState;
            if (state == null || !state.active || state.controller.get() != controller) return;
            scheduleRefresh(state, 260L);
            scheduleRefresh(state, 720L);
            scheduleRefresh(state, 1250L);
        });
    }

    private static void scheduleRefresh(PlayerState state, long delayMs) {
        Runnable task = new Runnable() {
            @Override
            public void run() {
                state.pending.remove(this);
                if (!state.active || activeState != state) return;
                applyRefinement(state);
            }
        };
        state.pending.add(task);
        MAIN.postDelayed(task, delayMs);
    }

    private static void applyRefinement(PlayerState state) {
        ViewGroup root = state.root.get();
        if (root == null || !state.active) return;

        styleTitle(state, root);
        applyTransportCapsule(state, root);
    }

    private static void styleTitle(PlayerState state, ViewGroup root) {
        View titleView = root.findViewById(TITLE_ID);
        if (!(titleView instanceof TextView)) return;

        TextView title = (TextView) titleView;
        if (!state.titleTypefaceCaptured || state.title.get() != title) {
            state.title = new WeakReference<>(title);
            state.originalTitleTypeface = title.getTypeface();
            state.titleTypefaceCaptured = true;
        }

        title.setTypeface(android.graphics.Typeface.create(
            "sans-serif-medium", android.graphics.Typeface.NORMAL
        ));
    }

    /**
     * Finds the lowest common container of the five native transport controls.
     * The capsule is applied to that container with measured insets, so it only
     * occupies the transport row even when Samsung shares a parent with queue,
     * lyrics, repeat details or secondary actions.
     */
    private static void applyTransportCapsule(PlayerState state, ViewGroup root) {
        View[] buttons = new View[] {
            root.findViewById(SHUFFLE_ID),
            root.findViewById(PREVIOUS_ID),
            root.findViewById(PLAY_PAUSE_ID),
            root.findViewById(NEXT_ID),
            root.findViewById(REPEAT_ID)
        };

        ViewGroup common = findCommonContainer(buttons, root);
        if (common == null || common.getWidth() <= 0 || common.getHeight() <= 0) return;

        int[] parentPosition = new int[2];
        common.getLocationInWindow(parentPosition);

        int rowLeft = Integer.MAX_VALUE;
        int rowTop = Integer.MAX_VALUE;
        int rowRight = Integer.MIN_VALUE;
        int rowBottom = Integer.MIN_VALUE;
        int visibleCount = 0;

        for (View button : buttons) {
            if (button == null || button.getVisibility() != View.VISIBLE
                || button.getWidth() <= 0 || button.getHeight() <= 0) {
                continue;
            }

            int[] buttonPosition = new int[2];
            button.getLocationInWindow(buttonPosition);
            int left = buttonPosition[0] - parentPosition[0];
            int top = buttonPosition[1] - parentPosition[1];
            rowLeft = Math.min(rowLeft, left);
            rowTop = Math.min(rowTop, top);
            rowRight = Math.max(rowRight, left + button.getWidth());
            rowBottom = Math.max(rowBottom, top + button.getHeight());
            visibleCount++;
        }

        // Do not guess if the native row is not fully measured yet. Later
        // layout callbacks and scheduled retries will apply the capsule.
        if (visibleCount < 4 || rowRight <= rowLeft || rowBottom <= rowTop) return;

        if (state.transportParent != common) {
            restoreTransportSurface(state);
            state.transportParent = common;
            state.originalTransportBackground = common.getBackground();
            state.originalTransportElevation = common.getElevation();
            state.originalTransportPaddingStart = common.getPaddingStart();
            state.originalTransportPaddingTop = common.getPaddingTop();
            state.originalTransportPaddingEnd = common.getPaddingEnd();
            state.originalTransportPaddingBottom = common.getPaddingBottom();
            state.transportBackgroundCaptured = true;
            state.transportPaddingCaptured = true;
        } else if (common.getBackground() != state.appliedTransportBackground) {
            // Another Samsung / player extension may have installed the Aurora
            // backdrop after this patch's first pass. Adopt that as the new base.
            state.originalTransportBackground = common.getBackground();
            state.originalTransportElevation = common.getElevation();
        }

        int horizontalPadding = dp(common, 9);
        int verticalPadding = dp(common, 4);
        int insetLeft = Math.max(0, rowLeft - horizontalPadding);
        int insetTop = Math.max(0, rowTop - verticalPadding);
        int insetRight = Math.max(
            0, common.getWidth() - rowRight - horizontalPadding
        );
        int insetBottom = Math.max(
            0, common.getHeight() - rowBottom - verticalPadding
        );

        int capsuleHeight = rowBottom - rowTop + verticalPadding * 2;
        float radius = Math.min(capsuleHeight * 0.5f, dp(common, 30));

        GradientDrawable capsule = new GradientDrawable();
        capsule.setShape(GradientDrawable.RECTANGLE);
        capsule.setColor(Color.argb(30, 238, 244, 255));
        capsule.setCornerRadius(radius);
        capsule.setStroke(dp(common, 1), Color.argb(46, 255, 255, 255));

        // Replace the large OEM rectangle only inside this measured row area.
        // The parent is restored exactly when the Full Player scene detaches.
        Drawable pill = new InsetDrawable(
            capsule, insetLeft, insetTop, insetRight, insetBottom
        );
        Drawable original = state.originalTransportBackground;
        if (common == root && original != null) {
            // The native controls live directly under the Full Player root
            // (their XML include is a merge). Keep the artwork backdrop below
            // the measured pill instead of replacing that full-screen layer.
            state.appliedTransportBackground = new android.graphics.drawable.LayerDrawable(
                new Drawable[] { original, pill }
            );
        } else {
            state.appliedTransportBackground = pill;
        }
        common.setBackground(state.appliedTransportBackground);
        // InsetDrawable reports the space around the pill as drawable padding.
        // Never allow that decorative inset to become the View's content padding:
        // it was shrinking the entire Full Player root on each scene re-entry.
        restoreTransportPadding(state);
        common.setElevation(state.originalTransportElevation);
    }

    private static ViewGroup findCommonContainer(View[] buttons, ViewGroup root) {
        View first = null;
        for (View button : buttons) {
            if (button != null && button.getVisibility() == View.VISIBLE
                && button.getParent() instanceof View) {
                first = button;
                break;
            }
        }
        if (first == null) return null;

        View current = first.getParent() instanceof View
            ? (View) first.getParent()
            : null;
        while (current instanceof ViewGroup) {
            boolean containsAll = true;
            int found = 0;
            for (View button : buttons) {
                if (button == null || button.getVisibility() != View.VISIBLE) continue;
                found++;
                if (!isDescendantOf(button, current)) {
                    containsAll = false;
                    break;
                }
            }
            if (containsAll && found >= 4) return (ViewGroup) current;
            if (current == root || !(current.getParent() instanceof View)) break;
            current = (View) current.getParent();
        }
        return null;
    }

    private static boolean isDescendantOf(View child, View ancestor) {
        View current = child;
        while (current != null) {
            if (current == ancestor) return true;
            if (!(current.getParent() instanceof View)) return false;
            current = (View) current.getParent();
        }
        return false;
    }

    private static void restoreTransportPadding(PlayerState state) {
        ViewGroup parent = state.transportParent;
        if (parent == null || !state.transportPaddingCaptured) return;
        parent.setPaddingRelative(
            state.originalTransportPaddingStart,
            state.originalTransportPaddingTop,
            state.originalTransportPaddingEnd,
            state.originalTransportPaddingBottom
        );
    }

    private static void restoreTransportSurface(PlayerState state) {
        if (state.transportParent != null && state.transportBackgroundCaptured) {
            // Do not overwrite a newer background installed by the independent
            // Now Playing teardown. Restore only if our layer is still present.
            if (state.transportParent.getBackground() == state.appliedTransportBackground) {
                state.transportParent.setBackground(state.originalTransportBackground);
                state.transportParent.setElevation(state.originalTransportElevation);
            }
            // Restore layout geometry even when another extension has already
            // replaced the background drawable. This prevents inset accumulation.
            restoreTransportPadding(state);
        }
        state.transportParent = null;
        state.originalTransportBackground = null;
        state.appliedTransportBackground = null;
        state.originalTransportElevation = 0.0f;
        state.transportBackgroundCaptured = false;
        state.originalTransportPaddingStart = 0;
        state.originalTransportPaddingTop = 0;
        state.originalTransportPaddingEnd = 0;
        state.originalTransportPaddingBottom = 0;
        state.transportPaddingCaptured = false;
    }

    /** Restore all extension-owned surfaces before Samsung detaches the scene. */
    public static void detach(Object controller, ViewGroup sceneHost) {
        if (controller == null || sceneHost == null) return;
        final long generation = ++attachGeneration;
        MAIN.post(() -> {
            if (generation != attachGeneration) return;
            View candidate = sceneHost.getId() == FULL_PLAYER_CONTENT_ROOT_ID
                ? sceneHost
                : sceneHost.findViewById(FULL_PLAYER_CONTENT_ROOT_ID);
            PlayerState state = candidate instanceof ViewGroup
                ? STATES.get((ViewGroup) candidate)
                : null;
            if (state == null) {
                for (PlayerState value : new ArrayList<>(STATES.values())) {
                    if (value != null && value.controller.get() == controller) {
                        state = value;
                        break;
                    }
                }
            }
            if (state != null && state.controller.get() == controller) clearState(state);
        });
    }

    /** Final disposal boundary for the Full Player controller. */
    public static void release(Object controller) {
        if (controller == null) return;
        final long generation = ++attachGeneration;
        MAIN.post(() -> {
            if (generation != attachGeneration) return;
            PlayerState state = activeState;
            if (state != null && state.controller.get() == controller) clearState(state);
        });
    }

    private static void clearState(PlayerState state) {
        if (state == null || !state.active) return;
        state.active = false;
        for (Runnable pending : new ArrayList<>(state.pending)) MAIN.removeCallbacks(pending);
        state.pending.clear();

        TextView title = state.title.get();
        if (title != null && state.titleTypefaceCaptured) {
            title.setTypeface(state.originalTitleTypeface);
        }

        ViewGroup root = state.root.get();
        if (root != null) {
            if (state.rootLayoutListener != null) {
                root.removeOnLayoutChangeListener(state.rootLayoutListener);
            }
            STATES.remove(root);
        }

        restoreTransportSurface(state);
        if (activeState == state) activeState = null;
        Log.i(TAG, "Full Player visual surface restored");
    }

    private static int dp(View view, int value) {
        return Math.round(value * view.getResources().getDisplayMetrics().density);
    }
}
