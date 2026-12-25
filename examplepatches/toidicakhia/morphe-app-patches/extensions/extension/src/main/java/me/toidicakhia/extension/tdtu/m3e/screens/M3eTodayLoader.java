package me.toidicakhia.extension.tdtu.m3e.screens;

import android.os.SystemClock;
import android.text.TextUtils;
import java.util.ArrayList;
import me.toidicakhia.extension.tdtu.TdtuRuntimeConfig;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/** Loads the data shown on the Today screen. */
final class M3eTodayLoader {
    final M3eTodayScreen self;

    M3eTodayLoader(M3eTodayScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Data loading
    // -------------------------------------------------------------------------

    void triggerPullRefresh() {
        self.cancelPullRefreshCallbacks();
        final int activePullGen = ++self.pullRefreshGen;
        self.pullRefreshAnyOk = false;
        self.pullRefreshStartMs = SystemClock.elapsedRealtime();

        boolean loggedIn = TdtuM3eSession.isLoggedIn();
        boolean includeNews = TdtuRuntimeConfig.m3eShowNews;
        if (loggedIn) {
            // Profile + Timetable + Exams + DRL + Notices + Unread (+ optional News)
            self.pendingRefreshCount = 6 + (includeNews ? 1 : 0);
        } else {
            // Guest: optional News only
            self.pendingRefreshCount = includeNews ? 1 : 0;
        }

        if (self.pullRefreshLayout != null && !self.pullRefreshLayout.isRefreshing()) {
            self.pullRefreshLayout.setRefreshing(true);
        }

        if (self.rootFrame != null) {
            self.pullRefreshWatchdog = () -> {
                self.pullRefreshWatchdog = null;
                if (activePullGen != self.pullRefreshGen) {
                    return;
                }
                self.pendingRefreshCount = 0;
                finishPullRefresh(activePullGen, self.pullRefreshAnyOk);
            };
            self.rootFrame.postDelayed(self.pullRefreshWatchdog, 12_000L);
        }

        if (self.pendingRefreshCount == 0) {
            finishPullRefresh(activePullGen, true);
            return;
        }

        loadData(true, activePullGen);
    }

    private void onPullRefreshLegFinished(int activePullGen, boolean ok) {
        if (activePullGen <= 0 || activePullGen != self.pullRefreshGen || self.pendingRefreshCount <= 0) {
            return;
        }
        if (ok) {
            self.pullRefreshAnyOk = true;
        }
        self.pendingRefreshCount--;
        if (self.pendingRefreshCount == 0) {
            finishPullRefresh(activePullGen, self.pullRefreshAnyOk);
        }
    }

    private void finishPullRefresh(int activePullGen, boolean success) {
        if (activePullGen != self.pullRefreshGen) {
            return;
        }
        self.cancelPullRefreshCallbacks();
        long elapsed = self.pullRefreshStartMs > 0L ? Math.max(0L, SystemClock.elapsedRealtime() - self.pullRefreshStartMs) : 450L;
        long remaining = Math.max(0L, 450L - elapsed);
        if (remaining <= 0L || self.rootFrame == null) {
            self.pullRefreshGen++;
            if (self.pullRefreshLayout != null) {
                self.pullRefreshLayout.completeRefresh(success);
            }
            return;
        }
        self.pullRefreshSettleRunnable = () -> {
            self.pullRefreshSettleRunnable = null;
            if (activePullGen != self.pullRefreshGen) {
                return;
            }
            self.pullRefreshGen++;
            if (self.pullRefreshLayout != null) {
                self.pullRefreshLayout.completeRefresh(success);
            }
        };
        self.rootFrame.postDelayed(self.pullRefreshSettleRunnable, remaining);
    }

    void resetAllCachedFlags() {
        self.cachedProfile = false;
        self.cachedTimetable = false;
        self.cachedExams = false;
        self.cachedDrl = false;
        self.cachedNotices = false;
    }

    boolean hasCachedFallback() {
        return self.cachedProfile || self.cachedTimetable || self.cachedExams || self.cachedDrl || self.cachedNotices
                || !self.staleFallbackError.isEmpty();
    }

    void loadData(boolean force) {
        loadData(force, 0);
    }

    void loadData(boolean force, int activePullGen) {
        if (activePullGen <= 0 && self.pendingRefreshCount > 0) {
            self.cancelPullRefreshTracking();
        }
        final int gen = ++self.loadGeneration;
        boolean loggedIn = TdtuM3eSession.isLoggedIn();
        boolean includeNews = TdtuRuntimeConfig.m3eShowNews;
        self.lastShowNews = includeNews;

        if (!loggedIn) {
            self.timetableGen++;
            self.examsGen++;
            self.drlGen++;
            self.loadingTimetable = false;
            self.loadingExams = false;
            self.loadingDrl = false;
            self.loadingNotices = false;
            self.timetableError = null;
            if (includeNews) {
                loadNews(force, activePullGen);
            } else {
                self.newsGen++;
                self.loadingNews = false;
                self.newsError = null;
            }
            self.render();
            return;
        }

        self.loadingTimetable = true;
        self.loadingExams = true;
        self.loadingDrl = true;
        self.loadingNotices = true;
        self.timetableError = null;
        self.examsError = null;
        self.drlError = null;
        self.noticesError = null;
        resetAllCachedFlags();
        self.staleFallbackError = "";
        final boolean[] refreshErrorToastShown = new boolean[]{false};
        if (includeNews) {
            loadNews(force, activePullGen, refreshErrorToastShown);
        } else {
            self.newsGen++;
            self.loadingNews = false;
            self.newsError = null;
        }
        final boolean hasCachedData = self.profile != null || self.timetableBundle != null
                || !self.exams.isEmpty() || self.drlBundle != null || !self.importantNotices.isEmpty();
        if (self.timetableBundle == null && self.drlBundle == null && self.importantNotices.isEmpty()) {
            self.render();
        }

        // Profile
        self.api.getProfile(force, result -> {
            if (gen != self.loadGeneration) {
                onPullRefreshLegFinished(activePullGen, false);
                return;
            }
            boolean ok = result != null && result.ok && result.data != null;
            if (ok) {
                self.profile = result.data;
                self.cachedProfile = result.fromCache;
                recordStaleFallback(result, force, refreshErrorToastShown);
                scheduleRender();
            } else if (force && hasCachedData && (result == null || !result.ok)) {
                maybeShowRefreshErrorToast(refreshErrorToastShown, result);
            }
            onPullRefreshLegFinished(activePullGen, ok && !result.isStaleFallback());
        });

        loadTimetableAndExams(force, hasCachedData, refreshErrorToastShown, activePullGen);

        // DRL bundle (preferred term)
        loadDrl(force, hasCachedData, refreshErrorToastShown, activePullGen);

        // Important notices + unread badge
        self.api.getImportantNotices(force, result -> {
            if (gen != self.loadGeneration) {
                onPullRefreshLegFinished(activePullGen, false);
                return;
            }
            self.loadingNotices = false;
            boolean ok = result != null && result.ok && result.data != null;
            if (ok) {
                self.importantNotices = new ArrayList<>(result.data);
                self.noticesError = null;
                self.cachedNotices = result.fromCache;
                recordStaleFallback(result, force, refreshErrorToastShown);
            } else {
                self.noticesError = (result != null && !TextUtils.isEmpty(result.errorMessage))
                        ? result.errorMessage
                        : TdtuM3eStrings.get("error_generic");
                if (force && hasCachedData && (result == null || !result.ok)) {
                    maybeShowRefreshErrorToast(refreshErrorToastShown, result);
                }
            }
            scheduleRender();
            onPullRefreshLegFinished(activePullGen, ok && !result.isStaleFallback());
        });
        self.api.getUnreadNotificationCount(result -> {
            if (gen != self.loadGeneration) {
                onPullRefreshLegFinished(activePullGen, false);
                return;
            }
            boolean ok = result != null && result.ok && result.data != null;
            if (ok) {
                self.unreadCount = Math.max(0, result.data);
                recordStaleFallback(result, force, refreshErrorToastShown);
                scheduleRender();
            } else if (force && hasCachedData && (result == null || !result.ok)) {
                maybeShowRefreshErrorToast(refreshErrorToastShown, result);
            }
            onPullRefreshLegFinished(activePullGen, ok && !result.isStaleFallback());
        });
    }

    void loadNews(boolean force) {
        loadNews(force, 0);
    }

    void loadNews(boolean force, int activePullGen) {
        loadNews(force, activePullGen, null);
    }

    void loadNews(boolean force, int activePullGen, boolean[] refreshErrorToastShown) {
        if (!TdtuRuntimeConfig.m3eShowNews) {
            self.newsGen++;
            self.loadingNews = false;
            self.newsError = null;
            onPullRefreshLegFinished(activePullGen, false);
            return;
        }
        final int gen = ++self.newsGen;
        final boolean[] toastShown = refreshErrorToastShown != null
                ? refreshErrorToastShown : new boolean[]{false};
        self.loadingNews = true;
        self.newsError = null;
        self.api.getNews(6, 0, force, result -> {
            if (gen != self.newsGen || self.rootFrame == null) {
                onPullRefreshLegFinished(activePullGen, false);
                return;
            }
            self.loadingNews = false;
            boolean ok = result != null && result.ok && result.data != null;
            if (ok) {
                self.newsItems = new ArrayList<>(result.data);
                self.newsError = null;
                recordStaleFallback(result, force, toastShown);
            } else {
                self.newsError = (result != null && !TextUtils.isEmpty(result.errorMessage))
                        ? result.errorMessage
                        : TdtuM3eStrings.get("error_generic");
            }
            scheduleRender();
            onPullRefreshLegFinished(activePullGen, ok && !result.isStaleFallback());
        });
    }

    void loadDrl(
            boolean force, boolean hasCachedData, boolean[] refreshErrorToastShown, int activePullGen
    ) {
        final int dGen = ++self.drlGen;
        self.loadingDrl = true;
        self.drlError = null;
        self.cachedDrl = false;
        self.api.getDrlBundle(null, force, result -> {
            if (dGen != self.drlGen) {
                onPullRefreshLegFinished(activePullGen, false);
                return;
            }
            self.loadingDrl = false;
            boolean ok = result != null && result.ok && result.data != null;
            if (ok) {
                self.drlBundle = result.data;
                self.drlError = null;
                self.cachedDrl = result.fromCache;
                recordStaleFallback(result, force, refreshErrorToastShown);
            } else {
                self.drlError = (result != null && !TextUtils.isEmpty(result.errorMessage))
                        ? result.errorMessage
                        : TdtuM3eStrings.get("error_generic");
                if (force && hasCachedData && (result == null || !result.ok)) {
                    maybeShowRefreshErrorToast(refreshErrorToastShown, result);
                }
            }
            scheduleRender();
            onPullRefreshLegFinished(activePullGen, ok && !result.isStaleFallback());
        });
    }

    void loadTimetableAndExams(
            boolean force, boolean hasCachedData, boolean[] refreshErrorToastShown, int activePullGen
    ) {
        final int ttGen = ++self.timetableGen;
        final int exGen = ++self.examsGen;
        self.loadingTimetable = true;
        self.loadingExams = true;
        self.timetableError = null;
        self.examsError = null;
        self.cachedTimetable = false;
        self.cachedExams = false;

        // Timetable (both majors merged for accurate Today Hero)
        self.api.getTimetableBothMajors(null, force, result -> {
            if (ttGen != self.timetableGen) {
                onPullRefreshLegFinished(activePullGen, false);
                return;
            }
            self.loadingTimetable = false;
            boolean ok = result != null && result.ok && result.data != null;
            if (ok) {
                self.timetableBundle = result.data;
                self.timetableError = null;
                self.cachedTimetable = result.fromCache;
                recordStaleFallback(result, force, refreshErrorToastShown);
            } else {
                String err = (result != null && !TextUtils.isEmpty(result.errorMessage))
                        ? result.errorMessage
                        : TdtuM3eStrings.get("error_generic");
                if (self.timetableBundle == null) {
                    self.timetableError = err;
                } else if (force) {
                    maybeShowRefreshErrorToast(refreshErrorToastShown, err);
                }
            }
            scheduleRender();
            onPullRefreshLegFinished(activePullGen, ok && !result.isStaleFallback());
        });

        // Exams (preferred semester)
        self.api.getExamTerms(force, termsRes -> {
            if (exGen != self.examsGen) {
                onPullRefreshLegFinished(activePullGen, false);
                return;
            }
            if (termsRes == null || !termsRes.ok) {
                self.loadingExams = false;
                self.examsError = (termsRes != null && !TextUtils.isEmpty(termsRes.errorMessage))
                        ? termsRes.errorMessage
                        : TdtuM3eStrings.get("error_generic");
                if (force && hasCachedData) {
                    maybeShowRefreshErrorToast(refreshErrorToastShown, termsRes);
                }
                scheduleRender();
                onPullRefreshLegFinished(activePullGen, false);
                return;
            }
            if (termsRes.data == null || termsRes.data.isEmpty()) {
                self.loadingExams = false;
                self.exams.clear();
                self.examsError = null;
                recordStaleFallback(termsRes, force, refreshErrorToastShown);
                scheduleRender();
                onPullRefreshLegFinished(activePullGen, !termsRes.isStaleFallback());
                return;
            }
            recordStaleFallback(termsRes, force, refreshErrorToastShown);
            TdtuM3eModels.TermData chosen = M3eScreenKit.pickPreferredTerm(
                    termsRes.data, TdtuRuntimeConfig.m3eDefaultSemester);
            if (chosen == null) {
                self.loadingExams = false;
                self.exams.clear();
                self.examsError = null;
                scheduleRender();
                onPullRefreshLegFinished(activePullGen, !termsRes.isStaleFallback());
                return;
            }
            self.api.getExams(chosen.termId, force, examRes -> {
                if (exGen != self.examsGen) {
                    onPullRefreshLegFinished(activePullGen, false);
                    return;
                }
                self.loadingExams = false;
                boolean ok = examRes != null && examRes.ok && examRes.data != null;
                if (ok) {
                    self.exams = new ArrayList<>(examRes.data);
                    self.examsError = null;
                    self.cachedExams = termsRes.fromCache || examRes.fromCache;
                    recordStaleFallback(examRes, force, refreshErrorToastShown);
                } else {
                    self.examsError = (examRes != null && !TextUtils.isEmpty(examRes.errorMessage))
                            ? examRes.errorMessage
                            : TdtuM3eStrings.get("error_generic");
                    if (force && hasCachedData && (examRes == null || !examRes.ok)) {
                        maybeShowRefreshErrorToast(refreshErrorToastShown, examRes);
                    }
                }
                scheduleRender();
                onPullRefreshLegFinished(activePullGen, ok && !examRes.isStaleFallback());
            });
        });
    }

    private void recordStaleFallback(TdtuM3eModels.ApiResult<?> res, boolean force, boolean[] toastShown) {
        if (res != null && res.isStaleFallback()) {
            self.staleFallbackError = res.staleError;
            if (force) {
                maybeShowRefreshErrorToast(toastShown, res.staleError);
            }
        }
    }

    private void maybeShowRefreshErrorToast(boolean[] toastShown, TdtuM3eModels.ApiResult<?> res) {
        String msg = (res != null && !TextUtils.isEmpty(res.errorMessage))
                ? res.errorMessage
                : TdtuM3eStrings.get("error_generic");
        maybeShowRefreshErrorToast(toastShown, msg);
    }

    private void maybeShowRefreshErrorToast(boolean[] toastShown, String message) {
        if (toastShown[0] || self.host == null) {
            return;
        }
        toastShown[0] = true;
        String msg = !TextUtils.isEmpty(message) ? message : TdtuM3eStrings.get("error_generic");
        self.host.showToast(msg);
    }

    private void scheduleRender() {
        if (self.content == null || self.renderPosted) {
            return;
        }
        self.renderPosted = true;
        self.pendingRenderRunnable = () -> {
            self.pendingRenderRunnable = null;
            self.renderPosted = false;
            self.render();
        };
        self.content.post(self.pendingRenderRunnable);
    }
}
