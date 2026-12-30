package app.ra1nify.f4t.extension.twitter;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Host navigation intents shared by every Harpy page. */
final class NavIntents {

    private static final String TAG = "F4THarpy";
    private static final String COMPOSER_ACTIVITY = "com.twitter.composer.ComposerActivity";
    private static final String MAIN_ACTIVITY = "com.x.android.main.MainActivity";

    private NavIntents() {
    }

    private static Uri parseSafeUri(String url) {
        if (url == null || url.trim().isEmpty()) return null;
        try {
            Uri uri = Uri.parse(url.trim());
            String scheme = uri.getScheme();
            if (scheme == null) return null;
            String lower = scheme.toLowerCase(Locale.ROOT);
            if ("http".equals(lower) || "https".equals(lower)
                    || "mailto".equals(lower) || "tel".equals(lower)
                    || "geo".equals(lower)) {
                return uri;
            }
            Log.w(TAG, "blocked unsafe uri scheme: " + lower);
        } catch (Throwable t) {
            Log.w(TAG, "invalid uri: " + url, t);
        }
        return null;
    }

    private static boolean isTwitterHost(Uri uri) {
        if (uri == null) return false;
        String host = uri.getHost();
        if (host == null) return false;
        String lower = host.toLowerCase(Locale.ROOT);
        return "x.com".equals(lower) || lower.endsWith(".x.com")
                || "twitter.com".equals(lower) || lower.endsWith(".twitter.com");
    }

    static void openUrl(Context context, String url) {
        if (context == null) return;
        Uri uri = parseSafeUri(url);
        if (uri == null) return;
        if (isTwitterHost(uri)) {
            // HarpyActivity owns ACTION_VIEW for X/Twitter hosts, so stock fallback must
            // target MainActivity explicitly to avoid looping back into Harpy.
            String selfPkg = context.getPackageName();
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                intent.setComponent(new ComponentName(selfPkg, MAIN_ACTIVITY));
                if (!(context instanceof android.app.Activity)) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                }
                if (intent.resolveActivity(context.getPackageManager()) != null) {
                    context.startActivity(intent);
                    return;
                }
            } catch (Throwable ignored) {
            }
        }
        openExternally(context, url);
    }

    /** Routes directly into X's native MainActivity deeplink handler (e.g. x.com/settings). */
    static void openHostRoute(Context context, String url) {
        if (context == null) return;
        Uri uri = parseSafeUri(url);
        if (uri == null) return;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            intent.setComponent(new ComponentName(context.getPackageName(), MAIN_ACTIVITY));
            if (!(context instanceof android.app.Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        } catch (Throwable ignored) {
            openUrl(context, url);
        }
    }

    /** Opens a general web link honoring the openLinksExternally preference. */
    static void openLink(Context context, String url) {
        if (context == null) return;
        if (parseSafeUri(url) == null) return;
        if (context instanceof HarpyActivity) {
            ((HarpyActivity) context).openWebLink(url);
            return;
        }
        openExternally(context, url);
    }

    /**
     * Opens a URL in an external app/browser excluding the host package so X/Twitter
     * links do not loop back into HarpyActivity via autoVerify.
     */
    static void openExternally(Context context, String url) {
        if (context == null) return;
        Uri uri = parseSafeUri(url);
        if (uri == null) return;
        try {
            PackageManager pm = context.getPackageManager();
            String selfPkg = context.getPackageName();
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            intent.addCategory(Intent.CATEGORY_BROWSABLE);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            ComponentName externalTarget = findExternalHandler(pm, intent, selfPkg);
            if (externalTarget != null) {
                intent.setComponent(externalTarget);
                context.startActivity(intent);
                return;
            }

            if (isTwitterHost(uri)) {
                String scheme = uri.getScheme();
                if ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) {
                    Intent probe = new Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com"));
                    probe.addCategory(Intent.CATEGORY_BROWSABLE);
                    ComponentName browserTarget = findExternalHandler(pm, probe, selfPkg);
                    if (browserTarget != null) {
                        intent.setPackage(browserTarget.getPackageName());
                        context.startActivity(intent);
                        return;
                    }
                }
                Log.w(TAG, "no external browser found for X link: " + url);
                HarpyToast.show(context, HarpyI18n.t("url.cannot_open", "cannot open link"));
                return;
            }

            context.startActivity(intent);
        } catch (Throwable t) {
            Log.w(TAG, "open external url failed: " + url, t);
            HarpyToast.show(context, HarpyI18n.t("url.cannot_open", "cannot open link"));
        }
    }

    private static ComponentName findExternalHandler(PackageManager pm, Intent intent,
                                                     String selfPkg) {
        if (pm == null || intent == null) return null;
        try {
            List<ResolveInfo> resolved = pm.queryIntentActivities(
                    intent, PackageManager.MATCH_DEFAULT_ONLY);
            if (resolved == null) return null;
            for (int i = 0; i < resolved.size(); i++) {
                ResolveInfo info = resolved.get(i);
                if (info == null || info.activityInfo == null) continue;
                String pkg = info.activityInfo.packageName;
                String name = info.activityInfo.name;
                if (pkg != null && name != null && !pkg.equals(selfPkg)) {
                    return new ComponentName(pkg, name);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    static void openTweet(Context context, TweetModel model) {
        if (model != null && model.tweetId > 0) {
            openUrl(context, "https://twitter.com/i/status/" + model.tweetId);
        }
    }

    static void openAuthor(Context context, TweetModel model) {
        if (context == null || model == null || model.authorHandle == null) return;
        String handle = model.authorHandle.trim();
        while (handle.startsWith("@")) {
            handle = handle.substring(1).trim();
        }
        if (handle.isEmpty()) return;
        openUrl(context, "https://twitter.com/" + Uri.encode(handle));
    }

    static void openComposer(Context context) {
        if (context == null) return;
        String selfPkg = context.getPackageName();
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, "");
        if (!(context instanceof android.app.Activity)) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        intent.setComponent(new ComponentName(selfPkg, COMPOSER_ACTIVITY));
        try {
            if (intent.resolveActivity(context.getPackageManager()) != null) {
                context.startActivity(intent);
                return;
            }
        } catch (Throwable t) {
            Log.w(TAG, "open ComposerActivity failed, falling back to MainActivity", t);
        }
        try {
            intent.setComponent(new ComponentName(selfPkg, MAIN_ACTIVITY));
            context.startActivity(intent);
        } catch (Throwable t) {
            Log.w(TAG, "open composer failed", t);
        }
    }

    static void openMedia(Context context, TweetModel model, int index) {
        openMedia(context, model, index, false);
    }

    static void openMedia(Context context, TweetModel model, int index, boolean fromMedia) {
        if (context == null || model == null || model.mediaUrls.isEmpty()) return;
        try {
            Intent intent = new Intent(context, MediaViewerActivity.class);
            ArrayList<String> openUrls = new ArrayList<>();
            ArrayList<String> mediaKinds = new ArrayList<>();
            for (int i = 0; i < model.mediaUrls.size(); i++) {
                openUrls.add(model.mediaOpenUrl(i));
                mediaKinds.add(model.mediaKind(i));
            }
            intent.putStringArrayListExtra("urls", openUrls);
            intent.putStringArrayListExtra("mediaKinds", mediaKinds);
            intent.putExtra("index", Math.max(0, Math.min(index, model.mediaUrls.size() - 1)));
            intent.putExtra("tweetId", model.tweetId);
            intent.putExtra("tweetText", model.text != null ? model.text : "");
            intent.putExtra("retweeted", model.retweeted);
            intent.putExtra("liked", model.liked);
            intent.putExtra("fromMedia", fromMedia);
            if (!(context instanceof android.app.Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        } catch (Throwable t) {
            Log.w(TAG, "open media failed", t);
        }
    }
}
