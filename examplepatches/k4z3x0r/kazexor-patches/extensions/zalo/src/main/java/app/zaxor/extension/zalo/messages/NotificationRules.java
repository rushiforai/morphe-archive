/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.messages;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcelable;
import android.os.SystemClock;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.SimpleJson;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Custom on-device notification allow/block rules engine (keyword & sender lists) with Vietnamese
 * diacritic-insensitive matching, O(N) cached pre-normalized rule lookup, zero-width evasion
 * stripping, and {@code MessagingStyle} inspection. Active/ongoing calls are never blocked.
 */
public final class NotificationRules {
    private static final String TAG = "NotificationRules";
    public static final String RADAR_CHANNEL_ID = "zaxor_keyword_radar";
    public static final int MAX_RULES_PER_LIST = 100;
    public static final int MAX_RULE_LENGTH = 120;
    private static final int MAX_JSON_LENGTH = 65_536;
    private static final int MAX_NOTIFICATION_TEXT_CHARS = 2048;
    private static final long RADAR_DEDUP_MS = 3_000L;

    private static final Pattern COMBINING_MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern FORMAT_CHARS = Pattern.compile("\\p{Cf}+");

    private static volatile RuleSet cachedRules;
    private static volatile String lastRadarSignature = "";
    private static volatile long lastRadarAlertUptimeMs = 0L;

    private NotificationRules() { }

    public static final class RuleSet {
        public final List<String> blockKeywords;
        public final List<String> allowKeywords;
        public final List<String> blockSenders;
        public final List<String> allowSenders;
        /** Muted-Group Keyword Radar: urgent keywords that break through quiet/muted notifications. */
        public final List<String> radarKeywords;
        final List<String> normBlockKeywords;
        final List<String> normAllowKeywords;
        final List<String> normBlockSenders;
        final List<String> normAllowSenders;
        final List<String> normRadarKeywords;

        public RuleSet(List<String> blockKeywords, List<String> allowKeywords,
                List<String> blockSenders, List<String> allowSenders) {
            this(blockKeywords, allowKeywords, blockSenders, allowSenders, Collections.emptyList());
        }

        public RuleSet(List<String> blockKeywords, List<String> allowKeywords,
                List<String> blockSenders, List<String> allowSenders,
                List<String> radarKeywords) {
            this.blockKeywords = sanitizeList(blockKeywords);
            this.allowKeywords = sanitizeList(allowKeywords);
            this.blockSenders = sanitizeList(blockSenders);
            this.allowSenders = sanitizeList(allowSenders);
            this.radarKeywords = sanitizeList(radarKeywords);
            this.normBlockKeywords = preNormalize(this.blockKeywords);
            this.normAllowKeywords = preNormalize(this.allowKeywords);
            this.normBlockSenders = preNormalize(this.blockSenders);
            this.normAllowSenders = preNormalize(this.allowSenders);
            this.normRadarKeywords = preNormalize(this.radarKeywords);
        }

        public static RuleSet empty() {
            return new RuleSet(Collections.emptyList(), Collections.emptyList(),
                Collections.emptyList(), Collections.emptyList(), Collections.emptyList());
        }

        public int totalCount() {
            return blockKeywords.size() + allowKeywords.size()
                + blockSenders.size() + allowSenders.size() + radarKeywords.size();
        }
    }

    public static boolean isEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.NOTIFICATION_RULES_ENABLED, false);
    }

    public static void invalidateCache() {
        cachedRules = null;
    }

    /** Strips zero-width/format chars, Vietnamese diacritics, and normalizes đ -> d. */
    public static String normalize(String text) {
        if (text == null || text.isEmpty()) return "";
        String bounded = text.length() > MAX_NOTIFICATION_TEXT_CHARS
            ? text.substring(0, MAX_NOTIFICATION_TEXT_CHARS) : text;
        String noFormat = FORMAT_CHARS.matcher(bounded).replaceAll("");
        String nfd = Normalizer.normalize(noFormat, Normalizer.Form.NFD);
        return COMBINING_MARKS.matcher(nfd).replaceAll("")
            .toLowerCase(Locale.ROOT)
            .replace('đ', 'd')
            .trim();
    }

    private static String sanitizeRuleDisplay(String raw) {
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
                    || (cp >= 0x2066 && cp <= 0x2069)) {
                continue;
            }
            if (sb.length() + Character.charCount(cp) > MAX_RULE_LENGTH) break;
            sb.appendCodePoint(cp);
        }
        return sb.toString().trim();
    }

    private static List<String> sanitizeList(List<String> raw) {
        List<String> out = new ArrayList<>();
        if (raw == null) return out;
        Set<String> seen = new HashSet<>();
        for (String item : raw) {
            String cleaned = sanitizeRuleDisplay(item);
            if (cleaned.isEmpty()) continue;
            String norm = normalize(cleaned);
            if (!norm.isEmpty() && seen.add(norm)) {
                out.add(cleaned);
                if (out.size() >= MAX_RULES_PER_LIST) break;
            }
        }
        return Collections.unmodifiableList(out);
    }

    private static List<String> preNormalize(List<String> clean) {
        List<String> out = new ArrayList<>(clean.size());
        for (String s : clean) {
            String n = normalize(s);
            if (!n.isEmpty()) out.add(n);
        }
        return Collections.unmodifiableList(out);
    }

    /** Pure JSON serializer for unit tests and SharedPreferences persistence. */
    public static String toJson(RuleSet rules) {
        RuleSet safe = rules == null ? RuleSet.empty() : rules;
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("bk", safe.blockKeywords);
        root.put("ak", safe.allowKeywords);
        root.put("bs", safe.blockSenders);
        root.put("as", safe.allowSenders);
        if (!safe.radarKeywords.isEmpty()) {
            root.put("rk", safe.radarKeywords);
        }
        return SimpleJson.stringify(root, false);
    }

    /** Pure JSON deserializer; oversized or corrupt input degrades gracefully to empty rules. */
    public static RuleSet fromJson(String json) {
        if (json == null || json.length() > MAX_JSON_LENGTH || json.trim().isEmpty()) return RuleSet.empty();
        try {
            Map<String, Object> root = SimpleJson.parseObject(json);
            return new RuleSet(
                extractStringList(root.get("bk")),
                extractStringList(root.get("ak")),
                extractStringList(root.get("bs")),
                extractStringList(root.get("as")),
                extractStringList(root.get("rk"))
            );
        } catch (SimpleJson.ParseException | RuntimeException ignored) {
            return RuleSet.empty();
        }
    }

    private static List<String> extractStringList(Object raw) {
        List<String> out = new ArrayList<>();
        if (!(raw instanceof List)) return out;
        int limit = MAX_RULES_PER_LIST * 2;
        for (Object item : (List<?>) raw) {
            if (item instanceof String) {
                out.add((String) item);
                if (out.size() >= limit) break;
            }
        }
        return out;
    }

    public static RuleSet load(Context context) {
        if (context == null) return RuleSet.empty();
        RuleSet cached = cachedRules;
        if (cached != null) return cached;
        RuleSet loaded = fromJson(ZaxorPrefs.of(context).getString(ZaxorPrefs.NOTIFICATION_RULES_JSON, ""));
        cachedRules = loaded;
        return loaded;
    }

    public static void save(Context context, RuleSet rules) {
        if (context == null) return;
        RuleSet safe = rules == null ? RuleSet.empty() : rules;
        ZaxorPrefs.of(context).edit().putString(ZaxorPrefs.NOTIFICATION_RULES_JSON, toJson(safe)).apply();
        cachedRules = safe;
    }

    /**
     * Pure decision engine for unit tests and runtime notification interception.
     * Precedence: VIP allowSenders -> blockSenders (cannot be bypassed by spammer body keywords) ->
     * allowKeywords -> blockKeywords.
     */
    public static boolean shouldBlock(String senderOrTitle, String body, RuleSet rules, boolean isCallOrForeground) {
        if (isCallOrForeground || rules == null) return false;
        if (rules.normBlockKeywords.isEmpty() && rules.normBlockSenders.isEmpty()) return false;

        String normSender = normalize(senderOrTitle);
        String normCombined = normalize((senderOrTitle == null ? "" : senderOrTitle) + " " + (body == null ? "" : body));

        // 1. VIP allowed senders always win.
        for (String allowSender : rules.normAllowSenders) {
            if (normSender.contains(allowSender)) return false;
        }
        // 2. Explicitly blocked senders cannot bypass via allow keywords in message text.
        for (String blockSender : rules.normBlockSenders) {
            if (normSender.contains(blockSender)) return true;
        }
        // 3. Allow keyword exceptions override block keywords.
        for (String allowKw : rules.normAllowKeywords) {
            if (normCombined.contains(allowKw)) return false;
        }
        // 4. Block keywords.
        for (String blockKw : rules.normBlockKeywords) {
            if (normCombined.contains(blockKw)) return true;
        }
        return false;
    }

    /**
     * Pure Muted-Group Keyword Radar matcher: returns the original display keyword if the
     * notification title/body contains any urgent radar keyword (Vietnamese diacritic-insensitive),
     * or {@code null} otherwise.
     */
    public static String matchRadarKeyword(String senderOrTitle, String body, RuleSet rules) {
        if (rules == null || rules.normRadarKeywords.isEmpty()) return null;
        String normCombined = normalize((senderOrTitle == null ? "" : senderOrTitle) + " " + (body == null ? "" : body));
        if (normCombined.isEmpty()) return null;
        int n = Math.min(rules.normRadarKeywords.size(), rules.radarKeywords.size());
        for (int i = 0; i < n; i++) {
            String normKw = rules.normRadarKeywords.get(i);
            if (!normKw.isEmpty() && normCombined.contains(normKw)) {
                return rules.radarKeywords.get(i);
            }
        }
        return null;
    }

    /** Runs after the stock account check and before cooldown or history observations. */
    public static boolean shouldBlockNotification(int notificationId, Notification notification) {
        try {
            if (notification == null) return false;
            if (Build.VERSION.SDK_INT >= 26 && RADAR_CHANNEL_ID.equals(notification.getChannelId())) {
                return false;
            }
            Context context = ZaloEnv.appContext(Patch.NOTIFICATION_RULES);
            boolean protectedCall = isProtectedCallOrForeground(notification);
            if (protectedCall) return false;

            Bundle extras = notification.extras;
            String title = extractCharSeq(extras, Notification.EXTRA_TITLE);
            String convTitle = Build.VERSION.SDK_INT >= 24
                ? extractCharSeq(extras, Notification.EXTRA_CONVERSATION_TITLE) : "";
            String sender = !convTitle.isEmpty() && !title.equals(convTitle)
                ? (title + " " + convTitle) : title;
            String body = extractBody(extras);

            RuleSet rules = isEnabled(context) ? load(context) : RuleSet.empty();
            String radarHit = matchRadarKeyword(sender, body, rules);
            if (radarHit != null) {
                postKeywordRadarAlert(context, radarHit, title, body);
                return false;
            }

            // Exclusive KazeXor Work-Hours Quiet Schedule & VIP Bypass check (runs before keyword rules).
            if (ZaloWorkQuietSchedule.shouldSilenceNotification(context, notificationId, notification, false)) {
                return true;
            }

            if (!isEnabled(context)) return false;
            List<String> syncedBlocked = ZaxorPrefs.bool(context, ZaxorPrefs.SYNC_BLOCKED_CONTACTS, false)
                ? app.zaxor.extension.zalo.call.SmartCallShield.loadState(context).blocked
                : Collections.emptyList();
            if (rules.normBlockKeywords.isEmpty() && rules.normBlockSenders.isEmpty() && syncedBlocked.isEmpty()) return false;

            boolean blocked = shouldBlock(sender, body, rules, false)
                || (!syncedBlocked.isEmpty() && app.zaxor.extension.zalo.call.SmartCallShield.matchesIdentityList("", sender, syncedBlocked));
            if (blocked) {
                ZaxorLog.i(Patch.NOTIFICATION_RULES, TAG, "blocked notification id=" + notificationId);
            }
            return blocked;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.NOTIFICATION_RULES, TAG, "shouldBlockNotification failed", failure);
            return false;
        }
    }

    private static void postKeywordRadarAlert(Context context, String keyword, String senderTitle, String body) {
        if (context == null || keyword == null || keyword.isEmpty()) return;
        try {
            long now = SystemClock.uptimeMillis();
            String sig = normalize(senderTitle) + "|" + normalize(keyword);
            if (sig.equals(lastRadarSignature) && (now - lastRadarAlertUptimeMs) < RADAR_DEDUP_MS) {
                return;
            }
            lastRadarSignature = sig;
            lastRadarAlertUptimeMs = now;

            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            boolean vi = ZaloEnv.isVietnamese(Patch.NOTIFICATION_RULES, context);
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel ch = nm.getNotificationChannel(RADAR_CHANNEL_ID);
                if (ch == null) {
                    ch = new NotificationChannel(
                        RADAR_CHANNEL_ID,
                        vi ? "Radar từ khóa khẩn cấp (Zalo Aurora)" : "Urgent Keyword Radar (Zalo Aurora)",
                        NotificationManager.IMPORTANCE_HIGH);
                    ch.enableVibration(true);
                    ch.setDescription(vi
                        ? "Báo khẩn khi tin nhắn chứa từ khóa quan trọng (vượt nhóm tắt chuông)"
                        : "High-priority alerts when messages match urgent radar keywords");
                    nm.createNotificationChannel(ch);
                }
            }
            Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
            PendingIntent pi = null;
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                int piFlags = PendingIntent.FLAG_UPDATE_CURRENT
                    | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
                pi = PendingIntent.getActivity(context, 0x5A52, launch, piFlags);
            }
            Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(context, RADAR_CHANNEL_ID)
                : new Notification.Builder(context);
            String header = "Radar [" + keyword + "]"
                + (senderTitle != null && !senderTitle.isEmpty() ? (" · " + senderTitle) : "");
            String preview = body == null ? "" : (body.length() > 160 ? body.substring(0, 160) + "…" : body);
            int smallIcon = context.getApplicationInfo().icon;
            b.setSmallIcon(smallIcon != 0 ? smallIcon : android.R.drawable.ic_dialog_info)
                .setContentTitle(header)
                .setContentText(preview)
                .setAutoCancel(true);
            if (pi != null) b.setContentIntent(pi);
            int alertId = 0x5A520000 | (sig.hashCode() & 0x7FFF);
            nm.notify(alertId, b.build());
            ZaxorLog.i(Patch.NOTIFICATION_RULES, TAG, "keyword radar alert fired");
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.NOTIFICATION_RULES, TAG, "keyword radar alert failed", failure);
        }
    }

    private static String extractBody(Bundle extras) {
        if (extras == null) return "";
        String text = extractCharSeq(extras, Notification.EXTRA_TEXT);
        String bigText = extractCharSeq(extras, Notification.EXTRA_BIG_TEXT);
        String base = bigText.length() > text.length() ? bigText : text;
        if (Build.VERSION.SDK_INT >= 24) {
            Parcelable[] msgs = extras.getParcelableArray(Notification.EXTRA_MESSAGES);
            if (msgs != null && msgs.length > 0) {
                StringBuilder sb = new StringBuilder(base);
                int maxMsgs = Math.min(msgs.length, 6);
                for (int i = msgs.length - maxMsgs; i < msgs.length; i++) {
                    if (!(msgs[i] instanceof Bundle)) continue;
                    Bundle mb = (Bundle) msgs[i];
                    CharSequence msgText = mb.getCharSequence("text");
                    if (msgText != null && msgText.length() > 0) {
                        if (sb.length() > 0) sb.append(' ');
                        sb.append(msgText);
                        if (sb.length() >= MAX_NOTIFICATION_TEXT_CHARS) break;
                    }
                }
                return sb.toString();
            }
        }
        return base;
    }

    private static boolean isProtectedCallOrForeground(Notification n) {
        if ((n.flags & (Notification.FLAG_FOREGROUND_SERVICE | Notification.FLAG_ONGOING_EVENT)) != 0) return true;
        if (n.fullScreenIntent != null) return true;
        if (Build.VERSION.SDK_INT >= 26) {
            String ch = n.getChannelId();
            if (ch != null) {
                String lower = ch.toLowerCase(Locale.ROOT);
                if (lower.contains("miss")) return false;
                if (lower.contains("call")) return true;
            }
        }
        return Notification.CATEGORY_CALL.equals(n.category);
    }

    private static String extractCharSeq(Bundle extras, String key) {
        if (extras == null) return "";
        CharSequence cs = extras.getCharSequence(key);
        return cs == null ? "" : cs.toString();
    }
}
