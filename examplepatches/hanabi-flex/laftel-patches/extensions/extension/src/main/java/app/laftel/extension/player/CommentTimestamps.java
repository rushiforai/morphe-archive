package app.laftel.extension.player;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.laftel.extension.clipboard.TitleClipboard;
import app.laftel.extension.settings.PatchSettings;
import app.laftel.extension.shared.Utils;
import app.laftel.extension.shared.WindowTheme;
import app.laftel.extension.text.TextInsert;

/**
 * Comment timestamps patch: while the comment (or reply) input of the player page has focus, a small
 * panel over the page adds a time such as {@code 12:34} to the comment: the playback position, or one
 * of the episode's bookmarks (when the Playback bookmarks patch is applied too). It also has the
 * 1 second and 1 frame seek buttons of {@link SeekButtons}, to find the moment while typing.
 *
 * <p>With the Title clipboard patch on too there is one window for both: the same tools are then a part
 * of the clipboard's window ({@link #docked}), and the panel here stays away.
 *
 * <p>The time is plain text put at the cursor of the app's own input; the app links times of this
 * form in comments by itself (its placeholder suggests "14:21"). Nothing is sent from here.
 *
 * <p>The input is found by what it is: the focused {@link EditText} whose hint is one of the comment
 * placeholders, in a window that shows a player page. The app does not render it in full screen.
 * Evidence: docs/analysis/findings/2026-12-25-comment-timestamps.md.
 */
public final class CommentTimestamps {

    /** Must match PATCH_NAME in CommentTimestampsPatch.kt. */
    private static final String PATCH_NAME = "Comment timestamps";

    private static final String PREF_ON = "comment.timestamps";
    /** Panel's top left corner as fractions of the layer, per window orientation. */
    private static final String PREF_X = "comment.timestamps_x_";
    private static final String PREF_Y = "comment.timestamps_y_";

    /**
     * Words of the comment input's placeholders: "댓글을 남겨보세요.", "답글을 남겨보세요." and
     * "꿀팁! 특정 시점을 태그해보세요.(ex.14:21)".
     */
    private static final String[] HINT_WORDS = {"댓글", "답글", "시점을 태그"};

    private static final long TICK_MS = 200;
    private static final long IDLE_TICK_MS = 1500;

    private static volatile Boolean available;

    private CommentTimestamps() {
    }

    // ---- settings ----

    /** Whether the Comment timestamps patch was applied to this app. */
    public static boolean isAvailable() {
        Boolean value = available;
        if (value == null) {
            value = PatchSettings.getAppliedPatchList().contains(PATCH_NAME);
            available = value;
        }
        return value;
    }

    public static boolean isOn() {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs == null || prefs.getBoolean(PREF_ON, true);
    }

    /** Read whenever the comment input gets focus, so nothing has to be refreshed here. */
    public static boolean setOn(boolean on) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return false;
        boolean previous = isOn();
        if (prefs.edit().putBoolean(PREF_ON, on).commit()) return true;
        // commit() changes the in-memory value even when the write fails; keep the old one.
        prefs.edit().putBoolean(PREF_ON, previous).apply();
        return false;
    }

    /** Back to the default place, above the comment input. */
    public static boolean resetPlace() {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return false;
        SharedPreferences.Editor editor = prefs.edit();
        for (String key : new String[]{"port", "side"}) editor.remove(PREF_X + key).remove(PREF_Y + key);
        return editor.commit();
    }

    // ---- install ----

    /** Sets up the layer of the player's window (once per window). */
    static void install(View player) {
        try {
            if (!isAvailable()) return;
            View root = player.getRootView();
            View content = root.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) return;
            Host host = Host.find(root);
            if (host == null) host = new Host((ViewGroup) content, root);
            host.update();
        } catch (Throwable ex) {
            Utils.logException("Comment timestamps: install failure", ex);
        }
    }

    /** Whether the view is the app's comment or reply input. */
    private static boolean isCommentInput(View view) {
        if (!(view instanceof EditText)) return false;
        CharSequence hint = ((EditText) view).getHint();
        if (hint == null) return false;
        String text = hint.toString();
        for (String word : HINT_WORDS) if (text.contains(word)) return true;
        return false;
    }

    /**
     * Adds the time to the input at its cursor (or over the selection), as if typed: the input's own
     * text watchers tell JS. A space separates it only from a digit or a colon, which would change the
     * time the app reads.
     */
    private static void insert(EditText input, int second, String source) {
        Editable text = input.getText();
        if (text == null) return;
        int start = TextInsert.start(input);
        int end = TextInsert.end(input);
        String time = Bookmarks.format(second);
        if (start > 0 && isTimeChar(text.charAt(start - 1))) time = " " + time;
        if (end < text.length() && isTimeChar(text.charAt(end))) time = time + " ";
        if (!TextInsert.insert(input, time, "글자 수 제한 때문에 시간을 넣지 못했습니다.")) return;
        Utils.logDebug("Comment timestamps: added " + time.trim() + " (" + source + ")");
    }

    /**
     * The tools for the Title clipboard window, while they belong there; else null. The height in its
     * layout parameters is fixed.
     */
    public static View docked(View root) {
        Host host = Host.find(root);
        return host != null && host.dockShown ? host.dock : null;
    }

    /** Brings {@link #docked} up to date now, not at the next tick. */
    public static void refresh(View root) {
        Host host = Host.find(root);
        if (host != null) host.update();
    }

    /**
     * Whether the tools may still come for this comment input: a player is in the window, but it is not
     * recognized yet, e.g. while the page moves for the keyboard.
     */
    public static boolean mayDock(View root, View input) {
        if (!isOn() || !isCommentInput(input) || Host.find(root) == null) return false;
        for (View player : PlayerOverlay.attachedPlayers()) {
            if (player.getRootView() == root && player.isShown()) return true;
        }
        return false;
    }

    private static boolean isTimeChar(char c) {
        return c == ':' || (c >= '0' && c <= '9');
    }

    static final class Host {

        private final View root;
        private final ViewGroup content;
        private final FrameLayout layer;
        private final LinearLayout panel;
        private final GradientDrawable background = new GradientDrawable();
        private final TextView bar;
        private final View line;
        /** {@link #now} and {@link #steps}: side by side, or stacked when that is too wide. */
        private final LinearLayout row;
        private final TextView now;
        private final LinearLayout steps;
        private final LinearLayout bookmarks;
        private final HorizontalScrollView scroller;
        /** Holds {@link #row} and {@link #scroller} instead of the panel while they are in the clipboard's window. */
        private final LinearLayout dock;
        /** The clipboard's window may be narrower than the row. */
        private final HorizontalScrollView dockRow;
        private final float density;
        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Runnable tick = this::update;
        private final ViewTreeObserver.OnGlobalFocusChangeListener onFocus = (oldFocus, newFocus) -> schedule(0);
        private final ViewTreeObserver.OnPreDrawListener onPreDraw = this::onPreDraw;

        private WeakReference<View> player = new WeakReference<>(null);
        private WeakReference<EditText> input = new WeakReference<>(null);
        /** What the bookmark row was built for: episode, store version. */
        private String builtKey;
        /** Label width of {@link #now} was measured for times with hours. */
        private Boolean nowWithHours;
        /** Widths the row was last fitted for, see {@link #fitRow}. */
        private int fitAvailable;
        private int fitNowWidth;
        private int geometry;
        private boolean dragging;
        /** Whether the tools are in {@link #dock}, and whether the clipboard's window is to show it. */
        private boolean inDock;
        private boolean dockShown;
        /** The colors in use; null: none yet. */
        private Boolean dark;

        static Host find(View root) {
            View content = root == null ? null : root.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) return null;
            ViewGroup group = (ViewGroup) content;
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                Object tag = group.getChildAt(i).getTag();
                if (tag instanceof Host) return (Host) tag;
            }
            return null;
        }

        Host(ViewGroup content, View root) {
            this.root = root;
            this.content = content;
            Context context = content.getContext();
            density = context.getResources().getDisplayMetrics().density;

            layer = new FrameLayout(context);
            layer.setTag(this);
            layer.setClickable(false);
            layer.setFocusable(false);
            // Nothing here may take the focus: the panel lives only while the comment input has it.
            layer.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
            layer.setVisibility(View.GONE);

            panel = new LinearLayout(context);
            panel.setOrientation(LinearLayout.VERTICAL);
            panel.setPadding(dp(8), 0, dp(8), dp(8));
            background.setCornerRadius(dp(14));
            panel.setBackground(background);
            panel.setContentDescription("댓글 시간 도구. 끌어서 옮기기");
            // The bar on top and the gaps between the buttons drag it (the bookmark row scrolls instead).
            panel.setOnTouchListener(new Drag());

            bar = new TextView(context);
            bar.setText("• • •");
            bar.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
            bar.setGravity(Gravity.CENTER);
            bar.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            panel.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(26)));

            row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            now = pill(context, 0xFF816BFF, 0xFFFFFFFF, 0x40FFFFFF);
            now.setFontFeatureSettings("tnum");
            now.setOnClickListener(v -> {
                try {
                    addPosition();
                } catch (Throwable ex) {
                    Utils.logException("Comment timestamps: add position failure", ex);
                }
            });
            row.addView(now, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36)));
            row.addView(new android.widget.Space(context), new LinearLayout.LayoutParams(dp(4), 1));
            steps = new LinearLayout(context);
            steps.setOrientation(LinearLayout.HORIZONTAL);
            steps.setGravity(Gravity.CENTER_VERTICAL);
            SeekButtons.addStepButtons(steps, () -> (PlayerAccess) player.get(), false);
            row.addView(steps, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // As wide as the row above; more bookmarks scroll sideways.
            scroller = new HorizontalScrollView(context);
            scroller.setHorizontalScrollBarEnabled(false);
            scroller.setOverScrollMode(View.OVER_SCROLL_NEVER);
            bookmarks = new LinearLayout(context);
            bookmarks.setOrientation(LinearLayout.HORIZONTAL);
            bookmarks.setGravity(Gravity.CENTER_VERTICAL);
            scroller.addView(bookmarks, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            scroller.setVisibility(Bookmarks.isAvailable() ? View.VISIBLE : View.GONE);

            dock = new LinearLayout(context);
            dock.setOrientation(LinearLayout.VERTICAL);
            dock.setPadding(dp(10), 0, dp(10), 0);
            dockRow = new HorizontalScrollView(context);
            dockRow.setHorizontalScrollBarEnabled(false);
            dockRow.setOverScrollMode(View.OVER_SCROLL_NEVER);
            dock.addView(dockRow, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40)));
            line = new View(context);
            LinearLayout.LayoutParams lineParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1)));
            lineParams.topMargin = dp(6);
            dock.addView(line, lineParams);
            dock.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(Bookmarks.isAvailable() ? 87 : 47)));
            putTools();
            showTheme(true);

            if (Build.VERSION.SDK_INT >= 29) {
                // The panel may lie at the screen's edge (a tablet's comment pane does): scrolling the
                // bookmarks or dragging from there must not be taken as the system's back gesture.
                panel.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) ->
                        v.setSystemGestureExclusionRects(Collections.singletonList(
                                new Rect(0, 0, right - left, bottom - top))));
            }
            layer.addView(panel, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.LEFT));
            content.addView(layer, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            ViewTreeObserver observer = root.getViewTreeObserver();
            observer.addOnGlobalFocusChangeListener(onFocus);
            observer.addOnPreDrawListener(onPreDraw);
            Utils.logInfo("Comment timestamps installed");
        }

        /** Puts the row and the bookmarks into the panel or the dock, whichever is in use. */
        private void putTools() {
            for (View tool : new View[]{row, scroller}) {
                if (tool.getParent() instanceof ViewGroup) ((ViewGroup) tool.getParent()).removeView(tool);
            }
            LinearLayout.LayoutParams scrollerParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(36));
            scrollerParams.topMargin = dp(4);
            if (inDock) {
                row.setOrientation(LinearLayout.HORIZONTAL);
                dockRow.addView(row, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
                dock.addView(scroller, 1, scrollerParams);
            } else {
                panel.addView(row, 1, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                panel.addView(scroller, 2, scrollerParams);
                fitAvailable = 0;
            }
        }

        /** Colors everything for a dark or a light page. */
        private void showTheme(boolean dark) {
            if (this.dark != null && this.dark == dark) return;
            this.dark = dark;
            background.setColor(WindowTheme.panel(dark));
            background.setStroke(Math.max(1, dp(1)), WindowTheme.border(dark));
            bar.setTextColor(WindowTheme.faint(dark));
            line.setBackgroundColor(WindowTheme.divider(dark));
            SeekButtons.restyleSteps(steps, dark);
            builtKey = null; // The bookmarks are built anew.
        }

        /** Tells the clipboard's window when it has to take the tools in or drop them. */
        private void showDock(boolean shown) {
            if (dockShown == shown) return;
            dockShown = shown;
            Utils.logDebug("Comment timestamps " + (shown ? "shown" : "hidden") + " in the clipboard window");
            TitleClipboard.refreshWindow(root);
        }

        private void dispose() {
            hide();
            handler.removeCallbacks(tick);
            ViewTreeObserver observer = root.getViewTreeObserver();
            observer.removeOnGlobalFocusChangeListener(onFocus);
            observer.removeOnPreDrawListener(onPreDraw);
            if (layer.getParent() instanceof ViewGroup) ((ViewGroup) layer.getParent()).removeView(layer);
        }

        private int dp(float value) {
            return Math.round(value * density);
        }

        private void schedule(long delay) {
            handler.removeCallbacks(tick);
            handler.postDelayed(tick, delay);
        }

        // ---- state ----

        /** Shows, refreshes or hides the panel. Runs on focus changes and, while the input has focus, on a tick. */
        void update() {
            handler.removeCallbacks(tick);
            try {
                if (layer.getParent() != content || content.getParent() == null) {
                    dispose();
                    return;
                }
                View focused = root.isAttachedToWindow() ? root.findFocus() : null;
                if (!isCommentInput(focused) || !isOn()) {
                    hide();
                    return;
                }
                // While the input has focus the player may still be loading or in picture-in-picture, and
                // the app may be in the background.
                boolean windowShown = root.getWindowVisibility() == View.VISIBLE;
                schedule(windowShown ? TICK_MS : IDLE_TICK_MS);
                View found = windowShown ? findPlayer() : null;
                if (found == null || isInPictureInPicture() || isCovered(focused)) {
                    hide();
                    return;
                }
                player = new WeakReference<>(found);
                input = new WeakReference<>((EditText) focused);
                if (dragging) return;
                showTheme(WindowTheme.isDark((EditText) focused, PlayerOverlay.activityOf(content.getContext())));
                boolean toClipboard = TitleClipboard.hasWindowFor(root, focused);
                if (inDock != toClipboard) {
                    if (!toClipboard) showDock(false);
                    inDock = toClipboard;
                    putTools();
                }
                showTime((PlayerAccess) found);
                fitRow();
                showBookmarks(found);
                if (toClipboard) {
                    layer.setVisibility(View.GONE);
                    showDock(true);
                    return;
                }
                if (PlayerOverlay.needsFront(content, layer)) layer.bringToFront();
                if (layer.getVisibility() != View.VISIBLE) {
                    layer.setVisibility(View.VISIBLE);
                    Utils.logDebug("Comment timestamps shown");
                }
                place();
            } catch (Throwable ex) {
                Utils.logException("Comment timestamps: update failure", ex);
                hide();
            }
        }

        private void hide() {
            dragging = false;
            input = new WeakReference<>(null);
            showDock(false);
            if (layer.getVisibility() == View.GONE) return;
            layer.setVisibility(View.GONE);
            Utils.logDebug("Comment timestamps hidden");
        }

        /** The episode player of the player page, once it has loaded; not live TV or the premiere. */
        private View findPlayer() {
            View found = PlayerOverlay.pagePlayer(root);
            if (found == null) {
                // Older Android may shrink the window for the keyboard, which changes the proportions
                // the page's player is recognized by: keep the one from before.
                View last = player.get();
                if (last != null && last.isAttachedToWindow() && last.getRootView() == root && last.isShown()
                        && PlayerOverlay.Host.findFullScreenPlayer(root) == null) {
                    found = last;
                }
            }
            if (!(found instanceof PlayerAccess)) return null;
            PlayerAccess access = (PlayerAccess) found;
            return access.patch_hasOsMediaControls() && access.patch_getDurationMs() > 0 ? found : null;
        }

        /** The ⋮ sheet or drawer (or its dim) is over the comment input: the panel must not cover it. */
        private boolean isCovered(View commentInput) {
            return PlayerOverlay.Host.isViewCovered(root, commentInput);
        }

        private boolean isInPictureInPicture() {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return false;
            android.app.Activity activity = PlayerOverlay.activityOf(content.getContext());
            return activity != null && activity.isInPictureInPictureMode();
        }

        /** The button's label, in a fixed width: a new time must not lay out the window. */
        private void showTime(PlayerAccess access) {
            boolean hours = access.patch_getDurationMs() >= 3600_000;
            if (nowWithHours == null || nowWithHours != hours) {
                nowWithHours = hours;
                ViewGroup.LayoutParams params = now.getLayoutParams();
                params.width = (int) Math.ceil(now.getPaint().measureText(hours ? "현재 0:00:00" : "현재 00:00"))
                        + now.getPaddingLeft() + now.getPaddingRight() + dp(2);
                now.setLayoutParams(params);
            }
            String time = Bookmarks.format((int) (Math.max(0, access.patch_getPositionMs()) / 1000));
            String label = "현재 " + time;
            if (label.contentEquals(now.getText())) return;
            now.setText(label);
            now.setContentDescription("현재 재생 시점 " + time + " 댓글에 넣기");
        }

        /** Large fonts on a narrow screen: the seek buttons go below the time button instead of being cut. */
        private void fitRow() {
            if (inDock) return; // One line there, which scrolls sideways.
            int available = content.getWidth() - panel.getPaddingLeft() - panel.getPaddingRight();
            int nowWidth = now.getLayoutParams().width;
            if (available <= 0 || (available == fitAvailable && nowWidth == fitNowWidth)) return;
            fitAvailable = available;
            fitNowWidth = nowWidth;
            int unbounded = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
            int needed = nowWidth + dp(4);
            for (int i = 0; i < steps.getChildCount(); i++) {
                View button = steps.getChildAt(i);
                button.measure(unbounded, unbounded);
                needed += button.getMeasuredWidth();
            }
            int orientation = needed > available ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL;
            if (row.getOrientation() != orientation) row.setOrientation(orientation);
        }

        private void showBookmarks(View playerView) {
            if (!Bookmarks.isAvailable()) return;
            String episode = Bookmarks.episodeOf(playerView);
            String key = episode + "#" + Bookmarks.version();
            if (key.equals(builtKey)) return;
            builtKey = key;
            bookmarks.removeAllViews();
            Context context = content.getContext();
            List<Integer> seconds = Bookmarks.list(episode);
            if (seconds.isEmpty()) {
                TextView empty = new TextView(context);
                empty.setText("저장한 북마크가 없습니다");
                empty.setTextColor(WindowTheme.hint(dark));
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                empty.setGravity(Gravity.CENTER_VERTICAL);
                empty.setPadding(dp(4), 0, dp(4), 0);
                bookmarks.addView(empty, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, dp(36)));
            }
            for (int second : seconds) {
                TextView chip = pill(context, WindowTheme.chip(dark), WindowTheme.text(dark),
                        WindowTheme.ripple(dark));
                String label = Bookmarks.format(second);
                chip.setText(label);
                chip.setContentDescription("북마크 " + label + " 댓글에 넣기");
                chip.setOnClickListener(v -> {
                    try {
                        add(second, "bookmark");
                    } catch (Throwable ex) {
                        Utils.logException("Comment timestamps: add bookmark failure", ex);
                    }
                });
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
                params.rightMargin = dp(6);
                bookmarks.addView(chip, params);
            }
            scroller.scrollTo(0, 0);
        }

        private TextView pill(Context context, int color, int textColor, int rippleColor) {
            TextView view = new TextView(context);
            view.setTextColor(textColor);
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            view.setGravity(Gravity.CENTER);
            view.setSingleLine(true);
            view.setPadding(dp(12), 0, dp(12), 0);
            GradientDrawable shape = new GradientDrawable();
            shape.setColor(color);
            shape.setCornerRadius(dp(18));
            view.setBackground(new RippleDrawable(ColorStateList.valueOf(rippleColor), shape, null));
            return view;
        }

        // ---- actions ----

        private void addPosition() {
            View current = player.get();
            if (!(current instanceof PlayerAccess) || !current.isAttachedToWindow()) return;
            PlayerAccess access = (PlayerAccess) current;
            long position = access.patch_getPositionMs();
            if (access.patch_getDurationMs() <= 0 || position < 0) return;
            add((int) (position / 1000), "playback position");
        }

        private void add(int second, String source) {
            EditText target = input.get();
            if (target == null || !target.isFocused() || !target.isEnabled()) return;
            insert(target, second, source);
        }

        // ---- place ----

        /** The keyboard slides and the input grows without a tick: follow them on the frame they are drawn. */
        private boolean onPreDraw() {
            try {
                if (layer.getVisibility() == View.VISIBLE && !dragging && geometry() != geometry) place();
            } catch (Throwable ex) {
                Utils.logException("Comment timestamps: pre-draw failure", ex);
            }
            return true;
        }

        private int geometry() {
            int[] at = new int[2];
            EditText target = input.get();
            if (target != null && target.isAttachedToWindow()) target.getLocationInWindow(at);
            return Arrays.hashCode(new int[]{at[1], layer.getWidth(), layer.getHeight(),
                    panel.getWidth(), panel.getHeight(), imeBottom()});
        }

        private String placeKey() {
            return root.getWidth() > root.getHeight() ? "side" : "port";
        }

        /** At the saved place, or by default centered above the comment input. */
        private void place() {
            geometry = geometry();
            int[] room = room();
            if (room == null) return; // Not laid out yet: the next frame places it.
            SharedPreferences prefs = PatchSettings.prefs();
            float fx = prefs == null ? -1f : prefs.getFloat(PREF_X + placeKey(), -1f);
            float fy = prefs == null ? -1f : prefs.getFloat(PREF_Y + placeKey(), -1f);
            float x;
            float y;
            if (fx >= 0 && fy >= 0) {
                x = fx * layer.getWidth();
                y = fy * layer.getHeight();
            } else {
                int[] layerAt = new int[2];
                layer.getLocationInWindow(layerAt);
                int[] at = new int[2];
                EditText target = input.get();
                if (target == null || !target.isAttachedToWindow()) return;
                target.getLocationInWindow(at);
                // Centered on the input, which on a tablet is in the pane beside the player.
                x = at[0] - layerAt[0] + (target.getWidth() - panel.getWidth()) / 2f;
                y = at[1] - layerAt[1] - dp(24) - panel.getHeight();
            }
            moveTo(x, y, room);
        }

        private void moveTo(float x, float y, int[] room) {
            panel.setTranslationX(Math.max(room[0], Math.min(room[2], x)));
            panel.setTranslationY(Math.max(room[1], Math.min(room[3], y)));
        }

        /**
         * Layer coordinates the panel's top left corner may take, {minX, minY, maxX, maxY}: anywhere
         * between the status bar and the keyboard. Null before the first layout.
         */
        private int[] room() {
            if (layer.getWidth() == 0 || panel.getWidth() == 0) return null;
            int[] layerAt = new int[2];
            layer.getLocationInWindow(layerAt);
            WindowInsets insets = root.getRootWindowInsets();
            int top = Math.max(0, (insets == null ? 0 : insets.getSystemWindowInsetTop()) - layerAt[1]);
            // Above the keyboard, and inside the layer when the window was resized for it.
            int bottom = Math.min(layer.getHeight(), root.getHeight() - imeBottom() - layerAt[1]);
            return new int[]{0, top, Math.max(0, layer.getWidth() - panel.getWidth()),
                    Math.max(top, bottom - panel.getHeight())};
        }

        private int imeBottom() {
            WindowInsets insets = root.getRootWindowInsets();
            if (insets == null) return 0;
            if (Build.VERSION.SDK_INT >= 30) return insets.getInsets(WindowInsets.Type.ime()).bottom;
            // API 24-29 (3.124.0): the system window inset includes the keyboard.
            return insets.getSystemWindowInsetBottom();
        }

        /** Moves the panel with the finger; the place is saved when it is let go. */
        private final class Drag implements View.OnTouchListener {
            private final int slop = ViewConfiguration.get(content.getContext()).getScaledTouchSlop();
            private int pointerId = -1;
            private float downX;
            private float downY;
            private float startX;
            private float startY;

            @SuppressLint("ClickableViewAccessibility")
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                try {
                    switch (event.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            pointerId = event.getPointerId(0);
                            downX = event.getRawX();
                            downY = event.getRawY();
                            startX = v.getTranslationX();
                            startY = v.getTranslationY();
                            break;
                        case MotionEvent.ACTION_MOVE: {
                            // getRawX() is the first finger's: only while that is the one that started.
                            if (pointerId < 0 || event.getPointerId(0) != pointerId) break;
                            float dx = event.getRawX() - downX;
                            float dy = event.getRawY() - downY;
                            if (!dragging && Math.hypot(dx, dy) <= slop) break;
                            // Hidden meanwhile (the input lost its focus): nothing to drag.
                            if (layer.getVisibility() != View.VISIBLE) break;
                            dragging = true;
                            int[] room = room();
                            if (room != null) moveTo(startX + dx, startY + dy, room);
                            break;
                        }
                        case MotionEvent.ACTION_POINTER_UP:
                            if (event.getPointerId(event.getActionIndex()) == pointerId) finish();
                            break;
                        case MotionEvent.ACTION_UP:
                        case MotionEvent.ACTION_CANCEL:
                            finish();
                            break;
                        default:
                            break;
                    }
                } catch (Throwable ex) {
                    dragging = false;
                    pointerId = -1;
                    Utils.logException("Comment timestamps: drag failure", ex);
                }
                return true; // The panel never lets a touch through to the page below it.
            }

            private void finish() {
                pointerId = -1;
                if (!dragging) return;
                dragging = false;
                SharedPreferences prefs = PatchSettings.prefs();
                if (prefs == null || layer.getWidth() == 0 || layer.getHeight() == 0) return;
                prefs.edit()
                        .putFloat(PREF_X + placeKey(), panel.getTranslationX() / layer.getWidth())
                        .putFloat(PREF_Y + placeKey(), panel.getTranslationY() / layer.getHeight())
                        .apply();
                Utils.logDebug("Comment timestamps: moved to " + Math.round(panel.getTranslationX()) + ","
                        + Math.round(panel.getTranslationY()));
            }
        }
    }
}
