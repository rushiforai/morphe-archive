package me.toidicakhia.extension.tdtu.m3e.screens;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import me.toidicakhia.extension.tdtu.TdtuTodayScheduleEngine;
import me.toidicakhia.extension.tdtu.m3e.M3eBlur;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/**
 * Shared URL validation, HTML sanitization, version lookup, and Material 3 Expressive UI builders
 * reused across all TDTU M3E screens.
 */
public final class M3eScreenKit {

    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private static final String FALLBACK_APP_VERSION = "2.0.21";
    private static final String TDTU_BASE_ORIGIN = "https://tdtu.edu.vn";

    private static final Pattern HTML_COMMENT_PATTERN = Pattern.compile("(?s)<!--.*?-->");
    private static final Pattern PAIRED_DANGEROUS_TAG_PATTERN = Pattern.compile(
            "(?is)<(script|style|iframe|object|embed|form|noscript|applet|svg|math)\\b[^>]*>.*?</\\1\\s*>"
    );
    private static final Pattern UNPAIRED_DANGEROUS_TAG_PATTERN = Pattern.compile(
            "(?is)</?(?:script|style|iframe|object|embed|form|input|button|textarea|select|meta|link|base|frame|frameset|applet|svg|math)\\b[^>]*>"
    );
    private static final int MAX_PAIRED_TAG_PASSES = 64;

    private static final Pattern EVENT_HANDLER_ATTR_PATTERN = Pattern.compile(
            "(?is)(?:[\\s/]+|(?<=[\"']))(?:on[a-z0-9_-]*|srcdoc)\\s*=\\s*(?:\"[^\"]*\"|'[^']*'|[^\\s>]+)"
    );
    private static final Pattern URL_ATTR_PATTERN = Pattern.compile(
            "(?is)(?:[\\s/]+|(?<=[\"']))(href|src|srcset|ping|action|formaction|xlink:href|background|poster|data)\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)'|([^\\s>]+))"
    );
    private static final Pattern STYLE_ATTR_PATTERN = Pattern.compile(
            "(?is)((?:[\\s/]+|(?<=[\"']))style\\s*=\\s*)(\"([^\"]*)\"|'([^']*)'|([^\\s>]+))"
    );
    private static final Pattern CSS_COMMENT_PATTERN = Pattern.compile("(?s)/\\*.*?\\*/");
    private static final Pattern CSS_HEX_ESCAPE_PATTERN = Pattern.compile("\\\\([0-9a-fA-F]{1,6})\\s?");
    private static final Pattern CSS_CHAR_ESCAPE_PATTERN = Pattern.compile("\\\\([^0-9a-fA-F])");
    private static final Pattern POSITION_FIXED_PATTERN = Pattern.compile(
            "(?i)position\\s*:\\s*fixed(?:\\s*!important)?\\s*;?"
    );
    private static final Pattern CSS_DANGEROUS_PATTERN = Pattern.compile(
            "(?i)(?:url\\s*\\(\\s*['\"]?\\s*(?:javascript|vbscript|data|file|content|intent)\\s*:[^)]*\\)|expression\\s*\\([^)]*\\))"
    );
    private static final Pattern RELATIVE_URL_ATTR_PATTERN = Pattern.compile(
            "(?i)\\b(href|src)\\s*=\\s*([\"'])(/(?!/)[^\"']*)\\2"
    );
    private static final Pattern SCHEME_RELATIVE_ATTR_PATTERN = Pattern.compile(
            "(?i)\\b(href|src)\\s*=\\s*([\"'])(//[^\"']*)\\2"
    );
    private static final Pattern HTML_NUMERIC_ENTITY_PATTERN = Pattern.compile(
            "&#(?:x([0-9a-fA-F]+)|([0-9]+));?"
    );
    private static final Pattern HTML_AMP_ENTITY_PATTERN = Pattern.compile("(?i)&amp;");
    private static final Pattern HTML_COLON_ENTITY_PATTERN = Pattern.compile("(?i)&colon;");
    private static final Pattern HTML_TAB_ENTITY_PATTERN = Pattern.compile("(?i)&tab;");
    private static final Pattern HTML_NEWLINE_ENTITY_PATTERN = Pattern.compile("(?i)&newline;");

    private M3eScreenKit() {
    }

    // -------------------------------------------------------------------------
    // URL Validation & Safe Dispatch
    // -------------------------------------------------------------------------

    public static boolean isSafeHttpUrl(String url) {
        URI uri = parseValidUri(url);
        if (uri == null) {
            return false;
        }
        String scheme = uri.getScheme();
        if (scheme == null) {
            return false;
        }
        String lower = scheme.toLowerCase(Locale.ROOT);
        if (!"http".equals(lower) && !"https".equals(lower)) {
            return false;
        }
        if (uri.getRawUserInfo() != null) {
            return false;
        }
        String host = uri.getHost();
        return host != null && !host.trim().isEmpty();
    }

    public static boolean isAllowedTdtuPortalUrl(String url) {
        URI uri = parseValidUri(url);
        if (uri == null) {
            return false;
        }
        String scheme = uri.getScheme();
        if (scheme == null || !"https".equals(scheme.toLowerCase(Locale.ROOT))) {
            return false;
        }
        if (uri.getRawUserInfo() != null) {
            return false;
        }
        String host = uri.getHost();
        if (host == null) {
            return false;
        }
        String lowerHost = host.trim().toLowerCase(Locale.ROOT);
        return "tdtu.edu.vn".equals(lowerHost) || lowerHost.endsWith(".tdtu.edu.vn");
    }

    public static boolean openHttpUrl(Context ctx, String url) {
        if (ctx == null || !isSafeHttpUrl(url)) {
            return false;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url.trim()));
            if (!(ctx instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            ctx.startActivity(intent);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static URI parseValidUri(String url) {
        if (url == null) {
            return null;
        }
        String trimmed = url.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c <= 0x20 || c == 0x7F) {
                return null;
            }
        }
        try {
            return new URI(trimmed);
        } catch (Exception ignored) {
            return null;
        }
    }

    // -------------------------------------------------------------------------
    // HTML Sanitization & Relative URL Resolution
    // -------------------------------------------------------------------------

    public static String resolveArticleRelativeUrls(String html) {
        if (html == null || html.trim().isEmpty()) {
            return "";
        }
        String out = SCHEME_RELATIVE_ATTR_PATTERN.matcher(html).replaceAll("$1=$2https:$3$2");
        out = RELATIVE_URL_ATTR_PATTERN.matcher(out).replaceAll("$1=$2" + TDTU_BASE_ORIGIN + "$3$2");
        return out;
    }

    public static String sanitizeArticleHtml(String rawHtml) {
        if (rawHtml == null || rawHtml.trim().isEmpty()) {
            return "";
        }
        String html = HTML_COMMENT_PATTERN.matcher(rawHtml).replaceAll("");

        // Remove dangerous paired blocks (looped until unchanged against nested tag tricks).
        for (int i = 0; i < MAX_PAIRED_TAG_PASSES; i++) {
            String next = PAIRED_DANGEROUS_TAG_PATTERN.matcher(html).replaceAll("");
            if (next.equals(html)) {
                break;
            }
            html = next;
        }

        // Remove any remaining dangerous opening/closing/standalone tags.
        html = UNPAIRED_DANGEROUS_TAG_PATTERN.matcher(html).replaceAll("");

        // Strip inline event handlers (on*=) and srcdoc=.
        html = EVENT_HANDLER_ATTR_PATTERN.matcher(html).replaceAll("");

        // Strip unsafe URI schemes from URL-bearing attributes.
        Matcher urlMatcher = URL_ATTR_PATTERN.matcher(html);
        StringBuffer urlBuf = new StringBuffer(html.length());
        while (urlMatcher.find()) {
            String attr = urlMatcher.group(1);
            String val = urlMatcher.group(2);
            if (val == null) {
                val = urlMatcher.group(3);
            }
            if (val == null) {
                val = urlMatcher.group(4);
            }
            if (isDangerousUrlAttrValue(attr, val)) {
                urlMatcher.appendReplacement(urlBuf, "");
            } else {
                urlMatcher.appendReplacement(urlBuf, Matcher.quoteReplacement(urlMatcher.group(0)));
            }
        }
        urlMatcher.appendTail(urlBuf);
        html = urlBuf.toString();

        // Neutralize position:fixed overlays and dangerous CSS url()/expression() in style attributes.
        Matcher styleMatcher = STYLE_ATTR_PATTERN.matcher(html);
        StringBuffer styleBuf = new StringBuffer(html.length());
        while (styleMatcher.find()) {
            String prefix = styleMatcher.group(1);
            String dq = styleMatcher.group(3);
            String sq = styleMatcher.group(4);
            String uq = styleMatcher.group(5);
            String quote = dq != null ? "\"" : (sq != null ? "'" : "");
            String css = dq != null ? dq : (sq != null ? sq : (uq != null ? uq : ""));
            String decodedCss = decodeHtmlEntities(css);
            String decommented = stripCssComments(decodedCss);
            String cleaned = POSITION_FIXED_PATTERN.matcher(decommented).replaceAll("");
            cleaned = CSS_DANGEROUS_PATTERN.matcher(cleaned).replaceAll("");
            String check = decodeCssEscapes(cleaned);
            int unclosed = check.indexOf("/*");
            if (unclosed >= 0) {
                check = check.substring(0, unclosed);
            }
            check = stripCssComments(check);
            if (POSITION_FIXED_PATTERN.matcher(cleaned).find()
                    || CSS_DANGEROUS_PATTERN.matcher(cleaned).find()
                    || POSITION_FIXED_PATTERN.matcher(check).find()
                    || CSS_DANGEROUS_PATTERN.matcher(check).find()) {
                cleaned = "";
            } else if (!quote.isEmpty() && cleaned.indexOf(quote.charAt(0)) >= 0) {
                cleaned = "";
            } else if (quote.isEmpty()
                    && (cleaned.indexOf(' ') >= 0 || cleaned.indexOf('>') >= 0 || cleaned.indexOf('<') >= 0)) {
                cleaned = "";
            }
            styleMatcher.appendReplacement(
                    styleBuf,
                    Matcher.quoteReplacement(prefix + quote + cleaned + quote)
            );
        }
        styleMatcher.appendTail(styleBuf);
        html = styleBuf.toString();

        // Defense-in-depth fallback if position:fixed remained anywhere outside quoted style attrs.
        html = POSITION_FIXED_PATTERN.matcher(html).replaceAll("");

        return html;
    }

    private static String stripCssComments(String input) {
        String current = input;
        for (int i = 0; i < 4; i++) {
            if (current.indexOf("/*") < 0) {
                break;
            }
            String next = CSS_COMMENT_PATTERN.matcher(current).replaceAll("");
            if (next.equals(current)) {
                break;
            }
            current = next;
        }
        return current;
    }

    private static String decodeCssEscapes(String input) {
        if (input.indexOf('\\') < 0) {
            return input;
        }
        Matcher m = CSS_HEX_ESCAPE_PATTERN.matcher(input);
        StringBuffer sb = new StringBuffer(input.length());
        while (m.find()) {
            try {
                int code = Integer.parseInt(m.group(1), 16);
                if (code > 0 && code <= 0x10FFFF) {
                    m.appendReplacement(sb, Matcher.quoteReplacement(new String(Character.toChars(code))));
                } else {
                    m.appendReplacement(sb, "");
                }
            } catch (Throwable ignored) {
                m.appendReplacement(sb, "");
            }
        }
        m.appendTail(sb);
        return CSS_CHAR_ESCAPE_PATTERN.matcher(sb.toString()).replaceAll("$1");
    }

    private static boolean isDangerousUrlAttrValue(String attr, String rawValue) {
        if (rawValue == null) {
            return false;
        }
        String decoded = decodeHtmlEntities(rawValue);
        if (attr != null) {
            String lowerAttr = attr.toLowerCase(Locale.ROOT);
            if ("srcset".equals(lowerAttr)) {
                String[] candidates = decoded.split(",");
                for (String candidate : candidates) {
                    String trimmed = candidate.trim();
                    if (trimmed.isEmpty()) {
                        continue;
                    }
                    int ws = 0;
                    while (ws < trimmed.length() && trimmed.charAt(ws) > 0x20) {
                        ws++;
                    }
                    if (isDangerousUriValue(trimmed.substring(0, ws))) {
                        return true;
                    }
                }
                return false;
            }
            if ("ping".equals(lowerAttr)) {
                String[] targets = decoded.trim().split("\\s+");
                for (String target : targets) {
                    if (!target.isEmpty() && isDangerousUriValue(target)) {
                        return true;
                    }
                }
                return false;
            }
        }
        return isDangerousUriValue(decoded);
    }

    private static boolean isDangerousUriValue(String rawValue) {
        if (rawValue == null) {
            return false;
        }
        String decoded = decodeHtmlEntities(rawValue);
        StringBuilder compact = new StringBuilder(decoded.length());
        for (int i = 0; i < decoded.length(); i++) {
            char c = decoded.charAt(i);
            if (c > 0x20 && c != 0x7F) {
                compact.append(Character.toLowerCase(c));
            }
        }
        String s = compact.toString();
        if (s.isEmpty() || s.startsWith("#") || s.startsWith("?") || s.startsWith("/")) {
            return false;
        }
        if (s.startsWith("http:")
                || s.startsWith("https:")
                || s.startsWith("mailto:")
                || s.startsWith("tel:")) {
            return false;
        }
        int colonIdx = s.indexOf(':');
        if (colonIdx < 0) {
            return false;
        }
        int endOfFirstSeg = s.length();
        int slashIdx = s.indexOf('/');
        int queryIdx = s.indexOf('?');
        int hashIdx = s.indexOf('#');
        if (slashIdx >= 0 && slashIdx < endOfFirstSeg) {
            endOfFirstSeg = slashIdx;
        }
        if (queryIdx >= 0 && queryIdx < endOfFirstSeg) {
            endOfFirstSeg = queryIdx;
        }
        if (hashIdx >= 0 && hashIdx < endOfFirstSeg) {
            endOfFirstSeg = hashIdx;
        }
        return colonIdx < endOfFirstSeg;
    }

    private static String decodeHtmlEntities(String input) {
        String current = input;
        for (int pass = 0; pass < 4; pass++) {
            if (current.indexOf('&') < 0) {
                break;
            }
            String next = HTML_AMP_ENTITY_PATTERN.matcher(current).replaceAll("&");
            next = decodeNumericEntities(next);
            next = HTML_COLON_ENTITY_PATTERN.matcher(next).replaceAll(":");
            next = HTML_TAB_ENTITY_PATTERN.matcher(next).replaceAll("\t");
            next = HTML_NEWLINE_ENTITY_PATTERN.matcher(next).replaceAll("\n");
            if (next.equals(current)) {
                break;
            }
            current = next;
        }
        return current;
    }

    private static String decodeNumericEntities(String input) {
        if (input.indexOf('&') < 0) {
            return input;
        }
        Matcher m = HTML_NUMERIC_ENTITY_PATTERN.matcher(input);
        StringBuffer sb = new StringBuffer(input.length());
        while (m.find()) {
            try {
                String hex = m.group(1);
                String dec = m.group(2);
                int code = hex != null ? Integer.parseInt(hex, 16) : Integer.parseInt(dec, 10);
                if (code > 0 && code <= 0x10FFFF) {
                    m.appendReplacement(sb, Matcher.quoteReplacement(new String(Character.toChars(code))));
                } else {
                    m.appendReplacement(sb, "");
                }
            } catch (Throwable ignored) {
                m.appendReplacement(sb, "");
            }
        }
        m.appendTail(sb);
        return sb.toString();
    }

    // -------------------------------------------------------------------------
    // Term & App Metadata Helpers
    // -------------------------------------------------------------------------

    public static String localizeTermLabel(String raw) {
        return localizeTermLabel(raw, TdtuM3eStrings.isVietnamese());
    }

    public static String localizeTermLabel(String raw, boolean vi) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        int pipe = trimmed.indexOf('|');
        if (pipe < 0) {
            return trimmed;
        }
        String left = trimmed.substring(0, pipe).trim();
        String right = trimmed.substring(pipe + 1).trim();
        if (vi) {
            return !left.isEmpty() ? left : right;
        }
        return !right.isEmpty() ? right : left;
    }

    public static TdtuM3eModels.TermData pickPreferredTerm(
            List<TdtuM3eModels.TermData> terms,
            String defaultSemesterPref
    ) {
        return TdtuM3eModels.selectActiveTerm(
                terms,
                Collections.<TdtuM3eModels.WeekData>emptyList(),
                TdtuTodayScheduleEngine.todayIsoDateVietnam(),
                defaultSemesterPref
        );
    }

    public static TdtuM3eModels.TermData pickActiveTerm(List<TdtuM3eModels.TermData> terms) {
        return pickPreferredTerm(terms, "auto");
    }

    public static String readAppVersion(Context ctx) {
        if (ctx == null) {
            return FALLBACK_APP_VERSION;
        }
        try {
            PackageInfo info = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0);
            if (info != null && info.versionName != null && !info.versionName.trim().isEmpty()) {
                return info.versionName.trim();
            }
        } catch (Throwable ignored) {
        }
        return FALLBACK_APP_VERSION;
    }

    // -------------------------------------------------------------------------
    // Shared M3E UI Builders
    // -------------------------------------------------------------------------

    public static void applyTopScrim(Context ctx, View topScrim, M3eColorScheme scheme, int topInsetPx) {
        if (topScrim == null || scheme == null) {
            return;
        }
        int solid = scheme.background;
        int clear = M3eColorScheme.withAlpha(scheme.background, 0);
        boolean blurOn = M3eBlur.isEnabled();
        int topAlpha = blurOn ? 210 : 255;
        int midAlpha = blurOn ? 135 : 220;
        GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{
                        M3eColorScheme.withAlpha(solid, topAlpha),
                        M3eColorScheme.withAlpha(solid, midAlpha),
                        clear
                }
        );
        topScrim.setBackground(gd);
        ViewGroup.LayoutParams lp = topScrim.getLayoutParams();
        int targetH = topInsetPx + M3eComponents.dp(ctx, 18);
        if (lp != null && lp.height != targetH) {
            lp.height = targetH;
            topScrim.setLayoutParams(lp);
        }
    }

    public static FrameLayout buildIconButton(
            Context ctx,
            M3eColorScheme scheme,
            M3eIcons.Icon icon,
            String contentDesc,
            View.OnClickListener onClick
    ) {
        FrameLayout fl = new FrameLayout(ctx);
        int sz = M3eComponents.dp(ctx, 48);
        fl.setMinimumWidth(sz);
        fl.setMinimumHeight(sz);
        fl.setClickable(true);
        fl.setFocusable(true);
        if (contentDesc != null && !contentDesc.isEmpty()) {
            fl.setContentDescription(contentDesc);
        }
        fl.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 30)),
                M3eShapes.pill(scheme.surfaceContainerHigh),
                M3eShapes.pill(Color.WHITE)
        ));
        ImageView iv = new ImageView(ctx);
        iv.setImageDrawable(M3eIcons.get(ctx, icon, 20f, scheme.onSurface));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                M3eComponents.dp(ctx, 20), M3eComponents.dp(ctx, 20));
        lp.gravity = Gravity.CENTER;
        fl.addView(iv, lp);
        M3eMotion.attachSpringPress(fl, 0.90f);
        fl.setOnClickListener(onClick);
        return fl;
    }

    public static TextView createPillButton(
            Context ctx,
            String label,
            int bg,
            int fg,
            View.OnClickListener onClick
    ) {
        TextView tv = M3eTypography.text(ctx, label, M3eTypography.Role.LABEL_LARGE, fg);
        tv.setGravity(Gravity.CENTER);
        tv.setMinimumHeight(M3eComponents.dp(ctx, 48));
        tv.setPadding(
                M3eComponents.dp(ctx, 20), M3eComponents.dp(ctx, 10),
                M3eComponents.dp(ctx, 20), M3eComponents.dp(ctx, 10)
        );
        tv.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(fg, 36)),
                M3eShapes.pill(bg),
                M3eShapes.pill(Color.WHITE)
        ));
        tv.setClickable(true);
        tv.setFocusable(true);
        tv.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityEvent(View host, AccessibilityEvent event) {
                super.onInitializeAccessibilityEvent(host, event);
                event.setClassName("android.widget.Button");
            }

            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName("android.widget.Button");
            }
        });
        M3eMotion.attachSpringPress(tv, 0.95f);
        tv.setOnClickListener(onClick);
        return tv;
    }

    public static View buildSmallPill(
            Context ctx,
            M3eIcons.Icon icon,
            String text,
            int fill,
            int fg,
            boolean tabular
    ) {
        LinearLayout p = M3eComponents.hRow(ctx);
        p.setPadding(
                M3eComponents.dp(ctx, 9), M3eComponents.dp(ctx, 4),
                M3eComponents.dp(ctx, 9), M3eComponents.dp(ctx, 4)
        );
        p.setBackground(M3eShapes.pill(fill));
        if (icon != null) {
            ImageView iv = new ImageView(ctx);
            iv.setImageDrawable(M3eIcons.get(ctx, icon, 13f, fg));
            p.addView(iv, M3eComponents.marginLp(
                    M3eComponents.dp(ctx, 13), M3eComponents.dp(ctx, 13),
                    0, 0, M3eComponents.dp(ctx, 4), 0));
        }
        TextView tv = tabular
                ? M3eTypography.tabularText(ctx, text, M3eTypography.Role.LABEL_SMALL, fg)
                : M3eTypography.text(ctx, text, M3eTypography.Role.LABEL_SMALL, fg);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        p.addView(tv);
        return p;
    }

    public static View buildLoadingCard(Context ctx, M3eColorScheme scheme) {
        LinearLayout card = M3eComponents.col(ctx);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = M3eComponents.dp(ctx, 28);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(M3eShapes.roundedRect(ctx, scheme.surfaceContainerLow, 28f));
        M3eComponents.MorphingLoadingView loader = new M3eComponents.MorphingLoadingView(ctx);
        loader.applyScheme(scheme);
        card.addView(loader, new LinearLayout.LayoutParams(
                M3eComponents.dp(ctx, 52), M3eComponents.dp(ctx, 52)));
        card.addView(M3eTypography.text(
                ctx, TdtuM3eStrings.get("loading"), M3eTypography.Role.BODY_MEDIUM, scheme.onSurfaceVariant),
                M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(ctx, 12), 0, 0));
        return card;
    }

    public static View buildEmptyCard(Context ctx, M3eColorScheme scheme, String message) {
        LinearLayout card = M3eComponents.col(ctx);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = M3eComponents.dp(ctx, 28);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(M3eShapes.roundedRect(ctx, scheme.surfaceContainerLow, 28f));
        M3eShapes.ExpressiveShapeView badge = new M3eShapes.ExpressiveShapeView(
                ctx, M3eShapes.ShapeType.ARCH, scheme.secondaryContainer);
        badge.setIcon(M3eIcons.get(ctx, M3eIcons.Icon.EMPTY, 26f, scheme.onSecondaryContainer), 0.48f);
        card.addView(badge, new LinearLayout.LayoutParams(
                M3eComponents.dp(ctx, 64), M3eComponents.dp(ctx, 64)));
        TextView tv = M3eTypography.text(ctx, message, M3eTypography.Role.TITLE_SMALL, scheme.onSurfaceVariant);
        tv.setGravity(Gravity.CENTER);
        card.addView(tv, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 14), 0, 0));
        return card;
    }

    private static boolean matchesErrorKey(String trimmed, String key) {
        return trimmed.equals(TdtuM3eStrings.get(key, true))
                || trimmed.equals(TdtuM3eStrings.get(key, false));
    }

    private static boolean startsWithErrorPrefix(String trimmed, String key, boolean vi) {
        String tpl = TdtuM3eStrings.get(key, vi);
        int pctIdx = tpl.indexOf("%d");
        String prefix = pctIdx >= 0 ? tpl.substring(0, pctIdx) : tpl;
        return !prefix.isEmpty() && trimmed.startsWith(prefix);
    }

    public static String resolveErrorTitle(String errMsg) {
        if (errMsg == null) {
            return TdtuM3eStrings.get("error_title_generic");
        }
        String trimmed = errMsg.trim();
        if (trimmed.isEmpty()) {
            return TdtuM3eStrings.get("error_title_generic");
        }
        if (matchesErrorKey(trimmed, "error_timeout")) {
            return TdtuM3eStrings.get("error_title_timeout");
        }
        if (startsWithErrorPrefix(trimmed, "error_server_down", true)
                || startsWithErrorPrefix(trimmed, "error_server_down", false)
                || trimmed.contains("HTTP 5")
                || matchesErrorKey(trimmed, "error_server_unreachable")
                || matchesErrorKey(trimmed, "error_rate_limited")) {
            return TdtuM3eStrings.get("error_title_server");
        }
        if (matchesErrorKey(trimmed, "error_network")
                || matchesErrorKey(trimmed, "error_captive_portal")
                || matchesErrorKey(trimmed, "error_ssl")) {
            return TdtuM3eStrings.get("error_title_offline");
        }
        return TdtuM3eStrings.get("error_title_generic");
    }

    public static View buildErrorCard(
            Context ctx,
            M3eColorScheme scheme,
            String errMsg,
            View.OnClickListener onRetry
    ) {
        String resolvedMsg = !TextUtils.isEmpty(errMsg) ? errMsg : TdtuM3eStrings.get("error_generic");
        LinearLayout card = M3eComponents.col(ctx);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = M3eComponents.dp(ctx, 24);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(M3eShapes.roundedRect(ctx, scheme.errorContainer, 28f));
        M3eShapes.ExpressiveShapeView badge = new M3eShapes.ExpressiveShapeView(
                ctx, M3eShapes.ShapeType.COOKIE_7, scheme.error);
        badge.setIcon(M3eIcons.get(ctx, M3eIcons.Icon.ERROR, 24f, scheme.onError), 0.48f);
        badge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        card.addView(badge, new LinearLayout.LayoutParams(
                M3eComponents.dp(ctx, 56), M3eComponents.dp(ctx, 56)));
        TextView title = M3eTypography.text(
                ctx, resolveErrorTitle(resolvedMsg), M3eTypography.Role.TITLE_MEDIUM, scheme.onErrorContainer);
        title.setGravity(Gravity.CENTER);
        card.addView(title, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 12), 0, 0));
        TextView tv = M3eTypography.text(
                ctx,
                resolvedMsg,
                M3eTypography.Role.BODY_MEDIUM,
                M3eColorScheme.withAlpha(scheme.onErrorContainer, 220)
        );
        tv.setGravity(Gravity.CENTER);
        card.addView(tv, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 4), 0, 0));
        TextView btn = createPillButton(ctx, TdtuM3eStrings.get("retry"), scheme.error, scheme.onError, onRetry);
        card.addView(btn, M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(ctx, 14), 0, 0));
        return card;
    }

    public static View buildStaleHintBanner(
            Context ctx,
            M3eColorScheme scheme,
            String staleError,
            View.OnClickListener onRetry
    ) {
        String trimmedError = staleError != null ? staleError.trim() : "";
        if (trimmedError.isEmpty()) {
            String hint = TdtuM3eStrings.get("cached_offline_hint");
            if (hint.isEmpty()) {
                return null;
            }
            TextView cacheTv = M3eTypography.text(
                    ctx, hint, M3eTypography.Role.LABEL_SMALL, scheme.onSurfaceVariant);
            cacheTv.setPadding(M3eComponents.dp(ctx, 4), M3eComponents.dp(ctx, 4), M3eComponents.dp(ctx, 4), 0);
            return cacheTv;
        }
        LinearLayout banner = M3eComponents.hRow(ctx);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        int hPad = M3eComponents.dp(ctx, 12);
        int vPad = M3eComponents.dp(ctx, 6);
        banner.setPadding(hPad, vPad, onRetry != null ? M3eComponents.dp(ctx, 6) : hPad, vPad);
        banner.setBackground(M3eShapes.roundedRect(ctx, scheme.surfaceContainerHigh, 16f));

        ImageView icon = new ImageView(ctx);
        icon.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.ERROR, 16f, scheme.error));
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        banner.addView(icon, M3eComponents.marginLp(
                M3eComponents.dp(ctx, 16), M3eComponents.dp(ctx, 16),
                0, 0, M3eComponents.dp(ctx, 8), 0));

        TextView msg = M3eTypography.text(
                ctx,
                TdtuM3eStrings.format("error_cached_fallback_fmt", trimmedError),
                M3eTypography.Role.BODY_SMALL,
                scheme.onSurfaceVariant
        );
        msg.setMaxLines(3);
        msg.setEllipsize(TextUtils.TruncateAt.END);
        banner.addView(msg, new LinearLayout.LayoutParams(0, WRAP, 1f));

        if (onRetry != null) {
            TextView retryBtn = createPillButton(
                    ctx, TdtuM3eStrings.get("retry"),
                    scheme.errorContainer, scheme.onErrorContainer, onRetry);
            M3eTypography.apply(retryBtn, M3eTypography.Role.LABEL_MEDIUM, scheme.onErrorContainer);
            retryBtn.setPadding(
                    M3eComponents.dp(ctx, 12), M3eComponents.dp(ctx, 8),
                    M3eComponents.dp(ctx, 12), M3eComponents.dp(ctx, 8));
            banner.addView(retryBtn, M3eComponents.marginLp(
                    WRAP, WRAP, M3eComponents.dp(ctx, 8), 0, 0, 0));
        }
        return banner;
    }

    public static View buildGuestCard(
            Context ctx,
            M3eColorScheme scheme,
            M3eIcons.Icon icon,
            View.OnClickListener onSignIn
    ) {
        LinearLayout card = M3eComponents.col(ctx);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = M3eComponents.dp(ctx, 26);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(M3eShapes.roundedRect(ctx, scheme.primaryContainer, 28f));
        M3eShapes.ExpressiveShapeView badge = new M3eShapes.ExpressiveShapeView(
                ctx, M3eShapes.ShapeType.COOKIE_7, scheme.primary);
        badge.setIcon(M3eIcons.get(ctx, icon, 26f, scheme.onPrimary), 0.48f);
        card.addView(badge, new LinearLayout.LayoutParams(
                M3eComponents.dp(ctx, 64), M3eComponents.dp(ctx, 64)));
        TextView t = M3eTypography.text(
                ctx, TdtuM3eStrings.get("login_required_title"),
                M3eTypography.Role.TITLE_LARGE, scheme.onPrimaryContainer);
        card.addView(t, M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(ctx, 14), 0, 0));
        TextView s = M3eTypography.text(
                ctx, TdtuM3eStrings.get("login_required_sub"),
                M3eTypography.Role.BODY_MEDIUM, M3eColorScheme.withAlpha(scheme.onPrimaryContainer, 210));
        s.setGravity(Gravity.CENTER);
        card.addView(s, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 6), 0, M3eComponents.dp(ctx, 16)));
        TextView cta = createPillButton(
                ctx, TdtuM3eStrings.get("today_guest_sign_in"), scheme.primary, scheme.onPrimary, onSignIn);
        card.addView(cta, M3eComponents.wrapWrap());
        return card;
    }
}
