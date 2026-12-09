// extensions/whatsapp/src/main/java/app/zaxor/extension/whatsapp/WhatsAppWaveVHelpers.java
// Java / Android API 26+ / 12 Wave V Non-Root UX, Safety Guard, Privacy Hygiene & Accessibility Engines for WhatsApp X0R

package app.zaxor.extension.whatsapp;

import android.app.Activity;
import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Display;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@SuppressWarnings("unused")
public final class WhatsAppWaveVHelpers {

    private static final String PREFS_NAME = "zaxor_whatsapp_wavev";
    private static final String KEY_SLASH_TEMPLATES = "wa_wavev_slash_templates_json";
    private static final String KEY_BACK_GUARD_WINDOW_MS = "wa_wavev_back_guard_window_ms";

    private static final long CALL_CONFIRM_WINDOW_MS = 4000L;
    private static final long STATUS_CONFIRM_WINDOW_MS = 5000L;
    private static final int DEFAULT_BACK_GUARD_WINDOW_MS = 2200;
    private static final int MAX_SLASH_TEMPLATES = 40;
    private static final int MAX_JSON_BYTES = 32 * 1024;
    public static final int MAX_JPEG_BYTES = 32 * 1024 * 1024;
    private static final double WCAG_AA_CONTRAST_RATIO = 4.5;

    // Application-safe tag keys (top byte 0x5A >= 2, never colliding with android or app resource IDs)
    private static final int TAG_ORIG_VISIBILITY = ('Z' << 24) | ('X' << 16) | 0x0101;
    private static final int TAG_ORIG_TEXT_COLORS = ('Z' << 24) | ('X' << 16) | 0x0102;
    private static final int TAG_QUICK_REPLY_WATCHER = ('Z' << 24) | ('X' << 16) | 0x0103;
    private static final String OWNER_CHANNELS = "channels";
    private static final String OWNER_META_AI = "meta_ai";

    private static final int DARK_SURFACE_RGB = 0x111B21;
    private static final int LIGHT_SURFACE_RGB = 0xFFFFFF;
    private static final int DARK_HIGH_CONTRAST_TS = 0xFFF2F5F7;
    private static final int LIGHT_HIGH_CONTRAST_TS = 0xFF1C252C;

    private static final Set<String> EXTENDED_TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "utm_id",
            "utm_reader", "utm_name", "utm_cid", "fbclid", "igshid", "igsh", "gclid", "dclid",
            "gbraid", "wbraid", "msclkid", "mc_eid", "mc_cid", "si", "feature", "pp", "ref",
            "ref_src", "ref_url", "spm", "s", "t", "share_id", "source", "ved", "ei",
            "_hsenc", "_hsmi", "yclid", "wickedid", "oly_anon_id", "oly_enc_id", "mkt_tok"
    ));

    private static final Pattern URL_IN_TEXT_RE = Pattern.compile("https?://[^\\s<>\"'\\)\\]]+");
    private static final Pattern TIMESTAMP_TEXT_RE = Pattern.compile("^\\d{1,2}:\\d{2}(\\s?[APap][Mm])?$");

    private static final Set<Window> OWNED_CALL_KEEP_ON = Collections.newSetFromMap(new WeakHashMap<>());
    private static final WeakHashMap<Window, SavedDisplayRefresh> OWNED_THERMAL_REFRESH = new WeakHashMap<>();
    private static final WeakHashMap<View, SavedVisibility> OWNED_HIDDEN_VIEWS = new WeakHashMap<>();
    private static final WeakHashMap<TextView, ColorStateList> OWNED_TIMESTAMP_COLORS = new WeakHashMap<>();
    private static final WeakHashMap<EditText, QuickReplyWatcher> OWNED_COMPOSER_WATCHERS = new WeakHashMap<>();
    private static final Map<String, Long> LAST_BACK_BY_SCREEN = new ConcurrentHashMap<>();
    private static final AtomicBoolean NOISY_RECEIVER_REGISTERED = new AtomicBoolean(false);

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;
    private static volatile long callConfirmExpiresAtMs = 0L;
    private static volatile String pendingCallType = "";
    private static volatile long statusConfirmExpiresAtMs = 0L;
    private static volatile WeakReference<Runnable> activeVoiceNotePauseRef = new WeakReference<>(null);
    private static volatile Runnable defaultVoiceNotePauseAction = null;
    private static volatile boolean voiceNotePlaying = false;
    private static volatile int lastThermalRefreshCapHz = 0;

    private static final class SavedDisplayRefresh {
        final int modeId;
        final float refreshRate;

        SavedDisplayRefresh(int modeId, float refreshRate) {
            this.modeId = modeId;
            this.refreshRate = refreshRate;
        }
    }

    private static final class SavedVisibility {
        final int visibility;
        final String owner;

        SavedVisibility(int visibility, String owner) {
            this.visibility = visibility;
            this.owner = owner;
        }
    }

    private static final class Api29 {
        static int getCurrentThermalStatus(PowerManager pm) {
            return pm.getCurrentThermalStatus();
        }
    }

    private static final class Api30 {
        static Display getDisplay(Activity activity) {
            return activity.getDisplay();
        }
    }

    private static final class Api33 {
        static void registerNotExportedReceiver(Application app, BroadcastReceiver receiver, IntentFilter filter) {
            app.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
        }
    }

    private WhatsAppWaveVHelpers() {
    }

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        Context target = app != null ? app : context;
        if (appContext == null) {
            appContext = target;
        }
        if (prefs == null) {
            synchronized (WhatsAppWaveVHelpers.class) {
                if (prefs == null) {
                    prefs = target.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                }
            }
        }
    }

    static void initForTests(SharedPreferences testPrefs) {
        prefs = testPrefs;
    }

    static void clearForTests() {
        appContext = null;
        prefs = null;
        callConfirmExpiresAtMs = 0L;
        pendingCallType = "";
        statusConfirmExpiresAtMs = 0L;
        activeVoiceNotePauseRef = new WeakReference<>(null);
        defaultVoiceNotePauseAction = null;
        voiceNotePlaying = false;
        lastThermalRefreshCapHz = 0;
        LAST_BACK_BY_SCREEN.clear();
        NOISY_RECEIVER_REGISTERED.set(false);
        synchronized (OWNED_THERMAL_REFRESH) {
            OWNED_THERMAL_REFRESH.clear();
        }
        synchronized (OWNED_HIDDEN_VIEWS) {
            OWNED_HIDDEN_VIEWS.clear();
        }
        synchronized (OWNED_TIMESTAMP_COLORS) {
            OWNED_TIMESTAMP_COLORS.clear();
        }
        synchronized (OWNED_COMPOSER_WATCHERS) {
            OWNED_COMPOSER_WATCHERS.clear();
        }
    }

    public static void onApplicationCreate(Application app) {
        if (app == null) return;
        init(app);
        registerNoisyAudioReceiver(app);
    }

    public static void applyActivityGuards(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        init(activity);
        applyKeepScreenOnCalls(activity);
        applyThermalScrollGovernor(activity);
        applyViewPasses(activity);
    }

    // -------------------------------------------------------------------------
    // 1. CONFIRM_VOICE_VIDEO_CALL — Accidental voice/video call guard
    // -------------------------------------------------------------------------

    public static boolean isConfirmVoiceVideoCallActive() {
        return WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.CONFIRM_VOICE_VIDEO_CALL);
    }

    public static boolean shouldConfirmOutgoingCall(String callType, long nowMs) {
        if (!isConfirmVoiceVideoCallActive()) {
            return false;
        }
        String norm = callType != null ? callType.trim().toLowerCase(Locale.ROOT) : "call";
        if (norm.equals(pendingCallType) && nowMs <= callConfirmExpiresAtMs) {
            callConfirmExpiresAtMs = 0L;
            pendingCallType = "";
            return false;
        }
        pendingCallType = norm;
        callConfirmExpiresAtMs = nowMs + CALL_CONFIRM_WINDOW_MS;
        WhatsAppHooks.recordHit(WhatsAppPatchFeature.CONFIRM_VOICE_VIDEO_CALL.featureId);
        return true;
    }

    public static void confirmOutgoingCall(String callType, long nowMs) {
        pendingCallType = callType != null ? callType.trim().toLowerCase(Locale.ROOT) : "call";
        callConfirmExpiresAtMs = nowMs + CALL_CONFIRM_WINDOW_MS;
    }

    public static boolean shouldBlockAccidentalCall() {
        boolean blocked = shouldConfirmOutgoingCall("voip", System.currentTimeMillis());
        if (blocked) {
            showGuardToast(
                    "Tap again within 4s to confirm outgoing call",
                    "Chạm lần nữa trong 4 giây để xác nhận cuộc gọi");
        }
        return blocked;
    }

    // -------------------------------------------------------------------------
    // 2. CONFIRM_STATUS_POST — Confirm before publishing Status update
    // -------------------------------------------------------------------------

    public static boolean isConfirmStatusPostActive() {
        return WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.CONFIRM_STATUS_POST);
    }

    public static boolean shouldConfirmStatusPost(long nowMs) {
        if (!isConfirmStatusPostActive()) {
            return false;
        }
        if (nowMs <= statusConfirmExpiresAtMs) {
            statusConfirmExpiresAtMs = 0L;
            return false;
        }
        statusConfirmExpiresAtMs = nowMs + STATUS_CONFIRM_WINDOW_MS;
        WhatsAppHooks.recordHit(WhatsAppPatchFeature.CONFIRM_STATUS_POST.featureId);
        return true;
    }

    public static void confirmStatusPost(long nowMs) {
        statusConfirmExpiresAtMs = nowMs + STATUS_CONFIRM_WINDOW_MS;
    }

    public static boolean shouldBlockUnconfirmedStatusPost() {
        boolean blocked = shouldConfirmStatusPost(System.currentTimeMillis());
        if (blocked) {
            showGuardToast(
                    "Tap again within 5s to confirm publishing Status",
                    "Chạm lần nữa trong 5 giây để xác nhận đăng Trạng thái");
        }
        return blocked;
    }

    private static void showGuardToast(String msgEn, String msgVi) {
        Context ctx = appContext;
        if (ctx == null) return;
        final String text = WhatsAppI18n.t(msgEn, msgVi);
        try {
            if (Looper.myLooper() == Looper.getMainLooper()) {
                Toast.makeText(ctx, text, Toast.LENGTH_SHORT).show();
            } else {
                new Handler(Looper.getMainLooper()).post(() -> {
                    try {
                        Toast.makeText(ctx, text, Toast.LENGTH_SHORT).show();
                    } catch (Throwable ignored) {
                    }
                });
            }
        } catch (Throwable ignored) {
        }
    }

    // -------------------------------------------------------------------------
    // 3. HIDE_CHANNELS_CLUTTER — Hide Channels & Communities promo banners
    // -------------------------------------------------------------------------

    public static boolean isHideChannelsClutterActive() {
        boolean on = WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.HIDE_CHANNELS_CLUTTER);
        if (on) {
            WhatsAppHooks.recordHit(WhatsAppPatchFeature.HIDE_CHANNELS_CLUTTER.featureId);
        }
        return on;
    }

    public static boolean isChannelsPromoText(String text) {
        if (text == null || !WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.HIDE_CHANNELS_CLUTTER)) {
            return false;
        }
        String low = text.trim().toLowerCase(Locale.ROOT);
        if (low.isEmpty()) return false;
        boolean matched = low.contains("find channels")
                || low.contains("explore channels")
                || low.contains("stay updated on topics")
                || low.contains("introducing communities")
                || low.contains("start your community")
                || low.contains("tìm kênh")
                || low.contains("khám phá kênh")
                || low.contains("bắt đầu cộng đồng");
        if (matched) {
            WhatsAppHooks.recordHit(WhatsAppPatchFeature.HIDE_CHANNELS_CLUTTER.featureId);
        }
        return matched;
    }

    // -------------------------------------------------------------------------
    // 4. HIDE_META_AI_ENTRY — Hide Meta AI FAB & search suggestions
    // -------------------------------------------------------------------------

    public static boolean isHideMetaAiEntryActive() {
        boolean on = WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.HIDE_META_AI_ENTRY);
        if (on) {
            WhatsAppHooks.recordHit(WhatsAppPatchFeature.HIDE_META_AI_ENTRY.featureId);
        }
        return on;
    }

    public static boolean isMetaAiEntryText(String text) {
        if (text == null || !WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.HIDE_META_AI_ENTRY)) {
            return false;
        }
        String low = text.trim().toLowerCase(Locale.ROOT);
        if (low.isEmpty()) return false;
        boolean matched = low.contains("ask meta ai")
                || low.equals("meta ai")
                || low.contains("meta ai or search")
                || low.contains("hỏi meta ai")
                || low.contains("bonsai_meta_ai");
        if (matched) {
            WhatsAppHooks.recordHit(WhatsAppPatchFeature.HIDE_META_AI_ENTRY.featureId);
        }
        return matched;
    }

    // -------------------------------------------------------------------------
    // 5. CLEAN_SHARED_URLS — Extended tracking param & redirector sanitizer
    // -------------------------------------------------------------------------

    public static boolean isCleanSharedUrlsActive() {
        return WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.CLEAN_SHARED_URLS);
    }

    public static String cleanSharedUrl(String url) {
        if (url == null || !isCleanSharedUrlsActive()) {
            return url;
        }
        String current = unwrapKnownRedirector(url.trim());
        String cleaned = stripExtendedTrackingParams(current);
        if (!cleaned.equals(url)) {
            WhatsAppHooks.recordHit(WhatsAppPatchFeature.CLEAN_SHARED_URLS.featureId);
        }
        return cleaned;
    }

    public static String cleanSharedText(String text) {
        if (text == null || text.isEmpty() || !isCleanSharedUrlsActive()) {
            return text;
        }
        Matcher m = URL_IN_TEXT_RE.matcher(text);
        StringBuffer sb = new StringBuffer();
        boolean changed = false;
        while (m.find()) {
            String found = m.group();
            String cleaned = cleanSharedUrl(found);
            if (!cleaned.equals(found)) {
                changed = true;
            }
            m.appendReplacement(sb, Matcher.quoteReplacement(cleaned));
        }
        if (!changed) return text;
        m.appendTail(sb);
        return sb.toString();
    }

    public static void sanitizeShareIntent(Intent intent) {
        if (intent == null || !isCleanSharedUrlsActive()) return;
        try {
            CharSequence extra = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
            if (extra != null) {
                String raw = extra.toString();
                String cleaned = cleanSharedText(raw);
                if (!cleaned.equals(raw)) {
                    intent.putExtra(Intent.EXTRA_TEXT, cleaned);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static String unwrapKnownRedirector(String url) {
        String low = url.toLowerCase(Locale.ROOT);
        if ((low.startsWith("https://l.facebook.com/l.php?")
                || low.startsWith("http://l.facebook.com/l.php?")
                || low.startsWith("https://lm.facebook.com/l.php?")
                || low.startsWith("https://l.instagram.com/?"))) {
            int q = url.indexOf('?');
            if (q >= 0 && q + 1 < url.length()) {
                String[] parts = url.substring(q + 1).split("&");
                for (String p : parts) {
                    if (p.startsWith("u=") && p.length() > 2) {
                        try {
                            String decoded = URLDecoder.decode(p.substring(2), "UTF-8");
                            if (decoded.startsWith("http://") || decoded.startsWith("https://")) {
                                return decoded;
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
        }
        return url;
    }

    private static String stripExtendedTrackingParams(String input) {
        if (input == null || !input.contains("?") || (!input.startsWith("http://") && !input.startsWith("https://"))) {
            return input;
        }
        int hashIdx = input.indexOf('#');
        String fragment = hashIdx >= 0 ? input.substring(hashIdx) : "";
        String withoutFrag = hashIdx >= 0 ? input.substring(0, hashIdx) : input;
        int qIdx = withoutFrag.indexOf('?');
        if (qIdx < 0) return input;
        String base = withoutFrag.substring(0, qIdx);
        String query = withoutFrag.substring(qIdx + 1);
        if (query.isEmpty()) return base + fragment;

        String[] parts = query.split("&");
        StringBuilder kept = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) continue;
            int eq = part.indexOf('=');
            String key = (eq >= 0 ? part.substring(0, eq) : part).toLowerCase(Locale.ROOT);
            if (EXTENDED_TRACKING_PARAMS.contains(key) || key.startsWith("utm_")) continue;
            if (kept.length() > 0) kept.append('&');
            kept.append(part);
        }
        return kept.length() > 0 ? base + "?" + kept + fragment : base + fragment;
    }

    // -------------------------------------------------------------------------
    // 6. HIGH_CONTRAST_TIMESTAMPS — WCAG AA (>=4.5:1) timestamp contrast guard
    // -------------------------------------------------------------------------

    public static boolean isHighContrastTimestampsActive() {
        return WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.HIGH_CONTRAST_TIMESTAMPS);
    }

    public static double computeContrastRatio(int fgRgb, int bgRgb) {
        double l1 = relativeLuminance(fgRgb);
        double l2 = relativeLuminance(bgRgb);
        double lighter = Math.max(l1, l2);
        double darker = Math.min(l1, l2);
        return (lighter + 0.05) / (darker + 0.05);
    }

    private static double relativeLuminance(int argb) {
        double r = linearizeChannel(((argb >> 16) & 0xFF) / 255.0);
        double g = linearizeChannel(((argb >> 8) & 0xFF) / 255.0);
        double b = linearizeChannel((argb & 0xFF) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linearizeChannel(double c) {
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    public static int resolveHighContrastTimestampColor(int stockColor, boolean isDarkMode) {
        if (!isHighContrastTimestampsActive()) {
            return stockColor;
        }
        int bg = isDarkMode ? DARK_SURFACE_RGB : LIGHT_SURFACE_RGB;
        if (computeContrastRatio(stockColor, bg) >= WCAG_AA_CONTRAST_RATIO) {
            return stockColor;
        }
        WhatsAppHooks.recordHit(WhatsAppPatchFeature.HIGH_CONTRAST_TIMESTAMPS.featureId);
        return isDarkMode ? DARK_HIGH_CONTRAST_TS : LIGHT_HIGH_CONTRAST_TS;
    }

    // -------------------------------------------------------------------------
    // 7. KEEP_SCREEN_ON_CALLS — Keep screen awake during active VoIP calls only
    // -------------------------------------------------------------------------

    public static boolean isKeepScreenOnCallsActive() {
        return WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.KEEP_SCREEN_ON_CALLS);
    }

    public static boolean isCallActivityName(String className) {
        if (className == null || className.isEmpty()) return false;
        String low = className.toLowerCase(Locale.ROOT);
        return low.contains("voipactivity")
                || low.contains("callactivity")
                || low.contains("incall")
                || low.contains("groupcall");
    }

    public static void applyKeepScreenOnCalls(Activity activity) {
        if (activity == null) return;
        Window w = activity.getWindow();
        if (w == null) return;
        boolean want = isKeepScreenOnCallsActive() && isCallActivityName(activity.getClass().getName());
        try {
            if (want) {
                int flags = w.getAttributes() != null ? w.getAttributes().flags : 0;
                if ((flags & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) == 0) {
                    synchronized (OWNED_CALL_KEEP_ON) {
                        OWNED_CALL_KEEP_ON.add(w);
                    }
                    w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
                WhatsAppHooks.recordHit(WhatsAppPatchFeature.KEEP_SCREEN_ON_CALLS.featureId);
            } else {
                boolean owned;
                synchronized (OWNED_CALL_KEEP_ON) {
                    owned = OWNED_CALL_KEEP_ON.remove(w);
                }
                if (owned && !WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.KEEP_SCREEN_ON)) {
                    w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // -------------------------------------------------------------------------
    // 8. HEADPHONE_UNPLUG_AUTOPAUSE — ACTION_AUDIO_BECOMING_NOISY auto-pause
    // -------------------------------------------------------------------------

    public static boolean isHeadphoneUnplugAutopauseActive() {
        return WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.HEADPHONE_UNPLUG_AUTOPAUSE);
    }

    public static void registerVoiceNotePauseAction(Runnable pauseAction) {
        activeVoiceNotePauseRef = new WeakReference<>(pauseAction);
        voiceNotePlaying = pauseAction != null;
    }

    public static void onVoiceNotePlaybackStarted() {
        onVoiceNotePlaybackStarted(appContext);
    }

    public static void onVoiceNotePlaybackStarted(Context ctx) {
        Context target = ctx != null ? ctx.getApplicationContext() : appContext;
        if (target == null) target = ctx;
        if (target != null && appContext == null) {
            appContext = target;
        }
        voiceNotePlaying = true;
        if (target instanceof Application) {
            registerNoisyAudioReceiver((Application) target);
        }
        final Context finalCtx = target;
        defaultVoiceNotePauseAction = () -> dispatchMediaPauseAndFocusDrop(finalCtx);
        if (activeVoiceNotePauseRef.get() == null) {
            activeVoiceNotePauseRef = new WeakReference<>(defaultVoiceNotePauseAction);
        }
    }

    static boolean dispatchMediaPauseAndFocusDrop(Context ctx) {
        if (ctx == null) return false;
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return false;
            long now = SystemClock.uptimeMillis();
            am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
            am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
            AudioAttributes attrs = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build();
            AudioFocusRequest req = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE)
                    .setAudioAttributes(attrs)
                    .setOnAudioFocusChangeListener(focusChange -> { })
                    .build();
            am.requestAudioFocus(req);
            am.abandonAudioFocusRequest(req);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean onAudioBecomingNoisy() {
        if (!isHeadphoneUnplugAutopauseActive()) {
            return false;
        }
        Runnable pause = activeVoiceNotePauseRef.get();
        Runnable fallback = defaultVoiceNotePauseAction;
        if (!voiceNotePlaying && pause == null && fallback == null) {
            return false;
        }
        voiceNotePlaying = false;
        defaultVoiceNotePauseAction = null;
        if (pause == fallback) {
            activeVoiceNotePauseRef = new WeakReference<>(null);
        }
        WhatsAppHooks.recordHit(WhatsAppPatchFeature.HEADPHONE_UNPLUG_AUTOPAUSE.featureId);
        if (pause != null) {
            try {
                pause.run();
            } catch (Throwable ignored) {
            }
        } else if (fallback != null) {
            try {
                fallback.run();
            } catch (Throwable ignored) {
            }
        } else {
            dispatchMediaPauseAndFocusDrop(appContext);
        }
        return true;
    }

    private static void registerNoisyAudioReceiver(Application app) {
        if (!NOISY_RECEIVER_REGISTERED.compareAndSet(false, true)) return;
        try {
            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (intent != null && AudioManager.ACTION_AUDIO_BECOMING_NOISY.equals(intent.getAction())) {
                        onAudioBecomingNoisy();
                    }
                }
            };
            IntentFilter filter = new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
            if (Build.VERSION.SDK_INT >= 33) {
                Api33.registerNotExportedReceiver(app, receiver, filter);
            } else {
                app.registerReceiver(receiver, filter);
            }
        } catch (Throwable ignored) {
            NOISY_RECEIVER_REGISTERED.set(false);
        }
    }

    // -------------------------------------------------------------------------
    // 9. STRIP_UPLOAD_EXIF — Strict ITU-T T.81 JPEG EXIF/GPS/XMP/COM scrubber
    // -------------------------------------------------------------------------

    public static boolean isStripUploadExifActive() {
        boolean on = WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.STRIP_UPLOAD_EXIF);
        if (on) {
            WhatsAppHooks.recordHit(WhatsAppPatchFeature.STRIP_UPLOAD_EXIF.featureId);
        }
        return on;
    }

    /**
     * Structural {@link Bitmap#compress} intercept for outgoing JPEG shares: strips EXIF/GPS/XMP/IPTC/COM,
     * JFIF thumbnails, and post-EOI trailers when {@code STRIP_UPLOAD_EXIF} is active.
     */
    public static boolean compressBitmapStrippingExif(
            Bitmap bitmap,
            Bitmap.CompressFormat format,
            int quality,
            OutputStream out
    ) {
        if (bitmap == null || format == null || out == null) return false;
        if (format != Bitmap.CompressFormat.JPEG
                || !WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.STRIP_UPLOAD_EXIF)) {
            return bitmap.compress(format, quality, out);
        }
        byte[] clean;
        try {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream(65536);
            if (!bitmap.compress(format, quality, buffer)) {
                return false;
            }
            byte[] raw = buffer.toByteArray();
            clean = stripJpegExifAndGps(raw);
        } catch (Throwable ignored) {
            return bitmap.compress(format, quality, out);
        }
        try {
            out.write(clean);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Strict ITU-T T.81 JPEG allowlist scrubber: enforces 32 MiB cap, rejects 0x00 markers outside scans,
     * preserves SOI, JFIF APP0 (stripping embedded thumbnails with Xthumb=0/Ythumb=0), APP2 (ICC_PROFILE),
     * APP14 (Adobe), DQT/DHT/DRI/SOF*, Orientation (0x0112 values 2..8 via minimal 1-tag sanitized EXIF),
     * and progressive/multi-scan SOS..EOI; strips APP1 EXIF/XMP, APP13 IPTC, COM, unknown APPn, and post-EOI trailers.
     */
    public static byte[] stripJpegExifAndGps(byte[] jpegBytes) {
        if (jpegBytes == null || jpegBytes.length < 4
                || !WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.STRIP_UPLOAD_EXIF)) {
            return jpegBytes;
        }
        int[] strippedOut = new int[]{0};
        byte[] scrubbed = scrubJpegStrictInternal(jpegBytes, strippedOut);
        if (scrubbed == null) {
            return jpegBytes;
        }
        if (strippedOut[0] > 0) {
            WhatsAppHooks.recordHit(WhatsAppPatchFeature.STRIP_UPLOAD_EXIF.featureId);
            return scrubbed;
        }
        return jpegBytes;
    }

    static byte[] scrubJpegStrictOrNull(byte[] data) {
        return scrubJpegStrictInternal(data, new int[]{0});
    }

    private static byte[] scrubJpegStrictInternal(byte[] data, int[] strippedOut) {
        if (data == null || data.length < 4 || data.length > MAX_JPEG_BYTES
                || (data[0] & 0xFF) != 0xFF || (data[1] & 0xFF) != 0xD8) {
            return null;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream(data.length);
        out.write(0xFF);
        out.write(0xD8);

        boolean sawSos = false;
        boolean sawEoi = false;
        boolean orientationEmitted = false;
        int stripped = 0;
        int pos = 2;
        int len = data.length;
        while (pos < len) {
            if ((data[pos] & 0xFF) != 0xFF) {
                return null;
            }
            while (pos < len && (data[pos] & 0xFF) == 0xFF) {
                pos++;
            }
            if (pos >= len) {
                return null;
            }
            int marker = data[pos++] & 0xFF;

            if (marker == 0x00) {
                return null;
            }
            if (marker == 0xD9) {
                out.write(0xFF);
                out.write(0xD9);
                sawEoi = true;
                if (pos < len) {
                    stripped++;
                }
                break;
            }
            if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD8)) {
                out.write(0xFF);
                out.write(marker);
                continue;
            }
            if (pos + 2 > len) {
                return null;
            }
            int segLen = ((data[pos] & 0xFF) << 8) | (data[pos + 1] & 0xFF);
            if (segLen < 2 || pos + segLen > len) {
                return null;
            }
            if (marker == 0xDA) {
                sawSos = true;
                out.write(0xFF);
                out.write(marker);
                out.write(data, pos, segLen);
                int scanStart = pos + segLen;
                int nextMarkerPos = findNextMarkerAfterScan(data, scanStart);
                if (nextMarkerPos < 0) {
                    return null;
                }
                out.write(data, scanStart, nextMarkerPos - scanStart);
                pos = nextMarkerPos;
                continue;
            }

            int payloadStart = pos + 2;
            int payloadLen = segLen - 2;
            boolean keep = shouldKeepJpegSegment(marker, data, payloadStart, payloadLen);

            int preservedOrientation = 1;
            if (marker == 0xE1 && startsWithAscii(data, payloadStart, payloadLen, "Exif\u0000\u0000")) {
                int[] meta = inspectTiffIfd0(data, payloadStart + 6, payloadLen - 6);
                if (meta[1] >= 2 && meta[1] <= 8) {
                    preservedOrientation = meta[1];
                }
            }

            if (marker == 0xE1 && preservedOrientation >= 2 && preservedOrientation <= 8) {
                if (!orientationEmitted) {
                    writeMinimalOrientationExif(out, preservedOrientation);
                    orientationEmitted = true;
                }
                stripped++;
            } else if (marker == 0xE0 && keep && (payloadLen > 14
                    || data[payloadStart + 12] != 0 || data[payloadStart + 13] != 0)) {
                out.write(0xFF);
                out.write(0xE0);
                out.write(0x00);
                out.write(16);
                out.write(data, payloadStart, 12);
                out.write(0x00);
                out.write(0x00);
                stripped++;
            } else if (keep) {
                out.write(0xFF);
                out.write(marker);
                out.write(data, pos, segLen);
            } else {
                stripped++;
            }
            pos += segLen;
        }
        if (!sawSos || !sawEoi) {
            return null;
        }
        if (strippedOut != null && strippedOut.length > 0) {
            strippedOut[0] = stripped;
        }
        return out.toByteArray();
    }

    private static boolean shouldKeepJpegSegment(int marker, byte[] data, int payloadStart, int payloadLen) {
        if (marker == 0xC4 || marker == 0xDB || marker == 0xDD || marker == 0xDC || marker == 0xDE || marker == 0xDF) {
            return true;
        }
        if (marker >= 0xC0 && marker <= 0xCF && marker != 0xC8) {
            return true;
        }
        if (marker == 0xE0) {
            return payloadLen >= 14 && startsWithAscii(data, payloadStart, payloadLen, "JFIF\u0000");
        }
        if (marker == 0xE2) {
            return startsWithAscii(data, payloadStart, payloadLen, "ICC_PROFILE\u0000");
        }
        if (marker == 0xEE) {
            return startsWithAscii(data, payloadStart, payloadLen, "Adobe");
        }
        return false;
    }

    private static int findNextMarkerAfterScan(byte[] data, int start) {
        int i = start;
        int len = data.length;
        while (i < len - 1) {
            if ((data[i] & 0xFF) == 0xFF) {
                int j = i + 1;
                while (j < len && (data[j] & 0xFF) == 0xFF) {
                    j++;
                }
                if (j >= len) return -1;
                int next = data[j] & 0xFF;
                if (next == 0x00 || (next >= 0xD0 && next <= 0xD7)) {
                    i = j + 1;
                    continue;
                }
                return i;
            }
            i++;
        }
        return -1;
    }

    private static boolean startsWithAscii(byte[] data, int offset, int len, String prefix) {
        byte[] p = prefix.getBytes(StandardCharsets.ISO_8859_1);
        if (len < p.length || offset < 0 || offset + p.length > data.length) return false;
        for (int i = 0; i < p.length; i++) {
            if (data[offset + i] != p[i]) return false;
        }
        return true;
    }

    private static void writeMinimalOrientationExif(ByteArrayOutputStream out, int orientation) {
        byte[] seg = new byte[]{
                (byte) 0xFF, (byte) 0xE1, 0x00, 34,
                'E', 'x', 'i', 'f', 0x00, 0x00,
                'M', 'M', 0x00, 0x2A, 0x00, 0x00, 0x00, 0x08,
                0x00, 0x01,
                0x01, 0x12, 0x00, 0x03, 0x00, 0x00, 0x00, 0x01,
                0x00, (byte) orientation, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00
        };
        out.write(seg, 0, seg.length);
    }

    private static int[] inspectTiffIfd0(byte[] data, int tiffStart, int tiffLen) {
        int[] out = new int[]{0, 1};
        try {
            if (tiffStart < 0 || tiffLen < 14 || tiffStart > data.length - tiffLen) return out;
            boolean little = data[tiffStart] == 'I' && data[tiffStart + 1] == 'I';
            boolean big = data[tiffStart] == 'M' && data[tiffStart + 1] == 'M';
            if (!little && !big) return out;
            if (readU16(data, tiffStart + 2, little) != 0x002A) return out;
            long ifdOffset = readU32(data, tiffStart + 4, little) & 0xFFFFFFFFL;
            if (ifdOffset < 8L || ifdOffset > (long) tiffLen - 2L) return out;
            int pos = tiffStart + (int) ifdOffset;
            int tiffEnd = tiffStart + tiffLen;
            int entryCount = readU16(data, pos, little);
            pos += 2;
            for (int i = 0; i < entryCount && pos <= tiffEnd - 12; i++, pos += 12) {
                int tag = readU16(data, pos, little);
                if (tag == 0x8825) {
                    out[0] = 1;
                } else if (tag == 0x0112) {
                    int type = readU16(data, pos + 2, little);
                    if (type == 3) {
                        int val = readU16(data, pos + 8, little);
                        if (val >= 1 && val <= 8) out[1] = val;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static int readU16(byte[] b, int off, boolean little) {
        int b0 = b[off] & 0xFF;
        int b1 = b[off + 1] & 0xFF;
        return little ? (b0 | (b1 << 8)) : ((b0 << 8) | b1);
    }

    private static int readU32(byte[] b, int off, boolean little) {
        int b0 = b[off] & 0xFF;
        int b1 = b[off + 1] & 0xFF;
        int b2 = b[off + 2] & 0xFF;
        int b3 = b[off + 3] & 0xFF;
        return little
                ? (b0 | (b1 << 8) | (b2 << 16) | (b3 << 24))
                : ((b0 << 24) | (b1 << 16) | (b2 << 8) | b3);
    }

    // -------------------------------------------------------------------------
    // 10. LOCAL_QUICK_REPLY_TEMPLATES — Offline /shortcut templates + JSON I/O
    // -------------------------------------------------------------------------

    public static boolean isLocalQuickReplyTemplatesActive() {
        return WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.LOCAL_QUICK_REPLY_TEMPLATES);
    }

    public static Map<String, String> getSlashTemplates() {
        Map<String, String> out = new LinkedHashMap<>();
        out.put("/omw", "On my way!");
        out.put("/busy", "Busy right now, I will reply shortly.");
        out.put("/call5", "Can I call you back in 5 minutes?");
        SharedPreferences p = prefs;
        if (p != null) {
            try {
                JSONObject obj = new JSONObject(p.getString(KEY_SLASH_TEMPLATES, "{}"));
                Iterator<String> it = obj.keys();
                while (it.hasNext() && out.size() < MAX_SLASH_TEMPLATES + 3) {
                    String k = it.next();
                    String v = obj.optString(k, "").trim();
                    if (k != null && k.startsWith("/") && !v.isEmpty()) {
                        out.put(k.toLowerCase(Locale.ROOT), v);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return out;
    }

    public static boolean addSlashTemplate(String trigger, String body) {
        SharedPreferences p = prefs;
        if (p == null || trigger == null || body == null) return false;
        String key = trigger.trim().toLowerCase(Locale.ROOT);
        if (!key.startsWith("/")) key = "/" + key;
        String val = body.trim();
        if (key.length() < 2 || key.length() > 24 || val.isEmpty() || val.length() > 500) return false;
        try {
            JSONObject obj = new JSONObject(p.getString(KEY_SLASH_TEMPLATES, "{}"));
            if (!obj.has(key) && obj.length() >= MAX_SLASH_TEMPLATES) return false;
            obj.put(key, val);
            return p.edit().putString(KEY_SLASH_TEMPLATES, obj.toString()).commit();
        } catch (Throwable e) {
            return false;
        }
    }

    public static boolean removeSlashTemplate(String trigger) {
        SharedPreferences p = prefs;
        if (p == null || trigger == null) return false;
        String key = trigger.trim().toLowerCase(Locale.ROOT);
        if (!key.startsWith("/")) key = "/" + key;
        try {
            JSONObject obj = new JSONObject(p.getString(KEY_SLASH_TEMPLATES, "{}"));
            if (!obj.has(key)) return false;
            obj.remove(key);
            return p.edit().putString(KEY_SLASH_TEMPLATES, obj.toString()).commit();
        } catch (Throwable e) {
            return false;
        }
    }

    public static String expandQuickReplyIfActive(String input) {
        return expandQuickReplyCommand(input, System.currentTimeMillis());
    }

    /**
     * Live composer expansion helper: expands a trailing {@code /shortcut} token once followed by
     * space or newline, returning the updated composer text or {@code null} when no expansion applies.
     */
    public static String expandComposerTextIfTriggered(String text, long nowMs) {
        if (text == null || text.length() < 3 || !isLocalQuickReplyTemplatesActive()) {
            return null;
        }
        char tail = text.charAt(text.length() - 1);
        if (tail != ' ' && tail != '\n') {
            return null;
        }
        int tokenEnd = text.length() - 1;
        int tokenStart = tokenEnd;
        while (tokenStart > 0 && !Character.isWhitespace(text.charAt(tokenStart - 1))) {
            tokenStart--;
        }
        if (tokenStart >= tokenEnd || text.charAt(tokenStart) != '/') {
            return null;
        }
        String token = text.substring(tokenStart, tokenEnd);
        String expanded = expandQuickReplyCommand(token, nowMs);
        if (expanded == null || expanded.equals(token)) {
            return null;
        }
        return text.substring(0, tokenStart) + expanded + tail;
    }

    private static final class QuickReplyWatcher implements TextWatcher {
        private final WeakReference<EditText> targetRef;
        private boolean expanding = false;

        QuickReplyWatcher(EditText target) {
            this.targetRef = new WeakReference<>(target);
        }

        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

        @Override
        public void afterTextChanged(Editable s) {
            if (expanding || s == null) return;
            EditText et = targetRef.get();
            if (!isLocalQuickReplyTemplatesActive()) {
                if (et != null) {
                    detachComposerWatcher(et, this);
                }
                return;
            }
            String replaced = expandComposerTextIfTriggered(s.toString(), System.currentTimeMillis());
            if (replaced == null) return;
            expanding = true;
            try {
                s.replace(0, s.length(), replaced);
            } catch (Throwable ignored) {
            } finally {
                expanding = false;
            }
        }
    }

    private static boolean isEligibleChatComposer(EditText et) {
        if (et == null || !et.isEnabled()) return false;
        int inputType = et.getInputType();
        int cls = inputType & InputType.TYPE_MASK_CLASS;
        int var = inputType & InputType.TYPE_MASK_VARIATION;
        if (cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE) return false;
        if (var == InputType.TYPE_TEXT_VARIATION_PASSWORD
                || var == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                || var == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD) {
            return false;
        }
        CharSequence hint = et.getHint();
        if (hint != null) {
            String h = hint.toString().toLowerCase(Locale.ROOT);
            if (h.contains("search") || h.contains("tìm kiếm") || h.contains("pin") || h.contains("password")) {
                return false;
            }
        }
        return true;
    }

    private static void attachComposerWatcherIfNeeded(EditText et) {
        if (!isEligibleChatComposer(et)) return;
        if (et.getTag(TAG_QUICK_REPLY_WATCHER) instanceof QuickReplyWatcher) return;
        QuickReplyWatcher watcher = new QuickReplyWatcher(et);
        et.setTag(TAG_QUICK_REPLY_WATCHER, watcher);
        et.addTextChangedListener(watcher);
        synchronized (OWNED_COMPOSER_WATCHERS) {
            OWNED_COMPOSER_WATCHERS.put(et, watcher);
        }
    }

    private static void detachComposerWatcher(EditText et, QuickReplyWatcher watcher) {
        try {
            et.removeTextChangedListener(watcher);
            if (et.getTag(TAG_QUICK_REPLY_WATCHER) == watcher) {
                et.setTag(TAG_QUICK_REPLY_WATCHER, null);
            }
        } catch (Throwable ignored) {
        }
        synchronized (OWNED_COMPOSER_WATCHERS) {
            OWNED_COMPOSER_WATCHERS.remove(et);
        }
    }

    private static void detachAllComposerWatchers() {
        synchronized (OWNED_COMPOSER_WATCHERS) {
            Iterator<Map.Entry<EditText, QuickReplyWatcher>> it = OWNED_COMPOSER_WATCHERS.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<EditText, QuickReplyWatcher> e = it.next();
                EditText et = e.getKey();
                QuickReplyWatcher w = e.getValue();
                if (et != null && w != null) {
                    try {
                        et.removeTextChangedListener(w);
                        if (et.getTag(TAG_QUICK_REPLY_WATCHER) == w) {
                            et.setTag(TAG_QUICK_REPLY_WATCHER, null);
                        }
                    } catch (Throwable ignored) {
                    }
                }
                it.remove();
            }
        }
    }

    public static String expandQuickReplyCommand(String input, long nowMs) {
        if (input == null || !isLocalQuickReplyTemplatesActive()) {
            return input;
        }
        String trimmed = input.trim();
        if (!trimmed.startsWith("/")) return input;
        Map<String, String> map = getSlashTemplates();
        String expanded = map.get(trimmed.toLowerCase(Locale.ROOT));
        if (expanded == null) return input;
        Date d = new Date(nowMs);
        String timeStr = new SimpleDateFormat("HH:mm", Locale.US).format(d);
        String dateStr = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(d);
        String resolved = expanded.replace("{time}", timeStr).replace("{date}", dateStr);
        WhatsAppHooks.recordHit(WhatsAppPatchFeature.LOCAL_QUICK_REPLY_TEMPLATES.featureId);
        return resolved;
    }

    public static String exportSlashTemplatesJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-whatsapp-templates-v1");
            JSONObject items = new JSONObject();
            SharedPreferences p = prefs;
            if (p != null) {
                JSONObject stored = new JSONObject(p.getString(KEY_SLASH_TEMPLATES, "{}"));
                Iterator<String> it = stored.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    items.put(k, stored.optString(k, ""));
                }
            }
            root.put("templates", items);
            return root.toString(2);
        } catch (Throwable e) {
            return "{}";
        }
    }

    public static boolean importSlashTemplatesJson(String json) {
        if (json == null || json.length() > MAX_JSON_BYTES || json.trim().isEmpty()) return false;
        SharedPreferences p = prefs;
        if (p == null) return false;
        try {
            JSONObject root = new JSONObject(json);
            if (!"zaxor-whatsapp-templates-v1".equals(root.optString("schema"))) return false;
            JSONObject items = root.optJSONObject("templates");
            if (items == null) return false;
            JSONObject clean = new JSONObject();
            Iterator<String> it = items.keys();
            int count = 0;
            while (it.hasNext() && count < MAX_SLASH_TEMPLATES) {
                String k = it.next();
                String v = items.optString(k, "").trim();
                if (k != null && k.startsWith("/") && k.length() >= 2 && k.length() <= 24 && !v.isEmpty() && v.length() <= 500) {
                    clean.put(k.toLowerCase(Locale.ROOT), v);
                    count++;
                }
            }
            return p.edit().putString(KEY_SLASH_TEMPLATES, clean.toString()).commit();
        } catch (Throwable e) {
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // 11. DOUBLE_BACK_EXIT_GUARD — Configurable per-screen accidental-exit guard
    // -------------------------------------------------------------------------

    public static boolean isDoubleBackExitGuardActive() {
        return WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.DOUBLE_BACK_EXIT_GUARD);
    }

    public static int getDoubleBackGuardWindowMs() {
        SharedPreferences p = prefs;
        int raw = p != null ? p.getInt(KEY_BACK_GUARD_WINDOW_MS, DEFAULT_BACK_GUARD_WINDOW_MS) : DEFAULT_BACK_GUARD_WINDOW_MS;
        return Math.max(1200, Math.min(4000, raw));
    }

    public static void setDoubleBackGuardWindowMs(int ms) {
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putInt(KEY_BACK_GUARD_WINDOW_MS, Math.max(1200, Math.min(4000, ms))).commit();
        }
    }

    public static boolean evaluateAccidentalExitBack(String screenTag, long nowMs) {
        if (!isDoubleBackExitGuardActive()) {
            return false;
        }
        String key = (screenTag != null && !screenTag.isEmpty()) ? screenTag : "default";
        int windowMs = getDoubleBackGuardWindowMs();
        Long prev = LAST_BACK_BY_SCREEN.get(key);
        if (prev != null && nowMs >= prev && (nowMs - prev) <= windowMs) {
            LAST_BACK_BY_SCREEN.remove(key);
            return false;
        }
        LAST_BACK_BY_SCREEN.put(key, nowMs);
        WhatsAppHooks.recordHit(WhatsAppPatchFeature.DOUBLE_BACK_EXIT_GUARD.featureId);
        return true;
    }

    public static boolean shouldGuardAccidentalBack(Activity activity) {
        if (activity == null) return false;
        boolean intercept = evaluateAccidentalExitBack(activity.getClass().getName(), System.currentTimeMillis());
        if (intercept) {
            try {
                Toast.makeText(activity,
                        WhatsAppI18n.t("Press Back again to leave screen", "Bấm Back lần nữa để rời màn hình"),
                        Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) {
            }
        }
        return intercept;
    }

    // -------------------------------------------------------------------------
    // 12. THERMAL_SCROLL_GOVERNOR — Thermal & battery smooth-scroll governor
    // -------------------------------------------------------------------------

    public static boolean isThermalScrollGovernorActive() {
        return WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.THERMAL_SCROLL_GOVERNOR);
    }

    /**
     * Returns recommended display refresh ceiling (Hz) given Android thermal status (0=NONE..4=CRITICAL),
     * battery percentage (0..100), and power-save mode. Returns 0 when uncapped / feature OFF.
     */
    public static int computeRecommendedRefreshCapHz(int thermalStatus, int batteryPct, boolean powerSave) {
        if (!isThermalScrollGovernorActive()) {
            return 0;
        }
        if (thermalStatus >= 3 || powerSave || (batteryPct >= 0 && batteryPct <= 15)) {
            WhatsAppHooks.recordHit(WhatsAppPatchFeature.THERMAL_SCROLL_GOVERNOR.featureId);
            return 60;
        }
        if (thermalStatus >= 2 || (batteryPct >= 0 && batteryPct <= 25)) {
            WhatsAppHooks.recordHit(WhatsAppPatchFeature.THERMAL_SCROLL_GOVERNOR.featureId);
            return 90;
        }
        return 120;
    }

    public static float computeRecommendedFlingScale(int thermalStatus, int batteryPct, boolean powerSave) {
        if (!isThermalScrollGovernorActive()) {
            return 1.0f;
        }
        if (thermalStatus >= 3 || powerSave || (batteryPct >= 0 && batteryPct <= 15)) {
            return 0.75f;
        }
        if (thermalStatus >= 2) {
            return 0.88f;
        }
        return 1.0f;
    }

    public static int getLastThermalRefreshCapHz() {
        return lastThermalRefreshCapHz;
    }

    @SuppressWarnings("deprecation")
    public static void applyThermalScrollGovernor(Activity activity) {
        if (activity == null) return;
        Window w = activity.getWindow();
        if (!isThermalScrollGovernorActive()) {
            lastThermalRefreshCapHz = 0;
            restoreThermalRefreshForWindow(w);
            return;
        }
        try {
            PowerManager pm = (PowerManager) activity.getSystemService(Context.POWER_SERVICE);
            int thermal = 0;
            boolean powerSave = false;
            if (pm != null) {
                powerSave = pm.isPowerSaveMode();
                if (Build.VERSION.SDK_INT >= 29) {
                    thermal = Api29.getCurrentThermalStatus(pm);
                }
            }
            int batteryPct = 100;
            BatteryManager bm = (BatteryManager) activity.getSystemService(Context.BATTERY_SERVICE);
            if (bm != null) {
                int cap = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
                if (cap > 0 && cap <= 100) batteryPct = cap;
            }
            int capHz = computeRecommendedRefreshCapHz(thermal, batteryPct, powerSave);
            lastThermalRefreshCapHz = capHz;
            if (capHz > 0 && capHz < 120) {
                if (w != null) {
                    Display display = Build.VERSION.SDK_INT >= 30
                            ? Api30.getDisplay(activity)
                            : activity.getWindowManager().getDefaultDisplay();
                    if (display != null) {
                        Display.Mode[] modes = display.getSupportedModes();
                        Display.Mode cur = display.getMode();
                        Display.Mode best = null;
                        for (Display.Mode m : modes) {
                            if (m.getPhysicalWidth() == cur.getPhysicalWidth()
                                    && m.getPhysicalHeight() == cur.getPhysicalHeight()
                                    && m.getRefreshRate() <= capHz + 1f) {
                                if (best == null || m.getRefreshRate() > best.getRefreshRate()) {
                                    best = m;
                                }
                            }
                        }
                        WindowManager.LayoutParams lp = w.getAttributes();
                        if (best != null && lp != null && lp.preferredDisplayModeId != best.getModeId()) {
                            synchronized (OWNED_THERMAL_REFRESH) {
                                if (!OWNED_THERMAL_REFRESH.containsKey(w)) {
                                    OWNED_THERMAL_REFRESH.put(w, new SavedDisplayRefresh(
                                            lp.preferredDisplayModeId, lp.preferredRefreshRate));
                                }
                            }
                            lp.preferredDisplayModeId = best.getModeId();
                            lp.preferredRefreshRate = best.getRefreshRate();
                            w.setAttributes(lp);
                        }
                    }
                }
            } else {
                restoreThermalRefreshForWindow(w);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void restoreThermalRefreshForWindow(Window w) {
        if (w == null) return;
        SavedDisplayRefresh orig;
        synchronized (OWNED_THERMAL_REFRESH) {
            orig = OWNED_THERMAL_REFRESH.remove(w);
        }
        if (orig != null) {
            try {
                WindowManager.LayoutParams lp = w.getAttributes();
                if (lp != null && (lp.preferredDisplayModeId != orig.modeId
                        || Math.abs(lp.preferredRefreshRate - orig.refreshRate) > 0.01f)) {
                    lp.preferredDisplayModeId = orig.modeId;
                    lp.preferredRefreshRate = orig.refreshRate;
                    w.setAttributes(lp);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    // -------------------------------------------------------------------------
    // Safe UI View Traversal (Channels Clutter, Meta AI Entry, Timestamps, Quick-Reply Composer)
    // -------------------------------------------------------------------------

    private static void applyViewPasses(Activity activity) {
        if (activity instanceof WhatsAppSettingsActivity) return;
        boolean hideChannels = WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.HIDE_CHANNELS_CLUTTER);
        boolean hideMetaAi = WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.HIDE_META_AI_ENTRY);
        boolean hcTimestamps = isHighContrastTimestampsActive();
        boolean quickReply = isLocalQuickReplyTemplatesActive();

        if (!hideChannels) restoreHiddenViewsByOwner(OWNER_CHANNELS);
        if (!hideMetaAi) restoreHiddenViewsByOwner(OWNER_META_AI);
        if (!hcTimestamps) restoreTimestampColors();
        if (!quickReply) detachAllComposerWatchers();
        if (!hideChannels && !hideMetaAi && !hcTimestamps && !quickReply) return;

        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (decor == null) return;
        boolean isDark = (activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        decor.post(() -> {
            try {
                boolean curChannels = WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.HIDE_CHANNELS_CLUTTER);
                boolean curMetaAi = WhatsAppSettings.isFeatureActive(WhatsAppPatchFeature.HIDE_META_AI_ENTRY);
                boolean curHc = isHighContrastTimestampsActive();
                boolean curQuick = isLocalQuickReplyTemplatesActive();
                if (!curChannels) restoreHiddenViewsByOwner(OWNER_CHANNELS);
                if (!curMetaAi) restoreHiddenViewsByOwner(OWNER_META_AI);
                if (!curHc) restoreTimestampColors();
                if (!curQuick) detachAllComposerWatchers();
                if (curChannels || curMetaAi || curHc || curQuick) {
                    traverseViews(decor, curChannels, curMetaAi, curHc, curQuick, isDark, 0);
                }
            } catch (Throwable ignored) {
            }
        });
    }

    private static void hideViewReversibly(View v, String owner) {
        if (v == null || v.getVisibility() == View.GONE) return;
        Object existing = v.getTag(TAG_ORIG_VISIBILITY);
        if (!(existing instanceof SavedVisibility)) {
            SavedVisibility sv = new SavedVisibility(v.getVisibility(), owner);
            v.setTag(TAG_ORIG_VISIBILITY, sv);
            synchronized (OWNED_HIDDEN_VIEWS) {
                OWNED_HIDDEN_VIEWS.put(v, sv);
            }
        }
        v.setVisibility(View.GONE);
    }

    private static void restoreHiddenViewsByOwner(String owner) {
        synchronized (OWNED_HIDDEN_VIEWS) {
            Iterator<Map.Entry<View, SavedVisibility>> it = OWNED_HIDDEN_VIEWS.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<View, SavedVisibility> e = it.next();
                View v = e.getKey();
                SavedVisibility sv = e.getValue();
                if (v == null || sv == null) {
                    it.remove();
                    continue;
                }
                if (owner.equals(sv.owner)) {
                    try {
                        v.setVisibility(sv.visibility);
                        v.setTag(TAG_ORIG_VISIBILITY, null);
                    } catch (Throwable ignored) {
                    }
                    it.remove();
                }
            }
        }
    }

    private static void restoreTimestampColors() {
        synchronized (OWNED_TIMESTAMP_COLORS) {
            Iterator<Map.Entry<TextView, ColorStateList>> it = OWNED_TIMESTAMP_COLORS.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<TextView, ColorStateList> e = it.next();
                TextView tv = e.getKey();
                ColorStateList orig = e.getValue();
                if (tv != null && orig != null) {
                    try {
                        tv.setTextColor(orig);
                        tv.setTag(TAG_ORIG_TEXT_COLORS, null);
                    } catch (Throwable ignored) {
                    }
                }
                it.remove();
            }
        }
    }

    private static void traverseViews(
            View v,
            boolean hideChannels,
            boolean hideMetaAi,
            boolean hcTimestamps,
            boolean quickReply,
            boolean isDark,
            int depth) {
        if (v == null || depth > 14) return;
        CharSequence cd = v.getContentDescription();
        if (cd != null) {
            String s = cd.toString();
            if (hideMetaAi && isMetaAiEntryText(s)) {
                hideViewReversibly(v, OWNER_META_AI);
                return;
            }
            if (hideChannels && isChannelsPromoText(s)) {
                hideViewReversibly(v, OWNER_CHANNELS);
                return;
            }
        }
        if (quickReply && v instanceof EditText) {
            attachComposerWatcherIfNeeded((EditText) v);
        }
        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            CharSequence txt = tv.getText();
            if (txt != null && txt.length() > 0) {
                String str = txt.toString();
                if (hideMetaAi && isMetaAiEntryText(str)) {
                    hideViewReversibly(tv, OWNER_META_AI);
                    return;
                }
                if (hideChannels && isChannelsPromoText(str)) {
                    hideViewReversibly(tv, OWNER_CHANNELS);
                    return;
                }
                if (hcTimestamps && str.length() <= 10 && TIMESTAMP_TEXT_RE.matcher(str.trim()).matches()) {
                    int cur = tv.getCurrentTextColor();
                    int upgraded = resolveHighContrastTimestampColor(cur, isDark);
                    if (upgraded != cur) {
                        if (!(tv.getTag(TAG_ORIG_TEXT_COLORS) instanceof ColorStateList)) {
                            ColorStateList origColors = tv.getTextColors();
                            if (origColors != null) {
                                tv.setTag(TAG_ORIG_TEXT_COLORS, origColors);
                                synchronized (OWNED_TIMESTAMP_COLORS) {
                                    OWNED_TIMESTAMP_COLORS.put(tv, origColors);
                                }
                            }
                        }
                        tv.setTextColor(upgraded);
                    }
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                traverseViews(vg.getChildAt(i), hideChannels, hideMetaAi, hcTimestamps, quickReply, isDark, depth + 1);
            }
        }
    }
}
