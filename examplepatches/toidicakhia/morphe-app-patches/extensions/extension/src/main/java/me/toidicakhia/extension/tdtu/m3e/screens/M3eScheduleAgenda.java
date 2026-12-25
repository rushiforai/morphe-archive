package me.toidicakhia.extension.tdtu.m3e.screens;

import android.graphics.Paint;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import me.toidicakhia.extension.tdtu.TdtuTodayScheduleEngine;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuScheduleAnalytics;

/** Timetable agenda (single-day and all-week) and the 5-shift grid view. */
final class M3eScheduleAgenda {
    private final M3eScheduleScreen self;

    M3eScheduleAgenda(M3eScheduleScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Timetable Agenda View (Single-Day & All-Week)
    // -------------------------------------------------------------------------

    void renderAgendaView(LinearLayout target, M3eScheduleScreen.WeekContext wc, boolean stagger) {
        boolean vi = TdtuM3eStrings.isVietnamese();
        int nowMin = TdtuM3eModels.currentMinutesOfDayVietnam();
        List<View> staggerTargets = stagger ? new ArrayList<View>(M3eScheduleScreen.STAGGER_CAP) : null;

        if (self.agendaAllWeek) {
            if (wc.rawWeekClasses.isEmpty()) {
                target.addView(self.uiHelpers.buildEmptyCard(TdtuM3eStrings.get("schedule_empty_week")), M3eComponents.matchWrap());
                return;
            }
            if (wc.filteredWeekClasses.isEmpty()) {
                target.addView(self.uiHelpers.buildEmptyCard(TdtuM3eStrings.get("schedule_filter_empty")), M3eComponents.matchWrap());
                return;
            }

            boolean firstSection = true;
            for (int i = 0; i < 7; i++) {
                int thu = 2 + i;
                String dayIso = TdtuM3eModels.addDaysToIsoDate(wc.weekStartIso, i);
                List<TdtuM3eModels.ScheduleClassItem> dayItems = wc.filteredWeekMap.get(thu);
                if (dayItems == null || dayItems.isEmpty()) {
                    continue;
                }
                if (!firstSection) {
                    target.addView(M3eComponents.spacer(self.ctx, 16));
                }
                firstSection = false;
                boolean isToday = dayIso != null && dayIso.equals(wc.todayIso);
                renderAgendaDaySection(target, dayIso, thu, dayItems, isToday, nowMin, wc, vi, staggerTargets);
            }
            if (staggerTargets != null && !staggerTargets.isEmpty()) {
                M3eMotion.staggerEntrance(staggerTargets, 0L, M3eScheduleScreen.STAGGER_STEP_MS);
            }
            return;
        }

        int thu = TdtuTodayScheduleEngine.isoDateToTdtuThu(self.selectedDateIso);
        List<TdtuM3eModels.ScheduleClassItem> rawDay = TdtuM3eModels.expandClassesForDate(self.bundle, self.selectedDateIso);
        List<TdtuM3eModels.ScheduleClassItem> filteredDay = new ArrayList<>();
        if (thu >= 2 && thu <= 8 && wc.weekStartIso != null) {
            String expectedIso = TdtuM3eModels.addDaysToIsoDate(wc.weekStartIso, thu - 2);
            if (self.selectedDateIso != null && self.selectedDateIso.equals(expectedIso)) {
                List<TdtuM3eModels.ScheduleClassItem> cached = wc.filteredWeekMap.get(thu);
                if (cached != null) {
                    filteredDay.addAll(cached);
                }
            } else {
                for (TdtuM3eModels.ScheduleClassItem c : rawDay) {
                    if (self.passesClassFilters(c, wc.clashingClasses, wc.examClashByClass)) {
                        filteredDay.add(c);
                    }
                }
            }
        } else {
            for (TdtuM3eModels.ScheduleClassItem c : rawDay) {
                if (self.passesClassFilters(c, wc.clashingClasses, wc.examClashByClass)) {
                    filteredDay.add(c);
                }
            }
        }

        boolean isToday = self.selectedDateIso != null && self.selectedDateIso.equals(wc.todayIso);
        addAgendaDayHeader(target, self.selectedDateIso, thu, filteredDay.size(), isToday);

        if (rawDay.isEmpty()) {
            target.addView(self.uiHelpers.buildEmptyCard(TdtuM3eStrings.get("schedule_empty_day")), M3eComponents.matchWrap());
            return;
        }
        if (filteredDay.isEmpty()) {
            target.addView(self.uiHelpers.buildEmptyCard(TdtuM3eStrings.get("schedule_filter_empty")), M3eComponents.matchWrap());
            return;
        }

        TdtuM3eModels.ActiveClassState activeState = isToday
                ? TdtuM3eModels.findCurrentOrNextClass(rawDay, nowMin)
                : null;
        M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(self.ctx, self.scheme);
        for (final TdtuM3eModels.ScheduleClassItem c : filteredDay) {
            boolean isLive = activeState != null && self.uiHelpers.isSameScheduleSlot(activeState.current, c);
            boolean isNext = activeState != null && !isLive && self.uiHelpers.isSameScheduleSlot(activeState.next, c);
            float liveProgress = isLive ? activeState.progress : 0f;
            boolean clashing = wc.clashingClasses.contains(c);
            TdtuScheduleAnalytics.ExamClassClash exClash = wc.examClashByClass.get(c);
            View row = buildAgendaCardRow(c, isLive, isNext, liveProgress, clashing, exClash, vi);
            list.addRow(row, v -> self.detailSheets.showClassDetailSheet(c, clashing, exClash, self.selectedDateIso));
            collectStaggerChild(list, staggerTargets);
        }
        target.addView(list, M3eComponents.matchWrap());
        if (staggerTargets != null && !staggerTargets.isEmpty()) {
            M3eMotion.staggerEntrance(staggerTargets, 0L, M3eScheduleScreen.STAGGER_STEP_MS);
        }
    }

    private void renderAgendaDaySection(
            LinearLayout target,
            String dayIso,
            int thu,
            List<TdtuM3eModels.ScheduleClassItem> dayItems,
            boolean isToday,
            int nowMin,
            M3eScheduleScreen.WeekContext wc,
            boolean vi,
            List<View> staggerTargets
    ) {
        addAgendaDayHeader(target, dayIso, thu, dayItems.size(), isToday);
        List<TdtuM3eModels.ScheduleClassItem> rawDay = wc.rawWeekMap.get(thu);
        TdtuM3eModels.ActiveClassState activeState = isToday
                ? TdtuM3eModels.findCurrentOrNextClass(rawDay != null ? rawDay : dayItems, nowMin)
                : null;

        M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(self.ctx, self.scheme);
        for (final TdtuM3eModels.ScheduleClassItem c : dayItems) {
            boolean isLive = activeState != null && self.uiHelpers.isSameScheduleSlot(activeState.current, c);
            boolean isNext = activeState != null && !isLive && self.uiHelpers.isSameScheduleSlot(activeState.next, c);
            float liveProgress = isLive ? activeState.progress : 0f;
            boolean clashing = wc.clashingClasses.contains(c);
            TdtuScheduleAnalytics.ExamClassClash exClash = wc.examClashByClass.get(c);
            View row = buildAgendaCardRow(c, isLive, isNext, liveProgress, clashing, exClash, vi);
            list.addRow(row, v -> self.detailSheets.showClassDetailSheet(c, clashing, exClash, dayIso));
            collectStaggerChild(list, staggerTargets);
        }
        target.addView(list, M3eComponents.matchWrap());
    }

    void addAgendaDayHeader(LinearLayout target, String dayIso, int thu, int count, boolean isToday) {
        LinearLayout header = M3eComponents.hRow(self.ctx);
        header.setGravity(Gravity.CENTER_VERTICAL);

        String dmy = TdtuM3eModels.isoToDmy(dayIso);
        String label = (thu >= 2 ? TdtuM3eStrings.dayFull(thu) + " \u00B7 " : "") + dmy;
        TextView dayTv = M3eTypography.tabularText(self.ctx, label, M3eTypography.Role.TITLE_MEDIUM, self.scheme.onSurface);
        dayTv.setSingleLine(true);
        dayTv.setEllipsize(TextUtils.TruncateAt.END);
        header.addView(dayTv, new LinearLayout.LayoutParams(0, M3eScheduleScreen.WRAP, 1f));

        if (isToday) {
            View tPill = self.uiHelpers.buildSmallPill(null, TdtuM3eStrings.get("today"),
                    self.scheme.primaryContainer, self.scheme.onPrimaryContainer, false);
            header.addView(tPill, M3eComponents.marginLp(
                    M3eScheduleScreen.WRAP, M3eScheduleScreen.WRAP, M3eComponents.dp(self.ctx, 8), 0, count > 0 ? M3eComponents.dp(self.ctx, 6) : 0, 0));
        }

        if (count > 0) {
            TextView badge = M3eTypography.tabularText(
                    self.ctx, String.valueOf(count), M3eTypography.Role.LABEL_MEDIUM, self.scheme.onSecondaryContainer);
            badge.setPadding(
                    M3eComponents.dp(self.ctx, 10), M3eComponents.dp(self.ctx, 3),
                    M3eComponents.dp(self.ctx, 10), M3eComponents.dp(self.ctx, 3));
            badge.setBackground(M3eShapes.pill(self.scheme.secondaryContainer));
            header.addView(badge, M3eComponents.marginLp(
                    M3eScheduleScreen.WRAP, M3eScheduleScreen.WRAP, isToday ? 0 : M3eComponents.dp(self.ctx, 8), 0, 0, 0));
        }

        target.addView(header, M3eComponents.marginLp(
                M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, M3eComponents.dp(self.ctx, 4), 0, M3eComponents.dp(self.ctx, 4), M3eComponents.dp(self.ctx, 10)));
    }

    void addPlainSectionHeader(LinearLayout target, String label, int count) {
        LinearLayout header = M3eComponents.hRow(self.ctx);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleTv = M3eTypography.text(self.ctx, label, M3eTypography.Role.TITLE_MEDIUM, self.scheme.onSurface);
        header.addView(titleTv, new LinearLayout.LayoutParams(0, M3eScheduleScreen.WRAP, 1f));

        if (count > 0) {
            TextView badge = M3eTypography.tabularText(
                    self.ctx, String.valueOf(count), M3eTypography.Role.LABEL_MEDIUM, self.scheme.onSecondaryContainer);
            badge.setPadding(
                    M3eComponents.dp(self.ctx, 10), M3eComponents.dp(self.ctx, 3),
                    M3eComponents.dp(self.ctx, 10), M3eComponents.dp(self.ctx, 3));
            badge.setBackground(M3eShapes.pill(self.scheme.secondaryContainer));
            header.addView(badge, M3eComponents.wrapWrap());
        }

        target.addView(header, M3eComponents.marginLp(
                M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, M3eComponents.dp(self.ctx, 4), 0, M3eComponents.dp(self.ctx, 4), M3eComponents.dp(self.ctx, 10)));
    }

    static void collectStaggerChild(LinearLayout list, List<View> staggerTargets) {
        if (staggerTargets == null || staggerTargets.size() >= M3eScheduleScreen.STAGGER_CAP) {
            return;
        }
        int idx = list.getChildCount() - 1;
        if (idx >= 0) {
            staggerTargets.add(list.getChildAt(idx));
        }
    }

    private View buildAgendaCardRow(
            TdtuM3eModels.ScheduleClassItem c,
            boolean isLive,
            boolean isNext,
            float liveProgress,
            boolean isClashing,
            TdtuScheduleAnalytics.ExamClassClash examClash,
            boolean vi
    ) {
        boolean isAbsent = "absent".equalsIgnoreCase(c.status);
        TdtuScheduleAnalytics.SubjectColorSpec colorSpec =
                TdtuScheduleAnalytics.resolveSubjectColor(c.courseCode, c.courseName, self.subjectColorOverrides);

        LinearLayout row = M3eComponents.hRow(self.ctx);
        row.setGravity(Gravity.TOP);
        row.setPadding(
                M3eComponents.dp(self.ctx, 16), M3eComponents.dp(self.ctx, 14),
                M3eComponents.dp(self.ctx, 16), M3eComponents.dp(self.ctx, 14));

        View dot = new View(self.ctx);
        int dotPx = M3eComponents.dp(self.ctx, 10);
        dot.setBackground(M3eShapes.pill(isAbsent
                ? M3eColorScheme.withAlpha(colorSpec.dotArgb, 130)
                : colorSpec.dotArgb));
        row.addView(dot, M3eComponents.marginLp(
                dotPx, dotPx, 0, M3eComponents.dp(self.ctx, 7), M3eComponents.dp(self.ctx, 12), 0));

        LinearLayout infoCol = M3eComponents.col(self.ctx);

        M3eScheduleUi.FlowRowLayout metaFlow = new M3eScheduleUi.FlowRowLayout(self.ctx, M3eComponents.dp(self.ctx, 8), M3eComponents.dp(self.ctx, 4));
        int[] shiftRange = TdtuScheduleAnalytics.shiftRangeForClass(c);
        if (shiftRange != null) {
            String shiftLbl = TdtuScheduleAnalytics.formatShiftLabel(shiftRange[0], shiftRange[1], vi);
            int sBg = isAbsent ? self.scheme.surfaceContainerHighest : colorSpec.bg(self.scheme.isDark);
            int sFg = isAbsent ? self.scheme.onSurfaceVariant : colorSpec.fg(self.scheme.isDark);
            metaFlow.addView(self.uiHelpers.buildSmallPill(null, shiftLbl, sBg, sFg, true));
        }

        String timeRange = (!c.startTime.isEmpty() ? c.startTime : "--:--")
                + (!c.endTime.isEmpty() ? "\u2013" + c.endTime : "");
        TextView timeTv = M3eTypography.tabularText(
                self.ctx, timeRange, M3eTypography.Role.LABEL_LARGE,
                isAbsent ? self.scheme.onSurfaceVariant : self.scheme.onSurface);
        metaFlow.addView(timeTv);

        if (c.startPeriod > 0) {
            String pLabel = c.periodCount > 1
                    ? TdtuM3eStrings.format("today_period_range", c.startPeriod, c.endPeriod())
                    : TdtuM3eStrings.format("today_period_single", c.startPeriod);
            TextView pTv = M3eTypography.tabularText(
                    self.ctx, pLabel, M3eTypography.Role.LABEL_SMALL, self.scheme.onSurfaceVariant);
            metaFlow.addView(pTv);
        }

        if (isLive) {
            metaFlow.addView(self.uiHelpers.buildSmallPill(null, TdtuM3eStrings.get("schedule_live_badge"),
                    self.scheme.primary, self.scheme.onPrimary, false));
        } else if (isNext) {
            metaFlow.addView(self.uiHelpers.buildSmallPill(null, TdtuM3eStrings.get("schedule_next_badge"),
                    self.scheme.tertiaryContainer, self.scheme.onTertiaryContainer, false));
        }
        infoCol.addView(metaFlow, M3eComponents.matchWrap());

        if (isLive) {
            M3eComponents.WavyProgressView wave = new M3eComponents.WavyProgressView(
                    self.ctx, M3eComponents.WavyProgressView.Mode.LINEAR);
            wave.setIndeterminate(false);
            wave.setProgress(liveProgress);
            wave.setThicknessDp(2.5f);
            wave.setAmplitudeDp(1.5f);
            wave.setWavelengthDp(20f);
            wave.setIndicatorColor(self.scheme.primary);
            wave.setTrackColor(M3eColorScheme.withAlpha(self.scheme.primary, 40));
            infoCol.addView(wave, M3eComponents.marginLp(
                    M3eScheduleScreen.MATCH, M3eComponents.dp(self.ctx, 6), 0, M3eComponents.dp(self.ctx, 8), 0, 0));
        }

        TextView nameTv = M3eTypography.text(
                self.ctx,
                !c.courseName.isEmpty() ? c.courseName : c.courseCode,
                M3eTypography.Role.TITLE_SMALL,
                isAbsent ? self.scheme.onSurfaceVariant : self.scheme.onSurface
        );
        nameTv.setMaxLines(2);
        nameTv.setEllipsize(TextUtils.TruncateAt.END);
        if (isAbsent) {
            nameTv.setPaintFlags(nameTv.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        }
        infoCol.addView(nameTv, M3eComponents.marginLp(M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, 0, M3eComponents.dp(self.ctx, 7), 0, 0));

        M3eScheduleUi.FlowRowLayout pills = new M3eScheduleUi.FlowRowLayout(self.ctx, M3eComponents.dp(self.ctx, 6), M3eComponents.dp(self.ctx, 6));
        if (!c.room.isEmpty()) {
            pills.addView(self.uiHelpers.buildSmallPill(M3eIcons.Icon.ROOM, c.room,
                    self.scheme.secondaryContainer, self.scheme.onSecondaryContainer, true));
            if (self.showRoomHints) {
                TdtuScheduleAnalytics.RoomInfo rInfo = TdtuScheduleAnalytics.parseRoomInfo(c.room);
                if (rInfo != null) {
                    String hint = rInfo.online ? TdtuM3eStrings.get("schedule_detail_online") : rInfo.label(vi);
                    pills.addView(self.uiHelpers.buildSmallPill(null, hint,
                            self.scheme.surfaceContainerHigh, self.scheme.onSurfaceVariant, false));
                }
            }
        }
        if (!c.group.isEmpty() || !c.subGroup.isEmpty()) {
            String grp = !c.group.isEmpty()
                    ? TdtuM3eStrings.format("schedule_group_label", c.group)
                    : "";
            if (!c.subGroup.isEmpty()) {
                String lab = (vi ? "T\u1ED5 " : "Lab ") + c.subGroup;
                grp = grp.isEmpty() ? lab : (grp + " \u00B7 " + lab);
            }
            pills.addView(self.uiHelpers.buildSmallPill(null, grp,
                    self.scheme.surfaceContainerHigh, self.scheme.onSurfaceVariant, true));
        }
        if ("makeup".equalsIgnoreCase(c.status)) {
            pills.addView(self.uiHelpers.buildSmallPill(null, TdtuM3eStrings.get("schedule_status_makeup"),
                    self.scheme.tertiaryContainer, self.scheme.onTertiaryContainer, false));
        } else if (isAbsent) {
            pills.addView(self.uiHelpers.buildSmallPill(null, TdtuM3eStrings.get("schedule_status_absent"),
                    self.scheme.errorContainer, self.scheme.onErrorContainer, false));
        }
        if (isClashing) {
            pills.addView(self.uiHelpers.buildSmallPill(M3eIcons.Icon.ERROR, TdtuM3eStrings.get("schedule_conflict_badge"),
                    self.scheme.error, self.scheme.onError, false));
        }
        if (examClash != null) {
            String exName = !examClash.exam.courseName.isEmpty()
                    ? examClash.exam.courseName
                    : examClash.exam.courseCode;
            pills.addView(self.uiHelpers.buildSmallPill(M3eIcons.Icon.EXAM,
                    TdtuM3eStrings.format("schedule_exam_clash_badge", exName, examClash.fromHm, examClash.toHm),
                    self.scheme.errorContainer, self.scheme.onErrorContainer, true));
        }
        if (pills.getChildCount() > 0) {
            infoCol.addView(pills, M3eComponents.marginLp(M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, 0, M3eComponents.dp(self.ctx, 8), 0, 0));
        }

        if (!c.courseCode.isEmpty()) {
            TextView codeTv = M3eTypography.tabularText(
                    self.ctx, c.courseCode, M3eTypography.Role.BODY_SMALL, self.scheme.onSurfaceVariant);
            infoCol.addView(codeTv, M3eComponents.marginLp(M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, 0, M3eComponents.dp(self.ctx, 6), 0, 0));
        }

        row.addView(infoCol, new LinearLayout.LayoutParams(0, M3eScheduleScreen.WRAP, 1f));
        return row;
    }

    // -------------------------------------------------------------------------
    // 5-Shift x 7-Day Grid View (delegates to M3eScheduleGridRenderer)
    // -------------------------------------------------------------------------

    void renderShiftGridView(
            LinearLayout target,
            final M3eScheduleScreen.WeekContext wc,
            boolean fullscreen,
            boolean fitToViewport
    ) {
        if (wc.rawWeekClasses.isEmpty()) {
            target.addView(self.uiHelpers.buildEmptyCard(TdtuM3eStrings.get("schedule_empty_week")), M3eComponents.matchWrap());
            return;
        }
        if (wc.filteredWeekClasses.isEmpty()) {
            target.addView(self.uiHelpers.buildEmptyCard(TdtuM3eStrings.get("schedule_filter_empty")), M3eComponents.matchWrap());
            return;
        }

        TdtuScheduleAnalytics.ShiftGridLayout layout =
                TdtuScheduleAnalytics.computeShiftGridLayout(wc.filteredWeekMap, wc.weekStartIso);

        TdtuM3eModels.ScheduleClassItem liveClass = null;
        TdtuM3eModels.ScheduleClassItem nextClass = null;
        if (layout.dayIsos.contains(wc.todayIso)) {
            int todayThu = TdtuTodayScheduleEngine.isoDateToTdtuThu(wc.todayIso);
            List<TdtuM3eModels.ScheduleClassItem> todayFiltered = wc.filteredWeekMap.get(todayThu);
            if (todayFiltered != null && !todayFiltered.isEmpty()) {
                TdtuM3eModels.ActiveClassState activeState = TdtuM3eModels.findCurrentOrNextClass(
                        todayFiltered, TdtuM3eModels.currentMinutesOfDayVietnam());
                liveClass = activeState.current;
                nextClass = activeState.next;
            }
        }

        M3eScheduleGridRenderer.GridOptions options = new M3eScheduleGridRenderer.GridOptions(
                layout,
                wc.todayIso,
                self.selectedDateIso,
                self.subjectColorOverrides,
                wc.clashingClasses,
                wc.examClashByClass,
                liveClass,
                nextClass,
                self.showRoomHints,
                fullscreen,
                fitToViewport
        );

        int containerW = fullscreen
                ? (self.fullscreenOverlay != null && self.fullscreenOverlay.getWidth() > 0
                        ? self.fullscreenOverlay.getWidth() - self.fullscreenOverlay.getPaddingLeft() - self.fullscreenOverlay.getPaddingRight()
                        : 0)
                : (self.bodyCol != null ? self.bodyCol.getWidth() : 0);

        View gridView = M3eScheduleGridRenderer.buildWeekShiftGrid(
                self.ctx,
                self.scheme,
                options,
                containerW,
                new M3eScheduleGridRenderer.Callbacks() {
                    @Override
                    public void onDayHeaderClick(String dateIso) {
                        if (dateIso != null && !dateIso.isEmpty()) {
                            self.selectedDateIso = dateIso;
                        }
                        self.loader.renderBodyPreservingScroll();
                    }

                    @Override
                    public void onBlockClick(TdtuM3eModels.ScheduleClassItem item) {
                        if (item == null) {
                            return;
                        }
                        self.detailSheets.showClassDetailSheet(
                                item,
                                wc.clashingClasses.contains(item),
                                wc.examClashByClass.get(item),
                                item.dateIso
                        );
                    }
                }
        );

        target.addView(gridView, M3eComponents.matchWrap());
    }
}
