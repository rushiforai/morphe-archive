/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketCaptionTemplatesStore.java
// Java / Android API 26+ / Offline Caption Templates & Aesthetic Snippets store

package app.zaxor.extension.locket;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Stores curated bilingual reusable caption templates (Daily Mood, Cafe &amp; Food, Night Chill,
 * Crush/Couple, Aesthetic Kaomoji, Study/Work) plus user-authored custom snippets persisted in
 * {@code locket_patches_prefs} for 1-tap copying into Locket's caption composer.
 */
@SuppressWarnings("unused")
public final class LocketCaptionTemplatesStore {

    public static final String PREF_KEY_CUSTOM_TEMPLATES = "lp_caption_templates_custom";
    public static final int MAX_CUSTOM_TEMPLATES = 24;
    public static final int MAX_TEMPLATE_LENGTH = 160;

    public static final class TemplateItem {
        public final String category;
        public final String text;
        public final boolean custom;

        public TemplateItem(String category, String text, boolean custom) {
            this.category = category == null ? "Custom" : category;
            this.text = text == null ? "" : text.trim();
            this.custom = custom;
        }
    }

    private static final String[][] CURATED_VI = {
            {"Daily", "Hôm nay trời đẹp như em vậy ✨"},
            {"Daily", "Sạc lại năng lượng một chút thôi 🔋🌿"},
            {"Daily", "Một ngày bình yên giữa thành phố ồn ào 🌤️"},
            {"Daily", "Random dump hôm nay 📸✨"},
            {"Cafe & Food", "Cà phê đá ít ngọt, deadline ít lại ☕️🧊"},
            {"Cafe & Food", "Đi ăn thôi đói xỉu rồi 🍜🔥"},
            {"Cafe & Food", "Trà sữa full topping cứu rỗi tâm hồn 🧋💛"},
            {"Cafe & Food", "Góc quen, ly quen, thiếu mỗi người quen ☕️"},
            {"Night", "Đêm khuya rồi ai còn thức điểm danh 🌙🎧"},
            {"Night", "Chạy xe hóng gió đêm Sài Gòn 🌃💨"},
            {"Night", "Chill nhạc muộn cho dễ ngủ nhé ✨🎶"},
            {"Crush", "Gửi tấm này cho đúng một người xem 🫶💛"},
            {"Crush", "Nhớ người ấy quá đi thuiii 💌✨"},
            {"Crush", "Cảm ơn vì đã xuất hiện trong ngày của tớ 🌷"},
            {"Kaomoji", "(づ｡◕‿‿◕｡)づ gửi chút năng lượng tích cực ✨"},
            {"Kaomoji", "✧･ﾟ: *✧･ﾟ:* mood hôm nay *:･ﾟ✧*:･ﾟ✧"},
            {"Kaomoji", "ʕ•́ᴥ•̀ʔっ ngủ ngon nha mọi người 🌙"},
            {"Work", "Cày deadline xuyên màn đêm 💻⚡"},
            {"Work", "Tập trung cao độ — không nhận kèo hôm nay 🎯"},
            {"Work", "Xong việc rồi quẩy nhẹ thôi 🔥✨"},
    };

    private static final String[][] CURATED_EN = {
            {"Daily", "Little moments worth keeping ✨"},
            {"Daily", "Recharging social battery 🔋🌿"},
            {"Daily", "Main character energy today 📸"},
            {"Daily", "Soft skies & good vibes 🌤️"},
            {"Cafe & Food", "Iced coffee first, everything else later ☕️🧊"},
            {"Cafe & Food", "Fueling up — best meal of the week 🍜🔥"},
            {"Cafe & Food", "Boba run cured my entire mood 🧋💛"},
            {"Night", "Late night drives & playlists 🌙🎧"},
            {"Night", "Midnight check-in, who's still awake? 🌃"},
            {"Crush", "Sending this one straight to your home screen 🫶"},
            {"Crush", "Thinking of you right now 💌✨"},
            {"Kaomoji", "(づ｡◕‿‿◕｡)づ sending good vibes ✨"},
            {"Kaomoji", "✧･ﾟ: *✧･ﾟ:* golden hour mood *:･ﾟ✧*:･ﾟ✧"},
            {"Work", "Locked in & shipping things 💻⚡"},
            {"Work", "Off the clock finally 🔥✨"},
    };

    private LocketCaptionTemplatesStore() {
    }

    public static boolean isFeatureActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.CAPTION_TEMPLATES_STUDIO)
                && LocketPatchesSettings.isActive(LocketPatchFeature.CAPTION_TEMPLATES_STUDIO);
    }

    public static List<TemplateItem> getCuratedTemplates(boolean vietnamese) {
        String[][] src = vietnamese ? CURATED_VI : CURATED_EN;
        List<TemplateItem> out = new ArrayList<>(src.length);
        for (String[] pair : src) {
            out.add(new TemplateItem(pair[0], pair[1], false));
        }
        return Collections.unmodifiableList(out);
    }

    public static List<String> getCustomTemplates() {
        String raw = LocketPatchesSettings.getExtraString(PREF_KEY_CUSTOM_TEMPLATES, "");
        return parseCustomTemplates(raw);
    }

    public static boolean addCustomTemplate(Context context, String rawText) {
        String clean = sanitizeTemplate(rawText);
        if (clean.isEmpty()) {
            return false;
        }
        List<String> list = new ArrayList<>(getCustomTemplates());
        list.remove(clean);
        list.add(0, clean);
        while (list.size() > MAX_CUSTOM_TEMPLATES) {
            list.remove(list.size() - 1);
        }
        LocketPatchesSettings.setExtraString(context, PREF_KEY_CUSTOM_TEMPLATES, serializeCustomTemplates(list));
        LocketWaveVEngines.recordCaptionAndMusicHistory(clean, null, null);
        LocketPatchesLogger.info("CaptionTemplates", "Saved custom template (total=" + list.size() + ")");
        return true;
    }

    public static boolean removeCustomTemplate(Context context, String text) {
        List<String> list = new ArrayList<>(getCustomTemplates());
        if (!list.remove(text)) {
            return false;
        }
        LocketPatchesSettings.setExtraString(context, PREF_KEY_CUSTOM_TEMPLATES, serializeCustomTemplates(list));
        return true;
    }

    public static boolean copyToClipboard(Context context, String text) {
        if (context == null || text == null || text.trim().isEmpty()) {
            return false;
        }
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) {
                return false;
            }
            cm.setPrimaryClip(ClipData.newPlainText("Locket Caption", text.trim()));
            LocketWaveVEngines.recordCaptionAndMusicHistory(text.trim(), null, null);
            return true;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("CaptionTemplates", "Clipboard copy failed: " + t.getMessage());
            return false;
        }
    }

    // =========================================================================
    // Pure-JVM serialization helpers (unit-tested without Android runtime)
    // =========================================================================

    public static String sanitizeTemplate(String raw) {
        if (raw == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(Math.min(raw.length(), MAX_TEMPLATE_LENGTH));
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '\u001E' || c == '\r' || c == '\n' || c == '\t') {
                sb.append(' ');
                continue;
            }
            if (Character.isISOControl(c)) {
                continue;
            }
            int type = Character.getType(c);
            if (type == Character.FORMAT && c != '\u200D' && c != '\uFE0F') {
                continue;
            }
            sb.append(c);
        }
        String clean = sb.toString().trim();
        if (clean.length() > MAX_TEMPLATE_LENGTH) {
            clean = clean.substring(0, MAX_TEMPLATE_LENGTH).trim();
        }
        return clean;
    }

    public static List<String> parseCustomTemplates(String encoded) {
        List<String> out = new ArrayList<>();
        if (encoded == null || encoded.trim().isEmpty()) {
            return out;
        }
        String[] parts = encoded.split("\u001E");
        for (String p : parts) {
            String clean = sanitizeTemplate(p);
            if (!clean.isEmpty() && !out.contains(clean)) {
                out.add(clean);
                if (out.size() >= MAX_CUSTOM_TEMPLATES) {
                    break;
                }
            }
        }
        return out;
    }

    public static String serializeCustomTemplates(List<String> items) {
        if (items == null || items.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(256);
        int written = 0;
        for (String s : items) {
            String clean = sanitizeTemplate(s);
            if (clean.isEmpty()) {
                continue;
            }
            if (written > 0) {
                sb.append('\u001E');
            }
            sb.append(clean);
            written++;
            if (written >= MAX_CUSTOM_TEMPLATES) {
                break;
            }
        }
        return sb.toString();
    }
}
