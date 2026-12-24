package app.laftel.extension.player;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.List;

import app.laftel.extension.shared.AppFeatures;
import app.laftel.extension.shared.SwitchDrawable;
import app.laftel.extension.shared.Utils;

/**
 * Views of the Playback bookmarks patch inside {@link PlayerOverlay}: the switch of the floating
 * button on the full screen player's top row, and the bookmark list below the episode list of the
 * portrait player page. Also the "seek and open the moment editor" action of a list item.
 */
final class BookmarkViews {

    static final String SWITCH_LABEL = "북마크";

    private BookmarkViews() {
    }

    // ---- top row switch ----

    /** "북마크" with a small switch: shows or hides the floating bookmark button. */
    static View topSwitch(Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        TextView view = MenuButtons.button(context);
        view.setText(SWITCH_LABEL);
        SwitchDrawable track = new SwitchDrawable(density);
        // Absolute (right), not relative: see HoldSwitch (menu-3).
        view.setCompoundDrawablesWithIntrinsicBounds(null, null, track, null);
        view.setCompoundDrawablePadding(Math.round(6 * density));
        showSwitch(view, track);
        // Run when the row is placed (MenuButtons.refreshLabels): the portrait switch changes the
        // same setting while this view stays attached.
        view.setTag((Runnable) () -> showSwitch(view, track));
        view.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, android.view.accessibility.AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName("android.widget.Switch");
                info.setCheckable(true);
                info.setChecked(Bookmarks.isButtonOn());
            }
        });
        view.setOnClickListener(v -> {
            try {
                if (!MenuButtons.isVisible(v)) return;
                toggleButton(v.getContext());
                showSwitch(view, track);
            } catch (Throwable ex) {
                Utils.logException("Bookmark switch failure", ex);
            }
        });
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                showSwitch(view, track);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
            }
        });
        return view;
    }

    private static void showSwitch(TextView view, SwitchDrawable track) {
        boolean on = Bookmarks.isButtonOn();
        track.setOn(on);
        view.setTextColor(on ? 0xFFFFFFFF : 0xB3FFFFFF);
        view.setContentDescription("북마크 버튼" + (on ? ", 켜짐" : ", 꺼짐"));
    }

    private static void toggleButton(Context context) {
        boolean on = !Bookmarks.isButtonOn();
        if (!Bookmarks.setButtonOn(on)) {
            Toast.makeText(context, "설정을 저장하지 못했습니다.", Toast.LENGTH_SHORT).show();
            return;
        }
        Utils.logInfo("Bookmarks: floating button " + (on ? "on" : "off"));
    }

    // ---- portrait list ----

    /**
     * The bookmark list of the portrait page: a "북마크" switch (the floating button, as on the
     * full screen top row), then the episode's bookmarks by time in a row that scrolls sideways.
     * Tap a time to seek there, long press it to seek and open the moment editor, tap ✕ to delete.
     */
    static final class Bar extends LinearLayout {
        private final float density;
        private final TextView header;
        private final SwitchDrawable track;
        private final HorizontalScrollView scroller;
        private final LinearLayout items;
        private WeakReference<View> player = new WeakReference<>(null);
        private String episode;
        /** What the items were built for: episode, store version. */
        private String builtKey;
        private int width;
        /** The app's theme the views are colored for ({@link PageTheme}). */
        private boolean dark;

        Bar(Context context) {
            super(context);
            density = context.getResources().getDisplayMetrics().density;
            dark = PageTheme.isDark(context);
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);

            header = pill(context, SWITCH_LABEL);
            track = new SwitchDrawable(density);
            track.setOffColor(PageTheme.switchOff(dark));
            header.setCompoundDrawablesWithIntrinsicBounds(null, null, track, null);
            header.setCompoundDrawablePadding(dp(6));
            header.setOnClickListener(v -> {
                try {
                    toggleButton(v.getContext());
                    showHeader();
                } catch (Throwable ex) {
                    Utils.logException("Bookmark switch failure", ex);
                }
            });
            addView(header);
            showHeader();

            scroller = new HorizontalScrollView(context);
            scroller.setHorizontalScrollBarEnabled(false);
            scroller.setOverScrollMode(OVER_SCROLL_NEVER);
            items = new LinearLayout(context);
            items.setOrientation(HORIZONTAL);
            items.setGravity(Gravity.CENTER_VERTICAL);
            scroller.addView(items, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            addView(scroller, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }

        /** Re-colors the bar for the app's theme. */
        void setDark(boolean value) {
            if (dark == value) return;
            dark = value;
            track.setOffColor(PageTheme.switchOff(dark));
            header.setBackground(pillBackground());
            showHeader();
            rebuild(true);
        }

        /** The width the bar takes (set by {@link #bind}). */
        int fixedWidth() {
            return width;
        }

        /**
         * Shows the bookmarks of the player's episode, rebuilding the items when they changed. The
         * bar is as wide as its content, at most maxWidth; beyond that the items scroll sideways.
         * (Not always the full width: the bar takes the touches it covers, so a vertical swipe on
         * it does not scroll the page.)
         *
         * @param maxWidth the page's width less its side margins.
         * @param pageLabel a readable name of the episode from the page, or null when not read.
         */
        void bind(View playerView, int maxWidth, String pageLabel) {
            player = new WeakReference<>(playerView);
            String current = Bookmarks.episodeOf(playerView);
            if (current != null && pageLabel != null) Bookmarks.setTitle(current, pageLabel);
            showHeader();
            String key = current + "#" + Bookmarks.version();
            if (!key.equals(builtKey)) {
                boolean sameEpisode = current != null && current.equals(episode);
                builtKey = key;
                episode = current;
                rebuild(sameEpisode);
            }
            int spec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
            header.measure(spec, spec);
            items.measure(spec, spec);
            int wanted = Math.min(header.getMeasuredWidth() + items.getMeasuredWidth(), maxWidth);
            if (this.width != wanted) {
                this.width = wanted;
                ViewGroup.LayoutParams params = getLayoutParams();
                if (params != null) {
                    params.width = wanted;
                    setLayoutParams(params);
                }
            }
        }

        private void showHeader() {
            boolean on = Bookmarks.isButtonOn();
            track.setOn(on);
            header.setTextColor(on ? PageTheme.text(dark) : PageTheme.textOff(dark));
            header.setContentDescription("북마크 버튼" + (on ? ", 켜짐" : ", 꺼짐"));
        }

        private void rebuild(boolean keepScroll) {
            items.removeAllViews();
            Context context = getContext();
            List<Integer> seconds = Bookmarks.list(episode);
            if (seconds.isEmpty()) {
                TextView empty = new TextView(context);
                empty.setText(episode == null ? "" : "저장한 북마크가 없습니다");
                empty.setTextColor(PageTheme.textTertiary(dark));
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                empty.setPadding(dp(4), 0, 0, 0);
                items.addView(empty);
            } else {
                for (int second : seconds) items.addView(item(context, second));
            }
            if (!keepScroll) scroller.scrollTo(0, 0);
        }

        /** One bookmark: the time (tap: seek, long press: seek and moment) and a ✕ (delete). */
        private View item(Context context, int second) {
            LinearLayout item = new LinearLayout(context);
            item.setOrientation(HORIZONTAL);
            item.setGravity(Gravity.CENTER_VERTICAL);
            GradientDrawable shape = new GradientDrawable();
            shape.setColor(PageTheme.pill(dark));
            shape.setCornerRadius(20 * density);
            item.setBackground(shape);
            LayoutParams params = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.leftMargin = dp(6);
            item.setLayoutParams(params);

            String label = Bookmarks.format(second);
            TextView time = text(context, label);
            time.setPadding(dp(12), 0, dp(4), 0);
            time.setFontFeatureSettings("tnum");
            time.setBackground(new RippleDrawable(ColorStateList.valueOf(PageTheme.ripple(dark)), null, null));
            time.setContentDescription("북마크 " + label + (AppFeatures.hasMoments()
                    ? ". 누르면 이동, 길게 누르면 이동 후 모먼트 만들기" : ". 누르면 이동"));
            time.setOnClickListener(v -> {
                try {
                    seek(player.get(), second, "bookmark tap");
                } catch (Throwable ex) {
                    Utils.logException("Bookmark seek failure", ex);
                }
            });
            if (AppFeatures.hasMoments()) addMomentLongPress(time, second);
            item.addView(time);

            TextView close = text(context, "✕");
            close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            close.setTextColor(PageTheme.textClose(dark));
            close.setPadding(dp(6), 0, dp(10), 0);
            close.setBackground(new RippleDrawable(ColorStateList.valueOf(PageTheme.ripple(dark)), null, null));
            close.setContentDescription("북마크 " + label + " 삭제");
            close.setOnClickListener(v -> {
                try {
                    String current = episode;
                    if (current != null && Bookmarks.remove(current, second)) {
                        Utils.logDebug("Bookmarks: removed " + second + " s from " + current);
                        builtKey = null;
                        View p = player.get();
                        if (p != null) PlayerOverlay.requestUpdate(Bar.this);
                    }
                } catch (Throwable ex) {
                    Utils.logException("Bookmark delete failure", ex);
                }
            });
            item.addView(close);
            return item;
        }

        /** Long press: seek there, then open the moment editor. */
        private void addMomentLongPress(TextView time, int second) {
            // The action sends a tap to the player, so it waits until this finger is lifted: a
            // synthetic touch during a real gesture would take it over (review #1).
            boolean[] pending = new boolean[1];
            time.setOnLongClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                pending[0] = true;
                if (!v.isPressed()) runPending(v, pending, second); // Accessibility long click: no touch.
                return true;
            });
            time.setOnTouchListener((v, event) -> {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    pending[0] = false;
                } else if ((action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) && pending[0]) {
                    v.post(() -> runPending(v, pending, second));
                }
                return false; // The view handles clicks and long clicks as usual.
            });
        }

        private void runPending(View v, boolean[] pending, int second) {
            if (!pending[0]) return;
            pending[0] = false;
            try {
                MomentAction.start(player.get(), second);
            } catch (Throwable ex) {
                Utils.logException("Bookmark moment failure", ex);
            }
        }

        private TextView pill(Context context, String label) {
            TextView view = text(context, label);
            view.setPadding(dp(12), 0, dp(12), 0);
            view.setBackground(pillBackground());
            return view;
        }

        private RippleDrawable pillBackground() {
            GradientDrawable shape = new GradientDrawable();
            shape.setColor(PageTheme.pill(dark));
            shape.setCornerRadius(20 * density);
            return new RippleDrawable(ColorStateList.valueOf(PageTheme.ripple(dark)), shape, null);
        }

        private TextView text(Context context, String label) {
            TextView view = new TextView(context);
            view.setText(label);
            view.setTextColor(PageTheme.text(dark));
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            view.setGravity(Gravity.CENTER);
            view.setSingleLine(true);
            view.setMinHeight(dp(40));
            view.setClickable(true);
            return view;
        }

        private int dp(float value) {
            return Math.round(value * density);
        }
    }

    // ---- actions ----

    /** Seeks the player to the second (within the loaded duration). Returns false when it could not. */
    static boolean seek(View playerView, int second, String what) {
        if (!(playerView instanceof PlayerAccess) || !playerView.isAttachedToWindow()) return false;
        PlayerAccess player = (PlayerAccess) playerView;
        long duration = player.patch_getDurationMs();
        if (duration <= 0) return false;
        double target = Math.min(second * 1000.0, duration - 1);
        player.patch_seekToMs(target);
        Utils.logDebug("Bookmarks: " + what + " -> " + (long) target + " ms");
        return true;
    }

    /**
     * Long press of a bookmark on the portrait page: seek there, then press the player's own
     * "모먼트" button (top bar, portrait only; viewtree-2 P1: a Button described "모먼트"). The
     * controller is unmounted while hidden, so it is shown first with a tap on the video. When the
     * controller is shown without that button (the episode does not allow moments), nothing is
     * done: no seek, no press.
     */
    static final class MomentAction {
        static final String MOMENT_DESCRIPTION = "모먼트";
        private static final long POLL_MS = 100;
        private static final long CONTROLLER_TIMEOUT_MS = 1500;
        /** After the seek, before the press: JS learns the new position from the player's progress events. */
        private static final long SETTLE_MS = 700;

        private static final Handler handler = new Handler(Looper.getMainLooper());
        private static boolean busy;

        private MomentAction() {
        }

        static void start(View playerView, int second) {
            if (busy || playerView == null || !playerView.isAttachedToWindow()) return;
            if (!(playerView instanceof PlayerAccess) || ((PlayerAccess) playerView).patch_getDurationMs() <= 0) return;
            View root = playerView.getRootView();
            busy = true;
            try {
                View button = findMomentButton(root, playerView);
                if (button != null) {
                    seekThenPress(playerView, second);
                    return;
                }
                if (isControllerShown(root, playerView)) {
                    Utils.logDebug("Bookmarks: no moment button on the shown controller, nothing done");
                    busy = false;
                    return;
                }
                tapVideo(root, playerView);
                waitForController(playerView, second, SystemClock.uptimeMillis());
            } catch (Throwable ex) {
                busy = false;
                Utils.logException("Bookmarks: moment action failure", ex);
            }
        }

        private static void waitForController(View playerView, int second, long since) {
            handler.postDelayed(() -> {
                try {
                    if (!playerView.isAttachedToWindow()) {
                        busy = false;
                        return;
                    }
                    View root = playerView.getRootView();
                    if (findMomentButton(root, playerView) != null) {
                        seekThenPress(playerView, second);
                    } else if (isControllerShown(root, playerView)) {
                        Utils.logDebug("Bookmarks: controller shown without a moment button, nothing done");
                        busy = false;
                    } else if (SystemClock.uptimeMillis() - since >= CONTROLLER_TIMEOUT_MS) {
                        Utils.logDebug("Bookmarks: the controller did not show, nothing done");
                        busy = false;
                    } else {
                        waitForController(playerView, second, since);
                    }
                } catch (Throwable ex) {
                    busy = false;
                    Utils.logException("Bookmarks: moment wait failure", ex);
                }
            }, POLL_MS);
        }

        private static void seekThenPress(View playerView, int second) {
            if (!seek(playerView, second, "bookmark moment")) {
                busy = false;
                return;
            }
            handler.postDelayed(() -> {
                busy = false;
                try {
                    if (!playerView.isAttachedToWindow()) return;
                    View button = findMomentButton(playerView.getRootView(), playerView);
                    if (button == null) {
                        // The controller hid meanwhile (it does after a few seconds while playing).
                        Utils.logDebug("Bookmarks: moment button gone after the seek");
                        Toast.makeText(playerView.getContext(), "모먼트 버튼을 찾지 못했습니다.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!button.performClick()) Utils.logDebug("Bookmarks: moment click not handled");
                    else Utils.logDebug("Bookmarks: moment button pressed");
                } catch (Throwable ex) {
                    Utils.logException("Bookmarks: moment press failure", ex);
                }
            }, SETTLE_MS);
        }

        /** A shown, clickable view described "모먼트" within the player's area, or null. */
        static View findMomentButton(View root, View player) {
            return find(root, player, (view) -> view.isClickable()
                    && MOMENT_DESCRIPTION.contentEquals(String.valueOf(view.getContentDescription()))
                    && isWithin(view, player) && visibleAlpha(view));
        }

        /**
         * Whether the player's controller is on screen: a clickable view of icon size (not ours)
         * within the top quarter of the player (close, cast, ⋮; viewtree-2 P1: y 80..128 of 48..656).
         */
        static boolean isControllerShown(View root, View player) {
            int[] playerAt = new int[2];
            player.getLocationInWindow(playerAt);
            int bandBottom = playerAt[1] + player.getHeight() / 4;
            return find(root, player, (view) -> {
                if (!view.isClickable() || view == player) return false;
                if (view.getWidth() > player.getWidth() / 3 || view.getHeight() > player.getHeight() / 3) return false;
                int[] at = new int[2];
                view.getLocationInWindow(at);
                return at[1] + view.getHeight() / 2 <= bandBottom && isWithin(view, player) && visibleAlpha(view);
            }) != null;
        }

        private interface Test {
            boolean matches(View view);
        }

        private static View find(View view, View player, Test test) {
            if (view.getVisibility() != View.VISIBLE || isOurs(view)) return null;
            if (view.isShown() && test.matches(view)) return view;
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) {
                    View hit = find(group.getChildAt(i), player, test);
                    if (hit != null) return hit;
                }
            }
            return null;
        }

        private static boolean isOurs(View view) {
            Object tag = view.getTag();
            return tag != null && tag.getClass().getName().startsWith("app.laftel.extension.");
        }

        private static boolean isWithin(View view, View player) {
            int[] at = new int[2];
            view.getLocationInWindow(at);
            int[] playerAt = new int[2];
            player.getLocationInWindow(playerAt);
            return at[0] >= playerAt[0] && at[1] >= playerAt[1]
                    && at[0] + view.getWidth() <= playerAt[0] + player.getWidth()
                    && at[1] + view.getHeight() <= playerAt[1] + player.getHeight();
        }

        private static boolean visibleAlpha(View view) {
            float alpha = 1f;
            for (View current = view; current != null; ) {
                alpha *= current.getAlpha();
                ViewParent parent = current.getParent();
                current = parent instanceof View ? (View) parent : null;
            }
            return alpha > 0.5f;
        }

        /**
         * A single tap on the video, which shows the controller (viewtree-2 P2). Center column at a
         * fifth of the height: below the top bar, above the play button, clear of the floating
         * bookmark button.
         */
        private static void tapVideo(View root, View player) {
            int[] playerAt = new int[2];
            player.getLocationInWindow(playerAt);
            float x = playerAt[0] + player.getWidth() / 2f;
            float y = playerAt[1] + player.getHeight() / 5f;
            if (BookmarkFloat.contains(root, x, y)) x = playerAt[0] + player.getWidth() / 3f;
            long down = SystemClock.uptimeMillis();
            dispatch(root, down, down, MotionEvent.ACTION_DOWN, x, y);
            float fx = x;
            handler.postDelayed(() -> {
                try {
                    dispatch(root, down, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, fx, y);
                } catch (Throwable ex) {
                    Utils.logException("Bookmarks: tap failure", ex);
                }
            }, 60);
            Utils.logDebug("Bookmarks: tapped the video to show the controller");
        }

        private static void dispatch(View root, long downTime, long eventTime, int action, float x, float y) {
            MotionEvent event = MotionEvent.obtain(downTime, eventTime, action, x, y, 0);
            event.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);
            try {
                root.dispatchTouchEvent(event);
            } finally {
                event.recycle();
            }
        }
    }
}
