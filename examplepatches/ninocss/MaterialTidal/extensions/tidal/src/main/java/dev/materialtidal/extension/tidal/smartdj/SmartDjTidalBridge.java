package dev.materialtidal.extension.tidal.smartdj;

import java.nio.ByteBuffer;

/**
 * Dalvik bridge connecting patched Media3 {@code DefaultAudioSink}, TIDAL's crossfade
 * controller/session lifecycle, and OAuth/player helpers to {@link SmartDjRuntime}.
 *
 * <p>All {@code native*} method bodies are replaced at patch time by {@code SmartDjCrossfadePatch}.
 */
@SuppressWarnings("unused")
public final class SmartDjTidalBridge {

    private SmartDjTidalBridge() {
    }

    public static void onUpcomingTrackCandidate(String trackId) {
        try {
            SmartDjRuntime.onUpcomingTrackCandidate(trackId);
        } catch (Throwable ignored) {
        }
    }

    public static long resolveSessionDurationMs(long configuredMs, String trackId) {
        try {
            return SmartDjRuntime.resolveSessionDurationMs(configuredMs, trackId);
        } catch (Throwable ignored) {
            return configuredMs;
        }
    }

    public static void onCrossfadeEnded() {
        try {
            SmartDjRuntime.onCrossfadeEnded();
        } catch (Throwable ignored) {
        }
    }

    public static void onAudioSinkReset(Object audioSink) {
        try {
            SmartDjRuntime.onAudioSinkReset(audioSink);
        } catch (Throwable ignored) {
        }
    }

    public static ByteBuffer processAudioSinkOutputBuffer(Object audioSink, ByteBuffer buffer) {
        try {
            return SmartDjRuntime.processAudioSinkOutputBuffer(audioSink, buffer);
        } catch (Throwable ignored) {
            return buffer;
        }
    }

    public static String fetchActiveTrackId() {
        try {
            return nativeGetActiveTrackId();
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static String[] fetchAuthSnapshot() {
        try {
            String access = nativeGetAccessToken();
            if (access == null || access.isEmpty()) {
                return null;
            }
            String client = nativeGetClientToken();
            String cc = nativeGetCountryCode();
            return new String[]{access, client, (cc != null && !cc.isEmpty()) ? cc : "US"};
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void setPlayerSpeed(Object player, float speed) {
        if (player == null) {
            return;
        }
        try {
            nativeSetPlayerSpeed(player, speed);
        } catch (Throwable ignored) {
        }
    }

    public static void seekPlayer(Object player, long posMs) {
        if (player == null) {
            return;
        }
        try {
            nativeSeekPlayer(player, posMs);
        } catch (Throwable ignored) {
        }
    }

    public static long getPlayerPositionMs(Object player) {
        if (player == null) {
            return -1L;
        }
        try {
            return nativeGetPlayerPositionMs(player);
        } catch (Throwable ignored) {
            return -1L;
        }
    }

    // ---- Patch-time native* Dalvik bridge stubs ----

    public static long resolveSessionDurationMsObj(long configuredMs, Object trackObj) {
        String trackId = null;
        if (trackObj != null) {
            try {
                trackId = nativeExtractTrackId(trackObj);
            } catch (Throwable ignored) {
            }
        }
        return resolveSessionDurationMs(configuredMs, trackId);
    }

    public static String nativeExtractTrackId(Object trackObj) {
        return null;
    }

    public static String nativeGetActiveTrackId() {
        return null;
    }

    public static String nativeGetAccessToken() {
        return null;
    }

    public static String nativeGetClientToken() {
        return null;
    }

    public static String nativeGetCountryCode() {
        return "US";
    }

    public static void nativeSetPlayerSpeed(Object player, float speed) {
    }

    public static void nativeSeekPlayer(Object player, long posMs) {
    }

    public static long nativeGetPlayerPositionMs(Object player) {
        return -1L;
    }
}
