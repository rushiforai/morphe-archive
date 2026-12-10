// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketStoreIo.java
// Java / Android API 26+ / Shared bounded UTF-8 file reader and atomic fsync+rename store writer

package io.github.ryuuseiakira.locket.extension;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Shared atomic JSON/text store file I/O helpers: bounded UTF-8 reads and temp-file + {@code fsync}
 * + atomic rename writes shared across extension persistence stores.
 */
final class LocketStoreIo {

    private LocketStoreIo() {
    }

    static boolean writeAtomicUtf8(File target, String tmpName, String content, String logTag) {
        if (target == null || content == null) {
            return false;
        }
        return writeAtomicBytes(target, tmpName, content.getBytes(StandardCharsets.UTF_8), logTag);
    }

    static boolean writeAtomicBytes(File target, String tmpName, byte[] data, String logTag) {
        if (target == null || data == null) {
            return false;
        }
        File parent = target.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs() && !parent.isDirectory()) {
            return false;
        }
        File tmp = new File(parent, tmpName != null ? tmpName : (target.getName() + ".tmp"));
        try (FileOutputStream fos = new FileOutputStream(tmp, false)) {
            fos.write(data);
            fos.flush();
            fos.getFD().sync();
        } catch (IOException ex) {
            logWarn(logTag, "Failed writing temp file " + tmp.getName() + ": " + ex.getMessage());
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
            return false;
        }
        if (atomicRename(tmp, target)) {
            return true;
        }
        // Fallback direct write if rename across directory entry fails, then clean up tmp.
        try (FileOutputStream fos = new FileOutputStream(target, false)) {
            fos.write(data);
            fos.flush();
            fos.getFD().sync();
            return true;
        } catch (IOException ex) {
            logWarn(logTag, "Failed replacing store file " + target.getName() + ": " + ex.getMessage());
            return false;
        } finally {
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
        }
    }

    static String readUtf8Bounded(File file, long maxBytes, String logTag) {
        if (file == null || !file.isFile()) {
            return null;
        }
        if (file.length() > maxBytes) {
            logWarn(logTag, file.getName() + " exceeded " + maxBytes + " byte safety cap");
            return null;
        }
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            long total = 0L;
            int n;
            while ((n = fis.read(buf)) >= 0) {
                total += n;
                if (total > maxBytes) {
                    logWarn(logTag, file.getName() + " stream exceeded " + maxBytes + " byte safety cap");
                    return null;
                }
                if (n > 0) {
                    baos.write(buf, 0, n);
                }
            }
            return new String(baos.toByteArray(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            logWarn(logTag, "Failed reading " + file.getName() + ": " + ex.getMessage());
            return null;
        }
    }

    static boolean atomicRename(File src, File dst) {
        if (src == null || dst == null) {
            return false;
        }
        if (src.renameTo(dst)) {
            return true;
        }
        if (dst.exists() && !dst.delete()) {
            return false;
        }
        return src.renameTo(dst);
    }

    static void deleteFileQuietly(File file, String logTag) {
        if (file != null && file.exists() && !file.delete()) {
            logWarn(logTag, "Failed deleting file: " + file.getName());
        }
    }

    private static void logWarn(String tag, String msg) {
        if (tag == null || tag.isEmpty()) {
            return;
        }
        try {
            LocketPatchesLogger.warn(tag, msg);
        } catch (RuntimeException ignored) {
        }
    }
}
