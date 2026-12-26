package me.toidicakhia.extension.tdtu.m3e.data;

import static me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession.getSessionGeneration;
import static me.toidicakhia.extension.tdtu.m3e.data.TdtuText.isBlank;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.NoRouteToHostException;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import javax.net.ssl.SSLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

import me.toidicakhia.extension.tdtu.TdtuLiveBridge;
import me.toidicakhia.extension.tdtu.TdtuPreferences;
import me.toidicakhia.extension.tdtu.TdtuRuntimeConfig;
import me.toidicakhia.extension.tdtu.TdtuTodayScheduleEngine;
import me.toidicakhia.extension.tdtu.widget.TdtuWidgets;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.AccountTxItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.ApiResult;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.DecisionData;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.DrlBundle;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.DrlTermData;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.ExamItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.FamilyData;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.HandbookSection;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.LoginResult;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.NewsItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.NoticeItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.NoticeTopic;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.PaymentBatchItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.PaymentReceiptItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.QrPayload;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.RegulationItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.ScheduleClassItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.StudentProfileData;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.TermData;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.TimetableBundle;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.TuitionDetailItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.TuitionPaymentsData;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.TuitionSummaryData;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.UnbilledCourseItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.WeekData;

/**
 * Pure Android SDK HTTPS client for TDTU Student endpoints with memory + disk JSON/avatar cache,
 * offline fallback, 4-thread daemon pool, and main-thread callback delivery.
 * Zero external HTTP deps. Never logs MSSV, passwords, JWTs, or student PII.
 */
@SuppressWarnings("unused")
public final class TdtuM3eApiClient {

    public interface Callback<T> {
        void onResult(T result);
    }

    private static final String BASE_URL = "https://mobile-api.tdtu.edu.vn/TDT/";
    private static final String STUDENT_NEWS_BASE_URL = "https://studentnews.tdtu.edu.vn/APIMobile/";
    private static final String ATTENDANCE_CHECK_CODE_URL =
            "https://stdportal.tdtu.edu.vn/Main/DiemDanhApi/CheckCode";
    private static final String CACHE_DIR_NAME = "tdtu_m3e_cache_v2";

    private static final int CONNECT_TIMEOUT_MS = 8_000;
    private static final int READ_TIMEOUT_MS = 12_000;
    private static final int MAX_RESPONSE_BYTES = 2 * 1024 * 1024;
    private static final int HOST_FAILURE_THRESHOLD = 2;
    private static final long HOST_COOLDOWN_MS = 30_000L;
    private static final long FORCE_BURST_DEDUP_MS = 5_000L;

    private static final class HostCircuitState {
        int consecutiveFailures;
        boolean hasFailure;
        long lastFailureAtMs;
        boolean open;
        long openUntilMs;
        long forceDedupUntilMs;
        String errorKey;
        int httpStatus;
        String fallbackMessage;
    }

    private static final ConcurrentHashMap<String, HostCircuitState> HOST_CIRCUITS =
            new ConcurrentHashMap<>();

    private static final int MAX_MEMORY_ENTRIES = 48;
    private static final long MAX_MEMORY_BYTES = 6L * 1024L * 1024L;
    private static final int MAX_DISK_FILES = 64;
    private static final long MAX_DISK_BYTES = 12L * 1024L * 1024L;
    private static final long STALE_TMP_MAX_AGE_MS = 60_000L;
    private static final int MAX_AVATAR_DIM_PX = 512;

    private static final long TTL_TERMS_MS = 6L * 60L * 60L * 1000L;
    private static final long TTL_AVATAR_MS = 24L * 60L * 60L * 1000L;
    private static final long MANUAL_REFRESH_TTL_MS = Long.MAX_VALUE / 4L;
    private static final long DEFAULT_REFRESH_INTERVAL_MS = 60L * 60L * 1000L;

    public static long getRefreshIntervalMs() {
        int minutes = TdtuRuntimeConfig.m3eRefreshIntervalMinutes;
        if (minutes <= 0) {
            return MANUAL_REFRESH_TTL_MS;
        }
        switch (minutes) {
            case 15:
            case 30:
            case 60:
            case 180:
            case 360:
            case 1440:
                return minutes * 60_000L;
            default:
                return DEFAULT_REFRESH_INTERVAL_MS;
        }
    }

    private static final class CacheEntry {
        final byte[] data;
        final long savedAtMs;

        CacheEntry(byte[] data, long savedAtMs) {
            this.data = data;
            this.savedAtMs = savedAtMs;
        }
    }

    private static final class AvatarCacheEntry {
        final String scope;
        final Bitmap bitmap;

        AvatarCacheEntry(String scope, Bitmap bitmap) {
            this.scope = scope;
            this.bitmap = bitmap;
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

    private static final TdtuM3eApiClient INSTANCE = new TdtuM3eApiClient();

    private final ExecutorService executor;
    private final Object cacheLock = new Object();
    private final Object diskLock = new Object();
    private final LinkedHashMap<String, CacheEntry> memoryCache =
            new LinkedHashMap<>(32, 0.75f, true);
    private long memoryCacheBytes = 0L;
    private volatile Context appContext;
    private volatile File cacheDir;
    private volatile AvatarCacheEntry avatarCache;

    private TdtuM3eApiClient() {
        final AtomicInteger idx = new AtomicInteger(1);
        this.executor = Executors.newFixedThreadPool(4, new ThreadFactory() {
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "tdtu-m3e-api-" + idx.getAndIncrement());
                t.setDaemon(true);
                return t;
            }
        });
    }

    public static TdtuM3eApiClient getInstance() {
        return INSTANCE;
    }

    public static TdtuM3eApiClient getInstance(Context context) {
        if (context != null) {
            INSTANCE.init(context);
        }
        return INSTANCE;
    }

    public void init(Context context) {
        if (context == null) {
            return;
        }
        try {
            Context app = context.getApplicationContext();
            appContext = app != null ? app : context;
        } catch (Throwable ignored) {
            appContext = context;
        }
        try {
            File base = appContext.getCacheDir();
            if (base != null) {
                File dir = new File(base, CACHE_DIR_NAME);
                if (!dir.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    dir.mkdirs();
                }
                cacheDir = dir;
            }
        } catch (Throwable ignored) {
        }
        TdtuM3eSession.initIfNeeded(appContext);
    }

    private static boolean isCurrentGen(int expectedGen) {
        return getSessionGeneration() == expectedGen;
    }

    void clearMemoryCache() {
        synchronized (cacheLock) {
            memoryCache.clear();
            memoryCacheBytes = 0L;
        }
        avatarCache = null;
    }

    public void clearDiskCache() {
        synchronized (diskLock) {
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
        Context ctx = appContext;
        if (ctx != null) {
            try {
                TdtuSkillsApiClient.getInstance(ctx).clearAllCache();
            } catch (Throwable ignored) {
            }
        }
    }

    void runBackgroundTask(Runnable task) {
        if (task != null) {
            executor.execute(task);
        }
    }

    public void clearAllCache() {
        TdtuM3eSession.advanceSessionGeneration();
        clearMemoryCache();
        clearDiskAndImageCaches();
        TdtuWidgets.requestCacheRedraw(appContext);
    }

    public void clearDiskAndImageCaches() {
        clearDiskCache();
        try {
            M3eImageLoader.getInstance(appContext).clearCache();
        } catch (Throwable ignored) {
        }
    }

    // =========================================================================
    // Auth
    // =========================================================================

    public void login(
            final String username,
            final String password,
            final Callback<ApiResult<LoginResult>> callback
    ) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String safeUser = username != null ? username.trim() : "";
                String safePass = password != null ? password : "";
                if (safeUser.isEmpty() || safePass.isEmpty()) {
                    deliver(callback, ApiResult.<LoginResult>error(TdtuM3eStrings.get("login_error_empty")));
                    return;
                }
                String deviceId = TdtuM3eSession.getDeviceId();
                String model = Build.MODEL != null && !Build.MODEL.isEmpty() ? Build.MODEL : "Android";
                String sysVer = Build.VERSION.RELEASE != null ? Build.VERSION.RELEASE : "14";
                String form = "username=" + enc(safeUser)
                        + "&password=" + enc(safePass)
                        + "&deviceid=" + enc(deviceId)
                        + "&model=" + enc(model)
                        + "&systemversion=" + enc(sysVer)
                        + "&devicetype=" + enc("Android")
                        + "&deviceName=" + enc(model);

                HttpResponse res = executeRequest("POST", BASE_URL + "login/checklogin", form, null, false);
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                if (res.unauthorized) {
                    deliver(callback, ApiResult.<LoginResult>error(TdtuM3eStrings.get("login_error_failed")));
                    return;
                }
                if (!res.isOk()) {
                    deliver(callback, ApiResult.<LoginResult>error(
                            !isBlank(res.error) ? res.error : TdtuM3eStrings.get("error_network")));
                    return;
                }
                LoginResult parsed = TdtuM3eModels.parseLoginResult(res.asUtf8(), safeUser);
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                if (parsed.success && !parsed.token.isEmpty()) {
                    if (!isCurrentGen(expectedGen)) {
                        return;
                    }
                    TdtuM3eSession.saveLoginSession(
                            appContext,
                            parsed.token,
                            parsed.username,
                            parsed.fullName,
                            parsed.email,
                            deviceId
                    );
                    deliver(callback, ApiResult.success(parsed, false));
                } else {
                    deliver(callback, ApiResult.<LoginResult>error(
                            !parsed.message.isEmpty() ? parsed.message : TdtuM3eStrings.get("login_error_failed")));
                }
            }
        });
    }

    public void logout(final Callback<ApiResult<Boolean>> callback) {
        final String token = TdtuM3eSession.getToken();
        final String deviceId = TdtuM3eSession.getDeviceId();
        TdtuM3eSession.clearSession(appContext);
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isBlank(token)) {
                    executeRequest("POST", BASE_URL + "Login/Logout", "deviceid=" + enc(deviceId), token, true);
                }
                deliver(callback, ApiResult.success(Boolean.TRUE, false));
            }
        });
    }

    // =========================================================================
    // Profile, Photo, Family, Decisions, QR
    // =========================================================================

    public void getProfile(final boolean force, final Callback<ApiResult<StudentProfileData>> callback) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<StudentProfileData>unauthorized());
                    return;
                }
                String key = scopedKey("profile");
                // High-sensitivity PII endpoint: RAM-only cache (never persisted to plaintext disk).
                ApiResult<String> jsonRes = fetchCachedPost(
                        key, "StudentInfo/GetInfo", deviceBody(), token, getRefreshIntervalMs(), force, false, expectedGen
                );
                if (!jsonRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!jsonRes.ok) {
                    deliver(callback, copyError(jsonRes));
                    return;
                }
                StudentProfileData data = TdtuM3eModels.parseStudentProfile(jsonRes.data);
                if (data == null) {
                    deliver(callback, ApiResult.<StudentProfileData>error(TdtuM3eStrings.get("error_generic")));
                    return;
                }
                String currentToken = TdtuM3eSession.getToken();
                if (!isCurrentGen(expectedGen)
                        || !TdtuM3eSession.isLoggedIn()
                        || !token.equals(currentToken)) {
                    return;
                }
                TdtuM3eSession.updateCachedProfileIdentity(data.fullName, data.email);
                deliver(callback, ApiResult.wrap(data, jsonRes));
            }
        });
    }

    public void getProfilePhoto(final boolean force, final Callback<ApiResult<Bitmap>> callback) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<Bitmap>unauthorized());
                    return;
                }
                String scope = TdtuM3eSession.getAccountCacheScope();
                String key = scope + "_avatar_bin";
                AvatarCacheEntry memAvatar = avatarCache;
                if (!force && memAvatar != null && scope.equals(memAvatar.scope)
                        && memAvatar.bitmap != null && !memAvatar.bitmap.isRecycled()) {
                    deliver(callback, ApiResult.success(memAvatar.bitmap, true));
                    return;
                }
                long avatarTtl = Math.max(TTL_AVATAR_MS, getRefreshIntervalMs());
                if (!force) {
                    CacheEntry fresh = readCache(key, avatarTtl, false, true, expectedGen);
                    if (fresh != null && fresh.data != null && fresh.data.length > 0) {
                        Bitmap bmp = decodeBitmapSafe(fresh.data);
                        if (bmp != null && isCurrentGen(expectedGen)) {
                            avatarCache = new AvatarCacheEntry(scope, bmp);
                            deliver(callback, ApiResult.success(bmp, true));
                            return;
                        }
                    }
                }
                String url = BASE_URL + "StudentInfo/GetImageProfile";
                String activeOutage = getActiveHostOutageError(url, force);
                if (activeOutage != null) {
                    CacheEntry stale = readCache(key, avatarTtl, true, true, expectedGen);
                    if (stale != null && stale.data != null) {
                        Bitmap bmp = decodeBitmapSafe(stale.data);
                        if (bmp != null && isCurrentGen(expectedGen)) {
                            avatarCache = new AvatarCacheEntry(scope, bmp);
                            deliver(callback, ApiResult.staleFallback(bmp, activeOutage));
                            return;
                        }
                    }
                    if (isCurrentGen(expectedGen)) {
                        deliver(callback, ApiResult.<Bitmap>error(activeOutage));
                    }
                    return;
                }
                HttpResponse res = executeRequest("GET", url, null, token, true);
                if (res.unauthorized) {
                    deliverUnauthorized(callback, token, expectedGen);
                    return;
                }
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                if (res.isOk() && res.body != null && res.body.length > 0) {
                    Bitmap bmp = decodeBitmapSafe(res.body);
                    if (bmp != null) {
                        if (!isCurrentGen(expectedGen)) {
                            return;
                        }
                        writeCache(key, res.body, true, expectedGen);
                        if (isCurrentGen(expectedGen)) {
                            avatarCache = new AvatarCacheEntry(scope, bmp);
                            deliver(callback, ApiResult.success(bmp, false));
                        }
                        return;
                    }
                }
                CacheEntry stale = readCache(key, avatarTtl, true, true, expectedGen);
                if (stale != null && stale.data != null) {
                    Bitmap bmp = decodeBitmapSafe(stale.data);
                    if (bmp != null && isCurrentGen(expectedGen)) {
                        avatarCache = new AvatarCacheEntry(scope, bmp);
                        String cause = !isBlank(res.error) ? res.error : TdtuM3eStrings.get("empty_data");
                        deliver(callback, ApiResult.staleFallback(bmp, cause));
                        return;
                    }
                }
                if (isCurrentGen(expectedGen)) {
                    deliver(callback, ApiResult.<Bitmap>error(
                            !isBlank(res.error) ? res.error : TdtuM3eStrings.get("empty_data")));
                }
            }
        });
    }

    public void getFamily(final boolean force, final Callback<ApiResult<List<FamilyData>>> callback) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<List<FamilyData>>unauthorized());
                    return;
                }
                // High-sensitivity PII endpoint: RAM-only cache.
                ApiResult<String> jsonRes = fetchCachedPost(
                        scopedKey("family"), "StudentInfo/GetLstFamily", deviceBody(), token, getRefreshIntervalMs(), force, false, expectedGen
                );
                if (!jsonRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!jsonRes.ok) {
                    deliver(callback, copyError(jsonRes));
                    return;
                }
                deliver(callback, ApiResult.wrap(TdtuM3eModels.parseFamilyList(jsonRes.data), jsonRes));
            }
        });
    }

    public void getDecisions(final boolean force, final Callback<ApiResult<List<DecisionData>>> callback) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<List<DecisionData>>unauthorized());
                    return;
                }
                // High-sensitivity PII endpoint: RAM-only cache.
                ApiResult<String> jsonRes = fetchCachedPost(
                        scopedKey("decisions"), "StudentInfo/GetQuyetDinh", deviceBody(), token, getRefreshIntervalMs(), force, false, expectedGen
                );
                if (!jsonRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!jsonRes.ok) {
                    deliver(callback, copyError(jsonRes));
                    return;
                }
                deliver(callback, ApiResult.wrap(TdtuM3eModels.parseDecisionList(jsonRes.data), jsonRes));
            }
        });
    }

    public void getMyQr(final Callback<ApiResult<QrPayload>> callback) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<QrPayload>unauthorized());
                    return;
                }
                HttpResponse res = executeRequest("POST", BASE_URL + "Api/GetMyQR", deviceBody(), token, true);
                if (res.unauthorized) {
                    deliverUnauthorized(callback, token, expectedGen);
                    return;
                }
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                if (!res.isOk()) {
                    deliver(callback, ApiResult.<QrPayload>error(
                            !isBlank(res.error) ? res.error : TdtuM3eStrings.get("id_pass_qr_error")));
                    return;
                }
                QrPayload qr = TdtuM3eModels.parseQrPayload(res.asUtf8());
                if (qr.rawPayload.isEmpty()) {
                    deliver(callback, ApiResult.<QrPayload>error(TdtuM3eStrings.get("id_pass_qr_error")));
                    return;
                }
                deliver(callback, ApiResult.success(qr, false));
            }
        });
    }

    public void processQrAction(
            final String qrPayload,
            final boolean accept,
            final Callback<ApiResult<String>> callback
    ) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<String>unauthorized());
                    return;
                }
                String safePayload = qrPayload != null ? qrPayload.trim() : "";
                if (safePayload.isEmpty()) {
                    deliver(callback, ApiResult.<String>error(TdtuM3eStrings.get("error_generic")));
                    return;
                }
                String body = deviceBody()
                        + "&qrCode=" + enc(safePayload)
                        + "&action=" + (accept ? "1" : "0");
                HttpResponse res = executeRequest("POST", BASE_URL + "QRCodeProcess/Action", body, token, true);
                if (res.unauthorized) {
                    deliverUnauthorized(callback, token, expectedGen);
                    return;
                }
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                if (!res.isOk()) {
                    deliver(callback, ApiResult.<String>error(
                            !isBlank(res.error) ? res.error : TdtuM3eStrings.get("error_network")));
                    return;
                }
                deliver(callback, parseActionResult(res.asUtf8()));
            }
        });
    }

    public void checkAttendanceCode(
            final String code,
            final Callback<ApiResult<String>> callback
    ) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<String>unauthorized());
                    return;
                }
                String safeCode = code != null ? code.trim() : "";
                if (safeCode.isEmpty()) {
                    deliver(callback, ApiResult.<String>error(TdtuM3eStrings.get("error_generic")));
                    return;
                }
                String body = "code=" + enc(safeCode) + "&" + deviceBody();
                HttpResponse res = executeRequest("POST", ATTENDANCE_CHECK_CODE_URL, body, token, true);
                if (res.unauthorized) {
                    deliverUnauthorized(callback, token, expectedGen);
                    return;
                }
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                if (!res.isOk()) {
                    deliver(callback, ApiResult.<String>error(
                            !isBlank(res.error) ? res.error : TdtuM3eStrings.get("error_network")));
                    return;
                }
                deliver(callback, parseActionResult(res.asUtf8()));
            }
        });
    }

    private static ApiResult<String> parseActionResult(String rawBody) {
        String trimmed = rawBody != null ? rawBody.trim() : "";
        if (trimmed.isEmpty()) {
            return ApiResult.success("", false);
        }
        if (looksLikeCaptivePortalHtml(trimmed)) {
            return ApiResult.error(TdtuM3eStrings.get("error_captive_portal"));
        }
        try {
            if (trimmed.startsWith("{")) {
                JSONObject obj = new JSONObject(trimmed);
                String message = firstNonBlankJsonString(obj, "message", "Message", "ThongBao", "thongBao", "msg");
                String statusStr = firstNonBlankJsonString(obj, "status", "Status");
                boolean failed = isExplicitFailure(obj, "success", "Success", "status", "Status");
                String resolved = !isBlank(message) ? message : (!isBlank(statusStr) ? statusStr : trimmed);
                if (failed) {
                    return ApiResult.error(resolved);
                }
                return ApiResult.success(resolved, false);
            }
        } catch (Throwable ignored) {
        }
        return ApiResult.success(trimmed, false);
    }

    private static String firstNonBlankJsonString(JSONObject obj, String... keys) {
        for (String key : keys) {
            if (obj.has(key) && !obj.isNull(key)) {
                String value = String.valueOf(obj.opt(key)).trim();
                if (!value.isEmpty() && !"null".equalsIgnoreCase(value)) {
                    return value;
                }
            }
        }
        return "";
    }

    private static boolean isExplicitFailure(JSONObject obj, String... keys) {
        for (String key : keys) {
            if (!obj.has(key) || obj.isNull(key)) {
                continue;
            }
            Object raw = obj.opt(key);
            if (raw instanceof Boolean && !((Boolean) raw)) {
                return true;
            }
            if (raw instanceof Number && ((Number) raw).intValue() <= 0) {
                return true;
            }
            if (raw instanceof String) {
                String s = ((String) raw).trim().toLowerCase(Locale.US);
                if ("false".equals(s) || "0".equals(s) || "error".equals(s)
                        || "fail".equals(s) || "failed".equals(s)) {
                    return true;
                }
            }
        }
        return false;
    }

    // =========================================================================
    // Timetable
    // =========================================================================

    public void getTimetable(
            final TermData term,
            final int cn,
            final boolean force,
            final Callback<ApiResult<TimetableBundle>> callback
    ) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<TimetableBundle>unauthorized());
                    return;
                }
                int major = (cn == 2) ? 2 : 1;
                long refreshTtl = getRefreshIntervalMs();
                long termsTtl = Math.max(TTL_TERMS_MS, refreshTtl);
                String termsKey = scopedKey("tkb_terms");
                boolean deliveredStale = false;
                if (!force) {
                    CacheEntry freshTerms = readCache(termsKey, termsTtl, false, true, expectedGen);
                    CacheEntry staleTerms = freshTerms != null ? freshTerms : readCache(termsKey, termsTtl, true, true, expectedGen);
                    if (staleTerms != null && staleTerms.data != null) {
                        String rawTerms = new String(staleTerms.data, StandardCharsets.UTF_8);
                        List<TermData> cTerms = TdtuM3eModels.parseTerms(rawTerms);
                        List<WeekData> cWeeks = TdtuM3eModels.parseWeeks(rawTerms);
                        TermData cTarget = resolveTerm(term, cTerms, rawTerms);
                        if (cTarget != null) {
                            String ttKey = scopedKey("tkb_" + cTarget.termId + "_cn" + major);
                            CacheEntry freshTt = readCache(ttKey, refreshTtl, false, true, expectedGen);
                            if (freshTerms == null || freshTt == null) {
                                CacheEntry staleTt = freshTt != null ? freshTt : readCache(ttKey, refreshTtl, true, true, expectedGen);
                                if (staleTt != null && staleTt.data != null && isCurrentGen(expectedGen)) {
                                    String rawTt = new String(staleTt.data, StandardCharsets.UTF_8);
                                    List<ScheduleClassItem> cClasses = TdtuM3eModels.parseTimetableClasses(rawTt);
                                    List<WeekData> cMergedWeeks = cWeeks.isEmpty() ? TdtuM3eModels.parseWeeks(rawTt) : cWeeks;
                                    TimetableBundle staleBundle = TdtuM3eModels.buildTimetableBundle(cTerms, cMergedWeeks, cClasses, cTarget);
                                    deliverIfGen(callback, ApiResult.success(staleBundle, true), expectedGen);
                                    deliveredStale = true;
                                }
                            }
                        }
                    }
                }
                ApiResult<String> termsRes = fetchCachedPost(
                        termsKey, "ThoiKhoaBieu/GetListTerm", deviceBody(), token, termsTtl, force, true, expectedGen
                );
                if (!termsRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!termsRes.ok) {
                    if (termsRes.unauthorized401 || !deliveredStale) {
                        deliver(callback, copyError(termsRes));
                    }
                    return;
                }
                List<TermData> terms = TdtuM3eModels.parseTerms(termsRes.data);
                List<WeekData> weeks = TdtuM3eModels.parseWeeks(termsRes.data);
                TermData targetTerm = resolveTerm(term, terms, termsRes.data);
                if (targetTerm == null) {
                    if (deliveredStale && termsRes.fromCache) {
                        return;
                    }
                    deliverIfGen(callback, ApiResult.wrap(
                            TdtuM3eModels.buildTimetableBundle(terms, weeks, Collections.<ScheduleClassItem>emptyList(), null),
                            termsRes
                    ), expectedGen);
                    return;
                }
                String body = deviceBody()
                        + "&termID=" + enc(targetTerm.termId)
                        + "&year=" + enc(targetTerm.year)
                        + "&cn=" + major;
                String cacheKey = scopedKey("tkb_" + targetTerm.termId + "_cn" + major);
                ApiResult<String> ttRes = fetchCachedPost(
                        cacheKey, "ThoiKhoaBieu/GetThoiKhoaBieuV2", body, token, refreshTtl, force, true, expectedGen
                );
                if (!ttRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!ttRes.ok) {
                    if (ttRes.unauthorized401 || !deliveredStale) {
                        deliver(callback, copyError(ttRes));
                    }
                    return;
                }
                String staleErr = firstStaleError(ttRes, termsRes);
                boolean anyFresh = !termsRes.fromCache || !ttRes.fromCache;
                if (deliveredStale && !anyFresh && staleErr.isEmpty()) {
                    return;
                }
                List<ScheduleClassItem> classes = TdtuM3eModels.parseTimetableClasses(ttRes.data);
                List<WeekData> mergedWeeks = weeks.isEmpty() ? TdtuM3eModels.parseWeeks(ttRes.data) : weeks;
                TimetableBundle bundle = TdtuM3eModels.buildTimetableBundle(terms, mergedWeeks, classes, targetTerm);
                boolean fromCache = computeMultiCallFromCache(termsRes.fromCache, ttRes.fromCache, false, false);
                ApiResult<TimetableBundle> out = wrapMulti(bundle, fromCache, ttRes, termsRes);
                deliverIfGen(callback, out, expectedGen);
            }
        });
    }

    public void getTimetableBothMajors(
            final TermData term,
            final boolean force,
            final Callback<ApiResult<TimetableBundle>> callback
    ) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<TimetableBundle>unauthorized());
                    return;
                }
                long refreshTtl = getRefreshIntervalMs();
                long termsTtl = Math.max(TTL_TERMS_MS, refreshTtl);
                String termsKey = scopedKey("tkb_terms");
                boolean deliveredStale = false;
                if (!force) {
                    CacheEntry freshTerms = readCache(termsKey, termsTtl, false, true, expectedGen);
                    CacheEntry staleTerms = freshTerms != null ? freshTerms : readCache(termsKey, termsTtl, true, true, expectedGen);
                    if (staleTerms != null && staleTerms.data != null) {
                        String rawTerms = new String(staleTerms.data, StandardCharsets.UTF_8);
                        List<TermData> cTerms = TdtuM3eModels.parseTerms(rawTerms);
                        List<WeekData> cWeeks = TdtuM3eModels.parseWeeks(rawTerms);
                        TermData cTarget = resolveTerm(term, cTerms, rawTerms);
                        if (cTarget != null) {
                            String cn1Key = scopedKey("tkb_" + cTarget.termId + "_cn1");
                            String cn2Key = scopedKey("tkb_" + cTarget.termId + "_cn2");
                            CacheEntry freshCn1 = readCache(cn1Key, refreshTtl, false, true, expectedGen);
                            CacheEntry freshCn2 = readCache(cn2Key, refreshTtl, false, true, expectedGen);
                            if (freshTerms == null || freshCn1 == null || freshCn2 == null) {
                                CacheEntry staleCn1 = freshCn1 != null ? freshCn1 : readCache(cn1Key, refreshTtl, true, true, expectedGen);
                                if (staleCn1 != null && staleCn1.data != null && isCurrentGen(expectedGen)) {
                                    String cn1Json = new String(staleCn1.data, StandardCharsets.UTF_8);
                                    List<ScheduleClassItem> cCombined = new ArrayList<>(TdtuM3eModels.parseTimetableClasses(cn1Json));
                                    List<WeekData> cMergedWeeks = cWeeks.isEmpty() ? TdtuM3eModels.parseWeeks(cn1Json) : cWeeks;
                                    CacheEntry staleCn2 = freshCn2 != null ? freshCn2 : readCache(cn2Key, refreshTtl, true, true, expectedGen);
                                    if (staleCn2 != null && staleCn2.data != null) {
                                        cCombined.addAll(TdtuM3eModels.parseTimetableClasses(new String(staleCn2.data, StandardCharsets.UTF_8)));
                                    }
                                    TimetableBundle staleBundle = TdtuM3eModels.buildTimetableBundle(cTerms, cMergedWeeks, cCombined, cTarget);
                                    deliverIfGen(callback, ApiResult.success(staleBundle, true), expectedGen);
                                    deliveredStale = true;
                                }
                            }
                        }
                    }
                }
                ApiResult<String> termsRes = fetchCachedPost(
                        termsKey, "ThoiKhoaBieu/GetListTerm", deviceBody(), token, termsTtl, force, true, expectedGen
                );
                if (!termsRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!termsRes.ok) {
                    if (termsRes.unauthorized401 || !deliveredStale) {
                        deliver(callback, copyError(termsRes));
                    }
                    return;
                }
                List<TermData> terms = TdtuM3eModels.parseTerms(termsRes.data);
                List<WeekData> weeks = TdtuM3eModels.parseWeeks(termsRes.data);
                TermData targetTerm = resolveTerm(term, terms, termsRes.data);
                if (targetTerm == null) {
                    if (deliveredStale && termsRes.fromCache) {
                        return;
                    }
                    deliverIfGen(callback, ApiResult.wrap(
                            TdtuM3eModels.buildTimetableBundle(terms, weeks, Collections.<ScheduleClassItem>emptyList(), null),
                            termsRes
                    ), expectedGen);
                    return;
                }
                String baseBody = deviceBody()
                        + "&termID=" + enc(targetTerm.termId)
                        + "&year=" + enc(targetTerm.year);

                ApiResult<String> cn1Res = fetchCachedPost(
                        scopedKey("tkb_" + targetTerm.termId + "_cn1"),
                        "ThoiKhoaBieu/GetThoiKhoaBieuV2",
                        baseBody + "&cn=1",
                        token,
                        refreshTtl,
                        force,
                        true,
                        expectedGen
                );
                if (!cn1Res.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!cn1Res.ok) {
                    if (cn1Res.unauthorized401 || !deliveredStale) {
                        deliver(callback, copyError(cn1Res));
                    }
                    return;
                }
                List<ScheduleClassItem> combined = new ArrayList<>(TdtuM3eModels.parseTimetableClasses(cn1Res.data));
                List<WeekData> mergedWeeks = weeks.isEmpty() ? TdtuM3eModels.parseWeeks(cn1Res.data) : weeks;

                ApiResult<String> cn2Res = fetchCachedPost(
                        scopedKey("tkb_" + targetTerm.termId + "_cn2"),
                        "ThoiKhoaBieu/GetThoiKhoaBieuV2",
                        baseBody + "&cn=2",
                        token,
                        refreshTtl,
                        force,
                        true,
                        expectedGen
                );
                if (!cn2Res.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (cn2Res.unauthorized401) {
                    deliver(callback, ApiResult.<TimetableBundle>unauthorized());
                    return;
                }
                if (cn2Res.ok && cn2Res.data != null) {
                    combined.addAll(TdtuM3eModels.parseTimetableClasses(cn2Res.data));
                }

                String staleErr = firstStaleError(cn1Res, termsRes, cn2Res);
                boolean anyFresh = !termsRes.fromCache || !cn1Res.fromCache || (cn2Res.ok && !cn2Res.fromCache);
                if (deliveredStale && !anyFresh && staleErr.isEmpty()) {
                    return;
                }
                TimetableBundle bundle = TdtuM3eModels.buildTimetableBundle(terms, mergedWeeks, combined, targetTerm);
                boolean fromCache = computeMultiCallFromCache(termsRes.fromCache, cn1Res.fromCache, cn2Res.ok, cn2Res.fromCache);
                ApiResult<TimetableBundle> out = wrapMulti(bundle, fromCache, cn1Res, termsRes, cn2Res);
                deliverIfGen(callback, out, expectedGen);
            }
        });
    }

    // =========================================================================
    // Exams
    // =========================================================================

    public void getExamTerms(final boolean force, final Callback<ApiResult<List<TermData>>> callback) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<List<TermData>>unauthorized());
                    return;
                }
                ApiResult<String> jsonRes = fetchCachedPost(
                        scopedKey("exam_terms"), "LichThi/GetListTerm", deviceBody(), token, Math.max(TTL_TERMS_MS, getRefreshIntervalMs()), force, true, expectedGen
                );
                if (!jsonRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!jsonRes.ok) {
                    deliver(callback, copyError(jsonRes));
                    return;
                }
                deliver(callback, ApiResult.wrap(TdtuM3eModels.parseTerms(jsonRes.data), jsonRes));
            }
        });
    }

    public void getExams(
            final String termId,
            final boolean force,
            final Callback<ApiResult<List<ExamItem>>> callback
    ) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<List<ExamItem>>unauthorized());
                    return;
                }
                String safeTerm = termId != null ? termId.trim() : "";
                if (safeTerm.isEmpty()) {
                    deliver(callback, ApiResult.success(Collections.<ExamItem>emptyList(), false));
                    return;
                }
                String body = deviceBody() + "&termID=" + enc(safeTerm);
                ApiResult<String> jsonRes = fetchCachedPostSwr(
                        scopedKey("exams_" + safeTerm),
                        "LichThi/GetLichThi",
                        body,
                        token,
                        getRefreshIntervalMs(),
                        force,
                        true,
                        expectedGen,
                        new Callback<String>() {
                            @Override
                            public void onResult(String staleJson) {
                                if (isCurrentGen(expectedGen)) {
                                    deliverIfGen(callback, ApiResult.interim(TdtuM3eModels.parseExams(staleJson)), expectedGen);
                                }
                            }
                        }
                );
                if (jsonRes == null) {
                    return;
                }
                if (!jsonRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!jsonRes.ok) {
                    deliver(callback, copyError(jsonRes));
                    return;
                }
                deliverIfGen(callback, ApiResult.wrap(TdtuM3eModels.parseExams(jsonRes.data), jsonRes), expectedGen);
            }
        });
    }

    // =========================================================================
    // Schedule snapshot (home screen widgets)
    // =========================================================================

    public static final class ScheduleSnapshot {
        public final boolean signedIn;
        public final String account;
        public final String listIdentity;
        public final int listStableId;
        private final TdtuM3eSession.ScheduleScope scope;
        /** Null when nothing is cached or loaded. */
        public final TimetableBundle timetable;
        /** Never null. */
        public final List<ExamItem> exams;
        /** False when the exam feed gave nothing; an empty {@link #exams} is then not a fact. */
        public final boolean examsAvailable;

        public ScheduleSnapshot(boolean signedIn, TimetableBundle timetable, List<ExamItem> exams) {
            this(null, signedIn, timetable, exams);
        }

        private ScheduleSnapshot(TdtuM3eSession.ScheduleScope scope, boolean signedIn,
                                 TimetableBundle timetable, List<ExamItem> exams) {
            this.scope = scope;
            this.signedIn = signedIn;
            this.account = scope == null ? "guest" : scope.account;
            this.listIdentity = scope == null ? null : scope.listIdentity;
            this.listStableId = scope == null ? 0 : scope.listId;
            this.timetable = timetable;
            this.examsAvailable = exams != null;
            this.exams = exams != null ? exams : Collections.<ExamItem>emptyList();
        }

        public boolean isCurrent() {
            return scope != null && scope.isCurrent();
        }

        public boolean runIfCurrent(Runnable action) {
            return scope != null && scope.runIfCurrent(action);
        }
    }

    /** Blocking; call off the main thread. network=false reads cache only (any age). */
    public ScheduleSnapshot loadScheduleSnapshot(boolean network, boolean force) {
        return loadScheduleSnapshot(network, force, null);
    }

    /** An adapter may only read for the list identity carried by its binding Intent. */
    public ScheduleSnapshot loadScheduleSnapshot(boolean network, boolean force, String listIdentity) {
        TdtuM3eSession.ScheduleScope scope = TdtuM3eSession.captureScheduleScope();
        if (listIdentity != null && !listIdentity.equals(scope.listIdentity)) {
            return new ScheduleSnapshot(false, null, null);
        }
        if (isBlank(scope.token)) {
            return new ScheduleSnapshot(scope, false, null, null);
        }
        TimetableBundle timetable = loadTimetableBlocking(scope, network, force);
        List<ExamItem> exams = loadExamsBlocking(scope, network, force);
        return scope.isCurrent() ? new ScheduleSnapshot(scope, true, timetable, exams)
                : new ScheduleSnapshot(false, null, null);
    }

    private TimetableBundle loadTimetableBlocking(TdtuM3eSession.ScheduleScope scope, boolean network, boolean force) {
        long refreshTtl = getRefreshIntervalMs();
        String rawTerms = loadJsonBlocking("tkb_terms", "ThoiKhoaBieu/GetListTerm", deviceBody(),
                scope, Math.max(TTL_TERMS_MS, refreshTtl), network, force);
        if (rawTerms == null) {
            return null;
        }
        List<TermData> terms = TdtuM3eModels.parseTerms(rawTerms);
        TermData term = resolveTerm(null, terms, rawTerms);
        if (term == null) {
            return null;
        }
        String baseBody = deviceBody() + "&termID=" + enc(term.termId) + "&year=" + enc(term.year);
        String cn1 = loadJsonBlocking("tkb_" + term.termId + "_cn1", "ThoiKhoaBieu/GetThoiKhoaBieuV2",
                baseBody + "&cn=1", scope, refreshTtl, network, force);
        if (cn1 == null) {
            return null;
        }
        List<ScheduleClassItem> classes = new ArrayList<>(TdtuM3eModels.parseTimetableClasses(cn1));
        String cn2 = loadJsonBlocking("tkb_" + term.termId + "_cn2", "ThoiKhoaBieu/GetThoiKhoaBieuV2",
                baseBody + "&cn=2", scope, refreshTtl, network, force);
        if (cn2 != null) {
            classes.addAll(TdtuM3eModels.parseTimetableClasses(cn2));
        }
        List<WeekData> weeks = TdtuM3eModels.parseWeeks(rawTerms);
        if (weeks.isEmpty()) {
            weeks = TdtuM3eModels.parseWeeks(cn1);
        }
        return TdtuM3eModels.buildTimetableBundle(terms, weeks, classes, term);
    }

    /** Null when the feed is unavailable. */
    private List<ExamItem> loadExamsBlocking(TdtuM3eSession.ScheduleScope scope, boolean network, boolean force) {
        long refreshTtl = getRefreshIntervalMs();
        String rawTerms = loadJsonBlocking("exam_terms", "LichThi/GetListTerm", deviceBody(),
                scope, Math.max(TTL_TERMS_MS, refreshTtl), network, force);
        if (rawTerms == null) {
            return null;
        }
        List<TermData> terms = TdtuM3eModels.parseTerms(rawTerms);
        if (terms.isEmpty()) {
            return Collections.emptyList();
        }
        TermData term = TdtuM3eModels.selectActiveTerm(
                terms,
                Collections.<WeekData>emptyList(),
                TdtuTodayScheduleEngine.todayIsoDateVietnam(),
                TdtuRuntimeConfig.m3eDefaultSemester
        );
        String termId = (term != null ? term : terms.get(0)).termId.trim();
        String json = loadJsonBlocking("exams_" + termId, "LichThi/GetLichThi",
                deviceBody() + "&termID=" + enc(termId), scope, refreshTtl, network, force);
        return json != null ? TdtuM3eModels.parseExams(json) : null;
    }

    /** JSON body, or null when unavailable or when the session changed since expectedGen. */
    private String loadJsonBlocking(
            String keySuffix,
            String relativeUrl,
            String formBody,
            TdtuM3eSession.ScheduleScope scope,
            long ttlMs,
            boolean network,
            boolean force
    ) {
        if (!scope.isCurrent()) {
            return null;
        }
        int expectedGen = scope.generation;
        String key = scope.account + "_" + keySuffix;
        if (!network) {
            CacheEntry entry = readCache(key, ttlMs, true, true, expectedGen);
            return entry != null && entry.data != null ? new String(entry.data, StandardCharsets.UTF_8) : null;
        }
        ApiResult<String> res = fetchCachedPost(
                key, relativeUrl, formBody, scope.token, ttlMs, force, true, expectedGen
        );
        return res.ok ? res.data : null;
    }

    // =========================================================================
    // Tuition & Service Account Ledger
    // =========================================================================

    public void getTuitionTerms(final boolean force, final Callback<ApiResult<List<TermData>>> callback) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<List<TermData>>unauthorized());
                    return;
                }
                // Wire quirk verified in TDTU_API_REFERENCE.md: query string ?deviceid=<id> with empty POST body.
                String relUrl = "StudentTuition/GetListTerm?deviceid=" + enc(TdtuM3eSession.getDeviceId());
                ApiResult<String> jsonRes = fetchCachedPost(
                        scopedKey("tuition_terms"), relUrl, "", token, Math.max(TTL_TERMS_MS, getRefreshIntervalMs()), force, true, expectedGen
                );
                if (!jsonRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!jsonRes.ok) {
                    deliver(callback, copyError(jsonRes));
                    return;
                }
                deliver(callback, ApiResult.wrap(TdtuM3eModels.parseTuitionTerms(jsonRes.data), jsonRes));
            }
        });
    }

    public void getTuitionSummary(
            final String termId,
            final boolean force,
            final Callback<ApiResult<TuitionSummaryData>> callback
    ) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<TuitionSummaryData>unauthorized());
                    return;
                }
                final String safeTerm = termId != null ? termId.trim() : "";
                String body = "termID=" + enc(safeTerm) + "&" + deviceBody();
                ApiResult<String> jsonRes = fetchCachedPostSwr(
                        scopedKey("tuition_sum_" + safeTerm),
                        "StudentTuition/GetListByStudent_Term",
                        body,
                        token,
                        getRefreshIntervalMs(),
                        force,
                        true,
                        expectedGen,
                        new Callback<String>() {
                            @Override
                            public void onResult(String staleJson) {
                                if (isCurrentGen(expectedGen)) {
                                    deliverIfGen(callback, ApiResult.success(
                                            TdtuM3eModels.parseTuitionSummary(safeTerm, staleJson), true), expectedGen);
                                }
                            }
                        }
                );
                if (jsonRes == null) {
                    return;
                }
                if (!jsonRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!jsonRes.ok) {
                    deliver(callback, copyError(jsonRes));
                    return;
                }
                deliverIfGen(callback, ApiResult.wrap(
                        TdtuM3eModels.parseTuitionSummary(safeTerm, jsonRes.data), jsonRes), expectedGen);
            }
        });
    }

    public void getTuitionDetails(
            final String termId,
            final boolean force,
            final Callback<ApiResult<List<TuitionDetailItem>>> callback
    ) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<List<TuitionDetailItem>>unauthorized());
                    return;
                }
                String safeTerm = termId != null ? termId.trim() : "";
                String body = "termID=" + enc(safeTerm) + "&" + deviceBody();
                ApiResult<String> jsonRes = fetchCachedPostSwr(
                        scopedKey("tuition_det_" + safeTerm),
                        "StudentTuition/GetListChiTietHocPhiByStudent_Term",
                        body,
                        token,
                        getRefreshIntervalMs(),
                        force,
                        true,
                        expectedGen,
                        new Callback<String>() {
                            @Override
                            public void onResult(String staleJson) {
                                if (isCurrentGen(expectedGen)) {
                                    deliverIfGen(callback, ApiResult.success(
                                            TdtuM3eModels.parseTuitionDetails(staleJson), true), expectedGen);
                                }
                            }
                        }
                );
                if (jsonRes == null) {
                    return;
                }
                if (!jsonRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!jsonRes.ok) {
                    deliver(callback, copyError(jsonRes));
                    return;
                }
                deliverIfGen(callback, ApiResult.wrap(
                        TdtuM3eModels.parseTuitionDetails(jsonRes.data), jsonRes), expectedGen);
            }
        });
    }

    public void getTuitionPayments(
            final String termId,
            final boolean force,
            final Callback<ApiResult<List<PaymentReceiptItem>>> callback
    ) {
        getTuitionPaymentsBundle(termId, force, new Callback<ApiResult<TuitionPaymentsData>>() {
            @Override
            public void onResult(ApiResult<TuitionPaymentsData> r) {
                if (r == null) {
                    deliver(callback, ApiResult.<List<PaymentReceiptItem>>error(TdtuM3eStrings.get("error_generic")));
                    return;
                }
                if (!r.ok || r.data == null) {
                    deliver(callback, copyError(r));
                    return;
                }
                deliver(callback, ApiResult.wrap(r.data.receipts, r));
            }
        });
    }

    public void getTuitionPaymentsBundle(
            final String termId,
            final boolean force,
            final Callback<ApiResult<TuitionPaymentsData>> callback
    ) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<TuitionPaymentsData>unauthorized());
                    return;
                }
                String safeTerm = termId != null ? termId.trim() : "";
                String body = "termID=" + enc(safeTerm) + "&" + deviceBody();
                ApiResult<String> jsonRes = fetchCachedPostSwr(
                        scopedKey("tuition_pay_" + safeTerm),
                        "StudentTuition/GetListChiTietThanhToanByStudent_Term",
                        body,
                        token,
                        getRefreshIntervalMs(),
                        force,
                        true,
                        expectedGen,
                        new Callback<String>() {
                            @Override
                            public void onResult(String staleJson) {
                                if (isCurrentGen(expectedGen)) {
                                    deliverIfGen(callback, ApiResult.success(
                                            TdtuM3eModels.parsePaymentReceiptsBundle(staleJson), true), expectedGen);
                                }
                            }
                        }
                );
                if (jsonRes == null) {
                    return;
                }
                if (!jsonRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!jsonRes.ok) {
                    deliver(callback, copyError(jsonRes));
                    return;
                }
                deliverIfGen(callback, ApiResult.wrap(
                        TdtuM3eModels.parsePaymentReceiptsBundle(jsonRes.data), jsonRes), expectedGen);
            }
        });
    }

    public void getTuitionUnbilled(
            final String termId,
            final String hocKy,
            final String year,
            final boolean force,
            final Callback<ApiResult<List<UnbilledCourseItem>>> callback
    ) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<List<UnbilledCourseItem>>unauthorized());
                    return;
                }
                String safeTerm = termId != null ? termId.trim() : "";
                String safeHk = hocKy != null ? hocKy.trim() : "";
                String safeYear = year != null ? year.trim() : "";
                String body = "termID=" + enc(safeTerm)
                        + "&hocKy=" + enc(safeHk)
                        + "&namHoc=" + enc(safeYear)
                        + "&" + deviceBody();
                ApiResult<String> jsonRes = fetchCachedPostSwr(
                        scopedKey("tuition_unbilled_" + safeTerm),
                        "StudentTuition/GetListMonChuaTinhHocPhiByStudent_HocKyNamHoc",
                        body,
                        token,
                        getRefreshIntervalMs(),
                        force,
                        true,
                        expectedGen,
                        new Callback<String>() {
                            @Override
                            public void onResult(String staleJson) {
                                if (isCurrentGen(expectedGen)) {
                                    deliverIfGen(callback, ApiResult.success(
                                            TdtuM3eModels.parseUnbilledCourses(staleJson), true), expectedGen);
                                }
                            }
                        }
                );
                if (jsonRes == null) {
                    return;
                }
                if (!jsonRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!jsonRes.ok) {
                    deliver(callback, copyError(jsonRes));
                    return;
                }
                deliverIfGen(callback, ApiResult.wrap(
                        TdtuM3eModels.parseUnbilledCourses(jsonRes.data), jsonRes), expectedGen);
            }
        });
    }

    public void getTuitionPaymentBatches(
            final String termId,
            final String year,
            final boolean force,
            final Callback<ApiResult<List<PaymentBatchItem>>> callback
    ) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<List<PaymentBatchItem>>unauthorized());
                    return;
                }
                String safeTerm = termId != null ? termId.trim() : "";
                String safeYear = year != null ? year.trim() : "";
                String body = "academicYear=" + enc(safeYear)
                        + "&namHoc=" + enc(safeYear)
                        + "&termID=" + enc(safeTerm)
                        + "&" + deviceBody();
                ApiResult<String> jsonRes = fetchCachedPostSwr(
                        scopedKey("tuition_batches_" + safeYear + "_" + safeTerm),
                        "StudentTuition/GetListChiTietMaDotThanhToanByStudent_NamHoc",
                        body,
                        token,
                        getRefreshIntervalMs(),
                        force,
                        true,
                        expectedGen,
                        new Callback<String>() {
                            @Override
                            public void onResult(String staleJson) {
                                if (isCurrentGen(expectedGen)) {
                                    deliverIfGen(callback, ApiResult.success(
                                            TdtuM3eModels.parsePaymentBatches(staleJson), true), expectedGen);
                                }
                            }
                        }
                );
                if (jsonRes == null) {
                    return;
                }
                if (!jsonRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!jsonRes.ok) {
                    deliver(callback, copyError(jsonRes));
                    return;
                }
                deliverIfGen(callback, ApiResult.wrap(
                        TdtuM3eModels.parsePaymentBatches(jsonRes.data), jsonRes), expectedGen);
            }
        });
    }

    public void getAccountLedger(final boolean force, final Callback<ApiResult<List<AccountTxItem>>> callback) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<List<AccountTxItem>>unauthorized());
                    return;
                }
                // High-sensitivity financial PII endpoint: RAM-only cache.
                ApiResult<String> jsonRes = fetchCachedPost(
                        scopedKey("ledger"),
                        "TaiKhoanDichVu/GetBienDongTaiKhoan",
                        deviceBody(),
                        token,
                        getRefreshIntervalMs(),
                        force,
                        false,
                        expectedGen
                );
                if (!jsonRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!jsonRes.ok) {
                    deliver(callback, copyError(jsonRes));
                    return;
                }
                deliver(callback, ApiResult.wrap(
                        TdtuM3eModels.parseAccountLedger(jsonRes.data), jsonRes));
            }
        });
    }

    // =========================================================================
    // DRL (Training Score)
    // =========================================================================

    public void getDrlTerms(final boolean force, final Callback<ApiResult<List<DrlTermData>>> callback) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<List<DrlTermData>>unauthorized());
                    return;
                }
                ApiResult<String> jsonRes = fetchCachedPost(
                        scopedKey("drl_terms"),
                        "HoatDongPhongTrao/GetListHocKy",
                        deviceBody(),
                        token,
                        Math.max(TTL_TERMS_MS, getRefreshIntervalMs()),
                        force,
                        true,
                        expectedGen
                );
                if (!jsonRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!jsonRes.ok) {
                    deliver(callback, copyError(jsonRes));
                    return;
                }
                deliver(callback, ApiResult.wrap(TdtuM3eModels.parseDrlTerms(jsonRes.data), jsonRes));
            }
        });
    }

    private static boolean isDrlBundleEmpty(DrlBundle bundle) {
        return bundle == null || (bundle.totalScore <= 0.001d && bundle.activities.isEmpty());
    }

    private DrlBundle readCachedDrlBundle(
            List<DrlTermData> terms,
            DrlTermData targetTerm,
            long refreshTtl,
            int expectedGen
    ) {
        if (targetTerm == null || isBlank(targetTerm.nhhk) || !isCurrentGen(expectedGen)) {
            return null;
        }
        String scoreKey = scopedKey("drl_score_" + targetTerm.nhhk);
        String actKey = scopedKey("drl_act_" + targetTerm.nhhk);
        CacheEntry scoreEntry = readCache(scoreKey, refreshTtl, false, true, expectedGen);
        if (scoreEntry == null) {
            scoreEntry = readCache(scoreKey, refreshTtl, true, true, expectedGen);
        }
        if (scoreEntry == null || scoreEntry.data == null || !isCurrentGen(expectedGen)) {
            return null;
        }
        CacheEntry actEntry = readCache(actKey, refreshTtl, false, true, expectedGen);
        if (actEntry == null) {
            actEntry = readCache(actKey, refreshTtl, true, true, expectedGen);
        }
        if (!isCurrentGen(expectedGen)) {
            return null;
        }
        return TdtuM3eModels.parseDrlBundle(
                terms,
                targetTerm,
                new String(scoreEntry.data, StandardCharsets.UTF_8),
                actEntry != null && actEntry.data != null
                        ? new String(actEntry.data, StandardCharsets.UTF_8) : null
        );
    }

    private static final class DrlTermFetchResult {
        final ApiResult<String> scoresRes;
        final ApiResult<String> actsRes;
        final boolean abortedByGen;

        DrlTermFetchResult(ApiResult<String> scoresRes, ApiResult<String> actsRes, boolean abortedByGen) {
            this.scoresRes = scoresRes;
            this.actsRes = actsRes;
            this.abortedByGen = abortedByGen;
        }
    }

    private DrlTermFetchResult fetchDrlTermRaw(
            DrlTermData targetTerm,
            String token,
            long refreshTtl,
            boolean force,
            int expectedGen
    ) {
        String body = deviceBody() + "&nhhk=" + enc(targetTerm.nhhk);
        ApiResult<String> scoresRes = fetchCachedPost(
                scopedKey("drl_score_" + targetTerm.nhhk),
                "HoatDongPhongTrao/GetMucSuKienKetQua",
                body,
                token,
                refreshTtl,
                force,
                true,
                expectedGen
        );
        if (!scoresRes.unauthorized401 && !isCurrentGen(expectedGen)) {
            return new DrlTermFetchResult(scoresRes, null, true);
        }
        if (!scoresRes.ok) {
            return new DrlTermFetchResult(scoresRes, null, false);
        }
        ApiResult<String> actsRes = fetchCachedPost(
                scopedKey("drl_act_" + targetTerm.nhhk),
                "HoatDongPhongTrao/GetMucSuKienNoiDung",
                body,
                token,
                refreshTtl,
                force,
                true,
                expectedGen
        );
        if (!actsRes.unauthorized401 && !isCurrentGen(expectedGen)) {
            return new DrlTermFetchResult(scoresRes, actsRes, true);
        }
        return new DrlTermFetchResult(scoresRes, actsRes, false);
    }

    public void getDrlBundle(
            final DrlTermData term,
            final boolean force,
            final Callback<ApiResult<DrlBundle>> callback
    ) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<DrlBundle>unauthorized());
                    return;
                }
                long refreshTtl = getRefreshIntervalMs();
                long termsTtl = Math.max(TTL_TERMS_MS, refreshTtl);
                String termsKey = scopedKey("drl_terms");
                String defaultSemesterPref = TdtuRuntimeConfig.m3eDefaultSemester;
                boolean isAutoPref = "auto".equals(
                        TdtuPreferences.normalizeDefaultSemester(defaultSemesterPref));
                boolean explicitTermRequested = (term != null && !isBlank(term.nhhk));
                boolean deliveredStale = false;
                DrlTermData deliveredStaleTerm = null;
                if (!force) {
                    CacheEntry freshTerms = readCache(termsKey, termsTtl, false, true, expectedGen);
                    CacheEntry staleTerms = freshTerms != null ? freshTerms : readCache(termsKey, termsTtl, true, true, expectedGen);
                    if (staleTerms != null && staleTerms.data != null) {
                        List<DrlTermData> cTerms = TdtuM3eModels.parseDrlTerms(new String(staleTerms.data, StandardCharsets.UTF_8));
                        DrlTermData cActive = explicitTermRequested
                                ? term
                                : TdtuM3eModels.selectPreferredDrlTerm(cTerms, defaultSemesterPref);
                        if (cActive != null) {
                            String scoreKey = scopedKey("drl_score_" + cActive.nhhk);
                            String actKey = scopedKey("drl_act_" + cActive.nhhk);
                            CacheEntry freshScore = readCache(scoreKey, refreshTtl, false, true, expectedGen);
                            CacheEntry freshAct = readCache(actKey, refreshTtl, false, true, expectedGen);
                            if (freshTerms == null || freshScore == null || freshAct == null) {
                                CacheEntry staleScore = freshScore != null ? freshScore : readCache(scoreKey, refreshTtl, true, true, expectedGen);
                                if (staleScore != null && staleScore.data != null && isCurrentGen(expectedGen)) {
                                    CacheEntry staleAct = freshAct != null ? freshAct : readCache(actKey, refreshTtl, true, true, expectedGen);
                                    DrlBundle staleBundle = TdtuM3eModels.parseDrlBundle(
                                            cTerms,
                                            cActive,
                                            new String(staleScore.data, StandardCharsets.UTF_8),
                                            staleAct != null && staleAct.data != null ? new String(staleAct.data, StandardCharsets.UTF_8) : null
                                    );
                                    if (!explicitTermRequested && isAutoPref && isDrlBundleEmpty(staleBundle)
                                            && cTerms.size() >= 2 && cActive == cTerms.get(0)) {
                                        DrlBundle fallbackStale = readCachedDrlBundle(
                                                cTerms, cTerms.get(1), refreshTtl, expectedGen);
                                        if (fallbackStale != null && !isDrlBundleEmpty(fallbackStale)) {
                                            staleBundle = fallbackStale;
                                        }
                                    }
                                    if (isCurrentGen(expectedGen)) {
                                        deliverIfGen(callback, ApiResult.success(staleBundle, true), expectedGen);
                                        deliveredStale = true;
                                        deliveredStaleTerm = staleBundle.activeTerm;
                                    }
                                }
                            }
                        }
                    }
                }
                ApiResult<String> termsRes = fetchCachedPost(
                        termsKey,
                        "HoatDongPhongTrao/GetListHocKy",
                        deviceBody(),
                        token,
                        termsTtl,
                        force,
                        true,
                        expectedGen
                );
                if (!termsRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!termsRes.ok) {
                    if (termsRes.unauthorized401 || !deliveredStale) {
                        deliver(callback, copyError(termsRes));
                    }
                    return;
                }
                List<DrlTermData> terms = TdtuM3eModels.parseDrlTerms(termsRes.data);
                DrlTermData activeTerm = explicitTermRequested
                        ? term
                        : TdtuM3eModels.selectPreferredDrlTerm(terms, defaultSemesterPref);
                if (activeTerm == null) {
                    if (deliveredStale && termsRes.fromCache) {
                        return;
                    }
                    deliverIfGen(callback, ApiResult.wrap(
                            TdtuM3eModels.parseDrlBundle(terms, null, null, null), termsRes), expectedGen);
                    return;
                }
                DrlTermFetchResult primaryFetch = fetchDrlTermRaw(
                        activeTerm, token, refreshTtl, force, expectedGen);
                if (primaryFetch.abortedByGen) {
                    return;
                }
                if (!primaryFetch.scoresRes.ok) {
                    if (primaryFetch.scoresRes.unauthorized401 || !deliveredStale) {
                        deliver(callback, copyError(primaryFetch.scoresRes));
                    }
                    return;
                }
                if (primaryFetch.actsRes.unauthorized401) {
                    deliver(callback, ApiResult.<DrlBundle>unauthorized());
                    return;
                }
                DrlBundle bundle = TdtuM3eModels.parseDrlBundle(
                        terms,
                        activeTerm,
                        primaryFetch.scoresRes.data,
                        primaryFetch.actsRes.ok ? primaryFetch.actsRes.data : null
                );
                boolean anyFresh = !termsRes.fromCache
                        || !primaryFetch.scoresRes.fromCache
                        || (primaryFetch.actsRes.ok && !primaryFetch.actsRes.fromCache);
                boolean fromCache = computeMultiCallFromCache(
                        termsRes.fromCache,
                        primaryFetch.scoresRes.fromCache,
                        primaryFetch.actsRes.ok,
                        primaryFetch.actsRes.fromCache
                );

                ApiResult<?> activeScores = primaryFetch.scoresRes;
                ApiResult<?> activeActs = primaryFetch.actsRes;
                String staleErr = firstStaleOrError(activeScores, activeActs, termsRes);

                if (!explicitTermRequested && isAutoPref && isDrlBundleEmpty(bundle)
                        && terms.size() >= 2 && activeTerm == terms.get(0)) {
                    DrlTermData fallbackTerm = terms.get(1);
                    if (fallbackTerm != null && !isBlank(fallbackTerm.nhhk)) {
                        DrlTermFetchResult fallbackFetch = fetchDrlTermRaw(
                                fallbackTerm, token, refreshTtl, force, expectedGen);
                        if (fallbackFetch.abortedByGen) {
                            return;
                        }
                        if (fallbackFetch.scoresRes.unauthorized401
                                || (fallbackFetch.actsRes != null && fallbackFetch.actsRes.unauthorized401)) {
                            deliver(callback, ApiResult.<DrlBundle>unauthorized());
                            return;
                        }
                        if (fallbackFetch.scoresRes.ok) {
                            DrlBundle fallbackBundle = TdtuM3eModels.parseDrlBundle(
                                    terms,
                                    fallbackTerm,
                                    fallbackFetch.scoresRes.data,
                                    fallbackFetch.actsRes != null && fallbackFetch.actsRes.ok
                                            ? fallbackFetch.actsRes.data : null
                            );
                            if (!isDrlBundleEmpty(fallbackBundle)) {
                                bundle = fallbackBundle;
                                activeScores = fallbackFetch.scoresRes;
                                activeActs = fallbackFetch.actsRes;
                                staleErr = firstStaleOrError(activeScores, activeActs, termsRes);
                                anyFresh = anyFresh
                                        || !fallbackFetch.scoresRes.fromCache
                                        || (fallbackFetch.actsRes != null && fallbackFetch.actsRes.ok
                                                && !fallbackFetch.actsRes.fromCache);
                                fromCache = computeMultiCallFromCache(
                                        termsRes.fromCache,
                                        fallbackFetch.scoresRes.fromCache,
                                        fallbackFetch.actsRes != null && fallbackFetch.actsRes.ok,
                                        fallbackFetch.actsRes != null && fallbackFetch.actsRes.fromCache
                                );
                            }
                        }
                    }
                }

                boolean switchedFromStale = deliveredStale
                        && (deliveredStaleTerm == null || bundle.activeTerm == null
                        || !deliveredStaleTerm.nhhk.equals(bundle.activeTerm.nhhk));
                if (deliveredStale && !anyFresh && !switchedFromStale && staleErr.isEmpty()) {
                    return;
                }
                ApiResult<DrlBundle> out = !staleErr.isEmpty()
                        ? ApiResult.staleFallback(bundle, staleErr)
                        : ApiResult.success(bundle, fromCache);
                deliverIfGen(callback, out, expectedGen);
            }
        });
    }

    // =========================================================================
    // Notices & Personal Notifications
    // =========================================================================

    public void getImportantNotices(final boolean force, final Callback<ApiResult<List<NoticeItem>>> callback) {
        getImportantNotices(0, 20, force, callback);
    }

    public void getImportantNotices(
            final int offset,
            final int limit,
            final boolean force,
            final Callback<ApiResult<List<NoticeItem>>> callback
    ) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<List<NoticeItem>>unauthorized());
                    return;
                }
                int safeOffset = Math.max(0, offset);
                int safeLimit = Math.max(1, Math.min(50, limit));
                String url = STUDENT_NEWS_BASE_URL + "LayThongBaoQuanTrongSinhVien?offset="
                        + safeOffset + "&limit=" + safeLimit;
                ApiResult<String> jsonRes = fetchCachedUrl(
                        "GET",
                        scopedKey("notices_important_" + safeOffset + "_" + safeLimit),
                        url,
                        null,
                        token,
                        getRefreshIntervalMs(),
                        force,
                        true,
                        false,
                        expectedGen,
                        new Callback<String>() {
                            @Override
                            public void onResult(String staleJson) {
                                if (isCurrentGen(expectedGen)) {
                                    deliverIfGen(callback, ApiResult.success(
                                            TdtuM3eModels.parseNotices(staleJson, true, false), true), expectedGen);
                                }
                            }
                        }
                );
                if (jsonRes == null) {
                    return;
                }
                if (!jsonRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!jsonRes.ok) {
                    deliver(callback, copyError(jsonRes));
                    return;
                }
                deliverIfGen(callback, ApiResult.wrap(
                        TdtuM3eModels.parseNotices(jsonRes.data, true, false), jsonRes), expectedGen);
            }
        });
    }

    public void getLatestNotices(final boolean force, final Callback<ApiResult<List<NoticeItem>>> callback) {
        getLatestNotices(0, 20, force, callback);
    }

    public void getLatestNotices(
            final int offset,
            final int limit,
            final boolean force,
            final Callback<ApiResult<List<NoticeItem>>> callback
    ) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<List<NoticeItem>>unauthorized());
                    return;
                }
                int safeOffset = Math.max(0, offset);
                int safeLimit = Math.max(1, Math.min(50, limit));
                String url = STUDENT_NEWS_BASE_URL + "LayThongBaoMoiSinhVien?offset="
                        + safeOffset + "&limit=" + safeLimit;
                ApiResult<String> jsonRes = fetchCachedUrl(
                        "GET",
                        scopedKey("notices_latest_" + safeOffset + "_" + safeLimit),
                        url,
                        null,
                        token,
                        getRefreshIntervalMs(),
                        force,
                        true,
                        false,
                        expectedGen,
                        new Callback<String>() {
                            @Override
                            public void onResult(String staleJson) {
                                if (isCurrentGen(expectedGen)) {
                                    deliverIfGen(callback, ApiResult.success(
                                            TdtuM3eModels.parseNotices(staleJson, false, false), true), expectedGen);
                                }
                            }
                        }
                );
                if (jsonRes == null) {
                    return;
                }
                if (!jsonRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!jsonRes.ok) {
                    deliver(callback, copyError(jsonRes));
                    return;
                }
                deliverIfGen(callback, ApiResult.wrap(
                        TdtuM3eModels.parseNotices(jsonRes.data, false, false), jsonRes), expectedGen);
            }
        });
    }

    public void getNoticeTopics(final boolean force, final Callback<ApiResult<List<NoticeTopic>>> callback) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<List<NoticeTopic>>unauthorized());
                    return;
                }
                ApiResult<String> jsonRes = fetchCachedUrl(
                        "GET",
                        scopedKey("notices_topics"),
                        STUDENT_NEWS_BASE_URL + "GetDanhSachChuDe_TheoSinhVien",
                        null,
                        token,
                        Math.max(TTL_TERMS_MS, getRefreshIntervalMs()),
                        force,
                        true,
                        false,
                        expectedGen,
                        new Callback<String>() {
                            @Override
                            public void onResult(String staleJson) {
                                if (isCurrentGen(expectedGen)) {
                                    deliverIfGen(callback, ApiResult.success(
                                            TdtuM3eModels.parseNoticeTopics(staleJson), true), expectedGen);
                                }
                            }
                        }
                );
                if (jsonRes == null) {
                    return;
                }
                if (!jsonRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!jsonRes.ok) {
                    deliver(callback, copyError(jsonRes));
                    return;
                }
                deliverIfGen(callback, ApiResult.wrap(
                        TdtuM3eModels.parseNoticeTopics(jsonRes.data), jsonRes), expectedGen);
            }
        });
    }

    public void getNoticesByTopic(
            final int topicId,
            final int offset,
            final int limit,
            final boolean force,
            final Callback<ApiResult<List<NoticeItem>>> callback
    ) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<List<NoticeItem>>unauthorized());
                    return;
                }
                int safeTopicId = Math.max(0, topicId);
                int safeOffset = Math.max(0, offset);
                int safeLimit = Math.max(1, Math.min(50, limit));
                String url = STUDENT_NEWS_BASE_URL + "LayThongBaoTheoChuDeID?chuDeID="
                        + safeTopicId + "&offset=" + safeOffset + "&limit=" + safeLimit;
                ApiResult<String> jsonRes = fetchCachedUrl(
                        "GET",
                        scopedKey("notices_topic_" + safeTopicId + "_" + safeOffset + "_" + safeLimit),
                        url,
                        null,
                        token,
                        getRefreshIntervalMs(),
                        force,
                        true,
                        false,
                        expectedGen,
                        new Callback<String>() {
                            @Override
                            public void onResult(String staleJson) {
                                if (isCurrentGen(expectedGen)) {
                                    deliverIfGen(callback, ApiResult.success(
                                            TdtuM3eModels.parseNotices(staleJson, false, false), true), expectedGen);
                                }
                            }
                        }
                );
                if (jsonRes == null) {
                    return;
                }
                if (!jsonRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!jsonRes.ok) {
                    deliver(callback, copyError(jsonRes));
                    return;
                }
                deliverIfGen(callback, ApiResult.wrap(
                        TdtuM3eModels.parseNotices(jsonRes.data, false, false), jsonRes), expectedGen);
            }
        });
    }

    public void getAllNoticesMergedFirstPage(
            final boolean force,
            final Callback<ApiResult<List<NoticeItem>>> callback
    ) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<List<NoticeItem>>unauthorized());
                    return;
                }
                long ttl = getRefreshIntervalMs();
                String latestKey = scopedKey("notices_latest_0_20");
                String topicAllKey = scopedKey("notices_topic_0_0_20");
                boolean deliveredStale = false;
                if (!force) {
                    CacheEntry freshLatest = readCache(latestKey, ttl, false, true, expectedGen);
                    CacheEntry freshTopicAll = readCache(topicAllKey, ttl, false, true, expectedGen);
                    if (freshLatest == null || freshTopicAll == null) {
                        CacheEntry staleLatest = freshLatest != null ? freshLatest : readCache(latestKey, ttl, true, true, expectedGen);
                        CacheEntry staleTopicAll = freshTopicAll != null ? freshTopicAll : readCache(topicAllKey, ttl, true, true, expectedGen);
                        if ((staleLatest != null && staleLatest.data != null)
                                || (staleTopicAll != null && staleTopicAll.data != null)) {
                            List<NoticeItem> sLatest = (staleLatest != null && staleLatest.data != null)
                                    ? TdtuM3eModels.parseNotices(new String(staleLatest.data, StandardCharsets.UTF_8), false, false)
                                    : Collections.<NoticeItem>emptyList();
                            List<NoticeItem> sTopicAll = (staleTopicAll != null && staleTopicAll.data != null)
                                    ? TdtuM3eModels.parseNotices(new String(staleTopicAll.data, StandardCharsets.UTF_8), false, false)
                                    : Collections.<NoticeItem>emptyList();
                            if (isCurrentGen(expectedGen)) {
                                deliverIfGen(callback, ApiResult.success(
                                        TdtuM3eModels.mergeNoticeLists(sLatest, sTopicAll), true), expectedGen);
                                deliveredStale = true;
                            }
                        }
                    }
                }
                // Run sequentially inside a single worker task to avoid deadlocking the 4-thread pool.
                ApiResult<String> latestRes = fetchCachedUrl(
                        "GET",
                        latestKey,
                        STUDENT_NEWS_BASE_URL + "LayThongBaoMoiSinhVien?offset=0&limit=20",
                        null,
                        token,
                        ttl,
                        force,
                        true,
                        false,
                        expectedGen,
                        null
                );
                if (latestRes.unauthorized401) {
                    deliver(callback, ApiResult.<List<NoticeItem>>unauthorized());
                    return;
                }
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                ApiResult<String> topicAllRes = fetchCachedUrl(
                        "GET",
                        topicAllKey,
                        STUDENT_NEWS_BASE_URL + "LayThongBaoTheoChuDeID?chuDeID=0&offset=0&limit=20",
                        null,
                        token,
                        ttl,
                        force,
                        true,
                        false,
                        expectedGen,
                        null
                );
                if (topicAllRes.unauthorized401) {
                    deliver(callback, ApiResult.<List<NoticeItem>>unauthorized());
                    return;
                }
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                if (!latestRes.ok && !topicAllRes.ok) {
                    if (!deliveredStale) {
                        ApiResult<?> errSrc = !isBlank(latestRes.errorMessage) ? latestRes : topicAllRes;
                        deliver(callback, copyError(errSrc));
                    }
                    return;
                }
                String staleErr = firstStaleOrError(latestRes, topicAllRes);
                boolean anyFresh = (latestRes.ok && !latestRes.fromCache)
                        || (topicAllRes.ok && !topicAllRes.fromCache);
                if (deliveredStale && !anyFresh && staleErr.isEmpty()) {
                    return;
                }
                List<NoticeItem> latest = latestRes.ok
                        ? TdtuM3eModels.parseNotices(latestRes.data, false, false)
                        : Collections.<NoticeItem>emptyList();
                List<NoticeItem> topicAll = topicAllRes.ok
                        ? TdtuM3eModels.parseNotices(topicAllRes.data, false, false)
                        : Collections.<NoticeItem>emptyList();
                boolean fromCache = (latestRes.ok && latestRes.fromCache)
                        || (topicAllRes.ok && topicAllRes.fromCache);
                List<NoticeItem> merged = TdtuM3eModels.mergeNoticeLists(latest, topicAll);
                ApiResult<List<NoticeItem>> out = !staleErr.isEmpty()
                        ? ApiResult.staleFallback(merged, staleErr)
                        : ApiResult.success(merged, fromCache);
                deliverIfGen(callback, out, expectedGen);
            }
        });
    }

    public void getPersonalNotifications(
            final boolean force,
            final Callback<ApiResult<List<NoticeItem>>> callback
    ) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<List<NoticeItem>>unauthorized());
                    return;
                }
                ApiResult<String> jsonRes = fetchCachedPostSwr(
                        scopedKey("noti_personal"),
                        "NotificationUser/GetListNotiByUserID",
                        deviceBody(),
                        token,
                        getRefreshIntervalMs(),
                        force,
                        true,
                        expectedGen,
                        new Callback<String>() {
                            @Override
                            public void onResult(String staleJson) {
                                if (isCurrentGen(expectedGen)) {
                                    deliverIfGen(callback, ApiResult.success(
                                            TdtuM3eModels.parseNotices(staleJson, false, true), true), expectedGen);
                                }
                            }
                        }
                );
                if (jsonRes == null) {
                    return;
                }
                if (!jsonRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!jsonRes.ok) {
                    deliver(callback, copyError(jsonRes));
                    return;
                }
                deliverIfGen(callback, ApiResult.wrap(
                        TdtuM3eModels.parseNotices(jsonRes.data, false, true), jsonRes), expectedGen);
            }
        });
    }

    public void getUnreadNotificationCount(final Callback<ApiResult<Integer>> callback) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<Integer>unauthorized());
                    return;
                }
                String url = BASE_URL + "NotificationUser/GetNotificationChuaXem";
                String activeOutage = getActiveHostOutageError(url, false);
                if (activeOutage != null) {
                    deliver(callback, ApiResult.<Integer>error(activeOutage));
                    return;
                }
                HttpResponse res = executeRequest(
                        "POST",
                        url,
                        deviceBody(),
                        token,
                        true
                );
                if (res.unauthorized) {
                    deliverUnauthorized(callback, token, expectedGen);
                    return;
                }
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                if (!res.isOk()) {
                    deliver(callback, ApiResult.<Integer>error(!isBlank(res.error) ? res.error : TdtuM3eStrings.get("error_network")));
                    return;
                }
                deliver(callback, ApiResult.success(TdtuM3eModels.parseUnreadCount(res.asUtf8()), false));
            }
        });
    }

    public void getNoticeDetail(final NoticeItem notice, final Callback<ApiResult<NoticeItem>> callback) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                if (notice == null) {
                    deliver(callback, ApiResult.<NoticeItem>error(TdtuM3eStrings.get("reader_empty")));
                    return;
                }
                if (notice.isPersonalInbox || !isBlank(notice.htmlContent)) {
                    deliver(callback, ApiResult.success(notice, false));
                    return;
                }
                if (isBlank(notice.id)) {
                    deliver(callback, ApiResult.<NoticeItem>error(TdtuM3eStrings.get("reader_empty")));
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<NoticeItem>unauthorized());
                    return;
                }
                String encodedId = enc(notice.id);
                ApiResult<String> jsonRes = fetchCachedUrl(
                        "GET",
                        scopedKey("notice_det_" + notice.id),
                        STUDENT_NEWS_BASE_URL + "LayThongBaoChiTiet?tinTucID=" + encodedId,
                        null,
                        token,
                        getRefreshIntervalMs(),
                        false,
                        true,
                        false,
                        expectedGen,
                        null
                );
                if (!jsonRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (jsonRes.unauthorized401) {
                    deliver(callback, copyError(jsonRes));
                    return;
                }
                NoticeItem parsed = jsonRes.ok ? TdtuM3eModels.parseNoticeDetail(notice, jsonRes.data) : null;
                boolean needFallback = parsed == null
                        || (isBlank(parsed.htmlContent) && parsed.attachments.isEmpty());
                if (needFallback) {
                    ApiResult<String> fallbackRes = fetchCachedUrl(
                            "GET",
                            scopedKey("notice_det_fb_" + notice.id),
                            BASE_URL + "ThongBaoSinhVien/LayThongBaoChiTiet?tinTucID=" + encodedId,
                            null,
                            token,
                            getRefreshIntervalMs(),
                            false,
                            true,
                            false,
                            expectedGen,
                            null
                    );
                    if (!fallbackRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                        return;
                    }
                    if (fallbackRes.unauthorized401) {
                        deliver(callback, copyError(fallbackRes));
                        return;
                    }
                    if (fallbackRes.ok) {
                        NoticeItem fbParsed = TdtuM3eModels.parseNoticeDetail(notice, fallbackRes.data);
                        if (parsed == null
                                || !isBlank(fbParsed.htmlContent)
                                || !fbParsed.attachments.isEmpty()) {
                            deliverIfGen(callback, ApiResult.wrap(fbParsed, fallbackRes), expectedGen);
                            return;
                        }
                    }
                }
                if (parsed == null) {
                    deliver(callback, copyError(jsonRes));
                    return;
                }
                deliverIfGen(callback, ApiResult.wrap(parsed, jsonRes), expectedGen);
            }
        });
    }

    public void getNews(
            final int limit,
            final int offset,
            final boolean force,
            final Callback<ApiResult<List<NewsItem>>> callback
    ) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                int safeLimit = Math.max(1, Math.min(50, limit));
                int safeOffset = Math.max(0, offset);
                String lang = TdtuM3eStrings.isVietnamese() ? "vi" : "en";
                String fullUrl = BASE_URL + "TinTuc/GetTinTucByPageAndLength?LIMIT=" + safeLimit
                        + "&OFFSET=" + safeOffset
                        + "&ngonngu=" + lang
                        + "&mahedaotao=0";
                String cacheKey = "public_news_" + lang + "_" + safeLimit + "_" + safeOffset;
                ApiResult<String> jsonRes = fetchCachedUrl(
                        "GET",
                        cacheKey,
                        fullUrl,
                        null,
                        null,
                        getRefreshIntervalMs(),
                        force,
                        true,
                        false,
                        expectedGen,
                        new Callback<String>() {
                            @Override
                            public void onResult(String staleJson) {
                                if (isCurrentGen(expectedGen)) {
                                    deliverIfGen(callback, ApiResult.success(
                                            TdtuM3eModels.parseNews(staleJson), true), expectedGen);
                                }
                            }
                        }
                );
                if (jsonRes == null) {
                    return;
                }
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                if (!jsonRes.ok) {
                    deliver(callback, copyError(jsonRes));
                    return;
                }
                deliverIfGen(callback, ApiResult.wrap(
                        TdtuM3eModels.parseNews(jsonRes.data), jsonRes), expectedGen);
            }
        });
    }

    public void getNewsDetail(final NewsItem item, final Callback<ApiResult<NewsItem>> callback) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                if (item == null || isBlank(item.articlePath)) {
                    deliver(callback, ApiResult.<NewsItem>error(TdtuM3eStrings.get("reader_empty")));
                    return;
                }
                if (!isBlank(item.htmlContent)) {
                    deliver(callback, ApiResult.success(item, false));
                    return;
                }
                String fullUrl = BASE_URL + "TinTuc/GetTinTruongGetNoiDungByUrl?url=" + enc(item.articlePath);
                String keySuffix = !isBlank(item.id)
                        ? item.id
                        : TdtuM3eSession.sha256HexSafe(item.articlePath);
                String cacheKey = "public_news_det_" + keySuffix;
                ApiResult<String> res = fetchCachedUrl(
                        "GET",
                        cacheKey,
                        fullUrl,
                        null,
                        null,
                        getRefreshIntervalMs(),
                        false,
                        true,
                        true,
                        expectedGen,
                        null
                );
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                if (!res.ok) {
                    deliver(callback, copyError(res));
                    return;
                }
                String html = TdtuM3eModels.parseNewsDetailHtml(res.data);
                if (isBlank(html)) {
                    if (!res.fromCache) {
                        removeCache(cacheKey);
                    }
                    deliver(callback, ApiResult.<NewsItem>error(TdtuM3eStrings.get("reader_empty")));
                    return;
                }
                deliverIfGen(callback, ApiResult.wrap(item.withHtml(html), res), expectedGen);
            }
        });
    }

    public void markNotificationRead(final String id, final Callback<ApiResult<Boolean>> callback) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<Boolean>unauthorized());
                    return;
                }
                String body = deviceBody()
                        + "&id=" + enc(id)
                        + "&notificationId=" + enc(id)
                        + "&NotificationID=" + enc(id);
                HttpResponse res = executeRequest(
                        "POST",
                        BASE_URL + "NotificationUser/UpdateIsDaXem",
                        body,
                        token,
                        true
                );
                if (res.unauthorized) {
                    deliverUnauthorized(callback, token, expectedGen);
                    return;
                }
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                if (!res.isOk()) {
                    deliver(callback, ApiResult.<Boolean>error(
                            !isBlank(res.error) ? res.error : TdtuM3eStrings.get("error_generic")));
                    return;
                }
                removeCache(scopedKey("noti_personal"));
                deliver(callback, ApiResult.success(Boolean.TRUE, false));
            }
        });
    }

    public void markAllNotificationsRead(final Callback<ApiResult<Boolean>> callback) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<Boolean>unauthorized());
                    return;
                }
                HttpResponse res = executeRequest(
                        "POST",
                        BASE_URL + "NotificationUser/UpdateXemTatCa",
                        deviceBody(),
                        token,
                        true
                );
                if (res.unauthorized) {
                    deliverUnauthorized(callback, token, expectedGen);
                    return;
                }
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                if (!res.isOk()) {
                    deliver(callback, ApiResult.<Boolean>error(
                            !isBlank(res.error) ? res.error : TdtuM3eStrings.get("error_generic")));
                    return;
                }
                removeCache(scopedKey("noti_personal"));
                deliver(callback, ApiResult.success(Boolean.TRUE, false));
            }
        });
    }

    // =========================================================================
    // Handbook, Regulations, Moodle
    // =========================================================================

    public void getHandbook(final boolean force, final Callback<ApiResult<List<HandbookSection>>> callback) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                String authToken = isBlank(token) ? null : token;
                String body = isBlank(token) ? "" : deviceBody();
                ApiResult<String> jsonRes = fetchCachedPostSwr(
                        "public_handbook_v2",
                        "SoTaySinhVien/GetAllMenu_V2",
                        body,
                        authToken,
                        getRefreshIntervalMs(),
                        force,
                        true,
                        expectedGen,
                        new Callback<String>() {
                            @Override
                            public void onResult(String staleJson) {
                                if (isCurrentGen(expectedGen)) {
                                    deliverIfGen(callback, ApiResult.success(
                                            TdtuM3eModels.parseHandbook(staleJson), true), expectedGen);
                                }
                            }
                        }
                );
                if (jsonRes == null) {
                    return;
                }
                if (!jsonRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!jsonRes.ok) {
                    deliver(callback, copyError(jsonRes));
                    return;
                }
                deliverIfGen(callback, ApiResult.wrap(TdtuM3eModels.parseHandbook(jsonRes.data), jsonRes), expectedGen);
            }
        });
    }

    public void getRegulations(final boolean force, final Callback<ApiResult<List<RegulationItem>>> callback) {
        final int expectedGen = getSessionGeneration();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (!isCurrentGen(expectedGen)) {
                    return;
                }
                String token = TdtuM3eSession.getToken();
                if (isBlank(token)) {
                    deliver(callback, ApiResult.<List<RegulationItem>>unauthorized());
                    return;
                }
                ApiResult<String> jsonRes = fetchCachedPostSwr(
                        scopedKey("regulations"),
                        "QuyChe/DanhSachQuyChe",
                        deviceBody(),
                        token,
                        getRefreshIntervalMs(),
                        force,
                        true,
                        expectedGen,
                        new Callback<String>() {
                            @Override
                            public void onResult(String staleJson) {
                                if (isCurrentGen(expectedGen)) {
                                    deliverIfGen(callback, ApiResult.success(
                                            TdtuM3eModels.parseRegulations(staleJson), true), expectedGen);
                                }
                            }
                        }
                );
                if (jsonRes == null) {
                    return;
                }
                if (!jsonRes.unauthorized401 && !isCurrentGen(expectedGen)) {
                    return;
                }
                if (!jsonRes.ok) {
                    deliver(callback, copyError(jsonRes));
                    return;
                }
                deliverIfGen(callback, ApiResult.wrap(TdtuM3eModels.parseRegulations(jsonRes.data), jsonRes), expectedGen);
            }
        });
    }

    // =========================================================================
    // Cached Request Helpers
    // =========================================================================

    private ApiResult<String> fetchCachedPost(
            String cacheKey,
            String relativeUrl,
            String formBody,
            String token,
            long ttlMs,
            boolean force,
            boolean persistToDisk,
            int expectedGen
    ) {
        return fetchCached("POST", cacheKey, relativeUrl, formBody, token, ttlMs, force, persistToDisk, expectedGen, null);
    }

    private ApiResult<String> fetchCachedPostSwr(
            String cacheKey,
            String relativeUrl,
            String formBody,
            String token,
            long ttlMs,
            boolean force,
            boolean persistToDisk,
            int expectedGen,
            Callback<String> staleEarly
    ) {
        return fetchCached("POST", cacheKey, relativeUrl, formBody, token, ttlMs, force, persistToDisk, expectedGen, staleEarly);
    }

    private ApiResult<String> fetchCached(
            String method,
            String cacheKey,
            String relativeUrl,
            String formBody,
            String token,
            long ttlMs,
            boolean force,
            boolean persistToDisk,
            int expectedGen,
            Callback<String> staleEarly
    ) {
        return fetchCachedUrl(
                method,
                cacheKey,
                BASE_URL + relativeUrl,
                formBody,
                token,
                ttlMs,
                force,
                persistToDisk,
                false,
                expectedGen,
                staleEarly
        );
    }

    private ApiResult<String> fetchCachedUrl(
            String method,
            String cacheKey,
            String fullUrl,
            String formBody,
            String token,
            long ttlMs,
            boolean force,
            boolean persistToDisk,
            boolean allowNonJsonBody,
            int expectedGen,
            Callback<String> staleEarly
    ) {
        boolean deliveredStale = false;
        String staleUtf8 = null;
        if (!force) {
            CacheEntry fresh = readCache(cacheKey, ttlMs, false, persistToDisk, expectedGen);
            if (fresh != null && fresh.data != null) {
                return ApiResult.success(new String(fresh.data, StandardCharsets.UTF_8), true);
            }
        }
        String activeOutage = getActiveHostOutageError(fullUrl, force);
        if (activeOutage != null) {
            CacheEntry stale = readCache(cacheKey, ttlMs, true, persistToDisk, expectedGen);
            if (stale != null && stale.data != null) {
                return ApiResult.staleFallback(new String(stale.data, StandardCharsets.UTF_8), activeOutage);
            }
            return ApiResult.error(activeOutage);
        }
        if (!force && staleEarly != null) {
            CacheEntry stale = readCache(cacheKey, ttlMs, true, persistToDisk, expectedGen);
            if (stale != null && stale.data != null) {
                if (!isCurrentGen(expectedGen)) {
                    return null;
                }
                staleUtf8 = new String(stale.data, StandardCharsets.UTF_8);
                try {
                    staleEarly.onResult(staleUtf8);
                    deliveredStale = true;
                } catch (Throwable ignored) {
                }
            }
        }
        boolean sendAuth = !isBlank(token);
        HttpResponse res = executeRequest(method, fullUrl, formBody, token, sendAuth);
        if (res.unauthorized && sendAuth) {
            ApiResult<String> result = unauthorizedResult(token, expectedGen);
            return deliveredStale && !result.unauthorized401 ? null : result;
        }
        if (!isCurrentGen(expectedGen)) {
            return deliveredStale ? null : ApiResult.error(TdtuM3eStrings.get("error_generic"));
        }
        String cause;
        if (res.isOk()) {
            String utf8 = res.asUtf8();
            if (looksLikeCaptivePortalHtml(utf8)) {
                cause = TdtuM3eStrings.get("error_captive_portal");
            } else if (allowNonJsonBody) {
                if (!isBlank(utf8)) {
                    writeCache(cacheKey, res.body, persistToDisk, expectedGen);
                }
                return ApiResult.success(utf8, false);
            } else if (looksLikeJson(utf8)) {
                writeCache(cacheKey, res.body, persistToDisk, expectedGen);
                return ApiResult.success(utf8, false);
            } else {
                cause = TdtuM3eStrings.get("error_generic");
            }
        } else {
            cause = !isBlank(res.error) ? res.error : TdtuM3eStrings.get("error_network");
        }
        if (staleUtf8 != null) {
            return ApiResult.staleFallback(staleUtf8, cause);
        }
        CacheEntry stale = readCache(cacheKey, ttlMs, true, persistToDisk, expectedGen);
        if (stale != null && stale.data != null) {
            return ApiResult.staleFallback(new String(stale.data, StandardCharsets.UTF_8), cause);
        }
        return ApiResult.error(cause);
    }

    private HttpResponse executeRequest(
            String method,
            String fullUrl,
            String formBody,
            String bearerToken,
            boolean requireAuth
    ) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(fullUrl);
            conn = (HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod(method);
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setRequestProperty("Accept", "application/json, text/plain, */*");

            if (requireAuth) {
                String normalized = TdtuM3eSession.normalizeBearerToken(bearerToken);
                if (normalized == null) {
                    return new HttpResponse(-1, null, false, TdtuM3eStrings.get("error_unauthorized"));
                }
                conn.setRequestProperty("Authorization", "Bearer " + normalized);
            }

            if ("POST".equals(method)) {
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
                byte[] payload = (formBody != null ? formBody : "").getBytes(StandardCharsets.UTF_8);
                conn.setFixedLengthStreamingMode(payload.length);
                try (OutputStream out = conn.getOutputStream()) {
                    out.write(payload);
                }
            }

            int status = conn.getResponseCode();
            if (status == 401) {
                return new HttpResponse(401, null, true, TdtuM3eStrings.get("error_unauthorized"));
            }
            if (status < 200 || status >= 300) {
                String errMsg = classifyHttpStatus(status);
                if (isOutageFailure(status, null)) {
                    recordHostOutage(fullUrl, status, null);
                }
                return new HttpResponse(status, null, false, errMsg);
            }
            try (InputStream in = conn.getInputStream()) {
                byte[] bytes = readBytesCapped(in);
                recordHostSuccess(fullUrl);
                return new HttpResponse(status, bytes, false, null);
            }
        } catch (Throwable t) {
            String errMsg = classifyThrowable(t);
            if (isOutageFailure(-1, t)) {
                recordHostOutage(fullUrl, -1, t);
            }
            return new HttpResponse(-1, null, false, errMsg);
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    // =========================================================================
    // Error Classification & Per-Host Outage Cooldown
    // =========================================================================

    private static String classifyThrowableKey(Throwable t) {
        Throwable cur = t;
        for (int depth = 0; cur != null && depth < 5; depth++) {
            if (cur instanceof SocketTimeoutException || cur instanceof InterruptedIOException) {
                return "error_timeout";
            }
            if (cur instanceof UnknownHostException) {
                return "error_network";
            }
            if (cur instanceof SSLException) {
                return "error_ssl";
            }
            if (cur instanceof ConnectException
                    || cur instanceof NoRouteToHostException
                    || cur instanceof SocketException) {
                return "error_server_unreachable";
            }
            Throwable next = cur.getCause();
            if (next == null || next == cur) {
                break;
            }
            cur = next;
        }
        return "error_network";
    }

    private static String classifyHttpStatusKey(int status) {
        if (status == 401) {
            return "error_unauthorized";
        }
        if (status == 429) {
            return "error_rate_limited";
        }
        if (status == 408 || status == 504) {
            return "error_timeout";
        }
        if (status >= 500 && status <= 599) {
            return "error_server_down";
        }
        return "error_generic";
    }

    private static String formatErrorKey(String errorKey, int httpStatus, String fallbackMessage) {
        if ("error_server_down".equals(errorKey)) {
            return TdtuM3eStrings.format("error_server_down", httpStatus);
        }
        if (!isBlank(errorKey)) {
            return TdtuM3eStrings.get(errorKey);
        }
        return !isBlank(fallbackMessage)
                ? fallbackMessage
                : TdtuM3eStrings.get("error_server_unreachable");
    }

    public static String classifyThrowable(Throwable t) {
        return TdtuM3eStrings.get(classifyThrowableKey(t));
    }

    public static String classifyHttpStatus(int status) {
        return formatErrorKey(classifyHttpStatusKey(status), status, null);
    }

    public static boolean isOutageFailure(int status, Throwable t) {
        if (status == 401 || status == 400 || status == 404) {
            return false;
        }
        if ((status >= 500 && status <= 599) || status == 408 || status == 429) {
            return true;
        }
        Throwable cur = t;
        for (int depth = 0; cur != null && depth < 5; depth++) {
            if (cur instanceof IOException) {
                String msg = cur.getMessage();
                if (msg != null && msg.contains("Response exceeds")) {
                    return false;
                }
                return true;
            }
            Throwable next = cur.getCause();
            if (next == null || next == cur) {
                break;
            }
            cur = next;
        }
        return false;
    }

    private static String extractHostKey(String fullUrl) {
        if (isBlank(fullUrl)) {
            return null;
        }
        String host = null;
        try {
            host = new URI(fullUrl).getHost();
        } catch (Throwable ignored) {
        }
        if (isBlank(host)) {
            try {
                host = new URL(fullUrl).getHost();
            } catch (Throwable ignored) {
            }
        }
        return !isBlank(host) ? host.trim().toLowerCase(Locale.US) : null;
    }

    private static long monotonicNowMs() {
        return System.nanoTime() / 1_000_000L;
    }

    static String getActiveHostOutageError(String fullUrl, boolean force) {
        return checkHostOutageAt(fullUrl, force, monotonicNowMs());
    }

    public static void recordHostSuccess(String fullUrl) {
        String host = extractHostKey(fullUrl);
        if (host != null) {
            HOST_CIRCUITS.remove(host);
        }
    }

    static void recordHostOutage(String fullUrl, int status, Throwable t) {
        recordHostOutageAt(fullUrl, status, t, monotonicNowMs());
    }

    private static void recordHostOutageAt(String fullUrl, int status, Throwable t, long nowMs) {
        if (t != null) {
            recordHostOutageState(fullUrl, classifyThrowableKey(t), 0, null, nowMs);
        } else {
            recordHostOutageState(fullUrl, classifyHttpStatusKey(status), status, null, nowMs);
        }
    }

    private static void recordHostOutageAt(String fullUrl, String errorMsg, long nowMs) {
        recordHostOutageState(fullUrl, null, 0, errorMsg, nowMs);
    }

    private static void recordHostOutageState(
            String fullUrl,
            String errorKey,
            int httpStatus,
            String fallbackMessage,
            long nowMs
    ) {
        String host = extractHostKey(fullUrl);
        if (host == null) {
            return;
        }
        HostCircuitState state = HOST_CIRCUITS.get(host);
        if (state == null) {
            HostCircuitState created = new HostCircuitState();
            HostCircuitState existing = HOST_CIRCUITS.putIfAbsent(host, created);
            state = existing != null ? existing : created;
        }
        synchronized (state) {
            if ((state.hasFailure && (nowMs - state.lastFailureAtMs) > HOST_COOLDOWN_MS)
                    || (state.open && nowMs >= state.openUntilMs)) {
                state.consecutiveFailures = 0;
                state.open = false;
                state.openUntilMs = 0L;
                state.forceDedupUntilMs = 0L;
            }
            state.consecutiveFailures++;
            state.hasFailure = true;
            state.lastFailureAtMs = nowMs;
            state.errorKey = errorKey;
            state.httpStatus = httpStatus;
            state.fallbackMessage = fallbackMessage;
            if (state.consecutiveFailures >= HOST_FAILURE_THRESHOLD) {
                state.open = true;
                state.openUntilMs = nowMs + HOST_COOLDOWN_MS;
                state.forceDedupUntilMs = nowMs + FORCE_BURST_DEDUP_MS;
            }
        }
    }

    private static String checkHostOutageAt(String fullUrl, boolean force, long nowMs) {
        String host = extractHostKey(fullUrl);
        if (host == null) {
            return null;
        }
        HostCircuitState state = HOST_CIRCUITS.get(host);
        if (state == null) {
            return null;
        }
        synchronized (state) {
            if (!state.open || nowMs >= state.openUntilMs) {
                return null;
            }
            if (force && nowMs >= state.forceDedupUntilMs) {
                return null;
            }
            return formatErrorKey(state.errorKey, state.httpStatus, state.fallbackMessage);
        }
    }

    private static byte[] readBytesCapped(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int total = 0;
        int read;
        while ((read = in.read(buffer)) != -1) {
            total += read;
            if (total > MAX_RESPONSE_BYTES) {
                throw new IOException("Response exceeds 2 MiB limit");
            }
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }

    // =========================================================================
    // Cache Storage (Bounded LRU Memory + Capped Disk)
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
            if (expectedGen >= 0 && !isCurrentGen(expectedGen)) {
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

    private CacheEntry readCache(String key, long ttlMs, boolean allowStale, boolean persistToDisk, int expectedGen) {
        if (!isCurrentGen(expectedGen)) {
            return null;
        }
        long now = System.currentTimeMillis();
        CacheEntry mem = getMemoryCache(key);
        if (mem != null) {
            if (allowStale || (now - mem.savedAtMs) < ttlMs) {
                return isCurrentGen(expectedGen) ? mem : null;
            }
        }
        if (!persistToDisk) {
            return null;
        }
        File file = cacheFile(key);
        if (file == null) {
            return null;
        }
        synchronized (diskLock) {
            if (!isCurrentGen(expectedGen)) {
                return null;
            }
            if (!file.isFile()) {
                return null;
            }
            long lastMod = file.lastModified();
            if (!allowStale && lastMod > 0 && (now - lastMod) >= ttlMs) {
                return null;
            }
            try (FileInputStream in = new FileInputStream(file)) {
                byte[] bytes = readBytesCapped(in);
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

    private void writeCache(String key, byte[] bytes, boolean persistToDisk, int expectedGen) {
        if (bytes == null || bytes.length == 0 || bytes.length > MAX_RESPONSE_BYTES) {
            return;
        }
        if (!isCurrentGen(expectedGen)) {
            return;
        }
        long now = System.currentTimeMillis();
        putMemoryCache(key, new CacheEntry(bytes, now), expectedGen);
        if (isCurrentGen(expectedGen) && isScheduleCacheKey(key)) {
            TdtuWidgets.requestCacheRedraw(appContext);
        }
        if (!persistToDisk) {
            return;
        }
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

    private void removeCache(String key) {
        synchronized (cacheLock) {
            CacheEntry prev = memoryCache.remove(key);
            if (prev != null && prev.data != null) {
                memoryCacheBytes -= prev.data.length;
                if (memoryCacheBytes < 0L) {
                    memoryCacheBytes = 0L;
                }
            }
        }
        File file = cacheFile(key);
        if (file != null) {
            synchronized (diskLock) {
                if (file.exists()) {
                    try {
                        //noinspection ResultOfMethodCallIgnored
                        file.delete();
                    } catch (Throwable ignored) {
                    }
                }
            }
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

    private <T> ApiResult<T> unauthorizedResult(String token, int expectedGen) {
        return TdtuM3eSession.invalidateUnauthorizedSession(appContext, token, expectedGen)
                ? ApiResult.unauthorized()
                : ApiResult.error(TdtuM3eStrings.get("error_generic"));
    }

    private <T> void deliverUnauthorized(Callback<ApiResult<T>> callback, String token, int expectedGen) {
        ApiResult<T> result = unauthorizedResult(token, expectedGen);
        if (result.unauthorized401) {
            deliver(callback, result);
        } else {
            deliverIfGen(callback, result, expectedGen);
        }
    }

    public static boolean computeMultiCallFromCache(
            boolean firstFromCache,
            boolean secondFromCache,
            boolean thirdOk,
            boolean thirdFromCache
    ) {
        return firstFromCache || secondFromCache || (thirdOk && thirdFromCache);
    }

    // =========================================================================
    // Utilities
    // =========================================================================

    private static TermData resolveTerm(TermData requested, List<TermData> terms, String rawTermsJson) {
        if (requested != null && !isBlank(requested.termId)) {
            return requested;
        }
        if (terms == null || terms.isEmpty()) {
            return null;
        }
        TermData active = TdtuM3eModels.selectActiveTerm(
                terms,
                TdtuM3eModels.parseWeeks(rawTermsJson),
                TdtuTodayScheduleEngine.todayIsoDateVietnam(),
                TdtuRuntimeConfig.m3eDefaultSemester
        );
        return active != null ? active : terms.get(0);
    }

    private static Bitmap decodeBitmapSafe(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
            int width = bounds.outWidth;
            int height = bounds.outHeight;
            if (width <= 0 || height <= 0) {
                return null;
            }
            int sampleSize = 1;
            while ((width / sampleSize) > MAX_AVATAR_DIM_PX || (height / sampleSize) > MAX_AVATAR_DIM_PX) {
                sampleSize *= 2;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sampleSize;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean isScheduleCacheKey(String key) {
        int suffix = key.indexOf('_', key.indexOf('_') + 1) + 1;
        return key.startsWith("tkb_", suffix) || key.startsWith("exams_", suffix)
                || key.startsWith("exam_terms", suffix);
    }

    private static String scopedKey(String suffix) {
        return TdtuM3eSession.getAccountCacheScope() + "_" + suffix;
    }

    private static String deviceBody() {
        return "deviceid=" + enc(TdtuM3eSession.getDeviceId());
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
        String trimmed = text.trim();
        char c = trimmed.charAt(0);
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

    public static String firstStaleError(ApiResult<?>... sources) {
        if (sources == null) {
            return "";
        }
        for (ApiResult<?> src : sources) {
            if (src != null && src.ok && !isBlank(src.staleError)) {
                return src.staleError;
            }
        }
        return "";
    }

    public static String firstStaleOrError(ApiResult<?>... sources) {
        if (sources == null) {
            return "";
        }
        for (ApiResult<?> src : sources) {
            if (src == null) {
                continue;
            }
            if (src.ok) {
                if (src.isStaleFallback()) {
                    return src.staleError;
                }
            } else if (!src.unauthorized401 && !isBlank(src.errorMessage)) {
                return src.errorMessage;
            }
        }
        return "";
    }

    private static <T> ApiResult<T> wrapMulti(T data, boolean fromCache, ApiResult<?>... sources) {
        String staleErr = firstStaleError(sources);
        return !staleErr.isEmpty()
                ? ApiResult.staleFallback(data, staleErr)
                : ApiResult.success(data, fromCache);
    }

    private static <T> ApiResult<T> copyError(ApiResult<?> src) {
        if (src.unauthorized401) {
            return ApiResult.unauthorized(src.errorMessage);
        }
        return ApiResult.error(src.errorMessage);
    }

    private static <T> void deliver(final Callback<T> callback, final T result) {
        if (callback == null) {
            return;
        }
        TdtuLiveBridge.runOnMainThread(new Runnable() {
            @Override
            public void run() {
                try {
                    callback.onResult(result);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static <T> void deliverIfGen(final Callback<T> callback, final T result, final int expectedGen) {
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


    // --- Safe unit-test helpers ---

    public static int getSessionGenerationForTest() {
        return getSessionGeneration();
    }

    public static void advanceSessionGenerationForTest() {
        TdtuM3eSession.advanceSessionGeneration();
    }

    public void putMemoryCacheForTest(String key, byte[] bytes, int expectedGen) {
        if (bytes == null) {
            return;
        }
        putMemoryCache(key, new CacheEntry(bytes, System.currentTimeMillis()), expectedGen);
    }

    public boolean hasMemoryCacheEntryForTest(String key) {
        return getMemoryCache(key) != null;
    }

    public ApiResult<?> handleUnauthorizedForTest(String token, int expectedGen) {
        return unauthorizedResult(token, expectedGen);
    }

    public static void resetHostCircuitForTest() {
        HOST_CIRCUITS.clear();
    }

    public static void recordHostOutageForTest(String fullUrl, int status, Throwable t, long nowMs) {
        recordHostOutageAt(fullUrl, status, t, nowMs);
    }

    public static void recordHostOutageForTest(String fullUrl, String errorMsg, long nowMs) {
        recordHostOutageAt(fullUrl, errorMsg, nowMs);
    }

    public static String checkHostOutageForTest(String fullUrl, boolean force, long nowMs) {
        return checkHostOutageAt(fullUrl, force, nowMs);
    }
}
