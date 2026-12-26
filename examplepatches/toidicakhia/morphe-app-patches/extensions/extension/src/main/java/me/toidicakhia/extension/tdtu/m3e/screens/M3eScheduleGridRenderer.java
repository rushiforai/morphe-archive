package me.toidicakhia.extension.tdtu.m3e.screens;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Paint;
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
import java.util.Map;
import java.util.Set;

import me.toidicakhia.extension.tdtu.TdtuTodayScheduleEngine;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eNavigationRail;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuScheduleAnalytics;

/**
 * Pure-Android Material 3 Expressive 5-Shift x 7-Day timetable grid renderer.
 * Hosts a pinned left Shift 1-5 axis alongside either a horizontally scrollable 7-day matrix
 * or a zero-scroll fit-to-viewport matrix (6 cols Mon-Sat when Sunday is empty),
 * with multi-shift vertical spanning blocks, overlap lane splitting, subject color coding,
 * conflict/exam-clash borders, live/next badges, and auto-scroll to the active day.
 *
 * <p>Also exposes shared package-private grid helpers reused by {@link M3eExamGridRenderer}.
 */
public final class M3eScheduleGridRenderer {

    static final int DAYS_IN_WEEK = 7;
    static final int HEADER_RADIUS_DP = 14;
    static final int COMPACT_HEADER_RADIUS_DP = 10;
    static final int CELL_RADIUS_DP = 10;
    static final int BLOCK_RADIUS_DP = 12;
    static final int COMPACT_BLOCK_RADIUS_DP = 8;

    private static final int AXIS_WIDTH_DP = 58;
    private static final int FIT_AXIS_WIDTH_DP = 38;
    private static final int HEADER_HEIGHT_DP = 48;
    private static final int HEADER_BODY_GAP_DP = 6;
    private static final int ROW_HEIGHT_DP = 78;
    private static final int FIT_ROW_HEIGHT_DP = 68;
    private static final int BREAK_GAP_DP = 10;
    private static final int FIT_BREAK_GAP_DP = 8;
    private static final int DAY_COL_MIN_WIDTH_DP = 88;
    private static final int DAY_COL_MAX_WIDTH_DP = 160;
    private static final int DAY_COL_GAP_DP = 5;
    private static final int FIT_DAY_COL_GAP_DP = 2;
    private static final int SLOT_INSET_V_DP = 2;
    private static final int MIN_BLOCK_HEIGHT_DP = 48;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;

    static final String EN_DASH = "\u2013";
    static final String MIDDLE_DOT = "\u00B7";

    public interface Callbacks {
        void onDayHeaderClick(String dateIso);

        void onBlockClick(TdtuM3eModels.ScheduleClassItem item);
    }

    interface DayHeaderClickListener {
        void onDayHeaderClick(String dateIso);
    }

    interface WidthUpdater {
        void onWidth(int availW);
    }

    public static final class GridOptions {
        public final TdtuScheduleAnalytics.ShiftGridLayout layout;
        public final String todayIso;
        public final String selectedDateIso;
        public final Map<String, String> subjectColorOverrides;
        public final Set<TdtuM3eModels.ScheduleClassItem> clashingClasses;
        public final Map<TdtuM3eModels.ScheduleClassItem, TdtuScheduleAnalytics.ExamClassClash> examClashes;
        public final TdtuM3eModels.ScheduleClassItem liveClass;
        public final TdtuM3eModels.ScheduleClassItem nextClass;
        public final boolean showRoomHints;
        public final boolean fullscreen;
        public final boolean fitToViewport;

        public GridOptions(
                TdtuScheduleAnalytics.ShiftGridLayout layout,
                String todayIso,
                String selectedDateIso,
                Map<String, String> subjectColorOverrides,
                Set<TdtuM3eModels.ScheduleClassItem> clashingClasses,
                Map<TdtuM3eModels.ScheduleClassItem, TdtuScheduleAnalytics.ExamClassClash> examClashes,
                TdtuM3eModels.ScheduleClassItem liveClass,
                TdtuM3eModels.ScheduleClassItem nextClass,
                boolean showRoomHints,
                boolean fullscreen,
                boolean fitToViewport
        ) {
            this.layout = layout;
            this.todayIso = todayIso;
            this.selectedDateIso = selectedDateIso;
            this.subjectColorOverrides = subjectColorOverrides != null
                    ? subjectColorOverrides
                    : Collections.<String, String>emptyMap();
            this.clashingClasses = clashingClasses != null
                    ? clashingClasses
                    : Collections.<TdtuM3eModels.ScheduleClassItem>emptySet();
            this.examClashes = examClashes != null
                    ? examClashes
                    : Collections.<TdtuM3eModels.ScheduleClassItem, TdtuScheduleAnalytics.ExamClassClash>emptyMap();
            this.liveClass = liveClass;
            this.nextClass = nextClass;
            this.showRoomHints = showRoomHints;
            this.fullscreen = fullscreen;
            this.fitToViewport = fitToViewport;
        }
    }

    private static final class FitBlockPlacement {
        final View view;
        final int dayIdx;
        final int subCol;
        final int subCols;

        FitBlockPlacement(View view, int dayIdx, int subCol, int subCols) {
            this.view = view;
            this.dayIdx = dayIdx;
            this.subCol = subCol;
            this.subCols = subCols;
        }
    }

    private M3eScheduleGridRenderer() {
    }

    public static View buildWeekShiftGrid(
            Context ctx,
            M3eColorScheme scheme,
            GridOptions options,
            final Callbacks callbacks
    ) {
        return buildWeekShiftGrid(ctx, scheme, options, 0, callbacks);
    }

    static View buildWeekShiftGrid(
            Context ctx,
            M3eColorScheme scheme,
            GridOptions options,
            int containerWidthPx,
            final Callbacks callbacks
    ) {
        if (ctx == null) {
            throw new IllegalArgumentException("Context must not be null");
        }
        M3eColorScheme activeScheme = scheme != null
                ? scheme
                : M3eColorScheme.resolve(ctx, M3eColorScheme.SCHEME_TDTU_EXPRESSIVE, M3eColorScheme.MODE_DARK, true);
        GridOptions opts = options != null
                ? options
                : new GridOptions(null, null, null, null, null, null, null, null, false, false, false);

        final boolean fit = opts.fitToViewport;
        final boolean fs = opts.fullscreen;
        final boolean land = M3eComponents.isCompactLandscape(ctx);

        String todayNorm = normalizeIso(opts.todayIso);
        String selectedNorm = normalizeIso(opts.selectedDateIso);
        List<String> dayIsos = (opts.layout != null && opts.layout.dayIsos != null)
                ? opts.layout.dayIsos
                : Collections.<String>emptyList();
        List<TdtuScheduleAnalytics.ShiftGridBlock> blocks = (opts.layout != null && opts.layout.blocks != null)
                ? opts.layout.blocks
                : Collections.<TdtuScheduleAnalytics.ShiftGridBlock>emptyList();

        // Resolve today/selected indices across all 7 days before deciding fit-mode column count.
        int todayIndex = -1;
        int selectedIndex = -1;
        for (int dayIdx = 0; dayIdx < DAYS_IN_WEEK; dayIdx++) {
            String rawIso = dayIdx < dayIsos.size() ? dayIsos.get(dayIdx) : "";
            String dayNorm = normalizeIso(rawIso);
            if (!todayNorm.isEmpty() && todayNorm.equals(dayNorm)) {
                todayIndex = dayIdx;
            }
            if (!selectedNorm.isEmpty() && selectedNorm.equals(dayNorm)) {
                selectedIndex = dayIdx;
            }
        }

        // In fit-to-viewport mode, collapse to 6 columns (Mon-Sat) whenever Sunday has 0 classes and is not selected.
        boolean hasSundayClass = false;
        for (int i = 0; i < blocks.size(); i++) {
            TdtuScheduleAnalytics.ShiftGridBlock b = blocks.get(i);
            if (b != null && b.cls != null && b.dayIndex == 6) {
                hasSundayClass = true;
                break;
            }
        }
        final int colCount = (fit && !hasSundayClass && selectedIndex != 6) ? 6 : DAYS_IN_WEEK;

        final int axisW = dp(ctx, fit ? FIT_AXIS_WIDTH_DP : AXIS_WIDTH_DP);
        final int axisGap = dp(ctx, fit ? 4 : 6);
        final int headerH = scaledDp(ctx, land ? 36 : HEADER_HEIGHT_DP, 1.25f);
        final int headerGap = dp(ctx, land ? 4 : HEADER_BODY_GAP_DP);
        final int baseRowDp = fit
                ? (land ? 60 : FIT_ROW_HEIGHT_DP)
                : (land ? 64 : ROW_HEIGHT_DP);
        final int rowH = scaledDp(ctx, baseRowDp, 2f);
        final int breakH = dp(ctx, fit ? FIT_BREAK_GAP_DP : BREAK_GAP_DP);
        final int dayColGap = dp(ctx, fit ? FIT_DAY_COL_GAP_DP : DAY_COL_GAP_DP);
        final int slotInsetV = dp(ctx, SLOT_INSET_V_DP);
        final int totalGridH = TdtuScheduleAnalytics.SHIFT_COUNT * rowH + 2 * breakH;

        final int dayColW;
        final int[] colWidths;
        final int totalGridW;
        if (fit) {
            int estAvail = estimateViewportAvailWidth(ctx, axisW, axisGap, fs, containerWidthPx);
            colWidths = computeFitColWidths(estAvail, colCount, dayColGap);
            dayColW = colWidths.length > 0 ? colWidths[0] : dp(ctx, 42);
            totalGridW = estAvail;
        } else {
            dayColW = estimateDayColWidth(
                    ctx, axisW, axisGap, fs, 3.4f, DAY_COL_MIN_WIDTH_DP, DAY_COL_MAX_WIDTH_DP, containerWidthPx);
            colWidths = new int[colCount];
            for (int i = 0; i < colCount; i++) {
                colWidths[i] = dayColW;
            }
            totalGridW = colCount * dayColW + (colCount - 1) * dayColGap;
        }

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setLayoutParams(new LinearLayout.LayoutParams(MATCH, WRAP));

        // --- Left pinned Shift 1..5 axis ---
        LinearLayout axisCol = buildLeftShiftAxis(
                ctx, activeScheme, axisW, headerH, headerGap, rowH, breakH, slotInsetV, totalGridH, fit);
        LinearLayout.LayoutParams axisLp = new LinearLayout.LayoutParams(axisW, WRAP);
        axisLp.rightMargin = axisGap;
        root.addView(axisCol, axisLp);

        // --- Right day grid (zero-scroll fit viewport OR horizontally scrollable) ---
        final DayHeaderClickListener headerClick = callbacks != null
                ? callbacks::onDayHeaderClick
                : null;

        final ViewGroup scrollOrFitParent;
        final LinearLayout gridContent;
        final HorizontalScrollView hsv;
        if (fit) {
            hsv = null;
            FitViewportHost fitHost = new FitViewportHost(ctx);
            fitHost.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams fitLp = new LinearLayout.LayoutParams(0, WRAP, 1f);
            root.addView(fitHost, fitLp);
            scrollOrFitParent = fitHost;
            gridContent = fitHost;
        } else {
            hsv = new HorizontalScrollView(ctx);
            hsv.setHorizontalScrollBarEnabled(false);
            hsv.setFillViewport(false);
            hsv.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
            LinearLayout.LayoutParams hsvLp = new LinearLayout.LayoutParams(0, WRAP, 1f);
            root.addView(hsv, hsvLp);
            scrollOrFitParent = hsv;

            gridContent = new LinearLayout(ctx);
            gridContent.setOrientation(LinearLayout.VERTICAL);
            gridContent.setLayoutParams(new ViewGroup.LayoutParams(totalGridW, WRAP));
            hsv.addView(gridContent);
        }

        // Day headers row
        final LinearLayout headerRow = new LinearLayout(ctx);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams headerRowLp = new LinearLayout.LayoutParams(
                fit ? MATCH : totalGridW, headerH);
        headerRowLp.bottomMargin = headerGap;
        gridContent.addView(headerRow, headerRowLp);

        final View[] dayHeaders = new View[colCount];
        for (int dayIdx = 0; dayIdx < colCount; dayIdx++) {
            String rawIso = dayIdx < dayIsos.size() ? dayIsos.get(dayIdx) : "";
            boolean isToday = dayIdx == todayIndex;
            boolean isSelected = dayIdx == selectedIndex;

            View dayHeader = buildDayHeader(
                    ctx, activeScheme, dayIdx, rawIso, isToday, isSelected, fit, headerClick);
            dayHeaders[dayIdx] = dayHeader;
            LinearLayout.LayoutParams dhLp = new LinearLayout.LayoutParams(colWidths[dayIdx], headerH);
            if (dayIdx < colCount - 1) {
                dhLp.rightMargin = dayColGap;
            }
            headerRow.addView(dayHeader, dhLp);
        }

        // Grid body canvas
        final FrameLayout canvas = new FrameLayout(ctx);
        canvas.setLayoutParams(new LinearLayout.LayoutParams(fit ? MATCH : totalGridW, totalGridH));
        canvas.setClipChildren(false);
        gridContent.addView(canvas);

        // Layer 1: Today column tint (omitted when today is already the selected column)
        final View todayTint;
        final int finalTodayIndex = todayIndex;
        if (todayIndex >= 0 && todayIndex < colCount && todayIndex != selectedIndex) {
            todayTint = new View(ctx);
            int tintColor = M3eColorScheme.withAlpha(activeScheme.primary, activeScheme.isDark ? 18 : 14);
            todayTint.setBackground(M3eShapes.roundedRect(ctx, tintColor, CELL_RADIUS_DP));
            FrameLayout.LayoutParams tintLp = new FrameLayout.LayoutParams(colWidths[todayIndex], totalGridH);
            tintLp.leftMargin = colLeftOffset(colWidths, todayIndex, dayColGap);
            canvas.addView(todayTint, tintLp);
        } else {
            todayTint = null;
        }

        // Layer 2: Slot cell backgrounds (colCount days x 5 shifts)
        final View[][] slotCells = new View[colCount][TdtuScheduleAnalytics.SHIFT_COUNT];
        int slotStroke = M3eColorScheme.withAlpha(
                activeScheme.outlineVariant, activeScheme.isDark ? 55 : 80);
        int cellRadius = fit ? COMPACT_HEADER_RADIUS_DP : CELL_RADIUS_DP;
        for (int dayIdx = 0; dayIdx < colCount; dayIdx++) {
            int colLeft = colLeftOffset(colWidths, dayIdx, dayColGap);
            int w = colWidths[dayIdx];
            int slotFill = slotFill(activeScheme, dayIdx == todayIndex);
            for (int shift = 1; shift <= TdtuScheduleAnalytics.SHIFT_COUNT; shift++) {
                int top = rowTop(shift, rowH, breakH) + slotInsetV;
                int height = rowH - slotInsetV * 2;
                View slot = new View(ctx);
                slot.setBackground(M3eShapes.roundedRectWithStroke(
                        ctx, slotFill, cellRadius, slotStroke, 0.75f));
                FrameLayout.LayoutParams slotLp = new FrameLayout.LayoutParams(w, height);
                slotLp.leftMargin = colLeft;
                slotLp.topMargin = top;
                canvas.addView(slot, slotLp);
                slotCells[dayIdx][shift - 1] = slot;
            }
        }

        // Selected-day column highlight (tint + 1.5dp stroke behind break rules and class blocks)
        final View selectedColHighlight;
        final int finalSelectedIndex = selectedIndex;
        if (selectedIndex >= 0 && selectedIndex < colCount) {
            selectedColHighlight = new View(ctx);
            int selFill = M3eColorScheme.withAlpha(activeScheme.primary, activeScheme.isDark ? 26 : 18);
            int selStroke = M3eColorScheme.withAlpha(activeScheme.primary, 135);
            selectedColHighlight.setBackground(
                    M3eShapes.roundedRectWithStroke(ctx, selFill, cellRadius, selStroke, 1.5f));
            selectedColHighlight.setClickable(false);
            selectedColHighlight.setFocusable(false);
            FrameLayout.LayoutParams selLp = new FrameLayout.LayoutParams(colWidths[selectedIndex], totalGridH);
            selLp.leftMargin = colLeftOffset(colWidths, selectedIndex, dayColGap);
            canvas.addView(selectedColHighlight, selLp);
        } else {
            selectedColHighlight = null;
        }

        // Layer 3: Subtle dashed break rules after Ca 2 and Ca 4
        int ruleColor = M3eColorScheme.withAlpha(
                activeScheme.outlineVariant, activeScheme.isDark ? 120 : 150);
        final View breakRule1 = addBreakSeparator(ctx, canvas, totalGridW, 2 * rowH, breakH, ruleColor);
        final View breakRule2 = addBreakSeparator(ctx, canvas, totalGridW, 4 * rowH + breakH, breakH, ruleColor);

        // Layer 4: Multi-shift spanned & overlap-split class blocks
        final int laneGap = dp(ctx, fit ? 1 : 3);
        final int colInnerPad = dp(ctx, fit ? 2 : 3);
        final int minLaneW = dp(ctx, fit ? 10 : 20);
        final List<FitBlockPlacement> fitBlocks = fit ? new ArrayList<FitBlockPlacement>(blocks.size()) : null;

        for (int i = 0; i < blocks.size(); i++) {
            TdtuScheduleAnalytics.ShiftGridBlock block = blocks.get(i);
            if (block == null || block.cls == null) {
                continue;
            }
            int dayIdx = Math.max(0, Math.min(DAYS_IN_WEEK - 1, block.dayIndex));
            if (dayIdx >= colCount) {
                continue;
            }
            int startShift = Math.max(1, Math.min(TdtuScheduleAnalytics.SHIFT_COUNT, block.startShift));
            int endShift = Math.max(startShift, Math.min(TdtuScheduleAnalytics.SHIFT_COUNT, block.endShift));
            int subCols = Math.max(1, block.subCols);
            int subCol = Math.max(0, Math.min(subCols - 1, block.subCol));

            int colLeft = colLeftOffset(colWidths, dayIdx, dayColGap);
            int usableW = Math.max(minLaneW, colWidths[dayIdx] - colInnerPad * 2);
            int laneW = Math.max(minLaneW, (usableW - laneGap * (subCols - 1)) / subCols);
            int left = colLeft + colInnerPad + subCol * (laneW + laneGap);
            int top = rowTop(startShift, rowH, breakH) + slotInsetV;
            int height = Math.max(
                    dp(ctx, MIN_BLOCK_HEIGHT_DP),
                    rowBottom(endShift, rowH, breakH) - rowTop(startShift, rowH, breakH) - slotInsetV * 2
            );

            View blockView = buildClassBlock(
                    ctx, activeScheme, opts, block, subCols, fit, callbacks);
            FrameLayout.LayoutParams blockLp = new FrameLayout.LayoutParams(laneW, height);
            blockLp.leftMargin = left;
            blockLp.topMargin = top;
            canvas.addView(blockView, blockLp);
            if (fitBlocks != null) {
                fitBlocks.add(new FitBlockPlacement(blockView, dayIdx, subCol, subCols));
            }
        }

        if (fit && scrollOrFitParent instanceof FitViewportHost) {
            final FitViewportHost fitHost = (FitViewportHost) scrollOrFitParent;
            fitHost.setWidthUpdater(availW -> {
                int[] widths = computeFitColWidths(availW, colCount, dayColGap);
                for (int d = 0; d < colCount; d++) {
                    ViewGroup.LayoutParams dhLp = dayHeaders[d].getLayoutParams();
                    if (dhLp != null) {
                        dhLp.width = widths[d];
                        dayHeaders[d].setLayoutParams(dhLp);
                    }
                    int colLeft = colLeftOffset(widths, d, dayColGap);
                    for (int s = 0; s < TdtuScheduleAnalytics.SHIFT_COUNT; s++) {
                        FrameLayout.LayoutParams sLp = (FrameLayout.LayoutParams) slotCells[d][s].getLayoutParams();
                        if (sLp != null) {
                            sLp.width = widths[d];
                            sLp.leftMargin = colLeft;
                            slotCells[d][s].setLayoutParams(sLp);
                        }
                    }
                }
                if (todayTint != null && finalTodayIndex >= 0 && finalTodayIndex < colCount) {
                    FrameLayout.LayoutParams tLp = (FrameLayout.LayoutParams) todayTint.getLayoutParams();
                    if (tLp != null) {
                        tLp.width = widths[finalTodayIndex];
                        tLp.leftMargin = colLeftOffset(widths, finalTodayIndex, dayColGap);
                        todayTint.setLayoutParams(tLp);
                    }
                }
                if (selectedColHighlight != null && finalSelectedIndex >= 0 && finalSelectedIndex < colCount) {
                    FrameLayout.LayoutParams selLp = (FrameLayout.LayoutParams) selectedColHighlight.getLayoutParams();
                    if (selLp != null) {
                        selLp.width = widths[finalSelectedIndex];
                        selLp.leftMargin = colLeftOffset(widths, finalSelectedIndex, dayColGap);
                        selectedColHighlight.setLayoutParams(selLp);
                    }
                }
                FrameLayout.LayoutParams r1Lp = (FrameLayout.LayoutParams) breakRule1.getLayoutParams();
                if (r1Lp != null) {
                    r1Lp.width = availW;
                    breakRule1.setLayoutParams(r1Lp);
                }
                FrameLayout.LayoutParams r2Lp = (FrameLayout.LayoutParams) breakRule2.getLayoutParams();
                if (r2Lp != null) {
                    r2Lp.width = availW;
                    breakRule2.setLayoutParams(r2Lp);
                }
                if (fitBlocks != null) {
                    for (int i = 0; i < fitBlocks.size(); i++) {
                        FitBlockPlacement p = fitBlocks.get(i);
                        int colLeft = colLeftOffset(widths, p.dayIdx, dayColGap);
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
            });
        } else if (hsv != null) {
            final int targetDayIdx = selectedIndex >= 0 ? selectedIndex : todayIndex;
            autoScrollToDay(hsv, targetDayIdx, dayColW, dayColGap);
        }

        return root;
    }

    private static LinearLayout buildLeftShiftAxis(
            Context ctx,
            M3eColorScheme scheme,
            int axisW,
            int headerH,
            int headerGap,
            int rowH,
            int breakH,
            int slotInsetV,
            int totalGridH,
            boolean fitCompact
    ) {
        LinearLayout axisCol = new LinearLayout(ctx);
        axisCol.setOrientation(LinearLayout.VERTICAL);

        // Shift axis header ("Ca" / "Shift")
        FrameLayout axisHeader = new FrameLayout(ctx);
        axisHeader.setBackground(M3eShapes.roundedRect(
                ctx, scheme.surfaceContainerLow, fitCompact ? COMPACT_HEADER_RADIUS_DP : HEADER_RADIUS_DP));
        LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(axisW, headerH);
        headerLp.bottomMargin = headerGap;
        axisCol.addView(axisHeader, headerLp);

        String headerLabel = nonEmpty(TdtuM3eStrings.get("schedule_shift_header"),
                TdtuM3eStrings.isVietnamese() ? "Ca" : "Shift");
        TextView headerTv = M3eTypography.text(
                ctx, headerLabel,
                fitCompact ? M3eTypography.Role.LABEL_SMALL : M3eTypography.Role.LABEL_MEDIUM,
                scheme.onSurfaceVariant);
        headerTv.setGravity(Gravity.CENTER);
        headerTv.setSingleLine(true);
        headerTv.setEllipsize(TextUtils.TruncateAt.END);
        axisHeader.addView(headerTv, new FrameLayout.LayoutParams(MATCH, MATCH, Gravity.CENTER));

        // 5 shift rows + 2 break gaps matching exact canvas coordinates
        FrameLayout axisBody = new FrameLayout(ctx);
        axisCol.addView(axisBody, new LinearLayout.LayoutParams(axisW, totalGridH));

        int ruleColor = M3eColorScheme.withAlpha(
                scheme.outlineVariant, scheme.isDark ? 120 : 150);
        addBreakSeparator(ctx, axisBody, axisW, 2 * rowH, breakH, ruleColor);
        addBreakSeparator(ctx, axisBody, axisW, 4 * rowH + breakH, breakH, ruleColor);

        for (int shift = 1; shift <= TdtuScheduleAnalytics.SHIFT_COUNT; shift++) {
            int top = rowTop(shift, rowH, breakH) + slotInsetV;
            int height = rowH - slotInsetV * 2;

            LinearLayout cell = new LinearLayout(ctx);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER);
            boolean compactAxisV = fitCompact || M3eComponents.isCompactLandscape(ctx);
            cell.setPadding(
                    dp(ctx, fitCompact ? 1 : 2), dp(ctx, compactAxisV ? 2 : 4),
                    dp(ctx, fitCompact ? 1 : 2), dp(ctx, compactAxisV ? 2 : 4));
            cell.setBackground(M3eShapes.roundedRect(
                    ctx, scheme.surfaceContainerLow, fitCompact ? COMPACT_HEADER_RADIUS_DP : CELL_RADIUS_DP));

            if (!fitCompact) {
                String sessionKey = null;
                if (shift == 1) {
                    sessionKey = "schedule_session_morning";
                } else if (shift == 3) {
                    sessionKey = "schedule_session_afternoon";
                } else if (shift == 5) {
                    sessionKey = "schedule_session_evening";
                }
                if (sessionKey != null) {
                    String tag = TdtuM3eStrings.get(sessionKey);
                    if (!tag.isEmpty()) {
                        TextView tagTv = new TextView(ctx);
                        tagTv.setText(tag);
                        tagTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f);
                        tagTv.setTypeface(M3eTypography.typeface(700));
                        tagTv.setTextColor(scheme.primary);
                        tagTv.setIncludeFontPadding(!compactAxisV);
                        tagTv.setGravity(Gravity.CENTER);
                        tagTv.setSingleLine(true);
                        tagTv.setEllipsize(TextUtils.TruncateAt.END);
                        LinearLayout.LayoutParams tagLp = new LinearLayout.LayoutParams(MATCH, WRAP);
                        tagLp.bottomMargin = dp(ctx, compactAxisV ? 1 : 2);
                        cell.addView(tagTv, tagLp);
                    }
                }
            }

            String shiftTitle;
            if (fitCompact) {
                shiftTitle = TdtuScheduleAnalytics.formatShiftCompact(
                        shift, shift, TdtuM3eStrings.isVietnamese());
                if (shiftTitle.isEmpty()) {
                    shiftTitle = (TdtuM3eStrings.isVietnamese() ? "C" : "S") + shift;
                }
            } else {
                shiftTitle = TdtuM3eStrings.format("schedule_shift_label", shift);
                if (shiftTitle.isEmpty()) {
                    shiftTitle = (TdtuM3eStrings.isVietnamese() ? "Ca " : "Shift ") + shift;
                }
            }
            TextView labelTv = M3eTypography.tabularText(
                    ctx, shiftTitle,
                    fitCompact ? M3eTypography.Role.LABEL_SMALL : M3eTypography.Role.LABEL_MEDIUM,
                    scheme.onSurface);
            labelTv.setTypeface(M3eTypography.typeface(800));
            labelTv.setIncludeFontPadding(!compactAxisV);
            labelTv.setGravity(Gravity.CENTER);
            labelTv.setSingleLine(true);
            cell.addView(labelTv, new LinearLayout.LayoutParams(MATCH, WRAP));

            String startTime = TdtuScheduleAnalytics.shiftStartTime(shift);
            if (!startTime.isEmpty()) {
                TextView timeTv = new TextView(ctx);
                timeTv.setText(startTime);
                timeTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, fitCompact ? 8.5f : 10.5f);
                timeTv.setTypeface(M3eTypography.typeface(600));
                timeTv.setTextColor(scheme.onSurfaceVariant);
                timeTv.setIncludeFontPadding(!compactAxisV);
                M3eTypography.applyTabular(timeTv);
                timeTv.setGravity(Gravity.CENTER);
                timeTv.setSingleLine(true);
                LinearLayout.LayoutParams timeLp = new LinearLayout.LayoutParams(MATCH, WRAP);
                timeLp.topMargin = dp(ctx, compactAxisV ? 1 : 2);
                cell.addView(timeTv, timeLp);
            }

            if (!fitCompact) {
                String endTime = TdtuScheduleAnalytics.shiftEndTime(shift);
                if (!endTime.isEmpty()) {
                    TextView endTv = new TextView(ctx);
                    endTv.setText(endTime);
                    endTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f);
                    endTv.setTypeface(M3eTypography.typeface(500));
                    endTv.setTextColor(scheme.onSurfaceVariant);
                    endTv.setIncludeFontPadding(!compactAxisV);
                    M3eTypography.applyTabular(endTv);
                    endTv.setGravity(Gravity.CENTER);
                    endTv.setSingleLine(true);
                    cell.addView(endTv, new LinearLayout.LayoutParams(MATCH, WRAP));
                }
            }

            FrameLayout.LayoutParams cellLp = new FrameLayout.LayoutParams(axisW, height);
            cellLp.topMargin = top;
            axisBody.addView(cell, cellLp);
        }

        return axisCol;
    }

    static View buildDayHeader(
            Context ctx,
            M3eColorScheme scheme,
            int dayIndex,
            final String dayIso,
            boolean isToday,
            boolean isSelected,
            boolean compact,
            final DayHeaderClickListener onClick
    ) {
        LinearLayout header = new LinearLayout(ctx);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setGravity(Gravity.CENTER);
        int hPad = dp(ctx, compact ? 1 : 4);
        int vPad = dp(ctx, compact ? 2 : (M3eComponents.isCompactLandscape(ctx) ? 1 : 3));
        header.setPadding(hPad, vPad, hPad, vPad);
        header.setClickable(true);
        header.setFocusable(true);
        header.setSelected(isSelected);

        int bgColor;
        int strokeColor = 0;
        float strokeDp = 0f;
        int dayColor;
        int dateColor;
        int rippleColor;

        if (isSelected) {
            bgColor = scheme.primary;
            dayColor = scheme.onPrimary;
            dateColor = scheme.onPrimary;
            rippleColor = M3eColorScheme.withAlpha(scheme.onPrimary, 40);
        } else if (isToday) {
            bgColor = scheme.primaryContainer;
            dayColor = scheme.onPrimaryContainer;
            dateColor = scheme.onPrimaryContainer;
            rippleColor = M3eColorScheme.withAlpha(scheme.onPrimaryContainer, 36);
        } else {
            bgColor = scheme.surfaceContainerLow;
            dayColor = scheme.onSurfaceVariant;
            dateColor = scheme.onSurface;
            rippleColor = M3eColorScheme.withAlpha(scheme.primary, 28);
        }

        int radiusDp = compact ? COMPACT_HEADER_RADIUS_DP : HEADER_RADIUS_DP;
        GradientDrawable content = strokeDp > 0f
                ? M3eShapes.roundedRectWithStroke(ctx, bgColor, radiusDp, strokeColor, strokeDp)
                : M3eShapes.roundedRect(ctx, bgColor, radiusDp);
        GradientDrawable mask = M3eShapes.roundedRect(ctx, 0xFFFFFFFF, radiusDp);
        header.setBackground(new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask));

        int thu = dayIndex + 2;
        String shortName = TdtuM3eStrings.dayShort(thu);
        TextView dayTv = new TextView(ctx);
        dayTv.setText(shortName);
        dayTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, compact ? 9.5f : 10.5f);
        dayTv.setTypeface(M3eTypography.typeface(isToday || isSelected ? 800 : 700));
        dayTv.setTextColor(dayColor);
        dayTv.setIncludeFontPadding(false);
        dayTv.setGravity(Gravity.CENTER);
        dayTv.setSingleLine(true);
        header.addView(dayTv, new LinearLayout.LayoutParams(MATCH, WRAP));

        String ddMm = formatDayMonth(dayIso);
        if (!ddMm.isEmpty()) {
            TextView dateTv = new TextView(ctx);
            dateTv.setText(ddMm);
            dateTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, compact ? 8.5f : 11.5f);
            dateTv.setTypeface(M3eTypography.typeface(isToday || isSelected ? 800 : 600));
            dateTv.setTextColor(dateColor);
            dateTv.setIncludeFontPadding(false);
            M3eTypography.applyTabular(dateTv);
            dateTv.setGravity(Gravity.CENTER);
            dateTv.setSingleLine(true);
            header.addView(dateTv, new LinearLayout.LayoutParams(MATCH, WRAP));
        }

        if (isSelected && isToday) {
            View todayDot = new View(ctx);
            todayDot.setBackground(M3eShapes.pill(scheme.onPrimary));
            int dotPx = dp(ctx, 4);
            LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dotPx, dotPx);
            dotLp.gravity = Gravity.CENTER_HORIZONTAL;
            dotLp.topMargin = dp(ctx, 2);
            header.addView(todayDot, dotLp);
        }

        String fullName = TdtuM3eStrings.dayFull(thu);
        header.setContentDescription(ddMm.isEmpty() ? fullName : fullName + " " + ddMm);

        M3eMotion.attachSpringPress(header, 0.95f);
        header.setOnClickListener(v -> {
            if (onClick != null) {
                onClick.onDayHeaderClick(dayIso != null ? dayIso : "");
            }
        });
        return header;
    }

    public static int slotFill(M3eColorScheme scheme, boolean today) {
        int base = scheme.isDark ? scheme.surfaceContainerLow : scheme.surfaceContainerLowest;
        return today ? M3eColorScheme.blendArgb(base, scheme.primary, scheme.isDark ? .08f : .055f) : base;
    }

    private static final class BlockCard extends LinearLayout {
        TextView title;
        int titleLines;
        View period;

        BlockCard(Context ctx) {
            super(ctx);
            setOrientation(VERTICAL);
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            // Restore optional content before measuring: the card may have become wider.
            if (title.getMaxLines() != titleLines) {
                title.setMaxLines(titleLines);
            }
            if (period != null) {
                period.setVisibility(VISIBLE);
            }
            if (MeasureSpec.getMode(heightSpec) != MeasureSpec.UNSPECIFIED) {
                int height = MeasureSpec.getSize(heightSpec);
                if (period != null && contentHeight(widthSpec) > height) {
                    period.setVisibility(GONE);
                }
                for (int lines = titleLines - 1; lines > 0 && contentHeight(widthSpec) > height; lines--) {
                    title.setMaxLines(lines);
                }
            }
            super.onMeasure(widthSpec, heightSpec);
        }

        private int contentHeight(int widthSpec) {
            super.onMeasure(widthSpec, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            return getMeasuredHeight();
        }
    }

    private static View buildClassBlock(
            Context ctx,
            M3eColorScheme scheme,
            GridOptions options,
            TdtuScheduleAnalytics.ShiftGridBlock block,
            int subCols,
            boolean fitCompact,
            final Callbacks callbacks
    ) {
        final TdtuM3eModels.ScheduleClassItem c = block.cls;
        boolean compact = subCols > 1 || fitCompact;
        boolean multiShift = block.endShift > block.startShift;
        boolean absent = "absent".equalsIgnoreCase(c.status);
        boolean makeup = "makeup".equalsIgnoreCase(c.status);
        boolean hasConflict = options.clashingClasses.contains(c)
                || options.examClashes.containsKey(c);
        boolean isLive = sameClass(c, options.liveClass);
        boolean isNext = !isLive && sameClass(c, options.nextClass);

        TdtuScheduleAnalytics.SubjectColorSpec color = TdtuScheduleAnalytics.resolveSubjectColor(
                c.courseCode, c.courseName, options.subjectColorOverrides);
        int bg = absent ? scheme.surfaceContainerHigh : color.bg(scheme.isDark);
        int fg = absent ? scheme.onSurfaceVariant : color.fg(scheme.isDark);
        int fgMuted = absent ? scheme.onSurfaceVariant : M3eColorScheme.withAlpha(fg, 224);

        int strokeColor = M3eColorScheme.withAlpha(fg, scheme.isDark ? 38 : 28);
        float strokeDp = 0.75f;
        if (hasConflict) {
            strokeColor = scheme.error;
            strokeDp = 1.5f;
        } else if (isLive || isNext) {
            strokeColor = scheme.primary;
            strokeDp = 2f;
        }

        BlockCard card = new BlockCard(ctx);
        card.setClickable(true);
        card.setFocusable(true);
        int hPad = dp(ctx, fitCompact ? 3 : (compact ? 5 : 7));
        int vPad = dp(ctx, fitCompact ? 3 : (compact ? 4 : 5));
        card.setPadding(hPad, vPad, hPad, vPad);

        int radiusDp = fitCompact ? COMPACT_BLOCK_RADIUS_DP : BLOCK_RADIUS_DP;
        GradientDrawable content = M3eShapes.roundedRectWithStroke(
                ctx, bg, radiusDp, strokeColor, strokeDp);
        GradientDrawable mask = M3eShapes.roundedRect(ctx, 0xFFFFFFFF, radiusDp);
        int rippleColor = M3eColorScheme.withAlpha(fg, 38);
        card.setBackground(new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask));

        // Top micro-badge row for live/next/conflict state
        if (isLive || isNext || hasConflict) {
            LinearLayout badgeRow = new LinearLayout(ctx);
            badgeRow.setOrientation(LinearLayout.HORIZONTAL);
            badgeRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams badgeRowLp = new LinearLayout.LayoutParams(MATCH, WRAP);
            badgeRowLp.bottomMargin = dp(ctx, compact ? 2 : 3);

            if (!compact) {
                if (isLive || isNext) {
                    String badgeText = TdtuM3eStrings.get(
                            isLive ? "schedule_live_badge" : "schedule_next_badge");
                    int pillBg = isLive ? scheme.primary : scheme.primaryContainer;
                    int pillFg = isLive ? scheme.onPrimary : scheme.onPrimaryContainer;
                    badgeRow.addView(createMicroPill(ctx, badgeText, pillBg, pillFg));
                } else if (hasConflict) {
                    String clashText = nonEmpty(TdtuM3eStrings.get("schedule_conflict_badge"), "!");
                    badgeRow.addView(createMicroPill(ctx, clashText, scheme.error, scheme.onError));
                }
                if (hasConflict && (isLive || isNext)) {
                    View errDot = createDot(ctx, 6, scheme.error, bg);
                    LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(ctx, 6), dp(ctx, 6));
                    dotLp.leftMargin = dp(ctx, 4);
                    badgeRow.addView(errDot, dotLp);
                }
            } else {
                int dotSize = fitCompact ? 5 : 6;
                if (hasConflict) {
                    badgeRow.addView(createDot(ctx, dotSize, scheme.error, bg),
                            new LinearLayout.LayoutParams(dp(ctx, dotSize), dp(ctx, dotSize)));
                }
                if (isLive || isNext) {
                    View stateDot = createDot(ctx, dotSize, scheme.primary, bg);
                    LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(ctx, dotSize), dp(ctx, dotSize));
                    if (hasConflict) {
                        dotLp.leftMargin = dp(ctx, 3);
                    }
                    badgeRow.addView(stateDot, dotLp);
                }
            }

            card.addView(badgeRow, badgeRowLp);
        }

        // Course title (tinted strictly from fg, never neutral gray)
        String title = !c.courseName.isEmpty() ? c.courseName : c.courseCode;
        TextView titleTv = new TextView(ctx);
        titleTv.setText(title);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, fitCompact ? 8.5f : (compact ? 9.5f : 11f));
        titleTv.setTypeface(M3eTypography.typeface(700));
        titleTv.setTextColor(fg);
        titleTv.setLineSpacing(0f, fitCompact ? 1.03f : (compact ? 1.06f : 1.12f));
        int maxTitleLines;
        if (multiShift) {
            maxTitleLines = compact ? 3 : 4;
        } else {
            maxTitleLines = 2;
        }
        card.title = titleTv;
        card.titleLines = maxTitleLines;
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        if (absent) {
            titleTv.setPaintFlags(titleTv.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        }
        card.addView(titleTv, new LinearLayout.LayoutParams(MATCH, WRAP));

        // Flexible spacer keeps metadata anchored cleanly at the bottom of spanned blocks
        View spacer = new View(ctx);
        card.addView(spacer, new LinearLayout.LayoutParams(MATCH, 0, 1f));

        // Bottom room + optional hint + makeup dot
        String roomLine = buildRoomLine(c.room, options.showRoomHints && !compact);
        if (!roomLine.isEmpty() || makeup) {
            LinearLayout metaRow = new LinearLayout(ctx);
            metaRow.setOrientation(LinearLayout.HORIZONTAL);
            metaRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams metaLp = new LinearLayout.LayoutParams(MATCH, WRAP);
            metaLp.topMargin = dp(ctx, 2);

            if (makeup) {
                int dotSize = fitCompact ? 5 : 6;
                View makeupDot = createDot(ctx, dotSize, scheme.tertiary, bg);
                LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(ctx, dotSize), dp(ctx, dotSize));
                dotLp.rightMargin = dp(ctx, 2);
                metaRow.addView(makeupDot, dotLp);
            }

            if (!roomLine.isEmpty()) {
                TextView roomTv = new TextView(ctx);
                roomTv.setText(roomLine);
                roomTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, fitCompact ? 7.8f : (compact ? 8.8f : 9.8f));
                roomTv.setTypeface(M3eTypography.typeface(600));
                roomTv.setTextColor(fgMuted);
                M3eTypography.applyTabular(roomTv);
                roomTv.setSingleLine(true);
                roomTv.setEllipsize(TextUtils.TruncateAt.END);
                metaRow.addView(roomTv, new LinearLayout.LayoutParams(0, WRAP, 1f));
            }
            card.addView(metaRow, metaLp);
        }

        // Concise exact period footnote (multi-shift: "T2-6 · 07:40" normal, "T2-6" compact/split)
        if (c.startPeriod > 0) {
            boolean showPeriodLine = multiShift || (!compact && !(isLive || isNext || hasConflict));
            if (showPeriodLine) {
                int pEnd = c.endPeriod();
                String periodPrefix = TdtuM3eStrings.isVietnamese() ? "T" : "P";
                String periodText = pEnd > c.startPeriod
                        ? periodPrefix + c.startPeriod + EN_DASH + pEnd
                        : periodPrefix + c.startPeriod;
                if (!compact && multiShift && !c.startTime.isEmpty()) {
                    periodText = periodText + " " + MIDDLE_DOT + " " + c.startTime;
                }
                TextView periodTv = new TextView(ctx);
                periodTv.setText(periodText);
                periodTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, fitCompact ? 7.5f : 8.8f);
                periodTv.setTypeface(M3eTypography.typeface(500));
                periodTv.setTextColor(fgMuted);
                M3eTypography.applyTabular(periodTv);
                periodTv.setSingleLine(true);
                periodTv.setEllipsize(TextUtils.TruncateAt.END);
                card.period = periodTv;
                card.addView(periodTv, new LinearLayout.LayoutParams(MATCH, WRAP));
            }
        }

        card.setContentDescription(buildBlockDescription(c, block.startShift, block.endShift));
        M3eMotion.attachSpringPress(card, 0.96f);
        card.setOnClickListener(v -> {
            if (callbacks != null) {
                callbacks.onBlockClick(c);
            }
        });
        return card;
    }

    static void autoScrollToDay(
            final HorizontalScrollView hsv,
            final int targetDayIdx,
            final int dayColW,
            final int dayColGap
    ) {
        if (hsv == null || targetDayIdx < 0) {
            return;
        }
        hsv.post(() -> {
            View child = hsv.getChildAt(0);
            if (child == null) {
                return;
            }
            int viewportW = hsv.getWidth();
            if (viewportW <= 0) {
                return;
            }
            int targetCenter = targetDayIdx * (dayColW + dayColGap) + dayColW / 2;
            int maxScroll = Math.max(0, child.getWidth() - viewportW);
            int scrollX = Math.max(0, Math.min(maxScroll, targetCenter - viewportW / 2));
            if (M3eMotion.areAnimationsEnabled()) {
                hsv.smoothScrollTo(scrollX, 0);
            } else {
                hsv.scrollTo(scrollX, 0);
            }
        });
    }

    static int estimateViewportAvailWidth(Context ctx, int axisW, int axisGap, boolean fullscreen) {
        return estimateViewportAvailWidth(ctx, axisW, axisGap, fullscreen, 0);
    }

    static int estimateViewportAvailWidth(
            Context ctx,
            int axisW,
            int axisGap,
            boolean fullscreen,
            int containerWidthPx
    ) {
        if (containerWidthPx > 0) {
            return Math.max(dp(ctx, 180), containerWidthPx - axisW - axisGap);
        }
        int screenW = (ctx != null && ctx.getResources() != null)
                ? ctx.getResources().getDisplayMetrics().widthPixels
                : dp(ctx, 360);
        if (!fullscreen && ctx != null && M3eComponents.shouldUseNavigationRail(ctx)) {
            screenW -= M3eComponents.dp(ctx, M3eNavigationRail.RAIL_WIDTH_DP);
        }
        int sidePad = dp(ctx, fullscreen ? 8 : 32);
        return Math.max(dp(ctx, 180), screenW - sidePad - axisW - axisGap);
    }

    static int estimateDayColWidth(
            Context ctx,
            int axisW,
            int axisGap,
            boolean fullscreen,
            float visibleDays,
            int minDp,
            int maxDp
    ) {
        return estimateDayColWidth(ctx, axisW, axisGap, fullscreen, visibleDays, minDp, maxDp, 0);
    }

    static int estimateDayColWidth(
            Context ctx,
            int axisW,
            int axisGap,
            boolean fullscreen,
            float visibleDays,
            int minDp,
            int maxDp,
            int containerWidthPx
    ) {
        int avail = estimateViewportAvailWidth(ctx, axisW, axisGap, fullscreen, containerWidthPx);
        int raw = Math.round(avail / Math.max(1f, visibleDays));
        return Math.max(dp(ctx, minDp), Math.min(dp(ctx, maxDp), raw));
    }

    static int[] computeFitColWidths(int totalAvailW, int colCount, int colGap) {
        int safeCols = Math.max(1, colCount);
        int usable = Math.max(safeCols, totalAvailW - (safeCols - 1) * colGap);
        int base = usable / safeCols;
        int rem = usable - base * safeCols;
        int[] widths = new int[safeCols];
        for (int i = 0; i < safeCols; i++) {
            widths[i] = base + (i < rem ? 1 : 0);
        }
        return widths;
    }

    static int colLeftOffset(int[] colWidths, int colIdx, int colGap) {
        int x = 0;
        int limit = Math.min(colIdx, colWidths.length);
        for (int i = 0; i < limit; i++) {
            x += colWidths[i] + colGap;
        }
        return x;
    }

    static final class FitViewportHost extends LinearLayout {
        private WidthUpdater widthUpdater;
        private int lastWidth = -1;

        FitViewportHost(Context context) {
            super(context);
        }

        void setWidthUpdater(WidthUpdater updater) {
            this.widthUpdater = updater;
            this.lastWidth = -1;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int mode = MeasureSpec.getMode(widthMeasureSpec);
            int size = MeasureSpec.getSize(widthMeasureSpec);
            if (mode != MeasureSpec.UNSPECIFIED && size > 0 && size != lastWidth && widthUpdater != null) {
                lastWidth = size;
                widthUpdater.onWidth(size);
            }
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        }
    }

    static View createMicroPill(Context ctx, String text, int bgColor, int fgColor) {
        TextView pill = new TextView(ctx);
        pill.setText(text);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 8.5f);
        pill.setTypeface(M3eTypography.typeface(800));
        pill.setTextColor(fgColor);
        pill.setSingleLine(true);
        pill.setEllipsize(TextUtils.TruncateAt.END);
        pill.setIncludeFontPadding(false);
        pill.setPadding(dp(ctx, 5), dp(ctx, 2), dp(ctx, 5), dp(ctx, 2));
        pill.setBackground(M3eShapes.pill(bgColor));
        return pill;
    }

    static View createDot(Context ctx, int sizeDp, int fillColor, int borderColor) {
        View dot = new View(ctx);
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        gd.setColor(fillColor);
        gd.setStroke(Math.max(1, dp(ctx, 1) / 2), borderColor);
        dot.setBackground(gd);
        dot.setMinimumWidth(dp(ctx, sizeDp));
        dot.setMinimumHeight(dp(ctx, sizeDp));
        return dot;
    }

    private static View addBreakSeparator(
            Context ctx,
            FrameLayout parent,
            int widthPx,
            int gapTopPx,
            int gapHeightPx,
            int color
    ) {
        DashedRuleView rule = new DashedRuleView(ctx, color);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(widthPx, Math.max(2, gapHeightPx));
        lp.topMargin = gapTopPx;
        parent.addView(rule, lp);
        return rule;
    }

    static final class DashedRuleView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float dashPx;
        private final float gapPx;

        DashedRuleView(Context ctx, int color) {
            super(ctx);
            paint.setColor(color);
            paint.setStrokeWidth(Math.max(1f, dpF(ctx, 1f)));
            paint.setStrokeCap(Paint.Cap.ROUND);
            dashPx = dpF(ctx, 4f);
            gapPx = dpF(ctx, 4f);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float pad = Math.min(dpF(getContext(), 4f), w * 0.08f);
            float y = getHeight() * 0.5f;
            float x = pad;
            float end = w - pad;
            while (x < end) {
                float next = Math.min(x + dashPx, end);
                canvas.drawLine(x, y, next, y, paint);
                x = next + gapPx;
            }
        }
    }

    static String buildRoomLine(String rawRoom, boolean appendHint) {
        String room = rawRoom != null ? rawRoom.trim() : "";
        if (!appendHint) {
            return room;
        }
        TdtuScheduleAnalytics.RoomInfo info = TdtuScheduleAnalytics.parseRoomInfo(room);
        if (info == null) {
            return room;
        }
        if (info.online) {
            if (room.isEmpty()) {
                return "Online";
            }
            String lower = TdtuTodayScheduleEngine.normalizeVietnamese(room);
            return lower.contains("online") ? room : room + " " + MIDDLE_DOT + " Online";
        }
        if (!info.building.isEmpty() && !info.floor.isEmpty()) {
            String floorPrefix = nonEmpty(
                    TdtuM3eStrings.get("floor_prefix"),
                    TdtuM3eStrings.isVietnamese() ? "T" : "F");
            String compactHint = info.building + MIDDLE_DOT + floorPrefix + info.floor;
            return room.isEmpty() ? compactHint : room + " " + MIDDLE_DOT + " " + compactHint;
        }
        return room;
    }

    private static String buildBlockDescription(
            TdtuM3eModels.ScheduleClassItem c,
            int startShift,
            int endShift
    ) {
        StringBuilder sb = new StringBuilder();
        if (!c.courseName.isEmpty()) {
            sb.append(c.courseName);
        } else {
            sb.append(c.courseCode);
        }
        String shiftLabel = TdtuScheduleAnalytics.formatShiftLabel(
                startShift, endShift, TdtuM3eStrings.isVietnamese());
        if (!shiftLabel.isEmpty()) {
            sb.append(", ").append(shiftLabel);
        }
        if (!c.room.isEmpty()) {
            sb.append(", ").append(c.room);
        }
        return sb.toString();
    }

    private static boolean sameClass(
            TdtuM3eModels.ScheduleClassItem a,
            TdtuM3eModels.ScheduleClassItem b
    ) {
        if (a == null || b == null) {
            return false;
        }
        if (a == b) {
            return true;
        }
        return a.startPeriod == b.startPeriod
                && a.periodCount == b.periodCount
                && a.courseCode.equals(b.courseCode)
                && a.dateIso.equals(b.dateIso)
                && a.room.equals(b.room)
                && a.group.equals(b.group)
                && a.subGroup.equals(b.subGroup)
                && a.status.equals(b.status);
    }

    private static int rowTop(int shift, int rowH, int breakH) {
        int s = Math.max(1, Math.min(TdtuScheduleAnalytics.SHIFT_COUNT, shift));
        int breaksBefore = 0;
        if (s > 2) {
            breaksBefore++;
        }
        if (s > 4) {
            breaksBefore++;
        }
        return (s - 1) * rowH + breaksBefore * breakH;
    }

    private static int rowBottom(int shift, int rowH, int breakH) {
        return rowTop(shift, rowH, breakH) + rowH;
    }

    static String normalizeIso(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "";
        }
        String parsed = TdtuTodayScheduleEngine.parseTdtuDate(raw);
        return parsed != null ? parsed : raw.trim();
    }

    static String formatDayMonth(String rawIso) {
        String iso = normalizeIso(rawIso);
        if (iso.length() >= 10 && iso.charAt(4) == '-' && iso.charAt(7) == '-') {
            return iso.substring(8, 10) + "/" + iso.substring(5, 7);
        }
        return "";
    }

    static String nonEmpty(String value, String fallback) {
        return (value != null && !value.trim().isEmpty()) ? value : fallback;
    }

    static float getFontScale(Context ctx) {
        if (ctx != null && ctx.getResources() != null && ctx.getResources().getConfiguration() != null) {
            return Math.max(1f, ctx.getResources().getConfiguration().fontScale);
        }
        return 1f;
    }

    static int scaledDp(Context ctx, int baseDp, float maxScale) {
        float fs = getFontScale(ctx);
        float mult = fs > 1.05f ? Math.min(maxScale, fs) : 1f;
        return Math.round(dpF(ctx, baseDp) * mult);
    }

    static int dp(Context ctx, int dp) {
        return Math.round(dpF(ctx, dp));
    }

    static float dpF(Context ctx, float dp) {
        float density = (ctx != null && ctx.getResources() != null)
                ? ctx.getResources().getDisplayMetrics().density
                : 1f;
        return dp * density;
    }
}
