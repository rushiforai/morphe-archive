package me.toidicakhia.extension.tdtu.m3e.screens;

import static me.toidicakhia.extension.tdtu.m3e.data.TdtuText.isBlank;
import android.annotation.TargetApi;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.Html;
import android.text.Spanned;
import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.Locale;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.ApiResult;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels;

/** Safe HTML, URL, colour and string helpers for the skills screens. */
final class M3eSkillsText {
    private final M3eSkillsRenderer self;

    M3eSkillsText(M3eSkillsRenderer self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Safe HTML / URL / Color / String helpers
    // -------------------------------------------------------------------------

    static String sanitizeSkillsHtml(String rawHtml) {
        if (isBlank(rawHtml)) {
            return "";
        }
        String resolved = M3eSkillsRenderer.SKILLS_SCHEME_REL_PATTERN.matcher(rawHtml).replaceAll("$1=$2https:$3$2");
        resolved = M3eSkillsRenderer.SKILLS_REL_ATTR_PATTERN.matcher(resolved)
                .replaceAll("$1=$2" + TdtuSkillsModels.SKILLS_BASE_URL + "$3$2");
        return M3eScreenKit.sanitizeArticleHtml(resolved);
    }

    static String resolveSkillsUrl(String rawUrl) {
        if (isBlank(rawUrl)) {
            return "";
        }
        String u = rawUrl.trim();
        if (u.startsWith("//")) {
            return "https:" + u;
        }
        if (u.startsWith("/")) {
            return TdtuSkillsModels.SKILLS_BASE_URL + u;
        }
        return u;
    }

    static String stripHtmlPreview(String rawHtml) {
        if (isBlank(rawHtml)) {
            return "";
        }
        String text = parseHtmlCompat(sanitizeSkillsHtml(rawHtml)).toString();
        return text.replace('\u00A0', ' ').replaceAll("\\s+", " ").trim();
    }

    static Spanned parseHtmlCompat(String html) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return Api24Html.fromHtml(html);
        }
        return Html.fromHtml(html);
    }

    @TargetApi(Build.VERSION_CODES.N)
    private static final class Api24Html {
        static Spanned fromHtml(String html) {
            return Html.fromHtml(html, Html.FROM_HTML_MODE_COMPACT);
        }
    }

    void applyOpaqueTopScrim(View scrim) {
        if (scrim == null) {
            return;
        }
        int solid = self.scheme.background | 0xFF000000;
        int clear = M3eColorScheme.withAlpha(self.scheme.background, 0);
        GradientDrawable grad = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{solid, solid, M3eColorScheme.withAlpha(self.scheme.background, 220), clear}
        );
        scrim.setBackground(grad);
    }

    void openDocumentUrl(String rawUrl) {
        String resolved = resolveSkillsUrl(rawUrl);
        if (!M3eScreenKit.isSafeHttpUrl(resolved)) {
            return;
        }
        M3eScreenKit.openHttpUrl(self.activity, resolved);
    }

    void openPortal(String title, String url) {
        String resolved = resolveSkillsUrl(url);
        if (!M3eScreenKit.isSafeHttpUrl(resolved)) {
            return;
        }
        if (self.host != null && M3eScreenKit.isAllowedTdtuPortalUrl(resolved)) {
            self.host.openPortalWeb(title, resolved);
        } else {
            M3eScreenKit.openHttpUrl(self.activity, resolved);
        }
    }

    static boolean isRawBooleanOrNullStatus(String status) {
        if (isBlank(status)) {
            return true;
        }
        String s = status.trim().toLowerCase(Locale.ROOT);
        return "false".equals(s) || "true".equals(s) || "null".equals(s);
    }

    static String formatSkillsDate(String raw) {
        return TdtuSkillsModels.formatDisplayDate(raw);
    }

    static String stripLeadingStudentId(String name, String studentId) {
        if (isBlank(name)) {
            return "";
        }
        String s = name.trim();
        if (!isBlank(studentId)) {
            String id = studentId.trim();
            if (s.length() > id.length()
                    && s.substring(0, id.length()).equalsIgnoreCase(id)) {
                int i = id.length();
                while (i < s.length()) {
                    char c = s.charAt(i);
                    if (c == ' ' || c == '\t' || c == '-' || c == '\u2013'
                            || c == '\u2014' || c == ':' || c == '|' || c == '\u00B7') {
                        i++;
                    } else {
                        break;
                    }
                }
                String rest = s.substring(i).trim();
                if (!rest.isEmpty()) {
                    return rest;
                }
            }
        }
        java.util.regex.Matcher m = M3eSkillsRenderer.LEADING_STUDENT_ID_PREFIX.matcher(s);
        if (m.find()) {
            String rest = s.substring(m.end()).trim();
            if (!rest.isEmpty()) {
                return rest;
            }
        }
        return s;
    }

    int classifyStatusTone(String status) {
        if (isRawBooleanOrNullStatus(status)) {
            return 0;
        }
        String s = status.trim().toLowerCase(Locale.ROOT);
        if (s.contains("ch\u01b0a") || s.contains("kh\u00f4ng") || s.contains("v\u1eafng")
                || s.contains("absent") || s.contains("fail") || s.contains("not pass")
                || s.contains("miss") || s.contains("incomplete") || s.contains("r\u1edbt")) {
            return -1;
        }
        if (s.contains("\u0111\u1ea1t") || s.contains("c\u00f3 m\u1eb7t") || s.contains("ho\u00e0n th\u00e0nh")
                || s.contains("pass") || s.contains("present") || s.contains("done")
                || s.contains("complete") || s.equals("ok")) {
            return 1;
        }
        return 0;
    }

    int positiveBg() {
        return self.scheme.isDark ? 0xFF123C2C : 0xFFD0F0DF;
    }

    int positiveFg() {
        return self.scheme.isDark ? 0xFF9DE6C0 : 0xFF0A3D28;
    }

    int warningInk() {
        return self.scheme.isDark ? 0xFFFF8A80 : 0xFFB3261E;
    }

    int cautionBg() {
        return self.scheme.isDark ? 0xFF3A280A : 0xFFFFF0D4;
    }

    int cautionFg() {
        return self.scheme.isDark ? 0xFFFFD699 : 0xFF6B4200;
    }

    int mutedErrorBg() {
        return self.scheme.isDark ? 0xFF2C1619 : 0xFFFDECEE;
    }

    int mutedErrorFg() {
        return self.scheme.isDark ? 0xFFFFB4AB : 0xFF8C1D18;
    }

    int mutedErrorStroke() {
        return self.scheme.isDark ? 0xFF6E2F34 : 0xFFE5B4B0;
    }

    static String computeInitials(String name, String fallbackId) {
        String cleaned = stripLeadingStudentId(name, fallbackId);
        if (!isBlank(cleaned)) {
            String[] parts = cleaned.trim().split("\\s+");
            if (parts.length >= 2) {
                return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1))
                        .toUpperCase(Locale.ROOT);
            }
            if (parts.length == 1 && !parts[0].isEmpty()) {
                return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase(Locale.ROOT);
            }
        }
        if (!isBlank(fallbackId)) {
            String id = fallbackId.trim();
            return id.substring(Math.max(0, id.length() - 2)).toUpperCase(Locale.ROOT);
        }
        return "SV";
    }

    static String formatGroupLabel(String groupId) {
        if (isBlank(groupId)) {
            return "";
        }
        return formatWithFallback("skills_group_fmt", "G" + groupId, groupId);
    }

    static String formatWithFallback(String key, String fallback, Object... args) {
        String formatted = TdtuM3eStrings.format(key, args);
        return !isBlank(formatted) ? formatted : fallback;
    }

    static String errMsg(ApiResult<?> result) {
        if (result != null && !isBlank(result.errorMessage)) {
            return result.errorMessage;
        }
        return TdtuM3eStrings.get("error_generic");
    }

    static String joinNonEmpty(String sep, String... parts) {
        StringBuilder sb = new StringBuilder();
        if (parts != null) {
            for (String p : parts) {
                if (!isBlank(p)) {
                    if (sb.length() > 0) {
                        sb.append(sep);
                    }
                    sb.append(p.trim());
                }
            }
        }
        return sb.toString();
    }

    static String safeStr(String s) {
        return s != null ? s.trim() : "";
    }

    static String safeLower(String s) {
        return s != null ? s.toLowerCase(Locale.ROOT) : "";
    }

    static void applyButtonAccessibility(View view) {
        view.setAccessibilityDelegate(new View.AccessibilityDelegate() {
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
    }
}
