package dev.jason.gboardpatches.extension.backuprestore.gboarddata;

import android.content.*;
import android.content.pm.PackageInfo;
import android.os.Build;
import java.io.*;
import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.zip.*;

/** Target-context export and restore of Gboard's personal data through Gboard's own backup providers. */
public final class GboardDataBackupManager {
    private static final String WORK_DIRECTORY = "gboard-data-backup-work";
    private static final long UNLIMITED_COLLECTOR_QUOTA = Long.MAX_VALUE / 4L;
    private static final int MAX_SETTINGS_BYTES = 8 * 1024 * 1024;
    static final long MAX_RESTORE_ARCHIVE_BYTES = 192L * 1024L * 1024L, MAX_RESTORE_DECOMPRESSED_BYTES = 256L * 1024L * 1024L, MAX_RESTORE_ENTRY_BYTES = 128L * 1024L * 1024L;

    private GboardDataBackupManager() { }

    public static GboardDataBackupResults.Inspection inspect(Context context, GboardDataBackupBinding binding) throws Exception {
        Context app = applicationContext(context);
        List<GboardDataBackupResults.Provider> providers = new ArrayList<>();
        for (Object p : providers(app, binding)) providers.add(new GboardDataBackupResults.Provider(id(binding, p), category(binding, p)));
        return new GboardDataBackupResults.Inspection(versionName(app), versionCode(app), providers);
    }

    public static GboardDataBackupResults.Export export(Context context, GboardDataBackupBinding binding, OutputStream output, Set<String> selectedIds) throws Exception {
        Context app = applicationContext(context); File work = createWorkDirectory(app);
        List<GboardDataBackupArchive.ProviderEntry> entries = new ArrayList<>(); List<String> failures = new ArrayList<>();
        int settingsCount = -1;
        try (ZipOutputStream zip = new ZipOutputStream(new BufferedOutputStream(output))) {
            int idx = 0;
            for (Object p : providers(app, binding)) {
                String id = id(binding, p);
                if (!GboardDataBackupArchive.isSafeName(id) || GboardDataBackupArchive.SETTINGS_ID.equals(id) || (selectedIds != null && !selectedIds.contains(id))) continue;
                String cat = category(binding, p); File collected = new File(work, "provider-" + idx++ + ".zip");
                try { collect(binding, p, collected); entries.add(new GboardDataBackupArchive.ProviderEntry(id, cat, copyProviderEntries(id, collected, zip))); }
                catch (Throwable f) { failures.add(id + ": " + describe(f)); }
                finally { deleteRecursively(collected); }
            }
            if (selectedIds == null || selectedIds.contains(GboardDataBackupArchive.SETTINGS_ID)) {
                try {
                    Map<String, Map<String, ?>> stores = new LinkedHashMap<>();
                    for (Map.Entry<String, SharedPreferences> s : settingsStores(app).entrySet()) { Map<String, ?> vals = s.getValue().getAll(); if (!vals.isEmpty()) stores.put(s.getKey(), vals); }
                    byte[] settings = GboardDataBackupArchive.Preferences.toJson(stores);
                    zip.putNextEntry(new ZipEntry(GboardDataBackupArchive.SETTINGS_ENTRY)); zip.write(settings); zip.closeEntry();
                    settingsCount = GboardDataBackupArchive.Preferences.count(settings);
                } catch (Throwable f) { failures.add(GboardDataBackupArchive.SETTINGS_ID + ": " + describe(f)); }
            }
            GboardDataBackupArchive.Manifest manifest = new GboardDataBackupArchive.Manifest(versionName(app), versionCode(app), System.currentTimeMillis(), entries, settingsCount);
            zip.putNextEntry(new ZipEntry(GboardDataBackupArchive.MANIFEST_ENTRY)); zip.write(manifest.toJson()); zip.closeEntry(); zip.finish();
            return new GboardDataBackupResults.Export(manifest, failures);
        } finally { deleteRecursively(work); }
    }

    public static GboardDataBackupResults.Restore restore(Context context, GboardDataBackupBinding binding, InputStream input, Set<String> selectedIds) throws Exception {
        Context app = applicationContext(context); File work = createWorkDirectory(app);
        try {
            File archiveFile = new File(work, "archive.zip"); copyBounded(input, archiveFile, MAX_RESTORE_ARCHIVE_BYTES);
            try (ZipFile archive = new ZipFile(archiveFile)) {
                GboardDataBackupArchive.Manifest manifest = GboardDataBackupArchive.readManifest(archive);
                long curVer = versionCode(app);
                if (curVer > 0L && manifest.getGboardVersionCode() > curVer) throw new IllegalStateException(GboardDataBackupResults.ERROR_NEWER_GBOARD);
                return restoreProviders(app, binding, archive, manifest, work, selectedIds);
            }
        } finally { deleteRecursively(work); }
    }

    private static GboardDataBackupResults.Restore restoreProviders(Context context, GboardDataBackupBinding binding,
            ZipFile archive, GboardDataBackupArchive.Manifest manifest, File work, Set<String> selectedIds) throws Exception {
        Map<String, Object> registered = new LinkedHashMap<>();
        for (Object p : providers(context, binding)) registered.put(id(binding, p), p);
        List<GboardDataBackupResults.Outcome> outcomes = new ArrayList<>();
        Map<String, Object> request = new LinkedHashMap<>(); Map<String, Map<String, File>> requestedFiles = new LinkedHashMap<>(); Map<String, List<String>> missingKeys = new LinkedHashMap<>();
        int fileIndex = 0; long totalBytes = 0L;
        for (GboardDataBackupArchive.ProviderEntry entry : manifest.getProviders()) {
            String id = entry.getId();
            if (selectedIds != null && !selectedIds.contains(id)) continue;
            if (!registered.containsKey(id)) { outcomes.add(GboardDataBackupResults.Outcome.unsupported(id, entry.getCategory(), entry.getKeys())); continue; }
            Map<String, File> files = new LinkedHashMap<>(); List<String> missing = new ArrayList<>();
            for (String key : entry.getKeys()) {
                ZipEntry ze = archive.getEntry(GboardDataBackupArchive.providerEntryName(id, key));
                if (ze == null) { missing.add(key); continue; }
                long budget = Math.min(MAX_RESTORE_ENTRY_BYTES, MAX_RESTORE_DECOMPRESSED_BYTES - totalBytes);
                if (budget < 0L) throw new IOException("Backup decompressed size exceeded limit");
                File f = new File(work, "restore-" + fileIndex++);
                try (InputStream in = archive.getInputStream(ze)) { totalBytes += copyBounded(in, f, budget); }
                files.put(key, f);
            }
            missingKeys.put(id, missing);
            if (files.isEmpty()) { outcomes.add(GboardDataBackupResults.Outcome.of(id, entry.getCategory(), Collections.emptyList(), missing, null)); continue; }
            requestedFiles.put(id, files);
            request.put(id, binding.immutableMapCopy.invoke(null, files));
        }
        String dispatchError = null;
        if (!request.isEmpty()) { try { binding.dispatcher.invoke(null, context, request); } catch (Throwable f) { dispatchError = describe(f); } }
        for (Map.Entry<String, Map<String, File>> p : requestedFiles.entrySet()) {
            List<String> restored = new ArrayList<>(), failed = new ArrayList<>(missingKeys.get(p.getKey()));
            for (Map.Entry<String, File> f : p.getValue().entrySet()) (f.getValue().exists() ? failed : restored).add(f.getKey());
            outcomes.add(GboardDataBackupResults.Outcome.of(p.getKey(), category(binding, registered.get(p.getKey())), restored, failed, dispatchError));
        }
        if (manifest.hasSettings() && (selectedIds == null || selectedIds.contains(GboardDataBackupArchive.SETTINGS_ID))) outcomes.add(restoreSettings(context, archive));
        outcomes.sort(Comparator.comparing(GboardDataBackupResults.Outcome::getId));
        return new GboardDataBackupResults.Restore(manifest.getGboardVersionName(), outcomes);
    }

    private static GboardDataBackupResults.Outcome restoreSettings(Context context, ZipFile archive) {
        List<String> keys = Collections.singletonList(GboardDataBackupArchive.SETTINGS_ENTRY);
        ZipEntry entry = archive.getEntry(GboardDataBackupArchive.SETTINGS_ENTRY);
        if (entry == null) return GboardDataBackupResults.Outcome.of(GboardDataBackupArchive.SETTINGS_ID, GboardDataBackupArchive.SETTINGS_CATEGORY, Collections.emptyList(), keys, null);
        try (InputStream in = archive.getInputStream(entry)) {
            byte[] json = GboardDataBackupArchive.readBounded(in, MAX_SETTINGS_BYTES);
            Map<String, SharedPreferences> stores = settingsStores(context);
            for (SharedPreferences.Editor ed : GboardDataBackupArchive.Preferences.apply(json, s -> stores.containsKey(s) ? stores.get(s).edit() : null)) {
                if (!ed.commit()) throw new IOException("SharedPreferences commit failed");
            }
            return GboardDataBackupResults.Outcome.of(GboardDataBackupArchive.SETTINGS_ID, GboardDataBackupArchive.SETTINGS_CATEGORY, keys, Collections.emptyList(), null);
        } catch (Throwable f) { return GboardDataBackupResults.Outcome.of(GboardDataBackupArchive.SETTINGS_ID, GboardDataBackupArchive.SETTINGS_CATEGORY, Collections.emptyList(), keys, describe(f)); }
    }

    private static void collect(GboardDataBackupBinding binding, Object provider, File target) throws Exception {
        FileOutputStream output = new FileOutputStream(target); Object collector;
        try { collector = binding.collectorConstructor.newInstance(output); }
        catch (Throwable f) { try { output.close(); } catch (Throwable cf) { f.addSuppressed(cf); } throw f; }
        try {
            if (binding.collectorQuota != null) binding.collectorQuota.setLong(collector, UNLIMITED_COLLECTOR_QUOTA);
            binding.backup.invoke(provider, collector);
        } finally { try { binding.collectorClose.invoke(collector); } finally { try { output.close(); } catch (Throwable ignored) { } } }
    }

    private static List<String> copyProviderEntries(String id, File collected, ZipOutputStream zip) throws IOException {
        List<String> keys = new ArrayList<>(); if (!collected.isFile() || collected.length() == 0L) return keys;
        String prefix = id + "_";
        try (ZipFile source = new ZipFile(collected)) {
            for (Enumeration<? extends ZipEntry> entries = source.entries(); entries.hasMoreElements();) {
                ZipEntry e = entries.nextElement(); String name = e.getName();
                if (e.isDirectory() || !name.startsWith(prefix)) throw new IOException("Unexpected provider entry " + name);
                String key = name.substring(prefix.length());
                zip.putNextEntry(new ZipEntry(GboardDataBackupArchive.providerEntryName(id, key)));
                try (InputStream in = source.getInputStream(e)) { pumpBounded(in, zip, Long.MAX_VALUE); }
                zip.closeEntry(); keys.add(key);
            }
        }
        return keys;
    }

    private static List<Object> providers(Context context, GboardDataBackupBinding binding) throws Exception {
        Object result = invoke(binding.registry, null, context, binding.providerType);
        if (!(result instanceof Map<?, ?> map)) throw new IllegalStateException("Provider registry returned no map");
        List<Object> list = new ArrayList<>();
        for (Object p : map.values()) if (binding.providerType.isInstance(p)) list.add(p);
        list.sort(Comparator.comparing(p -> { try { return id(binding, p); } catch (Exception f) { return ""; } }));
        return list;
    }

    private static String id(GboardDataBackupBinding b, Object p) throws Exception { return String.valueOf(invoke(b.id, p)); }
    private static String category(GboardDataBackupBinding b, Object p) throws Exception { return String.valueOf(invoke(b.category, p)); }

    private static Object invoke(java.lang.reflect.Method m, Object r, Object... args) throws Exception {
        try { return m.invoke(r, args); } catch (InvocationTargetException f) { if (f.getCause() instanceof Exception ex) throw ex; throw f; }
    }

    static Map<String, SharedPreferences> settingsStores(Context context) {
        String name = context.getPackageName() + "_preferences";
        Map<String, SharedPreferences> stores = new LinkedHashMap<>();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                Context dev = context.createDeviceProtectedStorageContext();
                if (dev != null && !dev.getDataDir().getAbsoluteFile().equals(context.getDataDir().getAbsoluteFile())) {
                    stores.put(GboardDataBackupArchive.Preferences.DEVICE_PROTECTED, dev.getSharedPreferences(name, Context.MODE_PRIVATE));
                }
            } catch (Throwable unavailable) { }
        }
        stores.put(GboardDataBackupArchive.Preferences.CREDENTIAL, context.getSharedPreferences(name, Context.MODE_PRIVATE));
        return stores;
    }

    private static String versionName(Context ctx) { PackageInfo i = packageInfo(ctx); return i == null || i.versionName == null ? "" : i.versionName; }
    private static long versionCode(Context ctx) { PackageInfo i = packageInfo(ctx); return i == null ? 0L : (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P ? i.getLongVersionCode() : i.versionCode); }
    private static PackageInfo packageInfo(Context ctx) { try { return ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0); } catch (Throwable ignored) { return null; } }

    private static File createWorkDirectory(Context context) throws IOException {
        File root = new File(context.getNoBackupFilesDir(), WORK_DIRECTORY); File[] stale = root.listFiles();
        if (stale != null) { long cutoff = System.currentTimeMillis() - 86_400_000L; for (File f : stale) if (f.lastModified() < cutoff) deleteRecursively(f); }
        File work = new File(root, UUID.randomUUID().toString());
        if (!work.mkdirs()) throw new IOException("Unable to create backup work directory");
        return work;
    }

    static long copyBounded(InputStream input, File target, long maxBytes) throws IOException {
        if (maxBytes < 0L) throw new IOException("Backup stream exceeded maximum allowed size");
        try (InputStream buffered = new BufferedInputStream(input); OutputStream out = new BufferedOutputStream(new FileOutputStream(target))) { return pumpBounded(buffered, out, maxBytes); }
        catch (IOException f) { deleteRecursively(target); throw f; }
    }

    private static long pumpBounded(InputStream in, OutputStream out, long maxBytes) throws IOException {
        byte[] buf = new byte[64 * 1024]; long total = 0L;
        for (int n; (n = in.read(buf)) > 0;) {
            if (maxBytes != Long.MAX_VALUE && n > maxBytes - total) throw new IOException("Backup stream exceeded maximum allowed size (" + maxBytes + " bytes)");
            total += n; out.write(buf, 0, n);
        }
        return total;
    }

    static void deleteRecursively(File file) {
        if (file == null || !file.exists()) return;
        File[] children = file.listFiles();
        if (children != null) for (File c : children) deleteRecursively(c);
        file.delete();
    }

    static String describe(Throwable failure) {
        Throwable c = failure; while (c instanceof InvocationTargetException && c.getCause() != null) c = c.getCause();
        String msg = c.getMessage(); return c.getClass().getSimpleName() + (msg == null ? "" : ": " + msg);
    }

    private static Context applicationContext(Context context) {
        if (context == null) throw new IllegalArgumentException("Context is required");
        Context app = context.getApplicationContext(); return app != null ? app : context;
    }
}
