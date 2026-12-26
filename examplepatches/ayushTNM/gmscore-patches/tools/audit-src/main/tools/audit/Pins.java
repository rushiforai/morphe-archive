package tools.audit;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Set;

/** Literal pins from CONTRACT *Pins and setup*. */
final class Pins {
    /** The standard inputs, microG 0.3.18.252432 and 0.3.19.252432. */
    static final Set<String> INPUT_SHA256 = Set.of(
            "1094fa60ace2367ac52bd08d1bd4f33fa8144ba930e355121b28234b8ebbf382",
            "9538d04e2a9dec0d4bc6bf1fdc6f10fa1d538633b5c2bef828f4225ab3fe2390");

    private Pins() {
    }

    static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The file's bytes, after refusing a symbolic link or non-regular file. */
    static byte[] readRegular(Path path) throws IOException {
        if (Files.isSymbolicLink(path) || !Files.isRegularFile(path)) {
            throw new AuditFailure("input/path", path + " is not a regular file");
        }
        return Files.readAllBytes(path);
    }

    /** Requires {@code bytes} to be a standard input. */
    static void requireStandard(byte[] bytes, String what) {
        String actual = sha256(bytes);
        AuditFailure.require(INPUT_SHA256.contains(actual), "input/hash", what + " sha256 " + actual + " is not a supported input");
    }
}
