/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.app.Activity;
import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Clean-room runtime engine for KazeXor Messenger X0R Wave C B-Tier features:
 * <ol>
 *   <li>Keyword Message Shield ({@code x0r_keyword_shield})</li>
 *   <li>Stranger First-Send Guard ({@code x0r_stranger_send_guard})</li>
 *   <li>VIP Contact Presence Radar ({@code x0r_vip_presence_radar})</li>
 *   <li>Custom Chat Audio Studio ({@code x0r_custom_chat_audio})</li>
 *   <li>Message Action Menu Editor ({@code x0r_action_menu_editor})</li>
 *   <li>Batch Chat Select &amp; Restricted Alerts ({@code x0r_batch_select_restricted})</li>
 *   <li>Live Call Subtitles &amp; Car/MicroG Bridge ({@code x0r_call_captions_bridge})</li>
 * </ol>
 * 100% Non-Root, Android API 26 compile-clean, zero hardcoded obfuscated DEX symbols.
 */
@SuppressWarnings("unused")
public final class MessengerWave9Helpers {
    private static final int MAX_VIP_CONTACTS = 60;
    private static final long VIP_ALERT_COOLDOWN_MS = 10L * 60_000L;
    private static final String SUBTITLE_OVERLAY_TAG = "zaxor_live_call_subtitles";
    private static final String SUBTITLE_BTN_TAG = "zaxor_live_call_subtitles_btn";

    private static volatile Set<String> cachedVipSet;
    private static final Map<String, Long> VIP_LAST_SEEN_MS = new ConcurrentHashMap<>();
    private static final Set<String> CONFIRMED_STRANGER_THREADS =
            Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Set<String> CHIMED_MSG_IDS =
            Collections.newSetFromMap(new ConcurrentHashMap<>());

    public static boolean markFreshIncomingMessageId(String msgId) {
        if (msgId == null || msgId.isEmpty()) return false;
        if (CHIMED_MSG_IDS.size() > 256) CHIMED_MSG_IDS.clear();
        return CHIMED_MSG_IDS.add(msgId);
    }

    private MessengerWave9Helpers() {}

    // ── 1. Keyword Message Shield ───────────────────────────────────────────

    public static boolean shouldMaskMessageText(String text) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_KEYWORD_SHIELD)) return false;
        return matchesShieldedKeywords(text, MessengerSettings.getKeywordShieldCsv());
    }

    static boolean matchesShieldedKeywords(String text, String csv) {
        if (text == null || text.trim().isEmpty() || csv == null || csv.trim().isEmpty()) return false;
        String foldedText = MessengerI18n.fold(text);
        if (foldedText.isEmpty()) return false;
        for (String token : parseCsvTerms(csv)) {
            if (foldedText.contains(token)) return true;
        }
        return false;
    }

    public static String formatShieldedPlaceholder() {
        return MessengerI18n.t(
                "🛡 [Tin nhắn đã được che bởi Khiên Từ Khóa X0R]",
                "🛡 [Message masked by X0R Keyword Shield]");
    }

    static List<String> parseCsvTerms(String csv) {
        List<String> out = new ArrayList<>();
        if (csv == null || csv.trim().isEmpty()) return out;
        String[] parts = csv.split("[,;\n]");
        for (String p : parts) {
            String f = MessengerI18n.fold(p).trim();
            if (f.length() >= 2 && !out.contains(f)) out.add(f);
        }
        return out;
    }

    // ── 2. Stranger First-Send Guard ────────────────────────────────────────

    public static boolean requiresStrangerConfirmation(String threadKey, boolean isFriend) {
        if (isFriend || threadKey == null || threadKey.trim().isEmpty()) return false;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_STRANGER_SEND_GUARD)) return false;
        return !CONFIRMED_STRANGER_THREADS.contains(threadKey.trim());
    }

    public static void markStrangerThreadConfirmed(String threadKey) {
        if (threadKey != null && !threadKey.trim().isEmpty()) {
            CONFIRMED_STRANGER_THREADS.add(threadKey.trim());
        }
    }

    // ── 3. VIP Contact Presence Radar ───────────────────────────────────────

    public static Set<String> getVipContacts() {
        Set<String> c = cachedVipSet;
        if (c != null) return c;
        Set<String> out = new LinkedHashSet<>();
        String raw = MessengerSettings.getVipRadarJson();
        if (raw != null && !raw.trim().isEmpty()) {
            try {
                JSONArray arr = new JSONArray(raw);
                for (int i = 0; i < arr.length() && out.size() < MAX_VIP_CONTACTS; i++) {
                    String s = arr.optString(i, "").trim();
                    if (!s.isEmpty()) out.add(s);
                }
            } catch (Throwable ignored) {}
        }
        cachedVipSet = Collections.unmodifiableSet(out);
        return cachedVipSet;
    }

    public static void setVipContact(String key, boolean tracked) {
        if (key == null || key.trim().isEmpty()) return;
        String k = key.trim();
        Set<String> next = new LinkedHashSet<>(getVipContacts());
        if (tracked) {
            if (next.size() >= MAX_VIP_CONTACTS && !next.contains(k)) return;
            next.add(k);
        } else {
            next.remove(k);
            VIP_LAST_SEEN_MS.remove(k);
        }
        cachedVipSet = Collections.unmodifiableSet(next);
        JSONArray arr = new JSONArray();
        for (String s : next) arr.put(s);
        MessengerSettings.setVipRadarJson(arr.toString());
    }

    /** Records VIP activity and returns {@code true} if an alert should fire (cooldown respected). */
    public static boolean recordVipActivity(String contactKey, long nowMs) {
        if (contactKey == null || contactKey.trim().isEmpty()) return false;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_VIP_PRESENCE_RADAR)) return false;
        String k = contactKey.trim();
        if (!getVipContacts().contains(k)) return false;
        Long prev = VIP_LAST_SEEN_MS.put(k, nowMs);
        return prev == null || (nowMs - prev) >= VIP_ALERT_COOLDOWN_MS;
    }

    public static long getVipLastSeenMs(String contactKey) {
        if (contactKey == null) return 0L;
        Long v = VIP_LAST_SEEN_MS.get(contactKey.trim());
        return v != null ? v : 0L;
    }

    // ── 4. Custom Chat Audio Studio ─────────────────────────────────────────

    public static boolean shouldPlaySoundInOpenChat() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_CUSTOM_CHAT_AUDIO);
    }

    public static void playCustomChatChime(Context ctx) {
        if (ctx == null || !shouldPlaySoundInOpenChat()) return;
        try {
            String customUri = MessengerSettings.getCustomSoundUri();
            if (customUri != null && !customUri.isEmpty()) {
                MediaPlayer mp = new MediaPlayer();
                if (Build.VERSION.SDK_INT >= 21) {
                    mp.setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build());
                }
                mp.setDataSource(ctx, Uri.parse(customUri));
                mp.setOnCompletionListener(MediaPlayer::release);
                mp.setOnErrorListener((m, w, e) -> { m.release(); return true; });
                mp.prepareAsync();
                mp.setOnPreparedListener(MediaPlayer::start);
                return;
            }
            Uri def = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            if (def != null) {
                Ringtone r = RingtoneManager.getRingtone(ctx, def);
                if (r != null) r.play();
            }
        } catch (Throwable ignored) {}
    }

    // ── 5. Message Action Menu Editor ───────────────────────────────────────

    public static boolean shouldHideMessageActionLabel(String actionLabel) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_ACTION_MENU_EDITOR)) return false;
        return matchesShieldedKeywords(actionLabel, MessengerSettings.getHiddenMsgActionsCsv());
    }

    /**
     * Hooked at return of Messenger's message long-press action list builder ({@code ImmutableList}).
     * Removes any action item whose visible label matches the user's hidden actions list.
     */
    public static Object filterActionImmutableList(Object immList) {
        if (immList == null || !MessengerSettings.isActive(MessengerPatchFeature.X0R_ACTION_MENU_EDITOR)) {
            return immList;
        }
        String csv = MessengerSettings.getHiddenMsgActionsCsv();
        if (csv == null || csv.trim().isEmpty()) return immList;
        if (!(immList instanceof List)) return immList;
        try {
            List<?> orig = (List<?>) immList;
            if (orig.isEmpty()) return immList;
            List<Object> kept = new ArrayList<>(orig.size());
            boolean changed = false;
            for (Object item : orig) {
                if (item != null && matchesShieldedKeywords(item.toString(), csv)) {
                    changed = true;
                    continue;
                }
                kept.add(item);
            }
            if (!changed) return immList;
            Class<?> immCls = app.zaxor.aurora.AuroraReflectCache.findClass(
                    immList.getClass().getClassLoader(), "com.google.common.collect.ImmutableList");
            java.lang.reflect.Method copyOf = app.zaxor.aurora.AuroraReflectCache.findPublicMethod(
                    immCls, "copyOf", java.util.Collection.class);
            if (copyOf == null) return immList;
            return copyOf.invoke(null, kept);
        } catch (Throwable ignored) {
            return immList;
        }
    }

    // ── 6. Batch Chat Select & Restricted Alerts ────────────────────────────

    public static boolean shouldNotifyRestrictedChats() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_BATCH_SELECT_RESTRICTED);
    }

    // ── 7. Live Call Subtitles & Car/MicroG Bridge ──────────────────────────

    public static boolean isCallSubtitlesEnabled() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_CALL_CAPTIONS_BRIDGE);
    }

    public static void attachCallSubtitleButton(final Activity act) {
        if (act == null || act.isFinishing() || act.isDestroyed() || !isCallSubtitlesEnabled()) return;
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                ViewGroup decor = (ViewGroup) act.getWindow().getDecorView();
                if (decor.findViewWithTag(SUBTITLE_BTN_TAG) != null) return;
                float d = act.getResources().getDisplayMetrics().density;
                TextView pill = new TextView(act);
                pill.setTag(SUBTITLE_BTN_TAG);
                pill.setText(MessengerI18n.t("🎙 Phụ đề X0R", "🎙 X0R Captions"));
                pill.setTextColor(0xFFF8FAFC);
                pill.setBackgroundColor(0xCC1E293B);
                pill.setTextSize(12f);
                pill.setPadding((int) (12 * d), (int) (6 * d), (int) (12 * d), (int) (6 * d));
                pill.setOnClickListener(v -> {
                    View ov = decor.findViewWithTag(SUBTITLE_OVERLAY_TAG);
                    if (ov != null) {
                        updateLiveSubtitleOverlay(act, "");
                    } else {
                        updateLiveSubtitleOverlay(act, MessengerI18n.t(
                                "Đang bật khung phụ đề cục bộ X0R...",
                                "X0R on-device call captions active..."));
                    }
                });
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.END);
                lp.topMargin = (int) (56 * d);
                lp.rightMargin = (int) (16 * d);
                decor.addView(pill, lp);
            } catch (Throwable ignored) {}
        });
    }

    public static void updateLiveSubtitleOverlay(final Activity act, final String captionText) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        if (!isCallSubtitlesEnabled()) return;
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                ViewGroup decor = (ViewGroup) act.getWindow().getDecorView();
                View existing = decor.findViewWithTag(SUBTITLE_OVERLAY_TAG);
                if (captionText == null || captionText.trim().isEmpty()) {
                    if (existing != null) decor.removeView(existing);
                    return;
                }
                TextView tv;
                if (existing instanceof TextView) {
                    tv = (TextView) existing;
                } else {
                    float d = act.getResources().getDisplayMetrics().density;
                    tv = new TextView(act);
                    tv.setTag(SUBTITLE_OVERLAY_TAG);
                    tv.setBackgroundColor(0xCC0F172A);
                    tv.setTextColor(0xFFF8FAFC);
                    tv.setTextSize(14f);
                    tv.setGravity(Gravity.CENTER);
                    tv.setPadding((int) (14 * d), (int) (8 * d), (int) (14 * d), (int) (8 * d));
                    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
                    lp.bottomMargin = (int) (96 * d);
                    lp.leftMargin = (int) (20 * d);
                    lp.rightMargin = (int) (20 * d);
                    decor.addView(tv, lp);
                }
                tv.setText("🎙 " + captionText.trim());
            } catch (Throwable ignored) {}
        });
    }

    public static void resetCaches() {
        cachedVipSet = null;
    }

    public static void clearTestState() {
        cachedVipSet = null;
        VIP_LAST_SEEN_MS.clear();
        CONFIRMED_STRANGER_THREADS.clear();
    }
}
