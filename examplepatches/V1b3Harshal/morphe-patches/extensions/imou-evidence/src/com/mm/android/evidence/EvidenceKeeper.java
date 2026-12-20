package com.mm.android.evidence;

import android.content.Context;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;

/**
 * Preserves raw .dav parts written by the native SDK before LCMediaMp4CombineManager
 * consumes them, together with a JSON manifest and per-file SHA-256.
 */
public final class EvidenceKeeper {
    public static final String TAG = "ImouEvidence";
    public static final String EVIDENCE_DIR = "evidence";
    private static final long MAX_SINGLE_BYTES = 4L * 1024L * 1024L * 1024L;
    private static final long MAX_TOTAL_BYTES = 16L * 1024L * 1024L * 1024L;
    private static final int MAX_VISITED = 8000;
    private static final int MAX_DAV_FILES = 256;
    private static final int MAX_DEPTH = 5;
    private static final long RECENT_WINDOW_MS = 24L * 60L * 60L * 1000L;

    private EvidenceKeeper() {}

    public static File evidenceRoot(Context ctx) {
        File ext = ctx.getExternalFilesDir(null);
        if (ext == null) {
            ext = new File(ctx.getFilesDir(), "external-files");
        }
        return new File(ext, EVIDENCE_DIR);
    }

    private static void ensureDir(File dir) {
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public static String sanitize(String s, int maxLen) {
        if (s == null || s.length() == 0) {
            return "unknown";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length() && sb.length() < maxLen; i++) {
            char c = s.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == '.') {
                sb.append(c);
            } else {
                sb.append('_');
            }
        }
        return sb.length() == 0 ? "unknown" : sb.toString();
    }

    private static String jsonEscape(String s) {
        if (s == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder(s.length() + 8);
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20 || c == 0x2028 || c == 0x2029) {
                        sb.append(String.format(Locale.US, "\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        sb.append('"');
        return sb.toString();
    }

    private static String utc(long ms) {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        return f.format(new Date(ms));
    }

    private static String stamp(long ms) {
        SimpleDateFormat f = new SimpleDateFormat("yyyyMMdd-HHmmssSSS", Locale.US);
        f.setTimeZone(TimeZone.getDefault());
        return f.format(new Date(ms));
    }

    private static void writeAtomic(File dst, String content) throws Exception {
        File tmp = new File(dst.getParentFile(), dst.getName() + ".part");
        FileOutputStream fos = new FileOutputStream(tmp);
        try {
            fos.write(content.getBytes("UTF-8"));
            fos.flush();
            try { fos.getFD().sync(); } catch (Throwable ignored) {}
        } finally {
            fos.close();
        }
        if (dst.exists()) {
            dst.delete();
        }
        if (!tmp.renameTo(dst)) {
            throw new Exception("rename failed: " + tmp + " -> " + dst);
        }
    }

    private static Map<String, String> readTask(Object task) {
        Map<String, String> m = new LinkedHashMap<String, String>();
        String[] getters = new String[] {
            "getDownloadId", "getDeviceId", "getChannelId", "getChannelName",
            "getDeviceType", "getProductId", "getSaveFilePath", "getSaveFileName",
            "getSaveFileThumbPath", "getRecordStartTime", "getRecordEndTime",
            "getRecordStreamType", "getRecordFileName", "getRecordTotalTime",
            "getRecordEventType", "getRecordCloudUrl", "getFileTotalSize",
            "getFileFinishSize", "getDownloadMethod", "getDownloadState",
            "getTaskSourceType", "getTaskComeFrom", "getDevPlayInfosJson"
        };
        for (int i = 0; i < getters.length; i++) {
            String name = getters[i];
            String value = null;
            if (task != null) {
                try {
                    Method method = task.getClass().getMethod(name);
                    Object v = method.invoke(task);
                    value = (v == null) ? null : String.valueOf(v);
                } catch (Throwable ignored) {
                }
            }
            m.put(name, value);
        }
        return m;
    }

    private static void addRoot(List<File> roots, Set<String> seen, File f) {
        if (f == null) {
            return;
        }
        try {
            File canonical = f.getCanonicalFile();
            if (!canonical.exists() || !canonical.isDirectory()) {
                return;
            }
            String key = canonical.getAbsolutePath();
            if (seen.add(key)) {
                roots.add(canonical);
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean isInside(File candidate, String dirPath) {
        String p;
        try {
            p = candidate.getCanonicalPath();
        } catch (Throwable t) {
            p = candidate.getAbsolutePath();
        }
        return p.equals(dirPath) || p.startsWith(dirPath + File.separator);
    }

    private static List<File> collectDav(List<File> roots, File skipDir, File saveParent,
            boolean includeAllInSaveParent, long cutoff, long[] stats, List<String> rootRows) {
        List<File> found = new ArrayList<File>();
        Set<String> seenFiles = new HashSet<String>();
        String skipPath = null;
        String saveParentPath = null;
        try { skipPath = skipDir.getCanonicalPath(); } catch (Throwable ignored) {}
        try { if (saveParent != null) saveParentPath = saveParent.getCanonicalPath(); } catch (Throwable ignored) {}

        for (int r = 0; r < roots.size(); r++) {
            File root = roots.get(r);
            String rootPath;
            try { rootPath = root.getCanonicalPath(); } catch (Throwable t) { rootPath = root.getAbsolutePath(); }
            int before = found.size();
            String rootError = null;
            try {
                ArrayDeque<Object[]> stack = new ArrayDeque<Object[]>();
                stack.push(new Object[] { root, Integer.valueOf(0) });
                while (!stack.isEmpty() && stats[0] < MAX_VISITED && found.size() < MAX_DAV_FILES) {
                    Object[] item = stack.pop();
                    File dir = (File) item[0];
                    int depth = ((Integer) item[1]).intValue();
                    if (skipPath != null && isInside(dir, skipPath)) {
                        continue;
                    }
                    File[] children = dir.listFiles();
                    if (children == null) {
                        continue;
                    }
                    for (int i = 0; i < children.length; i++) {
                        if (stats[0] >= MAX_VISITED || found.size() >= MAX_DAV_FILES) {
                            break;
                        }
                        stats[0]++;
                        File child = children[i];
                        if (child.isDirectory()) {
                            if (depth < MAX_DEPTH && !child.getName().equals(EVIDENCE_DIR)
                                    && (skipPath == null || !isInside(child, skipPath))) {
                                stack.push(new Object[] { child, Integer.valueOf(depth + 1) });
                            }
                            continue;
                        }
                        if (!child.isFile()) {
                            continue;
                        }
                        String lower = child.getName().toLowerCase(Locale.US);
                        if (!lower.contains(".dav")) {
                            continue;
                        }
                        if (child.length() <= 0 || child.length() > MAX_SINGLE_BYTES) {
                            continue;
                        }
                        boolean inSaveParent = false;
                        if (saveParentPath != null) {
                            try {
                                File parent = child.getParentFile();
                                if (parent != null && parent.getCanonicalPath().equals(saveParentPath)) {
                                    inSaveParent = true;
                                }
                            } catch (Throwable ignored) {
                            }
                        }
                        boolean recent = child.lastModified() >= cutoff;
                        if (!recent && !(includeAllInSaveParent && inSaveParent)) {
                            continue;
                        }
                        String key;
                        try { key = child.getCanonicalPath(); } catch (Throwable t) { key = child.getAbsolutePath(); }
                        if (seenFiles.add(key)) {
                            found.add(child);
                        }
                        stats[1]++;
                    }
                }
            } catch (Throwable t) {
                rootError = String.valueOf(t);
            }
            StringBuilder row = new StringBuilder();
            row.append("{\"root\":").append(jsonEscape(rootPath));
            row.append(",\"found\":").append(found.size() - before);
            row.append(",\"error\":").append(jsonEscape(rootError));
            row.append("}");
            rootRows.add(row.toString());
        }
        // insertion sort by mtime, then path (small bounded list)
        for (int i = 1; i < found.size(); i++) {
            File key = found.get(i);
            long km = key.lastModified();
            String kp = key.getAbsolutePath();
            int j = i - 1;
            while (j >= 0) {
                File cur = found.get(j);
                long cm = cur.lastModified();
                if (cm < km || (cm == km && cur.getAbsolutePath().compareTo(kp) <= 0)) {
                    break;
                }
                found.set(j + 1, cur);
                j--;
            }
            found.set(j + 1, key);
        }
        return found;
    }

    private static String hex(byte[] data) {
        char[] digits = "0123456789abcdef".toCharArray();
        char[] out = new char[data.length * 2];
        for (int i = 0; i < data.length; i++) {
            int v = data[i] & 0xff;
            out[i * 2] = digits[v >>> 4];
            out[i * 2 + 1] = digits[v & 0x0f];
        }
        return new String(out);
    }

    private static String[] copyWithHash(File src, File dst) {
        // returns {sha256, bytes, error}
        InputStream in = null;
        FileOutputStream out = null;
        File tmp = null;
        try {
            ensureDir(dst.getParentFile());
            tmp = new File(dst.getParentFile(), dst.getName() + ".part");
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            in = new FileInputStream(src);
            out = new FileOutputStream(tmp);
            byte[] buf = new byte[1024 * 1024];
            long total = 0;
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
                md.update(buf, 0, n);
                total += n;
            }
            out.flush();
            try { out.getFD().sync(); } catch (Throwable ignored) {}
            out.close();
            out = null;
            in.close();
            in = null;
            long expected = src.length();
            if (total != expected || tmp.length() != expected) {
                tmp.delete();
                return new String[] { "", Long.toString(total), "size mismatch expected=" + expected };
            }
            if (!tmp.renameTo(dst)) {
                tmp.delete();
                return new String[] { "", Long.toString(total), "rename failed" };
            }
            return new String[] { hex(md.digest()), Long.toString(total), null };
        } catch (Throwable t) {
            try { if (out != null) out.close(); } catch (Throwable ignored) {}
            try { if (in != null) in.close(); } catch (Throwable ignored) {}
            if (tmp != null) tmp.delete();
            return new String[] { "", "0", String.valueOf(t) };
        }
    }

    public static String capture(Context ctx, Object task) {
        try {
            if (ctx == null) {
                return "error: null context";
            }
            long now = System.currentTimeMillis();
            Map<String, String> meta = readTask(task);
            File extRoot = ctx.getExternalFilesDir(null);
            if (extRoot == null) {
                extRoot = new File(ctx.getFilesDir(), "external-files");
            }
            File root = new File(extRoot, EVIDENCE_DIR);
            ensureDir(root);

            String taskId = meta.get("getDownloadId");
            if (taskId == null || taskId.length() == 0) {
                taskId = "t" + meta.get("getRecordStartTime");
            }
            String baseName = "cap-" + stamp(now) + "-" + sanitize(taskId, 48);
            File out = new File(root, baseName);
            for (int suffix = 2; out.exists() && suffix < 100; suffix++) {
                out = new File(root, baseName + "-" + suffix);
            }
            ensureDir(out);

            List<File> roots = new ArrayList<File>();
            Set<String> seenRoots = new HashSet<String>();
            String savePath = meta.get("getSaveFilePath");
            File saveFile = (savePath != null && savePath.length() > 0) ? new File(savePath) : null;
            File saveParent = (saveFile != null) ? saveFile.getParentFile() : null;
            addRoot(roots, seenRoots, saveParent);
            addRoot(roots, seenRoots, ctx.getExternalFilesDir(null));
            addRoot(roots, seenRoots, ctx.getExternalFilesDir("file"));
            addRoot(roots, seenRoots, ctx.getExternalCacheDir());
            addRoot(roots, seenRoots, ctx.getFilesDir());
            addRoot(roots, seenRoots, ctx.getCacheDir());

            long[] stats = new long[] { 0, 0 };
            List<String> rootRows = new ArrayList<String>();
            long cutoff = now - RECENT_WINDOW_MS;
            List<File> davs = collectDav(roots, root, saveParent, true, cutoff, stats, rootRows);

            File filesDir = new File(out, "files");
            long copiedBytes = 0;
            int copiedCount = 0;
            List<String> entryRows = new ArrayList<String>();
            for (int i = 0; i < davs.size(); i++) {
                File src = davs.get(i);
                String storedName = String.format(Locale.US, "%02d_%s", i + 1, sanitize(src.getName(), 120));
                File dst = new File(filesDir, storedName);
                String sha = "";
                String bytes = "0";
                String error = null;
                if (copiedBytes + src.length() > MAX_TOTAL_BYTES) {
                    error = "total size cap exceeded";
                } else {
                    String[] res = copyWithHash(src, dst);
                    sha = res[0];
                    bytes = res[1];
                    error = res[2];
                    if (error == null) {
                        copiedBytes += dst.length();
                        copiedCount++;
                    }
                }
                String srcPath;
                try { srcPath = src.getCanonicalPath(); } catch (Throwable t) { srcPath = src.getAbsolutePath(); }
                StringBuilder e = new StringBuilder();
                e.append("{");
                e.append("\"source_path\":").append(jsonEscape(srcPath));
                e.append(",\"stored_path\":").append(jsonEscape(error == null ? dst.getAbsolutePath() : null));
                e.append(",\"stored_name\":").append(jsonEscape(storedName));
                e.append(",\"source_size\":").append(src.length());
                e.append(",\"copied_size\":").append(bytes);
                e.append(",\"source_mtime_ms\":").append(src.lastModified());
                e.append(",\"sha256\":").append(jsonEscape(sha.length() == 0 ? null : sha));
                e.append(",\"copy_ok\":").append(error == null ? "true" : "false");
                e.append(",\"error\":").append(jsonEscape(error));
                e.append("}");
                entryRows.add(e.toString());
                Log.i(TAG, "dav " + (error == null ? "saved" : "failed") + " " + src.getName() + " bytes=" + bytes + (error == null ? "" : " err=" + error));
            }

            StringBuilder manifest = new StringBuilder(8192);
            manifest.append("{\n");
            manifest.append("  \"schema\": \"imou-evidence/1\",\n");
            manifest.append("  \"captured_at_utc\": ").append(jsonEscape(utc(now))).append(",\n");
            manifest.append("  \"captured_at_ms\": ").append(now).append(",\n");
            manifest.append("  \"evidence_dir\": ").append(jsonEscape(out.getAbsolutePath())).append(",\n");
            manifest.append("  \"app_external_files_dir\": ").append(jsonEscape(extRoot.getAbsolutePath())).append(",\n");
            manifest.append("  \"task\": {");
            int mi = 0;
            for (Map.Entry<String, String> ent : meta.entrySet()) {
                if (mi++ > 0) manifest.append(",");
                manifest.append("\n    ").append(jsonEscape(ent.getKey())).append(": ").append(jsonEscape(ent.getValue()));
            }
            manifest.append("\n  },\n");
            manifest.append("  \"save_file\": {");
            if (saveFile != null) {
                manifest.append("\"path\":").append(jsonEscape(saveFile.getAbsolutePath()));
                manifest.append(",\"exists\":").append(saveFile.exists() ? "true" : "false");
                manifest.append(",\"size\":").append(saveFile.exists() ? saveFile.length() : 0);
            } else {
                manifest.append("\"path\":null,\"exists\":false,\"size\":0");
            }
            manifest.append("},\n");
            manifest.append("  \"search\": {\"visited_entries\":").append(stats[0]).append(",\"dav_matched\":").append(stats[1]).append(",\"roots\":[");
            for (int i = 0; i < rootRows.size(); i++) {
                if (i > 0) manifest.append(",");
                manifest.append("\n    ").append(rootRows.get(i));
            }
            manifest.append("\n  ]},\n");
            manifest.append("  \"dav_count\": ").append(davs.size()).append(",\n");
            manifest.append("  \"dav_copied\": ").append(copiedCount).append(",\n");
            manifest.append("  \"dav_copied_bytes\": ").append(copiedBytes).append(",\n");
            manifest.append("  \"dav_files\": [");
            for (int i = 0; i < entryRows.size(); i++) {
                if (i > 0) manifest.append(",");
                manifest.append("\n    ").append(entryRows.get(i));
            }
            manifest.append("\n  ],\n");
            manifest.append("  \"note\": \"Raw .dav parts copied synchronously before LCMediaMp4CombineManager.combineMp4Files consumes the download.\"\n");
            manifest.append("}\n");

            File manifestFile = new File(out, "manifest.json");
            writeAtomic(manifestFile, manifest.toString());

            String summary = "capture=" + out.getAbsolutePath() + " dav_count=" + davs.size()
                    + " dav_copied=" + copiedCount + " bytes=" + copiedBytes;
            try {
                writeAtomic(new File(root, "latest.txt"), out.getAbsolutePath() + "\n");
                FileWriter fw = new FileWriter(new File(root, "index.txt"), true);
                try {
                    fw.write(utc(now) + "\t" + out.getName() + "\t" + davs.size() + "\t" + copiedCount + "\t" + copiedBytes + "\n");
                } finally {
                    fw.close();
                }
            } catch (Throwable ignored) {
            }
            Log.i(TAG, summary);
            return summary;
        } catch (Throwable t) {
            Log.e(TAG, "capture failed", t);
            return "error: " + t;
        }
    }

    public static String captureLocal(Context ctx) {
        return capture(ctx, null);
    }

    public static String probe(Context ctx) {
        StringBuilder sb = new StringBuilder(4096);
        try {
            long now = System.currentTimeMillis();
            File root = evidenceRoot(ctx);
            File extRoot = ctx.getExternalFilesDir(null);
            List<File> roots = new ArrayList<File>();
            Set<String> seen = new HashSet<String>();
            addRoot(roots, seen, extRoot);
            addRoot(roots, seen, ctx.getExternalFilesDir("file"));
            addRoot(roots, seen, ctx.getExternalCacheDir());
            addRoot(roots, seen, ctx.getFilesDir());
            addRoot(roots, seen, ctx.getCacheDir());
            long[] stats = new long[] { 0, 0 };
            List<String> rootRows = new ArrayList<String>();
            long cutoff = now - 72L * 60L * 60L * 1000L;
            List<File> davs = collectDav(roots, root, null, false, cutoff, stats, rootRows);

            List<String> captureDirs = new ArrayList<String>();
            File[] listed = root.listFiles();
            if (listed != null) {
                List<File> dirs = new ArrayList<File>();
                for (int i = 0; i < listed.length; i++) {
                    if (listed[i].isDirectory() && listed[i].getName().startsWith("cap-")) {
                        dirs.add(listed[i]);
                    }
                }
                for (int i = 1; i < dirs.size(); i++) {
                    File key = dirs.get(i);
                    String kn = key.getName();
                    int j = i - 1;
                    while (j >= 0 && dirs.get(j).getName().compareTo(kn) < 0) {
                        dirs.set(j + 1, dirs.get(j));
                        j--;
                    }
                    dirs.set(j + 1, key);
                }
                for (int i = 0; i < dirs.size() && i < 20; i++) {
                    captureDirs.add(dirs.get(i).getAbsolutePath());
                }
            }

            boolean inetClass = false;
            String inetClassError = null;
            List<String> inetMethods = new ArrayList<String>();
            try {
                Class<?> cls = Class.forName("com.LCNET.NetSDK.INetSDK");
                inetClass = true;
                Method[] methods = cls.getDeclaredMethods();
                for (int i = 0; i < methods.length; i++) {
                    String name = methods[i].getName();
                    if (!Modifier.isNative(methods[i].getModifiers())) {
                        continue;
                    }
                    if (name.indexOf("File") >= 0 || name.indexOf("Record") >= 0) {
                        inetMethods.add(name);
                    }
                }
                Collections.sort(inetMethods);
            } catch (Throwable t) {
                inetClassError = String.valueOf(t);
            }

            sb.append("{\n");
            sb.append("  \"schema\": \"imou-probe/1\",\n");
            sb.append("  \"probed_at_utc\": ").append(jsonEscape(utc(now))).append(",\n");
            sb.append("  \"evidence_root\": ").append(jsonEscape(root.getAbsolutePath())).append(",\n");
            sb.append("  \"evidence_root_exists\": ").append(root.exists() ? "true" : "false").append(",\n");
            sb.append("  \"capture_dirs_latest_first\": [");
            for (int i = 0; i < captureDirs.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append("\n    ").append(jsonEscape(captureDirs.get(i)));
            }
            sb.append("\n  ],\n");
            sb.append("  \"recent_dav_count\": ").append(davs.size()).append(",\n");
            sb.append("  \"recent_dav_files\": [");
            int limit = Math.min(davs.size(), 64);
            for (int i = 0; i < limit; i++) {
                File f = davs.get(i);
                if (i > 0) sb.append(",");
                String path;
                try { path = f.getCanonicalPath(); } catch (Throwable t) { path = f.getAbsolutePath(); }
                sb.append("\n    {\"path\":").append(jsonEscape(path));
                sb.append(",\"size\":").append(f.length());
                sb.append(",\"mtime_ms\":").append(f.lastModified()).append("}");
            }
            sb.append("\n  ],\n");
            sb.append("  \"local_scan\": {\"visited_entries\":").append(stats[0]).append(",\"dav_matched\":").append(stats[1]).append(",\"roots\":[");
            for (int i = 0; i < rootRows.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append("\n    ").append(rootRows.get(i));
            }
            sb.append("\n  ]},\n");
            sb.append("  \"netsdk_class_present\": ").append(inetClass ? "true" : "false").append(",\n");
            sb.append("  \"netsdk_class_error\": ").append(jsonEscape(inetClassError)).append(",\n");
            sb.append("  \"netsdk_file_native_methods\": [");
            for (int i = 0; i < inetMethods.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(jsonEscape(inetMethods.get(i)));
            }
            sb.append("],\n");
            sb.append("  \"remote_netsdk_invoked\": false,\n");
            sb.append("  \"note\": \"Read-only local inventory; INetSDK file natives listed but not invoked because cloud/P2P session state is owned by the app.\"\n");
            sb.append("}\n");

            ensureDir(root);
            File probeFile = new File(root, "probe.json");
            writeAtomic(probeFile, sb.toString());
            Log.i(TAG, "probe ver=" + probeFile.getAbsolutePath() + " recent_dav=" + davs.size());
            return "probe=" + probeFile.getAbsolutePath() + " recent_dav=" + davs.size();
        } catch (Throwable t) {
            Log.e(TAG, "probe failed", t);
            return "error: " + t;
        }
    }
}
