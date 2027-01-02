package dev.abotmaker.ramblerenhancements;

import android.animation.LayoutTransition;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.Layout;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.StaticLayout;
import android.text.TextDirectionHeuristics;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Interpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import java.lang.ref.WeakReference;

/**
 * Fluid, non-touchable live transcription preview anchored right above the keyboard.
 *
 * <p>Features:</p>
 * <ul>
 *   <li>Language-neutral animated 3-bar mini-waveform indicator (soft coral-red reacting to live
 *       mic level while listening, smoothly shifting to calm muted gray while Rambler finishes).</li>
 *   <li>Material You dynamic surface tinting on Android 12+, with tuned dark/light fallbacks.</li>
 *   <li>Floating pill or slim edge-to-edge docked bar style, 1-line or 2-line height, and
 *       automatic 1-line collapse in landscape / short viewports.</li>
 *   <li>Steady committed ink with gentle fade-in on newly arrived unstable tail words.</li>
 *   <li>Always touch-pass-through ({@code setTouchable(false)}) and never touches the target app's
 *       {@code InputConnection}.</li>
 * </ul>
 */
final class RamblerLivePreviewOverlay {
    private static final String TAG = "RamblerLivePreview";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final long PROCESSING_SAFETY_TIMEOUT_MS = 12_000L;
    /** Older words are dropped in steps this long, so the lines on screen don't wrap anew each time. */
    private static final int MEASURED_CHARS_STEP = 600;
    private static final int MAX_VISIBLE_CHARS_ONE_LINE = 64;
    private static final int COMPACT_VIEWPORT_HEIGHT_DP = 420;
    private static final long SPEECH_LEVEL_STALE_MS = 280L;

    // Fluid Material 3 motion timings & curves
    private static final long ENTER_DURATION_MS = 175L;
    private static final long EXIT_DURATION_MS = 160L;
    private static final long LAYOUT_CHANGE_MS = 155L;
    private static final long DOT_COLOR_TRANSITION_MS = 220L;
    private static final long TAIL_FADE_DURATION_MS = 140L;
    private static final long PROCESSING_BREATHE_MS = 750L;
    private static final long ANCHOR_RETRY_DELAY_MS = 80L;
    private static final float PAUSED_ALPHA = 0.8f;
    private static final float MIN_ROOM_BELOW_BAR_DP = 180f;

    private static final Interpolator EMPHASIZED_DECEL = new PathInterpolator(0.05f, 0.7f, 0.1f, 1.0f);
    private static final Interpolator EMPHASIZED_ACCEL = new PathInterpolator(0.3f, 0.0f, 0.8f, 0.15f);
    private static final Interpolator STANDARD_DECEL = new PathInterpolator(0.2f, 0.0f, 0.0f, 1.0f);

    // Fallback dark theme palette
    private static final int DARK_BG_FALLBACK = 0xED202124;
    private static final int DARK_STROKE_FALLBACK = 0x2AFFFFFF;
    private static final int DARK_FINAL_TEXT = 0xE6E8EAED;
    private static final int DARK_PARTIAL_TEXT = 0x99BDC1C6;
    private static final int DARK_LIVE_WAVE = 0xFFF28B82;
    private static final int DARK_PROCESSING_WAVE = 0xFFBDC1C6;

    // Fallback light theme palette
    private static final int LIGHT_BG_FALLBACK = 0xF5F8F9FA;
    private static final int LIGHT_STROKE_FALLBACK = 0x1F000000;
    private static final int LIGHT_FINAL_TEXT = 0xE0202124;
    private static final int LIGHT_PARTIAL_TEXT = 0x945F6368;
    private static final int LIGHT_LIVE_WAVE = 0xFFEA4335;
    private static final int LIGHT_PROCESSING_WAVE = 0xFF5F6368;

    private static volatile int latestSpeechLevel = 0;
    private static volatile long latestSpeechLevelMs = 0L;

    static final String DOCKED_TAG = "rambler_live_preview_docked";

    /** Set while the preview floats in its own window. */
    private static PopupWindow popup;
    /** Set while the docked bar is part of the keyboard, so apps move up instead of being covered. */
    private static ViewGroup dockedIn;
    private static FrameLayout hostContainer;
    private static LinearLayout pillCard;
    private static VoiceBarsView voiceBars;
    private static TextView textView;
    private static ValueAnimator waveColorAnimator;
    private static ValueAnimator tailFadeAnimator;
    private static ObjectAnimator processingAnimator;

    private static boolean currentDarkTheme;
    private static boolean currentDockedStyle;
    private static int currentMaxLines = 2;
    private static String currentBadgeKey = "";

    static final String ACTIVE_BADGES_TAG = "live_preview_active_badges";

    static final class ActiveBadges {
        final String translateLabel;
        final String ruleLabel;

        ActiveBadges(String translateLabel, String ruleLabel) {
            this.translateLabel = translateLabel;
            this.ruleLabel = ruleLabel;
        }

        String key() {
            return (translateLabel == null ? "" : translateLabel)
                    + "|"
                    + (ruleLabel == null ? "" : ruleLabel);
        }
    }

    /**
     * Resolves active per-app translation and writing style badges for the foreground app when the
     * user opted in via {@link RamblerEnhancementsSettings#readLivePreviewActiveBadges(Context)}.
     * Returns {@code null} when disabled or when neither translation nor a per-app rule applies.
     */
    static ActiveBadges resolveActiveBadges(Context context, String packageName) {
        if (context == null || !RamblerEnhancementsSettings.readLivePreviewActiveBadges(context)) {
            return null;
        }
        String pkg = packageName == null ? "" : packageName.trim();
        String translateLabel = null;
        if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            try {
                RamblerPostDictationByok.TranslationRule tr =
                        RamblerPostDictationByok.resolveTranslationRule(context, pkg);
                if (tr != null && tr.targetLanguage != null && !tr.targetLanguage.trim().isEmpty()) {
                    translateLabel = RamblerText.format(
                            context, R.string.rambler_lp_badge_translate_fmt, tr.targetLanguage.trim());
                }
            } catch (Throwable ignored) {
                // Best-effort badge lookup.
            }
        }
        String ruleLabel = null;
        boolean localActive = RamblerTinyAsrRuntime.isActive();
        // Offline, the app's style only reaches the text through an AI action that changes it.
        boolean applyRuleForLocal = localActive
                && RamblerEnhancementsSettings.readByokApplyAppRulesEnabled(context)
                && (translateLabel != null
                        || RamblerEnhancementsSettings.readCustomPostPromptsEnabled(context))
                && RamblerWritingToolsByokClient.readConfig(context).isReady();
        if (RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS
                && !pkg.isEmpty()
                && (!localActive || applyRuleForLocal)) {
            try {
                java.util.Set<String> disabled = RamblerCustomInstructionRules.readDisabledApps(context);
                if (!disabled.contains(pkg)) {
                    for (RamblerCustomInstructionRules.Rule rule : RamblerCustomInstructionRules.readRules(context)) {
                        if (rule != null && rule.packages.contains(pkg)) {
                            String name = rule.displayName(context);
                            if (name != null && !name.trim().isEmpty()) {
                                ruleLabel = RamblerText.format(
                                        context, R.string.rambler_lp_badge_style_fmt, name.trim());
                            }
                            break;
                        }
                    }
                }
            } catch (Throwable ignored) {
                // Best-effort badge lookup.
            }
        }
        if (translateLabel == null && ruleLabel == null) {
            return null;
        }
        return new ActiveBadges(translateLabel, ruleLabel);
    }
    private static final long PREVIEW_RETURN_DELAY_MS = 500L;
    private static final long PREVIEW_LEAVE_MS = 90L;
    private static boolean dismissing;
    private static boolean showingWaitingOnly;
    /** On top of the open keyboard, or next to the small bar shown while it is minimized. */
    private enum Spot { KEYBOARD, ABOVE_BAR, BELOW_BAR }

    private static Spot currentSpot = Spot.KEYBOARD;
    private static boolean processing;
    private static boolean paused;
    private static String lastCommitted;
    private static String lastPartial;
    private static WeakReference<View> minimizedBarRef;
    private static View followedRoot;
    private static final ViewTreeObserver.OnPreDrawListener FOLLOW_ANCHOR = () -> {
        followAnchor();
        return true;
    };
    private static int dismissGeneration;
    private static int listeningGeneration;
    private static String previousDisplayedText = "";
    private static int shownX;
    private static int shownY;
    private static final Runnable SAFETY_HIDE = RamblerLivePreviewOverlay::hide;
    private static final Runnable REBUILD = RamblerLivePreviewOverlay::rebuildForAnchor;

    private RamblerLivePreviewOverlay() {
    }

    /** Remembers the small bar Gboard shows instead of the keyboard while it is minimized. */
    static void rememberMinimizedBar(View bar) {
        if (minimizedBarRef == null || minimizedBarRef.get() != bar) {
            minimizedBarRef = new WeakReference<View>(bar);
        }
    }

    /**
     * Keeps the preview right above the keyboard, or next to the small bar once the keyboard is
     * minimized. Runs before each frame of the keyboard window while the preview is showing.
     */
    static void followAnchor() {
        PopupWindow win = popup;
        if (hostContainer == null || dismissing || RamblerRowMorph.isMoving()) {
            return;
        }
        if (!isShowing()) {
            // Gboard rebuilt its views and dropped the docked bar with them.
            if (dockedIn != null) {
                MAIN.removeCallbacks(REBUILD);
                MAIN.post(REBUILD);
            }
            return;
        }
        try {
            View anchor = resolveAnchor();
            if (anchor == null || anchor.getWidth() <= 0 || !anchor.isAttachedToWindow()) {
                return;
            }
            if (spotFor(anchor) != currentSpot) {
                // Windows can't be swapped while the keyboard is drawing.
                MAIN.removeCallbacks(REBUILD);
                MAIN.post(REBUILD);
                return;
            }
            if (win == null) {
                return;
            }
            int x = previewX(anchor);
            int y = previewY(anchor, currentSpot, win.getHeight());
            if (x != shownX || y != shownY) {
                shownX = x;
                shownY = y;
                win.update(x, y, -1, -1);
            }
        } catch (Throwable t) {
            RamblerLog.w(TAG, "Failed to move live preview", t);
        }
    }

    private static void rebuildForAnchor() {
        View anchor = resolveAnchor();
        if (anchor == null || anchor.getWidth() <= 0 || hostContainer == null || dismissing
                || RamblerRowMorph.isMoving()
                || (isShowing() && spotFor(anchor) == currentSpot)) {
            return;
        }
        boolean wasProcessing = processing;
        boolean wasPaused = paused;
        renderState(anchor, anchor.getContext(), lastCommitted, lastPartial);
        if (wasPaused) {
            markPaused();
        } else if (wasProcessing) {
            markProcessing();
        }
    }

    private static boolean isShowing() {
        if (popup != null) {
            return popup.isShowing();
        }
        return dockedIn != null && hostContainer != null
                && hostContainer.getParent() == dockedIn && dockedIn.isAttachedToWindow();
    }

    /** Quick actions open in the same place, so a closing preview leaves at once. */
    static void makeWayForQuickActions() {
        if (dockedIn != null && dismissing) {
            dismissImmediate();
        }
    }

    /**
     * The small bar is about to make way for the keyboard. The preview goes with it and comes back
     * on top of the keyboard, so it never hangs over the keys while they slide up.
     */
    static void onMinimizedBarLeaving(View bar, long durationMs) {
        if (currentSpot != Spot.KEYBOARD && isMinimizedBar(bar)) {
            fadeUntilMoved(durationMs, durationMs);
        }
    }

    /**
     * The keyboard slides away and the small bar takes over. A docked preview leaves with the
     * keyboard. A floating one has nothing below it anymore, so it fades and comes back at the bar.
     */
    static void onKeyboardLeaving(long moveMs) {
        if (currentSpot == Spot.KEYBOARD && popup != null) {
            fadeUntilMoved(PREVIEW_LEAVE_MS, moveMs);
        }
    }

    private static void fadeUntilMoved(long fadeMs, long moveMs) {
        final LinearLayout card = pillCard;
        if (card == null || dismissing || !isShowing()) {
            return;
        }
        stopProcessingBreathe();
        card.animate().cancel();
        card.animate().alpha(0f).setDuration(fadeMs).setInterpolator(EMPHASIZED_ACCEL).start();
        MAIN.postDelayed(() -> {
            // It didn't have to move after all, so the same preview is still here.
            if (card == pillCard && !dismissing && isShowing() && card.getAlpha() < 1f) {
                card.animate().alpha(1f).setDuration(120L).start();
            }
        }, moveMs + PREVIEW_RETURN_DELAY_MS);
    }

    private static boolean isMinimizedBar(View view) {
        return view != null && minimizedBarRef != null && minimizedBarRef.get() == view;
    }

    /** Gboard can put the small bar at the bottom of the screen, or narrow and next to the cursor. */
    private static boolean isBarAtCursor(View anchor) {
        return isMinimizedBar(anchor)
                && anchor.getWidth() < anchor.getRootView().getWidth() * 3 / 4;
    }

    private static Spot spotFor(View anchor) {
        if (!isMinimizedBar(anchor)) {
            return Spot.KEYBOARD;
        }
        if (!isBarAtCursor(anchor)) {
            return Spot.ABOVE_BAR;
        }
        // The bar sits under the line you are writing, so go below it if there is room.
        int[] loc = new int[2];
        anchor.getLocationInWindow(loc);
        int room = anchor.getRootView().getHeight() - loc[1] - anchor.getHeight();
        float density = anchor.getResources().getDisplayMetrics().density;
        return room >= Math.round(MIN_ROOM_BELOW_BAR_DP * density) ? Spot.BELOW_BAR : Spot.ABOVE_BAR;
    }

    private static int previewWidth(View anchor) {
        return isBarAtCursor(anchor) ? anchor.getRootView().getWidth() : anchor.getWidth();
    }

    private static int previewX(View anchor) {
        if (isBarAtCursor(anchor)) {
            return 0;
        }
        int[] loc = new int[2];
        anchor.getLocationInWindow(loc);
        return loc[0];
    }

    private static int previewY(View anchor, Spot spot, int previewHeight) {
        int[] loc = new int[2];
        anchor.getLocationInWindow(loc);
        return spot == Spot.BELOW_BAR
                ? loc[1] + anchor.getHeight()
                : Math.max(0, loc[1] - previewHeight);
    }

    private static void startFollowing(View anchor) {
        stopFollowing();
        followedRoot = anchor.getRootView();
        followedRoot.getViewTreeObserver().addOnPreDrawListener(FOLLOW_ANCHOR);
    }

    private static void stopFollowing() {
        MAIN.removeCallbacks(REBUILD);
        if (followedRoot != null) {
            followedRoot.getViewTreeObserver().removeOnPreDrawListener(FOLLOW_ANCHOR);
            followedRoot = null;
        }
    }

    /** Called from {@link RamblerWaveformRuntime#onSpeechLevel} with live 0..100 mic amplitude. */
    static void onSpeechLevel(int level) {
        latestSpeechLevel = Math.max(0, Math.min(100, level));
        latestSpeechLevelMs = SystemClock.uptimeMillis();
    }

    /**
     * Immediately glides in a compact, language-neutral 3-bar coral wave pill and warms the
     * overlay surface when dictation starts.
     */
    static void showListening() {
        MAIN.removeCallbacks(SAFETY_HIDE);
        final int gen = ++listeningGeneration;
        showListeningInternal(gen, true);
    }

    private static void showListeningInternal(final int gen, boolean allowRetry) {
        if (gen != listeningGeneration) {
            return;
        }
        View anchor = resolveAnchor();
        if (anchor == null || anchor.getWidth() <= 0 || !anchor.isAttachedToWindow()) {
            if (allowRetry) {
                MAIN.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        showListeningInternal(gen, false);
                    }
                }, ANCHOR_RETRY_DELAY_MS);
            }
            return;
        }
        Context context = anchor.getContext();
        showingWaitingOnly = true;
        previousDisplayedText = "";
        renderState(anchor, context, null, null);
    }

    static void update(String committed, String partial) {
        MAIN.removeCallbacks(SAFETY_HIDE);
        listeningGeneration++;
        View anchor = resolveAnchor();
        if (anchor == null || anchor.getWidth() <= 0 || !anchor.isAttachedToWindow()) {
            return;
        }
        String safeCommitted = committed == null ? "" : committed.trim();
        String safePartial = partial == null ? "" : partial.trim();
        if (safeCommitted.isEmpty() && safePartial.isEmpty()) {
            return;
        }
        showingWaitingOnly = false;
        renderState(anchor, anchor.getContext(), safeCommitted, safePartial);
    }

    private static void renderState(
            View anchor,
            Context context,
            String committed,
            String partial) {
        try {
            boolean dark = isDarkTheme(anchor, context);
            Spot spot = spotFor(anchor);
            if (hostContainer != null && spot != currentSpot && RamblerRowMorph.isMoving()) {
                // The new words show up with the preview once the small bar has arrived.
                processing = false;
                paused = false;
                lastCommitted = committed;
                lastPartial = partial;
                return;
            }
            // There is no keyboard edge to dock to next to the small bar, so it floats there.
            boolean docked = spot == Spot.KEYBOARD && RamblerEnhancementsSettings.LIVE_PREVIEW_STYLE_DOCKED
                    .equals(RamblerEnhancementsSettings.readLivePreviewStyle(context));
            processing = false;
            paused = false;
            lastCommitted = committed;
            lastPartial = partial;
            int maxLines = resolveEffectiveMaxLines(context);
            ActiveBadges activeBadges = resolveActiveBadges(
                    context, RamblerFlagRuntime.getActivePackageName());
            String badgeKey = activeBadges == null ? "" : activeBadges.key();
            float density = context.getResources().getDisplayMetrics().density;
            int hostWidth = previewWidth(anchor);
            int hostHeight = Math.round(((maxLines == 1 ? 74f : 112f)
                    + (activeBadges != null ? 28f : 0f)) * density);
            int sideMargin = docked ? 0 : Math.round(12f * density);
            int maxTextWidth = Math.max(
                    Math.round(120f * density),
                    hostWidth - (sideMargin * 2) - Math.round(56f * density));

            boolean hasText = !showingWaitingOnly;
            boolean needsFreshWindow = hostContainer == null
                    || pillCard == null
                    || voiceBars == null
                    || textView == null
                    || !isShowing()
                    || currentDarkTheme != dark
                    || currentDockedStyle != docked
                    || currentSpot != spot
                    || currentMaxLines != maxLines
                    || !currentBadgeKey.equals(badgeKey);

            if (needsFreshWindow) {
                dismissImmediate();
                showingWaitingOnly = !hasText;
                currentSpot = spot;
                createAndShowWindow(
                        anchor,
                        context,
                        density,
                        dark,
                        docked,
                        maxLines,
                        hostWidth,
                        hostHeight,
                        maxTextWidth,
                        hasText,
                        committed,
                        partial,
                        activeBadges);
            } else {
                stopProcessingBreathe();
                voiceBars.setProcessingMode(false);
                voiceBars.setPausedMode(false);
                setWaveColorImmediate(dark ? DARK_LIVE_WAVE : LIGHT_LIVE_WAVE);

                boolean wasDismissing = dismissing;
                dismissing = false;
                dismissGeneration++;

                applyTextWithSmoothTail(committed, partial, dark, maxLines, maxTextWidth, hasText, density);

                if (wasDismissing) {
                    animatePillEnter(pillCard, density, docked);
                } else {
                    pillCard.animate().cancel();
                    if (pillCard.getAlpha() < 0.99f || pillCard.getTranslationY() != 0f) {
                        pillCard.animate()
                                .alpha(1.0f)
                                .translationY(0f)
                                .scaleX(1.0f)
                                .scaleY(1.0f)
                                .setDuration(120L)
                                .setInterpolator(STANDARD_DECEL)
                                .start();
                    }
                }
                voiceBars.start();
            }
        } catch (Throwable t) {
            RamblerLog.w(TAG, "Failed to update live preview overlay", t);
            dismissImmediate();
        }
    }

    static void markProcessing() {
        listeningGeneration++;
        LinearLayout card = pillCard;
        if (card == null || !isShowing() || dismissing) {
            return;
        }
        processing = true;
        paused = false;
        try {
            finishTailFade();
            if (voiceBars != null) {
                voiceBars.setProcessingMode(true);
                animateWaveToColor(
                        currentDarkTheme ? DARK_LIVE_WAVE : LIGHT_LIVE_WAVE,
                        currentDarkTheme ? DARK_PROCESSING_WAVE : LIGHT_PROCESSING_WAVE);
            }
            card.animate().cancel();
            stopProcessingBreatheOnly();
            ObjectAnimator breathe = ObjectAnimator.ofFloat(card, View.ALPHA, card.getAlpha(), 0.62f);
            breathe.setDuration(PROCESSING_BREATHE_MS);
            breathe.setRepeatCount(ValueAnimator.INFINITE);
            breathe.setRepeatMode(ValueAnimator.REVERSE);
            breathe.setInterpolator(new AccelerateDecelerateInterpolator());
            breathe.start();
            processingAnimator = breathe;
        } catch (Throwable ignored) {
        }
        MAIN.removeCallbacks(SAFETY_HIDE);
        MAIN.postDelayed(SAFETY_HIDE, PROCESSING_SAFETY_TIMEOUT_MS);
    }

    /** Keeps the words up, slightly dimmed, with a still pause sign instead of the moving bars. */
    static void markPaused() {
        listeningGeneration++;
        MAIN.removeCallbacks(SAFETY_HIDE);
        LinearLayout card = pillCard;
        if (card == null || !isShowing() || dismissing) {
            return;
        }
        processing = false;
        paused = true;
        try {
            finishTailFade();
            stopProcessingBreathe();
            if (voiceBars != null) {
                voiceBars.stop();
                voiceBars.setPausedMode(true);
                setWaveColorImmediate(currentDarkTheme ? DARK_PROCESSING_WAVE : LIGHT_PROCESSING_WAVE);
            }
            card.animate().cancel();
            card.animate()
                    .alpha(PAUSED_ALPHA)
                    .translationY(0f)
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .setDuration(120L)
                    .setInterpolator(STANDARD_DECEL)
                    .start();
        } catch (Throwable ignored) {
        }
    }

    static void hide() {
        MAIN.removeCallbacks(SAFETY_HIDE);
        listeningGeneration++;
        final LinearLayout card = pillCard;
        if (card == null || !isShowing()) {
            dismissImmediate();
            return;
        }
        if (dismissing) {
            return;
        }
        dismissing = true;
        showingWaitingOnly = false;
        previousDisplayedText = "";
        final int gen = ++dismissGeneration;
        stopProcessingBreathe();
        stopTailFade();
        if (voiceBars != null) {
            voiceBars.stop();
        }

        try {
            float density = card.getResources().getDisplayMetrics().density;
            card.animate().cancel();
            card.animate()
                    .alpha(0f)
                    .translationY((currentDockedStyle ? 6f : 10f) * density)
                    .scaleX(currentDockedStyle ? 1.0f : 0.95f)
                    .scaleY(currentDockedStyle ? 1.0f : 0.95f)
                    .setDuration(EXIT_DURATION_MS)
                    .setInterpolator(EMPHASIZED_ACCEL)
                    .withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            if (gen == dismissGeneration && dismissing) {
                                dismissImmediate();
                            }
                        }
                    })
                    .start();
        } catch (Throwable ignored) {
            dismissImmediate();
        }
    }

    private static void createAndShowWindow(
            View anchor,
            Context context,
            float density,
            boolean dark,
            boolean docked,
            int maxLines,
            int hostWidth,
            int hostHeight,
            int maxTextWidth,
            boolean hasText,
            String committed,
            String partial,
            ActiveBadges activeBadges) {
        RamblerPostDictationUndoChip.StackedHost stack =
                docked ? RamblerPostDictationUndoChip.resolveStackedHost() : null;
        FrameLayout host = new FrameLayout(context);
        host.setClipChildren(false);
        host.setClipToPadding(false);
        int bottomGap = docked ? 0 : Math.round(10f * density);
        int sideMargin = docked ? 0 : Math.round(12f * density);
        host.setPadding(sideMargin, stack != null ? 0 : Math.round(8f * density), sideMargin, bottomGap);

        LayoutTransition transition = new LayoutTransition();
        transition.enableTransitionType(LayoutTransition.CHANGING);
        transition.setDuration(LayoutTransition.CHANGING, LAYOUT_CHANGE_MS);
        transition.setInterpolator(LayoutTransition.CHANGING, STANDARD_DECEL);
        transition.setAnimator(LayoutTransition.APPEARING, null);
        transition.setAnimator(LayoutTransition.DISAPPEARING, null);
        host.setLayoutTransition(stack != null ? null : transition);

        LinearLayout card = new LinearLayout(context);
        boolean hasBadges = activeBadges != null;
        card.setOrientation(hasBadges ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        card.setGravity(hasBadges ? Gravity.START : Gravity.CENTER_VERTICAL);
        int padH = Math.round((docked ? 16f : 14f) * density);
        int padV = Math.round((docked ? 8f : 9f) * density);
        card.setPadding(padH, padV, padH, padV);
        card.setElevation((docked ? 2f : 6f) * density);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(resolveSurfaceBgColor(context, dark));
        if (docked) {
            float topR = 14f * density;
            bg.setCornerRadii(new float[]{topR, topR, topR, topR, 0f, 0f, 0f, 0f});
        } else {
            bg.setCornerRadius(20f * density);
        }
        bg.setStroke(Math.max(1, Math.round(density)), resolveSurfaceStrokeColor(context, dark));
        card.setBackground(bg);

        LayoutTransition cardTransition = new LayoutTransition();
        cardTransition.enableTransitionType(LayoutTransition.CHANGING);
        cardTransition.setDuration(LayoutTransition.CHANGING, LAYOUT_CHANGE_MS);
        cardTransition.setInterpolator(LayoutTransition.CHANGING, STANDARD_DECEL);
        card.setLayoutTransition(stack != null ? null : cardTransition);

        LinearLayout contentRow = card;
        if (hasBadges) {
            LinearLayout badgeRow = buildActiveBadgesRow(context, activeBadges, dark, density);
            LinearLayout.LayoutParams brLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            brLp.bottomMargin = Math.round(5f * density);
            card.addView(badgeRow, brLp);

            contentRow = new LinearLayout(context);
            contentRow.setOrientation(LinearLayout.HORIZONTAL);
            contentRow.setGravity(Gravity.CENTER_VERTICAL);
            card.addView(contentRow, new LinearLayout.LayoutParams(
                    docked ? ViewGroup.LayoutParams.MATCH_PARENT : ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        VoiceBarsView bars = new VoiceBarsView(context, density, dark ? DARK_LIVE_WAVE : LIGHT_LIVE_WAVE);
        LinearLayout.LayoutParams barsLp = new LinearLayout.LayoutParams(
                Math.round(15f * density), Math.round(16f * density));
        barsLp.setMarginEnd(0);
        contentRow.addView(bars, barsLp);

        TextView tv = new TextView(context);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        // Same line breaks as in lastLines.
        tv.setBreakStrategy(Layout.BREAK_STRATEGY_SIMPLE);
        tv.setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NONE);
        tv.setMaxLines(maxLines);
        tv.setMaxWidth(maxTextWidth);
        tv.setLineSpacing(Math.round(2f * density), 1.0f);
        tv.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        tv.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        tv.setFadingEdgeLength(Math.round(14f * density));
        if (maxLines == 1) {
            tv.setSingleLine(true);
            tv.setEllipsize(TextUtils.TruncateAt.START);
            tv.setHorizontalFadingEdgeEnabled(true);
        } else {
            tv.setVerticalFadingEdgeEnabled(true);
        }
        LinearLayout.LayoutParams tvLp = new LinearLayout.LayoutParams(
                docked ? 0 : ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                docked ? 1.0f : 0.0f);
        contentRow.addView(tv, tvLp);
        if (stack != null) {
            // Apps move with the bar's height, so it can grow a line but never shrinks back.
            tv.setText("Ag");
            tv.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
            card.setMinimumHeight(tv.getMeasuredHeight() + 2 * padV);
            tv.setText("");
            card.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                int height = b - t;
                if (height > v.getMinimumHeight()) {
                    v.post(() -> v.setMinimumHeight(height));
                }
            });
        }

        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                docked ? ViewGroup.LayoutParams.MATCH_PARENT : ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                (currentSpot == Spot.BELOW_BAR ? Gravity.TOP : Gravity.BOTTOM) | (docked ? Gravity.FILL_HORIZONTAL : Gravity.CENTER_HORIZONTAL));
        host.addView(card, cardLp);

        if (stack != null) {
            host.setTag(DOCKED_TAG);
            stack.holder.addView(
                    host,
                    Math.max(0, Math.min(stack.insertIndex, stack.holder.getChildCount())),
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            dockedIn = stack.holder;
        } else {
            int x = previewX(anchor);
            int y = previewY(anchor, currentSpot, hostHeight);
            PopupWindow win = new PopupWindow(host, hostWidth, hostHeight, false);
            win.setTouchable(false);
            win.setFocusable(false);
            win.setInputMethodMode(PopupWindow.INPUT_METHOD_NOT_NEEDED);
            win.setClippingEnabled(false);
            win.setAnimationStyle(0);
            win.showAtLocation(anchor, Gravity.TOP | Gravity.LEFT, x, y);
            shownX = x;
            shownY = y;
            popup = win;
        }

        hostContainer = host;
        pillCard = card;
        voiceBars = bars;
        textView = tv;
        currentDarkTheme = dark;
        currentDockedStyle = docked;
        currentMaxLines = maxLines;
        currentBadgeKey = activeBadges == null ? "" : activeBadges.key();
        startFollowing(anchor);
        dismissing = false;
        dismissGeneration++;

        applyTextWithSmoothTail(committed, partial, dark, maxLines, maxTextWidth, hasText, density);
        animatePillEnter(card, density, docked);
        bars.start();
    }

    private static void applyTextWithSmoothTail(
            String committed,
            String partial,
            boolean dark,
            int maxLines,
            int maxTextWidth,
            boolean hasText,
            float density) {
        TextView tv = textView;
        VoiceBarsView bars = voiceBars;
        if (tv == null || bars == null) {
            return;
        }
        stopTailFade();
        LinearLayout.LayoutParams barsLp = (LinearLayout.LayoutParams) bars.getLayoutParams();
        if (!hasText) {
            if (barsLp != null && barsLp.getMarginEnd() != 0) {
                barsLp.setMarginEnd(0);
                bars.setLayoutParams(barsLp);
            }
            tv.setText("");
            tv.setVisibility(View.GONE);
            previousDisplayedText = "";
            return;
        }

        int gapPx = Math.round(9f * density);
        if (barsLp != null && barsLp.getMarginEnd() != gapPx) {
            barsLp.setMarginEnd(gapPx);
            bars.setLayoutParams(barsLp);
        }
        tv.setMaxLines(maxLines);
        tv.setMaxWidth(maxTextWidth);
        if (tv.getVisibility() != View.VISIBLE) {
            tv.setVisibility(View.VISIBLE);
        }

        final StyledTailResult result = maxLines == 1
                ? buildStyledTail(committed, partial, MAX_VISIBLE_CHARS_ONE_LINE)
                : lastLines(joinTail(committed, partial), tv, maxTextWidth, maxLines);
        if (result.visibleText.isEmpty()) {
            return;
        }

        int stableEnd = computeCommonPrefixWordEnd(previousDisplayedText, result.fullText)
                - result.hiddenChars;
        // Never animate over already-committed text; animate only newly arrived suffix in the partial.
        final int fadeStart = Math.max(result.partialStartInVisible, stableEnd);
        final int textLen = result.visibleText.length();
        previousDisplayedText = result.fullText;

        if (fadeStart >= textLen) {
            tv.setText(renderStyledText(result, dark, -1, 1.0f));
            return;
        }

        final int partialColor = dark ? DARK_PARTIAL_TEXT : LIGHT_PARTIAL_TEXT;
        final int targetAlpha = Color.alpha(partialColor);
        final int startAlpha = Math.max(36, targetAlpha / 4);

        ValueAnimator fade = ValueAnimator.ofInt(startAlpha, targetAlpha);
        fade.setDuration(TAIL_FADE_DURATION_MS);
        fade.setInterpolator(STANDARD_DECEL);
        fade.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                TextView currentTv = textView;
                if (currentTv == null || dismissing) {
                    return;
                }
                int alpha = (Integer) animation.getAnimatedValue();
                float fraction = targetAlpha > 0 ? ((float) alpha / (float) targetAlpha) : 1.0f;
                currentTv.setText(renderStyledText(result, dark, fadeStart, fraction));
            }
        });
        tv.setText(renderStyledText(result, dark, fadeStart, (float) startAlpha / Math.max(1f, targetAlpha)));
        fade.start();
        tailFadeAnimator = fade;
    }

    /**
     * Resolves {@code [background, foreground]} colors for the Live Preview translation badge
     * strictly matching the keyboard's active {@code dark} polarity (independent of system UI mode).
     */
    static int[] resolveTranslateBadgeColors(Context context, boolean dark) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.paletteForMode(context, dark);
        return new int[]{pal.selected, pal.accent};
    }

    private static LinearLayout buildActiveBadgesRow(
            Context context, ActiveBadges badges, boolean dark, float density) {
        LinearLayout row = new LinearLayout(context);
        row.setTag(ACTIVE_BADGES_TAG);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        int gap = Math.round(6f * density);
        if (badges.translateLabel != null) {
            int[] trColors = resolveTranslateBadgeColors(context, dark);
            TextView pill = buildBadgePill(
                    context, badges.translateLabel, trColors[0], trColors[1], density);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (badges.ruleLabel != null) {
                lp.setMarginEnd(gap);
            }
            row.addView(pill, lp);
        }
        if (badges.ruleLabel != null) {
            int bg = dark ? 0x22FFFFFF : 0x12000000;
            int fg = dark ? DARK_FINAL_TEXT : LIGHT_FINAL_TEXT;
            TextView pill = buildBadgePill(context, badges.ruleLabel, bg, fg, density);
            row.addView(pill, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        return row;
    }

    private static TextView buildBadgePill(
            Context context, String label, int bgColor, int fgColor, float density) {
        TextView tv = new TextView(context);
        tv.setText(label);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setMaxWidth(Math.round(160f * density));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        tv.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        tv.setTextColor(fgColor);
        int padH = Math.round(8f * density);
        int padV = Math.round(2f * density);
        tv.setPadding(padH, padV, padH, padV);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(999f * density);
        bg.setColor(bgColor);
        tv.setBackground(bg);
        return tv;
    }

    private static void animatePillEnter(LinearLayout card, float density, boolean docked) {
        card.animate().cancel();
        card.setAlpha(0f);
        card.setTranslationY((docked ? 8f : 12f) * density);
        card.setScaleX(docked ? 1.0f : 0.94f);
        card.setScaleY(docked ? 1.0f : 0.94f);
        card.animate()
                .alpha(1.0f)
                .translationY(0f)
                .scaleX(1.0f)
                .scaleY(1.0f)
                .setDuration(ENTER_DURATION_MS)
                .setInterpolator(EMPHASIZED_DECEL)
                .start();
    }

    private static void stopProcessingBreathe() {
        stopProcessingBreatheOnly();
        stopWaveColorTransition();
    }

    private static void stopProcessingBreatheOnly() {
        ObjectAnimator anim = processingAnimator;
        processingAnimator = null;
        if (anim != null) {
            try {
                anim.cancel();
            } catch (Throwable ignored) {
            }
        }
    }

    /** Jumps to the end of the fade. No more words follow, so stopping halfway would leave the last one faint. */
    private static void finishTailFade() {
        ValueAnimator anim = tailFadeAnimator;
        tailFadeAnimator = null;
        if (anim != null) {
            anim.end();
        }
    }

    private static void stopTailFade() {
        ValueAnimator anim = tailFadeAnimator;
        tailFadeAnimator = null;
        if (anim != null) {
            try {
                anim.cancel();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void setWaveColorImmediate(int color) {
        stopWaveColorTransition();
        VoiceBarsView bars = voiceBars;
        if (bars != null) {
            bars.setBarColor(color);
        }
    }

    private static void animateWaveToColor(int fromColor, int toColor) {
        stopWaveColorTransition();
        final VoiceBarsView bars = voiceBars;
        if (bars == null) {
            return;
        }
        ValueAnimator anim = ValueAnimator.ofArgb(fromColor, toColor);
        anim.setDuration(DOT_COLOR_TRANSITION_MS);
        anim.setInterpolator(STANDARD_DECEL);
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                bars.setBarColor((Integer) animation.getAnimatedValue());
            }
        });
        anim.start();
        waveColorAnimator = anim;
    }

    private static void stopWaveColorTransition() {
        ValueAnimator anim = waveColorAnimator;
        waveColorAnimator = null;
        if (anim != null) {
            try {
                anim.cancel();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void dismissImmediate() {
        MAIN.removeCallbacks(SAFETY_HIDE);
        stopFollowing();
        stopProcessingBreathe();
        stopTailFade();
        if (voiceBars != null) {
            voiceBars.stop();
        }
        dismissing = false;
        showingWaitingOnly = false;
        previousDisplayedText = "";
        PopupWindow win = popup;
        ViewGroup holder = dockedIn;
        View host = hostContainer;
        popup = null;
        dockedIn = null;
        hostContainer = null;
        pillCard = null;
        voiceBars = null;
        textView = null;
        currentBadgeKey = "";
        if (holder != null && host != null) {
            holder.removeView(host);
        }
        if (win != null) {
            try {
                win.dismiss();
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * Formats committed segments + live partial with subtle two-tone contrast and trims long
     * dictations from the front at a word boundary so the latest words stay visible.
     */
    static CharSequence formatStyledTail(String committed, String partial, boolean dark) {
        return formatStyledTail(committed, partial, dark, MAX_VISIBLE_CHARS_ONE_LINE);
    }

    static CharSequence formatStyledTail(
            String committed, String partial, boolean dark, int maxVisibleChars) {
        StyledTailResult result = buildStyledTail(committed, partial, maxVisibleChars);
        if (result.visibleText.isEmpty()) {
            return "";
        }
        return renderStyledText(result, dark, -1, 1.0f);
    }

    private static final class StyledTailResult {
        final String visibleText;
        final int partialStartInVisible;
        final String fullText;
        /** Where a position in {@link #fullText} moves to in {@link #visibleText}, subtracted. */
        final int hiddenChars;

        StyledTailResult(String visibleText, int partialStartInVisible, String fullText, int hiddenChars) {
            this.visibleText = visibleText;
            this.partialStartInVisible = partialStartInVisible;
            this.fullText = fullText;
            this.hiddenChars = hiddenChars;
        }

        static StyledTailResult all(String text, int partialStart) {
            return new StyledTailResult(text, partialStart, text, 0);
        }

        StyledTailResult from(int start) {
            return new StyledTailResult(
                    fullText.substring(start), Math.max(0, partialStartInVisible - start), fullText, start);
        }
    }

    /**
     * Only the last lines that fit, measured with the real font and width. A fixed number of letters
     * hid the newest words below the box on narrow screens, with large text or wide letters.
     */
    private static StyledTailResult lastLines(
            StyledTailResult all, TextView tv, int maxTextWidth, int maxLines) {
        String text = all.fullText;
        int start = 0;
        if (text.length() > 2 * MEASURED_CHARS_STEP) {
            start = (text.length() / MEASURED_CHARS_STEP - 1) * MEASURED_CHARS_STEP;
            int space = text.indexOf(' ', start);
            if (space >= 0 && space < start + 40) {
                start = space + 1;
            } else if (Character.isLowSurrogate(text.charAt(start))) {
                start++;
            }
        }
        // A little narrower than the box, so rounding can't push a word onto one more line there.
        int width = Math.max(1, maxTextWidth - 4);
        StaticLayout layout = StaticLayout.Builder
                .obtain(text, start, text.length(), tv.getPaint(), width)
                .setBreakStrategy(Layout.BREAK_STRATEGY_SIMPLE)
                .setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NONE)
                .setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_LTR)
                .build();
        int hiddenLines = layout.getLineCount() - maxLines;
        if (hiddenLines > 0) {
            start = layout.getLineStart(hiddenLines);
        }
        return start == 0 ? all : all.from(start);
    }

    private static StyledTailResult joinTail(String committed, String partial) {
        String safeCommitted = committed == null ? "" : committed.trim();
        String safePartial = partial == null ? "" : partial.trim();
        if (safeCommitted.isEmpty() && safePartial.isEmpty()) {
            return StyledTailResult.all("", 0);
        }

        String joined;
        int partialStartInJoined;
        if (safeCommitted.isEmpty()) {
            joined = safePartial;
            partialStartInJoined = 0;
        } else if (safePartial.isEmpty()) {
            joined = safeCommitted;
            partialStartInJoined = safeCommitted.length();
        } else {
            boolean needSpace = !isPunctuationPrefix(safePartial.charAt(0));
            joined = needSpace ? (safeCommitted + " " + safePartial) : (safeCommitted + safePartial);
            partialStartInJoined = joined.length() - safePartial.length();
        }
        return StyledTailResult.all(joined, partialStartInJoined);
    }

    private static StyledTailResult buildStyledTail(
            String committed, String partial, int maxVisibleChars) {
        StyledTailResult all = joinTail(committed, partial);
        String joined = all.fullText;
        int partialStartInJoined = all.partialStartInVisible;
        int limit = Math.max(24, maxVisibleChars);
        int cutIndex = 0;
        boolean ellipsized = false;
        if (joined.length() > limit) {
            int rawCut = joined.length() - limit;
            int nextSpace = joined.indexOf(' ', rawCut);
            if (nextSpace > 0 && nextSpace < joined.length() - 12) {
                cutIndex = nextSpace + 1;
            } else {
                cutIndex = rawCut;
            }
            ellipsized = cutIndex > 0;
        }

        StringBuilder visible = new StringBuilder();
        if (ellipsized) {
            visible.append("\u2026 ");
        }
        int prefixLen = visible.length();
        visible.append(joined.substring(cutIndex));
        int partialStartInVisible = Math.min(
                visible.length(),
                prefixLen + Math.max(0, partialStartInJoined - cutIndex));
        return new StyledTailResult(
                visible.toString(), partialStartInVisible, joined, cutIndex - prefixLen);
    }

    private static CharSequence renderStyledText(
            StyledTailResult result,
            boolean dark,
            int fadeTailStart,
            float tailAlphaFraction) {
        SpannableStringBuilder sb = new SpannableStringBuilder(result.visibleText);
        int len = sb.length();
        if (len == 0) {
            return sb;
        }
        int finalColor = dark ? DARK_FINAL_TEXT : LIGHT_FINAL_TEXT;
        int partialColor = dark ? DARK_PARTIAL_TEXT : LIGHT_PARTIAL_TEXT;
        int partialStart = Math.max(0, Math.min(result.partialStartInVisible, len));

        if (partialStart > 0) {
            sb.setSpan(
                    new ForegroundColorSpan(finalColor),
                    0,
                    partialStart,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if (partialStart < len) {
            if (fadeTailStart >= partialStart && fadeTailStart < len && tailAlphaFraction < 0.99f) {
                if (fadeTailStart > partialStart) {
                    sb.setSpan(
                            new ForegroundColorSpan(partialColor),
                            partialStart,
                            fadeTailStart,
                            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
                int fadedAlpha = Math.max(
                        24,
                        Math.min(255, Math.round(Color.alpha(partialColor) * tailAlphaFraction)));
                int fadedColor = (partialColor & 0x00FFFFFF) | (fadedAlpha << 24);
                sb.setSpan(
                        new ForegroundColorSpan(fadedColor),
                        fadeTailStart,
                        len,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            } else {
                sb.setSpan(
                        new ForegroundColorSpan(partialColor),
                        partialStart,
                        len,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        return sb;
    }

    private static int computeCommonPrefixWordEnd(String previous, String next) {
        if (previous == null || previous.isEmpty() || next == null || next.isEmpty()) {
            return 0;
        }
        int max = Math.min(previous.length(), next.length());
        int i = 0;
        while (i < max && previous.charAt(i) == next.charAt(i)) {
            i++;
        }
        return i;
    }

    static int resolveEffectiveMaxLines(Context context) {
        if (context == null) {
            return 2;
        }
        if (RamblerEnhancementsSettings.readLivePreviewCompact(context)) {
            return 1;
        }
        return isCompactViewport(context) ? 1 : 2;
    }

    private static boolean isCompactViewport(Context context) {
        if (context == null || context.getResources() == null) {
            return false;
        }
        Configuration cfg = context.getResources().getConfiguration();
        if (cfg == null) {
            return false;
        }
        if (cfg.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            return true;
        }
        return cfg.screenHeightDp > 0 && cfg.screenHeightDp < COMPACT_VIEWPORT_HEIGHT_DP;
    }

    static int resolveSurfaceBgColor(Context context, boolean dark) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && context != null) {
            try {
                int base = context.getColor(
                        dark ? android.R.color.system_neutral1_900 : android.R.color.system_neutral1_50);
                int alpha = dark ? 0xEE : 0xF5;
                return (base & 0x00FFFFFF) | (alpha << 24);
            } catch (Throwable ignored) {
            }
        }
        return dark ? DARK_BG_FALLBACK : LIGHT_BG_FALLBACK;
    }

    static int resolveSurfaceStrokeColor(Context context, boolean dark) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && context != null) {
            try {
                int base = context.getColor(
                        dark ? android.R.color.system_neutral2_600 : android.R.color.system_neutral2_300);
                int alpha = dark ? 0x4D : 0x40;
                return (base & 0x00FFFFFF) | (alpha << 24);
            } catch (Throwable ignored) {
            }
        }
        return dark ? DARK_STROKE_FALLBACK : LIGHT_STROKE_FALLBACK;
    }

    private static View resolveAnchor() {
        View bar = minimizedBarRef == null ? null : minimizedBarRef.get();
        if (bar != null && bar.isAttachedToWindow() && bar.isShown() && bar.getWidth() > 0) {
            return bar;
        }
        View top = RamblerPostDictationUndoChip.resolveKeyboardTopView();
        if (top != null && top.getWidth() > 0 && top.isAttachedToWindow()) {
            return top;
        }
        return RamblerPostDictationUndoChip.resolveToolbarHeaderView();
    }

    /**
     * Resolves dark/light polarity from Gboard's live active keyboard theme first (supporting
     * AMOLED, Frosted Glass, custom themes, and dark Gboard on light Android or vice versa),
     * falling back to system {@code uiMode} outside Gboard.
     */
    private static boolean isDarkTheme(View anchor, Context context) {
        if (anchor != null) {
            try {
                int headerFg = RamblerWidgetThemeHelper.resolveHeaderIconColor(anchor);
                return RamblerWidgetThemeHelper.relativeLuminance(headerFg) >= 0.45;
            } catch (Throwable ignored) {
            }
        }
        return isDarkTheme(context);
    }

    private static boolean isDarkTheme(Context context) {
        if (context == null || context.getResources() == null) {
            return true;
        }
        int mode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private static boolean isPunctuationPrefix(char c) {
        return c == '.' || c == ',' || c == '!' || c == '?' || c == ';' || c == ':';
    }

    /**
     * Compact, language-neutral 3-bar mini-waveform that reacts smoothly to live mic amplitude
     * while listening and settles into a calm muted wave while Rambler processes.
     */
    private static final class VoiceBarsView extends View {
        private final float density;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF barRect = new RectF();
        private final float[] currentHeights = {0.35f, 0.55f, 0.35f};
        private ValueAnimator ticker;
        private float phase = 0f;
        private float smoothedEnergy = 0f;
        private boolean processingMode = false;
        private boolean pausedMode = false;

        VoiceBarsView(Context context, float density, int initialColor) {
            super(context);
            this.density = density;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(initialColor);
        }

        void setBarColor(int color) {
            paint.setColor(color);
            invalidate();
        }

        void setProcessingMode(boolean processing) {
            this.processingMode = processing;
            invalidate();
        }

        void setPausedMode(boolean paused) {
            this.pausedMode = paused;
            invalidate();
        }

        void start() {
            if (ticker != null && ticker.isRunning()) {
                return;
            }
            ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
            anim.setDuration(1000L);
            anim.setRepeatCount(ValueAnimator.INFINITE);
            anim.setInterpolator(new LinearInterpolator());
            anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    step();
                    invalidate();
                }
            });
            anim.start();
            ticker = anim;
        }

        void stop() {
            ValueAnimator anim = ticker;
            ticker = null;
            if (anim != null) {
                try {
                    anim.cancel();
                } catch (Throwable ignored) {
                }
            }
        }

        private void step() {
            phase += processingMode ? 0.085f : 0.16f;
            if (phase > 62.83185f) {
                phase -= 62.83185f;
            }
            float targetEnergy = 0f;
            if (!processingMode) {
                long ageMs = SystemClock.uptimeMillis() - latestSpeechLevelMs;
                if (latestSpeechLevelMs > 0L && ageMs >= 0L && ageMs <= SPEECH_LEVEL_STALE_MS) {
                    targetEnergy = Math.min(1.0f, latestSpeechLevel / 85.0f);
                }
            }
            float rate = targetEnergy > smoothedEnergy ? 0.35f : 0.16f;
            smoothedEnergy += (targetEnergy - smoothedEnergy) * rate;

            float[] phases = {0.0f, 1.35f, 2.7f};
            float[] weights = {0.78f, 1.0f, 0.82f};
            for (int i = 0; i < 3; i++) {
                float wave = 0.5f + 0.5f * (float) Math.sin(phase + phases[i]);
                float minFrac = processingMode ? 0.24f : 0.26f;
                float idleAmp = processingMode ? 0.22f : 0.26f;
                float voiceAmp = processingMode ? 0.0f : (0.52f * smoothedEnergy);
                float target = Math.min(1.0f, minFrac + (idleAmp + voiceAmp) * wave * weights[i]);
                currentHeights[i] += (target - currentHeights[i]) * 0.32f;
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            float barW = Math.max(2.0f * density, w * 0.19f);
            float gap = Math.max(1.8f * density, (w - barW * 3f) * 0.5f);
            float totalW = barW * 3f + gap * 2f;
            float startX = (w - totalW) * 0.5f;
            float maxH = h * 0.88f;
            float minH = barW;
            float radius = barW * 0.5f;

            if (pausedMode) {
                float pauseH = maxH * 0.72f;
                float pauseTop = (h - pauseH) * 0.5f;
                for (int side = -1; side <= 1; side += 2) {
                    float center = w * 0.5f + side * barW;
                    barRect.set(center - barW * 0.5f, pauseTop, center + barW * 0.5f, pauseTop + pauseH);
                    canvas.drawRoundRect(barRect, radius, radius, paint);
                }
                return;
            }
            for (int i = 0; i < 3; i++) {
                float bh = Math.max(minH, maxH * currentHeights[i]);
                float top = (h - bh) * 0.5f;
                float left = startX + i * (barW + gap);
                barRect.set(left, top, left + barW, top + bh);
                canvas.drawRoundRect(barRect, radius, radius, paint);
            }
        }
    }
}
