package me.toidicakhia.extension.tdtu.m3e.screens;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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

/** Exam section: term picker, week strip, context bar and agenda/grid. */
final class M3eScheduleExams {
    private final M3eScheduleScreen self;

    M3eScheduleExams(M3eScheduleScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Mirrored Exam Section (Term + Clamped Week Strip + Context Bar + Agenda/Grid)
    // -------------------------------------------------------------------------

    void renderExamsSection(int animMode) {
        boolean land = M3eComponents.isCompactLandscape(self.ctx);
        self.loader.ensureTimetableForExams();
        renderExamTermRow();
        if (!land) {
            self.bodyCol.addView(M3eComponents.spacer(self.ctx, 10));
        }

        String todayIso = TdtuTodayScheduleEngine.todayIsoDateVietnam();
        recomputeExamWeekBounds();
        String weekMondayIso = self.examWeekMondayIso != null && !self.examWeekMondayIso.isEmpty()
                ? self.examWeekMondayIso
                : M3eScheduleUi.mondayOfIso(todayIso);
        M3eScheduleScreen.ExamContext ec = self.buildExamContext(todayIso, weekMondayIso);

        if (!(land && self.viewMode == M3eScheduleScreen.VIEW_MODE_GRID)) {
            renderExamWeekStrip(ec);
        }
        boolean barHasJump = renderExamsContextActionBar(ec);

        if (!land && self.showingCachedExams) {
            self.uiHelpers.addCachedHintLine(self.bodyCol, self.examsStaleError,
                    !self.examsStaleError.isEmpty() ? v -> self.loader.loadExams(true) : null);
        }

        self.weekBodySlot = M3eComponents.col(self.ctx);
        self.bodyCol.addView(self.weekBodySlot, M3eComponents.marginLp(
                M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, 0, M3eComponents.dp(self.ctx, land ? 2 : 12), 0, 0));
        if (land && self.showingCachedExams) {
            self.uiHelpers.addCachedHintLine(self.bodyCol, self.examsStaleError,
                    !self.examsStaleError.isEmpty() ? v -> self.loader.loadExams(true) : null);
        }

        if (self.loadingExams && self.exams.isEmpty()) {
            self.weekBodySlot.addView(self.uiHelpers.buildLoadingCard(), M3eComponents.matchWrap());
            return;
        }
        if (self.examsError != null && self.exams.isEmpty()) {
            self.weekBodySlot.addView(self.uiHelpers.buildErrorCard(self.examsError, v -> self.loader.loadExams(true)), M3eComponents.matchWrap());
            return;
        }
        if (self.exams.isEmpty()) {
            self.weekBodySlot.addView(self.uiHelpers.buildEmptyCard(TdtuM3eStrings.get("exams_empty")), M3eComponents.matchWrap());
            return;
        }

        if (ec.presentKinds.size() > 1) {
            HorizontalScrollView kindHsv = new HorizontalScrollView(self.ctx);
            kindHsv.setHorizontalScrollBarEnabled(false);
            LinearLayout kindRow = M3eComponents.hRow(self.ctx);
            kindRow.setGravity(Gravity.CENTER_VERTICAL);
            addExamKindChip(kindRow, M3eScheduleScreen.EXAM_FILTER_ALL, TdtuM3eStrings.get("exams_filter_all"));
            if (ec.presentKinds.contains("midterm")) {
                addExamKindChip(kindRow, "midterm", TdtuM3eStrings.get("exams_filter_midterm"));
            }
            if (ec.presentKinds.contains("final")) {
                addExamKindChip(kindRow, "final", TdtuM3eStrings.get("exams_filter_final"));
            }
            if (ec.presentKinds.contains("second-final")) {
                addExamKindChip(kindRow, "second-final", TdtuM3eStrings.get("exams_filter_second_final"));
            }
            kindHsv.addView(kindRow, new ViewGroup.LayoutParams(M3eScheduleScreen.WRAP, M3eScheduleScreen.WRAP));
            self.weekBodySlot.addView(kindHsv, M3eComponents.marginLp(
                    M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, 0, 0, 0, M3eComponents.dp(self.ctx, 10)));
        }

        if (self.viewMode == M3eScheduleScreen.VIEW_MODE_AGENDA) {
            boolean stagger = (animMode == M3eScheduleScreen.ANIM_STAGGER_AGENDA || animMode == M3eScheduleScreen.ANIM_SECTION_SWITCH);
            renderExamAgendaView(self.weekBodySlot, ec, stagger, barHasJump);
        } else {
            renderExamGridView(self.weekBodySlot, ec, false, self.gridFitToViewport, barHasJump);
        }
    }

    private void renderExamTermRow() {
        int upcoming = 0;
        String today = TdtuTodayScheduleEngine.todayIsoDateVietnam();
        int now = TdtuM3eModels.currentMinutesOfDayVietnam();
        for (TdtuM3eModels.ExamItem e : self.exams) {
            if (e != null && e.dateIso.compareTo(today) >= 0
                    && (!e.dateIso.equals(today) || !M3eExamGridRenderer.isPastExamToday(e, now))) {
                upcoming++;
            }
        }
        View countPill = null;
        if (upcoming > 0) {
            TextView tv = M3eTypography.tabularText(
                    self.ctx, TdtuM3eStrings.format("exams_upcoming_count", upcoming),
                    M3eTypography.Role.LABEL_MEDIUM, self.scheme.onTertiaryContainer);
            tv.setPadding(
                    M3eComponents.dp(self.ctx, 12), M3eComponents.dp(self.ctx, 7),
                    M3eComponents.dp(self.ctx, 12), M3eComponents.dp(self.ctx, 7));
            tv.setBackground(M3eShapes.pill(self.scheme.tertiaryContainer));
            countPill = tv;
        }
        self.timetable.renderTermRow(
                self.examTerms,
                self.activeExamTerm,
                self.manualExamTermOverride,
                "exams_term_picker",
                M3eIcons.Icon.EXAM,
                self.loader.resolveAutoExamTerm(self.examTerms),
                countPill,
                true
        );
    }

    private void renderExamWeekStrip(M3eScheduleScreen.ExamContext ec) {
        boolean canPrev = self.examMinWeekMondayIso != null && ec.weekMondayIso != null
                && ec.weekMondayIso.compareTo(self.examMinWeekMondayIso) > 0;
        boolean canNext = self.examMaxWeekMondayIso != null && ec.weekMondayIso != null
                && ec.weekMondayIso.compareTo(self.examMaxWeekMondayIso) < 0;

        String weekTitle = M3eScheduleUi.formatConciseWeekRange(ec.weekMondayIso);
        // Deselect individual day pills whenever examAgendaScope != EXAM_SCOPE_DAY in Agenda mode.
        boolean allowDaySelection = (self.viewMode == M3eScheduleScreen.VIEW_MODE_GRID) || (self.examAgendaScope == M3eScheduleScreen.EXAM_SCOPE_DAY);

        LinearLayout card = self.weekStrip.buildWeekStripCard(
                weekTitle,
                canPrev,
                canNext,
                v -> shiftExamWeek(-1),
                v -> shiftExamWeek(1),
                ec.weekMondayIso,
                ec.todayIso,
                self.selectedExamDateIso,
                allowDaySelection,
                dayIso -> {
                    List<TdtuM3eModels.ExamItem> dayList = ec.filteredByDate.get(dayIso);
                    return dayList != null ? Math.min(3, dayList.size()) : 0;
                },
                dayIso -> {
                    self.widgetExamDateIso = null;
                    if (self.viewMode == M3eScheduleScreen.VIEW_MODE_GRID) {
                        self.selectedExamDateIso = dayIso;
                        self.loader.renderBodyPreservingScroll();
                    } else {
                        if (self.examAgendaScope == M3eScheduleScreen.EXAM_SCOPE_DAY && dayIso.equals(self.selectedExamDateIso)) {
                            self.examAgendaScope = M3eScheduleScreen.EXAM_SCOPE_WEEK;
                            self.lastSelectedDayAnimKey = "";
                        } else {
                            self.selectedExamDateIso = dayIso;
                            self.examAgendaScope = M3eScheduleScreen.EXAM_SCOPE_DAY;
                        }
                        self.renderBody(M3eScheduleScreen.ANIM_STAGGER_AGENDA);
                    }
                }
        );
        self.bodyCol.addView(card, M3eComponents.matchWrap());
    }

    private boolean renderExamsContextActionBar(M3eScheduleScreen.ExamContext ec) {
        boolean land = M3eComponents.isCompactLandscape(self.ctx);
        LinearLayout bar = M3eComponents.hRow(self.ctx);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setMinimumHeight(M3eComponents.dp(self.ctx, 48));

        String anchorMonday = resolveExamAnchorMonday(ec.todayIso);
        String todayMonday = M3eScheduleUi.mondayOfIso(ec.todayIso);
        boolean anchorIsTodayWeek = todayMonday != null && todayMonday.equals(anchorMonday);
        boolean onAnchorWeek = anchorMonday != null && anchorMonday.equals(ec.weekMondayIso);
        boolean showJump = !self.exams.isEmpty() && (!onAnchorWeek
                || (self.viewMode == M3eScheduleScreen.VIEW_MODE_AGENDA && self.examAgendaScope == M3eScheduleScreen.EXAM_SCOPE_DAY
                    && anchorIsTodayWeek && !ec.todayIso.equals(self.selectedExamDateIso)));
        String jumpLabel = anchorIsTodayWeek
                ? TdtuM3eStrings.get("today")
                : TdtuM3eStrings.get("exams_jump_short");

        if (self.viewMode == M3eScheduleScreen.VIEW_MODE_AGENDA) {
            boolean stack = !land && (showJump || self.header.isNarrowPortrait());
            LinearLayout scopeGroup = self.weekStrip.buildM3eConnectedGroup();
            self.weekStrip.addM3eConnectedSegment(
                    scopeGroup,
                    TdtuM3eStrings.get("schedule_scope_day"),
                    null,
                    self.examAgendaScope == M3eScheduleScreen.EXAM_SCOPE_DAY,
                    self.examAgendaScope == M3eScheduleScreen.EXAM_SCOPE_DAY ? self.scheme.primaryContainer : self.scheme.surfaceContainerHigh,
                    self.examAgendaScope == M3eScheduleScreen.EXAM_SCOPE_DAY ? self.scheme.onPrimaryContainer : self.scheme.onSurfaceVariant,
                    1f,
                    4,
                    0,
                    3,
                    v -> {
                        if (self.examAgendaScope != M3eScheduleScreen.EXAM_SCOPE_DAY) {
                            self.examAgendaScope = M3eScheduleScreen.EXAM_SCOPE_DAY;
                            if (self.selectedExamDateIso == null || self.selectedExamDateIso.isEmpty()) {
                                self.selectedExamDateIso = pickDefaultDateInExamWeek(ec.weekMondayIso, ec.todayIso);
                            }
                            self.renderBody(M3eScheduleScreen.ANIM_STAGGER_AGENDA);
                        }
                    }
            );
            self.weekStrip.addM3eConnectedSegment(
                    scopeGroup,
                    TdtuM3eStrings.get("schedule_view_week"),
                    null,
                    self.examAgendaScope == M3eScheduleScreen.EXAM_SCOPE_WEEK,
                    self.examAgendaScope == M3eScheduleScreen.EXAM_SCOPE_WEEK ? self.scheme.primaryContainer : self.scheme.surfaceContainerHigh,
                    self.examAgendaScope == M3eScheduleScreen.EXAM_SCOPE_WEEK ? self.scheme.onPrimaryContainer : self.scheme.onSurfaceVariant,
                    1f,
                    4,
                    1,
                    3,
                    v -> {
                        if (self.examAgendaScope != M3eScheduleScreen.EXAM_SCOPE_WEEK) {
                            self.examAgendaScope = M3eScheduleScreen.EXAM_SCOPE_WEEK;
                            self.lastSelectedDayAnimKey = "";
                            self.renderBody(M3eScheduleScreen.ANIM_STAGGER_AGENDA);
                        }
                    }
            );
            self.weekStrip.addM3eConnectedSegment(
                    scopeGroup,
                    TdtuM3eStrings.get("exams_all_term"),
                    null,
                    self.examAgendaScope == M3eScheduleScreen.EXAM_SCOPE_ALL,
                    self.examAgendaScope == M3eScheduleScreen.EXAM_SCOPE_ALL ? self.scheme.primaryContainer : self.scheme.surfaceContainerHigh,
                    self.examAgendaScope == M3eScheduleScreen.EXAM_SCOPE_ALL ? self.scheme.onPrimaryContainer : self.scheme.onSurfaceVariant,
                    1.15f,
                    4,
                    2,
                    3,
                    v -> {
                        if (self.examAgendaScope != M3eScheduleScreen.EXAM_SCOPE_ALL) {
                            self.examAgendaScope = M3eScheduleScreen.EXAM_SCOPE_ALL;
                            self.lastSelectedDayAnimKey = "";
                            self.renderBody(M3eScheduleScreen.ANIM_STAGGER_AGENDA);
                        }
                    }
            );
            if (stack) {
                self.bodyCol.addView(scopeGroup, M3eComponents.matchWrap());
                bar.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
            } else {
                bar.addView(scopeGroup, new LinearLayout.LayoutParams(0, M3eScheduleScreen.WRAP, 1f));
            }

            if (showJump) {
                FrameLayout jumpBtn = self.uiHelpers.buildTouchPill(
                        jumpLabel,
                        null,
                        self.scheme.primaryContainer,
                        self.scheme.onPrimaryContainer,
                        Color.TRANSPARENT,
                        8,
                        v -> jumpToExamAnchor(ec.todayIso)
                );
                LinearLayout.LayoutParams jumpLp = new LinearLayout.LayoutParams(M3eScheduleScreen.WRAP, M3eScheduleScreen.WRAP);
                jumpLp.leftMargin = M3eComponents.dp(self.ctx, 6);
                bar.addView(jumpBtn, jumpLp);
                if (!self.lastExamJumpShown) {
                    jumpBtn.setVisibility(View.INVISIBLE);
                    M3eMotion.animateReveal(jumpBtn, true, -6f, null);
                }
            }
            self.lastExamJumpShown = showJump;
            if (!land) {
                self.header.attachViewToggleTo(bar, M3eComponents.dp(self.ctx, 6));
            }
        } else {
            if (land) {
                boolean canPrev = self.examMinWeekMondayIso != null && ec.weekMondayIso != null
                        && ec.weekMondayIso.compareTo(self.examMinWeekMondayIso) > 0;
                boolean canNext = self.examMaxWeekMondayIso != null && ec.weekMondayIso != null
                        && ec.weekMondayIso.compareTo(self.examMaxWeekMondayIso) < 0;
                LinearLayout navGroup = self.weekStrip.buildInlineWeekNavGroup(
                        ec.weekMondayIso, canPrev, canNext, v -> shiftExamWeek(-1), v -> shiftExamWeek(1));
                LinearLayout.LayoutParams navLp = M3eComponents.wrapWrap();
                navLp.rightMargin = M3eComponents.dp(self.ctx, 8);
                bar.addView(navGroup, navLp);
            }
            LinearLayout gridGroup = self.weekStrip.buildM3eConnectedGroup();
            if (showJump) {
                self.weekStrip.addM3eConnectedSegment(
                        gridGroup,
                        jumpLabel,
                        null,
                        false,
                        self.scheme.primaryContainer,
                        self.scheme.onPrimaryContainer,
                        1f,
                        10,
                        0,
                        2,
                        v -> jumpToExamAnchor(ec.todayIso)
                );
                if (!self.lastExamJumpShown) {
                    View firstSeg = gridGroup.getChildAt(0);
                    if (firstSeg != null) {
                        firstSeg.setVisibility(View.INVISIBLE);
                        M3eMotion.animateReveal(firstSeg, true, -6f, null);
                    }
                }
            } else {
                String fitLabel = self.gridFitToViewport
                        ? TdtuM3eStrings.get("schedule_grid_scroll_week")
                        : TdtuM3eStrings.get("schedule_grid_fit_week");
                self.weekStrip.addM3eConnectedSegment(
                        gridGroup,
                        fitLabel,
                        null,
                        self.gridFitToViewport,
                        self.gridFitToViewport ? self.scheme.primaryContainer : self.scheme.surfaceContainerHigh,
                        self.gridFitToViewport ? self.scheme.onPrimaryContainer : self.scheme.onSurfaceVariant,
                        1f,
                        10,
                        0,
                        2,
                        v -> {
                            self.gridFitToViewport = !self.gridFitToViewport;
                            self.loader.renderBodyPreservingScroll();
                        }
                );
            }
            self.lastExamJumpShown = showJump;
            String fsLabel = self.uiHelpers.resolveFullscreenButtonLabel();
            self.weekStrip.addM3eConnectedSegment(
                    gridGroup,
                    fsLabel,
                    M3eIcons.Icon.FULLSCREEN_ENTER,
                    false,
                    self.scheme.secondaryContainer,
                    self.scheme.onSecondaryContainer,
                    self.header.isNarrowPortrait() ? 1.0f : 1.35f,
                    self.header.isNarrowPortrait() ? 6 : 8,
                    1,
                    2,
                    v -> self.fullscreenGrid.setGridFullscreen(true)
            );
            bar.addView(gridGroup, new LinearLayout.LayoutParams(0, M3eScheduleScreen.WRAP, 1f));
            if (!land) {
                self.header.attachViewToggleTo(bar, M3eComponents.dp(self.ctx, 8));
            }
        }

        self.bodyCol.addView(bar, M3eComponents.marginLp(
                M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, 0, M3eComponents.dp(self.ctx, land ? 2 : 8), 0, 0));
        return showJump;
    }

    private void renderExamAgendaView(LinearLayout target, M3eScheduleScreen.ExamContext ec, boolean stagger, boolean barHasJump) {
        List<View> staggerTargets = stagger ? new ArrayList<View>(M3eScheduleScreen.STAGGER_CAP) : null;
        Map<String, List<TdtuM3eModels.ExamItem>> scopedByDate = new LinkedHashMap<>();
        List<TdtuM3eModels.ExamItem> visibleFlat = new ArrayList<>();
        boolean includeDateless = (self.examAgendaScope == M3eScheduleScreen.EXAM_SCOPE_ALL);

        if (self.examAgendaScope == M3eScheduleScreen.EXAM_SCOPE_DAY) {
            String key = TdtuTodayScheduleEngine.parseTdtuDate(self.selectedExamDateIso);
            if (key != null && ec.filteredByDate.containsKey(key)) {
                List<TdtuM3eModels.ExamItem> dayList = ec.filteredByDate.get(key);
                if (dayList != null && !dayList.isEmpty()) {
                    scopedByDate.put(key, dayList);
                    visibleFlat.addAll(dayList);
                }
            }
        } else if (self.examAgendaScope == M3eScheduleScreen.EXAM_SCOPE_WEEK) {
            for (int d = 0; d < 7; d++) {
                String iso = TdtuM3eModels.addDaysToIsoDate(ec.weekMondayIso, d);
                if (iso == null) {
                    continue;
                }
                List<TdtuM3eModels.ExamItem> dayList = ec.filteredByDate.get(iso);
                if (dayList != null && !dayList.isEmpty()) {
                    scopedByDate.put(iso, dayList);
                    visibleFlat.addAll(dayList);
                }
            }
        } else {
            List<String> sortedDates = new ArrayList<>(ec.filteredByDate.keySet());
            Collections.sort(sortedDates);
            for (String iso : sortedDates) {
                List<TdtuM3eModels.ExamItem> dayList = ec.filteredByDate.get(iso);
                if (dayList != null && !dayList.isEmpty()) {
                    scopedByDate.put(iso, dayList);
                    visibleFlat.addAll(dayList);
                }
            }
        }
        if (includeDateless && !ec.datelessFiltered.isEmpty()) {
            visibleFlat.addAll(ec.datelessFiltered);
        }

        View banner = self.weekStrip.buildExamWarningBanner(ec, visibleFlat);
        if (banner != null) {
            target.addView(banner, M3eComponents.marginLp(
                    M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, 0, 0, 0, M3eComponents.dp(self.ctx, 12)));
        }

        if (scopedByDate.isEmpty() && (!includeDateless || ec.datelessFiltered.isEmpty())) {
            boolean hasFilters = !self.searchQuery.trim().isEmpty()
                    || self.conflictsOnly
                    || !M3eScheduleScreen.EXAM_FILTER_ALL.equals(self.examKindFilter);
            if (hasFilters && ec.filteredAllExams.isEmpty()) {
                target.addView(self.uiHelpers.buildEmptyCard(TdtuM3eStrings.get("schedule_filter_empty")), M3eComponents.matchWrap());
                return;
            }
            String emptyMsg = self.examAgendaScope == M3eScheduleScreen.EXAM_SCOPE_DAY
                    ? TdtuM3eStrings.get("exams_empty_day")
                    : (self.examAgendaScope == M3eScheduleScreen.EXAM_SCOPE_WEEK
                        ? TdtuM3eStrings.get("exams_empty_week")
                        : TdtuM3eStrings.get("exams_empty"));
            boolean hasDatedOutside = !ec.filteredByDate.isEmpty() && self.examAgendaScope != M3eScheduleScreen.EXAM_SCOPE_ALL && !barHasJump;
            target.addView(
                    buildExamEmptyCardWithJump(emptyMsg, hasDatedOutside, ec.todayIso),
                    M3eComponents.matchWrap()
            );
            return;
        }

        boolean vi = TdtuM3eStrings.isVietnamese();
        boolean firstSection = true;
        for (Map.Entry<String, List<TdtuM3eModels.ExamItem>> entry : scopedByDate.entrySet()) {
            String dateIso = entry.getKey();
            List<TdtuM3eModels.ExamItem> dayExams = new ArrayList<>(entry.getValue());
            Collections.sort(dayExams, M3eScheduleUi.examStartComparator());
            if (!firstSection) {
                target.addView(M3eComponents.spacer(self.ctx, 16));
            }
            firstSection = false;
            int thu = TdtuTodayScheduleEngine.isoDateToTdtuThu(dateIso);
            boolean isToday = dateIso.equals(ec.todayIso);
            self.agendaViews.addAgendaDayHeader(target, dateIso, thu, dayExams.size(), isToday);

            M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(self.ctx, self.scheme);
            for (final TdtuM3eModels.ExamItem e : dayExams) {
                final TdtuScheduleAnalytics.ExamOverlap exOv = ec.examOverlapByExam.get(e);
                final TdtuScheduleAnalytics.ExamClassClash clsCl = ec.classClashByExam.get(e);
                View row = buildExamAgendaRow(e, exOv, clsCl, vi);
                list.addRow(row, v -> self.detailSheets.showExamDetailSheet(e, exOv, clsCl));
                self.agendaViews.collectStaggerChild(list, staggerTargets);
            }
            target.addView(list, M3eComponents.matchWrap());
        }

        if (includeDateless && !ec.datelessFiltered.isEmpty()) {
            if (!firstSection) {
                target.addView(M3eComponents.spacer(self.ctx, 16));
            }
            self.agendaViews.addPlainSectionHeader(target, TdtuM3eStrings.get("exams_date_tbd"), ec.datelessFiltered.size());
            M3eComponents.SegmentedListContainer datelessList = new M3eComponents.SegmentedListContainer(self.ctx, self.scheme);
            for (final TdtuM3eModels.ExamItem e : ec.datelessFiltered) {
                final TdtuScheduleAnalytics.ExamOverlap exOv = ec.examOverlapByExam.get(e);
                final TdtuScheduleAnalytics.ExamClassClash clsCl = ec.classClashByExam.get(e);
                View row = buildExamAgendaRow(e, exOv, clsCl, vi);
                datelessList.addRow(row, v -> self.detailSheets.showExamDetailSheet(e, exOv, clsCl));
                self.agendaViews.collectStaggerChild(datelessList, staggerTargets);
            }
            target.addView(datelessList, M3eComponents.matchWrap());
        }

        if (staggerTargets != null && !staggerTargets.isEmpty()) {
            M3eMotion.staggerEntrance(staggerTargets, 0L, M3eScheduleScreen.STAGGER_STEP_MS);
        }
    }

    private View buildExamEmptyCardWithJump(String message, boolean showJumpCta, String todayIso) {
        if (!showJumpCta) {
            return self.uiHelpers.buildEmptyCard(message);
        }
        LinearLayout card = M3eComponents.col(self.ctx);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = M3eComponents.dp(self.ctx, 24);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(M3eShapes.roundedRect(self.ctx, self.scheme.surfaceContainerLow, 28f));

        M3eShapes.ExpressiveShapeView badge = new M3eShapes.ExpressiveShapeView(
                self.ctx, M3eShapes.ShapeType.ARCH, self.scheme.secondaryContainer);
        badge.setIcon(M3eIcons.get(self.ctx, M3eIcons.Icon.EXAM, 26f, self.scheme.onSecondaryContainer), 0.48f);
        card.addView(badge, new LinearLayout.LayoutParams(
                M3eComponents.dp(self.ctx, 60), M3eComponents.dp(self.ctx, 60)));

        TextView tv = M3eTypography.text(self.ctx, message, M3eTypography.Role.TITLE_SMALL, self.scheme.onSurfaceVariant);
        tv.setGravity(Gravity.CENTER);
        card.addView(tv, M3eComponents.marginLp(M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, 0, M3eComponents.dp(self.ctx, 12), 0, 0));

        String anchorMonday = resolveExamAnchorMonday(todayIso);
        String todayMonday = M3eScheduleUi.mondayOfIso(todayIso);
        String ctaLabel = (todayMonday != null && todayMonday.equals(anchorMonday))
                ? TdtuM3eStrings.get("today")
                : TdtuM3eStrings.get("exams_jump_next_week");
        TextView cta = M3eScreenKit.createPillButton(
                self.ctx, ctaLabel, self.scheme.primaryContainer, self.scheme.onPrimaryContainer,
                v -> jumpToExamAnchor(todayIso)
        );
        card.addView(cta, M3eComponents.marginLp(M3eScheduleScreen.WRAP, M3eScheduleScreen.WRAP, 0, M3eComponents.dp(self.ctx, 14), 0, 0));
        return card;
    }

    private View buildExamAgendaRow(
            TdtuM3eModels.ExamItem e,
            TdtuScheduleAnalytics.ExamOverlap examOverlap,
            TdtuScheduleAnalytics.ExamClassClash classClash,
            boolean vi
    ) {
        TdtuScheduleAnalytics.SubjectColorSpec colorSpec =
                TdtuScheduleAnalytics.resolveSubjectColor(e.courseCode, e.courseName, self.subjectColorOverrides);

        LinearLayout row = M3eComponents.hRow(self.ctx);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(
                M3eComponents.dp(self.ctx, 14), M3eComponents.dp(self.ctx, 14),
                M3eComponents.dp(self.ctx, 16), M3eComponents.dp(self.ctx, 14));

        String today = TdtuTodayScheduleEngine.todayIsoDateVietnam();
        boolean dateless = e.dateIso.isEmpty() || "0001-01-01".equals(e.dateIso);
        int daysUntil = dateless ? 0 : TdtuM3eModels.diffDaysIso(today, e.dateIso);
        boolean passed = !dateless && (daysUntil < 0 || (daysUntil == 0
                && M3eExamGridRenderer.isPastExamToday(e, TdtuM3eModels.currentMinutesOfDayVietnam())));
        boolean neutral = dateless || passed;
        int badgeBg = neutral ? self.scheme.surfaceContainerHighest
                : (daysUntil <= 3 ? self.scheme.tertiary : self.scheme.primaryContainer);
        int badgeFg = neutral ? self.scheme.onSurfaceVariant
                : (daysUntil <= 3 ? self.scheme.onTertiary : self.scheme.onPrimaryContainer);
        M3eShapes.ExpressiveShapeView badge = new M3eShapes.ExpressiveShapeView(
                self.ctx, M3eShapes.ShapeType.COOKIE_4, badgeBg);
        badge.setLabel(neutral ? "\u2014" : String.valueOf(daysUntil), badgeFg, 16f);
        row.addView(badge, M3eComponents.marginLp(
                M3eComponents.dp(self.ctx, 48), M3eComponents.dp(self.ctx, 48),
                0, 0, M3eComponents.dp(self.ctx, 14), 0));

        LinearLayout col = M3eComponents.col(self.ctx);

        LinearLayout titleRow = M3eComponents.hRow(self.ctx);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        View colorDot = new View(self.ctx);
        int dotPx = M3eComponents.dp(self.ctx, 9);
        colorDot.setBackground(M3eShapes.pill(colorSpec.dotArgb));
        titleRow.addView(colorDot, M3eComponents.marginLp(
                dotPx, dotPx, 0, 0, M3eComponents.dp(self.ctx, 8), 0));
        TextView title = M3eTypography.text(
                self.ctx,
                !e.courseName.isEmpty() ? e.courseName : e.courseCode,
                M3eTypography.Role.TITLE_SMALL,
                passed ? self.scheme.onSurfaceVariant : self.scheme.onSurface
        );
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        titleRow.addView(title, new LinearLayout.LayoutParams(0, M3eScheduleScreen.WRAP, 1f));
        col.addView(titleRow, M3eComponents.matchWrap());

        // Clock time line ONLY: HH:MM-HH:MM · X min (zero Ca 1-Ca 5 text).
        StringBuilder timeSb = new StringBuilder();
        if (!e.startTime.isEmpty()) {
            timeSb.append(e.startTime);
            if (!e.endTime.isEmpty()) {
                timeSb.append('\u2013').append(e.endTime);
            }
        }
        if (e.durationMin > 0) {
            if (timeSb.length() > 0) {
                timeSb.append(" \u00B7 ");
            }
            timeSb.append(TdtuM3eStrings.format("exams_duration_min", e.durationMin));
        }
        if (timeSb.length() > 0) {
            TextView dtTv = M3eTypography.tabularText(
                    self.ctx, timeSb.toString(), M3eTypography.Role.LABEL_LARGE,
                    passed ? self.scheme.onSurfaceVariant : self.scheme.onSurface);
            col.addView(dtTv, M3eComponents.marginLp(M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, 0, M3eComponents.dp(self.ctx, 4), 0, 0));
        }

        String cdText;
        if (dateless) {
            cdText = TdtuM3eStrings.get("unknown");
        } else if (passed) {
            cdText = TdtuM3eStrings.get("exams_countdown_passed");
        } else if (daysUntil == 0) {
            cdText = TdtuM3eStrings.get("exams_countdown_today");
        } else if (daysUntil == 1) {
            cdText = TdtuM3eStrings.get("exams_countdown_tomorrow");
        } else {
            cdText = TdtuM3eStrings.format("exams_countdown_in_days", daysUntil);
        }

        M3eScheduleUi.FlowRowLayout pills = new M3eScheduleUi.FlowRowLayout(self.ctx, M3eComponents.dp(self.ctx, 6), M3eComponents.dp(self.ctx, 6));
        pills.addView(self.uiHelpers.buildSmallPill(null, cdText,
                neutral ? self.scheme.surfaceContainerHighest : self.scheme.tertiaryContainer,
                neutral ? self.scheme.onSurfaceVariant : self.scheme.onTertiaryContainer, true));

        String kind = TdtuScheduleAnalytics.classifyExamKind(e);
        String kindLabel = M3eScheduleUi.examKindLabel(kind);
        if (!kindLabel.isEmpty()) {
            pills.addView(self.uiHelpers.buildSmallPill(null, kindLabel,
                    colorSpec.bg(self.scheme.isDark), colorSpec.fg(self.scheme.isDark), false));
        }
        if (!e.room.isEmpty()) {
            pills.addView(self.uiHelpers.buildSmallPill(M3eIcons.Icon.ROOM, e.room,
                    self.scheme.secondaryContainer, self.scheme.onSecondaryContainer, true));
            if (self.showRoomHints) {
                TdtuScheduleAnalytics.RoomInfo rInfo = TdtuScheduleAnalytics.parseRoomInfo(e.room);
                if (rInfo != null) {
                    String hint = rInfo.online ? TdtuM3eStrings.get("schedule_detail_online") : rInfo.label(vi);
                    pills.addView(self.uiHelpers.buildSmallPill(null, hint,
                            self.scheme.surfaceContainerHigh, self.scheme.onSurfaceVariant, false));
                }
            }
        }
        if (!e.stt.isEmpty()) {
            pills.addView(self.uiHelpers.buildSmallPill(null, TdtuM3eStrings.format("exams_stt", e.stt),
                    self.scheme.surfaceContainerHigh, self.scheme.onSurface, true));
        }
        if (examOverlap != null) {
            pills.addView(self.uiHelpers.buildSmallPill(M3eIcons.Icon.ERROR, TdtuM3eStrings.get("schedule_conflict_badge"),
                    self.scheme.error, self.scheme.onError, false));
        }
        if (classClash != null) {
            String clsName = !classClash.cls.courseName.isEmpty()
                    ? classClash.cls.courseName
                    : classClash.cls.courseCode;
            pills.addView(self.uiHelpers.buildSmallPill(M3eIcons.Icon.ERROR,
                    TdtuM3eStrings.format("schedule_class_clash_badge", clsName, classClash.fromHm, classClash.toHm),
                    self.scheme.errorContainer, self.scheme.onErrorContainer, true));
        }
        col.addView(pills, M3eComponents.marginLp(M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, 0, M3eComponents.dp(self.ctx, 8), 0, 0));

        row.addView(col, new LinearLayout.LayoutParams(0, M3eScheduleScreen.WRAP, 1f));
        return row;
    }

    void renderExamGridView(
            LinearLayout target,
            final M3eScheduleScreen.ExamContext ec,
            boolean fullscreen,
            boolean fitToViewport,
            boolean barHasJump
    ) {
        if (self.exams.isEmpty()) {
            target.addView(self.uiHelpers.buildEmptyCard(TdtuM3eStrings.get("exams_empty")), M3eComponents.matchWrap());
            return;
        }
        TdtuScheduleAnalytics.ExamTimeGridLayout layout =
                TdtuScheduleAnalytics.computeExamTimeGridLayout(ec.filteredAllExams, ec.weekMondayIso);

        if (layout.blocks.isEmpty() && layout.untimedExams.isEmpty()) {
            boolean hasFilters = !self.searchQuery.trim().isEmpty()
                    || self.conflictsOnly
                    || !M3eScheduleScreen.EXAM_FILTER_ALL.equals(self.examKindFilter);
            if (hasFilters && ec.filteredAllExams.isEmpty()) {
                target.addView(self.uiHelpers.buildEmptyCard(TdtuM3eStrings.get("schedule_filter_empty")), M3eComponents.matchWrap());
            } else {
                target.addView(
                        buildExamEmptyCardWithJump(
                                TdtuM3eStrings.get("exams_empty_week"),
                                !ec.filteredByDate.isEmpty() && !barHasJump,
                                ec.todayIso
                        ),
                        M3eComponents.matchWrap()
                );
            }
        } else if (!layout.blocks.isEmpty()) {
            if (!fullscreen) {
                List<TdtuM3eModels.ExamItem> visibleExams = new ArrayList<>(layout.blocks.size());
                for (int i = 0; i < layout.blocks.size(); i++) {
                    TdtuScheduleAnalytics.ExamGridBlock blk = layout.blocks.get(i);
                    if (blk != null && blk.exam != null) {
                        visibleExams.add(blk.exam);
                    }
                }
                View warnBanner = self.weekStrip.buildExamWarningBanner(ec, visibleExams);
                if (warnBanner != null) {
                    target.addView(warnBanner, M3eComponents.marginLp(
                            M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, 0, 0, 0, M3eComponents.dp(self.ctx, 12)));
                }
            }
            boolean shouldAnimate = self.examGridAnimateEntrance;
            self.examGridAnimateEntrance = false;
            int nowMinutes = TdtuM3eModels.currentMinutesOfDayVietnam();
            M3eExamGridRenderer.ExamGridOptions options = new M3eExamGridRenderer.ExamGridOptions(
                    layout,
                    ec.todayIso,
                    self.selectedExamDateIso,
                    nowMinutes,
                    self.subjectColorOverrides,
                    ec.clashingExams,
                    ec.classClashByExam,
                    self.showRoomHints,
                    fullscreen,
                    fitToViewport,
                    shouldAnimate
            );

            int containerW = fullscreen
                    ? (self.fullscreenOverlay != null && self.fullscreenOverlay.getWidth() > 0
                            ? self.fullscreenOverlay.getWidth() - self.fullscreenOverlay.getPaddingLeft() - self.fullscreenOverlay.getPaddingRight()
                            : 0)
                    : (self.bodyCol != null ? self.bodyCol.getWidth() : 0);

            View gridView = M3eExamGridRenderer.buildWeekExamGrid(
                    self.ctx,
                    self.scheme,
                    options,
                    containerW,
                    new M3eExamGridRenderer.Callbacks() {
                        @Override
                        public void onDayHeaderClick(String dateIso) {
                            if (dateIso != null && !dateIso.isEmpty()) {
                                self.selectedExamDateIso = dateIso;
                                self.widgetExamDateIso = null;
                            }
                            self.loader.renderBodyPreservingScroll();
                        }

                        @Override
                        public void onExamClick(TdtuM3eModels.ExamItem exam) {
                            if (exam == null) {
                                return;
                            }
                            self.detailSheets.showExamDetailSheet(
                                    exam,
                                    ec.examOverlapByExam.get(exam),
                                    ec.classClashByExam.get(exam)
                            );
                        }
                    }
            );
            target.addView(gridView, M3eComponents.matchWrap());
        }

        addExamList(target, ec, "exams_time_tbd", layout.untimedExams);
        if (!fullscreen) {
            addExamList(target, ec, "exams_date_tbd", layout.datelessExams);
        }
    }

    /** Rows for exams the time grid cannot place. */
    private void addExamList(
            LinearLayout target,
            M3eScheduleScreen.ExamContext ec,
            String titleKey,
            List<TdtuM3eModels.ExamItem> items
    ) {
        if (items.isEmpty()) {
            return;
        }
        target.addView(M3eComponents.spacer(self.ctx, 16));
        self.agendaViews.addPlainSectionHeader(target, TdtuM3eStrings.get(titleKey), items.size());
        boolean vi = TdtuM3eStrings.isVietnamese();
        M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(self.ctx, self.scheme);
        for (final TdtuM3eModels.ExamItem e : items) {
            final TdtuScheduleAnalytics.ExamOverlap exOv = ec.examOverlapByExam.get(e);
            final TdtuScheduleAnalytics.ExamClassClash clsCl = ec.classClashByExam.get(e);
            list.addRow(buildExamAgendaRow(e, exOv, clsCl, vi), v -> self.detailSheets.showExamDetailSheet(e, exOv, clsCl));
        }
        target.addView(list, M3eComponents.matchWrap());
    }

    private void addExamKindChip(LinearLayout parent, final String kind, String label) {
        boolean sel = kind.equals(self.examKindFilter);
        FrameLayout chip = self.uiHelpers.buildTouchPill(
                label,
                sel ? M3eIcons.Icon.CHECK : null,
                sel ? self.scheme.primaryContainer : self.scheme.surfaceContainerHigh,
                sel ? self.scheme.onPrimaryContainer : self.scheme.onSurfaceVariant,
                sel ? Color.TRANSPARENT : M3eColorScheme.withAlpha(self.scheme.outlineVariant, 90),
                12,
                sel,
                v -> {
                    self.examKindFilter = kind;
                    self.renderBody(M3eScheduleScreen.ANIM_NONE);
                    if (self.gridFullscreen) {
                        self.fullscreenGrid.renderFullscreenOverlay();
                    }
                }
        );
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(M3eScheduleScreen.WRAP, M3eScheduleScreen.WRAP);
        if (parent.getChildCount() > 0) {
            lp.leftMargin = M3eComponents.dp(self.ctx, 8);
        }
        parent.addView(chip, lp);
    }

    void shiftExamWeek(int deltaWeeks) {
        if (self.examWeekMondayIso == null || self.examWeekMondayIso.isEmpty()) {
            recomputeExamWeekBounds();
        }
        String candidate = TdtuM3eModels.addDaysToIsoDate(self.examWeekMondayIso, deltaWeeks * 7);
        if (candidate == null) {
            return;
        }
        if (self.examMinWeekMondayIso != null && !self.examMinWeekMondayIso.isEmpty()
                && candidate.compareTo(self.examMinWeekMondayIso) < 0) {
            candidate = self.examMinWeekMondayIso;
        }
        if (self.examMaxWeekMondayIso != null && !self.examMaxWeekMondayIso.isEmpty()
                && candidate.compareTo(self.examMaxWeekMondayIso) > 0) {
            candidate = self.examMaxWeekMondayIso;
        }
        if (candidate.equals(self.examWeekMondayIso)) {
            return;
        }
        self.examWeekMondayIso = candidate;
        self.widgetExamDateIso = null;
        self.fsScrollY = 0;
        self.examGridAnimateEntrance = true;
        self.selectedExamDateIso = pickDefaultDateInExamWeek(candidate, TdtuTodayScheduleEngine.todayIsoDateVietnam());
        self.renderBody(deltaWeeks >= 0 ? M3eScheduleScreen.ANIM_WEEK_NEXT : M3eScheduleScreen.ANIM_WEEK_PREV);
        if (self.gridFullscreen) {
            self.fullscreenGrid.renderFullscreenOverlay();
        }
    }

    private void jumpToExamAnchor(String todayIso) {
        String prevMonday = self.examWeekMondayIso;
        String anchor = resolveExamAnchorMonday(todayIso);
        if (anchor == null || anchor.isEmpty()) {
            anchor = M3eScheduleUi.mondayOfIso(todayIso);
        }
        int anim = M3eScheduleScreen.ANIM_STAGGER_AGENDA;
        if (prevMonday != null && anchor != null && !prevMonday.equals(anchor)) {
            anim = anchor.compareTo(prevMonday) > 0 ? M3eScheduleScreen.ANIM_WEEK_NEXT : M3eScheduleScreen.ANIM_WEEK_PREV;
            self.fsScrollY = 0;
            self.examGridAnimateEntrance = true;
        }
        self.examWeekMondayIso = anchor;
        self.selectedExamDateIso = pickDefaultDateInExamWeek(anchor, todayIso);
        self.widgetExamDateIso = null;
        if (self.examAgendaScope == M3eScheduleScreen.EXAM_SCOPE_ALL) {
            self.examAgendaScope = M3eScheduleScreen.EXAM_SCOPE_WEEK;
        }
        self.renderBody(anim);
        if (self.gridFullscreen) {
            self.fullscreenGrid.renderFullscreenOverlay();
        }
    }

    void recomputeExamWeekBounds() {
        String todayIso = TdtuTodayScheduleEngine.todayIsoDateVietnam();
        String todayMonday = M3eScheduleUi.mondayOfIso(todayIso);
        String minMon = todayMonday;
        String maxMon = todayMonday;
        List<String> dates = new ArrayList<>(self.exams.size() + 1);
        // The widget's day stays reachable before, or without, its exam being loaded.
        dates.add(self.widgetExamDateIso);
        for (TdtuM3eModels.ExamItem e : self.exams) {
            if (e != null) {
                dates.add(e.dateIso);
            }
        }
        for (String date : dates) {
            String iso = TdtuTodayScheduleEngine.parseTdtuDate(date);
            if (iso == null) {
                continue;
            }
            String mon = M3eScheduleUi.mondayOfIso(iso);
            if (mon == null || mon.isEmpty()) {
                continue;
            }
            if (minMon == null || minMon.isEmpty() || mon.compareTo(minMon) < 0) {
                minMon = mon;
            }
            if (maxMon == null || maxMon.isEmpty() || mon.compareTo(maxMon) > 0) {
                maxMon = mon;
            }
        }
        self.examMinWeekMondayIso = minMon;
        self.examMaxWeekMondayIso = maxMon;
        String anchor = resolveExamAnchorMonday(todayIso);
        if (anchor == null || anchor.isEmpty()) {
            anchor = todayMonday;
        }
        if (self.examWeekMondayIso == null || self.examWeekMondayIso.isEmpty()) {
            self.examWeekMondayIso = anchor;
        } else if (self.examMinWeekMondayIso != null && !self.examMinWeekMondayIso.isEmpty()
                && self.examWeekMondayIso.compareTo(self.examMinWeekMondayIso) < 0) {
            self.examWeekMondayIso = self.examMinWeekMondayIso;
        } else if (self.examMaxWeekMondayIso != null && !self.examMaxWeekMondayIso.isEmpty()
                && self.examWeekMondayIso.compareTo(self.examMaxWeekMondayIso) > 0) {
            self.examWeekMondayIso = self.examMaxWeekMondayIso;
        }
        String sundayIso = TdtuM3eModels.addDaysToIsoDate(self.examWeekMondayIso, 6);
        boolean selOutOfBounds = self.selectedExamDateIso == null || self.selectedExamDateIso.isEmpty()
                || (self.examWeekMondayIso != null && self.selectedExamDateIso.compareTo(self.examWeekMondayIso) < 0)
                || (sundayIso != null && self.selectedExamDateIso.compareTo(sundayIso) > 0);
        if (selOutOfBounds) {
            self.selectedExamDateIso = pickDefaultDateInExamWeek(self.examWeekMondayIso, todayIso);
        }
    }

    private String resolveExamAnchorMonday(String todayIso) {
        String anchor = TdtuScheduleAnalytics.findDefaultExamWeekMonday(self.exams, todayIso);
        if (anchor == null || anchor.isEmpty()) {
            return M3eScheduleUi.mondayOfIso(todayIso);
        }
        return anchor;
    }

    private String pickDefaultDateInExamWeek(String mondayIso, String todayIso) {
        if (mondayIso == null || mondayIso.isEmpty()) {
            return todayIso;
        }
        String sundayIso = TdtuM3eModels.addDaysToIsoDate(mondayIso, 6);
        if (todayIso != null && todayIso.compareTo(mondayIso) >= 0
                && (sundayIso == null || todayIso.compareTo(sundayIso) <= 0)) {
            return todayIso;
        }
        String earliest = null;
        for (TdtuM3eModels.ExamItem e : self.exams) {
            if (e == null) {
                continue;
            }
            String iso = TdtuTodayScheduleEngine.parseTdtuDate(e.dateIso);
            if (iso != null && iso.compareTo(mondayIso) >= 0
                    && (sundayIso == null || iso.compareTo(sundayIso) <= 0)) {
                if (earliest == null || iso.compareTo(earliest) < 0) {
                    earliest = iso;
                }
            }
        }
        return earliest != null ? earliest : mondayIso;
    }
}
