package app.laftel.extension.moment;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.laftel.extension.player.Bookmarks;
import app.laftel.extension.settings.PatchSettings;
import app.laftel.extension.shared.SwitchDrawable;
import app.laftel.extension.shared.Utils;

/**
 * Buttons in the moment editor ("모먼트 만들기") that move the clip's start or end by one second,
 * and switches: one pauses the timeline's edge auto-scroll while a handle is dragged, one plays the
 * preview from shortly before the end after an end step (with the seconds, 1 to 5).
 *
 * The editor keeps start and end only in JS (Reanimated shared values of
 * {@code MomentTimelineProvider}); nothing native can set them. So a button drags the app's own
 * trim handle with synthetic touches, all in one main-thread runnable:
 * DOWN on the handle, a vertical MOVE past the touch slop (the RNGH pan activates and resets its
 * translation there), a horizontal MOVE by {@code seconds * pxPerSecond}, UP. The handle's
 * {@code onUpdate} worklet adds {@code changeX / pxPerSec} without rounding, and the events reach
 * it synchronously on the UI thread, so the edge auto-scroll (a frame callback) gets no frame
 * before UP resets it. The duration chip ({@code mm:ss ~ mm:ss (N초}) then tells whether the
 * rounded value moved by one; if not, one correction drag follows.
 *
 * Frame steps are not offered: the app rounds start and end to whole seconds when it saves.
 *
 * After an end step, the preview plays from 1 to 5 s (default {@value #END_PREVIEW_LEAD_DEFAULT_SEC})
 * before the new end (switch and seconds in the editor, both saved). The preview's source has no clip range, so its seek takes
 * episode milliseconds; the editor loops back to the start by itself when playback reaches the end.
 * The seek must not overlap JS's own seek of the drag: the editor's seek queue accepts a settle
 * event only for the seek it asked for (within 0.25 s), and the clip view sends one event for the
 * last of overlapping seeks, so the preview would stay in its "seeking" state, paused. So the seek
 * waits until the {@code paused} prop, which JS sets true while it edits or seeks, turns false
 * again after the drag, and no native seek is pending. A touch of the user, another step, the
 * switch turned off, or 4 s without settling cancels it, so it never overrides what the user does.
 *
 * Edge auto-scroll runs while the finger is within 48dp of the track edge and within 80dp of the
 * track vertically. While the switch is on, the touches of a drag that starts on a trim handle are
 * passed to the app 120dp below the track (x unchanged; the handle follows x only), so the
 * auto-scroll never arms. The switch is temporary: it resets when the app restarts.
 *
 * Evidence: docs/analysis/findings/2026-12-16-moment-trim-and-portrait-seek.md.
 */
@SuppressWarnings("unused")
public final class MomentTrim {

    /** Name the patch registers on the patch settings screen (Moment trim buttons patch). */
    public static final String PATCH_NAME = "Moment trim buttons";

    private static final String PREF = "moment.trim_buttons";
    private static final String PREF_END_PREVIEW = "moment.end_preview";
    private static final String PREF_END_PREVIEW_LEAD = "moment.end_preview_lead";

    /** After the end moves, the preview plays from this many seconds before the new end (editor setting). */
    private static final int END_PREVIEW_LEAD_DEFAULT_SEC = 5;
    private static final int END_PREVIEW_LEAD_MIN_SEC = 1;
    private static final int END_PREVIEW_LEAD_MAX_SEC = 5;
    /** Waiting for JS's seek of the drag to settle: given up after this long since the drag. */
    private static final long END_PREVIEW_TIMEOUT_MS = 4000;
    private static final long END_PREVIEW_TICK_MS = 100;
    /**
     * No paused=true seen after the drag (JS's seek state never reached the view, or the prop was
     * already true at the drag): seek once the step has been done and the preview playing this long.
     */
    private static final long END_PREVIEW_QUIET_MS = 600;

    /** The chip: "01:02 ~ 01:32 (30초", hours only when there are any; no closing parenthesis. */
    private static final Pattern CHIP = Pattern.compile(
            "^((?:\\d+:)?\\d{1,2}:\\d{2}) ~ ((?:\\d+:)?\\d{1,2}:\\d{2}) \\((\\d+)초\\)?$");

    /** Editor constants (dp, seconds). Bundle 3.124.0 module at hasm 620339–620368. */
    private static final float HANDLE_WIDTH_DP = 16;
    private static final float TRACK_HEIGHT_DP = 44;
    private static final float TRACK_PADDING_DP = 32;
    private static final float VIEWPORT_SEC = 120;
    private static final float EDGE_VERTICAL_TOL_DP = 80;
    /** How far below the track a paused-auto-scroll drag is passed to the app. */
    private static final float EDGE_SHIFT_DP = EDGE_VERTICAL_TOL_DP + 40;
    /** Touch point outside the handle, within its hit slop (14dp), clear of the playhead's box. */
    private static final float HANDLE_TOUCH_OUTSIDE_DP = 7;

    /** Chip polling after a drag: the chip re-renders through JS, slowly on a loaded device. */
    private static final long POLL_MS = 150;
    private static final long CHANGE_TIMEOUT_MS = 2000;
    /** App limits on the selection (MIN_MOMENT_DURATION_SEC, VIEWPORT_SEC; save clamps to them). */
    private static final int MIN_SPAN_SEC = 10;
    private static final int MAX_SPAN_SEC = 120;
    private static final long RECHECK_MS = 250;

    private static volatile Boolean available;
    /** Clip views created so far (weak). */
    private static final List<WeakReference<View>> clips = new ArrayList<>();
    /** The installed touch filter, if any (one main activity window). */
    private static WeakReference<TouchFilter> installedFilter = new WeakReference<>(null);
    /** Edge auto-scroll paused: temporary, for the lifetime of the process. */
    private static volatile boolean edgeScrollPaused;

    private MomentTrim() {
    }

    // ---- settings ----

    /** Whether the Moment trim buttons patch was applied to this app. */
    public static boolean isAvailable() {
        Boolean value = available;
        if (value == null) {
            value = PatchSettings.getAppliedPatchList().contains(PATCH_NAME);
            available = value;
        }
        return value;
    }

    /** The setting on the patch settings screen. On by default. */
    public static boolean isOn() {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs == null || prefs.getBoolean(PREF, true);
    }

    public static boolean setOn(boolean on) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return false;
        if (!prefs.edit().putBoolean(PREF, on).commit()) {
            prefs.edit().putBoolean(PREF, !on).apply();
            return false;
        }
        return true;
    }

    /** The switch in the editor: after the end moves, play the preview from just before it. On by default. */
    public static boolean isEndPreviewOn() {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs == null || prefs.getBoolean(PREF_END_PREVIEW, true);
    }

    private static boolean setEndPreviewOn(boolean on) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return false;
        if (!prefs.edit().putBoolean(PREF_END_PREVIEW, on).commit()) {
            prefs.edit().putBoolean(PREF_END_PREVIEW, !on).apply();
            return false;
        }
        return true;
    }

    /** Seconds before the new end the preview plays from, {@value #END_PREVIEW_LEAD_MIN_SEC} to {@value #END_PREVIEW_LEAD_MAX_SEC}. */
    public static int endPreviewLeadSec() {
        SharedPreferences prefs = PatchSettings.prefs();
        int value = prefs == null ? END_PREVIEW_LEAD_DEFAULT_SEC
                : prefs.getInt(PREF_END_PREVIEW_LEAD, END_PREVIEW_LEAD_DEFAULT_SEC);
        return Math.max(END_PREVIEW_LEAD_MIN_SEC, Math.min(END_PREVIEW_LEAD_MAX_SEC, value));
    }

    private static boolean setEndPreviewLeadSec(int seconds) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return false;
        int previous = endPreviewLeadSec();
        if (!prefs.edit().putInt(PREF_END_PREVIEW_LEAD, seconds).commit()) {
            prefs.edit().putInt(PREF_END_PREVIEW_LEAD, previous).apply();
            return false;
        }
        return true;
    }

    // ---- injection ----

    /**
     * Injection point: end of the {@code LaftelClipView(Context, AppContext)} constructor.
     * The moment editor's preview is a clip view; feed and loop clips also come here.
     */
    public static void onClipViewCreated(Object view) {
        try {
            if (!(view instanceof View)) return;
            View clip = (View) view;
            Utils.runOnMainThread(() -> track(clip));
        } catch (Throwable ex) {
            Utils.logException("Moment trim: onClipViewCreated failure", ex);
        }
    }

    /**
     * Injection point: start of {@code LaftelClipView.setPaused(boolean)}, before the view stores
     * the prop. In the moment editor JS sets it to {@code status.type !== "playing"}.
     */
    public static void onClipPausedSet(Object view, boolean paused) {
        try {
            if (!(view instanceof View) || !isAvailable()) return;
            View clip = (View) view;
            Utils.runOnMainThread(() -> {
                try {
                    Host host = Host.find(clip.getRootView());
                    if (host != null) host.onClipPaused(clip, paused);
                } catch (Throwable ex) {
                    Utils.logException("Moment trim: onClipPaused failure", ex);
                }
            });
        } catch (Throwable ex) {
            Utils.logException("Moment trim: onClipPausedSet failure", ex);
        }
    }

    private static void track(View clip) {
        try {
            if (!isAvailable() && !Bookmarks.isAvailable()) return;
            synchronized (clips) {
                clips.add(new WeakReference<>(clip));
            }
            clip.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    install(v);
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    Host host = Host.find(v.getRootView());
                    if (host != null) host.update();
                }
            });
            if (clip.isAttachedToWindow()) install(clip);
        } catch (Throwable ex) {
            Utils.logException("Moment trim: track failure", ex);
        }
    }

    private static void install(View clip) {
        try {
            View root = clip.getRootView();
            View content = root.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) return;
            Host host = Host.find(root);
            if (host == null) {
                host = new Host((ViewGroup) content, root);
                Utils.logInfo("Moment trim installed");
            }
            host.update();
        } catch (Throwable ex) {
            Utils.logException("Moment trim: install failure", ex);
        }
    }

    // ---- editor state read from the view tree ----

    /** What the editor shows right now. */
    static final class Editor {
        View chip;
        int startSec;
        int endSec;
        View startHandle;
        View endHandle;
        /** Window bounds of the handles' row (the track): left, top, right, bottom. */
        int[] track;
    }

    /** Seconds of "mm:ss" or "h:mm:ss". */
    private static int parseTime(String text) {
        String[] parts = text.split(":");
        int seconds = 0;
        for (String part : parts) seconds = seconds * 60 + Integer.parseInt(part);
        return seconds;
    }

    /** Text of a text view (React Native text is an AppCompatTextView; device dump viewtree-2). */
    private static String textOf(View view) {
        if (!(view instanceof TextView)) return null;
        CharSequence text = ((TextView) view).getText();
        return text == null ? null : text.toString();
    }

    /**
     * Whether a clip view shaped like the editor's preview is on screen in root: narrower than the
     * window, about 16:9 (device dump: 960x540 in a 1080 wide window). Feed and loop clips fill
     * the screen, so the tree is not scanned for the editor while they play.
     */
    public static boolean hasEditorPreview(View root) {
        return editorPreview(root) != null;
    }

    /** The editor's preview clip view in root (see {@link #hasEditorPreview}), or null. */
    static View editorPreview(View root) {
        synchronized (clips) {
            java.util.Iterator<WeakReference<View>> it = clips.iterator();
            while (it.hasNext()) {
                View clip = it.next().get();
                if (clip == null) {
                    it.remove();
                    continue;
                }
                if (!clip.isAttachedToWindow() || clip.getRootView() != root || !clip.isShown()) continue;
                int w = clip.getWidth();
                int h = clip.getHeight();
                if (w <= 0 || h <= 0 || w >= root.getWidth()) continue;
                float ratio = w / (float) h;
                if (Math.abs(ratio - 16f / 9f) < 0.12f) return clip;
            }
        }
        return null;
    }

    // ---- the overlay of one window ----

    static final class Host implements ViewTreeObserver.OnGlobalLayoutListener,
            ViewTreeObserver.OnPreDrawListener {

        private final View root;
        private final ViewGroup content;
        private final FrameLayout layer;
        private final LinearLayout panel;
        /** The trim buttons row (Moment trim buttons patch). */
        private final LinearLayout trimRow;
        private final TextView edgeSwitch;
        private final SwitchDrawable edgeTrack;
        /** The end preview row: its switch, then the seconds with - and + buttons. */
        private final LinearLayout endPreviewRow;
        /** After the end moves, play the preview from just before the new end. */
        private final TextView endPreviewSwitch;
        private final SwitchDrawable endPreviewTrack;
        private final TextView leadLess;
        private final TextView leadText;
        private final TextView leadMore;
        /** The episode's playback bookmarks (Playback bookmarks patch), display only. */
        private final TextView bookmarkRow;
        private final float density;
        private final int touchSlop;

        private WeakReference<View> chipView = new WeakReference<>(null);
        private long checkedAt;
        private int geometry;
        private boolean busy;
        private String hidReason;

        /**
         * End preview of the current end step: the preview clip, armed until it fires, is given up
         * or another step starts. Fires once the step is done and JS's seek of the last drag
         * settled (paused prop true since that drag, then false).
         */
        private WeakReference<View> endClip = new WeakReference<>(null);
        private boolean endArmed;
        /** Bumped on every arm and disarm: ticks of an earlier arm stop. */
        private int endGeneration;
        private long endDragAt;
        /** paused=true seen after the last drag. */
        private boolean endSawPause;
        /** paused=false seen after that (JS's seek of the drag settled). */
        private boolean endSettled;
        private boolean endStepDone;
        private long endStepDoneAt;
        private int endStartSec;
        private int endEndSec;
        /** Switch rows left out because the panel does not fit the window: 0 none, 1 end preview, 2 both. */
        private int compact;
        /** The seconds and their buttons left out of the end preview row: too wide for the window. */
        private boolean leadOmitted;

        /** A synthetic touch of a step is being dispatched. */
        private boolean dispatching;

        /** A user drag that started on a trim handle is being moved below the track. */
        private boolean shifting;
        private float shiftY;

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
            touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();

            layer = new FrameLayout(context);
            layer.setTag(this);
            layer.setClickable(false);
            layer.setFocusable(false);
            layer.setVisibility(View.GONE);

            panel = new LinearLayout(context);
            panel.setOrientation(LinearLayout.VERTICAL);
            panel.setGravity(Gravity.CENTER_HORIZONTAL);
            LinearLayout row = new LinearLayout(context);
            trimRow = row;
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.addView(label(context, "시작"));
            row.addView(button(context, "-1s", "시작 1초 앞으로 당기기", true, -1));
            row.addView(button(context, "+1s", "시작 1초 뒤로 밀기", true, 1));
            View gap = new View(context);
            row.addView(gap, new LinearLayout.LayoutParams(dp(12), 1));
            row.addView(label(context, "끝"));
            row.addView(button(context, "-1s", "끝 1초 앞으로 당기기", false, -1));
            row.addView(button(context, "+1s", "끝 1초 뒤로 밀기", false, 1));
            // (A vertical LinearLayout gives children MATCH_PARENT width by default; the row was then
            // squeezed to the switch's width and the end buttons got 0 px: trim-1 D1.)
            panel.addView(row, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            edgeSwitch = pill(context, "가장자리 자동 스크롤");
            edgeTrack = switchTrack(edgeSwitch);
            SwitchDrawable.announceAsSwitch(edgeSwitch, () -> !edgeScrollPaused);
            edgeSwitch.setOnClickListener(v -> {
                try {
                    edgeScrollPaused = !edgeScrollPaused;
                    updateFilter();
                    Utils.logInfo("Moment trim: edge auto-scroll " + (edgeScrollPaused ? "paused" : "on"));
                } catch (Throwable ex) {
                    edgeScrollPaused = false;
                    Utils.logException("Moment trim: edge switch failure", ex);
                }
                refreshSwitch();
            });
            LinearLayout.LayoutParams switchParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            switchParams.topMargin = dp(6);
            panel.addView(edgeSwitch, switchParams);
            endPreviewRow = new LinearLayout(context);
            endPreviewRow.setOrientation(LinearLayout.HORIZONTAL);
            endPreviewRow.setGravity(Gravity.CENTER_VERTICAL);
            endPreviewSwitch = pill(context, "끝 이동 후 재생");
            endPreviewTrack = switchTrack(endPreviewSwitch);
            SwitchDrawable.announceAsSwitch(endPreviewSwitch, MomentTrim::isEndPreviewOn);
            endPreviewSwitch.setOnClickListener(v -> {
                try {
                    boolean on = !isEndPreviewOn();
                    if (!setEndPreviewOn(on)) toast("설정을 저장하지 못했어요.");
                    if (!isEndPreviewOn()) disarmEnd("switch off");
                    Utils.logInfo("Moment trim: end preview " + (isEndPreviewOn() ? "on" : "off"));
                } catch (Throwable ex) {
                    Utils.logException("Moment trim: end preview switch failure", ex);
                }
                refreshSwitch();
            });
            endPreviewRow.addView(endPreviewSwitch);
            leadLess = leadButton(context, "−", -1);
            endPreviewRow.addView(leadLess);
            leadText = label(context, "");
            leadText.setPadding(dp(2), 0, dp(8), 0);
            endPreviewRow.addView(leadText);
            leadMore = leadButton(context, "+", 1);
            endPreviewRow.addView(leadMore);
            LinearLayout.LayoutParams endPreviewParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            endPreviewParams.topMargin = dp(6);
            panel.addView(endPreviewRow, endPreviewParams);
            refreshSwitch();
            bookmarkRow = new TextView(context);
            bookmarkRow.setTextColor(0xFFFFFFFF);
            bookmarkRow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            bookmarkRow.setLineSpacing(0, 1.2f);
            bookmarkRow.setGravity(Gravity.CENTER);
            bookmarkRow.setMaxLines(3);
            bookmarkRow.setEllipsize(android.text.TextUtils.TruncateAt.END);
            bookmarkRow.setPadding(dp(12), dp(6), dp(12), dp(6));
            GradientDrawable bookmarkShape = new GradientDrawable();
            bookmarkShape.setColor(0xE6333333);
            bookmarkShape.setCornerRadius(14 * density);
            bookmarkRow.setBackground(bookmarkShape);
            bookmarkRow.setVisibility(View.GONE);
            LinearLayout.LayoutParams bookmarkParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            bookmarkParams.topMargin = dp(8);
            panel.addView(bookmarkRow, bookmarkParams);
            layer.addView(panel, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.START));

            content.addView(layer, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            ViewTreeObserver observer = root.getViewTreeObserver();
            observer.addOnGlobalLayoutListener(this);
            observer.addOnPreDrawListener(this);
        }

        private void dispose() {
            layer.setVisibility(View.GONE);
            ViewTreeObserver observer = root.getViewTreeObserver();
            observer.removeOnGlobalLayoutListener(this);
            observer.removeOnPreDrawListener(this);
            ViewParent parent = layer.getParent();
            if (parent instanceof ViewGroup) ((ViewGroup) parent).removeView(layer);
        }

        private void refreshSwitch() {
            boolean edgeOn = !edgeScrollPaused;
            edgeTrack.setOn(edgeOn);
            edgeSwitch.setTextColor(edgeOn ? 0xFFFFFFFF : 0xB3FFFFFF);
            // (The state is announced with the switch role: announceAsSwitch.)
            edgeSwitch.setContentDescription("가장자리 자동 스크롤");
            boolean endOn = isEndPreviewOn();
            int lead = endPreviewLeadSec();
            endPreviewTrack.setOn(endOn);
            endPreviewSwitch.setTextColor(endOn ? 0xFFFFFFFF : 0xB3FFFFFF);
            endPreviewSwitch.setContentDescription("끝 이동 후 " + lead + "초 전부터 재생");
            String text = lead + "초 전부터";
            if (!text.contentEquals(leadText.getText())) leadText.setText(text);
            leadText.setContentDescription("끝 " + lead + "초 전부터 재생");
            // Still adjustable while the switch is off, only dimmed.
            leadText.setAlpha(endOn ? 1f : 0.6f);
            setLeadButton(leadLess, lead > END_PREVIEW_LEAD_MIN_SEC, endOn);
            setLeadButton(leadMore, lead < END_PREVIEW_LEAD_MAX_SEC, endOn);
        }

        private static void setLeadButton(TextView button, boolean enabled, boolean on) {
            button.setEnabled(enabled);
            button.setAlpha(!enabled ? 0.35f : on ? 1f : 0.6f);
        }

        @Override
        public void onGlobalLayout() {
            update();
        }

        @Override
        public boolean onPreDraw() {
            // JS state changes (handles move, sheets slide) often redraw without a layout pass.
            if (layer.getVisibility() != View.VISIBLE && !hasEditorPreview(root)) return true;
            long now = SystemClock.uptimeMillis();
            if (now - checkedAt >= RECHECK_MS || geometry != currentGeometry()) update();
            return true;
        }

        private int currentGeometry() {
            View chip = chipView.get();
            if (chip == null || !chip.isAttachedToWindow()) return 0;
            int[] at = new int[2];
            chip.getLocationInWindow(at);
            return at[0] * 31 + at[1];
        }

        void update() {
            try {
                checkedAt = SystemClock.uptimeMillis();
                if (layer.getParent() != content || content.getParent() == null) {
                    dispose();
                    return;
                }
                boolean trim = isAvailable() && isOn();
                String bookmarks = bookmarkText();
                Editor editor = (trim || bookmarks != null) && hasEditorPreview(root) ? readEditor() : null;
                geometry = currentGeometry();
                if (editor == null) {
                    hide();
                    return;
                }
                showRows(trim, bookmarks);
                place(editor);
            } catch (Throwable ex) {
                Utils.logException("Moment trim: update failure", ex);
                hide();
            }
        }

        private void hide() {
            if (layer.getVisibility() != View.GONE) layer.setVisibility(View.GONE);
            if (endArmed) disarmEnd("editor hidden");
            setFilterActive(false);
        }

        /**
         * The bookmarks line for the editor, or null when it is not shown: the episode is the one
         * the player page below the editor last loaded (the editor is opened from it).
         */
        private String bookmarkText() {
            if (!Bookmarks.isAvailable() || !Bookmarks.isMomentOn()) return null;
            String summary = Bookmarks.summary(Bookmarks.lastPlayedEpisode());
            return summary == null ? null : "북마크  " + summary;
        }

        private void showRows(boolean trim, String bookmarks) {
            int trimVisibility = trim ? View.VISIBLE : View.GONE;
            if (trimRow.getVisibility() != trimVisibility) trimRow.setVisibility(trimVisibility);
            showPills(trim);
            if (bookmarks == null) {
                if (bookmarkRow.getVisibility() != View.GONE) bookmarkRow.setVisibility(View.GONE);
            } else {
                // (setMaxWidth always requests a layout: only on a change, or update() loops.)
                int maxWidth = root.getWidth() - dp(32);
                if (bookmarkRow.getMaxWidth() != maxWidth) bookmarkRow.setMaxWidth(maxWidth);
                if (!bookmarks.contentEquals(bookmarkRow.getText())) {
                    bookmarkRow.setText(bookmarks);
                    bookmarkRow.setContentDescription(bookmarks);
                }
                if (bookmarkRow.getVisibility() != View.VISIBLE) bookmarkRow.setVisibility(View.VISIBLE);
            }
            // (Only the bookmark line: no top margin above it.)
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) bookmarkRow.getLayoutParams();
            int margin = trim ? dp(8) : 0;
            if (params.topMargin != margin) {
                params.topMargin = margin;
                bookmarkRow.setLayoutParams(params);
            }
        }

        private void showPills(boolean trim) {
            int edgeVisibility = trim && compact < 2 ? View.VISIBLE : View.GONE;
            int endVisibility = trim && compact < 1 ? View.VISIBLE : View.GONE;
            if (edgeSwitch.getVisibility() != edgeVisibility) edgeSwitch.setVisibility(edgeVisibility);
            if (endPreviewRow.getVisibility() != endVisibility) endPreviewRow.setVisibility(endVisibility);
            int leadVisibility = leadOmitted ? View.GONE : View.VISIBLE;
            for (View view : new View[]{leadLess, leadText, leadMore}) {
                if (view.getVisibility() != leadVisibility) view.setVisibility(leadVisibility);
            }
        }

        /** Height of a switch row in the panel, top margin included, whether it is shown or not. */
        private int pillHeight(View pill, int spec) {
            pill.measure(spec, spec);
            return pill.getMeasuredHeight() + ((ViewGroup.MarginLayoutParams) pill.getLayoutParams()).topMargin;
        }

        /** Width of a view (measured), margins included. */
        private static int pillWidth(View pill) {
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) pill.getLayoutParams();
            return pill.getMeasuredWidth() + params.leftMargin + params.rightMargin;
        }

        /** Width of a row with all its children shown (a GONE child is not measured by its row). */
        private static int fullRowWidth(ViewGroup row, int spec) {
            int width = row.getPaddingLeft() + row.getPaddingRight();
            for (int i = 0; i < row.getChildCount(); i++) {
                View child = row.getChildAt(i);
                child.measure(spec, spec);
                width += pillWidth(child);
            }
            return width;
        }

        private void hidden(String reason) {
            if (reason != null && !reason.equals(hidReason)) {
                hidReason = reason;
                Utils.logDebug("Moment trim: " + reason);
            }
        }

        /** The editor on screen (chip and both handles), or null. */
        Editor readEditor() {
            Editor editor = new Editor();
            View chip = chipView.get();
            if (chip == null || !chip.isShown() || !readChip(chip, editor)) {
                chip = findChip(root, editor);
                chipView = new WeakReference<>(chip);
                if (chip == null) return null; // Not the editor (feed, loop): no log.
            }
            editor.chip = chip;
            List<View> handles = new ArrayList<>();
            collectHandles(root, handles);
            View start = null;
            View end = null;
            for (View candidate : handles) {
                for (View other : handles) {
                    if (candidate == other || candidate.getParent() != other.getParent()) continue;
                    if (leftOf(candidate) < leftOf(other)) {
                        start = candidate;
                        end = other;
                    }
                }
                if (start != null) break;
            }
            if (start == null) {
                hidden("editor without two trim handles (" + handles.size() + " candidates)");
                return null;
            }
            editor.startHandle = start;
            editor.endHandle = end;
            int[] s = new int[2];
            start.getLocationInWindow(s);
            View parent = (View) start.getParent();
            int[] p = new int[2];
            parent.getLocationInWindow(p);
            int trackLeft = parent.getWidth() >= root.getWidth() * 0.7f ? p[0] : 0;
            int trackRight = parent.getWidth() >= root.getWidth() * 0.7f ? p[0] + parent.getWidth() : root.getWidth();
            editor.track = new int[]{trackLeft, s[1], trackRight, s[1] + start.getHeight()};
            return editor;
        }

        private boolean readChip(View view, Editor editor) {
            String text = textOf(view);
            if (text == null) return false;
            Matcher m = CHIP.matcher(text.trim());
            if (!m.matches()) return false;
            editor.startSec = parseTime(m.group(1));
            editor.endSec = parseTime(m.group(2));
            return true;
        }

        private View findChip(View view, Editor editor) {
            if (view == layer || view.getVisibility() != View.VISIBLE) return null;
            if (!(view instanceof ViewGroup)) {
                return view.isShown() && readChip(view, editor) ? view : null;
            }
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View hit = findChip(group.getChildAt(i), editor);
                if (hit != null) return hit;
            }
            return null;
        }

        /** Views of the trim handle's size (16 x 44dp) with a background. */
        private void collectHandles(View view, List<View> out) {
            if (view == layer || view.getVisibility() != View.VISIBLE) return;
            int w = view.getWidth();
            int h = view.getHeight();
            if (Math.abs(w - HANDLE_WIDTH_DP * density) <= 2 * density
                    && Math.abs(h - TRACK_HEIGHT_DP * density) <= 3 * density
                    && view.getBackground() != null && view.isShown()) {
                out.add(view);
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) collectHandles(group.getChildAt(i), out);
            }
        }

        private static int leftOf(View view) {
            int[] at = new int[2];
            view.getLocationInWindow(at);
            return at[0];
        }

        /** Below the track, centered. Hidden when it would leave the window. */
        private void place(Editor editor) {
            int[] layerAt = new int[2];
            layer.getLocationInWindow(layerAt);
            int spec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
            panel.measure(spec, spec);
            int top = editor.track[3] + dp(12);
            if (trimRow.getVisibility() == View.VISIBLE) {
                // Leave out the switches, the end preview row first, rather than hide the buttons;
                // take them back when they fit again (short, narrow or split-screen windows).
                int edge = pillHeight(edgeSwitch, spec);
                int end = pillHeight(endPreviewRow, spec);
                int base = panel.getMeasuredHeight()
                        - (edgeSwitch.getVisibility() == View.VISIBLE ? edge : 0)
                        - (endPreviewRow.getVisibility() == View.VISIBLE ? end : 0);
                int room = root.getHeight() - top;
                // Narrow windows: the seconds go first, then the switches (side margins as the bookmark line).
                int wide = root.getWidth() - dp(32);
                boolean edgeFits = pillWidth(edgeSwitch) <= wide;
                int rowWidth = fullRowWidth(endPreviewRow, spec);
                endPreviewSwitch.measure(spec, spec);
                boolean endFits = edgeFits && pillWidth(endPreviewSwitch) <= wide;
                boolean omitLead = rowWidth > wide;
                int level = endFits && base + edge + end <= room ? 0 : edgeFits && base + edge <= room ? 1 : 2;
                if (level != compact || omitLead != leadOmitted) {
                    compact = level;
                    leadOmitted = omitLead;
                    showPills(true);
                    Utils.logDebug("Moment trim: switches left out " + level + (omitLead ? ", seconds left out" : ""));
                }
                panel.measure(spec, spec);
            }
            int width = panel.getMeasuredWidth();
            int height = panel.getMeasuredHeight();
            int left = (root.getWidth() - width) / 2;
            if (width > root.getWidth()) {
                // The button row itself is wider than the window (very large text on a narrow screen).
                hidden("buttons wider than the window");
                hide();
                return;
            }
            if (top + height > root.getHeight()) {
                hidden("no room below the track");
                hide();
                return;
            }
            // Shown: a later reason to hide is logged again (each reason once while it lasts).
            hidReason = null;
            panel.setTranslationX(left - layerAt[0]);
            panel.setTranslationY(top - layerAt[1]);
            if (app.laftel.extension.player.PlayerOverlay.needsFront(content, layer)) layer.bringToFront();
            if (layer.getVisibility() != View.VISIBLE) {
                layer.setVisibility(View.VISIBLE);
                Utils.logDebug("Moment trim: buttons shown");
            }
            updateFilter();
        }

        /** The touch filter is on while the edge pause or an end preview needs it and the buttons are shown. */
        private void updateFilter() {
            setFilterActive(layer.getVisibility() == View.VISIBLE && trimRow.getVisibility() == View.VISIBLE
                    && (edgeScrollPaused || endArmed));
        }

        // ---- stepping ----

        private void step(boolean start, int seconds) {
            if (busy || shifting) return;
            Editor editor = readEditor();
            if (editor == null) return;
            int was = start ? editor.startSec : editor.endSec;
            int newStart = editor.startSec + (start ? seconds : 0);
            int newEnd = editor.endSec + (start ? 0 : seconds);
            // Known limits: no drag, say why at once.
            if (newStart < 0) {
                toast("더 앞으로 옮길 수 없어요.");
                return;
            }
            if (newEnd - newStart < MIN_SPAN_SEC) {
                toast("모먼트는 " + MIN_SPAN_SEC + "초보다 짧을 수 없어요.");
                return;
            }
            if (newEnd - newStart > MAX_SPAN_SEC) {
                toast("모먼트는 " + MAX_SPAN_SEC / 60 + "분보다 길 수 없어요.");
                return;
            }
            busy = true;
            if (endArmed) disarmEnd("another step");
            if (!start && isEndPreviewOn()) armEnd();
            if (!drag(editor, start, seconds, true)) {
                busy = false;
                disarmEnd(null);
                return;
            }
            int expected = was + seconds;
            long now = SystemClock.uptimeMillis();
            layer.postDelayed(() -> poll(start, seconds, expected, was, was, 0, now), POLL_MS);
        }

        /**
         * Waits until the chip shows a new value for the side (it re-renders through JS), then
         * checks it. Attempt 0 unchanged after the timeout: the touch may have been taken by
         * another view, so the handle's middle is tried once. A wrong value: one correction drag.
         * Still unchanged: the handle is at a limit the app does not show (video end, visible part
         * of the timeline).
         */
        private void poll(boolean start, int seconds, int expected, int origin, int was, int attempt, long since) {
            try {
                Editor now = readEditor();
                if (now == null) {
                    busy = false;
                    disarmEnd(null);
                    return;
                }
                int got = start ? now.startSec : now.endSec;
                long waited = SystemClock.uptimeMillis() - since;
                if (got == was && waited < CHANGE_TIMEOUT_MS) {
                    layer.postDelayed(() -> poll(start, seconds, expected, origin, was, attempt, since), POLL_MS);
                    return;
                }
                Utils.logDebug("Moment trim: " + (start ? "start " : "end ") + was + " -> " + got
                        + " (wanted " + expected + ", attempt " + attempt + ", " + waited + " ms)");
                if (got == expected) {
                    busy = false;
                    endStepFinished(now);
                    return;
                }
                int next;
                boolean outside;
                if (got == was) {
                    if (attempt > 0 && got != origin) {
                        // The correction drag missed, but the side did move: keep that.
                        busy = false;
                        endStepFinished(now);
                        return;
                    }
                    if (attempt > 0) {
                        busy = false;
                        disarmEnd(null);
                        toast(seconds > 0 ? "더 뒤로 옮길 수 없어요." : "더 앞으로 옮길 수 없어요.");
                        return;
                    }
                    next = expected - got;
                    outside = false;
                } else {
                    if (attempt >= 2) {
                        busy = false;
                        endStepFinished(now);
                        return;
                    }
                    next = expected - got;
                    outside = true;
                }
                if (!drag(now, start, next, outside)) {
                    busy = false;
                    disarmEnd(null);
                    return;
                }
                long restart = SystemClock.uptimeMillis();
                layer.postDelayed(() -> poll(start, seconds, expected, origin, got, attempt + 1, restart), POLL_MS);
            } catch (Throwable ex) {
                busy = false;
                disarmEnd(null);
                Utils.logException("Moment trim: poll failure", ex);
            }
        }

        /** Pixels per second of the timeline: the track's inner width over the visible 120 s. */
        private float pxPerSecond(Editor editor) {
            float formula = (editor.track[2] - editor.track[0] - TRACK_PADDING_DP * 2 * density) / VIEWPORT_SEC;
            // A source shorter than 120 s is shown whole: calibrate from the selection instead.
            int span = editor.endSec - editor.startSec;
            if (span >= 10) {
                int startRight = leftOf(editor.startHandle) + editor.startHandle.getWidth();
                int endLeft = leftOf(editor.endHandle);
                float measured = (endLeft - startRight) / (float) span;
                if (formula <= 0 || Math.abs(measured / formula - 1) > 0.12f) return measured;
            }
            return formula;
        }

        /**
         * Drags a handle by seconds with synthetic touches dispatched to the window in one go.
         * outside: touch the handle's outer side within its hit slop (clear of the playhead's
         * touch box, which overlaps the start handle); else its middle.
         */
        private boolean drag(Editor editor, boolean start, int seconds, boolean outside) {
            float perSecond = pxPerSecond(editor);
            if (perSecond <= 0) return false;
            View handle = start ? editor.startHandle : editor.endHandle;
            int[] at = new int[2];
            handle.getLocationInWindow(at);
            float x;
            if (outside) {
                x = start ? at[0] - HANDLE_TOUCH_OUTSIDE_DP * density
                        : at[0] + handle.getWidth() + HANDLE_TOUCH_OUTSIDE_DP * density;
            } else {
                x = at[0] + handle.getWidth() / 2f;
            }
            float y = at[1] + handle.getHeight() / 2f;
            float activateY = y + touchSlop + 2 * density;
            float dx = seconds * perSecond;
            long downTime = SystemClock.uptimeMillis();
            if (endArmed && !start) {
                // A new JS seek follows this drag: only its own pause and settle count.
                endDragAt = downTime;
                endSawPause = false;
                endSettled = false;
            }
            dispatch(downTime, downTime, MotionEvent.ACTION_DOWN, x, y);
            dispatch(downTime, downTime + 16, MotionEvent.ACTION_MOVE, x, activateY);
            dispatch(downTime, downTime + 32, MotionEvent.ACTION_MOVE, x + dx, activateY);
            dispatch(downTime, downTime + 48, MotionEvent.ACTION_UP, x + dx, activateY);
            Utils.logDebug("Moment trim: drag " + (start ? "start" : "end") + " by " + seconds + " s = "
                    + dx + " px at " + x + "," + y + (outside ? " (outside)" : " (middle)"));
            return true;
        }

        private void dispatch(long downTime, long eventTime, int action, float x, float y) {
            MotionEvent.PointerProperties properties = new MotionEvent.PointerProperties();
            properties.id = 0;
            properties.toolType = MotionEvent.TOOL_TYPE_FINGER;
            MotionEvent.PointerCoords coords = new MotionEvent.PointerCoords();
            coords.x = x;
            coords.y = y;
            coords.pressure = 1;
            coords.size = 1;
            MotionEvent event = MotionEvent.obtain(downTime, eventTime, action, 1,
                    new MotionEvent.PointerProperties[]{properties}, new MotionEvent.PointerCoords[]{coords},
                    0, 0, 1, 1, 0, 0, InputDevice.SOURCE_TOUCHSCREEN, 0);
            // (The decor view passes it through the window callback, so the touch filter sees it.)
            dispatching = true;
            try {
                root.dispatchTouchEvent(event);
            } finally {
                dispatching = false;
                event.recycle();
            }
        }

        // ---- end preview ----

        private void armEnd() {
            View clip = editorPreview(root);
            if (!(clip instanceof ClipAccess)) {
                Utils.logDebug("Moment trim: no preview clip to seek");
                return;
            }
            Activity activity = activityOf(content.getContext());
            if (activity == null || activity.getWindow() == null || activity.getWindow().getDecorView() != root) {
                // No touch filter there, so a touch of the user could not cancel it.
                Utils.logDebug("Moment trim: editor not in the activity window, no end preview");
                return;
            }
            endClip = new WeakReference<>(clip);
            endArmed = true;
            int generation = ++endGeneration;
            endDragAt = SystemClock.uptimeMillis();
            endSawPause = false;
            endSettled = false;
            endStepDone = false;
            // A touch of the user cancels it (the touch filter tells it from our synthetic drags).
            updateFilter();
            layer.postDelayed(() -> endTick(generation), END_PREVIEW_TICK_MS);
        }

        private void disarmEnd(String reason) {
            if (!endArmed) return;
            endArmed = false;
            endGeneration++;
            if (reason != null) Utils.logDebug("Moment trim: end preview cancelled (" + reason + ")");
            updateFilter();
        }

        /** The end step is over and the chip shows the editor's new selection. */
        private void endStepFinished(Editor editor) {
            if (!endArmed) return;
            endStepDone = true;
            endStepDoneAt = SystemClock.uptimeMillis();
            endStartSec = editor.startSec;
            endEndSec = editor.endSec;
            // JS rendered the drag by now: paused now is the drag's edit or seek, not an earlier state.
            View clip = endClip.get();
            if (clip instanceof ClipAccess && ((ClipAccess) clip).patch_isPaused()) {
                endSawPause = true;
                endSettled = false;
            }
        }

        /** The paused prop of a clip view in this window is being set (before the view stores it). */
        void onClipPaused(View clip, boolean paused) {
            if (!endArmed || clip != endClip.get()) return;
            if (paused) {
                endSawPause = true;
                endSettled = false;
            } else if (endSawPause) {
                endSettled = true;
            }
        }

        /** Checks the armed end preview every 100 ms until it seeks or is given up. */
        private void endTick(int generation) {
            try {
                if (generation != endGeneration || !endArmed) return;
                long now = SystemClock.uptimeMillis();
                View clip = endClip.get();
                if (now - endDragAt > END_PREVIEW_TIMEOUT_MS) {
                    disarmEnd("timed out, paused " + endSawPause + ", settled " + endSettled);
                    return;
                }
                if (!(clip instanceof ClipAccess) || clip != editorPreview(root)) {
                    disarmEnd("preview gone");
                    return;
                }
                ClipAccess access = (ClipAccess) clip;
                boolean settled = endSettled
                        || (!endSawPause && endStepDone && now - endStepDoneAt >= END_PREVIEW_QUIET_MS);
                // Not while JS edits, seeks or is paused, nor while a seek is pending natively: the
                // editor's seek queue would miss its settle event and stay paused.
                if (!endStepDone || !settled || access.patch_isPaused() || access.patch_hasPendingSeek()) {
                    layer.postDelayed(() -> endTick(generation), END_PREVIEW_TICK_MS);
                    return;
                }
                Editor editor = readEditor();
                if (editor == null || editor.startSec != endStartSec || editor.endSec != endEndSec) {
                    disarmEnd("selection changed");
                    return;
                }
                String how = endSettled ? "settled" : "quiet";
                long since = now - endDragAt;
                disarmEnd(null);
                int sec = Math.max(editor.startSec, editor.endSec - endPreviewLeadSec());
                access.patch_seekToMs(sec * 1000.0);
                Utils.logDebug("Moment trim: end preview from " + sec + " s (end " + editor.endSec + " s, "
                        + how + ", " + since + " ms)");
            } catch (Throwable ex) {
                disarmEnd(null);
                Utils.logException("Moment trim: end preview failure", ex);
            }
        }

        // ---- edge auto-scroll pause: touch filter on the window callback ----

        /**
         * Puts the touch filter on the window callback while the pause is on and the buttons are
         * shown, and takes it off otherwise. Off: removed if it is still on top of the callback
         * chain; if another SDK wrapped the window after it (Sentry wraps on resume and unwraps
         * only its own wrapper on top), it stays as an inert pass-through and is reused next time
         * instead of stacking a second one.
         */
        private void setFilterActive(boolean active) {
            TouchFilter existing = installedFilter.get();
            Activity activity = activityOf(content.getContext());
            Window window = activity == null ? null : activity.getWindow();
            if (!active) {
                if (existing == null) return;
                existing.active = false;
                if (window != null && existing.window.get() == window && window.getCallback() == existing.proxy) {
                    window.setCallback(existing.delegate);
                    installedFilter = new WeakReference<>(null);
                }
                return;
            }
            if (window == null) return;
            if (window.getDecorView() != root) {
                // The editor in another window (dialog): drags work, the pause does not.
                Utils.logDebug("Moment trim: editor not in the activity window, no edge pause");
                return;
            }
            if (existing != null && existing.window.get() == window) {
                existing.host = new WeakReference<>(this);
                existing.active = true;
                return;
            }
            Window.Callback current = window.getCallback();
            if (current == null) return;
            TouchFilter filter = new TouchFilter(current, window, this);
            Window.Callback proxy = (Window.Callback) Proxy.newProxyInstance(
                    Window.Callback.class.getClassLoader(), new Class<?>[]{Window.Callback.class}, filter);
            filter.proxy = proxy;
            window.setCallback(proxy);
            installedFilter = new WeakReference<>(filter);
        }

        /**
         * Returns the event to pass on (possibly a shifted copy the caller recycles), or the event
         * itself. While the pause is on and a single-finger drag started on a trim handle, its
         * moves are passed 120dp below the track so the edge auto-scroll does not arm.
         */
        MotionEvent filter(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                shifting = false;
                // (Our own panel: a step or the switch cancels it themselves.)
                if (endArmed && !dispatching && !onPanel(event.getX(), event.getY())) disarmEnd("touch");
                if (!edgeScrollPaused || busy || layer.getVisibility() != View.VISIBLE) return event;
                Editor editor = readEditor();
                if (editor == null || !onHandle(editor, event.getX(), event.getY())) return event;
                shifting = true;
                shiftY = editor.track[3] + EDGE_SHIFT_DP * density - event.getY();
                return event;
            }
            if (!shifting) return event;
            if (action == MotionEvent.ACTION_POINTER_DOWN || event.getPointerCount() != 1) {
                shifting = false;
                return event;
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) shifting = false;
            MotionEvent.PointerProperties properties = new MotionEvent.PointerProperties();
            event.getPointerProperties(0, properties);
            MotionEvent.PointerCoords coords = new MotionEvent.PointerCoords();
            event.getPointerCoords(0, coords);
            coords.y += shiftY;
            return MotionEvent.obtain(event.getDownTime(), event.getEventTime(), event.getAction(), 1,
                    new MotionEvent.PointerProperties[]{properties}, new MotionEvent.PointerCoords[]{coords},
                    event.getMetaState(), event.getButtonState(), event.getXPrecision(), event.getYPrecision(),
                    event.getDeviceId(), event.getEdgeFlags(), event.getSource(), event.getFlags());
        }

        /** Within our panel (window coordinates, as the decor view gets them). */
        private boolean onPanel(float x, float y) {
            if (layer.getVisibility() != View.VISIBLE) return false;
            int[] at = new int[2];
            panel.getLocationInWindow(at);
            return x >= at[0] && x < at[0] + panel.getWidth() && y >= at[1] && y < at[1] + panel.getHeight();
        }

        /** Within a handle's touch area: its bounds plus the 14dp hit slop left and right. */
        private boolean onHandle(Editor editor, float x, float y) {
            for (View handle : new View[]{editor.startHandle, editor.endHandle}) {
                int[] at = new int[2];
                handle.getLocationInWindow(at);
                float slop = 14 * density;
                if (x >= at[0] - slop && x <= at[0] + handle.getWidth() + slop
                        && y >= at[1] && y <= at[1] + handle.getHeight()) {
                    return true;
                }
            }
            return false;
        }

        // ---- views ----

        private TextView label(Context context, String text) {
            TextView view = new TextView(context);
            view.setText(text);
            view.setTextColor(0xFFFFFFFF);
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            view.setPadding(dp(4), 0, dp(6), 0);
            view.setShadowLayer(4 * density, 0, 0, 0xCC000000);
            return view;
        }

        private TextView button(Context context, String text, String description, boolean start, int seconds) {
            TextView view = pill(context, text);
            view.setContentDescription(description);
            view.setOnClickListener(v -> {
                try {
                    step(start, seconds);
                } catch (Throwable ex) {
                    busy = false;
                    disarmEnd(null);
                    Utils.logException("Moment trim: step failure", ex);
                }
            });
            return view;
        }

        private TextView pill(Context context, String text) {
            TextView view = new TextView(context);
            view.setText(text);
            view.setTextColor(0xFFFFFFFF);
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            view.setGravity(Gravity.CENTER);
            view.setSingleLine(true);
            view.setMinHeight(dp(36));
            view.setPadding(dp(12), 0, dp(12), 0);
            GradientDrawable shape = new GradientDrawable();
            shape.setColor(0xE6333333);
            shape.setCornerRadius(18 * density);
            view.setBackground(new RippleDrawable(ColorStateList.valueOf(0x40FFFFFF), shape, null));
            view.setClickable(true);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.rightMargin = dp(6);
            view.setLayoutParams(params);
            return view;
        }

        /** A small switch drawn right of the pill's label. */
        private SwitchDrawable switchTrack(TextView pill) {
            SwitchDrawable track = new SwitchDrawable(density);
            // Absolute (right), not relative: see HoldSwitch (menu-3).
            pill.setCompoundDrawablesWithIntrinsicBounds(null, null, track, null);
            pill.setCompoundDrawablePadding(dp(8));
            return track;
        }

        /** - or + of the end preview seconds. */
        private TextView leadButton(Context context, String text, int delta) {
            TextView view = pill(context, text);
            view.setMinWidth(dp(40));
            view.setPadding(dp(8), 0, dp(8), 0);
            view.setContentDescription(delta < 0 ? "미리보기 시작을 끝에 1초 가깝게" : "미리보기 시작을 끝에서 1초 멀게");
            view.setOnClickListener(v -> {
                try {
                    int lead = endPreviewLeadSec() + delta;
                    if (lead < END_PREVIEW_LEAD_MIN_SEC || lead > END_PREVIEW_LEAD_MAX_SEC) return;
                    if (!setEndPreviewLeadSec(lead)) toast("설정을 저장하지 못했어요.");
                    Utils.logInfo("Moment trim: end preview lead " + endPreviewLeadSec() + " s");
                } catch (Throwable ex) {
                    Utils.logException("Moment trim: end preview lead failure", ex);
                }
                refreshSwitch();
            });
            return view;
        }

        private void toast(String text) {
            Toast.makeText(content.getContext(), text, Toast.LENGTH_SHORT).show();
        }

        private int dp(float value) {
            return Math.round(value * density);
        }
    }

    /** Window.Callback proxy: shifts drag touches (see {@link Host#filter}), forwards everything. */
    private static final class TouchFilter implements InvocationHandler {
        final Window.Callback delegate;
        final WeakReference<Window> window;
        Window.Callback proxy;
        WeakReference<Host> host;
        boolean active = true;

        TouchFilter(Window.Callback delegate, Window window, Host host) {
            this.delegate = delegate;
            this.window = new WeakReference<>(window);
            this.host = new WeakReference<>(host);
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if ("dispatchTouchEvent".equals(method.getName()) && args != null && args.length == 1
                    && args[0] instanceof MotionEvent) {
                MotionEvent event = (MotionEvent) args[0];
                MotionEvent passed = event;
                try {
                    Host current = host.get();
                    if (active && current != null) passed = current.filter(event);
                } catch (Throwable ex) {
                    Utils.logException("Moment trim: touch filter failure", ex);
                }
                try {
                    return delegate.dispatchTouchEvent(passed);
                } finally {
                    if (passed != event) passed.recycle();
                }
            }
            if (method.getDeclaringClass() == Object.class) {
                if ("equals".equals(method.getName())) return proxy == args[0];
                if ("hashCode".equals(method.getName())) return System.identityHashCode(proxy);
                if ("toString".equals(method.getName())) return "MomentTrim.TouchFilter(" + delegate + ")";
            }
            try {
                return method.invoke(delegate, args);
            } catch (InvocationTargetException ex) {
                throw ex.getCause() != null ? ex.getCause() : ex;
            }
        }
    }

    static Activity activityOf(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) return (Activity) current;
            current = ((ContextWrapper) current).getBaseContext();
        }
        return null;
    }
}
