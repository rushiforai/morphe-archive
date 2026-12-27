package app.morphe.extension.chmate;

import android.content.Context;
import java.io.*;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import org.jsoup.Jsoup;

/** Short lived, bounded cache for valid continuation pages from a Bakusai thread. */
final class BakusaiThreadPageCache {
    static final long MAX_AGE_MS = 5 * 60_000L;
    private static final int MAX_PAGE_BYTES = 2 * 1024 * 1024;
    private static final long MAX_CACHE_BYTES = 24L * 1024 * 1024;
    private static final int MAX_FILES = 128;
    private final File directory;

    BakusaiThreadPageCache(Context context) {
        directory = new File(context.getCacheDir(), "bakusai-thread-pages");
    }

    String read(String url, SiteBoardProtocol.Board board, String id) {
        if (!allowed(url)) return null;
        File file = file(url);
        if (!file.isFile()) return null;
        try (DataInputStream input = new DataInputStream(new BufferedInputStream(new FileInputStream(file)))) {
            long savedAt = input.readLong();
            int length = input.readInt();
            long age = System.currentTimeMillis() - savedAt;
            if (savedAt <= 0 || age < -60_000L || age > MAX_AGE_MS || length <= 0
                    || length > MAX_PAGE_BYTES || file.length() != 12L + length) {
                file.delete();
                return null;
            }
            byte[] bytes = new byte[length];
            input.readFully(bytes);
            String html = new String(bytes, StandardCharsets.UTF_8);
            if (!valid(html, board, id)) {
                file.delete();
                return null;
            }
            return html;
        } catch (IOException | RuntimeException invalid) {
            file.delete();
            return null;
        }
    }

    void write(String url, String html, SiteBoardProtocol.Board board, String id) {
        if (!allowed(url) || html == null || !valid(html, board, id)) return;
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        if (bytes.length == 0 || bytes.length > MAX_PAGE_BYTES || !directory.isDirectory() && !directory.mkdirs()) return;
        File target = file(url);
        File temporary = new File(directory, target.getName() + "." + UUID.randomUUID() + ".tmp");
        try (DataOutputStream output = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(temporary)))) {
            output.writeLong(System.currentTimeMillis());
            output.writeInt(bytes.length);
            output.write(bytes);
        } catch (IOException unavailable) {
            temporary.delete();
            return;
        }
        if (!temporary.renameTo(target)) {
            temporary.delete();
            return;
        }
        trim();
    }

    private static boolean valid(String html, SiteBoardProtocol.Board board, String id) {
        try {
            org.jsoup.nodes.Document document = Jsoup.parse(html);
            return BakusaiAccessError.code(document) == null
                    && SiteBoardProtocol.bakusaiSlice(board, id, document, false) != null;
        } catch (IOException | RuntimeException invalid) {
            return false;
        }
    }

    private static boolean allowed(String url) {
        try {
            URI address = URI.create(url);
            return "https".equalsIgnoreCase(address.getScheme())
                    && "bakusai.com".equalsIgnoreCase(address.getHost())
                    && address.getPath() != null && address.getPath().startsWith("/thr_res/");
        } catch (IllegalArgumentException invalid) {
            return false;
        }
    }

    private File file(String url) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(url.getBytes(StandardCharsets.UTF_8));
            StringBuilder name = new StringBuilder(64);
            for (byte value : digest) name.append(String.format(Locale.ROOT, "%02x", value & 255));
            return new File(directory, name + ".page");
        } catch (Exception impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    private void trim() {
        File[] files = directory.listFiles((dir, name) -> name.endsWith(".page"));
        if (files == null) return;
        Arrays.sort(files, Comparator.comparingLong(File::lastModified));
        long total = 0;
        for (File entry : files) total += entry.length();
        int remaining = files.length;
        for (File entry : files) {
            if (remaining <= MAX_FILES && total <= MAX_CACHE_BYTES) break;
            total -= entry.length();
            remaining--;
            entry.delete();
        }
        long now = System.currentTimeMillis();
        for (File entry : files) if (entry.isFile() && now - entry.lastModified() > MAX_AGE_MS) entry.delete();
    }
}
