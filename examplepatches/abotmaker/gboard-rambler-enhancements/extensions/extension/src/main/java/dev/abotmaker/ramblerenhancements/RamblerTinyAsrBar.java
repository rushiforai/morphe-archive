package dev.abotmaker.ramblerenhancements;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.InsetDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * The bar of an offline dictation. It looks and works like Gboard's own for Rambler, on the full
 * keyboard and on the small bar of a minimized one: the same wave, the same icons in the same
 * places, and Gboard's own background, as only what is on top of it gets hidden meanwhile.
 */
final class RamblerTinyAsrBar {
    static final String BAR_TAG = "rambler_tinyasr_control_bar";
    private static final String TAG = "RamblerTinyAsr";
    private static final String KEY_CIRCLE_TAG = ".background-icon.for-mic";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    /** The toolbar may still be moving into place, such as after rotating the phone. */
    private static final long[] RETRY_DELAYS_MS = {0L, 120L, 180L, 300L};
    /** Gboard's animation between the two sizes takes this long before the other one is there. */
    private static final long[] SWITCH_DELAYS_MS = {350L, 150L, 200L, 300L, 500L};
    private static final long SWITCH_MS = 600L;
    private static final long SWITCH_GRACE_MS = 1500L;

    private static final float TOUCH_DP = 44f;
    /** Middle of Gboard's round buttons, from the edge of the row. */
    private static final float KEY_CENTER_DP = 24f;
    private static final float SMALL_BAR_MARGIN_DP = 6f;

    private static final float PHONE_SIGN_HEIGHT_DP = 14f;
    private static final float PHONE_SIGN_GAP_DP = 4f;
    /** A shorter wave says less than the sign does. */
    private static final float MIN_WAVE_DP = 56f;

    private static final float LANGUAGE_HEIGHT_DP = 28f;
    private static final float LANGUAGE_PADDING_DP = 10f;
    /** Around the button, but still part of what can be touched. */
    private static final float LANGUAGE_MARGIN_DP = 4f;
    private static final float LANGUAGE_TEXT_DP = 13f;
    private static final long LANGUAGE_CHANGE_MS = 160L;

    enum Mode {
        LISTENING,
        FINISHING,
        PAUSED
    }

    /** What the bar should show. Outlives the views, which Gboard may throw away at any time. */
    private static final class Request {
        final Context context;
        final Mode mode;
        final long elapsedMs;
        final String words;
        final Runnable onUnavailable;

        Request(Context context, Mode mode, long elapsedMs, String words, Runnable onUnavailable) {
            this.context = context;
            this.mode = mode;
            this.elapsedMs = elapsedMs;
            this.words = words;
            this.onUnavailable = onUnavailable;
        }
    }

    private static Request request;
    private static volatile Bar bar;
    /** Goes up with each change, so what was planned before it no longer happens. */
    private static int generation;
    private static WeakReference<FrameLayout> smallBarRef;
    private static long expandingUntilMs;
    private static long switchedAtMs;
    private static boolean everSwitched;

    private RamblerTinyAsrBar() {
    }

    /** @param onUnavailable run if there is no toolbar to put the bar on, now or later */
    static void showListening(Context context, Runnable onUnavailable) {
        show(new Request(context, Mode.LISTENING, 0L, null, onUnavailable));
    }

    static void showFinishing(Context context) {
        show(new Request(context, Mode.FINISHING, 0L, null, null));
    }

    static void showPaused(Context context, long elapsedMs, String words) {
        show(new Request(context, Mode.PAUSED, elapsedMs, words, null));
    }

    private static void show(Request next) {
        runOnMain(() -> {
            request = next;
            tryShow(++generation, RETRY_DELAYS_MS, 0);
        });
    }

    private static void tryShow(int forGeneration, long[] delays, int attempt) {
        Request wanted = request;
        if (forGeneration != generation || wanted == null) {
            return;
        }
        if (showNow(wanted)) {
            return;
        }
        if (attempt + 1 < delays.length) {
            MAIN.postDelayed(
                    () -> tryShow(forGeneration, delays, attempt + 1), delays[attempt + 1]);
            return;
        }
        RamblerLog.w(TAG, "TinyAsrBar: no toolbar to show it on, mode=" + wanted.mode);
        removeBar();
        if (wanted.onUnavailable != null) {
            wanted.onUnavailable.run();
        }
    }

    private static boolean showNow(Request wanted) {
        FrameLayout small = shownSmallBar();
        if (small != null) {
            return mountOnSmallBar(small, wanted);
        }
        View header = resolveHeader();
        if (!(header instanceof ViewGroup row)
                || !row.isAttachedToWindow() || !row.isShown() || row.getWidth() <= 0) {
            return false;
        }
        FrameLayout host = findOverlayFrame(row);
        if (host == null) {
            return false;
        }
        mount(host, row, false, wanted);
        return true;
    }

    private static void mount(FrameLayout host, ViewGroup row, boolean small, Request wanted) {
        Bar current = bar;
        if (current == null || current.row != row || current.getParent() != host
                || !current.fits()) {
            removeBar();
            View stale = host.findViewWithTag(BAR_TAG);
            if (stale != null) {
                host.removeView(stale);
            }
            current = new Bar(row, small);
            bar = current;
            host.addView(current, current.placeIn(host));
            RamblerLog.i(TAG, "TinyAsrBar: shown mode=" + wanted.mode + " small=" + small
                    + " size=" + current.width + "x" + current.height);
        }
        current.show(wanted);
        current.bringToFront();
    }

    private static boolean mountOnSmallBar(FrameLayout small, Request wanted) {
        mount(small, small, true, wanted);
        // Gboard lays the small bar out only once, so it may be too late to ask for it.
        Bar current = bar;
        int exactly = View.MeasureSpec.EXACTLY;
        current.measure(
                View.MeasureSpec.makeMeasureSpec(current.width, exactly),
                View.MeasureSpec.makeMeasureSpec(current.height, exactly));
        int left = small.getPaddingLeft();
        int top = small.getPaddingTop();
        current.layout(left, top, left + current.width, top + current.height);
        return true;
    }

    private static FrameLayout shownSmallBar() {
        FrameLayout small = smallBarRef == null ? null : smallBarRef.get();
        return small != null
                        && SystemClock.uptimeMillis() >= expandingUntilMs
                        && small.isAttachedToWindow() && small.isShown()
                        && small.getWidth() > 0 && small.getHeight() > 0
                ? small
                : null;
    }

    /** Called whenever Gboard lays out the small bar of a minimized keyboard. */
    static void onSmallBarLayout(View view) {
        if (!(view instanceof FrameLayout small)) {
            return;
        }
        if (smallBarRef == null || smallBarRef.get() != small) {
            smallBarRef = new WeakReference<FrameLayout>(small);
        }
        Request wanted = request;
        if (wanted != null && shownSmallBar() != null
                && (bar == null || bar.row != small || !bar.fits())) {
            generation++;
            mountOnSmallBar(small, wanted);
        }
    }

    /** Gboard handles touches on its small bar itself, before the views in it get any. */
    static boolean dispatchTouchEvent(ViewGroup root, MotionEvent event) {
        Bar current = bar;
        if (root == null || event == null || current == null || current.getParent() != root
                || !current.isShown()) {
            return false;
        }
        MotionEvent local = MotionEvent.obtain(event);
        try {
            local.offsetLocation(
                    -(current.getX() - root.getScrollX()), -(current.getY() - root.getScrollY()));
            current.dispatchTouchEvent(local);
        } finally {
            local.recycle();
        }
        return true;
    }

    /**
     * Whether the keyboard was just minimized or brought back from this bar. Gboard may report the
     * text box as left meanwhile, though the user is still in it.
     */
    static boolean isSwitchingSize() {
        return everSwitched && SystemClock.uptimeMillis() - switchedAtMs < SWITCH_GRACE_MS;
    }

    static void switchSize(boolean minimize) {
        if (request == null) {
            return;
        }
        everSwitched = true;
        switchedAtMs = SystemClock.uptimeMillis();
        expandingUntilMs = minimize ? 0L : switchedAtMs + SWITCH_MS;
        int current = ++generation;
        if (minimize) {
            // Gboard takes a picture of the keyboard to slide away.
            removeBar();
        }
        RamblerPauseButton.invokeAccessoryModeToggle(minimize);
        if (generation == current) {
            // Usually the layout of the small bar comes first, and then this does nothing.
            MAIN.postDelayed(
                    () -> tryShow(current, SWITCH_DELAYS_MS, 0),
                    minimize ? SWITCH_DELAYS_MS[0] : 0L);
        }
    }

    static void onSpeechLevel(int level) {
        Bar current = bar;
        if (current != null) {
            current.wave.onSpeechLevel(level);
        }
    }

    static void onLanguageChanged() {
        runOnMain(() -> {
            Bar current = bar;
            if (current != null && current.languageButton != null) {
                current.showLanguage();
                current.languageButton.setAlpha(0.2f);
                current.languageButton.animate().alpha(1f).setDuration(LANGUAGE_CHANGE_MS).start();
            }
        });
    }

    /** The text is in: the wave sweeps out like Rambler's, and the toolbar comes back. */
    static void finish() {
        runOnMain(() -> {
            Bar current = bar;
            if (current == null || current.mode == Mode.PAUSED || !current.isShown()) {
                dismissOnMain();
                return;
            }
            request = null;
            int leaving = ++generation;
            current.leave();
            MAIN.postDelayed(() -> {
                if (leaving == generation) {
                    removeBar();
                }
            }, RamblerWaveformRuntime.BarWave.EXIT_MS);
        });
    }

    static void dismiss() {
        runOnMain(RamblerTinyAsrBar::dismissOnMain);
    }

    private static void dismissOnMain() {
        generation++;
        request = null;
        expandingUntilMs = 0L;
        everSwitched = false;
        removeBar();
    }

    private static void removeBar() {
        Bar current = bar;
        bar = null;
        if (current == null) {
            return;
        }
        current.stockContent.restore();
        if (current.getParent() instanceof ViewGroup parent) {
            parent.removeView(current);
        }
    }

    /** Gboard rebuilt or put away what the bar was on. */
    private static void onRowLost(Bar lost) {
        if (bar == lost && request != null) {
            tryShow(++generation, isSwitchingSize() ? SWITCH_DELAYS_MS : RETRY_DELAYS_MS, 0);
        } else if (bar == lost) {
            removeBar();
        }
    }

    private static void runOnMain(Runnable r) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            r.run();
        } else {
            MAIN.post(r);
        }
    }

    static View resolveHeader() {
        View header = RamblerPostDictationUndoChip.resolveToolbarHeaderView();
        if (header != null) {
            return header;
        }
        // Not seen yet, such as before the first key press.
        InputMethodService ims = RamblerPostDictationByok.activeImeServiceOrNull();
        Dialog dialog = ims == null ? null : ims.getWindow();
        Window window = dialog == null ? null : dialog.getWindow();
        View root = window == null ? null : window.peekDecorView();
        return root == null
                ? null
                : RamblerPostDictationUndoChip.findVisibleToolbarHeader(root, null);
    }

    private static FrameLayout findOverlayFrame(View anchor) {
        View root = anchor.getRootView();
        View content = root.findViewById(android.R.id.content);
        if (content instanceof FrameLayout frame && content.isAttachedToWindow()) {
            return frame;
        }
        if (root instanceof FrameLayout frame && root.isAttachedToWindow()) {
            return frame;
        }
        FrameLayout best = anchor instanceof FrameLayout frame ? frame : null;
        View cur = anchor;
        while (cur.getParent() instanceof View parent) {
            cur = parent;
            if (cur instanceof FrameLayout frame) {
                best = frame;
            }
        }
        return best;
    }

    /** The mic, or in the small bar any of its round buttons: the one closest to an edge. */
    private static View findRoundKey(ViewGroup row) {
        View[] best = new View[1];
        findRoundKey(row, row, 0, best);
        return best[0];
    }

    private static void findRoundKey(ViewGroup row, ViewGroup group, int depth, View[] best) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE || BAR_TAG.equals(child.getTag())) {
                continue;
            }
            if (KEY_CIRCLE_TAG.equals(child.getTag()) && child.getWidth() > 0) {
                if (best[0] == null
                        || edgeDistance(row, child) < edgeDistance(row, best[0])) {
                    best[0] = child;
                }
            } else if (child instanceof ViewGroup nested && depth < 10) {
                findRoundKey(row, nested, depth + 1, best);
            }
        }
    }

    private static float centerX(ViewGroup row, View view) {
        int[] rowAt = new int[2];
        int[] viewAt = new int[2];
        row.getLocationInWindow(rowAt);
        view.getLocationInWindow(viewAt);
        return viewAt[0] - rowAt[0] + view.getWidth() * 0.5f;
    }

    private static float edgeDistance(ViewGroup row, View view) {
        float x = centerX(row, view);
        return Math.min(x, row.getWidth() - x);
    }

    private static final class Bar extends FrameLayout implements ViewTreeObserver.OnPreDrawListener {
        final ViewGroup row;
        final boolean small;
        final int width;
        final int height;
        final StockContent stockContent;
        RamblerWaveformRuntime.BarWave wave = new RamblerWaveformRuntime.BarWave();
        Mode mode;

        private final float d;
        private final boolean mirrored;
        private final boolean canSwitchSize;
        /** How far Gboard's round button and its touch area reach in from the edge. */
        private final int keyReach;
        private final int touch;
        /** Where the wave may start, or 0 with nothing but the buttons in front of it. */
        private final int signReach;
        /** Null with one language, or without room for it. */
        private final TextView languageButton;
        private final View waveView;
        private final LinearLayout pausedView;
        private final TextView statusView;
        private final TextView peekView;
        private final RamblerPauseButton.GlyphButtonView pauseResumeButton;
        private final int[] rowAt = new int[2];
        private final int[] hostAt = new int[2];
        private ViewTreeObserver observer;
        private boolean lost;

        Bar(ViewGroup row, boolean small) {
            super(row.getContext());
            this.row = row;
            this.small = small;
            Context ctx = getContext();
            d = Math.max(1f, ctx.getResources().getDisplayMetrics().density);
            width = contentWidth();
            height = contentHeight();
            touch = Math.round(TOUCH_DP * d);
            canSwitchSize = RamblerPauseButton.canToggleKeyboardSize();
            setTag(BAR_TAG);
            setClickable(true);
            setElevation(8f * d);

            View circle = findRoundKey(row);
            View key = circle != null && circle.getParent() instanceof View parent ? parent : null;
            int icon = key != null
                    ? RamblerWidgetThemeHelper.resolveControlColor(key)
                    : RamblerWidgetThemeHelper.resolveHeaderIconColor(row);
            boolean dark = RamblerWidgetThemeHelper.relativeLuminance(icon) >= 0.45;
            View colorSource = key != null ? key : row;
            int circleColor =
                    RamblerWidgetThemeHelper.resolveCircleButtonBackgroundColor(colorSource, dark);
            int size = RamblerWidgetThemeHelper.resolveCircleButtonDiameterPx(
                    colorSource, height, d);
            float center = small ? SMALL_BAR_MARGIN_DP * d + size * 0.5f : KEY_CENTER_DP * d;
            float measured = circle == null ? 0f : edgeDistance(row, circle);
            boolean atEdge = measured >= size * 0.5f && measured <= size * 0.5f + 16f * d;
            if (atEdge && !small) {
                center = measured;
            }
            mirrored = atEdge && !small
                    ? centerX(row, circle) < row.getWidth() * 0.5f
                    : row.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            int margin = Math.round(center - size * 0.5f);
            keyReach = small ? margin + size : Math.round(center * 2f);
            int ripple = (icon & 0x00FFFFFF) | 0x26000000;

            waveView = new View(ctx) {
                @Override
                protected void onDraw(Canvas canvas) {
                    drawWave(canvas);
                    if (isShown()) {
                        postInvalidateOnAnimation();
                    }
                }
            };
            addView(waveView, new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            // Without the minimize button Gboard's cancel button takes its place, so ours does too.
            if (canSwitchSize) {
                RamblerPauseButton.GlyphButtonView sizeButton = button(small
                                ? RamblerPauseButton.GlyphButtonView.GLYPH_EXPAND
                                : RamblerPauseButton.GlyphButtonView.GLYPH_MINIMIZE,
                        icon, circleColor, ripple, margin, size, false);
                sizeButton.setContentDescription(RamblerText.get(ctx, small
                        ? R.string.rambler_local_asr_bar_expand_cd
                        : R.string.rambler_local_asr_bar_minimize_cd));
                sizeButton.setOnClickListener(v -> {
                    RamblerDictationHaptics.playDetentCue(ctx);
                    switchSize(!small);
                });
            }
            RamblerPauseButton.GlyphButtonView cancel = button(
                    RamblerPauseButton.GlyphButtonView.GLYPH_CANCEL,
                    icon, canSwitchSize ? 0 : circleColor, ripple,
                    canSwitchSize ? keyReach : margin, canSwitchSize ? touch : size, false);
            cancel.setContentDescription(
                    RamblerText.get(ctx, R.string.rambler_local_asr_bar_cancel_cd));
            cancel.setOnClickListener(v -> RamblerTinyAsrRuntime.cancelAndDiscard());

            pauseResumeButton = button(RamblerPauseButton.GlyphButtonView.GLYPH_PAUSE,
                    icon, 0, ripple, keyReach, touch, true);
            RamblerPauseButton.GlyphButtonView done = button(
                    RamblerPauseButton.GlyphButtonView.GLYPH_DONE,
                    icon, circleColor, ripple, margin, size, true);
            done.setContentDescription(RamblerText.get(ctx, R.string.rambler_pause_done_cd));
            done.setOnClickListener(v -> RamblerTinyAsrRuntime.stopAndCommit());

            TextView language = languageButton(icon, circleColor, ripple);
            int languageWidth = language == null ? 0 : language.getLayoutParams().width;
            int signEnd = addPhoneSign(icon, languageWidth);
            // The X is much smaller than its touch area, so what comes next can move in a bit.
            int languageStart = signEnd > 0
                    ? signEnd
                    : canSwitchSize ? keyReach + touch - Math.round(8f * d) : keyReach;
            if (language != null && hasRoomUpTo(languageStart + languageWidth)) {
                LayoutParams at = (LayoutParams) language.getLayoutParams();
                at.leftMargin = mirrored
                        ? width - languageStart - languageWidth : languageStart;
                at.topMargin = (height - at.height) / 2;
                addView(language, at);
                languageButton = language;
                signReach = languageStart + languageWidth;
                showLanguage();
            } else {
                languageButton = null;
                signReach = signEnd;
            }

            pausedView = new LinearLayout(ctx);
            pausedView.setOrientation(LinearLayout.VERTICAL);
            pausedView.setGravity(Gravity.CENTER);
            statusView = text((icon & 0x00FFFFFF) | 0xE0000000, TextUtils.TruncateAt.END);
            statusView.setTypeface(RamblerUiKit.FONT_MEDIUM);
            peekView = text((icon & 0x00FFFFFF) | 0xB8000000, TextUtils.TruncateAt.START);
            peekView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            peekView.setIncludeFontPadding(false);
            LayoutParams pausedAt = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER_VERTICAL);
            int start = Math.max(signReach, canSwitchSize ? keyReach + touch : keyReach);
            int end = keyReach + touch + Math.round(4f * d);
            pausedAt.leftMargin = mirrored ? end : start;
            pausedAt.rightMargin = mirrored ? start : end;
            addView(pausedView, pausedAt);

            stockContent = new StockContent(row);
        }

        /**
         * With "Automatic" only this tells that Google is not the one listening. Anyone who chose
         * their phone knows, so their bar stays just like Rambler's.
         *
         * @param next how much has to fit behind it
         * @return where it ends, or 0 if it is not needed or there is no room
         */
        private int addPhoneSign(int color, int next) {
            Context ctx = getContext();
            if (!RamblerEnhancementsSettings.VOICE_ENGINE_AUTO.equals(
                    RamblerEnhancementsSettings.readVoiceEngine(ctx))) {
                return 0;
            }
            float scale = PHONE_SIGN_HEIGHT_DP * d / RamblerMicIcon.PHONE_HEIGHT;
            int signWidth = (int) Math.ceil(RamblerMicIcon.PHONE_WIDTH * scale);
            int signHeight = (int) Math.ceil(PHONE_SIGN_HEIGHT_DP * d);
            int start = canSwitchSize
                    ? keyReach + touch - Math.round(5f * d)
                    : keyReach + Math.round(PHONE_SIGN_GAP_DP * d);
            int end = start + signWidth + Math.round(PHONE_SIGN_GAP_DP * d);
            if (!hasRoomUpTo(end + next)) {
                return 0;
            }
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            // A little dimmer than the buttons, as it is not one.
            paint.setColor((color & 0x00FFFFFF) | 0xB8000000);
            Path phone = RamblerMicIcon.phone(0f, 0f);
            View sign = new View(ctx) {
                @Override
                protected void onDraw(Canvas canvas) {
                    canvas.scale(scale, scale);
                    canvas.drawPath(phone, paint);
                }
            };
            sign.setContentDescription(
                    RamblerText.get(ctx, R.string.rambler_local_asr_engine_local));
            LayoutParams at = new LayoutParams(signWidth, signHeight, Gravity.TOP | Gravity.LEFT);
            at.leftMargin = mirrored ? width - start - signWidth : start;
            at.topMargin = (height - signHeight) / 2;
            addView(sign, at);
            return end;
        }

        private boolean hasRoomUpTo(int end) {
            return width - end - keyReach - touch >= MIN_WAVE_DP * d;
        }

        /** Shows the language that is listened for. A tap goes on to the user's next one. */
        private TextView languageButton(int color, int background, int ripple) {
            Context ctx = getContext();
            List<String> languages = RamblerTinyAsrModels.spokenLanguages(ctx);
            if (languages.isEmpty()) {
                return null;
            }
            TextView view = new TextView(ctx);
            view.setSingleLine(true);
            view.setGravity(Gravity.CENTER);
            view.setPadding(0, 0, 0, 0);
            view.setIncludeFontPadding(false);
            view.setTypeface(RamblerUiKit.FONT_MEDIUM);
            view.setTextSize(TypedValue.COMPLEX_UNIT_DIP, LANGUAGE_TEXT_DP);
            view.setTextColor(color);
            // As wide as the widest one, so nothing moves when it changes.
            float widest = 0f;
            for (String language : languages) {
                widest = Math.max(widest, view.getPaint().measureText(
                        RamblerTinyAsrModels.languageSign(language)));
            }
            int margin = Math.round(LANGUAGE_MARGIN_DP * d);
            int fullWidth = Math.max(touch, (int) Math.ceil(
                    widest + 2f * (LANGUAGE_PADDING_DP + LANGUAGE_MARGIN_DP) * d));
            int fullHeight = Math.min(height, touch);
            int inset = Math.max(0, Math.round((fullHeight - LANGUAGE_HEIGHT_DP * d) / 2f));
            view.setBackground(new InsetDrawable(
                    RamblerPostDictationUndoChip.chipPillBg(background, ripple, 999f * d),
                    margin, inset, margin, inset));
            view.setLayoutParams(
                    new LayoutParams(fullWidth, fullHeight, Gravity.TOP | Gravity.LEFT));
            view.setOnClickListener(v -> RamblerTinyAsrRuntime.switchLanguage());
            return view;
        }

        void showLanguage() {
            Context ctx = getContext();
            String language = RamblerTinyAsrRuntime.currentLanguage(ctx);
            languageButton.setText(RamblerTinyAsrModels.languageSign(language));
            languageButton.setContentDescription(RamblerText.format(
                    ctx, R.string.rambler_local_asr_bar_language_cd,
                    RamblerTinyAsrModels.languageDisplayName(ctx, language)));
        }

        private int contentWidth() {
            return Math.max(0, small
                    ? row.getWidth() - row.getPaddingLeft() - row.getPaddingRight()
                    : row.getWidth());
        }

        private int contentHeight() {
            return Math.max(0, small
                    ? row.getHeight() - row.getPaddingTop() - row.getPaddingBottom()
                    : row.getHeight());
        }

        boolean fits() {
            return width == contentWidth() && height == contentHeight()
                    && canSwitchSize == RamblerPauseButton.canToggleKeyboardSize();
        }

        LayoutParams placeIn(FrameLayout host) {
            LayoutParams at = new LayoutParams(width, height, Gravity.TOP | Gravity.LEFT);
            if (!small) {
                row.getLocationInWindow(rowAt);
                host.getLocationInWindow(hostAt);
                at.leftMargin = rowAt[0] - hostAt[0] - host.getPaddingLeft();
                at.topMargin = rowAt[1] - hostAt[1] - host.getPaddingTop();
            }
            return at;
        }

        /** @param inset from the left edge, or from the right one with {@code atEnd} */
        private RamblerPauseButton.GlyphButtonView button(
                int glyph, int icon, int circle, int ripple, int inset, int size, boolean atEnd) {
            RamblerPauseButton.GlyphButtonView view = new RamblerPauseButton.GlyphButtonView(
                    getContext(), glyph, icon, circle, ripple, d);
            LayoutParams at = new LayoutParams(size, size, Gravity.TOP | Gravity.LEFT);
            at.leftMargin = atEnd != mirrored ? width - inset - size : inset;
            at.topMargin = (height - size) / 2;
            addView(view, at);
            return view;
        }

        private TextView text(int color, TextUtils.TruncateAt cut) {
            TextView view = new TextView(getContext());
            view.setSingleLine(true);
            view.setEllipsize(cut);
            view.setGravity(Gravity.CENTER);
            view.setTextColor(color);
            pausedView.addView(view, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return view;
        }

        void show(Request wanted) {
            Context ctx = getContext();
            boolean leaving = wave.stage() == HexDotScopeSimulation.Stage.DONE;
            if (leaving || (wanted.mode == Mode.LISTENING && mode != Mode.LISTENING)) {
                wave = new RamblerWaveformRuntime.BarWave();
            }
            mode = wanted.mode;
            boolean paused = mode == Mode.PAUSED;
            for (int i = 0; i < getChildCount(); i++) {
                getChildAt(i).animate().cancel();
                getChildAt(i).setAlpha(1f);
                getChildAt(i).setEnabled(true);
            }
            if (languageButton != null) {
                showLanguage();
                // Too late to switch, but "Retry in" comes right after.
                languageButton.setEnabled(mode != Mode.FINISHING);
                languageButton.setAlpha(mode == Mode.FINISHING ? 0.45f : 1f);
            }
            wave.setProcessing(mode == Mode.FINISHING);
            waveView.setVisibility(paused ? GONE : VISIBLE);
            waveView.invalidate();
            pausedView.setVisibility(paused ? VISIBLE : GONE);

            boolean pauseEnabled = RamblerDynamicConfig.FEATURE_PAUSE_RESUME
                    && RamblerEnhancementsSettings.readPauseResumeEnabled(ctx);
            // Closing the keyboard pauses too, and then this is the only way to go on. Rambler has
            // no pause button anymore once it is finishing.
            pauseResumeButton.setVisibility(
                    paused || (pauseEnabled && mode == Mode.LISTENING) ? VISIBLE : GONE);
            pauseResumeButton.setGlyph(paused
                    ? RamblerPauseButton.GlyphButtonView.GLYPH_PLAY
                    : RamblerPauseButton.GlyphButtonView.GLYPH_PAUSE);
            pauseResumeButton.setContentDescription(RamblerText.get(ctx,
                    paused ? R.string.rambler_pause_resume_cd : R.string.rambler_pause_btn_cd));
            pauseResumeButton.setOnClickListener(paused
                    ? v -> RamblerTinyAsrRuntime.resumeFromPaused(ctx)
                    : v -> RamblerTinyAsrRuntime.pauseListening());

            if (paused) {
                String peek = !small && RamblerDynamicConfig.FEATURE_PAUSE_RESUME
                        && RamblerEnhancementsSettings.readPauseTranscriptPeek(ctx)
                        ? RamblerPauseButton.formatPausedPeekText(ctx, wanted.words)
                        : "";
                statusView.setText(RamblerText.format(ctx, R.string.rambler_pause_status_paused,
                        RamblerPauseResumeRuntime.formatDuration(wanted.elapsedMs)));
                statusView.setTextSize(
                        TypedValue.COMPLEX_UNIT_SP, peek.isEmpty() ? 13.5f : 12f);
                peekView.setText(peek);
                peekView.setVisibility(peek.isEmpty() ? GONE : VISIBLE);
            }
        }

        void leave() {
            wave.commit();
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                if (child != waveView) {
                    child.setEnabled(false);
                    child.animate().alpha(0f)
                            .setDuration(RamblerWaveformRuntime.BarWave.EXIT_MS).start();
                }
            }
        }

        private void drawWave(Canvas canvas) {
            float key = keyReach / d;
            float button = (keyReach + touch) / d;
            float lead = signReach > 0
                    ? signReach / d + RamblerWaveformRuntime.INLINE_BUTTON_TOUCH_TRIM_DP
                    : canSwitchSize ? button : 0f;
            float trail = pauseResumeButton.getVisibility() == VISIBLE ? button : 0f;
            wave.draw(canvas, waveView.getWidth(), waveView.getHeight(), getContext(),
                    key, mirrored ? trail : lead, key, mirrored ? lead : trail);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            observer = getViewTreeObserver();
            observer.addOnPreDrawListener(this);
        }

        @Override
        protected void onDetachedFromWindow() {
            if (observer != null && observer.isAlive()) {
                observer.removeOnPreDrawListener(this);
            }
            observer = null;
            super.onDetachedFromWindow();
            reportLost();
        }

        @Override
        public boolean onPreDraw() {
            if (bar != this) {
                return true;
            }
            if (!row.isAttachedToWindow() || !row.isShown() || !fits()) {
                reportLost();
                return true;
            }
            stockContent.hide();
            if (!small && getParent() instanceof FrameLayout host
                    && getLayoutParams() instanceof LayoutParams at) {
                LayoutParams now = placeIn(host);
                if (now.leftMargin != at.leftMargin || now.topMargin != at.topMargin) {
                    setLayoutParams(now);
                }
            }
            return true;
        }

        private void reportLost() {
            if (bar == this && !lost) {
                lost = true;
                // Not while Gboard is drawing or taking its views apart.
                MAIN.post(() -> {
                    lost = false;
                    if (bar == this && (!isAttachedToWindow() || !row.isAttachedToWindow()
                            || !row.isShown() || !fits())) {
                        onRowLost(this);
                    }
                });
            }
        }
    }

    /**
     * Hides what Gboard shows in a row, but not the row's own background, as Rambler does. The
     * views only turn invisible, so Gboard can keep working with them.
     */
    private static final class StockContent {
        private final ViewGroup row;
        private final List<View> hidden = new ArrayList<View>();
        private final List<Float> alphas = new ArrayList<Float>();

        StockContent(ViewGroup row) {
            this.row = row;
        }

        /** Runs before each frame, because Gboard may fade views in or add some meanwhile. */
        void hide() {
            hideIn(row, 0);
        }

        private void hideIn(ViewGroup group, int depth) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child.getVisibility() != View.VISIBLE || child instanceof Bar) {
                    continue;
                }
                if (depth < 8 && hasRowBackground(child, 0)) {
                    if (child instanceof ViewGroup nested) {
                        hideIn(nested, depth + 1);
                    }
                } else {
                    hide(child);
                }
            }
        }

        private boolean hasRowBackground(View view, int depth) {
            if (view.getWidth() < row.getWidth() * 0.85f
                    || view.getHeight() < row.getHeight() * 0.6f) {
                return false;
            }
            if (view.getBackground() != null || !(view instanceof ViewGroup)) {
                return true;
            }
            if (view instanceof ViewGroup group && depth < 6) {
                for (int i = 0; i < group.getChildCount(); i++) {
                    if (hasRowBackground(group.getChildAt(i), depth + 1)) {
                        return true;
                    }
                }
            }
            return false;
        }

        private void hide(View view) {
            float alpha = view.getAlpha();
            if (alpha == 0f) {
                return;
            }
            int known = hidden.indexOf(view);
            if (known < 0) {
                hidden.add(view);
                alphas.add(alpha);
            } else {
                // Gboard is fading it. The last value it set is the one to go back to.
                alphas.set(known, Math.max(alpha, alphas.get(known)));
            }
            view.setAlpha(0f);
        }

        void restore() {
            for (int i = 0; i < hidden.size(); i++) {
                View view = hidden.get(i);
                if (view.getAlpha() == 0f) {
                    view.setAlpha(alphas.get(i));
                }
            }
            hidden.clear();
            alphas.clear();
        }
    }
}
