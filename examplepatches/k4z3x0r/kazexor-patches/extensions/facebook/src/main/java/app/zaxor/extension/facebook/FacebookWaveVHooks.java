// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookWaveVHooks.java
// Java / Android API 26+ / 12 Wave V Facebook Parity & Original Capability Runtime Hooks (100% Zero-Redex, API-26 Pure)

package app.zaxor.extension.facebook;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@SuppressWarnings("unused")
public final class FacebookWaveVHooks {

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    // Application-scoped View tag IDs (prefix 0x5A satisfies Android View.setTag key >>> 24 >= 2 without using resource hex IDs)
    private static final int TAG_TAB_BAR_ANCHORED = 0x5A030001;
    private static final int TAG_TAB_BAR_ORIG_GRAVITY = 0x5A030002;
    private static final int TAG_TAB_BAR_ORIG_PAD_BOTTOM = 0x5A030003;
    private static final int TAG_TAB_BAR_ORIG_INDEX = 0x5A030004;
    private static final int TAG_COMMENT_ROW_ORIG_PAD = 0x5A030005;
    private static final int TAG_COMMENT_REPLY_ORIG_MARGIN = 0x5A030006;

    private static final int MENU_ID_QUICK_COPY_CLEAN = 0x5A010017;
    private static final String TAG_BOOKMARK_BANNER = "zaxor_wavev_feed_bookmark_banner";

    public static final String CDN_QUALITY_HIGH = "high";
    public static final String CDN_QUALITY_BALANCED = "balanced";
    public static final String CDN_QUALITY_DATA_SAVER = "data_saver";

    private static final long BOOKMARK_MAX_AGE_MS = 72L * 60L * 60L * 1000L;
    private static final long BOOKMARK_MIN_RESUME_DELTA_MS = 5_000L;
    private static final long BOOKMARK_PERSIST_INTERVAL_MS = 3_000L;

    private static final Pattern STORY_ID_PATTERN = Pattern.compile(
            "(?:story_fbid|legacy_story_api_id|cache_id|fbid|story_id|post_id)[=:\"]+([A-Za-z0-9_\\-]{5,48})");
    private static final Pattern STRICT_STORY_ID_PATTERN = Pattern.compile("^[A-Za-z0-9_.:-]{1,96}$");
    private static final Pattern WHITESPACE_RUN_PATTERN = Pattern.compile("[ \\t\\x0B\\f]+");
    private static final Pattern MULTI_NEWLINE_PATTERN = Pattern.compile("\\n{3,}");
    private static final Pattern SHORT_TIME_PATTERN = Pattern.compile("^(\\d{1,3})\\s*([mhdw])$", Pattern.CASE_INSENSITIVE);

    private static final Set<String> MARKETPLACE_WATCH_PROMO_TYPENAMES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "MarketplacePromoBanner",
            "MarketplaceUpsellBanner",
            "MarketplaceHeaderPromo",
            "MarketplacePromoCarouselHeader",
            "MarketplaceCrossSellBanner",
            "WatchPromoBanner",
            "WatchCarouselPromoHeader",
            "VideoHomePromoBanner",
            "VideoHomePromoHeader",
            "VideoHomeUpsellUnit",
            "VideoHomeHeaderPromoUnit"
    )));

    private static final Set<String> PYMK_GROUPS_SEARCH_TOKENS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "PYMK",
            "PEOPLE_YOU_MAY_KNOW",
            "FRIEND_SUGGESTIONS",
            "SUGGESTED_FRIENDS",
            "GROUPS_PYMK",
            "GROUPS_PEOPLE_YOU_MAY_KNOW",
            "GROUPS_PEOPLE_YOU_MAY_INVITE",
            "FRIENDS_YOU_MAY_KNOW",
            "SEARCH_PYMK",
            "SEARCH_PEOPLE_SUGGESTIONS",
            "PYMK_SEARCH_MODULE",
            "PYMK_GROUPS_MODULE"
    )));

    private static final Set<String> CREATE_STORY_REEL_TOKENS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "CREATE_STORY",
            "CREATE_REEL",
            "CREATESTORYCARD",
            "CREATEREELCARD",
            "STORYCREATIONCARD",
            "REELSCREATIONPROMPT",
            "SELFSTORYBUCKET",
            "CREATEREELFEEDUNIT",
            "INLINECREATEREELFEEDUNIT",
            "REELSCREATIONPROMPTFEEDUNIT",
            "STORYCREATIONPROMPTFEEDUNIT"
    )));

    // Story touch-down timestamp tracker for hold-to-pause sensitivity
    private static final AtomicLong LAST_STORY_DOWN_UPTIME_MS = new AtomicLong(0L);

    // Feed scroll position bookmark in-memory pending buffer
    private static final AtomicLong LAST_BOOKMARK_FLUSH_MS = new AtomicLong(0L);
    private static final AtomicBoolean BOOKMARK_BANNER_SHOWN = new AtomicBoolean(false);
    private static volatile String pendingBookmarkStoryId;
    private static volatile String pendingBookmarkExcerpt;
    private static volatile long pendingBookmarkTsMs;

    // Deterministic test hooks (null in production)
    private static volatile Boolean meteredNetworkOverrideForTests;
    private static volatile Boolean lowRamOverrideForTests;

    private FacebookWaveVHooks() {}

    private static boolean isWaveVActive(FacebookPatchFeature feature) {
        return feature != null && FacebookSettings.isFeatureActive(feature);
    }

    // ==================== Combined Activity & Feed Dispatchers ====================

    public static void onActivityResumed(Activity activity) {
        if (activity == null) return;
        applyBottomAnchoredTabBar(activity);
        applyCompactCommentSheetLayout(activity);
        applyCompactCommentReplyIndentation(activity);
        onMainFeedResumedRestoreBookmark(activity);
    }

    public static void onActivityPaused(Activity activity) {
        if (activity == null) return;
        onMainFeedPausedFlushBookmark(activity);
    }

    public static boolean hideFeedUnitWaveV(Object feedUnitObj) {
        if (feedUnitObj == null) return false;
        if (isMarketplaceOrWatchPromoUnit(feedUnitObj)) return true;
        if (isPymkGroupsOrSearchUnit(feedUnitObj)) return true;
        if (isCreateStoryOrReelPromptUnit(feedUnitObj)) return true;
        return false;
    }

    public static void resetForTests() {
        LAST_STORY_DOWN_UPTIME_MS.set(0L);
        LAST_BOOKMARK_FLUSH_MS.set(0L);
        BOOKMARK_BANNER_SHOWN.set(false);
        pendingBookmarkStoryId = null;
        pendingBookmarkExcerpt = null;
        pendingBookmarkTsMs = 0L;
        meteredNetworkOverrideForTests = null;
        lowRamOverrideForTests = null;
    }

    // ==================== 1. Bottom-Anchored Navigation Tab Bar ====================

    public static boolean forceBottomAnchoredTabsFlag(boolean fbBottom) {
        if (!isWaveVActive(FacebookPatchFeature.FB_BOTTOM_ANCHORED_TAB_BAR)) {
            return fbBottom;
        }
        FacebookLogger.recordHit("wave_v_bottom_tab_bar_flag");
        return true;
    }

    public static int computeBottomInsetPaddingPx(int baseBottomPx, int systemInsetBottomPx) {
        int safeBase = Math.max(0, baseBottomPx);
        int safeInset = Math.max(0, systemInsetBottomPx);
        if (!isWaveVActive(FacebookPatchFeature.FB_BOTTOM_ANCHORED_TAB_BAR)) {
            return safeBase;
        }
        return safeBase + safeInset;
    }

    public static void applyBottomAnchoredTabBar(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        if (!activity.getClass().getName().endsWith("FbMainTabActivity")) return;
        final boolean enabled = isWaveVActive(FacebookPatchFeature.FB_BOTTOM_ANCHORED_TAB_BAR);
        try {
            final View decor = activity.getWindow().getDecorView();
            if (decor == null) return;
            decor.post(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                try {
                    View tabStrip = findTabStripCandidate(decor, 0);
                    if (tabStrip == null) return;
                    if (enabled) {
                        anchorTabStripToBottom(tabStrip, decor);
                    } else {
                        restoreTabStripPosition(tabStrip);
                    }
                } catch (Throwable ignored) {}
            });
        } catch (Throwable ignored) {}
    }

    private static View findTabStripCandidate(View root, int depth) {
        if (!(root instanceof ViewGroup) || depth > 8) return null;
        ViewGroup vg = (ViewGroup) root;
        String cls = vg.getClass().getName().toLowerCase(Locale.ROOT);
        if (Boolean.TRUE.equals(vg.getTag(TAG_TAB_BAR_ANCHORED))
                || ((cls.contains("tabbar") || cls.contains("tab_bar") || cls.contains("navigationbar"))
                && vg.getChildCount() >= 2 && vg.getHeight() > 60 && vg.getHeight() < 340)) {
            return vg;
        }
        for (int i = 0; i < vg.getChildCount(); i++) {
            View found = findTabStripCandidate(vg.getChildAt(i), depth + 1);
            if (found != null) return found;
        }
        return null;
    }

    private static void anchorTabStripToBottom(View tabStrip, View decor) {
        if (tabStrip == null) return;
        if (!Boolean.TRUE.equals(tabStrip.getTag(TAG_TAB_BAR_ANCHORED))) {
            tabStrip.setTag(TAG_TAB_BAR_ORIG_PAD_BOTTOM, tabStrip.getPaddingBottom());
            ViewGroup.LayoutParams lp = tabStrip.getLayoutParams();
            if (lp instanceof FrameLayout.LayoutParams) {
                tabStrip.setTag(TAG_TAB_BAR_ORIG_GRAVITY, ((FrameLayout.LayoutParams) lp).gravity);
            }
            if (tabStrip.getParent() instanceof ViewGroup) {
                tabStrip.setTag(TAG_TAB_BAR_ORIG_INDEX, ((ViewGroup) tabStrip.getParent()).indexOfChild(tabStrip));
            }
        }
        ViewGroup.LayoutParams lp = tabStrip.getLayoutParams();
        if (lp instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) lp;
            flp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            tabStrip.setLayoutParams(flp);
        } else if (lp instanceof RelativeLayout.LayoutParams) {
            RelativeLayout.LayoutParams rlp = (RelativeLayout.LayoutParams) lp;
            rlp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, RelativeLayout.TRUE);
            rlp.removeRule(RelativeLayout.ALIGN_PARENT_TOP);
            tabStrip.setLayoutParams(rlp);
        } else if (tabStrip.getParent() instanceof LinearLayout) {
            LinearLayout parent = (LinearLayout) tabStrip.getParent();
            if (parent.getOrientation() == LinearLayout.VERTICAL) {
                int curIdx = parent.indexOfChild(tabStrip);
                if (curIdx >= 0 && curIdx < parent.getChildCount() - 1) {
                    parent.removeViewAt(curIdx);
                    parent.addView(tabStrip);
                }
            }
        }
        int origBottom = tabStrip.getTag(TAG_TAB_BAR_ORIG_PAD_BOTTOM) instanceof Integer
                ? (Integer) tabStrip.getTag(TAG_TAB_BAR_ORIG_PAD_BOTTOM)
                : tabStrip.getPaddingBottom();
        int insetBottom = 0;
        WindowInsets wi = decor != null ? decor.getRootWindowInsets() : null;
        if (wi != null) {
            insetBottom = Math.max(0, wi.getSystemWindowInsetBottom());
        }
        int targetBottom = computeBottomInsetPaddingPx(origBottom, insetBottom);
        tabStrip.setPadding(tabStrip.getPaddingLeft(), tabStrip.getPaddingTop(), tabStrip.getPaddingRight(), targetBottom);
        tabStrip.setTag(TAG_TAB_BAR_ANCHORED, Boolean.TRUE);
        FacebookLogger.recordHit("wave_v_bottom_tab_bar_anchored");
    }

    private static void restoreTabStripPosition(View tabStrip) {
        if (tabStrip == null || !Boolean.TRUE.equals(tabStrip.getTag(TAG_TAB_BAR_ANCHORED))) return;
        Object origPad = tabStrip.getTag(TAG_TAB_BAR_ORIG_PAD_BOTTOM);
        if (origPad instanceof Integer) {
            tabStrip.setPadding(tabStrip.getPaddingLeft(), tabStrip.getPaddingTop(), tabStrip.getPaddingRight(), (Integer) origPad);
        }
        ViewGroup.LayoutParams lp = tabStrip.getLayoutParams();
        Object origGrav = tabStrip.getTag(TAG_TAB_BAR_ORIG_GRAVITY);
        if (lp instanceof FrameLayout.LayoutParams && origGrav instanceof Integer) {
            ((FrameLayout.LayoutParams) lp).gravity = (Integer) origGrav;
            tabStrip.setLayoutParams(lp);
        } else if (lp instanceof RelativeLayout.LayoutParams) {
            RelativeLayout.LayoutParams rlp = (RelativeLayout.LayoutParams) lp;
            rlp.removeRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
            rlp.addRule(RelativeLayout.ALIGN_PARENT_TOP, RelativeLayout.TRUE);
            tabStrip.setLayoutParams(rlp);
        } else if (tabStrip.getParent() instanceof LinearLayout) {
            LinearLayout parent = (LinearLayout) tabStrip.getParent();
            Object origIdxObj = tabStrip.getTag(TAG_TAB_BAR_ORIG_INDEX);
            if (origIdxObj instanceof Integer) {
                int origIdx = Math.max(0, Math.min(parent.getChildCount() - 1, (Integer) origIdxObj));
                int curIdx = parent.indexOfChild(tabStrip);
                if (curIdx >= 0 && curIdx != origIdx) {
                    parent.removeViewAt(curIdx);
                    parent.addView(tabStrip, origIdx);
                }
            }
        }
        tabStrip.setTag(TAG_TAB_BAR_ANCHORED, null);
    }

    // ==================== 2. Comment Sheet Layout & Compact Options ====================

    public static boolean enableCompactCommentOptions(boolean fbCompact) {
        if (!isWaveVActive(FacebookPatchFeature.FB_COMMENT_SHEET_COMPACT_OPTIONS)) {
            return fbCompact;
        }
        FacebookLogger.recordHit("wave_v_comment_sheet_compact");
        return true;
    }

    public static float overrideCompactCommentSheetRatio(float fbRatio) {
        if (!isWaveVActive(FacebookPatchFeature.FB_COMMENT_SHEET_COMPACT_OPTIONS)) {
            return fbRatio;
        }
        if (fbRatio > 0f && fbRatio < 0.85f) {
            FacebookLogger.recordHit("wave_v_comment_sheet_ratio");
            return 0.88f;
        }
        return fbRatio;
    }

    public static int computeCompactRowPaddingPx(int stockPaddingPx) {
        if (stockPaddingPx <= 0 || !isWaveVActive(FacebookPatchFeature.FB_COMMENT_SHEET_COMPACT_OPTIONS)) {
            return stockPaddingPx;
        }
        return Math.max(4, Math.round(stockPaddingPx * 0.65f));
    }

    public static String formatClearCommentTimestamp(String rawTimestamp) {
        if (rawTimestamp == null || rawTimestamp.isEmpty()
                || !isWaveVActive(FacebookPatchFeature.FB_COMMENT_SHEET_COMPACT_OPTIONS)) {
            return rawTimestamp;
        }
        String trimmed = rawTimestamp.trim().replace("\u00B7", "").trim();
        Matcher m = SHORT_TIME_PATTERN.matcher(trimmed);
        if (m.matches()) {
            String num = m.group(1);
            String unit = m.group(2).toLowerCase(Locale.ROOT);
            FacebookLogger.recordHit("wave_v_comment_timestamp_clarity");
            if ("m".equals(unit)) return num + " min";
            if ("h".equals(unit)) return num + " hr";
            if ("d".equals(unit)) return num + "d ago";
            if ("w".equals(unit)) return num + "w ago";
        }
        return trimmed;
    }

    public static void applyCompactCommentSheetLayout(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        final boolean enabled = isWaveVActive(FacebookPatchFeature.FB_COMMENT_SHEET_COMPACT_OPTIONS);
        try {
            final View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            decor.post(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                try {
                    walkCompactCommentViews(activity, (ViewGroup) decor, enabled, 0);
                } catch (Throwable ignored) {}
            });
        } catch (Throwable ignored) {}
    }

    private static void walkCompactCommentViews(Context ctx, ViewGroup root, boolean enabled, int depth) {
        if (root == null || depth > 8) return;
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child == null) continue;
            String entryName = resolveResourceEntryNameLower(ctx, child);
            String clsLower = child.getClass().getName().toLowerCase(Locale.ROOT);
            boolean isCommentSurface = entryName.contains("comment_row")
                    || entryName.contains("comment_sheet")
                    || entryName.contains("comment_reaction")
                    || entryName.contains("comment_ufi")
                    || clsLower.contains("commentrow")
                    || clsLower.contains("commentflyout");
            if (isCommentSurface) {
                if (enabled) {
                    if (child.getTag(TAG_COMMENT_ROW_ORIG_PAD) == null) {
                        child.setTag(TAG_COMMENT_ROW_ORIG_PAD, new int[]{child.getPaddingTop(), child.getPaddingBottom()});
                    }
                    int[] orig = (int[]) child.getTag(TAG_COMMENT_ROW_ORIG_PAD);
                    child.setPadding(
                            child.getPaddingLeft(),
                            computeCompactRowPaddingPx(orig[0]),
                            child.getPaddingRight(),
                            computeCompactRowPaddingPx(orig[1]));
                    FacebookLogger.recordHit("wave_v_comment_sheet_compact");
                } else if (child.getTag(TAG_COMMENT_ROW_ORIG_PAD) instanceof int[]) {
                    int[] orig = (int[]) child.getTag(TAG_COMMENT_ROW_ORIG_PAD);
                    child.setPadding(child.getPaddingLeft(), orig[0], child.getPaddingRight(), orig[1]);
                    child.setTag(TAG_COMMENT_ROW_ORIG_PAD, null);
                }
            }
            if (enabled && entryName.contains("comment_timestamp") && child instanceof TextView) {
                child.setAlpha(1.0f);
            }
            if (child instanceof ViewGroup) {
                walkCompactCommentViews(ctx, (ViewGroup) child, enabled, depth + 1);
            }
        }
    }

    // ==================== 3. Hide Marketplace & Watch Promo Banners ====================

    public static boolean shouldHideMarketplaceWatchBanner() {
        boolean on = isWaveVActive(FacebookPatchFeature.FB_HIDE_MARKETPLACE_WATCH_BANNERS);
        if (on) FacebookLogger.recordHit("wave_v_mp_watch_banner_hidden");
        return on;
    }

    public static boolean keepMarketplaceWatchBanner(boolean fbShow) {
        if (!fbShow) return false;
        if (isWaveVActive(FacebookPatchFeature.FB_HIDE_MARKETPLACE_WATCH_BANNERS)) {
            FacebookLogger.recordHit("wave_v_mp_watch_banner_hidden");
            return false;
        }
        return true;
    }

    public static String filterMarketplaceAndWatchBannerJson(String body) {
        if (body == null || body.length() < 24
                || !isWaveVActive(FacebookPatchFeature.FB_HIDE_MARKETPLACE_WATCH_BANNERS)) {
            return body;
        }
        String lower = body.toLowerCase(Locale.ROOT);
        if (!lower.contains("marketplace") && !lower.contains("watch") && !lower.contains("videohome")
                && !lower.contains("promo") && !lower.contains("upsell")) {
            return body;
        }
        try {
            String trimmed = body.trim();
            if (!trimmed.startsWith("{")) return body;
            JSONObject root = new JSONObject(trimmed);
            boolean[] removed = new boolean[]{false};
            stripPromoBannerNodes(root, removed, 0);
            if (removed[0]) {
                FacebookLogger.recordHit("wave_v_mp_watch_json_filtered");
                return root.toString();
            }
        } catch (Throwable ignored) {}
        return body;
    }

    private static void stripPromoBannerNodes(Object node, boolean[] removed, int depth) {
        if (node == null || depth > 14) return;
        if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            Iterator<String> it = obj.keys();
            List<String> keys = new ArrayList<>();
            while (it.hasNext()) keys.add(it.next());
            for (String k : keys) {
                Object child = obj.opt(k);
                if (child instanceof JSONArray) {
                    JSONArray arr = (JSONArray) child;
                    JSONArray clean = new JSONArray();
                    boolean changed = false;
                    for (int i = 0; i < arr.length(); i++) {
                        Object el = arr.opt(i);
                        if (el instanceof JSONObject && isPromoBannerJsonObject((JSONObject) el)) {
                            changed = true;
                            removed[0] = true;
                            continue;
                        }
                        stripPromoBannerNodes(el, removed, depth + 1);
                        clean.put(el);
                    }
                    if (changed) {
                        try { obj.put(k, clean); } catch (Throwable ignored) {}
                    }
                } else {
                    stripPromoBannerNodes(child, removed, depth + 1);
                }
            }
        } else if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length(); i++) {
                stripPromoBannerNodes(arr.opt(i), removed, depth + 1);
            }
        }
    }

    private static boolean isPromoBannerJsonObject(JSONObject obj) {
        if (obj == null) return false;
        String tn = obj.optString("__typename", "");
        if (isPromoBannerTypeName(tn)) return true;
        String bannerType = obj.optString("banner_type", "").toUpperCase(Locale.ROOT);
        String unitType = obj.optString("unit_type", "").toUpperCase(Locale.ROOT);
        if (bannerType.contains("PROMO") || bannerType.contains("UPSELL")
                || unitType.contains("PROMO_HEADER") || unitType.contains("UPSELL_BANNER")) {
            return true;
        }
        JSONObject inner = obj.optJSONObject("node");
        if (inner != null && isPromoBannerJsonObject(inner)) return true;
        JSONObject header = obj.optJSONObject("header");
        if (header != null && isPromoBannerTypeName(header.optString("__typename", ""))) return true;
        return false;
    }

    private static boolean isPromoBannerTypeName(String tn) {
        if (tn == null || tn.isEmpty()) return false;
        if (MARKETPLACE_WATCH_PROMO_TYPENAMES.contains(tn)) return true;
        String lower = tn.toLowerCase(Locale.ROOT);
        boolean mpOrWatch = lower.contains("marketplace") || lower.contains("watch") || lower.contains("videohome");
        boolean promo = lower.contains("promobanner") || lower.contains("upsellbanner")
                || lower.contains("promoheader") || lower.contains("promocarousel")
                || lower.contains("upsellunit") || lower.contains("crosssell");
        return mpOrWatch && promo;
    }

    public static boolean isMarketplaceOrWatchPromoUnit(Object feedUnitObj) {
        if (feedUnitObj == null || !isWaveVActive(FacebookPatchFeature.FB_HIDE_MARKETPLACE_WATCH_BANNERS)) {
            return false;
        }
        String tn = resolveTypeName(feedUnitObj);
        if (isPromoBannerTypeName(tn)) {
            FacebookLogger.recordHit("wave_v_mp_watch_unit_filtered");
            return true;
        }
        String text = String.valueOf(feedUnitObj);
        String upper = text.toUpperCase(Locale.ROOT);
        if ((upper.contains("MARKETPLACE") || upper.contains("VIDEO_HOME") || upper.contains("WATCH_"))
                && (upper.contains("PROMO_BANNER") || upper.contains("UPSELL_BANNER")
                || upper.contains("PROMO_HEADER") || upper.contains("PROMO_CAROUSEL"))) {
            FacebookLogger.recordHit("wave_v_mp_watch_unit_filtered");
            return true;
        }
        return false;
    }

    // ==================== 4. Video & Photo CDN Quality Preference ====================

    public static String getMediaCdnQualityMode() {
        String raw = FacebookSettings.getStringSetting(FacebookSettings.KEY_MEDIA_CDN_QUALITY, CDN_QUALITY_BALANCED);
        if (CDN_QUALITY_HIGH.equalsIgnoreCase(raw)) return CDN_QUALITY_HIGH;
        if (CDN_QUALITY_DATA_SAVER.equalsIgnoreCase(raw)) return CDN_QUALITY_DATA_SAVER;
        return CDN_QUALITY_BALANCED;
    }

    public static void setMediaCdnQualityMode(String mode) {
        String norm = CDN_QUALITY_BALANCED;
        if (CDN_QUALITY_HIGH.equalsIgnoreCase(mode)) norm = CDN_QUALITY_HIGH;
        else if (CDN_QUALITY_DATA_SAVER.equalsIgnoreCase(mode)) norm = CDN_QUALITY_DATA_SAVER;
        FacebookSettings.setStringSetting(FacebookSettings.KEY_MEDIA_CDN_QUALITY, norm, 24);
    }

    public static String applyMediaCdnQualityLabel(String fbQuality) {
        if (!isWaveVActive(FacebookPatchFeature.FB_MEDIA_CDN_QUALITY_PREFERENCE)) {
            return fbQuality;
        }
        String mode = getMediaCdnQualityMode();
        FacebookLogger.recordHit("wave_v_cdn_quality_" + mode);
        if (CDN_QUALITY_HIGH.equals(mode)) return "1080p";
        if (CDN_QUALITY_DATA_SAVER.equals(mode)) return "360p";
        return "720p";
    }

    public static int applyMediaCdnBitratePolicy(int fbBitrateKbps) {
        if (!isWaveVActive(FacebookPatchFeature.FB_MEDIA_CDN_QUALITY_PREFERENCE)) {
            return fbBitrateKbps;
        }
        String mode = getMediaCdnQualityMode();
        FacebookLogger.recordHit("wave_v_cdn_bitrate_" + mode);
        if (CDN_QUALITY_HIGH.equals(mode)) {
            return Math.max(fbBitrateKbps, 8_000);
        }
        if (CDN_QUALITY_DATA_SAVER.equals(mode)) {
            return fbBitrateKbps > 0 ? Math.min(fbBitrateKbps, 900) : 900;
        }
        // Balanced: cap excessive 4K spikes while keeping crisp 720p floor
        if (fbBitrateKbps <= 0) return 2_500;
        return Math.min(Math.max(fbBitrateKbps, 1_500), 3_500);
    }

    public static int resolvePhotoDecodeSampleSize(int stockSampleSize) {
        int safeStock = Math.max(1, stockSampleSize);
        if (!isWaveVActive(FacebookPatchFeature.FB_MEDIA_CDN_QUALITY_PREFERENCE)) {
            return safeStock;
        }
        String mode = getMediaCdnQualityMode();
        if (CDN_QUALITY_DATA_SAVER.equals(mode)) {
            FacebookLogger.recordHit("wave_v_cdn_photo_datasaver");
            return Math.max(safeStock, 2);
        }
        return safeStock;
    }

    public static int resolvePreferredPhotoMaxDimensionPx(int stockMaxPx) {
        if (!isWaveVActive(FacebookPatchFeature.FB_MEDIA_CDN_QUALITY_PREFERENCE)) {
            return stockMaxPx;
        }
        String mode = getMediaCdnQualityMode();
        if (CDN_QUALITY_HIGH.equals(mode)) {
            return stockMaxPx > 0 ? Math.max(stockMaxPx, 2048) : 0;
        }
        if (CDN_QUALITY_DATA_SAVER.equals(mode)) {
            return stockMaxPx > 0 ? Math.min(stockMaxPx, 960) : 960;
        }
        return stockMaxPx > 0 ? Math.min(stockMaxPx, 1440) : 1440;
    }

    // ==================== 5. Stories Hold-to-Pause & Tap-Zone Sensitivity ====================

    public static void onStoryTouchEvent(MotionEvent ev) {
        if (ev == null) return;
        if (ev.getActionMasked() == MotionEvent.ACTION_DOWN) {
            LAST_STORY_DOWN_UPTIME_MS.set(ev.getDownTime() > 0L ? ev.getDownTime() : SystemClock.uptimeMillis());
        }
    }

    public static int applyStoryHoldPauseDelayMs(int stockDelayMs) {
        if (!isWaveVActive(FacebookPatchFeature.FB_STORY_HOLD_PAUSE_SENSITIVITY)) {
            return stockDelayMs;
        }
        int delay = FacebookSettings.getIntSetting(FacebookSettings.KEY_STORY_HOLD_DELAY_MS, 220, 80, 1000);
        FacebookLogger.recordHit("wave_v_story_hold_delay");
        return delay;
    }

    public static boolean shouldSuppressStoryTapForSensitivity(MotionEvent ev, View view) {
        if (!isWaveVActive(FacebookPatchFeature.FB_STORY_HOLD_PAUSE_SENSITIVITY)) {
            return false;
        }
        if (ev == null || view == null || view.getWidth() <= 0) {
            return false;
        }
        long now = ev.getEventTime() > 0L ? ev.getEventTime() : SystemClock.uptimeMillis();
        long down = ev.getDownTime() > 0L ? ev.getDownTime() : LAST_STORY_DOWN_UPTIME_MS.get();
        long durationMs = down > 0L && now >= down ? (now - down) : 0L;
        return isTapInsideProtectedCenterZone(ev.getX(), view.getWidth(), durationMs);
    }

    public static boolean isTapInsideProtectedCenterZone(float tapX, int viewWidth, long pressDurationMs) {
        if (!isWaveVActive(FacebookPatchFeature.FB_STORY_HOLD_PAUSE_SENSITIVITY) || viewWidth <= 0) {
            return false;
        }
        int holdDelayMs = FacebookSettings.getIntSetting(FacebookSettings.KEY_STORY_HOLD_DELAY_MS, 220, 80, 1000);
        if (pressDurationMs >= holdDelayMs) {
            FacebookLogger.recordHit("wave_v_story_hold_pause_guarded");
            return true;
        }
        int marginPct = FacebookSettings.getIntSetting(FacebookSettings.KEY_STORY_TAP_MARGIN_PCT, 22, 5, 45);
        float marginFraction = marginPct / 100.0f;
        float leftLimit = viewWidth * marginFraction;
        float rightLimit = viewWidth * (1.0f - marginFraction);
        if (tapX > leftLimit && tapX < rightLimit) {
            FacebookLogger.recordHit("wave_v_story_tap_zone_guarded");
            return true;
        }
        return false;
    }

    // ==================== 6. Hide People You May Know in Groups & Search ====================

    public static List filterPymkGroupsSearchModules(List modules) {
        if (modules == null || modules.isEmpty()
                || !isWaveVActive(FacebookPatchFeature.FB_HIDE_PYMK_GROUPS_SEARCH)) {
            return modules;
        }
        try {
            List<Object> kept = new ArrayList<>(modules.size());
            boolean changed = false;
            for (Object mod : modules) {
                if (mod != null && isPymkGroupsOrSearchObject(mod)) {
                    FacebookLogger.recordHit("wave_v_pymk_groups_search_filtered");
                    changed = true;
                    continue;
                }
                kept.add(mod);
            }
            return changed ? kept : modules;
        } catch (Throwable ignored) {
            return modules;
        }
    }

    public static boolean shouldHidePymkGroupSearchElement(boolean fbShow) {
        if (!fbShow) return false;
        if (isWaveVActive(FacebookPatchFeature.FB_HIDE_PYMK_GROUPS_SEARCH)) {
            FacebookLogger.recordHit("wave_v_pymk_groups_search_filtered");
            return false;
        }
        return true;
    }

    public static boolean isPymkGroupsOrSearchUnit(Object unitObj) {
        if (unitObj == null || !isWaveVActive(FacebookPatchFeature.FB_HIDE_PYMK_GROUPS_SEARCH)) {
            return false;
        }
        if (isPymkGroupsOrSearchObject(unitObj)) {
            FacebookLogger.recordHit("wave_v_pymk_groups_search_filtered");
            return true;
        }
        return false;
    }

    private static boolean isPymkGroupsOrSearchObject(Object obj) {
        String tn = resolveTypeName(obj);
        if (tn != null) {
            String tnLower = tn.toLowerCase(Locale.ROOT);
            if (tnLower.contains("peopleyoumayknow") || tnLower.contains("peopleyoumayinvite")
                    || tnLower.contains("groupspymk") || tnLower.contains("searchpymk")
                    || tnLower.contains("friendsuggestion") || tnLower.contains("groupsmembersuggestion")) {
                return true;
            }
        }
        String upper = String.valueOf(obj).toUpperCase(Locale.ROOT);
        for (String tok : PYMK_GROUPS_SEARCH_TOKENS) {
            if (upper.contains(tok)) return true;
        }
        return false;
    }

    // ==================== 7. Quick Copy Post Clean Text & Link ====================

    public static void onPostMenuOpeningForQuickCopy(Menu menu, View anchorView, Object props) {
        if (menu == null) return;
        Context ctx = anchorView != null ? anchorView.getContext() : FacebookRuntime.getAppContext();
        addQuickCopyCleanPostMenuItem(menu, ctx, props);
    }

    public static void addQuickCopyCleanPostMenuItem(Menu menu, Context ctx, Object props) {
        if (menu == null || ctx == null || !isWaveVActive(FacebookPatchFeature.FB_QUICK_COPY_POST_CLEAN)) {
            return;
        }
        if (menu.findItem(MENU_ID_QUICK_COPY_CLEAN) != null) return;
        try {
            MenuItem mi = menu.add(Menu.NONE, MENU_ID_QUICK_COPY_CLEAN, Menu.NONE,
                    FacebookI18n.t("Chép chữ & link sạch (X0R)", "Copy clean text & link (X0R)"));
            mi.setOnMenuItemClickListener(item -> {
                String payload = extractCleanPostPayloadFromObject(props);
                if (payload == null || payload.isEmpty()) {
                    Toast.makeText(ctx,
                            FacebookI18n.t("Không tìm thấy văn bản hoặc link bài viết.", "No post text or permalink found."),
                            Toast.LENGTH_SHORT).show();
                    return true;
                }
                copyCleanTextToClipboard(ctx, payload);
                return true;
            });
        } catch (Throwable ignored) {}
    }

    public static String buildCleanPostCopyPayload(String rawText, String rawUrl) {
        if (!isWaveVActive(FacebookPatchFeature.FB_QUICK_COPY_POST_CLEAN)) {
            return null;
        }
        String cleanText = sanitizePostText(rawText);
        String cleanUrl = (rawUrl != null && !rawUrl.trim().isEmpty())
                ? FacebookHooks.sanitizeUrlAlways(rawUrl.trim())
                : "";
        if (cleanText.isEmpty() && cleanUrl.isEmpty()) return "";
        FacebookLogger.recordHit("wave_v_quick_copy_post_clean");
        if (cleanText.isEmpty()) return cleanUrl;
        if (cleanUrl.isEmpty()) return cleanText;
        if (cleanText.contains(cleanUrl)) return cleanText;
        return cleanText + "\n\n" + cleanUrl;
    }

    public static String extractCleanPostPayloadFromObject(Object props) {
        if (!isWaveVActive(FacebookPatchFeature.FB_QUICK_COPY_POST_CLEAN) || props == null) {
            return null;
        }
        String raw = String.valueOf(props);
        String url = extractFirstHttpUrl(raw);
        if (url == null) {
            Matcher m = STORY_ID_PATTERN.matcher(raw);
            if (m.find()) {
                url = "https://www.facebook.com/" + m.group(1);
            }
        }
        String text = raw;
        if (url != null) {
            text = text.replace(url, " ");
        }
        return buildCleanPostCopyPayload(text, url);
    }

    private static String sanitizePostText(String rawText) {
        if (rawText == null) return "";
        String s = rawText.replace("\r\n", "\n").replace('\r', '\n');
        s = WHITESPACE_RUN_PATTERN.matcher(s).replaceAll(" ");
        s = MULTI_NEWLINE_PATTERN.matcher(s).replaceAll("\n\n").trim();
        if (s.endsWith("... See more")) s = s.substring(0, s.length() - 12).trim();
        else if (s.endsWith("See more")) s = s.substring(0, s.length() - 8).trim();
        else if (s.endsWith("... Xem th\u00EAm")) s = s.substring(0, s.length() - 12).trim();
        else if (s.endsWith("Xem th\u00EAm")) s = s.substring(0, s.length() - 8).trim();
        return s;
    }

    private static void copyCleanTextToClipboard(Context ctx, String payload) {
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return;
            ClipData clip = ClipData.newPlainText("x0r_clean_post", payload);
            cm.setPrimaryClip(clip);
            FacebookLogger.recordHit("wave_v_quick_copy_post_clean");
            MAIN.post(() -> Toast.makeText(ctx,
                    FacebookI18n.t("Đã sao chép nội dung & liên kết sạch!", "Copied clean post text & link!"),
                    Toast.LENGTH_SHORT).show());
        } catch (Throwable ignored) {}
    }

    // ==================== 8. Compact Nested Comment Reply Indentation ====================

    public static int clampCommentReplyIndentPx(int stockIndentPx) {
        if (stockIndentPx <= 0 || !isWaveVActive(FacebookPatchFeature.FB_COMPACT_COMMENT_REPLIES)) {
            return stockIndentPx;
        }
        int maxPx = 72;
        try {
            Context ctx = FacebookRuntime.getAppContext();
            if (ctx != null && ctx.getResources() != null && ctx.getResources().getDisplayMetrics() != null) {
                float d = ctx.getResources().getDisplayMetrics().density;
                if (d > 0f) maxPx = Math.round(24f * d);
            }
        } catch (Throwable ignored) {}
        int compact = Math.min(Math.round(stockIndentPx * 0.55f), maxPx);
        FacebookLogger.recordHit("wave_v_compact_comment_replies");
        return Math.max(4, compact);
    }

    public static float clampCommentReplyIndentDp(float stockIndentDp) {
        if (stockIndentDp <= 0f || !isWaveVActive(FacebookPatchFeature.FB_COMPACT_COMMENT_REPLIES)) {
            return stockIndentDp;
        }
        FacebookLogger.recordHit("wave_v_compact_comment_replies");
        return Math.max(4.0f, Math.min(stockIndentDp * 0.55f, 20.0f));
    }

    public static void applyCompactCommentReplyIndentation(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        final boolean enabled = isWaveVActive(FacebookPatchFeature.FB_COMPACT_COMMENT_REPLIES);
        try {
            final View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            final float density = activity.getResources().getDisplayMetrics().density;
            final int capPx = Math.round(24f * Math.max(1.0f, density));
            decor.post(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                try {
                    walkCompactReplyIndentViews(activity, (ViewGroup) decor, enabled, capPx, 0);
                } catch (Throwable ignored) {}
            });
        } catch (Throwable ignored) {}
    }

    private static void walkCompactReplyIndentViews(
            Context ctx, ViewGroup root, boolean enabled, int capPx, int depth) {
        if (root == null || depth > 9) return;
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child == null) continue;
            String entryName = resolveResourceEntryNameLower(ctx, child);
            String clsLower = child.getClass().getName().toLowerCase(Locale.ROOT);
            boolean isReply = entryName.contains("comment_reply")
                    || entryName.contains("nested_comment")
                    || entryName.contains("sub_comment")
                    || entryName.contains("threaded_comment")
                    || entryName.contains("reply_container")
                    || clsLower.contains("nestedcomment")
                    || clsLower.contains("commentreply");
            if (isReply) {
                ViewGroup.LayoutParams lp = child.getLayoutParams();
                if (lp instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                    if (enabled) {
                        int curStart = mlp.getMarginStart();
                        if (curStart > capPx) {
                            if (child.getTag(TAG_COMMENT_REPLY_ORIG_MARGIN) == null) {
                                child.setTag(TAG_COMMENT_REPLY_ORIG_MARGIN, curStart);
                            }
                            mlp.setMarginStart(Math.min(Math.round(curStart * 0.55f), capPx));
                            child.setLayoutParams(mlp);
                            FacebookLogger.recordHit("wave_v_compact_comment_replies");
                        }
                    } else if (child.getTag(TAG_COMMENT_REPLY_ORIG_MARGIN) instanceof Integer) {
                        mlp.setMarginStart((Integer) child.getTag(TAG_COMMENT_REPLY_ORIG_MARGIN));
                        child.setLayoutParams(mlp);
                        child.setTag(TAG_COMMENT_REPLY_ORIG_MARGIN, null);
                    }
                }
            }
            if (child instanceof ViewGroup) {
                walkCompactReplyIndentViews(ctx, (ViewGroup) child, enabled, capPx, depth + 1);
            }
        }
    }

    // ==================== 9. Auto-Mute Autoplay Videos on Cellular Data ====================

    public static void setMeteredNetworkOverrideForTests(Boolean metered) {
        meteredNetworkOverrideForTests = metered;
    }

    public static boolean isMeteredCellularNetwork(Context ctx) {
        Boolean testVal = meteredNetworkOverrideForTests;
        if (testVal != null) return testVal;
        Context app = ctx != null ? ctx : FacebookRuntime.getAppContext();
        if (app == null) return false;
        try {
            ConnectivityManager cm = (ConnectivityManager) app.getSystemService(Context.CONNECTIVITY_SERVICE);
            return cm != null && cm.isActiveNetworkMetered();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean shouldMuteAutoplayOnCellular(boolean fbMuted) {
        if (fbMuted) return true;
        if (!isWaveVActive(FacebookPatchFeature.FB_AUTO_MUTE_CELLULAR_VIDEOS)) {
            return false;
        }
        if (isMeteredCellularNetwork(null)) {
            FacebookLogger.recordHit("wave_v_cellular_video_muted");
            return true;
        }
        return false;
    }

    public static float filterCellularVideoVolume(float fbVol) {
        if (!isWaveVActive(FacebookPatchFeature.FB_AUTO_MUTE_CELLULAR_VIDEOS)) {
            return fbVol;
        }
        if (isMeteredCellularNetwork(null)) {
            FacebookLogger.recordHit("wave_v_cellular_video_muted");
            return 0.0f;
        }
        return fbVol;
    }

    public static void onGrootPlayerPlayCellularMute(Object player, Object trigger) {
        if (player == null || !isWaveVActive(FacebookPatchFeature.FB_AUTO_MUTE_CELLULAR_VIDEOS)) {
            return;
        }
        if (!isMeteredCellularNetwork(null)) return;
        String trig = trigger == null ? "" : String.valueOf(trigger).toUpperCase(Locale.ROOT);
        if (trig.contains("UNMUTE") || trig.contains("USER_SOUND")) return;
        try {
            for (Method m : player.getClass().getMethods()) {
                String n = m.getName();
                Class<?>[] ps = m.getParameterTypes();
                if ("setVolume".equals(n) && ps.length == 1 && ps[0] == float.class) {
                    m.invoke(player, 0.0f);
                    FacebookLogger.recordHit("wave_v_cellular_video_muted");
                    return;
                }
                if ("mute".equals(n) && ps.length == 0) {
                    m.invoke(player);
                    FacebookLogger.recordHit("wave_v_cellular_video_muted");
                    return;
                }
            }
        } catch (Throwable ignored) {}
    }

    // ==================== 10. Hide Create Story & Create Reel Prompt Cards ====================

    public static boolean shouldHideCreateStoryReelCard() {
        boolean on = isWaveVActive(FacebookPatchFeature.FB_HIDE_CREATE_STORY_REEL_CARDS);
        if (on) FacebookLogger.recordHit("wave_v_create_story_reel_hidden");
        return on;
    }

    public static boolean keepCreateStoryReelCard(boolean fbShow) {
        if (!fbShow) return false;
        if (isWaveVActive(FacebookPatchFeature.FB_HIDE_CREATE_STORY_REEL_CARDS)) {
            FacebookLogger.recordHit("wave_v_create_story_reel_hidden");
            return false;
        }
        return true;
    }

    public static List filterCreateStoryReelTrayItems(List items) {
        if (items == null || items.isEmpty()
                || !isWaveVActive(FacebookPatchFeature.FB_HIDE_CREATE_STORY_REEL_CARDS)) {
            return items;
        }
        try {
            List<Object> kept = new ArrayList<>(items.size());
            boolean changed = false;
            for (Object item : items) {
                if (item != null && isCreateStoryOrReelObject(item)) {
                    FacebookLogger.recordHit("wave_v_create_story_reel_hidden");
                    changed = true;
                    continue;
                }
                kept.add(item);
            }
            return changed ? kept : items;
        } catch (Throwable ignored) {
            return items;
        }
    }

    public static boolean isCreateStoryOrReelPromptUnit(Object feedUnitObj) {
        if (feedUnitObj == null || !isWaveVActive(FacebookPatchFeature.FB_HIDE_CREATE_STORY_REEL_CARDS)) {
            return false;
        }
        if (isCreateStoryOrReelObject(feedUnitObj)) {
            FacebookLogger.recordHit("wave_v_create_story_reel_hidden");
            return true;
        }
        return false;
    }

    private static boolean isCreateStoryOrReelObject(Object obj) {
        String tn = resolveTypeName(obj);
        if (tn != null) {
            String compact = tn.replace("_", "").toUpperCase(Locale.ROOT);
            for (String tok : CREATE_STORY_REEL_TOKENS) {
                if (compact.contains(tok.replace("_", ""))) return true;
            }
        }
        String raw = String.valueOf(obj);
        String compactRaw = raw.replace("_", "").replace(" ", "").toUpperCase(Locale.ROOT);
        if (compactRaw.contains("CREATESTORY") || compactRaw.contains("CREATEREEL")
                || compactRaw.contains("SELFSTORYBUCKET") || compactRaw.contains("STORYCREATIONCARD")
                || compactRaw.contains("REELSCREATIONPROMPT")) {
            return true;
        }
        return false;
    }

    // ==================== 11. Memory-Safe Image Decode Cap ====================

    public static void setLowRamOverrideForTests(Boolean lowRam) {
        lowRamOverrideForTests = lowRam;
    }

    public static boolean isLowRamOrMemoryPressured(Context ctx) {
        Boolean testVal = lowRamOverrideForTests;
        if (testVal != null) return testVal;
        Context app = ctx != null ? ctx : FacebookRuntime.getAppContext();
        try {
            if (app != null) {
                ActivityManager am = (ActivityManager) app.getSystemService(Context.ACTIVITY_SERVICE);
                if (am != null) {
                    if (am.isLowRamDevice()) return true;
                    if (am.getMemoryClass() > 0 && am.getMemoryClass() <= 192) return true;
                }
            }
            Runtime rt = Runtime.getRuntime();
            long max = rt.maxMemory();
            long used = rt.totalMemory() - rt.freeMemory();
            if (max > 0L && (used * 100L / max) >= 75L) {
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static int computeSafeDecodeSampleSize(int requestedSampleSize, int rawWidth, int rawHeight, boolean lowRam) {
        int base = Math.max(1, requestedSampleSize);
        if (!isWaveVActive(FacebookPatchFeature.FB_LOW_RAM_IMAGE_DECODE_CAP)) {
            return base;
        }
        int maxDim = lowRam ? 1280 : 1920;
        int sample = lowRam ? Math.max(base, 2) : base;
        if (rawWidth > 0 && rawHeight > 0) {
            int maxSide = Math.max(rawWidth, rawHeight);
            while ((maxSide / sample) > maxDim && sample < 16) {
                sample <<= 1;
            }
        }
        FacebookLogger.recordHit("wave_v_low_ram_decode_capped");
        return sample;
    }

    public static BitmapFactory.Options applyLowRamDecodeGuard(BitmapFactory.Options opts) {
        boolean lowRamFeature = isWaveVActive(FacebookPatchFeature.FB_LOW_RAM_IMAGE_DECODE_CAP);
        boolean cdnDataSaver = isWaveVActive(FacebookPatchFeature.FB_MEDIA_CDN_QUALITY_PREFERENCE)
                && CDN_QUALITY_DATA_SAVER.equals(getMediaCdnQualityMode());
        if (!lowRamFeature && !cdnDataSaver) {
            return opts;
        }
        if (opts != null && opts.inJustDecodeBounds) {
            return opts;
        }
        boolean lowRam = isLowRamOrMemoryPressured(null);
        BitmapFactory.Options effective = opts != null ? opts : new BitmapFactory.Options();
        if (lowRamFeature && lowRam) {
            effective.inSampleSize = Math.max(Math.max(1, effective.inSampleSize), 2);
            if (!effective.inMutable && (effective.inPreferredConfig == null
                    || effective.inPreferredConfig == Bitmap.Config.ARGB_8888)) {
                effective.inPreferredConfig = Bitmap.Config.RGB_565;
            }
            FacebookLogger.recordHit("wave_v_low_ram_decode_capped");
        } else if (cdnDataSaver) {
            effective.inSampleSize = resolvePhotoDecodeSampleSize(effective.inSampleSize);
        }
        return effective;
    }

    public static Bitmap decodeByteArrayCapped(byte[] data, int offset, int length, BitmapFactory.Options opts) {
        BitmapFactory.Options guarded = applyLowRamDecodeGuard(opts);
        return BitmapFactory.decodeByteArray(data, offset, length, guarded);
    }

    public static Bitmap decodeStreamCapped(InputStream is, Rect outPadding, BitmapFactory.Options opts) {
        BitmapFactory.Options guarded = applyLowRamDecodeGuard(opts);
        return BitmapFactory.decodeStream(is, outPadding, guarded);
    }

    public static Bitmap decodeFileCapped(String pathName, BitmapFactory.Options opts) {
        BitmapFactory.Options guarded = applyLowRamDecodeGuard(opts);
        return BitmapFactory.decodeFile(pathName, guarded);
    }

    // ==================== 12. Feed Scroll Position & Crash-Restore Bookmark ====================

    /** Strictly validates bookmark story IDs against {@code ^[A-Za-z0-9_.:-]{1,96}$} and rejects dot-traversal. */
    public static boolean isValidBookmarkStoryId(String storyId) {
        if (storyId == null || storyId.isEmpty() || storyId.length() > 96) {
            return false;
        }
        if (!STRICT_STORY_ID_PATTERN.matcher(storyId).matches()) {
            return false;
        }
        return !".".equals(storyId) && !"..".equals(storyId) && !storyId.contains("..");
    }

    /** Validates and URL-encodes a story ID for safe Facebook deep-link construction. */
    public static String buildBookmarkDeepLinkUrl(String storyId) {
        if (!isValidBookmarkStoryId(storyId)) {
            return null;
        }
        String encoded = encodeStoryId(storyId);
        if (encoded == null || encoded.isEmpty()) {
            return null;
        }
        return "https://www.facebook.com/" + encoded;
    }

    private static String encodeStoryId(String storyId) {
        String encoded = Uri.encode(storyId);
        if (encoded != null && !encoded.isEmpty()) {
            return encoded;
        }
        // Pure JVM fallback when android.net.Uri is a returnDefaultValues stub in unit tests
        StringBuilder sb = new StringBuilder(storyId.length() + 8);
        for (int i = 0; i < storyId.length(); i++) {
            char c = storyId.charAt(i);
            if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')
                    || (c >= '0' && c <= '9') || c == '_' || c == '-' || c == '.') {
                sb.append(c);
            } else {
                sb.append('%');
                sb.append(Character.toUpperCase(Character.forDigit((c >>> 4) & 0xF, 16)));
                sb.append(Character.toUpperCase(Character.forDigit(c & 0xF, 16)));
            }
        }
        return sb.toString();
    }

    public static void recordViewedFeedUnit(Object feedUnitObj) {
        if (feedUnitObj == null || !isWaveVActive(FacebookPatchFeature.FB_FEED_SCROLL_POSITION_BOOKMARK)) {
            return;
        }
        try {
            String raw = String.valueOf(feedUnitObj);
            String storyId = extractStoryIdentifier(feedUnitObj, raw);
            if (!isValidBookmarkStoryId(storyId)) return;
            String excerpt = buildShortExcerpt(raw);
            long now = System.currentTimeMillis();
            pendingBookmarkStoryId = storyId;
            pendingBookmarkExcerpt = excerpt;
            pendingBookmarkTsMs = now;
            long lastFlush = LAST_BOOKMARK_FLUSH_MS.get();
            if ((now - lastFlush) >= BOOKMARK_PERSIST_INTERVAL_MS
                    && LAST_BOOKMARK_FLUSH_MS.compareAndSet(lastFlush, now)) {
                saveFeedBookmark(storyId, excerpt, now);
            }
        } catch (Throwable ignored) {}
    }

    public static boolean saveFeedBookmark(String storyId, String excerpt, long timestampMs) {
        if (!isWaveVActive(FacebookPatchFeature.FB_FEED_SCROLL_POSITION_BOOKMARK)) {
            return false;
        }
        if (!isValidBookmarkStoryId(storyId)) return false;
        if (buildBookmarkDeepLinkUrl(storyId) == null) return false;
        String cleanExcerpt = excerpt == null ? "" : excerpt.trim();
        if (cleanExcerpt.length() > 140) cleanExcerpt = cleanExcerpt.substring(0, 140);
        long ts = timestampMs > 0L ? timestampMs : System.currentTimeMillis();
        FacebookSettings.setStringSetting(FacebookSettings.KEY_FEED_BOOKMARK_STORY_ID, storyId, 96);
        FacebookSettings.setStringSetting(FacebookSettings.KEY_FEED_BOOKMARK_EXCERPT, cleanExcerpt, 140);
        FacebookSettings.setStringSetting(FacebookSettings.KEY_FEED_BOOKMARK_TS_MS, String.valueOf(ts), 24);
        FacebookLogger.recordHit("wave_v_feed_bookmark_saved");
        return true;
    }

    public static String getSavedFeedBookmarkStoryId() {
        return FacebookSettings.getStringSetting(FacebookSettings.KEY_FEED_BOOKMARK_STORY_ID, "");
    }

    public static String getSavedFeedBookmarkExcerpt() {
        return FacebookSettings.getStringSetting(FacebookSettings.KEY_FEED_BOOKMARK_EXCERPT, "");
    }

    public static long getSavedFeedBookmarkTimestampMs() {
        String raw = FacebookSettings.getStringSetting(FacebookSettings.KEY_FEED_BOOKMARK_TS_MS, "0");
        try {
            return Long.parseLong(raw.trim());
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    public static void clearFeedBookmark() {
        pendingBookmarkStoryId = null;
        pendingBookmarkExcerpt = null;
        pendingBookmarkTsMs = 0L;
        FacebookSettings.setStringSetting(FacebookSettings.KEY_FEED_BOOKMARK_STORY_ID, null, 0);
        FacebookSettings.setStringSetting(FacebookSettings.KEY_FEED_BOOKMARK_EXCERPT, null, 0);
        FacebookSettings.setStringSetting(FacebookSettings.KEY_FEED_BOOKMARK_TS_MS, null, 0);
    }

    public static String buildBookmarkRestoreSummary(long nowMs) {
        if (!isWaveVActive(FacebookPatchFeature.FB_FEED_SCROLL_POSITION_BOOKMARK)) {
            return null;
        }
        String id = getSavedFeedBookmarkStoryId();
        long ts = getSavedFeedBookmarkTimestampMs();
        if (!isValidBookmarkStoryId(id) || ts <= 0L) return null;
        long ageMs = nowMs - ts;
        if (ageMs < BOOKMARK_MIN_RESUME_DELTA_MS || ageMs > BOOKMARK_MAX_AGE_MS) {
            return null;
        }
        String excerpt = getSavedFeedBookmarkExcerpt();
        long mins = Math.max(1L, ageMs / 60_000L);
        String ageLabelVi = mins >= 60L ? ((mins / 60L) + " giờ trước") : (mins + " phút trước");
        String ageLabelEn = mins >= 60L ? ((mins / 60L) + "h ago") : (mins + "m ago");
        String snippet = excerpt.isEmpty() ? ("#" + id) : excerpt;
        return FacebookI18n.t(
                "Tiếp tục đọc (" + ageLabelVi + "): " + snippet,
                "Resume feed (" + ageLabelEn + "): " + snippet);
    }

    public static void onMainFeedPausedFlushBookmark(Activity activity) {
        if (activity == null || !activity.getClass().getName().endsWith("FbMainTabActivity")) return;
        if (!isWaveVActive(FacebookPatchFeature.FB_FEED_SCROLL_POSITION_BOOKMARK)) return;
        String id = pendingBookmarkStoryId;
        if (id != null && !id.isEmpty()) {
            saveFeedBookmark(id, pendingBookmarkExcerpt, pendingBookmarkTsMs);
        }
    }

    public static void onMainFeedResumedRestoreBookmark(Activity activity) {
        if (activity == null || !activity.getClass().getName().endsWith("FbMainTabActivity")) return;
        if (!isWaveVActive(FacebookPatchFeature.FB_FEED_SCROLL_POSITION_BOOKMARK)) {
            removeBookmarkBanner(activity);
            return;
        }
        if (!BOOKMARK_BANNER_SHOWN.compareAndSet(false, true)) return;
        final String summary = buildBookmarkRestoreSummary(System.currentTimeMillis());
        final String storyId = getSavedFeedBookmarkStoryId();
        if (summary == null || !isValidBookmarkStoryId(storyId)) return;
        try {
            final View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            if (!(decor instanceof ViewGroup)) return;
            decor.post(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                try {
                    attachBookmarkRestoreChip(activity, (ViewGroup) decor, summary, storyId);
                    FacebookLogger.recordHit("wave_v_feed_bookmark_restored");
                } catch (Throwable ignored) {}
            });
        } catch (Throwable ignored) {}
    }

    private static void attachBookmarkRestoreChip(Activity activity, ViewGroup decor, String summary, String storyId) {
        if (decor.findViewWithTag(TAG_BOOKMARK_BANNER) != null) return;
        float dp = activity.getResources().getDisplayMetrics().density;
        TextView chip = new TextView(activity);
        chip.setTag(TAG_BOOKMARK_BANNER);
        chip.setText(summary);
        chip.setTextColor(0xFFFFFFFF);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        chip.setMaxLines(2);
        int padH = Math.round(14f * dp);
        int padV = Math.round(9f * dp);
        chip.setPadding(padH, padV, padH, padV);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xE610192D);
        bg.setCornerRadius(20f * dp);
        bg.setStroke(Math.max(1, Math.round(dp)), 0xFF0866FF);
        chip.setBackground(bg);
        chip.setElevation(8f * dp);
        chip.setOnClickListener(v -> {
            removeBookmarkBanner(activity);
            try {
                String safeUrl = buildBookmarkDeepLinkUrl(storyId);
                if (safeUrl == null) return;
                Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl));
                i.setPackage(activity.getPackageName());
                activity.startActivity(i);
            } catch (Throwable ignored) {}
        });
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        lp.bottomMargin = Math.round(84f * dp);
        lp.leftMargin = Math.round(16f * dp);
        lp.rightMargin = Math.round(16f * dp);
        decor.addView(chip, lp);
        decor.postDelayed(() -> removeBookmarkBanner(activity), 8_000L);
    }

    private static void removeBookmarkBanner(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        if (decor instanceof ViewGroup) {
            View existing = decor.findViewWithTag(TAG_BOOKMARK_BANNER);
            if (existing != null && existing.getParent() instanceof ViewGroup) {
                ((ViewGroup) existing.getParent()).removeView(existing);
            }
        }
    }

    // ==================== Internal Helpers ====================

    private static String extractStoryIdentifier(Object obj, String raw) {
        try {
            for (String mName : new String[]{"getCacheId", "getId", "getStoryId"}) {
                try {
                    Method m = obj.getClass().getMethod(mName);
                    Object v = m.invoke(obj);
                    if (v instanceof String && !((String) v).trim().isEmpty()) {
                        return ((String) v).trim();
                    }
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
        if (raw != null) {
            Matcher m = STORY_ID_PATTERN.matcher(raw);
            if (m.find()) return m.group(1);
        }
        return null;
    }

    private static String buildShortExcerpt(String raw) {
        if (raw == null) return "";
        String cleaned = WHITESPACE_RUN_PATTERN.matcher(raw.replace('\n', ' ')).replaceAll(" ").trim();
        return cleaned.length() > 96 ? cleaned.substring(0, 96) + "..." : cleaned;
    }

    private static String resolveTypeName(Object obj) {
        if (obj == null) return null;
        try {
            Method m = obj.getClass().getMethod("getTypeName");
            Object res = m.invoke(obj);
            if (res instanceof String) return (String) res;
        } catch (Throwable ignored) {}
        return obj.getClass().getSimpleName();
    }

    private static String resolveResourceEntryNameLower(Context ctx, View view) {
        if (ctx == null || view == null || view.getId() == View.NO_ID || view.getId() <= 0) {
            return "";
        }
        try {
            String name = ctx.getResources().getResourceEntryName(view.getId());
            return name == null ? "" : name.toLowerCase(Locale.ROOT);
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String extractFirstHttpUrl(String text) {
        if (text == null || text.isEmpty()) return null;
        int idx = text.indexOf("https://");
        if (idx < 0) idx = text.indexOf("http://");
        if (idx < 0) return null;
        int end = idx;
        while (end < text.length()) {
            char c = text.charAt(end);
            if (c <= 0x20 || c == '"' || c == '\'' || c == ',' || c == '}' || c == ']' || c == ')') break;
            end++;
        }
        return text.substring(idx, end);
    }
}
