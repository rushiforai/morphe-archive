package me.toidicakhia.extension.tdtu.m3e.screens;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import me.toidicakhia.extension.tdtu.TdtuTodayScheduleEngine;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/** Timetable section: term picker, week strip, context bar and agenda/grid. */
final class M3eScheduleTimetable {
    private final M3eScheduleScreen self;

    M3eScheduleTimetable(M3eScheduleScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Timetable Section (Term + Week Strip + Context Bar + Agenda/Grid)
    // -------------------------------------------------------------------------

    void renderTimetableSection(int animMode) {
        boolean land = M3eComponents.isCompactLandscape(self.ctx);
        renderTimetableTermRow();
        if (!land) {
            self.bodyCol.addView(M3eComponents.spacer(self.ctx, 10));
        }

        String todayIso = TdtuTodayScheduleEngine.todayIsoDateVietnam();
        TdtuM3eModels.WeekData curWeek = self.uiHelpers.getActiveWeekData();
        String weekStartIso = self.uiHelpers.resolveWeekMondayIso(curWeek, self.selectedDateIso);
        M3eScheduleScreen.WeekContext wc = self.buildWeekContext(curWeek, weekStartIso, todayIso);

        if (!(land && self.viewMode == M3eScheduleScreen.VIEW_MODE_GRID)) {
            renderTimetableWeekStrip(curWeek, wc);
        }
        renderTimetableContextActionBar(curWeek, wc);

        if (!land && self.showingCachedTimetable) {
            self.uiHelpers.addCachedHintLine(self.bodyCol, self.timetableStaleError,
                    !self.timetableStaleError.isEmpty() ? v -> self.loader.loadTimetable(true) : null);
        }

        self.weekBodySlot = M3eComponents.col(self.ctx);
        self.bodyCol.addView(self.weekBodySlot, M3eComponents.marginLp(
                M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, 0, M3eComponents.dp(self.ctx, land ? 2 : 12), 0, 0));
        if (land && self.showingCachedTimetable) {
            self.uiHelpers.addCachedHintLine(self.bodyCol, self.timetableStaleError,
                    !self.timetableStaleError.isEmpty() ? v -> self.loader.loadTimetable(true) : null);
        }

        if (self.loadingTimetable && self.bundle == null) {
            self.weekBodySlot.addView(self.uiHelpers.buildLoadingCard(), M3eComponents.matchWrap());
            return;
        }
        if (self.timetableError != null && self.bundle == null) {
            self.weekBodySlot.addView(self.uiHelpers.buildErrorCard(self.timetableError, v -> self.loader.loadTimetable(true)), M3eComponents.matchWrap());
            return;
        }

        if (self.conflictsOnly && self.loadingExams && self.exams.isEmpty()) {
            self.weekBodySlot.addView(self.uiHelpers.buildLoadingCard(), M3eComponents.matchWrap());
            return;
        }
        if (self.conflictsOnly && self.examsError != null) {
            self.uiHelpers.addCachedHintLine(self.weekBodySlot, self.examsError, v -> self.loader.loadExams(true));
        }
        View conflictBanner = self.weekStrip.buildConflictBannerForScope(wc);
        if (conflictBanner != null) {
            self.weekBodySlot.addView(conflictBanner, M3eComponents.marginLp(
                    M3eScheduleScreen.MATCH, M3eScheduleScreen.WRAP, 0, 0, 0, M3eComponents.dp(self.ctx, 12)));
        }

        if (self.viewMode == M3eScheduleScreen.VIEW_MODE_AGENDA) {
            boolean stagger = (animMode == M3eScheduleScreen.ANIM_STAGGER_AGENDA || animMode == M3eScheduleScreen.ANIM_SECTION_SWITCH);
            self.agendaViews.renderAgendaView(self.weekBodySlot, wc, stagger);
        } else {
            self.agendaViews.renderShiftGridView(self.weekBodySlot, wc, false, self.gridFitToViewport);
        }
    }

    private void renderTimetableTermRow() {
        View trailing = null;
        if (self.hasSecondMajorClasses) {
            LinearLayout majorPill = M3eComponents.hRow(self.ctx);
            majorPill.setBackground(M3eShapes.pill(self.scheme.surfaceContainerHigh));
            majorPill.setMinimumHeight(M3eComponents.dp(self.ctx, 48));
            majorPill.setGravity(Gravity.CENTER_VERTICAL);
            majorPill.setPadding(
                    M3eComponents.dp(self.ctx, 3), 0,
                    M3eComponents.dp(self.ctx, 3), 0);
            String m1 = TdtuM3eStrings.get("major_1");
            String m2 = TdtuM3eStrings.get("major_2");
            addMajorSegment(majorPill, !m1.isEmpty() ? m1 : "CN1", 1);
            addMajorSegment(majorPill, !m2.isEmpty() ? m2 : "CN2", 2);
            trailing = majorPill;
        }
        renderTermRow(
                self.terms,
                self.activeTerm,
                self.manualTermOverride,
                "schedule_term_picker",
                M3eIcons.Icon.CALENDAR,
                self.loader.resolveAutoTimetableTerm(),
                trailing,
                false
        );
    }

    void renderTermRow(
            final List<TdtuM3eModels.TermData> termList,
            final TdtuM3eModels.TermData currentTerm,
            final boolean manualOverride,
            final String pickerTitleKey,
            final M3eIcons.Icon icon,
            final TdtuM3eModels.TermData autoResolved,
            final View trailingView,
            final boolean isExamRow
    ) {
        LinearLayout row = M3eComponents.hRow(self.ctx);
        row.setGravity(Gravity.CENTER_VERTICAL);

        String termLabel = currentTerm != null && !currentTerm.displayName.isEmpty()
                ? M3eScheduleUi.localizedTermLabel(currentTerm.displayName)
                : TdtuM3eStrings.get(pickerTitleKey);
        boolean land = M3eComponents.isCompactLandscape(self.ctx);
        final M3eComponents.SplitButton termBtn = new M3eComponents.SplitButton(
                self.ctx, self.scheme, M3eComponents.SplitButton.Variant.TONAL, termLabel, land ? null : icon);
        View.OnClickListener openPicker = v -> {
            if (termList.isEmpty() || (self.activeDialog != null && self.activeDialog.isShowing())) {
                return;
            }
            termBtn.setMenuExpanded(true, true);
            List<M3eComponents.SheetOption> opts = new ArrayList<>();
            String autoLabel = autoResolved != null && !autoResolved.displayName.isEmpty()
                    ? TdtuM3eStrings.format("term_auto_resolved", M3eScheduleUi.localizedTermLabel(autoResolved.displayName))
                    : TdtuM3eStrings.get("term_auto_option");
            opts.add(new M3eComponents.SheetOption(
                    M3eScheduleScreen.TERM_AUTO_VALUE,
                    autoLabel,
                    null,
                    null,
                    M3eIcons.Icon.SPARKLE
            ));
            int selectedIdx = -1;
            for (int i = 0; i < termList.size(); i++) {
                TdtuM3eModels.TermData t = termList.get(i);
                if (currentTerm != null && M3eScheduleUi.sameTerm(t, currentTerm) && selectedIdx < 0) {
                    selectedIdx = i;
                }
                opts.add(new M3eComponents.SheetOption(
                        String.valueOf(i),
                        M3eScheduleUi.localizedTermLabel(t.displayName),
                        t.isCurrent ? TdtuM3eStrings.get("today") : null,
                        null,
                        icon
                ));
            }
            String curVal = !manualOverride ? M3eScheduleScreen.TERM_AUTO_VALUE
                    : (selectedIdx >= 0 ? String.valueOf(selectedIdx) : M3eScheduleScreen.TERM_AUTO_VALUE);
            Dialog dlg = M3eComponents.showM3eOptionSheet(
                    self.ctx, self.scheme, TdtuM3eStrings.get(pickerTitleKey), opts, curVal,
                    picked -> onTermPicked(picked.value, isExamRow)
            );
            if (dlg != null) {
                self.activeDialog = dlg;
                dlg.setOnDismissListener(d -> {
                    if (self.activeDialog == dlg) {
                        self.activeDialog = null;
                    }
                    termBtn.setMenuExpanded(false, true);
                });
            } else {
                termBtn.setMenuExpanded(false, false);
            }
        };
        termBtn.setOnPrimaryClick(openPicker);
        termBtn.setOnMenuClick(openPicker);

        LinearLayout.LayoutParams termLp = new LinearLayout.LayoutParams(0, M3eScheduleScreen.WRAP, 1f);
        if (trailingView != null) {
            termLp.rightMargin = M3eComponents.dp(self.ctx, land ? 6 : 10);
        }
        row.addView(termBtn, termLp);
        if (trailingView != null) {
            row.addView(trailingView, M3eComponents.wrapWrap());
        }

        self.header.syncDomainTermRowLayout();
        if (land && self.compactTermSlot != null) {
            self.compactTermSlot.removeAllViews();
            self.compactTermSlot.setVisibility(View.VISIBLE);
            self.compactTermSlot.addView(row, M3eComponents.matchWrap());
        } else {
            if (self.compactTermSlot != null) {
                self.compactTermSlot.removeAllViews();
                self.compactTermSlot.setVisibility(View.GONE);
            }
            self.bodyCol.addView(row, M3eComponents.matchWrap());
        }
    }

    void onTermPicked(String pickedValue, boolean isExamRow) {
        self.widgetTimetableDateIso = null;
        self.widgetExamDateIso = null;
        if (M3eScheduleScreen.TERM_AUTO_VALUE.equals(pickedValue)) {
            self.manualTermOverride = false;
            self.manualExamTermOverride = false;
            self.activeTerm = null;
            self.activeExamTerm = null;
            self.bundle = null;
            self.activeWeekIndex = -1;
            self.timetableError = null;
            self.exams.clear();
            self.examWeekMondayIso = null;
            self.examMinWeekMondayIso = null;
            self.examMaxWeekMondayIso = null;
            self.examsError = null;
            self.examKindFilter = M3eScheduleScreen.EXAM_FILTER_ALL;
            String todayIso = TdtuTodayScheduleEngine.todayIsoDateVietnam();
            self.selectedDateIso = todayIso;
            self.selectedExamDateIso = todayIso;
            self.loader.loadTimetable(false);
            if (isExamRow || self.examsLoadedOnce || self.section == M3eScheduleScreen.SECTION_EXAMS) {
                self.loader.loadExams(false);
            }
            return;
        }
        try {
            int idx = Integer.parseInt(pickedValue);
            if (isExamRow) {
                if (idx >= 0 && idx < self.examTerms.size()) {
                    TdtuM3eModels.TermData next = self.examTerms.get(idx);
                    if (!self.manualExamTermOverride || self.activeExamTerm == null || !M3eScheduleUi.sameTerm(next, self.activeExamTerm)) {
                        self.manualExamTermOverride = true;
                        self.activeExamTerm = next;
                        self.exams.clear();
                        self.examWeekMondayIso = null;
                        self.examMinWeekMondayIso = null;
                        self.examMaxWeekMondayIso = null;
                        self.examsError = null;
                        self.examKindFilter = M3eScheduleScreen.EXAM_FILTER_ALL;
                        // Cross-sync Timetable term if already loaded.
                        if (!self.terms.isEmpty()) {
                            TdtuM3eModels.TermData matchedTt =
                                    TdtuM3eModels.matchCorrespondingTerm(self.terms, next);
                            if (matchedTt != null && !M3eScheduleUi.sameTerm(matchedTt, self.activeTerm)) {
                                self.manualTermOverride = true;
                                self.activeTerm = matchedTt;
                                self.bundle = null;
                                self.activeWeekIndex = -1;
                                self.timetableError = null;
                                self.loader.loadTimetable(false);
                            }
                        }
                        self.loader.loadExams(false);
                    }
                }
            } else {
                if (idx >= 0 && idx < self.terms.size()) {
                    TdtuM3eModels.TermData next = self.terms.get(idx);
                    if (!self.manualTermOverride || self.activeTerm == null || !M3eScheduleUi.sameTerm(next, self.activeTerm)) {
                        self.manualTermOverride = true;
                        self.activeTerm = next;
                        self.bundle = null;
                        self.activeWeekIndex = -1;
                        self.timetableError = null;
                        // Cross-sync Exam schedule term if already loaded.
                        if (!self.examTerms.isEmpty()) {
                            TdtuM3eModels.TermData matchedExam =
                                    TdtuM3eModels.matchCorrespondingTerm(self.examTerms, next);
                            if (matchedExam != null && !M3eScheduleUi.sameTerm(matchedExam, self.activeExamTerm)) {
                                self.manualExamTermOverride = true;
                                self.activeExamTerm = matchedExam;
                                self.exams.clear();
                                self.examWeekMondayIso = null;
                                self.examMinWeekMondayIso = null;
                                self.examMaxWeekMondayIso = null;
                                self.examsError = null;
                                if (self.examsLoadedOnce) {
                                    self.loader.loadExams(false);
                                }
                            }
                        }
                        self.loader.loadTimetable(false);
                    }
                }
            }
        } catch (NumberFormatException ignored) {
        }
    }

    private void addMajorSegment(LinearLayout parent, String label, int majorVal) {
        boolean active = (self.selectedMajor == majorVal);
        TextView tv = M3eTypography.tabularText(
                self.ctx, label, M3eTypography.Role.LABEL_MEDIUM,
                active ? self.scheme.onPrimary : self.scheme.onSurfaceVariant
        );
        tv.setGravity(Gravity.CENTER);
        tv.setMinimumHeight(M3eComponents.dp(self.ctx, 48));
        tv.setPadding(
                M3eComponents.dp(self.ctx, 12), 0,
                M3eComponents.dp(self.ctx, 12), 0);
        tv.setBackground(M3eShapes.pill(active ? self.scheme.primary : Color.TRANSPARENT));
        tv.setClickable(true);
        tv.setFocusable(true);
        tv.setSelected(active);
        M3eMotion.attachSpringPress(tv, 0.92f);
        tv.setOnClickListener(v -> {
            self.selectedMajor = (self.selectedMajor == majorVal) ? 0 : majorVal;
            self.pendingMajorSwitchToast = true;
            self.loader.loadTimetable(false);
        });
        parent.addView(tv, M3eComponents.wrapWrap());
    }

    private void renderTimetableWeekStrip(TdtuM3eModels.WeekData curWeek, M3eScheduleScreen.WeekContext wc) {
        boolean hasBoundWeeks = self.bundle != null && !self.bundle.weeks.isEmpty() && self.activeWeekIndex >= 0;
        boolean canPrev = !hasBoundWeeks || self.activeWeekIndex > 0;
        boolean canNext = !hasBoundWeeks || self.activeWeekIndex < self.bundle.weeks.size() - 1;

        String weekTitle = (curWeek != null && !curWeek.label.isEmpty())
                ? curWeek.label
                : M3eScheduleUi.formatConciseWeekRange(wc.weekStartIso);

        LinearLayout card = self.weekStrip.buildWeekStripCard(
                weekTitle,
                canPrev,
                canNext,
                v -> shiftWeek(-1),
                v -> shiftWeek(1),
                wc.weekStartIso,
                wc.todayIso,
                self.selectedDateIso,
                !(self.viewMode == M3eScheduleScreen.VIEW_MODE_AGENDA && self.agendaAllWeek),
                dayIso -> {
                    List<TdtuM3eModels.ScheduleClassItem> filteredDay =
                            wc.filteredWeekMap.get(TdtuTodayScheduleEngine.isoDateToTdtuThu(dayIso));
                    return filteredDay != null ? Math.min(3, filteredDay.size()) : 0;
                },
                dayIso -> {
                    if (self.viewMode == M3eScheduleScreen.VIEW_MODE_GRID) {
                        self.selectedDateIso = dayIso;
                        self.loader.renderBodyPreservingScroll();
                    } else {
                        if (!self.agendaAllWeek && dayIso.equals(self.selectedDateIso)) {
                            self.agendaAllWeek = true;
                            self.lastSelectedDayAnimKey = "";
                        } else {
                            self.selectedDateIso = dayIso;
                            self.agendaAllWeek = false;
                        }
                        self.renderBody(M3eScheduleScreen.ANIM_STAGGER_AGENDA);
                    }
                }
        );
        self.bodyCol.addView(card, M3eComponents.matchWrap());
    }

    private void renderTimetableContextActionBar(TdtuM3eModels.WeekData curWeek, M3eScheduleScreen.WeekContext wc) {
        boolean land = M3eComponents.isCompactLandscape(self.ctx);
        LinearLayout bar = M3eComponents.hRow(self.ctx);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setMinimumHeight(M3eComponents.dp(self.ctx, 48));

        boolean showTodayJump = !wc.todayIso.equals(self.selectedDateIso)
                || (curWeek != null && self.bundle != null
                    && TdtuM3eModels.findWeekIndexForDate(self.bundle.weeks, wc.todayIso) != self.activeWeekIndex);

        if (self.viewMode == M3eScheduleScreen.VIEW_MODE_AGENDA) {
            boolean stack = !land && showTodayJump && self.header.isNarrowPortrait();
            LinearLayout scopeGroup = self.weekStrip.buildM3eConnectedGroup();
            self.weekStrip.addM3eConnectedSegment(
                    scopeGroup,
                    TdtuM3eStrings.get("schedule_scope_day"),
                    null,
                    !self.agendaAllWeek,
                    !self.agendaAllWeek ? self.scheme.primaryContainer : self.scheme.surfaceContainerHigh,
                    !self.agendaAllWeek ? self.scheme.onPrimaryContainer : self.scheme.onSurfaceVariant,
                    1f,
                    10,
                    0,
                    2,
                    v -> {
                        if (self.agendaAllWeek) {
                            self.agendaAllWeek = false;
                            self.renderBody(M3eScheduleScreen.ANIM_STAGGER_AGENDA);
                        }
                    }
            );
            self.weekStrip.addM3eConnectedSegment(
                    scopeGroup,
                    TdtuM3eStrings.get("schedule_all_week"),
                    null,
                    self.agendaAllWeek,
                    self.agendaAllWeek ? self.scheme.primaryContainer : self.scheme.surfaceContainerHigh,
                    self.agendaAllWeek ? self.scheme.onPrimaryContainer : self.scheme.onSurfaceVariant,
                    1f,
                    10,
                    1,
                    2,
                    v -> {
                        if (!self.agendaAllWeek) {
                            self.agendaAllWeek = true;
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

            if (showTodayJump) {
                FrameLayout todayBtn = self.uiHelpers.buildTouchPill(
                        TdtuM3eStrings.get("today"),
                        null,
                        self.scheme.primaryContainer,
                        self.scheme.onPrimaryContainer,
                        Color.TRANSPARENT,
                        10,
                        v -> jumpTimetableToToday(wc.todayIso)
                );
                LinearLayout.LayoutParams todayLp = new LinearLayout.LayoutParams(M3eScheduleScreen.WRAP, M3eScheduleScreen.WRAP);
                todayLp.leftMargin = M3eComponents.dp(self.ctx, 6);
                bar.addView(todayBtn, todayLp);
                if (!self.lastTimetableTodayJumpShown) {
                    todayBtn.setVisibility(View.INVISIBLE);
                    M3eMotion.animateReveal(todayBtn, true, -6f, null);
                }
            }
            self.lastTimetableTodayJumpShown = showTodayJump;
            if (!land) {
                self.header.attachViewToggleTo(bar, M3eComponents.dp(self.ctx, 6));
            }
        } else {
            if (land) {
                boolean hasBoundWeeks = self.bundle != null && !self.bundle.weeks.isEmpty() && self.activeWeekIndex >= 0;
                boolean canPrev = !hasBoundWeeks || self.activeWeekIndex > 0;
                boolean canNext = !hasBoundWeeks || self.activeWeekIndex < self.bundle.weeks.size() - 1;
                LinearLayout navGroup = self.weekStrip.buildInlineWeekNavGroup(
                        wc.weekStartIso, canPrev, canNext, v -> shiftWeek(-1), v -> shiftWeek(1));
                LinearLayout.LayoutParams navLp = M3eComponents.wrapWrap();
                navLp.rightMargin = M3eComponents.dp(self.ctx, 8);
                bar.addView(navGroup, navLp);
            }
            LinearLayout gridGroup = self.weekStrip.buildM3eConnectedGroup();
            if (showTodayJump) {
                self.weekStrip.addM3eConnectedSegment(
                        gridGroup,
                        TdtuM3eStrings.get("today"),
                        null,
                        false,
                        self.scheme.primaryContainer,
                        self.scheme.onPrimaryContainer,
                        1f,
                        10,
                        0,
                        2,
                        v -> jumpTimetableToToday(wc.todayIso)
                );
                if (!self.lastTimetableTodayJumpShown) {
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
            self.lastTimetableTodayJumpShown = showTodayJump;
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
    }

    private void jumpTimetableToToday(String todayIso) {
        String prevMonday = self.uiHelpers.resolveWeekMondayIso(self.uiHelpers.getActiveWeekData(), self.selectedDateIso);
        String nextMonday = M3eScheduleUi.mondayOfIso(todayIso);
        int anim = M3eScheduleScreen.ANIM_STAGGER_AGENDA;
        if (prevMonday != null && nextMonday != null && !prevMonday.equals(nextMonday)) {
            anim = nextMonday.compareTo(prevMonday) > 0 ? M3eScheduleScreen.ANIM_WEEK_NEXT : M3eScheduleScreen.ANIM_WEEK_PREV;
            self.fsScrollY = 0;
        }
        self.selectedDateIso = todayIso;
        self.widgetTimetableDateIso = todayIso;
        self.widgetShowCancelled = false;
        self.agendaAllWeek = false;
        self.loader.syncActiveWeekToSelectedDate();
        self.renderBody(anim);
        if (self.gridFullscreen) {
            self.fullscreenGrid.renderFullscreenOverlay();
        }
    }

    void shiftWeek(int deltaWeeks) {
        if (self.bundle != null && !self.bundle.weeks.isEmpty() && self.activeWeekIndex >= 0) {
            int nextIdx = Math.max(0, Math.min(self.bundle.weeks.size() - 1, self.activeWeekIndex + deltaWeeks));
            if (nextIdx == self.activeWeekIndex) {
                return;
            }
            self.activeWeekIndex = nextIdx;
            self.fsScrollY = 0;
            TdtuM3eModels.WeekData w = self.bundle.weeks.get(nextIdx);
            if (w != null && !w.startIso.isEmpty()) {
                self.selectedDateIso = w.startIso;
            }
            self.renderBody(deltaWeeks >= 0 ? M3eScheduleScreen.ANIM_WEEK_NEXT : M3eScheduleScreen.ANIM_WEEK_PREV);
            if (self.gridFullscreen) {
                self.fullscreenGrid.renderFullscreenOverlay();
            }
            return;
        }
        String shifted = TdtuM3eModels.addDaysToIsoDate(self.selectedDateIso, deltaWeeks * 7);
        if (shifted != null) {
            self.selectedDateIso = shifted;
            self.fsScrollY = 0;
            // No snapping into the term: that could move against the arrow.
            self.activeWeekIndex = self.bundle == null
                    ? -1
                    : TdtuM3eModels.findWeekIndexForDate(self.bundle.weeks, shifted);
            self.renderBody(deltaWeeks >= 0 ? M3eScheduleScreen.ANIM_WEEK_NEXT : M3eScheduleScreen.ANIM_WEEK_PREV);
            if (self.gridFullscreen) {
                self.fullscreenGrid.renderFullscreenOverlay();
            }
        }
    }
}
