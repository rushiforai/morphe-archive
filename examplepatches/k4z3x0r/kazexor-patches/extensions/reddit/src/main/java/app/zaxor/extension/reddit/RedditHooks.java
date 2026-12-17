/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/reddit/src/main/java/app/zaxor/extension/reddit/RedditHooks.java

package app.zaxor.extension.reddit;

import android.app.Activity;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.PersistableBundle;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;

import app.zaxor.aurora.AuroraReflectCache;

@SuppressWarnings("unused")
public final class RedditHooks {

    private static final String EXTRA_IS_SENSITIVE_KEY = "android.content.extra.IS_SENSITIVE";
    private static final Set<Object> AUTO_COLLAPSED_COMMENTS =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<Object, Boolean>()));

    private RedditHooks() {}

    public static void onApplicationCreate(Application app) {
        RedditRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        RedditSettings.markApplied(featureId);
    }

    public static boolean shouldSuppressTelemetry() {
        return RedditSettings.isActive(RedditPatchFeature.TELEMETRY_SHIELD);
    }

    public static boolean shouldInterceptBackPress() {
        return RedditSettings.isActive(RedditPatchFeature.DOUBLE_BACK_EXIT);
    }

    public static boolean shouldBlockScreenshotPopup() {
        if (RedditSettings.isSafeMode()) return false;
        return RedditSettings.isBlockScreenshotPopupEnabled();
    }

    public static boolean shouldSilenceShakeToReport() {
        return RedditSettings.isActive(RedditPatchFeature.SHAKE_REPORT_SILENCER);
    }

    public static boolean interceptShakeToReportActivity(Activity activity) {
        if (activity == null || !shouldSilenceShakeToReport()) return false;
        try {
            activity.finish();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void interceptShakeToReportActivityVoid(Activity activity) {
        interceptShakeToReportActivity(activity);
    }

    public static boolean shouldHidePromotedAds() {
        return RedditSettings.isActive(RedditPatchFeature.PROMOTED_FILTER);
    }

    public static boolean shouldBlockFeedAutoRefresh() {
        return RedditSettings.isActive(RedditPatchFeature.DISABLE_FEED_AUTO_REFRESH);
    }

    public static Long resolveLinkViewCount(Long stockViewCount) {
        if (RedditSettings.isActive(RedditPatchFeature.HIDE_METRICS_AND_COUNTS)) {
            return null;
        }
        return stockViewCount;
    }

    public static String cacheAndResolveCommentBody(Object comment, String stockBody) {
        if (comment == null || stockBody == null) return stockBody;
        String id = null;
        try {
            Method idGetter = AuroraReflectCache.findPublicMethod(comment.getClass(), "getId");
            if (idGetter == null) {
                idGetter = AuroraReflectCache.findPublicMethod(comment.getClass(), "getUniqueId");
            }
            Object rawId = idGetter != null ? idGetter.invoke(comment) : null;
            if (rawId != null) {
                id = String.valueOf(rawId);
            }
        } catch (Throwable ignored) {}
        if (id == null || id.isEmpty()) {
            id = "c_" + System.identityHashCode(comment);
        }
        return RedditPowerToolsEngine.cacheAndRecoverCommentBody(id, stockBody);
    }

    public static boolean resolveLinkShouldSuppressAsBlank(Object link, boolean stockBlank) {
        if (stockBlank || link == null) return stockBlank;
        return RedditFeedFilterStudio.shouldSuppressLinkModel(link);
    }

    public static boolean resolveCommentCollapsed(Object comment, boolean stockCollapsed) {
        if (comment == null) return stockCollapsed;
        String commentId = null;
        try {
            Method idGetter = AuroraReflectCache.findPublicMethod(comment.getClass(), "getId");
            Object rawId = idGetter != null ? idGetter.invoke(comment) : null;
            if (rawId != null) commentId = String.valueOf(rawId);
        } catch (Throwable ignored) {}

        if (RedditSettings.isActive(RedditPatchFeature.REMEMBER_COLLAPSED_COMMENTS)
                && commentId != null
                && !AUTO_COLLAPSED_COMMENTS.contains(comment)) {
            if (stockCollapsed) {
                RedditSettings.markCommentRememberedCollapsed(commentId, true);
            } else if (RedditSettings.isCommentRememberedCollapsed(commentId)) {
                AUTO_COLLAPSED_COMMENTS.add(comment);
                return true;
            }
        }
        if (stockCollapsed) return true;

        boolean autoModOn = RedditSettings.isActive(RedditPatchFeature.AUTOMOD_COLLAPSER);
        boolean collapseAllOn = RedditSettings.isActive(RedditPatchFeature.COLLAPSE_ALL_COMMENTS);
        if (!autoModOn && !collapseAllOn) {
            return false;
        }
        if (AUTO_COLLAPSED_COMMENTS.contains(comment)) {
            return false;
        }
        try {
            Class<?> cls = comment.getClass();
            if (collapseAllOn) {
                Method depthGetter = AuroraReflectCache.findPublicMethod(cls, "getDepth");
                Object depthObj = depthGetter != null ? depthGetter.invoke(comment) : null;
                if (depthObj instanceof Number && ((Number) depthObj).intValue() == 0) {
                    AUTO_COLLAPSED_COMMENTS.add(comment);
                    return true;
                }
            }
            if (autoModOn) {
                Method authorGetter = AuroraReflectCache.findPublicMethod(cls, "getAuthor");
                Object authorObj = authorGetter != null ? authorGetter.invoke(comment) : null;
                String author = authorObj instanceof String ? ((String) authorObj).trim() : "";
                boolean isAutoMod = "AutoModerator".equalsIgnoreCase(author);
                boolean isStickyBot = false;
                if (!isAutoMod && author.toLowerCase(Locale.ROOT).endsWith("bot")) {
                    Method stickiedGetter = AuroraReflectCache.findPublicMethod(cls, "getStickied");
                    Method distGetter = AuroraReflectCache.findPublicMethod(cls, "getDistinguished");
                    Object stickied = stickiedGetter != null ? stickiedGetter.invoke(comment) : null;
                    Object dist = distGetter != null ? distGetter.invoke(comment) : null;
                    isStickyBot = Boolean.TRUE.equals(stickied) && dist != null;
                }
                if (isAutoMod || isStickyBot) {
                    AUTO_COLLAPSED_COMMENTS.add(comment);
                    return true;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static Object resolveSharePermissionRequester(Object stockRequester) {
        if (stockRequester == null) return null;
        if (!RedditSettings.isActive(RedditPatchFeature.IMAGE_WATERMARK_REMOVER)
                && !RedditSettings.isActive(RedditPatchFeature.MEDIA_AUDIO_DOWNLOADER)) {
            return stockRequester;
        }
        try {
            String name = stockRequester.toString();
            Class<?> cls = stockRequester.getClass();
            if ("DownloadWatermarkedImage".equals(name)) {
                Field direct = AuroraReflectCache.findPublicField(cls, "DownloadMedia");
                if (direct != null) {
                    Object replacement = direct.get(null);
                    if (replacement != null) return replacement;
                }
            } else if ("CopyWatermarkedImage".equals(name)) {
                Field directCopy = AuroraReflectCache.findPublicField(cls, "CopyCapturedImage");
                if (directCopy != null) {
                    Object replacement = directCopy.get(null);
                    if (replacement != null) return replacement;
                }
            }
        } catch (Throwable ignored) {}
        return stockRequester;
    }

    public static Object filterShareResultObject(Object result) {
        if (!(result instanceof String)) {
            return result;
        }
        if (!RedditSettings.isActive(RedditPatchFeature.CLEAN_SHARE_URL_SANITIZER)
                && !RedditSettings.isActive(RedditPatchFeature.LINK_SANITIZER)) {
            return result;
        }
        return RedditLinkSanitizer.sanitizeTextContainingUrls((String) result);
    }

    public static void sanitizeOutgoingShareIntent(Intent intent) {
        if (intent == null) return;
        if (!RedditSettings.isActive(RedditPatchFeature.CLEAN_SHARE_URL_SANITIZER)
                && !RedditSettings.isActive(RedditPatchFeature.LINK_SANITIZER)) {
            return;
        }
        try {
            String text = intent.getStringExtra(Intent.EXTRA_TEXT);
            if (text != null && !text.isEmpty()) {
                String cleaned = RedditLinkSanitizer.sanitizeTextContainingUrls(text);
                if (!text.equals(cleaned)) {
                    intent.putExtra(Intent.EXTRA_TEXT, cleaned);
                }
            }
            String subject = intent.getStringExtra(Intent.EXTRA_SUBJECT);
            if (subject != null && subject.contains("http")) {
                String cleanedSubj = RedditLinkSanitizer.sanitizeTextContainingUrls(subject);
                if (!subject.equals(cleanedSubj)) {
                    intent.putExtra(Intent.EXTRA_SUBJECT, cleanedSubj);
                }
            }
        } catch (Throwable ignored) {}
    }

    public static ClipData sanitizeOutgoingClipData(ClipData clip) {
        if (clip == null || clip.getItemCount() == 0) return clip;
        boolean cleanUrls = RedditSettings.isActive(RedditPatchFeature.CLEAN_SHARE_URL_SANITIZER)
                || RedditSettings.isActive(RedditPatchFeature.LINK_SANITIZER);
        boolean sensitive = !RedditSettings.isSafeMode() && RedditSettings.isIncognitoClipboardEnabled();
        if (!cleanUrls && !sensitive) {
            return clip;
        }
        try {
            ClipData out = clip;
            if (cleanUrls) {
                CharSequence cs = clip.getItemAt(0).getText();
                if (cs != null) {
                    String raw = cs.toString();
                    String cleaned = RedditLinkSanitizer.sanitizeTextContainingUrls(raw);
                    if (!raw.equals(cleaned)) {
                        CharSequence label = clip.getDescription() != null ? clip.getDescription().getLabel() : "url";
                        out = ClipData.newPlainText(label != null ? label : "url", cleaned);
                    }
                }
            }
            if (sensitive && Build.VERSION.SDK_INT >= 33) {
                ClipDescription desc = out.getDescription();
                if (desc != null) {
                    PersistableBundle extras = desc.getExtras();
                    PersistableBundle copy = extras != null ? new PersistableBundle(extras) : new PersistableBundle();
                    copy.putBoolean(EXTRA_IS_SENSITIVE_KEY, true);
                    desc.setExtras(copy);
                }
            }
            return out;
        } catch (Throwable ignored) {
            return clip;
        }
    }

    public static void interceptInAppBrowserVoid(Activity activity) {
        interceptInAppBrowser(activity);
    }

    public static boolean interceptInAppBrowser(Activity activity) {
        if (activity == null) return false;
        if (!RedditSettings.isActive(RedditPatchFeature.EXTERNAL_BROWSER)
                && !RedditSettings.isActive(RedditPatchFeature.LINK_SANITIZER)
                && !RedditSettings.isActive(RedditPatchFeature.ANTIPHISHING_GUARD)) {
            return false;
        }
        try {
            Intent intent = activity.getIntent();
            if (intent == null) return false;
            Uri data = intent.getData();
            String raw = data != null ? data.toString() : intent.getStringExtra("url");
            if (raw == null || raw.isEmpty()) return false;
            if (RedditSettings.isActive(RedditPatchFeature.ANTIPHISHING_GUARD)
                    && RedditLinkSanitizer.isSuspiciousPhishingUrl(raw)) {
                Toast.makeText(activity,
                        RedditSettings.isVietnamese() ? "⚠️ Đã chặn liên kết nghi vấn giả mạo!" : "⚠️ Suspicious phishing link blocked!",
                        Toast.LENGTH_LONG).show();
                activity.finish();
                return true;
            }
            String cleaned = RedditSettings.isActive(RedditPatchFeature.LINK_SANITIZER)
                    ? RedditLinkSanitizer.sanitizeUrl(raw)
                    : raw;
            if (!raw.equals(cleaned)) {
                if (data != null) {
                    intent.setData(Uri.parse(cleaned));
                } else {
                    intent.putExtra("url", cleaned);
                }
            }
            if (RedditSettings.isActive(RedditPatchFeature.EXTERNAL_BROWSER)) {
                Intent ext = new Intent(Intent.ACTION_VIEW, Uri.parse(cleaned));
                ext.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(ext);
                activity.finish();
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }
}
