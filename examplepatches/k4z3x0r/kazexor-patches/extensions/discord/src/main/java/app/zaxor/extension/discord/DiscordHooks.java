// extensions/discord/src/main/java/app/zaxor/extension/discord/DiscordHooks.java
// Java / Android API 26+ / Runtime hooks for Privacy, Telemetry, Media, Animation Speed, URL Sanitizer, Passkey & JS Bridge

package app.zaxor.extension.discord;

import android.animation.Animator;
import android.animation.AnimatorInflater;
import android.animation.AnimatorSet;
import android.content.Context;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.AnimationUtils;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

@SuppressWarnings("unused")
public final class DiscordHooks {

    public static final String BRIDGE_PREFIX = "zaxor-discord-v1:";
    public static final String PASSKEY_RP_ID_ERROR = "RP ID cannot be validated";
    public static final String PASSKEY_RESIGN_MESSAGE =
            "Passkeys and hardware security keys require Discord's original Play Store signature. "
                    + "Tap 'Verify with something else' to sign in with an authenticator app (TOTP), SMS, or backup code.";

    private static final Set<String> TRACKING_PARAMS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "utm_id",
            "fbclid", "gclid", "dclid", "msclkid", "igsh", "igshid", "si", "ref_src",
            "_ga", "_gl", "mc_cid", "mc_eid", "pp", "ved", "ei"
    )));

    private static final Set<String> WAVEV_KV_KEYS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "voice_ledger", "channel_notes"
    )));
    private static final int WAVEV_KV_MAX_LEN = 16384;

    private DiscordHooks() {
    }

    public static boolean shouldBlockAnalytics() {
        boolean on = DiscordSettings.isFeatureActive(DiscordPatchFeature.BLOCK_ANALYTICS);
        if (on) DiscordLogger.recordHit("native_analytics_blocked");
        return on;
    }

    public static boolean shouldBlockCrashReporting() {
        boolean on = DiscordSettings.isFeatureActive(DiscordPatchFeature.BLOCK_CRASH_REPORTING);
        if (on) DiscordLogger.recordHit("native_sentry_blocked");
        return on;
    }

    public static boolean shouldBlockJankTti() {
        boolean on = DiscordSettings.isFeatureActive(DiscordPatchFeature.BLOCK_JANK_TTI_TELEMETRY);
        if (on) DiscordLogger.recordHit("native_jank_tti_blocked");
        return on;
    }

    public static boolean shouldBlockAdsAttribution() {
        boolean on = DiscordSettings.isFeatureActive(DiscordPatchFeature.BLOCK_ADS_ATTRIBUTION);
        if (on) DiscordLogger.recordHit("native_ads_attribution_blocked");
        return on;
    }

    public static boolean shouldKeepBackgroundAudio(boolean remember) {
        if (!remember) return false;
        boolean on = DiscordSettings.isFeatureActive(DiscordPatchFeature.KEEP_MEDIA_PLAYING);
        if (on) DiscordLogger.recordHit("bg_audio_kept");
        return on;
    }

    public static boolean shouldPinBuiltInBundle() {
        boolean on = DiscordSettings.isFeatureActive(DiscordPatchFeature.PIN_BUILTIN_BUNDLE);
        if (on) DiscordLogger.recordHit("builtin_bundle_pinned");
        return on;
    }

    public static String rewritePasskeyError(String message, Throwable cause) {
        if (!DiscordSettings.isFeatureActive(DiscordPatchFeature.PASSKEY_RESIGN_HINT)) {
            return message;
        }
        String check = message;
        if (check == null && cause != null) check = cause.getMessage();
        if (check != null && check.contains(PASSKEY_RP_ID_ERROR)) {
            DiscordLogger.recordHit("passkey_hint_shown");
            return PASSKEY_RESIGN_MESSAGE;
        }
        return message;
    }

    /**
     * Bridge called by FileModule.moveFile when storageDir starts with "zaxor-discord-v1:".
     * Lets Hermes JS runtime fetch live Aurora X0R v2 settings and report live JS hook counters
     * without requiring any custom React Native module registration!
     */
    public static boolean handleBridgeCall(String storageDir, String arg1, String arg2, Object promiseObj) {
        if (storageDir == null || !storageDir.startsWith(BRIDGE_PREFIX)) {
            return false;
        }
        String cmd = storageDir.substring(BRIDGE_PREFIX.length());
        String result = "ok";
        if ("config".equals(cmd)) {
            result = DiscordSettings.buildJsConfigJson();
            boolean firstSync = DiscordLogger.snapshotHookHits().getOrDefault("js_bridge_config", 0L) == 0L;
            DiscordLogger.recordHit("js_bridge_config");
            if (firstSync) DiscordLogger.info("Discord X0R Hermes JS bridge connected and synced");
        } else if ("hit".equals(cmd)) {
            if (arg1 != null && arg1.matches("^[a-z0-9_]{1,40}$")) {
                DiscordLogger.recordHit("js:" + arg1);
            }
            result = "recorded";
        } else if ("open_hub".equals(cmd)) {
            DiscordRuntime.openHubFromBridge();
            result = "opened";
        } else if ("sanitize_url".equals(cmd)) {
            result = sanitizeSingleUrl(arg1);
        } else if ("monet".equals(cmd)) {
            result = DiscordNativeWaveO.handleMonetBridge(arg1, arg2);
        } else if ("font".equals(cmd)) {
            result = DiscordNativeWaveO.handleFontBridge(arg1, arg2);
        } else if ("emoji".equals(cmd)) {
            result = DiscordNativeWaveO.handleEmojiBridge(arg1, arg2);
        } else if ("compress".equals(cmd)) {
            DiscordNativeWaveO.handleCompressBridgeAsync(arg1, promiseObj);
            return true;
        } else if ("voice_ogg".equals(cmd)) {
            DiscordNativeWaveO.handleVoiceOggBridgeAsync(arg1, promiseObj);
            return true;
        } else if ("trim".equals(cmd)) {
            boolean doTrim = !"stats".equals(arg1);
            result = DiscordNativeWaveO.collectMemoryAndExitInfoJson(null, doTrim);
        } else if ("haptic".equals(cmd)) {
            DiscordNativeWaveO.triggerHapticPulse(null, arg1);
            result = "vibrated";
        } else if ("pip_media".equals(cmd)) {
            result = DiscordNativeWaveO.handlePipBridge(arg1);
        } else if ("vault".equals(cmd)) {
            result = DiscordNativeWaveO.handleVaultBridge(arg1, arg2);
        } else if ("voice_state".equals(cmd)) {
            DiscordNativeWaveO.setVoiceCallState("1".equals(arg1) || "true".equals(arg1));
            result = "updated";
        } else if ("kv_get".equals(cmd)) {
            result = handleWaveVKvGet(arg1);
        } else if ("kv_set".equals(cmd)) {
            result = handleWaveVKvSet(arg1, arg2);
        } else if ("toast".equals(cmd)) {
            final android.app.Activity top = DiscordRuntime.getTopActivity();
            final String text = arg1 != null ? arg1.trim() : "";
            if (top != null && !top.isFinishing() && !top.isDestroyed() && !text.isEmpty() && text.length() <= 240) {
                top.runOnUiThread(() -> {
                    try {
                        android.widget.Toast.makeText(top, text, android.widget.Toast.LENGTH_SHORT).show();
                    } catch (Throwable ignored) { }
                });
            }
            result = "shown";
        } else if ("voice_elapsed".equals(cmd)) {
            int secs = 0;
            try {
                if (arg1 != null) secs = Math.max(0, Integer.parseInt(arg1.trim()));
            } catch (NumberFormatException ignored) { }
            int mins = Math.max(1, secs / 60);
            DiscordLogger.recordHit("js:voice_elapsed");
            DiscordLogger.info("Voice call elapsed milestone: " + mins + "m");
            final android.app.Activity top = DiscordRuntime.getTopActivity();
            if (top != null && !top.isFinishing() && !top.isDestroyed()) {
                final String msg = app.zaxor.aurora.AuroraI18n.t(
                        app.zaxor.aurora.AuroraI18n.resolveEffective(DiscordSettings.getLanguage()),
                        "Voice call active for " + mins + " min",
                        "Đã gọi thoại được " + mins + " phút",
                        "Sesli arama " + mins + " dakikadır aktif");
                top.runOnUiThread(() -> {
                    try {
                        android.widget.Toast.makeText(top, msg, android.widget.Toast.LENGTH_SHORT).show();
                    } catch (Throwable ignored) { }
                });
            }
            result = "notified";
        }
        resolveReactPromise(promiseObj, result);
        return true;
    }

    public static String handleWaveVKvGet(String key) {
        if (key == null || !WAVEV_KV_KEYS.contains(key)) return "";
        android.content.SharedPreferences sp = DiscordSettings.rawPrefs();
        if (sp == null) return "";
        try {
            return sp.getString("wavev_kv_" + key, "");
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static String handleWaveVKvSet(String key, String value) {
        if (key == null || !WAVEV_KV_KEYS.contains(key)) return "rejected";
        if (value != null && value.length() > WAVEV_KV_MAX_LEN) return "rejected";
        android.content.SharedPreferences sp = DiscordSettings.rawPrefs();
        if (sp == null) return "unavailable";
        try {
            if (value == null || value.isEmpty()) {
                sp.edit().remove("wavev_kv_" + key).apply();
            } else {
                sp.edit().putString("wavev_kv_" + key, value).apply();
            }
            return "saved";
        } catch (Throwable ignored) {
            return "error";
        }
    }

    private static void resolveReactPromise(Object promiseObj, Object value) {
        if (promiseObj == null) return;
        try {
            Method resolve = promiseObj.getClass().getMethod("resolve", Object.class);
            resolve.invoke(promiseObj, value);
        } catch (Throwable ignored) {
        }
    }

    /** Scales native Android Animation cleanly (clamped >= 1ms so FragmentManager never leaks exiting views). */
    public static boolean isAnimSpeedActive() {
        return DiscordSettings.isFeatureActive(DiscordPatchFeature.ANIMATION_SPEED_BOOST)
                && DiscordSettings.getAnimSpeedPct() != 100;
    }

    public static boolean isAnimInstant() {
        return DiscordSettings.isFeatureActive(DiscordPatchFeature.ANIMATION_SPEED_BOOST)
                && DiscordSettings.getAnimSpeedPct() <= 10;
    }

    public static float getAnimScale() {
        if (!DiscordSettings.isFeatureActive(DiscordPatchFeature.ANIMATION_SPEED_BOOST)) {
            return 1.0f;
        }
        return Math.max(0.05f, DiscordSettings.getAnimSpeedPct() / 100.0f);
    }

    public static Animation loadAnimation(Context context, int id) {
        return scaleAnimation(AnimationUtils.loadAnimation(context, id));
    }

    public static Animator loadAnimator(Context context, int id) {
        return scaleAnimator(AnimatorInflater.loadAnimator(context, id));
    }

    public static Animation scaleAnimation(Animation anim) {
        if (anim == null || !DiscordSettings.isFeatureActive(DiscordPatchFeature.ANIMATION_SPEED_BOOST)) {
            return anim;
        }
        float factor = DiscordSettings.getAnimSpeedPct() / 100.0f;
        try {
            scaleAnimationRecursive(anim, factor);
            DiscordLogger.recordHit("anim_scaled");
        } catch (Throwable ignored) {
        }
        return anim;
    }

    private static void scaleAnimationRecursive(Animation anim, float factor) {
        long d = anim.getDuration();
        if (d > 0L) {
            long scaled = (long) (d * factor);
            anim.setDuration(Math.max(1L, scaled));
        }
        long off = anim.getStartOffset();
        if (off > 0L) {
            anim.setStartOffset(Math.max(0L, (long) (off * factor)));
        }
        if (anim instanceof AnimationSet) {
            for (Animation child : ((AnimationSet) anim).getAnimations()) {
                if (child != null) scaleAnimationRecursive(child, factor);
            }
        }
    }

    public static Animator scaleAnimator(Animator anim) {
        if (anim == null || !DiscordSettings.isFeatureActive(DiscordPatchFeature.ANIMATION_SPEED_BOOST)) {
            return anim;
        }
        float factor = DiscordSettings.getAnimSpeedPct() / 100.0f;
        try {
            scaleAnimatorRecursive(anim, factor);
            DiscordLogger.recordHit("anim_scaled");
        } catch (Throwable ignored) {
        }
        return anim;
    }

    private static void scaleAnimatorRecursive(Animator anim, float factor) {
        long d = anim.getDuration();
        if (d > 0L) {
            anim.setDuration(Math.max(1L, (long) (d * factor)));
        }
        long delay = anim.getStartDelay();
        if (delay > 0L) {
            anim.setStartDelay(Math.max(0L, (long) (delay * factor)));
        }
        if (anim instanceof AnimatorSet) {
            for (Animator child : ((AnimatorSet) anim).getChildAnimations()) {
                if (child != null) scaleAnimatorRecursive(child, factor);
            }
        }
    }

    // ---- Tracking-Link Sanitizer & Snowflake Decoder ----

    public static String sanitizeSingleUrl(String url) {
        if (url == null || url.isEmpty()) return "";
        int qIdx = url.indexOf('?');
        if (qIdx < 0) return url;
        int firstHash = url.indexOf('#');
        if (firstHash >= 0 && firstHash < qIdx) return url;
        int hashIdx = url.indexOf('#', qIdx);
        String base = url.substring(0, qIdx);
        String query = hashIdx >= 0 ? url.substring(qIdx + 1, hashIdx) : url.substring(qIdx + 1);
        String frag = hashIdx >= 0 ? url.substring(hashIdx) : "";
        if (query.isEmpty()) return base + frag;

        String[] pairs = query.split("&");
        StringBuilder kept = new StringBuilder();
        for (String pair : pairs) {
            if (pair.isEmpty()) continue;
            int eq = pair.indexOf('=');
            String key = (eq >= 0 ? pair.substring(0, eq) : pair).toLowerCase(Locale.ROOT);
            if (TRACKING_PARAMS.contains(key) || key.startsWith("utm_")) continue;
            if (kept.length() > 0) kept.append('&');
            kept.append(pair);
        }
        return kept.length() == 0 ? (base + frag) : (base + "?" + kept + frag);
    }

    public static long decodeSnowflakeEpochMs(String snowflake) {
        if (snowflake == null || snowflake.isEmpty()) return -1L;
        try {
            long id = Long.parseUnsignedLong(snowflake.trim());
            return (id >>> 22) + 1420070400000L;
        } catch (Throwable ignored) {
            return -1L;
        }
    }
}
