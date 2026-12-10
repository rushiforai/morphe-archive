package app.aqua.extension.facebook.browser;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import app.aqua.extension.facebook.settings.FacebookPrefs;
import app.aqua.extension.facebook.shared.FacebookEnv;

/**
 * Redirects Facebook's in-app BrowserLite activities to the user's default external browser,
 * strips Facebook/UTM tracking query parameters (fbclid, mibextid, utm_*, __cft__, __tn__, etc.),
 * and automatically cleans copied links on the system clipboard.
 */
@SuppressWarnings("unused")
public final class FacebookExternalBrowser {
    private static final String TAG = "AquaFbBrowser";

    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
        "fbclid", "mibextid", "rdid", "share_url", "sfnsn", "eav", "paipv",
        "__tn__", "ref", "refid", "ref_src", "ref_url", "acontext",
        "comment_tracking", "tracking", "hrc", "wtsid",
        "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "utm_id",
        "igshid", "si", "gclid", "mc_cid", "mc_eid"
    ));

    private static final AtomicBoolean CLIPBOARD_INSTALLED = new AtomicBoolean(false);
    private static volatile String lastCleanedClip = "";

    private FacebookExternalBrowser() { }

    /**
     * Hooked at the start of BrowserLiteActivity / BrowserLiteDIActivity / DMASecureBrowserActivity
     * onCreate(Bundle). Returns true if redirected to an external browser and finished.
     */
    public static boolean maybeRedirectToExternalBrowser(Activity activity) {
        if (activity == null) return false;
        FacebookEnv.init(activity);
        if (!FacebookPrefs.bool(activity, FacebookPrefs.EXTERNAL_BROWSER, FacebookPrefs.DEFAULT_EXTERNAL_BROWSER)) {
            return false;
        }
        try {
            Intent intent = activity.getIntent();
            if (intent == null) return false;
            String rawUrl = extractUrl(intent);
            if (rawUrl == null || rawUrl.isEmpty()) return false;

            String targetUrl = cleanUrlIfEnabled(activity, rawUrl);
            if (isInternalAuthOrFacebookAccountUrl(targetUrl)) {
                return false;
            }
            if (openExternally(activity, targetUrl)) {
                activity.finish();
                activity.overridePendingTransition(0, 0);
                return true;
            }
        } catch (Throwable failure) {
            Log.w(TAG, "External browser redirect skipped", failure);
        }
        return false;
    }

    /** Registers a lightweight clipboard listener once per process to clean copied Facebook links. */
    public static void installClipboardCleaner(Context context) {
        if (context == null || !CLIPBOARD_INSTALLED.compareAndSet(false, true)) return;
        try {
            Context app = context.getApplicationContext();
            ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return;
            cm.addPrimaryClipChangedListener(() -> {
                try {
                    if (!FacebookPrefs.bool(app, FacebookPrefs.CLEAN_LINKS, FacebookPrefs.DEFAULT_CLEAN_LINKS)) {
                        return;
                    }
                    ClipData clip = cm.getPrimaryClip();
                    if (clip == null || clip.getItemCount() == 0) return;
                    CharSequence cs = clip.getItemAt(0).getText();
                    if (cs == null) return;
                    String original = cs.toString().trim();
                    if (original.isEmpty() || original.equals(lastCleanedClip)) return;
                    if (!looksLikeUrl(original)) return;

                    String cleaned = cleanTrackingUrl(original);
                    if (!cleaned.equals(original)) {
                        lastCleanedClip = cleaned;
                        cm.setPrimaryClip(ClipData.newPlainText("Aqua Clean Link", cleaned));
                        Activity host = FacebookEnv.currentActivity();
                        if (host != null) {
                            boolean vi = FacebookEnv.isVietnamese(host);
                            Toast.makeText(
                                host,
                                vi ? "Đã xóa mã theo dõi khỏi liên kết" : "Cleaned tracking parameters from link",
                                Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
                } catch (Throwable ignored) {
                    // Non-fatal.
                }
            });
        } catch (Throwable failure) {
            Log.w(TAG, "Clipboard cleaner install failed", failure);
        }
    }

    public static String cleanUrlIfEnabled(Context context, String rawUrl) {
        if (rawUrl == null) return null;
        if (!FacebookPrefs.bool(context, FacebookPrefs.CLEAN_LINKS, FacebookPrefs.DEFAULT_CLEAN_LINKS)) {
            return rawUrl;
        }
        return cleanTrackingUrl(rawUrl);
    }

    public static String cleanTrackingUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) return rawUrl;
        String current = unwrapFacebookRedirect(rawUrl.trim());
        try {
            Uri uri = Uri.parse(current);
            String scheme = uri.getScheme();
            if (scheme == null || (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme))) {
                return current;
            }
            Set<String> names = uri.getQueryParameterNames();
            if (names == null || names.isEmpty()) return current;

            boolean changed = false;
            Uri.Builder builder = uri.buildUpon().clearQuery();
            for (String name : names) {
                if (isTrackingParam(name)) {
                    changed = true;
                    continue;
                }
                for (String value : uri.getQueryParameters(name)) {
                    builder.appendQueryParameter(name, value);
                }
            }
            return changed ? builder.build().toString() : current;
        } catch (Throwable ignored) {
            return current;
        }
    }

    private static boolean isTrackingParam(String name) {
        if (name == null || name.isEmpty()) return false;
        String lower = name.toLowerCase(Locale.US);
        if (TRACKING_PARAMS.contains(lower)) return true;
        return lower.startsWith("utm_") || lower.startsWith("__cft__") || lower.startsWith("fb_action_");
    }

    private static String unwrapFacebookRedirect(String url) {
        try {
            Uri uri = Uri.parse(url);
            String host = uri.getHost();
            if (host != null && (host.equalsIgnoreCase("l.facebook.com")
                || host.equalsIgnoreCase("lm.facebook.com")
                || host.equalsIgnoreCase("m.facebook.com"))
                && "/l.php".equals(uri.getPath())) {
                String inner = uri.getQueryParameter("u");
                if (inner != null && !inner.isEmpty()) {
                    try {
                        inner = URLDecoder.decode(inner, StandardCharsets.UTF_8.name());
                    } catch (Throwable ignored) {
                        // Already decoded.
                    }
                    if (inner.startsWith("http://") || inner.startsWith("https://")) {
                        return inner;
                    }
                }
            }
        } catch (Throwable ignored) {
            // Fall through.
        }
        return url;
    }

    private static boolean looksLikeUrl(String text) {
        return (text.startsWith("http://") || text.startsWith("https://")) && !text.contains(" ") && !text.contains("\n");
    }

    private static boolean isInternalAuthOrFacebookAccountUrl(String url) {
        String lower = url.toLowerCase(Locale.US);
        return lower.contains("facebook.com/checkpoint")
            || lower.contains("facebook.com/login")
            || lower.contains("facebook.com/dialog/oauth")
            || lower.contains("accountscenter.facebook.com")
            || lower.contains("accountscenter.meta.com");
    }

    private static String extractUrl(Intent intent) {
        Uri data = intent.getData();
        if (data != null) {
            String s = data.toString();
            if (s.startsWith("http://") || s.startsWith("https://")) return s;
        }
        Bundle extras = intent.getExtras();
        if (extras != null) {
            String[] keys = {
                "BrowserLiteIntent.EXTRA_URL",
                "extra_url",
                "url",
                "uri",
                "BrowserLiteIntent.EXTRA_INITIAL_URL"
            };
            for (String key : keys) {
                Object val = extras.get(key);
                if (val instanceof String) {
                    String s = ((String) val).trim();
                    if (s.startsWith("http://") || s.startsWith("https://")) return s;
                } else if (val instanceof Uri) {
                    String s = val.toString();
                    if (s.startsWith("http://") || s.startsWith("https://")) return s;
                }
            }
        }
        return null;
    }

    @SuppressWarnings("deprecation")
    private static boolean openExternally(Activity activity, String url) {
        try {
            Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            view.addCategory(Intent.CATEGORY_BROWSABLE);
            view.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            PackageManager pm = activity.getPackageManager();
            String selfPkg = activity.getPackageName();
            List<ResolveInfo> handlers = pm.queryIntentActivities(view, PackageManager.MATCH_DEFAULT_ONLY);
            String preferredPkg = null;
            for (ResolveInfo info : handlers) {
                if (info.activityInfo == null) continue;
                String pkg = info.activityInfo.packageName;
                if (pkg == null || pkg.equals(selfPkg)) continue;
                if (preferredPkg == null) {
                    preferredPkg = pkg;
                }
                if (pkg.contains("chrome") || pkg.contains("browser") || pkg.contains("firefox")
                    || pkg.contains("brave") || pkg.contains("edge") || pkg.contains("opera")) {
                    preferredPkg = pkg;
                    break;
                }
            }
            if (preferredPkg == null) return false;
            view.setPackage(preferredPkg);
            activity.startActivity(view);
            return true;
        } catch (Throwable failure) {
            Log.w(TAG, "Failed opening external browser for " + url, failure);
            return false;
        }
    }
}
