package me.toidicakhia.extension.tdtu.m3e.screens;

import android.view.View;

import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;

/**
 * Common lifecycle and host-navigation contract for all Material 3 Expressive primary screens.
 */
public interface M3eScreen {

    interface HostActions {
        void navigateToTab(int tabIndex);

        boolean handleBack();

        void openStudentIdPass();

        void openTuition();

        void openDrl();

        void openFullProfile();

        void openQrScanner();

        void openPortalWebView(String title, String url);

        void openPatchesSheet();

        void openClassicFlutter();

        void openLogin();

        void refreshAll();

        void showToast(String msg);

        /**
         * Opens Schedule: -1 = timetable with the saved layout, 0 = Agenda, 1 = Grid, 2 = Exams.
         */
        void scheduleSubView(int subMode);

        void openExamDate(String dateIso);

        /**
         * Opens the Notices tab focused on a filter: 0 = Important, 1 = All, 2 = Personal, 3 = News.
         */
        void openNoticesTab(int filterIndex);

        default void openNoticeItem(TdtuM3eModels.NoticeItem item) {
            openNoticesTab(0);
        }

        default void openNewsItem(TdtuM3eModels.NewsItem item) {
            openNoticesTab(3);
        }

        default void openSkillsLms() {
        }

        default void openHandbook() {
        }
    }

    View buildView();

    void onThemeChanged(M3eColorScheme scheme);

    void onDataUpdated();

    void resetForAccountChange();

    default void onHostPaused() {
    }

    boolean onBackPressed();

    void setBottomClearancePx(int px);

    void setTopInsetPx(int px);
}
