package dev.jason.gboardpatches.extension.backuprestore.flagstore;

import android.content.Context;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import javax.xml.XMLConstants;
import javax.xml.parsers.*;
import org.xml.sax.SAXException;

/** Version-neutral target-context module for inspecting, staging, and atomically replacing Gboard flag-store files. */
public final class GboardFlagStoreManager {
    private static final String PENDING_MARKER = "pending", LAST_RESULT_FILE = "last_result.txt";
    private static final long MAX_IMPORT_BYTES = 512L * 1024L;

    public static final class Inspection {
        private final GboardFlagStorageStatus status; private final List<String> stagedFiles; private final String lastApplyResult;
        Inspection(GboardFlagStorageStatus s, List<String> st, String res) { status = s; stagedFiles = Collections.unmodifiableList(new ArrayList<>(st)); lastApplyResult = res; }
        public GboardFlagStorageStatus getStatus() { return status; } public List<String> getStagedFiles() { return stagedFiles; } public String getLastApplyResult() { return lastApplyResult; }
    }

    private GboardFlagStoreManager() { }

    public static Inspection inspect(Context context) {
        Context app = GboardFlagStoreFiles.applicationContext(context);
        File p = GboardFlagStoreFiles.targetFile(app, GboardFlagStoreFiles.PROTO_FILE), o = GboardFlagStoreFiles.targetFile(app, GboardFlagStoreFiles.LEGACY_OVERRIDE_FILE), v = GboardFlagStoreFiles.targetFile(app, GboardFlagStoreFiles.LEGACY_VALUE_FILE);
        GboardFlagStorageStatus status = GboardFlagStorageStatus.fromPresence(p.isFile(), o.isFile(), v.isFile(), p.lastModified(), o.lastModified(), v.lastModified());
        File staging = GboardFlagStoreFiles.stagingDirectory(app);
        return new Inspection(status, stagedFiles(staging), readLastResult(staging));
    }

    public static byte[] export(Context context, String name) throws Exception {
        File source = GboardFlagStoreFiles.targetFile(context, GboardFlagStoreFiles.requireCanonicalName(name));
        if (!source.isFile()) throw new IllegalArgumentException("Requested flag-store file does not exist");
        return readBytes(source);
    }

    public static byte[] read(Context context, String name) throws Exception {
        File source = GboardFlagStoreFiles.targetFile(context, GboardFlagStoreFiles.requireCanonicalName(name));
        return source.isFile() ? readBytes(source) : new byte[0];
    }

    public static Inspection stage(Context context, String name, byte[] data) throws Exception {
        Context app = GboardFlagStoreFiles.applicationContext(context);
        String canonical = GboardFlagStoreFiles.requireCanonicalName(name);
        validatePayload(canonical, data);
        File staging = GboardFlagStoreFiles.stagingDirectory(app);
        if (!staging.isDirectory() && !staging.mkdirs()) throw new IllegalStateException("Unable to create flag-store staging directory");
        clearPendingFiles(staging);
        writeAtomically(new File(staging, canonical), data);
        writeAtomically(new File(staging, PENDING_MARKER), PENDING_MARKER.getBytes(StandardCharsets.UTF_8));
        return inspect(app);
    }

    public static void applyPendingAtColdStart(Context context) {
        Context app = GboardFlagStoreFiles.applicationContext(context);
        File staging = GboardFlagStoreFiles.stagingDirectory(app);
        if (!new File(staging, PENDING_MARKER).isFile()) return;
        List<String> staged = stagedFiles(staging);
        if (staged.isEmpty()) { deleteQuietly(new File(staging, PENDING_MARKER)); writeLastResult(staging, "failed: pending marker has no staged files"); return; }
        List<String> touched = new ArrayList<>();
        try {
            for (String name : staged) {
                File target = GboardFlagStoreFiles.targetFile(app, name), rollback = new File(staging, name + ".rollback"), absent = new File(staging, name + ".absent");
                deleteIfExists(rollback); deleteIfExists(absent);
                if (target.isFile()) copyAndSync(target, rollback); else writeBytes(absent, new byte[0]);
                touched.add(name);
                atomicReplace(new File(staging, name), target);
                verifySameBytes(new File(staging, name), target);
            }
            clearPendingFiles(staging);
            writeLastResult(staging, "success: " + String.join(", ", staged));
        } catch (Throwable failure) {
            StringBuilder rbFailures = new StringBuilder();
            for (String name : touched) {
                try {
                    File target = GboardFlagStoreFiles.targetFile(app, name), rollback = new File(staging, name + ".rollback"), absent = new File(staging, name + ".absent");
                    if (rollback.isFile()) atomicReplace(rollback, target); else if (absent.isFile()) deleteIfExists(target);
                    deleteIfExists(rollback); deleteIfExists(absent);
                } catch (Throwable rf) {
                    if (rbFailures.length() > 0) rbFailures.append("; ");
                    rbFailures.append(name).append(": ").append(rf.getClass().getSimpleName()).append(": ").append(rf.getMessage());
                }
            }
            for (String name : staged) deleteQuietly(new File(staging, name));
            deleteQuietly(new File(staging, PENDING_MARKER));
            String res = "failed: " + failure.getClass().getSimpleName() + ": " + failure.getMessage();
            if (rbFailures.length() > 0) res += "; rollback failed: " + rbFailures;
            writeLastResult(staging, res);
        }
    }

    static void validatePayload(String name, byte[] data) throws Exception {
        GboardFlagStoreFiles.requireCanonicalName(name);
        if (data == null || data.length == 0 || data.length > MAX_IMPORT_BYTES) throw new IllegalArgumentException("Flag-store file size is invalid");
        if (GboardFlagStoreFiles.isProto(name)) { validateProto(data); return; }
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false); factory.setExpandEntityReferences(false);
        trySetFeature(factory, XMLConstants.FEATURE_SECURE_PROCESSING, true);
        trySetFeature(factory, "http://apache.org/xml/features/disallow-doctype-decl", true);
        trySetFeature(factory, "http://xml.org/sax/features/external-general-entities", false);
        trySetFeature(factory, "http://xml.org/sax/features/external-parameter-entities", false);
        trySetFeature(factory, "http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        try { factory.setXIncludeAware(false); } catch (UnsupportedOperationException | IllegalArgumentException ignored) { }
        DocumentBuilder builder = factory.newDocumentBuilder();
        builder.setEntityResolver((p, s) -> { throw new SAXException("External XML entities are not allowed"); });
        if (!"map".equals(builder.parse(new ByteArrayInputStream(data)).getDocumentElement().getTagName())) {
            throw new IllegalArgumentException("SharedPreferences XML root must be <map>");
        }
    }

    private static void trySetFeature(DocumentBuilderFactory f, String name, boolean enabled) {
        try { f.setFeature(name, enabled); } catch (ParserConfigurationException | UnsupportedOperationException ignored) { }
    }

    private static void validateProto(byte[] data) {
        int offset = 0; boolean mapEntrySeen = false;
        while (offset < data.length) {
            long[] tag = readVarint(data, offset); offset = (int) tag[1];
            int field = (int) (tag[0] >>> 3), wire = (int) (tag[0] & 7L);
            if (field <= 0) throw new IllegalArgumentException("PB contains an invalid field number");
            if (field == 1 && wire == 2) mapEntrySeen = true;
            offset = switch (wire) {
                case 0 -> (int) readVarint(data, offset)[1];
                case 1 -> checkedAdvance(data, offset, 8);
                case 2 -> { long[] sz = readVarint(data, offset); if (sz[0] > Integer.MAX_VALUE) throw new IllegalArgumentException("PB length is too large"); yield checkedAdvance(data, (int) sz[1], (int) sz[0]); }
                case 5 -> checkedAdvance(data, offset, 4);
                default -> throw new IllegalArgumentException("Unsupported PB wire type: " + wire);
            };
        }
        if (!mapEntrySeen) throw new IllegalArgumentException("PB does not contain a Gboard flag map entry");
    }

    private static int checkedAdvance(byte[] data, int offset, int count) {
        long end = (long) offset + count; if (count < 0 || end > data.length) throw new IllegalArgumentException("PB is truncated"); return (int) end;
    }

    private static long[] readVarint(byte[] data, int offset) {
        long val = 0;
        for (int shift = 0; shift < 64; shift += 7) {
            if (offset >= data.length) throw new IllegalArgumentException("PB varint is truncated");
            int next = data[offset++] & 0xff; val |= (long) (next & 0x7f) << shift;
            if ((next & 0x80) == 0) return new long[] { val, offset };
        }
        throw new IllegalArgumentException("PB varint is malformed");
    }

    private static List<String> stagedFiles(File staging) {
        if (!staging.isDirectory()) return Collections.emptyList();
        List<String> names = new ArrayList<>();
        for (String name : GboardFlagStoreFiles.canonicalNames()) if (new File(staging, name).isFile()) names.add(name);
        return names;
    }

    private static void clearPendingFiles(File staging) throws Exception {
        for (String name : GboardFlagStoreFiles.canonicalNames()) {
            deleteIfExists(new File(staging, name)); deleteIfExists(new File(staging, name + ".rollback")); deleteIfExists(new File(staging, name + ".absent"));
        }
        deleteIfExists(new File(staging, PENDING_MARKER));
    }

    private static void writeAtomically(File target, byte[] data) throws Exception {
        File parent = target.getParentFile();
        if (!parent.isDirectory() && !parent.mkdirs()) throw new IllegalStateException("Unable to create parent directory");
        File tmp = new File(parent, target.getName() + ".tmp");
        writeBytes(tmp, data);
        Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    private static void atomicReplace(File source, File target) throws Exception {
        File parent = target.getParentFile();
        if (!parent.isDirectory() && !parent.mkdirs()) throw new IllegalStateException("Unable to create flag-store directory");
        File tmp = new File(parent, target.getName() + ".gboard-patches.tmp");
        copyAndSync(source, tmp);
        Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    private static void copyAndSync(File src, File dst) throws Exception {
        try (FileInputStream in = new FileInputStream(src); FileOutputStream out = new FileOutputStream(dst)) {
            byte[] buf = new byte[8192]; int n; while ((n = in.read(buf)) != -1) out.write(buf, 0, n); out.getFD().sync();
        }
    }

    private static void writeBytes(File target, byte[] data) throws Exception {
        try (FileOutputStream out = new FileOutputStream(target)) { out.write(data); out.getFD().sync(); }
    }

    private static byte[] readBytes(File file) throws Exception {
        try (FileInputStream in = new FileInputStream(file); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192]; int n; while ((n = in.read(buf)) != -1) out.write(buf, 0, n); return out.toByteArray();
        }
    }

    private static void verifySameBytes(File expected, File actual) throws Exception {
        MessageDigest d = MessageDigest.getInstance("SHA-256");
        byte[] a = d.digest(readBytes(expected)); d.reset(); byte[] b = d.digest(readBytes(actual));
        if (!MessageDigest.isEqual(a, b)) throw new IllegalStateException("Flag-store read-back digest mismatch");
    }

    private static String readLastResult(File staging) {
        File res = new File(staging, LAST_RESULT_FILE);
        if (!res.isFile()) return "";
        try { return new String(readBytes(res), StandardCharsets.UTF_8); } catch (Throwable ignored) { return ""; }
    }

    private static void writeLastResult(File staging, String value) {
        try { if (staging.isDirectory() || staging.mkdirs()) writeAtomically(new File(staging, LAST_RESULT_FILE), value.getBytes(StandardCharsets.UTF_8)); }
        catch (Throwable ignored) { }
    }

    private static void deleteIfExists(File file) throws Exception { Files.deleteIfExists(file.toPath()); }
    private static void deleteQuietly(File file) { try { deleteIfExists(file); } catch (Throwable ignored) { } }
}
