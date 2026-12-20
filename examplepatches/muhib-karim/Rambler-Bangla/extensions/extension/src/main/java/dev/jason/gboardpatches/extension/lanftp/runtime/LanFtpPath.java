package dev.jason.gboardpatches.extension.lanftp.runtime;

import java.text.Normalizer;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.Locale;

public final class LanFtpPath {
    private static final int MAX_PATH_LENGTH = 4096;
    private static final int MAX_SEGMENT_LENGTH = 255;
    private static final String PRIVATE_PREFIX = ".lanftp-";

    private LanFtpPath() {}

    public static String resolve(String workingDirectory, String requestedPath) {
        String cwd = normalizeInput(workingDirectory, "workingDirectory");
        String req = normalizeInput(requestedPath, "requestedPath");
        String combined = req.startsWith("/") ? req : ("/".equals(cwd) ? "/" + req : cwd + "/" + req);
        Deque<String> segments = new ArrayDeque<>();
        for (String seg : combined.split("/", -1)) {
            if (seg.isEmpty() || ".".equals(seg)) continue;
            if ("..".equals(seg)) {
                if (segments.isEmpty()) throw new IllegalArgumentException("FTP path escapes the export root");
                segments.removeLast();
                continue;
            }
            if (seg.length() > MAX_SEGMENT_LENGTH) throw new IllegalArgumentException("FTP path segment is too long");
            if (seg.regionMatches(true, 0, PRIVATE_PREFIX, 0, PRIVATE_PREFIX.length())) {
                throw new IllegalArgumentException("FTP path uses a reserved internal name");
            }
            segments.addLast(seg);
        }
        StringBuilder out = new StringBuilder("/");
        Iterator<String> it = segments.iterator();
        while (it.hasNext()) {
            out.append(it.next());
            if (it.hasNext()) out.append('/');
        }
        if (out.length() > MAX_PATH_LENGTH) throw new IllegalArgumentException("FTP path is too long");
        return out.toString();
    }

    public static String parent(String absolutePath) {
        String n = resolve("/", absolutePath);
        int sep = n.lastIndexOf('/');
        return sep <= 0 ? "/" : n.substring(0, sep);
    }

    public static String name(String absolutePath) {
        String n = resolve("/", absolutePath);
        return "/".equals(n) ? "" : n.substring(n.lastIndexOf('/') + 1);
    }

    private static String normalizeInput(String value, String name) {
        if (value == null || value.isEmpty()) throw new IllegalArgumentException(name + " is empty");
        if (value.indexOf('\u0000') >= 0 || value.indexOf('\\') >= 0) throw new IllegalArgumentException(name + " contains an unsafe separator");
        String lower = value.toLowerCase(Locale.ROOT);
        if (lower.contains("%2f") || lower.contains("%5c")) throw new IllegalArgumentException(name + " contains an encoded separator");
        return Normalizer.normalize(value, Normalizer.Form.NFC);
    }
}
