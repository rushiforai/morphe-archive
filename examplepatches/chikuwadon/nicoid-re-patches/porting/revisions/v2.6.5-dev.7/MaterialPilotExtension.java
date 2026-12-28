package app.nicoid.patches;

import app.morphe.patcher.patch.BytecodePatchBuilder;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.function.Supplier;

/** Preserve complete, fail-closed exact-byte validation for each partition.
 * No mutable Patcher internals, cache, or second resource open. */
public final class MaterialPilotExtension implements Supplier<InputStream> {
    private final boolean stable;

    private MaterialPilotExtension(boolean stable) { this.stable = stable; }

    static void attach(BytecodePatchBuilder builder) {
        builder.extendWith(new MaterialPilotExtension(false));
        builder.extendWith(new MaterialPilotExtension(true));
        // The existing helper-stable registration is appended by the exact
        // reviewed dev.4 AddExtension transformer before D8.
    }

    @Override public InputStream get() {
        try {
            int size = stable ? 603600 : 321004;
            String path = stable ? "/nicoid/material-stable.mpe" : "/nicoid/material-slider.mpe";
            String expected = stable
                ? "26339d4a040e49b547708d63956ffdbdac09889c1c6beda4e1dd345c8d028766"
                : "ad78254263f33512cffb3e4e3ef56a6a6a21231b0340996d9ba971a0caae27d5";
            byte[] bytes = new byte[size];
            try (InputStream in = MaterialPilotExtension.class.getResourceAsStream(path)) {
                if (in == null) throw new IllegalStateException("missing Material payload");
                int pos = 0;
                while (pos < bytes.length) {
                    int n = in.read(bytes, pos, bytes.length - pos);
                    if (n < 0) throw new IllegalStateException("Material payload size");
                    if (n == 0) {
                        int b = in.read();
                        if (b < 0) throw new IllegalStateException("Material payload size");
                        bytes[pos++] = (byte)b;
                    } else {
                        pos += n;
                    }
                }
                if (in.read() != -1) throw new IllegalStateException("Material payload size");
            }
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
            StringBuilder hex = new StringBuilder(64);
            for (byte b : digest) {
                hex.append(Character.forDigit((b >>> 4) & 15, 16));
                hex.append(Character.forDigit(b & 15, 16));
            }
            if (!expected.equals(hex.toString()))
                throw new IllegalStateException("Material payload hash");
            return new ByteArrayInputStream(bytes);
        } catch (Exception e) {
            throw new IllegalStateException("Material Slider extension could not be applied", e);
        }
    }
}
