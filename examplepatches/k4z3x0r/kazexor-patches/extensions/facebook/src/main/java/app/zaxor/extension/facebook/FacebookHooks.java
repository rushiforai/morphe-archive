// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookHooks.java
// Java / Android API 26+ / Hardened runtime hooks for FeedFilter, Ads, Privacy, HDR, ExternalBrowser, LinkCleaner, Coexistence & Trust

package app.zaxor.extension.facebook;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.ResolveInfo;
import android.content.pm.Signature;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Process;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

@SuppressWarnings("unused")
public final class FacebookHooks {

    public static final String ORIG_META_PREFIX = "com.facebook.";
    public static final String RENAMED_META_PREFIX = "app.zaxor.facebook.";
    public static final String PERM_APP_COMM = "com.facebook.permission.prod.FB_APP_COMMUNICATION";
    public static final String PERM_RECEIVER_ACCESS = "com.facebook.receiver.permission.ACCESS";
    public static final String PERM_APP_COMM_FMT = "com.facebook.permission.%s.FB_APP_COMMUNICATION";
    public static final String STOCK_FACEBOOK_PKG = "com.facebook.katana";
    public static final String CONTENT_SCHEME = "content://";

    /**
     * Startup tasks incompatible with x86_64 ARM binary translation (libhoudini):
     * - MprotectCode / MprotectCodeLaterInit: strips execute bits on translated pages.
     * - InitCrashLoopMitigation: installs ARM64 BRK trap sigaction hook inside libdexload.so causing SIGABRT on libhoudini.
     */
    private static final List<String> TRANSLATED_SKIP_INITS = Collections.unmodifiableList(
            Arrays.asList("MprotectCode", "MprotectCodeLaterInit", "InitCrashLoopMitigation"));

    /** Original Meta Facebook signing cert (DER Base64, SHA-1 8a3c4b26...fa2b9) for own-UID self-trust restoration. */
    private static final String ORIG_META_CERT_B64 =
            "MIICaDCCAdECBEqcRhAwDQYJKoZIhvcNAQEEBQAwejELMAkGA1UEBhMCVVMxCzAJBgNVBAgTAkNBMRIwEAYDVQQH"
            + "EwlQYWxvIEFsdG8xGDAWBgNVBAoTD0ZhY2Vib29rIE1vYmlsZTERMA8GA1UECxMIRmFjZWJvb2sxHTAbBgNVBAMT"
            + "FEZhY2Vib29rIENvcnBvcmF0aW9uMCAXDTA5MDgzMTIxNTIxNloYDzIwNTAwOTI1MjE1MjE2WjB6MQswCQYDVQQG"
            + "EwJVUzELMAkGA1UECBMCQ0ExEjAQBgNVBAcTCVBhbG8gQWx0bzEYMBYGA1UEChMPRmFjZWJvb2sgTW9iaWxlMREw"
            + "DwYDVQQLEwhGYWNlYm9vazEdMBsGA1UEAxMURmFjZWJvb2sgQ29ycG9yYXRpb24wgZ8wDQYJKoZIhvcNAQEBBQAD"
            + "gY0AMIGJAoGBAMIH1R3464yX2TugyMEALJKPqwDcG0L8peZumcwwI+0tIU2CK8WejjXdz19Ex66K3lDX4MQ09QDm"
            + "wTH0ooNPmH/EZAYRXeIBjruw1aPCYb2XWBzP73avxxNabVnohV7NfqzI+HN+eUxgp2HFNrcrEfrI5gP12hotVKoQ"
            + "O4oTwNvBAgMBAAEwDQYJKoZIhvcNAQEEBQADgYEAXum+i8uyUGSNO3QSkKgqHJ3C52oK8vIijx2fnEAHUpxEanAX"
            + "XFqQDVFBgShm20a+ZVniFBYWSDmYIR9KZzFJ+yIyoQ0kdmOyapAx4V+EvBx00UH/mKAtdvhbLIqyVxtkabIy2Odo"
            + "p/fKBPer5Kd1YVkWwHlAZWtYcXRXtCvZKKI=";

    private static final Set<String> TRACKING_PARAMS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "mibextid", "extid", "sfnsn", "fbclid", "rdid", "share_url", "ref_src",
            "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "utm_id",
            "gclid", "dclid", "msclkid", "igsh", "igshid", "si", "_rdr", "paipv", "eav",
            "__cft__[0]", "__tn__", "acontext", "fref"
    )));

    private static final Set<String> META_INTERNAL_DOMAINS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "facebook.com", "fb.com", "fb.watch", "messenger.com", "meta.com", "m.me", "workplace.com"
    )));

    private static final Set<String> SUGGESTED_UNIT_TYPES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "PaginatedPeopleYouMayKnowFeedUnit",
            "GroupsYouShouldJoinFeedUnit",
            "ClientTriggeredQPFeedUnit",
            "VibesRifuQuickPromotionFeedUnit",
            "SocialListPromptFeedUnit",
            "PaginatedGroupsPeopleYouMayInviteFeedUnit",
            "SuggestedShowsFeedUnit"
    )));

    private static final Set<String> MEMORIES_UNIT_TYPES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "ThrowbackPromotionFeedUnit",
            "ThrowbackSectionHeaderFeedUnit",
            "ThrowbackPermalinkStoryFeedUnit",
            "GoodwillThrowbackFeedUnit"
    )));

    private static final ConcurrentHashMap<Class<?>, Method> TYPE_NAME_CACHE = new ConcurrentHashMap<>();
    private static final Method NO_METHOD_SENTINEL;

    static {
        Method sentinel = null;
        try {
            sentinel = Object.class.getMethod("toString");
        } catch (Throwable ignored) {}
        NO_METHOD_SENTINEL = sentinel;
    }

    private static volatile String runningPackageName;
    private static volatile List<Signature> cachedOriginalSigners;

    private FacebookHooks() {}

    public static void setRunningPackage(String pkg) {
        if (pkg != null && !pkg.isEmpty()) runningPackageName = pkg;
    }

    private static String effectiveRunningPackage() {
        String pkg = runningPackageName;
        if (pkg != null && !pkg.isEmpty()) return pkg;
        String buildClone = FacebookSettings.getBuildDefault(FacebookSettings.BUILD_KEY_CLONE_PACKAGE);
        if (buildClone != null && !buildClone.isEmpty()) return buildClone;
        return STOCK_FACEBOOK_PKG;
    }

    /** Routes shared Meta permission literals to our coexisting namespace (package-scoped on clones so clone & main Facebook coexist cleanly). */
    public static String renameSharedPermission(String literal) {
        if (literal == null) return null;
        if (PERM_APP_COMM.equals(literal) || PERM_RECEIVER_ACCESS.equals(literal) || PERM_APP_COMM_FMT.equals(literal)) {
            FacebookLogger.recordHit("meta_perm_renamed");
            String pkg = effectiveRunningPackage();
            String prefix = (pkg != null && !pkg.isEmpty() && !STOCK_FACEBOOK_PKG.equals(pkg))
                    ? ("app.zaxor." + pkg + ".")
                    : RENAMED_META_PREFIX;
            return prefix + literal.substring(ORIG_META_PREFIX.length());
        }
        return literal;
    }

    /** Rewrites com.facebook.katana.* provider authority literals to the running package when cloned (works even in <clinit>). */
    public static String remapOwnAuthority(String literal) {
        if (literal == null || literal.isEmpty()) return literal;
        String pkg = effectiveRunningPackage();
        if (pkg == null || pkg.isEmpty() || STOCK_FACEBOOK_PKG.equals(pkg)) return literal;
        if (literal.startsWith(STOCK_FACEBOOK_PKG + ".")) {
            FacebookLogger.recordHit("clone_authority_remapped");
            return pkg + literal.substring(STOCK_FACEBOOK_PKG.length());
        }
        if (literal.startsWith(CONTENT_SCHEME + STOCK_FACEBOOK_PKG + ".")) {
            FacebookLogger.recordHit("clone_authority_remapped");
            return CONTENT_SCHEME + pkg + literal.substring((CONTENT_SCHEME + STOCK_FACEBOOK_PKG).length());
        }
        return literal;
    }

    /** Skips ARM64 MprotectCode & InitCrashLoopMitigation startup tasks when running translated on x86_64 hosts. */
    public static Set<String> skipAppInitsForTranslatedHost(Set<String> skipped) {
        try {
            if (!isTranslatedArmOnX86(Build.SUPPORTED_ABIS)) return skipped;
            Set<String> merged = skipped == null ? new HashSet<>() : new HashSet<>(skipped);
            merged.addAll(TRANSLATED_SKIP_INITS);
            FacebookLogger.i("Translated x86+arm host detected -> skipping " + TRANSLATED_SKIP_INITS);
            return merged;
        } catch (Throwable ignored) {
            return skipped;
        }
    }

    public static boolean isTranslatedArmOnX86(String[] abis) {
        if (abis == null || abis.length == 0 || abis[0] == null || !abis[0].startsWith("x86")) return false;
        for (String abi : abis) {
            if (abi != null && abi.startsWith("arm")) return true;
        }
        return false;
    }

    /** Fast gate checked before invoking inflateFeedUnit() so we never waste CPU when feed filters are off/paused. */
    public static boolean needsFeedUnitInspection() {
        return FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_SPONSORED_POSTS)
                || FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_SUGGESTED_POSTS)
                || FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_FEED_REELS)
                || FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_META_AI)
                || FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_STORIES_TRAY)
                || FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_MEMORIES_CARDS)
                || FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_SEEN_POSTS)
                || isWaveOActive("hide_ai_detected_posts")
                || isWaveOActive("advanced_feed_filters")
                || isWaveOActive("fb_focus_reading_mode")
                || isWaveOActive("fb_spoiler_shield_mutes")
                || isWaveOActive("fb_feed_focus_lenses")
                || FacebookSettings.isFeatureActive(FacebookPatchFeature.FB_HIDE_MARKETPLACE_WATCH_BANNERS)
                || FacebookSettings.isFeatureActive(FacebookPatchFeature.FB_HIDE_PYMK_GROUPS_SEARCH)
                || FacebookSettings.isFeatureActive(FacebookPatchFeature.FB_HIDE_CREATE_STORY_REEL_CARDS)
                || FacebookSettings.isFeatureActive(FacebookPatchFeature.FB_FEED_SCROLL_POSITION_BOOKMARK)
                || (FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_POSTS_BY_KEYWORDS)
                && FacebookSettings.getParsedMutedKeywords().length > 0);
    }

    /** Fast category-only check (avoids inflateFeedUnit() on direct category matches). */
    public static boolean hideFeedCategory(Object categoryObj) {
        if (categoryObj == null) return false;
        try {
            String cat = (categoryObj instanceof Enum)
                    ? ((Enum<?>) categoryObj).name().toUpperCase(Locale.ROOT)
                    : String.valueOf(categoryObj).toUpperCase(Locale.ROOT);
            if (FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_SPONSORED_POSTS)) {
                if ("SPONSORED".equals(cat) || "PROMOTION".equals(cat)) {
                    FacebookLogger.recordHit("feed_sponsored_blocked");
                    return true;
                }
            }
            if (FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_SUGGESTED_POSTS)) {
                if ("ENGAGEMENT_QP".equals(cat) || "INJECTED_STORY".equals(cat) || "TRENDING".equals(cat)
                        || "RECOMMENDED".equals(cat) || "SUGGESTED".equals(cat) || "PYMK".equals(cat)
                        || "PEOPLE_YOU_MAY_KNOW".equals(cat)) {
                    FacebookLogger.recordHit("feed_suggested_blocked");
                    return true;
                }
            }
            if (FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_FEED_REELS)) {
                if ("FB_SHORTS".equals(cat) || "REELS".equals(cat) || cat.contains("FB_SHORTS")) {
                    FacebookLogger.recordHit("feed_reels_blocked");
                    return true;
                }
            }
            if (FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_META_AI)) {
                if (cat.contains("META_AI") || cat.contains("GEN_AI")) {
                    FacebookLogger.recordHit("feed_meta_ai_blocked");
                    return true;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    /** Shared News Feed funnel filter called from GraphQLFeedUnitEdge helper (category + optional inflated unit). */
    public static boolean hideFeedEdge(Object categoryObj, Object feedUnitObj) {
        try {
            if (hideFeedCategory(categoryObj)) return true;
            if (feedUnitObj == null) return false;

            String typeName = resolveFeedUnitTypeName(feedUnitObj);
            if (typeName != null && !typeName.isEmpty()) {
                if (FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_SPONSORED_POSTS)
                        && "FBMultiAdsFeedUnit".equals(typeName)) {
                    FacebookLogger.recordHit("feed_sponsored_blocked");
                    return true;
                }
                if (FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_SUGGESTED_POSTS)
                        && SUGGESTED_UNIT_TYPES.contains(typeName)) {
                    FacebookLogger.recordHit("feed_suggested_blocked");
                    return true;
                }
                if (FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_FEED_REELS)
                        && (typeName.contains("Shorts") || typeName.contains("Reels"))) {
                    FacebookLogger.recordHit("feed_reels_blocked");
                    return true;
                }
                if (FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_META_AI)
                        && ("XFBFBImplicitMetaAIFeedUnit".equals(typeName) || typeName.contains("MetaAI"))) {
                    FacebookLogger.recordHit("feed_meta_ai_blocked");
                    return true;
                }
                if (FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_STORIES_TRAY)
                        && ("StoriesTrayFeedUnit".equals(typeName) || "DiscoverFeedUnit".equals(typeName))) {
                    FacebookLogger.recordHit("feed_stories_tray_blocked");
                    return true;
                }
                if (FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_MEMORIES_CARDS)
                        && MEMORIES_UNIT_TYPES.contains(typeName)) {
                    FacebookLogger.recordHit("feed_memories_blocked");
                    return true;
                }
            }

            if (FacebookSupersetHooks.isSeenPostHidden(feedUnitObj)) {
                return true;
            }

            if (FacebookWaveOFeedMediaHooks.hideFeedUnitWaveO(feedUnitObj)) {
                return true;
            }

            if (FacebookWaveOInnovationsHooks.hideFeedUnitByInnovations(feedUnitObj)) {
                return true;
            }

            if (FacebookWaveVHooks.hideFeedUnitWaveV(feedUnitObj)) {
                return true;
            }

            if (FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_POSTS_BY_KEYWORDS)) {
                String[] keywords = FacebookSettings.getParsedMutedKeywords();
                if (keywords.length > 0) {
                    String text = String.valueOf(feedUnitObj).toLowerCase(Locale.ROOT);
                    for (String kw : keywords) {
                        if (text.contains(kw)) {
                            FacebookLogger.recordHit("feed_keyword_blocked");
                            return true;
                        }
                    }
                }
            }

            FacebookWaveVHooks.recordViewedFeedUnit(feedUnitObj);
        } catch (Throwable ignored) {}
        return false;
    }

    private static String resolveFeedUnitTypeName(Object feedUnitObj) {
        Class<?> cls = feedUnitObj.getClass();
        Method m = TYPE_NAME_CACHE.get(cls);
        if (m == null) {
            try {
                m = cls.getMethod("getTypeName");
            } catch (Throwable ignored) {
                m = NO_METHOD_SENTINEL;
            }
            if (m != null) TYPE_NAME_CACHE.putIfAbsent(cls, m);
        }
        if (m != null && m != NO_METHOD_SENTINEL) {
            try {
                Object res = m.invoke(feedUnitObj);
                if (res instanceof String) return (String) res;
            } catch (Throwable ignored) {}
        }
        return cls.getSimpleName();
    }

    // ---- Feature Boolean Gates (Called by Bytecode Hooks) ----

    public static boolean hideSponsoredStories() {
        boolean on = FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_SPONSORED_STORIES);
        if (on) FacebookLogger.recordHit("sponsored_stories");
        return on;
    }

    public static boolean blockAdPrefetch() {
        boolean on = FacebookSettings.isFeatureActive(FacebookPatchFeature.BLOCK_AD_PREFETCH);
        if (on) FacebookLogger.recordHit("ad_prefetch_blocked");
        return on;
    }

    public static boolean blockAdTelemetry() {
        boolean on = FacebookSettings.isFeatureActive(FacebookPatchFeature.BLOCK_AD_TELEMETRY);
        if (on) FacebookLogger.recordHit("ad_telemetry_blocked");
        return on;
    }

    public static boolean blockScreenshotDetection() {
        boolean on = FacebookSettings.isFeatureActive(FacebookPatchFeature.BLOCK_SCREENSHOT_DETECTION);
        if (on) FacebookLogger.recordHit("screenshot_detect_blocked");
        return on;
    }

    public static boolean blockReturnRefresh() {
        boolean on = FacebookSettings.isFeatureActive(FacebookPatchFeature.BLOCK_RETURN_REFRESH);
        if (on) FacebookLogger.recordHit("return_refresh_blocked");
        return on;
    }

    // ---- Link Sanitizer & External Browser Redirect ----

    /** Preserves null verbatim; unwraps l.facebook.com/l.php?u=... and strips Meta/UTM tracking params when active. */
    public static String sanitizeSharedUrl(String url) {
        if (url == null || url.isEmpty()) return url;
        if (!FacebookSettings.isFeatureActive(FacebookPatchFeature.SANITIZE_SHARING_LINKS)) {
            return url;
        }
        return sanitizeUrlAlways(url);
    }

    public static String sanitizeUrlAlways(String url) {
        if (url == null || url.isEmpty()) return url;
        String current = unwrapFacebookRedirect(url.trim());
        int qIdx = current.indexOf('?');
        if (qIdx < 0) return current;
        int firstHash = current.indexOf('#');
        if (firstHash >= 0 && firstHash < qIdx) return current;
        int hashIdx = current.indexOf('#', qIdx);
        String base = current.substring(0, qIdx);
        String query = hashIdx >= 0 ? current.substring(qIdx + 1, hashIdx) : current.substring(qIdx + 1);
        String frag = hashIdx >= 0 ? current.substring(hashIdx) : "";
        if (query.isEmpty()) return base + frag;

        String[] pairs = query.split("&");
        StringBuilder kept = new StringBuilder();
        boolean stripped = false;
        for (String pair : pairs) {
            if (pair.isEmpty()) continue;
            int eq = pair.indexOf('=');
            String key = (eq >= 0 ? pair.substring(0, eq) : pair).toLowerCase(Locale.ROOT);
            if (TRACKING_PARAMS.contains(key) || key.startsWith("utm_") || key.startsWith("__cft__")) {
                stripped = true;
                continue;
            }
            if (kept.length() > 0) kept.append('&');
            kept.append(pair);
        }
        if (stripped) FacebookLogger.recordHit("link_sanitized");
        return kept.length() == 0 ? (base + frag) : (base + "?" + kept + frag);
    }

    private static String unwrapFacebookRedirect(String url) {
        try {
            Uri parsed = Uri.parse(url);
            String host = parsed.getHost();
            String path = parsed.getPath();
            if (host != null && ("l.facebook.com".equalsIgnoreCase(host) || "lm.facebook.com".equalsIgnoreCase(host))
                    && "/l.php".equals(path)) {
                String target = parsed.getQueryParameter("u");
                if (target != null && (target.startsWith("https://") || target.startsWith("http://"))) {
                    return target;
                }
            }
        } catch (Throwable ignored) {}
        return url;
    }

    private static boolean isMetaInternalHost(String host) {
        if (host == null || host.isEmpty()) return true;
        String h = host.toLowerCase(Locale.ROOT);
        for (String domain : META_INTERNAL_DOMAINS) {
            if (h.equals(domain) || h.endsWith("." + domain)) return true;
        }
        return false;
    }

    private static boolean isSafeExternalUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        for (int i = 0; i < url.length(); i++) {
            char c = url.charAt(i);
            if (c <= 0x20 || c == '\\' || c == 0x7F) return false;
        }
        Uri uri = Uri.parse(url);
        String scheme = uri.getScheme();
        if (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme)) return false;
        if (uri.getUserInfo() != null && !uri.getUserInfo().isEmpty()) return false;
        String host = uri.getHost();
        return host != null && !host.isEmpty() && !isMetaInternalHost(host);
    }

    /** Convenience 1-arg overload for BrowserLite onCreate(Bundle) hooks (zero extra register pressure). */
    public static boolean redirectExternalBrowser(Activity activity) {
        return activity != null && redirectExternalBrowser(activity, activity.getIntent());
    }

    /** Redirects BrowserLiteDIActivity / BrowserLiteActivity web links to Android's default external browser. */
    public static boolean redirectExternalBrowser(Activity activity, Intent intent) {
        if (activity == null || intent == null) return false;
        if (FacebookAppLock.isCurrentlyLocked()) return false;
        boolean extOn = FacebookSettings.isFeatureActive(FacebookPatchFeature.OPEN_LINKS_EXTERNALLY);
        boolean forensicsOn = isWaveOActive("fb_link_forensics_sheet");
        boolean igCloneOn = isWaveOActive("fb_route_ig_links_to_clone");
        if (!extOn && !forensicsOn && !igCloneOn) return false;
        try {
            Uri data = intent.getData();
            if (data == null) return false;
            String raw = data.toString();
            String cleaned = sanitizeUrlAlways(raw);
            if (!isSafeExternalUrl(cleaned)) return false;

            if (forensicsOn && FacebookWaveOInnovationsHooks.showLinkForensicsSheet(activity, raw, cleaned)) {
                return true;
            }
            if (igCloneOn && FacebookWaveOInnovationsHooks.maybeRouteInstagramLinkToClone(activity, cleaned)) {
                return true;
            }
            if (!extOn) return false;

            Uri cleanUri = Uri.parse(cleaned);
            Intent ext = new Intent(Intent.ACTION_VIEW, cleanUri);
            ext.addCategory(Intent.CATEGORY_BROWSABLE);
            ext.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            // Prevent self-redirect loop if our own package is registered for this URI
            ResolveInfo resolved = activity.getPackageManager().resolveActivity(ext, 0);
            if (resolved != null && resolved.activityInfo != null) {
                ActivityInfo ai = resolved.activityInfo;
                if (activity.getPackageName().equals(ai.packageName)) return false;
            }
            activity.startActivity(ext);
            activity.finish();
            FacebookLogger.recordHit("external_browser_opened");
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Non-invasive Liquid Glass frosted capsule styling on FbMainTabActivity bottom bar when enabled. */
    public static void applyLiquidGlassTabBar(Activity activity) {
        if (activity == null || !FacebookSettings.isFeatureActive(FacebookPatchFeature.LIQUID_GLASS_TAB_BAR)) return;
        try {
            View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            if (decor == null) return;
            Runnable styler = () -> {
                try {
                    View tabBar = findBottomTabBar(decor, activity.getResources().getDisplayMetrics().heightPixels);
                    if (tabBar != null && !"zaxor_glass".equals(tabBar.getTag())) {
                        float dp = activity.getResources().getDisplayMetrics().density;
                        GradientDrawable gd = new GradientDrawable();
                        gd.setCornerRadius(24f * dp);
                        gd.setColor(0xD812141A);
                        gd.setStroke(Math.max(1, Math.round(dp)), 0x44FFFFFF);
                        tabBar.setBackground(gd);
                        tabBar.setElevation(6f * dp);
                        tabBar.setTag("zaxor_glass");
                        FacebookLogger.recordHit("liquid_glass_tabbar");
                    }
                } catch (Throwable ignored) {}
            };
            decor.post(styler);
            decor.postDelayed(styler, 600L);
        } catch (Throwable ignored) {}
    }

    private static View findBottomTabBar(View root, int screenH) {
        if (!(root instanceof ViewGroup)) return null;
        ViewGroup vg = (ViewGroup) root;
        String cls = vg.getClass().getName().toLowerCase(Locale.ROOT);
        if ((cls.contains("tabbar") || cls.contains("navigationbar")) && vg.getHeight() > 80 && vg.getHeight() < 320) {
            int[] loc = new int[2];
            vg.getLocationOnScreen(loc);
            if (loc[1] > screenH * 0.72) return vg;
        }
        for (int i = 0; i < vg.getChildCount(); i++) {
            View found = findBottomTabBar(vg.getChildAt(i), screenH);
            if (found != null) return found;
        }
        return null;
    }

    // ---- Android 14/15 Screenshot & Screen-Recording Detection Blockers (API 26-safe signatures) ----

    /** API-26-safe reflective bridge blocking Android 14+ Activity.registerScreenCaptureCallback. */
    public static void registerScreenCaptureCallback(Activity activity, Executor executor, Object callback) {
        if (blockScreenshotDetection()) return;
        if (activity != null && callback != null && Build.VERSION.SDK_INT >= 34) {
            try {
                Class<?> cbClass = Class.forName("android.app.Activity$ScreenCaptureCallback");
                Method m = Activity.class.getMethod("registerScreenCaptureCallback", Executor.class, cbClass);
                m.invoke(activity, executor, callback);
            } catch (Throwable ignored) {}
        }
    }

    /** API-26-safe reflective bridge blocking Android 15+ WindowManager.addScreenRecordingCallback. */
    public static int addScreenRecordingCallback(WindowManager wm, Executor executor, Consumer<Integer> listener) {
        if (blockScreenshotDetection()) return 0;
        if (wm != null && Build.VERSION.SDK_INT >= 35) {
            try {
                Method m = WindowManager.class.getMethod("addScreenRecordingCallback", Executor.class, Consumer.class);
                Object r = m.invoke(wm, executor, listener);
                if (r instanceof Integer) return (Integer) r;
            } catch (Throwable ignored) {}
        }
        return 0;
    }

    public static void removeScreenRecordingCallback(WindowManager wm, Consumer<Integer> listener) {
        if (blockScreenshotDetection()) return;
        if (wm != null && Build.VERSION.SDK_INT >= 35) {
            try {
                Method m = WindowManager.class.getMethod("removeScreenRecordingCallback", Consumer.class);
                m.invoke(wm, listener);
            } catch (Throwable ignored) {}
        }
    }

    // ---- Conflict-Safe AllowScreenshots (Strictly Yields to X0R Recents Shield!) ----

    public static void addWindowFlags(Window window, int flags) {
        if (window == null) return;
        window.addFlags(filterSecureFlagsForWindow(window, flags));
    }

    public static void setWindowFlags(Window window, int flags, int mask) {
        if (window == null) return;
        if (FacebookAppLock.isRecentsShieldRequired() || FacebookWindowController.isSecureOwned(window)) {
            // Never let Facebook clear an X0R-owned FLAG_SECURE bit!
            int safeMask = mask & ~WindowManager.LayoutParams.FLAG_SECURE;
            int safeFlags = flags & ~WindowManager.LayoutParams.FLAG_SECURE;
            if (safeMask != 0) window.setFlags(safeFlags, safeMask);
            return;
        }
        int filtered = filterSecureFlags(flags);
        window.setFlags(filtered, mask);
    }

    /** 1-for-1 IPUT replacement for WindowManager.LayoutParams.flags (zero register type narrowing / VerifyError risk). */
    public static void setLayoutParamsFlags(WindowManager.LayoutParams lp, int flags) {
        if (lp == null) return;
        lp.flags = filterSecureFlags(flags);
    }

    private static int filterSecureFlagsForWindow(Window window, int flags) {
        if (FacebookAppLock.isRecentsShieldRequired() || FacebookWindowController.isSecureOwned(window)) {
            return flags;
        }
        return filterSecureFlags(flags);
    }

    public static int filterSecureFlags(int flags) {
        if (FacebookAppLock.isRecentsShieldRequired()) return flags;
        if (FacebookSettings.isFeatureActive(FacebookPatchFeature.ALLOW_SCREENSHOTS)) {
            if ((flags & WindowManager.LayoutParams.FLAG_SECURE) != 0) {
                FacebookLogger.recordHit("flag_secure_stripped");
                return flags & ~WindowManager.LayoutParams.FLAG_SECURE;
            }
        }
        return flags;
    }

    // ---- HDR Brightness Clamping (API 26-safe) ----

    public static void setWindowColorMode(Window window, int colorMode) {
        if (window == null) return;
        int mode = colorMode;
        if ((FacebookSettings.isFeatureActive(FacebookPatchFeature.DISABLE_HDR_BRIGHTNESS)
                || FacebookWaveOInnovationsHooks.isAdaptiveThrottleActive())
                && mode == ActivityInfo.COLOR_MODE_HDR) {
            mode = ActivityInfo.COLOR_MODE_DEFAULT;
            FacebookLogger.recordHit("hdr_clamped");
        }
        window.setColorMode(mode);
    }

    public static void setDesiredHdrHeadroom(Window window, float headroom) {
        if (window == null || Build.VERSION.SDK_INT < 34) return;
        float val = headroom;
        if ((FacebookSettings.isFeatureActive(FacebookPatchFeature.DISABLE_HDR_BRIGHTNESS)
                || FacebookWaveOInnovationsHooks.isAdaptiveThrottleActive()) && val > 1.0f) {
            val = 1.0f;
            FacebookLogger.recordHit("hdr_clamped");
        }
        try {
            Method m = Window.class.getMethod("setDesiredHdrHeadroom", float.class);
            m.invoke(window, val);
        } catch (Throwable ignored) {}
    }

    // ---- Own-UID-Only Self-Trust Restoration (Fail-Closed Against Foreign Packages) ----

    public static List<Signature> originalSignersIfOwn(PackageInfo info) {
        if (!isOwnPackage(info)) return null;
        FacebookLogger.recordHit("resigned_trust_restored");
        return metaOriginalSigners();
    }

    public static Signature[] fbnsSignersOf(PackageInfo info) {
        if (info == null) return null;
        return fbnsSignersIfOwn(info, info.signatures);
    }

    public static Signature[] fbnsSignersIfOwn(PackageInfo info, Signature[] reported) {
        if (!isOwnPackage(info)) return reported;
        List<Signature> signers = metaOriginalSigners();
        return signers != null ? signers.toArray(new Signature[0]) : reported;
    }

    /** Fail-closed: strictly matches our own running package and UID — NEVER spoofs foreign com.facebook.katana! */
    public static boolean isOwnPackage(PackageInfo info) {
        if (info == null || info.packageName == null) return false;
        String own = effectiveRunningPackage();
        if (own == null || own.isEmpty() || !own.equals(info.packageName)) return false;
        ApplicationInfo app = info.applicationInfo;
        if (app != null) {
            if (!own.equals(app.packageName)) return false;
            try {
                if (!Process.isIsolated() && app.uid != Process.myUid()) return false;
            } catch (Throwable t) {
                return false;
            }
        }
        return true;
    }

    private static List<Signature> metaOriginalSigners() {
        List<Signature> list = cachedOriginalSigners;
        if (list == null) {
            try {
                byte[] der = Base64.getDecoder().decode(ORIG_META_CERT_B64);
                list = Collections.singletonList(new Signature(der));
                cachedOriginalSigners = list;
            } catch (Throwable ignored) {
                return null;
            }
        }
        return list;
    }

    private static boolean isWaveOActive(String id) {
        FacebookPatchFeature f = FacebookPatchFeature.fromId(id);
        return f != null && FacebookSettings.isFeatureActive(f);
    }
}
