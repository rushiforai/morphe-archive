package me.toidicakhia.extension.tdtu.m3e.screens;

import android.view.View;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import me.toidicakhia.extension.tdtu.TdtuRuntimeConfig;
import me.toidicakhia.extension.tdtu.TdtuTodayScheduleEngine;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/** Loads timetable and exam data for the schedule screen. */
final class M3eScheduleLoader {
    private final M3eScheduleScreen self;

    M3eScheduleLoader(M3eScheduleScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Data Loading
    // -------------------------------------------------------------------------

    void syncRefreshBar() {
        if (self.refreshBar == null) {
            return;
        }
        boolean show = (self.section != M3eScheduleScreen.SECTION_EXAMS && self.loadingTimetable && self.bundle != null)
                || (self.section == M3eScheduleScreen.SECTION_EXAMS && self.loadingExams && !self.exams.isEmpty());
        self.refreshBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    void renderBodyPreservingScroll() {
        final int savedY = self.scrollView != null ? self.scrollView.getScrollY() : 0;
        self.renderBody(M3eScheduleScreen.ANIM_NONE);
        if (self.gridFullscreen) {
            self.fullscreenGrid.renderFullscreenOverlay();
        }
        if (savedY > 0 && self.scrollView != null) {
            if (self.pendingScrollRestore != null) {
                self.scrollView.removeCallbacks(self.pendingScrollRestore);
            }
            self.pendingScrollRestore = () -> {
                self.pendingScrollRestore = null;
                if (self.scrollView != null) {
                    self.scrollView.scrollTo(0, savedY);
                }
            };
            self.scrollView.post(self.pendingScrollRestore);
        }
    }

    void ensureTimetableForExams() {
        if (!TdtuM3eSession.isLoggedIn() || self.bundle != null || self.loadingTimetable || self.triedTimetableForExams) {
            return;
        }
        self.triedTimetableForExams = true;
        loadTimetable(false);
    }

    void loadTimetable(boolean force) {
        final int gen = ++self.ttGen;
        final int acctGen = self.dataGeneration;
        self.loadingTimetable = true;
        self.timetableError = null;
        self.timetableStaleError = "";
        if (self.section != M3eScheduleScreen.SECTION_EXAMS) {
            if (self.bundle == null) {
                self.renderBody(M3eScheduleScreen.ANIM_NONE);
            } else {
                syncRefreshBar();
            }
        }

        final TdtuM3eModels.TermData requestedTerm = self.manualTermOverride ? self.activeTerm : null;
        TdtuM3eApiClient.Callback<TdtuM3eModels.ApiResult<TdtuM3eModels.TimetableBundle>> cb = result -> {
            if (gen != self.ttGen || acctGen != self.dataGeneration) {
                return;
            }
            self.loadingTimetable = false;
            boolean wasMajorSwitch = self.pendingMajorSwitchToast;
            self.pendingMajorSwitchToast = false;
            syncRefreshBar();
            if (result != null && result.ok && result.data != null) {
                self.bundle = result.data;
                self.showingCachedTimetable = result.fromCache;
                self.timetableStaleError = result.isStaleFallback() ? result.staleError : "";
                if (force && result.isStaleFallback() && self.section != M3eScheduleScreen.SECTION_EXAMS && self.host != null) {
                    self.host.showToast(result.staleError);
                }
                self.terms = new ArrayList<>(self.bundle.terms);
                if (!self.manualTermOverride || self.activeTerm == null) {
                    if (self.bundle.activeTerm != null) {
                        self.activeTerm = self.bundle.activeTerm;
                    }
                }
                if (self.selectedMajor == 2 && !self.bundle.classes.isEmpty()) {
                    self.hasSecondMajorClasses = true;
                }
                syncActiveWeekToSelectedDate();
                self.timetableError = null;
                renderBodyPreservingScroll();
            } else if (result != null && !result.ok) {
                self.timetableError = result.errorMessage;
                if (self.section != M3eScheduleScreen.SECTION_EXAMS) {
                    if (self.bundle != null) {
                        if (self.host != null && (force || wasMajorSwitch)) {
                            self.host.showToast(self.timetableError);
                        }
                    } else {
                        if (self.host != null && wasMajorSwitch) {
                            self.host.showToast(self.timetableError);
                        }
                        self.renderBody(M3eScheduleScreen.ANIM_NONE);
                    }
                }
            } else if (self.bundle == null && self.section != M3eScheduleScreen.SECTION_EXAMS) {
                self.renderBody(M3eScheduleScreen.ANIM_NONE);
            }
        };

        if (self.selectedMajor == 0) {
            self.api.getTimetableBothMajors(requestedTerm, force, cb);
        } else {
            self.api.getTimetable(requestedTerm, self.selectedMajor, force, cb);
        }

        self.api.getProfile(false, pRes -> {
            if (gen != self.ttGen || acctGen != self.dataGeneration) {
                return;
            }
            if (pRes != null && pRes.ok && pRes.data != null
                    && pRes.data.hasDualMajor() && !self.hasSecondMajorClasses) {
                self.hasSecondMajorClasses = true;
                if (self.section != M3eScheduleScreen.SECTION_EXAMS) {
                    renderBodyPreservingScroll();
                }
            }
        });
    }

    void loadExams(boolean force) {
        final int gen = ++self.examGen;
        final int acctGen = self.dataGeneration;
        self.loadingExams = true;
        self.examsError = null;
        self.examsStaleError = "";
        self.examsLoadedOnce = true;
        if (self.exams.isEmpty()) {
            if (self.section == M3eScheduleScreen.SECTION_EXAMS) {
                self.renderBody(M3eScheduleScreen.ANIM_NONE);
            }
        } else {
            syncRefreshBar();
        }

        self.api.getExamTerms(force, termsRes -> {
            if (gen != self.examGen || acctGen != self.dataGeneration) {
                return;
            }
            if (termsRes == null || !termsRes.ok) {
                self.loadingExams = false;
                self.examsError = termsRes != null ? termsRes.errorMessage : TdtuM3eStrings.get("error_generic");
                syncRefreshBar();
                if (self.section == M3eScheduleScreen.SECTION_EXAMS) {
                    if (!self.exams.isEmpty()) {
                        if (self.host != null && force) {
                            self.host.showToast(self.examsError);
                        }
                    } else {
                        self.renderBody(M3eScheduleScreen.ANIM_NONE);
                    }
                }
                return;
            }
            final String termsStale = termsRes.isStaleFallback() ? termsRes.staleError : "";
            if (termsRes.data == null || termsRes.data.isEmpty()) {
                self.loadingExams = false;
                self.examTerms = new ArrayList<>();
                self.exams = new ArrayList<>();
                self.pendingExamDateIso = null;
                self.showingCachedExams = termsRes.fromCache;
                self.examsStaleError = termsStale;
                if (force && !termsStale.isEmpty() && self.section == M3eScheduleScreen.SECTION_EXAMS && self.host != null) {
                    self.host.showToast(termsStale);
                }
                self.examSection.recomputeExamWeekBounds();
                syncRefreshBar();
                if (self.section == M3eScheduleScreen.SECTION_EXAMS) {
                    renderBodyPreservingScroll();
                }
                return;
            }
            self.examTerms = new ArrayList<>(termsRes.data);
            if (!self.manualExamTermOverride || self.activeExamTerm == null) {
                self.activeExamTerm = resolveAutoExamTerm(self.examTerms);
            }
            if (self.activeExamTerm == null) {
                self.loadingExams = false;
                syncRefreshBar();
                if (self.section == M3eScheduleScreen.SECTION_EXAMS) {
                    renderBodyPreservingScroll();
                }
                return;
            }
            self.api.getExams(self.activeExamTerm.termId, force, exRes -> {
                if (gen != self.examGen || acctGen != self.dataGeneration) {
                    return;
                }
                self.loadingExams = false;
                syncRefreshBar();
                if (exRes != null && exRes.ok && exRes.data != null) {
                    String loadedTermId = self.activeExamTerm != null && self.activeExamTerm.termId != null
                            ? self.activeExamTerm.termId
                            : "";
                    boolean termChanged = self.lastLoadedExamTermId == null || !loadedTermId.equals(self.lastLoadedExamTermId);
                    self.lastLoadedExamTermId = loadedTermId;
                    self.showingCachedExams = termsRes.fromCache || exRes.fromCache;
                    String exStale = exRes.isStaleFallback() ? exRes.staleError : termsStale;
                    self.examsStaleError = exStale;
                    if (force && !exStale.isEmpty() && self.section == M3eScheduleScreen.SECTION_EXAMS && self.host != null) {
                        self.host.showToast(exStale);
                    }
                    self.exams = new ArrayList<>(exRes.data);
                    if (termChanged) {
                        self.examWeekMondayIso = null;
                        self.selectedExamDateIso = null;
                        self.fsScrollY = 0;
                        self.examGridAnimateEntrance = true;
                    }
                    String pending = self.pendingExamDateIso;
                    if (pending != null) {
                        self.examWeekMondayIso = M3eScheduleUi.mondayOfIso(pending);
                        self.selectedExamDateIso = pending;
                        // Old data may lack the exam; the fresh result that follows gets another try.
                        if (!exRes.interim || self.hasExamOn(pending)) {
                            self.pendingExamDateIso = null;
                        }
                    }
                    self.examSection.recomputeExamWeekBounds();
                    self.examsError = null;
                    renderBodyPreservingScroll();
                } else {
                    self.examsError = exRes != null ? exRes.errorMessage : TdtuM3eStrings.get("error_generic");
                    if (self.section == M3eScheduleScreen.SECTION_EXAMS) {
                        if (!self.exams.isEmpty()) {
                            if (self.host != null && force) {
                                self.host.showToast(self.examsError);
                            }
                        } else {
                            self.renderBody(M3eScheduleScreen.ANIM_NONE);
                        }
                    }
                }
            });
        });
    }

    TdtuM3eModels.TermData resolveAutoTimetableTerm() {
        if (self.terms.isEmpty()) {
            return null;
        }
        List<TdtuM3eModels.WeekData> allWeeks = self.bundle != null ? self.bundle.weeks : Collections.<TdtuM3eModels.WeekData>emptyList();
        TdtuM3eModels.TermData resolved = TdtuM3eModels.selectActiveTerm(
                self.terms,
                allWeeks,
                TdtuTodayScheduleEngine.todayIsoDateVietnam(),
                TdtuRuntimeConfig.m3eDefaultSemester
        );
        return resolved != null ? resolved : self.terms.get(0);
    }

    TdtuM3eModels.TermData resolveAutoExamTerm(List<TdtuM3eModels.TermData> list) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        TdtuM3eModels.TermData resolved = TdtuM3eModels.selectActiveTerm(
                list,
                Collections.<TdtuM3eModels.WeekData>emptyList(),
                TdtuTodayScheduleEngine.todayIsoDateVietnam(),
                TdtuRuntimeConfig.m3eDefaultSemester
        );
        return resolved != null ? resolved : list.get(0);
    }

    void syncActiveWeekToSelectedDate() {
        if (self.bundle == null || self.bundle.weeks.isEmpty()) {
            self.activeWeekIndex = -1;
            return;
        }
        int matched = TdtuM3eModels.findWeekIndexForDate(self.bundle.weeks, self.selectedDateIso);
        if (matched >= 0) {
            self.activeWeekIndex = matched;
            return;
        }
        if (self.bundle.activeWeekIndex >= 0 && self.bundle.activeWeekIndex < self.bundle.weeks.size()) {
            self.activeWeekIndex = self.bundle.activeWeekIndex;
        } else {
            self.activeWeekIndex = 0;
        }
        TdtuM3eModels.WeekData resolved = self.bundle.weeks.get(self.activeWeekIndex);
        if (resolved != null && resolved.startIso != null && !resolved.startIso.isEmpty()) {
            String todayIso = TdtuTodayScheduleEngine.todayIsoDateVietnam();
            String endIso = (resolved.endIso != null && !resolved.endIso.isEmpty())
                    ? resolved.endIso
                    : TdtuM3eModels.addDaysToIsoDate(resolved.startIso, 6);
            if (todayIso != null && endIso != null
                    && todayIso.compareTo(resolved.startIso) >= 0
                    && todayIso.compareTo(endIso) <= 0) {
                self.selectedDateIso = todayIso;
            } else {
                self.selectedDateIso = resolved.startIso;
            }
        }
    }
}
