/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/waze/src/main/java/app/zaxor/extension/waze/WazeHooks.java

package app.zaxor.extension.waze;

import android.app.Activity;
import android.app.Application;
import android.app.PictureInPictureParams;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.util.Rational;
import android.widget.Toast;

import app.zaxor.aurora.AuroraI18n;

@SuppressWarnings("unused")
public final class WazeHooks {

    private WazeHooks() {}

    public static void onApplicationCreate(Application app) {
        WazeRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        WazeSettings.markApplied(featureId);
    }

    public static boolean shouldSuppressTelemetry() {
        return WazeSettings.isActive(WazePatchFeature.TELEMETRY_SHIELD);
    }

    public static boolean shouldSuppressTakeoverAds() {
        return WazeSettings.isActive(WazePatchFeature.STOP_AD_PIN_HIDER)
                || WazeSettings.isActive(WazePatchFeature.HIDE_PARTNER_PROMO_POPUPS);
    }

    public static boolean shouldInterceptBackPress() {
        return WazeSettings.isActive(WazePatchFeature.DOUBLE_BACK_EXIT);
    }

    public static boolean shouldInterceptBackPress(Activity activity) {
        return activity != null && WazeSettings.isActive(WazePatchFeature.DOUBLE_BACK_EXIT);
    }

    @SuppressWarnings("deprecation")
    public static int interceptRequestAudioFocus(
            AudioManager audioManager,
            AudioManager.OnAudioFocusChangeListener listener,
            int streamType,
            int durationHint) {
        if (audioManager == null) return AudioManager.AUDIOFOCUS_REQUEST_FAILED;
        int effectiveHint = durationHint;
        if (WazeSettings.isActive(WazePatchFeature.VOICE_CLARITY_AUDIO_DUCK)
                && durationHint == AudioManager.AUDIOFOCUS_GAIN_TRANSIENT) {
            effectiveHint = AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK;
        }
        return audioManager.requestAudioFocus(listener, streamType, effectiveHint);
    }

    public static boolean interceptInAppBrowser(Activity activity) {
        if (activity == null) return false;
        boolean useExt = WazeSettings.isActive(WazePatchFeature.EXTERNAL_BROWSER);
        boolean sanitize = WazeSettings.isActive(WazePatchFeature.LINK_SANITIZER)
                || WazeSettings.isActive(WazePatchFeature.CLEAN_ETA_SHARE_URL);
        boolean toGeo = WazeSettings.isActive(WazePatchFeature.GEO_URI_SHARE_CONVERTER);
        boolean antiPhish = WazeSettings.isActive(WazePatchFeature.ANTIPHISHING_GUARD);
        if (!useExt && !sanitize && !toGeo && !antiPhish) {
            return false;
        }
        try {
            Intent intent = activity.getIntent();
            if (intent == null) return false;
            Uri data = intent.getData();
            String raw = data != null ? data.toString() : intent.getStringExtra("url");
            if (raw == null || raw.isEmpty()) {
                raw = intent.getStringExtra(" extra_url");
            }
            if (raw == null || raw.isEmpty()) return false;

            boolean vi = WazeSettings.isVietnamese();
            String langMode = vi ? AuroraI18n.LANG_VI : AuroraI18n.getActiveLanguageMode();
            if (antiPhish && WazeLinkSanitizer.isSuspiciousPhishingUrl(raw)) {
                Toast.makeText(activity,
                        AuroraI18n.localize(langMode,
                                "⚠️ Suspicious phishing link blocked!",
                                "⚠️ Đã chặn liên kết nghi vấn giả mạo!"),
                        Toast.LENGTH_LONG).show();
                activity.finish();
                return true;
            }

            String cleaned = (sanitize || toGeo)
                    ? WazeLinkSanitizer.convertWazeUrlOrSanitize(raw, toGeo)
                    : raw;
            if (!raw.equals(cleaned)) {
                if (data != null && !cleaned.startsWith("geo:")) {
                    intent.setData(Uri.parse(cleaned));
                } else if (intent.hasExtra("url") && !cleaned.startsWith("geo:")) {
                    intent.putExtra("url", cleaned);
                }
            }
            if (useExt || cleaned.startsWith("geo:")) {
                Intent ext = new Intent(Intent.ACTION_VIEW, Uri.parse(cleaned));
                ext.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(ext);
                activity.finish();
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static void onInAppBrowserCreated(Activity activity) {
        interceptInAppBrowser(activity);
    }

    public static Boolean getConfigBoolOverride(String key) {
        if (key == null || key.isEmpty()) return null;
        if (WazeSettings.isActive(WazePatchFeature.SPEED_CAM_SOUND_ALWAYS)) {
            if ("CONFIG_VALUE_ALERTS_PLAY_SPEED_CAMERA_SOUND_BELOW_SPEED_LIMIT".equals(key)) {
                return Boolean.TRUE;
            }
            if ("CONFIG_VALUE_ALERTS_RT_CAMERA_ALERTS_ACTIVATE_SILENTLY".equals(key)) {
                return Boolean.FALSE;
            }
        }
        if (WazeSettings.isActive(WazePatchFeature.AVG_SPEED_ZONE_BAR)) {
            if ("CONFIG_VALUE_AVERAGE_SPEED_CAMERA_FEATURE_ENABLED".equals(key)
                    || "CONFIG_VALUE_AVERAGE_SPEED_CAMERA_RECOMMENDED_SPEED_ENABLED".equals(key)
                    || "CONFIG_VALUE_AVERAGE_SPEED_CAMERA_SPEEDOMETER_ENABLED".equals(key)) {
                return Boolean.TRUE;
            }
        }
        if (WazeSettings.isActive(WazePatchFeature.ENFORCEMENT_FLOCK_ALERTS)) {
            if ("CONFIG_VALUE_ALERTS_ENABLE_ENFORCEMENT_ALERTS".equals(key)
                    || "CONFIG_VALUE_MAP_SHOW_BUS_LANE_CAMERAS".equals(key)
                    || "CONFIG_VALUE_MAP_SHOW_CARPOOL_LANE_CAMERAS".equals(key)
                    || "CONFIG_VALUE_MAP_SHOW_HOV_LANE_CAMERAS".equals(key)
                    || "CONFIG_VALUE_MAP_SHOW_MOBILE_PHONE_CAMERAS".equals(key)) {
                return Boolean.TRUE;
            }
        }
        if (WazeSettings.isActive(WazePatchFeature.EARLY_LANE_GUIDANCE)) {
            if ("CONFIG_VALUE_LANE_GUIDANCE_ENABLED".equals(key)
                    || "CONFIG_VALUE_LANE_GUIDANCE_CONTINUE_STRAIGHT_ENABLED".equals(key)) {
                return Boolean.TRUE;
            }
        }
        if (WazeSettings.isActive(WazePatchFeature.NATIVE_MAP_FPS)
                && "CONFIG_VALUE_MAP_SHOW_FPS_ENABLED".equals(key)) {
            return Boolean.TRUE;
        }
        if (WazeSettings.isActive(WazePatchFeature.DISABLE_REROUTE_SUGGESTION)) {
            if ("CONFIG_VALUE_CARPLAY_REROUTE_SUGGESTION_ENABLED".equals(key)
                    || "CONFIG_VALUE_REROUTE_SUGGESTION_UX_V2_ENABLED".equals(key)) {
                return Boolean.FALSE;
            }
        }
        if (WazeSettings.isActive(WazePatchFeature.BRIEF_VOICE_GUIDANCE)) {
            if ("CONFIG_VALUE_BRIEF_VOICE_GUIDANCE_MODE_FEATURE_ENABLED".equals(key)
                    || "CONFIG_VALUE_BRIEF_VOICE_GUIDANCE_MODE_ENABLED".equals(key)) {
                return Boolean.TRUE;
            }
        }
        if (WazeSettings.isActive(WazePatchFeature.DISABLE_AI_ASSISTANT)) {
            if ("CONFIG_VALUE_GOOGLE_ASSISTANT_MIC_ON_MAP".equals(key)
                    || "CONFIG_VALUE_GOOGLE_ASSISTANT_WAZE_FEATURE_ENABLED".equals(key)
                    || "CONFIG_VALUE_GOOGLE_ASSISTANT_SETTINGS_ENABLED".equals(key)
                    || "CONFIG_VALUE_REPORTING_CONVERSATIONAL_REPORTING_ACTIVATION_DIALOG_ENABLED".equals(key)
                    || "CONFIG_VALUE_ADS_AI_BADGE_ENABLED".equals(key)) {
                return Boolean.FALSE;
            }
        }
        if (WazeSettings.isActive(WazePatchFeature.UNIVERSAL_AUDIO_PARTNER)) {
            if ("CONFIG_VALUE_AUDIO_EXTENSION_SDK_FEATURE_ENABLED".equals(key)
                    || "CONFIG_VALUE_AUDIO_EXTENSION_SDK_ON".equals(key)
                    || "CONFIG_VALUE_AUDIO_EXTENSION_PARTNER_TESTING".equals(key)
                    || "CONFIG_VALUE_AUDIO_EXTENSION_SPOTIFY_WITH_AUDIO_SDK".equals(key)) {
                return Boolean.TRUE;
            }
        }
        if (WazeSettings.isActive(WazePatchFeature.AA_ALLOW_ALL_HOSTS)
                && "CONFIG_VALUE_CAR_LIB_VALIDATE_HOST_CONNECTIONS".equals(key)) {
            return Boolean.FALSE;
        }
        if (WazeSettings.isActive(WazePatchFeature.AA_INSTRUMENT_CLUSTER)) {
            if ("CONFIG_VALUE_CAR_LIB_INSTRUMENT_CLUSTER_ENABLED".equals(key)
                    || "CONFIG_VALUE_CAR_LIB_INSTRUMENT_CLUSTER_ALERTS_ENABLED".equals(key)
                    || "CONFIG_VALUE_CAR_LIB_INSTRUMENT_CLUSTER_INSTRUCTIONS_AND_ETA_ENABLED".equals(key)
                    || "CONFIG_VALUE_CAR_LIB_INSTRUMENT_CLUSTER_MAP_POIS_ENABLED".equals(key)) {
                return Boolean.TRUE;
            }
        }
        if (WazeSettings.isActive(WazePatchFeature.AA_RECONNECT_KEEPALIVE)) {
            if ("CONFIG_VALUE_CAR_LIB_INSTRUMENT_CLUSTER_KEEP_APP_IN_FOREGROUND_ENABLED".equals(key)
                    || "CONFIG_VALUE_AAOS_KEEP_APP_ALIVE_ON_MAIN_SERVICE_DESTROY".equals(key)) {
                return Boolean.TRUE;
            }
        }
        if (WazeSettings.isActive(WazePatchFeature.SKIP_RESUME_DRIVE)) {
            if ("CONFIG_VALUE_WELCOME_SCREEN_AUTO_SWIPE_TIMEOUT".equals(key)
                    || "CONFIG_VALUE_COMPLIANCE_SHOULD_SHOW_REPORT_GENERAL_KNOWLEDGE_DISCLAIMER".equals(key)) {
                return Boolean.FALSE;
            }
        }
        if (WazeSettings.isActive(WazePatchFeature.SPEEDOMETER_PRO_GEARSLIP)
                && "CONFIG_VALUE_MAP_ICONS_SHOW_ZOOM_BUTTON".equals(key)) {
            return Boolean.TRUE;
        }
        return null;
    }

    public static Long getConfigLongOverride(String key) {
        if (key == null || key.isEmpty()) return null;
        if (WazeSettings.isActive(WazePatchFeature.ALERT_DISTANCE_BOOST)) {
            if ("CONFIG_VALUE_ALERTS_ACCIDENT_ALERT_DISTANCE_METERS".equals(key)
                    || "CONFIG_VALUE_ALERTS_ALERTER_ALERT_DISTANCE".equals(key)
                    || "CONFIG_VALUE_ALERTS_BLOCKED_LANE_ALERT_DISTANCE".equals(key)
                    || "CONFIG_VALUE_ALERTS_SPEED_LIMIT_DECREASE_ALERT_DISTANCE_METERS".equals(key)) {
                return 1200L;
            }
        }
        if (WazeSettings.isActive(WazePatchFeature.DISABLE_REROUTE_SUGGESTION)
                && "CONFIG_VALUE_REROUTE_SUGGESTION_TIMEOUT_SECONDS".equals(key)) {
            return 0L;
        }
        if (WazeSettings.isActive(WazePatchFeature.SPEEDOMETER_PRO_GEARSLIP)
                && "CONFIG_VALUE_GENERAL_MIN_DRIVING_SPEED_KMH".equals(key)) {
            return 999L;
        }
        return null;
    }

    public static String getConfigStringOverride(String key) {
        if (key == null || key.isEmpty()) return null;
        if (WazeSettings.isActive(WazePatchFeature.UNIVERSAL_AUDIO_PARTNER)
                && "CONFIG_VALUE_AUDIO_EXTENSION_PARTNER_TESTING_PACKAGE_NAME".equals(key)) {
            return WazeSettings.getCustomAudioPartnerPackage();
        }
        return null;
    }

    public static boolean shouldUnlockAllMoods() {
        return WazeSettings.isActive(WazePatchFeature.UNLOCK_ALL_MOODS);
    }

    public static boolean isUniversalAudioPartnerAllowed(String packageName) {
        if (!WazeSettings.isActive(WazePatchFeature.UNIVERSAL_AUDIO_PARTNER)) return false;
        return packageName != null && !packageName.trim().isEmpty();
    }

    public static boolean shouldAllowAllCarHosts() {
        return WazeSettings.isActive(WazePatchFeature.AA_ALLOW_ALL_HOSTS);
    }

    public static boolean shouldSuppressResumeDrive() {
        return WazeSettings.isActive(WazePatchFeature.SKIP_RESUME_DRIVE);
    }

    public static boolean interceptTtsSpeak(String text, String cacheKey) {
        if (!WazeSettings.isActive(WazePatchFeature.SYSTEM_TTS_NAVIGATION)) return false;
        Context ctx = WazeSettings.getAppContext();
        return WazeSystemTtsBridge.speak(ctx, text, cacheKey);
    }

    public static String overrideMapSkin(String originalSkin) {
        if (WazeSettings.isActive(WazePatchFeature.MAP_SKIN_THEME_OVERRIDE)) {
            return WazeSettings.getMapSkinOverride();
        }
        return originalSkin;
    }

    public static void onMainActivityPause(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!WazeSettings.isActive(WazePatchFeature.PIP_NAVIGATION)) return;
        if (Build.VERSION.SDK_INT >= 26) {
            try {
                Api26Pip.enter(activity);
            } catch (Throwable ignored) {}
        }
    }

    public static void onNavGuidanceText(String guidance) {
        if (guidance == null || guidance.isEmpty()) return;
        if (!WazeSettings.isActive(WazePatchFeature.BROADCAST_NAV_DATA)) return;
        Context ctx = WazeSettings.getAppContext();
        if (ctx == null) return;
        try {
            Intent intent = new Intent("app.zaxor.waze.NAVIGATION_UPDATE");
            intent.putExtra("guidance", guidance);
            intent.putExtra("timestamp_ms", System.currentTimeMillis());
            ctx.sendBroadcast(intent);
        } catch (Throwable ignored) {}
    }

    private static final class Api26Pip {
        static void enter(Activity activity) {
            if (Build.VERSION.SDK_INT >= 26) {
                PictureInPictureParams params = new PictureInPictureParams.Builder()
                        .setAspectRatio(new Rational(16, 9))
                        .build();
                activity.enterPictureInPictureMode(params);
            }
        }
    }
}
