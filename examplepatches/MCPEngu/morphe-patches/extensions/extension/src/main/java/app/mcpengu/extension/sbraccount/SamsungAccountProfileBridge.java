package app.mcpengu.extension.sbraccount;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.StringReader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Fetches and caches the signed-in Samsung Account's profile avatar URL and display names from
 * Samsung Account's {@code /sa/v1/profile/{userId}} endpoint when running in internal-account
 * mode (where {@code com.osp.app.signin}'s privileged {@code ProfileProvider} is inaccessible).
 */
public final class SamsungAccountProfileBridge {
    private static final String TAG = "app.mcpengu.sbr.Profile";

    private static final String PREF_NAME = "ss_sa_profile";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_PHOTO_URL = "photo_url";
    private static final String KEY_GIVEN_NAME = "given_name";
    private static final String KEY_FAMILY_NAME = "family_name";
    private static final String KEY_ETAG = "etag";
    private static final String KEY_FETCHED_AT = "fetched_at";

    private static final String OSP_USER_PROFILE_PREFIX = "https://api.samsungosp.com/v2/profile/user/user/";
    private static final String SBROWSER_APP_ID = "4oe3617251";

    private static final long CACHE_TTL_MS = 15L * 60L * 1000L;
    private static final long ERROR_BACKOFF_MS = 60L * 1000L;
    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int READ_TIMEOUT_MS = 15_000;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final ExecutorService sProfileExecutor =
            Executors.newSingleThreadExecutor(new ThreadFactory() {
                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "sbr-sa-profile");
                    t.setDaemon(true);
                    return t;
                }
            });

    private static final AtomicBoolean sFetchInFlight = new AtomicBoolean(false);
    private static volatile boolean sFetchedThisProcess;
    private static volatile long sLastFailAtMs;

    private static final Object sCacheLock = new Object();
    private static boolean sCacheLoaded;
    private static String sCachedUserId;
    private static String sCachedPhotoUrl;
    private static String sCachedGivenName;
    private static String sCachedFamilyName;
    private static String sCachedEtag;
    private static long sCachedFetchedAtMs;

    private static final Object sUiLock = new Object();
    private static final WeakHashMap<Object, Boolean> sProfileButtonHelpers = new WeakHashMap<>();
    private static final WeakHashMap<Object, Boolean> sSidePanelHolders = new WeakHashMap<>();

    private static volatile boolean sUiReflectionResolved;
    private static Method sIsB2BAccount;
    private static Method sGetCurrentTab;
    private static Method sIsNativePage;
    private static Method sIsUnifiedHomepageUrl;
    private static Method sGetOppositeTab;

    private static Field sHelperIsForPreview;
    private static Field sHelperContext;
    private static Field sHelperIsSplitTab;
    private static Field sHelperIsCleanedUp;
    private static Field sHelperButton;
    private static Method sHelperUpdateSAProfileImageUrl;

    private static Field sSidePanelBinding;
    private static volatile Method sSidePanelGetRoot;
    private static Method sSidePanelUpdateAccountProfileImage;

    private static final int MAX_PROFILE_RESPONSE_BYTES = 2 * 1024 * 1024;

    private static final class ProfileHttpResponse {
        final int status;
        final String body;
        final String etag;

        ProfileHttpResponse(int status, String body, String etag) {
            this.status = status;
            this.body = body;
            this.etag = etag;
        }
    }

    private SamsungAccountProfileBridge() {
    }

    private static void ensureUiReflectionResolved() {
        if (sUiReflectionResolved) return;
        synchronized (sUiLock) {
            if (sUiReflectionResolved) return;
            ClassLoader cl = SamsungAccountProfileBridge.class.getClassLoader();
            try {
                Class<?> knoxCls = Class.forName(
                        "com.sec.android.app.sbrowser.common.knox.KnoxPolicy", false, cl);
                sIsB2BAccount = knoxCls.getDeclaredMethod("isB2BAccount");
                sIsB2BAccount.setAccessible(true);
            } catch (Throwable t) {
                Log.w(TAG, "Failed resolving KnoxPolicy.isB2BAccount", t);
            }

            try {
                Class<?> tabUtilsCls = Class.forName(
                        "com.sec.android.app.sbrowser.sbrowser_tab.SBrowserTabUtils", false, cl);
                sGetCurrentTab = tabUtilsCls.getDeclaredMethod("getCurrentTab", Activity.class);
                sGetCurrentTab.setAccessible(true);

                Class<?> tabCls = Class.forName(
                        "com.sec.android.app.sbrowser.sbrowser_tab.SBrowserTab", false, cl);
                sIsNativePage = tabCls.getMethod("isNativePage");
                sIsNativePage.setAccessible(true);
                sIsUnifiedHomepageUrl = tabCls.getMethod("isUnifiedHomepageUrl");
                sIsUnifiedHomepageUrl.setAccessible(true);
                sGetOppositeTab = tabCls.getMethod("getOppositeTab");
                sGetOppositeTab.setAccessible(true);
            } catch (Throwable t) {
                Log.w(TAG, "Failed resolving SBrowserTabUtils/SBrowserTab", t);
            }

            try {
                Class<?> helperCls = Class.forName(
                        "com.sec.android.app.sbrowser.quickaccess.ui.page.SamsungAccountProfileButtonHelper",
                        false, cl);
                sHelperIsForPreview = helperCls.getDeclaredField("isForPreview");
                sHelperIsForPreview.setAccessible(true);
                sHelperContext = helperCls.getDeclaredField("context");
                sHelperContext.setAccessible(true);
                sHelperIsSplitTab = helperCls.getDeclaredField("isSplitTab");
                sHelperIsSplitTab.setAccessible(true);
                sHelperIsCleanedUp = helperCls.getDeclaredField("isCleanedUp");
                sHelperIsCleanedUp.setAccessible(true);
                sHelperButton = helperCls.getDeclaredField("button");
                sHelperButton.setAccessible(true);
                sHelperUpdateSAProfileImageUrl = helperCls.getDeclaredMethod("updateSAProfileImageUrl");
                sHelperUpdateSAProfileImageUrl.setAccessible(true);
            } catch (Throwable t) {
                Log.w(TAG, "Failed resolving SamsungAccountProfileButtonHelper", t);
            }

            try {
                Class<?> holderCls = Class.forName(
                        "com.sec.android.app.sbrowser.main_view.side_panel.mobileweb.quick_access.SidePanelDeviceHeaderViewHolder",
                        false, cl);
                sSidePanelBinding = holderCls.getDeclaredField("mBinding");
                sSidePanelBinding.setAccessible(true);
                sSidePanelUpdateAccountProfileImage =
                        holderCls.getDeclaredMethod("updateAccountProfileImage");
                sSidePanelUpdateAccountProfileImage.setAccessible(true);
            } catch (Throwable t) {
                Log.w(TAG, "Failed resolving SidePanelDeviceHeaderViewHolder", t);
            }

            sUiReflectionResolved = true;
        }
    }

    public static void registerProfileButtonHelper(Object helper) {
        if (helper == null) return;
        synchronized (sUiLock) {
            sProfileButtonHelpers.put(helper, Boolean.TRUE);
        }
    }

    public static void registerSidePanelProfileHolder(Object holder) {
        if (holder == null) return;
        synchronized (sUiLock) {
            sSidePanelHolders.put(holder, Boolean.TRUE);
        }
    }

    /**
     * Replacement for {@code SamsungAccountProfileButtonHelper.shouldShowAccountButton()} when
     * internal-account mode is active, bypassing {@code GEDUtils.isGED()},
     * {@code checkSamsungAccountProfileSupportVersion()}, and {@code isSamsungAccountSettingsSupported()}.
     */
    public static boolean shouldShowAccountButton(Object helper) {
        if (helper == null) return false;
        ensureUiReflectionResolved();
        try {
            if (sIsB2BAccount != null) {
                Boolean b2b = (Boolean) sIsB2BAccount.invoke(null);
                if (b2b != null && b2b) {
                    return false;
                }
            }
            if (sHelperIsForPreview != null && sHelperIsForPreview.getBoolean(helper)) {
                return true;
            }
            Object ctxObj = sHelperContext != null ? sHelperContext.get(helper) : null;
            if (!(ctxObj instanceof Activity) || sGetCurrentTab == null) {
                return false;
            }
            Object currentTab = sGetCurrentTab.invoke(null, (Activity) ctxObj);
            if (currentTab == null) {
                return false;
            }
            if (isHomepageTab(currentTab)) {
                return true;
            }
            if (sHelperIsSplitTab != null && sHelperIsSplitTab.getBoolean(helper)
                    && sGetOppositeTab != null) {
                Object oppositeTab = sGetOppositeTab.invoke(currentTab);
                return oppositeTab != null && isHomepageTab(oppositeTab);
            }
        } catch (Throwable t) {
            Log.w(TAG, "shouldShowAccountButton failed", t);
        }
        return false;
    }

    private static boolean isHomepageTab(Object tab) {
        if (tab == null) return false;
        try {
            if (sIsNativePage != null) {
                Boolean nativePage = (Boolean) sIsNativePage.invoke(tab);
                if (nativePage != null && nativePage) return true;
            }
            if (sIsUnifiedHomepageUrl != null) {
                Boolean unified = (Boolean) sIsUnifiedHomepageUrl.invoke(tab);
                if (unified != null && unified) return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static String getProfileImageUrl() {
        if (!SamsungAccountBridge.hasAccount()) {
            return null;
        }
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        ensureCacheLoadedAndMaybeRefresh(ctx);
        synchronized (sCacheLock) {
            return TextUtils.isEmpty(sCachedPhotoUrl) ? null : sCachedPhotoUrl;
        }
    }

    public static String getProfileGivenName() {
        if (!SamsungAccountBridge.hasAccount()) {
            return null;
        }
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        ensureCacheLoadedAndMaybeRefresh(ctx);
        synchronized (sCacheLock) {
            return TextUtils.isEmpty(sCachedGivenName) ? null : sCachedGivenName;
        }
    }

    public static String getProfileFamilyName() {
        if (!SamsungAccountBridge.hasAccount()) {
            return null;
        }
        Context ctx = SamsungAccountBridge.getApplicationContextSafe();
        ensureCacheLoadedAndMaybeRefresh(ctx);
        synchronized (sCacheLock) {
            return TextUtils.isEmpty(sCachedFamilyName) ? null : sCachedFamilyName;
        }
    }

    public static void onAccountSignedIn(Context ctx) {
        Context appCtx = ctx != null ? ctx.getApplicationContext()
                : SamsungAccountBridge.getApplicationContextSafe();
        if (!SamsungAccountBridge.isMainProcess(appCtx)) {
            return;
        }
        sFetchedThisProcess = false;
        sLastFailAtMs = 0L;
        triggerProfileFetchAsync(appCtx, true);
    }

    public static void onAccountSignedOut(Context ctx) {
        Context appCtx = ctx != null ? ctx.getApplicationContext()
                : SamsungAccountBridge.getApplicationContextSafe();
        if (!SamsungAccountBridge.isMainProcess(appCtx)) {
            return;
        }
        clearCache(appCtx);
        sFetchedThisProcess = false;
        sLastFailAtMs = 0L;
        notifyUiHelpersOnMainThread();
    }

    private static void ensureCacheLoadedAndMaybeRefresh(Context ctx) {
        loadCacheIfNeeded(ctx);
        String currentUserId = SamsungAccountBridge.getCurrentUserIdFast();
        boolean needRefresh;
        synchronized (sCacheLock) {
            if (!TextUtils.isEmpty(currentUserId)
                    && !TextUtils.isEmpty(sCachedUserId)
                    && !currentUserId.equals(sCachedUserId)) {
                clearInMemoryCacheLocked();
                if (ctx != null) {
                    ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit().clear().apply();
                }
            }
            boolean userMatches = TextUtils.isEmpty(currentUserId)
                    ? !TextUtils.isEmpty(sCachedUserId)
                    : currentUserId.equals(sCachedUserId);
            long ageMs = System.currentTimeMillis() - sCachedFetchedAtMs;
            needRefresh = !userMatches
                    || !sFetchedThisProcess
                    || sCachedFetchedAtMs <= 0L
                    || ageMs > CACHE_TTL_MS;
        }
        if (needRefresh) {
            triggerProfileFetchAsync(ctx, false);
        }
    }

    private static void loadCacheIfNeeded(Context ctx) {
        synchronized (sCacheLock) {
            if (sCacheLoaded || ctx == null) {
                return;
            }
            SharedPreferences prefs = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            sCachedUserId = prefs.getString(KEY_USER_ID, null);
            sCachedPhotoUrl = prefs.getString(KEY_PHOTO_URL, null);
            sCachedGivenName = prefs.getString(KEY_GIVEN_NAME, null);
            sCachedFamilyName = prefs.getString(KEY_FAMILY_NAME, null);
            sCachedEtag = prefs.getString(KEY_ETAG, null);
            sCachedFetchedAtMs = prefs.getLong(KEY_FETCHED_AT, 0L);
            sCacheLoaded = true;
        }
    }

    private static void clearInMemoryCacheLocked() {
        sCachedUserId = null;
        sCachedPhotoUrl = null;
        sCachedGivenName = null;
        sCachedFamilyName = null;
        sCachedEtag = null;
        sCachedFetchedAtMs = 0L;
    }

    private static void clearCache(Context ctx) {
        synchronized (sCacheLock) {
            clearInMemoryCacheLocked();
            sCacheLoaded = true;
        }
        if (ctx != null) {
            ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit().clear().apply();
        }
    }

    private static void triggerProfileFetchAsync(final Context ctx, final boolean forceRefresh) {
        final Context appCtx = ctx != null ? ctx.getApplicationContext()
                : SamsungAccountBridge.getApplicationContextSafe();
        if (appCtx == null || !SamsungAccountBridge.isMainProcess(appCtx)) return;
        if (!forceRefresh && sLastFailAtMs > 0L
                && (SystemClock.uptimeMillis() - sLastFailAtMs) < ERROR_BACKOFF_MS) {
            return;
        }
        if (!sFetchInFlight.compareAndSet(false, true)) {
            return;
        }
        sProfileExecutor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    fetchProfileBlocking(appCtx, forceRefresh);
                } catch (Throwable t) {
                    Log.w(TAG, "Profile fetch task failed", t);
                } finally {
                    sFetchInFlight.set(false);
                }
            }
        });
    }

    private static void fetchProfileBlocking(Context ctx, boolean forceRefresh) {
        SamsungAccountBridge.AccountAuthInfo auth =
                SamsungAccountBridge.getValidAccountAuthBlocking(ctx, false);
        if (auth == null || TextUtils.isEmpty(auth.userId) || TextUtils.isEmpty(auth.accessToken)) {
            return;
        }

        loadCacheIfNeeded(ctx);
        String prevPhotoUrl;
        String prevUserId;
        String prevEtag;
        synchronized (sCacheLock) {
            prevPhotoUrl = sCachedPhotoUrl;
            prevUserId = sCachedUserId;
            prevEtag = TextUtils.equals(prevUserId, auth.userId) ? sCachedEtag : null;
        }

        String encodedUid;
        try {
            encodedUid = URLEncoder.encode(auth.userId, StandardCharsets.UTF_8.name());
        } catch (Throwable ignored) {
            encodedUid = auth.userId;
        }
        String urlString = OSP_USER_PROFILE_PREFIX + encodedUid;
        String ifNoneMatch = forceRefresh ? null : prevEtag;

        ProfileHttpResponse res = executeOspUserProfileGet(urlString, auth, ifNoneMatch);
        if (res != null && res.status == 401) {
            SamsungAccountBridge.AccountAuthInfo refreshed =
                    SamsungAccountBridge.getValidAccountAuthBlocking(ctx, true);
            if (refreshed != null && !TextUtils.isEmpty(refreshed.accessToken)) {
                auth = refreshed;
                res = executeOspUserProfileGet(urlString, auth, ifNoneMatch);
            }
        }

        if (res != null && res.status == 304) {
            long now = System.currentTimeMillis();
            synchronized (sCacheLock) {
                sCacheLoaded = true;
                sCachedFetchedAtMs = now;
            }
            ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putLong(KEY_FETCHED_AT, now)
                    .apply();
            sFetchedThisProcess = true;
            sLastFailAtMs = 0L;
            return;
        }

        if (res != null && res.status == 200 && !TextUtils.isEmpty(res.body)) {
            try {
                ParsedOspProfile parsed = parseOspUserProfileXml(res.body);
                String photoUrl = parsed.photoUrl;
                String givenName = parsed.givenName;
                String familyName = parsed.familyName;
                String etag = res.etag != null ? res.etag : "";
                long now = System.currentTimeMillis();

                if (!TextUtils.isEmpty(photoUrl)) {
                    Log.i(TAG, "OSP user profile fetched: hasPhoto=true host="
                            + extractSchemeAndHost(photoUrl)
                            + " hasGiven=" + !TextUtils.isEmpty(givenName)
                            + " hasFamily=" + !TextUtils.isEmpty(familyName));
                } else {
                    Log.i(TAG, "OSP user profile fetched: hasPhoto=false hasPhotoFileName="
                            + !TextUtils.isEmpty(parsed.photoFileName)
                            + " hasGiven=" + !TextUtils.isEmpty(givenName)
                            + " hasFamily=" + !TextUtils.isEmpty(familyName)
                            + " nonEmptyTags=" + parsed.nonEmptyTags);
                }

                synchronized (sCacheLock) {
                    sCacheLoaded = true;
                    sCachedUserId = auth.userId;
                    sCachedPhotoUrl = photoUrl;
                    sCachedGivenName = givenName;
                    sCachedFamilyName = familyName;
                    sCachedEtag = etag;
                    sCachedFetchedAtMs = now;
                }
                ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                        .edit()
                        .putString(KEY_USER_ID, auth.userId)
                        .putString(KEY_PHOTO_URL, photoUrl != null ? photoUrl : "")
                        .putString(KEY_GIVEN_NAME, givenName != null ? givenName : "")
                        .putString(KEY_FAMILY_NAME, familyName != null ? familyName : "")
                        .putString(KEY_ETAG, etag)
                        .putLong(KEY_FETCHED_AT, now)
                        .apply();
                sFetchedThisProcess = true;
                sLastFailAtMs = 0L;

                boolean changed = !TextUtils.equals(prevPhotoUrl, photoUrl)
                        || !TextUtils.equals(prevUserId, auth.userId);
                if (!TextUtils.isEmpty(photoUrl) || changed) {
                    notifyUiHelpersOnMainThread();
                }
                return;
            } catch (Throwable t) {
                Log.w(TAG, "Failed parsing OSP user profile XML", t);
            }
        }

        sLastFailAtMs = SystemClock.uptimeMillis();
        int status = res != null ? res.status : -1;
        String errBody = res != null ? sanitizeErrorBody(res.body) : "";
        Log.w(TAG, "OSP user profile fetch failed status=" + status + " body=" + errBody);
    }

    private static ProfileHttpResponse executeOspUserProfileGet(
            String urlString,
            SamsungAccountBridge.AccountAuthInfo auth,
            String ifNoneMatch) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlString);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setUseCaches(false);
            conn.setRequestProperty("Authorization", "Bearer " + auth.accessToken);
            conn.setRequestProperty("x-osp-appId", SBROWSER_APP_ID);
            conn.setRequestProperty("x-osp-userId", auth.userId);
            if (!TextUtils.isEmpty(ifNoneMatch)) {
                conn.setRequestProperty("If-None-Match", ifNoneMatch);
            }

            int status = conn.getResponseCode();
            String etag = conn.getHeaderField("ETag");
            InputStream stream = status >= 400 ? conn.getErrorStream() : conn.getInputStream();
            String body = stream != null ? readStreamFully(stream) : "";
            return new ProfileHttpResponse(status, body, etag);
        } catch (Throwable t) {
            if (conn != null) {
                try {
                    conn.disconnect();
                } catch (Throwable ignored) {
                }
            }
            Log.w(TAG, "OSP user profile HTTP request error", t);
            return null;
        }
    }

    private static final class ParsedOspProfile {
        String photoUrl = "";
        String photoFileName = "";
        String givenName = "";
        String familyName = "";
        final Set<String> nonEmptyTags = new LinkedHashSet<>();
    }

    private static ParsedOspProfile parseOspUserProfileXml(String xml) throws Exception {
        ParsedOspProfile out = new ParsedOspProfile();
        XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
        factory.setNamespaceAware(true);
        try {
            factory.setFeature("http://xmlpull.org/v1/doc/features.html#process-docdecl", false);
        } catch (Throwable ignored) {
        }
        XmlPullParser parser = factory.newPullParser();
        parser.setInput(new StringReader(xml));
        for (int eventType = parser.getEventType(); eventType != XmlPullParser.END_DOCUMENT; eventType = parser.next()) {
            if (eventType == XmlPullParser.START_TAG) {
                String tagName = parser.getName();
                if (tagName == null) continue;
                if ("photographImageFileURLText".equals(tagName)) {
                    String text = safeNextText(parser).trim();
                    if (!TextUtils.isEmpty(text)) {
                        if (text.contains("&amp;")) {
                            text = text.replace("&amp;", "&");
                        }
                        if (text.startsWith("https://")) {
                            out.photoUrl = text;
                            out.nonEmptyTags.add(tagName);
                        }
                    }
                } else if ("photographImageFileName".equals(tagName)) {
                    String text = safeNextText(parser).trim();
                    if (!TextUtils.isEmpty(text)) {
                        out.photoFileName = text;
                        out.nonEmptyTags.add(tagName);
                    }
                } else if ("givenName".equals(tagName)) {
                    String text = safeNextText(parser).trim();
                    if (!TextUtils.isEmpty(text)) {
                        out.givenName = text;
                        out.nonEmptyTags.add(tagName);
                    }
                } else if ("familyName".equals(tagName)) {
                    String text = safeNextText(parser).trim();
                    if (!TextUtils.isEmpty(text)) {
                        out.familyName = text;
                        out.nonEmptyTags.add(tagName);
                    }
                } else if ("loginID".equals(tagName)
                        || "userDisplayName".equals(tagName)
                        || "userName".equals(tagName)
                        || "countryCode".equals(tagName)
                        || "languageCode".equals(tagName)) {
                    String text = safeNextText(parser).trim();
                    if (!TextUtils.isEmpty(text)) {
                        out.nonEmptyTags.add(tagName);
                    }
                }
            }
        }
        return out;
    }

    private static String safeNextText(XmlPullParser parser) {
        try {
            String t = parser.nextText();
            return t != null ? t : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String extractSchemeAndHost(String urlString) {
        try {
            URL u = new URL(urlString);
            return u.getProtocol() + "://" + u.getHost();
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String sanitizeErrorBody(String body) {
        if (TextUtils.isEmpty(body)) return "";
        String cleaned = body.replace('\r', ' ').replace('\n', ' ').trim();
        return cleaned.length() > 250 ? cleaned.substring(0, 250) : cleaned;
    }

    private static String readStreamFully(InputStream in) {
        try (BufferedInputStream bis = new BufferedInputStream(in);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int total = 0;
            int n;
            while ((n = bis.read(buf)) != -1) {
                total += n;
                if (total > MAX_PROFILE_RESPONSE_BYTES) {
                    return "";
                }
                baos.write(buf, 0, n);
            }
            return new String(baos.toByteArray(), StandardCharsets.UTF_8);
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static void notifyUiHelpersOnMainThread() {
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                ensureUiReflectionResolved();
                List<Object> helpers;
                List<Object> holders;
                synchronized (sUiLock) {
                    helpers = new ArrayList<>(sProfileButtonHelpers.keySet());
                    holders = new ArrayList<>(sSidePanelHolders.keySet());
                }

                for (Object helper : helpers) {
                    if (helper == null) continue;
                    try {
                        if (sHelperIsCleanedUp != null && sHelperIsCleanedUp.getBoolean(helper)) {
                            continue;
                        }
                        if (sHelperButton != null) {
                            Object btn = sHelperButton.get(helper);
                            if (btn instanceof View && ((View) btn).getVisibility() != View.VISIBLE) {
                                continue;
                            }
                        }
                        if (sHelperUpdateSAProfileImageUrl != null) {
                            sHelperUpdateSAProfileImageUrl.invoke(helper);
                        }
                    } catch (Throwable t) {
                        Log.w(TAG, "Failed refreshing SamsungAccountProfileButtonHelper", t);
                    }
                }

                for (Object holder : holders) {
                    if (holder == null) continue;
                    try {
                        if (sSidePanelBinding != null) {
                            Object binding = sSidePanelBinding.get(holder);
                            if (binding == null) continue;
                            Method getRoot = sSidePanelGetRoot;
                            if (getRoot == null || getRoot.getDeclaringClass() != binding.getClass()) {
                                getRoot = binding.getClass().getMethod("getRoot");
                                sSidePanelGetRoot = getRoot;
                            }
                            Object root = getRoot.invoke(binding);
                            if (root instanceof View && !((View) root).isAttachedToWindow()) {
                                continue;
                            }
                        }
                        if (sSidePanelUpdateAccountProfileImage != null) {
                            sSidePanelUpdateAccountProfileImage.invoke(holder);
                        }
                    } catch (Throwable t) {
                        Log.w(TAG, "Failed refreshing SidePanelDeviceHeaderViewHolder", t);
                    }
                }
            }
        });
    }
}
