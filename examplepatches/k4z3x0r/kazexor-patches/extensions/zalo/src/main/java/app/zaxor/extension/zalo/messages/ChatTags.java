/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.messages;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.InputFilter;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ReplacementSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.zaxor.aurora.AuroraMotion;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.chat.ConversationMenuRegistry;
import app.zaxor.extension.zalo.navigation.ChatScreenGlass;
import app.zaxor.extension.zalo.navigation.LiquidGlassNav;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.SimpleJson;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Local custom Chat Tags ("Tem chat") engine:
 * - User-created colored tags (up to 16) that work 100% locally on any Zalo account without
 *   depending on server-gated Business/Comm4Work entitlements.
 * - Multi-tag assignment per conversation via the shared conversation long-press menu.
 * - High-contrast rounded colored {@link TagPillSpan} pills rendered at 120Hz on conversation rows.
 * - Live tag filter chips integrated directly into {@link InboxFilter} with unread counts.
 */
public final class ChatTags {
    private static final String TAG = "ChatTags";
    public static final int MENU_ITEM_ID = 0x5A585447; // "ZXTG"
    public static final int MAX_TAGS = 16;
    public static final int MAX_TAGS_PER_CHAT = 4;
    public static final int MAX_TAG_NAME_LENGTH = 24;
    public static final int MAX_ASSIGNED_CHATS = 1000;
    public static final int MAX_ROW_PILLS = 2;

    /** Curated 10-color vibrant tag palette (opaque ARGB). */
    public static final int[] PALETTE = {
        0xFFFF3B5C, // 0: Crimson Red
        0xFF0068FF, // 1: Zalo Electric Blue
        0xFF10B981, // 2: Emerald Green
        0xFFF59E0B, // 3: Amber Gold
        0xFF8B5CF6, // 4: Royal Violet
        0xFF06B6D4, // 5: Bright Cyan
        0xFFEC4899, // 6: Rose Pink
        0xFFF97316, // 7: Sunset Orange
        0xFF6366F1, // 8: Indigo
        0xFF64748B, // 9: Steel Slate
    };

    public static final class Tag {
        public final String id;
        public final String name;
        public final int color;

        public Tag(String id, String name, int color) {
            this.id = id;
            this.name = name;
            this.color = normalizeColor(color);
        }
    }

    private static final Object CACHE_LOCK = new Object();
    private static volatile Boolean cachedEnabled;
    private static volatile Boolean cachedShowRowBadge;
    private static volatile List<Tag> cachedTags;
    private static volatile String cachedAccount;
    private static volatile Map<String, List<String>> cachedAssignments;

    private ChatTags() { }

    public static void invalidateCache() {
        synchronized (CACHE_LOCK) {
            cachedEnabled = null;
            cachedShowRowBadge = null;
            cachedTags = null;
            cachedAccount = null;
            cachedAssignments = null;
        }
    }

    public static boolean isEnabled(Context context) {
        if (context == null || ZaxorPrefs.isMasterPaused(context)) return false;
        Boolean v = cachedEnabled;
        if (v != null) return v;
        boolean loaded = ZaxorPrefs.rawBool(context, ZaxorPrefs.CHAT_TAGS_ENABLED, false);
        cachedEnabled = loaded;
        return loaded;
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) return;
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.CHAT_TAGS_ENABLED, enabled).apply();
        invalidateCache();
        if (!enabled) {
            InboxFilter.clearActiveTagIfSet();
        }
        InboxFilter.refreshAllBars(false);
        MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
    }

    public static boolean isRowBadgeEnabled(Context context) {
        if (context == null || ZaxorPrefs.isMasterPaused(context)) return false;
        Boolean v = cachedShowRowBadge;
        if (v != null) return v;
        boolean loaded = ZaxorPrefs.rawBool(context, ZaxorPrefs.CHAT_TAGS_SHOW_ROW_BADGE, false);
        cachedShowRowBadge = loaded;
        return loaded;
    }

    public static void setRowBadgeEnabled(Context context, boolean enabled) {
        if (context == null) return;
        // Row badges need tags, so turning them on turns tags on too.
        SharedPreferences.Editor editor = ZaxorPrefs.of(context).edit()
            .putBoolean(ZaxorPrefs.CHAT_TAGS_SHOW_ROW_BADGE, enabled);
        if (enabled) editor.putBoolean(ZaxorPrefs.CHAT_TAGS_ENABLED, true);
        editor.apply();
        invalidateCache();
        MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
    }

    // ==================== pure data / serialization ====================

    /** Built-in starter tags used until the user customizes or resets their tag list. */
    public static List<Tag> defaultTags(boolean vietnamese) {
        List<Tag> list = new ArrayList<>(4);
        list.add(new Tag("vip", vietnamese ? "Quan tr\u1ecdng" : "Important", PALETTE[0]));
        list.add(new Tag("work", vietnamese ? "C\u00f4ng vi\u1ec7c" : "Work", PALETTE[1]));
        list.add(new Tag("family", vietnamese ? "Gia \u0111\u00ecnh" : "Family", PALETTE[2]));
        list.add(new Tag("clients", vietnamese ? "Kh\u00e1ch h\u00e0ng" : "Clients", PALETTE[3]));
        return list;
    }

    /** Strips control, Bidi override/isolate, zero-width, and tag chars, clamping cleanly. */
    public static String sanitizeTagName(String raw) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < raw.length()) {
            int cp = raw.codePointAt(i);
            i += Character.charCount(cp);
            if (Character.isISOControl(cp)
                    || cp == 0x061C || cp == 0xFEFF
                    || (cp >= 0x200B && cp <= 0x200F)
                    || cp == 0x2028 || cp == 0x2029
                    || (cp >= 0x202A && cp <= 0x202E)
                    || (cp >= 0x2066 && cp <= 0x2069)
                    || (cp >= 0xE0000 && cp <= 0xE007F)) {
                continue;
            }
            if (sb.length() + Character.charCount(cp) > MAX_TAG_NAME_LENGTH) break;
            sb.appendCodePoint(cp);
        }
        return sb.toString().trim();
    }

    /** Normalizes a tag id into a safe lowercase slug ([a-z0-9_-], max 32 chars). */
    public static String sanitizeTagId(String raw) {
        if (raw == null) return "";
        String lower = raw.trim().toLowerCase(Locale.ROOT);
        StringBuilder sb = new StringBuilder(Math.min(32, lower.length()));
        for (int i = 0; i < lower.length() && sb.length() < 32; i++) {
            char c = lower.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_' || c == '-') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static int normalizeColor(int rawColor) {
        if (rawColor == 0) return PALETTE[1];
        return 0xFF000000 | rawColor;
    }

    /** Returns crisp black or white foreground ink with WCAG contrast over {@code bgArgb}. */
    public static int contrastTextColor(int bgArgb) {
        int r = (bgArgb >> 16) & 0xFF;
        int g = (bgArgb >> 8) & 0xFF;
        int b = bgArgb & 0xFF;
        // Relative luminance approximation (Rec. 709)
        int luma = (2126 * r + 7152 * g + 722 * b) / 10000;
        return luma >= 168 ? 0xFF111827 : 0xFFFFFFFF;
    }

    public static String generateUniqueTagId(String name, List<Tag> existing) {
        Set<String> used = new LinkedHashSet<>();
        if (existing != null) {
            for (Tag t : existing) used.add(t.id);
        }
        StringBuilder slug = new StringBuilder("t_");
        if (name != null) {
            String lower = name.toLowerCase(Locale.ROOT);
            for (int i = 0; i < lower.length() && slug.length() < 16; i++) {
                char c = lower.charAt(i);
                if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) {
                    slug.append(c);
                }
            }
        }
        if (slug.length() <= 2) slug.append("tag");
        String base = slug.toString();
        if (!used.contains(base)) return base;
        for (int n = 2; n < 1000; n++) {
            String candidate = base + "_" + n;
            if (!used.contains(candidate)) return candidate;
        }
        return "t_" + System.currentTimeMillis();
    }

    public static String serializeTags(List<Tag> tags) {
        List<Object> arr = new ArrayList<>();
        if (tags != null) {
            Set<String> seenIds = new LinkedHashSet<>();
            for (Tag tag : tags) {
                if (tag == null || arr.size() >= MAX_TAGS) break;
                String id = sanitizeTagId(tag.id);
                String name = sanitizeTagName(tag.name);
                if (id.isEmpty() || name.isEmpty() || !seenIds.add(id)) continue;
                Map<String, Object> obj = new LinkedHashMap<>();
                obj.put("id", id);
                obj.put("name", name);
                obj.put("color", normalizeColor(tag.color));
                arr.add(obj);
            }
        }
        return SimpleJson.stringify(arr, false);
    }

    @SuppressWarnings("unchecked")
    public static List<Tag> parseTags(String json) {
        List<Tag> out = new ArrayList<>();
        if (json == null || json.trim().isEmpty()) return out;
        try {
            List<Object> arr = SimpleJson.parseArray(json);
            Set<String> seen = new LinkedHashSet<>();
            for (Object elem : arr) {
                if (out.size() >= MAX_TAGS) break;
                if (!(elem instanceof Map)) continue;
                Map<String, Object> obj = (Map<String, Object>) elem;
                Object rawId = obj.get("id");
                Object rawName = obj.get("name");
                Object rawColor = obj.get("color");
                if (!(rawId instanceof String) || !(rawName instanceof String)) continue;
                String id = sanitizeTagId((String) rawId);
                String name = sanitizeTagName((String) rawName);
                if (id.isEmpty() || name.isEmpty() || !seen.add(id)) continue;
                int color = rawColor instanceof Number ? ((Number) rawColor).intValue() : PALETTE[out.size() % PALETTE.length];
                out.add(new Tag(id, name, color));
            }
        } catch (SimpleJson.ParseException | RuntimeException ignored) { }
        return out;
    }

    /** Strict sanitizer used by SettingsBackup when importing {@code CHAT_TAGS_DEFINITIONS_JSON}. */
    public static String sanitizeDefinitionsJson(String rawJson) {
        if (rawJson == null || rawJson.trim().isEmpty()) return "";
        List<Tag> parsed = parseTags(rawJson);
        return parsed.isEmpty() ? "" : serializeTags(parsed);
    }

    public static String serializeAssignments(Map<String, List<String>> map) {
        Map<String, Object> out = new LinkedHashMap<>();
        if (map != null) {
            for (Map.Entry<String, List<String>> e : map.entrySet()) {
                if (out.size() >= MAX_ASSIGNED_CHATS) break;
                String convId = e.getKey();
                List<String> tagIds = e.getValue();
                if (convId == null || convId.isEmpty() || tagIds == null || tagIds.isEmpty()) continue;
                List<String> clean = new ArrayList<>();
                for (String id : tagIds) {
                    String safe = sanitizeTagId(id);
                    if (!safe.isEmpty() && !clean.contains(safe) && clean.size() < MAX_TAGS_PER_CHAT) {
                        clean.add(safe);
                    }
                }
                if (!clean.isEmpty()) out.put(convId, clean);
            }
        }
        return SimpleJson.stringify(out, false);
    }

    @SuppressWarnings("unchecked")
    public static Map<String, List<String>> parseAssignments(String json, Set<String> validTagIds) {
        Map<String, List<String>> out = new LinkedHashMap<>();
        if (json == null || json.trim().isEmpty()) return out;
        try {
            Map<String, Object> parsed = SimpleJson.parseObject(json);
            for (Map.Entry<String, Object> e : parsed.entrySet()) {
                if (out.size() >= MAX_ASSIGNED_CHATS) break;
                String convId = e.getKey();
                if (convId == null || convId.isEmpty() || !(e.getValue() instanceof List)) continue;
                List<Object> rawIds = (List<Object>) e.getValue();
                List<String> clean = new ArrayList<>();
                for (Object rawId : rawIds) {
                    if (!(rawId instanceof String)) continue;
                    String safe = sanitizeTagId((String) rawId);
                    if (safe.isEmpty() || clean.contains(safe)) continue;
                    if (validTagIds != null && !validTagIds.contains(safe)) continue;
                    clean.add(safe);
                    if (clean.size() >= MAX_TAGS_PER_CHAT) break;
                }
                if (!clean.isEmpty()) out.put(convId, clean);
            }
        } catch (SimpleJson.ParseException | RuntimeException ignored) { }
        return out;
    }

    /** Returns localized display name for one of the quick-pick palette colors. */
    public static String colorName(int paletteIndex, boolean vietnamese) {
        int idx = Math.floorMod(paletteIndex, PALETTE.length);
        switch (idx) {
            case 0: return vietnamese ? "\u0110\u1ecf" : "Red";
            case 1: return vietnamese ? "Xanh d\u01b0\u01a1ng" : "Blue";
            case 2: return vietnamese ? "Xanh l\u00e1" : "Green";
            case 3: return vietnamese ? "V\u00e0ng" : "Gold";
            case 4: return vietnamese ? "T\u00edm" : "Violet";
            case 5: return vietnamese ? "Xanh ng\u1ecdc" : "Cyan";
            case 6: return vietnamese ? "H\u1ed3ng" : "Pink";
            case 7: return vietnamese ? "Cam" : "Orange";
            case 8: return vietnamese ? "Ch\u00e0m" : "Indigo";
            default: return vietnamese ? "X\u00e1m" : "Slate";
        }
    }

    /** Picks the first unused vibrant color from the primary 8-color palette for a new quick tab. */
    public static int nextUnusedColor(List<Tag> existing) {
        int pool = Math.min(8, PALETTE.length);
        Set<Integer> used = new LinkedHashSet<>();
        if (existing != null) {
            for (Tag t : existing) {
                if (t != null) used.add(normalizeColor(t.color));
            }
        }
        // Order: Blue, Green, Orange, Violet, Pink, Cyan, Gold, Red (visually distinct on dark/light glass)
        int[] order = { 1, 2, 7, 4, 6, 5, 3, 0 };
        for (int idx : order) {
            if (idx < pool && !used.contains(PALETTE[idx])) {
                return PALETTE[idx];
            }
        }
        int fallback = existing == null ? 0 : existing.size();
        return PALETTE[order[fallback % order.length]];
    }

    /** Generates the next unique quick-tab label ("Tùy chọn", "Tùy chọn 2", ...). */
    public static String nextQuickTabName(List<Tag> existing, boolean vietnamese) {
        String base = vietnamese ? "T\u00f9y ch\u1ecdn" : "Custom";
        Set<String> names = new LinkedHashSet<>();
        if (existing != null) {
            for (Tag t : existing) {
                if (t != null && t.name != null) {
                    names.add(t.name.trim().toLowerCase(Locale.ROOT));
                }
            }
        }
        if (!names.contains(base.toLowerCase(Locale.ROOT))) return base;
        for (int n = 2; n < 100; n++) {
            String candidate = base + " " + n;
            if (!names.contains(candidate.toLowerCase(Locale.ROOT))) return candidate;
        }
        return base;
    }

    /** Pure bounds-safe reorder helper returning a new tag list with {@code fromIndex} moved to {@code toIndex}. */
    public static List<Tag> reorderTags(List<Tag> tags, int fromIndex, int toIndex) {
        if (tags == null) return Collections.emptyList();
        List<Tag> copy = new ArrayList<>(tags);
        if (fromIndex < 0 || fromIndex >= copy.size()
                || toIndex < 0 || toIndex >= copy.size()
                || fromIndex == toIndex) {
            return copy;
        }
        Tag moved = copy.remove(fromIndex);
        copy.add(toIndex, moved);
        return copy;
    }

    /** Pure batch-removal helper returning a new list without any tag whose id is in {@code idsToRemove}. */
    public static List<Tag> removeTagsByIds(List<Tag> tags, Set<String> idsToRemove) {
        if (tags == null) return Collections.emptyList();
        if (idsToRemove == null || idsToRemove.isEmpty()) return new ArrayList<>(tags);
        List<Tag> out = new ArrayList<>(tags.size());
        for (Tag tag : tags) {
            if (tag != null && !idsToRemove.contains(tag.id)) {
                out.add(tag);
            }
        }
        return out;
    }

    /** Blends {@code 75% surface + 25% accent} for soft tinted editor row cards (pure bit-ops for JVM tests). */
    public static int blendRowCardColor(int surfaceColor, int accentColor) {
        int sr = (surfaceColor >> 16) & 0xFF;
        int sg = (surfaceColor >> 8) & 0xFF;
        int sb = surfaceColor & 0xFF;
        int ar = (accentColor >> 16) & 0xFF;
        int ag = (accentColor >> 8) & 0xFF;
        int ab = accentColor & 0xFF;
        int r = (sr * 3 + ar) / 4;
        int g = (sg * 3 + ag) / 4;
        int b = (sb * 3 + ab) / 4;
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    /** Plain-text prefix format used as graceful fallback when a TextModule strips spans. */
    public static String formatRowBadgePrefix(List<Tag> tags) {
        if (tags == null || tags.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        int shown = Math.min(MAX_ROW_PILLS, tags.size());
        for (int i = 0; i < shown; i++) {
            sb.append('[').append(tags.get(i).name).append("] ");
        }
        if (tags.size() > shown) {
            sb.append('+').append(tags.size() - shown).append(' ');
        }
        return sb.toString();
    }

    // ==================== storage & 120Hz cache ====================

    static volatile Boolean testPatchAppliedOverride = null;
    static volatile String testAccountOverride = null;

    private static String resolveAccount() {
        String override = testAccountOverride;
        if (override != null) return override;
        return ZaloEnv.currentAccount(Patch.INBOX_FILTER_CHIPS);
    }

    private static String acctSuffix() {
        String acct = resolveAccount();
        return (acct == null || acct.isEmpty()) ? "default" : acct;
    }

    public static List<Tag> getTags(Context context) {
        if (context == null) return Collections.emptyList();
        synchronized (CACHE_LOCK) {
            if (cachedTags != null) return cachedTags;
            SharedPreferences prefs = ZaxorPrefs.of(context);
            String raw = prefs.getString(ZaxorPrefs.CHAT_TAGS_DEFINITIONS_JSON, "");
            List<Tag> loaded;
            if (raw != null && !raw.trim().isEmpty()) {
                loaded = parseTags(raw);
            } else {
                boolean vi = ZaloEnv.isVietnamese(Patch.INBOX_FILTER_CHIPS, context);
                loaded = defaultTags(vi);
            }
            cachedTags = Collections.unmodifiableList(loaded);
            return cachedTags;
        }
    }

    public static Tag findTagById(Context context, String tagId) {
        if (context == null || tagId == null || tagId.isEmpty()) return null;
        for (Tag tag : getTags(context)) {
            if (tag.id.equals(tagId)) return tag;
        }
        return null;
    }

    public static void saveTags(Context context, List<Tag> tags) {
        if (context == null) return;
        String serialized = serializeTags(tags);
        ZaxorPrefs.of(context).edit().putString(ZaxorPrefs.CHAT_TAGS_DEFINITIONS_JSON, serialized).apply();
        // Prune orphan assignments for removed tags.
        Set<String> validIds = new LinkedHashSet<>();
        for (Tag t : parseTags(serialized)) validIds.add(t.id);
        pruneOrphanAssignments(context, validIds);
        invalidateCache();
        InboxFilter.validateActiveTag(context);
        InboxFilter.refreshAllBars(false);
        MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
    }

    public static void resetDefaultTags(Context context) {
        if (context == null) return;
        ZaxorPrefs.of(context).edit().remove(ZaxorPrefs.CHAT_TAGS_DEFINITIONS_JSON).apply();
        invalidateCache();
        InboxFilter.validateActiveTag(context);
        InboxFilter.refreshAllBars(false);
        MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
    }

    /** Creates and immediately persists a new quick tab directly from the floating tab dock's '+' button. */
    public static Tag createQuickTag(Context context, boolean vietnamese) {
        if (context == null) return null;
        List<Tag> current = new ArrayList<>(getTags(context));
        if (current.size() >= MAX_TAGS) return null;
        String name = nextQuickTabName(current, vietnamese);
        int color = nextUnusedColor(current);
        String id = generateUniqueTagId(name, current);
        Tag created = new Tag(id, name, color);
        current.add(created);
        saveTags(context, current);
        return created;
    }

    /** Persists a drag-reorder swap of custom tabs. */
    public static boolean moveTag(Context context, int fromIndex, int toIndex) {
        if (context == null || fromIndex == toIndex) return false;
        List<Tag> current = getTags(context);
        if (fromIndex < 0 || fromIndex >= current.size() || toIndex < 0 || toIndex >= current.size()) {
            return false;
        }
        saveTags(context, reorderTags(current, fromIndex, toIndex));
        return true;
    }

    /** Renames a single custom tab by id and refreshes all bars live. */
    public static boolean renameTag(Context context, String tagId, String rawName) {
        if (context == null || tagId == null || tagId.isEmpty()) return false;
        String clean = sanitizeTagName(rawName);
        if (clean.isEmpty()) return false;
        List<Tag> current = new ArrayList<>(getTags(context));
        boolean changed = false;
        for (int i = 0; i < current.size(); i++) {
            Tag tag = current.get(i);
            if (tag.id.equals(tagId)) {
                if (clean.equals(tag.name)) return false;
                current.set(i, new Tag(tag.id, clean, tag.color));
                changed = true;
                break;
            }
        }
        if (changed) saveTags(context, current);
        return changed;
    }

    /** Updates a custom tab's color by id and refreshes all bars & conversation rows live. */
    public static boolean recolorTag(Context context, String tagId, int newColor) {
        if (context == null || tagId == null || tagId.isEmpty()) return false;
        int normalized = normalizeColor(newColor);
        List<Tag> current = new ArrayList<>(getTags(context));
        boolean changed = false;
        for (int i = 0; i < current.size(); i++) {
            Tag tag = current.get(i);
            if (tag.id.equals(tagId)) {
                if (tag.color == normalized) return false;
                current.set(i, new Tag(tag.id, tag.name, normalized));
                changed = true;
                break;
            }
        }
        if (changed) saveTags(context, current);
        return changed;
    }

    /** Batch-deletes custom tabs by id, pruning orphan conversation assignments. */
    public static void deleteTags(Context context, Set<String> tagIds) {
        if (context == null || tagIds == null || tagIds.isEmpty()) return;
        List<Tag> updated = removeTagsByIds(getTags(context), tagIds);
        saveTags(context, updated);
    }

    private static void ensureAssignmentsLoadedLocked(Context context, String suffix) {
        if (suffix.equals(cachedAccount) && cachedAssignments != null) return;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        String raw = prefs.getString(ZaxorPrefs.CHAT_TAGS_ASSIGNMENTS_PREFIX + suffix, "");
        cachedAssignments = parseAssignments(raw, null);
        cachedAccount = suffix;
    }

    private static void pruneOrphanAssignments(Context context, Set<String> validIds) {
        SharedPreferences prefs = ZaxorPrefs.of(context);
        String suffix = acctSuffix();
        String key = ZaxorPrefs.CHAT_TAGS_ASSIGNMENTS_PREFIX + suffix;
        String raw = prefs.getString(key, "");
        if (raw == null || raw.trim().isEmpty()) return;
        Map<String, List<String>> cleaned = parseAssignments(raw, validIds);
        prefs.edit().putString(key, serializeAssignments(cleaned)).apply();
    }

    public static List<String> getAssignedTagIds(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty()) return Collections.emptyList();
        return getAssignedTagIds(context, convId, acctSuffix());
    }

    private static List<String> getAssignedTagIds(Context context, String convId, String suffix) {
        synchronized (CACHE_LOCK) {
            ensureAssignmentsLoadedLocked(context, suffix);
            List<String> ids = cachedAssignments.get(convId);
            return ids == null || ids.isEmpty() ? Collections.emptyList() : Collections.unmodifiableList(ids);
        }
    }

    public static List<Tag> getTagsForConversation(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty() || !isEnabled(context)) {
            return Collections.emptyList();
        }
        return findAssignedTags(context, convId, acctSuffix());
    }

    private static List<Tag> findAssignedTags(Context context, String convId, String account) {
        List<String> assigned = getAssignedTagIds(context, convId, account);
        if (assigned.isEmpty()) return Collections.emptyList();
        List<Tag> all = getTags(context);
        List<Tag> result = new ArrayList<>(assigned.size());
        for (String id : assigned) {
            for (Tag tag : all) {
                if (tag.id.equals(id)) {
                    result.add(tag);
                    break;
                }
            }
        }
        return result;
    }

    public static boolean hasTag(Context context, String convId, String tagId) {
        if (context == null || convId == null || convId.isEmpty() || tagId == null || tagId.isEmpty()) {
            return false;
        }
        List<String> ids = getAssignedTagIds(context, convId);
        return ids.contains(tagId);
    }

    public static void setConversationTags(Context context, String convId, List<String> tagIds) {
        if (context == null || convId == null || convId.isEmpty()) return;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        String suffix = acctSuffix();
        String key = ZaxorPrefs.CHAT_TAGS_ASSIGNMENTS_PREFIX + suffix;
        Map<String, List<String>> map = parseAssignments(prefs.getString(key, ""), null);
        List<String> clean = new ArrayList<>();
        if (tagIds != null) {
            for (String id : tagIds) {
                String safe = sanitizeTagId(id);
                if (!safe.isEmpty() && !clean.contains(safe) && clean.size() < MAX_TAGS_PER_CHAT) {
                    clean.add(safe);
                }
            }
        }
        if (clean.isEmpty()) {
            map.remove(convId);
        } else {
            if (!map.containsKey(convId) && map.size() >= MAX_ASSIGNED_CHATS) {
                String oldest = map.keySet().iterator().next();
                map.remove(oldest);
            }
            map.put(convId, clean);
        }
        prefs.edit().putString(key, serializeAssignments(map)).apply();
        invalidateCache();
        InboxFilter.refreshAllBars(false);
        MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
    }

    // ==================== 120Hz conversation row badge span ====================

    /**
     * Prepends rounded colored {@link TagPillSpan} badges to a conversation preview CharSequence.
     * Prevents double-prepending on repeated binds and degrades cleanly if spans are stripped.
     */
    public static CharSequence decoratePreviewWithTags(Context context, String convId, CharSequence preview, boolean dark) {
        Boolean patchAppliedOverride = testPatchAppliedOverride;
        boolean patchApplied = patchAppliedOverride != null
            ? patchAppliedOverride.booleanValue()
            : ConversationMenuRegistry.isChatTagsPatchApplied();
        if (context == null || convId == null || convId.isEmpty()
                || !patchApplied || !isEnabled(context) || !isRowBadgeEnabled(context)) {
            return preview;
        }
        String account = resolveAccount();
        if (account == null || account.isEmpty()) return preview;
        List<Tag> tags = findAssignedTags(context, convId, account);
        if (tags.isEmpty() || !account.equals(resolveAccount())) return preview;
        if (preview instanceof Spanned) {
            TagPillSpan[] existing = ((Spanned) preview).getSpans(0, preview.length(), TagPillSpan.class);
            if (existing != null && existing.length > 0) return preview;
        }
        float density = context.getResources().getDisplayMetrics().density;
        SpannableStringBuilder sb = new SpannableStringBuilder();
        int shown = Math.min(MAX_ROW_PILLS, tags.size());
        for (int i = 0; i < shown; i++) {
            Tag tag = tags.get(i);
            int start = sb.length();
            String token = "[" + tag.name + "]";
            sb.append(token);
            sb.setSpan(new TagPillSpan(tag.name, tag.color, density),
                start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            sb.append(' ');
        }
        if (tags.size() > shown) {
            int overflow = tags.size() - shown;
            int start = sb.length();
            String more = "+" + overflow;
            sb.append(more);
            sb.setSpan(new TagPillSpan(more, dark ? 0xFF475569 : 0xFF64748B, density),
                start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            sb.append(' ');
        }
        if (preview != null && preview.length() > 0) {
            sb.append(preview);
        }
        return sb;
    }

    /** Compact high-contrast rounded pill badge rendered inline via ReplacementSpan (zero extra Views). */
    public static final class TagPillSpan extends ReplacementSpan {
        private final String label;
        private final int bgColor;
        private final int textColor;
        private final float padH;
        private final float padV;
        private final float radius;
        private final float textScale;
        private final RectF rect = new RectF();

        public TagPillSpan(String label, int bgColor, float density) {
            this.label = label == null ? "" : label;
            this.bgColor = normalizeColor(bgColor);
            this.textColor = contrastTextColor(this.bgColor);
            this.padH = 5.5f * density;
            this.padV = 1.5f * density;
            this.radius = 4.5f * density;
            this.textScale = 0.80f;
        }

        @Override
        public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) {
            float origSize = paint.getTextSize();
            Typeface origTf = paint.getTypeface();
            paint.setTextSize(origSize * textScale);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            float width = paint.measureText(label) + padH * 2f;
            paint.setTextSize(origSize);
            paint.setTypeface(origTf);
            return Math.round(width);
        }

        @Override
        public void draw(Canvas canvas, CharSequence text, int start, int end, float x,
                int top, int y, int bottom, Paint paint) {
            float origSize = paint.getTextSize();
            int origColor = paint.getColor();
            Paint.Style origStyle = paint.getStyle();
            Typeface origTf = paint.getTypeface();

            paint.setTextSize(origSize * textScale);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            Paint.FontMetrics fm = paint.getFontMetrics();
            float textWidth = paint.measureText(label);
            float pillHeight = (fm.descent - fm.ascent) + padV * 2f;
            float centerY = y + (fm.ascent + fm.descent) * 0.5f;
            float pillTop = centerY - pillHeight * 0.5f;
            float pillBottom = centerY + pillHeight * 0.5f;
            rect.set(x, pillTop, x + textWidth + padH * 2f, pillBottom);

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(bgColor);
            canvas.drawRoundRect(rect, radius, radius, paint);

            paint.setColor(textColor);
            float baseline = centerY - (fm.ascent + fm.descent) * 0.5f;
            canvas.drawText(label, x + padH, baseline, paint);

            paint.setTextSize(origSize);
            paint.setColor(origColor);
            paint.setStyle(origStyle);
            paint.setTypeface(origTf);
        }
    }

    // ==================== conversation long-press menu ====================

    public static void registerMenuContributor() {
        ConversationMenuRegistry.register(new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, String convId, Object conversationRow) {
                try {
                    if (!isEnabled(context)) return;
                    boolean vi = ZaloEnv.isVietnamese(Patch.INBOX_FILTER_CHIPS, context);
                    boolean dark = ZaloUi.isDarkMode(context);
                    List<Tag> assigned = getTagsForConversation(context, convId);
                    String baseTitle = vi ? "G\u1eafn tem chat" : "Assign chat tags";
                    String title = assigned.isEmpty() ? baseTitle : baseTitle + " (" + assigned.size() + ")";
                    Drawable icon = ZaloUi.zdsIcon(context, "grid_view", dark);
                    items.add(ConversationMenuRegistry.createItem(menuView, MENU_ITEM_ID, icon, title));
                } catch (Throwable failure) {
                    ZaxorLog.swallowedOnce(Patch.INBOX_FILTER_CHIPS, TAG, "menu append failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, String convId, Object conversationRow) {
                if (itemId != MENU_ITEM_ID) return false;
                if (context != null && convId != null && !convId.isEmpty()) {
                    showAssignDialog(context, convId);
                }
                return true;
            }
        });
    }

    // ==================== Glass UI dialogs ====================

    private static java.lang.ref.WeakReference<Dialog> activeAssignDialogRef = new java.lang.ref.WeakReference<>(null);

    /** Opens a Liquid-Glass multi-select tag picker for a single conversation. */
    public static void showAssignDialog(Context context, String convId) {
        Activity activity = ZaloEnv.activityOf(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Dialog previous = activeAssignDialogRef.get();
        if (previous != null && previous.isShowing()) {
            try {
                previous.dismiss();
            } catch (RuntimeException ignored) { }
        }
        boolean vi = ZaloEnv.isVietnamese(Patch.INBOX_FILTER_CHIPS, activity);
        boolean dark = ZaloUi.isDarkMode(activity);
        List<Tag> tags = getTags(activity);
        Set<String> selected = new LinkedHashSet<>(getAssignedTagIds(activity, convId));

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);
        dialog.setOnDismissListener(d -> {
            if (activeAssignDialogRef.get() == dialog) {
                activeAssignDialogRef.clear();
            }
        });
        activeAssignDialogRef = new java.lang.ref.WeakReference<>(dialog);

        LinearLayout box = buildGlassDialogShell(dialog, activity, dark,
            vi ? "Chuy\u1ec3n sang tab / G\u1eafn tem" : "Move to tab / Chat tags");

        TextView subtitle = ZaloUi.text(activity,
            vi ? "Ch\u1ecdn t\u1ed1i \u0111a " + MAX_TAGS_PER_CHAT + " tem cho h\u1ed9i tho\u1ea1i n\u00e0y"
               : "Pick up to " + MAX_TAGS_PER_CHAT + " tags for this conversation", dark);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitle.setTextColor(ZaloUi.secondaryText(dark));
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.bottomMargin = ZaloUi.px(activity, 10);
        box.addView(subtitle, subLp);

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        List<CheckBox> boxes = new ArrayList<>();
        for (Tag tag : tags) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(ZaloUi.px(activity, 4), ZaloUi.px(activity, 7),
                ZaloUi.px(activity, 4), ZaloUi.px(activity, 7));

            CheckBox cb = new CheckBox(activity);
            cb.setChecked(selected.contains(tag.id));
            cb.setTag(tag.id);
            cb.setOnCheckedChangeListener((btn, checked) -> {
                if (checked) {
                    if (selected.size() >= MAX_TAGS_PER_CHAT) {
                        btn.setChecked(false);
                        Toast.makeText(activity,
                            vi ? "T\u1ed1i \u0111a " + MAX_TAGS_PER_CHAT + " tem m\u1ed7i h\u1ed9i tho\u1ea1i"
                               : "Maximum " + MAX_TAGS_PER_CHAT + " tags per chat",
                            Toast.LENGTH_SHORT).show();
                        return;
                    }
                    selected.add(tag.id);
                } else {
                    selected.remove(tag.id);
                }
            });
            row.addView(cb);
            boxes.add(cb);

            TextView pill = buildTagPillView(activity, tag);
            LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pillLp.setMarginStart(ZaloUi.px(activity, 8));
            row.addView(pill, pillLp);
            row.setOnClickListener(v -> cb.setChecked(!cb.isChecked()));
            list.addView(row);
        }

        if (tags.isEmpty()) {
            TextView empty = ZaloUi.text(activity,
                vi ? "Ch\u01b0a c\u00f3 tem n\u00e0o. B\u1ea5m \"+ T\u1ea1o tem\" b\u00ean d\u01b0\u1edbi."
                   : "No tags yet. Tap \"+ New tag\" below.", dark);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            empty.setTextColor(ZaloUi.secondaryText(dark));
            empty.setPadding(0, ZaloUi.px(activity, 8), 0, ZaloUi.px(activity, 8));
            list.addView(empty);
        }

        int maxListH = ZaloUi.px(activity, 280);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollLp.bottomMargin = ZaloUi.px(activity, 12);
        box.addView(scroll, scrollLp);
        scroll.post(() -> {
            if (scroll.getHeight() > maxListH) {
                ViewGroup.LayoutParams lp = scroll.getLayoutParams();
                lp.height = maxListH;
                scroll.setLayoutParams(lp);
            }
        });

        // Action row: "+ Tạo tem" / "Xóa hết" on left, "Hủy" + "Lưu" on right
        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);

        TextView newBtn = ZaloUi.text(activity, vi ? "+ T\u1ea1o tem" : "+ New tag", dark);
        newBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        newBtn.setTextColor(ZaloUi.accentColor(dark));
        newBtn.setTypeface(Typeface.DEFAULT_BOLD);
        newBtn.setPadding(ZaloUi.px(activity, 4), ZaloUi.px(activity, 8),
            ZaloUi.px(activity, 8), ZaloUi.px(activity, 8));
        newBtn.setOnClickListener(v -> {
            dialog.dismiss();
            showTagEditorDialog(activity, dark, vi, null, () -> showAssignDialog(activity, convId));
        });
        actions.addView(newBtn);

        TextView clearBtn = ZaloUi.text(activity, vi ? "B\u1ecf h\u1ebft" : "Clear", dark);
        clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        clearBtn.setTextColor(ZaloUi.secondaryText(dark));
        clearBtn.setPadding(ZaloUi.px(activity, 6), ZaloUi.px(activity, 8),
            ZaloUi.px(activity, 6), ZaloUi.px(activity, 8));
        clearBtn.setOnClickListener(v -> {
            selected.clear();
            for (CheckBox cb : boxes) cb.setChecked(false);
        });
        actions.addView(clearBtn);

        actions.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));

        TextView cancel = ZaloUi.button(activity, vi ? "H\u1ee7y" : "Cancel", false, dark);
        cancel.setOnClickListener(v -> dialog.dismiss());
        actions.addView(cancel);

        TextView save = ZaloUi.button(activity, vi ? "L\u01b0u" : "Save", true, dark);
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        saveLp.setMarginStart(ZaloUi.px(activity, 8));
        save.setOnClickListener(v -> {
            setConversationTags(activity, convId, new ArrayList<>(selected));
            dialog.dismiss();
            Toast.makeText(activity,
                selected.isEmpty()
                    ? (vi ? "\u0110\u00e3 g\u1ee1 h\u1ebft tem chat" : "Removed chat tags")
                    : (vi ? "\u0110\u00e3 l\u01b0u " + selected.size() + " tem chat"
                          : "Saved " + selected.size() + " chat tag(s)"),
                Toast.LENGTH_SHORT).show();
        });
        actions.addView(save, saveLp);

        box.addView(actions, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        showGlassDialog(dialog, box, activity, dark);
    }

    /** Opens the full inline tab manager (used from Zaxor Settings and long-pressing the tab dock). */
    public static void showManagerDialog(Context context, boolean dark, boolean vi, Runnable onChanged) {
        showInlineTabEditor(context, null, dark, vi, onChanged);
    }

    /**
     * Compact anchored 8-color Liquid Glass swatch popover displayed directly below an active
     * custom tab pill (or an editor row's color pill) for instant 1-tap frosted glass recoloring.
     */
    public static void showColorPopover(View anchor, String tagId, boolean dark, boolean vi, Runnable onChanged) {
        if (anchor == null || tagId == null || tagId.isEmpty()) return;
        Context ctx = anchor.getContext();
        Activity activity = ZaloEnv.activityOf(ctx);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Tag target = findTagById(activity, tagId);
        if (target == null) return;

        int popupWidth = ZaloUi.px(activity, 148);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = ZaloUi.px(activity, 6);
        content.setPadding(pad, pad, pad, pad);

        LiquidGlassNav.GlassConfig cfg = LiquidGlassNav.GlassConfig.fromPrefs(activity);
        boolean softBlur = ChatScreenGlass.isSoftBlurEnabled(activity);
        content.setBackground(ChatScreenGlass.createSurfaceDrawable(activity, dark, softBlur, cfg, 14f, true));
        if (Build.VERSION.SDK_INT >= 21) {
            content.setClipToOutline(true);
            content.setElevation(ZaloUi.px(activity, 12));
        }

        PopupWindow popup = new PopupWindow(
            content, popupWidth, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        if (Build.VERSION.SDK_INT >= 21) {
            popup.setElevation(ZaloUi.px(activity, 12));
        }

        int[] order = { 1, 2, 7, 4, 6, 5, 3, 0 };
        for (int idx : order) {
            final int color = PALETTE[idx];
            boolean selected = normalizeColor(target.color) == color;
            FrameLayout row = new FrameLayout(activity);
            String label = colorName(idx, vi);
            row.setContentDescription(selected ? (label + (vi ? " \u00b7 \u0110ang ch\u1ecdn" : " \u00b7 Selected")) : label);
            if (selected) {
                GradientDrawable selBg = new GradientDrawable();
                selBg.setColor(Color.argb(112, Color.red(color), Color.green(color), Color.blue(color)));
                selBg.setCornerRadius(ZaloUi.px(activity, 8));
                row.setBackground(selBg);
            }
            View bar = new View(activity);
            GradientDrawable barBg = new GradientDrawable();
            barBg.setColor(color);
            barBg.setCornerRadius(ZaloUi.px(activity, 5));
            bar.setBackground(barBg);
            FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(activity, 12), Gravity.CENTER_VERTICAL);
            int marginH = ZaloUi.px(activity, 10);
            blp.setMargins(marginH, 0, marginH, 0);
            row.addView(bar, blp);

            row.setOnClickListener(v -> {
                try { v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); } catch (Throwable ignored) { }
                popup.dismiss();
                recolorTag(activity, tagId, color);
                if (onChanged != null) onChanged.run();
            });
            content.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(activity, 34)));
        }

        try {
            int xOff = (anchor.getWidth() - popupWidth) / 2;
            popup.showAsDropDown(anchor, xOff, ZaloUi.px(activity, 6));
            content.setAlpha(0f);
            content.setScaleX(0.92f);
            content.setScaleY(0.92f);
            content.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(180L)
                .start();
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.INBOX_FILTER_CHIPS, TAG, "showColorPopover failed", failure);
        }
    }

    /**
     * Direct top inline Liquid Glass Tab Editor ("Tuỳ chọn"):
     * - Top inline {@link EditText} for instant renaming (auto-saves on row switch, Done, or dismiss).
     * - Scrollable tinted cards for all custom tabs with {@code ☰} vertical drag-to-reorder handles.
     * - Tap any row to rename it immediately on top; tap its color pill to open the 8-color popover.
     * - Long-press any row to enter multi-select delete mode (with "Chọn tất cả" + delete confirm).
     */
    public static void showInlineTabEditor(Context context, String initialTagId,
            boolean dark, boolean vi, Runnable onChanged) {
        Activity activity = ZaloEnv.activityOf(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable panelBg = new GradientDrawable();
        panelBg.setColor(dark ? 0xFF20242E : Color.WHITE);
        panelBg.setCornerRadius(ZaloUi.px(activity, 16));
        panel.setBackground(panelBg);
        if (Build.VERSION.SDK_INT >= 21) {
            panel.setClipToOutline(true);
        }

        // 1. Blue Accent Header Bar (Title + Contextual Trash / Select-All OR Quick '+' Add)
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackgroundColor(dark ? 0xFF173D75 : 0xFF0068FF);
        header.setPadding(ZaloUi.px(activity, 18), 0, ZaloUi.px(activity, 8), 0);

        TextView headerTitle = ZaloUi.text(activity, vi ? "Tu\u1ef3 ch\u1ecdn" : "Tab options", true);
        headerTitle.setTextColor(Color.WHITE);
        headerTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        headerTitle.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(headerTitle, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView addHeaderBtn = new TextView(activity);
        addHeaderBtn.setText("+");
        addHeaderBtn.setTextColor(Color.WHITE);
        addHeaderBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        addHeaderBtn.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        addHeaderBtn.setGravity(Gravity.CENTER);
        addHeaderBtn.setContentDescription(vi ? "Th\u00eam tab m\u1edbi" : "Add new tab");
        header.addView(addHeaderBtn, new LinearLayout.LayoutParams(
            ZaloUi.px(activity, 44), ViewGroup.LayoutParams.MATCH_PARENT));

        TextView deleteBtn = new TextView(activity);
        deleteBtn.setText(vi ? "X\u00f3a" : "Delete");
        deleteBtn.setTextColor(0xFFFFD6DC);
        deleteBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        deleteBtn.setTypeface(Typeface.DEFAULT_BOLD);
        deleteBtn.setGravity(Gravity.CENTER);
        deleteBtn.setPadding(ZaloUi.px(activity, 10), 0, ZaloUi.px(activity, 10), 0);
        deleteBtn.setVisibility(View.GONE);
        header.addView(deleteBtn, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));

        CheckBox selectAllCb = new CheckBox(activity);
        selectAllCb.setContentDescription(vi ? "Ch\u1ecdn t\u1ea5t c\u1ea3" : "Select all");
        selectAllCb.setVisibility(View.GONE);
        header.addView(selectAllCb, new LinearLayout.LayoutParams(
            ZaloUi.px(activity, 44), ViewGroup.LayoutParams.MATCH_PARENT));

        panel.addView(header, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(activity, 48)));

        // 2. Body container inside ScrollView
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(ZaloUi.px(activity, 16), ZaloUi.px(activity, 14),
            ZaloUi.px(activity, 16), ZaloUi.px(activity, 12));
        body.setFocusableInTouchMode(true);

        // Top direct inline EditText
        EditText nameInput = new EditText(activity);
        nameInput.setSingleLine(true);
        nameInput.setSelectAllOnFocus(true);
        nameInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
        nameInput.setFilters(new InputFilter[] { new InputFilter.LengthFilter(MAX_TAG_NAME_LENGTH) });
        nameInput.setHint(vi ? "T\u00ean tab" : "Tab name");
        nameInput.setTextColor(dark ? 0xFFE8EEFA : 0xFF14243C);
        nameInput.setHintTextColor(dark ? 0xFFAAAEB8 : 0xFF526682);
        nameInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        nameInput.setMinHeight(ZaloUi.px(activity, 48));
        nameInput.setPadding(ZaloUi.px(activity, 12), ZaloUi.px(activity, 8),
            ZaloUi.px(activity, 12), ZaloUi.px(activity, 8));
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setColor(dark ? 0xFF273448 : 0xFFF1F5FA);
        inputBg.setCornerRadius(ZaloUi.px(activity, 10));
        inputBg.setStroke(Math.max(1, ZaloUi.px(activity, 1)), dark ? 0x38FFFFFF : 0x24000000);
        nameInput.setBackground(inputBg);
        body.addView(nameInput, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView helperHint = ZaloUi.text(activity,
            vi ? "Ch\u1ea1m t\u00ean \u0111\u1ec3 s\u1eeda tr\u1ef1c ti\u1ebfp \u00b7 K\u00e9o \u2630 \u0111\u1ec3 s\u1eafp x\u1ebfp \u00b7 Ch\u1ea1m thanh m\u00e0u \u0111\u1ec3 \u0111\u1ed5i m\u00e0u \u00b7 Nh\u1ea5n gi\u1eef \u0111\u1ec3 x\u00f3a"
               : "Tap a tab to rename above \u00b7 Drag \u2630 to reorder \u00b7 Tap color bar to recolor \u00b7 Long-press to delete", dark);
        helperHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        helperHint.setTextColor(ZaloUi.secondaryText(dark));
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintLp.topMargin = ZaloUi.px(activity, 6);
        hintLp.bottomMargin = ZaloUi.px(activity, 8);
        body.addView(helperHint, hintLp);

        LinearLayout rowsContainer = new LinearLayout(activity);
        rowsContainer.setOrientation(LinearLayout.VERTICAL);
        body.addView(rowsContainer, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Built-in tabs inline visibility toggles (1-tap show/hide Ưu tiên, Khác, Chưa đọc, Cá nhân, Nhóm, Người lạ, OA)
        View builtInDivider = new View(activity);
        builtInDivider.setBackgroundColor(dark ? 0x22FFFFFF : 0x18000000);
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, ZaloUi.px(activity, 0.75f)));
        divLp.topMargin = ZaloUi.px(activity, 10);
        divLp.bottomMargin = ZaloUi.px(activity, 8);
        body.addView(builtInDivider, divLp);

        LinearLayout builtInHeader = new LinearLayout(activity);
        builtInHeader.setOrientation(LinearLayout.HORIZONTAL);
        builtInHeader.setGravity(Gravity.CENTER_VERTICAL);
        TextView builtInTitle = ZaloUi.text(activity,
            vi ? "B\u1eadt / t\u1eaft tab m\u1eb7c \u0111\u1ecbnh" : "Built-in tabs on bar", dark);
        builtInTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        builtInTitle.setTypeface(Typeface.DEFAULT_BOLD);
        builtInTitle.setTextColor(ZaloUi.secondaryText(dark));
        builtInHeader.addView(builtInTitle, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView presetMinimal = ZaloUi.text(activity, vi ? "T\u1ed1i gi\u1ea3n" : "Minimal", dark);
        presetMinimal.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        presetMinimal.setTextColor(ZaloUi.accentColor(dark));
        presetMinimal.setTypeface(Typeface.DEFAULT_BOLD);
        presetMinimal.setPadding(ZaloUi.px(activity, 6), ZaloUi.px(activity, 2),
            ZaloUi.px(activity, 6), ZaloUi.px(activity, 2));
        builtInHeader.addView(presetMinimal);

        TextView presetAll = ZaloUi.text(activity, vi ? "Hi\u1ec7n h\u1ebft" : "All", dark);
        presetAll.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        presetAll.setTextColor(ZaloUi.secondaryText(dark));
        presetAll.setPadding(ZaloUi.px(activity, 6), ZaloUi.px(activity, 2),
            ZaloUi.px(activity, 2), ZaloUi.px(activity, 2));
        builtInHeader.addView(presetAll);

        LinearLayout.LayoutParams bhLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bhLp.bottomMargin = ZaloUi.px(activity, 6);
        body.addView(builtInHeader, bhLp);

        LinearLayout builtInGrid = new LinearLayout(activity);
        builtInGrid.setOrientation(LinearLayout.VERTICAL);
        body.addView(builtInGrid, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final Runnable[] rebuildBuiltInRef = new Runnable[1];
        rebuildBuiltInRef[0] = () -> {
            builtInGrid.removeAllViews();
            Set<InboxFilter.Mode> visible = InboxFilter.getEffectiveVisibleModes(activity);
            InboxFilter.Mode[] supportedModes = InboxFilter.supportedModeOptions(false);
            int accent = ZaloUi.accentColor(dark);
            int perRow = 4;
            int total = supportedModes.length;
            for (int start = 0; start < total; start += perRow) {
                LinearLayout chipRow = new LinearLayout(activity);
                chipRow.setOrientation(LinearLayout.HORIZONTAL);
                chipRow.setGravity(Gravity.CENTER_VERTICAL);
                int end = Math.min(total, start + perRow);
                for (int idx = start; idx < end; idx++) {
                    final InboxFilter.Mode mode = supportedModes[idx];
                    final boolean active = visible.contains(mode);
                    TextView pill = new TextView(activity);
                    pill.setText((active ? "\u2713 " : "") + mode.label(vi));
                    pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                    pill.setSingleLine(true);
                    pill.setEllipsize(TextUtils.TruncateAt.END);
                    pill.setGravity(Gravity.CENTER);
                    pill.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                    pill.setTextColor(active
                        ? (dark ? 0xFF8CCBFF : Color.WHITE)
                        : (dark ? 0xFF9AA6B8 : 0xFF5A687A));
                    pill.setPadding(ZaloUi.px(activity, 8), ZaloUi.px(activity, 6),
                        ZaloUi.px(activity, 8), ZaloUi.px(activity, 6));
                    GradientDrawable bg = new GradientDrawable();
                    bg.setCornerRadius(ZaloUi.px(activity, 14));
                    if (active) {
                        bg.setColor(dark ? 0x550755BE : accent);
                        bg.setStroke(Math.max(1, ZaloUi.px(activity, 1)), dark ? 0x998CCBFF : accent);
                    } else {
                        bg.setColor(dark ? 0x1EFFFFFF : 0x12000000);
                        bg.setStroke(Math.max(1, ZaloUi.px(activity, 0.75f)), dark ? 0x26FFFFFF : 0x1C000000);
                    }
                    pill.setBackground(bg);
                    pill.setOnClickListener(v -> {
                        try { v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); } catch (Throwable ignored) { }
                        InboxFilter.setModeVisible(activity, mode, !active);
                        if (onChanged != null) onChanged.run();
                        builtInGrid.post(rebuildBuiltInRef[0]);
                    });
                    LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    if (idx > start) plp.setMarginStart(ZaloUi.px(activity, 5));
                    chipRow.addView(pill, plp);
                }
                LinearLayout.LayoutParams crLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (start > 0) crLp.topMargin = ZaloUi.px(activity, 6);
                builtInGrid.addView(chipRow, crLp);
            }
        };
        presetMinimal.setOnClickListener(v -> {
            InboxFilter.resetVisibleModes(activity);
            if (onChanged != null) onChanged.run();
            rebuildBuiltInRef[0].run();
        });
        presetAll.setOnClickListener(v -> {
            InboxFilter.setVisibleModes(activity, InboxFilter.allToggleableModes());
            if (onChanged != null) onChanged.run();
            rebuildBuiltInRef[0].run();
        });
        rebuildBuiltInRef[0].run();

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(body, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        panel.addView(scroll, scrollLp);

        // 3. Compact Footer (Reset defaults + Done)
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.setPadding(ZaloUi.px(activity, 16), ZaloUi.px(activity, 4),
            ZaloUi.px(activity, 16), ZaloUi.px(activity, 12));

        TextView resetBtn = ZaloUi.text(activity, vi ? "M\u1eb7c \u0111\u1ecbnh" : "Defaults", dark);
        resetBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        resetBtn.setTextColor(ZaloUi.secondaryText(dark));
        resetBtn.setPadding(ZaloUi.px(activity, 4), ZaloUi.px(activity, 8),
            ZaloUi.px(activity, 8), ZaloUi.px(activity, 8));
        footer.addView(resetBtn);

        footer.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));

        TextView doneBtn = ZaloUi.button(activity, vi ? "Xong" : "Done", true, dark);
        footer.addView(doneBtn);

        panel.addView(footer, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Mutable editor state
        final String[] editingId = { initialTagId };
        final Set<String> checkedIds = new LinkedHashSet<>();
        final boolean[] skipDismissSave = { false };

        Runnable commitInlineRename = () -> {
            String id = editingId[0];
            if (id == null || id.isEmpty()) return;
            String typed = nameInput.getText() == null ? "" : nameInput.getText().toString().trim();
            if (!typed.isEmpty() && renameTag(activity, id, typed)) {
                if (onChanged != null) onChanged.run();
            }
        };

        Runnable syncInputField = () -> {
            List<Tag> current = getTags(activity);
            Tag active = null;
            if (editingId[0] != null) {
                for (Tag t : current) {
                    if (t.id.equals(editingId[0])) {
                        active = t;
                        break;
                    }
                }
            }
            if (active != null) {
                nameInput.setEnabled(true);
                nameInput.setAlpha(1f);
                if (!active.name.equals(nameInput.getText().toString())) {
                    nameInput.setText(active.name);
                    nameInput.setSelection(active.name.length());
                }
            } else {
                editingId[0] = null;
                nameInput.setEnabled(false);
                nameInput.setAlpha(0.65f);
                nameInput.setText(InboxFilter.Mode.ALL.label(vi));
            }
        };

        final Runnable[] rebuildRowsRef = new Runnable[1];
        rebuildRowsRef[0] = () -> {
            List<Tag> current = getTags(activity);
            boolean selecting = !checkedIds.isEmpty();
            // Prune stale checked ids
            Set<String> validSet = new LinkedHashSet<>();
            for (Tag t : current) validSet.add(t.id);
            checkedIds.retainAll(validSet);
            selecting = !checkedIds.isEmpty();

            selectAllCb.setVisibility(selecting ? View.VISIBLE : View.GONE);
            selectAllCb.setChecked(selecting && checkedIds.size() == current.size());
            deleteBtn.setVisibility(selecting ? View.VISIBLE : View.GONE);
            addHeaderBtn.setVisibility(!selecting && current.size() < MAX_TAGS ? View.VISIBLE : View.GONE);

            rowsContainer.removeAllViews();
            int baseSurface = dark ? 0xFF20242E : Color.WHITE;
            int rowH = ZaloUi.px(activity, 48);
            int rowRadius = ZaloUi.px(activity, 12);
            int rowGap = ZaloUi.px(activity, 5);

            if (current.isEmpty()) {
                TextView empty = ZaloUi.text(activity,
                    vi ? "Ch\u01b0a c\u00f3 tab t\u00f9y ch\u1ec9nh. B\u1ea5m + \u1edf g\u00f3c tr\u00ean \u0111\u1ec3 t\u1ea1o."
                       : "No custom tabs yet. Tap + above to create one.", dark);
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                empty.setTextColor(ZaloUi.secondaryText(dark));
                empty.setPadding(0, ZaloUi.px(activity, 10), 0, ZaloUi.px(activity, 10));
                rowsContainer.addView(empty);
                syncInputField.run();
                return;
            }

            for (int index = 0; index < current.size(); index++) {
                final int rowIndex = index;
                final Tag tag = current.get(index);
                boolean isEditingRow = tag.id.equals(editingId[0]);
                boolean isChecked = checkedIds.contains(tag.id);

                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                GradientDrawable rowBg = new GradientDrawable();
                rowBg.setColor(blendRowCardColor(baseSurface, tag.color));
                rowBg.setCornerRadius(rowRadius);
                if (isChecked || isEditingRow) {
                    rowBg.setStroke(Math.max(1, ZaloUi.px(activity, 1.5f)), tag.color);
                }
                row.setBackground(rowBg);

                // Left '☰' drag handle for touch reordering
                TextView handle = new TextView(activity);
                handle.setText("\u2630");
                handle.setTextColor(dark ? 0xFFDCE4F2 : 0xFF354557);
                handle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
                handle.setGravity(Gravity.CENTER);
                handle.setContentDescription((vi ? "K\u00e9o \u0111\u1ec3 s\u1eafp x\u1ebfp " : "Drag to reorder ") + tag.name);
                row.addView(handle, new LinearLayout.LayoutParams(
                    ZaloUi.px(activity, 46), ViewGroup.LayoutParams.MATCH_PARENT));

                // Center tab name (tap to edit inline above, long-press to multi-select delete)
                TextView label = new TextView(activity);
                label.setText(tag.name);
                label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                label.setTypeface(isEditingRow ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                label.setTextColor(dark ? 0xFFF2F6FC : 0xFF1F2B3D);
                label.setSingleLine(true);
                label.setEllipsize(TextUtils.TruncateAt.END);
                label.setGravity(Gravity.CENTER_VERTICAL);
                label.setPadding(ZaloUi.px(activity, 4), 0, ZaloUi.px(activity, 8), 0);
                row.addView(label, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

                if (selecting) {
                    CheckBox rowCb = new CheckBox(activity);
                    rowCb.setChecked(isChecked);
                    rowCb.setContentDescription((vi ? "Ch\u1ecdn " : "Select ") + tag.name);
                    rowCb.setOnClickListener(v -> {
                        if (rowCb.isChecked()) checkedIds.add(tag.id);
                        else checkedIds.remove(tag.id);
                        rowsContainer.post(rebuildRowsRef[0]);
                    });
                    row.addView(rowCb, new LinearLayout.LayoutParams(
                        ZaloUi.px(activity, 46), ViewGroup.LayoutParams.MATCH_PARENT));
                    label.setOnClickListener(v -> {
                        if (checkedIds.contains(tag.id)) checkedIds.remove(tag.id);
                        else checkedIds.add(tag.id);
                        rowsContainer.post(rebuildRowsRef[0]);
                    });
                } else {
                    // Right quick color swatch pill -> opens anchored 8-color popover!
                    FrameLayout swatchHost = new FrameLayout(activity);
                    swatchHost.setContentDescription(vi ? "\u0110\u1ed5i m\u00e0u tab " + tag.name : "Recolor " + tag.name);
                    View swatch = new View(activity);
                    GradientDrawable swatchBg = new GradientDrawable();
                    swatchBg.setColor(tag.color);
                    swatchBg.setCornerRadius(ZaloUi.px(activity, 6));
                    swatchBg.setStroke(Math.max(1, ZaloUi.px(activity, 1)), dark ? 0x66FFFFFF : 0x33000000);
                    swatch.setBackground(swatchBg);
                    swatchHost.addView(swatch, new FrameLayout.LayoutParams(
                        ZaloUi.px(activity, 28), ZaloUi.px(activity, 14), Gravity.CENTER));
                    swatchHost.setOnClickListener(v -> {
                        commitInlineRename.run();
                        showColorPopover(v, tag.id, dark, vi, () -> {
                            if (onChanged != null) onChanged.run();
                            rebuildRowsRef[0].run();
                        });
                    });
                    row.addView(swatchHost, new LinearLayout.LayoutParams(
                        ZaloUi.px(activity, 48), ViewGroup.LayoutParams.MATCH_PARENT));

                    label.setOnClickListener(v -> {
                        commitInlineRename.run();
                        editingId[0] = tag.id;
                        syncInputField.run();
                        nameInput.requestFocus();
                        nameInput.selectAll();
                        rebuildRowsRef[0].run();
                    });
                    label.setOnLongClickListener(v -> {
                        try { v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS); } catch (Throwable ignored) { }
                        commitInlineRename.run();
                        checkedIds.add(tag.id);
                        rowsContainer.post(rebuildRowsRef[0]);
                        return true;
                    });
                }

                // Touch-drag reorder on '☰' handle
                attachDragReorderHandle(handle, row, rowsContainer, scroll, rowIndex, current.size(),
                    (from, to) -> {
                        commitInlineRename.run();
                        if (moveTag(activity, from, to)) {
                            if (onChanged != null) onChanged.run();
                        }
                        rowsContainer.post(rebuildRowsRef[0]);
                    });

                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, rowH);
                rlp.bottomMargin = rowGap;
                rowsContainer.addView(row, rlp);
            }

            syncInputField.run();
        };

        addHeaderBtn.setOnClickListener(v -> {
            commitInlineRename.run();
            Tag created = createQuickTag(activity, vi);
            if (created != null) {
                editingId[0] = created.id;
                if (onChanged != null) onChanged.run();
                rebuildRowsRef[0].run();
                nameInput.requestFocus();
                nameInput.selectAll();
            }
        });

        selectAllCb.setOnClickListener(v -> {
            List<Tag> current = getTags(activity);
            if (checkedIds.size() == current.size()) {
                checkedIds.clear();
            } else {
                for (Tag t : current) checkedIds.add(t.id);
            }
            rebuildRowsRef[0].run();
        });

        deleteBtn.setOnClickListener(v -> {
            if (checkedIds.isEmpty()) return;
            new AlertDialog.Builder(activity, ZaloUi.dialogTheme(dark))
                .setTitle(vi ? "X\u00f3a c\u00e1c tab \u0111\u00e3 ch\u1ecdn?" : "Delete selected tabs?")
                .setMessage(vi ? "H\u1ed9i tho\u1ea1i v\u1eabn hi\u1ec7n trong T\u1ea5t c\u1ea3."
                               : "Conversations will still appear in All.")
                .setNegativeButton(vi ? "H\u1ee7y" : "Cancel", null)
                .setPositiveButton(vi ? "X\u00f3a" : "Delete", (d, which) -> {
                    Set<String> toRemove = new LinkedHashSet<>(checkedIds);
                    if (editingId[0] != null && toRemove.contains(editingId[0])) {
                        editingId[0] = null;
                    }
                    checkedIds.clear();
                    deleteTags(activity, toRemove);
                    if (onChanged != null) onChanged.run();
                    rebuildRowsRef[0].run();
                })
                .show();
        });

        resetBtn.setOnClickListener(v -> {
            checkedIds.clear();
            editingId[0] = null;
            resetDefaultTags(activity);
            if (onChanged != null) onChanged.run();
            rebuildRowsRef[0].run();
        });

        nameInput.setOnEditorActionListener((tv, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                commitInlineRename.run();
                rebuildRowsRef[0].run();
                return true;
            }
            return false;
        });

        doneBtn.setOnClickListener(v -> {
            commitInlineRename.run();
            skipDismissSave[0] = true;
            dialog.dismiss();
        });

        dialog.setOnDismissListener(d -> {
            if (!skipDismissSave[0]) {
                commitInlineRename.run();
            }
        });

        rebuildRowsRef[0].run();

        dialog.setContentView(panel);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
            WindowManager.LayoutParams wlp = window.getAttributes();
            if (wlp != null) {
                wlp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
                wlp.y = ZaloUi.px(activity, 64);
                window.setAttributes(wlp);
            }
        }
        ChatScreenGlass.applyDialogGlass(dialog, panel, activity, dark);
        dialog.show();
        if (window != null) {
            int maxW = Math.min(
                activity.getResources().getDisplayMetrics().widthPixels - ZaloUi.px(activity, 28),
                ZaloUi.px(activity, 390));
            window.setLayout(maxW, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        int maxScrollH = Math.round(activity.getResources().getDisplayMetrics().heightPixels * 0.54f);
        scroll.post(() -> {
            if (scroll.getHeight() > maxScrollH) {
                ViewGroup.LayoutParams lp = scroll.getLayoutParams();
                lp.height = maxScrollH;
                scroll.setLayoutParams(lp);
            }
        });
        animateDialogSpring(panel);
        if (initialTagId != null && !initialTagId.isEmpty() && nameInput.isEnabled()) {
            nameInput.post(() -> {
                nameInput.requestFocus();
                nameInput.selectAll();
            });
        } else {
            body.requestFocus();
        }
    }

    private interface ReorderCallback {
        void onReordered(int fromIndex, int toIndex);
    }

    private static void attachDragReorderHandle(
            View handle,
            View row,
            LinearLayout list,
            ScrollView scroll,
            int initialIndex,
            int totalCount,
            ReorderCallback onReordered
    ) {
        if (totalCount <= 1) return;
        handle.setOnTouchListener(new View.OnTouchListener() {
            private float downRawY;
            private int targetIndex = initialIndex;
            private boolean dragging;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int step = Math.max(1, row.getHeight() + ZaloUi.px(row.getContext(), 5));
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downRawY = event.getRawY();
                        targetIndex = initialIndex;
                        dragging = true;
                        scroll.requestDisallowInterceptTouchEvent(true);
                        if (Build.VERSION.SDK_INT >= 21) {
                            row.setTranslationZ(ZaloUi.px(row.getContext(), 6));
                        }
                        row.setScaleX(1.02f);
                        row.setScaleY(1.02f);
                        try { v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); } catch (Throwable ignored) { }
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        if (!dragging) return false;
                        float dy = event.getRawY() - downRawY;
                        row.setTranslationY(dy);
                        int shift = Math.round(dy / (float) step);
                        int clamped = Math.max(0, Math.min(totalCount - 1, initialIndex + shift));
                        if (clamped != targetIndex) {
                            targetIndex = clamped;
                            try { v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); } catch (Throwable ignored) { }
                            for (int i = 0; i < list.getChildCount(); i++) {
                                View sibling = list.getChildAt(i);
                                if (sibling == row) continue;
                                float sibShift = 0f;
                                if (initialIndex < targetIndex && i > initialIndex && i <= targetIndex) {
                                    sibShift = -step;
                                } else if (initialIndex > targetIndex && i >= targetIndex && i < initialIndex) {
                                    sibShift = step;
                                }
                                sibling.animate().translationY(sibShift).setDuration(120L).start();
                            }
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        if (!dragging) return false;
                        dragging = false;
                        scroll.requestDisallowInterceptTouchEvent(false);
                        if (Build.VERSION.SDK_INT >= 21) row.setTranslationZ(0f);
                        row.setScaleX(1f);
                        row.setScaleY(1f);
                        row.setTranslationY(0f);
                        for (int i = 0; i < list.getChildCount(); i++) {
                            list.getChildAt(i).setTranslationY(0f);
                        }
                        if (event.getActionMasked() == MotionEvent.ACTION_UP && targetIndex != initialIndex) {
                            onReordered.onReordered(initialIndex, targetIndex);
                        }
                        return true;
                    default:
                        return false;
                }
            }
        });
    }

    private static void showTagEditorDialog(Activity activity, boolean dark, boolean vi,
            Tag editing, Runnable onSaved) {
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        boolean isEdit = editing != null;
        LinearLayout box = buildGlassDialogShell(dialog, activity, dark,
            isEdit ? (vi ? "S\u1eeda tem chat" : "Edit chat tag")
                   : (vi ? "T\u1ea1o tem chat m\u1edbi" : "New chat tag"));

        EditText input = new EditText(activity);
        input.setSingleLine(true);
        input.setTextColor(ZaloUi.primaryText(activity, dark));
        input.setHintTextColor(ZaloUi.secondaryText(dark));
        input.setHint(vi ? "T\u00ean tem (VD: VIP, C\u00f4ng vi\u1ec7c, \u0110\u01a1n h\u00e0ng...)"
                         : "Tag name (e.g. VIP, Work, Orders...)");
        if (isEdit) {
            input.setText(editing.name);
            input.setSelection(editing.name.length());
        }
        LinearLayout.LayoutParams inLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inLp.bottomMargin = ZaloUi.px(activity, 12);
        box.addView(input, inLp);

        TextView colorTitle = ZaloUi.text(activity, vi ? "M\u00e0u tem" : "Tag color", dark);
        colorTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        colorTitle.setTextColor(ZaloUi.secondaryText(dark));
        LinearLayout.LayoutParams ctLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ctLp.bottomMargin = ZaloUi.px(activity, 8);
        box.addView(colorTitle, ctLp);

        int[] selectedColor = { isEdit ? editing.color : PALETTE[0] };
        HorizontalScrollView swatchScroll = new HorizontalScrollView(activity);
        swatchScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout swatchRow = new LinearLayout(activity);
        swatchRow.setOrientation(LinearLayout.HORIZONTAL);
        View[] swatches = new View[PALETTE.length];
        int swatchSize = ZaloUi.px(activity, 32);
        int ringStroke = ZaloUi.px(activity, 2.5f);

        Runnable refreshSwatches = () -> {
            for (int i = 0; i < PALETTE.length; i++) {
                GradientDrawable dot = new GradientDrawable();
                dot.setShape(GradientDrawable.OVAL);
                dot.setColor(PALETTE[i]);
                if (PALETTE[i] == selectedColor[0]) {
                    dot.setStroke(ringStroke, dark ? Color.WHITE : 0xFF111827);
                }
                swatches[i].setBackground(dot);
            }
        };

        for (int i = 0; i < PALETTE.length; i++) {
            final int color = PALETTE[i];
            View dot = new View(activity);
            dot.setClickable(true);
            dot.setOnClickListener(v -> {
                selectedColor[0] = color;
                refreshSwatches.run();
            });
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(swatchSize, swatchSize);
            if (i > 0) dlp.setMarginStart(ZaloUi.px(activity, 8));
            swatchRow.addView(dot, dlp);
            swatches[i] = dot;
        }
        refreshSwatches.run();
        swatchScroll.addView(swatchRow);
        LinearLayout.LayoutParams ssLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ssLp.bottomMargin = ZaloUi.px(activity, 16);
        box.addView(swatchScroll, ssLp);

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);

        TextView cancel = ZaloUi.button(activity, vi ? "H\u1ee7y" : "Cancel", false, dark);
        cancel.setOnClickListener(v -> dialog.dismiss());
        actions.addView(cancel);

        TextView save = ZaloUi.button(activity, vi ? "L\u01b0u" : "Save", true, dark);
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        saveLp.setMarginStart(ZaloUi.px(activity, 8));
        save.setOnClickListener(v -> {
            String cleanName = sanitizeTagName(input.getText() == null ? "" : input.getText().toString());
            if (cleanName.isEmpty()) {
                Toast.makeText(activity,
                    vi ? "Vui l\u00f2ng nh\u1eadp t\u00ean tem" : "Please enter a tag name",
                    Toast.LENGTH_SHORT).show();
                return;
            }
            List<Tag> current = new ArrayList<>(getTags(activity));
            if (isEdit) {
                for (int i = 0; i < current.size(); i++) {
                    if (current.get(i).id.equals(editing.id)) {
                        current.set(i, new Tag(editing.id, cleanName, selectedColor[0]));
                        break;
                    }
                }
            } else {
                if (current.size() >= MAX_TAGS) {
                    Toast.makeText(activity,
                        vi ? "\u0110\u00e3 \u0111\u1ea1t t\u1ed1i \u0111a " + MAX_TAGS + " tem"
                           : "Maximum " + MAX_TAGS + " tags reached",
                        Toast.LENGTH_SHORT).show();
                    return;
                }
                String id = generateUniqueTagId(cleanName, current);
                current.add(new Tag(id, cleanName, selectedColor[0]));
            }
            saveTags(activity, current);
            dialog.dismiss();
            if (onSaved != null) onSaved.run();
        });
        actions.addView(save, saveLp);
        box.addView(actions, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        showGlassDialog(dialog, box, activity, dark);
    }

    private static TextView buildTagPillView(Context context, Tag tag) {
        TextView tv = new TextView(context);
        tv.setText(tag.name);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setTextColor(contrastTextColor(tag.color));
        tv.setPadding(ZaloUi.px(context, 10), ZaloUi.px(context, 4),
            ZaloUi.px(context, 10), ZaloUi.px(context, 4));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(tag.color);
        bg.setCornerRadius(ZaloUi.px(context, 12));
        tv.setBackground(bg);
        return tv;
    }

    private static LinearLayout buildGlassDialogShell(Dialog dialog, Context context, boolean dark, String titleText) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(ZaloUi.px(context, 18), ZaloUi.px(context, 18),
            ZaloUi.px(context, 18), ZaloUi.px(context, 14));
        GradientDrawable fallback = new GradientDrawable();
        fallback.setColor(ZaloUi.dialogColor(context, dark));
        fallback.setCornerRadius(ZaloUi.px(context, 18));
        box.setBackground(fallback);

        TextView title = ZaloUi.text(context, titleText, dark);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(Typeface.create(title.getTypeface(), Typeface.BOLD));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.bottomMargin = ZaloUi.px(context, 6);
        box.addView(title, tlp);
        return box;
    }

    private static void showGlassDialog(Dialog dialog, View box, Context context, boolean dark) {
        dialog.setContentView(box);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(0x00000000));
        }
        ChatScreenGlass.applyDialogGlass(dialog, box, context, dark);
        dialog.show();
        if (window != null) {
            int width = Math.min(
                context.getResources().getDisplayMetrics().widthPixels - ZaloUi.px(context, 32),
                ZaloUi.px(context, 360));
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        animateDialogSpring(box);
    }

    private static void animateDialogSpring(View view) {
        if (view == null) return;
        if (AuroraMotion.isReducedMotion(view.getContext(), null)) {
            view.setAlpha(1f);
            view.setScaleX(1f);
            view.setScaleY(1f);
            return;
        }
        view.setAlpha(0f);
        view.setScaleX(0.94f);
        view.setScaleY(0.94f);
        view.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(220L)
            .setInterpolator(AuroraMotion.SPRING_EXPRESSIVE)
            .start();
    }
}
