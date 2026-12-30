/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
*/


package app.morphe.extension.instagram.patches;

import static app.morphe.extension.instagram.utils.IgStr.str;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import java.io.IOException;
import java.net.URI;
import java.util.Arrays;
import java.util.regex.Pattern;

import app.morphe.extension.instagram.entity.MediaData;
import app.morphe.extension.instagram.settings.SettingsStatus;
import app.morphe.extension.instagram.utils.Pref;
import android.util.Log;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ShareLinkSanitizer;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.instagram.constants.PostType;
import app.morphe.extension.instagram.constants.Constants;
import app.morphe.extension.instagram.patches.story.StorySeenRequestScope;
import app.morphe.extension.crimera.PikoUtils;

import app.morphe.extension.instagram.settings.ActivityHook;

@SuppressWarnings("unused")
public class Links {
    private static final Pattern VALID_DOMAIN =
            Pattern.compile("[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*(:\\d{1,5})?");
    private static final boolean DISABLE_ADS;
    private static volatile boolean sClipboardRegistered;
    private static volatile String sLastRewrittenClip;
    private static final ShareLinkSanitizer SHARE_LINK_SANITIZER = new ShareLinkSanitizer(
            "instagram.com",
            Arrays.asList("comment_id", "img_index", "open_comments", "story_media_id"),
            Arrays.asList("igsh", "igsi", "utm_source", "utm_medium", "utm_content", "fbclid", "si", "stkn", "mdxt", "cplk", "obrf", "vrfl", "rpxt")
    );

    static {
        DISABLE_ADS = Pref.disableAds() && SettingsStatus.disableAds;
    }

    public static boolean shouldSkipStorySeenRequest() {
        return Pref.viewStoriesAnonymously() && !StorySeenRequestScope.isActive();
    }

    public static boolean shouldBlockOnboardingScreen(String appId) {
        return "com.bloks.www.bloks.ig.ndx.ci.entry.screen".equals(appId)
                || "com.bloks.www.bloks.ig.ndx.ls.entry.screen".equals(appId);
    }

    public static boolean openExternally(String url) {
        try {
            if(Pref.openLinksExternally()) {
                // https://l.instagram.com/?u=<actual url>&e=<tracking id>
                String actualUrl = Uri.parse(url).getQueryParameter("u");
                if (actualUrl != null) {
                    String sanitizedUrl = sanitizeUrl(actualUrl);
                    // actualUrl comes from a bio/DM/comment/caption link anyone can put on
                    // Instagram - without this check a crafted intent:// (or other dangerous
                    // scheme) link would reach ACTION_VIEW unfiltered and could launch an
                    // arbitrary exported component on the device with attacker-chosen extras.
                    String scheme = Uri.parse(sanitizedUrl).getScheme();
                    if (scheme == null
                            || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))) {
                        return false;
                    }
                    // The browser is for other sites: Instagram's own links stay in the app.
                    if (openInApp(sanitizedUrl)) return true;
                    PikoUtils.openUrl(sanitizedUrl,false);
                    return true;
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "openExternally failure", ex);
        }
        return false;
    }

    /** Hands an Instagram link to this app itself, whatever the phone opens such links with. */
    private static boolean openInApp(String url) {
        Uri uri = Uri.parse(url);
        // help. and about. are web pages, the app has nothing of its own to show for them.
        String host = uri.getHost();
        if (!"instagram.com".equalsIgnoreCase(host) && !"www.instagram.com".equalsIgnoreCase(host)
                && !"m.instagram.com".equalsIgnoreCase(host)) return false;
        try {
            Context context = Utils.getContext();
            context.startActivity(new Intent(Intent.ACTION_VIEW, uri)
                    .addCategory(Intent.CATEGORY_BROWSABLE)
                    .setPackage(context.getPackageName())
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            return true;
        } catch (ActivityNotFoundException notHandled) {
            // Not every page has a screen in the app.
            return false;
        }
    }

    /**
     * Android gives a site's links to an app on its own only if the site vouches for the app's
     * signature. Instagram vouches for its own build, not for a patched one, so links open in the
     * browser until the user allows them on this page. No app can do that by itself.
     */
    public static void openLinkSettings(Context context) {
        Uri app = Uri.fromParts("package", context.getPackageName(), null);
        try {
            context.startActivity(new Intent(Settings.ACTION_APP_OPEN_BY_DEFAULT_SETTINGS, app));
        } catch (ActivityNotFoundException missing) {
            context.startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, app));
        }
    }

    // Thanks to InstaEclipse and InstaMoon.
    public static void interceptUri(URI uri) throws IOException{
       boolean shouldBlockUri = false;
        try {
            if (uri != null && uri.getPath() != null) {
                String path = uri.getPath();

                if (path.contains("/api/v2/media/seen/")) {
                    shouldBlockUri = shouldSkipStorySeenRequest();
                    StorySeenRequestScope.onStorySeenRequest(shouldBlockUri);
                } else if (path.contains("/heartbeat_and_get_viewer_count/")) {
                    shouldBlockUri = Pref.viewLiveAnonymously();
                } else if (path.contains("profile_ads/get_profile_ads/")
                        || path.contains("/async_ads/")
                        || path.contains("/feed/injected_reels_media/")
                        || path.contains("/api/v1/ads/graphql/")) {
                    shouldBlockUri = DISABLE_ADS;
                }

            }

        } catch (Exception ex) {
            Logger.printException(() -> "intercept URI failed: ", ex);
        }
        // Exception is hanndled at call.
        if (shouldBlockUri && Pref.pikoDebug()) {
            Log.d("piko", "blocked uri: " + uri);
        }
        if(shouldBlockUri) {
            throw new IOException("Block uri");
        }
    }

    public static String sanitizeUrl(String url){
        try{
            return SHARE_LINK_SANITIZER.sanitize(url, Pref.sanitizeShareLinks());
        } catch (Exception e) {
            Logger.printException(() -> "sanitizeUrl failed: ", e);
        }
        return url;
    }

    public static String sanitizeSharedUrl(String url) {
        return SettingsStatus.sanitizeShareLinks ? sanitizeUrl(url) : url;
    }

    public static String processSharedUrl(String url) {
        // Clean the original Instagram URL before changing its host.
        String sanitizedUrl = sanitizeSharedUrl(url);
        return SettingsStatus.customSharingDomain ? changeDomain(sanitizedUrl) : sanitizedUrl;
    }

    /**
     * Watches clipboard writes while Instagram is in the foreground so "Copy link" on Reels and
     * posts (including Pando/client-built URLs that bypass PermalinkResponseImpl) always gets
     * sanitized and rewritten to the selected embed viewer or custom sharing domain.
     */
    public static void registerClipboardRewriter() {
        registerClipboardRewriter(app.morphe.extension.shared.Utils.getContext());
    }

    public static void registerClipboardRewriter(Context context) {
        if (sClipboardRegistered || context == null) return;
        Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        Runnable attach = () -> {
            if (sClipboardRegistered) return;
            try {
                ClipboardManager cm = (ClipboardManager) appCtx.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm == null) return;
                sClipboardRegistered = true;
                cm.addPrimaryClipChangedListener(() -> {
                    try {
                        if (!cm.hasPrimaryClip()) return;
                        ClipData clip = cm.getPrimaryClip();
                        if (clip == null || clip.getItemCount() == 0) return;
                        CharSequence raw = clip.getItemAt(0).coerceToText(appCtx);
                        if (raw == null) return;
                        String text = raw.toString().trim();
                        if (text.equals(sLastRewrittenClip)) return;
                        String rewritten = rewriteClipboardText(text);
                        if (rewritten == null || rewritten.equals(text)) return;
                        sLastRewrittenClip = rewritten;
                        CharSequence label = clip.getDescription() != null
                                ? clip.getDescription().getLabel() : "link";
                        cm.setPrimaryClip(ClipData.newPlainText(label != null ? label : "link", rewritten));
                    } catch (Throwable ignored) {
                    }
                });
            } catch (Throwable t) {
                Logger.printException(() -> "registerClipboardRewriter failed", t);
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            attach.run();
        } else {
            new Handler(Looper.getMainLooper()).post(attach);
        }
    }

    /** Rewrites a copied Instagram URL if it is a standalone http(s) link; returns null otherwise. */
    static String rewriteClipboardText(String text) {
        if (text == null || text.isEmpty()) return null;
        if (!(text.startsWith("http://") || text.startsWith("https://"))) return null;
        for (int i = 0; i < text.length(); i++) {
            if (Character.isWhitespace(text.charAt(i))) return null;
        }
        // Links to other sites are the user's own: they are copied as they are.
        if (!isInstagramHost(Uri.parse(text).getHost())) return null;
        String rewritten = processSharedUrl(text);
        return rewritten != null && !rewritten.equals(text) ? rewritten : null;
    }

    private static boolean isInstagramHost(String host) {
        if (host == null) return false;
        String lower = host.toLowerCase(java.util.Locale.ROOT);
        return lower.equals("instagram.com") || lower.endsWith(".instagram.com") || lower.equals("instagr.am");
    }

    public static String changeDomain(String url) {
        try {
            String provider = Pref.embedViewerProvider().trim();
            boolean usePreset = !provider.isEmpty()
                    && !"none".equalsIgnoreCase(provider)
                    && !"custom".equalsIgnoreCase(provider);
            String domain = normalizeCustomDomain(usePreset ? provider : Pref.customSharingDomain());
            if (domain.isEmpty()) return url;

            Uri uri = Uri.parse(url);
            String host = uri.getHost();

            if (host == null
                    || !(host.equalsIgnoreCase("instagram.com")
                    || host.equalsIgnoreCase("www.instagram.com")
                    || host.equalsIgnoreCase("instagr.am"))
                    || host.equalsIgnoreCase(domain)) {
                return url;
            }

            // Embed viewer presets only rewrite post & reel links so profile links stay native.
            if (usePreset && !isPostOrReelPath(uri.getPath())) {
                return url;
            }

            return uri.buildUpon().encodedAuthority(domain).build().toString();
        } catch (Exception e) {
            Logger.printException(() -> "changeDomain failed: ", e);
        }
        return url;
    }

    private static boolean isPostOrReelPath(String path) {
        if (path == null || path.isEmpty()) return false;
        String lower = path.toLowerCase(java.util.Locale.ROOT);
        return lower.contains("/p/")
                || lower.contains("/reel/")
                || lower.contains("/reels/")
                || lower.contains("/tv/")
                || lower.contains("/share/");
    }

    public static String customSharingDomainSummary(String customDomain) {
        String domain = normalizeCustomDomain(customDomain);
        return domain.isEmpty() ? str("piko_custom_sharing_domain_desc") : domain;
    }

    private static String normalizeCustomDomain(String customDomain) {
        String domain = customDomain.trim()
                .replaceFirst("^[^/?#]*://", "")
                .replaceFirst("[/?#].*", "")
                .replaceFirst("^[^@]*@", "");

        int portStart = domain.lastIndexOf(':');
        String host = portStart < 0 ? domain : domain.substring(0, portStart);
        String port = portStart < 0 ? "" : domain.substring(portStart);

        String bareHost = host.regionMatches(true, 0, "www.", 0, 4) ? host.substring(4) : host;
        if (!bareHost.isEmpty() && bareHost.indexOf('.') < 0) host += ".com";

        domain = host + port;
        return VALID_DOMAIN.matcher(domain).matches() ? domain : "";
    }

    public static String generatePostLink(Object mediaObject, int position) throws Exception {
        return generatePostLink(new MediaData(mediaObject), position);
    }

    public static String generatePostLink(MediaData mediaData, int position) throws Exception {
        String postShortCode = mediaData.getShortcode();
        PostType postType = mediaData.getPostType();

        String shortTag = "p";
        if(postType.equals(PostType.REEL)){
            shortTag = "reel";
        } else if(postType.equals(PostType.STORY)){
            shortTag = "stories";
            postShortCode = mediaData.getUserData().getUsername();
        }

        String link = String.format(Constants.INSTAGRAM_SHARE_LINK, shortTag, postShortCode);

        if(postType.equals(PostType.STORY)){
            String postID = mediaData.getPostID();
            link+=postID;
        } else if(postType.equals(PostType.CAROUSEL)){
            link+="?img_index="+String.valueOf(position+1);
        }
        return processSharedUrl(link);
    }

}
