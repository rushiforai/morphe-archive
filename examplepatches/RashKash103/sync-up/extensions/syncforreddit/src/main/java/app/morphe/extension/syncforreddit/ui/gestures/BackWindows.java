package app.morphe.extension.syncforreddit.ui.gestures;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Dialog;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.PathInterpolator;
import android.widget.PopupWindow;
import android.window.BackEvent;
import android.window.OnBackAnimationCallback;
import android.window.OnBackInvokedDispatcher;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * Predictive back for every window that is not a screen: Sync's sheets, the dropdowns the
 * Expressive style makes of them, dialogs, and popup menus.
 *
 * <p>Sync's Material and androidx predate predictive back, so none of these moves with the
 * gesture: a dialog's own callback simply cancels it when the finger lifts. The patch hands every
 * dialog and every popup window here as it is shown, and each is given a callback of its own, on
 * its own window's dispatcher, that draws the gesture and then does what back always did there:
 * {@link Dialog#onBackPressed}, which cancels only a dialog that may be cancelled, or
 * {@link PopupWindow#dismiss}.
 *
 * <ul>
 * <li>A sheet from the foot of the screen shrinks toward its foot as the finger moves, as
 *     Material's own sheets do, and slides off the bottom as it closes.</li>
 * <li>A sheet from the top of the screen, as Sync opens a menu from the toolbar, does the same
 *     upwards.</li>
 * <li>A dropdown the Expressive style draws in place of a sheet shrinks toward the button it came
 *     from and fades.</li>
 * <li>A dialog shrinks toward its middle and fades.</li>
 * <li>A popup menu shrinks toward where it opened from and fades.</li>
 * </ul>
 *
 * <p>Only from Android 14, where a gesture reports its progress; before that each window goes on
 * closing as it always did.
 *
 * @noinspection unused
 */
public final class BackWindows {
    private BackWindows() {}

    /** Overridden by the patch. */
    public static boolean isPatchIncluded() {
        return false;
    }

    private static final PathInterpolator EASE = new PathInterpolator(0.2f, 0f, 0f, 1f);
    /** The share of its way off that a sheet follows the finger, before letting go. */
    private static final float FOLLOW = 0.4f;
    private static final PathInterpolator STANDARD = new PathInterpolator(0.4f, 0f, 0.2f, 1f);
    private static final PathInterpolator LEAVE = new PathInterpolator(0.3f, 0f, 0.8f, 0.15f);

    /** Each window's callback, so a window shown again is given it again on top of its own. */
    private static final Map<Object, Object> given = new WeakHashMap<>();

    /** Called just after a dialog is shown, from every place the app shows one. */
    public static void dialogShown(@Nullable Dialog dialog) {
        Object from = showing == null ? null : showing.get();
        showing = null;
        if (dialog != null && from != null && builders.containsKey(from)) {
            cancelables.put(dialog, builders.get(from));
        }
        if (dialog == null || !isPatchIncluded()
                || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return;
        }
        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                KeyFirst.give(dialog);
                return;
            }
            ForDialog.give(dialog);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "back: could not give a dialog its gesture: " + ex);
        }
    }

    /** Called just after a popup window is shown, from every place the app shows one. */
    public static void popupShown(@Nullable PopupWindow popup) {
        if (popup == null || !isPatchIncluded()
                || Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            return;
        }
        try {
            ForPopup.give(popup);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "back: could not give a popup its gesture: " + ex);
        }
    }

    /** Which of the reader's choices covers each kind of window, all on until changed. */
    private static boolean drawn(int kind) {
        String key = kind == SHEET_BOTTOM || kind == SHEET_TOP ? "sync_up_predictive_back_sheets"
                : kind == DIALOG ? "sync_up_predictive_back_dialogs"
                : "sync_up_predictive_back_menus";
        return !"off".equals(app.morphe.extension.syncforreddit.settings.SyncUpSettings.word(key, "on"));
    }

    /** What a gesture moves, and how. */
    private static final int SHEET_BOTTOM = 0;
    private static final int SHEET_TOP = 1;
    private static final int DROPDOWN = 2;
    private static final int DIALOG = 3;
    private static final int POPUP = 4;

    /**
     * The drawing of one gesture over one view: scaled about a pivot and faded with the progress,
     * then carried off or put back. Kept apart from the callbacks so a dialog and a popup draw
     * alike.
     */
    @RequiresApi(api = Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    private abstract static class Gesture implements OnBackAnimationCallback {
        @Nullable private View moving;
        private int kind;
        private float progress;
        private boolean busy;
        @Nullable private ValueAnimator running;
        private float[] was;

        /** The view to move and how, asked as each gesture starts, since a window changes. */
        abstract View target();


        abstract int kindOf(View target);

        /** What back did here before: cancel the dialog, dismiss the popup. */
        abstract void goBack();

        /**
         * Whether the window answers back itself and stays, asked as the gesture completes and
         * before anything is drawn going: a dialog of Sync's that listens for the back key.
         */
        boolean handledByItself() {
            return false;
        }

        /** Whether the window is still up after going back, as one that may not be cancelled is. */
        abstract boolean stillUp();

        /** The window's own animation, taken off as this one carries the window away. */
        abstract void noWindowAnimation();

        /**
         * Whether the window may be drawn going: only one that back would really close. A
         * dialog that cannot be cancelled is left still, and above all one covering the screen,
         * which is what the PIN lock is: shrinking it showed the app behind the lock.
         */
        boolean mayMove() {
            return true;
        }

        /** Noted as a gesture starts: how dark the window dims what is behind it. */
        void noteDim() {}

        /** Dims what is behind the window to this share of what it was. */
        void dim(float share) {}

        @Override
        public void onBackStarted(@NonNull BackEvent event) {
            if (busy) return;
            // Told twice of one gesture, now and then: taking the view's state again part way
            // through would keep the half-moved view as where it rests.
            if (moving != null && running == null && progress > 0f) return;
            stop();
            moving = mayMove() ? target() : null;
            // Not drawn where the reader has turned this kind of window's gesture off: back
            // then closes it as the window always closed.
            if (moving != null && !drawn(kindOf(moving))) moving = null;
            if (moving == null) return;
            kind = kindOf(moving);
            was = new float[] {moving.getScaleX(), moving.getScaleY(), moving.getAlpha(),
                    moving.getTranslationX(), moving.getTranslationY(), moving.getPivotX(),
                    moving.getPivotY()};
            pivot(moving);
            noteDim();
            progress = 0f;
            int[] onScreen = new int[2];
            moving.getLocationInWindow(onScreen);
            sheetTop = onScreen[1];
        }

        private void pivot(View view) {
            float w = view.getWidth();
            float h = view.getHeight();
            switch (kind) {
                case SHEET_BOTTOM:
                    view.setPivotX(w / 2f);
                    view.setPivotY(h);
                    break;
                case SHEET_TOP:
                    view.setPivotX(w / 2f);
                    view.setPivotY(0f);
                    break;
                case DROPDOWN:
                case POPUP:
                    // Toward where it opened from: its top, at the side nearer the screen's edge.
                    int[] at = new int[2];
                    view.getLocationOnScreen(at);
                    int screen = view.getResources().getDisplayMetrics().widthPixels;
                    view.setPivotX(at[0] + w / 2f > screen / 2f ? w : 0f);
                    view.setPivotY(0f);
                    break;
                default:
                    view.setPivotX(w / 2f);
                    view.setPivotY(h / 2f);
            }
        }

        @Override
        public void onBackProgressed(@NonNull BackEvent event) {
            if (busy || moving == null) return;
            draw(event.getProgress());
        }

        /** The gesture at a point between nothing and all the way. */
        private void draw(float at) {
            View view = moving;
            if (view == null) return;
            progress = at;
            float scale;
            float alpha;
            switch (kind) {
                case SHEET_BOTTOM:
                case SHEET_TOP:
                    // A sheet goes back the way it came: drawn down (or up, for one dropped from
                    // the top) with the finger, at full size, rather than shrinking.
                    view.setTranslationY(was[4] + travel() * FOLLOW * at);
                    dim(1f - 0.4f * at);
                    return;
                case DROPDOWN:
                case POPUP:
                    scale = 1f - 0.12f * at;
                    alpha = 1f - 0.25f * at;
                    break;
                default:
                    scale = 1f - 0.1f * at;
                    alpha = 1f - 0.15f * at;
            }
            view.setScaleX(was[0] * scale);
            view.setScaleY(was[1] * scale);
            view.setAlpha(was[2] * alpha);
            dim(1f - 0.4f * at);
        }

        @Override
        public void onBackCancelled() {
            if (busy || moving == null) return;
            animate(progress, 0f, 220, EASE, at -> draw(at), this::putBack);
        }

        @Override
        public void onBackInvoked() {
            if (busy) return;
            View view = moving;
            if (handledByItself()) {
                // Answered and still up, as the comment editor is when it asks about a draft:
                // drawn back where it was rather than carried off.
                if (view != null) animate(progress, 0f, 220, EASE, at -> draw(at), this::putBack);
                return;
            }
            if (view == null) {
                goBack();
                return;
            }
            busy = true;
            float from = progress;
            if (kind == SHEET_BOTTOM || kind == SHEET_TOP) {
                // On from where the finger left it, the rest of the way off its edge.
                float startY = view.getTranslationY();
                float distance = travel() - (startY - was[4]);
                float dimFrom = 1f - 0.4f * from;
                animate(0f, 1f, 220, LEAVE, at -> {
                    view.setTranslationY(startY + distance * at);
                    dim(dimFrom * (1f - at));
                }, this::finish);
                return;
            }
            // Shrunk on and faded out from exactly where the gesture left it: worked out from
            // the gesture's progress instead, the close started a different size and half as
            // opaque in one frame, which read as the menu jumping and then vanishing.
            float scaleFrom = view.getScaleX() / was[0];
            float alphaFrom = was[2] == 0f ? 1f : view.getAlpha() / was[2];
            float scaleTo = scaleFrom * 0.9f;
            float dimFrom = 1f - 0.4f * from;
            // Material's standard curve, slow at both ends: a decelerating one put most of the
            // change in the first frame, so on a busy screen whose first frame came 30ms late the
            // menu lost two thirds of its opacity at once, and an accelerating one put it in the
            // last, so the window went while the menu was still a third opaque.
            animate(0f, 1f, 220, STANDARD, at -> {
                float scale = scaleFrom + (scaleTo - scaleFrom) * at;
                view.setScaleX(was[0] * scale);
                view.setScaleY(was[1] * scale);
                view.setAlpha(was[2] * alphaFrom * (1f - at));
                dim(dimFrom * (1f - at));
            }, this::finish);
        }

        /** Goes back as the window always did, and puts the window back where it stayed up. */
        private void finish() {
            noWindowAnimation();
            goBack();
            View view = moving;
            if (view != null) {
                settleWhenGone(view, 0);
            } else {
                busy = false;
            }
        }

        /**
         * Waits for the window to go before deciding back left it up. A sheet's window stays up
         * while Material plays its own hide, so asking a frame later found it still showing and
         * drew the sheet back into place, after it had slid off the screen.
         */
        private void settleWhenGone(View view, int tries) {
            view.postDelayed(() -> {
                if (stillUp() && tries < 14) {
                    settleWhenGone(view, tries + 1);
                    return;
                }
                busy = false;
                if (stillUp()) {
                    // Not cancelled: drawn back where it was.
                    animate(1f, 0f, 200, EASE, at -> {
                        View v = moving;
                        if (v == null) return;
                        v.setTranslationX(was[3]);
                        v.setTranslationY(was[4]);
                        draw(at);
                    }, this::putBack);
                } else {
                    moving = null;
                }
            }, 50);
        }

        /**
         * How far a sheet slides to leave: past the edge it came from, worked out from where it
         * was on the screen as the gesture began. Worked out from its place in its parent, a
         * sheet dropped from the toolbar went only half way down the screen before its window
         * was taken away, and was seen to vanish there.
         */
        private float travel() {
            View view = moving;
            if (view == null) return 0f;
            float top = sheetTop;
            if (kind == SHEET_TOP) return -(top + view.getHeight() + 64);
            return view.getRootView().getHeight() - top + 64;
        }

        /** Where the moving sheet's top was in its window as the gesture began. */
        private float sheetTop;

        private void putBack() {
            View view = moving;
            if (view == null || was == null) return;
            view.setScaleX(was[0]);
            view.setScaleY(was[1]);
            view.setAlpha(was[2]);
            view.setTranslationX(was[3]);
            view.setTranslationY(was[4]);
            view.setPivotX(was[5]);
            view.setPivotY(was[6]);
            dim(1f);
            progress = 0f;
        }

        private interface Step {
            void at(float at);
        }

        private void animate(float from, float to, long duration, PathInterpolator curve, Step step,
                @Nullable Runnable then) {
            stop();
            ValueAnimator animator = ValueAnimator.ofFloat(from, to);
            animator.setDuration(duration);
            animator.setInterpolator(curve);
            animator.addUpdateListener(a -> step.at((float) a.getAnimatedValue()));
            animator.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    if (running == animation) running = null;
                    if (then != null) then.run();
                }
            });
            running = animator;
            animator.start();
        }

        private void stop() {
            ValueAnimator animator = running;
            running = null;
            if (animator != null) {
                animator.removeAllListeners();
                animator.cancel();
            }
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    private static final class ForDialog extends Gesture {
        private final java.lang.ref.WeakReference<Dialog> dialog;

        private ForDialog(Dialog dialog) {
            this.dialog = new java.lang.ref.WeakReference<>(dialog);
        }

        /**
         * Registers on the dialog's own dispatcher, again on every showing: a dialog registers
         * its own callback as it is shown, and the newest is the one asked.
         */
        static void give(Dialog dialog) {
            Object old = given.get(dialog);
            OnBackInvokedDispatcher dispatcher = dialog.getOnBackInvokedDispatcher();
            if (old instanceof ForDialog) {
                dispatcher.unregisterOnBackInvokedCallback((ForDialog) old);
            }
            ForDialog callback = old instanceof ForDialog ? (ForDialog) old : new ForDialog(dialog);
            dispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                    callback);
            given.put(dialog, callback);
        }

        @Override
        View target() {
            Dialog shown = dialog.get();
            Window window = shown == null ? null : shown.getWindow();
            if (window == null) return null;
            View decor = window.getDecorView();
            // A dropdown the Expressive style draws over a sheet: the menu itself.
            View pane = decor.findViewWithTag("sync-up-toolbar-menu");
            if (pane != null && pane.isShown()) return pane;
            // A sheet of this bundle's own, drawn as Material's.
            View ours = decor.findViewWithTag("sync-up-sheet");
            if (ours != null && ours.isShown()) return ours;
            View sheet = byName(decor, "design_bottom_sheet");
            if (sheet != null && sheet.isShown()) return sheet;
            // Anything else: what the dialog draws, inside the window's own frame.
            View content = decor.findViewById(android.R.id.content);
            if (content instanceof ViewGroup && ((ViewGroup) content).getChildCount() == 1) {
                return ((ViewGroup) content).getChildAt(0);
            }
            return content != null ? content : decor;
        }

        @Override
        int kindOf(View target) {
            if ("sync-up-toolbar-menu".equals(target.getTag())) return DROPDOWN;
            if ("sync-up-sheet".equals(target.getTag())) return SHEET_BOTTOM;
            if (target.getId() != View.NO_ID && "design_bottom_sheet".equals(nameOf(target))) {
                // Sync opens a menu from the toolbar as a sheet pinned to the top of the screen.
                // Told by where it is on the screen rather than in its parent: with Glass's
                // sheets along the bottom the window runs under the status bar, and a sheet
                // dropped from the toolbar sits that far down in its parent.
                View root = target.getRootView();
                int[] at = new int[2];
                target.getLocationInWindow(at);
                return at[1] + target.getHeight() / 2 < root.getHeight() / 2
                        ? SHEET_TOP : SHEET_BOTTOM;
            }
            return DIALOG;
        }

        @Override
        void goBack() {
            Dialog shown = dialog.get();
            // The key was handed over as the gesture completed, and nothing took it.
            if (shown != null) shown.onBackPressed();
        }

        @Override
        boolean handledByItself() {
            Dialog shown = dialog.get();
            return shown != null && keyTaken(shown) && shown.isShowing();
        }

        @Override
        boolean mayMove() {
            Dialog shown = dialog.get();
            if (shown == null || shown.getWindow() == null) return false;
            android.view.WindowManager.LayoutParams at = shown.getWindow().getAttributes();
            View decor = shown.getWindow().getDecorView();
            // Covering the screen: never drawn going, whatever it says about cancelling.
            if (at.width == ViewGroup.LayoutParams.MATCH_PARENT
                    && at.height == ViewGroup.LayoutParams.MATCH_PARENT
                    && decor.findViewById(ResourcesId.sheet(decor)) == null) {
                return false;
            }
            return cancelable(shown);
        }

        @Override
        boolean stillUp() {
            Dialog shown = dialog.get();
            return shown != null && shown.isShowing();
        }

        private float dimWas = -1f;

        @Override
        void noteDim() {
            Dialog shown = dialog.get();
            Window window = shown == null ? null : shown.getWindow();
            if (window == null) return;
            android.view.WindowManager.LayoutParams params = window.getAttributes();
            boolean dims = (params.flags & android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND) != 0;
            dimWas = dims ? params.dimAmount : -1f;
        }

        @Override
        void dim(float share) {
            if (dimWas < 0f) return;
            Dialog shown = dialog.get();
            Window window = shown == null ? null : shown.getWindow();
            if (window != null) window.setDimAmount(dimWas * Math.max(0f, Math.min(1f, share)));
        }

        @Override
        void noWindowAnimation() {
            Dialog shown = dialog.get();
            if (shown != null && shown.getWindow() != null) {
                shown.getWindow().setWindowAnimations(0);
            }
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    private static final class ForPopup extends Gesture {
        private final java.lang.ref.WeakReference<PopupWindow> popup;

        private ForPopup(PopupWindow popup) {
            this.popup = new java.lang.ref.WeakReference<>(popup);
        }

        /**
         * Registers on the popup's own window once it is attached, which is only after being
         * shown, so it is asked a frame later.
         */
        static void give(PopupWindow popup) {
            View content = popup.getContentView();
            if (content == null) return;
            // A back gesture's first touch reaches the app before Android claims the gesture, and
            // a popup closes on any touch outside it: so one landing in the edges the system
            // keeps for back is let pass, and the gesture can draw the popup leaving.
            popup.setTouchInterceptor((touched, event) -> {
                int action = event.getActionMasked();
                if (action != android.view.MotionEvent.ACTION_DOWN
                        && action != android.view.MotionEvent.ACTION_OUTSIDE) {
                    return false;
                }
                // A popup's own window is not told the gesture's edges, so the screen's are
                // read, or the width Android's back gesture takes where none is said.
                float edge = 24 * touched.getResources().getDisplayMetrics().density;
                android.view.WindowInsets insets = anchorInsets(content);
                if (insets != null) {
                    android.graphics.Insets edges = insets.getSystemGestureInsets();
                    if (edges.left == 0 && edges.right == 0) return false;
                    edge = Math.max(edges.left, edges.right);
                }
                float x = event.getRawX();
                int width = touched.getResources().getDisplayMetrics().widthPixels;
                return x <= edge || x >= width - edge;
            });
            content.post(() -> {
                try {
                    if (!popup.isShowing()) return;
                    OnBackInvokedDispatcher dispatcher = content.findOnBackInvokedDispatcher();
                    if (dispatcher == null) return;
                    Object old = given.get(popup);
                    if (old instanceof ForPopup) {
                        dispatcher.unregisterOnBackInvokedCallback((ForPopup) old);
                    }
                    ForPopup callback = old instanceof ForPopup ? (ForPopup) old
                            : new ForPopup(popup);
                    dispatcher.registerOnBackInvokedCallback(
                            OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback);
                    given.put(popup, callback);
                } catch (Throwable ex) {
                    Logger.printInfo(() -> "back: could not give a popup its gesture: " + ex);
                }
            });
        }

        @Override
        View target() {
            PopupWindow shown = popup.get();
            View content = shown == null ? null : shown.getContentView();
            return content == null ? null : content.getRootView();
        }

        @Override
        int kindOf(View target) {
            return POPUP;
        }

        @Override
        void goBack() {
            PopupWindow shown = popup.get();
            if (shown != null) shown.dismiss();
        }

        @Override
        boolean stillUp() {
            PopupWindow shown = popup.get();
            return shown != null && shown.isShowing();
        }

        @Override
        void noWindowAnimation() {
            PopupWindow shown = popup.get();
            if (shown != null) shown.setAnimationStyle(0);
        }
    }

    /** The insets of the screen a popup was opened over, which says where the edges are. */
    @Nullable
    private static android.view.WindowInsets anchorInsets(View content) {
        android.content.Context context = content.getContext();
        while (context instanceof android.content.ContextWrapper
                && !(context instanceof android.app.Activity)) {
            context = ((android.content.ContextWrapper) context).getBaseContext();
        }
        if (!(context instanceof android.app.Activity)) return null;
        Window window = ((android.app.Activity) context).getWindow();
        return window == null ? null : window.getDecorView().getRootWindowInsets();
    }

    /**
     * Hands a dialog the back key, down then up, as Android did before predictive back.
     *
     * <p>With predictive back on, Android sends no back key to a window at all, so a dialog
     * listening for one never hears it. Sync's comment editor does exactly that to ask about a
     * typed draft before it closes, and without the key a back threw the draft away unasked;
     * the Explore sheet clears its search the same way before it closes. A dialog with no such
     * listener answers nothing here, since Android's own handling of the key does nothing once
     * predictive back is on, and is then closed as back always closed it.
     *
     * @return Whether something took the key.
     */
    static boolean keyTaken(Dialog dialog) {
        try {
            long now = android.os.SystemClock.uptimeMillis();
            android.view.KeyEvent down = new android.view.KeyEvent(now, now,
                    android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_BACK, 0);
            android.view.KeyEvent up = new android.view.KeyEvent(now, now,
                    android.view.KeyEvent.ACTION_UP, android.view.KeyEvent.KEYCODE_BACK, 0);
            dialog.dispatchKeyEvent(down);
            return dialog.dispatchKeyEvent(up);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "back: could not hand a dialog its back key: " + ex);
            return false;
        }
    }

    /** Android 13: no gesture to draw, but the dialog is still handed its back key first. */
    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    private static final class KeyFirst implements android.window.OnBackInvokedCallback {
        private final java.lang.ref.WeakReference<Dialog> dialog;

        private KeyFirst(Dialog dialog) {
            this.dialog = new java.lang.ref.WeakReference<>(dialog);
        }

        static void give(Dialog dialog) {
            Object old = given.get(dialog);
            OnBackInvokedDispatcher dispatcher = dialog.getOnBackInvokedDispatcher();
            if (old instanceof KeyFirst) {
                dispatcher.unregisterOnBackInvokedCallback((KeyFirst) old);
            }
            KeyFirst callback = old instanceof KeyFirst ? (KeyFirst) old : new KeyFirst(dialog);
            dispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                    callback);
            given.put(dialog, callback);
        }

        @Override
        public void onBackInvoked() {
            Dialog shown = dialog.get();
            if (shown == null) return;
            if (!keyTaken(shown)) shown.onBackPressed();
        }
    }

    /**
     * Whether back would close the dialog. Android 17 refuses the dialog's own field, so the
     * patch notes it wherever the app says it: on the dialog, or on a builder whose dialog then
     * comes out of show(). Unsaid, a dialog can be cancelled, which is Android's own default.
     */
    private static boolean cancelable(Dialog dialog) {
        Boolean said = cancelables.get(dialog);
        return said == null || said;
    }

    private static final Map<Dialog, Boolean> cancelables = new WeakHashMap<>();
    private static final Map<Object, Boolean> builders = new WeakHashMap<>();
    @Nullable private static java.lang.ref.WeakReference<Object> showing;

    /** Called after every setCancelable the app makes on a dialog. */
    public static void noteCancelable(@Nullable Dialog dialog, boolean cancelable) {
        if (dialog != null) cancelables.put(dialog, cancelable);
    }

    /** Called after every setCancelable the app makes on a builder. */
    public static void noteBuilder(@Nullable Object builder, boolean cancelable) {
        if (builder != null) builders.put(builder, cancelable);
    }

    /** Called just before a builder shows its dialog, which then reaches dialogShown. */
    public static void showingFrom(@Nullable Object builder) {
        showing = builder == null ? null : new java.lang.ref.WeakReference<>(builder);
    }

    /** The id of Material's sheet, looked up once. */
    private static final class ResourcesId {
        private static int sheet;

        static int sheet(View view) {
            if (sheet == 0) {
                sheet = view.getResources().getIdentifier("design_bottom_sheet", "id",
                        view.getContext().getPackageName());
            }
            return sheet == 0 ? View.NO_ID : sheet;
        }
    }

    @Nullable
    private static View byName(View root, String name) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    @Nullable
    private static String nameOf(View view) {
        try {
            return view.getResources().getResourceEntryName(view.getId());
        } catch (Throwable ex) {
            return null;
        }
    }
}
