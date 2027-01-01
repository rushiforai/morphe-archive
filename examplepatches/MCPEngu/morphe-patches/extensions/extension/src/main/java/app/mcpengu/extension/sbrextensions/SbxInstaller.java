package app.mcpengu.extension.sbrextensions;

import android.content.Context;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Install pipeline shared by the extensions page, the manager activity and the exported
 * install activity: archive (CRX3 or ZIP), unpacked folder, Chrome Web Store id, and
 * packing a folder into a CRX.
 *
 * Every source ends as a CRX3 in {@link SbxStore#crxDir}, a registry entry, and a native
 * install. Long-running work is tracked as a {@link #start task} so the page, which only
 * talks to Java through synchronous bridge calls, can poll progress instead of blocking.
 */
final class SbxInstaller {
    private static final String CWS_ID_RE = "[a-p]{32}";

    /** Registry {@code source} values; the page shows them as the extension's origin. */
    static final String SOURCE_FILE = "user";
    static final String SOURCE_WEB_STORE = "webstore";
    static final String SOURCE_UNPACKED = "unpacked";

    private static final List<JSONObject> TASKS = new ArrayList<>();
    private static int taskSeq;

    private SbxInstaller() { }

    /** A step that returns the installed extension id (or a result message). */
    interface Job {
        String run() throws Exception;
    }

    /**
     * Runs a job on its own thread and records it, so callers on a Java-bridge thread
     * return at once. Returns the task's sequence number.
     */
    static int start(String kind, String label, Job job) {
        final JSONObject task = new JSONObject();
        final int seq;
        synchronized (TASKS) {
            seq = ++taskSeq;
            try {
                task.put("seq", seq).put("kind", kind).put("label", label)
                        .put("state", "running");
            } catch (Exception ignored) {
            }
            TASKS.add(task);
            while (TASKS.size() > 20) TASKS.remove(0);
        }
        new Thread(() -> {
            String state;
            String result;
            try {
                result = job.run();
                state = "done";
            } catch (Throwable t) {
                SbxManager.log(kind + " failed: " + t);
                result = t.getMessage() != null ? t.getMessage() : t.toString();
                state = "error";
            }
            synchronized (TASKS) {
                try {
                    task.put("state", state).put("result", result == null ? "" : result);
                } catch (Exception ignored) {
                }
            }
        }, "sbx-" + kind).start();
        return seq;
    }

    /** Snapshot of recent tasks with a sequence number above {@code since}. */
    static JSONArray tasks(int since) {
        JSONArray out = new JSONArray();
        synchronized (TASKS) {
            for (JSONObject t : TASKS) {
                if (t.optInt("seq") > since || "running".equals(t.optString("state"))) {
                    try {
                        out.put(new JSONObject(t.toString()));
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        return out;
    }

    /**
     * Records a completed-but-failed outcome as its own task, for failures discovered
     * after the originating task already reported done - the native install is
     * asynchronous, and an extension the runtime silently refused to register (its log
     * shows IDS_EXTENSION_PACKAGE_UNZIP_ERROR and the page showed "installed") surfaces
     * here when the finalize poll finds nothing.
     */
    static void reportFailure(String kind, String message) {
        JSONObject task = new JSONObject();
        synchronized (TASKS) {
            try {
                task.put("seq", ++taskSeq).put("kind", kind).put("label", message)
                        .put("state", "error").put("result", message);
            } catch (Exception ignored) {
            }
            TASKS.add(task);
            while (TASKS.size() > 20) TASKS.remove(0);
        }
    }

    static String extractCwsId(String value) {
        if (value == null) return null;
        String v = value.trim();
        if (v.matches(CWS_ID_RE)) return v;
        // any URL ending with a 32-letter path segment
        String[] parts = v.split("[/?#]+");
        for (int i = parts.length - 1; i >= 0; i--) {
            if (parts[i].matches(CWS_ID_RE)) return parts[i];
        }
        return null;
    }

    private static final java.util.regex.Pattern EXT_ID_PATTERN =
            java.util.regex.Pattern.compile("[a-p]{32}");

    static boolean isValidId(String id) {
        return id != null && EXT_ID_PATTERN.matcher(id).matches();
    }

    /** Installs a CRX3 or ZIP read from {@code in}. Returns the extension id. */
    static String importArchive(Context context, InputStream in) throws Exception {
        File staging = File.createTempFile("import-", ".bin", SbxStore.dir(context));
        try {
            copy(in, staging);
            boolean hasCrxMagic = hasCrxMagic(staging);
            byte[] spki = CrxBuilder.verifyCrx3PublicKey(staging);
            if (hasCrxMagic && spki == null) {
                throw new IllegalStateException("Invalid or tampered CRX3 signature");
            }
            String id;
            File crx;
            if (spki != null && isStoreCrx(context, staging)) {
                // A real CRX3: install directly under its own id.
                id = CrxBuilder.idForPublicKey(spki);
                crx = SbxStore.crxFile(context, id);
                if (!staging.renameTo(crx)) throw new IllegalStateException("rename failed");
            } else {
                // ZIP, or a verified CRX3 that must be rebuilt (no manifest / uBlock, see
                // isStoreCrx): pack into our own CRX3 so the install-time shims apply.
                byte[] payload = hasCrxMagic ? CrxBuilder.zipPayload(staging) : null;
                if (payload != null) {
                    try (java.io.FileOutputStream out = new java.io.FileOutputStream(staging)) {
                        out.write(payload);
                    }
                }
                String keyName = hasCrxMagic
                        ? stableKeyName(staging) + "-" + java.util.UUID.randomUUID().toString().substring(0, 8)
                        : keyNameFor(context, staging, SOURCE_FILE, null);
                id = buildInto(context, staging, keyName);
                crx = SbxStore.crxFile(context, id);
                register(context, id, crx, SOURCE_FILE, null, keyName);
                return id;
            }
            register(context, id, crx, SOURCE_FILE, null);
            return id;
        } finally {
            //noinspection ResultOfMethodCallIgnored
            staging.delete();
        }
    }

    private static boolean hasCrxMagic(File file) {
        try (java.io.FileInputStream fis = new java.io.FileInputStream(file)) {
            byte[] head = new byte[4];
            return fis.read(head) == 4
                    && head[0] == 'C' && head[1] == 'r' && head[2] == '2' && head[3] == '4';
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * True when a CRX3 can be installed as-is. Anything else is rebuilt through
     * {@link #buildInto}, so the install-time compatibility shims (the uBlock Origin
     * webext shim among them) apply to it - a CRX3 handed to the native runtime directly
     * skips every shim, and a stock uBlock Origin CRX then hits the documented
     * chrome.privacy renderer kill loop at startup.
     *
     * Rebuilt through the build path are: archives without a parseable manifest (which the
     * native unpacker rejects anyway) and uBlock Origin archives (name starts with
     * "uBlock", the same rule {@code CrxBuilder.applyUboShim} uses). Store CRXs of other
     * extensions keep the fast direct path - their bytes stay exactly as downloaded.
     */
    private static boolean isStoreCrx(Context context, File crx) throws Exception {
        JSONObject manifest = CrxBuilder.manifest(crx);
        if (manifest == null) return false;
        return !manifest.optString("name", "").startsWith("uBlock");
    }

    /**
     * Installs an unpacked extension folder (a SAF tree). The tree URI is kept in the
     * registry so "Reload" can rebuild from the folder, as chrome://extensions does for
     * unpacked extensions.
     */
    static String importFolder(Context context, Uri tree) throws Exception {
        File dir = copyTree(context, tree);
        try {
            // Chromium keys an unpacked extension by its folder, so loading the same
            // folder again (edited, or with a new version) keeps the extension's id.
            String keyName = keyNameFor(context, dir, SOURCE_UNPACKED, tree.toString());
            String id = buildInto(context, dir, keyName);
            register(context, id, SbxStore.crxFile(context, id), SOURCE_UNPACKED, tree, keyName);
            return id;
        } finally {
            deleteRecursively(dir);
        }
    }

    /**
     * Rebuilds an unpacked extension from the folder it was loaded from, signed with the
     * extension's own key so the id cannot change (a manifest edit used to change it: the
     * key was named after name+version).
     */
    static String reloadUnpacked(Context context, String id) throws Exception {
        JSONObject entry = SbxStore.entry(context, id);
        String uri = entry != null ? entry.optString("unpackedUri", "") : "";
        if (uri.isEmpty()) throw new IllegalStateException("not an unpacked extension");
        String keyName = keyNameOf(context, id);
        if (keyName == null) throw new IllegalStateException("the extension's key is missing");
        Uri tree = Uri.parse(uri);
        File dir = copyTree(context, tree);
        try {
            String newId = buildInto(context, dir, keyName);
            if (!newId.equals(id)) {
                throw new IllegalStateException("folder now builds a different extension");
            }
            register(context, id, SbxStore.crxFile(context, id), SOURCE_UNPACKED, tree, keyName);
            return id;
        } finally {
            deleteRecursively(dir);
        }
    }

    /**
     * The key an import is signed with: the key of the registry extension it replaces
     * (same unpacked folder, or for a ZIP the same extension name), else a new name.
     */
    private static String keyNameFor(Context context, File source, String sourceKind,
                                     String treeUri) {
        if (treeUri != null) {
            JSONArray ids = SbxStore.ids(context);
            for (int i = 0; i < ids.length(); i++) {
                String id = ids.optString(i);
                JSONObject entry = SbxStore.entry(context, id);
                if (entry == null || !sourceKind.equals(entry.optString("source"))) continue;
                if (!treeUri.equals(entry.optString("unpackedUri"))) continue;
                String keyName = keyNameOf(context, id);
                if (keyName != null) return keyName;
            }
        }
        String base = stableKeyName(source);
        if (treeUri == null) {
            // Avoid manifest "name" collision hijacking an existing extension's signing key.
            File existing = new File(SbxStore.crxDir(context), base + ".key");
            if (existing.exists()) {
                return base + "-" + java.util.UUID.randomUUID().toString().substring(0, 8);
            }
        }
        return base;
    }

    /**
     * The name of the key that signs a registry extension: recorded at import, or found by
     * matching each stored key's id (entries written before the name was recorded).
     */
    static String keyNameOf(Context context, String id) {
        JSONObject entry = SbxStore.entry(context, id);
        String recorded = entry != null ? entry.optString("keyName", "") : "";
        if (!recorded.isEmpty() && new File(SbxStore.crxDir(context), recorded + ".key").isFile()) {
            return recorded;
        }
        File[] keys = SbxStore.crxDir(context).listFiles((d, n) -> n.endsWith(".key"));
        if (keys == null) return null;
        for (File key : keys) {
            String base = key.getName().substring(0, key.getName().length() - 4);
            if (id.equals(CrxBuilder.idForKeyFile(key))) return base;
        }
        return null;
    }

    private static String manifestName(File source) {
        try {
            if (source.isDirectory()) {
                byte[] all = java.nio.file.Files.readAllBytes(
                        new File(source, "manifest.json").toPath());
                return new JSONObject(new String(all, "UTF-8")).optString("name", "");
            }
            JSONObject m = CrxBuilder.manifest(source);
            return m != null ? m.optString("name", "") : "";
        } catch (Exception e) {
            return "";
        }
    }

    /** Packs a folder into a signed CRX3 and returns the file (in the store's temp area). */
    static File packFolder(Context context, Uri tree) throws Exception {
        File dir = copyTree(context, tree);
        try {
            File out = new File(SbxStore.dir(context), "packed.crx");
            CrxBuilder.build(dir, SbxStore.crxDir(context), out, stableKeyName(dir));
            return out;
        } finally {
            deleteRecursively(dir);
        }
    }

    /** Downloads an item from the Chrome Web Store and installs it. Blocking. */
    static String installFromWebStore(Context context, String id) throws Exception {
        File crx = download(context, id);
        register(context, id, crx, SOURCE_WEB_STORE, null);
        return id;
    }

    /**
     * Installs a CRX already downloaded for a store id (staged while the consent dialog
     * showed its permissions). The archive is the one {@link #download} validated, so
     * only the registry bookkeeping runs.
     */
    static String installStaged(Context context, String id, File staged) throws Exception {
        File crx = SbxStore.crxFile(context, id);
        if (!staged.renameTo(crx)) {
            //noinspection ResultOfMethodCallIgnored
            staged.delete();
            throw new IllegalStateException("rename failed");
        }
        register(context, id, crx, SOURCE_WEB_STORE, null);
        return id;
    }

    /**
     * Downloads the store's current version and installs it when it differs from the
     * installed one. Returns whether an update was installed.
     */
    static boolean updateFromWebStore(Context context, String id) throws Exception {
        File current = SbxStore.crxFile(context, id);
        JSONObject before = CrxBuilder.manifest(current);
        File tmp = new File(SbxStore.crxDir(context), id + ".update");
        File fresh = download(context, id, tmp);
        try {
            JSONObject after = CrxBuilder.manifest(fresh);
            String oldVersion = before != null ? before.optString("version") : "";
            String newVersion = after != null ? after.optString("version") : "";
            if (newVersion.isEmpty() || newVersion.equals(oldVersion)) return false;
            if (!fresh.renameTo(current)) throw new IllegalStateException("rename failed");
            register(context, id, current, SOURCE_WEB_STORE, null);
            SbxManager.log("updated " + id.substring(0, 5) + " " + oldVersion + " -> "
                    + newVersion);
            return true;
        } finally {
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
        }
    }

    /**
     * Downloads the store's current CRX for {@code id} to {@code to} and parses its
     * manifest, so the install-consent dialog can list the permissions the extension
     * would grant before the user confirms. Blocking; validates the CRX3's id exactly
     * like {@link #download}.
     */
    static JSONObject downloadManifest(Context context, String id, File to) throws Exception {
        download(context, id, to);
        return CrxBuilder.manifest(to);
    }

    /** Downloads into the extension's CRX slot after checking the CRX3 id. */
    private static File download(Context context, String id) throws Exception {
        File tmp = new File(SbxStore.crxDir(context), id + ".download");
        try {
            download(context, id, tmp);
            File crx = SbxStore.crxFile(context, id);
            if (!tmp.renameTo(crx)) throw new IllegalStateException("rename failed");
            return crx;
        } finally {
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
        }
    }

    private static File download(Context context, String id, File to) throws Exception {
        if (!isValidId(id)) throw new IllegalArgumentException("invalid extension id");
        java.net.URL url = new java.net.URL(
                "https://clients2.google.com/service/update2/crx"
                        + "?response=redirect&acceptformat=crx3"
                        + "&prodversion=143.0.7499.194"
                        + "&x=id%3D" + id + "%26installsource%3Dondemand%26uc");
        javax.net.ssl.HttpsURLConnection conn =
                (javax.net.ssl.HttpsURLConnection) url.openConnection();
        conn.setInstanceFollowRedirects(true);
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(60000);
        try {
            int code = conn.getResponseCode();
            java.net.URL finalUrl = conn.getURL();
            String finalHost = finalUrl != null && finalUrl.getHost() != null
                    ? finalUrl.getHost().toLowerCase(java.util.Locale.US) : "";
            if (finalUrl == null || !"https".equalsIgnoreCase(finalUrl.getProtocol())
                    || !(finalHost.equals("google.com") || finalHost.endsWith(".google.com")
                    || finalHost.endsWith(".googleusercontent.com")
                    || finalHost.endsWith(".gvt1.com"))) {
                throw new SecurityException("unexpected download redirect host");
            }
            if (code == 204) throw new IllegalStateException("not available on the Chrome Web Store");
            if (code != 200) throw new IllegalStateException("HTTP " + code);
            try (InputStream in = conn.getInputStream()) {
                copy(in, to);
            }
        } finally {
            conn.disconnect();
        }
        byte[] spki = CrxBuilder.verifyCrx3PublicKey(to);
        if (spki == null) throw new IllegalStateException("download is not a valid CRX3");
        String realId = CrxBuilder.idForPublicKey(spki);
        if (!realId.equals(id)) throw new IllegalStateException("id mismatch: " + realId);
        return to;
    }

    /**
     * Records the extension in the registry and hands it to the native installer. When the
     * runtime is not up yet, the boot reconcile installs it on the next start.
     */
    static void register(Context context, String id, File crx, String source, Uri tree)
            throws Exception {
        register(context, id, crx, source, tree, null);
    }

    static void register(Context context, String id, File crx, String source, Uri tree,
                         String keyName) throws Exception {
        JSONObject manifest = CrxBuilder.manifest(crx);
        // A reinstall (update, reload) keeps the user's on/off choice.
        JSONObject previous = SbxStore.entry(context, id);
        boolean enabled = previous == null || previous.optBoolean("enabled", true);
        JSONObject entry = new JSONObject();
        entry.put("name", manifest != null
                ? manifest.optString("name", id.substring(0, 5)) : id.substring(0, 5));
        entry.put("version", manifest != null ? manifest.optString("version", "?") : "?");
        entry.put("enabled", enabled);
        entry.put("source", source);
        if (tree != null) entry.put("unpackedUri", tree.toString());
        if (keyName != null) entry.put("keyName", keyName);
        SbxStore.put(context, id, entry);
        SbxExtensionInfo.invalidate(id);
        SbxShortcuts.invalidate();
        if (!SbxManager.helperReady() || !SbxManager.runtimeReady()) {
            SbxManager.log("installer: runtime not ready, " + id.substring(0, 5)
                    + " installs on next start");
            return;
        }
        if (!SbxManager.install(id, crx.getAbsolutePath())) {
            throw new IllegalStateException("the browser rejected the extension");
        }
        // Blocking: runs on the installer task thread, so the task reports "done" only
        // after the tag+enable settle and the page's final poll renders the real toggle
        // state (the async variant raced the page render, showing OFF).
        if (!SbxManager.finalizeNow(id, enabled)) {
            throw new IllegalStateException("The extension was installed but the browser "
                    + "could not load it. Check the manifest and try restarting Samsung "
                    + "Internet.");
        }
        if (SOURCE_FILE.equals(source)) SbxDetailsRows.onFileInstalled(context, id);
        if (SbxManager.secretModeAllowed(id)) {
            SbxManager.setSecretModeAllowed(id, true);
        }
    }

    private static String buildInto(Context context, File source, String keyName)
            throws Exception {
        File out = new File(SbxStore.crxDir(context),
                "pending-" + System.currentTimeMillis() + ".crx");
        String id = CrxBuilder.build(source, SbxStore.crxDir(context), out, keyName);
        File crx = SbxStore.crxFile(context, id);
        if (!out.renameTo(crx)) {
            //noinspection ResultOfMethodCallIgnored
            out.delete();
            throw new IllegalStateException("rename failed");
        }
        return id;
    }

    private static final long MAX_ARCHIVE_BYTES = 128L * 1024 * 1024;
    private static final int MAX_TREE_FILES = 10_000;
    private static final int MAX_TREE_DEPTH = 32;

    private static File copyTree(Context context, Uri tree) throws Exception {
        File dir = new File(SbxStore.dir(context), "import-dir-" + System.currentTimeMillis());
        deleteRecursively(dir);
        //noinspection ResultOfMethodCallIgnored
        dir.mkdirs();
        String rootCanon = dir.getCanonicalPath() + File.separator;
        walkTree(context, tree, android.provider.DocumentsContract.getTreeDocumentId(tree),
                dir, rootCanon, 0, new int[]{0}, new long[]{0L});
        if (!new File(dir, "manifest.json").isFile()) {
            deleteRecursively(dir);
            throw new IllegalStateException("folder has no manifest.json");
        }
        return dir;
    }

    private static void walkTree(Context context, Uri tree, String docId, File target,
                                 String rootCanon, int depth, int[] fileCount, long[] totalBytes)
            throws Exception {
        if (depth > MAX_TREE_DEPTH) {
            throw new IllegalStateException("extension folder too deep");
        }
        android.content.ContentResolver cr = context.getContentResolver();
        Uri children = android.provider.DocumentsContract
                .buildChildDocumentsUriUsingTree(tree, docId);
        try (android.database.Cursor c = cr.query(children, new String[]{
                android.provider.DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                android.provider.DocumentsContract.Document.COLUMN_MIME_TYPE},
                null, null, null)) {
            if (c == null) return;
            while (c.moveToNext()) {
                String childId = c.getString(0);
                String name = c.getString(1);
                if (name == null || name.isEmpty() || name.equals(".") || name.equals("..")
                        || name.contains("/") || name.contains("\\") || name.indexOf('\0') >= 0) {
                    continue;
                }
                if (excluded(name)) continue;
                File local = new File(target, name);
                if (!local.getCanonicalPath().startsWith(rootCanon)) continue;
                if (android.provider.DocumentsContract.Document.MIME_TYPE_DIR
                        .equals(c.getString(2))) {
                    //noinspection ResultOfMethodCallIgnored
                    local.mkdirs();
                    walkTree(context, tree, childId, local, rootCanon, depth + 1, fileCount, totalBytes);
                } else {
                    if (++fileCount[0] > MAX_TREE_FILES) {
                        throw new IllegalStateException("extension folder has too many files");
                    }
                    Uri doc = android.provider.DocumentsContract
                            .buildDocumentUriUsingTree(tree, childId);
                    try (InputStream in = cr.openInputStream(doc)) {
                        totalBytes[0] += copyCapped(in, local, MAX_ARCHIVE_BYTES - totalBytes[0]);
                    }
                }
            }
        }
    }

    /**
     * Files never copied out of an extension folder, as Chromium's packer leaves them out:
     * hidden files (.git, .DS_Store), private keys, and packed .crx files - a CRX saved
     * into the folder by "Pack extension" would otherwise be packed into every rebuild.
     */
    static boolean excluded(String name) {
        String lower = name.toLowerCase(java.util.Locale.ROOT);
        return name.startsWith(".") || lower.endsWith(".crx") || lower.endsWith(".pem");
    }

    /**
     * Derives a filesystem-safe, identity-stable key name from an extension's
     * manifest.json (name + version), falling back to a timestamp.
     */
    static String stableKeyName(File source) {
        String name = "";
        String version = "";
        try {
            JSONObject m = null;
            if (source.isDirectory()) {
                byte[] all = java.nio.file.Files.readAllBytes(
                        new File(source, "manifest.json").toPath());
                m = new JSONObject(new String(all, "UTF-8"));
            } else {
                m = CrxBuilder.manifest(source);
                if (m != null) {
                    name = m.optString("name", "");
                    version = m.optString("version", "");
                }
            }
        } catch (Exception ignored) {
        }
        String candidate = (name + "-" + version).replaceAll("[^A-Za-z0-9._-]", "_");
        if (candidate.length() > 60) candidate = candidate.substring(0, 60);
        if (candidate.replaceAll("[^A-Za-z0-9]", "").isEmpty()) {
            candidate = "ext-" + Long.toHexString(System.currentTimeMillis());
        }
        return candidate;
    }

    static void copy(InputStream in, File to) throws Exception {
        copyCapped(in, to, MAX_ARCHIVE_BYTES);
    }

    private static long copyCapped(InputStream in, File to, long maxBytes) throws Exception {
        if (in == null) throw new IllegalStateException("cannot open source");
        long total = 0;
        try (FileOutputStream out = new FileOutputStream(to)) {
            byte[] buf = new byte[65536];
            int n;
            while ((n = in.read(buf)) > 0) {
                total += n;
                if (total > maxBytes) {
                    throw new IllegalStateException("archive exceeds 128 MB size limit");
                }
                out.write(buf, 0, n);
            }
        }
        return total;
    }

    static void deleteRecursively(File f) {
        if (f == null || !f.exists()) return;
        File[] children = f.listFiles();
        if (children != null) for (File c : children) deleteRecursively(c);
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }
}
