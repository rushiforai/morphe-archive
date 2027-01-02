/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/zalo/src/main/java/app/zaxor/extension/zalo/call/SmartCallShield.java
// Java / Android API 26+ / Smart Stranger & Quiet-Hours Call Shield

package app.zaxor.extension.zalo.call;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.text.InputFilter;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.messages.ZaloWorkQuietSchedule;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.SimpleJson;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;
import app.zaxor.extension.zalo.chat.ConversationMenuRegistry;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * opt-in Smart Stranger &amp; Quiet-Hours Call Shield for Zalo X0R.
 *
 * <p>Defaults strictly to OFF ({@link ZaxorPrefs#CALL_SHIELD_ENABLED}) so incoming calls behave
 * identically to stock Zalo until explicitly enabled. Supports safe ringer muting (auto-restored
 * on call end or after a 45-second failsafe) or native auto-decline, configurable quiet hours
 * (overnight or daytime), VIP whitelist (optionally synced with {@link ZaloWorkQuietSchedule}),
 * explicit caller blocklist, and a capped on-device event log ({@code filesDir/zaxor_call_shield_*.json}).</p>
 */
public final class SmartCallShield {
    private static final String TAG = "SmartCallShield";
    private static final String FILE_PREFIX = "zaxor_call_shield_";
    private static final String ACTION_NOTI_END_CALL = "m.voip.api.action.ACTION_NOTI_END_CALL";

    public static final int MODE_SILENCE = 0;
    public static final int MODE_DECLINE = 1;

    public static final int SCOPE_STRANGERS_ONLY = 0;
    public static final int SCOPE_ALL_NON_VIP = 1;
    public static final int SCOPE_BLOCKLIST_ONLY = 2;

    public static final int DEFAULT_START_HOUR = 22;
    public static final int DEFAULT_END_HOUR = 7;
    public static final int MAX_LIST_ENTRIES = 80;
    public static final int MAX_HISTORY_ENTRIES = 200;
    private static final int MAX_STORE_BYTES = 512 * 1024;
    private static final long RING_RESTORE_FAILSAFE_MS = 45_000L;
    private static final long INCOMING_EVAL_DELAY_MS = 180L;

    public enum Decision {
        ALLOW,
        SILENCE,
        DECLINE
    }

    /** Baked structurally by {@code CallRecordingPatch} (26.12.01 defaults for JVM tests). */
    private static String bakedVoipManagerClass() { return ""; }
    private static String bakedVoipManagerGetter() { return "A"; }
    private static String bakedVoipProfileField() { return "j"; }
    private static String bakedEndCallMethod() { return "N"; }

    private static final Object LOCK = new Object();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-call-shield-io");
        t.setDaemon(true);
        return t;
    });

    private static String cachedAccountSuffix;
    private static ShieldState cachedState;
    private static final Runnable CHECK_INCOMING = () -> evaluateIncomingRuntime(ZaloEnv.appContext(Patch.CALL_RECORDING));
    private static volatile boolean ringMutedByShield;
    private static final Runnable RESTORE_RING_RUNNABLE = () -> restoreRingStream(
        ZaloEnv.appContext(Patch.CALL_RECORDING));

    private SmartCallShield() { }

    public static final class ShieldEvent {
        public final String callerUid;
        public final String callerName;
        public final int action; // MODE_SILENCE or MODE_DECLINE
        public final String reason;
        public final long timestampMs;

        public ShieldEvent(String callerUid, String callerName, int action, String reason, long timestampMs) {
            this.callerUid = safeTrim(callerUid, 64);
            this.callerName = safeTrim(callerName, 128);
            this.action = action == MODE_DECLINE ? MODE_DECLINE : MODE_SILENCE;
            this.reason = safeTrim(reason, 64);
            this.timestampMs = Math.max(0L, timestampMs);
        }
    }

    public static final class ShieldState {
        public final List<String> vips;
        public final List<String> blocked;
        public final List<ShieldEvent> history;

        public ShieldState(List<String> vips, List<String> blocked, List<ShieldEvent> history) {
            this.vips = vips == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(vips));
            this.blocked = blocked == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(blocked));
            this.history = history == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(history));
        }

        public static ShieldState empty() {
            return new ShieldState(Collections.emptyList(), Collections.emptyList(), Collections.emptyList());
        }
    }

    // ==================== Pure-JVM Schedule & Policy Engine ====================

    /**
     * Checks whether {@code hour24} (0..23) falls inside {@code [startHour, endHour)}.
     * Handles overnight spans (e.g. 22 -> 7), daytime spans (e.g. 12 -> 14), and full-day (start == end -> true).
     */
    public static boolean isWithinQuietWindow(int hour24, int startHour, int endHour) {
        int h = ((hour24 % 24) + 24) % 24;
        int s = ((startHour % 24) + 24) % 24;
        int e = ((endHour % 24) + 24) % 24;
        if (s == e) return true;
        if (s < e) {
            return h >= s && h < e;
        }
        return h >= s || h < e;
    }

    /** Formats a quiet-hours window such as {@code 22:00 – 07:00} or {@code 24/7}. */
    public static String formatWindow(boolean quietOnly, int startHour, int endHour) {
        if (!quietOnly) return "24/7";
        int s = ((startHour % 24) + 24) % 24;
        int e = ((endHour % 24) + 24) % 24;
        if (s == e) return "24/7";
        return String.format(Locale.US, "%02d:00 \u2013 %02d:00", s, e);
    }

    /** Matches a caller UID or display name against a VIP/blocklist (exact UID or diacritic-insensitive name). */
    public static boolean matchesIdentityList(String callerUid, String callerName, List<String> list) {
        if (list == null || list.isEmpty()) return false;
        String uid = callerUid == null ? "" : callerUid.trim();
        String normName = CallRecordingIndex.normalizePeerKey(callerName);
        for (String raw : list) {
            if (raw == null) continue;
            String entry = raw.trim();
            if (entry.isEmpty()) continue;
            if (!uid.isEmpty() && uid.equals(entry)) return true;
            String normEntry = CallRecordingIndex.normalizePeerKey(entry);
            if (!normName.isEmpty() && !normEntry.isEmpty()
                    && (normName.equals(normEntry) || normName.contains(normEntry))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Pure deterministic Call Shield evaluator:
     * <ul>
     *   <li>Always returns {@link Decision#ALLOW} when disabled, master-paused, or caller is VIP.</li>
     *   <li>Explicitly blocked callers are always shielded while enabled (even outside quiet hours).</li>
     *   <li>When {@code quietOnly} is true, callers outside the quiet window are allowed.</li>
     *   <li>In {@link #SCOPE_STRANGERS_ONLY}, known friends are allowed and uncertain friend status fails open ({@code ALLOW}).</li>
     *   <li>In {@link #SCOPE_ALL_NON_VIP}, all non-VIP callers in window are shielded with {@code actionMode}.</li>
     * </ul>
     */
    public static Decision evaluate(
            boolean enabled,
            boolean masterPaused,
            boolean quietOnly,
            boolean withinQuiet,
            int scope,
            boolean isVip,
            boolean isExplicitlyBlocked,
            Boolean isKnownFriend,
            int actionMode
    ) {
        if (!enabled || masterPaused) return Decision.ALLOW;
        if (isVip) return Decision.ALLOW;
        Decision shieldAction = actionMode == MODE_DECLINE ? Decision.DECLINE : Decision.SILENCE;
        if (isExplicitlyBlocked) return shieldAction;
        if (scope == SCOPE_BLOCKLIST_ONLY) return Decision.ALLOW;
        if (quietOnly && !withinQuiet) return Decision.ALLOW;
        if (scope == SCOPE_ALL_NON_VIP) {
            return shieldAction;
        }
        // SCOPE_STRANGERS_ONLY: shield confirmed non-friends; fail open when friend status is unknown.
        if (Boolean.FALSE.equals(isKnownFriend)) {
            return shieldAction;
        }
        return Decision.ALLOW;
    }

    // ==================== JSON Persistence ====================

    public static String serializeState(ShieldState state) {
        ShieldState safe = state == null ? ShieldState.empty() : state;
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("v", 1);
        root.put("vips", new ArrayList<Object>(safe.vips));
        root.put("blocked", new ArrayList<Object>(safe.blocked));
        List<Object> hist = new ArrayList<>();
        for (ShieldEvent ev : safe.history) {
            if (ev == null) continue;
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("uid", ev.callerUid);
            m.put("name", ev.callerName);
            m.put("act", ev.action);
            m.put("rsn", ev.reason);
            m.put("ts", ev.timestampMs);
            hist.add(m);
        }
        root.put("history", hist);
        return SimpleJson.stringify(root, false);
    }

    public static ShieldState parseState(String raw) {
        if (raw == null || raw.trim().isEmpty()) return ShieldState.empty();
        try {
            Map<String, Object> root = SimpleJson.parseObject(raw);
            List<String> vips = parseStringList(root.get("vips"), MAX_LIST_ENTRIES);
            List<String> blocked = parseStringList(root.get("blocked"), MAX_LIST_ENTRIES);
            List<ShieldEvent> history = new ArrayList<>();
            Object histObj = root.get("history");
            if (histObj instanceof List) {
                for (Object item : (List<?>) histObj) {
                    if (history.size() >= MAX_HISTORY_ENTRIES) break;
                    if (!(item instanceof Map)) continue;
                    Map<?, ?> m = (Map<?, ?>) item;
                    String uid = strVal(m.get("uid"), 64);
                    String name = strVal(m.get("name"), 128);
                    int act = numInt(m.get("act"), MODE_SILENCE);
                    String rsn = strVal(m.get("rsn"), 64);
                    long ts = numLong(m.get("ts"));
                    history.add(new ShieldEvent(uid, name, act, rsn, ts));
                }
            }
            return new ShieldState(vips, blocked, history);
        } catch (Exception ignored) {
            return ShieldState.empty();
        }
    }

    private static List<String> parseStringList(Object obj, int max) {
        List<String> out = new ArrayList<>();
        if (!(obj instanceof List)) return out;
        for (Object item : (List<?>) obj) {
            if (out.size() >= max) break;
            if (item instanceof String) {
                String clean = safeTrim((String) item, 96);
                if (!clean.isEmpty() && !out.contains(clean)) out.add(clean);
            }
        }
        return out;
    }

    private static String accountSuffix() {
        String acct = ZaloEnv.currentAccount(Patch.CALL_RECORDING);
        return (acct == null || acct.isEmpty()) ? "default" : acct.replaceAll("[^a-zA-Z0-9_-]", "_");
    }

    private static File storeFile(Context context, String suffix) {
        return new File(context.getFilesDir(), FILE_PREFIX + suffix + ".json");
    }

    public static void invalidateCache() {
        synchronized (LOCK) {
            cachedAccountSuffix = null;
            cachedState = null;
        }
    }

    public static ShieldState loadState(Context context) {
        if (context == null) return ShieldState.empty();
        synchronized (LOCK) {
            String suffix = accountSuffix();
            if (suffix.equals(cachedAccountSuffix) && cachedState != null) {
                return cachedState;
            }
            File file = storeFile(context, suffix);
            ShieldState loaded = ShieldState.empty();
            if (file.isFile() && file.length() > 0L && file.length() <= MAX_STORE_BYTES) {
                try (FileInputStream in = new FileInputStream(file)) {
                    byte[] buf = new byte[(int) file.length()];
                    int read = 0;
                    while (read < buf.length) {
                        int n = in.read(buf, read, buf.length - read);
                        if (n < 0) break;
                        read += n;
                    }
                    loaded = parseState(new String(buf, 0, read, StandardCharsets.UTF_8));
                } catch (Exception failure) {
                    ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "load call shield state failed", failure);
                }
            }
            cachedAccountSuffix = suffix;
            cachedState = loaded;
            return loaded;
        }
    }

    public static void addVip(Context context, String entry) {
        String clean = safeTrim(entry, 96);
        if (context == null || clean.isEmpty()) return;
        synchronized (LOCK) {
            ShieldState cur = loadState(context);
            List<String> next = new ArrayList<>(cur.vips);
            if (!next.contains(clean) && next.size() < MAX_LIST_ENTRIES) {
                next.add(clean);
                saveStateLocked(context, new ShieldState(next, cur.blocked, cur.history));
            }
        }
    }

    public static void removeVip(Context context, String entry) {
        if (context == null || entry == null) return;
        synchronized (LOCK) {
            ShieldState cur = loadState(context);
            List<String> next = new ArrayList<>(cur.vips);
            if (next.remove(entry)) {
                saveStateLocked(context, new ShieldState(next, cur.blocked, cur.history));
            }
        }
    }

    public static void addBlocked(Context context, String entry) {
        String clean = safeTrim(entry, 96);
        if (context == null || clean.isEmpty()) return;
        synchronized (LOCK) {
            ShieldState cur = loadState(context);
            List<String> next = new ArrayList<>(cur.blocked);
            if (!next.contains(clean) && next.size() < MAX_LIST_ENTRIES) {
                next.add(clean);
                saveStateLocked(context, new ShieldState(cur.vips, next, cur.history));
            }
        }
    }

    public static void removeBlocked(Context context, String entry) {
        if (context == null || entry == null) return;
        synchronized (LOCK) {
            ShieldState cur = loadState(context);
            List<String> next = new ArrayList<>(cur.blocked);
            if (next.remove(entry)) {
                saveStateLocked(context, new ShieldState(cur.vips, next, cur.history));
            }
        }
    }

    public static final int MENU_ITEM_ID = 0x5A584342; // "ZXCB"

    /** Blocks or unblocks one person; an off shield is switched on for the blocklist only. */
    static boolean toggleBlocked(Context context, String uid) {
        if (loadState(context).blocked.contains(uid)
                && ZaxorPrefs.bool(context, ZaxorPrefs.CALL_SHIELD_ENABLED, false)) {
            removeBlocked(context, uid);
            return false;
        }
        addBlocked(context, uid);
        if (!ZaxorPrefs.bool(context, ZaxorPrefs.CALL_SHIELD_ENABLED, false)) {
            ZaxorPrefs.of(context).edit()
                .putBoolean(ZaxorPrefs.CALL_SHIELD_ENABLED, true)
                .putInt(ZaxorPrefs.CALL_SHIELD_SCOPE, SCOPE_BLOCKLIST_ONLY)
                .apply();
        }
        return true;
    }

    /** Called by {@code ConversationMenuRegistry} when CallRecordingPatch is applied. */
    public static void registerConversationMenu() {
        ConversationMenuRegistry.register(new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, String convId, Object row) {
                if (!convId.matches("[1-9][0-9]*")) return; // one-to-one chats only
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.CALL_RECORDING, context);
                    boolean blocked = ZaxorPrefs.bool(context, ZaxorPrefs.CALL_SHIELD_ENABLED, false)
                        && loadState(context).blocked.contains(convId);
                    items.add(ConversationMenuRegistry.createItem(menuView, MENU_ITEM_ID,
                        ZaloUi.zdsIcon(context, "call", ZaloUi.isDarkMode(context, null)),
                        blocked ? (vi ? "Bỏ chặn cuộc gọi" : "Unblock calls")
                            : (vi ? "Chặn cuộc gọi" : "Block calls")));
                } catch (Exception failure) {
                    ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "append conv menu failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, String convId, Object row) {
                if (itemId != MENU_ITEM_ID) return false;
                boolean vi = ZaloEnv.isVietnamese(Patch.CALL_RECORDING, context);
                boolean blocked = toggleBlocked(context, convId);
                Toast.makeText(context, blocked
                    ? (vi ? "Đã chặn: cuộc gọi của người này sẽ không đổ chuông" : "Blocked: their calls will not ring")
                    : (vi ? "Đã bỏ chặn cuộc gọi" : "Calls unblocked"), Toast.LENGTH_SHORT).show();
                return true;
            }
        });
    }

    public static void recordEvent(Context context, String uid, String name, int action, String reason) {
        if (context == null) return;
        ShieldEvent ev = new ShieldEvent(uid, name, action, reason, System.currentTimeMillis());
        synchronized (LOCK) {
            ShieldState cur = loadState(context);
            List<ShieldEvent> next = new ArrayList<>(cur.history.size() + 1);
            next.add(ev);
            for (int i = 0; i < cur.history.size() && next.size() < MAX_HISTORY_ENTRIES; i++) {
                next.add(cur.history.get(i));
            }
            saveStateLocked(context, new ShieldState(cur.vips, cur.blocked, next));
        }
    }

    public static void clearHistory(Context context) {
        if (context == null) return;
        synchronized (LOCK) {
            ShieldState cur = loadState(context);
            saveStateLocked(context, new ShieldState(cur.vips, cur.blocked, Collections.emptyList()));
        }
    }

    private static void saveStateLocked(Context context, ShieldState state) {
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        String suffix = accountSuffix();
        cachedAccountSuffix = suffix;
        cachedState = state;
        final byte[] encoded = serializeState(state).getBytes(StandardCharsets.UTF_8);
        IO.execute(() -> writeAtomically(storeFile(app, suffix), encoded));
    }

    private static void writeAtomically(File target, byte[] bytes) {
        File parent = target.getParentFile();
        if (parent != null && !parent.isDirectory()) {
            //noinspection ResultOfMethodCallIgnored
            parent.mkdirs();
        }
        File tmp = new File(parent, target.getName() + ".tmp");
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            out.write(bytes);
            out.getFD().sync();
        } catch (Exception failure) {
            ZaxorLog.w(Patch.CALL_RECORDING, TAG, "write call shield temp failed", failure);
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
            return;
        }
        if (!tmp.renameTo(target)) {
            try (FileOutputStream out = new FileOutputStream(target)) {
                out.write(bytes);
            } catch (Exception ignored) { }
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
        }
    }

    // ==================== Runtime Incoming-Call Execution ====================

    private static final Runnable ANNOUNCE_INCOMING = () -> announceCallerNameRuntime(ZaloEnv.appContext(Patch.CALL_RECORDING));
    private static volatile TextToSpeech callerTts;

    /** Called by {@link CallRecorder#onIncomingCall()}; evaluates asynchronously after Zalo populates call model. */
    public static void onIncomingCallDetected() {
        Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
        if (context == null || ZaxorPrefs.isMasterPaused(context)) return;
        if (ZaxorPrefs.bool(context, ZaxorPrefs.CALL_ANNOUNCE_CALLER, false)) {
            MAIN.removeCallbacks(ANNOUNCE_INCOMING);
            MAIN.postDelayed(ANNOUNCE_INCOMING, 650L);
        }
        if (!ZaxorPrefs.bool(context, ZaxorPrefs.CALL_SHIELD_ENABLED, false)) return;
        MAIN.removeCallbacks(CHECK_INCOMING);
        MAIN.postDelayed(CHECK_INCOMING, INCOMING_EVAL_DELAY_MS);
    }

    /** Called by {@link CallRecorder#onCallState(int)} / {@link CallRecorder#onCallEnded()} to restore ring audio. */
    public static void onCallTerminatedOrAnswered() {
        MAIN.removeCallbacks(CHECK_INCOMING);
        MAIN.removeCallbacks(ANNOUNCE_INCOMING);
        stopCallerTts();
        if (ringMutedByShield) {
            restoreRingStream(ZaloEnv.appContext(Patch.CALL_RECORDING));
        }
    }

    private static void stopCallerTts() {
        TextToSpeech tts = callerTts;
        if (tts != null) {
            try {
                tts.stop();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void announceCallerNameRuntime(Context context) {
        try {
            if (context == null || ZaxorPrefs.isMasterPaused(context)) return;
            if (!ZaxorPrefs.bool(context, ZaxorPrefs.CALL_ANNOUNCE_CALLER, false)) return;
            String callerName = CallRecorder.currentCallerNameSafe(context);
            if (callerName == null || callerName.trim().isEmpty()) return;
            final boolean vi = "vi".equalsIgnoreCase(Locale.getDefault().getLanguage());
            final String phrase = (vi ? "Cuộc gọi đến từ " : "Incoming call from ") + callerName.trim();
            final Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            if (callerTts == null) {
                final TextToSpeech[] holder = new TextToSpeech[1];
                holder[0] = new TextToSpeech(appCtx, status -> {
                    if (status == TextToSpeech.SUCCESS && holder[0] != null) {
                        callerTts = holder[0];
                        try {
                            holder[0].setLanguage(vi ? new Locale("vi", "VN") : Locale.getDefault());
                            holder[0].speak(phrase, TextToSpeech.QUEUE_FLUSH, null, "zaxor_caller_tts");
                        } catch (Throwable ignored) {
                        }
                    }
                });
            } else {
                callerTts.setLanguage(vi ? new Locale("vi", "VN") : Locale.getDefault());
                callerTts.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, "zaxor_caller_tts");
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "caller name TTS failed", failure);
        }
    }

    private static void evaluateIncomingRuntime(Context context) {
        try {
            if (context == null || ZaxorPrefs.isMasterPaused(context)) return;
            boolean enabled = ZaxorPrefs.bool(context, ZaxorPrefs.CALL_SHIELD_ENABLED, false);
            if (!enabled) return;

            long uidNum = CallRecorder.currentPeerUidSafe();
            String callerUid = uidNum > 0L ? String.valueOf(uidNum) : "";
            String callerName = CallRecorder.currentCallerNameSafe(context);
            Boolean isKnownFriend = probeIncomingCallerFriendStatus();

            ShieldState state = loadState(context);
            List<String> mergedVips = new ArrayList<>(state.vips);
            if (ZaxorPrefs.bool(context, ZaxorPrefs.CALL_SHIELD_SHARE_QUIET_VIPS, true)) {
                mergedVips.addAll(ZaloWorkQuietSchedule.load(context).vipSenders);
            }
            boolean isVip = matchesIdentityList(callerUid, callerName, mergedVips);
            int scope = ZaxorPrefs.integer(context, ZaxorPrefs.CALL_SHIELD_SCOPE, SCOPE_ALL_NON_VIP);
            List<String> combinedBlocked = new ArrayList<>(state.blocked);
            if (ZaxorPrefs.bool(context, ZaxorPrefs.SYNC_BLOCKED_CONTACTS, false)) {
                combinedBlocked.addAll(app.zaxor.extension.zalo.messages.NotificationRules.load(context).blockSenders);
            }
            boolean isBlocked = scope == SCOPE_BLOCKLIST_ONLY
                ? selected(callerUid, callerName, combinedBlocked)
                : matchesIdentityList(callerUid, callerName, combinedBlocked);

            boolean quietOnly = ZaxorPrefs.bool(context, ZaxorPrefs.CALL_SHIELD_QUIET_ONLY, true);
            int startH = ZaxorPrefs.integer(context, ZaxorPrefs.CALL_SHIELD_START_HOUR, DEFAULT_START_HOUR);
            int endH = ZaxorPrefs.integer(context, ZaxorPrefs.CALL_SHIELD_END_HOUR, DEFAULT_END_HOUR);
            int nowHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
            boolean withinQuiet = isWithinQuietWindow(nowHour, startH, endH);
            int mode = ZaxorPrefs.integer(context, ZaxorPrefs.CALL_SHIELD_MODE, MODE_SILENCE);

            Decision decision = evaluate(enabled, false, quietOnly, withinQuiet, scope,
                isVip, isBlocked, isKnownFriend, mode);
            if (decision == Decision.ALLOW) return;

            String reason = isBlocked ? "blocked_list"
                : (scope == SCOPE_STRANGERS_ONLY ? "stranger" : (quietOnly ? "quiet_hours" : "non_vip"));
            int appliedAction = MODE_SILENCE;
            if (decision == Decision.DECLINE && tryDeclineIncomingCall(context)) {
                appliedAction = MODE_DECLINE;
            } else {
                muteRingStreamTemporarily(context);
            }
            recordEvent(context, callerUid, callerName, appliedAction, reason);
            ZaxorLog.i(Patch.CALL_RECORDING, TAG,
                "shielded incoming call action=" + (appliedAction == MODE_DECLINE ? "decline" : "silence")
                    + " reason=" + reason);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "incoming call shield eval failed", failure);
        }
    }

    /** Safely probes Zalo's VoIP manager ContactProfile for Official Account / stranger status; returns null if unsure. */
    private static Boolean probeIncomingCallerFriendStatus() {
        try {
            Class<?> mgrCls = ZaloReflectCache.findClass(bakedVoipManagerClass());
            if (mgrCls == null) return null;
            Method getInst = ZaloReflectCache.findPublicMethod(mgrCls, bakedVoipManagerGetter(), boolean.class);
            if (getInst == null) return null;
            Object mgr = getInst.invoke(null, Boolean.FALSE);
            if (mgr == null) return null;
            Field profileField = ZaloReflectCache.findPublicField(mgrCls, bakedVoipProfileField());
            Object profile = profileField == null ? null : profileField.get(mgr);
            if (profile == null) return null;
            // Official Account callers are never personal friends.
            Method isOa = ZaloReflectCache.findPublicMethod(profile.getClass(), "F2");
            if (isOa != null && Boolean.TRUE.equals(isOa.invoke(profile))) {
                return Boolean.FALSE;
            }
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static boolean selected(String uid, String name, List<String> list) {
        if (list == null) return false;
        for (String raw : list) {
            if (raw == null || raw.trim().isEmpty()) continue;
            String key = raw.trim();
            if (key.matches("[0-9]+")) {
                if (!"0".equals(key) && key.equals(uid)) return true;
            } else if (name != null && key.equalsIgnoreCase(name.trim())) return true;
        }
        return false;
    }

    private static void muteRingStreamTemporarily(Context context) {
        if (context == null) return;
        try {
            AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (am == null || am.isStreamMute(AudioManager.STREAM_RING)
                    || am.getRingerMode() != AudioManager.RINGER_MODE_NORMAL) return;
            am.adjustStreamVolume(AudioManager.STREAM_RING, AudioManager.ADJUST_MUTE, 0);
            ringMutedByShield = true;
            MAIN.removeCallbacks(RESTORE_RING_RUNNABLE);
            MAIN.postDelayed(RESTORE_RING_RUNNABLE, RING_RESTORE_FAILSAFE_MS);
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "ring mute unavailable", failure);
        }
    }

    private static void restoreRingStream(Context context) {
        MAIN.removeCallbacks(RESTORE_RING_RUNNABLE);
        if (!ringMutedByShield) return;
        ringMutedByShield = false;
        if (context == null) return;
        try {
            AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (am != null && am.isStreamMute(AudioManager.STREAM_RING)) {
                am.adjustStreamVolume(AudioManager.STREAM_RING, AudioManager.ADJUST_UNMUTE, 0);
            }
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "ring unmute failed", failure);
        }
    }

    private static boolean tryDeclineIncomingCall(Context context) {
        if (context == null) return false;
        try {
            Class<?> mgrCls = ZaloReflectCache.findClass(bakedVoipManagerClass());
            if (mgrCls == null) return false;
            Method getInst = ZaloReflectCache.findPublicMethod(mgrCls, bakedVoipManagerGetter(), boolean.class);
            Object mgr = getInst != null ? getInst.invoke(null, Boolean.FALSE) : null;
            if (mgr == null) return false;
            Method endMethod = ZaloReflectCache.findMethod(mgrCls, bakedEndCallMethod(), Context.class, Intent.class);
            if (endMethod == null) return false;
            endMethod.invoke(mgr, context, new Intent(ACTION_NOTI_END_CALL));
            return true;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "native decline unavailable, falling back to silence", failure);
            return false;
        }
    }

    // ==================== Settings Summary & Interactive UI ====================

    public static String summary(Context context, boolean vi) {
        if (context == null) return vi ? "Đang tắt" : "Off";
        SharedPreferences prefs = ZaxorPrefs.of(context);
        boolean on = prefs.getBoolean(ZaxorPrefs.CALL_SHIELD_ENABLED, false);
        if (!on) {
            return vi ? "Đang tắt · Chặn / tắt chuông cuộc gọi lạ & giờ nghỉ (trừ VIP)"
                : "Off · Silence or decline stranger & off-hours calls (VIP bypass)";
        }
        int mode = prefs.getInt(ZaxorPrefs.CALL_SHIELD_MODE, MODE_SILENCE);
        boolean quietOnly = prefs.getBoolean(ZaxorPrefs.CALL_SHIELD_QUIET_ONLY, true);
        int startH = prefs.getInt(ZaxorPrefs.CALL_SHIELD_START_HOUR, DEFAULT_START_HOUR);
        int endH = prefs.getInt(ZaxorPrefs.CALL_SHIELD_END_HOUR, DEFAULT_END_HOUR);
        ShieldState st = loadState(context);
        String modeTxt = mode == MODE_DECLINE
            ? (vi ? "Từ chối" : "Decline")
            : (vi ? "Tắt chuông" : "Silence");
        return (vi ? "Đang BẬT · " : "ON · ") + modeTxt + " · " + (prefs.getInt(ZaxorPrefs.CALL_SHIELD_SCOPE, SCOPE_ALL_NON_VIP) == SCOPE_BLOCKLIST_ONLY
                ? (vi ? "Chỉ danh sách chặn" : "Blocklist only") : formatWindow(quietOnly, startH, endH))
            + " · " + st.vips.size() + " VIP";
    }

    /** Full-screen Aurora X0R settings studio for Smart Call Shield. */
    public static void showSettingsPage(Context context, boolean darkMode, boolean vi, Runnable onChanged) {
        if (context == null) return;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        Dialog page = ZaloUi.page(context,
            vi ? "Lá chắn cuộc gọi lạ & Giờ nghỉ" : "Smart Call Shield & Quiet Hours", darkMode);
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zaxor-list");
        if (list == null) return;

        Runnable notifyChanged = () -> {
            if (onChanged != null) onChanged.run();
        };

        // Master toggle
        ZaloUi.toggleRow(list, context,
            vi ? "Bật Lá chắn cuộc gọi thông minh" : "Enable Smart Call Shield", "shield",
            prefs.getBoolean(ZaxorPrefs.CALL_SHIELD_ENABLED, false), darkMode, (btn, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.CALL_SHIELD_ENABLED, checked).apply();
                notifyChanged.run();
            });

        // Action mode row
        String modeTitle = vi ? "Hành động khi kích hoạt lá chắn" : "Shield action mode";
        View modeRow = ZaloUi.row(context, modeTitle, ZaloUi.zdsIcon(context, "call", darkMode), true, darkMode, null);
        TextView modeLabel = ZaloUi.rowTitle(modeRow);
        Runnable refreshMode = () -> {
            int m = prefs.getInt(ZaxorPrefs.CALL_SHIELD_MODE, MODE_SILENCE);
            ZaloUi.setRowNote(modeLabel, modeTitle,
                m == MODE_DECLINE
                    ? (vi ? "Tự động từ chối cuộc gọi" : "Auto-decline incoming call")
                    : (vi ? "Tạm tắt chuông toàn máy (mặc định)" : "Temporarily mute device ringer (default)"),
                darkMode);
        };
        refreshMode.run();
        modeRow.setOnClickListener(v -> {
            int cur = prefs.getInt(ZaxorPrefs.CALL_SHIELD_MODE, MODE_SILENCE);
            String[] opts = vi
                ? new String[] { "Tạm tắt chuông toàn máy", "Tự động từ chối cuộc gọi" }
                : new String[] { "Temporarily mute device ringer", "Auto-decline incoming call" };
            new AlertDialog.Builder(context, dialogTheme(darkMode))
                .setTitle(modeTitle)
                .setSingleChoiceItems(opts, cur == MODE_DECLINE ? 1 : 0, (dlg, which) -> {
                    prefs.edit().putInt(ZaxorPrefs.CALL_SHIELD_MODE, which == 1 ? MODE_DECLINE : MODE_SILENCE).apply();
                    refreshMode.run();
                    notifyChanged.run();
                    dlg.dismiss();
                })
                .show();
        });
        list.addView(modeRow);

        // Scope row
        String scopeTitle = vi ? "Phạm vi cuộc gọi bị chắn" : "Protected caller scope";
        View scopeRow = ZaloUi.row(context, scopeTitle, ZaloUi.zdsIcon(context, "group", darkMode), true, darkMode, null);
        TextView scopeLabel = ZaloUi.rowTitle(scopeRow);
        String schedTitle = vi ? "Khung giờ yên tĩnh" : "Quiet-hours schedule";
        View schedRow = ZaloUi.row(context, schedTitle, ZaloUi.zdsIcon(context, "history", darkMode), true, darkMode, null);
        Runnable refreshScope = () -> {
            int s = prefs.getInt(ZaxorPrefs.CALL_SHIELD_SCOPE, SCOPE_ALL_NON_VIP);
            schedRow.setVisibility(s == SCOPE_BLOCKLIST_ONLY ? View.GONE : View.VISIBLE);
            ZaloUi.setRowNote(scopeLabel, scopeTitle,
                s == SCOPE_BLOCKLIST_ONLY ? (vi ? "Chỉ danh sách chặn · cả ngày, trừ VIP" : "Blocklist only · all day except VIPs")
                : s == SCOPE_STRANGERS_ONLY
                    ? (vi ? "Chỉ người lạ / OA / danh sách chặn" : "Strangers / OAs / Blocklist only")
                    : (vi ? "Tất cả cuộc gọi ngoài danh sách VIP" : "All non-VIP callers during schedule"),
                darkMode);
        };
        refreshScope.run();
        scopeRow.setOnClickListener(v -> {
            int cur = prefs.getInt(ZaxorPrefs.CALL_SHIELD_SCOPE, SCOPE_ALL_NON_VIP);
            String[] opts = vi
                ? new String[] { "Chỉ người lạ / OA / danh sách chặn", "Tất cả cuộc gọi ngoài danh sách VIP", "Chỉ danh sách chặn" }
                : new String[] { "Strangers / OAs / Blocklist only", "All non-VIP callers during schedule", "Blocklist only" };
            new AlertDialog.Builder(context, dialogTheme(darkMode))
                .setTitle(scopeTitle)
                .setSingleChoiceItems(opts, cur >= 0 && cur < opts.length ? cur : SCOPE_ALL_NON_VIP, (dlg, which) -> {
                    prefs.edit().putInt(ZaxorPrefs.CALL_SHIELD_SCOPE,
                        which).apply();
                    refreshScope.run();
                    notifyChanged.run();
                    dlg.dismiss();
                })
                .show();
        });
        list.addView(scopeRow);

        // Quiet schedule preset row
        TextView schedLabel = ZaloUi.rowTitle(schedRow);
        Runnable refreshSched = () -> {
            boolean qo = prefs.getBoolean(ZaxorPrefs.CALL_SHIELD_QUIET_ONLY, true);
            int s = prefs.getInt(ZaxorPrefs.CALL_SHIELD_START_HOUR, DEFAULT_START_HOUR);
            int e = prefs.getInt(ZaxorPrefs.CALL_SHIELD_END_HOUR, DEFAULT_END_HOUR);
            ZaloUi.setRowNote(schedLabel, schedTitle,
                qo ? (vi ? "Chỉ kích hoạt khung giờ " : "Active during ") + formatWindow(true, s, e)
                    : (vi ? "Luôn bật 24/7 (trừ danh sách VIP)" : "Always active 24/7 (VIPs bypass)"),
                darkMode);
        };
        refreshSched.run();
        schedRow.setOnClickListener(v -> {
            String[] presets = vi
                ? new String[] { "Ngủ đêm (22:00 – 07:00)", "Ngoài giờ làm (19:00 – 07:30)",
                    "Nghỉ trưa (12:00 – 14:00)", "Luôn bật cả ngày (24/7)" }
                : new String[] { "Night sleep (22:00 – 07:00)", "After work (19:00 – 07:30)",
                    "Lunch nap (12:00 – 14:00)", "Always active (24/7)" };
            new AlertDialog.Builder(context, dialogTheme(darkMode))
                .setTitle(schedTitle)
                .setItems(presets, (dlg, which) -> {
                    SharedPreferences.Editor ed = prefs.edit();
                    if (which == 0) {
                        ed.putBoolean(ZaxorPrefs.CALL_SHIELD_QUIET_ONLY, true)
                            .putInt(ZaxorPrefs.CALL_SHIELD_START_HOUR, 22)
                            .putInt(ZaxorPrefs.CALL_SHIELD_END_HOUR, 7);
                    } else if (which == 1) {
                        ed.putBoolean(ZaxorPrefs.CALL_SHIELD_QUIET_ONLY, true)
                            .putInt(ZaxorPrefs.CALL_SHIELD_START_HOUR, 19)
                            .putInt(ZaxorPrefs.CALL_SHIELD_END_HOUR, 8);
                    } else if (which == 2) {
                        ed.putBoolean(ZaxorPrefs.CALL_SHIELD_QUIET_ONLY, true)
                            .putInt(ZaxorPrefs.CALL_SHIELD_START_HOUR, 12)
                            .putInt(ZaxorPrefs.CALL_SHIELD_END_HOUR, 14);
                    } else {
                        ed.putBoolean(ZaxorPrefs.CALL_SHIELD_QUIET_ONLY, false);
                    }
                    ed.apply();
                    refreshSched.run();
                    notifyChanged.run();
                })
                .show();
        });
        list.addView(schedRow);

        // Share VIPs with Work Quiet Schedule
        ZaloUi.toggleRow(list, context,
            vi ? "Dùng chung danh sách VIP với Lịch Giờ Nghỉ" : "Share VIPs with Work Quiet Schedule", "star",
            prefs.getBoolean(ZaxorPrefs.CALL_SHIELD_SHARE_QUIET_VIPS, true), darkMode, (btn, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.CALL_SHIELD_SHARE_QUIET_VIPS, checked).apply();
                notifyChanged.run();
            });

        // VIP whitelist & Blocklist managers
        String vipTitle = vi ? "Danh sách VIP luôn đổ chuông" : "VIP Whitelist (always ring)";
        View vipRow = ZaloUi.row(context, vipTitle, ZaloUi.zdsIcon(context, "star", darkMode), true, darkMode, null);
        TextView vipLabel = ZaloUi.rowTitle(vipRow);

        String blkTitle = vi ? "Danh sách số / tên luôn bị chắn" : "Blocked Callers List";
        View blkRow = ZaloUi.row(context, blkTitle, ZaloUi.zdsIcon(context, "delete", darkMode), true, darkMode, null);
        TextView blkLabel = ZaloUi.rowTitle(blkRow);

        LinearLayout historyContainer = new LinearLayout(context);
        historyContainer.setOrientation(LinearLayout.VERTICAL);

        Runnable[] refreshLists = { null };
        refreshLists[0] = () -> {
            ShieldState st = loadState(context);
            ZaloUi.setRowNote(vipLabel, vipTitle,
                vi ? (st.vips.size() + " liên hệ VIP · Chạm để thêm/xóa")
                    : (st.vips.size() + " VIP contacts · Tap to add/remove"), darkMode);
            ZaloUi.setRowNote(blkLabel, blkTitle,
                vi ? (st.blocked.size() + " mục luôn bị chắn · Chạm để quản lý")
                    : (st.blocked.size() + " blocked entries · Tap to manage"), darkMode);
            renderHistorySection(context, historyContainer, st.history, darkMode, vi, () -> {
                clearHistory(context);
                refreshLists[0].run();
            });
            notifyChanged.run();
        };

        vipRow.setOnClickListener(v -> showListManagerDialog(context, darkMode, vi, true, refreshLists[0]));
        blkRow.setOnClickListener(v -> showListManagerDialog(context, darkMode, vi, false, refreshLists[0]));
        list.addView(vipRow);
        list.addView(blkRow);
        list.addView(historyContainer);

        refreshLists[0].run();
        page.show();
        if (page.getWindow() != null) {
            page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
    }

    private static void showListManagerDialog(
            Context context, boolean darkMode, boolean vi, boolean isVip, Runnable onUpdated) {
        ShieldState st = loadState(context);
        List<String> items = isVip ? st.vips : st.blocked;
        String title = isVip
            ? (vi ? "Danh sách VIP luôn đổ chuông" : "VIP Whitelist")
            : (vi ? "Danh sách luôn bị chắn" : "Blocked Callers");
        String[] display = new String[items.size() + 1];
        display[0] = isVip
            ? (vi ? "+ Thêm tên hoặc UID vào VIP" : "+ Add name or UID to VIP")
            : (vi ? "+ Thêm tên hoặc UID cần chắn" : "+ Add name or UID to block");
        for (int i = 0; i < items.size(); i++) {
            display[i + 1] = "\u2715  " + items.get(i);
        }
        new AlertDialog.Builder(context, dialogTheme(darkMode))
            .setTitle(title)
            .setItems(display, (dlg, which) -> {
                if (which == 0) {
                    EditText input = new EditText(context);
                    input.setSingleLine(true);
                    input.setFilters(new InputFilter[] { new InputFilter.LengthFilter(96) });
                    input.setHint(vi ? "Nhập tên hiển thị hoặc UID Zalo..." : "Enter caller name or Zalo UID...");
                    new AlertDialog.Builder(context, dialogTheme(darkMode))
                        .setTitle(display[0])
                        .setView(input)
                        .setPositiveButton(vi ? "Thêm" : "Add", (d2, w2) -> {
                            String val = input.getText() == null ? "" : input.getText().toString().trim();
                            if (!val.isEmpty()) {
                                if (isVip) addVip(context, val);
                                else addBlocked(context, val);
                                if (onUpdated != null) onUpdated.run();
                            }
                        })
                        .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                        .show();
                } else {
                    String target = items.get(which - 1);
                    if (isVip) removeVip(context, target);
                    else removeBlocked(context, target);
                    Toast.makeText(context, (vi ? "Đã xóa: " : "Removed: ") + target, Toast.LENGTH_SHORT).show();
                    if (onUpdated != null) onUpdated.run();
                }
            })
            .setNegativeButton(vi ? "Đóng" : "Close", null)
            .show();
    }

    private static void renderHistorySection(
            Context context,
            LinearLayout container,
            List<ShieldEvent> history,
            boolean darkMode,
            boolean vi,
            Runnable onClear
    ) {
        container.removeAllViews();
        LinearLayout hdrRow = new LinearLayout(context);
        hdrRow.setOrientation(LinearLayout.HORIZONTAL);
        hdrRow.setGravity(Gravity.CENTER_VERTICAL);
        hdrRow.setPadding(ZaloUi.px(context, 16), ZaloUi.px(context, 14),
            ZaloUi.px(context, 16), ZaloUi.px(context, 6));

        TextView hdr = new TextView(context);
        hdr.setText((vi ? "Nhật ký cuộc gọi đã chắn" : "Shielded Call Log") + " (" + history.size() + ")");
        hdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        hdr.setTypeface(Typeface.DEFAULT_BOLD);
        hdr.setTextColor(ZaloUi.groupColor(darkMode));
        hdrRow.addView(hdr, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (!history.isEmpty()) {
            TextView clearBtn = new TextView(context);
            clearBtn.setText(vi ? "Xóa nhật ký" : "Clear log");
            clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            clearBtn.setTypeface(Typeface.DEFAULT_BOLD);
            clearBtn.setTextColor(darkMode ? 0xFFFF7B8B : 0xFFC81E32);
            clearBtn.setOnClickListener(v -> onClear.run());
            hdrRow.addView(clearBtn);
        }
        container.addView(hdrRow);

        if (history.isEmpty()) {
            TextView empty = ZaloUi.text(context,
                vi ? "Chưa có cuộc gọi nào bị lá chắn xử lý." : "No incoming calls shielded yet.", darkMode);
            empty.setTextColor(ZaloUi.secondaryText(darkMode));
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            empty.setPadding(ZaloUi.px(context, 16), ZaloUi.px(context, 8),
                ZaloUi.px(context, 16), ZaloUi.px(context, 16));
            container.addView(empty);
            return;
        }

        SimpleDateFormat fmt = new SimpleDateFormat("HH:mm · dd/MM/yyyy", Locale.getDefault());
        int shown = Math.min(history.size(), 50);
        for (int i = 0; i < shown; i++) {
            ShieldEvent ev = history.get(i);
            LinearLayout card = new LinearLayout(context);
            card.setOrientation(LinearLayout.VERTICAL);
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(ZaloUi.px(context, 11));
            bg.setColor(darkMode ? 0xFF1A1E26 : 0xFFF7F9FC);
            bg.setStroke(ZaloUi.px(context, 1), darkMode ? 0xFF2B313D : 0xFFE3E8F0);
            card.setBackground(bg);
            card.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 9),
                ZaloUi.px(context, 12), ZaloUi.px(context, 9));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(ZaloUi.px(context, 16), ZaloUi.px(context, 3), ZaloUi.px(context, 16), ZaloUi.px(context, 4));

            String who = !ev.callerName.isEmpty() ? ev.callerName
                : (!ev.callerUid.isEmpty() ? ("UID " + ev.callerUid) : (vi ? "Người gọi ẩn danh" : "Unknown caller"));
            TextView t = new TextView(context);
            t.setText(who);
            t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            t.setTypeface(Typeface.DEFAULT_BOLD);
            t.setTextColor(ZaloUi.primaryText(context, darkMode));
            card.addView(t);

            String actLbl = ev.action == MODE_DECLINE
                ? (vi ? "Đã từ chối" : "Declined")
                : (vi ? "Đã tắt chuông" : "Silenced");
            TextView sub = new TextView(context);
            sub.setText(actLbl + " · " + fmt.format(new Date(ev.timestampMs)));
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            sub.setTextColor(ZaloUi.secondaryText(darkMode));
            card.addView(sub);
            container.addView(card, lp);
        }
    }

    private static int dialogTheme(boolean darkMode) {
        return darkMode
            ? android.R.style.Theme_DeviceDefault_Dialog_Alert
            : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
    }

    private static String safeTrim(String raw, int maxLen) {
        if (raw == null) return "";
        String s = raw.trim();
        return s.length() > maxLen ? s.substring(0, maxLen) : s;
    }

    private static String strVal(Object v, int maxLen) {
        return v instanceof String ? safeTrim((String) v, maxLen) : "";
    }

    private static int numInt(Object v, int fallback) {
        return v instanceof Number ? ((Number) v).intValue() : fallback;
    }

    private static long numLong(Object v) {
        return v instanceof Number ? Math.max(0L, ((Number) v).longValue()) : 0L;
    }
}
