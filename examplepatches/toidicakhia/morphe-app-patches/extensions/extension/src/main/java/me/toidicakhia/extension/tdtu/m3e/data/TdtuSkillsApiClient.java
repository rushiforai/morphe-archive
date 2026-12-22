package me.toidicakhia.extension.tdtu.m3e.data;

import android.content.Context;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import javax.net.ssl.HttpsURLConnection;

import me.toidicakhia.extension.tdtu.TdtuLiveBridge;
import me.toidicakhia.extension.tdtu.TdtuRuntimeConfig;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient.Callback;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.ApiResult;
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

/**
 * Pure Android SDK HTTPS client for the TDTU ELearning - Skills (Môn Kỹ Năng) LMS
 * ({@code https://elearning-ability.tdtu.edu.vn/}).
 *
 * <p>Reuses {@link TdtuM3eSession#getToken()}, strips giant embedded Base64 course images before
 * caching, caps wire reads at 6 MiB, scopes memory + disk cache by account scope, and delivers
 * callbacks on the main thread guarded by a session generation counter. Never logs tokens or PII.
 */
@SuppressWarnings("unused")
public final class TdtuSkillsApiClient {

    private static final String BASE_URL = TdtuSkillsModels.SKILLS_BASE_URL + "/";
    private static final String CACHE_STORE_NAME = "tdtu_m3e_skills_cache_v1";

    private static final int CONNECT_TIMEOUT_MS = 8_000;
    private static final int READ_TIMEOUT_MS = 15_000;
    private static final int MAX_WIRE_RESPONSE_BYTES = 6 * 1024 * 1024;

    private static final int MAX_MEMORY_ENTRIES = 48;
    private static final long MAX_MEMORY_BYTES = 4L * 1024L * 1024L;
    private static final int MAX_DISK_FILES = 64;
    private static final long MAX_DISK_BYTES = 8L * 1024L * 1024L;
    private static final long STALE_TMP_MAX_AGE_MS = 60_000L;
    private static final long DEFAULT_REFRESH_INTERVAL_MS = 60L * 60L * 1000L;

    private static final class CacheEntry {
        final byte[] data;
        final long savedAtMs;

        CacheEntry(byte[] data, long savedAtMs) {
            this.data = data;
            this.savedAtMs = savedAtMs;
        }
    }

    private static final class HttpResponse {
        final int status;
        final byte[] body;
        final boolean unauthorized;
        final String error;

        HttpResponse(int status, byte[] body, boolean unauthorized, String error) {
            this.status = status;
            this.body = body;
            this.unauthorized = unauthorized;
            this.error = error;
        }

        boolean isOk() {
            return status >= 200 && status < 300 && body != null;
        }

        String asUtf8() {
            return body != null ? new String(body, StandardCharsets.UTF_8) : "";
        }
    }

    private static final TdtuSkillsApiClient INSTANCE = new TdtuSkillsApiClient();

    private final AtomicInteger cacheGeneration = new AtomicInteger(0);
    private final ExecutorService executor;
    private final Object cacheLock = new Object();
    private final Object diskLock = new Object();
    private final LinkedHashMap<String, CacheEntry> memoryCache =
            new LinkedHashMap<>(32, 0.75f, true);
    private long memoryCacheBytes = 0L;
    private volatile Context appContext;
    private volatile File cacheDir;

    private TdtuSkillsApiClient() {
        final AtomicInteger idx = new AtomicInteger(1);
        this.executor = Executors.newFixedThreadPool(3, new ThreadFactory() {
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "tdtu-skills-api-" + idx.getAndIncrement());
                t.setDaemon(true);
                return t;
            }
        });
    }

    public static TdtuSkillsApiClient getInstance(Context ctx) {
        if (ctx != null) {
            INSTANCE.init(ctx);
        }
        return INSTANCE;
    }

    private void init(Context ctx) {
        if (ctx == null) {
            return;
        }
        try {
            Context app = ctx.getApplicationContext();
            appContext = app != null ? app : ctx;
        } catch (Throwable ignored) {
            appContext = ctx;
        }
        try {
            File base = appContext.getCacheDir();
            if (base != null) {
                File dir = new File(base, CACHE_STORE_NAME);
                if (!dir.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    dir.mkdirs();
                }
                cacheDir = dir;
            }
        } catch (Throwable ignored) {
        }
        TdtuM3eSession.init(appContext);
    }

    private static long getRefreshIntervalMs() {
        int minutes = TdtuRuntimeConfig.m3eRefreshIntervalMinutes;
        if (minutes <= 0) {
            return DEFAULT_REFRESH_INTERVAL_MS;
        }
        return Math.min((long) minutes, 1440L) * 60_000L;
    }

    private boolean isCurrentGen(int expectedGen) {
        return cacheGeneration.get() == expectedGen;
    }

    /**
     * Immediately clears memory cache and bumps the generation counter so stale in-flight
     * responses cannot repopulate it, then deletes disk cache asynchronously on the worker pool.
     */
    public void clearAllCache() {
        final int nextGen = cacheGeneration.incrementAndGet();
        synchronized (cacheLock) {
            memoryCache.clear();
            memoryCacheBytes = 0L;
        }
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(nextGen)) {
                    return;
                }
                synchronized (diskLock) {
                    if (!isCurrentGen(nextGen)) {
                        return;
                    }
                    File dir = cacheDir;
                    if (dir != null && dir.isDirectory()) {
                        try {
                            File[] files = dir.listFiles();
                            if (files != null) {
                                for (File f : files) {
                                    //noinspection ResultOfMethodCallIgnored
                                    f.delete();
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
        });
    }

    // =========================================================================
    // Public API Methods
    // =========================================================================

    public void getTop5News(final boolean force, final Callback<ApiResult<List<SkillsAnnouncement>>> cb) {
        fetchParsed(
                "news_top5",
                "api/News/GetTop5",
                "",
                force,
                false,
                new Parser<List<SkillsAnnouncement>>() {
                    @Override
                    public List<SkillsAnnouncement> parse(String json) {
                        return TdtuSkillsModels.parseAnnouncements(json);
                    }
                },
                cb
        );
    }

    public void getSubjects(final boolean force, final Callback<ApiResult<List<SkillsSubject>>> cb) {
        fetchParsed(
                "subjects",
                "api/subject/GetListSubject",
                "",
                force,
                false,
                new Parser<List<SkillsSubject>>() {
                    @Override
                    public List<SkillsSubject> parse(String json) {
                        return TdtuSkillsModels.parseSubjects(json);
                    }
                },
                cb
        );
    }

    public void getOpenCourseIdBySubject(final String subjectId, final Callback<ApiResult<String>> cb) {
        final int expectedGen = cacheGeneration.get();
        final String safeId = subjectId != null ? subjectId.trim() : "";
        if (safeId.isEmpty()) {
            deliverIfGen(cb, ApiResult.<String>error(TdtuM3eStrings.get("error_generic")), expectedGen);
            return;
        }
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliverIfGen(cb, ApiResult.<String>unauthorized(), expectedGen);
                    return;
                }
                HttpResponse res = executePost(
                        BASE_URL + "api/Subject/GetCourseIDOpenBySubjectID",
                        "SubjectID=" + enc(safeId),
                        token
                );
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                if (res.unauthorized) {
                    deliverIfGen(cb, ApiResult.<String>unauthorized(), expectedGen);
                    return;
                }
                if (!res.isOk()) {
                    deliverIfGen(cb, ApiResult.<String>error(
                            !isBlank(res.error) ? res.error : TdtuM3eStrings.get("error_network")), expectedGen);
                    return;
                }
                String utf8 = res.asUtf8();
                if (looksLikeCaptivePortalHtml(utf8)) {
                    deliverIfGen(cb, ApiResult.<String>error(TdtuM3eStrings.get("error_captive_portal")), expectedGen);
                    return;
                }
                deliverIfGen(cb, ApiResult.success(TdtuSkillsModels.parseOpenCourseId(utf8), false), expectedGen);
            }
        });
    }

    public void getMyCourses(final boolean force, final Callback<ApiResult<List<SkillsCourse>>> cb) {
        fetchParsed(
                "my_courses",
                "API/Course/GetMyCoruse",
                "",
                force,
                true,
                new Parser<List<SkillsCourse>>() {
                    @Override
                    public List<SkillsCourse> parse(String json) {
                        return TdtuSkillsModels.parseMyCourses(json);
                    }
                },
                cb
        );
    }

    public void getCourseDetail(final String courseId, final boolean force, final Callback<ApiResult<SkillsCourse>> cb) {
        final String safeId = safeParam(courseId);
        fetchParsed(
                "course_detail_" + safeId,
                "api/Course/GetDetailByCourseID",
                "CourseID=" + enc(safeId),
                force,
                true,
                new Parser<SkillsCourse>() {
                    @Override
                    public SkillsCourse parse(String json) {
                        return TdtuSkillsModels.parseCourseDetail(json);
                    }
                },
                cb
        );
    }

    public void getCourseRules(final String courseId, final boolean force, final Callback<ApiResult<String>> cb) {
        final String safeId = safeParam(courseId);
        fetchParsed(
                "course_rules_" + safeId,
                "api/Course/GetQuyDinh",
                "CourseID=" + enc(safeId),
                force,
                false,
                new Parser<String>() {
                    @Override
                    public String parse(String json) {
                        return TdtuSkillsModels.parseCourseRulesHtml(json);
                    }
                },
                cb
        );
    }

    public void getCourseResults(final String courseId, final boolean force, final Callback<ApiResult<List<SkillsResult>>> cb) {
        final String safeId = safeParam(courseId);
        fetchParsed(
                "course_results_" + safeId,
                "api/course/GetKetQuaHocTap",
                "CourseID=" + enc(safeId),
                force,
                false,
                new Parser<List<SkillsResult>>() {
                    @Override
                    public List<SkillsResult> parse(String json) {
                        return TdtuSkillsModels.parseResults(json);
                    }
                },
                cb
        );
    }

    public void getCourseAttendance(final String courseId, final boolean force, final Callback<ApiResult<List<SkillsAttendance>>> cb) {
        final String safeId = safeParam(courseId);
        fetchParsed(
                "course_attendance_" + safeId,
                "api/course/GetDanhSachDuLieuDiemDanh",
                "CourseID=" + enc(safeId),
                force,
                false,
                new Parser<List<SkillsAttendance>>() {
                    @Override
                    public List<SkillsAttendance> parse(String json) {
                        return TdtuSkillsModels.parseAttendance(json);
                    }
                },
                cb
        );
    }

    public void getAggregatedAttendance(final boolean force, final Callback<ApiResult<List<SkillsAttendance>>> cb) {
        final int expectedGen = cacheGeneration.get();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliverIfGen(cb, ApiResult.<List<SkillsAttendance>>unauthorized(), expectedGen);
                    return;
                }

                ApiResult<String> primaryRes = fetchCachedPost(
                        scopedKey("attendance_by_student"),
                        "api/Attendance/GetByStudent",
                        "",
                        token,
                        force,
                        false,
                        expectedGen
                );
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                if (primaryRes.unauthorized401) {
                    deliverIfGen(cb, copyError(primaryRes), expectedGen);
                    return;
                }

                boolean anyFromCache = primaryRes.ok && primaryRes.fromCache;
                List<SkillsAttendance> primary = primaryRes.ok
                        ? TdtuSkillsModels.parseAttendance(primaryRes.data)
                        : Collections.<SkillsAttendance>emptyList();
                if (!primary.isEmpty()) {
                    List<SkillsAttendance> merged = mergeAndSortAttendance(primary);
                    String staleErr = TdtuM3eApiClient.firstStaleError(primaryRes);
                    deliverIfGen(cb,
                            !staleErr.isEmpty()
                                    ? ApiResult.staleFallback(merged, staleErr)
                                    : ApiResult.success(merged, anyFromCache),
                            expectedGen);
                    return;
                }

                // Fallback: GetByStudent often returns [] even when per-course endpoints have records.
                ApiResult<String> coursesRes = fetchCachedPost(
                        scopedKey("my_courses"),
                        "API/Course/GetMyCoruse",
                        "",
                        token,
                        force,
                        true,
                        expectedGen
                );
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                if (coursesRes.unauthorized401) {
                    deliverIfGen(cb, copyError(coursesRes), expectedGen);
                    return;
                }
                if (!coursesRes.ok) {
                    if (primaryRes.ok) {
                        String staleErr = TdtuM3eApiClient.firstStaleError(primaryRes);
                        List<SkillsAttendance> empty = Collections.emptyList();
                        deliverIfGen(cb,
                                !staleErr.isEmpty()
                                        ? ApiResult.staleFallback(empty, staleErr)
                                        : ApiResult.success(empty, anyFromCache),
                                expectedGen);
                    } else {
                        deliverIfGen(cb, copyError(primaryRes), expectedGen);
                    }
                    return;
                }
                anyFromCache = anyFromCache || coursesRes.fromCache;
                List<SkillsCourse> courses = TdtuSkillsModels.parseMyCourses(coursesRes.data);
                List<SkillsCourse> validCourses = new ArrayList<>();
                for (SkillsCourse course : courses) {
                    if (course != null && !course.courseId.isEmpty()) {
                        validCourses.add(course);
                    }
                }
                if (validCourses.isEmpty()) {
                    String staleErr = TdtuM3eApiClient.firstStaleError(primaryRes, coursesRes);
                    List<SkillsAttendance> empty = Collections.emptyList();
                    deliverIfGen(cb,
                            !staleErr.isEmpty()
                                    ? ApiResult.staleFallback(empty, staleErr)
                                    : ApiResult.success(empty, anyFromCache),
                            expectedGen);
                    return;
                }
                if (validCourses.size() == 1) {
                    SkillsCourse course = validCourses.get(0);
                    ApiResult<String> attRes = fetchCachedPost(
                            scopedKey("course_attendance_" + course.courseId),
                            "api/course/GetDanhSachDuLieuDiemDanh",
                            "CourseID=" + enc(course.courseId),
                            token,
                            force,
                            false,
                            expectedGen
                    );
                    if (!isCurrentGen(expectedGen)) {
                        return;
                    }
                    if (attRes.unauthorized401) {
                        deliverIfGen(cb, copyError(attRes), expectedGen);
                        return;
                    }
                    List<SkillsAttendance> collected = new ArrayList<>();
                    if (attRes.ok) {
                        anyFromCache = anyFromCache || attRes.fromCache;
                        appendEnrichedAttendance(collected, course, TdtuSkillsModels.parseAttendance(attRes.data));
                    }
                    List<SkillsAttendance> merged = mergeAndSortAttendance(collected);
                    String staleErr = TdtuM3eApiClient.firstStaleError(attRes, primaryRes, coursesRes);
                    deliverIfGen(cb,
                            !staleErr.isEmpty()
                                    ? ApiResult.staleFallback(merged, staleErr)
                                    : ApiResult.success(merged, anyFromCache),
                            expectedGen);
                    return;
                }

                // Non-blocking concurrent fan-out on the existing 3-thread pool (no outer wait = zero deadlock).
                final AtomicInteger remaining = new AtomicInteger(validCourses.size());
                final AtomicBoolean deliveredAuthError = new AtomicBoolean(false);
                final AtomicBoolean anyCache = new AtomicBoolean(anyFromCache);
                final AtomicReference<String> fanOutStale =
                        new AtomicReference<>(TdtuM3eApiClient.firstStaleError(primaryRes, coursesRes));
                final List<SkillsAttendance> collected = Collections.synchronizedList(new ArrayList<SkillsAttendance>());
                for (final SkillsCourse course : validCourses) {
                    executor.execute(new Runnable() {
                        @Override
                        public void run() {
                            if (!isCurrentGen(expectedGen) || deliveredAuthError.get()) {
                                return;
                            }
                            ApiResult<String> attRes = fetchCachedPost(
                                    scopedKey("course_attendance_" + course.courseId),
                                    "api/course/GetDanhSachDuLieuDiemDanh",
                                    "CourseID=" + enc(course.courseId),
                                    token,
                                    force,
                                    false,
                                    expectedGen
                            );
                            if (!isCurrentGen(expectedGen)) {
                                return;
                            }
                            if (attRes.unauthorized401) {
                                if (deliveredAuthError.compareAndSet(false, true)) {
                                    deliverIfGen(cb, copyError(attRes), expectedGen);
                                }
                                return;
                            }
                            if (attRes.ok) {
                                if (attRes.fromCache) {
                                    anyCache.set(true);
                                }
                                if (attRes.isStaleFallback()) {
                                    fanOutStale.compareAndSet("", attRes.staleError);
                                }
                                appendEnrichedAttendance(collected, course, TdtuSkillsModels.parseAttendance(attRes.data));
                            }
                            if (remaining.decrementAndGet() == 0 && !deliveredAuthError.get()) {
                                List<SkillsAttendance> snapshot;
                                synchronized (collected) {
                                    snapshot = new ArrayList<>(collected);
                                }
                                List<SkillsAttendance> merged = mergeAndSortAttendance(snapshot);
                                String staleErr = fanOutStale.get();
                                deliverIfGen(cb,
                                        !staleErr.isEmpty()
                                                ? ApiResult.staleFallback(merged, staleErr)
                                                : ApiResult.success(merged, anyCache.get()),
                                        expectedGen);
                            }
                        }
                    });
                }
            }
        });
    }

    public void getCourseSubmissions(final String courseId, final boolean force, final Callback<ApiResult<List<SkillsSubmission>>> cb) {
        final String safeId = safeParam(courseId);
        fetchParsed(
                "course_submissions_" + safeId,
                "api/Course/Getcoursesubmission",
                "CourseID=" + enc(safeId),
                force,
                false,
                new Parser<List<SkillsSubmission>>() {
                    @Override
                    public List<SkillsSubmission> parse(String json) {
                        return TdtuSkillsModels.parseSubmissions(json);
                    }
                },
                cb
        );
    }

    public void getSampleReports(final String courseId, final boolean force, final Callback<ApiResult<List<SkillsDocument>>> cb) {
        final String safeId = safeParam(courseId);
        fetchParsed(
                "sample_reports_" + safeId,
                "api/course/GetFileSampleReportByCourse",
                "CourseID=" + enc(safeId),
                force,
                false,
                new Parser<List<SkillsDocument>>() {
                    @Override
                    public List<SkillsDocument> parse(String json) {
                        return TdtuSkillsModels.parseSampleReports(json);
                    }
                },
                cb
        );
    }

    public void getReferenceDocs(final String courseId, final boolean force, final Callback<ApiResult<List<SkillsDocument>>> cb) {
        final String safeId = safeParam(courseId);
        fetchParsed(
                "ref_docs_" + safeId,
                "api/course/GetTaiLieuThamKhao",
                "CourseID=" + enc(safeId),
                force,
                false,
                new Parser<List<SkillsDocument>>() {
                    @Override
                    public List<SkillsDocument> parse(String json) {
                        return TdtuSkillsModels.parseReferenceDocs(json);
                    }
                },
                cb
        );
    }

    public void getGroupRoster(
            final String courseId,
            final String groupId,
            final boolean force,
            final Callback<ApiResult<List<SkillsGroupMember>>> cb
    ) {
        final String safeCourseId = safeParam(courseId);
        final String safeGroupId = safeParam(groupId);
        fetchParsed(
                "group_roster_" + safeCourseId + "_" + safeGroupId,
                "api/course/GridGetListCourseStudentByGroupID",
                "CourseID=" + enc(safeCourseId) + "&GroupID=" + enc(safeGroupId),
                force,
                false,
                new Parser<List<SkillsGroupMember>>() {
                    @Override
                    public List<SkillsGroupMember> parse(String json) {
                        return TdtuSkillsModels.parseGroupRoster(json);
                    }
                },
                cb
        );
    }

    public void getLessons(final String courseId, final boolean force, final Callback<ApiResult<List<SkillsLesson>>> cb) {
        final String safeId = safeParam(courseId);
        fetchParsed(
                "lessons_" + safeId,
                "API/Lesson/GetListLesson",
                "CourseID=" + enc(safeId),
                force,
                false,
                new Parser<List<SkillsLesson>>() {
                    @Override
                    public List<SkillsLesson> parse(String json) {
                        return TdtuSkillsModels.parseLessons(json);
                    }
                },
                cb
        );
    }

    public void getUnits(final long lessonId, final boolean force, final Callback<ApiResult<List<SkillsUnit>>> cb) {
        final String idStr = String.valueOf(lessonId);
        fetchParsed(
                "units_" + idStr,
                "API/Unit/ListUnit",
                "LessonID=" + enc(idStr),
                force,
                false,
                new Parser<List<SkillsUnit>>() {
                    @Override
                    public List<SkillsUnit> parse(String json) {
                        return TdtuSkillsModels.parseUnits(json);
                    }
                },
                cb
        );
    }

    public void getLessonFiles(final long lessonId, final boolean force, final Callback<ApiResult<List<SkillsDocument>>> cb) {
        final String idStr = String.valueOf(lessonId);
        fetchParsed(
                "lesson_files_" + idStr,
                "api/Lesson/GetListFile",
                "LessonID=" + enc(idStr),
                force,
                false,
                new Parser<List<SkillsDocument>>() {
                    @Override
                    public List<SkillsDocument> parse(String json) {
                        return TdtuSkillsModels.parseLessonFiles(json);
                    }
                },
                cb
        );
    }

    // =========================================================================
    // Core Fetch + Cache Logic
    // =========================================================================

    private interface Parser<T> {
        T parse(String json);
    }

    private <T> void fetchParsed(
            final String keySuffix,
            final String relativeUrl,
            final String formBody,
            final boolean force,
            final boolean stripBase64,
            final Parser<T> parser,
            final Callback<ApiResult<T>> cb
    ) {
        final int expectedGen = cacheGeneration.get();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliverIfGen(cb, ApiResult.<T>unauthorized(), expectedGen);
                    return;
                }
                ApiResult<String> jsonRes = fetchCachedPost(
                        scopedKey(keySuffix),
                        relativeUrl,
                        formBody,
                        token,
                        force,
                        stripBase64,
                        expectedGen
                );
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                if (!jsonRes.ok) {
                    deliverIfGen(cb, copyError(jsonRes), expectedGen);
                    return;
                }
                T parsed = parser.parse(jsonRes.data);
                deliverIfGen(cb, ApiResult.wrap(parsed, jsonRes), expectedGen);
            }
        });
    }

    private ApiResult<String> fetchCachedPost(
            String cacheKey,
            String relativeUrl,
            String formBody,
            String token,
            boolean force,
            boolean stripBase64,
            int expectedGen
    ) {
        long ttlMs = getRefreshIntervalMs();
        if (!force) {
            CacheEntry fresh = readCache(cacheKey, ttlMs, false, expectedGen);
            if (fresh != null && fresh.data != null) {
                return ApiResult.success(new String(fresh.data, StandardCharsets.UTF_8), true);
            }
        }
        String fullUrl = BASE_URL + relativeUrl;
        String activeOutage = TdtuM3eApiClient.getActiveHostOutageError(fullUrl, force);
        if (activeOutage != null) {
            CacheEntry stale = readCache(cacheKey, ttlMs, true, expectedGen);
            if (stale != null && stale.data != null) {
                return ApiResult.staleFallback(new String(stale.data, StandardCharsets.UTF_8), activeOutage);
            }
            return ApiResult.error(activeOutage);
        }
        HttpResponse res = executePost(fullUrl, formBody, token);
        if (!isCurrentGen(expectedGen)) {
            return ApiResult.error(TdtuM3eStrings.get("error_generic"));
        }
        if (res.unauthorized) {
            return ApiResult.unauthorized();
        }
        String cause;
        if (res.isOk()) {
            String utf8 = res.asUtf8();
            if (isAcceptableJsonResponse(utf8)) {
                String toStore = stripBase64 ? TdtuSkillsModels.stripEmbeddedCourseBase64(utf8) : utf8;
                byte[] storeBytes = toStore.getBytes(StandardCharsets.UTF_8);
                writeCache(cacheKey, storeBytes, expectedGen);
                return ApiResult.success(toStore, false);
            }
            cause = looksLikeCaptivePortalHtml(utf8)
                    ? TdtuM3eStrings.get("error_captive_portal")
                    : TdtuM3eStrings.get("error_generic");
        } else {
            cause = !isBlank(res.error) ? res.error : TdtuM3eStrings.get("error_network");
        }
        CacheEntry stale = readCache(cacheKey, ttlMs, true, expectedGen);
        if (stale != null && stale.data != null) {
            return ApiResult.staleFallback(new String(stale.data, StandardCharsets.UTF_8), cause);
        }
        return ApiResult.error(cause);
    }

    private HttpResponse executePost(String fullUrl, String formBody, String bearerToken) {
        HttpsURLConnection conn = null;
        try {
            URL url = new URL(fullUrl);
            if (!"https".equalsIgnoreCase(url.getProtocol())) {
                return new HttpResponse(-1, null, false, TdtuM3eStrings.get("error_network"));
            }
            conn = (HttpsURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setRequestProperty("Accept", "application/json, text/plain, */*");

            String normalized = TdtuM3eSession.normalizeBearerToken(bearerToken);
            if (normalized == null) {
                return new HttpResponse(401, null, true, TdtuM3eStrings.get("error_unauthorized"));
            }
            conn.setRequestProperty("Authorization", "Bearer " + normalized);

            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
            byte[] payload = (formBody != null ? formBody : "").getBytes(StandardCharsets.UTF_8);
            conn.setFixedLengthStreamingMode(payload.length);
            try (OutputStream out = conn.getOutputStream()) {
                out.write(payload);
            }

            int status = conn.getResponseCode();
            if (status == 401) {
                return new HttpResponse(401, null, true, TdtuM3eStrings.get("error_unauthorized"));
            }
            if (status < 200 || status >= 300) {
                String errMsg = TdtuM3eApiClient.classifyHttpStatus(status);
                if (TdtuM3eApiClient.isOutageFailure(status, null)) {
                    TdtuM3eApiClient.recordHostOutage(fullUrl, status, null);
                }
                return new HttpResponse(status, null, false, errMsg);
            }
            try (InputStream in = conn.getInputStream()) {
                byte[] bytes = readBytesCapped(in, MAX_WIRE_RESPONSE_BYTES);
                TdtuM3eApiClient.recordHostSuccess(fullUrl);
                return new HttpResponse(status, bytes, false, null);
            }
        } catch (Throwable t) {
            String errMsg = TdtuM3eApiClient.classifyThrowable(t);
            if (TdtuM3eApiClient.isOutageFailure(-1, t)) {
                TdtuM3eApiClient.recordHostOutage(fullUrl, -1, t);
            }
            return new HttpResponse(-1, null, false, errMsg);
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static byte[] readBytesCapped(InputStream in, int maxBytes) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int total = 0;
        int read;
        while ((read = in.read(buffer)) != -1) {
            total += read;
            if (total > maxBytes) {
                throw new IOException("Response exceeds limit");
            }
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }

    // =========================================================================
    // Cache Storage (Bounded LRU Memory + Atomic Disk Files)
    // =========================================================================

    private CacheEntry getMemoryCache(String key) {
        synchronized (cacheLock) {
            return memoryCache.get(key);
        }
    }

    private void putMemoryCache(String key, CacheEntry entry, int expectedGen) {
        if (key == null || entry == null || entry.data == null) {
            return;
        }
        if (entry.data.length > MAX_MEMORY_BYTES) {
            return;
        }
        synchronized (cacheLock) {
            if (!isCurrentGen(expectedGen)) {
                return;
            }
            CacheEntry prev = memoryCache.put(key, entry);
            if (prev != null && prev.data != null) {
                memoryCacheBytes -= prev.data.length;
            }
            memoryCacheBytes += entry.data.length;
            Iterator<Map.Entry<String, CacheEntry>> it = memoryCache.entrySet().iterator();
            while (it.hasNext()
                    && (memoryCache.size() > MAX_MEMORY_ENTRIES || memoryCacheBytes > MAX_MEMORY_BYTES)) {
                Map.Entry<String, CacheEntry> eldest = it.next();
                if (eldest.getValue() != null && eldest.getValue().data != null) {
                    memoryCacheBytes -= eldest.getValue().data.length;
                }
                it.remove();
            }
            if (memoryCacheBytes < 0L) {
                memoryCacheBytes = 0L;
            }
        }
    }

    private CacheEntry readCache(String key, long ttlMs, boolean allowStale, int expectedGen) {
        if (!isCurrentGen(expectedGen)) {
            return null;
        }
        long now = System.currentTimeMillis();
        CacheEntry mem = getMemoryCache(key);
        if (mem != null && (allowStale || (now - mem.savedAtMs) < ttlMs)) {
            return isCurrentGen(expectedGen) ? mem : null;
        }
        File file = cacheFile(key);
        if (file == null) {
            return null;
        }
        synchronized (diskLock) {
            if (!isCurrentGen(expectedGen) || !file.isFile()) {
                return null;
            }
            long lastMod = file.lastModified();
            if (!allowStale && lastMod > 0 && (now - lastMod) >= ttlMs) {
                return null;
            }
            try (FileInputStream in = new FileInputStream(file)) {
                byte[] bytes = readBytesCapped(in, MAX_WIRE_RESPONSE_BYTES);
                if (!isCurrentGen(expectedGen)) {
                    return null;
                }
                CacheEntry entry = new CacheEntry(bytes, lastMod > 0 ? lastMod : now);
                putMemoryCache(key, entry, expectedGen);
                return isCurrentGen(expectedGen) ? entry : null;
            } catch (Throwable ignored) {
                return null;
            }
        }
    }

    private void writeCache(String key, byte[] bytes, int expectedGen) {
        if (bytes == null || bytes.length == 0 || bytes.length > MAX_DISK_BYTES) {
            return;
        }
        if (!isCurrentGen(expectedGen)) {
            return;
        }
        long now = System.currentTimeMillis();
        putMemoryCache(key, new CacheEntry(bytes, now), expectedGen);
        File file = cacheFile(key);
        if (file == null) {
            return;
        }
        synchronized (diskLock) {
            if (!isCurrentGen(expectedGen)) {
                return;
            }
            File parent = file.getParentFile();
            if (parent == null) {
                return;
            }
            if (!parent.exists()) {
                //noinspection ResultOfMethodCallIgnored
                parent.mkdirs();
            }
            File tmp = new File(
                    parent,
                    file.getName() + "." + System.nanoTime() + "." + Thread.currentThread().getId() + ".tmp"
            );
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(bytes);
                out.flush();
            } catch (Throwable ignored) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
                return;
            }
            try {
                if (!isCurrentGen(expectedGen)) {
                    //noinspection ResultOfMethodCallIgnored
                    tmp.delete();
                    return;
                }
                if (!tmp.renameTo(file)) {
                    //noinspection ResultOfMethodCallIgnored
                    file.delete();
                    if (!tmp.renameTo(file)) {
                        //noinspection ResultOfMethodCallIgnored
                        tmp.delete();
                        return;
                    }
                }
                pruneDiskCacheLocked(parent);
            } catch (Throwable ignored) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
        }
    }

    private void pruneDiskCacheLocked(File dir) {
        if (dir == null || !dir.isDirectory()) {
            return;
        }
        try {
            File[] all = dir.listFiles();
            if (all == null || all.length == 0) {
                return;
            }
            long now = System.currentTimeMillis();
            long totalBytes = 0L;
            List<File> cacheFiles = new ArrayList<>(all.length);
            for (File f : all) {
                if (f == null || !f.isFile()) {
                    continue;
                }
                String name = f.getName();
                if (name.endsWith(".tmp")) {
                    long lastMod = f.lastModified();
                    if (lastMod <= 0L || (now - lastMod) >= STALE_TMP_MAX_AGE_MS) {
                        //noinspection ResultOfMethodCallIgnored
                        f.delete();
                    }
                } else if (name.endsWith(".cache")) {
                    cacheFiles.add(f);
                    totalBytes += Math.max(0L, f.length());
                }
            }
            if (cacheFiles.size() <= MAX_DISK_FILES && totalBytes <= MAX_DISK_BYTES) {
                return;
            }
            Collections.sort(cacheFiles, new Comparator<File>() {
                @Override
                public int compare(File a, File b) {
                    return Long.compare(a.lastModified(), b.lastModified());
                }
            });
            int count = cacheFiles.size();
            for (File f : cacheFiles) {
                if (count <= MAX_DISK_FILES && totalBytes <= MAX_DISK_BYTES) {
                    break;
                }
                long len = Math.max(0L, f.length());
                if (f.delete()) {
                    count--;
                    totalBytes -= len;
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private File cacheFile(String key) {
        File dir = cacheDir;
        if (dir == null || isBlank(key)) {
            return null;
        }
        String safeName = TdtuM3eSession.sha256HexSafe(key);
        return new File(dir, safeName + ".cache");
    }

    // =========================================================================
    // Utilities
    // =========================================================================

    private static void appendEnrichedAttendance(
            List<SkillsAttendance> target,
            SkillsCourse course,
            List<SkillsAttendance> items
    ) {
        if (items == null || items.isEmpty()) {
            return;
        }
        for (SkillsAttendance item : items) {
            if (item == null) {
                continue;
            }
            String cid = !item.courseId.isEmpty() ? item.courseId : course.courseId;
            String cname = !item.courseName.isEmpty() ? item.courseName : course.courseName;
            String gid = !item.groupId.isEmpty() ? item.groupId : course.groupId;
            String sem = !item.semester.isEmpty() ? item.semester : course.semester;
            target.add(new SkillsAttendance(item.id, cid, cname, gid, sem, item.dateStr, item.status));
        }
    }

    public static List<SkillsAttendance> mergeAndSortAttendance(List<SkillsAttendance> input) {
        if (input == null || input.isEmpty()) {
            return Collections.emptyList();
        }
        LinkedHashMap<String, SkillsAttendance> dedup = new LinkedHashMap<>();
        for (SkillsAttendance item : input) {
            if (item == null) {
                continue;
            }
            String dedupKey = item.id > 0
                    ? "id:" + item.id
                    : "k:" + item.courseId + "|" + item.dateStr;
            if (!dedup.containsKey(dedupKey)) {
                dedup.put(dedupKey, item);
            }
        }
        List<SkillsAttendance> copy = new ArrayList<>(dedup.values());
        Collections.sort(copy, new Comparator<SkillsAttendance>() {
            @Override
            public int compare(SkillsAttendance a, SkillsAttendance b) {
                long ta = TdtuSkillsModels.parseDateMillis(a != null ? a.dateStr : "");
                long tb = TdtuSkillsModels.parseDateMillis(b != null ? b.dateStr : "");
                if (ta >= 0L && tb >= 0L) {
                    return Long.compare(tb, ta);
                }
                if (ta >= 0L) {
                    return -1;
                }
                if (tb >= 0L) {
                    return 1;
                }
                String sa = a != null ? a.dateStr : "";
                String sb = b != null ? b.dateStr : "";
                return sb.compareTo(sa);
            }
        });
        return Collections.unmodifiableList(copy);
    }

    private static String scopedKey(String suffix) {
        return TdtuM3eSession.getAccountCacheScope() + "_" + suffix;
    }

    private static String safeParam(String v) {
        return v != null ? v.trim() : "";
    }

    private static String enc(String value) {
        try {
            return URLEncoder.encode(value != null ? value : "", "UTF-8");
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static boolean isAcceptableJsonResponse(String text) {
        return !looksLikeCaptivePortalHtml(text) && looksLikeJson(text);
    }

    private static boolean looksLikeJson(String text) {
        if (isBlank(text)) {
            return false;
        }
        char c = text.trim().charAt(0);
        return c == '{' || c == '[' || c == '"';
    }

    private static boolean looksLikeCaptivePortalHtml(String text) {
        if (isBlank(text)) {
            return false;
        }
        String lower = text.trim().toLowerCase(Locale.ROOT);
        return lower.startsWith("<!doctype")
                || lower.startsWith("<html")
                || lower.startsWith("<head")
                || lower.startsWith("<body");
    }

    private static <T> ApiResult<T> copyError(ApiResult<?> src) {
        if (src.unauthorized401) {
            return ApiResult.unauthorized(src.errorMessage);
        }
        return ApiResult.error(src.errorMessage);
    }

    private <T> void deliverIfGen(final Callback<T> callback, final T result, final int expectedGen) {
        if (callback == null || !isCurrentGen(expectedGen)) {
            return;
        }
        TdtuLiveBridge.runOnMainThread(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                try {
                    callback.onResult(result);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
