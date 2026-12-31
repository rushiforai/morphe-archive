/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;
import app.zaxor.extension.zalo.ui.ZaloUi;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Customizes Zalo's in-chat system event pills (member joined, approved, left, kicked)
 * with per-group templates, dynamic placeholders, avatars/icons/banners, custom styles,
 * batching for burst joins, delayed display, and an Aurora live preview studio.
 */
public final class CustomSystemMessagePill {
    private static final String TAG = "CustomSystemMsgPill";
    private static final String PREF_CONFIG = "custom_system_pill_config_v1";
    private static final String PREF_KNOWN_GROUPS = "custom_system_pill_groups_v1";
    private static final String DEFAULT_SCOPE = "default";

    private static final int TAG_PILL_HOST = 0x7A580101;
    private static final int TAG_ORIGINAL_TEXT = 0x7A580102;
    private static final int TAG_BOUND_SIG = 0x7A580103;
    private static final int TAG_HOOKED_LIST = 0x7A580104;
    private static final int PILL_VIEW_ID = 0x7A580199;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<String, BatchBucket> BATCH_BUCKETS = new LinkedHashMap<>();
    private static final Set<View> TRACKED_CHATS = Collections.newSetFromMap(new WeakHashMap<>());

    private CustomSystemMessagePill() {}

    /** Compile-time baked presenter field name on ChatView; empty falls back gracefully. */
    public static String bakedPresenterFieldName() {
        return "";
    }

    /** Compile-time baked 0-arg conversation ID getter on ChatView's presenter. */
    public static String bakedConvIdMethodName() {
        return "";
    }

    public enum EventType {
        MEMBER_JOINED("member_joined", "Thành viên tự tham gia", "Member joined"),
        MEMBER_APPROVED("member_approved", "Thành viên được duyệt", "Member approved"),
        MEMBER_LEFT("member_left", "Thành viên rời nhóm", "Member left"),
        MEMBER_KICKED("member_kicked", "Thành viên bị mời ra", "Member kicked");

        public final String key;
        public final String labelVi;
        public final String labelEn;

        EventType(String key, String labelVi, String labelEn) {
            this.key = key;
            this.labelVi = labelVi;
            this.labelEn = labelEn;
        }

        public static EventType fromKey(String key) {
            for (EventType t : values()) {
                if (t.key.equals(key)) return t;
            }
            return MEMBER_JOINED;
        }
    }

    public enum AvatarMode {
        NONE("none", "Không hiện", "None"),
        DEFAULT_AVATAR("default_avatar", "Avatar mặc định", "Default avatar"),
        ICON_EMOJI("emoji", "Icon / Emoji", "Icon / Emoji"),
        BANNER_URI("banner_uri", "Ảnh nền / Sticker URI", "Banner / Sticker URI");

        public final String key;
        public final String labelVi;
        public final String labelEn;

        AvatarMode(String key, String labelVi, String labelEn) {
            this.key = key;
            this.labelVi = labelVi;
            this.labelEn = labelEn;
        }

        public static AvatarMode fromKey(String key) {
            for (AvatarMode m : values()) {
                if (m.key.equals(key)) return m;
            }
            return DEFAULT_AVATAR;
        }
    }

    public static final class ParsedEvent {
        public final EventType type;
        public final String rawText;
        public final String actorName;
        public final String inviterName;
        public final String groupName;
        public final String memberCount;

        public ParsedEvent(
                EventType type,
                String rawText,
                String actorName,
                String inviterName,
                String groupName,
                String memberCount) {
            this.type = type;
            this.rawText = rawText == null ? "" : rawText;
            this.actorName = actorName == null ? "" : actorName.trim();
            this.inviterName = inviterName == null ? "" : inviterName.trim();
            this.groupName = groupName == null ? "" : groupName.trim();
            this.memberCount = memberCount == null ? "" : memberCount.trim();
        }
    }

    public static final class PillConfig {
        public boolean overrideEnabled = false;
        public final Map<String, String> templates = new LinkedHashMap<>();
        public AvatarMode avatarMode = AvatarMode.DEFAULT_AVATAR;
        public String iconText = "✨";
        public String bannerUri = "";
        public int bgColor = 0xFFEAF3FF;
        public int textColor = 0xFF1A2B49;
        public int cornerRadiusDp = 18;
        public int maxWidthDp = 290;
        public boolean batchEnabled = true;
        public int batchWindowMs = 2500;
        public int delayMs = 0;

        public PillConfig copy() {
            PillConfig c = new PillConfig();
            c.overrideEnabled = overrideEnabled;
            c.templates.putAll(templates);
            c.avatarMode = avatarMode;
            c.iconText = iconText;
            c.bannerUri = bannerUri;
            c.bgColor = bgColor;
            c.textColor = textColor;
            c.cornerRadiusDp = cornerRadiusDp;
            c.maxWidthDp = maxWidthDp;
            c.batchEnabled = batchEnabled;
            c.batchWindowMs = batchWindowMs;
            c.delayMs = delayMs;
            return c;
        }

        public JSONObject toJson() throws JSONException {
            JSONObject obj = new JSONObject();
            obj.put("overrideEnabled", overrideEnabled);
            JSONObject t = new JSONObject();
            for (Map.Entry<String, String> e : templates.entrySet()) {
                if (e.getValue() != null) t.put(e.getKey(), e.getValue());
            }
            obj.put("templates", t);
            obj.put("avatarMode", avatarMode.key);
            obj.put("iconText", iconText == null ? "" : iconText);
            obj.put("bannerUri", bannerUri == null ? "" : bannerUri);
            obj.put("bgColor", bgColor);
            obj.put("textColor", textColor);
            obj.put("cornerRadiusDp", cornerRadiusDp);
            obj.put("maxWidthDp", maxWidthDp);
            obj.put("batchEnabled", batchEnabled);
            obj.put("batchWindowMs", batchWindowMs);
            obj.put("delayMs", delayMs);
            return obj;
        }

        public static PillConfig fromJson(JSONObject obj) {
            PillConfig c = new PillConfig();
            if (obj == null) return c;
            c.overrideEnabled = obj.optBoolean("overrideEnabled", false);
            JSONObject t = obj.optJSONObject("templates");
            if (t != null) {
                Iterator<String> keys = t.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    String v = t.optString(k, "");
                    if (!v.isEmpty()) c.templates.put(k, v);
                }
            }
            c.avatarMode = AvatarMode.fromKey(obj.optString("avatarMode", AvatarMode.DEFAULT_AVATAR.key));
            c.iconText = obj.optString("iconText", "✨");
            c.bannerUri = obj.optString("bannerUri", "");
            c.bgColor = obj.optInt("bgColor", 0xFFEAF3FF);
            c.textColor = obj.optInt("textColor", 0xFF1A2B49);
            c.cornerRadiusDp = clamp(obj.optInt("cornerRadiusDp", 18), 0, 36);
            c.maxWidthDp = clamp(obj.optInt("maxWidthDp", 290), 160, 380);
            c.batchEnabled = obj.optBoolean("batchEnabled", true);
            c.batchWindowMs = clamp(obj.optInt("batchWindowMs", 2500), 400, 15000);
            c.delayMs = clamp(obj.optInt("delayMs", 0), 0, 5000);
            return c;
        }
    }

    private static final class BatchBucket {
        final EventType type;
        final List<String> names = new ArrayList<>();
        long updatedAtMs;
        final List<WeakReference<View>> pendingRows = new ArrayList<>();

        BatchBucket(EventType type, long now) {
            this.type = type;
            this.updatedAtMs = now;
        }
    }

    private static final Pattern COUNT_PATTERN = Pattern.compile("(\\d+)\\s*(?:thành viên|members?)", Pattern.CASE_INSENSITIVE);
    private static final Pattern VI_APPROVED = Pattern.compile("^(.+?)\\s+(?:đã duyệt|đã phê duyệt)\\s+(.+?)\\s+vào nhóm.*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern VI_WAS_APPROVED = Pattern.compile("^(.+?)\\s+(?:được duyệt|đã được duyệt)\\s+vào nhóm.*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern EN_APPROVED = Pattern.compile("^(.+?)\\s+approved\\s+(.+?)\\s+to join.*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern VI_KICKED = Pattern.compile("^(.+?)\\s+(?:đã mời|đã xóa|đã xoá)\\s+(.+?)\\s+ra khỏi nhóm.*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern VI_WAS_KICKED = Pattern.compile("^(.+?)\\s+(?:bị mời ra khỏi nhóm|đã bị xóa khỏi nhóm).*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern EN_KICKED = Pattern.compile("^(.+?)\\s+removed\\s+(.+?)\\s+from the group.*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern VI_LEFT = Pattern.compile("^(.+?)\\s+(?:đã rời khỏi nhóm|đã rời nhóm).*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern EN_LEFT = Pattern.compile("^(.+?)\\s+left the group.*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern VI_ADDED = Pattern.compile("^(.+?)\\s+đã thêm\\s+(.+?)\\s+vào nhóm.*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern EN_ADDED = Pattern.compile("^(.+?)\\s+added\\s+(.+?)\\s+to the group.*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern VI_JOINED = Pattern.compile("^(.+?)\\s+(?:đã tham gia nhóm|vừa tham gia nhóm|đã tham gia qua link).*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern EN_JOINED = Pattern.compile("^(.+?)\\s+joined the group.*$", Pattern.CASE_INSENSITIVE);

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.CUSTOM_SYSTEM_MESSAGE_PILL, false);
    }

    /** Parses a Zalo system message string into a structured event with extracted placeholders. */
    public static ParsedEvent parseSystemText(String rawText, String groupName, String memberCountHint) {
        if (rawText == null) return null;
        String text = rawText.trim().replaceAll("\\s+", " ");
        if (text.isEmpty() || text.length() > 260) return null;
        String count = extractMemberCount(text, memberCountHint);

        Matcher m;
        if ((m = VI_APPROVED.matcher(text)).matches() || (m = EN_APPROVED.matcher(text)).matches()) {
            return new ParsedEvent(EventType.MEMBER_APPROVED, text, m.group(2), m.group(1), groupName, count);
        }
        if ((m = VI_WAS_APPROVED.matcher(text)).matches()) {
            return new ParsedEvent(EventType.MEMBER_APPROVED, text, m.group(1), "", groupName, count);
        }
        if ((m = VI_KICKED.matcher(text)).matches() || (m = EN_KICKED.matcher(text)).matches()) {
            return new ParsedEvent(EventType.MEMBER_KICKED, text, m.group(2), m.group(1), groupName, count);
        }
        if ((m = VI_WAS_KICKED.matcher(text)).matches()) {
            return new ParsedEvent(EventType.MEMBER_KICKED, text, m.group(1), "", groupName, count);
        }
        if ((m = VI_LEFT.matcher(text)).matches() || (m = EN_LEFT.matcher(text)).matches()) {
            return new ParsedEvent(EventType.MEMBER_LEFT, text, m.group(1), "", groupName, count);
        }
        if ((m = VI_ADDED.matcher(text)).matches() || (m = EN_ADDED.matcher(text)).matches()) {
            return new ParsedEvent(EventType.MEMBER_JOINED, text, m.group(2), m.group(1), groupName, count);
        }
        if ((m = VI_JOINED.matcher(text)).matches() || (m = EN_JOINED.matcher(text)).matches()) {
            return new ParsedEvent(EventType.MEMBER_JOINED, text, m.group(1), "", groupName, count);
        }
        return null;
    }

    private static String extractMemberCount(String text, String hint) {
        if (hint != null && !hint.trim().isEmpty()) {
            Matcher hm = COUNT_PATTERN.matcher(hint);
            if (hm.find()) return hm.group(1);
            String digits = hint.replaceAll("[^0-9]", "");
            if (!digits.isEmpty()) return digits;
        }
        Matcher tm = COUNT_PATTERN.matcher(text);
        return tm.find() ? tm.group(1) : "";
    }

    /** Formats a batch of names like "A, B và 3 người khác" / "A, B and 3 others". */
    public static String formatBatchNames(List<String> names, boolean vietnamese) {
        if (names == null || names.isEmpty()) return "";
        List<String> clean = new ArrayList<>();
        for (String n : names) {
            if (n != null && !n.trim().isEmpty() && !clean.contains(n.trim())) {
                clean.add(n.trim());
            }
        }
        if (clean.isEmpty()) return "";
        if (clean.size() == 1) return clean.get(0);
        if (clean.size() == 2) {
            return clean.get(0) + (vietnamese ? " và " : " and ") + clean.get(1);
        }
        int others = clean.size() - 2;
        return clean.get(0) + ", " + clean.get(1)
            + (vietnamese ? " và " + others + " người khác" : " and " + others + " others");
    }

    /** Renders a custom template with placeholders; falls back cleanly to {@code event.rawText}. */
    public static String renderTemplate(
            String template,
            ParsedEvent event,
            List<String> batchNames,
            boolean vietnamese) {
        if (event == null) return "";
        if (template == null || template.trim().isEmpty()) {
            if (batchNames != null && batchNames.size() > 1 && event.type == EventType.MEMBER_JOINED) {
                String joined = formatBatchNames(batchNames, vietnamese);
                return joined + (vietnamese ? " vừa tham gia nhóm" : " joined the group");
            }
            return event.rawText;
        }
        String displayNames = (batchNames != null && batchNames.size() > 1)
            ? formatBatchNames(batchNames, vietnamese)
            : event.actorName;
        String mention = displayNames.isEmpty() ? "" : "@" + displayNames;
        String group = event.groupName.isEmpty() ? (vietnamese ? "nhóm" : "the group") : event.groupName;
        String count = event.memberCount.isEmpty() ? "?" : event.memberCount;
        String inviter = event.inviterName.isEmpty() ? (vietnamese ? "Quản trị viên" : "Admin") : event.inviterName;

        String out = template
            .replace("{name}", displayNames)
            .replace("{mention}", mention)
            .replace("{group_name}", group)
            .replace("{member_count}", count)
            .replace("{inviter}", inviter)
            .replaceAll("[ \\t]{2,}", " ")
            .trim();
        return out.isEmpty() ? event.rawText : out;
    }

    /** Loads effective configuration for {@code groupId} (falling back to global default). */
    public static PillConfig loadEffectiveConfig(Context context, String groupId) {
        if (context == null) return new PillConfig();
        JSONObject root = readConfigRoot(context);
        if (groupId != null && !groupId.isEmpty()) {
            JSONObject perGroup = root.optJSONObject(groupId);
            if (perGroup != null) {
                PillConfig groupCfg = PillConfig.fromJson(perGroup);
                if (groupCfg.overrideEnabled) return groupCfg;
            }
        }
        return PillConfig.fromJson(root.optJSONObject(DEFAULT_SCOPE));
    }

    public static PillConfig loadScopeConfig(Context context, String scopeKey) {
        if (context == null) return new PillConfig();
        String key = (scopeKey == null || scopeKey.isEmpty()) ? DEFAULT_SCOPE : scopeKey;
        return PillConfig.fromJson(readConfigRoot(context).optJSONObject(key));
    }

    public static void saveScopeConfig(Context context, String scopeKey, PillConfig config) {
        if (context == null || config == null) return;
        String key = (scopeKey == null || scopeKey.isEmpty()) ? DEFAULT_SCOPE : scopeKey;
        try {
            JSONObject root = readConfigRoot(context);
            root.put(key, config.toJson());
            ZaxorPrefs.of(context).edit().putString(PREF_CONFIG, root.toString()).apply();
        } catch (JSONException ignored) {}
    }

    private static JSONObject readConfigRoot(Context context) {
        String raw = ZaxorPrefs.string(context, PREF_CONFIG, "");
        if (raw.isEmpty()) return new JSONObject();
        try {
            return new JSONObject(raw);
        } catch (JSONException ignored) {
            return new JSONObject();
        }
    }

    private static void rememberGroup(Context context, String groupId, String groupName) {
        if (context == null || groupId == null || groupId.isEmpty()) return;
        try {
            String raw = ZaxorPrefs.string(context, PREF_KNOWN_GROUPS, "{}");
            JSONObject map = raw.isEmpty() ? new JSONObject() : new JSONObject(raw);
            String label = (groupName == null || groupName.trim().isEmpty()) ? groupId : groupName.trim();
            if (!label.equals(map.optString(groupId, ""))) {
                map.put(groupId, label);
                ZaxorPrefs.of(context).edit().putString(PREF_KNOWN_GROUPS, map.toString()).apply();
            }
        } catch (JSONException ignored) {}
    }

    private static Map<String, String> loadKnownGroups(Context context) {
        Map<String, String> out = new LinkedHashMap<>();
        if (context == null) return out;
        try {
            JSONObject map = new JSONObject(ZaxorPrefs.string(context, PREF_KNOWN_GROUPS, "{}"));
            Iterator<String> keys = map.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                out.put(k, map.optString(k, k));
            }
        } catch (JSONException ignored) {}
        return out;
    }

    /** Hooked from {@code ChatView.onViewCreated(View, Bundle)} after super. */
    public static void attachToChatView(Object chatView, View rootView) {
        if (rootView == null) return;
        Context ctx = rootView.getContext();
        if (ctx == null) return;
        try {
            String convId = resolveConvId(chatView);
            String groupName = resolveGroupName(rootView);
            String memberCount = resolveMemberCountHint(rootView);
            if (convId != null && !convId.isEmpty()) {
                rememberGroup(ctx, convId, groupName);
            }
            if (!isEnabled(ctx)) return;
            ZaxorLog.i(Patch.CUSTOM_SYSTEM_MESSAGE_PILL, TAG, "Attached system pill observer");
            if (TRACKED_CHATS.add(rootView)) {
                rootView.post(() -> hookMessageList(rootView, convId, groupName, memberCount));
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CUSTOM_SYSTEM_MESSAGE_PILL, TAG, "attachToChatView failed", failure);
        }
    }

    private static String resolveConvId(Object chatView) {
        if (chatView == null) return "";
        String presenterField = bakedPresenterFieldName();
        String methodName = bakedConvIdMethodName();
        if (presenterField.isEmpty() || methodName.isEmpty()) return "";
        try {
            Object presenter = ZaloReflectCache.readField(chatView, presenterField);
            if (presenter == null) return "";
            Method getter = ZaloReflectCache.findMethod(presenter.getClass(), methodName, new Class<?>[0]);
            if (getter == null) return "";
            Object id = getter.invoke(presenter);
            return id instanceof String ? (String) id : "";
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return "";
        }
    }

    private static String resolveGroupName(View root) {
        TextView title = findBestTitleText(root);
        return title != null ? title.getText().toString().trim() : "";
    }

    private static String resolveMemberCountHint(View root) {
        if (!(root instanceof ViewGroup)) return "";
        List<TextView> texts = new ArrayList<>();
        collectTopHeaderTexts((ViewGroup) root, texts, 0);
        for (TextView tv : texts) {
            CharSequence cs = tv.getText();
            if (cs != null && COUNT_PATTERN.matcher(cs.toString()).find()) {
                return cs.toString();
            }
        }
        return "";
    }

    private static TextView findBestTitleText(View root) {
        if (!(root instanceof ViewGroup)) return null;
        List<TextView> texts = new ArrayList<>();
        collectTopHeaderTexts((ViewGroup) root, texts, 0);
        return texts.isEmpty() ? null : texts.get(0);
    }

    private static void collectTopHeaderTexts(ViewGroup group, List<TextView> out, int depth) {
        if (depth > 5 || out.size() >= 4) return;
        for (int i = 0; i < group.getChildCount(); i++) {
            View c = group.getChildAt(i);
            if (c.getVisibility() != View.VISIBLE) continue;
            if (c instanceof TextView) {
                CharSequence cs = ((TextView) c).getText();
                if (cs != null && cs.length() > 0 && cs.length() <= 64) {
                    out.add((TextView) c);
                }
            } else if (c instanceof ViewGroup) {
                collectTopHeaderTexts((ViewGroup) c, out, depth + 1);
            }
        }
    }

    private static void hookMessageList(View root, String convId, String groupName, String memberCount) {
        if (!(root instanceof ViewGroup)) return;
        attachHierarchyRecursive((ViewGroup) root, convId, groupName, memberCount, 0);
    }

    private static void attachHierarchyRecursive(
            ViewGroup group, String convId, String groupName, String memberCount, int depth) {
        if (depth > 6) return;
        if (group.getTag(TAG_HOOKED_LIST) == null) {
            group.setTag(TAG_HOOKED_LIST, Boolean.TRUE);
            group.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                @Override
                public void onChildViewAdded(View parent, View child) {
                    if (isSystemRowCandidate(child)) {
                        child.post(() -> processRow(child, convId, groupName, memberCount));
                    } else if (child instanceof ViewGroup) {
                        attachHierarchyRecursive((ViewGroup) child, convId, groupName, memberCount, depth + 1);
                    }
                }

                @Override
                public void onChildViewRemoved(View parent, View child) {}
            });
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (isSystemRowCandidate(child)) {
                processRow(child, convId, groupName, memberCount);
            } else if (child instanceof ViewGroup) {
                attachHierarchyRecursive((ViewGroup) child, convId, groupName, memberCount, depth + 1);
            }
        }
    }

    static boolean isSystemRowCandidate(View view) {
        if (!(view instanceof ViewGroup)) return false;
        String name = view.getClass().getName();
        return name.endsWith("ChatRowMsgInfo") || name.endsWith("ChatRowSystem");
    }

    /** Processes a system message row, restoring stock state on ViewHolder reuse before styling. */
    public static void processRow(View row, String convId, String groupName, String memberCount) {
        if (row == null || !(row instanceof ViewGroup)) return;
        Context ctx = row.getContext();
        if (ctx == null) return;
        if (!isEnabled(ctx)) {
            restoreRow(row);
            return;
        }
        TextView targetText = findPrimaryText((ViewGroup) row);
        if (targetText == null) {
            restoreRow(row);
            return;
        }
        String raw = targetText.getText() == null ? "" : targetText.getText().toString();
        ParsedEvent event = parseSystemText(raw, groupName, memberCount);
        if (event == null) {
            restoreRow(row);
            return;
        }
        String sig = convId + "|" + raw;
        if (sig.equals(row.getTag(TAG_BOUND_SIG))) return;
        row.setTag(TAG_BOUND_SIG, sig);
        if (row.getTag(TAG_ORIGINAL_TEXT) == null) {
            row.setTag(TAG_ORIGINAL_TEXT, raw);
        }

        PillConfig cfg = loadEffectiveConfig(ctx, convId);
        List<String> batchNames = collectBatchNames(convId, event, cfg);
        boolean vi = ZaloEnv.isVietnamese(Patch.CUSTOM_SYSTEM_MESSAGE_PILL, ctx);
        String rendered = renderTemplate(cfg.templates.get(event.type.key), event, batchNames, vi);

        Runnable apply = () -> applyPillVisual((ViewGroup) row, targetText, event, rendered, cfg, batchNames.size());
        if (cfg.delayMs > 0) {
            MAIN.postDelayed(() -> {
                if (row.isAttachedToWindow() && sig.equals(row.getTag(TAG_BOUND_SIG))) {
                    apply.run();
                }
            }, cfg.delayMs);
        } else {
            apply.run();
        }
    }

    private static List<String> collectBatchNames(String convId, ParsedEvent event, PillConfig cfg) {
        if (!cfg.batchEnabled || event.actorName.isEmpty()
                || (event.type != EventType.MEMBER_JOINED && event.type != EventType.MEMBER_APPROVED)) {
            return Collections.singletonList(event.actorName);
        }
        long now = System.currentTimeMillis();
        String bucketKey = (convId == null ? "" : convId) + ":" + event.type.key;
        synchronized (BATCH_BUCKETS) {
            BatchBucket bucket = BATCH_BUCKETS.get(bucketKey);
            if (bucket == null || (now - bucket.updatedAtMs) > cfg.batchWindowMs) {
                bucket = new BatchBucket(event.type, now);
                BATCH_BUCKETS.put(bucketKey, bucket);
            }
            if (!bucket.names.contains(event.actorName)) {
                bucket.names.add(event.actorName);
            }
            bucket.updatedAtMs = now;
            return new ArrayList<>(bucket.names);
        }
    }

    private static void restoreRow(View row) {
        if (!(row instanceof ViewGroup)) return;
        row.setTag(TAG_BOUND_SIG, null);
        View existing = row.findViewById(PILL_VIEW_ID);
        if (existing != null) {
            ((ViewGroup) row).removeView(existing);
        }
        TextView tv = findPrimaryText((ViewGroup) row);
        if (tv != null) {
            tv.setVisibility(View.VISIBLE);
        }
    }

    private static TextView findPrimaryText(ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getId() == PILL_VIEW_ID) continue;
            if (child instanceof TextView) {
                CharSequence t = ((TextView) child).getText();
                if (t != null && t.length() > 0) return (TextView) child;
            } else if (child instanceof ViewGroup) {
                TextView found = findPrimaryText((ViewGroup) child);
                if (found != null) return found;
            }
        }
        return null;
    }

    static void applyPillVisual(
            ViewGroup row,
            TextView stockText,
            ParsedEvent event,
            String renderedText,
            PillConfig cfg,
            int batchCount) {
        Context ctx = row.getContext();
        stockText.setVisibility(View.GONE);
        View existing = row.findViewById(PILL_VIEW_ID);
        if (existing != null) row.removeView(existing);

        LinearLayout pill = buildPillView(ctx, event, renderedText, cfg, batchCount);
        pill.setId(PILL_VIEW_ID);

        LinearLayout wrapper = new LinearLayout(ctx);
        wrapper.setId(PILL_VIEW_ID);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setGravity(Gravity.CENTER_HORIZONTAL);
        int vPad = ZaloUi.px(ctx, 4);
        wrapper.setPadding(ZaloUi.px(ctx, 12), vPad, ZaloUi.px(ctx, 12), vPad);
        wrapper.addView(pill);

        row.addView(wrapper, new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    /** Builds the rounded pill View; also used by the Studio live preview card. */
    public static LinearLayout buildPillView(
            Context ctx,
            ParsedEvent event,
            String renderedText,
            PillConfig cfg,
            int batchCount) {
        LinearLayout pill = new LinearLayout(ctx);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        int padH = ZaloUi.px(ctx, 12);
        int padV = ZaloUi.px(ctx, 7);
        pill.setPadding(padH, padV, padH, padV);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(cfg.bgColor);
        bg.setCornerRadius(ZaloUi.px(ctx, cfg.cornerRadiusDp));
        bg.setStroke(ZaloUi.px(ctx, 1), adjustAlpha(cfg.textColor, 0.14f));
        pill.setBackground(bg);

        if (cfg.avatarMode == AvatarMode.BANNER_URI && cfg.bannerUri != null && !cfg.bannerUri.isEmpty()) {
            Drawable banner = loadUriDrawable(ctx, cfg.bannerUri, ZaloUi.px(ctx, 28), ZaloUi.px(ctx, 28));
            if (banner != null) {
                ImageView iv = new ImageView(ctx);
                iv.setImageDrawable(banner);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ZaloUi.px(ctx, 24), ZaloUi.px(ctx, 24));
                lp.setMarginEnd(ZaloUi.px(ctx, 8));
                pill.addView(iv, lp);
            } else {
                addDefaultAvatarBadge(ctx, pill, event, cfg);
            }
        } else if (cfg.avatarMode == AvatarMode.ICON_EMOJI && cfg.iconText != null && !cfg.iconText.trim().isEmpty()) {
            TextView icon = new TextView(ctx);
            icon.setText(cfg.iconText.trim());
            icon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(ZaloUi.px(ctx, 6));
            pill.addView(icon, lp);
        } else if (cfg.avatarMode == AvatarMode.DEFAULT_AVATAR) {
            addDefaultAvatarBadge(ctx, pill, event, cfg);
        }

        int screenWidthDp = Math.max(240, (int) (ctx.getResources().getDisplayMetrics().widthPixels
            / Math.max(1f, ctx.getResources().getDisplayMetrics().density)));
        int effectiveMaxDp = Math.min(cfg.maxWidthDp, screenWidthDp - 48);

        TextView tv = new TextView(ctx);
        tv.setText(renderedText);
        tv.setTextColor(cfg.textColor);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setSingleLine(false);
        tv.setMaxLines(4);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setMaxWidth(ZaloUi.px(ctx, Math.max(140, effectiveMaxDp - 42)));
        pill.addView(tv, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (batchCount > 1) {
            TextView badge = new TextView(ctx);
            badge.setText("×" + batchCount);
            badge.setTextColor(cfg.bgColor);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setColor(cfg.textColor);
            badgeBg.setCornerRadius(ZaloUi.px(ctx, 10));
            badge.setBackground(badgeBg);
            badge.setPadding(ZaloUi.px(ctx, 6), ZaloUi.px(ctx, 2), ZaloUi.px(ctx, 6), ZaloUi.px(ctx, 2));
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.setMarginStart(ZaloUi.px(ctx, 6));
            pill.addView(badge, blp);
        }

        return pill;
    }

    private static void addDefaultAvatarBadge(Context ctx, LinearLayout pill, ParsedEvent event, PillConfig cfg) {
        String initial = "?";
        if (event != null && !event.actorName.isEmpty()) {
            initial = event.actorName.substring(0, 1).toUpperCase(Locale.ROOT);
        }
        TextView avatar = new TextView(ctx);
        avatar.setText(initial);
        avatar.setGravity(Gravity.CENTER);
        avatar.setTextColor(cfg.bgColor);
        avatar.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        avatar.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(adjustAlpha(cfg.textColor, 0.85f));
        avatar.setBackground(circle);
        int size = ZaloUi.px(ctx, 22);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
        lp.setMarginEnd(ZaloUi.px(ctx, 7));
        pill.addView(avatar, lp);
    }

    private static Drawable loadUriDrawable(Context ctx, String uriStr, int reqW, int reqH) {
        try {
            Bitmap bmp = null;
            if (uriStr.startsWith("/")) {
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(uriStr, opts);
                opts.inSampleSize = Math.max(1, Math.min(opts.outWidth / Math.max(1, reqW), opts.outHeight / Math.max(1, reqH)));
                opts.inJustDecodeBounds = false;
                bmp = BitmapFactory.decodeFile(uriStr, opts);
            } else if (uriStr.startsWith("content://") || uriStr.startsWith("file://")) {
                try (InputStream is = ctx.getContentResolver().openInputStream(Uri.parse(uriStr))) {
                    if (is != null) bmp = BitmapFactory.decodeStream(is);
                }
            }
            return bmp != null ? new BitmapDrawable(ctx.getResources(), bmp) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int adjustAlpha(int color, float factor) {
        int alpha = Math.round(Color.alpha(color) * factor);
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    /** Opens the Aurora-styled Custom System Message Pill Studio with live preview. */
    public static void showStudioDialog(Context context) {
        Activity activity = ZaloEnv.topActivity(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final boolean dark = ZaloUi.isDarkMode(activity);
        final boolean vi = ZaloEnv.isVietnamese(Patch.CUSTOM_SYSTEM_MESSAGE_PILL, activity);

        final String[] scopeRef = new String[] { DEFAULT_SCOPE };
        final EventType[] activeEvent = new EventType[] { EventType.MEMBER_JOINED };
        final PillConfig[] working = new PillConfig[] { loadScopeConfig(activity, DEFAULT_SCOPE) };
        final boolean[] batchPreview = new boolean[] { false };

        ScrollView scroll = new ScrollView(activity);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(ZaloUi.px(activity, 18), ZaloUi.px(activity, 14),
            ZaloUi.px(activity, 18), ZaloUi.px(activity, 14));
        scroll.addView(root);

        // Live Preview container
        TextView previewHeader = ZaloUi.text(activity,
            AuroraI18n.localize("Live Preview", "Xem trước trực tiếp"), dark);
        previewHeader.setTypeface(Typeface.DEFAULT_BOLD);
        previewHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        root.addView(previewHeader);

        LinearLayout previewBox = new LinearLayout(activity);
        previewBox.setOrientation(LinearLayout.VERTICAL);
        previewBox.setGravity(Gravity.CENTER);
        previewBox.setPadding(ZaloUi.px(activity, 10), ZaloUi.px(activity, 14),
            ZaloUi.px(activity, 10), ZaloUi.px(activity, 14));
        GradientDrawable previewBg = new GradientDrawable();
        previewBg.setColor(dark ? 0xFF121824 : 0xFFF3F6FB);
        previewBg.setCornerRadius(ZaloUi.px(activity, 14));
        previewBox.setBackground(previewBg);
        LinearLayout.LayoutParams pBoxLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pBoxLp.topMargin = ZaloUi.px(activity, 6);
        pBoxLp.bottomMargin = ZaloUi.px(activity, 12);
        root.addView(previewBox, pBoxLp);

        // Scope selector
        Map<String, String> knownGroups = loadKnownGroups(activity);
        List<String> scopeKeys = new ArrayList<>();
        List<String> scopeLabels = new ArrayList<>();
        scopeKeys.add(DEFAULT_SCOPE);
        scopeLabels.add(AuroraI18n.localize("All groups (Default)", "Tất cả nhóm (Mặc định)"));
        for (Map.Entry<String, String> g : knownGroups.entrySet()) {
            scopeKeys.add(g.getKey());
            scopeLabels.add(g.getValue());
        }

        Button scopeBtn = new Button(activity);
        scopeBtn.setAllCaps(false);
        scopeBtn.setText(AuroraI18n.localize("Target: ", "Nhóm áp dụng: ") + scopeLabels.get(0));
        root.addView(scopeBtn);

        CheckBox overrideCheck = new CheckBox(activity);
        overrideCheck.setText(AuroraI18n.localize("Override default style for this group", "Dùng cấu hình riêng cho nhóm này"));
        overrideCheck.setTextColor(ZaloUi.primaryText(activity, dark));
        overrideCheck.setVisibility(View.GONE);
        root.addView(overrideCheck);

        // Event type selector
        Button eventBtn = new Button(activity);
        eventBtn.setAllCaps(false);
        eventBtn.setText(AuroraI18n.localize("Event: ", "Sự kiện: ")
            + (vi ? activeEvent[0].labelVi : activeEvent[0].labelEn));
        root.addView(eventBtn);

        // Template input
        EditText templateInput = new EditText(activity);
        templateInput.setHint(AuroraI18n.localize(
            "Template e.g. {mention} joined {group_name} (#{member_count})",
            "Mẫu câu vd: {mention} vừa vào {group_name} (thành viên #{member_count})"));
        templateInput.setTextColor(ZaloUi.primaryText(activity, dark));
        templateInput.setHintTextColor(ZaloUi.secondaryText(dark));
        templateInput.setText(working[0].templates.getOrDefault(activeEvent[0].key, ""));
        root.addView(templateInput);

        // Placeholder chips
        HorizontalScrollView chipScroll = new HorizontalScrollView(activity);
        LinearLayout chipRow = new LinearLayout(activity);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        chipScroll.addView(chipRow);
        for (String token : new String[] { "{name}", "{mention}", "{group_name}", "{member_count}", "{inviter}" }) {
            Button chip = new Button(activity);
            chip.setAllCaps(false);
            chip.setText(token);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            chip.setOnClickListener(v -> {
                int start = Math.max(0, templateInput.getSelectionStart());
                templateInput.getText().insert(start, token);
            });
            chipRow.addView(chip);
        }
        root.addView(chipScroll);

        // Avatar / Icon / Banner mode
        Button avatarModeBtn = new Button(activity);
        avatarModeBtn.setAllCaps(false);
        root.addView(avatarModeBtn);

        EditText iconOrUriInput = new EditText(activity);
        iconOrUriInput.setTextColor(ZaloUi.primaryText(activity, dark));
        iconOrUriInput.setHintTextColor(ZaloUi.secondaryText(dark));
        root.addView(iconOrUriInput);

        // Color & Corner radius presets
        HorizontalScrollView colorScroll = new HorizontalScrollView(activity);
        LinearLayout colorRow = new LinearLayout(activity);
        colorRow.setOrientation(LinearLayout.HORIZONTAL);
        colorScroll.addView(colorRow);
        int[][] presets = new int[][] {
            { 0xFFEAF3FF, 0xFF1A2B49 },
            { 0xFF1E293B, 0xFFF8FAFC },
            { 0xFFE8F7EE, 0xFF14532D },
            { 0xFFFFF1F2, 0xFF881337 },
            { 0xFFFEF3C7, 0xFF78350F },
        };
        String[] presetNames = new String[] { "Aurora Blue", "Obsidian", "Mint", "Rose", "Amber" };

        TextView radiusLabel = ZaloUi.text(activity, "", dark);
        SeekBar radiusSeek = new SeekBar(activity);
        radiusSeek.setMax(32);
        radiusSeek.setProgress(working[0].cornerRadiusDp);

        CheckBox batchCheck = new CheckBox(activity);
        batchCheck.setText(AuroraI18n.localize("Batch burst joins (e.g. A, B and 3 others)", "Gom nhóm khi nhiều người vào cùng lúc"));
        batchCheck.setTextColor(ZaloUi.primaryText(activity, dark));
        batchCheck.setChecked(working[0].batchEnabled);

        TextView delayLabel = ZaloUi.text(activity, "", dark);
        SeekBar delaySeek = new SeekBar(activity);
        delaySeek.setMax(50); // 0..5000ms step 100ms
        delaySeek.setProgress(working[0].delayMs / 100);

        Button previewBatchBtn = new Button(activity);
        previewBatchBtn.setAllCaps(false);
        previewBatchBtn.setText(AuroraI18n.localize("Toggle batch preview", "Xem thử chế độ gom nhóm"));

        Runnable refreshPreview = () -> {
            previewBox.removeAllViews();
            ParsedEvent sample = new ParsedEvent(
                activeEvent[0],
                vi ? "Minh Anh đã tham gia nhóm" : "Minh Anh joined the group",
                "Minh Anh",
                "Tú",
                "KazeXor VIP",
                "128");
            List<String> names = batchPreview[0]
                ? java.util.Arrays.asList("Minh Anh", "Bảo Ngọc", "Hải Đăng", "Khánh Linh", "Quốc Bảo")
                : Collections.singletonList("Minh Anh");
            String txt = renderTemplate(working[0].templates.get(activeEvent[0].key), sample, names, vi);
            previewBox.addView(buildPillView(activity, sample, txt, working[0], names.size()));
            avatarModeBtn.setText(AuroraI18n.localize("Media: ", "Hiển thị ảnh/icon: ")
                + (vi ? working[0].avatarMode.labelVi : working[0].avatarMode.labelEn));
            radiusLabel.setText(AuroraI18n.localize("Corner radius: ", "Độ bo góc: ")
                + working[0].cornerRadiusDp + "dp");
            delayLabel.setText(AuroraI18n.localize("Display delay: ", "Độ trễ hiển thị: ")
                + working[0].delayMs + "ms");
            if (working[0].avatarMode == AvatarMode.ICON_EMOJI) {
                iconOrUriInput.setVisibility(View.VISIBLE);
                iconOrUriInput.setHint("Emoji / Icon (vd: ✨, 🎉)");
                if (!working[0].iconText.equals(iconOrUriInput.getText().toString())) {
                    iconOrUriInput.setText(working[0].iconText);
                }
            } else if (working[0].avatarMode == AvatarMode.BANNER_URI) {
                iconOrUriInput.setVisibility(View.VISIBLE);
                iconOrUriInput.setHint("content://... or /sdcard/...");
                if (!working[0].bannerUri.equals(iconOrUriInput.getText().toString())) {
                    iconOrUriInput.setText(working[0].bannerUri);
                }
            } else {
                iconOrUriInput.setVisibility(View.GONE);
            }
        };

        for (int i = 0; i < presets.length; i++) {
            final int bgC = presets[i][0];
            final int txC = presets[i][1];
            Button b = new Button(activity);
            b.setAllCaps(false);
            b.setText(presetNames[i]);
            b.setOnClickListener(v -> {
                working[0].bgColor = bgC;
                working[0].textColor = txC;
                refreshPreview.run();
            });
            colorRow.addView(b);
        }

        root.addView(colorScroll);
        root.addView(radiusLabel);
        root.addView(radiusSeek);
        root.addView(batchCheck);
        root.addView(delayLabel);
        root.addView(delaySeek);
        root.addView(previewBatchBtn);

        templateInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                working[0].templates.put(activeEvent[0].key, s.toString());
                refreshPreview.run();
            }
        });

        iconOrUriInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                if (working[0].avatarMode == AvatarMode.ICON_EMOJI) {
                    working[0].iconText = s.toString();
                } else if (working[0].avatarMode == AvatarMode.BANNER_URI) {
                    working[0].bannerUri = s.toString().trim();
                }
                refreshPreview.run();
            }
        });

        radiusSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                working[0].cornerRadiusDp = progress;
                refreshPreview.run();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        delaySeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                working[0].delayMs = progress * 100;
                refreshPreview.run();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        batchCheck.setOnCheckedChangeListener((b, checked) -> working[0].batchEnabled = checked);
        overrideCheck.setOnCheckedChangeListener((b, checked) -> working[0].overrideEnabled = checked);
        previewBatchBtn.setOnClickListener(v -> {
            batchPreview[0] = !batchPreview[0];
            refreshPreview.run();
        });

        avatarModeBtn.setOnClickListener(v -> {
            AvatarMode[] modes = AvatarMode.values();
            int next = (working[0].avatarMode.ordinal() + 1) % modes.length;
            working[0].avatarMode = modes[next];
            refreshPreview.run();
        });

        eventBtn.setOnClickListener(v -> {
            EventType[] events = EventType.values();
            String[] labels = new String[events.length];
            for (int i = 0; i < events.length; i++) {
                labels[i] = vi ? events[i].labelVi : events[i].labelEn;
            }
            new AlertDialog.Builder(activity)
                .setItems(labels, (d, idx) -> {
                    activeEvent[0] = events[idx];
                    eventBtn.setText(AuroraI18n.localize("Event: ", "Sự kiện: ") + labels[idx]);
                    templateInput.setText(working[0].templates.getOrDefault(activeEvent[0].key, ""));
                    refreshPreview.run();
                })
                .show();
        });

        scopeBtn.setOnClickListener(v -> new AlertDialog.Builder(activity)
            .setItems(scopeLabels.toArray(new String[0]), (d, idx) -> {
                scopeRef[0] = scopeKeys.get(idx);
                scopeBtn.setText(AuroraI18n.localize("Target: ", "Nhóm áp dụng: ") + scopeLabels.get(idx));
                working[0] = loadScopeConfig(activity, scopeRef[0]);
                overrideCheck.setVisibility(DEFAULT_SCOPE.equals(scopeRef[0]) ? View.GONE : View.VISIBLE);
                overrideCheck.setChecked(working[0].overrideEnabled);
                templateInput.setText(working[0].templates.getOrDefault(activeEvent[0].key, ""));
                radiusSeek.setProgress(working[0].cornerRadiusDp);
                batchCheck.setChecked(working[0].batchEnabled);
                delaySeek.setProgress(working[0].delayMs / 100);
                refreshPreview.run();
            })
            .show());

        refreshPreview.run();

        new AlertDialog.Builder(activity)
            .setTitle(AuroraI18n.localize("Custom System Message Pill", "Tùy chỉnh thông báo hệ thống"))
            .setView(scroll)
            .setPositiveButton(AuroraI18n.localize("Save", "Lưu"), (d, w) -> {
                saveScopeConfig(activity, scopeRef[0], working[0]);
                ZaxorPrefs.of(activity).edit().putBoolean(ZaxorPrefs.CUSTOM_SYSTEM_MESSAGE_PILL, true).apply();
            })
            .setNeutralButton(AuroraI18n.localize("Reset", "Mặc định"), (d, w) ->
                saveScopeConfig(activity, scopeRef[0], new PillConfig()))
            .setNegativeButton(android.R.string.cancel, null)
            .show();
    }
}
