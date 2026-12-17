/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/reddit/src/main/java/app/zaxor/extension/reddit/RedditFeedFilterStudio.java

package app.zaxor.extension.reddit;

import android.app.Activity;
import android.app.Dialog;
import android.text.InputType;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraReflectCache;
import app.zaxor.aurora.AuroraTokens;

/**
 * Offline client-side Keyword, Regex, Subreddit, Post Flair, Outbound Domain filter engine
 * and private local User Tagging studio for Reddit {@code 2026.50.0}.
 */
public final class RedditFeedFilterStudio {

    private static final Map<Object, Boolean> LINK_DECISION_CACHE =
            Collections.synchronizedMap(new WeakHashMap<Object, Boolean>());

    private static volatile String cachedSpecStamp = "";
    private static volatile List<String> compiledLiterals = Collections.emptyList();
    private static volatile List<Pattern> compiledRegexes = Collections.emptyList();
    private static volatile List<String> compiledSubreddits = Collections.emptyList();
    private static volatile List<String> compiledFlairs = Collections.emptyList();
    private static volatile List<String> compiledDomains = Collections.emptyList();
    private static volatile Map<String, String> compiledUserTags = Collections.emptyMap();

    private RedditFeedFilterStudio() {}

    public static void invalidateCompiledRules() {
        cachedSpecStamp = "";
        LINK_DECISION_CACHE.clear();
    }

    private static void ensureCompiled() {
        String kw = RedditSettings.getMutedKeywordsSpec();
        String sub = RedditSettings.getMutedSubredditsSpec();
        String fl = RedditSettings.getMutedFlairsSpec();
        String dom = RedditSettings.getMutedDomainsSpec();
        String tags = RedditSettings.getLocalUserTagsSpec();
        String stamp = kw + "\n\0" + sub + "\n\0" + fl + "\n\0" + dom + "\n\0" + tags;
        if (stamp.equals(cachedSpecStamp)) {
            return;
        }
        List<String> lits = new ArrayList<>();
        List<Pattern> regs = new ArrayList<>();
        for (String token : splitTokens(kw)) {
            if (token.length() >= 3 && token.startsWith("/") && token.endsWith("/")) {
                String expr = token.substring(1, token.length() - 1);
                if (!expr.isEmpty()) {
                    try {
                        regs.add(Pattern.compile(expr, Pattern.CASE_INSENSITIVE));
                    } catch (Throwable ignored) {}
                }
            } else {
                lits.add(token.toLowerCase(Locale.ROOT));
            }
        }
        List<String> subs = new ArrayList<>();
        for (String token : splitTokens(sub)) {
            String normalized = token.toLowerCase(Locale.ROOT);
            if (normalized.startsWith("/r/")) {
                normalized = normalized.substring(3);
            } else if (normalized.startsWith("r/")) {
                normalized = normalized.substring(2);
            }
            if (!normalized.isEmpty()) {
                subs.add(normalized);
            }
        }
        List<String> flairs = new ArrayList<>();
        for (String token : splitTokens(fl)) {
            flairs.add(token.toLowerCase(Locale.ROOT));
        }
        List<String> domains = new ArrayList<>();
        for (String token : splitTokens(dom)) {
            domains.add(token.toLowerCase(Locale.ROOT));
        }
        Map<String, String> userTagMap = new LinkedHashMap<>();
        for (String line : splitTokens(tags)) {
            int sep = line.indexOf(':');
            if (sep <= 0) sep = line.indexOf('=');
            if (sep > 0 && sep < line.length() - 1) {
                String user = line.substring(0, sep).trim().toLowerCase(Locale.ROOT);
                if (user.startsWith("u/")) user = user.substring(2);
                if (user.startsWith("/u/")) user = user.substring(3);
                String label = line.substring(sep + 1).trim();
                if (!user.isEmpty() && !label.isEmpty()) {
                    userTagMap.put(user, label);
                }
            }
        }
        compiledLiterals = Collections.unmodifiableList(lits);
        compiledRegexes = Collections.unmodifiableList(regs);
        compiledSubreddits = Collections.unmodifiableList(subs);
        compiledFlairs = Collections.unmodifiableList(flairs);
        compiledDomains = Collections.unmodifiableList(domains);
        compiledUserTags = Collections.unmodifiableMap(userTagMap);
        cachedSpecStamp = stamp;
    }

    private static List<String> splitTokens(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String[] parts = raw.split("[,\\r\\n]+");
        List<String> out = new ArrayList<>(parts.length);
        for (String part : parts) {
            String t = part != null ? part.trim() : "";
            if (!t.isEmpty()) {
                out.add(t);
            }
        }
        return out;
    }

    public static boolean hasActiveCustomRules() {
        if (!RedditSettings.isActive(RedditPatchFeature.SPOILER_KEYWORD_SHIELD)) {
            return false;
        }
        ensureCompiled();
        return !compiledLiterals.isEmpty()
                || !compiledRegexes.isEmpty()
                || !compiledSubreddits.isEmpty()
                || !compiledFlairs.isEmpty()
                || !compiledDomains.isEmpty();
    }

    public static boolean matchesTitleOrBodyText(String text) {
        if (text == null || text.isEmpty() || !RedditSettings.isActive(RedditPatchFeature.SPOILER_KEYWORD_SHIELD)) {
            return false;
        }
        ensureCompiled();
        String lower = text.toLowerCase(Locale.ROOT);
        for (String lit : compiledLiterals) {
            if (lower.contains(lit)) return true;
        }
        for (Pattern pat : compiledRegexes) {
            if (pat.matcher(text).find()) return true;
        }
        return false;
    }

    public static String resolveUserTag(String username) {
        if (username == null || username.isEmpty()) return null;
        ensureCompiled();
        if (compiledUserTags.isEmpty()) return null;
        String key = username.trim().toLowerCase(Locale.ROOT);
        if (key.startsWith("/u/")) key = key.substring(3);
        else if (key.startsWith("u/")) key = key.substring(2);
        return compiledUserTags.get(key);
    }

    /**
     * Evaluates a {@code com.reddit.domain.model.Link} instance against active promoted-ad,
     * algorithmic recommendation, and custom keyword/subreddit/flair/domain filter rules.
     */
    public static boolean shouldSuppressLinkModel(Object link) {
        if (link == null) return false;
        boolean hidePromoted = RedditSettings.isActive(RedditPatchFeature.PROMOTED_FILTER);
        boolean hideRecommended = RedditSettings.isActive(RedditPatchFeature.RECOMMENDED_AI_HIDER);
        boolean customFilter = hasActiveCustomRules();
        boolean blockNsfw = RedditSettings.isActive(RedditPatchFeature.STRICT_NSFW_BLOCKER);
        boolean hideRead = RedditSettings.isActive(RedditPatchFeature.HIDE_READ_POSTS);
        boolean hideCrosspost = RedditSettings.isActive(RedditPatchFeature.HIDE_CROSSPOSTS);
        if (!hidePromoted && !hideRecommended && !customFilter && !blockNsfw && !hideRead && !hideCrosspost) {
            return false;
        }
        Boolean cached = LINK_DECISION_CACHE.get(link);
        if (cached != null) {
            return cached.booleanValue();
        }
        boolean suppress = evaluateLinkUncached(
                link, hidePromoted, hideRecommended, customFilter, blockNsfw, hideRead, hideCrosspost);
        LINK_DECISION_CACHE.put(link, Boolean.valueOf(suppress));
        return suppress;
    }

    private static boolean evaluateLinkUncached(
            Object link,
            boolean hidePromoted,
            boolean hideRecommended,
            boolean customFilter,
            boolean blockNsfw,
            boolean hideRead,
            boolean hideCrosspost
    ) {
        Class<?> cls = link.getClass();
        if (hidePromoted) {
            Object promoted = invokeZeroArg(cls, link, "getPromoted");
            if (Boolean.TRUE.equals(promoted)) {
                return true;
            }
        }
        if (blockNsfw) {
            Object over18 = invokeZeroArg(cls, link, "getOver18");
            if (Boolean.TRUE.equals(over18)) {
                return true;
            }
        }
        if (hideRead) {
            Object isRead = invokeZeroArg(cls, link, "isRead");
            if (Boolean.TRUE.equals(isRead)) {
                return true;
            }
        }
        if (hideCrosspost) {
            Object crosspostParent = invokeZeroArg(cls, link, "getCrosspostParentId");
            if (crosspostParent != null && !String.valueOf(crosspostParent).isEmpty()) {
                return true;
            }
            Object isCrosspost = invokeZeroArg(cls, link, "isCrosspost");
            if (Boolean.TRUE.equals(isCrosspost)) {
                return true;
            }
        }
        if (hideRecommended) {
            Object recCtx = invokeZeroArg(cls, link, "getRecommendationContext");
            if (recCtx != null) {
                return true;
            }
        }
        if (customFilter) {
            ensureCompiled();
            String sub = asString(invokeZeroArg(cls, link, "getSubreddit"));
            if (!sub.isEmpty() && !compiledSubreddits.isEmpty()) {
                String lowerSub = sub.toLowerCase(Locale.ROOT);
                if (lowerSub.startsWith("r/")) lowerSub = lowerSub.substring(2);
                if (compiledSubreddits.contains(lowerSub)) {
                    return true;
                }
            }
            String flair = asString(invokeZeroArg(cls, link, "getLinkFlairText"));
            if (!flair.isEmpty() && !compiledFlairs.isEmpty()) {
                String lowerFlair = flair.toLowerCase(Locale.ROOT);
                for (String mutedFlair : compiledFlairs) {
                    if (lowerFlair.contains(mutedFlair)) {
                        return true;
                    }
                }
            }
            String domain = asString(invokeZeroArg(cls, link, "getDomain"));
            if (!domain.isEmpty() && !compiledDomains.isEmpty()) {
                String lowerDom = domain.toLowerCase(Locale.ROOT);
                for (String mutedDom : compiledDomains) {
                    if (lowerDom.equals(mutedDom) || lowerDom.endsWith("." + mutedDom)) {
                        return true;
                    }
                }
            }
            String title = asString(invokeZeroArg(cls, link, "getTitle"));
            if (!title.isEmpty() && matchesTitleOrBodyText(title)) {
                return true;
            }
        }
        return false;
    }

    private static Object invokeZeroArg(Class<?> cls, Object target, String methodName) {
        try {
            Method m = AuroraReflectCache.findPublicMethod(cls, methodName);
            if (m != null) {
                return m.invoke(target);
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static String asString(Object val) {
        return val instanceof String ? ((String) val).trim() : "";
    }

    public static void show(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        RedditSettings.init(activity);
        final AuroraTokens.BrandSpec brand = RedditSettingsDialog.brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        final boolean vi = RedditSettings.isVietnamese();

        final Dialog dialog = AuroraComponents.createFullscreenDialog(activity, p, cfg);
        final FrameLayout host = new FrameLayout(activity);
        host.setBackground(AuroraGraphics.makeCanvasBackground(p));
        AuroraI18n.applyLayoutDirection(host, AuroraI18n.getActiveLanguageMode());
        dialog.setContentView(host);

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = AuroraMotion.dp(activity, 16);
        content.setPadding(pad, pad, pad, pad * 2);
        scroll.addView(content, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        host.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        content.addView(AuroraComponents.makeSectionHeading(activity, p,
                vi ? "Bộ lọc Từ khóa, Subreddit, Flair & Liên kết" : "Feed Keyword, Subreddit, Flair & Share Studio"));

        if (RedditSettings.isApplied(RedditPatchFeature.SHAKE_REPORT_SILENCER)
                || RedditSettings.isApplied(RedditPatchFeature.RECENTS_PRIVACY_VEIL)) {
            content.addView(AuroraComponents.makeSwitchRow(activity, p,
                    vi ? "Tắt bảng chia sẻ khi chụp màn hình" : "Silence Screenshot Share Sheet Popup",
                    vi ? "Chặn thông báo 'Chia sẻ bài viết này?' mỗi khi chụp ảnh màn hình."
                            : "Blocks Reddit's ContentObserver 'Share this post?' sheet after taking screenshots.",
                    RedditSettings.isBlockScreenshotPopupEnabled(),
                    (sw, checked) -> RedditSettings.setBlockScreenshotPopupEnabled(checked)));
        }

        if (RedditSettings.isApplied(RedditPatchFeature.CLEAN_SHARE_URL_SANITIZER)
                || RedditSettings.isApplied(RedditPatchFeature.ANONYMOUS_BROWSING_TOGGLE)) {
            content.addView(AuroraComponents.makeSwitchRow(activity, p,
                    vi ? "Clipboard ẩn danh (Đánh dấu nhạy cảm Android 13+)" : "Incognito Clipboard & Auto-Sanitize",
                    vi ? "Tự động gỡ utm_*, share_id, rdt và ẩn nội dung xem trước trên bảng nhớ tạm."
                            : "Strips utm_*, share_id, rdt on copy and marks clipboard clips sensitive on Android 13+.",
                    RedditSettings.isIncognitoClipboardEnabled(),
                    (sw, checked) -> RedditSettings.setIncognitoClipboardEnabled(checked)));

            final String currentHostMode = RedditSettings.getShareHostRewriteMode();
            content.addView(AuroraComponents.makeButton(activity, p,
                    (vi ? "🔗 Đổi tên miền khi chia sẻ: " : "🔗 Share URL Host Rewrite: ") + formatHostMode(currentHostMode, vi),
                    1,
                    v -> {
                        String next = nextHostMode(RedditSettings.getShareHostRewriteMode());
                        RedditSettings.setShareHostRewriteMode(next);
                        Toast.makeText(activity,
                                (vi ? "Tên miền chia sẻ: " : "Share host: ") + formatHostMode(next, vi),
                                Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        show(activity);
                    }));
        }

        final EditText kwInput = makeRuleEditor(activity, p,
                RedditSettings.getMutedKeywordsSpec(),
                vi ? "Từ khóa / /regex/ ẩn bài (ngăn cách dấu phẩy hoặc xuống dòng)"
                        : "Muted title keywords or /regex/ (comma or newline separated)");
        final EditText subInput = makeRuleEditor(activity, p,
                RedditSettings.getMutedSubredditsSpec(),
                vi ? "Subreddit muốn ẩn (vd: politics, gaming)"
                        : "Muted subreddits (e.g. politics, gaming)");
        final EditText flairInput = makeRuleEditor(activity, p,
                RedditSettings.getMutedFlairsSpec(),
                vi ? "Nhãn Flair muốn ẩn (vd: Spoiler, Meme)"
                        : "Muted post flairs (e.g. Spoiler, Meme)");
        final EditText domainInput = makeRuleEditor(activity, p,
                RedditSettings.getMutedDomainsSpec(),
                vi ? "Tên miền ngoài muốn ẩn (vd: tiktok.com)"
                        : "Muted outbound domains (e.g. tiktok.com)");
        final EditText tagInput = makeRuleEditor(activity, p,
                RedditSettings.getLocalUserTagsSpec(),
                vi ? "Ghi chú người dùng cục bộ (vd: spez:Admin, AutoModerator:Bot)"
                        : "Local offline user tags (e.g. spez:Admin, AutoModerator:Bot)");

        if (RedditSettings.isApplied(RedditPatchFeature.SPOILER_KEYWORD_SHIELD)) {
            content.addView(makeFieldLabel(activity, p,
                    vi ? "Từ khóa & Biểu thức chính quy (/regex/)" : "Muted Keywords & /Regex/ Rules"));
            content.addView(kwInput);
            content.addView(makeFieldLabel(activity, p,
                    vi ? "Danh sách Subreddit bị ẩn" : "Muted Subreddits"));
            content.addView(subInput);
            content.addView(makeFieldLabel(activity, p,
                    vi ? "Danh sách Flair bị ẩn" : "Muted Post Flairs"));
            content.addView(flairInput);
            content.addView(makeFieldLabel(activity, p,
                    vi ? "Tên miền liên kết ngoài bị ẩn" : "Muted Outbound Domains"));
            content.addView(domainInput);
            content.addView(makeFieldLabel(activity, p,
                    vi ? "Thẻ ghi chú người dùng ngoại tuyến" : "Private Offline User Note Tags"));
            content.addView(tagInput);
        }

        content.addView(AuroraComponents.makeButton(activity, p,
                vi ? "💾 Lưu bộ lọc & Áp dụng ngay" : "💾 Save Filter Rules & Apply Live",
                0,
                v -> {
                    if (RedditSettings.isApplied(RedditPatchFeature.SPOILER_KEYWORD_SHIELD)) {
                        String kwText = kwInput.getText() != null ? kwInput.getText().toString().trim() : "";
                        String subText = subInput.getText() != null ? subInput.getText().toString().trim() : "";
                        String flText = flairInput.getText() != null ? flairInput.getText().toString().trim() : "";
                        String domText = domainInput.getText() != null ? domainInput.getText().toString().trim() : "";
                        RedditSettings.setMutedKeywordsSpec(kwText);
                        RedditSettings.setMutedSubredditsSpec(subText);
                        RedditSettings.setMutedFlairsSpec(flText);
                        RedditSettings.setMutedDomainsSpec(domText);
                        RedditSettings.setLocalUserTagsSpec(
                                tagInput.getText() != null ? tagInput.getText().toString().trim() : "");
                        if (!kwText.isEmpty() || !subText.isEmpty() || !flText.isEmpty() || !domText.isEmpty()) {
                            RedditSettings.setFeatureEnabled(RedditPatchFeature.SPOILER_KEYWORD_SHIELD, true);
                        }
                    }
                    invalidateCompiledRules();
                    Toast.makeText(activity,
                            vi ? "Đã lưu bộ lọc bảng tin Reddit!" : "Saved Reddit feed filter rules!",
                            Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }));

        content.addView(AuroraComponents.makeButton(activity, p,
                vi ? "Đóng" : "Close",
                1,
                v -> dialog.dismiss()));

        dialog.show();
    }

    private static TextView makeFieldLabel(Activity activity, AuroraTokens.AuroraPalette p, String text) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextColor(p.dark ? 0xFFF8FAFC : 0xFF0F172A);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        int top = AuroraMotion.dp(activity, 12);
        int bottom = AuroraMotion.dp(activity, 4);
        tv.setPadding(0, top, 0, bottom);
        return tv;
    }

    private static EditText makeRuleEditor(
            Activity activity,
            AuroraTokens.AuroraPalette p,
            String currentValue,
            String hint
    ) {
        EditText et = new EditText(activity);
        et.setText(currentValue != null ? currentValue : "");
        et.setHint(hint);
        et.setTextColor(p.dark ? 0xFFF8FAFC : 0xFF0F172A);
        et.setHintTextColor(p.dark ? 0xFF94A3B8 : 0xFF64748B);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        et.setMinLines(2);
        et.setMaxLines(5);
        int pad = AuroraMotion.dp(activity, 12);
        et.setPadding(pad, pad, pad, pad);
        et.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, false, 0));
        return et;
    }

    private static String nextHostMode(String current) {
        if ("old.reddit.com".equals(current)) return "vxreddit.com";
        if ("vxreddit.com".equals(current)) return "rxddit.com";
        if ("rxddit.com".equals(current)) return "off";
        return "old.reddit.com";
    }

    private static String formatHostMode(String mode, boolean vi) {
        if ("old.reddit.com".equals(mode)) return "old.reddit.com";
        if ("vxreddit.com".equals(mode)) return "vxreddit.com (Embed)";
        if ("rxddit.com".equals(mode)) return "rxddit.com (Embed)";
        return vi ? "Mặc định (reddit.com)" : "Default (reddit.com)";
    }
}
