package me.toidicakhia.extension.tdtu.m3e.screens;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.ExamItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuScheduleAnalytics;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.ScheduleClassItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.TermData;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.TimetableBundle;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.WeekData;

class M3eScheduleWidgetRouteTest {
    private static final String OPENED = "2099-01-14";

    @Test
    void homeShortcutPreservesGridWhenReturningFromExams() {
        M3eScheduleScreen screen = new M3eScheduleScreen(null, null, null);
        screen.viewMode = M3eScheduleScreen.VIEW_MODE_GRID;
        screen.section = M3eScheduleScreen.SECTION_EXAMS;
        screen.setMode(M3eScheduleScreen.MODE_SAVED);
        assertEquals(M3eScheduleScreen.SECTION_TIMETABLE, screen.section);
        assertEquals(M3eScheduleScreen.VIEW_MODE_GRID, screen.viewMode);
    }

    @Test
    void malformedDateLeavesTheOpenScreenAlone() {
        M3eScheduleScreen screen = new M3eScheduleScreen(null, null, null);
        screen.gridFullscreen = true;
        screen.conflictsOnly = true;
        screen.searchQuery = "retained";

        screen.openDate("2099-02-30", true);

        assertTrue(screen.gridFullscreen);
        assertTrue(screen.conflictsOnly);
        assertEquals("retained", screen.searchQuery);
        assertEquals(M3eScheduleScreen.SECTION_TIMETABLE, screen.section);
    }

    @Test
    void unmatchedDateSurvivesCachedAndFreshTimetableSelections() {
        M3eScheduleScreen screen = new M3eScheduleScreen(null, null, null);
        screen.bundle = bundle("2098-12-15", "2098-12-21");
        screen.openDate(OPENED, false);
        assertEquals(OPENED, screen.selectedDateIso);
        assertEquals(-1, screen.activeWeekIndex);

        screen.bundle = bundle("2099-01-12", "2099-01-18");
        screen.loader.syncActiveWeekToSelectedDate();
        assertEquals(OPENED, screen.selectedDateIso);
        assertEquals(0, screen.activeWeekIndex);

        screen.bundle = bundle("2098-12-22", "2098-12-28");
        screen.loader.syncActiveWeekToSelectedDate();
        assertEquals(OPENED, screen.selectedDateIso);
        assertEquals(-1, screen.activeWeekIndex);
    }

    @Test
    void cancelledClassBypassesSavedFilterOnlyOnOpenedDay() {
        M3eScheduleScreen screen = new M3eScheduleScreen(null, null, null);
        screen.hideAbsent = true;
        screen.conflictsOnly = true;
        screen.searchQuery = "no match";
        screen.openDate(OPENED, false);

        assertTrue(screen.hideAbsent);
        assertTrue(screen.passesClassFilters(cancelled(OPENED), Set.of(), Map.of()));
        assertFalse(screen.passesClassFilters(cancelled("2099-01-15"), Set.of(), Map.of()));
        screen.agendaAllWeek = true;
        assertFalse(screen.passesClassFilters(cancelled(OPENED), Set.of(), Map.of()));
    }

    @Test
    void staleExamBoundsCannotMoveTheOpenedDateBeforeItLoads() {
        M3eScheduleScreen screen = new M3eScheduleScreen(null, null, null);
        screen.viewMode = M3eScheduleScreen.VIEW_MODE_GRID;
        screen.exams = new ArrayList<>(List.of(exam("2098-12-15", "08:00", 60)));
        screen.openDate(OPENED, true);
        screen.examSection.recomputeExamWeekBounds();
        assertEquals(OPENED, screen.selectedExamDateIso);
        assertEquals("2099-01-12", screen.examWeekMondayIso);

        screen.exams = new ArrayList<>(List.of(exam(OPENED, "", 60)));
        screen.examSection.recomputeExamWeekBounds();
        assertEquals(OPENED, screen.selectedExamDateIso);
        assertEquals(M3eScheduleScreen.VIEW_MODE_GRID, screen.viewMode);
    }

    @Test
    void hideAbsentChipEndsOnlyTheCancelledExceptionNotTheOpenedDay() {
        M3eScheduleScreen screen = new M3eScheduleScreen(null, null, null);
        screen.bundle = bundle("2098-12-15", "2098-12-21");
        screen.openDate(OPENED, false);

        screen.header.toggleHideAbsent(); // on
        screen.loader.syncActiveWeekToSelectedDate();

        assertEquals(OPENED, screen.selectedDateIso);
        assertEquals(-1, screen.activeWeekIndex);
        assertFalse(screen.passesClassFilters(cancelled(OPENED), Set.of(), Map.of()));
    }

    @Test
    void pickingATermReleasesTheOpenedDay() {
        for (String picked : List.of("0", M3eScheduleScreen.TERM_AUTO_VALUE)) {
            M3eScheduleScreen screen = new M3eScheduleScreen(null, null, null);
            screen.terms = new ArrayList<>(List.of(new TermData("1", "2098", "Term", false)));
            screen.openDate(OPENED, false);

            screen.timetable.onTermPicked(picked, false);
            screen.bundle = bundle("2098-12-15", "2098-12-21");
            screen.loader.syncActiveWeekToSelectedDate();

            assertEquals(0, screen.activeWeekIndex, picked);
        }
    }

    @Test
    void weekArrowsFromAnUnmatchedDayMoveSevenDays() {
        M3eScheduleScreen screen = new M3eScheduleScreen(null, null, null);
        screen.bundle = bundle("2098-12-15", "2098-12-21");
        screen.openDate(OPENED, false);

        screen.timetable.shiftWeek(1);

        assertEquals("2099-01-21", screen.selectedDateIso);
        assertEquals(-1, screen.activeWeekIndex);
    }

    @Test
    void loadedExamsOfANewTermKeepTheOpenedDay() {
        M3eScheduleScreen screen = new M3eScheduleScreen(null, null, null);
        screen.openDate(OPENED, true);

        screen.loader.applyExams(List.of(exam("2098-12-15", "08:00", 60)));

        assertEquals(OPENED, screen.selectedExamDateIso);
        assertEquals("2099-01-12", screen.examWeekMondayIso);
    }

    @Test
    void gridLayoutKeepsDatedExamsWithoutAPlottableTime() {
        ExamItem untimed = exam(OPENED, "", 60);
        ExamItem noEnd = exam(OPENED, "08:00", 0);
        TdtuScheduleAnalytics.ExamTimeGridLayout layout = TdtuScheduleAnalytics.computeExamTimeGridLayout(
                List.of(untimed, noEnd, exam("2099-01-21", "", 60), exam(OPENED, "08:00", 60)), "2099-01-12");

        assertEquals(List.of(untimed, noEnd), layout.untimedExams);
        assertEquals(1, layout.blocks.size());
        assertTrue(layout.datelessExams.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> layout.untimedExams.clear());
    }

    private static TimetableBundle bundle(String start, String end) {
        return new TimetableBundle(List.of(), List.of(new WeekData(1, start, end, "", "", "", "")),
                List.of(), null, 0);
    }

    private static ScheduleClassItem cancelled(String date) {
        return new ScheduleClassItem("101", "Class", "", "", "", 1, 2, "06:50", "08:30",
                date, 4, "absent", "", "");
    }

    private static ExamItem exam(String date, String start, int duration) {
        return new ExamItem("", "101", "Exam", "", "", date, "", 4, start, duration, "", "", "", "", 0);
    }
}
