package me.toidicakhia.extension.tdtu.m3e.screens;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuScheduleAnalytics;

/**
 * Pure-Android Material 3 Expressive clock-time x 7-day exam grid renderer.
 * Hosts a pinned left hourly time ruler alongside either a horizontally scrollable 7-day
 * matrix or a zero-scroll 360dp-safe fit-week viewport, with minute-accurate block positioning,
 * overlap lane splitting, live current-time line, WCAG-AA subject colors, and conflict highlights.
 *
 * <p>Reuses shared day-header, dashed-rule, room-line, date formatting, layout, and auto-scroll
 * helpers from {@link M3eScheduleGridRenderer}.
 */
public final class M3eExamGridRenderer {

    private static final int DAYS_IN_WEEK = M3eScheduleGridRenderer.DAYS_IN_WEEK;
    private static final int AXIS_WIDTH_DP = 52;
    private static final int FIT_AXIS_WIDTH_DP = 38;
    private static final int HEADER_HEIGHT_DP = 48;
    private static final int HEADER_BODY_GAP_DP = 6;
    private static final int HOUR_ROW_NORMAL_DP = 60;
    private static final int HOUR_ROW_FULLSCREEN_DP = 68;
    private static final int HOUR_ROW_FIT_DP = 54;
    private static final int DAY_COL_MIN_WIDTH_DP = 90;
    private static final int DAY_COL_MAX_WIDTH_DP = 160;
    private static final int DAY_COL_GAP_DP = 5;
    private static final int FIT_DAY_COL_GAP_DP = 2;
    private static final int MIN_BLOCK_HEIGHT_DP = 52;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final float PAST_EXAM_ALPHA = 0.72f;
    private static final Pattern TIME_HM_PATTERN =
            Pattern.compile("(\\d{1,2})\\s*[:hHgG]\\s*(\\d{2})");

    private static final String EN_DASH = M3eScheduleGridRenderer.EN_DASH;

    public interface Callbacks {
        void onDayHeaderClick(String dateIso);

        void onExamClick(TdtuM3eModels.ExamItem exam);
    }

    public static final class ExamGridOptions {
        public final TdtuScheduleAnalytics.ExamTimeGridLayout layout;
        public final String todayIso;
        public final String selectedDateIso;
        public final int nowMinutes;
        public final Map<String, String> subjectColorOverrides;
        public final Set<TdtuM3eModels.ExamItem> clashingExams;
        public final Map<TdtuM3eModels.ExamItem, TdtuScheduleAnalytics.ExamClassClash> classClashByExam;
        public final boolean showRoomHints;
        public final boolean fullscreen;
        public final boolean fitToViewport;
        public final boolean animateEntrance;

        public ExamGridOptions(
                TdtuScheduleAnalytics.ExamTimeGridLayout layout,
                String todayIso,
                String selectedDateIso,
                int nowMinutes,
                Map<String, String> subjectColorOverrides,
                Set<TdtuM3eModels.ExamItem> clashingExams,
                Map<TdtuM3eModels.ExamItem, TdtuScheduleAnalytics.ExamClassClash> classClashByExam,
                boolean showRoomHints,
                boolean fullscreen,
                boolean fitToViewport,
                boolean animateEntrance
        ) {
            this.layout = layout;
            this.todayIso = todayIso;
            this.selectedDateIso = selectedDateIso;
            this.nowMinutes = nowMinutes;
            this.subjectColorOverrides = subjectColorOverrides != null
                    ? subjectColorOverrides
                    : Collections.<String, String>emptyMap();
            this.clashingExams = clashingExams != null
                    ? clashingExams
                    : Collections.<TdtuM3eModels.ExamItem>emptySet();
            this.classClashByExam = classClashByExam != null
                    ? classClashByExam
                    : Collections.<TdtuM3eModels.ExamItem, TdtuScheduleAnalytics.ExamClassClash>emptyMap();
            this.showRoomHints = showRoomHints;
            this.fullscreen = fullscreen;
            this.fitToViewport = fitToViewport;
            this.animateEntrance = animateEntrance;
        }
    }

    private static final class FitExamPlacement {
        final View view;
        final int dayIdx;
        final int subCol;
        final int subCols;

        FitExamPlacement(View view, int dayIdx, int subCol, int subCols) {
            this.view = view;
            this.dayIdx = dayIdx;
            this.subCol = subCol;
            this.subCols = subCols;
        }
    }

    private M3eExamGridRenderer() {
    }

    public static View buildWeekExamGrid(
            Context ctx,
            M3eColorScheme scheme,
            ExamGridOptions options,
            final Callbacks callbacks
    ) {
        return buildWeekExamGrid(ctx, scheme, options, 0, callbacks);
    }

    static View buildWeekExamGrid(
            Context ctx,
            M3eColorScheme scheme,
            ExamGridOptions options,
            int containerWidthPx,
            final Callbacks callbacks
    ) {
        if (ctx == null) {
            throw new IllegalArgumentException("Context must not be null");
        }
        M3eColorScheme activeScheme = scheme != null
                ? scheme
                : M3eColorScheme.resolve(ctx, M3eColorScheme.SCHEME_TDTU_EXPRESSIVE, M3eColorScheme.MODE_DARK, true);
        ExamGridOptions opts = options != null
                ? options
                : new ExamGridOptions(null, null, null, -1, null, null, null, false, false, false, true);

        final boolean fit = opts.fitToViewport;
        final boolean fs = opts.fullscreen;
        final boolean land = M3eComponents.isCompactLandscape(ctx);

        final int startHour = opts.layout != null
                ? Math.max(0, Math.min(23, opts.layout.startHour))
                : 7;
        final int endHour = opts.layout != null
                ? Math.max(startHour + 1, Math.min(24, opts.layout.endHour))
                : 18;
        final int hourSpan = Math.max(1, endHour - startHour);

        final int axisW = M3eScheduleGridRenderer.dp(ctx, fit ? FIT_AXIS_WIDTH_DP : AXIS_WIDTH_DP);
        final int axisGap = M3eScheduleGridRenderer.dp(ctx, fit ? 4 : 6);
        final int headerH = M3eScheduleGridRenderer.scaledDp(ctx, land ? 36 : HEADER_HEIGHT_DP, 1.25f);
        final int headerGap = M3eScheduleGridRenderer.dp(ctx, land ? 4 : HEADER_BODY_GAP_DP);
        final int baseHourRowDp = fit ? HOUR_ROW_FIT_DP : (fs ? HOUR_ROW_FULLSCREEN_DP : HOUR_ROW_NORMAL_DP);
        final int hourRowH = M3eScheduleGridRenderer.scaledDp(ctx, baseHourRowDp, fit ? 1.18f : 1.25f);
        final int dayColGap = M3eScheduleGridRenderer.dp(ctx, fit ? FIT_DAY_COL_GAP_DP : DAY_COL_GAP_DP);
        final int totalGridH = hourSpan * hourRowH;

        final int dayColW;
        final int[] colWidths;
        final int totalGridW;
        if (fit) {
            int estAvail = M3eScheduleGridRenderer.estimateViewportAvailWidth(
                    ctx, axisW, axisGap, fs, containerWidthPx);
            colWidths = M3eScheduleGridRenderer.computeFitColWidths(estAvail, DAYS_IN_WEEK, dayColGap);
            dayColW = colWidths.length > 0 ? colWidths[0] : M3eScheduleGridRenderer.dp(ctx, 43);
            totalGridW = estAvail;
        } else {
            dayColW = M3eScheduleGridRenderer.estimateDayColWidth(
                    ctx, axisW, axisGap, fs, 3.4f, DAY_COL_MIN_WIDTH_DP, DAY_COL_MAX_WIDTH_DP, containerWidthPx);
            colWidths = new int[DAYS_IN_WEEK];
            for (int i = 0; i < DAYS_IN_WEEK; i++) {
                colWidths[i] = dayColW;
            }
            totalGridW = DAYS_IN_WEEK * dayColW + (DAYS_IN_WEEK - 1) * dayColGap;
        }

        String todayNorm = M3eScheduleGridRenderer.normalizeIso(opts.todayIso);
        String selectedNorm = M3eScheduleGridRenderer.normalizeIso(opts.selectedDateIso);
        List<String> dayIsos = (opts.layout != null && opts.layout.dayIsos != null)
                ? opts.layout.dayIsos
                : Collections.<String>emptyList();
        List<TdtuScheduleAnalytics.ExamGridBlock> blocks = (opts.layout != null && opts.layout.blocks != null)
                ? opts.layout.blocks
                : Collections.<TdtuScheduleAnalytics.ExamGridBlock>emptyList();

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setLayoutParams(new LinearLayout.LayoutParams(MATCH, WRAP));

        // --- Pinned left hourly clock-time axis ---
        LinearLayout axisCol = buildLeftTimeAxis(
                ctx, activeScheme, axisW, headerH, headerGap, hourRowH, startHour, endHour, totalGridH, fit);
        LinearLayout.LayoutParams axisLp = new LinearLayout.LayoutParams(axisW, WRAP);
        axisLp.rightMargin = axisGap;
        root.addView(axisCol, axisLp);

        // --- Right 7-day matrix (zero-scroll fit viewport OR horizontally scrollable) ---
        final M3eScheduleGridRenderer.DayHeaderClickListener headerClick = callbacks != null
                ? callbacks::onDayHeaderClick
                : null;

        final ViewGroup scrollOrFitParent;
        final LinearLayout gridContent;
        final HorizontalScrollView hsv;
        if (fit) {
            hsv = null;
            M3eScheduleGridRenderer.FitViewportHost fitHost = new M3eScheduleGridRenderer.FitViewportHost(ctx);
            fitHost.setOrientation(LinearLayout.VERTICAL);
            root.addView(fitHost, new LinearLayout.LayoutParams(0, WRAP, 1f));
            scrollOrFitParent = fitHost;
            gridContent = fitHost;
        } else {
            hsv = new HorizontalScrollView(ctx);
            hsv.setHorizontalScrollBarEnabled(false);
            hsv.setFillViewport(false);
            hsv.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
            root.addView(hsv, new LinearLayout.LayoutParams(0, WRAP, 1f));
            scrollOrFitParent = hsv;

            gridContent = new LinearLayout(ctx);
            gridContent.setOrientation(LinearLayout.VERTICAL);
            gridContent.setLayoutParams(new ViewGroup.LayoutParams(totalGridW, WRAP));
            hsv.addView(gridContent);
        }

        // Day headers row
        LinearLayout headerRow = new LinearLayout(ctx);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams headerRowLp = new LinearLayout.LayoutParams(
                fit ? MATCH : totalGridW, headerH);
        headerRowLp.bottomMargin = headerGap;
        gridContent.addView(headerRow, headerRowLp);

        final View[] dayHeaders = new View[DAYS_IN_WEEK];
        int todayIndex = -1;
        int selectedIndex = -1;
        for (int dayIdx = 0; dayIdx < DAYS_IN_WEEK; dayIdx++) {
            String rawIso = dayIdx < dayIsos.size() ? dayIsos.get(dayIdx) : "";
            String dayNorm = M3eScheduleGridRenderer.normalizeIso(rawIso);
            boolean isToday = !todayNorm.isEmpty() && todayNorm.equals(dayNorm);
            boolean isSelected = !selectedNorm.isEmpty() && selectedNorm.equals(dayNorm);
            if (isToday) {
                todayIndex = dayIdx;
            }
            if (isSelected) {
                selectedIndex = dayIdx;
            }

            View dayHeader = M3eScheduleGridRenderer.buildDayHeader(
                    ctx, activeScheme, dayIdx, rawIso, isToday, isSelected, fit, headerClick);
            dayHeaders[dayIdx] = dayHeader;
            LinearLayout.LayoutParams dhLp = new LinearLayout.LayoutParams(colWidths[dayIdx], headerH);
            if (dayIdx < DAYS_IN_WEEK - 1) {
                dhLp.rightMargin = dayColGap;
            }
            headerRow.addView(dayHeader, dhLp);
        }

        // Grid body canvas
        FrameLayout canvas = new FrameLayout(ctx);
        canvas.setLayoutParams(new LinearLayout.LayoutParams(fit ? MATCH : totalGridW, totalGridH));
        canvas.setClipChildren(false);
        gridContent.addView(canvas);

        // Layer 1: Day column backgrounds + today tint
        final View[] colBackgrounds = new View[DAYS_IN_WEEK];
        int colStroke = M3eColorScheme.withAlpha(
                activeScheme.outlineVariant, activeScheme.isDark ? 45 : 68);
        int normalColFill = activeScheme.surfaceContainerLowest;
        int todayColFill = M3eColorScheme.withAlpha(
                activeScheme.primary, activeScheme.isDark ? 20 : 14);
        int colRadius = fit ? M3eScheduleGridRenderer.COMPACT_HEADER_RADIUS_DP : M3eScheduleGridRenderer.CELL_RADIUS_DP;

        for (int dayIdx = 0; dayIdx < DAYS_IN_WEEK; dayIdx++) {
            View colBg = new View(ctx);
            int fill = (dayIdx == todayIndex && dayIdx != selectedIndex) ? todayColFill : normalColFill;
            colBg.setBackground(M3eShapes.roundedRectWithStroke(ctx, fill, colRadius, colStroke, 0.75f));
            FrameLayout.LayoutParams cLp = new FrameLayout.LayoutParams(colWidths[dayIdx], totalGridH);
            cLp.leftMargin = M3eScheduleGridRenderer.colLeftOffset(colWidths, dayIdx, dayColGap);
            canvas.addView(colBg, cLp);
            colBackgrounds[dayIdx] = colBg;
        }

        // Selected-day column highlight (tint + 1.5dp stroke behind hour rules and exam blocks)
        final View selectedColHighlight;
        final int finalSelectedIndex = selectedIndex;
        if (selectedIndex >= 0 && selectedIndex < DAYS_IN_WEEK) {
            selectedColHighlight = new View(ctx);
            int selFill = M3eColorScheme.withAlpha(activeScheme.primary, activeScheme.isDark ? 26 : 18);
            int selStroke = M3eColorScheme.withAlpha(activeScheme.primary, 135);
            selectedColHighlight.setBackground(
                    M3eShapes.roundedRectWithStroke(ctx, selFill, colRadius, selStroke, 1.5f));
            selectedColHighlight.setClickable(false);
            selectedColHighlight.setFocusable(false);
            FrameLayout.LayoutParams selLp = new FrameLayout.LayoutParams(colWidths[selectedIndex], totalGridH);
            selLp.leftMargin = M3eScheduleGridRenderer.colLeftOffset(colWidths, selectedIndex, dayColGap);
            canvas.addView(selectedColHighlight, selLp);
        } else {
            selectedColHighlight = null;
        }

        // Layer 2: Hourly solid hairlines + :30 dashed hairlines
        final List<View> horizontalRules = new ArrayList<View>(hourSpan * 2 + 1);
        int hourLineColor = M3eColorScheme.withAlpha(
                activeScheme.outlineVariant, activeScheme.isDark ? 92 : 120);
        int halfHourLineColor = M3eColorScheme.withAlpha(
                activeScheme.outlineVariant, activeScheme.isDark ? 68 : 92);
        int solidH = Math.max(1, M3eScheduleGridRenderer.dp(ctx, 1));
        int dashedH = Math.max(2, M3eScheduleGridRenderer.dp(ctx, 2));

        for (int h = 0; h < hourSpan; h++) {
            int y = h * hourRowH;
            View hourLine = new View(ctx);
            hourLine.setBackgroundColor(hourLineColor);
            FrameLayout.LayoutParams hlLp = new FrameLayout.LayoutParams(totalGridW, solidH);
            hlLp.topMargin = y;
            canvas.addView(hourLine, hlLp);
            horizontalRules.add(hourLine);

            M3eScheduleGridRenderer.DashedRuleView halfRule =
                    new M3eScheduleGridRenderer.DashedRuleView(ctx, halfHourLineColor);
            FrameLayout.LayoutParams halfLp = new FrameLayout.LayoutParams(totalGridW, dashedH);
            halfLp.topMargin = y + hourRowH / 2 - dashedH / 2;
            canvas.addView(halfRule, halfLp);
            horizontalRules.add(halfRule);
        }

        // Closing bottom hairline
        View endLine = new View(ctx);
        endLine.setBackgroundColor(hourLineColor);
        FrameLayout.LayoutParams endLp = new FrameLayout.LayoutParams(totalGridW, solidH);
        endLp.topMargin = Math.max(0, totalGridH - solidH);
        canvas.addView(endLine, endLp);
        horizontalRules.add(endLine);

        // Layer 2b: Live current-time indicator line behind exam blocks (dot pinned to gutter edge)
        final int startTotalMin = startHour * 60;
        final View nowFullLine;
        final View nowTodayLine;
        final View nowDot;
        final int finalTodayIndex = todayIndex;
        final int dotSize = M3eScheduleGridRenderer.dp(ctx, 6);
        final int nowBarH = Math.max(2, M3eScheduleGridRenderer.dp(ctx, 2));
        boolean showNow = todayIndex >= 0
                && opts.nowMinutes >= startHour * 60
                && opts.nowMinutes <= endHour * 60;
        if (showNow) {
            int nowY = ((opts.nowMinutes - startTotalMin) * hourRowH) / 60;
            nowY = Math.max(0, Math.min(Math.max(0, totalGridH - nowBarH), nowY));

            nowFullLine = new View(ctx);
            nowFullLine.setBackgroundColor(M3eColorScheme.withAlpha(activeScheme.error, 88));
            nowFullLine.setClickable(false);
            nowFullLine.setFocusable(false);
            FrameLayout.LayoutParams flLp = new FrameLayout.LayoutParams(totalGridW, solidH);
            flLp.topMargin = nowY + (nowBarH - solidH) / 2;
            canvas.addView(nowFullLine, flLp);

            int todayLeft = M3eScheduleGridRenderer.colLeftOffset(colWidths, todayIndex, dayColGap);
            nowTodayLine = new View(ctx);
            nowTodayLine.setBackground(M3eShapes.pill(activeScheme.error));
            nowTodayLine.setClickable(false);
            nowTodayLine.setFocusable(false);
            FrameLayout.LayoutParams tlLp = new FrameLayout.LayoutParams(colWidths[todayIndex], nowBarH);
            tlLp.leftMargin = todayLeft;
            tlLp.topMargin = nowY;
            canvas.addView(nowTodayLine, tlLp);

            nowDot = M3eScheduleGridRenderer.createDot(
                    ctx, 6, activeScheme.error, activeScheme.surface);
            nowDot.setClickable(false);
            nowDot.setFocusable(false);
            FrameLayout.LayoutParams dotLp = new FrameLayout.LayoutParams(dotSize, dotSize);
            dotLp.leftMargin = 0;
            dotLp.topMargin = Math.max(0, Math.min(totalGridH - dotSize, nowY - (dotSize - nowBarH) / 2));
            canvas.addView(nowDot, dotLp);
        } else {
            nowFullLine = null;
            nowTodayLine = null;
            nowDot = null;
        }

        // Layer 3: Minute-accurate exam blocks with overlap lanes
        final int laneGap = M3eScheduleGridRenderer.dp(ctx, fit ? 1 : 3);
        final int colInnerPad = M3eScheduleGridRenderer.dp(ctx, fit ? 1 : 3);
        final int minLaneW = M3eScheduleGridRenderer.dp(ctx, fit ? 10 : 22);
        final int minBlockH = M3eScheduleGridRenderer.scaledDp(ctx, MIN_BLOCK_HEIGHT_DP, 1.25f);
        final List<FitExamPlacement> fitBlocks = fit ? new ArrayList<FitExamPlacement>(blocks.size()) : null;
        final boolean[] dayHasExam = new boolean[DAYS_IN_WEEK];
        final List<View> animatedBlocks = new ArrayList<View>(blocks.size());
        final List<Float> animatedTargetAlphas = new ArrayList<Float>(blocks.size());

        for (int i = 0; i < blocks.size(); i++) {
            TdtuScheduleAnalytics.ExamGridBlock block = blocks.get(i);
            if (block == null || block.exam == null) {
                continue;
            }
            int dayIdx = Math.max(0, Math.min(DAYS_IN_WEEK - 1, block.dayIndex));
            dayHasExam[dayIdx] = true;
            int subCols = Math.max(1, block.subCols);
            int subCol = Math.max(0, Math.min(subCols - 1, block.subCol));

            int colLeft = M3eScheduleGridRenderer.colLeftOffset(colWidths, dayIdx, dayColGap);
            int usableW = Math.max(minLaneW, colWidths[dayIdx] - colInnerPad * 2);
            int laneW = Math.max(minLaneW, (usableW - laneGap * (subCols - 1)) / subCols);
            int left = colLeft + colInnerPad + subCol * (laneW + laneGap);

            int rawTop = ((block.startMin - startTotalMin) * hourRowH) / 60;
            int rawHeight = ((block.endMin - block.startMin) * hourRowH) / 60;
            int heightPx = Math.max(minBlockH, rawHeight);
            int maxTop = Math.max(0, totalGridH - heightPx);
            int topPx = Math.max(0, Math.min(rawTop, maxTop));

            boolean isPast = isPastExam(block, todayNorm, opts.nowMinutes);
            float targetAlpha = isPast ? PAST_EXAM_ALPHA : 1f;

            View blockView = buildExamBlock(
                    ctx, activeScheme, opts, block, subCols, fit, heightPx, isPast, callbacks);
            FrameLayout.LayoutParams blockLp = new FrameLayout.LayoutParams(laneW, heightPx);
            blockLp.leftMargin = left;
            blockLp.topMargin = topPx;
            canvas.addView(blockView, blockLp);

            if (fitBlocks != null) {
                fitBlocks.add(new FitExamPlacement(blockView, dayIdx, subCol, subCols));
            }
            if (animatedBlocks.size() < 12) {
                animatedBlocks.add(blockView);
                animatedTargetAlphas.add(targetAlpha);
            }
        }

        // Subtle entrance pop for exam blocks (respects animateEntrance & reduced motion)
        if (opts.animateEntrance && M3eMotion.areAnimationsEnabled() && !animatedBlocks.isEmpty()) {
            for (int i = 0; i < animatedBlocks.size(); i++) {
                View bv = animatedBlocks.get(i);
                float endAlpha = animatedTargetAlphas.get(i);
                bv.setAlpha(0f);
                bv.setScaleX(0.95f);
                bv.setScaleY(0.95f);
                bv.animate()
                        .alpha(endAlpha)
                        .scaleX(1f)
                        .scaleY(1f)
                        .setStartDelay(i * 18L)
                        .setDuration(220L)
                        .setInterpolator(M3eMotion.defaultSpatial())
                        .start();
            }
            root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    for (int i = 0; i < animatedBlocks.size(); i++) {
                        animatedBlocks.get(i).animate().cancel();
                    }
                }
            });
        }

        if (fit && scrollOrFitParent instanceof M3eScheduleGridRenderer.FitViewportHost) {
            M3eScheduleGridRenderer.FitViewportHost fitHost =
                    (M3eScheduleGridRenderer.FitViewportHost) scrollOrFitParent;
            fitHost.setWidthUpdater(availW -> {
                int[] widths = M3eScheduleGridRenderer.computeFitColWidths(availW, DAYS_IN_WEEK, dayColGap);
                for (int d = 0; d < DAYS_IN_WEEK; d++) {
                    ViewGroup.LayoutParams dhLp = dayHeaders[d].getLayoutParams();
                    if (dhLp != null) {
                        dhLp.width = widths[d];
                        dayHeaders[d].setLayoutParams(dhLp);
                    }
                    FrameLayout.LayoutParams cbLp = (FrameLayout.LayoutParams) colBackgrounds[d].getLayoutParams();
                    if (cbLp != null) {
                        cbLp.width = widths[d];
                        cbLp.leftMargin = M3eScheduleGridRenderer.colLeftOffset(widths, d, dayColGap);
                        colBackgrounds[d].setLayoutParams(cbLp);
                    }
                }
                if (selectedColHighlight != null && finalSelectedIndex >= 0 && finalSelectedIndex < DAYS_IN_WEEK) {
                    FrameLayout.LayoutParams selLp = (FrameLayout.LayoutParams) selectedColHighlight.getLayoutParams();
                    if (selLp != null) {
                        selLp.width = widths[finalSelectedIndex];
                        selLp.leftMargin = M3eScheduleGridRenderer.colLeftOffset(widths, finalSelectedIndex, dayColGap);
                        selectedColHighlight.setLayoutParams(selLp);
                    }
                }
                for (int i = 0; i < horizontalRules.size(); i++) {
                    View rule = horizontalRules.get(i);
                    FrameLayout.LayoutParams rLp = (FrameLayout.LayoutParams) rule.getLayoutParams();
                    if (rLp != null) {
                        rLp.width = availW;
                        rule.setLayoutParams(rLp);
                    }
                }
                if (fitBlocks != null) {
                    for (int i = 0; i < fitBlocks.size(); i++) {
                        FitExamPlacement p = fitBlocks.get(i);
                        int colLeft = M3eScheduleGridRenderer.colLeftOffset(widths, p.dayIdx, dayColGap);
                        int usableW = Math.max(minLaneW, widths[p.dayIdx] - colInnerPad * 2);
                        int laneW = Math.max(minLaneW, (usableW - laneGap * (p.subCols - 1)) / p.subCols);
                        FrameLayout.LayoutParams bLp = (FrameLayout.LayoutParams) p.view.getLayoutParams();
                        if (bLp != null) {
                            bLp.width = laneW;
                            bLp.leftMargin = colLeft + colInnerPad + p.subCol * (laneW + laneGap);
                            p.view.setLayoutParams(bLp);
                        }
                    }
                }
                if (nowFullLine != null) {
                    FrameLayout.LayoutParams flLp = (FrameLayout.LayoutParams) nowFullLine.getLayoutParams();
                    if (flLp != null) {
                        flLp.width = availW;
                        nowFullLine.setLayoutParams(flLp);
                    }
                }
                if (nowTodayLine != null && finalTodayIndex >= 0 && finalTodayIndex < DAYS_IN_WEEK) {
                    int todayLeft = M3eScheduleGridRenderer.colLeftOffset(widths, finalTodayIndex, dayColGap);
                    FrameLayout.LayoutParams tlLp = (FrameLayout.LayoutParams) nowTodayLine.getLayoutParams();
                    if (tlLp != null) {
                        tlLp.width = widths[finalTodayIndex];
                        tlLp.leftMargin = todayLeft;
                        nowTodayLine.setLayoutParams(tlLp);
                    }
                    if (nowDot != null) {
                        FrameLayout.LayoutParams dLp = (FrameLayout.LayoutParams) nowDot.getLayoutParams();
                        if (dLp != null) {
                            dLp.leftMargin = 0;
                            nowDot.setLayoutParams(dLp);
                        }
                    }
                }
            });
        } else if (hsv != null) {
            int targetDayIdx = resolveAutoScrollTarget(selectedIndex, todayIndex, dayHasExam);
            M3eScheduleGridRenderer.autoScrollToDay(hsv, targetDayIdx, dayColW, dayColGap);
        }

        return root;
    }

    private static LinearLayout buildLeftTimeAxis(
            Context ctx,
            M3eColorScheme scheme,
            int axisW,
            int headerH,
            int headerGap,
            int hourRowH,
            int startHour,
            int endHour,
            int totalGridH,
            boolean fitCompact
    ) {
        LinearLayout axisCol = new LinearLayout(ctx);
        axisCol.setOrientation(LinearLayout.VERTICAL);

        // Corner header ("Giờ" / "Time")
        FrameLayout cornerHeader = new FrameLayout(ctx);
        cornerHeader.setBackground(M3eShapes.roundedRect(
                ctx, scheme.surfaceContainerHigh,
                fitCompact ? M3eScheduleGridRenderer.COMPACT_HEADER_RADIUS_DP : M3eScheduleGridRenderer.HEADER_RADIUS_DP));
        LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(axisW, headerH);
        headerLp.bottomMargin = headerGap;
        axisCol.addView(cornerHeader, headerLp);

        String headerLabel = M3eScheduleGridRenderer.nonEmpty(
                TdtuM3eStrings.get("exams_time_header"),
                TdtuM3eStrings.isVietnamese() ? "Gi\u1EDD" : "Time");
        TextView headerTv = M3eTypography.text(
                ctx, headerLabel,
                fitCompact ? M3eTypography.Role.LABEL_SMALL : M3eTypography.Role.LABEL_MEDIUM,
                scheme.onSurfaceVariant);
        headerTv.setGravity(Gravity.CENTER);
        headerTv.setSingleLine(true);
        headerTv.setEllipsize(TextUtils.TruncateAt.END);
        cornerHeader.addView(headerTv, new FrameLayout.LayoutParams(MATCH, MATCH, Gravity.CENTER));

        // Hourly ruler body
        FrameLayout axisBody = new FrameLayout(ctx);
        axisBody.setBackground(M3eShapes.roundedRect(
                ctx, scheme.surfaceContainerLow,
                fitCompact ? M3eScheduleGridRenderer.COMPACT_HEADER_RADIUS_DP : M3eScheduleGridRenderer.CELL_RADIUS_DP));
        axisCol.addView(axisBody, new LinearLayout.LayoutParams(axisW, totalGridH));

        int hourLineColor = M3eColorScheme.withAlpha(
                scheme.outlineVariant, scheme.isDark ? 80 : 108);
        int solidH = Math.max(1, M3eScheduleGridRenderer.dp(ctx, 1));
        int hPad = M3eScheduleGridRenderer.dp(ctx, fitCompact ? 2 : 4);
        int labelTopPad = M3eScheduleGridRenderer.dp(ctx, 3);
        int hourSpan = Math.max(1, endHour - startHour);

        for (int h = 0; h < hourSpan; h++) {
            int hourValue = startHour + h;
            int top = h * hourRowH;

            if (h > 0) {
                View tick = new View(ctx);
                tick.setBackgroundColor(hourLineColor);
                FrameLayout.LayoutParams tickLp = new FrameLayout.LayoutParams(axisW, solidH);
                tickLp.topMargin = top;
                axisBody.addView(tick, tickLp);
            }

            String label = fitCompact
                    ? String.format(Locale.US, "%02dh", hourValue)
                    : String.format(Locale.US, "%02d:00", hourValue);
            TextView labelTv = M3eTypography.tabularText(
                    ctx, label, M3eTypography.Role.LABEL_SMALL, scheme.onSurfaceVariant);
            labelTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, fitCompact ? 10f : 11f);
            labelTv.setTypeface(M3eTypography.typeface(600));
            labelTv.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.TOP);
            labelTv.setSingleLine(true);
            labelTv.setPadding(hPad, labelTopPad, hPad, 0);

            FrameLayout.LayoutParams lblLp = new FrameLayout.LayoutParams(axisW, hourRowH);
            lblLp.topMargin = top;
            axisBody.addView(labelTv, lblLp);
        }

        return axisCol;
    }

    private static View buildExamBlock(
            Context ctx,
            M3eColorScheme scheme,
            ExamGridOptions options,
            TdtuScheduleAnalytics.ExamGridBlock block,
            int subCols,
            boolean fitCompact,
            int heightPx,
            boolean isPast,
            final Callbacks callbacks
    ) {
        final TdtuM3eModels.ExamItem exam = block.exam;
        boolean compact = subCols > 1 || fitCompact;
        boolean hasConflict = options.clashingExams.contains(exam)
                || options.classClashByExam.containsKey(exam);

        TdtuScheduleAnalytics.SubjectColorSpec color = TdtuScheduleAnalytics.resolveSubjectColor(
                exam.courseCode, exam.courseName, options.subjectColorOverrides);
        int bg = color.bg(scheme.isDark);
        int fg = color.fg(scheme.isDark);
        int fgMuted = M3eColorScheme.withAlpha(fg, 210);

        int strokeColor = hasConflict
                ? scheme.error
                : M3eColorScheme.withAlpha(fg, scheme.isDark ? 38 : 28);
        float strokeDp = hasConflict ? 1.5f : 0.75f;

        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClickable(true);
        card.setFocusable(true);
        int hPad = M3eScheduleGridRenderer.dp(ctx, fitCompact ? 3 : (compact ? 4 : 6));
        int vPad = M3eScheduleGridRenderer.dp(ctx, fitCompact ? 3 : 4);
        card.setPadding(hPad, vPad, hPad, vPad);

        int radiusDp = fitCompact
                ? M3eScheduleGridRenderer.COMPACT_BLOCK_RADIUS_DP
                : M3eScheduleGridRenderer.BLOCK_RADIUS_DP;
        GradientDrawable content = M3eShapes.roundedRectWithStroke(
                ctx, bg, radiusDp, strokeColor, strokeDp);
        GradientDrawable mask = M3eShapes.roundedRect(ctx, 0xFFFFFFFF, radiusDp);
        int rippleColor = M3eColorScheme.withAlpha(fg, 38);
        card.setBackground(new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask));

        if (isPast) {
            card.setAlpha(PAST_EXAM_ALPHA);
        }

        String startHm = !exam.startTime.isEmpty() ? exam.startTime : formatMinutesHm(block.startMin);
        String endHm = !exam.endTime.isEmpty() ? exam.endTime : formatMinutesHm(block.endMin);
        String timeRange = startHm + EN_DASH + endHm;

        boolean tallForPill = !compact && hasConflict && heightPx >= M3eScheduleGridRenderer.dp(ctx, 72);
        if (tallForPill) {
            String clashText = M3eScheduleGridRenderer.nonEmpty(
                    TdtuM3eStrings.get("schedule_conflict_badge"), "!");
            View pill = M3eScheduleGridRenderer.createMicroPill(
                    ctx, clashText, scheme.error, scheme.onError);
            LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(WRAP, WRAP);
            pillLp.bottomMargin = M3eScheduleGridRenderer.dp(ctx, 2);
            card.addView(pill, pillLp);
        }

        // Time line (+ inline conflict dot when compact or tight height)
        LinearLayout timeRow = new LinearLayout(ctx);
        timeRow.setOrientation(LinearLayout.HORIZONTAL);
        timeRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView timeTv = new TextView(ctx);
        timeTv.setText(compact ? startHm : timeRange);
        timeTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, fitCompact ? 8f : (compact ? 8.5f : 9.2f));
        timeTv.setTypeface(M3eTypography.typeface(700));
        timeTv.setTextColor(fgMuted);
        timeTv.setIncludeFontPadding(false);
        M3eTypography.applyTabular(timeTv);
        timeTv.setSingleLine(true);
        timeTv.setEllipsize(TextUtils.TruncateAt.END);
        timeRow.addView(timeTv, new LinearLayout.LayoutParams(0, WRAP, 1f));

        if (hasConflict && !tallForPill) {
            int dotSize = fitCompact ? 5 : 6;
            View errDot = M3eScheduleGridRenderer.createDot(ctx, dotSize, scheme.error, bg);
            LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(
                    M3eScheduleGridRenderer.dp(ctx, dotSize), M3eScheduleGridRenderer.dp(ctx, dotSize));
            dotLp.leftMargin = M3eScheduleGridRenderer.dp(ctx, 2);
            timeRow.addView(errDot, dotLp);
        }
        card.addView(timeRow, new LinearLayout.LayoutParams(MATCH, WRAP));

        // Room line precomputed so tight blocks budget lines without clipping either title or room
        String roomLine = M3eScheduleGridRenderer.buildRoomLine(
                exam.room, options.showRoomHints && !compact);
        float fontScale = Math.max(1f, M3eScheduleGridRenderer.getFontScale(ctx));
        int effHeightPx = Math.round(heightPx / fontScale);

        // Course title (strictly fg, zero neutral gray)
        String title = !exam.courseName.isEmpty() ? exam.courseName : exam.courseCode;
        TextView titleTv = new TextView(ctx);
        titleTv.setText(title);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, fitCompact ? 8.5f : (compact ? 9.2f : 10.5f));
        titleTv.setTypeface(M3eTypography.typeface(700));
        titleTv.setTextColor(fg);
        titleTv.setIncludeFontPadding(false);
        titleTv.setLineSpacing(0f, fitCompact ? 1.04f : 1.1f);
        int maxLines;
        if (fitCompact) {
            maxLines = (effHeightPx >= M3eScheduleGridRenderer.dp(ctx, 64) || roomLine.isEmpty()) ? 2 : 1;
        } else if (effHeightPx >= M3eScheduleGridRenderer.dp(ctx, 104)) {
            maxLines = 4;
        } else if (effHeightPx >= M3eScheduleGridRenderer.dp(ctx, 76)) {
            maxLines = 3;
        } else if (effHeightPx >= M3eScheduleGridRenderer.dp(ctx, 58)) {
            maxLines = 2;
        } else {
            maxLines = 1;
        }
        titleTv.setMaxLines(maxLines);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        titleTv.setGravity(Gravity.TOP | Gravity.START);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(MATCH, WRAP);
        titleLp.topMargin = M3eScheduleGridRenderer.dp(ctx, 1);
        card.addView(titleTv, titleLp);

        if (effHeightPx >= M3eScheduleGridRenderer.dp(ctx, 58)) {
            View spacer = new View(ctx);
            card.addView(spacer, new LinearLayout.LayoutParams(MATCH, 0, 1f));
        }

        // Room line (code only in fit-week/compact, optional hint in normal single-lane)
        if (!roomLine.isEmpty()) {
            TextView roomTv = new TextView(ctx);
            roomTv.setText(roomLine);
            roomTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, fitCompact ? 7.8f : (compact ? 8.5f : 9.4f));
            roomTv.setTypeface(M3eTypography.typeface(600));
            roomTv.setTextColor(fgMuted);
            roomTv.setIncludeFontPadding(false);
            M3eTypography.applyTabular(roomTv);
            roomTv.setSingleLine(true);
            roomTv.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams roomLp = new LinearLayout.LayoutParams(MATCH, WRAP);
            roomLp.topMargin = M3eScheduleGridRenderer.dp(ctx, 1);
            card.addView(roomTv, roomLp);
        }

        card.setContentDescription(buildExamDescription(exam, timeRange));
        M3eMotion.attachSpringPress(card, 0.96f);
        card.setOnClickListener(v -> {
            if (callbacks != null) {
                callbacks.onExamClick(exam);
            }
        });
        return card;
    }

    public static int resolveAutoScrollTarget(
            int selectedIndex,
            int todayIndex,
            boolean[] dayHasExam
    ) {
        if (dayHasExam == null || dayHasExam.length == 0) {
            return -1;
        }
        if (selectedIndex >= 0 && selectedIndex < dayHasExam.length) {
            return selectedIndex;
        }
        if (todayIndex >= 0 && todayIndex < dayHasExam.length) {
            return todayIndex;
        }
        for (int i = 0; i < dayHasExam.length; i++) {
            if (dayHasExam[i]) {
                return i;
            }
        }
        return -1;
    }

    static int parseMinutesOfDay(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return -1;
        }
        Matcher m = TIME_HM_PATTERN.matcher(raw.trim());
        if (!m.find()) {
            return -1;
        }
        try {
            int hour = Integer.parseInt(m.group(1));
            int minute = Integer.parseInt(m.group(2));
            if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
                return -1;
            }
            return hour * 60 + minute;
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    static int parseExamEndMinutes(TdtuM3eModels.ExamItem exam) {
        if (exam == null) {
            return -1;
        }
        int start = parseMinutesOfDay(exam.startTime);
        int end = parseMinutesOfDay(exam.endTime);
        if (end >= 0 && (start < 0 || end > start)) {
            return end;
        }
        if (start >= 0 && exam.durationMin > 0) {
            return start + exam.durationMin;
        }
        return end;
    }

    static boolean isPastExamEnd(int endMin, int nowMinutes) {
        return nowMinutes >= 0 && endMin >= 0 && endMin <= nowMinutes;
    }

    static boolean isPastExamToday(TdtuM3eModels.ExamItem exam, int nowMinutes) {
        return isPastExamEnd(parseExamEndMinutes(exam), nowMinutes);
    }

    private static boolean isPastExam(
            TdtuScheduleAnalytics.ExamGridBlock block,
            String todayNorm,
            int nowMinutes
    ) {
        String blockNorm = M3eScheduleGridRenderer.normalizeIso(block.dateIso);
        if (!todayNorm.isEmpty() && !blockNorm.isEmpty()) {
            int cmp = blockNorm.compareTo(todayNorm);
            if (cmp < 0) {
                return true;
            }
            if (cmp == 0) {
                return isPastExamEnd(block.endMin, nowMinutes);
            }
            return false;
        }
        return block.exam.daysFromToday < 0
                || (block.exam.daysFromToday == 0 && isPastExamEnd(block.endMin, nowMinutes));
    }

    private static String buildExamDescription(TdtuM3eModels.ExamItem exam, String timeRange) {
        StringBuilder sb = new StringBuilder();
        if (!exam.courseName.isEmpty()) {
            sb.append(exam.courseName);
        } else {
            sb.append(exam.courseCode);
        }
        if (!timeRange.isEmpty()) {
            sb.append(", ").append(timeRange);
        }
        if (!exam.room.isEmpty()) {
            sb.append(", ").append(exam.room);
        }
        String examTypeDisplay = TdtuScheduleAnalytics.formatExamTypeDisplay(exam);
        if (!examTypeDisplay.isEmpty()) {
            sb.append(", ").append(examTypeDisplay);
        }
        return sb.toString();
    }

    private static String formatMinutesHm(int totalMinutes) {
        int clamped = Math.max(0, Math.min(23 * 60 + 59, totalMinutes));
        return String.format(Locale.US, "%02d:%02d", clamped / 60, clamped % 60);
    }
}
