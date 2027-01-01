package app.morphe.extension.chmate;

import android.app.Activity;

import android.app.Application;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.Signature;
import android.os.Bundle;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.Process;
import android.preference.PreferenceManager;
import android.provider.MediaStore;
import android.net.Uri;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import org.lsposed.hiddenapibypass.HiddenApiBypass;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.Socket;
import javax.net.SocketFactory;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** Runtime component of the Haiagaru patch, embedded in ChMate. */
public final class Haiagaru {
    private static final String LOG_TAG = "Haiagaru";
    /**
     * A cellular Network requested for a post must remain requested while the
     * HTTP client is using its socket.  Releasing the callback immediately
     * after onAvailable() lets Android tear down the request underneath the
     * socket and can reproduce "Binding socket to network N failed: EPERM".
     * ChMate closes its sockets inside generated code, so the extension keeps
     * the lease for a bounded post window instead of guessing at a close hook.
     */
    private static final long CELLULAR_NETWORK_LEASE_MILLIS = 120_000L;
    private static final Handler CELLULAR_NETWORK_LEASE_HANDLER =
            new Handler(Looper.getMainLooper());

    private static final int EDDI_ARCHIVE_TOOLBAR_ID = 0x7e000001;
    private static final int MARK_ALL_READ_TOOLBAR_ID = 0x7e000003;
    private static final int DIRECT_COPY_TOOLBAR_ID = DirectCopyGesture.TOOLBAR_ACTION;
    static final String PREFS_NAME =
            "io.github.areteruhiro.chmate.haiagaru.ui-config";
    private static final String LEGACY_TALK_PREFS_NAME = "talk";
    private static final String LEGACY_TALK_SESSION_REPAIR_KEY =
            "legacyTalkSessionRepairLastUpdateV2";
    private static final java.util.Map<Object, Integer> LEGACY_TALK_TRANSPORTS =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static final String DEFAULT_COOKIE_CLASS =
            "com.franmontiel.persistentcookiejar.persistence.SharedPrefsCookiePersistor";
    private static final String DEFAULT_MONAKEY_FILE = "2chapi";
    private static final String DEFAULT_MONAKEY_KEY = "2chapi_monakey";
    private static final String CHMATE_SEARCH_URLS_KEY = "searchUrls1";
    private static final String CHMATE_ABBREV_SINGLE_ID_KEY = "abbrevSingleId";
    private static final String CHMATE_COPIPE_NG_KEY = "copipeNg";
    private static final String CHMATE_COPIPE_NG_AR_KEY = "copipeNgAR";
    private static final String CHMATE_COPIPE_NG2_KEY = "copipeNg2";
    private static final String CHMATE_ARASHI_NG_KEY = "arashiNg";
    private static final String NG_REGISTRATION_LIMIT_KEY = "ngRegistrationLimit";
    /** ChMate's 5ch.io BBSMENU entry for the stock Hissi checker action. */
    private static final String CHMATE_HISSI_MENU_ENABLED_KEY = "bbs.2ch_net.menu1.enable";
    /** Whether Haiagaru keeps ChMate's stock Hissi checker menu entry visible. */
    static final String HISSI_MENU_ENABLED_KEY = "hissiMenuEnabled";
    private static final String HISSI_CHECKER_MODE_KEY = "hissiCheckerMode";
    private static final String HISSI_VIEWER_THEME_KEY = "hissiViewerTheme";
    private static final String HISSI_VIEWER_TEXT_ZOOM_KEY = "hissiViewerTextZoom";
    private static final String HISSI_VIEWER_FULLSCREEN_KEY = "hissiViewerFullscreen";
    private static final String DEDICATED_VIEWER_ENABLED_KEY = "dedicatedViewerEnabled";
    private static final String HISSI_VIEWER_SWIPE_HISTORY_KEY = "hissiViewerSwipeHistory";
    private static final String HISSI_VIEWER_TOOLBAR_BUTTONS_KEY = "hissiViewerToolbarButtons";
    private static final String KYODEMO_ENHANCED_VIEWER_KEY = "kyodemoEnhancedViewer";
    public static final int HISSI_TOOLBAR_REFRESH = 0;
    public static final int HISSI_TOOLBAR_COPY_URL = 1;
    public static final int HISSI_TOOLBAR_COPY_ALL = 2;
    public static final int HISSI_TOOLBAR_COPY_BODY = 3;
    public static final int HISSI_TOOLBAR_DATE = 4;
    public static final int HISSI_TOOLBAR_SEARCH = 5;
    public static final int HISSI_TOOLBAR_ANALYSIS = 6;
    public static final int HISSI_TOOLBAR_TEXT_ZOOM = 7;
    public static final int HISSI_TOOLBAR_THEME = 8;
    private static final int HISSI_TOOLBAR_BUTTON_COUNT = 9;
    private static final int ALL_HISSI_TOOLBAR_BUTTONS = (1 << HISSI_TOOLBAR_BUTTON_COUNT) - 1;
    private static final int DEFAULT_NG_REGISTRATION_LIMIT = 300;
    private static final int MAX_NG_REGISTRATION_LIMIT = 100_000;
    /** ChMate's own bounded post-history store (postDataList.json). */
    private static final String CHMATE_POST_DATA_LIST_COUNT_KEY = "postDataListCount";
    private static final String POSTED_THREAD_DISPLAY_COUNT_KEY = "postedThreadDisplayCount";
    private static final int DEFAULT_CHMATE_POST_DATA_LIST_COUNT = 100;
    private static final int MAX_CHMATE_POST_DATA_LIST_COUNT = 10_000;
    private static final String ARCHIVE_ROUTE_TEMPLATES_KEY = "archiveRouteTemplates";
    private static final String ARCHIVE_PRESET_MARKER = "【Haiagaru】";
    private static final String ARCHIVE_PRESET_URL =
            "https://raw.githubusercontent.com/areteruhiro/Haiagaru-Morphe/"
                    + "refs/heads/master/presets/chmate-dat-fallen-search-urls.txt";
    private static final String ARCHIVE_HOST_MATCH =
            "{$host[match:\\.[25]ch\\.(?:net|io)$]}";
    private static final String BUILTIN_ARCHIVE_PRESET =
            ARCHIVE_HOST_MATCH + ARCHIVE_PRESET_MARKER
                    + "5ch公式過去ログへ https://kako.5ch.io/test/read.cgi/{$bbs}/{$key}/\n"
                    + ARCHIVE_HOST_MATCH + ARCHIVE_PRESET_MARKER
                    + "5ch現在サーバーへ https://itest.5ch.io/test/read.cgi/{$bbs}/{$key}/\n"
                    + ARCHIVE_HOST_MATCH + ARCHIVE_PRESET_MARKER
                    + "2ch.scへ https://2ch.sc/test/read.cgi/{$bbs}/{$key}/";
    private static final String DEFAULT_ARCHIVE_ROUTE_TEMPLATES =
            "dat|https://{$server}.5ch.io/{$bbs}/dat/{$key}.dat\n"
                    + "kako|https://kako.5ch.io/test/read.cgi/{$bbs}/{$key}/\n"
                    + "itest|https://itest.5ch.io/public/newapi/client.php?subdomain={$server}"
                    + "&board={$bbs}&dat={$key}&rand={$rand}\n"
                    + "dat|https://{$server}.2ch.sc/{$bbs}/dat/{$key}.dat";
    private static final String AD_CLASS_191 = "o.qheCC";
    private static final String AD_CLASS_241 = "o.setUseHandlerThreadForCallbacks";
    private static final String AD_CLASS_242 = "o.zzbgb";
    private static final String AD_CLASS_243 = "o.zzexb";
    private static final Pattern LEGACY_BE_ATTACHMENT_TOKEN = Pattern.compile(
            "(?<![A-Za-z0-9./])(?:(?:(?:sssp|https?):)?//|\\u0003)?img\\.(?:5ch\\.(?:io|net)|2ch\\.net)/(?:ico|premium)/[^\\s<\\u0003\\u3000]+",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern LEGACY_PREMIUM_BE_URL = Pattern.compile(
            "(?<![A-Za-z0-9./])(?:(?:(?:sssp|https?):)?//|\\u0003)?img\\.(?:5ch\\.(?:io|net)|2ch\\.net)/premium/([^\\s<\\u0003\\u3000]+)",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern LEGACY_BE_ICO_URL = Pattern.compile(
            "(?<![A-Za-z0-9./])(?:(?:(?:sssp|https?):)?//|\\u0003)?img\\.(?:5ch\\.(?:io|net)|2ch\\.net)/ico/([^\\s<\\u0003\\u3000]+)",
            Pattern.CASE_INSENSITIVE
    );
    /** Any legacy BE image spelling, used only for duplicate detection. */
    private static final Pattern LEGACY_BE_ANY_URL = Pattern.compile(
            "(?<![A-Za-z0-9./])(?:(?:(?:sssp|https?):)?//|\\u0003)?img\\.(?:5ch\\.(?:io|net)|2ch\\.net)/(?:premium|ico)/([^\\s<\\u0003\\u3000]+)",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern LEGACY_LINK_HOST_ONLY = Pattern.compile(
            "(?i)^https?://([^/:?#]+)(?:/)?$"
    );
    private static final Pattern LEGACY_ABSOLUTE_URL = Pattern.compile(
            "(?i)https?://((?:[a-z0-9-]+\\.)*[a-z0-9-]+)(?=[:/?#]|\\.\\.\\.|$)(?:[^\\s<>\\\"]*)"
    );
    private static final Pattern LEGACY_THREAD_READ_PATH = Pattern.compile(
            // Keep the optional response number separate from any trailing
            // path.  ChMate uses this suffix to position the thread at the
            // requested response after an archived DAT has been imported.
            "^/test/read\\.cgi/([^/]+)/(\\d{9,10})(/\\d+)?(?:/.*)?$",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern ITEST_SERVER_THREAD_READ_PATH = Pattern.compile(
            "^/([a-z0-9_-]+)/test/read\\.cgi/([^/]+)/(\\d{9,10})(/.*)?$",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern LEGACY_THREAD_DAT_PATH = Pattern.compile(
            "^/([^/]+)/(?:dat|kako(?:/[^/]+)*)/(\\d{9,10})\\.dat$",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern SC_BOARD_LINK = Pattern.compile(
            "(?i)//([a-z0-9_-]+)\\.2ch\\.sc/([a-z0-9_]+)/"
    );
    private static final String ORIGINAL_CERTIFICATE =
            "MIICZTCCAc6gAwIBAgIETUOudzANBgkqhkiG9w0BAQUFADB2MQswCQYDVQQGEwJK"
            + "UDEOMAwGA1UECBMFVG9reW8xETAPBgNVBAcTCFNldGFnYXlhMRUwEwYDVQQKEwxB"
            + "SVJGUk9OVCBJbmMxFTATBgNVBAsTDEFJUkZST05UIEluYzEWMBQGA1UEAxMNSWl6"
            + "dWthIFl1dGFrYTAgFw0xMTAxMjkwNjA2NDdaGA8yMTExMDEwNTA2MDY0N1owdjEL"
            + "MAkGA1UEBhMCSlAxDjAMBgNVBAgTBVRva3lvMREwDwYDVQQHEwhTZXRhZ2F5YTEV"
            + "MBMGA1UEChMMQUlSRlJPTlQgSW5jMRUwEwYDVQQLEwxBSVJGUk9OVCBJbmMxFjAU"
            + "BgNVBAMTDUlpenVrYSBZdXRha2EwgZ8wDQYJKoZIhvcNAQEBBQADgY0AMIGJAoGB"
            + "AIHFDp9gJvnNQ0I0oummb9HEMDi6gQJ3DwhHkTBymKn00gwInFEx+URZNzT1P2SV"
            + "8te21T199vUvBygujXaJknmoIPy2T6HNIVFt0hREWQqtsCQNeQWZj4Qdmcgr2T6C"
            + "DKl0Cgy20Qf5Q/DTmVSLKM6fIjabi9WzvZThLlhyFzbVAgMBAAEwDQYJKoZIhvcN"
            + "AQEFBQADgYEAOfY6cwtJbh2vX95s0Xlhsr6am63Gq78Fh39zP/vO7g2fkas4miT5"
            + "1ITb29uBm1Mggd2pD1mP6SELsexpdaz/6xBtWk5KagFAgS+4yuceXn9HQ5dgCk2v"
            + "9kQy5kSVkF2kCALI9DxTEE3yuzZFKw7f7pKGZzs3wZCyeMCZNCC2MRQ=";

    private static volatile Context applicationContext;

    /** Application context for callbacks originating from native singletons. */
    public static Context applicationContext() { return applicationContext; }
    private static volatile WeakReference<Activity> resumedActivity = new WeakReference<>(null);
    private static volatile boolean activityTrackingInstalled;
    private static volatile boolean crashLoggerInstalled;
    private static volatile boolean signatureSpoofInstalled;
    private static volatile String runtimePackageName = originalPackageName();

    private Haiagaru() {
    }

    /** Makes ChMate's distributed integrity calculations see its original certificate. */
    @SuppressWarnings("deprecation")
    public static synchronized void installSignatureSpoof() {
        if (signatureSpoofInstalled) return;

        runtimePackageName = resolveRuntimePackageName();

        final Signature originalSignature = new Signature(
                Base64.decode(ORIGINAL_CERTIFICATE, Base64.DEFAULT));
        final Parcelable.Creator<PackageInfo> originalCreator = PackageInfo.CREATOR;
        final Parcelable.Creator<PackageInfo> spoofingCreator = new Parcelable.Creator<PackageInfo>() {
            @Override
            public PackageInfo createFromParcel(Parcel source) {
                PackageInfo info = originalCreator.createFromParcel(source);
                if (originalPackageName().equals(info.packageName)
                        || runtimePackageName.equals(info.packageName)) {
                    if (info.signatures != null && info.signatures.length > 0) {
                        info.signatures[0] = originalSignature;
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && info.signingInfo != null) {
                        Signature[] signers = info.signingInfo.getApkContentsSigners();
                        if (signers != null && signers.length > 0) {
                            signers[0] = originalSignature;
                        }
                    }
                }
                return info;
            }

            @Override
            public PackageInfo[] newArray(int size) {
                return originalCreator.newArray(size);
            }
        };

        try {
            HiddenApiBypass.addHiddenApiExemptions(
                    "Landroid/os/Parcel;", "Landroid/content/pm", "Landroid/app");
            findField(PackageInfo.class, "CREATOR").set(null, spoofingCreator);
            clearStaticCache(PackageManager.class, "sPackageInfoCache");
            clearStaticMap(Parcel.class, "mCreators");
            clearStaticMap(Parcel.class, "sPairedCreators");
            signatureSpoofInstalled = true;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to install ChMate signature spoof", e);
        }
    }

    private static void clearStaticCache(Class<?> type, String name) {
        try {
            Object cache = findField(type, name).get(null);
            if (cache != null) cache.getClass().getMethod("clear").invoke(cache);
        } catch (Throwable ignored) {
        }
    }

    private static void clearStaticMap(Class<?> type, String name) {
        try {
            Object value = findField(type, name).get(null);
            if (value instanceof Map) ((Map<?, ?>) value).clear();
        } catch (Throwable ignored) {
        }
    }

    private static String resolveRuntimePackageName() {
        try {
            Class<?> activityThread = Class.forName("android.app.ActivityThread");
            Object value = activityThread.getDeclaredMethod("currentPackageName").invoke(null);
            if (value instanceof String && !((String) value).isEmpty()) {
                return (String) value;
            }
        } catch (ReflectiveOperationException ignored) {
        }
        return originalPackageName();
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Class<?> cursor = type;
        while (cursor != null && cursor != Object.class) {
            try {
                Field field = cursor.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                cursor = cursor.getSuperclass();
            }
        }
        throw new NoSuchFieldException(type.getName() + "." + name);
    }

    static void notifyUploadCapacityError() {
        Activity activity=resumedActivity.get();
        if(activity==null)return;
        activity.runOnUiThread(()->{
            if(resumedActivity.get()==activity)MediaUploadHosts.showCapacityError(activity);
        });
    }

    /** Runs the legacy 0.8.10.191 image request without its generated integrity decoy. */
    public static Object uploadLegacyImage(Object[] arguments) throws Exception {
        if (MediaUploadHosts.handles(arguments)) return MediaUploadHosts.upload(arguments,
                Class.forName("o.r0ExternalSyntheticLambda13", true, Haiagaru.class.getClassLoader()));
        if (ImgurWebUpload.enabled()) return ImgurWebUpload.upload(arguments,
                Class.forName("o.r0ExternalSyntheticLambda13", true, Haiagaru.class.getClassLoader()));
        File image = (File) arguments[0];
        HttpURLConnection connection = (HttpURLConnection) new URL(
                "https://imgw.syoboi.jp/3/image").openConnection();
        connection.setConnectTimeout(30_000);
        connection.setReadTimeout(30_000);
        connection.setRequestMethod("POST");
        connection.setRequestProperty("x-imgw-key",
                "0c6d5f862ad665e0556be3602dfc3f673b01060ab7acf4ccebba10bb073b4c8f");
        connection.setRequestProperty("Content-Type", "image/*");
        connection.setDoOutput(true);
        connection.setFixedLengthStreamingMode(image.length());

        try {
            try (InputStream input = new BufferedInputStream(new FileInputStream(image));
                 OutputStream output = connection.getOutputStream()) {
                byte[] buffer = new byte[16 * 1024];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    output.write(buffer, 0, count);
                }
            }

            int status = connection.getResponseCode();
            if (status == 413) throw MediaUploadHosts.capacityError();
            InputStream responseStream = status >= 200 && status < 300
                    ? connection.getInputStream() : connection.getErrorStream();
            String body = readUtf8(responseStream);
            JSONObject root;
            try { root = new JSONObject(body); }
            catch (org.json.JSONException malformed) {
                throw new IOException("アップロード先の応答を確認できません（HTTP " + status + "）。再送前にサイトを確認してください");
            }

            ClassLoader loader = Haiagaru.class.getClassLoader();
            Class<?> responseType = Class.forName(
                    "o.r0ExternalSyntheticLambda13", true, loader);
            Class<?> dataType = Class.forName(
                    "o.r0ExternalSyntheticLambda16", true, loader);
            Object response = responseType.getDeclaredConstructor().newInstance();
            Object data = dataType.getDeclaredConstructor().newInstance();

            boolean success = root.optBoolean("success", status >= 200 && status < 300);
            responseType.getSuperclass().getField("b").setBoolean(response, success);
            responseType.getSuperclass().getField("c").setInt(
                    response, root.optInt("status", status));

            Object dataValue = root.opt("data");
            if (dataValue instanceof JSONObject) {
                JSONObject dataJson = (JSONObject) dataValue;
                dataType.getField("b").set(data, dataJson.optString("deletehash", null));
                dataType.getField("c").set(data, dataJson.optString("error", null));
                dataType.getField("d").set(data, dataJson.optString("link", null));
            } else if (dataValue != null && dataValue != JSONObject.NULL) {
                dataType.getField("c").set(data, String.valueOf(dataValue));
            } else if (!success) {
                dataType.getField("c").set(data, body);
            }
            responseType.getField("d").set(response, data);
            return response;
        } finally {
            connection.disconnect();
        }
    }

    private static String readUtf8(InputStream input) throws Exception {
        if (input == null) return "";
        try (InputStream stream = input; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8 * 1024];
            int count;
            while ((count = stream.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            return new String(output.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    /**
     * Runs before ChMate initializes its process-wide preference cache. This is required after
     * restoring an original-package backup into an optionally renamed installation.
     */
    public static void onProviderCreate(ContentProvider provider) {
        installCrashLogger(provider);
        if (provider == null) return;
        Context context = provider.getContext();
        if (context == null) return;
        initializeApplicationContext(context);
        EmojiFontFallback.initialize(context);
    }

    /** Completes startup before ChMate initializes its application and starts network work. */
    public static void onApplicationPreCreate(Application application) {
        if (application == null) return;
        initializeApplicationContext(application);
        NativeThemeSync.initialize(application);
        syncHissiMenuEntry(application);
        FoldLayout.install(application);
        SiteBoardGateway.initialize(application);
        NativeRestore191.initialize(application);
        EmojiFontFallback.initialize(application);
    }

    public static void onApplicationCreate(Application application) {
        if (application == null) return;
        // Keep the same process-wide application context used by the provider
        // hook.  The provider runs before ChMate creates its HTTP clients, so
        // applying the UA there is required for the first request after restart.
        initializeApplicationContext(application);
        FoldLayout.install(application);
        if (!activityTrackingInstalled) {
            synchronized (Haiagaru.class) {
                if (!activityTrackingInstalled) {
                    application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                        @Override public void onActivityCreated(Activity activity, Bundle state) { NativeThemeSync.created(activity); NativeToolTabs.created(activity); }
                        @Override public void onActivityStarted(Activity activity) { }
                        @Override public void onActivityResumed(Activity activity) {
                            resumedActivity = new WeakReference<>(activity);
                            NativeThemeSync.resumed(activity);
                            scheduleStartupAfterDraw(activity, application);
                            if (startupJobsStarted.get()) FavoriteRecovery.schedule(application);
                            if (startupJobsStarted.get()) AppTrafficUsage.sampleSoon(activity);
                            MediaUploadHosts.resumed(activity);
                            View decor=activity.getWindow().peekDecorView();
                            if(decor!=null&&shouldHideAds())requestAdScan(decor, AdScan.REMEMBERED);
                            NativeToolTabs.resumed(activity);
                            ExternalBoardAuth.resumed(activity);
                            NativeRestore191.onActivityResumed(activity);
                            ResponseArchive.onActivityResumed(activity);
                            StringReplacement.reload(activity, false, null);
                        }
                        @Override public void onActivityPaused(Activity activity) {
                            NativeThemeSync.paused(activity);
                            BackgroundPostingUi.activityPaused(activity);
                        }
                        @Override public void onActivityStopped(Activity activity) { }
                        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
                        @Override public void onActivityDestroyed(Activity activity) { }
                    });
                    activityTrackingInstalled = true;
                }
            }
        }
        EmojiFontFallback.register(application);
        LocalAutoBackup.initialize(application);
        MediaCacheMaintenance.install(application);
        HaiagaruMegaSync.maybeBackupOnStartup(application);
        // Services can start the process without ever showing an Activity.
        STARTUP_MAIN.postDelayed(() -> runStartupJobs(application), 5000);
    }

    private static void scheduleStartupAfterDraw(Activity activity, Application application) {
        if (!startupJobsStarted.get()) {
            afterNextDraw(activity, () -> STARTUP_MAIN.postDelayed(() -> runStartupJobs(application), 250));
        }
    }

    static void afterNextDraw(Activity activity, Runnable task) {
        View decor = activity.getWindow().peekDecorView();
        if (decor == null || !decor.getViewTreeObserver().isAlive()) return;
        decor.getViewTreeObserver().addOnDrawListener(new android.view.ViewTreeObserver.OnDrawListener() {
            private boolean drawn;

            @Override public void onDraw() {
                if (drawn) return;
                drawn = true;
                // Remove the listener after traversal. Let the first frame reach the window
                // before starting work that can contend with rendering.
                STARTUP_MAIN.post(() -> {
                    decor.getViewTreeObserver().removeOnDrawListener(this);
                    task.run();
                });
            }
        });
    }

    private static void runStartupJobs(Application application) {
        if (!startupJobsStarted.compareAndSet(false, true)) return;
        new Thread(() -> {
            android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
            runStartupJob("NG expiry", () -> WacchoiSuffixNg.scheduleExpiry(application));
            if (crashLoggerInstalled) {
                runStartupJob("crash and ANR reports", () -> {
                    AnrLogs.collect(application);
                    if (Build.VERSION.SDK_INT < 30) CrashReportDelivery.flush(application);
                });
            }
            runStartupJob("traffic accounting", () -> {
                if (resumedActivity.get() != null) AppTrafficUsage.sampleSoon(application);
                else AppTrafficUsage.start(application);
            });
            runStartupJob("F9 rules update", () -> F9NgUpdates.maybeUpdate(application));
            runStartupJob("thread monitoring", () -> ThreadWatch.schedule(application));
            runStartupJob("favorites recovery snapshot", () -> FavoriteRecovery.schedule(application));
        }, "Haiagaru-startup-jobs").start();
    }

    private static void runStartupJob(String name, Runnable job) {
        try { job.run(); }
        catch (RuntimeException error) { Log.w(LOG_TAG, "Unable to start " + name, error); }
    }

    /** Adds the archive action to ChMate's own home-toolbar customization model. */
    public static Object addEdgeArchiveToolbarChoice(Object toolbarModel) {
        Object result=addToolbarChoice(toolbarModel, EDDI_ARCHIVE_TOOLBAR_ID, "haiagaru_edge_archive");
        result=addToolbarChoice(result,ResponseNotes.MENU,"haiagaru_response_notes");
        result=addToolbarChoice(result,BoardUrlPicker.ACTION,"haiagaru_board_url_picker");
        for(int slot=0;slot<DirectBoardShortcut.COUNT;slot++) result=addToolbarChoice(result,DirectBoardShortcut.ACTION+slot,DirectBoardShortcut.resource(slot));
        return addToolbarChoice(result,OpenTabsRefresh.ACTION,"haiagaru_refresh_open_tabs");
    }

    public static Object addMarkAllReadToolbarChoice(Object toolbarModel) {
        return addToolbarChoice(toolbarModel, MARK_ALL_READ_TOOLBAR_ID, "haiagaru_mark_all_read");
    }
    public static Object addFavoriteThreadsTab(Object toolbarModel) {
        Object result=addToolbarChoice(toolbarModel, FavoriteThreads.TAB, "haiagaru_favorite_threads");
        return addToolbarChoice(result,HomeRefreshTargets.TAB,"haiagaru_refresh_target_threads");
    }

    public static boolean keepQuickFilterPosition() {
        return applicationContext != null
                && preferences(applicationContext).getBoolean("keepQuickFilterPosition", false);
    }

    public static boolean compactQuickFilters() {
        return applicationContext != null
                && preferences(applicationContext).getBoolean("compactQuickFilters", false);
    }

    public static Object addQuickFilterToolbarChoice(Object toolbarModel) {
        // The toolbar action is always available; the setting only hides the
        // original filter row at the top of the response list.
        Object result = addToolbarChoice(toolbarModel, QuickFilterToolbar.ID, "haiagaru_quick_filter");
        result=addToolbarChoice(result,OpenTabsRefresh.ACTION,"haiagaru_refresh_open_tabs");
        result=addToolbarChoice(result,ResponseNotes.MENU,"haiagaru_response_notes");
        result=addToolbarChoice(result,BoardUrlPicker.ACTION,"haiagaru_board_url_picker");
        for(int slot=0;slot<DirectBoardShortcut.COUNT;slot++) result=addToolbarChoice(result,DirectBoardShortcut.ACTION+slot,DirectBoardShortcut.resource(slot));
        try {
            String version = applicationContext.getPackageManager().getPackageInfo(applicationContext.getPackageName(), 0).versionName;
            if ("0.8.10.191 dev".equals(version) || "0.8.10.226 dev".equals(version)
                    || "0.8.10.242 dev".equals(version)) {
                result = addToolbarChoice(result, 0x7e000009, "haiagaru_hissi_droid_plus");
                result = addToolbarChoice(result, ToolbarIcons.AUTO_NG_EXCLUSIONS, "haiagaru_auto_ng_exclusions");
                result = addToolbarChoice(result, ThreadWatch.ACTION, "haiagaru_thread_watch");
                result = addToolbarChoice(result, StockChmatePosting.ACTION, "haiagaru_stock_posting");
                result = addToolbarChoice(result, MultiResponseNg.TOOLBAR, "haiagaru_response_select");
            }
            if ("0.8.10.191 dev".equals(version) || "0.8.10.226 dev".equals(version) || "0.8.10.242 dev".equals(version))
                result = addToolbarChoice(result, DIRECT_COPY_TOOLBAR_ID, "haiagaru_direct_copy");
        } catch (Exception ignored) { }
        result = addToolbarChoice(result, 0x7e000005, "haiagaru_wacchoi_lower");
        result = addToolbarChoice(result, 0x7e000006, "haiagaru_wacchoi_upper");
        return result;
    }

    private static Object addToolbarChoice(Object toolbarModel, int actionId, String resourceName) {
        if (toolbarModel == null) return null;
        try {
            Context context = applicationContext;
            if (context == null) return toolbarModel;
            int titleId = context.getResources().getIdentifier(
                    resourceName, "string", context.getPackageName());
            int iconId = context.getResources().getIdentifier(
                    resourceName, "drawable", context.getPackageName());
            if (titleId == 0 || iconId == 0) return toolbarModel;
            boolean homeTab=actionId==FavoriteThreads.TAB||actionId==HomeRefreshTargets.TAB;
            int summaryId=homeTab?context.getResources().getIdentifier(
                    actionId==HomeRefreshTargets.TAB?"haiagaru_refresh_target_threads_description":"haiagaru_favorite_threads_description","string",context.getPackageName()):titleId;
            if(summaryId==0)summaryId=titleId;
            if (toolbarModel instanceof List) {
                List<?> source = (List<?>) toolbarModel;
                if (containsToolbarChoice(source, actionId)) return toolbarModel;
                @SuppressWarnings("unchecked")
                List<Object> buttons = (List<Object>) source;
                Class<?> itemClass = Class.forName("o.r8lambda98incQ33GAiiY2082BMi9yDa3l0",
                        false, context.getClassLoader());
                Object item = itemClass.getConstructor(int.class, int.class, int.class,
                        int.class, boolean.class).newInstance(
                        actionId, homeTab ? 0 : iconId, titleId, summaryId, MinimalSetup.toolbarDefault(actionId));
                buttons.add(item);
                return toolbarModel;
            }

            Field listField = null;
            for (Field field : toolbarModel.getClass().getDeclaredFields()) {
                if (List.class.isAssignableFrom(field.getType())) {
                    listField = field;
                    break;
                }
            }
            if (listField == null) return toolbarModel;
            listField.setAccessible(true);
            List<?> original = (List<?>) listField.get(toolbarModel);
            if (original == null || containsToolbarChoice(original, actionId)) return toolbarModel;
            ArrayList<Object> buttons = new ArrayList<>(original);
            ClassLoader loader = toolbarModel.getClass().getClassLoader();
            Class<?> specClass = Class.forName(
                    "jp.syoboi.a2chMate.feature.toolbar.ToolbarButtonSpec", false, loader);
            Object item = specClass.getConstructor(int.class, int.class, int.class,
                    int.class, boolean.class).newInstance(
                    actionId, homeTab ? 0 : iconId, titleId, summaryId, MinimalSetup.toolbarDefault(actionId));
            // Modern ToolbarDefault keeps a mutable button list. Extending that
            // list preserves its position and configuration objects; rebuilding
            // the model can silently lose the new choice on some versions.
            try {
                @SuppressWarnings("unchecked")
                List<Object> mutableButtons = (List<Object>) original;
                mutableButtons.add(item);
                return toolbarModel;
            } catch (UnsupportedOperationException ignored) {
                // Fall through for immutable toolbar catalogs.
            }
            buttons.add(item);

            ArrayList<Field> modelFields = new ArrayList<>();
            for (Field field : toolbarModel.getClass().getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers())
                        || field == listField) continue;
                field.setAccessible(true);
                modelFields.add(field);
            }
            java.lang.reflect.Constructor<?> selected = null;
            for (java.lang.reflect.Constructor<?> constructor
                    : toolbarModel.getClass().getDeclaredConstructors()) {
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                if (parameterTypes.length == modelFields.size() + 1
                        && List.class.isAssignableFrom(parameterTypes[parameterTypes.length - 1])
                        && parameterTypes[0] == String.class) {
                    selected = constructor;
                    break;
                }
            }
            if (selected == null) return toolbarModel;
            ArrayList<Object> constructorArgs = new ArrayList<>();
            Class<?>[] parameterTypes = selected.getParameterTypes();
            Field titleField = null;
            for (Field field : modelFields) {
                if (field.getType() == String.class) {
                    titleField = field;
                    break;
                }
            }
            if (titleField == null) return toolbarModel;
            constructorArgs.add(titleField.get(toolbarModel));
            ArrayList<Field> remainingFields = new ArrayList<>(modelFields);
            remainingFields.remove(titleField);
            for (int parameterIndex = 1; parameterIndex < parameterTypes.length - 1;
                    parameterIndex++) {
                Field match = null;
                for (Field field : remainingFields) {
                    if (parameterTypes[parameterIndex].isAssignableFrom(field.getType())
                            || field.getType().isAssignableFrom(parameterTypes[parameterIndex])) {
                        match = field;
                        break;
                    }
                }
                if (match == null) return toolbarModel;
                constructorArgs.add(match.get(toolbarModel));
                remainingFields.remove(match);
            }
            constructorArgs.add(buttons);
            selected.setAccessible(true);
            return selected.newInstance(constructorArgs.toArray());
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to add Edge archive toolbar choice", error);
            return toolbarModel;
        }
    }

    private static boolean containsToolbarChoice(List<?> buttons, int actionId) {
        for (Object button : buttons) {
            if (button == null) continue;
            for (Field id : button.getClass().getDeclaredFields()) {
                if (id.getType() != int.class) continue;
                try {
                    id.setAccessible(true);
                    if (id.getInt(button) == actionId) return true;
                } catch (Throwable ignored) { }
            }
        }
        return false;
    }

    /** Handles the custom toolbar item before ChMate dispatches its stock actions. */
    public static boolean handleEdgeArchiveToolbarClick(Object fragment, int itemId) {
        if ((itemId == 2 || itemId == StockChmatePosting.ACTION)
                && BackgroundPostingUi.blockEditorWhileSending(toolbarActivity(fragment), itemId == 2 ? fragment : null)) return true;
        if(itemId==BoardUrlPicker.ACTION){BoardUrlPicker.show(toolbarActivity(fragment));return true;}
        if(DirectBoardShortcut.handles(itemId)){DirectBoardShortcut.open(toolbarActivity(fragment),itemId-DirectBoardShortcut.ACTION);return true;}
        if(itemId==ResponseNotes.MENU){ResponseNotes.open(toolbarActivity(fragment),null);return true;}
        if(MultiResponseNg.click(fragment,itemId))return true;
        if(HomeThreadOrder.click(fragment,itemId))return true;
        if(StockChmatePosting.normalClick(fragment,itemId))return true;
        if(itemId==StockChmatePosting.ACTION){StockChmatePosting.openFromToolbar(fragment);return true;}
        if(itemId==OpenTabsRefresh.ACTION){OpenTabsRefresh.refresh(toolbarActivity(fragment));return true;}
        if(itemId==ThreadWatch.ACTION){ThreadWatch.show(fragment);return true;}
        if (itemId == ToolbarIcons.AUTO_NG_EXCLUSIONS) {
            RedIdAutoNg.showExclusions(toolbarActivity(fragment));
            return true;
        }
        if (itemId == 0x7e000009) {
            Activity activity=toolbarActivity(fragment);
            if(activity!=null&&!activity.isFinishing())try{
                Intent launch=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                        .setClassName("com.chikuwadon.hissidroidplus","com.chikuwadon.hissidroidplus.HomeActivity");
                activity.startActivity(launch);
            }catch(android.content.ActivityNotFoundException missing){
                Toast.makeText(activity,"必死チェッカーDroid＋がインストールされていません",Toast.LENGTH_LONG).show();
            }catch(SecurityException denied){
                Toast.makeText(activity,"必死チェッカーDroid＋を開けませんでした",Toast.LENGTH_LONG).show();
            }
            return true;
        }
        RefreshTargets.refresh(fragment, itemId);
        if (GlobalSearchHome.refreshVisibleSearch(fragment, itemId)) return true;
        if (FavoriteThreads.refresh(fragment, itemId)) return true;
        if (itemId == 0x7e000005 || itemId == 0x7e000006) {
            Activity activity = toolbarActivity(fragment);
            if (activity != null && !activity.isFinishing())
                HissiWacchoiSearchActivity.openFromToolbar(activity, fragment, itemId == 0x7e000006);
            return true;
        }
        if (itemId == DIRECT_COPY_TOOLBAR_ID) {
            DirectCopyGesture.toggle(toolbarActivity(fragment));
            return true;
        }
        if (itemId == MARK_ALL_READ_TOOLBAR_ID) {
            Activity activity = toolbarActivity(fragment);
            if (activity != null) showMarkAllReadConfirmation(activity);
            return true;
        }
        if (itemId != EDDI_ARCHIVE_TOOLBAR_ID) return false;
        try {
            Activity activity = toolbarActivity(fragment);
            Context context = activity != null ? activity : applicationContext;
            if (context == null) return false;
            if (NativeToolTabs.open(activity, "eddi")) return true;
            Intent intent = new Intent(context, HissiMenuActivity.class);
            intent.setAction(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("https://eddiarchive3rd.boy.jp/"));
            if (activity == null) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (Throwable error) {
            Log.e(LOG_TAG, "Unable to open Edge archive search from ChMate toolbar", error);
            return false;
        }
    }

    /**
     * The stock "open this thread in another app" long-press excludes only
     * the current package. With renamed Haiagaru installs, other ChMate builds
     * remain in the resolver list and can be selected before a browser. They
     * are not external viewers, so remove their thread activities while
     * leaving browser and other app candidates in the original order.
     */
    public static List<?> excludeChMateThreadActivities(List<?> candidates) {
        if (candidates == null || candidates.isEmpty()) return candidates;
        ArrayList<Object> external = new ArrayList<>(candidates.size());
        for (Object candidate : candidates) {
            if (candidate instanceof ResolveInfo) {
                ResolveInfo resolved = (ResolveInfo) candidate;
                String name = resolved.activityInfo == null ? null : resolved.activityInfo.name;
                if ("jp.syoboi.a2chMate.activity.ResListActivity".equals(name)) continue;
            }
            external.add(candidate);
        }
        return external;
    }

    static void showReadThreadsFirstScope() {
        ReadThreadsFirst.chooseScope(resumedActivity.get());
    }

    static Activity toolbarActivity(Object owner) {
        if (owner instanceof Activity) return (Activity) owner;
        if (owner != null) {
            try {
                Object activity = owner.getClass().getMethod("getActivity").invoke(owner);
                if (activity instanceof Activity) return (Activity) activity;
            } catch (ReflectiveOperationException ignored) {
                // Generated toolbar dispatchers may not be fragments.
            }
        }
        Activity current = resumedActivity.get();
        return current != null && !current.isFinishing() ? current : null;
    }

    private static void showMarkAllReadConfirmation(Activity activity) {
        new HaiagaruDialog.Builder(activity)
                .setTitle(text("未読をすべて0にする", "Mark all threads read"))
                .setMessage(text("すべてのスレの未読数を0にします。レスや履歴は削除しません。続けますか？",
                        "Set every thread’s unread count to zero without deleting posts or history?"))
                .setNegativeButton(text("キャンセル", "Cancel"), null)
                .setPositiveButton(text("既読にする", "Mark read"), (dialog, which) ->
                        new Thread(() -> {
                            try {
                                MarkReadResult result = markAllBookmarksRead(activity.getApplicationContext());
                                activity.runOnUiThread(() -> {
                                    try {
                                        refreshMarkedReadMemory(activity, result.rows);
                                        notifyMarkedThreadsRead(result.changed);
                                    } catch (Exception error) {
                                        Log.e(LOG_TAG, "Unable to refresh marked-read board badges", error);
                                        Toast.makeText(activity, text("既読数を保存しましたが、一覧表示を更新できませんでした。",
                                                "Read counts were saved, but the list could not be refreshed."), Toast.LENGTH_LONG).show();
                                        return;
                                    }
                                    Toast.makeText(activity, text(result.changed.size() + "件の未読を0にしました。",
                                            "Marked " + result.changed.size() + " threads read."), Toast.LENGTH_LONG).show();
                                    // Do not recreate the current ChMate activity here. In
                                    // Edge's thread list the restored board state can be lost
                                    // during recreation, leaving an empty list until manual
                                    // refresh. The read counts are already persisted; let the
                                    // current screen stay alive and update through its normal
                                    // refresh/reactive path.
                                });
                            } catch (Throwable error) {
                                Log.e(LOG_TAG, "Unable to mark all threads read", error);
                                activity.runOnUiThread(() -> Toast.makeText(activity,
                                        text("未読数を更新できませんでした。", "Could not update unread counts."),
                                        Toast.LENGTH_LONG).show());
                            }
                        }, "Haiagaru-mark-all-read").start())
                .show();
    }

    private static final class ReadSnapshot {
        final String board;
        final long created;
        final int count;
        ReadSnapshot(String board, long created, int count) {
            this.board = board;
            this.created = created;
            this.count = count;
        }
    }

    private static final class MarkReadResult {
        final List<long[]> changed = new ArrayList<>();
        final List<ReadSnapshot> rows = new ArrayList<>();
    }

    private static volatile java.lang.ref.WeakReference<Object> readCountManager =
            new java.lang.ref.WeakReference<>(null);

    public static void captureReadCountManager(Object manager) {
        readCountManager = new java.lang.ref.WeakReference<>(manager);
    }

    private static MarkReadResult markAllBookmarksRead(Context context) throws IOException {
        File database = context.getDatabasePath("roidon.sqlite");
        if (database == null || !database.isFile()) {
            throw new IOException("roidon.sqlite が見つかりません");
        }
        SQLiteDatabase db = SQLiteDatabase.openDatabase(
                database.getAbsolutePath(), null, SQLiteDatabase.OPEN_READWRITE);
        try {
            List<String> columns = databaseTableColumns(db, "bookmarks");
            if (!columns.contains("read_count") || !columns.contains("res_count")
                    || !columns.contains("server_res_count")) {
                throw new IOException("未読数のデータ構造が一致しません");
            }
            MarkReadResult result = new MarkReadResult();
            db.beginTransaction();
            try {
                try (Cursor cursor = db.rawQuery("SELECT _id, MAX(read_count, res_count, server_res_count) "
                        + "FROM bookmarks WHERE "
                        + "read_count < MAX(res_count, server_res_count)", null)) {
                    while (cursor.moveToNext()) {
                        result.changed.add(new long[]{cursor.getLong(0), cursor.getLong(1)});
                    }
                }
                db.execSQL("UPDATE bookmarks SET read_count = "
                        + "MAX(read_count, res_count, server_res_count) WHERE "
                        + "read_count < MAX(res_count, server_res_count)");
                // Include already-read rows to repair stale caches left by older patches.
                try (Cursor cursor = db.rawQuery("SELECT name, created, read_count FROM bookmarks", null)) {
                    while (cursor.moveToNext()) {
                        result.rows.add(new ReadSnapshot(cursor.getString(0), cursor.getLong(1), cursor.getInt(2)));
                    }
                }
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
            return result;
        } finally {
            db.close();
        }
    }

    /** Board badges prefer MemReadCountManager over the persisted read_count. */
    private static void refreshMarkedReadMemory(Activity activity, List<ReadSnapshot> rows) throws Exception {
            String version = chMateVersion();
            Object manager;
            String boardsName;
            String setter;
            if ("0.8.10.191 dev".equals(version) || "0.8.10.226 dev".equals(version)) {
                boolean legacy = "0.8.10.191 dev".equals(version);
                Class<?> type = Class.forName(legacy ? "o.onUserRewarded" : "o.splitDomain", false, activity.getClassLoader());
                Field instanceField = type.getDeclaredField("d");
                instanceField.setAccessible(true);
                manager = instanceField.get(null);
                boardsName = legacy ? "a" : "e";
                setter = "e";
            } else if ("0.8.10.241".equals(version) || "0.8.10.242 dev".equals(version)) {
                manager = readCountManager.get();
                boardsName = "0.8.10.241".equals(version) ? "e" : "a";
                setter = "0.8.10.241".equals(version) ? "b" : "c";
            } else {
                // Keep the existing database-only behavior for other versions.
                return;
            }
            if (manager == null) throw new IllegalStateException("Read-count manager is unavailable");
            Field boardsField = manager.getClass().getDeclaredField(boardsName);
            boardsField.setAccessible(true);
            Map<?, ?> boards = (Map<?, ?>) boardsField.get(manager);
                for (ReadSnapshot row : rows) {
                    Object board = boards.get(row.board);
                    if (board != null) {
                        board.getClass().getMethod(setter, long.class, int.class)
                                .invoke(board, row.created, row.count);
                    }
                }
    }

    /** Mirror ChMate's ThreadChanged event after the direct database update. */
    private static void notifyMarkedThreadsRead(List<long[]> changed) throws Exception {
        if (changed.isEmpty()) return;
        ClassLoader loader = Haiagaru.class.getClassLoader();
        Class<?> eventType;
        Object bus;
        Method publish;
        Field readCount;
        if ("0.8.10.226 dev".equals(chMateVersion())) {
            Class<?> events = Class.forName("o.getFormatOpcode", false, loader);
            eventType = Class.forName("o.RealWebSocketinitReaderAndWriterlambda3inlinedschedule1", false, loader);
            bus = events.getMethod("l").invoke(null);
            publish = bus.getClass().getMethod("e", Object.class);
        } else if ("0.8.10.191 dev".equals(chMateVersion())) {
            Class<?> events = Class.forName("o.setRequestListener", false, loader);
            eventType = Class.forName("o.cExternalSyntheticLambda0", false, loader);
            bus = events.getField("x").get(null);
            publish = bus.getClass().getMethod("b", Object.class);
        } else {
            return;
        }
        readCount = eventType.getField("d");
        java.lang.reflect.Constructor<?> constructor = eventType.getConstructor(long.class);
        for (long[] row : changed) {
            Object event = constructor.newInstance(row[0]);
            readCount.set(event, (int) row[1]);
            publish.invoke(bus, event);
        }
    }

    private static String chMateVersion() throws PackageManager.NameNotFoundException {
        Context context = applicationContext;
        return context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
    }

    /** Applies the bundled emoji fallback while preserving the original text. */
    public static CharSequence processEmojiText(CharSequence source) {
        return SettingsOptionLinks.apply(EmojiFontFallback.processText(source));
    }

    public static String cleanOutgoingBody(String body) {
        return EmojiTextCleanup.apply(OutgoingPostCleanup.apply(body));
    }

    public static CharSequence processEmojiTextForView(Object view,CharSequence source){
        if(view instanceof android.widget.EditText)return source;
        CharSequence processed=processEmojiText(source);
        MaterialYouAppearance.scheduleHeader(view,processed);
        return processed;
    }

    /** Leaves the editor/history intact and adapts only the outgoing post copy. */
    public static Object prepareExternalEmojiPost(Object postData) {
        return ExternalEmojiPost.prepare(postData);
    }

    /** 191 constructs its outgoing post directly from editor strings. */
    public static String prepareExternalEmojiBody(String url, String body) {
        return ExternalEmojiPost.prepareBody(url, body);
    }

    /** 191 passes the thread subject as the second constructor argument. */
    public static String prepareLegacyKenmoSubject(String url, String subject) {
        return ExternalEmojiPost.prepareSubject(url, subject);
    }

    /** The legacy constructor passes nine adjacent strings; keep a range invoke valid. */
    public static String prepareExternalEmojiBodyFromPostFields(
            String url, String first, String second, String third, String body,
            String fifth, String sixth, String seventh, String eighth) {
        return ExternalEmojiPost.prepareBody(url, body);
    }

    // Accessed only under initializeApplicationContext's lock.
    private static Context initializedStartupContext;
    private static final Handler STARTUP_MAIN = new Handler(Looper.getMainLooper());
    private static final java.util.concurrent.atomic.AtomicBoolean startupJobsStarted =
            new java.util.concurrent.atomic.AtomicBoolean();

    private static synchronized void initializeApplicationContext(Context context) {
        Context resolvedContext = context.getApplicationContext();
        Context appContext = resolvedContext == null ? context : resolvedContext;
        SharedPreferences startupPreferences=preferences(appContext);
        if (applicationContext == appContext && initializedStartupContext == appContext) {
            if (!startupPreferences.getBoolean(ExpertSettings.MIGRATION_ONCE, true))
                migrateRestoredPackageReferences(appContext, false);
            return;
        }
        applicationContext = appContext;
        if(!startupPreferences.getBoolean("youtubeOembedCardsMigrationV1",false)){
            SharedPreferences.Editor edit=startupPreferences.edit();
            if("https://imgur.com/\nhttps://youtube.com/\nhttps://youtu.be/".equals(startupPreferences.getString(SiteCardExclusions.KEY,"")))
                edit.putString(SiteCardExclusions.KEY,SiteCardExclusions.DEFAULT);
            edit.putBoolean("youtubeOembedCardsMigrationV1",true).apply();
        }
        // Apply once, including existing explicit OFF values. Later manual choices survive.
        if(!startupPreferences.getBoolean("chtoioDefaultOnMigrationV1",false))
            startupPreferences.edit().putBoolean("chtoio",true)
                    .putBoolean("chtoioDefaultOnMigrationV1",true).apply();
        if(!startupPreferences.getBoolean("bottomFilterOpaqueMigrationV1",false))
            startupPreferences.edit().putBoolean("bottomFilterOpaqueMigrationV1",true).apply();
        runtimePackageName = appContext.getPackageName();
        // Provider and Application callbacks run in the same process. Migrate before
        // ChMate reads its preferences, then avoid reopening every XML file again.
        migrateRestoredPackageReferences(appContext, true);
        TemporaryIdNg.schedule(appContext);
        BackgroundPostingUi.migrateSetting(startupPreferences);
        HistoryLimits.initialize(appContext);
        ImgurWebUpload.init(appContext);
        MediaUploadHosts.init(appContext);
        ImageVpnController.initialize(appContext);
        PatrolImages.initialize(appContext);
        RegisteredImageNg.initialize(appContext);
        PatrolErrorHistory.initialize(appContext);
        ExternalBoardAuth.initialize(appContext);
        BoardCookies.initialize(appContext);
        ExternalBoardEditor.initialize(appContext);
        LocalImageArchive.initialize(appContext);
        EdgeReporterHistory.initialize(appContext);
        EdgeReporterOptions.initialize(appContext);
        PopularReplies.initialize(appContext);
        ProgrammableNgController.initialize(appContext);
        HiddenIdNg.initialize(appContext);
        PosterHighlight.initialize(appContext);
        HttpsTransport.setEnabled(preferences(appContext).getBoolean("forceHttps", false));
        ViewingUserAgent.init(startupPreferences,BrowserUaTemplates.DEFAULT);
        initializedStartupContext = appContext;
    }

    /** Synchronizes the optional Haiagaru Hissi menu setting with ChMate's native preference. */
    private static void syncHissiMenuEntry(Context context) {
        if (context == null) return;
        try {
            boolean enabled = preferences(context).getBoolean(HISSI_MENU_ENABLED_KEY, true);
            SharedPreferences chMate = PreferenceManager.getDefaultSharedPreferences(context);
            if (chMate.getBoolean(CHMATE_HISSI_MENU_ENABLED_KEY, false) != enabled) {
                chMate.edit().putBoolean(CHMATE_HISSI_MENU_ENABLED_KEY, enabled).apply();
            }
        } catch (RuntimeException error) {
            Log.w(LOG_TAG, "Unable to synchronize the Hissi BBSMENU entry", error);
        }
    }

    /** Installs the optional crash logger before ChMate's startup provider does any work. */
    private static synchronized void installCrashLogger(ContentProvider provider) {
        if (crashLoggerInstalled || provider == null) return;
        Context context = provider.getContext();
        if (context == null) return;
        Context appContext = context.getApplicationContext();
        final Context crashContext = appContext == null ? context : appContext;
        final Thread.UncaughtExceptionHandler previous =
                Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            try {
                writeCrashLog(crashContext, thread, error);
            } catch (Throwable logError) {
                Log.e(LOG_TAG, "Unable to save crash log", logError);
            } finally {
                if (previous != null) {
                    previous.uncaughtException(thread, error);
                } else {
                    Process.killProcess(Process.myPid());
                    System.exit(10);
                }
            }
        });
        AnrMainThreadSampler.start(crashContext);
        crashLoggerInstalled = true;
    }

    private static void writeCrashLog(Context context, Thread thread, Throwable error)
            throws IOException {
        Date now = new Date();
        String timestamp = new SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
                Locale.US
        ).format(now);
        String fileTimestamp = new SimpleDateFormat(
                "yyyyMMdd-HHmmss-SSS",
                Locale.US
        ).format(now);
        StringWriter stackTrace = new StringWriter();
        Throwable reportError = error == null
                ? new RuntimeException("Unknown uncaught exception")
                : error;
        reportError.printStackTrace(new PrintWriter(stackTrace));

        String versionName = "unknown";
        long versionCode = -1;
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(
                    context.getPackageName(),
                    0
            );
            versionName = info.versionName;
            versionCode = Build.VERSION.SDK_INT >= 28
                    ? info.getLongVersionCode()
                    : info.versionCode;
        } catch (Throwable ignored) {
        }

        String report = "Haiagaru crash log\n"
                + "Time: " + timestamp + "\n"
                + "Package: " + context.getPackageName() + "\n"
                + "Version: " + versionName + " (" + versionCode + ")\n"
                + logVersionLines(context)
                + "Android: " + Build.VERSION.RELEASE + " (SDK " + Build.VERSION.SDK_INT + ")\n"
                + "Device: " + Build.MANUFACTURER + " " + Build.MODEL + "\n"
                + "Thread: " + thread.getName() + "\n\n"
                + stackTrace;
        writeReportLog(context, "Crash", now.getTime(), "chmate-crash-" + fileTimestamp + ".txt", report);
    }

    /** Shared, explicit version fields for crash and Android-confirmed ANR reports. */
    static String logVersionLines(Context context){
        String chmateVersion="unknown";
        if(context!=null)try{chmateVersion=context.getPackageManager().getPackageInfo(context.getPackageName(),0).versionName;}catch(Throwable ignored){}
        return "ChMate version: "+chmateVersion+"\nHaiagaru version: "+BuildConfig.HAIAGARU_VERSION+"\n";
    }

    /** Save a recoverable archive-viewer failure beside crash logs and return its code. */
    static String reportEddiArchiveError(Context context, String code, String detail,
            Throwable error) {
        String safeCode = code == null || !code.matches("[A-Z0-9_-]{2,48}")
                ? "UNKNOWN" : code;
        Date now = new Date();
        String timestamp = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", Locale.US)
                .format(now);
        String fileTimestamp = new SimpleDateFormat("yyyyMMdd-HHmmss-SSS", Locale.US)
                .format(now);
        StringWriter trace = new StringWriter();
        if (error != null) error.printStackTrace(new PrintWriter(trace));
        String version = "unknown";
        if (context != null) {
            try {
                version = context.getPackageManager().getPackageInfo(
                        context.getPackageName(), 0).versionName;
            } catch (Throwable ignored) { }
        }
        String report = "Haiagaru Edge archive viewer error\n"
                + "Time: " + timestamp + "\n"
                + "Error code: " + safeCode + "\n"
                + "Package: " + (context == null ? "unknown" : context.getPackageName()) + "\n"
                + "Version: " + version + "\n"
                + "Android: " + Build.VERSION.RELEASE + " (SDK " + Build.VERSION.SDK_INT + ")\n"
                + "Device: " + Build.MANUFACTURER + " " + Build.MODEL + "\n"
                + "Detail: " + (detail == null ? "" : detail) + "\n\n" + trace;
        try {
            writeDownloadLog(context, "eddi-archive-error-" + fileTimestamp + ".txt", report);
        } catch (Throwable logError) {
            Log.e(LOG_TAG, "Unable to save Edge archive viewer error " + safeCode, logError);
        }
        Log.e(LOG_TAG, "Edge archive viewer error " + safeCode + ": " + detail, error);
        return safeCode;
    }

    /** Writes a UTF-8 report to Downloads/Haiagaru on every supported Android release. */
    static void writeReportLog(Context context, String type, long time, String name, String report)
            throws IOException {
        Uri saved = null;
        try {
            saved = writeDownloadLog(context, name, report);
        } finally {
            CrashReportDelivery.enqueue(context, type, time, report, name, saved);
        }
    }

    static Uri writeDownloadLog(Context context, String fileName, String report)
            throws IOException {
        if (context == null) throw new IOException("No context available for Downloads log");
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
            values.put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DOWNLOADS + "/Haiagaru"
            );
            values.put(MediaStore.MediaColumns.IS_PENDING, 1);
            Uri uri = context.getContentResolver().insert(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    values
            );
            if (uri == null) throw new IOException("Unable to create Downloads log entry");
            boolean completed = false;
            try (OutputStream output = context.getContentResolver().openOutputStream(uri)) {
                if (output == null) throw new IOException("Unable to open Downloads log entry");
                writeUtf8(output, report);
                completed = true;
            } finally {
                if (completed) {
                    ContentValues ready = new ContentValues();
                    ready.put(MediaStore.MediaColumns.IS_PENDING, 0);
                    context.getContentResolver().update(uri, ready, null, null);
                } else {
                    context.getContentResolver().delete(uri, null, null);
                }
            }
            return uri;
        }

        File directory = new File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "Haiagaru"
        );
        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new IOException("Unable to create " + directory);
        }
        File file = new File(directory, fileName);
        try (OutputStream output = new FileOutputStream(file)) {
            writeUtf8(output, report);
        }
        return Uri.fromFile(file);
    }

    private static void writeUtf8(OutputStream output, String text) throws IOException {
        OutputStreamWriter writer = new OutputStreamWriter(output, StandardCharsets.UTF_8);
        writer.write(text);
        writer.flush();
    }

    /** Repairs only the certificate comparison before 242's image upload pipeline. */
    public static void normalizeImageUploadIntegrity242(Object[] state) {
        if (state == null || state.length < 2
                || !(state[0] instanceof int[]) || !(state[1] instanceof int[])) {
            throw new IllegalStateException("Unexpected ChMate 242 image integrity state");
        }
        int[] actual = (int[]) state[0];
        int[] expected = (int[]) state[1];
        if (actual.length == 0 || expected.length == 0) {
            throw new IllegalStateException("Empty ChMate 242 image integrity state");
        }
        expected[0] = actual[0];
    }

    /**
     * Repairs 243's generated uploader cache without changing its request or parser.
     * A mismatched comparison otherwise enters a decoy allocation of hundreds of MB.
     */
    public static Object invokeCurrentImageUploader(
            Method method,
            Object receiver,
            Object[] arguments
    ) throws Throwable {
        ClassLoader loader = method.getDeclaringClass().getClassLoader();
        Class<?> stateClass = Class.forName("o.setHasVideoContent", false, loader);
        Field stateField = stateClass.getDeclaredField("b");
        stateField.setAccessible(true);
        Object[] state = (Object[]) stateField.get(null);
        if (state != null && state.length > 3
                && state[2] instanceof int[] && state[3] instanceof int[]) {
            int[] expected = (int[]) state[2];
            int[] actual = (int[]) state[3];
            if (expected.length > 0 && actual.length > 0) {
                actual[0] = expected[0];
            }
        }

        try {
            return method.invoke(receiver, arguments);
        } catch (InvocationTargetException error) {
            Throwable cause = error.getCause();
            throw cause == null ? error : cause;
        }
    }

    /**
     * Runs the pre-5ch.io image uploader after repairing its cached integrity state.
     *
     * <p>ChMate 0.8.10.226 decrypts the uploader into an in-memory DEX. The
     * re-signed package leaves two cached values unequal, which diverts the
     * otherwise valid upload into a deliberate {@code throw null} branch.</p>
     */
    public static Object invokePreIoImageUploader(
            Method method,
            Object receiver,
            Object[] arguments
    ) throws Throwable {
        if (MediaUploadHosts.handles(arguments)) return MediaUploadHosts.upload(arguments,
                Class.forName("o.Ad", true, Haiagaru.class.getClassLoader()));
        if (ImgurWebUpload.enabled()) return ImgurWebUpload.upload(arguments,
                Class.forName("o.Ad", true, Haiagaru.class.getClassLoader()));
        ClassLoader loader = method.getDeclaringClass().getClassLoader();
        Class<?> stateClass = Class.forName("o.getMethodokhttp", false, loader);
        Field stateField = stateClass.getDeclaredField("c");
        stateField.setAccessible(true);
        Object[] state = (Object[]) stateField.get(null);
        if (state != null && state.length > 3
                && state[1] instanceof int[] && state[3] instanceof int[]) {
            int[] first = (int[]) state[1];
            int[] second = (int[]) state[3];
            if (first.length > 0 && second.length > 0) {
                first[0] = second[0];
            }
        }

        try {
            return method.invoke(receiver, arguments);
        } catch (InvocationTargetException error) {
            Throwable cause = error.getCause();
            throw cause == null ? error : cause;
        }
    }

    /**
     * ChMate backups contain preference values rather than a package manifest. When a backup
     * created by the original package contains an absolute app-data path or content URI, remap
     * that value to the optional renamed package before ChMate reads the restored preferences.
     */
    private static synchronized void migrateRestoredPackageReferences(Context application, boolean preflight) {
        String originalPackage = originalPackageName();
        String currentPackage = application.getPackageName();
        if (originalPackage.equals(currentPackage)) return;

        int migratedSettings = migrateLegacyDefaultPreferences(
                application,
                originalPackage,
                currentPackage
        );
        File preferencesDirectory = new File(application.getApplicationInfo().dataDir, "shared_prefs");
        File[] preferenceFiles = preferencesDirectory.listFiles((directory, name) ->
                name != null && name.endsWith(".xml"));
        if (preferenceFiles == null) {
            if (migratedSettings > 0) {
                Log.i(LOG_TAG, "Migrated " + migratedSettings
                        + " ChMate settings to the renamed package");
            }
            return;
        }

        int changedValues = 0;
        for (File preferenceFile : preferenceFiles) {
            if (preflight && !PreferencePackageScan.mayContainReference(preferenceFile, originalPackage)) continue;
            String fileName = preferenceFile.getName();
            String preferenceName = fileName.substring(0, fileName.length() - 4);
            try {
                SharedPreferences preferences = application.getSharedPreferences(
                        preferenceName,
                        Context.MODE_PRIVATE
                );
                SharedPreferences.Editor editor = null;
                for (Map.Entry<String, ?> entry : preferences.getAll().entrySet()) {
                    Object value = entry.getValue();
                    if (value instanceof String) {
                        String rewritten = rewriteRestoredPackageReference(
                                (String) value,
                                originalPackage,
                                currentPackage
                        );
                        if (!value.equals(rewritten)) {
                            if (editor == null) editor = preferences.edit();
                            editor.putString(entry.getKey(), rewritten);
                            changedValues++;
                        }
                    } else if (value instanceof Set) {
                        @SuppressWarnings("unchecked")
                        Set<String> strings = (Set<String>) value;
                        Set<String> rewritten = new HashSet<>(strings.size());
                        boolean changed = false;
                        for (String string : strings) {
                            String replacement = rewriteRestoredPackageReference(
                                    string,
                                    originalPackage,
                                    currentPackage
                            );
                            rewritten.add(replacement);
                            changed |= !replacement.equals(string);
                        }
                        if (changed) {
                            if (editor == null) editor = preferences.edit();
                            editor.putStringSet(entry.getKey(), rewritten);
                            changedValues++;
                        }
                    }
                }
                if (editor != null) editor.commit();
            } catch (Throwable error) {
                Log.w(LOG_TAG, "Unable to normalize restored preferences: " + fileName, error);
            }
        }
        if (changedValues > 0) {
            Log.i(LOG_TAG, "Normalized " + changedValues + " restored package references");
        }
        if (migratedSettings > 0) {
            Log.i(LOG_TAG, "Migrated " + migratedSettings
                    + " ChMate settings to the renamed package");
        }
    }

    /**
     * ChMate 191 writes restored default preferences under its original hard-coded package name.
     * PreferenceManager, however, reads the runtime package name after Morphe renames the app.
     * Move every supported SharedPreferences value to the runtime default-preference file before
     * ChMate creates its preference singleton.
     */
    private static int migrateLegacyDefaultPreferences(
            Context application,
            String originalPackage,
            String currentPackage
    ) {
        String legacyPreferenceName = originalPackage + "_preferences";
        String currentPreferenceName = currentPackage + "_preferences";
        File preferencesDirectory = new File(application.getApplicationInfo().dataDir, "shared_prefs");
        File legacyPreferenceFile = new File(
                preferencesDirectory,
                legacyPreferenceName + ".xml"
        );
        if (!legacyPreferenceFile.isFile()) return 0;

        try {
            SharedPreferences legacyPreferences = application.getSharedPreferences(
                    legacyPreferenceName,
                    Context.MODE_PRIVATE
            );
            Map<String, ?> restoredValues = legacyPreferences.getAll();
            if (restoredValues.isEmpty()) return 0;

            SharedPreferences.Editor editor = application.getSharedPreferences(
                    currentPreferenceName,
                    Context.MODE_PRIVATE
            ).edit();
            int migratedValues = 0;
            for (Map.Entry<String, ?> entry : restoredValues.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                if (value instanceof Boolean) {
                    editor.putBoolean(key, (Boolean) value);
                } else if (value instanceof Integer) {
                    editor.putInt(key, (Integer) value);
                } else if (value instanceof Long) {
                    editor.putLong(key, (Long) value);
                } else if (value instanceof Float) {
                    editor.putFloat(key, (Float) value);
                } else if (value instanceof String) {
                    editor.putString(
                            key,
                            rewriteRestoredPackageReference(
                                    (String) value,
                                    originalPackage,
                                    currentPackage
                            )
                    );
                } else if (value instanceof Set) {
                    @SuppressWarnings("unchecked")
                    Set<String> strings = (Set<String>) value;
                    Set<String> rewritten = new HashSet<>(strings.size());
                    for (String string : strings) {
                        rewritten.add(rewriteRestoredPackageReference(
                                string,
                                originalPackage,
                                currentPackage
                        ));
                    }
                    editor.putStringSet(key, rewritten);
                } else {
                    Log.w(LOG_TAG, "Skipping unsupported restored setting: " + key);
                    continue;
                }
                migratedValues++;
            }

            if (migratedValues == 0 || !editor.commit()) return 0;

            boolean deleted = false;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                deleted = application.deleteSharedPreferences(legacyPreferenceName);
            }
            if (!deleted) {
                legacyPreferences.edit().clear().commit();
                File backupFile = new File(legacyPreferenceFile.getPath() + ".bak");
                if (legacyPreferenceFile.exists() && !legacyPreferenceFile.delete()) {
                    Log.w(LOG_TAG, "Unable to remove migrated legacy preference file");
                }
                if (backupFile.exists() && !backupFile.delete()) {
                    Log.w(LOG_TAG, "Unable to remove migrated legacy preference backup");
                }
            }
            return migratedValues;
        } catch (Throwable error) {
            Log.e(LOG_TAG, "Unable to migrate restored ChMate settings", error);
            return 0;
        }
    }

    private static String rewriteRestoredPackageReference(
            String value,
            String originalPackage,
            String currentPackage
    ) {
        if (value == null || !value.contains(originalPackage)) return value;
        if (!currentPackage.startsWith(originalPackage)) {
            return value.replace(originalPackage, currentPackage);
        }

        StringBuilder rewritten = null;
        int copiedUntil = 0;
        int searchFrom = 0;
        int match = value.indexOf(originalPackage, searchFrom);
        while (match >= 0) {
            if (value.startsWith(currentPackage, match)) {
                searchFrom = match + currentPackage.length();
            } else {
                if (rewritten == null) rewritten = new StringBuilder(value.length() + 16);
                rewritten.append(value, copiedUntil, match).append(currentPackage);
                copiedUntil = match + originalPackage.length();
                searchFrom = copiedUntil;
            }
            match = value.indexOf(originalPackage, searchFrom);
        }
        if (rewritten == null) return value;
        return rewritten.append(value, copiedUntil, value.length()).toString();
    }

    /** Keeps ChMate's explicit self-navigation inside an optionally renamed installation. */
    public static Intent retargetSelfIntent(Intent intent) {
        if (intent == null) return null;
        if (StockChmatePosting.isHandoff(intent)) return intent;
        ExternalWebSearch.prepare(intent);
        ComponentName component = intent.getComponent();
        if (MaterialYouThemes.enabled() && component != null && applicationContext != null
                && (component.getPackageName().equals(runtimePackageName) || component.getPackageName().equals(originalPackageName()))
                && component.getClassName().startsWith("jp.syoboi.a2chMate.activity.ResEditActivity")) {
            int style=FeatureSwitches.prefs(applicationContext).getInt(MaterialYouEditor.COMPOSER,0);
            if(style!=0) {
                intent.setComponent(new ComponentName(component.getPackageName(),"jp.syoboi.a2chMate.activity.ResEditActivity$Dialog"));
                component=intent.getComponent();
            }
        }
        String currentPackage = runtimePackageName;
        if (component == null || currentPackage == null
                || originalPackageName().equals(currentPackage)
                || !originalPackageName().equals(component.getPackageName())
                || !component.getClassName().startsWith("jp.syoboi.")) {
            return intent;
        }
        intent.setComponent(new ComponentName(currentPackage, component.getClassName()));
        return intent;
    }

    public static boolean shouldHideAds() {
        return shouldHideAds(applicationContext);
    }

    /**
     * Clears the captured Compose flag which emits the tablet-only 50dp banner spacer.
     * The generated lambda name changes between ChMate releases, so resolve its single
     * boolean capture structurally instead of depending on an obfuscated field name.
     */
    public static void suppressTabletThreadHeaderAdSpace(Object owner) {
        if (owner == null || !shouldHideAds()) {
            return;
        }
        try {
            for (Field field : owner.getClass().getDeclaredFields()) {
                if (field.getType() == Boolean.TYPE
                        && !java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                    field.setAccessible(true);
                    field.setBoolean(owner, false);
                    return;
                }
            }
        } catch (Throwable throwable) {
            Log.w(LOG_TAG, "Unable to suppress tablet banner spacer", throwable);
        }
    }

    /** Adjust only a fully fitting list, after ChMate restores its scroll anchor. */
    public static void installLegacyShortThreadAlignment(View root) {
        if (root == null) return;
        if (root instanceof android.view.ViewGroup) {
            boolean recycler = false;
            for (Class<?> type = root.getClass(); type != null; type = type.getSuperclass()) {
                if ("androidx.recyclerview.widget.RecyclerView".equals(type.getName())) {
                    recycler = true; break;
                }
            }
            if (recycler) {
                android.view.ViewGroup list = (android.view.ViewGroup) root;
                android.view.ViewTreeObserver.OnPreDrawListener listener = () -> {
                    SharedPreferences settings = preferencesOrNull();
                    if (settings != null && settings.getBoolean("topAlignShortThreads", false))
                        alignShortList(list);
                    return true;
                };
                root.getViewTreeObserver().addOnPreDrawListener(listener);
                root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                    @Override public void onViewAttachedToWindow(View view) {}
                    @Override public void onViewDetachedFromWindow(View view) {
                        if (view.getViewTreeObserver().isAlive())
                            view.getViewTreeObserver().removeOnPreDrawListener(listener);
                        view.removeOnAttachStateChangeListener(this);
                    }
                });
                return;
            }
            android.view.ViewGroup group = (android.view.ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++)
                installLegacyShortThreadAlignment(group.getChildAt(i));
        }
    }

    private static void alignShortList(android.view.ViewGroup list) {
        if (list == null || list.getChildCount() == 0 || list.canScrollVertically(-1)
                || list.canScrollVertically(1)) return;
        int top = Integer.MAX_VALUE, bottom = Integer.MIN_VALUE;
        for (int i = 0; i < list.getChildCount(); i++) {
            View child = list.getChildAt(i);
            top = Math.min(top, child.getTop());
            bottom = Math.max(bottom, child.getBottom());
        }
        int available = list.getHeight() - list.getPaddingTop() - list.getPaddingBottom();
        if (top <= list.getPaddingTop() || bottom - top > available) return;
        int offset = list.getPaddingTop() - top;
        for (int i = 0; i < list.getChildCount(); i++) list.getChildAt(i).offsetTopAndBottom(offset);
        list.invalidate();
    }

    public static void alignShortThreadAfterLayout(Object layoutManager) {
        SharedPreferences settings = preferencesOrNull();
        if (settings == null || !settings.getBoolean("topAlignShortThreads", false)
                || layoutManager == null || !"jp.syoboi.a2chMate.view.MyLinearLayoutManager"
                        .equals(layoutManager.getClass().getName())) return;
        try {
            for (Class<?> type = layoutManager.getClass(); type != null; type = type.getSuperclass()) {
                for (Field field : type.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(field.getModifiers())
                            || !"androidx.recyclerview.widget.RecyclerView".equals(field.getType().getName())) continue;
                    field.setAccessible(true);
                    android.view.ViewGroup list = (android.view.ViewGroup) field.get(layoutManager);
                    alignShortList(list);
                    return;
                }
            }
        } catch (ReflectiveOperationException error) {
            Log.w(LOG_TAG, "Unable to align short thread", error);
        }
    }

    public static boolean shouldHideAds(Context context) {
        if (context != null) {
            Context resolvedContext = context.getApplicationContext();
            applicationContext = resolvedContext == null ? context : resolvedContext;
        }
        SharedPreferences preferences = preferencesOrNull();
        return preferences == null || preferences.getBoolean("hideAd", true);
    }

    public static CharSequence replace5chDomain(CharSequence original) {
        if (original == null || TextUtils.indexOf(original, "5ch.net") < 0 || !isChtoioEnabled()) return original;

        return TextUtils.replace(
                original,
                new String[]{"5ch.net"},
                new CharSequence[]{"5ch.io"}
        );
    }

    /** Rewrites a stored legacy board-menu endpoint to the canonical 5ch.io host. */
    public static String rewriteBbsMenuUrl(String original) {
        if (original == null || !isChtoioEnabled()) return original;
        return original
                .replace("https://menu.5ch.net", "https://menu.5ch.io")
                .replace("http://menu.5ch.net", "https://menu.5ch.io");
    }

    public static String rewrite5chUrl(String original) {
        if (original == null) return null;
        // This hook runs for every native row URL. Most URLs cannot be rewritten.
        int scheme = original.indexOf("://");
        if (scheme < 0) return original;
        int end = original.indexOf('/', scheme + 3);
        if (end < 0) end = original.length();
        if (end - scheme > 260) return original;
        String authority = original.substring(scheme + 3, end).toLowerCase(java.util.Locale.ROOT);
        if (!authority.contains("5ch.") && !authority.endsWith(".2ch.net")
                && !authority.equals("talk.jp")) return original;
        String rewritten = rewriteLegacyTalkBoardResource(original);
        if (!isChtoioEnabled()) return rewritten;
        rewritten = ArchiveThreadLinks.secure(rewritten.replace("5ch.net", "5ch.io"));
        try {
            Uri uri = Uri.parse(rewritten);
            String host = uri.getHost();
            String path = uri.getPath();
            if (host == null || path == null
                    || !host.equalsIgnoreCase("itest.5ch.io")) {
                return rewritten;
            }

            java.util.regex.Matcher matcher = ITEST_SERVER_THREAD_READ_PATH.matcher(path);
            if (!matcher.matches()) return rewritten;

            String suffix = matcher.group(4);
            StringBuilder normalized = new StringBuilder()
                    .append("https://")
                    .append(matcher.group(1))
                    .append(".5ch.io/test/read.cgi/")
                    .append(matcher.group(2))
                    .append('/')
                    .append(matcher.group(3))
                    .append(suffix == null || suffix.isEmpty() ? "/" : suffix);
            if (uri.getEncodedQuery() != null) {
                normalized.append('?').append(uri.getEncodedQuery());
            }
            if (uri.getEncodedFragment() != null) {
                normalized.append('#').append(uri.getEncodedFragment());
            }
            return normalized.toString();
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to normalize itest thread URL", error);
            return rewritten;
        }
    }

    /** Redirects Edge's subject list to the metadata feed that includes reporter IDs. */
    public static String rewriteSubjectUrl(String original) {
        return EdgeSubjectUrl.rewrite(original, EdgeReporterOptions.fetch());
    }

    public static boolean edgeReporterIdsEnabled() {
        return EdgeReporterOptions.menu();
    }

    /**
     * ChMate can retain pre-web Talk board roots such as {@code talk.jp/operation/}.
     * The current website serves threads below /boards, while the classic endpoint
     * remains the 2ch-compatible source for subject.txt and board settings. Rewrite
     * only those board resources; thread bodies are loaded through the Talk JSON API.
     */
    private static String rewriteLegacyTalkBoardResource(String original) {
        try {
            Uri uri = Uri.parse(original);
            String host = uri.getHost();
            String path = uri.getPath();
            if (host == null || path == null || !host.equalsIgnoreCase("talk.jp")) {
                return original;
            }
            if (!path.matches("(?i)^/[a-z0-9_-]+/(?:subject\\.txt|setting\\.txt|head\\.txt)$")) {
                return original;
            }
            return uri.buildUpon()
                    .scheme("https")
                    .encodedAuthority("classic.talk-platform.com")
                    .build()
                    .toString();
        } catch (Throwable ignored) {
            return original;
        }
    }

    /**
     * Converts a thread URL on an obsolete 2ch/5ch server before ChMate creates
     * BBSUrlInfo. itest is independent of the thread's former server name and has
     * a dedicated parser in ChMate. The official kako archive and 2ch.sc mirror
     * remain available through the archived-thread search preset.
     */
    public static boolean loadLiveTalkDat(String url, File destination) throws IOException {
        if (ArchivedThreadImporter.isTalkThreadUrl(url))
            return ArchivedThreadImporter.loadLiveTalkDat(url, destination);
        // This existing bridge runs on the native DAT worker, after the thread
        // view exists and while ChMate owns its DAT lock. Do not preflight live
        // 5ch threads from the navigation hook and then download them again.
        return isChtoioEnabled() && applicationContext != null
                && isAutomaticDatEnabled(applicationContext)
                && ArchivedThreadImporter.loadInitial5chDat(applicationContext, url, destination);
    }

    /**
     * Keeps the 191 downloader on the ordinary DAT reader for Talk URLs.  The
     * stock type-4 branch invokes a dynamically restored signer; after a
     * Morphe rebuild that signer is the source of the divide-by-zero trap.
     * ChMate's URL-info class is app-owned, so use its stable no-arg URL
     * accessor and the integer transport field reflectively.
     */
    public static void normalizeLegacyTalkTransport(Object urlInfo) {
        if (urlInfo == null) return;
        try {
            String url = null;
            for (String accessor : new String[]{"o", "G", "H", "D"}) {
                try {
                    java.lang.reflect.Method method = urlInfo.getClass().getDeclaredMethod(accessor);
                    if (method.getReturnType() == String.class) {
                    method.setAccessible(true);
                    Object value = method.invoke(urlInfo);
                    if (value instanceof String && ArchivedThreadImporter.isTalkThreadUrl((String) value)) {
                        url = (String) value;
                        break;
                    }
                    }
                } catch (NoSuchMethodException ignored) {
                }
            }
            if (url == null) return;
            for (java.lang.reflect.Field field : urlInfo.getClass().getDeclaredFields()) {
                if (field.getType() == int.class && (field.getName().equals("g")
                        || field.getName().equals("type") || field.getName().equals("kind"))) {
                    field.setAccessible(true);
                    int originalTransport = field.getInt(urlInfo);
                    if (originalTransport != 1) {
                        field.setInt(urlInfo, 1);
                        LEGACY_TALK_TRANSPORTS.put(urlInfo, originalTransport);
                    }
                    return;
                }
            }
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to normalize legacy Talk transport", error);
        }
    }

    /**
     * ChMate 0.8.10.191 can hand its write form a legacy Talk read.cgi URL,
     * while its BBSUrlInfo parser only recognizes Talk's /boards/ route.
     * Convert only that Talk-specific thread URL before parsing the post target.
     */
    public static String normalizeLegacyTalkWriteUrl(String value) {
        if (value == null) return null;
        try {
            Uri uri = Uri.parse(value);
            String host = uri.getHost();
            String path = uri.getPath();
            if (host == null || path == null) return value;
            host = host.toLowerCase(java.util.Locale.ROOT);
            boolean isTalkHost = host.equals("talk.jp") || host.endsWith(".talk.jp")
                    || host.equals("classic.talk-platform.com")
                    || host.endsWith(".talk-platform.com");
            if (!isTalkHost) return value;
            java.util.regex.Matcher matcher = java.util.regex.Pattern
                    .compile("^/(?:bbs/)?test/read\\.cgi/([^/]+)/([0-9]{9,10})(?:/.*)?$")
                    .matcher(path);
            if (!matcher.matches()) return value;
            Uri.Builder builder = uri.buildUpon()
                    .scheme("https")
                    .encodedAuthority("talk.jp")
                    .encodedPath("/boards/" + matcher.group(1) + "/" + matcher.group(2));
            return builder.build().toString();
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to normalize legacy Talk write URL", error);
            return value;
        }
    }

    /** Restores the URL model's Talk type after the protected DAT load returns. */
    public static void restoreLegacyTalkTransport(Object urlInfo) {
        if (urlInfo == null) return;
        Integer originalTransport = LEGACY_TALK_TRANSPORTS.remove(urlInfo);
        if (originalTransport == null) return;
        try {
            for (java.lang.reflect.Field field : urlInfo.getClass().getDeclaredFields()) {
                if (field.getType() == int.class && (field.getName().equals("g")
                        || field.getName().equals("type") || field.getName().equals("kind"))) {
                    field.setAccessible(true);
                    field.setInt(urlInfo, originalTransport);
                    return;
                }
            }
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to restore legacy Talk transport", error);
        }
    }

    /**
     * Creates a socket on the currently usable cellular network. ChMate's
     * cellular-only client keeps one Network.SocketFactory, but Android 16 can
     * invalidate that Network while a post is being assembled. Resolve the
     * network again for every new socket and retry the current candidates before
     * falling back to ChMate's original factory.
     */
    public static Socket createCellularSocket(SocketFactory fallback, String host, int port)
            throws IOException {
        if (!isCellularNetworkRefreshEnabled()) return fallback.createSocket(host, port);
        return createRequestedCellularSocket(host, port, null, 0);
    }

    public static Socket createCellularSocket(
            SocketFactory fallback, String host, int port, InetAddress localAddress, int localPort)
            throws IOException {
        if (!isCellularNetworkRefreshEnabled()) {
            return fallback.createSocket(host, port, localAddress, localPort);
        }
        return createRequestedCellularSocket(host, port, localAddress, localPort);
    }

    public static Socket createCellularSocket(
            SocketFactory fallback, InetAddress address, int port) throws IOException {
        if (!isCellularNetworkRefreshEnabled()) return fallback.createSocket(address, port);
        return createRequestedCellularSocket(address, port, null, 0);
    }

    public static Socket createCellularSocket(
            SocketFactory fallback, InetAddress address, int port,
            InetAddress localAddress, int localPort) throws IOException {
        if (!isCellularNetworkRefreshEnabled()) {
            return fallback.createSocket(address, port, localAddress, localPort);
        }
        return createRequestedCellularSocket(address, port, localAddress, localPort);
    }

    private static Socket createRequestedCellularSocket(
            String host, int port, InetAddress localAddress, int localPort) throws IOException {
        IOException last = null;
        for (int attempt = 0; attempt < 2; attempt++) {
            CellularNetworkLease lease = requestCellularNetwork();
            if (lease == null) continue;
            try {
                Socket socket = localAddress == null
                        ? lease.network.getSocketFactory().createSocket(host, port)
                        : lease.network.getSocketFactory().createSocket(
                                host, port, localAddress, localPort);
                retainCellularNetworkLease(lease);
                Log.i(LOG_TAG, "Using requested cellular network " + lease.network
                        + " for post socket");
                return socket;
            } catch (IOException error) {
                last = error;
                lease.release();
                Log.w(LOG_TAG, "Requested cellular network socket failed on attempt "
                        + (attempt + 1), error);
            }
        }
        throw last != null ? last : new IOException("No cellular network available for post");
    }

    private static Socket createRequestedCellularSocket(
            InetAddress address, int port, InetAddress localAddress, int localPort)
            throws IOException {
        IOException last = null;
        for (int attempt = 0; attempt < 2; attempt++) {
            CellularNetworkLease lease = requestCellularNetwork();
            if (lease == null) continue;
            try {
                Socket socket = localAddress == null
                        ? lease.network.getSocketFactory().createSocket(address, port)
                        : lease.network.getSocketFactory().createSocket(
                                address, port, localAddress, localPort);
                retainCellularNetworkLease(lease);
                Log.i(LOG_TAG, "Using requested cellular network " + lease.network
                        + " for post socket");
                return socket;
            } catch (IOException error) {
                last = error;
                lease.release();
                Log.w(LOG_TAG, "Requested cellular network socket failed on attempt "
                        + (attempt + 1), error);
            }
        }
        throw last != null ? last : new IOException("No cellular network available for post");
    }

    private static CellularNetworkLease requestCellularNetwork() {
        Context context = applicationContext;
        if (context == null) return null;
        ConnectivityManager manager = null;
        CellularNetworkLease lease = null;
        try {
            manager = (ConnectivityManager)
                    context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (manager == null) return null;
            CountDownLatch ready = new CountDownLatch(1);
            Network[] result = new Network[1];
            ConnectivityManager.NetworkCallback callback = new ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(Network network) {
                    result[0] = network;
                    ready.countDown();
                }

            };
            NetworkRequest request = new NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
                    .build();
            manager.requestNetwork(request, callback);
            lease = new CellularNetworkLease(manager, callback);
            if (!ready.await(5L, TimeUnit.SECONDS) || result[0] == null) {
                lease.release();
                return null;
            }
            lease.network = result[0];
            return lease;
        } catch (Throwable error) {
            if (lease != null) lease.release();
            Log.w(LOG_TAG, "Unable to request a fresh cellular network", error);
            return null;
        }
    }

    private static void retainCellularNetworkLease(final CellularNetworkLease lease) {
        CELLULAR_NETWORK_LEASE_HANDLER.postDelayed(
                lease::release, CELLULAR_NETWORK_LEASE_MILLIS);
    }

    /** Whether the user enabled the fresh-cellular-network workaround. */
    public static boolean isCellularNetworkRefreshEnabled() {
        SharedPreferences preferences = preferencesOrNull();
        return preferences == null || preferences.getBoolean("refreshCellularNetwork", true);
    }

    public static boolean optimize191UpdateProgress() {
        SharedPreferences settings = preferencesOrNull();
        return settings == null || settings.getBoolean("optimize191UpdateProgress", true);
    }

    public static boolean suppressTabletThreadResumeReload() {
        SharedPreferences settings = preferencesOrNull();
        return settings == null || settings.getBoolean("suppressTabletThreadResumeReload", true);
    }

    public static boolean fast191UpdateConnect() {
        SharedPreferences settings = preferencesOrNull();
        return settings == null || settings.getBoolean("fast191UpdateConnect", true);
    }

    public static int update191TimeoutSeconds() {
        SharedPreferences settings = preferencesOrNull();
        int value = settings == null ? 60 : settings.getInt("update191TimeoutSeconds", 60);
        return value == 30 || value == 60 || value == 120 ? value : 0;
    }

    public static boolean fresh191UpdateConnection() {
        SharedPreferences settings = preferencesOrNull();
        return settings == null || settings.getBoolean(UpdateConnectionHeaders.KEY, true);
    }

    /**
     * Returns the maximum number of locally persisted NG entries for each
     * ChMate NG category. Zero means unlimited; the stock value is 300.
     */
    public static int getNgRegistrationLimit() {
        SharedPreferences preferences = preferencesOrNull();
        if (preferences == null) return DEFAULT_NG_REGISTRATION_LIMIT;
        int value = preferences.getInt(NG_REGISTRATION_LIMIT_KEY, DEFAULT_NG_REGISTRATION_LIMIT);
        return value <= 0 ? Integer.MAX_VALUE : Math.min(value, MAX_NG_REGISTRATION_LIMIT);
    }

    public static int getPostedThreadDisplayCount() {
        return PostedThreadCountValue.queryLimit(getPostedThreadDisplayCountSetting());
    }

    private static int getPostedThreadDisplayCountSetting() {
        SharedPreferences prefs = preferencesOrNull();
        int defaultValue = PostedThreadCountValue.DEFAULT;
        try { defaultValue = PostedThreadCountValue.defaultForVersion(chMateVersion()); }
        catch (PackageManager.NameNotFoundException | RuntimeException ignored) { }
        return PostedThreadCountValue.normalize(prefs == null ? defaultValue
                : prefs.getInt(POSTED_THREAD_DISPLAY_COUNT_KEY, defaultValue));
    }

    public static long getPostedThreadDisplayCountLong() {
        return getPostedThreadDisplayCount();
    }

    /** Legacy database wrappers do not forward the posted query-builder LIMIT. */
    public static java.util.List<?> limitPostedThreadRows(java.util.List<?> rows) {
        if (rows == null) return null;
        int limit = getPostedThreadDisplayCount();
        return rows.size() <= limit ? rows : new java.util.ArrayList<>(rows.subList(0, limit));
    }

    /** Unlike the display limit, zero deliberately keeps no sent-history entries. */
    public static int getPostHistoryRetentionCount() {
        Context context = applicationContext;
        if (context == null) return DEFAULT_CHMATE_POST_DATA_LIST_COUNT;
        int count = PreferenceManager.getDefaultSharedPreferences(context).getInt(
                CHMATE_POST_DATA_LIST_COUNT_KEY, DEFAULT_CHMATE_POST_DATA_LIST_COUNT);
        if (count == Integer.MAX_VALUE) return Integer.MAX_VALUE;
        return Math.max(0, Math.min(count, MAX_CHMATE_POST_DATA_LIST_COUNT));
    }

    private static final class CellularNetworkLease {
        private final ConnectivityManager manager;
        private final ConnectivityManager.NetworkCallback callback;
        private volatile Network network;
        private boolean released;

        private CellularNetworkLease(
                ConnectivityManager manager,
                ConnectivityManager.NetworkCallback callback) {
            this.manager = manager;
            this.callback = callback;
        }

        private synchronized void release() {
            if (released) return;
            released = true;
            try {
                manager.unregisterNetworkCallback(callback);
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * Repairs the write session left by older 191 patches once, without touching
     * the rest of ChMate's data.  The stock Talk flow stores a replacement
     * {@code x-write-key} before showing its confirmation dialog.  If that dialog
     * is cancelled, the matching one-shot extend token is discarded while the
     * replacement key remains in {@code talk.xml}.  Every later post then reuses
     * an impossible key/token pair until all app data is cleared.
     */
    public static void prepareLegacyTalkPostSession() {
        configureLegacyTalkConfirmationParser();
        Context context = applicationContext;
        if (context == null) return;
        SharedPreferences haiagaru = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        long installedAt = 1L;
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            if (info.lastUpdateTime > 0) installedAt = info.lastUpdateTime;
        } catch (Throwable ignored) {
            try {
                long modified = new File(context.getApplicationInfo().sourceDir).lastModified();
                if (modified > 0) installedAt = modified;
            } catch (Throwable ignoredAgain) {
            }
        }
        if (installedAt == haiagaru.getLong(LEGACY_TALK_SESSION_REPAIR_KEY, Long.MIN_VALUE)) return;
        clearLegacyTalkWriteSession(context);
        haiagaru.edit()
                .putLong(LEGACY_TALK_SESSION_REPAIR_KEY, installedAt)
                .remove("legacyTalkSessionRepairVersionV1")
                .remove("legacyTalkSessionRepairV1")
                .commit();
        Log.i(LOG_TAG, "Repaired legacy Talk write session after APK update");
    }

    /**
     * The 0.8.10.191 confirmation-form parser uses `.` without DOTALL for both
     * the input-tag matcher and attribute-value matcher. A MESSAGE value with
     * line breaks is therefore silently dropped, so the confirmation POST is
     * retried without its body and the server shows the cookie confirmation again.
     */
    private static void configureLegacyTalkConfirmationParser() {
        try {
            Class<?> parser = Class.forName("o.getCredentials");
            java.lang.reflect.Field[] fields = parser.getDeclaredFields();
            for (java.lang.reflect.Field field : fields) {
                if (field.getType() != java.util.regex.Pattern.class) continue;
                field.setAccessible(true);
                java.util.regex.Pattern current = (java.util.regex.Pattern) field.get(null);
                if (current == null || (current.flags() & java.util.regex.Pattern.DOTALL) != 0) continue;
                field.set(null, java.util.regex.Pattern.compile(
                        current.pattern(), current.flags() | java.util.regex.Pattern.DOTALL));
            }
            Log.i(LOG_TAG, "Enabled multiline parsing for legacy Talk confirmation forms");
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Could not enable multiline parsing for legacy Talk confirmation forms", error);
        }
    }

    /** Drops only 191's renewable Talk write credentials after confirmation is cancelled. */
    public static void resetLegacyTalkPostSession() {
        Context context = applicationContext;
        if (context == null) return;
        clearLegacyTalkWriteSession(context);
        Log.i(LOG_TAG, "Reset legacy Talk write session after cancelled confirmation");
    }

    private static void clearLegacyTalkWriteSession(Context context) {
        context.getSharedPreferences(LEGACY_TALK_PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .remove("talk_write_key")
                .remove("talk_created")
                .commit();
    }

    /**
     * ChMate 0.8.10.191 restores its Talk client into a dedicated in-memory DEX.
     * A certificate-derived comparison in that DEX deliberately divides by zero
     * when the APK is re-signed. Keep the generated request/authentication code,
     * but normalize only the two comparison values before it is invoked.
     */
    public static void normalizeLegacyTalkAuthIntegrity(Object authClient) {
        if (authClient == null) return;
        normalizeLegacyTalkAuthIntegrity(authClient.getClass().getClassLoader());
    }

    /** Invokes the 191 generated Talk authenticator and repairs its refreshed cache once. */
    public static Object invokeLegacyTalkAuthenticator(
            java.lang.reflect.Method method,
            Object target,
            Object[] arguments
    ) {
        if (method == null) throw new NullPointerException("method");
        // The generated Talk client can refresh its certificate-derived cache
        // after construction.  Repair it at the actual invocation boundary as
        // well, rather than relying solely on the constructor hook.
        normalizeLegacyTalkAuthIntegrity(method.getDeclaringClass().getClassLoader());
        try {
            return method.invoke(target, arguments);
        } catch (java.lang.reflect.InvocationTargetException error) {
            Throwable cause = error.getCause();
            // Depending on the generated DEX revision the failed integrity
            // comparison is expressed either as divide-by-zero or throw-null.
            if (!(cause instanceof ArithmeticException)
                    && !(cause instanceof NullPointerException)) {
                return Haiagaru.<RuntimeException, Object>throwUnchecked(cause);
            }
            // The generated client can replace its static certificate cache between
            // construction and this reflected call.  Repair that refreshed state and
            // retry only the authentication calculation once.
            normalizeLegacyTalkAuthIntegrity(method.getDeclaringClass().getClassLoader());
            try {
                return method.invoke(target, arguments);
            } catch (java.lang.reflect.InvocationTargetException retryError) {
                return Haiagaru.<RuntimeException, Object>throwUnchecked(retryError.getCause());
            } catch (Throwable retryError) {
                return Haiagaru.<RuntimeException, Object>throwUnchecked(retryError);
            }
        } catch (Throwable error) {
            return Haiagaru.<RuntimeException, Object>throwUnchecked(error);
        }
    }

    private static void normalizeLegacyTalkAuthIntegrity(ClassLoader loader) {
        try {
            Class<?> stateClass = Class.forName("o.fm", false, loader);
            Field stateField = stateClass.getDeclaredField("e");
            stateField.setAccessible(true);
            Object value = stateField.get(null);
            if (!(value instanceof Object[])) return;
            Object[] state = (Object[]) value;
            if (state.length < 2 || !(state[0] instanceof int[]) || !(state[1] instanceof int[])) {
                return;
            }
            int[] actual = (int[]) state[0];
            int[] expected = (int[]) state[1];
            if (actual.length == 0 || expected.length == 0) return;
            expected[0] = actual[0];

            // The generated method refreshes this state after roughly two seconds.
            // Every wrapped call renews the cache, but other generated paths may
            // reuse it after a day has passed. Avoid that arbitrary expiration for
            // the lifetime of this process. Half of Long.MAX_VALUE leaves room for
            // timestamp arithmetic in the generated method.
            Field timestampField = stateClass.getDeclaredField("c");
            timestampField.setAccessible(true);
            timestampField.setLong(null, Long.MAX_VALUE / 2);
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to normalize legacy Talk authentication state", error);
        }
    }

    /**
     * Runs ChMate 226's dynamically restored Talk posting method after repairing
     * only its certificate-derived comparison cache. The generated class throws
     * null when the two cached integers differ, which surfaces as an unexplained
     * NullPointerException after the APK has been re-signed.
     */
    public static Object invokePreIoTalkPoster(
            java.lang.reflect.Method method,
            Object target,
            Object[] arguments
    ) {
        if (method == null) throw new NullPointerException("method");
        normalizeGeneratedIntegrityState(target, "o.head", "e", "d");
        try {
            return method.invoke(target, arguments);
        } catch (java.lang.reflect.InvocationTargetException error) {
            return Haiagaru.<RuntimeException, Object>throwUnchecked(error.getCause());
        } catch (Throwable error) {
            return Haiagaru.<RuntimeException, Object>throwUnchecked(error);
        }
    }

    /**
     * Invokes 226's generated Talk session/key builder after repairing the same
     * certificate-derived state used by its private string encoder.  This call
     * runs before the posting method, so repairing only invokePreIoTalkPoster is
     * too late: the encoder otherwise deliberately throws a bare NPE.
     */
    public static Object invokePreIoTalkAuthenticator(
            java.lang.reflect.Method method,
            Object target,
            Object[] arguments
    ) {
        if (method == null) throw new NullPointerException("method");
        normalizeGeneratedIntegrityState(target, "o.head", "e", "d");
        try {
            return method.invoke(target, arguments);
        } catch (java.lang.reflect.InvocationTargetException error) {
            Throwable cause = error.getCause();
            if (!isGeneratedIntegrityFailure(cause)) {
                return Haiagaru.<RuntimeException, Object>throwUnchecked(cause);
            }
            normalizeGeneratedIntegrityState(target, "o.head", "e", "d");
            try {
                return method.invoke(target, arguments);
            } catch (java.lang.reflect.InvocationTargetException retryError) {
                return Haiagaru.<RuntimeException, Object>throwUnchecked(retryError.getCause());
            } catch (Throwable retryError) {
                return Haiagaru.<RuntimeException, Object>throwUnchecked(retryError);
            }
        } catch (Throwable error) {
            return Haiagaru.<RuntimeException, Object>throwUnchecked(error);
        }
    }

    /** Compatibility wrapper for 0.8.10.241's generated Talk authenticator. */
    public static Object invokeIoTalkPoster(
            java.lang.reflect.Method method,
            Object target,
            Object[] arguments
    ) {
        if (method == null) throw new NullPointerException("method");
        if ("o.setTimeUpdate".equals(method.getDeclaringClass().getName())
                && "e".equals(method.getName())
                && arguments != null && arguments.length == 5) {
            try {
                applyIoTalkPostHeaders(arguments);
                return null;
            } catch (Throwable error) {
                return Haiagaru.<RuntimeException, Object>throwUnchecked(error);
            }
        }
        normalizeIoTalkIntegrity(method.getDeclaringClass(), target);
        try {
            return method.invoke(target, arguments);
        } catch (java.lang.reflect.InvocationTargetException error) {
            Throwable cause = error.getCause();
            if (!isGeneratedIntegrityFailure(cause)) {
                return Haiagaru.<RuntimeException, Object>throwUnchecked(cause);
            }
            normalizeIoTalkIntegrity(method.getDeclaringClass(), target);
            try {
                return method.invoke(target, arguments);
            } catch (java.lang.reflect.InvocationTargetException retryError) {
                return Haiagaru.<RuntimeException, Object>throwUnchecked(retryError.getCause());
            } catch (Throwable retryError) {
                return Haiagaru.<RuntimeException, Object>throwUnchecked(retryError);
            }
        } catch (Throwable error) {
            return Haiagaru.<RuntimeException, Object>throwUnchecked(error);
        }
    }

    /**
     * Recreates 0.8.10.241's Talk authentication request without entering the
     * generated digest routine.  That routine derives the correct HMAC but can
     * throw a numeric integrity exception before returning it after an update.
     */
    public static Object invokeIoTalkAuth(
            java.lang.reflect.Method method,
            Object target,
            Object[] arguments
    ) {
        if (method == null) throw new NullPointerException("method");
        if ("o.setTimeUpdate".equals(method.getDeclaringClass().getName())
                && "b".equals(method.getName())
                && arguments != null && arguments.length == 4
                && arguments[1] instanceof String
                && arguments[2] instanceof String
                && arguments[3] instanceof Number) {
            try {
                return requestIoTalkAuth(
                        (String) arguments[1],
                        (String) arguments[2],
                        ((Number) arguments[3]).longValue());
            } catch (Throwable error) {
                return Haiagaru.<RuntimeException, Object>throwUnchecked(error);
            }
        }
        return invokeIoTalkPoster(method, target, arguments);
    }

    private static String requestIoTalkAuth(String id, String password, long suppliedTime)
            throws Exception {
        // ChMate 241 passes epoch seconds here.  Do not convert the value a
        // second time: using milliseconds-to-seconds conversion again changes
        // the HMAC input and makes Talk reject the write token.
        long authTime = suppliedTime;
        String appKey = "KkaD9iXqKv9lp2luO9SuaTL8lmvRPj";
        String digestInput = id + password + appKey + authTime;

        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(
                "eaGheElQLJ6QJNOKHLxWL15GvgLkVn".getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"));
        byte[] digest = mac.doFinal(digestInput.getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder(digest.length * 2);
        for (byte item : digest) hex.append(String.format(Locale.ROOT, "%02x", item & 0xff));

        String form = "ID=" + java.net.URLEncoder.encode(id, "UTF-8")
                + "&PW=" + java.net.URLEncoder.encode(password, "UTF-8")
                + "&KY=" + java.net.URLEncoder.encode(appKey, "UTF-8")
                + "&CT=" + authTime
                + "&HB=" + hex;
        byte[] body = form.getBytes(StandardCharsets.UTF_8);
        java.net.HttpURLConnection connection = (java.net.HttpURLConnection)
                new java.net.URL("https://api.talk-platform.com/v1/auth/").openConnection();
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(15000);
        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setRequestProperty(
                "Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
        connection.setFixedLengthStreamingMode(body.length);
        try {
            java.io.OutputStream output = connection.getOutputStream();
            output.write(body);
            output.close();
            int status = connection.getResponseCode();
            java.io.InputStream input = status >= 400
                    ? connection.getErrorStream() : connection.getInputStream();
            String response = readUtf8Response(input);
            String firstLine = response == null ? "" : response.split("[\\r\\n]", 2)[0];
            if (status < 200 || status >= 300 || firstLine.length() <= 26) {
                throw new java.io.IOException(
                        "Talk authentication failed (HTTP " + status + "): " + firstLine);
            }
            return firstLine.substring(26);
        } finally {
            connection.disconnect();
        }
    }

    private static String readUtf8Response(java.io.InputStream input) throws java.io.IOException {
        if (input == null) return "";
        java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int count;
        try {
            while ((count = input.read(buffer)) >= 0) output.write(buffer, 0, count);
        } finally {
            input.close();
        }
        return new String(output.toByteArray(), StandardCharsets.UTF_8);
    }

    /** Recreates 241's two Talk headers without entering its re-signing trap. */
    private static void applyIoTalkPostHeaders(Object[] arguments) throws Exception {
        Object requestBuilder = arguments[0];
        String writeSourceKey = String.valueOf(arguments[1]);
        String writeKey = String.valueOf(arguments[3]);
        Object parameters = arguments[4];

        java.util.HashMap<String, String> values = new java.util.HashMap<>();
        if (parameters instanceof Iterable) {
            for (Object entry : (Iterable<?>) parameters) {
                if (entry == null) continue;
                Field nameField = entry.getClass().getDeclaredField("c");
                Field valueField = entry.getClass().getDeclaredField("a");
                nameField.setAccessible(true);
                valueField.setAccessible(true);
                Object name = nameField.get(entry);
                Object value = valueField.get(entry);
                if (name != null) values.put(String.valueOf(name), value == null ? "" : String.valueOf(value));
            }
        }
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000L);
        String payload = valueOrEmpty(values, "bbs") + "<>"
                + valueOrEmpty(values, "key") + "<>"
                + valueOrEmpty(values, "mail") + "<>"
                + valueOrEmpty(values, "MESSAGE") + "<>"
                + timestamp + "<>"
                + writeSourceKey + "<>";

        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(
                "eaGheElQLJ6QJNOKHLxWL15GvgLkVn".getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"));
        byte[] digest = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder(digest.length * 2);
        for (byte item : digest) hex.append(String.format(Locale.ROOT, "%02x", item & 0xff));

        Object headerBuilder = null;
        for (Field field : requestBuilder.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            Object value = field.get(requestBuilder);
            if (value != null && value.getClass().getName().contains("Headers$ComponentActivity")) {
                headerBuilder = value;
                break;
            }
        }
        if (headerBuilder == null) throw new IllegalStateException("Talk header builder was not found");
        Method addHeader = null;
        for (Method candidate : headerBuilder.getClass().getDeclaredMethods()) {
            if ("c".equals(candidate.getName())
                    && candidate.getParameterTypes().length == 2
                    && candidate.getParameterTypes()[0] == String.class
                    && candidate.getParameterTypes()[1] == String.class) {
                addHeader = candidate;
                break;
            }
        }
        if (addHeader == null) throw new IllegalStateException("Talk header method was not found");
        addHeader.setAccessible(true);
        addHeader.invoke(headerBuilder, "X-Write-Token", hex.toString());
        addHeader.invoke(headerBuilder, "X-Write-Key", writeKey);

        Method setParameter = parameters.getClass().getDeclaredMethod(
                "a", String.class, String.class);
        setParameter.setAccessible(true);
        setParameter.invoke(parameters, "time", timestamp);
        setParameter.invoke(parameters, "appkey", "KkaD9iXqKv9lp2luO9SuaTL8lmvRPj");
        setParameter.invoke(parameters, "sid", writeSourceKey);
    }

    private static String valueOrEmpty(java.util.Map<String, String> values, String key) {
        String value = values.get(key);
        return value == null ? "" : value;
    }

    private static boolean isGeneratedIntegrityFailure(Throwable error) {
        if (error instanceof ArithmeticException || error instanceof NullPointerException) return true;
        if (!(error instanceof RuntimeException)) return false;
        String message = error.getMessage();
        return message != null && message.matches("-?\\d+");
    }

    private static void normalizeIoTalkIntegrity(Class<?> generatedClass, Object target) {
        normalizeIntegrityFields(generatedClass, null);
        if (target != null) normalizeIntegrityFields(target.getClass(), target);
        ClassLoader loader = generatedClass == null ? null : generatedClass.getClassLoader();
        normalizeIoTalkStateClass(loader, "o._JvmPlatformKt");
        normalizeIoTalkStateClass(loader, "o.canonicalizeInternal");
    }

    private static void normalizeIoTalkStateClass(ClassLoader loader, String className) {
        if (loader == null) return;
        try {
            Class<?> stateClass = Class.forName(className, false, loader);
            for (Field field : stateClass.getDeclaredFields()) {
                if (!java.lang.reflect.Modifier.isStatic(field.getModifiers())
                        || field.getType() != Object[].class) continue;
                field.setAccessible(true);
                Object value = field.get(null);
                if (!(value instanceof Object[])) continue;
                Object[] state = (Object[]) value;
                if (state.length < 2 || !(state[0] instanceof int[])
                        || !(state[1] instanceof int[])) continue;
                int[] actual = (int[]) state[0];
                int[] expected = (int[]) state[1];
                if (actual.length != 0 && expected.length != 0) {
                    expected[0] = actual[0];
                }
            }
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to normalize ChMate 241 Talk state " + className, error);
        }
    }

    private static void normalizeIntegrityFields(Class<?> type, Object owner) {
        if (type == null) return;
        try {
            for (Field field : type.getDeclaredFields()) {
                boolean isStatic = java.lang.reflect.Modifier.isStatic(field.getModifiers());
                if (!isStatic && owner == null) continue;
                field.setAccessible(true);
                Object receiver = isStatic ? null : owner;
                if (field.getType() == long.class && isStatic) {
                    field.setLong(null, System.currentTimeMillis() + 86_400_000L);
                    continue;
                }
                Object value = field.get(receiver);
                if (!(value instanceof Object[])) continue;
                Object[] state = (Object[]) value;
                int[][] integers = new int[3][];
                int count = 0;
                for (Object item : state) {
                    if (item instanceof int[] && ((int[]) item).length != 0 && count < integers.length) {
                        integers[count++] = (int[]) item;
                    }
                }
                if (count >= 2) integers[1][0] = integers[0][0];
                if (count >= 3) integers[2][0] = -1531869433;
            }
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to normalize ChMate 241 Talk integrity state", error);
        }
    }

    private static void normalizeGeneratedIntegrityState(
            Object owner,
            String className,
            String stateFieldName,
            String timestampFieldName
    ) {
        if (owner == null) return;
        try {
            ClassLoader loader = owner.getClass().getClassLoader();
            Class<?> stateClass = Class.forName(className, false, loader);
            Field stateField = stateClass.getDeclaredField(stateFieldName);
            stateField.setAccessible(true);
            Object value = stateField.get(null);
            if (!(value instanceof Object[])) return;
            Object[] state = (Object[]) value;
            if (state.length < 2 || !(state[0] instanceof int[]) || !(state[1] instanceof int[])) {
                return;
            }
            int[] first = (int[]) state[0];
            int[] second = (int[]) state[1];
            if (first.length == 0 || second.length == 0) return;
            second[0] = first[0];

            Field timestampField = stateClass.getDeclaredField(timestampFieldName);
            timestampField.setAccessible(true);
            timestampField.setLong(null, System.currentTimeMillis() + 86_400_000L);
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to normalize generated Talk integrity state", error);
        }
    }

    @SuppressWarnings("unchecked")
    private static <E extends Throwable, T> T throwUnchecked(Throwable error) throws E {
        throw (E) error;
    }

    public static void rewriteLegacyThreadIntent(Activity activity) {
        if (activity == null) return;
        Intent intent = activity.getIntent();
        if (intent == null || intent.getData() == null) return;
        String original = intent.getData().toString();
        boolean talkThread = ArchivedThreadImporter.isTalkThreadUrl(original);
        boolean vipThread = ArchiveRouteVariables.isVipThread(original);
        boolean archiveRetry = intent.getBooleanExtra("haiagaru.archive.retry", false);
        if (talkThread) {
            try {
                String version = activity.getPackageManager()
                        .getPackageInfo(activity.getPackageName(), 0).versionName;
                if ("0.8.10.243 dev".equals(version)) {
                    // 243 refreshes the first render after its native download.
                    // 242 does not, so let the importer populate the DAT before launch.
                    return;
                }
            } catch (android.content.pm.PackageManager.NameNotFoundException ignored) {
            }
        }
        boolean edgeArchive = EdgeArchiveLocalSearch.consumeArchiveResult(original);
        if (!talkThread && !vipThread && !isChtoioEnabled() && !edgeArchive && !archiveRetry) return;
        String rewritten = talkThread || vipThread ? original : rewriteLegacyThreadUrl(original);
        if (archiveRetry) {
            // The retry marker is valid only for the Activity opened immediately
            // after publishing a DAT. Do not let ChMate copy it into later intents.
            intent.removeExtra("haiagaru.archive.retry");
        }
        boolean shouldImport = edgeArchive || talkThread
                || (isAutomaticDatEnabled(activity) && (vipThread || isLegacyServerThreadUrl(original)));
        if (!archiveRetry && shouldImport
                && ArchivedThreadImporter.importIfNeeded(activity, original, rewritten)) {
            Log.i(LOG_TAG, "Handling thread through the local DAT cache: " + original);
            // ChMate would otherwise continue its regular network load while
            // the importer is fetching the same .io DAT. The importer opens a
            // retry Activity after publishing the local cache.
            if (talkThread) {
                // Import can finish this first instance before ChMate initializes
                // its result for the caller's forward history. Match its native
                // result (including fwRequestCode/fwFragmentTag and any nested
                // forwardIntent) even when onCreate returns early.
                activity.setResult(Activity.RESULT_CANCELED, new Intent(intent));
            }
            activity.finish();
            return;
        }
        if (!original.equals(rewritten)) {
            intent.setData(Uri.parse(rewritten));
            Log.i(LOG_TAG, "Using browser-compatible fallback URL " + rewritten);
        }
    }

    /**
     * Applies the legacy-thread recovery path to the in-place tablet navigation
     * bundle. TabletHomeActivity opens threads without creating ResListActivity,
     * so its bundle would otherwise retain the obsolete server URL and bypass the
     * archived-DAT importer entirely.
     *
     * @return true when an asynchronous DAT import owns this navigation request
     */
    public static boolean rewriteLegacyTabletThreadBundle(Activity activity, Bundle bundle) {
        if (activity == null || bundle == null) return false;
        String original = bundle.getString("_data");
        if (original == null || original.isEmpty()) return false;

        boolean talkThread = ArchivedThreadImporter.isTalkThreadUrl(original);
        boolean vipThread = ArchiveRouteVariables.isVipThread(original);
        boolean archiveRetry = bundle.getBoolean("haiagaru.archive.retry", false);
        boolean edgeArchive = EdgeArchiveLocalSearch.consumeArchiveResult(original);
        if (!talkThread && !vipThread && !isChtoioEnabled() && !edgeArchive && !archiveRetry) return false;
        String rewritten = talkThread || vipThread ? original : rewriteLegacyThreadUrl(original);
        boolean shouldImport = edgeArchive || talkThread
                || (isAutomaticDatEnabled(activity) && (vipThread || isLegacyServerThreadUrl(original)));
        if (!archiveRetry && shouldImport
                && ArchivedThreadImporter.importIfNeeded(activity, original, rewritten)) {
            Log.i(LOG_TAG, "Handling tablet thread through the local DAT cache: " + original);
            return true;
        }
        if (!original.equals(rewritten)) {
            bundle.putString("_data", rewritten);
            Log.i(LOG_TAG, "Using tablet fallback URL " + rewritten);
        }
        return false;
    }

    private static boolean isLegacyServerThreadUrl(String value) {
        try {
            Uri uri = Uri.parse(value);
            String host = uri.getHost();
            String path = uri.getPath();
            if (host == null || path == null) return false;
            java.util.regex.Matcher matcher = LEGACY_THREAD_READ_PATH.matcher(path);
            if (!matcher.matches()) matcher = LEGACY_THREAD_DAT_PATH.matcher(path);
            return matcher.matches()
                    && ArchiveThreadLinks.requiresLegacyServerRecovery(host);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String rewriteLegacyThreadUrl(String original) {
        if (original == null || original.isEmpty() || !isChtoioEnabled()) return original;
        String normalized = rewrite5chUrl(original);
        try {
            Uri uri = Uri.parse(normalized);
            String host = uri.getHost();
            String path = uri.getPath();
            if (host == null || path == null) return normalized;
            java.util.regex.Matcher matcher = LEGACY_THREAD_READ_PATH.matcher(path);
            if (!matcher.matches()) {
                matcher = LEGACY_THREAD_DAT_PATH.matcher(path);
            }
            if (!matcher.matches()) return normalized;

            String normalizedHost = host.toLowerCase(Locale.ROOT);
            if (!ArchiveThreadLinks.requiresLegacyServerRecovery(normalizedHost)) {
                return normalized;
            }

            String responseSuffix = matcher.groupCount() >= 3
                    ? matcher.group(3) : null;
            StringBuilder rewrittenUrl = new StringBuilder()
                    .append("https://itest.5ch.io/test/read.cgi/")
                    .append(matcher.group(1)).append('/').append(matcher.group(2));
            if (responseSuffix != null && !responseSuffix.isEmpty()) {
                rewrittenUrl.append(responseSuffix);
            } else {
                rewrittenUrl.append('/');
            }
            if (uri.getEncodedQuery() != null) {
                rewrittenUrl.append('?').append(uri.getEncodedQuery());
            }
            if (uri.getEncodedFragment() != null) {
                rewrittenUrl.append('#').append(uri.getEncodedFragment());
            }
            return rewrittenUrl.toString();
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to rewrite legacy thread URL", error);
            return normalized;
        }
    }

    public static String normalizeBeIconUrl(String original) {
        if (original == null) return null;
        return original
                .replace("://img.2ch.net/", "://img.5ch.net/")
                .replace("://img.5ch.net/ico/_be_", "://img.5ch.io/premium/")
                .replace("://img.5ch.net/ico/_be", "://img.5ch.io/premium/")
                .replace("://img.5ch.net/", "://img.5ch.io/");
    }

    /** Normalize only the retired BE token before ChMate builds its text and attachment models. */
    public static String normalizeLegacyBeBody(String original) {
        if (original == null || !LEGACY_BE_ANY_URL.matcher(original).find()) {
            return original;
        }
        // The pre-io DAT format appears as sssp://, https://, or a control
        // character prefix. Normalize the host in all forms before the 226
        // response model builds its attachment projection.
        String normalized = original
                .replace("img.2ch.net/", "img.5ch.io/")
                .replace("img.5ch.net/", "img.5ch.io/")
                .replace("img.5ch.NET/", "img.5ch.io/");
        // 226 builds both the response model and the attachment projection
        // from this field. Deduplicate here as well as in the renderer so a
        // legacy row cannot produce one inline icon plus a second attachment.
        return deduplicateBeIcons(normalized);
    }

    public static String prepareLegacyBeParsing(String original) {
        if (original == null) return null;
        // Text length does not identify a second render pass. Only the overload
        // with a render buffer can establish that an icon was already emitted.
        // The 191 parser only routes sssp://img.5ch.net/ico/... through its
        // inline icon renderer. Normalize every public spelling, including
        // ordinary https://, protocol-relative, and control-character encoded
        // /ico/ URLs. This matters when
        // the optional thread-date renderer inserts text before the URL: leaving
        // the image as a normal link makes the span offsets and attachment pass
        // disagree, which produces duplicate icons or a broken link.
        String prepared = LEGACY_PREMIUM_BE_URL.matcher(original)
                .replaceAll("sssp://img.5ch.net/ico/_be$1");
        prepared = LEGACY_BE_ICO_URL.matcher(prepared)
                .replaceAll("sssp://img.5ch.net/ico/$1");
        return deduplicateBeIcons(prepared);
    }

    /** Keep one inline icon per BE filename even when the legacy parser visits a row twice. */
    private static String deduplicateBeIcons(String text) {
        Matcher matcher = LEGACY_BE_ANY_URL.matcher(text);
        java.util.HashSet<String> seen = new java.util.HashSet<>();
        StringBuffer output = null;
        while (matcher.find()) {
            String key = matcher.group(1).toLowerCase(Locale.ROOT);
            if (key.startsWith("_be_")) key = key.substring(4);
            else if (key.startsWith("_be")) key = key.substring(3);
            if (seen.add(key)) continue;
            if (output == null) output = new StringBuffer(text.length());
            matcher.appendReplacement(output, "");
        }
        if (output == null) return text;
        matcher.appendTail(output);
        return output.toString();
    }

    /** Avoid drawing the same legacy BE icon twice when the row already owns its span. */
    public static String prepareLegacyBeParsing(Object renderBuffer, String original) {
        if (original == null || renderBuffer == null
                || (!LEGACY_PREMIUM_BE_URL.matcher(original).find()
                && !LEGACY_BE_ICO_URL.matcher(original).find())) {
            return prepareLegacyBeParsing(original);
        }
        String prepared = original;
        for (Pattern tokenPattern : new Pattern[]{LEGACY_PREMIUM_BE_URL, LEGACY_BE_ICO_URL}) {
            Matcher matcher = tokenPattern.matcher(prepared);
            StringBuffer unique = null;
            while (matcher.find()) {
                if (!hasMatchingBeIconSpan(renderBuffer, matcher.group(1))) continue;
                if (unique == null) unique = new StringBuffer(prepared.length());
                matcher.appendReplacement(unique, "");
            }
            if (unique != null) {
                matcher.appendTail(unique);
                prepared = unique.toString();
            }
        }
        return prepareLegacyBeParsing(prepared);
    }

    private static boolean hasMatchingBeIconSpan(Object renderBuffer, String fileName) {
        String bufferClass = renderBuffer.getClass().getName();
        String listField;
        String spanField;
        String iconClass;
        String urlField;
        if ("o.o8".equals(bufferClass)) {
            listField = "b";
            spanField = "d";
            iconClass = "o.oa";
            urlField = "e";
        } else if ("o.getFlexLinesInternal".equals(bufferClass)) {
            listField = "a";
            spanField = "a";
            iconClass = "o.getFlexDirection";
            urlField = "b";
        } else {
            return false;
        }
        try {
            Field recordsField = renderBuffer.getClass().getDeclaredField(listField);
            recordsField.setAccessible(true);
            Object records = recordsField.get(renderBuffer);
            if (!(records instanceof List<?>)) return false;
            String target = fileName.toLowerCase(Locale.ROOT);
            for (Object record : (List<?>) records) {
                if (record == null) continue;
                Field drawableField = record.getClass().getDeclaredField(spanField);
                drawableField.setAccessible(true);
                Object drawable = drawableField.get(record);
                if (drawable == null || !iconClass.equals(drawable.getClass().getName())) continue;
                Field iconUrlField = drawable.getClass().getDeclaredField(urlField);
                iconUrlField.setAccessible(true);
                Object value = iconUrlField.get(drawable);
                if (!(value instanceof String)) continue;
                String url = ((String) value).toLowerCase(Locale.ROOT);
                if (url.endsWith("/premium/" + target)
                        || url.endsWith("/ico/" + target)
                        || url.endsWith("/ico/_be" + target)
                        || url.endsWith("/ico/_be_" + target)) return true;
            }
        } catch (ReflectiveOperationException | SecurityException ignored) {
            return false;
        }
        return false;
    }

    public static String stripLegacyBeAttachmentTokens(String original) {
        if (original == null || original.isEmpty()) return original;
        return LEGACY_BE_ATTACHMENT_TOKEN.matcher(original).replaceAll("");
    }

    public static boolean classifyLegacyBeIcon(
            String text,
            int[] linkInfo,
            boolean found
    ) {
        if (!found || text == null || linkInfo == null || linkInfo.length < 6) return found;

        int start = Math.max(0, Math.min(linkInfo[0], linkInfo[1]));
        int end = Math.min(text.length(), linkInfo[2]);
        if (start >= end) return found;

        String candidate = text.substring(start, end).toLowerCase(Locale.ROOT);
        if (isBeIconUrl(candidate)) {
            linkInfo[3] = 0;
            linkInfo[5] = 4;
        }
        return found;
    }

    /**
     * The pre-io renderer calculates an image span from the expanded sssp URL,
     * but its displayed text still contains the shorter DAT token. A span that
     * reaches the following newline is drawn on both lines as two BE icons.
     */
    public static int correctLegacyBeSpanEnd(
            CharSequence text, Object span, int start, int end
    ) {
        if (text == null || span == null || start < 0 || start >= text.length()) return end;
        int candidate = Math.min(end, text.length());
        int newline = -1;
        for (int i = start; i < candidate; i++) {
            if (text.charAt(i) == '\n') {
                newline = i;
                break;
            }
        }
        if (newline < 0 && end <= text.length()) return end;

        String className = span.getClass().getName();
        String urlField;
        if ("o.oa".equals(className)) urlField = "e";
        else if ("o.getFlexDirection".equals(className)) urlField = "b";
        else return end;
        try {
            Field field = span.getClass().getDeclaredField(urlField);
            field.setAccessible(true);
            Object value = field.get(span);
            if (!(value instanceof String)) return end;
            String url = ((String) value).toLowerCase(Locale.ROOT);
            if (!LEGACY_BE_ANY_URL.matcher(url).find()) return end;
            int corrected = newline >= 0 ? newline : candidate;
            return corrected > start ? corrected : end;
        } catch (ReflectiveOperationException | SecurityException ignored) {
            return end;
        }
    }

    /**
     * Reconciles the legacy parser's URL offsets with the final rendered text.
     * ChMate 191 can remove one display character before link parsing completes,
     * leaving every later URL span shifted right and dropping a URL at end-of-text.
     */
    public static long alignLegacyLinkRange(
            CharSequence renderedText,
            String url,
            int originalStart,
            int originalEnd
    ) {
        String subdomainUrl = findSubdomainUrlForBareHost(renderedText, url, originalStart);
        if (subdomainUrl != null) {
            int urlStart = renderedText.toString().indexOf(subdomainUrl);
            if (urlStart >= 0) {
                int urlEnd = urlStart + subdomainUrl.length();
                return ((long) urlEnd << 32) | (urlStart & 0xffffffffL);
            }
        }
        int start = originalStart;
        int end = originalEnd;
        if (renderedText != null && url != null && !url.isEmpty()) {
            String text = renderedText.toString();
            // The target URL includes a scheme even for a bare domain or ttp
            // display token. Its length therefore is not the span length.
            String[] displays = (url.startsWith("http://") || url.startsWith("https://"))
                    ? new String[]{url, url.substring(1), url.substring(url.indexOf("://") + 3)}
                    : new String[]{url};
            int closest = -1, closestLength = 0;
            long closestDistance = Long.MAX_VALUE;
            for (String display : displays) {
                int candidate = text.indexOf(display);
                while (candidate >= 0) {
                    // Do not mistake a domain inside another URL (or ttp inside
                    // http) for a standalone display token.
                    char previous = candidate > 0 ? text.charAt(candidate - 1) : ' ';
                    boolean boundary = display.equals(url)
                            || !(Character.isLetterOrDigit(previous)
                            || previous == '/' || previous == ':' || previous == '.'
                            || previous == '_' || previous == '-');
                    if (boundary) {
                        if (candidate == start && end == start + display.length()) {
                            return ((long) end << 32) | (start & 0xffffffffL);
                        }
                        long distance = Math.abs((long) candidate - start);
                        if (distance < closestDistance) {
                            closest = candidate;
                            closestLength = display.length();
                            closestDistance = distance;
                        }
                    }
                    candidate = text.indexOf(display, candidate + 1);
                }
            }
            // BE token removal can shift every later link by more than eight
            // characters; repeated URLs also need the nearest final-text match.
            if (closest >= 0) {
                start = closest;
                end = closest + closestLength;
            }
        }
        return ((long) end << 32) | (start & 0xffffffffL);
    }

    /**
     * Repairs legacy parser entries where a bare domain in prose steals the
     * link metadata for a full URL on the following line. The normal range
     * aligner intentionally accepts a unique bare-domain match; in this case
     * that match can be the prose suffix (for example, "391(c)2ch.net") while
     * the intended link is "http://hello.2ch.net/...". Prefer that unique
     * subdomain URL and update the ClickableSpan target together with its range.
     */
    public static long alignLegacyLinkRange(
            CharSequence renderedText,
            Object linkSpan,
            String url,
            int originalStart,
            int originalEnd
    ) {
        String correctedUrl = findSubdomainUrlForBareHost(renderedText, url, originalStart);
        if (correctedUrl == null) {
            return alignLegacyLinkRange(renderedText, url, originalStart, originalEnd);
        }

        updateLegacyLinkTarget(linkSpan, url, correctedUrl);
        String text = renderedText.toString();
        int start = text.indexOf(correctedUrl);
        if (start < 0) {
            return alignLegacyLinkRange(renderedText, url, originalStart, originalEnd);
        }
        int end = start + correctedUrl.length();
        return ((long) end << 32) | (start & 0xffffffffL);
    }

    private static String findSubdomainUrlForBareHost(
            CharSequence renderedText,
            String url,
            int originalStart
    ) {
        if (renderedText == null || url == null || originalStart < 0) return null;
        Matcher target = LEGACY_LINK_HOST_ONLY.matcher(url);
        if (!target.matches()) return null;
        String targetHost = target.group(1).toLowerCase(Locale.ROOT);
        if (targetHost.indexOf('.') < 0) return null;

        String text = renderedText.toString();
        Matcher urls = LEGACY_ABSOLUTE_URL.matcher(text);
        String candidate = null;
        int candidateStart = -1;
        while (urls.find()) {
            String host = urls.group(1).toLowerCase(Locale.ROOT);
            if (!host.endsWith("." + targetHost) || host.equals(targetHost)) continue;
            int start = urls.start();
            String value = urls.group();
            while (!value.isEmpty() && ".,;:!?)]".indexOf(value.charAt(value.length() - 1)) >= 0) {
                value = value.substring(0, value.length() - 1);
            }
            if (value.isEmpty()) continue;
            // Scope candidates to the copyright/title line immediately above
            // them. Other links in the response often share the same domain.
            int previousEnd = text.lastIndexOf('\n', start - 1);
            if (previousEnd < 0) continue;
            int previousStart = text.lastIndexOf('\n', previousEnd - 1) + 1;
            int suffixStart = text.indexOf(targetHost, previousStart);
            if (suffixStart <= previousStart || suffixStart >= previousEnd
                    || text.charAt(suffixStart - 1) != ')') continue;
            boolean adjacent = true;
            for (int index = suffixStart + targetHost.length(); index < start; index++) {
                if (!Character.isWhitespace(text.charAt(index))) {
                    adjacent = false;
                    break;
                }
            }
            if (!adjacent) continue;
            if (candidate != null) return null;
            candidate = value;
            candidateStart = start;
        }
        if (candidate == null) return null;

        // Only correct a stale range that points at the bare target domain in
        // prose. Other nearby links should retain ChMate's own interpretation.
        // The offsets still refer to the text before BE token removal. They
        // can point beyond this prose domain or even beyond the following URL.
        // Locate the domain on the line immediately preceding the actual URL.
        int precedingLineEnd = text.lastIndexOf('\n', candidateStart - 1);
        if (precedingLineEnd < 0) return null;
        int precedingLineStart = text.lastIndexOf('\n', precedingLineEnd - 1) + 1;
        int domainStart = text.indexOf(targetHost, precedingLineStart);
        if (domainStart < 0 || domainStart >= precedingLineEnd) return null;
        // Restrict this target repair to copyright/title suffixes. A genuine
        // standalone bare-host link must retain its own destination.
        if (domainStart == 0 || text.charAt(domainStart - 1) != ')') return null;
        int lineEnd = text.indexOf('\n', domainStart + targetHost.length());
        if (lineEnd < 0) return null;
        for (int index = domainStart + targetHost.length(); index < lineEnd; index++) {
            if (!Character.isWhitespace(text.charAt(index))) return null;
        }
        int nextLineStart = lineEnd + 1;
        while (nextLineStart < text.length()
                && Character.isWhitespace(text.charAt(nextLineStart))
                && text.charAt(nextLineStart) != '\n') {
            nextLineStart++;
        }
        if (candidateStart != nextLineStart) return null;
        return candidate;
    }

    private static void updateLegacyLinkTarget(Object linkSpan, String oldUrl, String newUrl) {
        if (linkSpan == null || oldUrl == null || oldUrl.equals(newUrl)) return;
        for (Field field : linkSpan.getClass().getDeclaredFields()) {
            if (field.getType() != String.class) continue;
            try {
                field.setAccessible(true);
                if (oldUrl.equals(field.get(linkSpan))) {
                    field.set(linkSpan, newUrl);
                    return;
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // The corrected display range is still preferable if a target
                // version makes its URL field immutable to reflection.
            }
        }
    }

    /** Removes legacy BE tokens when ChMate requests BE icons to be hidden. */
    public static String filterBeIconText(String original, boolean hideBeIcon, boolean hideEmoticon) {
        if (!hideBeIcon || original == null || original.isEmpty()) return original;
        return stripLegacyBeAttachmentTokens(original);
    }

    public static String[] filterLegacyBeAttachments(String[] urls) {
        if (urls == null || urls.length == 0) return urls;

        int writeIndex = 0;
        String[] filtered = new String[urls.length];
        for (String url : urls) {
            if (!isBeIconUrl(url)) {
                filtered[writeIndex++] = url;
            }
        }
        if (writeIndex == urls.length) return urls;
        return writeIndex == 0 ? new String[0] : Arrays.copyOf(filtered, writeIndex);
    }

    private static boolean isBeIconUrl(String url) {
        if (url == null) return false;
        String normalized = url.toLowerCase(Locale.ROOT);
        return normalized.contains("img.5ch.io/ico/")
                || normalized.contains("img.2ch.net/ico/")
                || normalized.contains("img.2ch.net/premium/")
                || normalized.contains("img.5ch.net/ico/")
                || normalized.contains("img.5ch.io/premium/")
                || normalized.contains("img.5ch.net/premium/");
    }

    public static boolean is5chHost(String host) {
        if (host == null) return false;
        String normalized = host.toLowerCase(Locale.ROOT);
        return normalized.equals("5ch.net")
                || normalized.endsWith(".5ch.net")
                || normalized.equals("5ch.io")
                || normalized.endsWith(".5ch.io");
    }

    public static String normalizePostError(String error) {
        if (error != null && "0000 Confirmation".equalsIgnoreCase(error.trim())) {
            // Let ChMate's existing confirmation-form parser merge the returned hidden
            // fields and repeat the POST instead of treating the confirmation as failure.
            return "";
        }
        return error;
    }

    public static boolean isCurrentPostConfirmation(String html) {
        return html != null
                && html.contains("<!-- _X:cookie -->")
                && html.contains("name=\"feature\"")
                && html.contains("上記全てを承諾して書き込む");
    }

    public static boolean preserveServerPostForm(
            CharSequence ignoredExcludedField,
            CharSequence ignoredResponseField
    ) {
        return true;
    }

    public static void hideAdView(View view) {
        if (view == null || !shouldHideAds()) return;
        // Repeated discovery of the same ad must not enqueue four more tasks.
        boolean watched = view.getTag(0x48690b28) instanceof AdVisibilityWatch;
        watchAdVisibility(view);
        safeCollapseAdView(view);
        if (watched) return;
        safePostCollapseAdView(view, 0);
        safePostCollapseAdView(view, 300);
        safePostCollapseAdView(view, 1000);
        safePostCollapseAdView(view, 2500);
    }

    /** Collapses the inline banner row inserted between the first two responses on 191. */
    public static void hideLegacyThreadListAd(
            View view,
            android.widget.BaseAdapter adapter,
            int position
    ) {
        if (view == null || adapter == null) return;
        // This adapter hook runs for every bound response, including when ad
        // hiding is disabled. Keep emoji fallback independent of that setting.
        try {
            MaterialYouAppearance.legacyCompactFlags(view,adapter,position);
            EmojiFontFallback.applyToRow(view);
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to apply emoji font fallback", error);
        }
        if (!shouldHideAds()) return;
        try {
            // 191 reserves the tablet banner above the filter buttons as top padding on
            // the first adapter row. It is not an ad View, so collapsing SDK Views alone
            // cannot remove it. Normal response rows have no top padding.
            if (position == 0 && view.getPaddingTop() > 0) {
                view.setPadding(
                        view.getPaddingLeft(),
                        0,
                        view.getPaddingRight(),
                        view.getPaddingBottom()
                );
            }
            // The legacy response adapter reserves its sixth view type exclusively
            // for the in-thread banner. Normal responses use type 0.
            if (adapter.getItemViewType(position) == 5) {
                hideAdView(view);
            }
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to collapse legacy in-thread ad", error);
        }
    }

    /** Collapses ChMate 243's RecyclerView-only INLINE_AD response row. */
    public static void hideModernThreadListAd(View view) {
        if (view == null || !shouldHideAds()) return;
        safeCollapseAdView(view);
        safePostCollapseAdView(view, 0);
        safePostCollapseAdView(view, 300);
        safePostCollapseAdView(view, 1000);
        safePostCollapseAdView(view, 2500);
    }

    /** Removes empty inline slots left between Talk response rows. */
    public static void hideTalkThreadBlankRows(Activity activity) {
        if (activity == null || !shouldHideAds()) return;
        // This hook is installed on ResListActivity, which is also used for
        // ordinary 5ch threads.  Their response container can still be empty
        // while the first network load is in progress.  Treating that
        // container as an ad slot hides the whole thread on its first open.
        Intent intent = activity.getIntent();
        if (intent == null || intent.getData() == null
                || !ArchivedThreadImporter.isTalkThreadUrl(intent.getData().toString())) {
            return;
        }
        View root = activity.getWindow() == null
                ? null : activity.getWindow().getDecorView();
        if (!(root instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) root;
        Runnable scan = () -> collapseTalkBlankRows(group);
        group.post(scan);
        group.postDelayed(scan, 300);
        group.postDelayed(scan, 1000);
        group.postDelayed(scan, 2500);
    }

    private static void collapseTalkBlankRows(View view) {
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        String name = group.getClass().getName();
        // ChMate 242 uses a dedicated empty, childless view as the large inline
        // Talk ad slot between consecutive responses. Identify that class by
        // name, while still requiring the Talk thread guard in the caller.
        if ("o.zzbiczzabzza".equals(name)
                && view.getVisibility() == View.VISIBLE
                && view.getHeight() >= dp(view.getContext(), 160)) {
            collapseView(view);
            return;
        }
        if (name.contains("RecyclerView") || name.contains("AbsListView")
                || name.contains("ScrollView")) {
            for (int i = 0; i < group.getChildCount(); i++) {
                collapseTalkBlankRows(group.getChildAt(i));
            }
            return;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            // 0.8.10.241 leaves its inline-ad slot as a large childless
            // ViewGroup. Do not recursively classify arbitrary UI containers as
            // empty here: ChMate's bottom bar uses custom-drawn Views that have
            // no text/background and would otherwise be mistaken for spacers.
            if (child.getVisibility() == View.VISIBLE
                    && child instanceof ViewGroup
                    && !AdContainerSafety.isScreenHost(child.getClass(), child.getId())
                    && ((ViewGroup) child).getChildCount() == 0
                    && child.getHeight() >= dp(child.getContext(), 160)) {
                collapseView(child);
                continue;
            }
            collapseTalkBlankRows(child);
        }
    }

    private static void collapseAdView(View view) {
        boolean wasLaidOut = view != null && view.getHeight() > 0;
        collapseView(view);
        collapseAdContainer(view, wasLaidOut);
    }

    private static void collapseAdContainer(View adView, boolean wasLaidOut) {
        // onViewCreated can reach the ad before measure/layout. At that point every
        // sibling also has height 0; walking upward would incorrectly collapse the
        // whole HomeActivity root and leave a black screen on launch.
        if (adView == null || !wasLaidOut) return;
        View current = adView;
        // Talk's inline slot is sometimes wrapped in a FrameLayout containing a second,
        // already-empty spacer. The old sole-child check left that wrapper at its reserved
        // height, producing a large blank row between two responses. Walk only the small
        // wrapper chain and collapse a parent after every child has become empty or hidden.
        for (int depth = 0; depth < 4 && current.getParent() instanceof ViewGroup; depth++) {
            ViewGroup container = (ViewGroup) current.getParent();
            if (AdContainerSafety.isScreenHost(container.getClass(), container.getId())) return;
            // An ad may be the only measured child while the rest of the
            // screen is still being attached. Never collapse a screen-sized
            // ancestor or a generic framework container.
            String name = container.getClass().getName();
            if (container.getHeight() <= 0 || container.getHeight() > dp(container.getContext(), 200)
                    || name.startsWith("android.") || name.startsWith("androidx.")) return;
            if (name.contains("RecyclerView") || name.contains("AbsListView")
                    || name.contains("ScrollView")) {
                return;
            }
            boolean hasVisibleChild = false;
            for (int i = 0; i < container.getChildCount(); i++) {
                View child = container.getChildAt(i);
                if (child.getVisibility() == View.VISIBLE && child.getHeight() > 0
                        && !isEmptySpacer(child)) {
                    hasVisibleChild = true;
                    break;
                }
            }
            if (hasVisibleChild) return;
            collapseView(container);
            current = container;
        }
    }

    private static boolean isEmptySpacer(View view) {
        if (view != null && AdContainerSafety.isScreenHost(view.getClass(), view.getId())) return false;
        if (view == null || view.getVisibility() != View.VISIBLE || view.getHeight() <= 0) {
            return true;
        }
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            return (text == null || text.length() == 0)
                    && view.getBackground() == null;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            // Talk 241 places the inline ad in a childless FrameLayout. The SDK
            // background remains attached even after the ad has no content, so
            // background presence alone cannot make this a non-empty row.
            if (group.getChildCount() == 0
                    && view.getHeight() >= dp(view.getContext(), 160)) {
                return true;
            }
            for (int i = 0; i < group.getChildCount(); i++) {
                if (!isEmptySpacer(group.getChildAt(i))) return false;
            }
            return view.getBackground() == null;
        }
        return view.getBackground() == null;
    }

    private static void collapseView(View view) {
        // The image viewer is added later to an initially empty Fragment host.
        // Never turn that host (or the Activity content root) into an ad spacer.
        if (AdContainerSafety.isScreenHost(view.getClass(), view.getId())) return;
        if(view.getVisibility()!=View.GONE)view.setVisibility(View.GONE);
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (params != null && params.height != 0) {
            params.height = 0;
            view.setLayoutParams(params);
        }
    }

    private static void safeCollapseAdView(View view) {
        try {
            collapseAdView(view);
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to collapse ChMate ad view", error);
        }
    }

    /** Re-hide an identified ad before a resumed SDK can draw its restored slot. */
    private static void watchAdVisibility(View view) {
        if(AdContainerSafety.isScreenHost(view.getClass(),view.getId()))return;
        final int tag=0x48690b28;
        if(view.getTag(tag) instanceof AdVisibilityWatch)return;
        AdVisibilityWatch watch=new AdVisibilityWatch(view);
        view.setTag(tag,watch);view.addOnAttachStateChangeListener(watch);
        if(view.isAttachedToWindow())watch.onViewAttachedToWindow(view);
    }

    private static final class AdVisibilityWatch implements View.OnAttachStateChangeListener, android.view.ViewTreeObserver.OnPreDrawListener {
        final java.lang.ref.WeakReference<View> target;
        android.view.ViewTreeObserver observer;
        boolean measured;
        long lastStamp = Long.MIN_VALUE;
        AdVisibilityWatch(View view){target=new java.lang.ref.WeakReference<>(view);measured=view.getHeight()>0;}
        @Override public void onViewAttachedToWindow(View view){
            if(observer!=null&&observer.isAlive())observer.removeOnPreDrawListener(this);
            lastStamp=Long.MIN_VALUE;
            observer=view.getViewTreeObserver();observer.addOnPreDrawListener(this);
        }
        @Override public void onViewDetachedFromWindow(View view){
            if(observer!=null&&observer.isAlive())observer.removeOnPreDrawListener(this);
            observer=null;
        }
        @Override public boolean onPreDraw(){
            View view=target.get();
            if(view==null)return true;
            // Pre-draw runs on every animation frame. Most frames leave the ad
            // and its wrappers unchanged; do not walk their children again.
            long before=layoutStamp(view);
            if(before==lastStamp)return true;
            if(!shouldHideAds()||AdContainerSafety.isScreenHost(view.getClass(),view.getId()))return true;
            measured|=view.getHeight()>0;
            safeCollapseAdView(view);
            // A previously measured ad may remain GONE while its wrapper is expanded on resume.
            if(measured)try{collapseAdContainer(view,true);}catch(RuntimeException error){Log.w(LOG_TAG,"Unable to collapse resumed ad container",error);}
            lastStamp=layoutStamp(view);
            // Never cancel the window's draw. Several ad SDKs restore layout
            // parameters during traversal; cancelling here can starve all frames.
            return true;
        }
        private static long layoutStamp(View view){
            long stamp=1;
            for(int depth=0;view!=null&&depth<5;depth++){
                stamp=stamp*31+view.getVisibility();
                stamp=stamp*31+view.getHeight();
                stamp=stamp*31+(view.getLayoutParams()==null?-3:view.getLayoutParams().height);
                view=view.getParent() instanceof View?(View)view.getParent():null;
            }
            return stamp;
        }
    }

    private static void safePostCollapseAdView(View view, long delayMillis) {
        try {
            if (delayMillis <= 0) {
                view.post(() -> safeCollapseAdView(view));
            } else {
                view.postDelayed(() -> safeCollapseAdView(view), delayMillis);
            }
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to schedule ChMate ad view collapse", error);
        }
    }

    /** Reproduces the original version-code >= 494 HomeFragment banner discovery. */
    public static void hideHomeBanner(View root) {
        if (!(root instanceof ViewGroup) || !shouldHideAds()) return;
        requestAdScan(root, AdScan.HOME);
    }

    private static boolean scanHomeBanner(View root) {
        // Child order changes as fragments, toolbars and restored state attach.
        // A FrameLayout's position cannot identify an ad. Only match the
        // version's known ad class (or an explicitly configured class).
        return hideRememberedAdViews(root);
    }

    /** Only the identified 191 ad view is safe to hide across arbitrary Fragments. */
    public static void hideLegacyBanner(View root) {
        if (!(root instanceof ViewGroup) || !shouldHideAds()) return;
        requestAdScan(root, AdScan.LEGACY);
    }

    private static boolean hideKnownLegacyAds(View view) {
        // Search options also occupy a FrameLayout subclass. Neither child order
        // nor an adClass persisted by the old positional heuristic identifies ads.
        if (AD_CLASS_191.equals(view.getClass().getName())) {
            hideAdView(view);
            return true;
        }
        boolean found = false;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                found |= hideKnownLegacyAds(group.getChildAt(i));
            }
        }
        return found;
    }

    public static void removeMonaKey() {
        SharedPreferences preferences = preferencesOrNull();
        Context context = applicationContext;
        if (preferences == null || context == null
                || !preferences.getBoolean("removeMonaKey", false)) {
            return;
        }

        String file = preferences.getString("prefMonaKeyFile", DEFAULT_MONAKEY_FILE);
        String key = preferences.getString("prefMonaKeyName", DEFAULT_MONAKEY_KEY);
        if (file == null || file.trim().isEmpty() || key == null || key.trim().isEmpty()) return;

        context.getSharedPreferences(file.trim(), Context.MODE_PRIVATE)
                .edit()
                .remove(key.trim())
                .apply();
    }

    public static void onSettingsResume(Activity activity) {
        if (activity == null) return;
        applicationContext = activity.getApplicationContext();
        CrashReportDelivery.firstSettings(activity);
    }

    static void showSettingsDialog(Activity activity) {
        if (SettingsAppearance.usesHaiagaru(activity)) {
            if (!NativeToolTabs.open(activity, "settings"))
                SettingsAppearance.openHaiagaru(activity);
        } else activity.startActivity(NativeToolTabs.settingsIntent(activity));
    }

    /** Existing preference writers, rendered by the Compose settings catalog. */
    public static LinearLayout settingsCategory(Activity activity, String category) {
        switch (category) {
            case "EXPERT": return ExpertSettings.create(activity);
            case "GENERAL": return settingsGENERAL(activity);
            case "LANGUAGE": return settingsLANGUAGE(activity);
            case "TABLET": return settingsTABLET(activity);
            case "NOTIFICATIONS": return settingsNOTIFICATIONS(activity);
            case "EXTERNAL": return settingsEXTERNAL(activity);
            case "DISPLAY": return settingsDISPLAY(activity);
            case "THEME": return settingsTHEME(activity);
            case "POSTING": return settingsPOSTING(activity);
            case "ADVANCED": return settingsADVANCED(activity);
            case "CHECKER": return settingsCHECKER(activity);
            case "MEDIA": return settingsMEDIA(activity);
            case "SOCIAL": return settingsSOCIAL(activity);
            case "NG": return settingsNG(activity);
            case "ARCHIVE": return settingsARCHIVE(activity);
            case "HISTORY": return settingsHISTORY(activity);
            case "BACKUP": return settingsBACKUP(activity);
            case "UPLOAD": return settingsUPLOAD(activity);
            default: throw new IllegalArgumentException(category);
        }
    }

    public static void settingsClosed() {
        ImgurAlbumAttachments.refreshVideoModels();
        EmojiFontFallback.refreshVisibleRows();
        refreshBoardListAfterReadSortChange();
    }

    private static LinearLayout settingsUPLOAD(Activity activity) {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        SharedPreferences preferences = preferences(activity);
        SharedPreferences chMatePreferences = PreferenceManager.getDefaultSharedPreferences(activity);
        LiveSettings live = new LiveSettings(preferences, () -> {
            View decor = activity.getWindow().getDecorView();
            decor.requestLayout(); decor.invalidate();
        });
        Button uploadHosts = new Button(activity);
        uploadHosts.setText(text("画像・動画のアップロード先（Imgur／imgbox／imgpile）", "Image / video upload destination (Imgur / imgbox / imgpile)"));
        uploadHosts.setOnClickListener(view -> MediaUploadHosts.showSettings(activity));
        layout.addView(uploadHosts);
        Switch gigaFileButton = addSwitch(layout,activity,GigaFilePosting.BUTTON_SETTING,
                preferences.getBoolean(GigaFilePosting.SHOW_BUTTON,false));
        live.toggle(gigaFileButton,GigaFilePosting.SHOW_BUTTON);
        Button gigaFileLinks = new Button(activity);
        GigaFilePosting.bindLinkMode(activity,gigaFileLinks);
        layout.addView(gigaFileLinks);
        if (ImgurWebUpload.supported(activity)) {
            Switch showImgurUploads = addSwitch(layout, activity,
                    text("メニューに Imgur投稿一覧 を表示", "Show Imgur uploads in the menu"),
                    ImgurWebUpload.uploadsMenuVisible(activity));
            new LiveSettings(ImgurWebUpload.prefs(activity), () -> {})
                    .toggle(showImgurUploads, ImgurWebUpload.SHOW_UPLOADS_MENU);
            Button imgurUploads = new Button(activity);
            imgurUploads.setText(text("Imgur投稿一覧", "Imgur uploads"));
            imgurUploads.setOnClickListener(view -> activity.startActivity(new Intent(activity, ImgurUploadsActivity.class)));
            layout.addView(imgurUploads);
        }



        return layout;
    }

    private static LinearLayout settingsGENERAL(Activity activity) {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        LinearLayout basics=SettingsSection.add(layout,text("一般", "General"),text("広告と設定リンク", "Ads and setting links"),true);
        LinearLayout gestures=SettingsSection.add(layout,text("設定画面のジェスチャー", "Settings gestures"),text("設定内で使うスワイプの感度", "Swipe sensitivity inside settings"),true);
        LinearLayout shortcuts = SettingsSection.add(layout, text("板・スレへのショートカット", "Board and thread shortcuts"),
                text("板を開くボタン、登録したURL", "Board buttons and saved URLs"), true);
        LinearLayout storage = SettingsSection.add(layout, text("保存容量・キャッシュ", "Storage and cache"),
                text("保存ファイルの内訳、キャッシュの自動削除", "Storage breakdown and automatic cache cleanup"), true);
        LinearLayout traffic = SettingsSection.add(layout, text("通信量の記録", "Data usage"),
                text("通信量の計測と内訳", "Measure and review data usage"), true);
        LinearLayout recovery = SettingsSection.add(layout, text("初期設定・表示の復旧", "Initial setup and display recovery"),
                text("プリセット、HOMEの表示、設定のリセット", "Presets, HOME display and reset"), true);
        OptionalRuntimeAssets.addLibrarySettings(activity, basics);
        StorageUsage.addButton(storage, activity);
        MediaCacheMaintenance.addSettings(storage, activity);
        AppTrafficUsage.addSettings(traffic, activity);
        // Keep existing setting links and settings search working after moving
        // the primary entry to the Haiagaru home screen.
        Button addedFeatures = new Button(activity);
        addedFeatures.setText("更新履歴");
        addedFeatures.setOnClickListener(view -> UpdateHistory.show(activity));
        basics.addView(addedFeatures);
        BoardUrlPicker.addSettings(shortcuts, activity);
        DirectBoardShortcut.addSettings(shortcuts, activity);
        SharedPreferences preferences = preferences(activity);
        SharedPreferences chMatePreferences = PreferenceManager.getDefaultSharedPreferences(activity);
        LiveSettings live = new LiveSettings(preferences, () -> {
            View decor = activity.getWindow().getDecorView();
            decor.requestLayout(); decor.invalidate();
        });
        Switch settingOptionLinks = addSwitch(basics, activity,
                "設定内の機能名をタップして設定を開く", FeatureSwitches.enabled("settingsOptionLinksEnabled", true));
        new LiveSettings(FeatureSwitches.prefs(activity), () -> {}).toggle(settingOptionLinks, "settingsOptionLinksEnabled");
        android.widget.Button settingLinks=new android.widget.Button(activity);settingLinks.setText("設定リンクを作成");basics.addView(settingLinks);
        settingLinks.setOnClickListener(v->activity.startActivity(new Intent(activity,SettingLinkActivity.class)));
        EditText gestureSensitivity = addTextField(gestures, activity,
                text("Haiagaru設定内のジェスチャー感度（50〜200%）", "Settings gesture sensitivity (50–200%)"),
                Integer.toString(preferences.getInt(HaiagaruSettingsGestures.SENSITIVITY, 100)));
        gestureSensitivity.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        TextView gestureHelp = new TextView(activity);
        gestureHelp.setText(text("100%はChMateの設定と同じ距離です。大きくすると短いスワイプで反応します。設定画面だけに適用し、次の操作から反映します。",
                "100% uses ChMate's gesture distance. Higher values need a shorter swipe. Applies only inside settings, from the next gesture."));
        gestures.addView(gestureHelp);
        live.number(gestureSensitivity, HaiagaruSettingsGestures.SENSITIVITY, 50, 200);
        Switch multipleGestures = addSwitch(gestures, activity,
                text("ON/OFF ＋ジェスチャーを追加", "ON/OFF + Add gesture"),
                SettingsProfiles.rowValue(preferences, ChMateMultiGesture.ENABLE_KEY, false));
        multipleGestures.setTag(SettingLinkEntry.KEY_TAG, ChMateMultiGesture.ENABLE_KEY);
        live.toggle(multipleGestures, ChMateMultiGesture.ENABLE_KEY);
        TextView multipleGesturesHelp = new TextView(activity);
        multipleGesturesHelp.setText(text(
                "オン：ジェスチャー登録画面のスイッチをオンにすると、描いた操作を下部の追加一覧へ登録します。最大9方向まで1本の線で入力でき、一覧は「/」区切りで表示されます。項目をタップすると削除できます。オフ：ChMate標準のジェスチャー登録を使います。初期オフ。おすすめプリセットではオンです。",
                "On: show '+ Add gesture' in ChMate's editor and save captured gestures in the additional list below. Draw up to nine directions in one continuous stroke. Added gestures are shown with '/' separators; tap one to remove it. Off: use ChMate's standard gesture registration. Off by default; on in the recommended preset."));
        multipleGesturesHelp.setTextSize(13);
        gestures.addView(multipleGesturesHelp);
        Switch gestureGuideInput = addSwitch(gestures, activity,
                text("ジェスチャーの入力方向を表示", "Show entered gesture directions"),
                GestureGuide.enabled(preferences, GestureGuide.INPUT_KEY));
        gestureGuideInput.setTag(SettingLinkEntry.KEY_TAG, GestureGuide.INPUT_KEY);
        live.toggle(gestureGuideInput, GestureGuide.INPUT_KEY);
        Switch gestureGuideCandidates = addSwitch(gestures, activity,
                text("ジェスチャーの候補を表示", "Show gesture suggestions"),
                GestureGuide.enabled(preferences, GestureGuide.CANDIDATES_KEY));
        gestureGuideCandidates.setTag(SettingLinkEntry.KEY_TAG, GestureGuide.CANDIDATES_KEY);
        live.toggle(gestureGuideCandidates, GestureGuide.CANDIDATES_KEY);
        EditText gestureGuideMinDirections = addTextField(gestures, activity,
                text("ジェスチャー候補を表示する方向数（1〜9）", "Directions before showing gesture suggestions (1–9)"),
                Integer.toString(SettingsProfiles.rowValue(preferences, GestureGuide.MIN_DIRECTIONS_KEY,
                        GestureGuide.DEFAULT_MIN_DIRECTIONS)));
        gestureGuideMinDirections.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        live.number(gestureGuideMinDirections, GestureGuide.MIN_DIRECTIONS_KEY, 1, GestureGuide.MAX_DIRECTIONS);
        EditText gestureGuideInputMinDirections = addTextField(gestures, activity,
                text("入力方向を表示し始める方向数（1〜9）", "Directions before showing entered directions (1–9)"),
                Integer.toString(SettingsProfiles.rowValue(preferences, GestureGuide.INPUT_MIN_DIRECTIONS_KEY,
                        GestureGuide.DEFAULT_INPUT_MIN_DIRECTIONS)));
        gestureGuideInputMinDirections.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        live.number(gestureGuideInputMinDirections, GestureGuide.INPUT_MIN_DIRECTIONS_KEY, 1,
                GestureGuide.MAX_DIRECTIONS);
        int gestureGuideHoldMillis = SettingsProfiles.rowValue(preferences, GestureGuide.HOLD_MILLIS_KEY,
                GestureGuide.holdMillis(preferences));
        EditText gestureGuideHoldSeconds = addTextField(gestures, activity,
                text("候補を残すまでの長押し時間（0.1〜10秒）", "Hold time to keep gesture suggestions (0.1–10 seconds)"),
                GestureGuide.holdMillisText(gestureGuideHoldMillis));
        gestureGuideHoldSeconds.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        live.decimalSeconds(gestureGuideHoldSeconds, GestureGuide.HOLD_MILLIS_KEY,
                GestureGuide.MIN_HOLD_MILLIS, GestureGuide.MAX_HOLD_MILLIS);
        TextView gesturePriorityHelp = new TextView(activity);
        gesturePriorityHelp.setText(text(
                "同じ方向列を複数の機能に登録したときは、長押し後の候補にある「短い操作の優先機能」で指定できます。1方向の候補を使う場合は、候補の表示を1方向からに設定してください。",
                "When multiple actions share the same directions, hold and release, then choose Preferred action for quick gestures. To configure a one-direction gesture, show suggestions from one direction."));
        gesturePriorityHelp.setTextSize(13);
        gestures.addView(gesturePriorityHelp);
        Switch hideAd = addSwitch(
                basics,
                activity,
                text("広告を削除", "Remove ads"),
                preferences.getBoolean("hideAd", true)
        );

        live.toggle(hideAd, "hideAd");
        LightweightSetup.controls(activity, recovery);
        HomeDisplayRecovery.addSettings(recovery, activity);
        return layout;
    }

    private static LinearLayout settingsLANGUAGE(Activity activity) {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        SharedPreferences preferences = preferences(activity);
        LiveSettings live = new LiveSettings(preferences, () -> {});
        int initialSettingsLanguage = SettingsLanguage.index(preferences.getString("settingsLanguage", "ja"));
        Spinner settingsLanguage = addSpinner(layout, activity,
                "Haiagaruの表示言語 / Haiagaru language",
                new String[]{"日本語 / Japanese", "English / 英語", "端末の言語 / System"},
                initialSettingsLanguage);
        TextView settingsLanguageDescription = new TextView(activity);
        settingsLanguageDescription.setText(text(
                "表示言語を選ぶと保存され、次に設定を開いたときに反映されます。",
                "The selected language is saved immediately and appears when settings are reopened."));
        settingsLanguageDescription.setTextSize(13);
        layout.addView(settingsLanguageDescription, rowParams(activity));

        settingsLanguage.setTag(SettingLinkEntry.KEY_TAG, "settingsLanguage");
        SettingsProfiles.observeRowSetting("settingsLanguage",SettingsLanguage.value(initialSettingsLanguage),"ja");
        live.choice(settingsLanguage, () -> {
            String selected=SettingsLanguage.value(settingsLanguage.getSelectedItemPosition());
            preferences.edit().putString("settingsLanguage",selected).apply();
            SettingsProfiles.observeRowValue("settingsLanguage",selected);
        });
        return layout;
    }

    private static LinearLayout settingsNOTIFICATIONS(Activity activity) {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        LinearLayout notifications = SettingsSection.add(layout, text("新着通知", "New reply notifications"),
                text("監視するスレの管理", "Manage watched threads"), true);
        ThreadWatch.addSettingsButton(notifications, activity);
        return layout;
    }

    private static void addAutoReloadSoundSettings(LinearLayout audio, Activity activity, SharedPreferences preferences, LiveSettings live) {
        if (LegacyAutoReload.supportsToggle(activity)) {
            live.toggle(addSwitch(audio, activity,
                    text("自動リロードで新着があったら通知音を鳴らす",
                            "Play a notification sound for new replies on auto-reload"),
                    SettingsProfiles.rowValue(preferences, LegacyAutoReload.SOUND, false)), LegacyAutoReload.SOUND);
            Button autoReloadSound = new Button(activity);
            autoReloadSound.setText(text("通知音を選択（端末の通知音から選べます）",
                    "Choose an auto-reload sound from this device"));
            autoReloadSound.setOnClickListener(view -> LegacyAutoReload.chooseSound(activity));
            audio.addView(autoReloadSound);
        }
    }

    private static LinearLayout settingsEXTERNAL(Activity activity) {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        SharedPreferences preferences = preferences(activity);
        LiveSettings live = new LiveSettings(preferences, () -> {});
        LinearLayout sites=SettingsSection.add(layout,text("外部掲示板・板一覧", "External boards and board list"),text("使うサイトと板一覧の分類", "Sites to use and board grouping"),true);
        LinearLayout boards = SettingsSection.add(layout, text("外部板の認証・サイト別設定", "External board sign-in and options"),
                text("エッヂ、爆サイ、あにまん", "Edge, Bakusai and Animanch"), true);
        Button externalBoards = new Button(activity);
        externalBoards.setText(text("外部板一覧", "External board list"));
        externalBoards.setOnClickListener(view -> activity.startActivity(new Intent(activity, SiteBoardSettingsActivity.class)));
        sites.addView(externalBoards);
        SiteBoardGateway siteGateway = SiteBoardGateway.get(activity);
        for (String kind : SiteBoardMenuProtocol.KINDS) {
            Switch site = addSwitch(sites, activity,
                    "使用する：" + SiteBoardMenuProtocol.title(kind) + "の閲覧・板一覧",
                    siteGateway.siteEnabled(kind));
            new LiveSettings(siteGateway.prefs, () -> {}).toggle(site, SiteBoardGateway.siteFlag(kind));
        }
        Button futabaRanking=new Button(activity);futabaRanking.setText("ふたばの勢いランキング（ふたぽ）");futabaRanking.setOnClickListener(v->FutabaRanking.show(activity));sites.addView(futabaRanking);
        Switch siteGroups=addSwitch(sites,activity,text("外部板をサイト別に板一覧の最上位へ表示","Show external boards by site at the top level"),SettingsProfiles.rowValue(preferences, ExternalBoardGroups.KEY, false));
        live.toggle(siteGroups,ExternalBoardGroups.KEY);
        TextView siteGroupsHelp=new TextView(activity);siteGroupsHelp.setText("初期OFF。オンではエッヂ・オルグ板・したらばなどをサイト別に表示します。板一覧のキャッシュへ反映するため、変更後はChMateを再起動してください。");sites.addView(siteGroupsHelp);
        Button edgeBrowser = new Button(activity);
        edgeBrowser.setText(text("エッヂの閲覧確認をブラウザで開く", "Open Edge browsing verification in a browser"));
        edgeBrowser.setOnClickListener(view ->
                ExternalBoardAuth.openBrowser(activity, "https://bbs.eddibb.cc/liveedge/"));
        boards.addView(edgeBrowser, rowParams(activity));
        TextView edgeBrowserHelp = new TextView(activity);
        edgeBrowserHelp.setText(text(
                "VPN接続中などにCloudflareの確認が表示されたら、ブラウザでサイトの案内に従って操作してください。確認後はそのブラウザで閲覧を続けられます。",
                "If Cloudflare asks for verification, such as on a VPN, follow the site's instructions in the browser. You can continue reading in that browser."));
        boards.addView(edgeBrowserHelp, rowParams(activity));
        Switch animanchHeart = addSwitch(boards,activity,"あにまんのレスにハートボタンを表示",preferences(activity).getBoolean("animanchHeart",true));
        new LiveSettings(preferences(activity), () -> {}).toggle(animanchHeart, "animanchHeart");
        ExternalBoardAuth.addSettingsButton(boards, activity);
        SiteBoardSettingsActivity.addBakusaiControls(activity, boards);
        addOptionalSettingsSection(
                "duplicate board cleanup",
                () -> addBoardDuplicateCleanupControl(activity, sites)
        );

        return layout;
    }

    private static LinearLayout settingsTABLET(Activity activity) {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        SharedPreferences preferences = preferences(activity);
        LiveSettings live = new LiveSettings(preferences, () -> {});
        LinearLayout display = SettingsSection.add(layout, text("表示・画面切り替え", "Layout and navigation"), "", true);
        LinearLayout tabs=SettingsSection.add(layout,text("追加画面のタブ設定", "Tool screen tabs"),text("タブの追加先、自動表示する画面、手動追加", "Target pane, automatic screens and manual tabs"),true);
        Switch automaticFold = addSwitch(display, activity,
                text("折りたたみ状態でスマホ／タブレット表示を自動切替", "Switch phone/tablet layout by folding state"),
                SettingsProfiles.rowValue(preferences, "automaticFoldMode", false));
        TextView foldHelp = new TextView(activity);
        foldHelp.setText(text("Jetpack WindowManagerの折り目情報で判定します。内側画面の折り目を確認後、折り目がなくなるとスマホ表示へ戻します。DPIや600dp幅で推測しません。非対応端末・閉じた状態の初回起動は手動設定を維持します。分割画面で折り目が範囲外の場合も切替えません。投稿・設定・メディア表示中は切替を保留します。",
                "Uses Jetpack WindowManager folding features, not DPI or a 600dp threshold. After verifying the inner display, absence of a fold returns to phone layout. Unsupported devices, a first launch while closed, and split windows without a hinge keep the manual/current layout. Editing, settings and media defer switching."));
        display.addView(foldHelp);
        live.toggle(automaticFold, "automaticFoldMode", FoldLayout::settingsChanged);
        String chMateVersion = RuntimeVersion.get(activity);
        Switch tabletResumeReloadSetting = null;
        if ("0.8.10.191 dev".equals(chMateVersion)
                || "0.8.10.226 dev".equals(chMateVersion)
                || "0.8.10.242 dev".equals(chMateVersion)) {
            tabletResumeReloadSetting = addSwitch(display, activity,
                    text("タブレットでスレ切替時の自動再読込を抑える",
                            "Avoid automatic reload when switching tablet thread tabs"),
                    SettingsProfiles.rowValue(preferences, "suppressTabletThreadResumeReload", true));
            TextView tabletResumeReloadDescription = new TextView(activity);
            tabletResumeReloadDescription.setText(text(
                    "オンの場合、タブレットで同じスレへ戻った時の自動再読込を抑えます。初回読込と更新ボタンは変わりません。アプリをバックグラウンドから戻した時の読込は維持します。",
                    "When enabled, prevents automatic reloads when returning to an already opened thread tab. Initial loads and the refresh button are unchanged. Reloads after returning to the app from the background are preserved."));
            tabletResumeReloadDescription.setTextSize(13);
            display.addView(tabletResumeReloadDescription, rowParams(activity));
        }
        Switch archiveThreadStandalone = addSwitch(display, activity,
                text("エッヂ過去ログのスレをタブレットモードを解除して開く",
                        "Open Edge archive threads outside tablet mode"),
                archiveThreadStandalone(activity));
        TextView archiveTabletDescription = new TextView(activity);
        archiveTabletDescription.setText(text(
                "検索画面の「表示」で、検索結果の文字サイズ（70〜150%）・上下余白（0〜32dp）・検索欄の表示を変更できます。設定は次回も保持します。結果をタップしてスレを開き、戻ると検索結果に戻ります。"
                        + "オン：単独画面で開き、戻ると検索結果に戻ります。オフ：ChMateのタブレット設定に従います。"
                        + "タブレットモードでは検索画面が閉じる場合があります。",
                "Use Display in archive search to adjust result text (70–150%), vertical padding (0–32dp) and search form visibility. These choices are saved. Tap a result to open it and Back to return. "
                        + "On: open a separate screen and return to search with Back. Off: follow ChMate's tablet setting. "
                        + "Tablet navigation may close the search screen."));
        archiveTabletDescription.setTextSize(13);
        display.addView(archiveTabletDescription, rowParams(activity));
        live.toggle(tabletResumeReloadSetting, "suppressTabletThreadResumeReload");
        live.toggle(archiveThreadStandalone, "archiveThreadStandalone");
        Switch nativeTabs = addSwitch(tabs, activity,
                text("タブの追加先：ホーム側（オフはスレ側）", "Tab destination: HOME (off: thread pane)"),
                SettingsProfiles.rowValue(preferences, NativeToolTabs.KEY, false));
        live.toggle(nativeTabs, NativeToolTabs.KEY);
        Switch nativeGestures = addSwitch(tabs, activity,
                text("追加画面のタブでChMateのジェスチャーを使う", "Use ChMate gestures in tool tabs"),
                SettingsProfiles.rowValue(preferences, NativeToolTabChMateGestures.KEY, false));
        live.toggle(nativeGestures, NativeToolTabChMateGestures.KEY);
        TextView nativeGestureHelp = new TextView(activity);
        nativeGestureHelp.setText(text("ChMateの「設定 → ジェスチャー」の「タブを閉じる」「左のタブ」「右のタブ」「戻る」「進む」「新しいタブ」を使います。戻る・進むはビューア内の閲覧履歴を移動し、戻る履歴がなければタブを閉じます。設定のカテゴリ内では設定一覧へ戻ります。新しいタブは同じペインに本体の空タブを追加します。オンの間は固定スワイプを使いません。初期オフ、再起動不要です。",
                "Uses ChMate's Close/Left/Right tab, Back, Forward and New tab assignments. Back/Forward navigate browser history; Back at the root closes the tool (or returns to the settings category list). New tab creates a native blank tab in the same pane. Replaces fixed swipes. Off by default; no restart required."));
        tabs.addView(nativeGestureHelp);
        Switch threadGroups = addSwitch(tabs, activity, "グループ化(実験的)", SettingsProfiles.rowValue(preferences, NativeTabGroups.KEY, false));
        live.toggle(threadGroups, NativeTabGroups.KEY);
        Switch threadGroupButton = addSwitch(tabs, activity, "タブレット表示時にツールバーにグループ化ボタンを追加する", SettingsProfiles.rowValue(preferences, NativeTabGroups.BUTTON_KEY, true));
        live.toggle(threadGroupButton, NativeTabGroups.BUTTON_KEY);
        TextView threadGroupsHelp = new TextView(activity);
        threadGroupsHelp.setText("タブレット表示用。「グループ化(実験的)」をオンにすると、スレタブのメニューに「グループ化」が表示されます。表示ボタンは上のスイッチで個別に隠せます。グループ名を長押しすると統合・所属解除・1段／2段表示を選べます。通常のスレタブ移動はChMate標準の並べ替えです。変更はメニューを開き直すと反映されます。");
        tabs.addView(threadGroupsHelp);
        LinearLayout screens=SettingsSection.add(tabs,text("自動でタブ表示する画面", "Screens opened as tabs"),text("オフの画面は別画面で開きます", "Disabled screens open separately"),true);
        Switch nativeSettingsTab = addSwitch(screens, activity,
                text("タブ表示する画面：Haiagaru設定", "Tab screen: Haiagaru settings"),
                SettingsProfiles.rowValue(preferences, NativeToolTabs.SETTINGS_KEY, true));
        live.toggle(nativeSettingsTab, NativeToolTabs.SETTINGS_KEY);
        Switch nativeEddiTab = addSwitch(screens, activity,
                text("タブ表示する画面：エッヂ過去ログ検索", "Tab screen: Edge archive search"),
                SettingsProfiles.rowValue(preferences, NativeToolTabs.EDDI_KEY, true));
        live.toggle(nativeEddiTab, NativeToolTabs.EDDI_KEY);
        Switch nativeNotesTab = addSwitch(screens, activity, "タブ表示する画面：メモ", SettingsProfiles.rowValue(preferences, NativeToolTabs.NOTES_KEY, true));
        live.toggle(nativeNotesTab, NativeToolTabs.NOTES_KEY);
        Switch nativeSearchTab = addSwitch(screens, activity,text("タブ表示する画面：投稿を探す", "Tab screen: Find posts"),SettingsProfiles.rowValue(preferences, NativeToolTabs.SEARCH_KEY, true));
        live.toggle(nativeSearchTab,NativeToolTabs.SEARCH_KEY);
        Switch nativeCheckerTab = addSwitch(screens, activity,text("タブ表示する画面：投稿検索・結果", "Tab screen: Checker results"),SettingsProfiles.rowValue(preferences, NativeToolTabs.CHECKER_KEY, true));
        live.toggle(nativeCheckerTab,NativeToolTabs.CHECKER_KEY);
        Switch nativeHissiTab = addSwitch(screens, activity,text("タブ表示する画面：必死チェッカーもどき専用ビュワー", "Tab screen: Hissi-style dedicated viewer"),SettingsProfiles.rowValue(preferences, NativeToolTabs.HISSI_KEY, true));
        live.toggle(nativeHissiTab,NativeToolTabs.HISSI_KEY);
        Switch nativeFullTab = addSwitch(screens, activity,text("タブ表示する画面：ワッチョイ全文検索", "Tab screen: Full Wacchoi search"),SettingsProfiles.rowValue(preferences, NativeToolTabs.FULL_KEY, true));
        live.toggle(nativeFullTab,NativeToolTabs.FULL_KEY);
        EditText toolTabHeight = addTextField(tabs, activity,
                text("専用画面タブの見出しバーの高さ（dp・48〜80）", "Tool tab header height (dp, 48–80)"),
                Integer.toString(NativeToolTabs.headerHeightDp(activity)));
        toolTabHeight.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        live.number(toolTabHeight, NativeToolTabs.HEADER_HEIGHT_KEY, 48, 80);
        TextView nativeTabsHelp = new TextView(activity);
        nativeTabsHelp.setText(text("オンはホーム側、オフはスレ側のタブ列に追加します。各「タブ表示する画面」をオフにした画面は別画面で開きます。「画面を新しいタブに追加」の手動追加も同じ追加先を使います。変更は次に開く画面から反映され、既存のタブは自動では移動しません。",
                "On adds screens to HOME tabs; off adds them to thread tabs. Individual screen switches control automatic tab opening. Manual additions use the same pane selection. Existing tabs are not moved."));
        tabs.addView(nativeTabsHelp);
        Button addToolTab = new Button(activity);
        addToolTab.setText(text("画面を新しいタブに追加", "Add a screen in a new tab"));
        addToolTab.setOnClickListener(view -> NativeToolTabs.showChooser(activity));
        tabs.addView(addToolTab);
        TextView addToolTabHelp = new TextView(activity);
        addToolTabHelp.setText(text("タブレット表示で使えます。各画面の自動タブ表示がオフでも手動追加できます。追加先は上の設定で、ホーム側／スレ側を切り替えます。",
                "In tablet mode, manually add any screen even when its automatic tab setting is off. The switch above selects HOME or thread tabs."));
        tabs.addView(addToolTabHelp);
        return layout;
    }

    private static LinearLayout settingsDISPLAY(Activity activity) {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        LinearLayout appearance=SettingsSection.add(layout,text("画面・文字・テーマ", "Layout, text and themes"),text("画面モード、行間、テーマ、本文の装飾", "Display mode, spacing, themes and text styling"),true);
        LinearLayout behavior=SettingsSection.add(layout,text("スレの操作・更新", "Thread controls and refresh"),text("コピー、読書位置", "Copying and reading position"),true);
        LinearLayout reload=LegacyAutoReload.supported(activity)
                ? SettingsSection.add(layout,text("自動リロード", "Auto reload"),text("更新間隔、スクロール、通知音", "Refresh interval, scrolling and notification sound"),true) : null;
        LinearLayout filters=SettingsSection.add(layout,text("ツールバー・絞り込み", "Toolbar and filters"),text("ボタン、人気レス、フィルターの表示", "Buttons, popular replies and filter presentation"),true);
        LinearLayout lists=SettingsSection.add(layout,text("スレ一覧・HOME・履歴の表示", "Thread lists, HOME and history"),text("並び順、表示するスレ、履歴タブ", "Ordering, thread visibility and history tabs"),true);
        LinearLayout search=SettingsSection.add(layout,text("スレ内検索・記者ID", "Thread search and reporter IDs"),text("検索対象と記者IDの表示・検索", "Search targets and reporter ID display/search"),true);
        ThreadSearchOptions.add(search,activity);
        SharedPreferences preferences = preferences(activity);
        LiveSettings settingsLive = new LiveSettings(preferences, () -> {});
        Switch fastUiAnimations = addSwitch(appearance, activity,
                text("画面切替のアニメーションを省略", "Skip screen transition animations"),
                SettingsProfiles.rowValue(preferences, FastUiAnimations.KEY, true));
        new LiveSettings(FeatureSwitches.prefs(activity), () -> {}).toggle(fastUiAnimations, FastUiAnimations.KEY);
        TextView fastUiAnimationsHelp = new TextView(activity);
        fastUiAnimationsHelp.setText(text(
                "オンにするとHOME・スレ・検索の画面切替のアニメーションを省略します。191／226／242共通で初期オンです。オフで標準の遷移に戻します。",
                "Skip HOME, thread and search screen transition animations on 191, 226 and 242. On by default. Turn off to restore native transitions."));
        fastUiAnimationsHelp.setTextSize(13);
        appearance.addView(fastUiAnimationsHelp);
        Switch threadTextLimit=addSwitch(appearance,activity,text("スレ内の文字サイズの上限を50にする", "Allow thread text sizes up to 50"),
                SettingsProfiles.rowValue(preferences,ThreadTextSizeLimit.KEY,true));
        threadTextLimit.setTag(SettingLinkEntry.KEY_TAG,ThreadTextSizeLimit.KEY);
        settingsLive.toggle(threadTextLimit,ThreadTextSizeLimit.KEY);
        TextView threadTextLimitHelp=new TextView(activity);
        threadTextLimitHelp.setText(text("本文とヘッダーの文字サイズを最大50まで選択できます。OFFではChMate標準の上限を使用します。", "Choose body and header text sizes up to 50. When off, use the ChMate default limit."));
        appearance.addView(threadTextLimitHelp);
        ThreadHeaderSize.addSettings(appearance, activity);
        Switch noteIndicators=addSwitch(lists,activity,"メモ済みレスの右下にアイコンを表示（タップで編集）",SettingsProfiles.prefs(activity).getBoolean(ResponseNoteIndicator.KEY,true));
        settingsLive.toggle(noteIndicators, ResponseNoteIndicator.KEY);
        Switch inheritDisplay=addSwitch(lists,activity,"レス順／ツリーを次に開くスレへ引き継ぐ",FeatureSwitches.enabled(ThreadDisplayInheritance.KEY,false));
        new LiveSettings(SettingsProfiles.prefs(activity),()->{}).toggle(inheritDisplay,ThreadDisplayInheritance.KEY);
        TextView inheritHelp=new TextView(activity);inheritHelp.setText("最後に選択した表示モードを、開き直したスレにも優先します。レスのタップ時の動作はChMate標準の共通設定を使用します。");lists.addView(inheritHelp);
        LiveSettings noteStyle=new LiveSettings(SettingsProfiles.prefs(activity),()->{});
        Spinner noteShape=addSpinner(lists,activity,"メモアイコンの形",new String[]{"メモ（標準）","鉛筆","ノート"},SettingsProfiles.prefs(activity).getInt("responseNoteIndicatorShape",0));
        noteStyle.choice(noteShape,"responseNoteIndicatorShape");
        Spinner noteColor=addSpinner(lists,activity,"メモアイコンの色",new String[]{"紫","青","赤","緑","白","黒"},0);
        int[] noteColors={0xff9575cd,0xff64b5f6,0xffef5350,0xff66bb6a,0xffffffff,0xff000000};
        int savedNoteColor=SettingsProfiles.prefs(activity).getInt("responseNoteIndicatorColor",0xff9575cd);
        for(int i=0;i<noteColors.length;i++)if(noteColors[i]==savedNoteColor)noteColor.setSelection(i);
        noteStyle.choice(noteColor,"responseNoteIndicatorColor",i->noteColors[i]);
        EditText noteSize=addTextField(lists,activity,"メモアイコンの大きさ（ID文字比％、50〜250）",Integer.toString(SettingsProfiles.prefs(activity).getInt("responseNoteIndicatorSize",100)));
        noteSize.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        noteStyle.number(noteSize,"responseNoteIndicatorSize",50,250);

        Switch homeNotes=addSwitch(lists,activity,"HOMEの3点メニューにメモを表示",SettingsProfiles.prefs(activity).getBoolean("homeResponseNotesMenu",true));
        settingsLive.toggle(homeNotes, "homeResponseNotesMenu", activity::invalidateOptionsMenu);
        Switch homeFold=addSwitch(lists,activity,"HOMEの★・ラベル・板名見出しをタップして開閉",
                SettingsProfiles.prefs(activity).getBoolean(HomeThreadOrder.FOLD_ON_TAP,true));
        homeFold.setTag(SettingLinkEntry.KEY_TAG,HomeThreadOrder.FOLD_ON_TAP);
        settingsLive.toggle(homeFold, HomeThreadOrder.FOLD_ON_TAP, () -> BrowsingHistory.refreshVisible(activity));
        TextView homeFoldHelp=new TextView(activity);
        homeFoldHelp.setText("板順の板名ラベルをタップすると、その板のスレ一覧を折りたたみ／表示します。");
        lists.addView(homeFoldHelp);
        Switch boardFoldLocation=addSwitch(lists,activity,"板名タップ切替を上部に表示（OFFで︙メニュー）",
                SettingsProfiles.prefs(activity).getBoolean(HomeBoardFoldLabels.TITLE_CONTROL,true));
        boardFoldLocation.setTag(SettingLinkEntry.KEY_TAG,HomeBoardFoldLabels.TITLE_CONTROL);
        settingsLive.toggle(boardFoldLocation, HomeBoardFoldLabels.TITLE_CONTROL, () -> {
            BrowsingHistory.refreshVisible(activity);activity.invalidateOptionsMenu();
        });
        Switch homeOrder=addSwitch(lists,activity,"HOMEのお気に入りの並び替え・固定を使う",SettingsProfiles.prefs(activity).getBoolean(HomeThreadOrder.ENABLED,true));
        homeOrder.setTag(SettingLinkEntry.KEY_TAG,HomeThreadOrder.ENABLED);
        settingsLive.toggle(homeOrder, HomeThreadOrder.ENABLED, activity::invalidateOptionsMenu);
        Switch cachedControls=addSwitch(search,activity,"取得済みスレ検索に追加の操作欄を表示",SettingsProfiles.prefs(activity).getBoolean(CachedWacchoiSearch.CONTROLS,true));
        cachedControls.setTag(SettingLinkEntry.KEY_TAG,CachedWacchoiSearch.CONTROLS);
        settingsLive.toggle(cachedControls, CachedWacchoiSearch.CONTROLS);
        Switch keywordMenu=addSwitch(lists,activity,"3点メニューに「キーワードの表示名を設定」を表示",SettingsProfiles.prefs(activity).getBoolean(HomeThreadOrder.KEYWORD_MENU,false));
        keywordMenu.setTag(SettingLinkEntry.KEY_TAG,HomeThreadOrder.KEYWORD_MENU);
        settingsLive.toggle(keywordMenu, HomeThreadOrder.KEYWORD_MENU, activity::invalidateOptionsMenu);
        SharedPreferences chMatePreferences = PreferenceManager.getDefaultSharedPreferences(activity);
        String chMateVersion = RuntimeVersion.get(activity);
        LiveSettings live = new LiveSettings(preferences, () -> {
            View decor = activity.getWindow().getDecorView();
            decor.requestLayout(); decor.invalidate();
        });
        Switch selectionPriority=addSwitch(behavior,activity,"テキスト選択メニューを優先する",SettingsProfiles.rowValue(preferences, SelectionMenuPriority.KEY, false));
        new LiveSettings(preferences,()->{}).toggle(selectionPriority,SelectionMenuPriority.KEY);
        TextView selectionPriorityHelp=new TextView(activity);
        selectionPriorityHelp.setText("文字選択中のコピー・全選択などを優先し、NGワード・Web検索・取得済みのスレから検索・共有を︙内へ移します。項目自体は削除しません。次に文字選択メニューを開いた時から適用します。初期はOFFです。端末のAndroidやキーボードによって標準項目の配置は変わります。");
        behavior.addView(selectionPriorityHelp);
        Switch directCopyMode=addSwitch(behavior,activity,"レス本文の長押しコピー",SettingsProfiles.rowValue(preferences, DirectCopyGesture.KEY, false));
        directCopyMode.setTag(SettingLinkEntry.KEY_TAG,DirectCopyGesture.KEY);
        live.toggle(directCopyMode,DirectCopyGesture.KEY);
        TextView directCopyHelp=new TextView(activity);
        directCopyHelp.setText("ONは本文を長押しして範囲選択、OFFは従来のレスメニューを開きます。ツールバーと同じ設定です。ChMate設定の「ジェスチャー」に追加した「長押しコピー ON／OFF」に操作を割り当てると、ジェスチャーを行うたびに切り替わります。初期はOFF・ジェスチャー未割り当てです。");
        behavior.addView(directCopyHelp);
        Switch directCopyAnchors = addSwitch(behavior, activity,
                text("長押しコピー中も >>番号の長押し操作を優先", "Keep native >>anchor long presses while copying"),
                SettingsProfiles.rowValue(preferences, "directCopyAnchors", true));
        Switch readingRecovery = addSwitch(behavior, activity,
                text("更新・画面切替時の読書位置を補助保存する", "Keep extra reading-position recovery"),
                ReadingPosition.enabled(preferences));
        TextView readingRecoveryHelp = new TextView(activity);
        readingRecoveryHelp.setText(text("ChMate標準とは別の位置保存です。初期状態はOFFです。WebサイトのリンクカードまたはXカード形式が有効な場合、未設定なら自動でONになります。手動で変更した設定を優先します。スレ切替が重い場合の切り分けにオフにできます。変更には再起動が必要です。標準の既読位置や保存済みログは削除しません。",
                "Additional position recovery, separate from ChMate. Initially off; when website or X cards are enabled, an unset value turns on automatically. A manual choice is kept. Restart required; native read positions and logs are kept."));
        behavior.addView(readingRecoveryHelp);
        live.toggle(readingRecovery, ReadingPosition.ENABLED);
        Switch topAlignShortThreads = null;
        if (supportsThreadListAlignment(activity)) {
            topAlignShortThreads = addSwitch(
                    appearance, activity,
                    text("レスが少ないスレを上詰めで表示", "Align short threads to the top"),
                    SettingsProfiles.rowValue(preferences, "topAlignShortThreads", false));
        }
        final Switch topAlignShortThreadsSwitch = topAlignShortThreads;
        EditText autoReloadIntervalField = null;
        if (reload != null) {
            if (LegacyAutoReload.supportsToggle(activity)) {
                live.toggle(addSwitch(reload, activity,
                        text("自動スクロールの長押しを191／226と同じ動作にする",
                                "Use 191/226-style long-press auto-scroll"),
                        legacyAutoReloadEnabled()), LegacyAutoReload.KEY);
                TextView modeHelp = new TextView(activity);
                modeHelp.setText(text("オンでは191／226と同じく、スクロール中も更新タイマーを動かします。この設定・通知音・スクロールしない設定の3つをオフにすると、242標準の長押し動作に戻ります。",
                        "When on, the refresh timer runs while scrolling, as in 191/226. Turn off this switch, the notification sound and keep-position switches to use 242's standard long-press behavior."));
                reload.addView(modeHelp);
                live.toggle(addSwitch(reload, activity,
                        text("自動リロードの新着時にスクロールしない",
                                "Keep the current position when auto-reload finds new replies"),
                        SettingsProfiles.rowValue(preferences, LegacyAutoReload.NO_FOLLOW, false)), LegacyAutoReload.NO_FOLLOW);
            }
            autoReloadIntervalField = addTextField(reload, activity,
                    text("自動リロードの最小間隔（秒、10〜1800）", "Minimum auto-reload interval (seconds, 10–1800)"),
                    Integer.toString(autoReloadIntervalSeconds()));
            autoReloadIntervalField.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
            TextView autoReloadHelp = new TextView(activity);
            autoReloadHelp.setText(text("自動スクロールを長押しで開始／停止。スクロール中も前回の取得時刻から間隔を計り、更新します。新着がない更新が続くと間隔が延びます。画面を離れると停止します。",
                    "Long-press auto-scroll to start/stop. The refresh timer runs from the last completed load, including while scrolling. Repeated empty updates increase the interval. Leaving the screen stops it."));
            reload.addView(autoReloadHelp);
            addAutoReloadSoundSettings(reload,activity,preferences,live);
        }
        final EditText autoReloadInterval = autoReloadIntervalField;
        String[] titleSpacingChoices = new String[21];
        for (int index = 0; index < titleSpacingChoices.length; index++)
            titleSpacingChoices[index] = (100 + index * 5) + "%";
        final int initialThreadTitleSpacing = threadTitleSpacingPercent();
        Spinner threadTitleSpacing = addSpinner(appearance, activity,
                text("スレ一覧のタイトル行間（標準に対する割合）", "Thread-list title line spacing (relative to default)"),
                titleSpacingChoices, (initialThreadTitleSpacing - 100) / 5);

        ToolbarIcons.addSettingsButton(filters, activity);
        PopularReplies.addSettings(filters,activity);
        LinearLayout filterCatalog=new LinearLayout(activity);filterCatalog.setOrientation(LinearLayout.VERTICAL);
        filterCatalog.setTag(SettingsSection.CATALOG_ONLY_TAG,true);filters.addView(filterCatalog);
        QuickFilterOptions.addSettings(filterCatalog,activity);
        QuickFilterOptions.addToolbarEntry(filters,activity);
        LinearLayout listImages=SettingsSection.add(lists,"スレ一覧画像表示","表示設定と登録画像の扱い",true);
        ThreadListThumbnailSettings.addSettings(listImages, activity);
        android.widget.Spinner registeredThumbs=new LiveSettings.Choice(activity);
        registeredThumbs.setContentDescription("Haiagaru NG画像をスレ一覧にも適用");
        TextView registeredThumbsLabel=new TextView(activity);
        registeredThumbsLabel.setText("Haiagaru NG画像をスレ一覧にも適用（標準Image NGとは別）");
        listImages.addView(registeredThumbsLabel);
        registeredThumbs.setAdapter(new android.widget.ArrayAdapter<>(activity,android.R.layout.simple_spinner_dropdown_item,
                new String[]{"そのまま表示","画像だけを非表示","スレを非表示","画像にモザイク"}));
        registeredThumbs.setSelection(Math.max(0,Math.min(3,SettingsProfiles.rowValue(preferences, ThreadListThumbnail.REGISTERED_ACTION, 0))));
        live.choice(registeredThumbs,ThreadListThumbnail.REGISTERED_ACTION);
        listImages.addView(registeredThumbs);
        HomeSelectionBar.addSettings(lists,activity);
        Switch historyRefreshTargets=addSwitch(lists,activity,
                text("履歴ポップアップに「更新対象」タブを表示", "Show refresh targets in the history popup"),
                SettingsProfiles.rowValue(preferences, RefreshTargetHistory.VISIBLE_KEY, false));
        HistoryPopupOptions.addSettings(lists,activity);
        Switch compactFilters = null;
        if (QuickFilterToolbar.supported(activity)) {
            compactFilters = addSwitch(filters, activity,
                    "上部フィルタを表示しない（ツールバーの「フィルタ」は利用できます）",
                    SettingsProfiles.rowValue(preferences, "compactQuickFilters", false));
        }
        final Switch compactQuickFiltersSwitch = compactFilters;
        Switch keepFilterPosition = addSwitch(filters, activity,
                "フィルタ切り替え時に表示位置を維持する（対象外のレスは近くのレスへ移動）",
                SettingsProfiles.rowValue(preferences, "keepQuickFilterPosition", false));

        Button hiddenUnreadThreads = new Button(activity);
        hiddenUnreadThreads.setText(text("一覧で非表示にしたスレ", "Threads hidden from Unread"));
        hiddenUnreadThreads.setOnClickListener(view -> UnreadThreadVisibility.manage(activity));
        lists.addView(hiddenUnreadThreads);
        TextView hiddenUnreadHelp = new TextView(activity);
        hiddenUnreadHelp.setText(text("スレタイトルの長押しから、そのスレをHOMEの未読一覧や書き込み履歴で非表示にできます。ここから再表示できます。",
                "Hide a thread from Home’s Unread list through its title menu. Restore it here."));
        lists.addView(hiddenUnreadHelp);

        final boolean initialHideNgThreadGroup = hideNgThreadGroup();
        Switch hideDroppedThreadsSwitch=addSwitch(lists,activity,
                "未読・履歴・スレのタブでDAT落ちスレを非表示（ログは削除しない）",
                SettingsProfiles.rowValue(preferences, HiddenDroppedThreads.KEY, false));
        Switch threadVisibility=addSwitch(lists,activity,UnreadThreadVisibility.SETTING,UnreadThreadVisibility.enabled());
        new LiveSettings(FeatureSwitches.prefs(activity), BrowsingHistory::refreshThreadVisibility)
                .toggle(threadVisibility,UnreadThreadVisibility.ENABLED);
        Switch tabSortMemory=addSwitch(lists,activity,HomeTabSort.SETTING,HomeTabSort.enabled());
        new LiveSettings(FeatureSwitches.prefs(activity), () -> {})
                .toggle(tabSortMemory,HomeTabSort.ENABLED);
        Switch deleteReadLongPress = addSwitch(behavior, activity,
                text("更新ボタン長押しで既読スレを削除", "Delete read threads by long-pressing Refresh"),
                SettingsProfiles.rowValue(preferences, DeleteReadThreads.LONG_PRESS_KEY, true));
        Switch hideNgThreadGroupSwitch = addSwitch(lists, activity,
                text("スレ一覧の最下部にあるNGグループを非表示", "Hide the NG group at the bottom of thread lists"),
                initialHideNgThreadGroup);
        Switch readThreadsFirst = null;
        // Keep the same entry point across the supported versions, in addition
        // to their native board display controls. Both use ReadThreadsFirst.KEY.
        if ("0.8.10.191 dev".equals(chMateVersion) || "0.8.10.226 dev".equals(chMateVersion)
                || "0.8.10.241".equals(chMateVersion) || "0.8.10.242 dev".equals(chMateVersion)
                || "0.8.10.243 dev".equals(chMateVersion)) {
            readThreadsFirst = addSwitch(lists, activity,
                    text("板のスレ一覧で既読スレを上に", "Show read threads first in board lists"),
                    ReadThreadsFirst.enabled());
        }
        final Switch readThreadsFirstSwitch = readThreadsFirst;
        if (readThreadsFirstSwitch != null) {
            readThreadsFirstSwitch.setOnCheckedChangeListener((button, checked) -> {
                if (checked) ReadThreadsFirst.chooseScope(activity);
            });
        }
        Switch edgeReporterId = addSwitch(
                search,
                activity,
                text(EdgeReporterOptions.MENU_LABEL, "Edge reporter IDs: long press / NG Threads"),
                EdgeReporterOptions.menu()
        );
        Switch edgeReporterBoardList=addSwitch(search,activity,
                text(EdgeReporterOptions.BOARD_LABEL,"Edge reporter IDs: board thread list"),EdgeReporterOptions.board());
        Switch reporterSearchEnabled = addSwitch(search, activity,
                ReporterSearchUi.SETTING, ReporterSearchUi.enabled());
        Switch kenmoTitle=addSwitch(search,activity,KenmoArchiveSearch.TITLE_SETTING,KenmoArchiveSearch.titleEnabled());
        Switch kenmoId=addSwitch(search,activity,KenmoArchiveSearch.ID_SETTING,KenmoArchiveSearch.idEnabled());
        kenmoTitle.setTag(SettingsSection.KEYWORDS_TAG,ReporterSearchUi.SEARCH_WORDS);
        kenmoId.setTag(SettingsSection.KEYWORDS_TAG,ReporterSearchUi.SEARCH_WORDS);
        new LiveSettings(FeatureSwitches.prefs(activity), () -> {}).toggle(kenmoTitle,KenmoArchiveSearch.TITLE_ENABLED);
        new LiveSettings(FeatureSwitches.prefs(activity), () -> {}).toggle(kenmoId,KenmoArchiveSearch.ID_ENABLED);
        new LiveSettings(FeatureSwitches.prefs(activity), () -> {}).toggle(edgeReporterId, EdgeReporterOptions.MENU);
        new LiveSettings(FeatureSwitches.prefs(activity), () -> {}).toggle(edgeReporterBoardList, EdgeReporterOptions.BOARD);
        Button reporterSearch = new Button(activity);
        reporterSearch.setText(ReporterSearchUi.ACTION);
        reporterSearch.setTag(SettingsSection.KEYWORDS_TAG, ReporterSearchUi.SEARCH_WORDS);
        reporterSearchEnabled.setTag(SettingsSection.KEYWORDS_TAG, ReporterSearchUi.SEARCH_WORDS);
        reporterSearch.setOnClickListener(v -> ReporterSearchUi.show(activity, null));
        search.addView(reporterSearch);
        Runnable updateReporterSearch = () -> reporterSearch.setVisibility(
                ReporterSearchUi.enabled() ? View.VISIBLE : View.GONE);
        updateReporterSearch.run();
        new LiveSettings(FeatureSwitches.prefs(activity), updateReporterSearch)
                .toggle(reporterSearchEnabled, ReporterSearchUi.ENABLED);
        TextView reporterHelp=new TextView(activity);
        reporterHelp.setText("長押し・NG追加・Threadsと、板を開いたスレ一覧への表示を別々に設定できます。既存の設定は両方へ引き継ぎます。表示を変えた後は一覧を開き直してください。未取得の記者IDは板を更新すると反映されます。");search.addView(reporterHelp);

        TextView reporterIdParts = new TextView(activity);
        reporterIdParts.setText("上4桁：ASN/Tinker Level/UA + 週次seed　毎週木曜9時更新\n"
                + "下4桁：author_id_seed/板/Reduced IP + 日次seed　毎日0時更新");
        search.addView(reporterIdParts);

        PosterHighlight.addSettingsButton(appearance, activity);
        if (StringReplacement.supported(activity)) {
            Switch replacementEnabled = addSwitch(appearance, activity, "本文の文字列置換を有効にする",
                    StringReplacement.prefs(activity).getBoolean("enabled", false));
            new LiveSettings(StringReplacement.prefs(activity), () -> {}).toggle(replacementEnabled, "enabled",
                    () -> StringReplacement.setEnabled(activity, replacementEnabled.isChecked()));
            Button replaceStrings = new Button(activity);
            replaceStrings.setText("本文の文字列置換（外部TXT）");
            replaceStrings.setOnClickListener(v -> activity.startActivity(
                    new Intent(activity, ReplacementSettingsActivity.class)));
            appearance.addView(replaceStrings, rowParams(activity));
        }


        Button keywordLabels=new Button(activity);keywordLabels.setText("キーワードの表示名を設定");
        keywordLabels.setOnClickListener(v->DisplayNames.showKeywords(activity));layout.addView(keywordLabels);
        live.toggle(directCopyAnchors,"directCopyAnchors");
        live.toggle(topAlignShortThreadsSwitch,"topAlignShortThreads");
        live.number(autoReloadInterval,"autoReloadInterval",10,1800);
        live.choice(threadTitleSpacing,"threadTitleSpacingPercent",i->100+i*5);
        LinearLayout titleMenu=SettingsSection.add(layout,"スレタイトル長押しの追加項目","表示する項目を選択",true);
        String[] titleKeys={ThreadTitleActions.SHOW_REFRESH,ThreadTitleActions.SHOW_WATCH,ThreadTitleActions.SHOW_REPORTER};
        String[] titleLabels={"「更新対象に含む」を表示","「このスレの新着通知」を表示","「記者IDをコピー」を表示"};
        for(int i=0;i<titleKeys.length;i++)live.toggle(addSwitch(titleMenu,activity,titleLabels[i],preferences.getBoolean(titleKeys[i],true)),titleKeys[i]);
        TextView refreshTargetHelp = new TextView(activity);
        refreshTargetHelp.setText("「更新対象に含む」は、板・スレを手動更新するときにこのスレの本文も取得します。ChMateのお気に入り（★）や巡回設定は別に管理されます。HOMEのラベル移動や並び替えで★は変わりません。");
        titleMenu.addView(refreshTargetHelp);
        live.toggle(addSwitch(titleMenu,activity,"エッヂのスレタイトル＋URLコピーに記者IDを含める",SettingsProfiles.rowValue(preferences, EdgeReporterOptions.COPY_SUFFIX, true)),EdgeReporterOptions.COPY_SUFFIX);
        live.toggle(addSwitch(filters,activity,
                "コピー・選択をHaiagaruポップアップで表示する",
                ResponseMultiSelection.useHaiagaruCopyPopup(activity)),ResponseMultiSelection.COPY_POPUP);
        live.toggle(compactQuickFiltersSwitch,"compactQuickFilters");
        live.toggle(keepFilterPosition,"keepQuickFilterPosition");
        live.toggle(deleteReadLongPress, DeleteReadThreads.LONG_PRESS_KEY);
        live.toggle(hideNgThreadGroupSwitch,"hideNgThreadGroup");
        if ("0.8.10.191 dev".equals(chMateVersion) || "0.8.10.226 dev".equals(chMateVersion)
                || "0.8.10.242 dev".equals(chMateVersion))
            ShortThreadFilter.settings(lists, activity, preferences);
        live.toggle(hideDroppedThreadsSwitch,HiddenDroppedThreads.KEY);
        live.toggle(historyRefreshTargets,RefreshTargetHistory.VISIBLE_KEY);
        Switch excludeHiddenNgUnread=addSwitch(lists,activity,"非表示NGのレスを未読件数に含めない",SettingsProfiles.rowValue(preferences, HiddenNgUnread.KEY, false));
        live.toggle(excludeHiddenNgUnread,HiddenNgUnread.KEY);
        Switch excludeHiddenNgNew=addSwitch(lists,activity,"スレ更新後の「新着件数」から非表示NGのレスを除く",SettingsProfiles.rowValue(preferences, HiddenNgUnread.NEW_ARRIVAL_KEY, false));
        live.toggle(excludeHiddenNgNew,HiddenNgUnread.NEW_ARRIVAL_KEY);
        TextView unreadNgHelp=new TextView(activity);unreadNgHelp.setText("上の設定はHOME・スレ一覧の未読件数が対象です。下の設定は今回のスレ更新後に表示する新着件数だけが対象で、既読位置は変えません。取得して透明あぼーん判定できたレスだけを除外します。変更後はスレを開き直してください。");lists.addView(unreadNgHelp);
        Switch hideDroppedDrafts=addSwitch(lists,activity,
                text("DAT落ちスレの下書きを非表示", "Hide drafts for dropped threads"),
                SettingsProfiles.rowValue(preferences, HiddenDroppedThreads.DRAFTS, false));
        Switch hideDroppedSent=addSwitch(lists,activity,
                text("DAT落ちスレの送信済み・書き込み先を非表示", "Hide sent posts and destinations for dropped threads"),
                SettingsProfiles.rowValue(preferences, HiddenDroppedThreads.SENT, false));
        TextView droppedPostsHelp=new TextView(activity);
        droppedPostsHelp.setText(text("HOMEの「下書き／送信済み」に適用します。下書きと送信済みは個別に変更できます。本文・履歴・DATは削除せず、オフで再表示します。判定できないスレと新規スレ作成の下書きは表示を維持します。",
                "Applies to HOME drafts/sent posts independently. Content and history remain stored; turn off to show them again. Unconfirmed threads and drafts for new threads stay visible."));
        lists.addView(droppedPostsHelp);
        live.toggle(hideDroppedDrafts,HiddenDroppedThreads.DRAFTS);
        live.toggle(hideDroppedSent,HiddenDroppedThreads.SENT);
        live.toggle(readThreadsFirstSwitch,"readThreadsFirst",Haiagaru::refreshBoardListAfterReadSortChange);
        live.toggle(edgeReporterId,"edgeReporterId");
        live.toggle(edgeReporterBoardList,EdgeReporterOptions.BOARD);
        return layout;
    }

    private static LinearLayout settingsTHEME(Activity activity) {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        if (NativeThemeSync.supported(activity)) {
            SharedPreferences settings = FeatureSwitches.prefs(activity);
            LiveSettings live = new LiveSettings(settings, () -> {
                View decor = activity.getWindow().getDecorView();
                decor.requestLayout(); decor.invalidate();
            });
            NativeThemeSync.addControls(activity, layout, live);
            MaterialYouThemes.addSettings(activity, layout);
        }
        Button importThemes = new Button(activity);
        importThemes.setText(text("自作テーマをファイル／フォルダから取り込み・削除", "Import / delete custom themes from files / folder"));
        importThemes.setOnClickListener(view -> activity.startActivity(new Intent(activity, ThemeImportActivity.class)));
        layout.addView(importThemes);
        return layout;
    }

    private static LinearLayout settingsPOSTING(Activity activity) {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        SharedPreferences preferences = preferences(activity);
        ExpertSettings.addBackgroundPosting(layout, activity, preferences);
        SharedPreferences chMatePreferences = PreferenceManager.getDefaultSharedPreferences(activity);
        LiveSettings live = new LiveSettings(preferences, () -> {
            View decor = activity.getWindow().getDecorView();
            decor.requestLayout(); decor.invalidate();
        });
        Switch threadCommands = addSwitch(layout, activity,
                text("スレ立てコマンドの候補を表示", "Show thread creation command suggestions"),
                SettingsProfiles.rowValue(preferences, "threadCommandsEnabled", true));
        live.toggle(threadCommands, "threadCommandsEnabled");
        Switch postingLimits=addSwitch(layout,activity,
                text("投稿上限・残り文字数・行数・1行上限を表示", "Show posting limits and remaining length"),
                SettingsProfiles.rowValue(preferences, PostEditorLimits.KEY, true));
        live.toggle(postingLimits,PostEditorLimits.KEY);
        live.toggle(addSwitch(layout,activity,text("投稿上限を超えた入力を赤色で表示", "Highlight text beyond posting limits"),SettingsProfiles.rowValue(preferences,PostEditorLimits.HIGHLIGHT,true)),PostEditorLimits.HIGHLIGHT);
        if (Arrays.asList("0.8.10.191 dev", "0.8.10.226 dev", "0.8.10.242 dev").contains(RuntimeVersion.get(activity))) {
            live.toggle(addSwitch(layout, activity, HIDE_DEVICE_INFO_ONLY_WARNING_LABEL,
                    SettingsProfiles.rowValue(preferences, HIDE_DEVICE_INFO_ONLY_WARNING, true)),
                    HIDE_DEVICE_INFO_ONLY_WARNING);
            TextView deviceInfoWarningHelp = new TextView(activity);
            deviceInfoWarningHelp.setText(HIDE_DEVICE_INFO_ONLY_WARNING_HELP);
            layout.addView(deviceInfoWarningHelp);
        }
        TextView postingLimitsHelp=new TextView(activity);
        postingLimitsHelp.setText(text("板設定からスレタイ・本文・行数・1行の上限を取得し、超えた部分を赤色で表示します。1行は改行までとして判定します。バイト制限の板はバイト数で判定します。使用量/上限を1行で表示します（字＝文字、B＝バイト、?＝上限未取得）。狭い画面では横にスクロールできます。カウンターの長押しで再取得でき、上限表示と赤色表示はそれぞれ切り替えられます。",
                "Reads board limits and highlights excess text in red. Byte-limited boards use their posting byte count. The single-line counters show used/maximum (B = bytes, ? = unknown). Scroll horizontally on narrow screens. Long-press to refresh. Counters and red highlights can be switched independently."));
        layout.addView(postingLimitsHelp);
        Switch threadNames=addSwitch(layout,activity,
                text("名前欄をスレごとに保存する", "Remember posting names per thread"),
                SettingsProfiles.rowValue(preferences, ThreadPostingNames.ENABLED, false));
        live.toggle(threadNames,ThreadPostingNames.ENABLED);
        TextView threadNamesHelp=new TextView(activity);
        threadNamesHelp.setText(text("次に書き込み画面を開くときから適用します。未保存のスレは空欄で開きます。オフと新規スレ立ては従来の板ごとの動作です。通常版ChMateには引き継ぎません。", "Applies when opening the next editor. Unsaved threads start blank. Off and new-thread creation keep native board behavior. Names are not passed to stock ChMate."));
        layout.addView(threadNamesHelp,rowParams(activity));
        String[][] menuOptions = {
                {"showPostingSettingLinks", text("書き込みメニューに「設定リンクを作成」を表示", "Show Create setting link in the posting menu")},
                {"showClipboardHistoryMenu", text("メニューに「コピー履歴・分類」を表示", "Show clipboard history in the menu")},
                {"showUploadHostMenu", text("メニューに「アップロード先を変更」を表示", "Show upload destination in the menu")},
                {"showExternalBoardAuthMenu", text("メニューに「外部板の認証ページ」を表示", "Show external board authentication in the menu")}
        };
        for (String[] option : menuOptions) {
            Switch toggle = addSwitch(layout, activity, option[1],
                    preferences.getBoolean(option[0], "showExternalBoardAuthMenu".equals(option[0])));
            live.toggle(toggle, option[0]);
        }
        TextView menuDescription = new TextView(activity);
        menuDescription.setText(text("オフにした項目は、次にメニューを開くと非表示になります。機能自体や認証が必要な際の案内は無効になりません。",
                "Disabled entries are hidden the next time the menu opens. Features and authentication prompts remain available."));
        menuDescription.setTextSize(13);
        layout.addView(menuDescription, rowParams(activity));
        StockChmatePosting.addSettingsButton(layout, activity);
        Spinner stockDisplayMode=addSpinner(layout,activity,
                text("通常版ChMateの書き込み画面", "Stock ChMate posting display"),
                new String[]{text("全画面", "Full screen"),text("ポップアップダイアログ", "Popup dialog")},
                SettingsProfiles.rowValue(preferences, StockChmatePosting.DISPLAY_MODE, 1)==0?0:1);
        live.choice(stockDisplayMode,StockChmatePosting.DISPLAY_MODE);
        Switch stockAlways=addSwitch(layout,activity,"常に通常版ChMateで書き込む",
                SettingsProfiles.rowValue(preferences, StockChmatePosting.ALWAYS, false));
        live.toggle(stockAlways,StockChmatePosting.ALWAYS);
        Switch futabaOfficial = addSwitch(layout, activity, "ふたば img／may の公式投稿ページを開く",
                SettingsProfiles.rowValue(preferences, FutabaPostingPopup.OFFICIAL, true));
        live.toggle(futabaOfficial, FutabaPostingPopup.OFFICIAL);
        Switch futabaDirect = addSwitch(layout, activity, "ふたば img／may の書き込み専用ビューアを直接開く",
                SettingsProfiles.rowValue(preferences, FutabaPostingPopup.DIRECT, true));
        live.toggle(futabaDirect, FutabaPostingPopup.DIRECT);
        Button futabaPosting = new Button(activity);
        futabaPosting.setText("ふたばの書き込み専用ビューアを開く");
        futabaPosting.setOnClickListener(view -> FutabaPostingPopup.openFromSettings(activity));
        layout.addView(futabaPosting);
        Switch stockMenu=addSwitch(layout,activity,
                text("書き込み画面の「︙」に「通常版ChMateで書き込む」を追加", "Add stock ChMate posting to the posting overflow menu"),
                SettingsProfiles.rowValue(preferences, StockChmatePosting.SHOW_MENU, true));
        live.toggle(stockMenu,StockChmatePosting.SHOW_MENU);
        Switch stockSkipConfirm=addSwitch(layout,activity,
                text("通常版ChMateへ渡す確認を省略する", "Skip confirmation before handing off to stock ChMate"),
                SettingsProfiles.rowValue(preferences, StockChmatePosting.SKIP_CONFIRM, false));
        live.toggle(stockSkipConfirm,StockChmatePosting.SKIP_CONFIRM);
        Switch stockLongPress=addSwitch(layout,activity,
                text("書き込みボタンの長押しで通常版ChMateを開く", "Long-press the write button to open stock ChMate"),
                SettingsProfiles.rowValue(preferences, StockChmatePosting.LONG_PRESS, false));
        live.toggle(stockLongPress,StockChmatePosting.LONG_PRESS);
        TextView stockLongPressHelp=new TextView(activity);
        stockLongPressHelp.setText(text("オフは従来どおりWebで開きます。ツールバーの「標準アプリで書き込むを開く」からも利用できます。本文・スレタイを渡す場合は、書き込み画面の「通常版ChMateで書き込む」を使ってください。", "Off keeps the native web action. You can also add Open posting in the standard app to the toolbar. Use the posting-screen menu to hand off a composed draft."));
        layout.addView(stockLongPressHelp,rowParams(activity));
        String[] postSizeChoices = new String[29];
        postSizeChoices[0] = text("標準（ChMateの既定値）", "Default (ChMate)");
        for (int index = 1; index < 28; index++)
            postSizeChoices[index] = (index + 9) + " sp";
        postSizeChoices[28] = text("その他（任意のサイズ）", "Other (custom size)");
        final float initialPostSize = postEditorTextSizeSp();
        Spinner postEditorTextSize = addSpinner(layout, activity,
                text("書き込み画面の文字サイズ（本文・名前・メール・スレタイ）", "Posting text size (body, name, email, title)"),
                postSizeChoices, PostEditorSizeValue.choice(initialPostSize));
        postEditorTextSize.setTag(SettingLinkEntry.KEY_TAG, "postEditorCustomTextSizeSp");
        SettingsProfiles.observeRowSetting("postEditorCustomTextSizeSp", initialPostSize, 0f);
        LinearLayout customPostSizeRow = new LinearLayout(activity);
        customPostSizeRow.setOrientation(LinearLayout.VERTICAL);
        layout.addView(customPostSizeRow);
        EditText customPostSize = addTextField(customPostSizeRow, activity,
                text("任意の文字サイズ（1〜200sp、小数可）", "Custom text size (1–200sp, decimals allowed)"),
                Float.toString(initialPostSize == 0 ? 16 : initialPostSize));
        customPostSize.setTag(SettingLinkEntry.KEY_TAG,"postEditorCustomTextSizeSp");
        customPostSize.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        customPostSizeRow.setVisibility(PostEditorSizeValue.choice(initialPostSize) == 28 ? View.VISIBLE : View.GONE);
        postEditorTextSize.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                customPostSizeRow.setVisibility(position == 28 ? View.VISIBLE : View.GONE);
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });


        int ipWarningNetworks=SettingsProfiles.rowValue(preferences, PostingIpWarning.KEY, 0)&3;
        Switch repeatPostNotice = addSwitch(layout, activity,
                text("連投防止で投稿が中止されたときにダイアログを表示", "Show a dialog when a repeat post is blocked"),
                SettingsProfiles.rowValue(preferences, RepeatPostNotice.KEY, true));
        repeatPostNotice.setTag(SettingLinkEntry.KEY_TAG, RepeatPostNotice.KEY);
        live.toggle(repeatPostNotice, RepeatPostNotice.KEY);
        final String wifiIpWarningKey="postingIpWarningWifi", mobileIpWarningKey="postingIpWarningMobile";
        Switch ipWifiWarning=addSwitch(layout,activity,
                text("IP表示スレへの書き込み前に警告（Wi-Fi）", "Warn before posting in IP-visible threads (Wi-Fi)"),(ipWarningNetworks&1)!=0);
        Switch ipMobileWarning=addSwitch(layout,activity,
                text("IP表示スレへの書き込み前に警告（モバイル回線）", "Warn before posting in IP-visible threads (mobile)"),(ipWarningNetworks&2)!=0);
        ipWifiWarning.setTag(SettingLinkEntry.KEY_TAG,wifiIpWarningKey);
        ipMobileWarning.setTag(SettingLinkEntry.KEY_TAG,mobileIpWarningKey);
        SettingsProfiles.defaultValue(wifiIpWarningKey,false);
        SettingsProfiles.defaultValue(mobileIpWarningKey,false);
        SettingsProfiles.observeRowSetting(wifiIpWarningKey,ipWifiWarning.isChecked(),false);
        SettingsProfiles.observeRowSetting(mobileIpWarningKey,ipMobileWarning.isChecked(),false);
        Runnable saveIpWarnings=()->{
            preferences.edit().putInt(PostingIpWarning.KEY,(ipWifiWarning.isChecked()?1:0)|(ipMobileWarning.isChecked()?2:0)).apply();
            SettingsProfiles.observeRowValue(wifiIpWarningKey,ipWifiWarning.isChecked());
            SettingsProfiles.observeRowValue(mobileIpWarningKey,ipMobileWarning.isChecked());
        };
        ipWifiWarning.setOnCheckedChangeListener((button,checked)->saveIpWarnings.run());
        ipMobileWarning.setOnCheckedChangeListener((button,checked)->saveIpWarnings.run());
        ipWifiWarning.setEnabled(PostingIpWarning.supported(activity));
        ipMobileWarning.setEnabled(PostingIpWarning.supported(activity));
        TextView ipPostHelp = new TextView(activity);
        ipPostHelp.setText(text("IP表示のあるスレへ送信する前に、戻る／書き込むを選べます。初期は警告なしです。モバイル回線での書き込み指定を優先します。保存済みレスやVPNなどでIP表示・回線を判定できない場合も確認します。",
                "Confirm or cancel before submitting to an IP-visible thread. Initially off. The editor's mobile routing choice takes priority. Also confirms when cached posts or VPN routing cannot establish IP visibility or the network."));
        ipPostHelp.setTextSize(13);layout.addView(ipPostHelp,rowParams(activity));
        if(!PostingIpWarning.supported(activity))ipPostHelp.setText(text("IP表示の投稿確認は191・226・242に対応しています。", "IP-visible posting confirmation supports 191, 226 and 242."));
        Switch refreshCellularNetwork = addSwitch(
                layout,
                activity,
                text("投稿時にモバイル回線を再取得する", "Refresh the cellular network before posting"),
                SettingsProfiles.rowValue(preferences, "refreshCellularNetwork", true)
        );
        Switch beLogoutAfterThread = addSwitch(layout, activity,
                text("5chのスレ立て時にBEへ自動ログイン／成功後ログアウト", "Automatically log in to BE for a 5ch thread and log out after success"),
                SettingsProfiles.rowValue(preferences, BeAutoLogout.KEY, false));
        live.toggle(beLogoutAfterThread, BeAutoLogout.KEY);
        TextView beLogoutDescription = new TextView(activity);
        beLogoutDescription.setText(text("保存済みのBE情報を使い、スレ立て送信直前だけ自動ログインします。認証失敗時は送信しません。成功後にログアウトします。スレ立て失敗時は再試行用にログインを維持します。通常レスでは自動ログインしません。ログアウト完了を確認してから次の投稿をしてください。",
                "Uses saved BE credentials immediately before creating a thread; authentication failure stops submission. Logs out after success, but retains login after failed creation for retry. Replies never trigger automatic login. Wait for logout confirmation before posting again."));
        beLogoutDescription.setTextSize(13);layout.addView(beLogoutDescription, rowParams(activity));
        TextView refreshCellularNetworkDescription = new TextView(activity);
        refreshCellularNetworkDescription.setText(text(
                "ON（推奨）では、古いNetwork IDを使わず投稿前にセルラー回線を再要求します。"
                        + " OFFにするとChMate本来の接続選択へ戻ります。",
                "ON (recommended) requests a fresh cellular network before posting instead of reusing "
                        + "a stale Network ID. OFF restores ChMate's original selection."
        ));
        refreshCellularNetworkDescription.setTextSize(13);
        layout.addView(refreshCellularNetworkDescription, rowParams(activity));
        Switch bypassPostPreflight = addSwitch(
                layout,
                activity,
                text("投稿前の本文チェックを無効化",
                        "Disable the local post body check"),
                SettingsProfiles.rowValue(preferences, "bypassPostPreflight", true)
        );
        TextView bypassPostPreflightDescription = new TextView(activity);
        bypassPostPreflightDescription.setText(text(
                "ONにすると、空欄・端末情報のみかどうかの判定を投稿先サーバーに任せます。"
                        + " 誤判定される場合はON、ChMate本来の確認を使う場合はOFFにしてください。",
                "When enabled, empty-body and device-info-only validation is left to the server. "
                        + "Enable this if ChMate rejects non-empty text; disable it to restore ChMate's check."
        ));
        bypassPostPreflightDescription.setTextSize(13);
        layout.addView(bypassPostPreflightDescription, rowParams(activity));


        Runnable saveSize=()->{
         int index=postEditorTextSize.getSelectedItemPosition();
         float size=index==0?0:index==28?PostEditorSizeValue.parse(value(customPostSize)):index+9;
         if(size<0){customPostSize.setError("1〜200");return;}
         customPostSize.setError(null);preferences.edit().putFloat("postEditorCustomTextSizeSp",size).apply();
         SettingsProfiles.observeRowValue("postEditorCustomTextSizeSp",size);
        };
        live.choice(postEditorTextSize,saveSize);LiveSettings.watch(customPostSize,saveSize);
        live.toggle(refreshCellularNetwork,"refreshCellularNetwork");
        live.toggle(bypassPostPreflight,"bypassPostPreflight");
        return layout;
    }

    private static LinearLayout settingsADVANCED(Activity activity) {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        LinearLayout cookies = SettingsSection.add(layout, text("5chの投稿・Cookie", "5ch posting and cookies"),
                text("投稿時の案内、板別Cookie、MonaKey", "Posting help, board-specific cookies and MonaKey"), true);
        LinearLayout transport = SettingsSection.add(layout, text("URL・接続方式", "URLs and connections"),
                text("5ch.ioへの変換、HTTPS、User-Agent", "5ch.io conversion, HTTPS and User-Agent"), true);
        LinearLayout refresh = SettingsSection.add(layout, text("板・スレの取得", "Board and thread fetching"),
                text("191の取得設定", "Fetching options for 191"), true);
        LinearLayout diagnostics = SettingsSection.add(layout, text("診断", "Diagnostics"),
                text("クラッシュ報告と詳細な識別情報", "Crash reports and advanced identifiers"), true);
        Button crashReporting = new Button(activity);
        CrashReportDelivery.bindSetting(activity, crashReporting);
        diagnostics.addView(crashReporting);
        SharedPreferences preferences = preferences(activity);
        SharedPreferences chMatePreferences = PreferenceManager.getDefaultSharedPreferences(activity);
        String chMateVersion = RuntimeVersion.get(activity);
        LiveSettings live = new LiveSettings(preferences, () -> {
            View decor = activity.getWindow().getDecorView();
            decor.requestLayout(); decor.invalidate();
        });
        Switch viewingUa = addSwitch(transport,activity,text("User-Agentを変更する","Change User-Agent"),
                SettingsProfiles.rowValue(preferences, BrowserUaTemplates.ENABLED, false));
        Button uaTemplate = new Button(activity);transport.addView(uaTemplate);
        TextView selectedUa = new TextView(activity);selectedUa.setTextIsSelectable(true);transport.addView(selectedUa);
        Runnable updateUa=()->{
            String saved=preferences.getString("userAgent",BrowserUaTemplates.DEFAULT);
            boolean enabled=SettingsProfiles.rowValue(preferences, BrowserUaTemplates.ENABLED, false);
            uaTemplate.setText("UAテンプレート："+BrowserUaTemplates.selectedLabel(saved));
            selectedUa.setText((enabled?"適用中：":"変更OFF・保存中：")+BrowserUaTemplates.selectedLabel(saved)
                    +"\n"+BrowserUaTemplates.resolve(saved));
        };
        updateUa.run();
        live.toggle(viewingUa,BrowserUaTemplates.ENABLED,updateUa);
        uaTemplate.setOnClickListener(v->new HaiagaruDialog.Builder(activity).setTitle("UAテンプレート")
                .setSingleChoiceItems(BrowserUaTemplates.labels(),BrowserUaTemplates.selectedIndex(
                        preferences.getString("userAgent",BrowserUaTemplates.DEFAULT)),(dialog,index)->{
                    preferences.edit().putString("userAgent",BrowserUaTemplates.value(index)).apply();
                    updateUa.run();dialog.dismiss();
                    Toast.makeText(activity,"UAテンプレートを保存しました。開いている認証画面は一度閉じてください。",Toast.LENGTH_LONG).show();
                }).setNegativeButton("閉じる",null).show());
        TextView uaHelp = new TextView(activity);
        uaHelp.setText(text("閲覧・投稿・認証に選択したAndroid版を適用し、機種名はこの端末から取得します。3つのテンプレートはAndroid版だけが異なり、ChMateが付ける識別名と版番号は保持します。Cookie・SessionIDを保持します。開いている認証画面のUAは変更しないため、認証中の切替は避けてください。UAの変更は、投稿制限や認証の解除を保証するものではありません。",
                "Applies the selected Android release to reading, posting and authentication and reads the model name from this device. The three templates differ only by Android release; ChMate's client name and version are retained. Cookies and SessionID are preserved. Existing authentication windows keep their original UA, so avoid switching during authentication. UA does not guarantee removal of restrictions or authentication."));
        transport.addView(uaHelp);
        live.toggle(addSwitch(cookies, activity, FiveChPostingHelp.LABEL,
                SettingsProfiles.rowValue(preferences, FiveChPostingHelp.ENABLED, false)), FiveChPostingHelp.ENABLED);
        TextView postingHelp = new TextView(activity);
        postingHelp.setText(FiveChPostingHelp.DESCRIPTION);
        cookies.addView(postingHelp);
        Switch boardCookies=addSwitch(cookies,activity,text("Cookieを板ごとに管理する","Manage cookies separately for each board"),SettingsProfiles.rowValue(preferences, BoardCookies.KEY, false));
        live.toggle(boardCookies,BoardCookies.KEY);
        TextView cookieHelp=new TextView(activity);
        cookieHelp.setText("オンにしてアクセスした板からCookieを個別に保存します。既存の共通Cookieを使う板は「Cookieに合う板を探して割り当て」から選択してください。板を特定できない通信は、従来の共通Cookieをそのまま使います。書き込みメニューのCookie削除はその板のみが対象です。オフにすると本体の共通Cookieへ戻ります。保存済みの板別Cookieや他の板の認証は自動で削除しません。");
        cookies.addView(cookieHelp);BoardCookies.addSettings(cookies,activity);
        Switch removeMonaKey = addSwitch(
                cookies,
                activity,
                text("MonaKeyを削除", "Make MonaKey removable"),
                SettingsProfiles.rowValue(preferences, "removeMonaKey", false)
        );
        EditText cookieClass = addTextField(
                diagnostics,
                activity,
                text("SharedPrefsCookiePersistor クラス", "SharedPrefsCookiePersistor class"),
                preferences.getString("cookieClass", DEFAULT_COOKIE_CLASS)
        );
        EditText monaKeyFile = addTextField(
                diagnostics,
                activity,
                text("2chapi 設定ファイル", "2chapi preference file"),
                preferences.getString("prefMonaKeyFile", DEFAULT_MONAKEY_FILE)
        );
        EditText monaKeyName = addTextField(
                diagnostics,
                activity,
                text("2chapi_monakey 設定キー", "2chapi_monakey preference key"),
                preferences.getString("prefMonaKeyName", DEFAULT_MONAKEY_KEY)
        );
        EditText adClass = addTextField(
                diagnostics,
                activity,
                text("広告クラス名", "Ad ClassName"),
                configuredAdClass(preferences)
        );
        Switch chtoio = addSwitch(
                transport,
                activity,
                "5ch.netのリンクを5ch.ioに変換",
                SettingsProfiles.rowValue(preferences, "chtoio", true)
        );

        Switch forceHttps = addSwitch(
                transport,
                activity,
                text("HTTP通信をHTTPSへ切り替える（画像を含む）", "Upgrade HTTP to HTTPS (including images)"),
                SettingsProfiles.rowValue(preferences, "forceHttps", false)
        );
        TextView httpsDescription = new TextView(activity);
        httpsDescription.setText(text(
                "hissi.org のHTTP通信は切り替え対象から除外します。他のHTTPS非対応の接続先が読み込めない場合はOFFにしてください。",
                "HTTP requests to hissi.org are excluded. Turn this off if another server does not support HTTPS."
        ));
        httpsDescription.setTextSize(13);
        transport.addView(httpsDescription, rowParams(activity));
        Switch update191Progress = null;
        Switch update191Connect = null;
        Switch update191FreshConnection = null;
        Spinner update191Timeout = null;
        if ("0.8.10.191 dev".equals(chMateVersion)) {
            update191FreshConnection = addSwitch(refresh, activity,
                    text("191の板・スレ取得で接続を再利用しない", "Avoid reusing board/thread connections (191)"),
                    fresh191UpdateConnection());
            TextView freshConnectionDescription = new TextView(activity);
            freshConnectionDescription.setText(text(
                    "巡回やスレ取得が詰まる場合に試してください。板・スレ取得ごとに専用の接続プールを使い、以前の接続を借りずに接続し直します。使い終わった接続も閉じます。通信量・接続時間・電池消費が増える場合があります。投稿・画像・動画の取得は変更しません。次の取得から反映し、既に待機中の通信は中断しません。",
                    "Try this when patrol or thread loading stalls. Uses an isolated connection pool per board/thread request, and closes connections after use. New connections may increase latency, traffic and battery use. Posting and media are unchanged. Applies to future requests; does not interrupt an existing wait."));
            freshConnectionDescription.setTextSize(13);
            refresh.addView(freshConnectionDescription, rowParams(activity));
            update191Connect = addSwitch(refresh, activity,
                    text("191の代替IPへの切り替えを速くする", "Faster alternative IP fallback (191)"),
                    fast191UpdateConnect());
            TextView connectDescription = new TextView(activity);
            connectDescription.setText(text(
                    "板・スレ取得で複数の接続先IPがある場合、約50ms後に次のTCP接続も並行して試します。取得時間は回線や接続先に依存します。投稿・画像取得・プロキシ経由・TLS認証は変更しません。オフで従来の逐次接続に戻ります。次の新規接続から反映します。",
                    "For board/thread GETs with multiple direct IPs, starts another TCP connection after about 50ms. Actual load time depends on the network and server. Leaves posting, media, proxies and TLS verification unchanged. Turn off to restore sequential connections; applies to new connections."));
            connectDescription.setTextSize(13);
            refresh.addView(connectDescription, rowParams(activity));
            update191Progress = addSwitch(refresh, activity,
                    text("191の更新進捗通知をまとめる", "Coalesce update progress notifications (191)"),
                    optimize191UpdateProgress());
            int timeoutChoice = update191TimeoutSeconds() == 30 ? 1
                    : update191TimeoutSeconds() == 60 ? 2 : update191TimeoutSeconds() == 120 ? 3 : 0;
            update191Timeout = addSpinner(refresh, activity,
                    text("191の板・スレ取得の通信全体の上限", "Overall board/thread call timeout (191)"),
                    new String[]{text("変更しない", "Unchanged"), "30s", "60s", "120s"}, timeoutChoice);
            TextView updateDescription = new TextView(activity);
            updateDescription.setText(text(
                    "進捗の途中表示だけを最大毎秒10回にまとめます。受信データ・完了通知は省略しません。通信上限の初期値は60秒です。保存済みの「変更しない」は維持します。次の取得から適用し、投稿・画像取得には適用しません。DNS等のOS処理は直ちに中断できない場合があります。",
                    "Coalesces intermediate progress to at most 10 updates/second without dropping data or completion. The optional call timeout applies to subsequent standard thread/board GETs, not posts or media. OS operations such as DNS may not stop immediately."));
            updateDescription.setTextSize(13);
            refresh.addView(updateDescription, rowParams(activity));
        }
        final Switch update191ProgressSetting = update191Progress;
        final Switch update191ConnectSetting = update191Connect;
        final Switch update191FreshConnectionSetting = update191FreshConnection;
        final Spinner update191TimeoutSetting = update191Timeout;

        live.toggle(removeMonaKey,"removeMonaKey");live.string(cookieClass,"cookieClass");
        live.string(monaKeyFile,"prefMonaKeyFile");live.string(monaKeyName,"prefMonaKeyName");
        live.string(adClass,"adClass");
        adClass.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s,int start,int count,int after) {}
            @Override public void onTextChanged(CharSequence s,int start,int before,int count) {
                preferences.edit().putBoolean("adClassExplicit",true).apply();
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });
        live.toggle(chtoio,"chtoio");
        live.toggle(forceHttps,"forceHttps",()->HttpsTransport.setEnabled(forceHttps.isChecked()));
        live.toggle(update191ProgressSetting,"optimize191UpdateProgress");
        live.toggle(update191ConnectSetting,"fast191UpdateConnect");
        live.toggle(update191FreshConnectionSetting,UpdateConnectionHeaders.KEY);
        live.choice(update191TimeoutSetting,"update191TimeoutSeconds",i->new int[]{0,30,60,120}[i]);
        return layout;
    }

    private static LinearLayout settingsCHECKER(Activity activity) {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        ResponseMenuSettings.addWacchoiSearchSetting(layout, activity);
        SharedPreferences preferences = preferences(activity);
        SharedPreferences chMatePreferences = PreferenceManager.getDefaultSharedPreferences(activity);
        LiveSettings live = new LiveSettings(preferences, () -> {
            View decor = activity.getWindow().getDecorView();
            decor.requestLayout(); decor.invalidate();
        });
        Switch hissiMenuEnabled = addSwitch(
                layout,
                activity,
                text("ChMateの「必死チェッカーもどき」メニューを表示",
                        "Show ChMate's \"Hissi-style checker\" menu"),
                SettingsProfiles.rowValue(preferences, HISSI_MENU_ENABLED_KEY, true)
        );
        Spinner hissiCheckerMode = addSpinner(
                layout,
                activity,
                text("ID長押しの必死チェッカー", "ID long-press checker"),
                new String[]{
                        text("自動（5chはhissi.org／外部板はKyodemo）", "Automatic (hissi.org for 5ch, Kyodemo for external boards)"),
                        text("hissi.orgを使用", "Use hissi.org"),
                        text("Kyodemoを使用", "Use Kyodemo"),
                        text("両方（画面上で切り替え）", "Both (switch on the checker screen)")
                },
                SettingsProfiles.rowValue(preferences, HISSI_CHECKER_MODE_KEY, 0)
        );
        Spinner fullSearchProvider=addSpinner(layout,activity,"ワッチョイで検索の必死チェッカー",
                new String[]{"自動（5ch・外部板はhissi.org／エッヂはKyodemo）","hissi.orgを使用","Kyodemoを使用","両方（画面上で切り替え）"},
                SettingsProfiles.rowValue(preferences, HissiScanTemplate.PROVIDER, 0));
        live.choice(fullSearchProvider,HissiScanTemplate.PROVIDER);
        Switch templateEnabled=addSwitch(layout,activity,"Hissiのワッチョイ検索（全文・上／下4桁）にテンプレートを使う",
                SettingsProfiles.rowValue(preferences, HissiScanTemplate.ENABLED, true));
        live.toggle(templateEnabled,HissiScanTemplate.ENABLED);
        Switch dedicatedViewerEnabled = addSwitch(
                layout,
                activity,
                text("専用ビュワーで開く（オフならWeb表示）",
                        "Open in dedicated viewer (off: web view)"),
                SettingsProfiles.rowValue(preferences, DEDICATED_VIEWER_ENABLED_KEY, true)
        );

        EditText hissiInterval = addTextField(layout, activity, "Hissiの走査間隔（秒・1〜3600）",
                Integer.toString(hissiScanIntervalSeconds()));
        hissiInterval.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        live.number(hissiInterval, SearchRequestPacing.HISSI_INTERVAL_KEY, 1, SearchRequestPacing.MAX_INTERVAL_SECONDS);
        EditText kyodemoInterval = addTextField(layout, activity, "Kyodemoの走査間隔（秒・1〜3600）",
                Integer.toString(kyodemoScanIntervalSeconds()));
        kyodemoInterval.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        live.number(kyodemoInterval, SearchRequestPacing.KYODEMO_INTERVAL_KEY, 1, SearchRequestPacing.MAX_INTERVAL_SECONDS);
        TextView intervalHelp = new TextView(activity);
        intervalHelp.setText("初期値はHissiが3秒、Kyodemoが10秒です。間隔を短くすると相手サイトへの負荷が増え、アクセス制限や一時的な利用停止につながる場合があります。同じ接続先への並列走査もこの間隔を共有し、変更は実行中の走査にも反映されます。混雑・アクセス制限時は停止します。");
        layout.addView(intervalHelp);
        Spinner hissiViewerTheme = addSpinner(
                layout,
                activity,
                text("必死チェッカーの表示テーマ", "Checker viewer theme"),
                new String[]{
                        text("端末設定に合わせる", "Follow system"),
                        text("ダーク", "Dark"),
                        text("AMOLEDブラック", "AMOLED black"),
                        text("ライト", "Light")
                },
                SettingsProfiles.rowValue(preferences, HISSI_VIEWER_THEME_KEY, 0)
        );
        Spinner kyodemoToolbarPalette = addSpinner(layout, activity, "Kyodemoビューのツールバー配色",
                CheckerBarOptions.PALETTE_NAMES, CheckerBarOptions.palette(activity));
        live.choice(kyodemoToolbarPalette, CheckerBarOptions.PALETTE);
        Spinner hissiViewerTextZoom = addSpinner(
                layout,
                activity,
                text("必死チェッカーの文字サイズ", "Checker viewer text size"),
                new String[]{"100%", "105%", "110%", "115%", "120%", "125%", "130%"},
                viewerTextZoomIndex(SettingsProfiles.rowValue(preferences, HISSI_VIEWER_TEXT_ZOOM_KEY, 100))
        );
        addHissiViewerToolbarButtonControl(activity, layout, preferences);
        EditText checkerHeader=addTextField(layout,activity,"チェッカー上部パネルの最大高さ（画面の10〜60%）",Integer.toString(SettingsProfiles.rowValue(preferences, "checkerHeaderPercent", 20)));
        checkerHeader.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        live.number(checkerHeader,"checkerHeaderPercent",10,60);
        EditText checkerSpacing=addTextField(layout,activity,"必死チェッカーのレス上下余白（dp・0〜20）",Integer.toString(SettingsProfiles.rowValue(preferences, "hissiViewerResponseSpacingDp", 7)));
        checkerSpacing.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        live.number(checkerSpacing,"hissiViewerResponseSpacingDp",0,20);
        EditText checkerToolbarHeight=addTextField(layout,activity,"Hissi／Kyodemoの上部操作バーの高さ（dp・20〜80、下中央のつまみでも調整）",Integer.toString(hissiViewerToolbarHeightDp()));
        checkerToolbarHeight.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        live.number(checkerToolbarHeight,"hissiViewerToolbarHeightDp",20,80);
        EditText checkerTabsHeight=addTextField(layout,activity,"必死チェッカーのレス・スレ・名前バーの高さ（dp・20〜80）",Integer.toString(CheckerBarOptions.height(activity,CheckerBarOptions.TABS,40)));
        checkerTabsHeight.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        live.number(checkerTabsHeight,CheckerBarOptions.TABS,20,80);
        EditText checkerProvidersHeight=addTextField(layout,activity,"Hissi／Kyodemo検索先切替バーの高さ（dp・20〜80）",Integer.toString(CheckerBarOptions.height(activity,CheckerBarOptions.PROVIDERS,32)));
        checkerProvidersHeight.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        live.number(checkerProvidersHeight,CheckerBarOptions.PROVIDERS,20,80);
        Switch checkerHandles=addSwitch(layout,activity,"Hissi／Kyodemoの高さ調整つまみを表示（オフで高さを固定）",SettingsProfiles.rowValue(preferences, CheckerBarOptions.HANDLES, true));
        live.toggle(checkerHandles,CheckerBarOptions.HANDLES);
        Switch hissiViewerFullscreen = addSwitch(
                layout,
                activity,
                text("必死チェッカーを全画面で表示", "Fullscreen checker viewer"),
                SettingsProfiles.rowValue(preferences, HISSI_VIEWER_FULLSCREEN_KEY, false)
        );
        Switch hissiViewerCompactHeader = addSwitch(
                layout,
                activity,
                text("必死チェッカーの上部タイトルを省略して表示領域を広げる", "Hide the checker title to expand the viewing area"),
                SettingsProfiles.rowValue(preferences, "hissiViewerCompactHeader", false)
        );
        Spinner hissiViewerSwipeHistory = addSpinner(
                layout,
                activity,
                text("専用ビュワーの左右スワイプ", "Viewer horizontal swipe"),
                new String[]{"無効", "左で戻る／右で進む", "左で進む／右で戻る"},
                Math.max(0, Math.min(2, SettingsProfiles.rowValue(preferences, HISSI_VIEWER_SWIPE_HISTORY_KEY, 0)))
        );
        Switch kyodemoEnhancedViewer = addSwitch(
                layout,
                activity,
                text("KyodemoのID/ﾜｯﾁｮｲ検索を専用表示", "Enhanced Kyodemo ID/Wacchoi viewer"),
                SettingsProfiles.rowValue(preferences, KYODEMO_ENHANCED_VIEWER_KEY, false)
        );

        live.toggle(hissiMenuEnabled, HISSI_MENU_ENABLED_KEY,
                () -> syncHissiMenuEntry(activity));
        live.choice(hissiCheckerMode,HISSI_CHECKER_MODE_KEY);
        live.toggle(dedicatedViewerEnabled,DEDICATED_VIEWER_ENABLED_KEY);
        live.choice(hissiViewerTheme,HISSI_VIEWER_THEME_KEY);
        live.choice(hissiViewerTextZoom,HISSI_VIEWER_TEXT_ZOOM_KEY,i->100+i*5);
        live.toggle(hissiViewerFullscreen,HISSI_VIEWER_FULLSCREEN_KEY);
        live.toggle(hissiViewerCompactHeader,"hissiViewerCompactHeader");
        live.choice(hissiViewerSwipeHistory,HISSI_VIEWER_SWIPE_HISTORY_KEY);
        live.toggle(kyodemoEnhancedViewer,KYODEMO_ENHANCED_VIEWER_KEY);
        return layout;
    }

    private static LinearLayout settingsMEDIA(Activity activity) {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        Button localImages=new Button(activity);localImages.setText("保存済み画像から表示（追加フォルダ・URLの関連付け）");
        localImages.setOnClickListener(view->activity.startActivity(new Intent(activity,LocalImageArchiveActivity.class)));layout.addView(localImages);
        SharedPreferences preferences = preferences(activity);
        SharedPreferences chMatePreferences = PreferenceManager.getDefaultSharedPreferences(activity);
        String chMateVersion = RuntimeVersion.get(activity);
        LiveSettings live = new LiveSettings(preferences, () -> {
            View decor = activity.getWindow().getDecorView();
            decor.requestLayout(); decor.invalidate();
        });
        Switch continuePhotos = addSwitch(layout, activity, "表示したレスの画像をスクロール後も取得する",
                SettingsProfiles.rowValue(preferences, DisplayedResponseImages.ENABLED, false));
        live.toggle(continuePhotos, DisplayedResponseImages.ENABLED);
        TextView continuePhotosHelp = new TextView(activity);
        continuePhotosHelp.setText("表示したレスの写真を画面外に移動しても取得します。グロ判定・Image NG済みのレスは除外し、画像の自動取得設定に従います。初期値はオフです。");
        layout.addView(continuePhotosHelp, rowParams(activity));
        Switch imageVpnSetting = null;
        if (ImageVpnController.available() || ImageVpnController.canDownload(activity)) {
            LinearLayout downloadPanel = new LinearLayout(activity);
            downloadPanel.setOrientation(LinearLayout.VERTICAL);
            if (ImageVpnController.canDownload(activity)) layout.addView(downloadPanel, rowParams(activity));
            imageVpnSetting = addSwitch(layout, activity,
                    text("VPN Gateで対象の画像を取得（実験的）", "Fetch eligible images through VPN Gate (experimental)"),
                    SettingsProfiles.rowValue(preferences, "imageVpnEnabled", false));
            TextView warning = new TextView(activity);
            warning.setText(text("検証中の機能です。対象の画像だけをVPN経由で取得します。VPN取得失敗時は直接取得しません。VPN運営者には接続元IPが見え、通信が記録される可能性があります。固有URLによる識別は防げません。状態: ",
                    "Under validation. Only eligible images use the VPN. No direct fallback on VPN fetch failure. VPN operators see your source IP and may log traffic; unique URLs can still identify viewers. Status: ")
                    + ImageVpnController.status());
            layout.addView(warning, rowParams(activity));
            if (ImageVpnController.canDownload(activity)) {
                Switch setting = imageVpnSetting;
                setting.setEnabled(ImageVpnController.available());
                Context app = activity.getApplicationContext();
                OptionalRuntimeAssets.addDownload(activity, downloadPanel, OptionalRuntimeAssets.VPN_BYTES,
                        ImageVpnController.available(),
                        () -> OptionalRuntimeAssets.downloadVpn(app),
                        () -> setting.setEnabled(ImageVpnController.available()));
            }
        }
        final Switch imageVpnEnabledSetting = imageVpnSetting;
        Button vpnDomains = new Button(activity);
        vpnDomains.setText("VPN取得の対象ドメイン");
        vpnDomains.setOnClickListener(v -> {
            EditText input=new EditText(activity);
            input.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            input.setMinLines(4);input.setMaxLines(10);
            input.setText(preferences.getString("imageVpnDomains",ImageVpnRequestPolicy.DEFAULT_DOMAINS));
            input.setHint("example.com（1行1ドメイン）");
            LinearLayout form=new LinearLayout(activity);form.setOrientation(LinearLayout.VERTICAL);
            TextView help=new TextView(activity);
            help.setText("ドメイン完全一致。サブドメインは個別登録してください。登録先のリンクカードはVPNがオフ・未導入・失敗時には取得しません。画像VPNは別途導入・有効化が必要です。外部ブラウザは保護対象外です。");
            // A preceding TextView is treated as the EditText's floating label by
            // the Compose form adapter. Keep this paragraph as separate body text.
            form.addView(input);form.addView(help);
            Button save=new Button(activity);save.setText("保存");form.addView(save);
            HaiagaruDialog dialog=new HaiagaruDialog.Builder(activity).setTitle("VPN取得の対象ドメイン")
                    .setView(form).setNegativeButton("閉じる",null).create();
            save.setOnClickListener(button->{
                try{
                    String normalized=ImageVpnRequestPolicy.normalizeDomains(input.getText().toString());
                    preferences.edit().putString("imageVpnDomains",normalized).apply();
                    ImageVpnController.reloadDomains();
                    SiteCards.clear(()->{});dialog.dismiss();
                }catch(IllegalArgumentException invalid){input.setError(invalid.getMessage());}
            });
            dialog.show();
        });
        layout.addView(vpnDomains,rowParams(activity));
        PatrolImages.addSettingsButton(layout, activity);
        Switch imageRotationButton = null;
        try {
            String version = chMateVersion;
            if ("0.8.10.191 dev".equals(version) || "0.8.10.226 dev".equals(version)
                    || "0.8.10.242 dev".equals(version)) {
                imageRotationButton = addSwitch(layout, activity,
                        text("画像ビューアの回転操作", "Image viewer rotation"),
                        SettingsProfiles.rowValue(preferences, "imageViewerRotationButton", true));
                Switch rotationInMenu = addSwitch(layout, activity,
                        text("画像の回転操作を︙メニューにまとめる（オフなら画面上に表示）",
                                "Put image rotation in overflow menu (off: show on screen)"),
                        SettingsProfiles.rowValue(preferences, ImageViewerRotationButton.MENU_KEY, true));
                live.toggle(rotationInMenu, ImageViewerRotationButton.MENU_KEY);
            }
            if ("0.8.10.191 dev".equals(version) || "0.8.10.226 dev".equals(version)
                    || "0.8.10.242 dev".equals(version)) {
                Switch hideBottomActions = addSwitch(layout, activity,
                        ImageViewerRotationButton.HIDE_BOTTOM_ACTIONS_LABEL,
                        SettingsProfiles.rowValue(preferences, ImageViewerRotationButton.HIDE_BOTTOM_ACTIONS, false));
                live.toggle(hideBottomActions, ImageViewerRotationButton.HIDE_BOTTOM_ACTIONS);
                TextView help = new TextView(activity);
                help.setText("オンにすると、次に画像を開いたときから下部の操作ボタンを表示しません。初期値はオフです。");
                layout.addView(help);
            }
        } catch (Exception error) { Log.w(LOG_TAG, "Rotation setting version check failed", error); }
        final Switch imageRotationButtonSetting = imageRotationButton;
        Switch videoViewer = VideoPlaybackDestination.supported(activity) ? null : addSwitch(layout, activity,
                text("動画を専用ビューアで開く（オフなら従来の動作）", "Open videos in dedicated viewer (off: original behavior)"),
                SettingsProfiles.rowValue(preferences, "videoViewerEnabled", true));

        Switch externalVideoCache=addSwitch(layout,activity,"外部プレイヤー用にimgpile動画を一時取得",SettingsProfiles.rowValue(preferences, ExternalVideoCache.KEY, true));
        live.toggle(externalVideoCache,ExternalVideoCache.KEY);
        TextView externalVideoHelp=new TextView(activity);externalVideoHelp.setText("専用ビューアを使わないとき、動画を取得してから端末の動画アプリへ渡します。最大128MB・60秒。一時ファイルは次回取得時に24時間経過分を整理します。");layout.addView(externalVideoHelp);
        if (videoViewer != null && !VideoViewerActivity.installed(activity)) {
            videoViewer.setChecked(false);
            videoViewer.setEnabled(false);
            videoViewer.setText(text("動画専用ビューア（利用できません）",
                    "Dedicated video viewer (unavailable)"));
        }
        LinearLayout safety=SettingsSection.add(layout,"セーフティ","Image NG、画像の検出、モノクロ・モザイク",true);
        addImageSafetySettings(safety, activity, preferences, live, chMateVersion);
        LinearLayout alwaysMosaic=SettingsSection.add(safety,"ChMateの「画像は常にモザイク」","ChMate側で「画像は常にモザイク」をオンにしたときに適用します。",true);
        for(String[] option:new String[][]{{ThumbnailAppearance.ALWAYS_GRAY,"モザイクにモノクロを重ねる"},{ThumbnailAppearance.ALWAYS_STRENGTH,"下のモザイクの強さを使う"}}){
            Switch toggle=addSwitch(alwaysMosaic,activity,option[1],SettingsProfiles.rowValue(preferences, option[0], false));live.toggle(toggle,option[0]);
        }
        addThumbnailMosaicStrength(alwaysMosaic,activity,preferences,live);
        NativeImagePaging.addSettingsButton(layout, activity);
        VideoViewerSettings.addSettingsButton(layout, activity);

        Switch videoFrameThumbnails = addSwitch(layout, activity,
                text("動画からサムネイルを生成する", "Generate thumbnails from videos"),
                FeatureSwitches.enabled("videoFrameThumbnailsEnabled", true));
        new LiveSettings(FeatureSwitches.prefs(activity), () -> {}).toggle(videoFrameThumbnails, "videoFrameThumbnailsEnabled");
        Switch videoLandscapeImmersive = addSwitch(layout, activity,
                "専用動画ビューアを横画面で没入表示する",
                FeatureSwitches.enabled("videoLandscapeImmersive", false));
        new LiveSettings(FeatureSwitches.prefs(activity), () -> {}).toggle(videoLandscapeImmersive, "videoLandscapeImmersive");

        StorageUsage.addButton(layout,activity);
        MediaCacheMaintenance.addSettings(layout,activity);
        TextView fetchHelp=new TextView(activity);fetchHelp.setText("ChMate標準の「サムネイル・画像」の自動ダウンロードは、通常の画像を端末へ取得する設定です。「ChMate標準に任せる」は画像URLをChMateへ渡し、画像本体の回線・サイズ条件はChMateに従います。アルバムの画像URLを調べる通信は別途発生します。Wi-Fi限定時も直接の動画・GIFリンクは残し、タップして手動で開けます。以下はHaiagaruが追加するアルバム展開・動画/GIFプレビューの取得設定です。通常の画像ダウンロードを許可する設定ではありません。追加画像を取得できても、ChMate側の自動ダウンロード条件によってサムネイルが表示されない場合があります。動画・GIFはサムネイル作成のためにも本体を受信する場合があります。");layout.addView(fetchHelp);
        EditText previewFileLimit = addTextField(layout,activity,
                "Haiagaru追加取得の1ファイル上限（MB、0は機能別上限）",
                Integer.toString(SettingsProfiles.rowValue(preferences, "previewFileLimitMb", 0)));
        previewFileLimit.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        new LiveSettings(preferences,()->{}).number(previewFileLimit,"previewFileLimitMb",0,1024);
        TextView fileLimitHelp=new TextView(activity);
        fileLimitHelp.setText("ChMateのサイズ設定は参照しません。0は無制限ではなく、各取得処理の上限を使用します。1〜1024MBを指定すると、その値と機能別上限の小さい方を使用します。一覧画像・Webカード画像・動画サムネイルなど、この制限に対応したHaiagaruの取得処理に適用します。容量が判明していれば取得前、未判明なら受信中に停止します（通信ヘッダーなどは上限に含みません）。ChMate標準の画像取得や手動保存、VPNライブラリ内の通信は対象外です。モバイル通信以外にも適用します。");
        layout.addView(fileLimitHelp);
        Spinner mediaAutoFetch = addSpinner(layout, activity,
                text("動画リンクの追加プレビュー取得（Haiagaru）", "What to load from video links"),
                new String[]{text("画像のみ（サムネイル）", "Thumbnail only"),
                        text("画像＋動画", "Thumbnail and video"),
                        text("動画のみ", "Video only"), text("取得しない", "Do not retrieve"),
                        "Wi-Fi時のみ自動で取得（画像＋動画）", "Wi-Fi時のみ自動で取得（動画のみ）"},
                MobileMediaPolicy.videoConfigured());
        Spinner imageAutoFetch = addSpinner(layout, activity,
                text("アルバム展開・追加画像URLの取得（Haiagaru）", "Automatically load images from image links"),
                new String[]{"追加画像URLを取得", "取得しない", "Wi-Fi時のみ自動で取得", "ChMate標準に任せる（推奨）"},
                MobileMediaPolicy.configured(MobileMediaPolicy.IMAGE));
        Spinner gifAutoFetch = addSpinner(layout, activity,
                text("GIFリンクの追加プレビュー取得（Haiagaru）", "What to load from GIF links"),
                new String[]{text("画像＋GIF", "Thumbnail and GIF"), text("画像のみ（サムネイル）", "Thumbnail only"),
                        text("GIFのみ", "GIF only"), text("取得しない", "Do not retrieve"),
                        "Wi-Fi時のみ自動で取得（画像＋GIF）", "Wi-Fi時のみ自動で取得（GIFのみ）", "ChMate標準に任せる（推奨）"}, MobileMediaPolicy.gifConfigured());
        TextView gifFetchHelp = new TextView(activity);
        gifFetchHelp.setText(text(".gif のリンクが対象です。画像は静止サムネイル、GIFは本体です。サムネイル生成にもGIFの取得が必要です（最大8MB）。GIFのみは自動再生を意味しません。実体がMP4のアニメーションは動画の設定に従います。",
                "Applies to .gif links. Images are still thumbnails; GIF means the original file, not autoplay. Creating a thumbnail also downloads the GIF (up to 8MB). MP4 animations use video settings."));
        layout.addView(gifFetchHelp);
        EditText videoThumbnailMaxMb = addTextField(layout, activity,
                text("動画サムネイル生成用の本体取得上限（MB、ChMateとは別）", "Video thumbnail download limit (MB, 1–1024)"),
                Integer.toString(videoThumbnailMaxMb()));
        videoThumbnailMaxMb.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        EditText videoThumbnailTimeoutSeconds = addTextField(layout, activity,
                text("動画サムネイルの取得制限時間（秒、1〜600）", "Video thumbnail download timeout (seconds, 1–600)"),
                Integer.toString(videoThumbnailTimeoutSeconds()));
        videoThumbnailTimeoutSeconds.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        Switch videoPreviewFour = addSwitch(layout, activity,
                "動画サムネイルを時系列の分割画像で表示", videoPreviewFourEnabled());
        EditText videoPreviewCount = addTextField(layout, activity,
                "プレビューの分割数（1〜64）", Integer.toString(videoPreviewCount()));
        videoPreviewCount.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        EditText videoPreviewDuration = addTextField(layout, activity,
                "分割プレビューの対象時間（分:秒）", PreviewDuration.format(videoPreviewMinimumSeconds()));
        videoPreviewDuration.setTag(SettingLinkEntry.KEY_TAG,"videoPreviewMinimumSeconds");
        SettingsProfiles.observeRowSetting("videoPreviewMinimumSeconds",videoPreviewMinimumSeconds(),60);
        videoPreviewDuration.setSingleLine(true);
        videoPreviewDuration.setInputType(android.text.InputType.TYPE_CLASS_DATETIME
                | android.text.InputType.TYPE_DATETIME_VARIATION_TIME);
        videoPreviewDuration.setHint("例 1:30＝1分30秒以上、0:00＝すべて（最大1440:59）");
        videoPreviewDuration.setContentDescription("分割プレビューの対象時間。分と秒をコロンで区切って入力");
        TextView durationHelp = new TextView(activity);
        durationHelp.setText("例：1:30＝1分30秒以上の動画。0:00＝すべての動画（最大1440:59）。");
        durationHelp.setTextSize(13);
        layout.addView(durationHelp);
        Switch videoPreviewWifi = addSwitch(layout, activity,
                "分割プレビューの取得はWi-Fi接続時のみ", videoPreviewWifiOnly());

        live.toggle(imageVpnEnabledSetting,"imageVpnEnabled",()->ImageVpnController.setEnabled(imageVpnEnabledSetting.isChecked()));
        live.toggle(imageRotationButtonSetting,"imageViewerRotationButton");
        if (videoViewer != null) {
            if (VideoViewerActivity.installed(activity)) live.toggle(videoViewer,"videoViewerEnabled");
            else videoViewer.setTag(SettingsProfiles.CHANGE_MARKER_TAG,Boolean.FALSE);
        }
        live.choice(mediaAutoFetch,"urlVideoFetchMode");
        gifAutoFetch.setTag(SettingLinkEntry.KEY_TAG, GifAutoFetchPolicy.KEY);
        live.choice(gifAutoFetch,()->{
            preferences.edit().putInt(GifAutoFetchPolicy.KEY,gifAutoFetch.getSelectedItemPosition()).apply();
            GifAutoFetch.changed();
        });
        live.choice(imageAutoFetch,MobileMediaPolicy.IMAGE);
        live.number(videoThumbnailMaxMb,"videoThumbnailMaxMb",1,1024);
        live.number(videoThumbnailTimeoutSeconds,"videoThumbnailTimeoutSeconds",1,600);
        live.toggle(videoPreviewFour,"videoPreviewFour");live.number(videoPreviewCount,"videoPreviewCount",1,64);
        live.toggle(videoPreviewWifi,"videoPreviewWifiOnly");
        Runnable saveDuration=()->{
         try{int seconds=PreviewDuration.parse(value(videoPreviewDuration));
         videoPreviewDuration.setError(null);
         preferences.edit().putInt("videoPreviewMinimumSeconds",seconds).apply();
         SettingsProfiles.observeRowValue("videoPreviewMinimumSeconds",seconds);
         }catch(IllegalArgumentException e){videoPreviewDuration.setError("分:秒で入力（例 1:30、分は0〜1440・秒は0〜59）");}
        };
        LiveSettings.watch(videoPreviewDuration,saveDuration);
        return layout;
    }

    private static LinearLayout settingsSOCIAL(Activity activity) {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        LinearLayout sites=SettingsSection.add(layout,text("Webサイトのリンクカード", "Website link cards"),text("表示、サムネイル、取得件数とキャッシュ", "Display, thumbnails, limits and cache"),true);
        LinearLayout x=SettingsSection.add(layout,text("X／Twitterのカード", "X/Twitter cards"),text("本文、折りたたみ、表示形式と操作", "Text, collapse, presentation and actions"),true);
        SharedPreferences preferences = preferences(activity);
        Spinner fetchWEB=addSpinner(sites,activity,"Webカードの自動取得",new String[]{"取得する","取得しない","Wi-Fi時のみ自動で取得"},MobileMediaPolicy.configured(MobileMediaPolicy.WEB));
        new LiveSettings(preferences,()->{}).choice(fetchWEB,MobileMediaPolicy.WEB);
        Switch siteCards = addSwitch(sites, activity,
                text("Webサイトのリンクカードを表示（使用中の通信量が増えます）", "Show website link cards (network access)"), SettingsProfiles.rowValue(preferences, "siteCardsEnabled", false));
        Button excludedCards=new Button(activity);
        excludedCards.setText(text("リンクカードから除外するURLを追加・編集", "Add / edit URLs excluded from link cards"));
        excludedCards.setOnClickListener(v->showSiteCardExclusions(activity));sites.addView(excludedCards);
        SettingsSection siteDetails=SettingsSection.add(sites,text("リンクカードの詳細", "Link card details"),text("サムネイルと取得設定", "Thumbnails and retrieval"),true);
        siteDetails.available=siteCards::isChecked;siteDetails.unavailableMessage="リンクカードの表示をオンにすると変更できます。";
        LiveSettings cardSettings = new LiveSettings(preferences, SiteCards::changed);
        for(String[] option:new String[][]{{SiteCards.LONG_PRESS,"リンクカードの長押しで操作メニューを表示"},{SiteCards.EXPLICIT_ONLY,"ドメインのみの文章からリンクカードを作らない"},{SiteCards.COMPACT,"リンクカードをタイトルだけのコンパクト表示にする"}}){
            String key=option[0];boolean initial=!SiteCards.COMPACT.equals(key);
            Switch toggle=addSwitch(siteDetails,activity,option[1],SettingsProfiles.rowValue(preferences, key, initial));
            cardSettings.toggle(toggle,key,SiteCards::changed);
        }
        Switch reserveCardSpace=addSwitch(siteDetails,activity,"Webリンクカードの表示領域を先に確保する",
                SettingsProfiles.rowValue(preferences, SiteCards.RESERVE_SPACE, false));
        cardSettings.toggle(reserveCardSpace, SiteCards.RESERVE_SPACE, SiteCards::changed);
        TextView cardOptionsHelp=new TextView(activity);cardOptionsHelp.setText("長押しメニューではタイトル・URLのコピーとサムネイルの表示・保存ができます。ドメイン除外はexample.comだけの文章を対象外にし、https://や省略形のttps://で始まるURLは日本語に続いていても対象にします。コンパクト表示では画像・説明を省き、タイトルを最大2行で表示します。YouTubeのカードを表示したい場合は除外URLからyoutube.comとyoutu.beを削除してください。");siteDetails.addView(cardOptionsHelp);
        Switch siteImages = addSwitch(siteDetails, activity,
                text("サイトカードにサムネイルを表示", "Show thumbnails in website cards"), siteCardImages());
        EditText siteCardLimit = addTextField(siteDetails, activity,
                text("1レスあたりのリンクカード上限（1〜20件）", "Maximum link cards per response (1–20)"),
                Integer.toString(siteCardMaxPerResponse()));
        siteCardLimit.setTag(SettingLinkEntry.KEY_TAG,SiteCards.MAX_PER_RESPONSE_KEY);
        SettingsProfiles.observeRowSetting(SiteCards.MAX_PER_RESPONSE_KEY,siteCardMaxPerResponse(),2);
        siteCardLimit.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        LiveSettings.watch(siteCardLimit, () -> {
            try {
                int value = Integer.parseInt(siteCardLimit.getText().toString().trim());
                if (value < 1 || value > 20) throw new NumberFormatException();
                siteCardLimit.setError(null);
                preferences.edit().putInt(SiteCards.MAX_PER_RESPONSE_KEY, value).apply();
                SettingsProfiles.observeRowValue(SiteCards.MAX_PER_RESPONSE_KEY,value);
                SiteCards.changed();
            } catch (NumberFormatException invalid) {
                siteCardLimit.setError("1〜20件");
            }
        });
        EditText siteCardRetention = addTextField(siteDetails, activity,
                text("リンクカード情報の保持時間（1〜168時間）", "Link card metadata retention (1–168 hours)"),
                Integer.toString(siteCardCacheHours()));
        siteCardRetention.setTag(SettingLinkEntry.KEY_TAG,SiteCards.CACHE_HOURS_KEY);
        SettingsProfiles.observeRowSetting(SiteCards.CACHE_HOURS_KEY,siteCardCacheHours(),24);
        siteCardRetention.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        LiveSettings.watch(siteCardRetention, () -> {
            try {
                int value = Integer.parseInt(siteCardRetention.getText().toString().trim());
                if (value < 1 || value > 168) throw new NumberFormatException();
                siteCardRetention.setError(null);
                preferences.edit().putInt(SiteCards.CACHE_HOURS_KEY, value).apply();
                SettingsProfiles.observeRowValue(SiteCards.CACHE_HOURS_KEY,value);
                SiteCards.changed();
            } catch (NumberFormatException invalid) {
                siteCardRetention.setError("1〜168時間");
            }
        });
        TextView siteHelp = new TextView(activity);
        siteHelp.setText(text("YahooニュースなどのURLから、サイト共通のタイトル・説明・画像情報を取得します。対応サイトは追加設定なしで表示できます。取得できないURLは元のリンクを残します。上で1レスあたりの最大件数と取得済み情報の保存時間を設定できます。",
                "Uses shared page metadata for titles, summaries and images, including Yahoo News. Compatible sites work without individual setup. Unavailable previews keep the original link. Set the per-response limit and metadata retention above."));
        siteDetails.addView(siteHelp);
        cardSettings.toggle(siteCards,"siteCardsEnabled",SiteCards::changed);
        cardSettings.toggle(siteImages,"siteCardImages",SiteCards::changed);
        Button clearSiteCards = new Button(activity);clearSiteCards.setText(text("サイトカードのキャッシュを削除", "Clear website card cache"));
        clearSiteCards.setOnClickListener(v->{
            clearSiteCards.setEnabled(false);
            SiteCards.clear(()->{if(!activity.isFinishing()&&!activity.isDestroyed()){
                clearSiteCards.setEnabled(true);Toast.makeText(activity,"サイトカードのキャッシュを削除しました",Toast.LENGTH_SHORT).show();}});
        });sites.addView(clearSiteCards);
        SharedPreferences chMatePreferences = PreferenceManager.getDefaultSharedPreferences(activity);
        LiveSettings live = new LiveSettings(preferences, () -> {
            View decor = activity.getWindow().getDecorView();
            decor.requestLayout(); decor.invalidate();
        });
        Spinner fetchX=addSpinner(x,activity,"Xカードの自動取得",new String[]{"取得する","取得しない","Wi-Fi時のみ自動で取得"},MobileMediaPolicy.configured(MobileMediaPolicy.X));
        new LiveSettings(preferences,()->{}).choice(fetchX,MobileMediaPolicy.X);
        Switch xMediaFallback = addSwitch(x, activity,
                text("X画像・動画の代替取得（FxTwitter）", "Fallback for X images and videos (FxTwitter)"),
                SettingsProfiles.rowValue(preferences, XPostMetadata.MEDIA_FALLBACK, true));
        live.toggle(xMediaFallback, XPostMetadata.MEDIA_FALLBACK);
        TextView xMediaFallbackNote = new TextView(activity);
        xMediaFallbackNote.setText(text("X公式の画像・動画情報の取得に失敗した場合のみ、公開投稿IDをFxTwitterに送信します。画像と動画はXの配信サーバーから取得します。",
                "Only when official X media metadata retrieval fails, the public post ID is sent to FxTwitter. Images and videos are loaded from X’s media servers."));
        xMediaFallbackNote.setTextSize(13); x.addView(xMediaFallbackNote);
        Switch xPostPreview = addSwitch(x, activity,
                text("X／Twitterの投稿内容をレス内に表示（追加通信あり）", "Show X/Twitter post text in responses (network access)"),
                SettingsProfiles.rowValue(preferences, "xPostPreviewEnabled", false));
        SettingsSection xDetails=SettingsSection.add(x,text("Xカードの詳細", "X card details"),text("本文の表示とリンク操作", "Text presentation and link actions"),true);
        xDetails.available=xPostPreview::isChecked;xDetails.unavailableMessage="Xの投稿内容の表示をオンにすると変更できます。";
        Button xWarningMode = new Button(activity);
        Runnable updateXWarningMode = () -> xWarningMode.setText("省略の可能性を知らせる基準："
                + (xPostWarningThresholdMode() == 0 ? "詳細判定（280ポイント）" : "簡易判定（420バイト）"));
        updateXWarningMode.run();
        xWarningMode.setOnClickListener(v -> {
            int selected = xPostWarningThresholdMode();
            new HaiagaruDialog.Builder(activity).setTitle("X投稿の省略判定")
                    .setSingleChoiceItems(new String[]{"詳細判定（日本語・絵文字・URLを考慮）", "簡易判定（420バイト）"}, selected,
                            (dialog, which) -> {
                                preferences.edit().putInt("xPostWarningThresholdMode", which).apply();
                                updateXWarningMode.run();
                                XPostPreview.thresholdModeChanged();
                                dialog.dismiss();
                            }).setNegativeButton("閉じる", null).show();
        });
        xDetails.addView(xWarningMode);
        TextView xWarningHelp = new TextView(activity);
        xWarningHelp.setText("投稿全体が取得できず、選んだ基準を超えた場合に「省略の可能性」と表示します。返信先の@ユーザー名と添付メディアの短縮URLは文字数に含めません。簡易判定は420バイトを目安にし、通常のURLと改行を含みます。");
        xDetails.addView(xWarningHelp);
        Switch xPostFullText = addSwitch(xDetails, activity,
                text("X投稿の本文を全文表示（オフは冒頭のみ）", "Show full X post text (off: excerpt only)"),
                xPostPreviewFullText());
        Switch xPostCollapsible = addSwitch(xDetails, activity,
                text("X投稿のプレビューを折りたたむ（タップで開閉）", "Collapse X previews (tap to expand/collapse)"),
                xPostPreviewCollapsible());
        Switch xPostCard = addSwitch(xDetails, activity,
                text("X投稿のプレビューをカード形式で表示", "Display X previews as cards"), xPostPreviewCard());
        TextView xPostCardNote = new TextView(activity);
        xPostCardNote.setText(text("投稿者・本文・日時を枠付きで表示します。X公式の埋め込みではなく、プロフィール画像の追加取得は行いません。",
                "Shows author, text and date in a native card, not an official X embed. No extra profile-image downloads."));
        xPostCardNote.setTextSize(13); xDetails.addView(xPostCardNote);
        Switch xPostActions = addSwitch(xDetails, activity,
                text("Xプレビューに返信・リポスト・いいね・リンクコピーを表示", "Show reply, repost, like and copy link actions"), xPostPreviewActions());
        Switch xPostBrowser = addSwitch(xDetails, activity,
                text("X投稿・操作をブラウザのアプリ内タブで開く", "Open X posts and actions in browser in-app tabs"), xPostPreviewBrowser());
        TextView xPostActionsNote = new TextView(activity);
        xPostActionsNote.setText(text("操作はX公式ページで確認します。ログインが必要な場合があります。自動で投稿・いいねは行いません。アプリ内タブ非対応のブラウザでは通常表示になります。",
                "Confirm actions on X. Login may be required. Nothing is posted or liked automatically. Unsupported browsers open normally."));
        xPostActionsNote.setTextSize(13); xDetails.addView(xPostActionsNote);
        XPostPreview.addCacheSettings(x, activity);

        live.toggle(xPostPreview,"xPostPreviewEnabled");
        live.toggle(xPostFullText,"xPostPreviewFullText",XPostPreview::thresholdModeChanged);
        live.toggle(xPostCollapsible,"xPostPreviewCollapsible");
        live.toggle(xPostCard,"xPostPreviewCard");
        live.toggle(xPostActions,"xPostPreviewActions");
        live.toggle(xPostBrowser,"xPostPreviewBrowser");
        return layout;
    }

    private static void addThumbnailMosaicStrength(LinearLayout section,Activity activity,SharedPreferences preferences,LiveSettings live){
        EditText strength=addTextField(section,activity,"モザイクの強さ（1：弱い〜5：強い）",Integer.toString(SettingsProfiles.rowValue(preferences, ThumbnailAppearance.STRENGTH, 3)));
        strength.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        live.number(strength,ThumbnailAppearance.STRENGTH,1,5);
    }

    private static void addImageSafetySettings(LinearLayout safety, Activity activity,
            SharedPreferences preferences, LiveSettings live, String chMateVersion) {
        LinearLayout thumbnailAppearance=SettingsSection.add(safety,"Image NGの検出とサムネイル表示","標準のImage NGと追加の画像検出を設定します。",true);
        if("0.8.10.191 dev".equals(chMateVersion)&&!ImageNgRuntimeSafety.allow191Inference()){
            TextView runtimeHelp=new TextView(activity);
            runtimeHelp.setText("191の標準Image NGは保護停止中です。修正ライブラリを取得してChMateを再起動すると再開します。");
            thumbnailAppearance.addView(runtimeHelp);
            Context app = activity.getApplicationContext();
            if (!ImageNgRuntimeSafety.bundledFix(app)) {
                OptionalRuntimeAssets.addDownload(activity, thumbnailAppearance, OptionalRuntimeAssets.IMAGE_NG_BYTES,
                        OptionalRuntimeAssets.downloaded(app, OptionalRuntimeAssets.IMAGE_NG_LIBRARY),
                        () -> ImageNgRuntimeSafety.downloadFix(app),
                        () -> runtimeHelp.setText("ChMateを再起動すると191の標準Image NGが使えます。"));
            }
        }
        for(String[] option:new String[][]{{ThumbnailAppearance.GRAY,"画像サムネイルをモノクロにする"},{ThumbnailAppearance.MOSAIC,"画像サムネイルにモザイクをかける"}}){
            Switch toggle=addSwitch(thumbnailAppearance,activity,option[1],SettingsProfiles.rowValue(preferences, option[0], false));live.toggle(toggle,option[0]);
        }
        addThumbnailMosaicStrength(thumbnailAppearance,activity,preferences,live);
        android.widget.Spinner imageNgLevel=new LiveSettings.Choice(activity);
        TextView imageNgLabel=new TextView(activity);imageNgLabel.setText("Image NGの検出感度");thumbnailAppearance.addView(imageNgLabel);
        imageNgLevel.setAdapter(new android.widget.ArrayAdapter<>(activity,android.R.layout.simple_spinner_dropdown_item,new String[]{"弱い（誤検出を抑える）","標準（従来どおり）","強い（見逃しを抑える）"}));
        imageNgLevel.setSelection(Math.max(0,Math.min(2,SettingsProfiles.rowValue(preferences, ThumbnailAppearance.SENSITIVITY, 1))));
        live.choice(imageNgLevel,ThumbnailAppearance.SENSITIVITY);
        thumbnailAppearance.addView(imageNgLevel);
        Switch nativeNgList=addSwitch(thumbnailAppearance,activity,"ChMate標準のImage NGをスレ一覧の画像にも適用する",SettingsProfiles.rowValue(preferences, NativeImageNgList.ENABLE, false));
        live.toggle(nativeNgList,NativeImageNgList.ENABLE);
        if("0.8.10.191 dev".equals(chMateVersion)&&!NativeImageNgList.fixed191(activity)){
            nativeNgList.setEnabled(false);
            nativeNgList.setText("ChMate標準のImage NGをスレ一覧にも適用する（191用の画像判定修正が必要）");
        }
        boolean moderationInstalled=ImageModeration.available(activity);
        java.util.ArrayList<Switch> moderationOptions=new java.util.ArrayList<>();
        for(String[] option:new String[][]{{ImageModeration.ADULT,"成人向け画像を検出してモザイク"},{ImageModeration.GORE,"グロ画像を検出してモザイク"},{ImageModeration.LIST,"スレ一覧の画像にも自動検出を適用する"}}){
            Switch toggle=addSwitch(thumbnailAppearance,activity,option[1],SettingsProfiles.rowValue(preferences, option[0], false));live.toggle(toggle,option[0]);
            toggle.setEnabled(moderationInstalled);
            moderationOptions.add(toggle);
        }
        if(!moderationInstalled){
            if(ImageModeration.canDownload(activity)){
                Context app = activity.getApplicationContext();
                OptionalRuntimeAssets.addDownload(activity, thumbnailAppearance, ImageModeration.downloadBytes(app),
                        () -> ImageModeration.download(app),
                        () -> { for (Switch option : moderationOptions) option.setEnabled(true); });
            }else{
                TextView help=new TextView(activity);
                help.setText("画像の自動検出はHaiagaru設定の追加ライブラリから導入できます（Android 7以降）。");
                thumbnailAppearance.addView(help);
            }
        }
        Button imageNg = new Button(activity);
        imageNg.setText("Haiagaru NG画像追加（判定レベル・一致枚数）");
        imageNg.setOnClickListener(view -> activity.startActivity(new Intent(activity, RegisteredImageNgSettingsActivity.class)));
        safety.addView(imageNg, rowParams(activity));
        Switch registeredImageNg = addSwitch(safety, activity, "登録画像に一致したレス全体をあぼーんにする",
                RegisteredImageNg.prefs(activity).getBoolean(RegisteredImageNg.ENABLE, false));
        new LiveSettings(RegisteredImageNg.prefs(activity), RegisteredImageNg::settingsChanged)
                .toggle(registeredImageNg, RegisteredImageNg.ENABLE);
    }

    private static LinearLayout settingsNG(Activity activity) {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        SharedPreferences preferences = preferences(activity);
        SharedPreferences chMatePreferences = PreferenceManager.getDefaultSharedPreferences(activity);
        LiveSettings live = new LiveSettings(preferences, () -> {
            View decor = activity.getWindow().getDecorView();
            decor.requestLayout(); decor.invalidate();
        });
        HiddenIdNg.addSettingsButton(layout, activity);
        Switch autoNgRedIds = addSwitch(layout, activity, "全スレで赤いIDのレスを自動であぼーん表示にする",
                SettingsProfiles.rowValue(preferences, RedIdAutoNg.KEY, false));
        TextView autoNgRedIdsDescription = new TextView(activity);
        autoNgRedIdsDescription.setText("オンにすると、開くすべてのスレで動作します。投稿数は各スレ内で判定し、ChMateで赤色（8件以上）のIDのレスを自動NGにします。自分の書き込みマークがあるレスはこの機能の対象外です。あるスレで赤くなったIDも、別のスレで8件未満ならこの機能では隠しません。初期OFF。通常のNGIDには登録しません。除外IDは全スレ共通で、スレ単位の除外も指定できます。設定を保存すると開いているスレにも反映します。");
        autoNgRedIdsDescription.setTextSize(13);
        layout.addView(autoNgRedIdsDescription, rowParams(activity));
        live.toggle(autoNgRedIds, RedIdAutoNg.KEY);
        RedIdAutoNg.addExclusionsButton(layout, activity);
        EdgeLevelSettings.add(layout,activity);
        Switch firstResponseNg = addSwitch(layout, activity,
                text(">>1 レスをNG対象にする", "Apply NG rules to response 1"), !FirstResponseNg.disabled());
        firstResponseNg.setTag(SettingLinkEntry.KEY_TAG, FirstResponseNg.KEY);
        firstResponseNg.setOnCheckedChangeListener((button, enabled) ->
                preferences.edit().putBoolean(FirstResponseNg.KEY, !enabled).apply());
        TextView firstResponseNgHelp = new TextView(activity);
        firstResponseNgHelp.setText(text(
                "オンにすると1レス目にもNG判定を適用します。変更後はスレを開き直してください。",
                "When on, NG rules also apply to response 1. Reopen the thread after changing this setting."));
        layout.addView(firstResponseNgHelp, rowParams(activity));
        Switch hideChainedAbone = addSwitch(layout, activity,
                text("連鎖あぼーんを常に非表示", "Always hide chained aboon rows"),
                SettingsProfiles.rowValue(preferences, ChainAboneVisibility.KEY, false));
        TextView chainAboneDescription = new TextView(activity);
        chainAboneDescription.setText(text(
                "ChMateが「連鎖あぼーん」と判定した返信レスだけを、行ごと非表示にします。元のNG対象レスの表示方法やNG登録は変更しません。初期OFF。変更後はスレを開き直してください。標準の「非表示NGを表示」は引き続き使用できます。",
                "Hides only rows ChMate identifies as chained aboon. Original NG targets and saved rules stay unchanged. Off by default. Reopen the thread to apply. The standard Show hidden NG action remains available."));
        chainAboneDescription.setTextSize(13);
        layout.addView(chainAboneDescription, rowParams(activity));
        live.toggle(hideChainedAbone, ChainAboneVisibility.KEY);
        Switch hideCopyPasteAbone = addSwitch(layout, activity,
                text("コピペ省略されたレスを透明あぼーん", "Hide copy-paste abbreviated replies"),
                SettingsProfiles.rowValue(preferences, ChainAboneVisibility.COPY_PASTE_KEY, false));
        live.toggle(hideCopyPasteAbone, ChainAboneVisibility.COPY_PASTE_KEY);
        Switch optimizePosterIdChain = addSwitch(layout, activity,
                text("NGワードの投稿者ID連鎖判定を高速化", "Speed up poster-ID chain NG scans"),
                SettingsProfiles.rowValue(preferences, PosterIdChainNg.PERFORMANCE_KEY, true));
        live.toggle(optimizePosterIdChain, PosterIdChainNg.PERFORMANCE_KEY);
        TextView optimizePosterIdChainHelp = new TextView(activity);
        optimizePosterIdChainHelp.setText(text(
                "同じNGワードで「連鎖」と「投稿者のIDもNG」を使う場合に、板別のルールをまとめてコンパイルし、同じレス本文の照合結果を別の一覧・ポップアップでも再利用します。NGルールや判定結果は変わりません。初期ON。OFFにすると従来どおり毎回走査します。切替後はスレを開き直してください。",
                "When one NG word enables both chain and also block poster ID, compiles board-specific rules together and reuses body-match results across thread and popup adapters. NG rules and results stay the same. On by default. Turn it off to use the original per-scan matching. Reopen the thread after changing it."));
        optimizePosterIdChainHelp.setTextSize(13);
        layout.addView(optimizePosterIdChainHelp, rowParams(activity));
        Switch hideNgWordIdReplies = addSwitch(layout, activity,
                text("NGWord-IDへの返信も非表示", "Hide replies to NGWord-ID responses"),
                SettingsProfiles.rowValue(preferences, "hideNgWordIdReplies", false));
        TextView posterIdChainDescription = new TextView(activity);
        posterIdChainDescription.setText(text(
                "同じNGワードの「連鎖」「非表示」「投稿者のIDもNG」がすべてONのとき、その投稿者の別レスへの返信と、その先の返信も非表示にします。初期OFF。変更後はスレを閉じて開き直してください。",
                "When one NG word rule enables chain, hidden and also block poster ID, also hides replies to that author's other responses and subsequent replies. Off by default. Close and reopen the thread after changing this setting."));
        posterIdChainDescription.setTextSize(13);
        layout.addView(posterIdChainDescription, rowParams(activity));
        Switch threadScopedNg = addSwitch(layout, activity,
                text("NG登録時に「このスレのみを対象にする」を表示", "Offer a thread-only scope when registering NG from a response"),
                ThreadScopedNg.enabled(activity));
        live.toggle(threadScopedNg, ThreadScopedNg.ENABLED);
        TextView threadScopedNgHelp = new TextView(activity);
        threadScopedNgHelp.setText(text(
                "ONで、ID・NGName・NGワード・ワッチョイ上下4桁の登録時に「このスレのみを対象にする」を表示します。OFFではID・名前・ワードは確認を挟まず標準登録へ進み、ワッチョイ登録画面でもこのチェックを隠します。既存のスレ限定NGと、この板のみの設定は保持します。おすすめプリセットではOFFです。",
                "When on, response-based ID, NGName and NG word registration offers a thread-only choice. When off, ChMate's native registration runs unchanged. The recommended preset turns this off."));
        threadScopedNgHelp.setTextSize(13);
        layout.addView(threadScopedNgHelp, rowParams(activity));
        Switch temporaryIdNg = addSwitch(layout, activity, TemporaryIdNg.OPTION_TITLE,
                TemporaryIdNg.showOption(activity));
        live.toggle(temporaryIdNg, TemporaryIdNg.SHOW_OPTION);
        TextView temporaryIdNgHelp = new TextView(activity);
        temporaryIdNgHelp.setText(TemporaryIdNg.OPTION_HELP);
        temporaryIdNgHelp.setTextSize(13);
        layout.addView(temporaryIdNgHelp, rowParams(activity));
        Switch wacchoiNgFirstMenu = addSwitch(layout, activity,
                "ワッチョイ長押しメニューをNG登録優先の順番にする",
                SettingsProfiles.rowValue(preferences, "wacchoiNgFirstMenu", false));
        Switch hideShowHiddenNgMenu = addSwitch(layout, activity,
                text("右上メニューの「非表示NGを表示」を隠す", "Hide Show hidden NG in the overflow menu"),
                SettingsProfiles.rowValue(preferences, "hideShowHiddenNgMenu", false));
        TextView hiddenNgMenuDescription = new TextView(activity);
        hiddenNgMenuDescription.setText(text(
                "メニュー項目だけを隠します。NG登録やレスの表示状態は変更しません。変更は次にメニューを開いたときに反映します。",
                "Hides only the menu action, without changing NG rules or response visibility. Applies the next time the menu opens."));
        hiddenNgMenuDescription.setTextSize(13);
        layout.addView(hiddenNgMenuDescription, rowParams(activity));

        EditText ngRegistrationLimit = addTextField(
                layout,
                activity,
                text("NG登録上限（ワード・ID・名前など、0で無制限）",
                        "NG registration limit (words, IDs, names; 0 is unlimited)"),
                Integer.toString(preferences.getInt(
                        NG_REGISTRATION_LIMIT_KEY,
                        DEFAULT_NG_REGISTRATION_LIMIT
                ))
        );
        TextView ngRegistrationLimitDescription = new TextView(activity);
        ngRegistrationLimitDescription.setText(text(
                "NGワード・NG ID・NG名前など、各NG保存カテゴリの上限です。"
                        + "上限を下げても既存項目はその場で削除せず、次回保存時に古い項目から整理します。"
                        + "1〜100000、または0（無制限）を指定できます。",
                "Sets the per-category limit for NG words, IDs, names, and similar entries. "
                        + "Lowering the value does not delete existing entries immediately; older entries "
                        + "are trimmed on the next save. Choose 1 to 100000, or 0 for unlimited."
        ));
        ngRegistrationLimitDescription.setTextSize(13);
        layout.addView(ngRegistrationLimitDescription, rowParams(activity));

        boolean legacyPlusSupportedValue = false;
        Switch abbrevSingleIdValue = null;
        Switch copipeNg2Value = null;
        Switch arashiNgValue = null;
        try {
            legacyPlusSupportedValue = supportsLegacyChMatePlus(activity);
            if (legacyPlusSupportedValue) {
                TextView plusDescription = new TextView(activity);
                plusDescription.setText(text(
                        "ChMate+互換機能\n"
                                + "アプリに含まれている表示・省略機能をここから切り替えます。変更後は再起動して、開いているスレにも反映してください。",
                        "ChMate+ compatibility\n"
                                + "Toggle the built-in display and abbreviation features here. Restart after changing them to update open threads."
                ));
                plusDescription.setTextSize(13);
                layout.addView(plusDescription, rowParams(activity));
                abbrevSingleIdValue = addSwitch(
                        layout,
                        activity,
                        text("単発ID表示を省略", "Abbreviate single-ID display"),
                        chMatePreferences.getBoolean(CHMATE_ABBREV_SINGLE_ID_KEY, false)
                );
                copipeNg2Value = addSwitch(
                        layout,
                        activity,
                        text("コピペ省略2", "Copy-paste abbreviation 2"),
                        chMatePreferences.getBoolean(CHMATE_COPIPE_NG2_KEY, false)
                );
                arashiNgValue = addSwitch(
                        layout,
                        activity,
                        text("荒らし省略", "Troll abbreviation"),
                        chMatePreferences.getBoolean(CHMATE_ARASHI_NG_KEY, false)
                );
            }
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to add ChMate+ compatibility controls", error);
            legacyPlusSupportedValue = false;
            abbrevSingleIdValue = null;
            copipeNg2Value = null;
            arashiNgValue = null;
        }
        final boolean legacyPlusSupported = legacyPlusSupportedValue;
        final Switch abbrevSingleId = abbrevSingleIdValue;
        final Switch copipeNg2 = copipeNg2Value;
        final Switch arashiNg = arashiNgValue;


        addOptionalSettingsSection(
                "programmable NG",
                () -> ProgrammableNgController.addSettingsButton(layout, activity)
        );
        addOptionalSettingsSection(
                "native NG management",
                () -> NgManagement.addSettingsButton(layout, activity)
        );

        live.toggle(wacchoiNgFirstMenu,"wacchoiNgFirstMenu");live.toggle(hideShowHiddenNgMenu,"hideShowHiddenNgMenu");
        live.toggle(hideNgWordIdReplies,"hideNgWordIdReplies");
        live.number(ngRegistrationLimit,NG_REGISTRATION_LIMIT_KEY,0,100000);
        LiveSettings nativeLive=new LiveSettings(chMatePreferences,()->layout.invalidate());
        nativeLive.toggle(abbrevSingleId,CHMATE_ABBREV_SINGLE_ID_KEY);
        nativeLive.toggle(copipeNg2,CHMATE_COPIPE_NG2_KEY,()->{if(copipeNg2.isChecked())chMatePreferences.edit().putBoolean(CHMATE_COPIPE_NG_KEY,true).apply();});
        nativeLive.toggle(arashiNg,CHMATE_ARASHI_NG_KEY,()->{if(arashiNg.isChecked())chMatePreferences.edit().putBoolean(CHMATE_COPIPE_NG_AR_KEY,true).apply();});
        return layout;
    }

    private static LinearLayout settingsARCHIVE(Activity activity) {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        SharedPreferences preferences = preferences(activity);
        SharedPreferences chMatePreferences = PreferenceManager.getDefaultSharedPreferences(activity);
        LiveSettings live = new LiveSettings(preferences, () -> {
            View decor = activity.getWindow().getDecorView();
            decor.requestLayout(); decor.invalidate();
        });
        Switch automaticDat = addSwitch(
                layout,
                activity,
                text("自動DAT取得", "Automatic DAT retrieval"),
                SettingsProfiles.rowValue(preferences, "automaticDat", true)
        );

        Button responseArchive = new Button(activity);
        responseArchive.setText(text("レスのアーカイブを開く", "Open saved responses"));
        responseArchive.setOnClickListener(v -> ResponseArchive.showList(activity));
        layout.addView(responseArchive);
        ArchiveOrigins.addSettings(layout, activity);
        RelatedThreads.addSettings(layout, activity);
        GlobalTitleSearch.addSettings(layout, activity);
        EditText archiveRouteTemplatesValue = null;
        try {
            archiveRouteTemplatesValue = addArchiveRouteControl(
                    activity,
                    layout,
                    preferences.getString(
                            ARCHIVE_ROUTE_TEMPLATES_KEY,
                            DEFAULT_ARCHIVE_ROUTE_TEMPLATES
                    )
            );
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to add automatic DAT route controls", error);
        }
        final EditText archiveRouteTemplates = archiveRouteTemplatesValue;
        Button archiveOriginalSite = new Button(activity);
        archiveOriginalSite.setText(text("エッヂ過去ログ：専用ビューア1／2を選ぶ", "Edge archive: choose viewer 1 or 2"));
        archiveOriginalSite.setTag(SettingLinkEntry.KEY_TAG, ArchiveSearchLayout.ORIGINAL_SITE);
        archiveOriginalSite.setTag((java.util.function.Supplier<String>) () -> ArchiveSearchLayout.currentViewer(activity));
        archiveOriginalSite.setOnClickListener(v->ArchiveSearchLayout.choose(activity));
        layout.addView(archiveOriginalSite);
        addOptionalSettingsSection(
                "archived-thread preset",
                () -> addArchiveSearchPresetControl(activity, layout)
        );

        live.toggle(automaticDat,"automaticDat");live.string(archiveRouteTemplates,ARCHIVE_ROUTE_TEMPLATES_KEY);
        return layout;
    }

    private static LinearLayout settingsHISTORY(Activity activity) {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        SharedPreferences preferences = preferences(activity);
        SharedPreferences chMatePreferences = PreferenceManager.getDefaultSharedPreferences(activity);
        String chMateVersion = RuntimeVersion.get(activity);
        LiveSettings live = new LiveSettings(preferences, () -> {
            View decor = activity.getWindow().getDecorView();
            decor.requestLayout(); decor.invalidate();
        });
        ClipboardHistory.addSettings(layout, activity);
        PatrolErrorHistory.addSettings(layout, activity);
        StormThreadGroups.addSettings(layout, activity);
        StormOfflineLogs.addSettings(layout, activity);
        final int savedPostHistoryCount = chMatePreferences.getInt(
                CHMATE_POST_DATA_LIST_COUNT_KEY, DEFAULT_CHMATE_POST_DATA_LIST_COUNT);
        Switch unlimitedPostHistory = addSwitch(layout, activity,
                text("書き込み履歴を無制限に保存", "Keep unlimited post history"),
                savedPostHistoryCount == Integer.MAX_VALUE);
        final String unlimitedHistoryKey="unlimitedPostHistory";
        unlimitedPostHistory.setTag(SettingLinkEntry.KEY_TAG,unlimitedHistoryKey);
        unlimitedPostHistory.setTag(SettingsProfiles.CHANGE_MARKER_TAG,Boolean.FALSE);
        EditText postDataListCount = addTextField(
                layout,
                activity,
                text("書き込み履歴に残す件数（0で残さない）",
                        "Posts to keep in post history (0 keeps none)"),
                Integer.toString(savedPostHistoryCount == Integer.MAX_VALUE
                        ? DEFAULT_CHMATE_POST_DATA_LIST_COUNT : savedPostHistoryCount)
        );
        postDataListCount.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        postDataListCount.setEnabled(!unlimitedPostHistory.isChecked());
        TextView postDataListCountDescription = new TextView(activity);
        postDataListCountDescription.setText(text(
                "書き込み履歴の古い項目から削除します。件数は自動で保存され、"
                        + "次に送信済み履歴を保存する際に反映します。削除された履歴は戻せません。"
                        + " 1〜10000、または0を指定できます。無制限を有効にすると件数による削除を行いません。"
                        + "保存容量・バックアップサイズや読み込み負荷が増える場合があります。",
                "Oldest post-history entries are removed first. Changes are saved immediately; "
                        + "the limit applies when sent history is next saved. Removed history cannot be restored. Choose 0 to 10000, "
                        + "or enable unlimited to disable count-based pruning. Storage, backup size and load time may increase."
        ));
        postDataListCountDescription.setTextSize(13);
        layout.addView(postDataListCountDescription, rowParams(activity));

        EditText postedThreads = null;
        if ("0.8.10.191 dev".equals(chMateVersion) || "0.8.10.226 dev".equals(chMateVersion)
                || "0.8.10.241".equals(chMateVersion) || "0.8.10.242 dev".equals(chMateVersion)
                || "0.8.10.243 dev".equals(chMateVersion)) {
            postedThreads = addTextField(layout, activity,
                    text("書き込んだスレの表示数（0で無制限）", "Number of posted threads to display (0: unlimited)"),
                    Integer.toString(getPostedThreadDisplayCountSetting()));
            postedThreads.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
            TextView description = new TextView(activity);
            description.setText(text("1〜10000件、0で無制限。件数は変更後、次に一覧を開くと反映されます。"
                            + "「書き込んだスレ」の表示件数のみを変更します。下の「送信済み」の件数や、保存済みの履歴は変更しません。",
                    "1–10000, or 0 for unlimited. The new limit applies when the list is next opened. Only posted threads are limited; sent posts and saved history are unchanged."));
            description.setTextSize(13);
            layout.addView(description, rowParams(activity));
        }
        final EditText postedThreadDisplayCount = postedThreads;
        if ("0.8.10.191 dev".equals(chMateVersion) || "0.8.10.226 dev".equals(chMateVersion)
                || "0.8.10.242 dev".equals(chMateVersion)) {
            live.toggle(addSwitch(layout, activity,
                    text("書込履歴からスレを削除しても閲覧履歴に残す",
                            "Keep browsing history when removing a posted thread"),
                    preferences.getBoolean(PostedHistoryDeletion.KEY, false)), PostedHistoryDeletion.KEY);
            TextView description = new TextView(activity);
            description.setText(text("オンにすると、書込履歴の「書き込んだスレ」からだけ削除し、閲覧履歴と取得済みのスレ本文を残します。",
                    "When on, removing a thread from Posted threads keeps its browsing history and downloaded posts."));
            layout.addView(description, rowParams(activity));
        }
        final HistoryLimits.Settings historyLimits = HistoryLimits.addSettings(layout, activity);


        LiveSettings nativeLive=new LiveSettings(chMatePreferences,()->layout.invalidate());
        Runnable saveSent=()->{
         try {int count=unlimitedPostHistory.isChecked()?Integer.MAX_VALUE:Integer.parseInt(value(postDataListCount).trim());
         if(count<0||(count>10000&&count!=Integer.MAX_VALUE))throw new NumberFormatException();
         postDataListCount.setError(null);chMatePreferences.edit().putInt(CHMATE_POST_DATA_LIST_COUNT_KEY,count).apply();
         }catch(NumberFormatException e){postDataListCount.setError("0〜10000");}
        };
        unlimitedPostHistory.setOnCheckedChangeListener((button,checked)->{postDataListCount.setEnabled(!checked);saveSent.run();});
        LiveSettings.watch(postDataListCount,saveSent);
        live.number(postedThreadDisplayCount,POSTED_THREAD_DISPLAY_COUNT_KEY,0,10000);
        historyLimits.enableImmediateSaving();
        return layout;
    }

    private static LinearLayout settingsBACKUP(Activity activity) {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        SharedPreferences preferences = preferences(activity);
        SharedPreferences chMatePreferences = PreferenceManager.getDefaultSharedPreferences(activity);
        LiveSettings live = new LiveSettings(preferences, () -> {
            View decor = activity.getWindow().getDecorView();
            decor.requestLayout(); decor.invalidate();
        });
        addOptionalSettingsSection(
                "local/optional MEGA backup",
                () -> HaiagaruMegaSync.addSettingsButton(layout, activity)
        );
        addOptionalSettingsSection("package data migration",()->{
            try{Class.forName("app.morphe.extension.shizuku.migration.PackageDataMigration")
                    .getDeclaredMethod("addControl",Activity.class,LinearLayout.class).invoke(null,activity,layout);}
            catch(ClassNotFoundException ignored){}
            catch(ReflectiveOperationException error){Log.w(LOG_TAG,"Unable to add migration controls",error);}
        });
        Switch syncHistory = addSwitch(layout, activity,
                text("Sync2chで★0の閲覧履歴と既読位置も同期する",
                     "Sync unstarred history and read positions with Sync2ch"),
                preferences.getBoolean(Sync2chHistory.KEY, false));
        live.toggle(syncHistory, Sync2chHistory.KEY);
        Button syncBoards = new Button(activity);
        syncBoards.setText("Sync2chで同期する板を設定");
        syncBoards.setOnClickListener(view -> Sync2chBoards.show(activity));
        layout.addView(syncBoards, rowParams(activity));
        RestoredThreadCache.addSettings(layout, activity);
        FavoriteRecovery.addSettings(layout, activity);


        return layout;
    }

    private static void addOptionalSettingsSection(String name, Runnable section) {
        try {
            section.run();
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to add Haiagaru settings section: " + name, error);
        }
    }

    private static EditText addArchiveRouteControl(
            Activity activity,
            LinearLayout layout,
            String initialValue
    ) {
        TextView description = new TextView(activity);
        description.setText(text(
                "自動DAT取得経路（上から順に探索）\n"
                        + "1行1経路で、行を並べ替えると探索順を変更できます。"
                        + "任意のHTTPS経路も追加できます。\n"
                        + "書式: auto| / dat| / kako| / itest| のいずれか + URL\n"
                        + "変数: {$server} {$host} {$bbs} {$key} {$rand}\n"
                        + "部分取り出し: {$key:0:4}（先頭4桁）／{$key:0:5}（先頭5桁）。位置は0始まり・終端を含みません。\n"
                        + "SS速報VIPは同じホストのkakoから自動取得します。",
                "Automatic DAT routes (tried from top to bottom)\n"
                        + "Use one route per line. Reorder lines to change priority, or add "
                        + "another HTTPS route.\n"
                        + "Format: auto|, dat|, kako|, or itest| followed by a URL\n"
                        + "Variables: {$server} {$host} {$bbs} {$key} {$rand}\n"
                        + "Slices: {$key:0:4} (first 4), {$key:0:5} (first 5); zero-based, end-exclusive.\n"
                        + "SS VIP archives are fetched from the same host's kako directory."
        ));
        description.setTextSize(13);
        layout.addView(description, rowParams(activity));

        EditText editor = new EditText(activity);
        editor.setSingleLine(false);
        editor.setMinLines(6);
        editor.setHorizontallyScrolling(false);
        editor.setText(initialValue == null || initialValue.trim().isEmpty()
                ? DEFAULT_ARCHIVE_ROUTE_TEMPLATES
                : initialValue);
        layout.addView(editor, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        Button reset = new Button(activity);
        reset.setAllCaps(false);
        reset.setText(text("標準の探索順に戻す", "Reset archive route order"));
        reset.setOnClickListener(view -> editor.setText(DEFAULT_ARCHIVE_ROUTE_TEMPLATES));
        layout.addView(reset, rowParams(activity));
        return editor;
    }

    static boolean archiveThreadStandalone(Context context) {
        return preferences(context).getBoolean("archiveThreadStandalone", true);
    }

    private static void addEddiArchiveSearchControl(Activity activity, LinearLayout layout) {
        Button button = new Button(activity);
        button.setAllCaps(false);
        button.setText(text("エッヂの過去ログを検索", "Search archived Edge threads"));
        button.setOnClickListener(view -> {
            Intent intent = new Intent(activity, HissiMenuActivity.class);
            intent.setAction(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("https://eddiarchive3rd.boy.jp/"));
            activity.startActivity(intent);
        });
        layout.addView(button, rowParams(activity));
    }

    private static void addArchiveSearchPresetControl(Activity activity, LinearLayout layout) {
        TextView description = new TextView(activity);
        description.setText(text(
                "DAT落ちスレ用プリセットをHaiagaru-Morpheから取得します。更新時だけ通信し、通常利用時の追加通信はありません。\n"
                        + "2ch.sc板一覧: https://menu.2ch.sc/bbsmenu.html",
                "Downloads the archived-thread preset from Haiagaru-Morphe. "
                        + "Network access occurs only while updating.\n"
                        + "2ch.sc board menu: https://menu.2ch.sc/bbsmenu.html"
        ));
        description.setTextSize(13);
        LinearLayout.LayoutParams descriptionParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        descriptionParams.topMargin = dp(activity, 20);
        layout.addView(description, descriptionParams);

        Button button = new Button(activity);
        button.setAllCaps(false);
        button.setText(text(
                "GitHubからDAT落ち用プリセットを更新",
                "Update archived-thread preset from GitHub"
        ));
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        buttonParams.topMargin = dp(activity, 8);
        layout.addView(button, buttonParams);
        button.setOnClickListener(view -> updateArchiveSearchPreset(activity, button));
    }

    private static void updateArchiveSearchPreset(Activity activity, Button button) {
        button.setEnabled(false);
        button.setText(text("更新中…", "Updating..."));
        new Thread(() -> {
            boolean downloadedFromGitHub = false;
            try {
                String preset;
                try {
                    preset = downloadArchiveSearchPreset();
                    downloadedFromGitHub = true;
                } catch (IOException downloadError) {
                    Log.w(LOG_TAG, "Unable to download the archived-thread preset; "
                            + "using the built-in fallback", downloadError);
                    preset = validateArchiveSearchPreset(BUILTIN_ARCHIVE_PRESET);
                }
                SharedPreferences chMatePreferences =
                        PreferenceManager.getDefaultSharedPreferences(activity);
                String existing = chMatePreferences.getString(CHMATE_SEARCH_URLS_KEY, "");
                String merged = mergeArchiveSearchPreset(existing, preset);
                if (!chMatePreferences.edit()
                        .putString(CHMATE_SEARCH_URLS_KEY, merged)
                        .commit()) {
                    throw new IOException("Unable to save the ChMate search URL preset");
                }
                boolean usedGitHub = downloadedFromGitHub;
                activity.runOnUiThread(() -> {
                    resetArchivePresetButton(button);
                    button.setEnabled(true);
                    Toast.makeText(
                            activity,
                            usedGitHub
                                    ? text(
                                            "GitHubからDAT落ち用プリセットを更新しました",
                                            "Archived-thread preset updated from GitHub"
                                    )
                                    : text(
                                            "GitHubに接続できないため内蔵プリセットを適用しました",
                                            "GitHub was unavailable; the built-in preset was applied"
                                    ),
                            Toast.LENGTH_LONG
                    ).show();
                });
            } catch (Throwable error) {
                Log.e(LOG_TAG, "Unable to update the archived-thread preset", error);
                activity.runOnUiThread(() -> {
                    resetArchivePresetButton(button);
                    button.setEnabled(true);
                    Toast.makeText(
                            activity,
                            text(
                                    "プリセットを更新できませんでした",
                                    "Unable to update the archived-thread preset"
                            ),
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        }, "Haiagaru-archive-preset").start();
    }

    private static void resetArchivePresetButton(Button button) {
        button.setText(text(
                "GitHubからDAT落ち用プリセットを更新",
                "Update archived-thread preset from GitHub"
        ));
    }

    private static String downloadArchiveSearchPreset() throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(ARCHIVE_PRESET_URL)
                .openConnection();
        connection.setConnectTimeout(5_000);
        connection.setReadTimeout(8_000);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("User-Agent", "Haiagaru/1.0");
        try {
            int responseCode = connection.getResponseCode();
            if (responseCode < 200 || responseCode >= 300) {
                throw new IOException("Haiagaru-Morphe preset returned HTTP " + responseCode);
            }
            try (InputStream input = new BufferedInputStream(connection.getInputStream());
                 ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[16 * 1024];
                int count;
                int total = 0;
                while ((count = input.read(buffer)) != -1) {
                    total += count;
                    if (total > 128 * 1024) {
                        throw new IOException("Haiagaru-Morphe preset is unexpectedly large");
                    }
                    output.write(buffer, 0, count);
                }
                return validateArchiveSearchPreset(
                        new String(output.toByteArray(), StandardCharsets.UTF_8)
                );
            }
        } finally {
            connection.disconnect();
        }
    }

    private static String validateArchiveSearchPreset(String preset) throws IOException {
        String normalized = preset == null
                ? ""
                : preset.replace("\uFEFF", "").replace("\r\n", "\n").replace('\r', '\n');
        StringBuilder validated = new StringBuilder();
        int ruleCount = 0;
        boolean hasOfficialArchive = false;
        for (String rawLine : normalized.split("\n")) {
            String line = rawLine.trim();
            if (line.isEmpty()) continue;
            if (!line.contains(ARCHIVE_PRESET_MARKER)
                    || !line.contains("{$bbs}")
                    || !line.contains("{$key}")) {
                throw new IOException("Invalid archived-thread preset rule");
            }
            int urlStart = line.lastIndexOf(" https://");
            if (urlStart < 0) {
                throw new IOException("Archived-thread preset rule has no HTTPS URL");
            }
            URL destination = new URL(line.substring(urlStart + 1));
            String host = destination.getHost().toLowerCase(Locale.ROOT);
            if (!(host.equals("kako.5ch.io")
                    || host.equals("itest.5ch.io")
                    || host.equals("2ch.sc")
                    || host.endsWith(".2ch.sc"))) {
                throw new IOException("Archived-thread preset uses an unapproved host");
            }
            hasOfficialArchive |= host.equals("kako.5ch.io") || host.equals("itest.5ch.io");
            if (validated.length() > 0) validated.append('\n');
            validated.append(line);
            if (++ruleCount > 64) {
                throw new IOException("Archived-thread preset contains too many rules");
            }
        }
        if (ruleCount < 2 || !hasOfficialArchive) {
            throw new IOException("Archived-thread preset is incomplete");
        }
        Log.i(LOG_TAG, "Validated " + ruleCount + " archived-thread preset rules");
        return validated.toString();
    }

    private static String mergeArchiveSearchPreset(String existing, String preset) {
        StringBuilder merged = new StringBuilder();
        if (existing != null && !existing.isEmpty()) {
            for (String line : existing.split("\\r?\\n")) {
                if (line.contains(ARCHIVE_PRESET_MARKER)) continue;
                if (line.trim().isEmpty()) continue;
                if (merged.length() > 0) merged.append('\n');
                merged.append(line);
            }
        }
        if (merged.length() > 0) merged.append('\n');
        return merged.append(preset).toString();
    }

    private static void addBoardDuplicateCleanupControl(Activity activity, LinearLayout layout) {
        TextView description = new TextView(activity);
        description.setText(text(
                "5ch.ioの板が「外部板」と「5ch本来の板」の2種類に重複した場合に、ChMate内部の板一覧から片方を一括削除します。"
                        + "IOMate形式の外部板キーや、使われていないループバック板も整理できます。スレ履歴やDATは削除しません。",
                "If 5ch.io boards exist both as external boards and native 5ch boards, remove one side in ChMate's internal board list."
                        + "Choose which side to remove. Thread history and DAT files are not removed."
        ));
        description.setTextSize(13);
        LinearLayout.LayoutParams descriptionParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        descriptionParams.topMargin = dp(activity, 20);
        layout.addView(description, descriptionParams);

        Button button = new Button(activity);
        button.setAllCaps(false);
        button.setText(text(
                "重複した5ch.io板を内部データから整理",
                "Clean duplicate 5ch.io boards"
        ));
        layout.addView(button, rowParams(activity));
        button.setOnClickListener(view -> showBoardCleanupChoice(activity));
    }

    private static void showBoardCleanupChoice(Activity activity) {
        String[] choices = new String[]{
                text("外部板扱いの5ch.ioを削除（Haiagaruの5ch板を残す）", "Remove external-board 5ch.io entries (keep Haiagaru native boards)"),
                text("5ch扱いの5ch.ioを削除（外部板扱いを残す）", "Remove native 5ch 5ch.io entries (keep external-board entries)"),
                text("すべての外部板の登録をクリア（標準板を残す）", "Clear external board entries (keep native boards)")
        };
        new HaiagaruDialog.Builder(activity)
                .setTitle(text("削除する板の種類", "Boards to remove"))
                .setSingleChoiceItems(choices, 0, (dialog, which) -> {
                    dialog.dismiss();
                    String message = which == 0
                            ? "外部板扱いの5ch.io、IOMate形式の旧登録、使われていないループバック板を削除します。"
                            : which == 1 ? "5ch扱いの5ch.ioを板一覧から削除します。"
                            : "ユーザーが登録した外部板を含め、ChMateの板一覧の外部板を削除します。";
                    new HaiagaruDialog.Builder(activity)
                            .setTitle(text("内部データを変更します", "Modify internal data"))
                            .setMessage(message + "スレ履歴とDATは残ります。")
                            .setNegativeButton(android.R.string.cancel, null)
                            .setPositiveButton(text("削除", "Remove"), (confirm, ignored) -> removeDuplicateBoardsAsync(activity, which))
                            .show();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void removeDuplicateBoardsAsync(Activity activity, int mode) {
        Toast.makeText(activity, text("板一覧を確認中…", "Inspecting board list…"), Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            try {
                int removed = removeDuplicateBoards(activity.getApplicationContext(), mode);
                activity.runOnUiThread(() -> {
                    if (activity.isFinishing()) return;
                    Toast.makeText(activity, text(
                            "板を" + removed + "件削除しました。ChMateを再起動してください。",
                            "Removed " + removed + " board entries. Restart ChMate to refresh the list."
                    ), Toast.LENGTH_LONG).show();
                });
            } catch (Throwable error) {
                Log.e(LOG_TAG, "Unable to remove duplicate 5ch.io boards", error);
                activity.runOnUiThread(() -> {
                    if (activity.isFinishing()) return;
                    Toast.makeText(activity, text(
                            "板一覧を変更できませんでした: " + error.getMessage(),
                            "Unable to update the board list: " + error.getMessage()
                    ), Toast.LENGTH_LONG).show();
                });
            }
        }, "Haiagaru-board-cleanup").start();
    }

    private static int removeDuplicateBoards(Context context, int mode) throws IOException {
        File database = context.getDatabasePath("roidon.sqlite");
        if (database == null || !database.isFile()) {
            throw new IOException("roidon.sqlite が見つかりません");
        }
        SQLiteDatabase db = SQLiteDatabase.openDatabase(
                database.getAbsolutePath(), null, SQLiteDatabase.OPEN_READWRITE);
        try {
            List<String> columns = databaseTableColumns(db, "boards");
            if (columns.isEmpty()) throw new IOException("boardsテーブルが見つかりません");
            String idColumn = findDatabaseColumn(columns, "_id", "id");
            String external = findDatabaseColumn(columns, "is_external", "isExternal");
            String name = findDatabaseColumn(columns, "name");
            String server = findDatabaseColumn(columns, "server");
            if (external == null || name == null || server == null) throw new IOException("外部板を識別する列が見つかりません");
            String id = idColumn == null ? "rowid" : quoteDatabaseIdentifier(idColumn);
            String select = "SELECT " + id + "," + quoteDatabaseIdentifier(name) + ","
                    + quoteDatabaseIdentifier(server) + "," + quoteDatabaseIdentifier(external) + " FROM boards";
            SiteBoardGateway gateway = mode == 0 ? SiteBoardGateway.get(context) : null;
            ArrayList<String> deleteIds = new ArrayList<>();
            db.beginTransaction();
            try (Cursor cursor = db.rawQuery(select, null)) {
                while (cursor.moveToNext()) {
                    if (BoardCleanup.matches(mode, cursor.getString(1), cursor.getString(2),
                            cursor.getInt(3) != 0, gateway)) deleteIds.add(cursor.getString(0));
                }
                String where = (idColumn == null ? "rowid" : quoteDatabaseIdentifier(idColumn)) + "=?";
                for (String rowId : deleteIds) db.delete("boards", where, new String[]{rowId});
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
            try (Cursor ignored = db.rawQuery("PRAGMA wal_checkpoint(FULL)", null)) {
                while (ignored.moveToNext()) { /* drain */ }
            } catch (RuntimeException ignored) {
                // Non-WAL databases are already flushed by the transaction.
            }
            return deleteIds.size();
        } finally {
            db.close();
        }
    }

    private static List<String> databaseTableColumns(SQLiteDatabase db, String table) throws IOException {
        ArrayList<String> columns = new ArrayList<>();
        try (Cursor cursor = db.rawQuery("PRAGMA table_info(" + quoteDatabaseIdentifier(table) + ")", null)) {
            while (cursor.moveToNext()) columns.add(cursor.getString(1));
        } catch (RuntimeException error) {
            throw new IOException("boardsテーブルの構造を読み取れません", error);
        }
        return columns;
    }

    private static String findDatabaseColumn(List<String> columns, String... names) {
        for (String name : names) {
            for (String column : columns) if (name.equalsIgnoreCase(column)) return column;
        }
        return null;
    }

    private static String quoteDatabaseIdentifier(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    /** Built at runtime so package-name post-processing cannot rewrite this compatibility value. */
    public static String originalPackageName() {
        return new StringBuilder("jp.co.airfront.android.a2ch")
                .append("Mate")
                .toString();
    }

    private static boolean isChtoioEnabled() {
        SharedPreferences preferences = preferencesOrNull();
        return preferences == null || preferences.getBoolean("chtoio", true);
    }

    private static boolean isAutomaticDatEnabled(Context context) {
        if (context == null) return true;
        return preferences(context).getBoolean("automaticDat", true);
    }

    /** Whether ChMate's local empty/device-info-only post gate should be skipped. */
    public static boolean bypassPostPreflightValidation() {
        SharedPreferences preferences = preferencesOrNull();
        return preferences == null || preferences.getBoolean("bypassPostPreflight", true);
    }

    static String archiveRouteTemplates(Context context) {
        if (context == null) return DEFAULT_ARCHIVE_ROUTE_TEMPLATES;
        String configured = preferences(context).getString(
                ARCHIVE_ROUTE_TEMPLATES_KEY,
                DEFAULT_ARCHIVE_ROUTE_TEMPLATES
        );
        return configured == null || configured.trim().isEmpty()
                ? DEFAULT_ARCHIVE_ROUTE_TEMPLATES
                : configured;
    }

    private static boolean hideRememberedAdViews(View view) {
        SharedPreferences preferences = preferencesOrNull();
        String savedClass = preferences == null
                ? defaultAdClass()
                : configuredAdClass(preferences);
        return hideRememberedAdViews(view, savedClass);
    }

    private static boolean hideRememberedAdViews(View view, String savedClass) {
        boolean hidden = false;
        if (savedClass != null && savedClass.equals(view.getClass().getName())) {
            hideAdView(view);
            hidden = true;
        }
        if (!(view instanceof ViewGroup)) return hidden;

        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            hidden |= hideRememberedAdViews(group.getChildAt(i), savedClass);
        }
        return hidden;
    }

    // Fragment creation and Activity resume can both request a scan for the same view.
    // Hide known banners before the first frame. Retry late SDK attachment off the draw path.
    private static final WeakHashMap<View, AdScan> AD_SCANS = new WeakHashMap<>();
    private static void requestAdScan(View root, int kind) {
        AdScan scan = AD_SCANS.get(root);
        if (scan != null) { scan.pending |= kind; return; }
        scan = new AdScan(root, kind);
        AD_SCANS.put(root, scan);
        AdScan scheduled = scan;
        root.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
            @Override public boolean onPreDraw() {
                root.getViewTreeObserver().removeOnPreDrawListener(this);
                scheduled.run();
                // Hiding a measured banner can request a new layout. Draw only
                // after that layout is ready. This listener runs just once.
                return !root.isLayoutRequested();
            }
        });
    }
    private static final class AdScan implements Runnable {
        static final int HOME = 1, LEGACY = 2, REMEMBERED = 4;
        private final WeakReference<View> root;
        private final long[] delays = {300, 700, 1500};
        private int pending, attempt;
        AdScan(View root, int kind) { this.root = new WeakReference<>(root); pending = kind; }
        @Override public void run() {
            View view = root.get();
            if (view == null) return;
            if (!view.isAttachedToWindow() || !shouldHideAds()) { AD_SCANS.remove(view); return; }
            if ((pending & HOME) != 0 && scanHomeBanner(view)) pending &= ~HOME;
            if ((pending & LEGACY) != 0 && hideKnownLegacyAds(view)) pending &= ~LEGACY;
            if ((pending & REMEMBERED) != 0) { hideRememberedAdViews(view); pending &= ~REMEMBERED; }
            if (pending != 0 && attempt < delays.length) STARTUP_MAIN.postDelayed(this, delays[attempt++]);
            else AD_SCANS.remove(view);
        }
    }

    private static String configuredAdClass(SharedPreferences preferences) {
        String savedClass = preferences.getString("adClass", null);
        // Older builds also wrote this preference automatically based on child
        // position. Such values may identify the entire screen. Ignore them
        // unless the user explicitly edited the class setting.
        if (savedClass == null || savedClass.trim().isEmpty()
                || !preferences.getBoolean("adClassExplicit", false)) return defaultAdClass();
        savedClass = savedClass.trim();
        if (savedClass.startsWith("android.") || savedClass.startsWith("androidx.")
                || savedClass.equals("com.android.internal.policy.DecorView")) return defaultAdClass();
        return classExists(savedClass) ? savedClass : defaultAdClass();
    }

    private static boolean supportsLegacyChMatePlus(Context context) {
        if (context == null) return false;
        try {
            PackageInfo packageInfo = context.getPackageManager().getPackageInfo(
                    context.getPackageName(),
                    0
            );
            String versionName = packageInfo.versionName;
            return "0.8.10.191 dev".equals(versionName)
                    || "0.8.10.226 dev".equals(versionName)
                    || "0.8.10.242 dev".equals(versionName)
                    || "0.8.10.243 dev".equals(versionName);
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to determine ChMate version for compatibility controls", error);
            return false;
        }
    }

    private static boolean supportsThreadListAlignment(Context context) {
        if (context == null) return false;
        try {
            String version = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0).versionName;
            return "0.8.10.191 dev".equals(version) || "0.8.10.226 dev".equals(version)
                    || "0.8.10.241".equals(version)
                    || "0.8.10.242 dev".equals(version)
                    || "0.8.10.243 dev".equals(version);
        } catch (Throwable error) {
            return false;
        }
    }

    private static String defaultAdClass() {
        return DefaultAdClass.VALUE;
    }

    // The built-in classes belong to the installed APK, whose class loader does
    // not change within this process. A failed lookup is expensive too: 191
    // otherwise constructs three ClassNotFoundExceptions for every visited View.
    private static final class DefaultAdClass {
        static final String VALUE = resolveDefaultAdClass();
    }

    private static String resolveDefaultAdClass() {
        if (classExists(AD_CLASS_243)) return AD_CLASS_243;
        if (classExists(AD_CLASS_242)) return AD_CLASS_242;
        if (classExists(AD_CLASS_241)) return AD_CLASS_241;
        return AD_CLASS_191;
    }

    private static boolean classExists(String className) {
        try {
            Class.forName(className, false, Haiagaru.class.getClassLoader());
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static Switch addSwitch(
            LinearLayout layout,
            Context context,
            String title,
            boolean checked
    ) {
        Switch widget = new LiveSettings.Toggle(context);
        widget.setText(title);
        widget.setChecked(checked);
        LinearLayout.LayoutParams params = rowParams(context);
        layout.addView(widget, params);
        return widget;
    }

    private static void addHissiViewerToolbarButtonControl(
            Activity activity,
            LinearLayout layout,
            SharedPreferences preferences
    ) {
        String[] labels = new String[]{
                text("更新", "Refresh"),
                text("URLコピー", "Copy URL"),
                text("全レスコピー", "Copy all posts"),
                text("本文コピー", "Copy page text"),
                text("日付", "Date"),
                text("ID/ﾜｯﾁｮｲ検索", "ID/Wacchoi search"),
                text("分析", "Analysis"),
                text("文字サイズ", "Text size"),
                text("配色", "Theme"),
                text("調整", "Adjust")
        };
        Button button = new Button(activity);
        button.setAllCaps(false);
        button.setText(text("必死チェッカー上部ボタンの表示項目を選択",
                "Choose checker toolbar buttons"));
        layout.addView(button, rowParams(activity));
        button.setOnClickListener(view -> {
            int savedMask = preferences.getInt(
                    HISSI_VIEWER_TOOLBAR_BUTTONS_KEY, ALL_HISSI_TOOLBAR_BUTTONS);
            boolean[] selected = new boolean[labels.length];
            // Keep Adjust separate: old nine-bit masks must retain its previously always-visible default.
            for (int index = 0; index < selected.length; index++) {
                selected[index] = index == HISSI_TOOLBAR_BUTTON_COUNT
                        ? preferences.getBoolean("hissiViewerShowAdjust", true)
                        : (savedMask & (1 << index)) != 0;
            }
            new HaiagaruDialog.Builder(activity)
                    .setTitle(text("上部に表示するボタン", "Checker toolbar buttons"))
                    .setMultiChoiceItems(labels, selected,
                            (dialog, which, checked) -> selected[which] = checked)
                    .setNeutralButton(text("すべて表示", "Show all"), (dialog, which) -> {
                        preferences.edit().putInt(HISSI_VIEWER_TOOLBAR_BUTTONS_KEY,
                                ALL_HISSI_TOOLBAR_BUTTONS).putBoolean("hissiViewerShowAdjust", true).apply();
                        Toast.makeText(activity,
                                text("すべてのボタンを表示します", "All toolbar buttons are shown"),
                                Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(text("キャンセル", "Cancel"), null)
                    .setPositiveButton(text("保存", "Save"), (dialog, which) -> {
                        int mask = 0;
                        for (int index = 0; index < HISSI_TOOLBAR_BUTTON_COUNT; index++) {
                            if (selected[index]) mask |= 1 << index;
                        }
                        preferences.edit().putInt(HISSI_VIEWER_TOOLBAR_BUTTONS_KEY, mask)
                                .putBoolean("hissiViewerShowAdjust", selected[HISSI_TOOLBAR_BUTTON_COUNT]).apply();
                        Toast.makeText(activity,
                                text("上部ボタンの表示を保存しました", "Toolbar button visibility saved"),
                                Toast.LENGTH_SHORT).show();
                    })
                    .show();
        });
    }

    private static EditText addTextField(
            LinearLayout layout,
            Context context,
            String title,
            String initialValue
    ) {
        TextView label = new TextView(context);
        label.setText(title);
        layout.addView(label, rowParams(context));

        EditText editText = new EditText(context);
        editText.setSingleLine(false);
        editText.setText(initialValue == null ? "" : initialValue);
        layout.addView(editText);
        return editText;
    }

    static Spinner addSpinner(
            LinearLayout layout,
            Context context,
            String title,
            String[] values,
            int selected
    ) {
        TextView label = new TextView(context);
        label.setText(title);
        layout.addView(label, rowParams(context));
        Spinner spinner = new LiveSettings.Choice(context);
        spinner.setAdapter(new ArrayAdapter<>(context,
                android.R.layout.simple_spinner_dropdown_item, values));
        spinner.setSelection(Math.max(0, Math.min(selected, values.length - 1)));
        layout.addView(spinner, rowParams(context));
        return spinner;
    }

    private static LinearLayout.LayoutParams rowParams(Context context) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.topMargin = dp(context, 20);
        return params;
    }

    private static void restart(Activity activity) {
        Toast.makeText(
                activity.getApplicationContext(),
                text("アプリを再起動しています...", "Restarting now..."),
                Toast.LENGTH_SHORT
        ).show();

        Intent intent = new Intent();
        intent.setClassName(activity.getPackageName(), "jp.syoboi.a2chMate.activity.HomeActivity");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);

        new Handler(Looper.getMainLooper()).postDelayed(
                () -> Process.killProcess(Process.myPid()),
                200
        );
    }

    private static int statusBarHeight(Context context) {
        int id = context.getResources().getIdentifier("status_bar_height", "dimen", "android");
        return id > 0 ? context.getResources().getDimensionPixelSize(id) : 0;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static String value(EditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString();
    }

    private static int parsePostHistoryCount(String rawValue, int fallback) {
        try {
            int value = Integer.parseInt(rawValue.trim());
            if (value >= 0 && value <= MAX_CHMATE_POST_DATA_LIST_COUNT) return value;
        } catch (RuntimeException ignored) {
        }
        return Math.max(0, Math.min(fallback, MAX_CHMATE_POST_DATA_LIST_COUNT));
    }

    private static int parseNgRegistrationLimit(String rawValue, int fallback) {
        try {
            int value = Integer.parseInt(rawValue.trim());
            if (value >= 0 && value <= MAX_NG_REGISTRATION_LIMIT) return value;
        } catch (RuntimeException ignored) {
        }
        return Math.max(0, Math.min(fallback, MAX_NG_REGISTRATION_LIMIT));
    }

    static String text(String japanese, String english) {
        SharedPreferences prefs = preferencesOrNull();
        String language = prefs == null ? "ja" : prefs.getString("settingsLanguage", "ja");
        return SettingsLanguage.text(language, Locale.getDefault(), japanese, english);
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    static boolean automaticFoldMode() {
        SharedPreferences prefs = preferencesOrNull();
        return prefs != null && prefs.getBoolean("automaticFoldMode", false);
    }

    static boolean siteCardsEnabled() {
        SharedPreferences prefs = preferencesOrNull();return MobileMediaPolicy.allowed(MobileMediaPolicy.WEB) && prefs != null && prefs.getBoolean("siteCardsEnabled", false);
    }
    static int siteCardMaxPerResponse() {
        SharedPreferences prefs = preferencesOrNull();
        int value = prefs == null ? 2 : prefs.getInt(SiteCards.MAX_PER_RESPONSE_KEY, 2);
        return Math.max(1, Math.min(20, value));
    }
    static int siteCardCacheHours() {
        SharedPreferences prefs = preferencesOrNull();
        int value = prefs == null ? 24 : prefs.getInt(SiteCards.CACHE_HOURS_KEY, 24);
        return Math.max(1, Math.min(168, value));
    }
    static long siteCardCacheDurationMillis() { return siteCardCacheHours() * 60L * 60L * 1000L; }
    static boolean siteCardImages() {
        SharedPreferences prefs = preferencesOrNull();return prefs == null || prefs.getBoolean("siteCardImages", true);
    }
    static String siteCardExcludedUrls(){
        SharedPreferences prefs=preferencesOrNull();
        return prefs==null?SiteCardExclusions.DEFAULT:prefs.getString(SiteCardExclusions.KEY,SiteCardExclusions.DEFAULT);
    }
    private static void showSiteCardExclusions(Activity activity){
        EditText input=new EditText(activity);input.setSingleLine(false);input.setMinLines(4);input.setMaxLines(10);
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE|android.text.InputType.TYPE_TEXT_VARIATION_URI);
        input.setText(siteCardExcludedUrls());input.setHint("https://imgur.com/\nexample.com\nhttps://example.org/news/");
        input.setContentDescription("リンクカードから除外するURL（1行に1つ）");
        HaiagaruDialog dialog=new HaiagaruDialog.Builder(activity).setTitle("リンクカードから除外するURL")
                .setMessage("1行に1つ、URLまたはドメインを入力してください。配下のサブドメインも対象です。パスを指定すると、そのページと配下だけを除外します。\n\n元のリンクと画像・動画の添付表示は残します。除外を解除するには行を削除してください。空欄で保存すると追加の除外はなくなります。")
                .setView(input).setNegativeButton("キャンセル",null).setNeutralButton("初期値",null).setPositiveButton("保存",null).create();
        dialog.show();
        dialog.getButton(-3).setOnClickListener(v->{input.setText(SiteCardExclusions.DEFAULT);input.setError(null);dialog.refresh();});
        dialog.getButton(-1).setOnClickListener(v->{
            try{
                String value=SiteCardExclusions.normalize(input.getText().toString());
                preferences(activity).edit().putString(SiteCardExclusions.KEY,value).apply();
                SiteCards.changed();dialog.dismiss();
            }catch(IllegalArgumentException invalid){input.setError(invalid.getMessage());dialog.refresh();}
        });
    }

    /** ResEdit also prepares the BE account popup; only its main overflow owns upload actions. */
    static boolean isPostingOverflowMenu(Context context, Menu menu) {
        if (context == null || menu == null) return false;
        final String version;
        try {
            version = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException ignored) { return false; }
        final int versionItem, uploadHistoryItem;
        // Native menu IDs verified in both the activity and dialog overflow XMLs.
        // Require both markers even when native visibility rules hide either item.
        switch (version) {
            case "0.8.10.191 dev": versionItem = 0x7f0a018f; uploadHistoryItem = 0x7f0a02f7; break;
            case "0.8.10.226 dev": versionItem = 0x7f090128; uploadHistoryItem = 0x7f090304; break;
            case "0.8.10.241": versionItem = 0x7f09017a; uploadHistoryItem = 0x7f0902f7; break;
            case "0.8.10.242 dev": versionItem = 0x7f09017e; uploadHistoryItem = 0x7f090301; break;
            default: return false;
        }
        return menu.findItem(versionItem) != null && menu.findItem(uploadHistoryItem) != null;
    }

    static boolean externalBoardAuthMenuEnabled(Context context) {
        return context != null && preferences(context).getBoolean("showExternalBoardAuthMenu", true);
    }

    static boolean preparePostingMenu(Context context, Menu menu, int itemId, String key) {
        if (context == null || menu == null) return false;
        if (!isPostingOverflowMenu(context, menu)) {
            menu.removeItem(itemId);
            return false;
        }
        boolean visible = preferences(context).getBoolean(key, "showExternalBoardAuthMenu".equals(key));
        MenuItem existing = menu.findItem(itemId);
        if (existing != null) existing.setVisible(visible);
        return visible && existing == null;
    }

    private static SharedPreferences preferencesOrNull() {
        Context context = applicationContext;
        return context == null ? null : preferences(context);
    }

    public static boolean hideChainedAbone() {
        SharedPreferences prefs = preferencesOrNull();
        return prefs != null && prefs.getBoolean(ChainAboneVisibility.KEY, false);
    }

    static boolean hideCopyPasteAbone() {
        SharedPreferences prefs = preferencesOrNull();
        return prefs != null && prefs.getBoolean(ChainAboneVisibility.COPY_PASTE_KEY, false);
    }

    public static boolean hideNgWordIdReplies() {
        SharedPreferences prefs = preferencesOrNull();
        return prefs != null && prefs.getBoolean("hideNgWordIdReplies", false);
    }

    public static boolean posterIdChainNgOptimizationEnabled() {
        SharedPreferences prefs = preferencesOrNull();
        return prefs == null || prefs.getBoolean(PosterIdChainNg.PERFORMANCE_KEY, true);
    }

    public static boolean hideShowHiddenNgMenu() {
        SharedPreferences prefs = preferencesOrNull();
        return prefs != null && prefs.getBoolean("hideShowHiddenNgMenu", false);
    }

    public static boolean deleteReadThreadsLongPressEnabled() {
        SharedPreferences prefs = preferencesOrNull();
        return prefs == null || prefs.getBoolean(DeleteReadThreads.LONG_PRESS_KEY, true);
    }

    /** 0=automatic, 1=hissi.org, 2=Kyodemo, 3=both. Shared by all supported ChMate versions. */
    public static int hissiCheckerMode() {
        SharedPreferences prefs = preferencesOrNull();
        if (prefs == null) return 0;
        int mode = prefs.getInt(HISSI_CHECKER_MODE_KEY, 0);
        return mode < 0 || mode > 3 ? 0 : mode;
    }

    /** Runtime display choice. Keep patch-time availability separate for URL expansion. */
    public static boolean dedicatedViewerEnabled() {
        SharedPreferences prefs = preferencesOrNull();
        return prefs == null || prefs.getBoolean(DEDICATED_VIEWER_ENABLED_KEY, true);
    }

    static boolean imageRotationButtonEnabled(Context context) {
        return context != null && preferences(context).getBoolean("imageViewerRotationButton", true);
    }

    /** Returns whether the patch-time dedicated checker Activity was registered. */
    public static boolean dedicatedCheckerViewerAvailable() {
        Context context = applicationContext;
        if (context == null) return false;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("haiagaru-hissi://hissi.org/read.php/test/1/1.html"));
            intent.setPackage(context.getPackageName());
            return context.getPackageManager().resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY) != null;
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Unable to detect the dedicated checker viewer", error);
            return false;
        }
    }

    public static Context applicationContextForExtension() {
        return applicationContext;
    }

    static final String HIDE_DEVICE_INFO_ONLY_WARNING = "hideDeviceInfoOnlyWarning";
    static final String HIDE_DEVICE_INFO_ONLY_WARNING_LABEL = "「端末情報以外にも何か書いてください」を非表示";
    static final String HIDE_DEVICE_INFO_ONLY_WARNING_HELP =
            "ChMate 242のみ。端末情報だけを入力した際の案内を隠し、書き込みを続行できます。その他の入力チェックとサーバー側の判定は通常どおりです。初期ONです。";

    public static boolean hideDeviceInfoOnlyWarning() {
        return FeatureSwitches.enabled(HIDE_DEVICE_INFO_ONLY_WARNING, true);
    }

    public static int mediaAutoFetchMode() {
        if (MobileMediaPolicy.manualMediaOnly()) return 3;
        return MobileMediaPolicy.videoMode(MobileMediaPolicy.videoConfigured(),MobileMediaPolicy.wifi());
    }
    public static int gifAutoFetchMode() {
        if (MobileMediaPolicy.manualMediaOnly()) return 3;
        return MobileMediaPolicy.gifMode(MobileMediaPolicy.gifConfigured(),MobileMediaPolicy.wifi(),mediaImageFetchEnabled());
    }

    static boolean legacyAutoReloadEnabled() {
        SharedPreferences prefs = preferencesOrNull();
        return prefs == null || prefs.getBoolean(LegacyAutoReload.KEY, true);
    }

    static boolean autoReloadOption(String key) {
        SharedPreferences prefs = preferencesOrNull();
        return prefs != null && prefs.getBoolean(key, false);
    }

    public static int autoReloadIntervalSeconds() {
        SharedPreferences prefs = preferencesOrNull();
        return Math.max(10, Math.min(1800, prefs == null ? 10 : prefs.getInt("autoReloadInterval", 10)));
    }

    public static int threadTitleSpacingPercent() {
        SharedPreferences prefs = preferencesOrNull();
        int percent = prefs == null ? 100 : prefs.getInt("threadTitleSpacingPercent", 100);
        return Math.max(100, Math.min(200, percent)) / 5 * 5;
    }

    public static float postEditorTextSizeSp() {
        SharedPreferences prefs = preferencesOrNull();
        if (prefs == null) return 0;
        float size = prefs.contains("postEditorCustomTextSizeSp")
                ? prefs.getFloat("postEditorCustomTextSizeSp", 0) : prefs.getInt("postEditorTextSizeSp", 0);
        return PostEditorSizeValue.valid(size) ? size : 0;
    }

    public static boolean videoViewerEnabled() {
        Context context=applicationContext;
        return mediaViewerAvailable() && (VideoPlaybackDestination.supported(context)
                ? VideoPlaybackDestination.mode(context) == VideoPlaybackDestination.DEDICATED
                : preferences(context).getBoolean("videoViewerEnabled",true));
    }

    public static boolean mediaViewerAvailable() {
        Context context = applicationContext;
        if (!VideoViewerActivity.installed(context)) return false;
        try {
            String version = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
            return "0.8.10.191 dev".equals(version) || "0.8.10.226 dev".equals(version)
                    || "0.8.10.241".equals(version) || "0.8.10.242 dev".equals(version);
        } catch (Exception ignored) { return false; }
    }

    public static boolean mediaImageFetchEnabled() {return MobileMediaPolicy.allowed(MobileMediaPolicy.IMAGE);}

    private static int boundedMediaSetting(String raw, int fallback, int maximum) {
        try {
            int value = Integer.parseInt(raw.trim());
            if (value >= 1 && value <= maximum) return value;
        } catch (RuntimeException ignored) {}
        return Math.max(1, Math.min(maximum, fallback));
    }

    public static int videoThumbnailMaxMb() {
        SharedPreferences prefs = preferencesOrNull();
        return Math.max(1, Math.min(1024, prefs == null ? 24 : prefs.getInt("videoThumbnailMaxMb", 24)));
    }

    public static int videoThumbnailTimeoutSeconds() {
        SharedPreferences prefs = preferencesOrNull();
        return Math.max(1, Math.min(600, prefs == null ? 20 : prefs.getInt("videoThumbnailTimeoutSeconds", 20)));
    }

    private static int previewNumber(String raw, int fallback, int maximum) {
        try { int n = Integer.parseInt(raw.trim()); if (n >= 0 && n <= maximum) return n; }
        catch (RuntimeException ignored) {}
        return fallback;
    }
    public static boolean videoPreviewFourEnabled() {
        SharedPreferences p = preferencesOrNull();
        return p != null && p.getBoolean("videoPreviewFour", false);
    }
    public static boolean videoPreviewWifiOnly() {
        SharedPreferences p = preferencesOrNull();
        return p == null || p.getBoolean("videoPreviewWifiOnly", true);
    }
    public static int videoPreviewMinimumSeconds() {
        SharedPreferences p = preferencesOrNull();
        return Math.max(0, Math.min(86459, p == null ? 60 : p.getInt("videoPreviewMinimumSeconds", 60)));
    }
    public static int videoPreviewCount() {
        SharedPreferences p = preferencesOrNull();
        return Math.max(1, Math.min(64, p == null ? 4 : p.getInt("videoPreviewCount", 4)));
    }

    public static boolean directBodySelectionEnabled() {
        SharedPreferences prefs = preferencesOrNull();
        return prefs != null && prefs.getBoolean("directBodySelection", false);
    }
    public static boolean directCopyAnchorsEnabled() {
        SharedPreferences prefs = preferencesOrNull();
        return prefs == null || prefs.getBoolean("directCopyAnchors", true);
    }

    public static boolean xPostPreviewEnabled() {
        SharedPreferences prefs = preferencesOrNull();
        return MobileMediaPolicy.allowed(MobileMediaPolicy.X) && prefs != null && prefs.getBoolean("xPostPreviewEnabled", false);
    }

    public static int xPostWarningThresholdMode() {
        SharedPreferences prefs = preferencesOrNull();
        return prefs == null ? 1 : prefs.getInt("xPostWarningThresholdMode", 1);
    }

    public static boolean xPostPreviewFullText() {
        SharedPreferences prefs = preferencesOrNull();
        return prefs != null && prefs.getBoolean("xPostPreviewFullText", false);
    }

    public static boolean xPostPreviewCollapsible() {
        SharedPreferences prefs = preferencesOrNull();
        return prefs != null && prefs.getBoolean("xPostPreviewCollapsible", false);
    }
    public static boolean xPostPreviewActions() {
        SharedPreferences prefs = preferencesOrNull();
        return prefs != null && prefs.getBoolean("xPostPreviewActions", false);
    }

    public static boolean xPostPreviewBrowser() {
        SharedPreferences prefs = preferencesOrNull();
        return prefs != null && prefs.getBoolean("xPostPreviewBrowser", true);
    }

    public static boolean xPostPreviewCard() {
        SharedPreferences prefs = preferencesOrNull();
        return prefs != null && prefs.getBoolean("xPostPreviewCard", false);
    }

    private static final Handler MEDIA_REFRESH_HANDLER = new Handler(Looper.getMainLooper());
    private static long firstMediaCompletion;
    private static final Runnable MEDIA_REFRESH = () -> {
        synchronized (MEDIA_REFRESH_HANDLER) { firstMediaCompletion = 0; }
        Activity activity = resumedActivity.get();
        if (activity != null && !activity.isFinishing() && !activity.isDestroyed())
            refreshImgurList(activity.getWindow().getDecorView());
    };
    static void refreshImgurAttachments() {
        synchronized (MEDIA_REFRESH_HANDLER) {
            long now = android.os.SystemClock.uptimeMillis();
            if (firstMediaCompletion == 0) firstMediaCompletion = now;
            MEDIA_REFRESH_HANDLER.removeCallbacks(MEDIA_REFRESH);
            MEDIA_REFRESH_HANDLER.postAtTime(MEDIA_REFRESH, Math.min(now + 130, firstMediaCompletion + 320));
        }
    }

    private static void refreshImgurList(android.view.View view) {
        if (!view.isShown()) return;
        if (view instanceof android.widget.ListView) {
            android.widget.ListAdapter adapter = ((android.widget.ListView) view).getAdapter();
            if (adapter instanceof android.widget.HeaderViewListAdapter)
                adapter = ((android.widget.HeaderViewListAdapter) adapter).getWrappedAdapter();
            if (adapter instanceof android.widget.BaseAdapter && ExtraQuickFilters.isResponseAdapter(adapter)) {
                ReadingPosition.beforeMediaRefresh(view);
                ((android.widget.BaseAdapter) adapter).notifyDataSetChanged();
                return;
            }
        }
        // Later ChMate generations can host responses in a RecyclerView.
        // Notify only existing visible adapters; never recreate tabs or reorder rows.
        for (Class<?> type = view.getClass(); type != null; type = type.getSuperclass()) {
            if (!"androidx.recyclerview.widget.RecyclerView".equals(type.getName())) continue;
            try {
                Object adapter = type.getMethod("getAdapter").invoke(view);
                if (ExtraQuickFilters.isResponseAdapter(adapter)) {
                    ReadingPosition.beforeMediaRefresh(view);
                    adapter.getClass().getMethod("notifyDataSetChanged").invoke(adapter);
                    return;
                }
            } catch (ReflectiveOperationException | RuntimeException error) {
                Log.w(LOG_TAG, "Could not refresh resolved Imgur attachments", error);
            }
            break;
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) refreshImgurList(group.getChildAt(i));
        }
    }

    static void refreshBoardListAfterReadSortChange() {
        Activity activity = resumedActivity.get();
        if (activity != null) activity.runOnUiThread(() -> {
            BrowsingHistory.refreshVisible(activity);
            if (!ReadThreadsFirst.refreshLegacyAdapterInPlace(activity)) {
                ReadThreadsFirst.refreshRecyclerAdapterInPlace(activity);
            }
            ReadThreadsFirst.refreshComposeSettingDialog(activity);
        });
    }

    private static boolean hideNgThreadGroup() {
        SharedPreferences prefs = preferencesOrNull();
        return prefs != null && prefs.getBoolean("hideNgThreadGroup", false);
    }

    public static java.util.List<?> ngThreadsForDisplay(java.util.List<?> threads) {
        return NgThreadGroup.visible(threads, hideNgThreadGroup());
    }

    public static java.util.List<?> shortThreadsForDisplay(java.util.List<?> threads) {
        return ShortThreadFilter.display(threads, preferencesOrNull());
    }

    public static int hissiViewerTheme() {
        SharedPreferences prefs = preferencesOrNull();
        if (prefs == null) return 0;
        int value = prefs.getInt(HISSI_VIEWER_THEME_KEY, 0);
        return value < 0 || value > 3 ? 0 : value;
    }

    public static void setHissiViewerTheme(int value) {
        SharedPreferences prefs = preferencesOrNull();
        if (prefs != null) prefs.edit().putInt(HISSI_VIEWER_THEME_KEY,
                Math.max(0, Math.min(3, value))).apply();
    }

    public static int hissiViewerTextZoom() {
        SharedPreferences prefs = preferencesOrNull();
        if (prefs == null) return 100;
        int value = prefs.getInt(HISSI_VIEWER_TEXT_ZOOM_KEY, 100);
        return Math.max(100, Math.min(130, value));
    }

    public static void setHissiViewerTextZoom(int value) {
        SharedPreferences prefs = preferencesOrNull();
        int zoom = Math.max(100, Math.min(130, value));
        if (prefs != null) prefs.edit().putInt(HISSI_VIEWER_TEXT_ZOOM_KEY, zoom).apply();
    }

    public static boolean hissiViewerToolbarButtonVisible(int buttonIndex) {
        if (buttonIndex < 0 || buttonIndex >= HISSI_TOOLBAR_BUTTON_COUNT) return false;
        SharedPreferences prefs = preferencesOrNull();
        int mask = prefs == null
                ? ALL_HISSI_TOOLBAR_BUTTONS
                : prefs.getInt(HISSI_VIEWER_TOOLBAR_BUTTONS_KEY, ALL_HISSI_TOOLBAR_BUTTONS);
        return (mask & (1 << buttonIndex)) != 0;
    }

    public static boolean hissiViewerFullscreen() {
        SharedPreferences prefs = preferencesOrNull();
        return prefs != null && prefs.getBoolean(HISSI_VIEWER_FULLSCREEN_KEY, false);
    }

    public static boolean hissiViewerShowAdjust() {
        SharedPreferences prefs = preferencesOrNull();
        return prefs == null || prefs.getBoolean("hissiViewerShowAdjust", true);
    }

    public static boolean hissiViewerCompactHeader() {
        SharedPreferences prefs = preferencesOrNull();
        return prefs != null && prefs.getBoolean("hissiViewerCompactHeader", false);
    }

    public static int hissiScanIntervalSeconds() {
        SharedPreferences prefs = preferencesOrNull();
        return SearchRequestPacing.clampSeconds(prefs == null ? 3
                : prefs.getInt(SearchRequestPacing.HISSI_INTERVAL_KEY, 3));
    }

    public static int kyodemoScanIntervalSeconds() {
        SharedPreferences prefs = preferencesOrNull();
        return SearchRequestPacing.clampSeconds(prefs == null ? 10
                : prefs.getInt(SearchRequestPacing.KYODEMO_INTERVAL_KEY, 10));
    }

    public static int hissiViewerResponseSpacingDp() {
        SharedPreferences prefs = preferencesOrNull();
        int value = prefs == null ? 7 : prefs.getInt("hissiViewerResponseSpacingDp", 7);
        return Math.max(0, Math.min(20, value));
    }

    public static void setHissiViewerResponseSpacingDp(int value) {
        SharedPreferences prefs = preferencesOrNull();
        if (prefs != null) prefs.edit().putInt("hissiViewerResponseSpacingDp",
                Math.max(0, Math.min(20, value))).apply();
    }

    public static int hissiViewerToolbarHeightDp() {
        SharedPreferences prefs = preferencesOrNull();
        int value = prefs == null ? 32 : prefs.getInt("hissiViewerToolbarHeightDp", 32);
        return Math.max(20, Math.min(80, value));
    }

    public static void setHissiViewerToolbarHeightDp(int value) {
        SharedPreferences prefs = preferencesOrNull();
        if (prefs != null) prefs.edit().putInt("hissiViewerToolbarHeightDp",
                Math.max(20, Math.min(80, value))).apply();
    }

    public static int hissiViewerSwipeHistory() {
        SharedPreferences prefs = preferencesOrNull();
        if (prefs == null) return 0;
        int direction = prefs.getInt(HISSI_VIEWER_SWIPE_HISTORY_KEY, 0);
        return direction >= 0 && direction <= 2 ? direction : 0;
    }

    public static boolean kyodemoEnhancedViewer() {
        SharedPreferences prefs = preferencesOrNull();
        return prefs != null && prefs.getBoolean(KYODEMO_ENHANCED_VIEWER_KEY, false);
    }

    private static int viewerTextZoomIndex(int zoom) {
        return Math.max(0, Math.min(6, Math.round((zoom - 100) / 5f)));
    }

    private static final class ConfigSnapshot {
        final boolean hideAd;
        final boolean topAlignShortThreads;
        final boolean removeMonaKey;
        final String cookieClass;
        final String monaKeyFile;
        final String monaKeyName;
        final String adClass;
        final boolean chtoio;
        final boolean edgeReporterId;
        final boolean forceHttps;
        final boolean automaticDat;
        final boolean refreshCellularNetwork;
        final String archiveRouteTemplates;

        private ConfigSnapshot(
                boolean hideAd,
                boolean topAlignShortThreads,
                boolean removeMonaKey,
                String cookieClass,
                String monaKeyFile,
                String monaKeyName,
                String adClass,
                boolean chtoio,
                boolean edgeReporterId,
                boolean forceHttps,
                boolean automaticDat,
                boolean refreshCellularNetwork,
                String archiveRouteTemplates
        ) {
            this.hideAd = hideAd;
            this.topAlignShortThreads = topAlignShortThreads;
            this.removeMonaKey = removeMonaKey;
            this.cookieClass = cookieClass;
            this.monaKeyFile = monaKeyFile;
            this.monaKeyName = monaKeyName;
            this.adClass = adClass;
            this.chtoio = chtoio;
            this.edgeReporterId = edgeReporterId;
            this.forceHttps = forceHttps;
            this.automaticDat = automaticDat;
            this.refreshCellularNetwork = refreshCellularNetwork;
            this.archiveRouteTemplates = archiveRouteTemplates;
        }

        static ConfigSnapshot read(SharedPreferences preferences) {
            return new ConfigSnapshot(
                    preferences.getBoolean("hideAd", true),
                    preferences.getBoolean("topAlignShortThreads", false),
                    preferences.getBoolean("removeMonaKey", false),
                    preferences.getString("cookieClass", DEFAULT_COOKIE_CLASS),
                    preferences.getString("prefMonaKeyFile", DEFAULT_MONAKEY_FILE),
                    preferences.getString("prefMonaKeyName", DEFAULT_MONAKEY_KEY),
                    configuredAdClass(preferences),
                    preferences.getBoolean("chtoio", true),
                    preferences.getBoolean("edgeReporterId", true),
                    preferences.getBoolean("forceHttps", false),
                    preferences.getBoolean("automaticDat", true),
                    preferences.getBoolean("refreshCellularNetwork", true),
                    preferences.getString(
                            ARCHIVE_ROUTE_TEMPLATES_KEY,
                            DEFAULT_ARCHIVE_ROUTE_TEMPLATES
                    )
            );
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof ConfigSnapshot)) return false;
            ConfigSnapshot value = (ConfigSnapshot) other;
            return hideAd == value.hideAd
                    && topAlignShortThreads == value.topAlignShortThreads
                    && removeMonaKey == value.removeMonaKey
                    && chtoio == value.chtoio
                    && edgeReporterId == value.edgeReporterId
                    && forceHttps == value.forceHttps
                    && automaticDat == value.automaticDat
                    && refreshCellularNetwork == value.refreshCellularNetwork
                    && equal(cookieClass, value.cookieClass)
                    && equal(monaKeyFile, value.monaKeyFile)
                    && equal(monaKeyName, value.monaKeyName)
                    && equal(adClass, value.adClass)
                    && equal(archiveRouteTemplates, value.archiveRouteTemplates);
        }

        @Override
        public int hashCode() {
            return 0;
        }

        private static boolean equal(Object first, Object second) {
            return first == second || (first != null && first.equals(second));
        }
    }
}
