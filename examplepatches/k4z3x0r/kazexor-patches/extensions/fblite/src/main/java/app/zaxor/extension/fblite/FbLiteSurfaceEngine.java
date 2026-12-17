/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/fblite/src/main/java/app/zaxor/extension/fblite/FbLiteSurfaceEngine.java
// Java / Android API 26+ / Runtime ViewTree declutter, BrowserLite redirect, Zero-Rated guard & OLED surface helper

package app.zaxor.extension.fblite;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import app.zaxor.aurora.AuroraHookHealth;

public final class FbLiteSurfaceEngine {

    private static final String[] BROWSER_ACTIVITIES = {
            "com.facebook.lite.inappbrowser.common.BrowserLiteProxyActivity",
            "com.facebook.browser.lite.BrowserLiteActivity",
            "com.facebook.lite.inappbrowser.activity.FBLiteBrowserLiteActivity",
            "com.facebook.lite.inappbrowser.activity.FBLiteBrowserLiteInMainProcessActivity"
    };

    private static final String[] ZERO_RATED_ACTIVITIES = {
            "com.facebook.lite.openzeroratedcheckoutactivity.OpenZeroRatedCheckoutActivity",
            "com.facebook.lite.silentapp.SilentAppActivity"
    };

    private static final String[] UPDATE_CONSENT_ACTIVITIES = {
            "com.google.android.play.core.common.PlayCoreDialogWrapperActivity",
            "com.google.android.play.agesignals.AgeSharingConsentWrapperActivity"
    };

    private static final String[] RTC_CALL_ACTIVITIES = {
            "com.facebook.lite.rtc.RTCActivity",
            "com.facebook.lite.nativeRtc.NativeRtcCallActivity"
    };

    private static volatile long lastConfirmedCallMs = 0L;

    private static final String[] SPONSORED_TOKENS = {
            "sponsored", "được tài trợ", "paid partnership", "quan hệ đối tác trả phí", "promoted",
            "bersponsor", "disponsori", "iklan", "publicidad", "sponsorisé", "patrocinado",
            "gesponsert", "sponsorlu", "ได้รับการสนับสนุน", "広告", "赞助内容", "贊助", "스폰서",
            "реклама", "спонсировано", "sponsorizzato", "gesponsord"
    };

    private static final String[] META_AI_TOKENS = {
            "ask meta ai", "hỏi meta ai", "meta ai", "imagine with meta ai"
    };

    private static final String[] PYMK_TOKENS = {
            "people you may know", "những người bạn có thể biết", "suggested for you", "gợi ý cho bạn"
    };

    private static final String[] UPSELL_TOKENS = {
            "get the messenger app", "tải ứng dụng messenger", "encrypted backups",
            "sao lưu được mã hóa", "get the facebook app", "tải ứng dụng facebook"
    };

    private FbLiteSurfaceEngine() {}

    public static boolean interceptActivityIfNeeded(Activity activity) {
        if (activity == null) return false;
        String cls = activity.getClass().getName();

        if (FbLiteSettings.isFeatureActive(FbLitePatchFeature.ZERO_RATED_GUARD)) {
            for (String blocked : ZERO_RATED_ACTIVITIES) {
                if (blocked.equals(cls)) {
                    AuroraHookHealth.recordHookHit("fblite.zero_rated_guard");
                    activity.finish();
                    return true;
                }
            }
        }

        if (FbLiteSettings.isFeatureActive(FbLitePatchFeature.UPDATE_CONSENT_SILENCER)) {
            for (String blocked : UPDATE_CONSENT_ACTIVITIES) {
                if (blocked.equals(cls)) {
                    AuroraHookHealth.recordHookHit("fblite.update_consent_silencer");
                    activity.finish();
                    return true;
                }
            }
        }

        if (FbLiteSettings.isFeatureActive(FbLitePatchFeature.CALL_CONFIRM_SHIELD)) {
            for (String callCls : RTC_CALL_ACTIVITIES) {
                if (callCls.equals(cls)) {
                    long now = android.os.SystemClock.uptimeMillis();
                    if (now - lastConfirmedCallMs > 8000L) {
                        AuroraHookHealth.recordHookHit("fblite.call_confirm_shield");
                        final Intent retryIntent = activity.getIntent() != null ? new Intent(activity.getIntent()) : null;
                        boolean vi = FbLiteSettings.isVietnamese();
                        new android.app.AlertDialog.Builder(activity)
                                .setTitle(vi ? "Xác nhận cuộc gọi" : "Confirm Call")
                                .setMessage(vi ? "Bạn có chắc muốn thực hiện cuộc gọi này không?" : "Do you want to start this call?")
                                .setCancelable(false)
                                .setPositiveButton(vi ? "Gọi ngay" : "Call", (d, w) -> {
                                    lastConfirmedCallMs = android.os.SystemClock.uptimeMillis();
                                    if (retryIntent != null) {
                                        try {
                                            activity.startActivity(retryIntent);
                                        } catch (Throwable ignored) {
                                        }
                                    }
                                })
                                .setNegativeButton(vi ? "Hủy" : "Cancel", (d, w) -> activity.finish())
                                .show();
                        return false;
                    }
                }
            }
        }

        if (FbLiteSettings.isFeatureActive(FbLitePatchFeature.EXTERNAL_BROWSER)) {
            for (String browserCls : BROWSER_ACTIVITIES) {
                if (browserCls.equals(cls)) {
                    String url = extractBrowserTargetUrl(activity.getIntent());
                    if (url != null) {
                        if (FbLiteSettings.isFeatureActive(FbLitePatchFeature.LINK_TRACKING_STRIPPER)) {
                            url = FbLiteLinkSanitizer.sanitizeUrl(url);
                        }
                        if (url != null && (url.startsWith("http://") || url.startsWith("https://"))) {
                            if (FbLiteSettings.isFeatureActive(FbLitePatchFeature.ANTIPHISHING_PUNYCODE_GUARD)) {
                                String risk = FbLiteApexVaultAndGuardEngine.analyzeUrlRisk(url);
                                if (risk != null) {
                                    final String safeUrl = url;
                                    boolean vi = FbLiteSettings.isVietnamese();
                                    new android.app.AlertDialog.Builder(activity)
                                            .setTitle(vi ? "Cảnh báo liên kết đáng ngờ" : "Suspicious Link Warning")
                                            .setMessage(risk + "\n\n" + safeUrl)
                                            .setPositiveButton(vi ? "Vẫn mở" : "Open Anyway", (d, w) -> {
                                                try {
                                                    Intent ext = new Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl));
                                                    ext.addCategory(Intent.CATEGORY_BROWSABLE);
                                                    ext.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                                    activity.startActivity(ext);
                                                } catch (Throwable ignored) {
                                                }
                                                activity.finish();
                                            })
                                            .setNegativeButton(vi ? "Chặn & Đóng" : "Block & Close", (d, w) -> activity.finish())
                                            .show();
                                    return true;
                                }
                            }
                            try {
                                Intent ext = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                                ext.addCategory(Intent.CATEGORY_BROWSABLE);
                                ext.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                activity.startActivity(ext);
                                AuroraHookHealth.recordHookHit("fblite.external_browser");
                                activity.finish();
                                return true;
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    public static String extractBrowserTargetUrl(Intent in) {
        if (in == null) return null;
        String dataStr = in.getDataString();
        if (dataStr != null && !dataStr.trim().isEmpty()) {
            return dataStr.trim();
        }
        String[] extraKeys = {"BrowserLiteIntent.EXTRA_URI", "extra_url", "url"};
        for (String key : extraKeys) {
            try {
                String val = in.getStringExtra(key);
                if (val != null && !val.trim().isEmpty()) {
                    return val.trim();
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    public static void runDeclutterPass(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        boolean sponsored = FbLiteSettings.isFeatureActive(FbLitePatchFeature.SPONSORED_FILTER);
        boolean metaAi = FbLiteSettings.isFeatureActive(FbLitePatchFeature.META_AI_PURGE);
        boolean pymk = FbLiteSettings.isFeatureActive(FbLitePatchFeature.PYMK_HIDER);
        boolean upsell = FbLiteSettings.isFeatureActive(FbLitePatchFeature.UPSELL_BLOCKER);
        boolean kwEnabled = FbLiteSettings.isFeatureActive(FbLitePatchFeature.KEYWORD_FILTER);
        List<String> keywords = kwEnabled ? parseKeywords(FbLiteSettings.getFilterKeywords()) : null;

        if (!sponsored && !metaAi && !pymk && !upsell && (keywords == null || keywords.isEmpty())) {
            return;
        }
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        scanViewGroup((ViewGroup) decor, sponsored, metaAi, pymk, upsell, keywords, 0);
    }

    /** Strips zero-width / soft-hyphen anti-adblock obfuscation characters and lowercases text. */
    public static String normalizeSurfaceText(CharSequence raw) {
        if (raw == null || raw.length() == 0) return "";
        StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if ((c >= '\u200B' && c <= '\u200F')
                    || c == '\u00AD'
                    || c == '\uFEFF'
                    || c == '\u2060'
                    || c == '\u034F') {
                continue;
            }
            sb.append(c);
        }
        return sb.toString().toLowerCase(Locale.ROOT).trim();
    }

    /** Pure-JVM matcher for sponsored labels (including zero-width obfuscated & localized labels). */
    public static boolean isSponsoredSurfaceText(CharSequence raw) {
        String norm = normalizeSurfaceText(raw);
        if (norm.isEmpty() || norm.length() > 160) return false;
        return containsToken(norm, SPONSORED_TOKENS);
    }

    private static void scanViewGroup(
            ViewGroup vg,
            boolean sponsored,
            boolean metaAi,
            boolean pymk,
            boolean upsell,
            List<String> keywords,
            int depth
    ) {
        if (vg == null || depth > 20) return;
        int count = vg.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = vg.getChildAt(i);
            if (child == null || child.getVisibility() == View.GONE) continue;

            boolean matched = false;
            if (child instanceof TextView) {
                CharSequence txt = ((TextView) child).getText();
                if (txt != null && txt.length() > 0 && txt.length() <= 160) {
                    String lower = normalizeSurfaceText(txt);
                    if (!lower.isEmpty() && matchesAny(lower, sponsored, metaAi, pymk, upsell, keywords)) {
                        matched = true;
                    }
                }
            }
            if (!matched) {
                CharSequence desc = child.getContentDescription();
                if (desc != null && desc.length() > 0 && desc.length() <= 160) {
                    String lowerDesc = normalizeSurfaceText(desc);
                    if (!lowerDesc.isEmpty() && matchesAny(lowerDesc, sponsored, metaAi, pymk, upsell, keywords)) {
                        matched = true;
                    }
                }
            }
            if (!matched && !(child instanceof TextView) && !(child instanceof ViewGroup)) {
                // Facebook Lite renders Feed & Reels Sponsored labels via custom Bloks/Canvas views
                // that expose text through AccessibilityNodeInfo / AccessibilityNodeProvider rather
                // than standard Android TextViews.
                matched = matchesAccessibilitySurface(child, sponsored, metaAi, pymk, upsell, keywords);
            }
            if (matched) {
                hideContainer(child);
                AuroraHookHealth.recordHookHit("fblite.declutter");
                continue;
            }
            if (child instanceof ViewGroup) {
                scanViewGroup((ViewGroup) child, sponsored, metaAi, pymk, upsell, keywords, depth + 1);
            }
        }
    }

    private static boolean matchesAccessibilitySurface(
            View view,
            boolean sponsored,
            boolean metaAi,
            boolean pymk,
            boolean upsell,
            List<String> keywords
    ) {
        try {
            AccessibilityNodeProvider provider = view.getAccessibilityNodeProvider();
            if (provider != null) {
                AccessibilityNodeInfo host = provider.createAccessibilityNodeInfo(AccessibilityNodeProvider.HOST_VIEW_ID);
                if (host != null) {
                    try {
                        if (matchesNodeText(host, sponsored, metaAi, pymk, upsell, keywords)) {
                            return true;
                        }
                    } finally {
                        host.recycle();
                    }
                }
                for (int id = 0; id < 24; id++) {
                    AccessibilityNodeInfo virtualNode = provider.createAccessibilityNodeInfo(id);
                    if (virtualNode == null) continue;
                    try {
                        if (matchesNodeText(virtualNode, sponsored, metaAi, pymk, upsell, keywords)) {
                            return true;
                        }
                    } finally {
                        virtualNode.recycle();
                    }
                }
            } else {
                AccessibilityNodeInfo info = view.createAccessibilityNodeInfo();
                if (info != null) {
                    try {
                        if (matchesNodeText(info, sponsored, metaAi, pymk, upsell, keywords)) {
                            return true;
                        }
                    } finally {
                        info.recycle();
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static boolean matchesNodeText(
            AccessibilityNodeInfo node,
            boolean sponsored,
            boolean metaAi,
            boolean pymk,
            boolean upsell,
            List<String> keywords
    ) {
        CharSequence t = node.getText();
        if (t != null && t.length() > 0 && t.length() <= 160) {
            String lower = normalizeSurfaceText(t);
            if (!lower.isEmpty() && matchesAny(lower, sponsored, metaAi, pymk, upsell, keywords)) {
                return true;
            }
        }
        CharSequence d = node.getContentDescription();
        if (d != null && d.length() > 0 && d.length() <= 160) {
            String lower = normalizeSurfaceText(d);
            if (!lower.isEmpty() && matchesAny(lower, sponsored, metaAi, pymk, upsell, keywords)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesAny(
            String lower,
            boolean sponsored,
            boolean metaAi,
            boolean pymk,
            boolean upsell,
            List<String> keywords
    ) {
        if (sponsored && containsToken(lower, SPONSORED_TOKENS)) return true;
        if (metaAi && containsToken(lower, META_AI_TOKENS)) return true;
        if (pymk && containsToken(lower, PYMK_TOKENS)) return true;
        if (upsell && containsToken(lower, UPSELL_TOKENS)) return true;
        if (keywords != null) {
            for (String k : keywords) {
                if (lower.contains(k)) return true;
            }
        }
        return false;
    }

    private static boolean containsToken(String text, String[] tokens) {
        for (String t : tokens) {
            if (text.equals(t) || text.contains(t)) return true;
        }
        return false;
    }

    private static boolean isFeedListHost(View v) {
        if (v == null) return false;
        String cls = v.getClass().getName();
        return cls.contains("RecyclerView")
                || cls.contains("ListView")
                || cls.contains("ViewPager")
                || cls.contains("ScrollView");
    }

    private static void hideContainer(View leaf) {
        View target = leaf;
        int screenH = leaf.getResources() != null && leaf.getResources().getDisplayMetrics() != null
                ? leaf.getResources().getDisplayMetrics().heightPixels : 2400;
        View cur = leaf;
        for (int step = 0; step < 6; step++) {
            if (!(cur.getParent() instanceof ViewGroup)) break;
            ViewGroup parent = (ViewGroup) cur.getParent();
            if (parent.getId() == android.R.id.content) break;
            String pName = parent.getClass().getName();
            if (pName.contains("DecorView")) break;
            if (isFeedListHost(parent)) {
                // `cur` is the direct Feed/Reel card item inside RecyclerView/ListView/ViewPager
                target = cur;
                break;
            }
            if (parent.getHeight() > 0 && parent.getHeight() > (screenH * 92) / 100) {
                break;
            }
            target = parent;
            cur = parent;
        }
        target.setVisibility(View.GONE);
        ViewGroup.LayoutParams lp = target.getLayoutParams();
        if (lp != null && target.getParent() instanceof View && isFeedListHost((View) target.getParent())) {
            lp.height = 0;
            target.setLayoutParams(lp);
        }
    }

    public static List<String> parseKeywords(String csv) {
        List<String> out = new ArrayList<>();
        if (csv == null || csv.trim().isEmpty()) return out;
        for (String part : csv.split(",")) {
            String s = part.trim().toLowerCase(Locale.ROOT);
            if (s.length() >= 2) out.add(s);
        }
        return out;
    }

    /** Hides configured navigation bar tabs matching contentDescription or text labels. */
    public static void runNavBarDeclutterPass(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (!FbLiteSettings.isFeatureActive(FbLitePatchFeature.NAVBAR_DECLUTTER)) return;
        List<String> tabs = parseKeywords(FbLiteSettings.getHiddenTabsCsv());
        if (tabs.isEmpty()) return;
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        hideMatchingNavTabs((ViewGroup) decor, tabs, 0);
    }

    private static void hideMatchingNavTabs(ViewGroup vg, List<String> tabs, int depth) {
        if (vg == null || depth > 10) return;
        int count = vg.getChildCount();
        for (int i = 0; i < count; i++) {
            View c = vg.getChildAt(i);
            if (c == null || c.getVisibility() == View.GONE) continue;
            CharSequence desc = c.getContentDescription();
            if (desc != null && desc.length() > 0 && desc.length() <= 40) {
                String lower = desc.toString().toLowerCase(Locale.ROOT).trim();
                for (String t : tabs) {
                    if (lower.equals(t) || lower.contains(t + " tab") || lower.startsWith(t)) {
                        c.setVisibility(View.GONE);
                        AuroraHookHealth.recordHookHit("fblite.navbar_declutter");
                        break;
                    }
                }
            }
            if (c instanceof ViewGroup) {
                hideMatchingNavTabs((ViewGroup) c, tabs, depth + 1);
            }
        }
    }

    /** Cleans temporary cache files when cache size exceeds configured MB threshold (or forced via Hub). */
    public static long cleanCacheIfNeeded(Context ctx, boolean force) {
        if (ctx == null) return 0L;
        if (!force && !FbLiteSettings.isFeatureActive(FbLitePatchFeature.AUTO_CACHE_CLEANER)) return 0L;
        java.io.File cacheDir = ctx.getCacheDir();
        if (cacheDir == null || !cacheDir.isDirectory()) return 0L;
        long bytes = computeDirBytes(cacheDir);
        long limitBytes = FbLiteSettings.getCacheLimitMb() * 1024L * 1024L;
        if (!force && bytes < limitBytes) return 0L;
        long freed = deleteChildrenQuietly(cacheDir);
        AuroraHookHealth.recordHookHit("fblite.auto_cache_cleaner");
        return freed;
    }

    private static long computeDirBytes(java.io.File dir) {
        long sum = 0L;
        java.io.File[] files = dir.listFiles();
        if (files == null) return 0L;
        for (java.io.File f : files) {
            if (f.isDirectory()) sum += computeDirBytes(f);
            else sum += f.length();
        }
        return sum;
    }

    private static long deleteChildrenQuietly(java.io.File dir) {
        long freed = 0L;
        java.io.File[] files = dir.listFiles();
        if (files == null) return 0L;
        for (java.io.File f : files) {
            if (f.isDirectory()) {
                freed += deleteChildrenQuietly(f);
            } else {
                freed += f.length();
            }
            try {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            } catch (Throwable ignored) {
            }
        }
        return freed;
    }
}
