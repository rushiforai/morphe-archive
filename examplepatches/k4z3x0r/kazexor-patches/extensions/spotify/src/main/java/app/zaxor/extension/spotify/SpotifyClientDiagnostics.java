// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyClientDiagnostics.java
// Java / Android API 26+ / Read-only Spotify Client Diagnostics (adapted from pablobaro/pablobaro-morphe-patches, GPL-3.0)
// Never logs tokens, cookies, headers, query strings, raw URLs, or exception messages. Strictly read-only.

package app.zaxor.extension.spotify;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import android.util.Log;

import java.lang.reflect.Field;
import java.net.URI;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

@SuppressWarnings("unused")
public final class SpotifyClientDiagnostics {
    private static final String TAG = "ZaxorSpotifyDiag";
    private static final AtomicInteger TOKEN_RESULTS_LOGGED = new AtomicInteger();
    private static final AtomicInteger RESPONSES_LOGGED = new AtomicInteger();
    private static final AtomicInteger HOME_FAILURES_LOGGED = new AtomicInteger();

    private SpotifyClientDiagnostics() {}

    public static void onStartup(Context context) {
        if (context == null || !SpotifySettings.isActive("diagnose_client")) return;
        try {
            String pkg = context.getPackageName();
            PackageManager pm = context.getPackageManager();
            Log.i(TAG, "diagnostics=zaxor-v1; behavior=read-only; package=" + pkg);
            if (pm != null && pkg != null) {
                @SuppressWarnings("deprecation")
                PackageInfo info = pm.getPackageInfo(
                        pkg,
                        Build.VERSION.SDK_INT >= 28
                                ? PackageManager.GET_SIGNING_CERTIFICATES
                                : PackageManager.GET_SIGNATURES
                );
                observeOwnSignatures(info);
            }
        } catch (Throwable error) {
            safeLog("startup diagnostic failed; " + describeFailure(error));
        }
    }

    @SuppressWarnings("deprecation")
    private static void observeOwnSignatures(PackageInfo info) {
        if (info == null) return;
        try {
            if (Build.VERSION.SDK_INT >= 28 && info.signingInfo != null) {
                logSignatures("contents", info.signingInfo.getApkContentsSigners());
            } else if (info.signatures != null) {
                logSignatures("legacy", info.signatures);
            }
        } catch (Throwable error) {
            safeLog("certificate diagnostic failed; " + describeFailure(error));
        }
    }

    private static void logSignatures(String source, Signature[] signatures) throws Exception {
        if (signatures == null) return;
        for (Signature signature : signatures) {
            if (signature == null) continue;
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(signature.toByteArray());
            StringBuilder hex = new StringBuilder(64);
            for (byte value : hash) {
                hex.append(String.format(Locale.ROOT, "%02x", value & 0xFF));
            }
            safeLog("certificate=" + source + "; sha256=" + hex);
        }
    }

    public static void onHomeFailure(Throwable error) {
        if (!SpotifySettings.isActive("diagnose_client")) return;
        if (HOME_FAILURES_LOGGED.get() >= 20) return;
        try {
            if (HOME_FAILURES_LOGGED.getAndIncrement() < 20) {
                safeLog(describeHomeFailure(error));
            }
        } catch (Throwable ignored) {}
    }

    public static void onClientTokenResult(Object result) {
        if (!SpotifySettings.isActive("diagnose_client")) return;
        if (TOKEN_RESULTS_LOGGED.get() >= 20) return;
        try {
            if (TOKEN_RESULTS_LOGGED.getAndIncrement() < 20) {
                safeLog(describeClientTokenResult(result));
            }
        } catch (Throwable ignored) {}
    }

    public static void onHttpResponse(int status, String url) {
        if (!SpotifySettings.isActive("diagnose_client")) return;
        if (RESPONSES_LOGGED.get() >= 150) return;
        try {
            if (RESPONSES_LOGGED.getAndIncrement() < 150) {
                safeLog(describeHttpResponse(status, url));
            }
        } catch (Throwable ignored) {}
    }

    public static String describeHomeFailure(Throwable error) {
        StringBuilder sb = new StringBuilder("home failure");
        IdentityHashMap<Throwable, Boolean> seen = new IdentityHashMap<>();
        Throwable cur = error;
        for (int depth = 0; depth < 4 && cur != null && !seen.containsKey(cur); depth++) {
            seen.put(cur, Boolean.TRUE);
            sb.append("; cause=").append(depth).append("; ").append(describeFailure(cur));
            try {
                StackTraceElement[] frames = cur.getStackTrace();
                for (int i = 0; i < Math.min(frames.length, 6); i++) {
                    String owner = frames[i].getClassName();
                    String method = frames[i].getMethodName();
                    if (owner != null && method != null
                            && owner.length() <= 200 && method.length() <= 120
                            && owner.matches("[A-Za-z0-9_.$]+")
                            && method.matches("[A-Za-z0-9_$<>-]+")) {
                        sb.append("; at=").append(owner).append('#').append(method);
                    }
                }
                cur = cur.getCause();
            } catch (Throwable ignored) {
                break;
            }
        }
        return sb.toString();
    }

    public static String describeClientTokenResult(Object result) {
        if (result == null) return "client token result=null";
        try {
            int resultCase = ((Integer) readField(result, "resultCase_")).intValue();
            if (resultCase == 1) return "client token acquired";
            if (resultCase == 2) {
                Object failure = readField(result, "result_");
                int code = ((Integer) readField(failure, "code_")).intValue();
                return "client token acquisition failed; code=" + code;
            }
            return "client token result case=" + resultCase;
        } catch (Throwable error) {
            return "client token diagnostic unavailable; " + describeFailure(error);
        }
    }

    public static String describeHttpResponse(int status, String url) {
        String host = "other";
        String service = "other";
        try {
            if (url != null) {
                URI uri = URI.create(url);
                String hostname = uri.getHost();
                if ("clienttoken.spotify.com".equals(hostname)) host = "clienttoken";
                else if ("api.spotify.com".equals(hostname)) host = "api";
                else if ("login5.spotify.com".equals(hostname)) host = "login5";
                else if ("spclient.wg.spotify.com".equals(hostname)
                        || (hostname != null && hostname.endsWith("-spclient.spotify.com"))) host = "spclient";
                String rawPath = uri.getPath();
                if (rawPath != null) {
                    String[] path = rawPath.split("/");
                    if (path.length > 1 && Arrays.asList(
                            "home", "homeview-service", "metadata", "extended-metadata",
                            "playlist", "playlist-read", "playlist4", "storage-resolve",
                            "track-playback", "connect-state", "clienttoken", "v1", "v2"
                    ).contains(path[1])) {
                        service = path[1];
                    }
                }
            }
        } catch (Throwable ignored) {}
        return "http response=" + status + "; host=" + host + "; service=" + service;
    }

    private static Object readField(Object instance, String name) throws ReflectiveOperationException {
        Field f = instance.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(instance);
    }

    private static String describeFailure(Throwable error) {
        return error == null ? "exception=null" : "exception=" + error.getClass().getName();
    }

    private static void safeLog(String message) {
        try {
            Log.i(TAG, message);
        } catch (Throwable ignored) {}
    }
}
