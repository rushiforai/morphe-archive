package app.template.extension.zalo.navigation;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import app.template.extension.zalo.call.RecordingLibrary;
import app.template.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.template.extension.zalo.settings.RestartPrompt;
import app.template.extension.zalo.settings.ZenPrefs;
import app.template.extension.zalo.settings.ZenSettingsPage;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;
import app.template.extension.zalo.update.ZenReleaseCheck;
import app.template.extension.zalo.update.ZenUpdatePanel;

/**
 * Floating circular gear button anchored at the right edge of the left/messages pane
 * above the bottom dock, showing a once-per-day spinning red spark state when an update is ready,
 * and otherwise expanding into 4 quick-action circles with rounded-left pill cards.
 */
final class ZenFloatingMenu {
    private static final int FAB_SIZE_DP = MessageProfileHeader.AVATAR_SIZE_DP; // 44dp, matching header avatar
    private static final int MINI_SIZE_DP = 38;
    private static final int ITEM_GAP_DP = 10;
    private static final int DOCK_GAP_DP = 14;

    private final ViewGroup frame;
    private final View pager;
    private final View dock;
    private final int[] frameLoc = new int[2];
    private final int[] targetLoc = new int[2];

    private FrameLayout scrim;
    private FrameLayout fabContainer;
    private LiquidGlassView fabGlass;
    private GradientDrawable fabFallbackBg;
    private ImageView fabIcon;
    private GearIconDrawable gearDrawable;
    private UpdateFabGear updateGearDrawable;
    private ZenWheelCatOverlay catOverlay;

    private final FrameLayout[] itemRows = new FrameLayout[4];
    private final FrameLayout[] labelCards = new FrameLayout[4];
    private final GradientDrawable[] labelCardBgs = new GradientDrawable[4];
    private final TextView[] itemLabels = new TextView[4];
    private final FrameLayout[] miniCircles = new FrameLayout[4];
    private final LiquidGlassView[] miniGlasses = new LiquidGlassView[4];
    private final GradientDrawable[] miniFallbackBgs = new GradientDrawable[4];
    private final MenuIconDrawable[] miniIcons = new MenuIconDrawable[4];

    private boolean expanded;
    private boolean darkMode;
    private boolean glassMode;
    private boolean updateSparkActive;
    private boolean ambientCatScheduled;
    private boolean ambientCatPlayed;
    private boolean updateHopPlayed;
    private int tapCount;
    private long lastTapElapsedMs;
    private final Runnable ambientCatRunnable = new Runnable() {
        @Override public void run() {
            if (ambientCatPlayed || fabContainer == null || !fabContainer.isAttachedToWindow()) return;
            ambientCatPlayed = true;
            if (!expanded && fabContainer.getVisibility() == View.VISIBLE
                    && catOverlay != null && !catOverlay.isRunning() && !updateSparkActive) {
                catOverlay.start(ZenWheelCatOverlay.MODE_FULL);
            }
        }
    };
    private int lastCenterX = Integer.MIN_VALUE;
    private int lastBottomMargin = Integer.MIN_VALUE;
    private int minRowLeft = 0;

    // Scroll-driven hide: swiping the content up shrinks the button away, pulling it back down brings it back.
    private static final int SCROLL_SLOP_PX_DP = 6;
    private View watchedList;
    private int lastScrollOffset = -1;
    private int scrollAccumulator;
    private boolean collapsedByScroll;
    private View lastSyncListColumn;
    private android.animation.ValueAnimator collapseAnimator;

    ZenFloatingMenu(ViewGroup frame, View pager, View dock) {
        this.frame = frame;
        this.pager = pager;
        this.dock = dock;
        this.darkMode = ZaloUi.isDarkMode(frame.getContext());
        this.glassMode = ZenLiquidGlass.isActive(frame.getContext());
        buildViews();
    }

    private void buildViews() {
        Context ctx = frame.getContext();
        int fabPx = dp(ctx, FAB_SIZE_DP);
        int miniPx = dp(ctx, MINI_SIZE_DP);
        int cardH = dp(ctx, 32);

        scrim = new FrameLayout(ctx);
        scrim.setVisibility(View.GONE);
        scrim.setClickable(true);
        scrim.setElevation(dpf(ctx, 11f));
        scrim.setOnClickListener(v -> collapse());
        frame.addView(scrim, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        fabContainer = new FrameLayout(ctx);
        fabContainer.setElevation(dpf(ctx, 14f));
        fabContainer.setClipToPadding(false);
        fabContainer.setClipChildren(false);
        fabContainer.setContentDescription("Menu nhanh Zen");

        fabGlass = ZenLiquidGlass.createSurface(ctx, pager, ZenLiquidGlass.CAPSULE_RADIUS_DP, false);
        disableGlassTouchInterception(fabGlass);
        fabGlass.setElevation(0f);
        fabContainer.addView(fabGlass, new FrameLayout.LayoutParams(fabPx, fabPx));

        fabFallbackBg = new GradientDrawable();
        fabFallbackBg.setShape(GradientDrawable.OVAL);

        gearDrawable = new GearIconDrawable(ctx);
        updateGearDrawable = new UpdateFabGear(ctx, 0xFFFB4D58);
        fabIcon = new ImageView(ctx);
        fabIcon.setScaleType(ImageView.ScaleType.CENTER);
        fabIcon.setImageDrawable(gearDrawable);
        fabIcon.setElevation(dpf(ctx, 8f));
        fabContainer.addView(fabIcon, new FrameLayout.LayoutParams(fabPx, fabPx));

        attachBouncyPress(fabContainer, this::onFabTapped);
        FrameLayout.LayoutParams fabLp = new FrameLayout.LayoutParams(fabPx, fabPx, Gravity.BOTTOM | Gravity.LEFT);
        frame.addView(fabContainer, fabLp);

        catOverlay = new ZenWheelCatOverlay(frame, dpf(ctx, 15f));
        catOverlay.setWheelSpinListener(deg -> {
            if (!expanded && fabIcon != null) fabIcon.setRotation(deg);
        });

        fabContainer.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) {
                refreshUpdateBadgeState(true);
                if (!ambientCatScheduled && !ambientCatPlayed) {
                    ambientCatScheduled = true;
                    long delayMs = 8_000L + new java.util.Random().nextInt(12_001);
                    fabContainer.postDelayed(ambientCatRunnable, delayMs);
                }
                startScrollWatch();
            }

            @Override public void onViewDetachedFromWindow(View v) {
                stopScrollWatch();
                fabContainer.removeCallbacks(ambientCatRunnable);
                updateGearDrawable.stop();
                if (catOverlay != null) catOverlay.cancel();
            }
        });

        String[] titles = {
            "Cài đặt Zalo",
            "Cài đặt Zen",
            "Liquid Glass",
            "Danh sách ghi âm"
        };
        int[] kinds = {
            MenuIconDrawable.KIND_ZALO_SETTINGS,
            MenuIconDrawable.KIND_ZEN_SETTINGS,
            MenuIconDrawable.KIND_GLASS,
            MenuIconDrawable.KIND_RECORDINGS
        };
        int circleOffsetInRow = (fabPx - miniPx) / 2;
        int overlapIntoCircle = miniPx / 2;

        for (int i = 0; i < 4; i++) {
            final int index = i;
            FrameLayout row = new FrameLayout(ctx);
            row.setVisibility(View.GONE);
            row.setElevation(dpf(ctx, 12f));
            row.setClipChildren(false);
            row.setClipToPadding(false);

            FrameLayout card = new FrameLayout(ctx);
            card.setElevation(dpf(ctx, 3f));
            GradientDrawable cardBg = new GradientDrawable();
            float r = dpf(ctx, 16f);
            cardBg.setCornerRadii(new float[] { r, r, 0f, 0f, 0f, 0f, r, r });
            card.setBackground(cardBg);

            TextView label = new TextView(ctx);
            label.setText(titles[i]);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            label.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            label.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            label.setSingleLine(true);
            label.setPadding(dp(ctx, 14), 0, overlapIntoCircle + dp(ctx, 10), 0);
            card.addView(label, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, cardH, Gravity.CENTER_VERTICAL));

            FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, cardH, Gravity.END | Gravity.CENTER_VERTICAL);
            cardLp.rightMargin = circleOffsetInRow + overlapIntoCircle;
            row.addView(card, cardLp);

            FrameLayout circle = new FrameLayout(ctx);
            circle.setElevation(dpf(ctx, 10f));
            LiquidGlassView miniGlass = ZenLiquidGlass.createSurface(ctx, pager, ZenLiquidGlass.CAPSULE_RADIUS_DP, false);
            disableGlassTouchInterception(miniGlass);
            miniGlass.setElevation(0f);
            circle.addView(miniGlass, new FrameLayout.LayoutParams(miniPx, miniPx));

            GradientDrawable miniBg = new GradientDrawable();
            miniBg.setShape(GradientDrawable.OVAL);
            MenuIconDrawable iconDrawable = new MenuIconDrawable(ctx, kinds[i]);
            ImageView iconView = new ImageView(ctx);
            iconView.setScaleType(ImageView.ScaleType.CENTER);
            iconView.setImageDrawable(iconDrawable);
            iconView.setElevation(dpf(ctx, 8f));
            circle.addView(iconView, new FrameLayout.LayoutParams(miniPx, miniPx));

            FrameLayout.LayoutParams circleLp = new FrameLayout.LayoutParams(
                miniPx, miniPx, Gravity.END | Gravity.CENTER_VERTICAL);
            circleLp.rightMargin = circleOffsetInRow;
            row.addView(circle, circleLp);

            attachBouncyPress(row, () -> handleAction(index));

            FrameLayout.LayoutParams rowLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, miniPx + dp(ctx, 4), Gravity.BOTTOM | Gravity.LEFT);
            frame.addView(row, rowLp);

            itemRows[i] = row;
            labelCards[i] = card;
            labelCardBgs[i] = cardBg;
            itemLabels[i] = label;
            miniCircles[i] = circle;
            miniGlasses[i] = miniGlass;
            miniFallbackBgs[i] = miniBg;
            miniIcons[i] = iconDrawable;
        }
        applyTheme();
        if (fabContainer.isAttachedToWindow()) {
            refreshUpdateBadgeState(true);
        }
    }

    private static void disableGlassTouchInterception(LiquidGlassView glass) {
        glass.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        glass.setPressEffect(false);
        glass.setClickable(false);
        glass.setFocusable(false);
    }

    void sync(boolean messagesVisible, View listColumn, boolean foldDock, View dockHost,
              int dockHeight, int bottomInset, boolean hideForOverlay) {
        Context ctx = frame.getContext();
        boolean curDark = ZaloUi.isDarkMode(ctx);
        boolean curGlass = ZenLiquidGlass.isActive(ctx);
        if (curDark != darkMode || curGlass != glassMode) {
            darkMode = curDark;
            glassMode = curGlass;
            applyTheme();
        }

        boolean compactFold = foldDock && listColumn != null && listColumn.getWidth() > 0
            && listColumn.getWidth() <= dp(ctx, 96);
        if (!messagesVisible || hideForOverlay || compactFold || dockHost == null
                || !dockHost.isShown() || frame.getWidth() <= 0) {
            if (expanded) collapseImmediate();
            if (catOverlay != null && catOverlay.isRunning()) catOverlay.cancel();
            updateGearDrawable.stop();
            if (fabContainer.getVisibility() != View.GONE) fabContainer.setVisibility(View.GONE);
            return;
        }
        if (collapsedByScroll && listColumn != lastSyncListColumn) {
            // The list being followed changed (tab switch, pane swap): bring the button back instead of
            // leaving it shrunken to nothing.
            collapsedByScroll = false;
            scrollAccumulator = 0;
            fabContainer.animate().cancel();
            fabContainer.setScaleX(1f);
            fabContainer.setScaleY(1f);
            fabContainer.setAlpha(1f);
            fabContainer.setTranslationY(0f);
        }
        lastSyncListColumn = listColumn;
        if (fabContainer.getVisibility() != View.VISIBLE) {
            fabContainer.setVisibility(View.VISIBLE);
            refreshUpdateBadgeState(false);
        }

        int fabPx = dp(ctx, FAB_SIZE_DP);
        int paneLeft = 0;
        int paneRight = frame.getWidth();
        if (foldDock && listColumn != null && listColumn.getWidth() > 0) {
            frame.getLocationInWindow(frameLoc);
            listColumn.getLocationInWindow(targetLoc);
            paneLeft = Math.max(0, targetLoc[0] - frameLoc[0]);
            paneRight = Math.min(frame.getWidth(), paneLeft + listColumn.getWidth());
        } else {
            int actionBarId = frame.getResources().getIdentifier("zalo_action_bar", "id", ctx.getPackageName());
            View actionBar = actionBarId != 0 ? frame.findViewById(actionBarId) : null;
            if (actionBar != null && actionBar.isShown() && actionBar.getWidth() > 0) {
                frame.getLocationInWindow(frameLoc);
                actionBar.getLocationInWindow(targetLoc);
                paneLeft = Math.max(0, targetLoc[0] - frameLoc[0]);
                paneRight = Math.min(frame.getWidth(), paneLeft + actionBar.getWidth());
            }
        }
        minRowLeft = paneLeft + dp(ctx, 8);
        int targetCenterX = paneRight - dp(ctx, 8 + 20);
        int baseBottom = resolveDockTopFromFrameBottom(dockHost, dockHeight, bottomInset) + dp(ctx, DOCK_GAP_DP);

        if (targetCenterX != lastCenterX || baseBottom != lastBottomMargin) {
            lastCenterX = targetCenterX;
            lastBottomMargin = baseBottom;
            if (fabContainer.getLayoutParams() instanceof FrameLayout.LayoutParams lp) {
                int clampedLeft = Math.max(minRowLeft, Math.min(paneRight - fabPx - dp(ctx, 8), targetCenterX - fabPx / 2));
                lp.leftMargin = clampedLeft;
                lp.bottomMargin = baseBottom;
                fabContainer.setLayoutParams(lp);
                if (catOverlay != null) {
                    float cx = clampedLeft + fabPx * 0.5f;
                    float cy = frame.getHeight() - baseBottom - fabPx * 0.5f;
                    catOverlay.updateWheelAnchor(cx, cy, fabPx * 0.5f);
                }
            }
            if (expanded) layoutPopupRows();
        }
    }

    private void refreshUpdateBadgeState(boolean triggerNetworkCheck) {
        Context ctx = frame.getContext();
        Runnable applyUpdate = () -> {
            boolean hasUpdate = ZenReleaseCheck.cached(ctx) != null
                && !ZenReleaseCheck.isUpdateDotDismissedToday(ctx);
            if (updateSparkActive != hasUpdate) {
                updateSparkActive = hasUpdate;
                fabIcon.setImageDrawable(hasUpdate ? updateGearDrawable : gearDrawable);
            }
            if (hasUpdate && fabContainer.getVisibility() == View.VISIBLE && fabContainer.isAttachedToWindow()) {
                updateGearDrawable.start(fabIcon);
                if (!updateHopPlayed && !expanded && catOverlay != null && !catOverlay.isRunning()) {
                    updateHopPlayed = true;
                    catOverlay.start(ZenWheelCatOverlay.MODE_UPDATE_HOP);
                }
            } else {
                updateGearDrawable.stop();
            }
        };
        applyUpdate.run();
        if (triggerNetworkCheck) {
            ZenReleaseCheck.check(ctx, false, (release, success) -> applyUpdate.run());
        }
    }

    private int resolveDockTopFromFrameBottom(View dockHost, int dockHeight, int bottomInset) {
        if (dockHost.getHeight() > 0) {
            frame.getLocationInWindow(frameLoc);
            dockHost.getLocationInWindow(targetLoc);
            int dockTop = targetLoc[1] - frameLoc[1];
            int distFromBottom = frame.getHeight() - dockTop;
            if (distFromBottom > 0 && distFromBottom < frame.getHeight() / 2) {
                return distFromBottom;
            }
        }
        return bottomInset + Math.max(dockHeight, dp(frame.getContext(), 54)) + dp(frame.getContext(), 12);
    }

    private void layoutPopupRows() {
        Context ctx = frame.getContext();
        int fabPx = dp(ctx, FAB_SIZE_DP);
        int miniPx = dp(ctx, MINI_SIZE_DP);
        int stepY = miniPx + dp(ctx, ITEM_GAP_DP);
        int fabLeft = fabContainer.getLayoutParams() instanceof FrameLayout.LayoutParams flp ? flp.leftMargin : 0;
        int fabRight = fabLeft + fabPx;

        for (int i = 0; i < 4; i++) {
            FrameLayout row = itemRows[i];
            int distIdx = 3 - i;
            int rowBottom = lastBottomMargin + fabPx + dp(ctx, 12) + distIdx * stepY;
            row.measure(
                View.MeasureSpec.makeMeasureSpec(Math.max(fabPx, fabRight - minRowLeft), View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(miniPx + dp(ctx, 4), View.MeasureSpec.EXACTLY));
            int rowW = Math.max(fabPx, row.getMeasuredWidth());
            if (row.getLayoutParams() instanceof FrameLayout.LayoutParams lp) {
                lp.width = rowW;
                lp.leftMargin = Math.max(minRowLeft, fabRight - rowW);
                lp.bottomMargin = rowBottom;
                row.setLayoutParams(lp);
            }
        }
    }

    private void applyTheme() {
        Context ctx = frame.getContext();
        // Liquid Glass keeps the whole set on one grey so it reads as a single control group; the plain look
        // keeps the high-contrast white/slate icons.
        int glassGrey = darkMode ? 0xFFC2CBD8 : 0xFF6A7482;
        int primaryIcon = glassMode
            ? glassGrey
            : (darkMode ? 0xFFFFFFFF : 0xFF0E1B2E);
        int solidCircleBg = darkMode ? 0xEE1E2738 : 0xF7FFFFFF;
        int cardFill = glassMode
            ? (darkMode ? 0xD21A2434 : 0xF0FFFFFF)
            : solidCircleBg;
        int stroke = darkMode ? 0x52FFFFFF : 0x2E000000;

        gearDrawable.setColor(primaryIcon);
        if (glassMode) {
            fabGlass.setVisibility(View.VISIBLE);
            ZenLiquidGlass.applyLook(fabGlass, ctx);
            fabGlass.setElevation(0f);
            fabGlass.setTints(darkMode ? 0x99162032 : 0xB8FFFFFF,
                darkMode ? 0xDD1C2433 : 0xE8FFFFFF,
                darkMode ? 0x66FFFFFF : 0x38000000);
            fabContainer.setBackground(null);
            fabIcon.bringToFront();
        } else {
            fabGlass.setVisibility(View.GONE);
            fabFallbackBg.setColor(solidCircleBg);
            fabFallbackBg.setStroke(Math.max(1, dp(ctx, 1)), stroke);
            fabContainer.setBackground(fabFallbackBg);
        }

        boolean isGlassOn = ZenPrefs.bool(ctx, ZenPrefs.LIQUID_GLASS_NAV, true) && !ZenPrefs.stockAppearance(ctx);
        int activeBlue = darkMode ? 0xFF4DA3FF : 0xFF0068FF;

        for (int i = 0; i < 4; i++) {
            // In Liquid Glass nothing is tinted: every icon and ring stays the one grey.
            boolean highlighted = (i == 2 && isGlassOn && !glassMode);
            miniIcons[i].setColor(primaryIcon);

            TextView lbl = itemLabels[i];
            lbl.setTextColor(darkMode ? 0xFFF5F8FF : 0xFF142032);
            lbl.setShadowLayer(dpf(ctx, 3f), 0f, dpf(ctx, 1f), darkMode ? 0xAA000000 : 0x44FFFFFF);

            labelCardBgs[i].setColor(cardFill);
            labelCardBgs[i].setStroke(Math.max(1, dp(ctx, 1)), highlighted ? activeBlue : stroke);

            if (glassMode) {
                miniGlasses[i].setVisibility(View.VISIBLE);
                ZenLiquidGlass.applyLook(miniGlasses[i], ctx);
                miniGlasses[i].setElevation(0f);
                miniGlasses[i].setTints(darkMode ? 0x99162032 : 0xB8FFFFFF,
                    darkMode ? 0xDD1C2433 : 0xE8FFFFFF,
                    highlighted ? activeBlue : (darkMode ? 0x66FFFFFF : 0x38000000));
                miniCircles[i].setBackground(null);
            } else {
                miniGlasses[i].setVisibility(View.GONE);
                miniFallbackBgs[i].setColor(solidCircleBg);
                miniFallbackBgs[i].setStroke(Math.max(1, dp(ctx, 1)), highlighted ? activeBlue : stroke);
                miniCircles[i].setBackground(miniFallbackBgs[i]);
            }
        }
    }

    private void onFabTapped() {
        Context ctx = frame.getContext();
        ZenReleaseCheck.Release pending = ZenReleaseCheck.cached(ctx);
        if (updateSparkActive && pending != null) {
            ZenReleaseCheck.dismissUpdateDotToday(ctx);
            updateSparkActive = false;
            updateGearDrawable.stop();
            fabIcon.setImageDrawable(gearDrawable);
            ZenUpdatePanel.showUpdateDialog(ctx, darkMode, true, pending);
            return;
        }
        long now = SystemClock.uptimeMillis();
        if (now - lastTapElapsedMs <= 1200L) {
            tapCount++;
        } else {
            tapCount = 1;
        }
        lastTapElapsedMs = now;
        if (tapCount >= 3) {
            tapCount = 0;
            if (expanded) collapse();
            if (catOverlay != null) catOverlay.start(ZenWheelCatOverlay.MODE_FULL);
            return;
        }
        toggle();
    }

    private void toggle() {
        if (expanded) collapse();
        else expand();
    }

    // ---------------------------------------------------------------------
    // Scroll-driven hide: swipe the list up -> shrink + fade + drop away,
    // pull it back down -> grow back in. Nothing else moves.
    // ---------------------------------------------------------------------

    private final Runnable scrollTick = new Runnable() {
        @Override public void run() {
            if (!scrollWatching || !fabContainer.isAttachedToWindow()) return;
            pollScroll();
            frame.postOnAnimation(this);
        }
    };
    private int pollFrame;
    private boolean scrollWatching;

    private void startScrollWatch() {
        if (scrollWatching) return;
        scrollWatching = true;
        pollFrame = 0;
        lastScrollOffset = -1;
        frame.postOnAnimation(scrollTick);
    }

    private void stopScrollWatch() {
        scrollWatching = false;
        frame.removeCallbacks(scrollTick);
    }

    private void pollScroll() {
        // Every fourth frame is plenty for a direction change and keeps the reflection cost invisible.
        if ((++pollFrame & 3) != 0) return;
        if (watchedList == null || !watchedList.isAttachedToWindow() || !watchedList.isShown()) {
            watchedList = ZenScrolls.findScrollable(frame);
            lastScrollOffset = -1;
            return;
        }
        int offset = ZenScrolls.offsetOf(watchedList);
        if (offset < 0) return;
        if (lastScrollOffset < 0) {
            lastScrollOffset = offset;
            return;
        }
        int delta = offset - lastScrollOffset;
        lastScrollOffset = offset;
        if (delta != 0) onScrollDelta(delta);
    }

    private void onScrollDelta(int delta) {
        if (expanded || (catOverlay != null && catOverlay.isRunning())) return;
        if ((delta > 0 && scrollAccumulator < 0) || (delta < 0 && scrollAccumulator > 0)) scrollAccumulator = 0;
        scrollAccumulator += delta;
        int slop = dp(frame.getContext(), SCROLL_SLOP_PX_DP);
        if (!collapsedByScroll && scrollAccumulator > slop) {
            scrollAccumulator = 0;
            setCollapsedByScroll(true);
        } else if (collapsedByScroll && scrollAccumulator < -slop) {
            scrollAccumulator = 0;
            setCollapsedByScroll(false);
        }
    }

    private void setCollapsedByScroll(boolean collapse) {
        if (collapsedByScroll == collapse) return;
        collapsedByScroll = collapse;
        Context ctx = frame.getContext();
        float hiddenScale = 0.55f;
        float hiddenShift = dpf(ctx, 18f);
        if (!android.animation.ValueAnimator.areAnimatorsEnabled()) {
            fabContainer.setScaleX(collapse ? hiddenScale : 1f);
            fabContainer.setScaleY(collapse ? hiddenScale : 1f);
            fabContainer.setAlpha(collapse ? 0f : 1f);
            fabContainer.setTranslationY(collapse ? hiddenShift : 0f);
            fabContainer.setVisibility(collapse ? View.GONE : View.VISIBLE);
            return;
        }
        fabContainer.animate().cancel();
        if (collapse) {
            fabContainer.animate()
                .scaleX(hiddenScale).scaleY(hiddenScale)
                .alpha(0f)
                .translationY(hiddenShift)
                .setDuration(170L)
                .setInterpolator(new android.view.animation.AccelerateInterpolator(1.6f))
                .withEndAction(() -> {
                    if (collapsedByScroll) fabContainer.setVisibility(View.GONE);
                })
                .start();
        } else {
            fabContainer.setVisibility(View.VISIBLE);
            fabContainer.setScaleX(hiddenScale);
            fabContainer.setScaleY(hiddenScale);
            fabContainer.setAlpha(0f);
            fabContainer.setTranslationY(hiddenShift);
            fabContainer.animate()
                .scaleX(1f).scaleY(1f)
                .alpha(1f)
                .translationY(0f)
                .setDuration(200L)
                .setInterpolator(new android.view.animation.DecelerateInterpolator(1.6f))
                .start();
        }
    }

    private void expand() {
        if (expanded) return;
        expanded = true;
        applyTheme();
        layoutPopupRows();
        Context ctx = frame.getContext();

        scrim.setVisibility(View.VISIBLE);
        scrim.setAlpha(0f);
        scrim.animate().cancel();
        scrim.animate().alpha(1f).setDuration(180L).start();

        fabIcon.animate().cancel();
        fabIcon.animate()
            .rotationBy(210f)
            .setDuration(420L)
            .setInterpolator(new OvershootInterpolator(1.7f))
            .start();

        fabContainer.animate().cancel();
        fabContainer.setScaleX(0.78f);
        fabContainer.setScaleY(0.78f);
        fabContainer.animate()
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(380L)
            .setInterpolator(new OvershootInterpolator(3.0f))
            .start();

        float startCircleDrop = dpf(ctx, 32f);
        for (int i = 0; i < 4; i++) {
            FrameLayout row = itemRows[i];
            FrameLayout circle = miniCircles[i];
            FrameLayout card = labelCards[i];

            row.animate().cancel();
            row.setVisibility(View.VISIBLE);
            row.setAlpha(1f);
            row.setScaleX(1f);
            row.setScaleY(1f);

            long circleDelay = (3 - i) * 38L;
            circle.animate().cancel();
            circle.setAlpha(0f);
            circle.setTranslationY(startCircleDrop);
            circle.setScaleX(0.55f);
            circle.setScaleY(0.55f);
            circle.animate()
                .alpha(1f)
                .translationY(0f)
                .scaleX(1f)
                .scaleY(1f)
                .setStartDelay(circleDelay)
                .setDuration(320L)
                .setInterpolator(new OvershootInterpolator(2.1f))
                .start();

            int cardW = card.getMeasuredWidth() > 0 ? card.getMeasuredWidth() : dp(ctx, 160);
            card.animate().cancel();
            card.setPivotX(cardW);
            card.setPivotY(card.getMeasuredHeight() > 0 ? card.getMeasuredHeight() * 0.5f : dp(ctx, 16));
            card.setAlpha(0f);
            card.setScaleX(0.18f);
            card.setTranslationX(dpf(ctx, 18f));
            card.animate()
                .alpha(1f)
                .scaleX(1f)
                .translationX(0f)
                .setStartDelay(circleDelay + 85L)
                .setDuration(320L)
                .setInterpolator(new OvershootInterpolator(2.3f))
                .start();
        }
    }

    private void collapse() {
        if (!expanded) return;
        expanded = false;

        scrim.animate().cancel();
        scrim.animate()
            .alpha(0f)
            .setDuration(170L)
            .setListener(new AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(Animator animation) {
                    if (!expanded) scrim.setVisibility(View.GONE);
                }
            })
            .start();

        fabIcon.animate().cancel();
        fabIcon.animate()
            .rotationBy(-210f)
            .setDuration(320L)
            .setInterpolator(new DecelerateInterpolator(2.0f))
            .start();

        float endDrop = dpf(frame.getContext(), 20f);
        for (int i = 0; i < 4; i++) {
            final FrameLayout row = itemRows[i];
            final FrameLayout circle = miniCircles[i];
            final FrameLayout card = labelCards[i];
            long delay = i * 20L;

            card.animate().cancel();
            card.animate()
                .alpha(0f)
                .scaleX(0.22f)
                .translationX(dpf(frame.getContext(), 14f))
                .setStartDelay(delay)
                .setDuration(140L)
                .setInterpolator(new AccelerateInterpolator(1.6f))
                .start();

            circle.animate().cancel();
            circle.animate()
                .alpha(0f)
                .translationY(endDrop)
                .scaleX(0.60f)
                .scaleY(0.60f)
                .setStartDelay(delay + 40L)
                .setDuration(160L)
                .setInterpolator(new AccelerateInterpolator(1.6f))
                .setListener(new AnimatorListenerAdapter() {
                    @Override public void onAnimationEnd(Animator animation) {
                        if (!expanded) row.setVisibility(View.GONE);
                    }
                })
                .start();
        }
    }

    private void collapseImmediate() {
        expanded = false;
        scrim.animate().cancel();
        scrim.setVisibility(View.GONE);
        for (FrameLayout row : itemRows) {
            row.animate().cancel();
            row.setVisibility(View.GONE);
        }
    }

    private void handleAction(int index) {
        Context ctx = frame.getContext();
        Activity activity = ZaloEnv.activityOf(ctx);
        collapse();
        switch (index) {
            case 0 -> ZenSettingsPage.openZaloSettings(ctx);
            case 1 -> ZenSettingsPage.showFromDock(fabContainer, () -> { });
            case 2 -> {
                SharedPreferences prefs = ZenPrefs.of(ctx);
                boolean currentlyGlass = ZenPrefs.bool(ctx, ZenPrefs.LIQUID_GLASS_NAV, true)
                    && !ZenPrefs.stockAppearance(ctx);
                SharedPreferences.Editor edit = prefs.edit();
                if (!currentlyGlass) {
                    edit.putBoolean(ZenPrefs.STOCK_APPEARANCE, false);
                    edit.putBoolean(ZenPrefs.LIQUID_GLASS_NAV, true);
                } else {
                    edit.putBoolean(ZenPrefs.LIQUID_GLASS_NAV, false);
                }
                edit.apply();
                applyTheme();
                RestartPrompt.ask(ctx, darkMode, () -> { });
            }
            case 3 -> {
                if (activity != null && !activity.isFinishing()) {
                    RecordingLibrary.openAll(activity, () -> { });
                } else {
                    android.widget.Toast.makeText(ctx, "Không mở được danh sách ghi âm",
                        android.widget.Toast.LENGTH_SHORT).show();
                }
            }
            default -> { }
        }
    }

    private static void attachBouncyPress(View target, Runnable onClick) {
        target.setClickable(true);
        target.setOnTouchListener((v, ev) -> {
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN -> {
                    v.animate().cancel();
                    v.animate()
                        .scaleX(0.78f)
                        .scaleY(0.78f)
                        .setDuration(105L)
                        .setInterpolator(new DecelerateInterpolator(2.0f))
                        .start();
                }
                case MotionEvent.ACTION_UP -> {
                    v.animate().cancel();
                    v.setScaleX(1.12f);
                    v.setScaleY(1.12f);
                    v.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(300L)
                        .setInterpolator(new OvershootInterpolator(3.0f))
                        .start();
                    if (ev.getX() >= -24 && ev.getX() <= v.getWidth() + 24
                            && ev.getY() >= -24 && ev.getY() <= v.getHeight() + 24) {
                        onClick.run();
                    }
                }
                case MotionEvent.ACTION_CANCEL -> {
                    v.animate().cancel();
                    v.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(220L)
                        .setInterpolator(new OvershootInterpolator(2.4f))
                        .start();
                }
                default -> { }
            }
            return true;
        });
    }

    private static float dpf(Context ctx, float dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics());
    }

    private static int dp(Context ctx, float dp) {
        return Math.round(dpf(ctx, dp));
    }

    /** Crisp 22dp Lucide-style gear vector icon for the main FAB. */
    private static final class GearIconDrawable extends Drawable {
        private final int sizePx;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        GearIconDrawable(Context ctx) {
            this.sizePx = dp(ctx, 22);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        void setColor(int color) {
            if (paint.getColor() != color) {
                paint.setColor(color);
                invalidateSelf();
            }
        }

        @Override public int getIntrinsicWidth() { return sizePx; }
        @Override public int getIntrinsicHeight() { return sizePx; }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float w = b.width() > 0 ? b.width() : sizePx;
            float h = b.height() > 0 ? b.height() : sizePx;
            float s = Math.min(w, h) / 24f;
            float ox = b.left + (w - 24f * s) * 0.5f;
            float oy = b.top + (h - 24f * s) * 0.5f;
            paint.setStrokeWidth(1.6f * s);
            canvas.save();
            canvas.translate(ox, oy);
            float cx = 12f * s;
            float cy = 12f * s;
            canvas.drawCircle(cx, cy, 3.2f * s, paint);
            path.reset();
            int teeth = 8;
            float innerR = 6.6f * s;
            float outerR = 9.4f * s;
            for (int i = 0; i < teeth; i++) {
                double a0 = Math.toRadians(i * 45.0 - 11.0);
                double a1 = Math.toRadians(i * 45.0 + 11.0);
                double a2 = Math.toRadians(i * 45.0 + 22.5);
                double a3 = Math.toRadians(i * 45.0 + 34.0);
                float x0 = cx + (float) (Math.cos(a0) * outerR);
                float y0 = cy + (float) (Math.sin(a0) * outerR);
                float x1 = cx + (float) (Math.cos(a1) * outerR);
                float y1 = cy + (float) (Math.sin(a1) * outerR);
                float x2 = cx + (float) (Math.cos(a2) * innerR);
                float y2 = cy + (float) (Math.sin(a2) * innerR);
                float x3 = cx + (float) (Math.cos(a3) * innerR);
                float y3 = cy + (float) (Math.sin(a3) * innerR);
                if (i == 0) path.moveTo(x0, y0);
                else path.lineTo(x0, y0);
                path.lineTo(x1, y1);
                path.lineTo(x2, y2);
                path.lineTo(x3, y3);
            }
            path.close();
            canvas.drawPath(path, paint);
            canvas.restore();
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { paint.setColorFilter(cf); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** Spinning red gear with radiating sparks shown once per day when a Zen update is available. */
    private static final class UpdateFabGear extends Drawable {
        private final GearIconDrawable redGear;
        private final Paint sparkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private View host;
        private long startedAt;
        private boolean running;
        private final Runnable tick = new Runnable() {
            @Override public void run() {
                if (!running || host == null || !host.isAttachedToWindow()
                        || !android.animation.ValueAnimator.areAnimatorsEnabled()) {
                    running = false;
                    return;
                }
                invalidateSelf();
                host.postOnAnimation(this);
            }
        };

        UpdateFabGear(Context ctx, int redColor) {
            this.redGear = new GearIconDrawable(ctx);
            this.redGear.setColor(redColor);
            sparkPaint.setColor(redColor);
            sparkPaint.setStyle(Paint.Style.FILL);
        }

        void start(View hostView) {
            this.host = hostView;
            if (running || host == null || !android.animation.ValueAnimator.areAnimatorsEnabled()) return;
            running = true;
            startedAt = SystemClock.uptimeMillis();
            host.removeCallbacks(tick);
            host.postOnAnimation(tick);
            invalidateSelf();
        }

        void stop() {
            running = false;
            if (host != null) host.removeCallbacks(tick);
        }

        @Override public int getIntrinsicWidth() { return redGear.getIntrinsicWidth(); }
        @Override public int getIntrinsicHeight() { return redGear.getIntrinsicHeight(); }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            redGear.setBounds(bounds);
            float t = running ? Math.max(0f, (SystemClock.uptimeMillis() - startedAt) / 1000f) : 0f;
            float ramp = Math.min(1f, t / 2.0f);
            float angle = (50f * t + 100f * ramp * t) % 360f;
            int saved = canvas.save();
            canvas.rotate(angle, bounds.exactCenterX(), bounds.exactCenterY());
            redGear.draw(canvas);
            canvas.restoreToCount(saved);
            if (!running) return;
            float cx = bounds.exactCenterX();
            float cy = bounds.exactCenterY();
            float baseR = Math.min(bounds.width(), bounds.height()) * 0.44f;
            for (int i = 0; i < 4; i++) {
                float cycle = (t * 1.25f + i * 0.34f) % 1.35f;
                if (cycle > 0.50f) continue;
                float p = cycle / 0.50f;
                double dir = i * 1.6 + Math.floor((t * 1.25f + i * 0.34f) / 1.35f) * 1.9;
                float r = baseR * (0.85f + 0.55f * p);
                float sx = cx + (float) Math.cos(dir) * r;
                float sy = cy + (float) Math.sin(dir) * r;
                sparkPaint.setAlpha(Math.round(235f * (1f - p)));
                canvas.drawCircle(sx, sy, Math.max(1.3f, baseR * 0.13f * (1f - 0.5f * p)), sparkPaint);
            }
        }

        @Override public void setAlpha(int alpha) { redGear.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { redGear.setColorFilter(cf); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** Crisp 18dp high-contrast vector icon set designed for both Liquid Glass & normal modes. */
    private static final class MenuIconDrawable extends Drawable {
        static final int KIND_ZALO_SETTINGS = 0;
        static final int KIND_ZEN_SETTINGS = 1;
        static final int KIND_GLASS = 2;
        static final int KIND_RECORDINGS = 3;

        private final int kind;
        private final int sizePx;
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        MenuIconDrawable(Context ctx, int kind) {
            this.kind = kind;
            this.sizePx = dp(ctx, 19);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeJoin(Paint.Join.ROUND);
            fill.setStyle(Paint.Style.FILL);
        }

        void setColor(int color) {
            if (stroke.getColor() != color) {
                stroke.setColor(color);
                fill.setColor(color);
                invalidateSelf();
            }
        }

        @Override public int getIntrinsicWidth() { return sizePx; }
        @Override public int getIntrinsicHeight() { return sizePx; }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float w = b.width() > 0 ? b.width() : sizePx;
            float h = b.height() > 0 ? b.height() : sizePx;
            float s = Math.min(w, h) / 24f;
            float ox = b.left + (w - 24f * s) * 0.5f;
            float oy = b.top + (h - 24f * s) * 0.5f;
            stroke.setStrokeWidth(1.5f * s);
            canvas.save();
            canvas.translate(ox, oy);
            switch (kind) {
                case KIND_ZALO_SETTINGS -> {
                    // Clean hexagonal nut / Zalo system settings icon with crisp inner ring
                    path.reset();
                    float cx = 12f * s, cy = 12f * s, r = 8.6f * s;
                    for (int i = 0; i < 6; i++) {
                        double a = Math.toRadians(i * 60.0 - 30.0);
                        float px = cx + (float) (Math.cos(a) * r);
                        float py = cy + (float) (Math.sin(a) * r);
                        if (i == 0) path.moveTo(px, py);
                        else path.lineTo(px, py);
                    }
                    path.close();
                    canvas.drawPath(path, stroke);
                    canvas.drawCircle(cx, cy, 3.1f * s, stroke);
                    canvas.drawCircle(cx, cy, 1.1f * s, fill);
                }
                case KIND_ZEN_SETTINGS -> {
                    // Balanced 3-row slider knobs with solid filled thumbs for unmistakable contrast
                    canvas.drawLine(4f * s, 6.5f * s, 20f * s, 6.5f * s, stroke);
                    canvas.drawCircle(9f * s, 6.5f * s, 2.1f * s, fill);
                    canvas.drawLine(4f * s, 12f * s, 20f * s, 12f * s, stroke);
                    canvas.drawCircle(15f * s, 12f * s, 2.1f * s, fill);
                    canvas.drawLine(4f * s, 17.5f * s, 20f * s, 17.5f * s, stroke);
                    canvas.drawCircle(10f * s, 17.5f * s, 2.1f * s, fill);
                }
                case KIND_GLASS -> {
                    // Liquid crystal droplet with inner specular glint
                    path.reset();
                    path.moveTo(12f * s, 3.2f * s);
                    path.cubicTo(12f * s, 3.2f * s, 18.5f * s, 10.2f * s, 18.5f * s, 14.4f * s);
                    path.arcTo(5.5f * s, 7.9f * s, 18.5f * s, 20.9f * s, 0f, 180f, false);
                    path.cubicTo(5.5f * s, 10.2f * s, 12f * s, 3.2f * s, 12f * s, 3.2f * s);
                    path.close();
                    canvas.drawPath(path, stroke);
                    path.reset();
                    path.addArc(8.2f * s, 11.2f * s, 15.8f * s, 18.4f * s, 115f, 55f);
                    canvas.drawPath(path, stroke);
                }
                case KIND_RECORDINGS -> {
                    // Crisp multi-bar waveform with rounded caps
                    canvas.drawLine(4.2f * s, 10f * s, 4.2f * s, 14f * s, stroke);
                    canvas.drawLine(8.1f * s, 6.2f * s, 8.1f * s, 17.8f * s, stroke);
                    canvas.drawLine(12f * s, 3.5f * s, 12f * s, 20.5f * s, stroke);
                    canvas.drawLine(15.9f * s, 7f * s, 15.9f * s, 17f * s, stroke);
                    canvas.drawLine(19.8f * s, 9.5f * s, 19.8f * s, 14.5f * s, stroke);
                }
                default -> { }
            }
            canvas.restore();
        }

        @Override public void setAlpha(int alpha) { stroke.setAlpha(alpha); fill.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { stroke.setColorFilter(cf); fill.setColorFilter(cf); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
