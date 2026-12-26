package tools.sites;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** The bytes of one APK the scanner reads: its SHA-256 and the entries it needs. Read-only. */
final class Input {
    final String sha256;
    private final Map<String, byte[]> entries;

    Input(String sha256, Map<String, byte[]> entries) {
        this.sha256 = sha256;
        this.entries = Collections.unmodifiableMap(entries);
    }

    /**
     * Reads a regular, non-link file once; the hashed bytes are the parsed bytes (no second open of the path).
     * Refuses duplicate entry names and DEX entries other than the six source DEX.
     */
    static Input read(Path apk) throws IOException {
        if (!Files.isRegularFile(apk, LinkOption.NOFOLLOW_LINKS)) throw new IOException("APK is not a regular file");
        return parse(Files.readAllBytes(apk));
    }

    /** Parses the given APK bytes; the SHA-256 is computed over exactly these bytes. */
    static Input parse(byte[] bytes) throws IOException {
        Map<String, byte[]> entries = new LinkedHashMap<>();
        TreeSet<String> names = new TreeSet<>();
        TreeSet<String> dex = new TreeSet<>();
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(bytes))) {
            for (ZipEntry entry; (entry = zip.getNextEntry()) != null; ) {
                String name = entry.getName();
                if (!names.add(name)) throw new IOException("duplicate ZIP entry name");
                if (name.matches("classes[0-9]*\\.dex")) dex.add(name);
                if (Pins.DEX.contains(name) || name.equals("AndroidManifest.xml") || name.equals("resources.arsc") || name.startsWith("res/")) {
                    entries.put(name, zip.readAllBytes());
                }
            }
        }
        if (names.isEmpty()) throw new IOException("APK has no ZIP entries");
        if (!dex.equals(new TreeSet<>(Pins.DEX))) throw new IOException("DEX entries differ from the six source DEX");
        return new Input(sha256(bytes), entries);
    }

    byte[] entry(String name) throws IOException {
        byte[] bytes = entries.get(name);
        if (bytes == null) throw new IOException("missing APK entry " + name);
        return bytes;
    }

    static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
