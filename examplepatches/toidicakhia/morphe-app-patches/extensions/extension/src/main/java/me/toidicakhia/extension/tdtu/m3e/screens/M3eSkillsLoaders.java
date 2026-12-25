package me.toidicakhia.extension.tdtu.m3e.screens;

import static me.toidicakhia.extension.tdtu.m3e.data.TdtuText.isBlank;
import java.util.ArrayList;
import java.util.List;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.ApiResult;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsAnnouncement;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsAttendance;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsCourse;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsDocument;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsGroupMember;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsLesson;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsResult;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsSubject;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsSubmission;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsUnit;

/** Asynchronous data loaders for the skills screens. */
final class M3eSkillsLoaders {
    private final M3eSkillsRenderer self;

    M3eSkillsLoaders(M3eSkillsRenderer self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Async Data Loaders
    // -------------------------------------------------------------------------

    private int beginRefreshBatch(boolean force) {
        if (!force) {
            return -1;
        }
        return self.inRefreshBatch ? self.refreshBatchSeq : ++self.refreshBatchSeq;
    }

    private void maybeToastStaleFallback(ApiResult<?> result, int batchSeq) {
        if (batchSeq <= 0 || batchSeq == self.lastStaleToastBatchSeq || result == null || !result.isStaleFallback()) {
            return;
        }
        self.lastStaleToastBatchSeq = batchSeq;
        if (self.hostActions != null && !isBlank(result.staleError)) {
            self.hostActions.showToast(result.staleError);
        }
    }

    void loadHomeData(boolean force) {
        final int gen = self.dataGen;
        final int batchSeq = beginRefreshBatch(force);
        boolean startedBatch = force && !self.inRefreshBatch;
        if (startedBatch) {
            self.inRefreshBatch = true;
        }
        try {
            if (force || !self.newsLoaded) {
                self.newsLoading = true;
                self.newsError = "";
                TdtuSkillsApiClient.getInstance(self.activity).getTop5News(
                        force,
                        new TdtuM3eApiClient.Callback<ApiResult<List<SkillsAnnouncement>>>() {
                            @Override
                            public void onResult(ApiResult<List<SkillsAnnouncement>> result) {
                                if (gen != self.dataGen) {
                                    return;
                                }
                                self.newsLoading = false;
                                if (result != null && result.unauthorized401) {
                                    self.handleUnauthorizedIfNeeded(result);
                                    return;
                                }
                                if (result != null && result.ok && result.data != null) {
                                    self.announcements = new ArrayList<>(result.data);
                                    self.newsLoaded = true;
                                    self.newsFromCache = result.fromCache;
                                    self.newsError = "";
                                    maybeToastStaleFallback(result, batchSeq);
                                } else {
                                    self.newsError = M3eSkillsText.errMsg(result);
                                }
                                if (self.canUpdateUi(gen, M3eSkillsRenderer.VIEW_HOME, -1)) {
                                    self.renderCurrent(self.activeContainer);
                                }
                            }
                        }
                );
            }
            if (force || !self.coursesLoaded) {
                loadMyCourses(force);
            }
        } finally {
            if (startedBatch) {
                self.inRefreshBatch = false;
            }
        }
    }

    void loadCatalog(boolean force) {
        if (self.subjectsLoading && !force) {
            return;
        }
        final int gen = self.dataGen;
        final int batchSeq = beginRefreshBatch(force);
        self.subjectsLoading = true;
        self.subjectsError = "";
        TdtuSkillsApiClient.getInstance(self.activity).getSubjects(
                force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsSubject>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsSubject>> result) {
                        if (gen != self.dataGen) {
                            return;
                        }
                        self.subjectsLoading = false;
                        if (result != null && result.unauthorized401) {
                            self.handleUnauthorizedIfNeeded(result);
                            return;
                        }
                        if (result != null && result.ok && result.data != null) {
                            self.subjects = new ArrayList<>(result.data);
                            self.subjectsLoaded = true;
                            self.subjectsFromCache = result.fromCache;
                            self.subjectsError = "";
                            maybeToastStaleFallback(result, batchSeq);
                        } else {
                            self.subjectsError = M3eSkillsText.errMsg(result);
                        }
                        if (self.canUpdateUi(gen, M3eSkillsRenderer.VIEW_CATALOG, -1)) {
                            self.catalogView.populateCatalogList(false);
                        }
                    }
                }
        );
    }

    void loadMyCourses(boolean force) {
        if (self.coursesLoading && !force) {
            return;
        }
        final int gen = self.dataGen;
        final int batchSeq = beginRefreshBatch(force);
        self.coursesLoading = true;
        self.coursesError = "";
        TdtuSkillsApiClient.getInstance(self.activity).getMyCourses(
                force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsCourse>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsCourse>> result) {
                        if (gen != self.dataGen) {
                            return;
                        }
                        self.coursesLoading = false;
                        if (result != null && result.unauthorized401) {
                            self.handleUnauthorizedIfNeeded(result);
                            return;
                        }
                        if (result != null && result.ok && result.data != null) {
                            self.myCourses = new ArrayList<>(result.data);
                            self.coursesLoaded = true;
                            self.coursesFromCache = result.fromCache;
                            self.coursesError = "";
                            maybeToastStaleFallback(result, batchSeq);
                        } else {
                            self.coursesError = M3eSkillsText.errMsg(result);
                        }
                        if (self.canUpdateUi(gen, M3eSkillsRenderer.VIEW_HOME, -1) || self.canUpdateUi(gen, M3eSkillsRenderer.VIEW_MY_COURSES, -1)) {
                            self.renderCurrent(self.activeContainer);
                        }
                    }
                }
        );
    }

    void loadAggregatedAttendance(boolean force) {
        if (self.aggAttLoading && !force) {
            return;
        }
        final int gen = self.dataGen;
        final int batchSeq = beginRefreshBatch(force);
        self.aggAttLoading = true;
        self.aggAttError = "";
        TdtuSkillsApiClient.getInstance(self.activity).getAggregatedAttendance(
                force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsAttendance>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsAttendance>> result) {
                        if (gen != self.dataGen) {
                            return;
                        }
                        self.aggAttLoading = false;
                        if (result != null && result.unauthorized401) {
                            self.handleUnauthorizedIfNeeded(result);
                            return;
                        }
                        if (result != null && result.ok && result.data != null) {
                            self.aggregatedAttendance = new ArrayList<>(result.data);
                            self.aggAttLoaded = true;
                            self.aggAttFromCache = result.fromCache;
                            self.aggAttError = "";
                            maybeToastStaleFallback(result, batchSeq);
                        } else {
                            self.aggAttError = M3eSkillsText.errMsg(result);
                        }
                        if (self.canUpdateUi(gen, M3eSkillsRenderer.VIEW_ATTENDANCE, -1)) {
                            self.renderCurrent(self.activeContainer);
                        }
                    }
                }
        );
    }

    void loadCourseTab(int tab, boolean force) {
        if (self.selectedCourse == null || isBlank(self.selectedCourse.courseId)) {
            return;
        }
        String cid = self.selectedCourse.courseId;
        if (force && !self.inRefreshBatch) {
            self.refreshBatchSeq++;
        }
        boolean startedBatch = force && !self.inRefreshBatch;
        if (startedBatch) {
            self.inRefreshBatch = true;
        }
        try {
            switch (tab) {
                case M3eSkillsRenderer.TAB_ONLINE:
                    loadLessons(cid, force);
                    break;
                case M3eSkillsRenderer.TAB_RESULTS:
                    loadCourseResults(cid, force);
                    loadCourseSubmissions(cid, force);
                    break;
                case M3eSkillsRenderer.TAB_ATTENDANCE:
                    loadCourseAttendance(cid, force);
                    break;
                case M3eSkillsRenderer.TAB_REPORTS:
                    loadCourseSubmissions(cid, force);
                    loadSampleReports(cid, force);
                    break;
                case M3eSkillsRenderer.TAB_GROUP:
                    loadGroupRoster(cid, self.selectedCourse.groupId, force);
                    break;
                case M3eSkillsRenderer.TAB_INFO:
                    loadCourseDetailHeader(cid, force);
                    loadCourseRules(cid, force);
                    loadRefDocs(cid, force);
                    break;
                default:
                    break;
            }
        } finally {
            if (startedBatch) {
                self.inRefreshBatch = false;
            }
        }
    }

    void loadCourseDetailHeader(final String courseId, boolean force) {
        if (isBlank(courseId)) {
            return;
        }
        if (!force && courseId.equals(self.detailCourseId) && (self.detailCourse != null || self.detailLoading)) {
            return;
        }
        final int gen = self.dataGen;
        final int batchSeq = beginRefreshBatch(force);
        self.detailCourseId = courseId;
        self.detailLoading = true;
        self.detailError = "";
        TdtuSkillsApiClient.getInstance(self.activity).getCourseDetail(
                courseId, force,
                new TdtuM3eApiClient.Callback<ApiResult<SkillsCourse>>() {
                    @Override
                    public void onResult(ApiResult<SkillsCourse> result) {
                        if (gen != self.dataGen || !courseId.equals(self.detailCourseId)) {
                            return;
                        }
                        self.detailLoading = false;
                        if (result != null && result.unauthorized401) {
                            self.handleUnauthorizedIfNeeded(result);
                            return;
                        }
                        if (result != null && result.ok && result.data != null) {
                            self.detailCourse = result.data;
                            self.detailFromCache = result.fromCache;
                            self.detailError = "";
                            maybeToastStaleFallback(result, batchSeq);
                        } else {
                            self.detailError = M3eSkillsText.errMsg(result);
                        }
                        if (self.canUpdateUi(gen, M3eSkillsRenderer.VIEW_COURSE_DETAIL, -1)) {
                            self.renderCurrent(self.activeContainer);
                        }
                    }
                }
        );
    }

    void loadCourseRules(final String courseId, boolean force) {
        if (isBlank(courseId)) {
            return;
        }
        if (!force && courseId.equals(self.rulesCourseId) && (!isBlank(self.rulesHtml) || self.rulesLoading)) {
            return;
        }
        final int gen = self.dataGen;
        final int batchSeq = beginRefreshBatch(force);
        self.rulesCourseId = courseId;
        self.rulesLoading = true;
        self.rulesError = "";
        TdtuSkillsApiClient.getInstance(self.activity).getCourseRules(
                courseId, force,
                new TdtuM3eApiClient.Callback<ApiResult<String>>() {
                    @Override
                    public void onResult(ApiResult<String> result) {
                        if (gen != self.dataGen || !courseId.equals(self.rulesCourseId)) {
                            return;
                        }
                        self.rulesLoading = false;
                        if (result != null && result.unauthorized401) {
                            self.handleUnauthorizedIfNeeded(result);
                            return;
                        }
                        if (result != null && result.ok && result.data != null) {
                            self.rulesHtml = result.data;
                            self.rulesFromCache = result.fromCache;
                            self.rulesError = "";
                            maybeToastStaleFallback(result, batchSeq);
                        } else {
                            self.rulesError = M3eSkillsText.errMsg(result);
                        }
                        if (self.canUpdateUi(gen, M3eSkillsRenderer.VIEW_COURSE_DETAIL, -1) && self.selectedTab == M3eSkillsRenderer.TAB_INFO) {
                            self.renderCurrent(self.activeContainer);
                        }
                    }
                }
        );
    }

    private void loadCourseResults(final String courseId, boolean force) {
        if (isBlank(courseId)) {
            return;
        }
        if (!force && courseId.equals(self.resultsCourseId) && (self.resultsLoaded || self.resultsLoading)) {
            return;
        }
        final int gen = self.dataGen;
        final int batchSeq = beginRefreshBatch(force);
        self.resultsCourseId = courseId;
        self.resultsLoading = true;
        self.resultsError = "";
        TdtuSkillsApiClient.getInstance(self.activity).getCourseResults(
                courseId, force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsResult>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsResult>> result) {
                        if (gen != self.dataGen || !courseId.equals(self.resultsCourseId)) {
                            return;
                        }
                        self.resultsLoading = false;
                        if (result != null && result.unauthorized401) {
                            self.handleUnauthorizedIfNeeded(result);
                            return;
                        }
                        if (result != null && result.ok) {
                            self.courseResult = (result.data != null && !result.data.isEmpty())
                                    ? result.data.get(0) : null;
                            self.resultsLoaded = true;
                            self.resultsFromCache = result.fromCache;
                            self.resultsError = "";
                            maybeToastStaleFallback(result, batchSeq);
                        } else {
                            self.resultsError = M3eSkillsText.errMsg(result);
                        }
                        if (self.canUpdateUi(gen, M3eSkillsRenderer.VIEW_COURSE_DETAIL, -1) && self.selectedTab == M3eSkillsRenderer.TAB_RESULTS) {
                            self.renderCurrent(self.activeContainer);
                        }
                    }
                }
        );
    }

    void loadCourseAttendance(final String courseId, boolean force) {
        if (isBlank(courseId)) {
            return;
        }
        if (!force && courseId.equals(self.courseAttCourseId) && (self.courseAttLoaded || self.courseAttLoading)) {
            return;
        }
        final int gen = self.dataGen;
        final int batchSeq = beginRefreshBatch(force);
        self.courseAttCourseId = courseId;
        self.courseAttLoading = true;
        self.courseAttError = "";
        TdtuSkillsApiClient.getInstance(self.activity).getCourseAttendance(
                courseId, force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsAttendance>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsAttendance>> result) {
                        if (gen != self.dataGen || !courseId.equals(self.courseAttCourseId)) {
                            return;
                        }
                        self.courseAttLoading = false;
                        if (result != null && result.unauthorized401) {
                            self.handleUnauthorizedIfNeeded(result);
                            return;
                        }
                        if (result != null && result.ok && result.data != null) {
                            self.courseAttendance = new ArrayList<>(result.data);
                            self.courseAttLoaded = true;
                            self.courseAttFromCache = result.fromCache;
                            self.courseAttError = "";
                            maybeToastStaleFallback(result, batchSeq);
                        } else {
                            self.courseAttError = M3eSkillsText.errMsg(result);
                        }
                        if (self.canUpdateUi(gen, M3eSkillsRenderer.VIEW_COURSE_DETAIL, -1) && self.selectedTab == M3eSkillsRenderer.TAB_ATTENDANCE) {
                            self.renderCurrent(self.activeContainer);
                        }
                    }
                }
        );
    }

    void loadCourseSubmissions(final String courseId, boolean force) {
        if (isBlank(courseId)) {
            return;
        }
        if (!force && courseId.equals(self.submissionsCourseId) && (self.submissionsLoaded || self.submissionsLoading)) {
            return;
        }
        final int gen = self.dataGen;
        final int batchSeq = beginRefreshBatch(force);
        self.submissionsCourseId = courseId;
        self.submissionsLoading = true;
        self.submissionsError = "";
        TdtuSkillsApiClient.getInstance(self.activity).getCourseSubmissions(
                courseId, force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsSubmission>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsSubmission>> result) {
                        if (gen != self.dataGen || !courseId.equals(self.submissionsCourseId)) {
                            return;
                        }
                        self.submissionsLoading = false;
                        if (result != null && result.unauthorized401) {
                            self.handleUnauthorizedIfNeeded(result);
                            return;
                        }
                        if (result != null && result.ok && result.data != null) {
                            self.submissions = new ArrayList<>(result.data);
                            self.submissionsLoaded = true;
                            self.submissionsFromCache = result.fromCache;
                            self.submissionsError = "";
                            maybeToastStaleFallback(result, batchSeq);
                        } else {
                            self.submissionsError = M3eSkillsText.errMsg(result);
                        }
                        if (self.canUpdateUi(gen, M3eSkillsRenderer.VIEW_COURSE_DETAIL, -1)
                                && (self.selectedTab == M3eSkillsRenderer.TAB_REPORTS || self.selectedTab == M3eSkillsRenderer.TAB_RESULTS)) {
                            self.renderCurrent(self.activeContainer);
                        }
                    }
                }
        );
    }

    private void loadSampleReports(final String courseId, boolean force) {
        if (isBlank(courseId)) {
            return;
        }
        if (!force && courseId.equals(self.sampleReportsCourseId) && (self.sampleReportsLoaded || self.sampleReportsLoading)) {
            return;
        }
        final int gen = self.dataGen;
        final int batchSeq = beginRefreshBatch(force);
        self.sampleReportsCourseId = courseId;
        self.sampleReportsLoading = true;
        TdtuSkillsApiClient.getInstance(self.activity).getSampleReports(
                courseId, force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsDocument>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsDocument>> result) {
                        if (gen != self.dataGen || !courseId.equals(self.sampleReportsCourseId)) {
                            return;
                        }
                        self.sampleReportsLoading = false;
                        if (result != null && result.ok && result.data != null) {
                            self.sampleReports = new ArrayList<>(result.data);
                            self.sampleReportsLoaded = true;
                            maybeToastStaleFallback(result, batchSeq);
                        }
                        if (self.canUpdateUi(gen, M3eSkillsRenderer.VIEW_COURSE_DETAIL, -1) && self.selectedTab == M3eSkillsRenderer.TAB_REPORTS) {
                            self.renderCurrent(self.activeContainer);
                        }
                    }
                }
        );
    }

    private void loadRefDocs(final String courseId, boolean force) {
        if (isBlank(courseId)) {
            return;
        }
        if (!force && courseId.equals(self.refDocsCourseId) && (self.refDocsLoaded || self.refDocsLoading)) {
            return;
        }
        final int gen = self.dataGen;
        final int batchSeq = beginRefreshBatch(force);
        self.refDocsCourseId = courseId;
        self.refDocsLoading = true;
        TdtuSkillsApiClient.getInstance(self.activity).getReferenceDocs(
                courseId, force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsDocument>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsDocument>> result) {
                        if (gen != self.dataGen || !courseId.equals(self.refDocsCourseId)) {
                            return;
                        }
                        self.refDocsLoading = false;
                        if (result != null && result.ok && result.data != null) {
                            self.refDocs = new ArrayList<>(result.data);
                            self.refDocsLoaded = true;
                            maybeToastStaleFallback(result, batchSeq);
                        }
                        if (self.canUpdateUi(gen, M3eSkillsRenderer.VIEW_COURSE_DETAIL, -1) && self.selectedTab == M3eSkillsRenderer.TAB_INFO) {
                            self.renderCurrent(self.activeContainer);
                        }
                    }
                }
        );
    }

    void loadGroupRoster(final String courseId, final String groupId, boolean force) {
        if (isBlank(courseId)) {
            return;
        }
        final String key = courseId + "|" + M3eSkillsText.safeStr(groupId);
        if (!force && key.equals(self.groupRosterKey) && (self.groupLoaded || self.groupLoading)) {
            return;
        }
        final int gen = self.dataGen;
        final int batchSeq = beginRefreshBatch(force);
        self.groupRosterKey = key;
        self.groupLoading = true;
        self.groupError = "";
        TdtuSkillsApiClient.getInstance(self.activity).getGroupRoster(
                courseId, M3eSkillsText.safeStr(groupId), force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsGroupMember>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsGroupMember>> result) {
                        if (gen != self.dataGen || !key.equals(self.groupRosterKey)) {
                            return;
                        }
                        self.groupLoading = false;
                        if (result != null && result.unauthorized401) {
                            self.handleUnauthorizedIfNeeded(result);
                            return;
                        }
                        if (result != null && result.ok && result.data != null) {
                            self.groupMembers = new ArrayList<>(result.data);
                            self.groupLoaded = true;
                            self.groupFromCache = result.fromCache;
                            self.groupError = "";
                            maybeToastStaleFallback(result, batchSeq);
                        } else {
                            self.groupError = M3eSkillsText.errMsg(result);
                        }
                        if (self.canUpdateUi(gen, M3eSkillsRenderer.VIEW_COURSE_DETAIL, -1) && self.selectedTab == M3eSkillsRenderer.TAB_GROUP) {
                            self.renderCurrent(self.activeContainer);
                        }
                    }
                }
        );
    }

    void loadLessons(final String courseId, boolean force) {
        if (isBlank(courseId)) {
            return;
        }
        if (!force && courseId.equals(self.lessonsCourseId) && (self.lessonsLoaded || self.lessonsLoading)) {
            return;
        }
        final int gen = self.dataGen;
        final int batchSeq = beginRefreshBatch(force);
        self.lessonsCourseId = courseId;
        self.lessonsLoading = true;
        self.lessonsError = "";
        TdtuSkillsApiClient.getInstance(self.activity).getLessons(
                courseId, force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsLesson>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsLesson>> result) {
                        if (gen != self.dataGen || !courseId.equals(self.lessonsCourseId)) {
                            return;
                        }
                        self.lessonsLoading = false;
                        if (result != null && result.unauthorized401) {
                            self.handleUnauthorizedIfNeeded(result);
                            return;
                        }
                        if (result != null && result.ok && result.data != null) {
                            self.lessons = new ArrayList<>(result.data);
                            self.lessonsLoaded = true;
                            self.lessonsFromCache = result.fromCache;
                            self.lessonsError = "";
                            maybeToastStaleFallback(result, batchSeq);
                        } else {
                            self.lessonsError = M3eSkillsText.errMsg(result);
                        }
                        if (self.canUpdateUi(gen, M3eSkillsRenderer.VIEW_COURSE_DETAIL, -1) && self.selectedTab == M3eSkillsRenderer.TAB_ONLINE) {
                            self.renderCurrent(self.activeContainer);
                        }
                    }
                }
        );
    }

    void loadUnits(final long lessonId, boolean force) {
        if (lessonId <= 0) {
            return;
        }
        if (!force && self.unitsLessonId == lessonId && (self.unitsLoaded || self.unitsLoading)) {
            return;
        }
        final int gen = self.dataGen;
        final int batchSeq = beginRefreshBatch(force);
        self.unitsLessonId = lessonId;
        self.unitsLoading = true;
        self.unitsError = "";
        TdtuSkillsApiClient.getInstance(self.activity).getUnits(
                lessonId, force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsUnit>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsUnit>> result) {
                        if (gen != self.dataGen || self.unitsLessonId != lessonId) {
                            return;
                        }
                        self.unitsLoading = false;
                        if (result != null && result.unauthorized401) {
                            self.handleUnauthorizedIfNeeded(result);
                            return;
                        }
                        if (result != null && result.ok && result.data != null) {
                            self.units = new ArrayList<>(result.data);
                            self.unitsLoaded = true;
                            self.unitsFromCache = result.fromCache;
                            self.unitsError = "";
                            maybeToastStaleFallback(result, batchSeq);
                        } else {
                            self.unitsError = M3eSkillsText.errMsg(result);
                        }
                        if (self.canUpdateUi(gen, M3eSkillsRenderer.VIEW_UNITS, -1)) {
                            self.renderCurrent(self.activeContainer);
                        }
                    }
                }
        );
    }

    void loadLessonFiles(final long lessonId, boolean force) {
        if (lessonId <= 0) {
            return;
        }
        if (!force && self.lessonFilesLessonId == lessonId && (self.lessonFilesLoaded || self.lessonFilesLoading)) {
            return;
        }
        final int gen = self.dataGen;
        final int batchSeq = beginRefreshBatch(force);
        self.lessonFilesLessonId = lessonId;
        self.lessonFilesLoading = true;
        TdtuSkillsApiClient.getInstance(self.activity).getLessonFiles(
                lessonId, force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsDocument>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsDocument>> result) {
                        if (gen != self.dataGen || self.lessonFilesLessonId != lessonId) {
                            return;
                        }
                        self.lessonFilesLoading = false;
                        if (result != null && result.ok && result.data != null) {
                            self.lessonFiles = new ArrayList<>(result.data);
                            self.lessonFilesLoaded = true;
                            maybeToastStaleFallback(result, batchSeq);
                        }
                        if (self.canUpdateUi(gen, M3eSkillsRenderer.VIEW_UNITS, -1)) {
                            self.renderCurrent(self.activeContainer);
                        }
                    }
                }
        );
    }
}
