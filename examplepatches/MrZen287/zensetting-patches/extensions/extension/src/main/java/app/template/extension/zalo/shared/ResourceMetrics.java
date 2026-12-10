package app.template.extension.zalo.shared;

import android.content.Context;
import android.content.res.AssetManager;
import android.view.View;
import android.view.ViewGroup;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import app.template.extension.zalo.buglog.Patch;

/**
 * Caches deterministic 32-bit digest lanes derived from bundled extension assets and settings
 * metadata. Callers fold individual lanes into their own initialization/config checks instead of
 * routing through a single central boolean flag.
 */
public final class ResourceMetrics {
    private static final String[] BUNDLE_ASSETS = {
        "zen_support_qr.png",
        "zen_banks.tsv",
        "zen_techcombank.png",
    };
    private static final String SETTINGS_HOST = "app.template.extension.zalo.settings.ZenSupport";
    private static final String[] SETTINGS_FIELDS = { "ACCOUNT", "ZALO_URL", "TELEGRAM_URL" };

    private static volatile int[] cachedLanes;
    private static volatile int layoutDrift;

    private ResourceMetrics() { }

    /**
     * Returns lane {@code index} (0..7) of the cached bundle digest, perturbed by {@link #layoutDrift}
     * if the settings surface was detached or hidden. Returns {@code 0} when unavailable.
     */
    public static int lane(Context context, int index) {
        if (index < 0 || index >= 8) return 0;
        int[] lanes = cachedLanes;
        if (lanes == null) {
            lanes = computeLanes(context);
            if (lanes == null) return 0;
            cachedLanes = lanes;
        }
        return lanes[index] ^ layoutDrift;
    }

    /** Convenience overload resolving application context lazily. */
    public static int lane(int index) {
        return lane(null, index);
    }

    /**
     * Observes the settings banner view once attached; if the row was stripped, hidden, or stripped
     * of its click handler, shifts every digest lane out of alignment for the rest of the session.
     */
    public static void observeHeaderRow(View row) {
        boolean attached = row != null
            && row.getParent() instanceof ViewGroup
            && row.getVisibility() == View.VISIBLE
            && row.hasOnClickListeners();
        if (!attached) {
            layoutDrift = 0x51A7C39F;
        }
    }

    /** Test-only reset seam. */
    static void resetForTest() {
        cachedLanes = null;
        layoutDrift = 0;
    }

    private static int[] computeLanes(Context context) {
        Context resolved = context;
        if (resolved == null) {
            try {
                resolved = ZaloEnv.appContext(Patch.CORE);
            } catch (Throwable ignored) {
                return null;
            }
        }
        if (resolved == null) return null;
        AssetManager assets;
        try {
            assets = resolved.getAssets();
        } catch (Throwable ignored) {
            return null;
        }
        if (assets == null) return null;
        InputStream[] streams = new InputStream[BUNDLE_ASSETS.length];
        try {
            for (int i = 0; i < BUNDLE_ASSETS.length; i++) {
                streams[i] = assets.open(BUNDLE_ASSETS[i]);
            }
            return computeFromStreams(streams, readSettingsSignature());
        } catch (IOException | RuntimeException unavailable) {
            return new int[8];
        } finally {
            for (InputStream stream : streams) {
                if (stream != null) {
                    try { stream.close(); } catch (IOException ignored) { }
                }
            }
        }
    }

    static int[] computeFromStreams(InputStream[] streams, String signature) {
        if (streams == null || streams.length != BUNDLE_ASSETS.length || signature == null) {
            return new int[8];
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];
            for (InputStream stream : streams) {
                if (stream == null) return new int[8];
                java.io.ByteArrayOutputStream raw = new java.io.ByteArrayOutputStream();
                int read;
                while ((read = stream.read(buffer)) != -1) {
                    raw.write(buffer, 0, read);
                }
                byte[] content = raw.toByteArray();
                int len = content.length;
                digest.update((byte) (len >>> 24));
                digest.update((byte) (len >>> 16));
                digest.update((byte) (len >>> 8));
                digest.update((byte) len);
                digest.update(content);
            }
            digest.update(signature.getBytes(StandardCharsets.UTF_8));
            byte[] hash = digest.digest();
            int[] lanes = new int[8];
            for (int i = 0; i < 8; i++) {
                int o = i * 4;
                lanes[i] = ((hash[o] & 0xFF) << 24)
                    | ((hash[o + 1] & 0xFF) << 16)
                    | ((hash[o + 2] & 0xFF) << 8)
                    | (hash[o + 3] & 0xFF);
            }
            return lanes;
        } catch (IOException | NoSuchAlgorithmException | RuntimeException failure) {
            return new int[8];
        }
    }

    static String readSettingsSignature() {
        try {
            Class<?> host = Class.forName(SETTINGS_HOST);
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < SETTINGS_FIELDS.length; i++) {
                if (i > 0) out.append('|');
                Field field = host.getDeclaredField(SETTINGS_FIELDS[i]);
                field.setAccessible(true);
                Object value = field.get(null);
                if (!(value instanceof String)) return null;
                out.append((String) value);
            }
            return out.toString();
        } catch (ReflectiveOperationException | RuntimeException failure) {
            return null;
        }
    }
}
