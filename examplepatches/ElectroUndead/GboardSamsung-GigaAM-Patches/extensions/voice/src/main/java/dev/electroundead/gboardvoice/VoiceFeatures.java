package dev.electroundead.gboardvoice;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Runtime discovery of which modular Gboard ASR Morphe patches were applied to this APK.
 * Reads AndroidManifest <meta-data> markers once and caches them cleanly.
 */
public final class VoiceFeatures {
    public static final String MARKER_VOICE_CORE = "dev.electroundead.gboardvoice.feature.voice_v2";
    public static final String MARKER_ENGINE_GIGAAM = "dev.electroundead.gboardvoice.feature.engine_gigaam";
    public static final String MARKER_ENGINE_TINYASR = "dev.electroundead.gboardvoice.feature.engine_tinyasr";
    public static final String MARKER_SPACEBAR_VOICE = "dev.electroundead.gboardvoice.feature.spacebar_voice";
    public static final String MARKER_YANDEX_DICT = "dev.electroundead.gboardvoice.feature.yandex_dict";
    public static final String MARKER_PER_APP_LANGUAGE = "dev.electroundead.gboardvoice.feature.per_app_language";
    public static final String MARKER_IOS_EMOJI = "dev.electroundead.gboardvoice.feature.ios_emoji";
    public static final String MARKER_IOS_SOUNDS = "dev.electroundead.gboardvoice.feature.ios_sounds";
    public static final String MARKER_SAMSUNG_CUSTOM_SOUNDS = "dev.jason.gboardpatches.feature.custom_key_sounds";

    private static final Object LOCK = new Object();
    private static volatile boolean sLoaded = false;
    private static volatile Bundle sMetaData = null;

    private VoiceFeatures() {}

    static void overrideMetaDataForTesting(Bundle meta) {
        synchronized (LOCK) {
            sMetaData = meta;
            sLoaded = true;
        }
    }

    static void resetForTesting() {
        synchronized (LOCK) {
            sMetaData = null;
            sLoaded = false;
        }
    }

    private static Bundle metaData(Context ctx) {
        if (sLoaded) {
            return sMetaData;
        }
        if (ctx == null) {
            return null;
        }
        synchronized (LOCK) {
            if (sLoaded) {
                return sMetaData;
            }
            try {
                ApplicationInfo info = ctx.getApplicationContext()
                        .getPackageManager()
                        .getApplicationInfo(ctx.getPackageName(), PackageManager.GET_META_DATA);
                sMetaData = info != null ? info.metaData : null;
            } catch (Throwable ignored) {
                sMetaData = null;
            }
            sLoaded = true;
            return sMetaData;
        }
    }

    private static boolean hasMarker(Context ctx, String key) {
        Bundle meta = metaData(ctx);
        return meta != null && meta.getBoolean(key, false);
    }

    private static boolean hasAnyGranularMarker(Context ctx) {
        Bundle meta = metaData(ctx);
        if (meta == null) return false;
        return meta.containsKey(MARKER_ENGINE_GIGAAM)
                || meta.containsKey(MARKER_ENGINE_TINYASR)
                || meta.containsKey(MARKER_SPACEBAR_VOICE)
                || meta.containsKey(MARKER_YANDEX_DICT)
                || meta.containsKey(MARKER_PER_APP_LANGUAGE)
                || meta.containsKey(MARKER_IOS_EMOJI)
                || meta.containsKey(MARKER_IOS_SOUNDS);
    }

    private static boolean hasNativeLibraryFile(Context ctx, String libFileName) {
        if (ctx == null) return false;
        try {
            ApplicationInfo info = ctx.getApplicationContext().getApplicationInfo();
            if (info != null && info.nativeLibraryDir != null) {
                File f = new File(info.nativeLibraryDir, libFileName);
                if (f.isFile()) return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static boolean hasVoiceCore(Context ctx) {
        return hasMarker(ctx, MARKER_VOICE_CORE);
    }

    public static boolean hasGigaAmEngine(Context ctx) {
        if (!hasVoiceCore(ctx)) return false;
        if (hasMarker(ctx, MARKER_ENGINE_GIGAAM)) return true;
        if (hasAnyGranularMarker(ctx)) return false;
        return hasNativeLibraryFile(ctx, "libgboard_transcribe.so");
    }

    public static boolean hasTinyAsrEngine(Context ctx) {
        if (!hasVoiceCore(ctx)) return false;
        if (hasMarker(ctx, MARKER_ENGINE_TINYASR)) return true;
        if (hasAnyGranularMarker(ctx)) return false;
        return hasNativeLibraryFile(ctx, "libgboard_tinyasr.so");
    }

    public static boolean hasAnyOfflineEngine(Context ctx) {
        return hasGigaAmEngine(ctx) || hasTinyAsrEngine(ctx);
    }

    public static boolean hasSpacebarVoice(Context ctx) {
        if (hasMarker(ctx, MARKER_SPACEBAR_VOICE)) return true;
        // Legacy APKs bundled spacebar inside voice_v2 without a separate marker.
        return hasVoiceCore(ctx) && !hasAnyGranularMarker(ctx);
    }

    public static boolean hasYandexDict(Context ctx) {
        if (hasMarker(ctx, MARKER_YANDEX_DICT)) return true;
        return hasVoiceCore(ctx) && !hasAnyGranularMarker(ctx);
    }

    public static boolean hasPerAppLanguage(Context ctx) {
        return hasMarker(ctx, MARKER_PER_APP_LANGUAGE);
    }

    public static boolean hasIosEmoji(Context ctx) {
        return hasMarker(ctx, MARKER_IOS_EMOJI);
    }

    public static boolean hasIosSounds(Context ctx) {
        return hasMarker(ctx, MARKER_IOS_SOUNDS);
    }

    public static boolean hasSamsungCustomKeySounds(Context ctx) {
        return hasMarker(ctx, MARKER_SAMSUNG_CUSTOM_SOUNDS);
    }

    public static String resolveEffectiveProvider(Context ctx, String configured) {
        if (ctx == null) {
            return configured != null ? configured : VoiceSettings.PROVIDER_GIGAAM_DEV;
        }
        return resolveEffectiveProvider(
                configured,
                hasGigaAmEngine(ctx),
                hasTinyAsrEngine(ctx),
                !VoiceSettings.getElevenLabsKey(ctx).isEmpty(),
                !VoiceSettings.getDeepgramKey(ctx).isEmpty(),
                !VoiceSettings.getGroqKey(ctx).isEmpty());
    }

    /**
     * Pure helper for selecting a working ASR provider based on bundled offline engines
     * and configured cloud keys.
     */
    public static String resolveEffectiveProvider(
            String configured,
            boolean hasGigaAm,
            boolean hasTinyAsr,
            boolean hasElevenLabsKey,
            boolean hasDeepgramKey,
            boolean hasGroqKey) {
        if (VoiceSettings.PROVIDER_GIGAAM_DEV.equals(configured) && hasGigaAm) {
            return VoiceSettings.PROVIDER_GIGAAM_DEV;
        }
        if (VoiceSettings.PROVIDER_TINYASR.equals(configured) && hasTinyAsr) {
            return VoiceSettings.PROVIDER_TINYASR;
        }
        if (VoiceSettings.PROVIDER_ELEVENLABS.equals(configured)
                || VoiceSettings.PROVIDER_DEEPGRAM.equals(configured)
                || VoiceSettings.PROVIDER_GROQ.equals(configured)
                || VoiceSettings.PROVIDER_STOCK.equals(configured)) {
            return configured;
        }
        if (hasGigaAm) return VoiceSettings.PROVIDER_GIGAAM_DEV;
        if (hasTinyAsr) return VoiceSettings.PROVIDER_TINYASR;
        if (hasElevenLabsKey) return VoiceSettings.PROVIDER_ELEVENLABS;
        if (hasDeepgramKey) return VoiceSettings.PROVIDER_DEEPGRAM;
        if (hasGroqKey) return VoiceSettings.PROVIDER_GROQ;
        return VoiceSettings.PROVIDER_STOCK;
    }

    public static String buildInstalledModulesSummary(Context ctx) {
        List<String> parts = new ArrayList<>();
        if (hasVoiceCore(ctx)) {
            boolean giga = hasGigaAmEngine(ctx);
            boolean tiny = hasTinyAsrEngine(ctx);
            if (giga && tiny) {
                parts.add("GigaAM + TinyASR + облака");
            } else if (giga) {
                parts.add("GigaAM + облака");
            } else if (tiny) {
                parts.add("TinyASR + облака");
            } else {
                parts.add("облачный голос");
            }
        }
        if (hasSpacebarVoice(ctx)) parts.add("пробел");
        if (hasYandexDict(ctx)) parts.add("YDIC");
        if (hasPerAppLanguage(ctx)) parts.add("языки приложений");
        if (hasIosEmoji(ctx)) parts.add("iOS Emoji");
        if (hasIosSounds(ctx)) parts.add("звуки iOS");
        if (parts.isEmpty()) {
            return "Модули Gboard ASR";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(parts.get(i));
        }
        String text = sb.toString();
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
