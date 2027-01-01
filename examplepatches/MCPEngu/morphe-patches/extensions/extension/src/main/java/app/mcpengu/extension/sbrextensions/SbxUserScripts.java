package app.mcpengu.extension.sbrextensions;

import android.content.Context;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Per-extension "Allow User Scripts" grant.
 * Chromium gates the {@code userScripts} API behind a per-extension permission the user
 * flips in chrome://extensions. Samsung Internet ships no chrome://extensions page, so the
 * grant is collected here (extension manager card, and the row on Samsung's details screen)
 * and written into the browser profile's own preference before startup by
 * {@link SbxPrefs}, in the same keys Chromium uses: the per-extension
 * {@code user_scripts_enabled} pref, the {@code userScripts} entry in
 * {@code granted_permissions}/{@code runtime_granted_permissions}, and the profile-wide
 * {@code extensions.ui.developer_mode} flag.
 *
 * All eight browser-side userScripts handlers (register, getScripts, unregister, update,
 * execute, configureWorld, getWorldConfigurations, resetWorldConfiguration) ship in
 * libterrace.so in 30.0.5.27, and the renderer API schema table lists the namespace, so
 * the grant alone is what unlocks the API - no native patching is involved.
 *
 * Grants live in their own file rather than in the extension registry: the details screen
 * also lists extensions installed by Samsung (Add-ons / Galaxy Store), which must not
 * become registry entries - the manager would then try to reinstall a CRX that does not
 * exist and show them as "Not installed".
 *
 * Off by default, matching Chromium, where the permission is opt-in.
 */
public final class SbxUserScripts {
    private static final String FILE = "userScripts.json";
    private static JSONObject cachedGrants;
    private static long cachedMtime = -1L;
    private static long cachedLen = -1L;
    private static String cachedPath;

    private SbxUserScripts() { }

    /** Whether the user granted the extension the userScripts API. */
    public static boolean isAllowed(Context context, String extId) {
        if (context == null || extId == null) return false;
        synchronized (SbxUserScripts.class) {
            JSONObject grants = load(context);
            return grants != null && grants.optBoolean(extId, false);
        }
    }

    /** Records the grant. Takes effect on the next browser start (see {@link SbxPrefs}). */
    public static synchronized boolean setAllowed(Context context, String extId, boolean allowed) {
        if (context == null || extId == null) return false;
        JSONObject grants = load(context);
        if (grants == null) grants = new JSONObject();
        try {
            grants.put(extId, allowed);
        } catch (Exception e) {
            return false;
        }
        return save(context, grants);
    }

    /**
     * Whether the extension can use the API at all, i.e. its manifest declares the
     * {@code userScripts} permission. The toggle is only offered for those extensions;
     * showing it for the rest would advertise a capability the browser refuses to grant.
     *
     * Read from the CRX in our store first (authoritative, and available before the profile
     * has recorded the install), then from the manifest Chromium stored in the profile,
     * then from the runtime's permission list.
     */
    public static boolean supported(Context context, String extId) {
        if (context == null || extId == null) return false;
        JSONObject info = SbxExtensionInfo.get(context, extId);
        if (info != null && info.has("userScriptsSupported")) {
            return info.optBoolean("userScriptsSupported", false);
        }
        File crx = SbxStore.crxFile(context, extId);
        if (crx.isFile()) {
            JSONObject manifest = CrxBuilder.manifest(crx);
            // An unreadable CRX falls through to the profile/runtime checks rather than
            // hiding the toggle: the extension may still support the API.
            if (manifest != null) return SbxPrefs.declaresUserScripts(manifest);
        }
        if (SbxPrefs.declaresUserScripts(context, extId)) return true;
        java.util.List<String> permissions = SbxManager.permissions(extId);
        if (permissions != null) {
            for (String permission : permissions) {
                if ("userScripts".equalsIgnoreCase(permission)
                        || "user_scripts".equalsIgnoreCase(permission)) return true;
            }
        }
        return false;
    }

    /** Drops a grant, so removing an extension does not leave its permission behind. */
    public static synchronized void forget(Context context, String extId) {
        if (context == null || extId == null) return;
        JSONObject grants = load(context);
        if (grants == null || !grants.has(extId)) return;
        grants.remove(extId);
        save(context, grants);
    }

    static synchronized java.util.Map<String, Boolean> pendingGrants(Context context) {
        if (context == null) return null;
        JSONObject grants = load(context);
        if (grants == null) return null;
        java.util.Map<String, Boolean> desired = new java.util.LinkedHashMap<>();
        java.util.Iterator<String> keys = grants.keys();
        while (keys.hasNext()) {
            String id = keys.next();
            desired.put(id, grants.optBoolean(id, false));
        }
        return desired;
    }

    /**
     * Writes every recorded grant into the browser profile. Called from the boot provider
     * before the first activity starts the browser process, which is the only point where
     * the profile file can still be edited (see {@link SbxPrefs}).
     */
    static void applyPending(Context context) {
        java.util.Map<String, Boolean> desired = pendingGrants(context);
        if (desired == null || desired.isEmpty()) return;
        java.util.Set<String> applied = SbxPrefs.applyGrants(context, desired);
        SbxManager.log("userScripts grants applied: " + applied.size() + "/" + desired.size());
    }

    private static File file(Context context) {
        return new File(SbxStore.dir(context), FILE);
    }

    private static synchronized JSONObject load(Context context) {
        File file = file(context);
        if (!file.isFile()) return null;
        long len = file.length();
        long mtime = file.lastModified();
        String path = file.getAbsolutePath();
        if (cachedGrants != null && len == cachedLen && mtime == cachedMtime
                && path.equals(cachedPath)) {
            return cachedGrants;
        }
        try (FileInputStream in = new FileInputStream(file)) {
            byte[] buffer = new byte[(int) len];
            int offset = 0;
            while (offset < buffer.length) {
                int read = in.read(buffer, offset, buffer.length - offset);
                if (read < 0) break;
                offset += read;
            }
            JSONObject obj = new JSONObject(new String(buffer, 0, offset, StandardCharsets.UTF_8));
            cachedGrants = obj;
            cachedLen = len;
            cachedMtime = mtime;
            cachedPath = path;
            return obj;
        } catch (Exception e) {
            return null;
        }
    }

    private static synchronized boolean save(Context context, JSONObject grants) {
        File file = file(context);
        File tmp = new File(file.getParentFile(), FILE + ".tmp");
        byte[] data = grants.toString().getBytes(StandardCharsets.UTF_8);
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            out.write(data);
            out.getFD().sync();
        } catch (Exception e) {
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
            return false;
        }
        boolean ok = tmp.renameTo(file);
        if (!ok) {
            try (FileOutputStream out = new FileOutputStream(file)) {
                out.write(data);
                out.getFD().sync();
                ok = true;
            } catch (Exception ignored) {
            }
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
        }
        if (ok) {
            cachedGrants = grants;
            cachedLen = file.length();
            cachedMtime = file.lastModified();
            cachedPath = file.getAbsolutePath();
        }
        return ok;
    }
}
