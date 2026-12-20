package dev.jason.gboardpatches.extension.webclipboard;

import android.content.*;
import android.net.Uri;
import android.os.*;
import android.util.Log;
import dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoRuntime;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.*;

public final class GboardWebClipboardCaptureBootstrap {
    private static final String TAG = "GboardWebClipboard";
    static final String EXTRA_IS_SENSITIVE = "android.content.extra.IS_SENSITIVE";
    private static final long DUP_MS = 1_000L, IMG_DUP_MS = 5_000L, INSERT_WINDOW_MS = 60_000L, PROOF_RETRY_MS = 150L;
    private static final String SELF_SEGMENT = "/clipboard_image/" + ClipboardSyncService.INCOMING_IMAGE_PREFIX;
    private static final int PROOF_ATTEMPTS = 3;
    private static final Object LISTENER_LOCK = new Object();
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "GboardWebClipboardLoopbackIngress"); t.setDaemon(true); return t;
    });
    private static volatile Context installedContext;
    private static volatile ClipboardManager installedClipboardManager;
    private static volatile ClipboardManager.OnPrimaryClipChangedListener installedListener;
    private static volatile String lastDispatchedHash;
    private static volatile long lastDispatchedElapsedMs;

    private GboardWebClipboardCaptureBootstrap() {}

    public static void afterLatinImeOnCreate(Object receiver) {
        try { if (receiver instanceof Context c) ensureClipboardListenerInstalled(c); }
        catch (Throwable t) { logWarn("Failed to install Web Clipboard capture bootstrap", t); }
    }

    public static void afterClipboardProviderInsert(Object providerObj, Object valuesObj) {
        try {
            if (!(providerObj instanceof ContentProvider provider) || !(valuesObj instanceof ContentValues values)
                    || isSensitiveInsert(values) || isManualIncognitoActive()) return;
            Context context = provider.getContext();
            String uriString = values.getAsString("uri"), text = values.getAsString("text");
            if (context == null || uriString == null || uriString.trim().isEmpty()
                    || uriString.contains(SELF_SEGMENT) || (text != null && !text.isEmpty())) return;
            Long ts = values.getAsLong("timestamp");
            if (ts != null && ts > 0L && Math.abs(System.currentTimeMillis() - ts) > INSERT_WINDOW_MS) return;
            Context app = appContext(context);
            EXECUTOR.execute(() -> dispatchImageUriLoopbackIngress(app, uriString));
        } catch (Throwable t) { logWarn("Failed to capture clipboard provider insert", t); }
    }

    private static void ensureClipboardListenerInstalled(Context context) {
        Context app = appContext(context);
        synchronized (LISTENER_LOCK) {
            if (installedContext == app && installedListener != null) return;
            if (installedClipboardManager != null && installedListener != null) {
                try { installedClipboardManager.removePrimaryClipChangedListener(installedListener); } catch (Throwable ignored) {}
            }
            ClipboardManager cm = app.getSystemService(ClipboardManager.class);
            if (cm == null) return;
            ClipboardManager.OnPrimaryClipChangedListener listener = () -> {
                try { EXECUTOR.execute(() -> dispatchLoopbackIngress(app, cm)); } catch (Throwable ignored) {}
            };
            cm.addPrimaryClipChangedListener(listener);
            installedContext = app; installedClipboardManager = cm; installedListener = listener;
        }
    }

    private static void dispatchLoopbackIngress(Context context, ClipboardManager cm) {
        try {
            if (isManualIncognitoActive()) return;
            RuntimeLookup runtime = webClipboardRuntimeConfig(context);
            if (runtime.config == null || !isExpectedPortalWithRetry(runtime.config)) return;
            ClipData clip = currentClipboardData(cm);
            if (clip == null || isWebClipboardEcho(clip) || isSensitiveClip(clip)) return;
            Uri imageUri = extractImageClipUri(context, clip);
            if (imageUri != null) {
                dispatchImageUriWithConfig(context, imageUri, resolveImageClipMimeType(context, clip, imageUri), runtime.config);
                return;
            }
            CharSequence cs = clip.getItemCount() > 0 ? clip.getItemAt(0).coerceToText(context) : null;
            if (cs == null || cs.length() == 0) return;
            String text = cs.toString(), hash = WebClipboardMediaStore.sha256Hex(text.getBytes(StandardCharsets.UTF_8));
            if (isDuplicate(hash, DUP_MS)) return;
            if (ClipboardSyncLoopbackIngressClient.submitPhoneClipboard(text, runtime.config.port, runtime.config.loopbackIngressToken)) recordDispatched(hash);
        } catch (Throwable ignored) {}
    }

    private static void dispatchImageUriLoopbackIngress(Context context, String uriString) {
        try {
            if (context == null || uriString == null || uriString.trim().isEmpty() || isManualIncognitoActive()) return;
            RuntimeLookup runtime = webClipboardRuntimeConfig(context);
            if (runtime.config == null || !isExpectedPortalWithRetry(runtime.config)) return;
            Uri uri = Uri.parse(uriString);
            if (uri == null || !"content".equalsIgnoreCase(uri.getScheme())) return;
            String declaredMime = null;
            try { declaredMime = context.getContentResolver().getType(uri); } catch (Throwable ignored) {}
            dispatchImageUriWithConfig(context, uri, declaredMime, runtime.config);
        } catch (Throwable ignored) {}
    }

    private static void dispatchImageUriWithConfig(Context context, Uri uri, String declaredMime, RuntimeConfig config) {
        if (context == null || uri == null || config == null) return;
        byte[] bytes = readUriBytesBounded(context, uri, WebClipboardMediaStore.MAX_IMAGE_BYTES);
        String resolved = bytes == null || bytes.length == 0 ? null : WebClipboardMediaStore.detectMimeType(bytes, declaredMime);
        if (resolved == null) return;
        String hash = WebClipboardMediaStore.sha256Hex(bytes);
        if (isDuplicate(hash, IMG_DUP_MS)) return;
        try {
            if (ClipboardSyncLoopbackIngressClient.submitPhoneClipboardImage(bytes, resolved, uri.getLastPathSegment(), config.port, config.loopbackIngressToken)) {
                recordDispatched(hash);
            }
        } catch (Throwable ignored) {}
    }

    private static boolean isDuplicate(String hash, long winMs) { return hash.equals(lastDispatchedHash) && (SystemClock.elapsedRealtime() - lastDispatchedElapsedMs) <= winMs; }
    private static void recordDispatched(String hash) { lastDispatchedHash = hash; lastDispatchedElapsedMs = SystemClock.elapsedRealtime(); }

    private static boolean isExpectedPortalWithRetry(RuntimeConfig config) {
        for (int attempt = 1; config != null && attempt <= PROOF_ATTEMPTS; attempt++) {
            if (ClipboardSyncLoopbackIngressClient.isExpectedPortal(config.port, config.loopbackIngressToken)) return true;
            if (attempt < PROOF_ATTEMPTS) { try { Thread.sleep(PROOF_RETRY_MS); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } }
        }
        return false;
    }

    private static RuntimeLookup webClipboardRuntimeConfig(Context context) {
        try {
            SharedPreferences prefs = WebClipboardPreferences.preferences(context);
            if (!WebClipboardPreferences.isEnabled(prefs)) return RuntimeLookup.unavailable();
            String loopbackIngressToken = WebClipboardPreferences.getLoopbackIngressToken(prefs);
            if (!ClipboardSyncLoopbackAuth.isUsableToken(loopbackIngressToken)) return RuntimeLookup.unavailable();
            return RuntimeLookup.available(new RuntimeConfig(WebClipboardPreferences.readPort(prefs), loopbackIngressToken));
        } catch (Throwable ignored) { return RuntimeLookup.unavailable(); }
    }

    private static ClipData currentClipboardData(ClipboardManager cm) {
        try { return cm != null && cm.hasPrimaryClip() ? cm.getPrimaryClip() : null; } catch (Throwable ignored) { return null; }
    }

    static boolean isWebClipboardEcho(ClipData clip) {
        try {
            ClipDescription d = clip == null ? null : clip.getDescription();
            CharSequence label = d == null ? null : d.getLabel();
            return ClipboardSyncIngressContract.WEB_CLIPBOARD_LABEL.contentEquals(label == null ? "" : label);
        } catch (Throwable ignored) { return false; }
    }

    static boolean isSensitiveClip(ClipData clip) {
        try {
            ClipDescription d = clip == null ? null : clip.getDescription();
            PersistableBundle e = d == null ? null : d.getExtras();
            return e != null && e.getBoolean(EXTRA_IS_SENSITIVE, false);
        } catch (Throwable ignored) { return false; }
    }

    static boolean isSensitiveInsert(ContentValues values) {
        try { return values != null && Boolean.TRUE.equals(values.getAsBoolean("sensitive")); } catch (Throwable ignored) { return false; }
    }

    static boolean isManualIncognitoActive() {
        try { return GboardManualIncognitoRuntime.applyIncognitoPredicate(false); } catch (Throwable ignored) { return false; }
    }

    static Uri extractImageClipUri(Context context, ClipData clip) {
        try {
            if (clip == null || clip.getItemCount() <= 0) return null;
            ClipData.Item item = clip.getItemAt(0);
            Uri uri = item == null ? null : item.getUri();
            if (uri == null || !"content".equalsIgnoreCase(uri.getScheme())) return null;
            String mime = resolveImageClipMimeType(context, clip, uri);
            return mime != null && mime.toLowerCase(Locale.US).startsWith("image/") ? uri : null;
        } catch (Throwable ignored) { return null; }
    }

    static String resolveImageClipMimeType(Context context, ClipData clip, Uri uri) {
        try {
            ClipDescription desc = clip == null ? null : clip.getDescription();
            if (desc != null) {
                for (int i = 0; i < desc.getMimeTypeCount(); i++) {
                    String m = desc.getMimeType(i);
                    if (m != null && m.toLowerCase(Locale.US).startsWith("image/")) return m;
                }
            }
            String resolved = context != null && uri != null ? context.getContentResolver().getType(uri) : null;
            if (resolved != null && resolved.toLowerCase(Locale.US).startsWith("image/")) return resolved;
        } catch (Throwable ignored) {}
        return null;
    }

    static byte[] readUriBytesBounded(Context context, Uri uri, int maxBytes) {
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) return null;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[16_384];
            int total = 0, read;
            while ((read = in.read(buf)) >= 0) {
                if ((total += read) > maxBytes) return null;
                out.write(buf, 0, read);
            }
            return out.toByteArray();
        } catch (Throwable ignored) { return null; }
    }

    private static Context appContext(Context c) { Context a = c.getApplicationContext(); return a != null ? a : c; }
    private static void logWarn(String m, Throwable t) { try { Log.w(TAG, m, t); } catch (Throwable ignored) {} }

    private static final class RuntimeConfig {
        final int port; final String loopbackIngressToken;
        RuntimeConfig(int port, String token) { this.port = port; this.loopbackIngressToken = token; }
    }

    private static final class RuntimeLookup {
        final RuntimeConfig config;
        private RuntimeLookup(RuntimeConfig config) { this.config = config; }
        static RuntimeLookup available(RuntimeConfig c) { return new RuntimeLookup(c); }
        static RuntimeLookup unavailable() { return new RuntimeLookup(null); }
    }
}
