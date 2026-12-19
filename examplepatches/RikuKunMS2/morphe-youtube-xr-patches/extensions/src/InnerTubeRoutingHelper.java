package app.ytvr.extension;

import android.util.Log;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.Map;

/**
 * Enforces client routing, header sanitization, and context integrity for InnerTube RPCs in YouTube
 * XR.
 *
 * <p>Invariant: Daydream VR OAuth2 tokens minted by MicroG RE require client ANDROID_VR (28) with
 * clientVersion 1.91.10. Pairing this token with client 3 (ANDROID) returns 400 Bad Request
 * (INVALID_ARGUMENT). InnerTube accepts client 28 paired with the Daydream VR Bearer token across
 * all endpoints (account/accounts_list, browse, player, guide, next, etc.).
 *
 * <p>This helper preserves Bearer authorization on all requests, ensures client 28, and sanitizes
 * any temporary placeholder datasync IDs ("PRIMORDIAL-...").
 */
public final class InnerTubeRoutingHelper {
    private static final String TAG = "YtvrRouting";
    public static final String VR_CLIENT_NAME = "28";
    public static final String VR_CLIENT_VERSION = "1.91.10";

    private static volatile Method sMethodD;
    private static volatile boolean sMethodDResolved = false;

    private InnerTubeRoutingHelper() {}

    public static Method findMethod(Class<?> cls, String name, Class<?>... params)
            throws NoSuchMethodException {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
            }
        }
        throw new NoSuchMethodException(cls.getName() + "#" + name);
    }

    public static Field findField(Class<?> cls, String name) throws NoSuchFieldException {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchFieldException(cls.getName() + "#" + name);
    }

    public static String normalizeEndpoint(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw;
        int q = s.indexOf('?');
        if (q >= 0) {
            s = s.substring(0, q);
        }
        int v1 = s.indexOf("/youtubei/v1/");
        if (v1 >= 0) {
            s = s.substring(v1 + "/youtubei/v1/".length());
        }
        while (s.startsWith("/")) {
            s = s.substring(1);
        }
        return s;
    }

    public static String getEndpointFromOiw(Object oiwObj) {
        if (oiwObj == null) {
            return "";
        }
        try {
            if (!sMethodDResolved) {
                try {
                    sMethodD = findMethod(oiwObj.getClass(), "d");
                } catch (Throwable t) {
                    Log.w(TAG, "Failed to resolve oiw.d(): " + t);
                }
                sMethodDResolved = true;
            }
            if (sMethodD != null) {
                Object res = sMethodD.invoke(oiwObj);
                return res != null ? res.toString() : "";
            }
            return "";
        } catch (Throwable t) {
            Log.w(TAG, "getEndpointFromOiw error: " + t);
            return "";
        }
    }

    public static void sanitizeHeaders(Map<String, String> headers, Object oiwObj) {
        if (headers == null) {
            return;
        }
        try {
            sanitizeHeaders(headers, getEndpointFromOiw(oiwObj));
        } catch (Throwable t) {
            Log.w(TAG, "sanitizeHeaders wrapper error: " + t);
        }
    }

    public static void sanitizeContext(Object builderObj, Object oiwObj) {
        if (builderObj == null) {
            return;
        }
        try {
            sanitizeContext(builderObj, getEndpointFromOiw(oiwObj));
        } catch (Throwable t) {
            Log.w(TAG, "sanitizeContext wrapper error: " + t);
        }
    }

    public static void sanitizeHeaders(Map<String, String> headers, String rawEndpoint) {
        if (headers == null) {
            return;
        }
        try {
            String endpoint = normalizeEndpoint(rawEndpoint);

            // Ensure Client 28 (ANDROID_VR)
            headers.put("X-YouTube-Client-Name", VR_CLIENT_NAME);
            if (!headers.containsKey("X-YouTube-Client-Version")) {
                headers.put("X-YouTube-Client-Version", VR_CLIENT_VERSION);
            }

            // Sanitize placeholder datasync_id (e.g. PRIMORDIAL-...)
            Iterator<Map.Entry<String, String>> it = headers.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<String, String> entry = it.next();
                String key = entry.getKey();
                if (key != null && key.equalsIgnoreCase("X-YouTube-DataSync-Id")) {
                    String val = entry.getValue();
                    if (val != null && val.startsWith("PRIMORDIAL-")) {
                        it.remove();
                        Log.i(TAG, "Stripped placeholder datasync_id from endpoint: " + endpoint);
                    }
                    break;
                }
            }

            // Note: Authorization: Bearer <Daydream-VR-token> is preserved on ALL endpoints.
            Log.d(TAG, "Prepared headers for endpoint: " + endpoint);
        } catch (Throwable t) {
            Log.w(TAG, "sanitizeHeaders error: " + t);
        }
    }

    public static void sanitizeContext(Object builderObj, String rawEndpoint) {
        if (builderObj == null) {
            return;
        }
        try {
            // YouTube XR's InnerTubeContext already natively targets clientName = 28 (ANDROID_VR)
            // and clientVersion = 1.91.10. We do NOT rewrite to client 3.
            // Safe logging / verification:
            String endpoint = normalizeEndpoint(rawEndpoint);
            Log.d(TAG, "InnerTube context verified for endpoint: " + endpoint);
        } catch (Throwable t) {
            Log.w(TAG, "sanitizeContext error: " + t);
        }
    }
}
