/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.hushthreads.buildlogic;

import java.nio.charset.StandardCharsets;

/** Package URLs for Maven components, as the SBOM and the build classpath inventory list them. */
public final class Purl {
    private Purl() {
    }

    /** A purl segment, percent-encoded outside the characters the purl spec leaves as they are. */
    public static String segment(String text) {
        StringBuilder out = new StringBuilder();
        for (byte b : text.getBytes(StandardCharsets.UTF_8)) {
            int c = b & 0xff;
            boolean plain = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9')
                    || c == '.' || c == '-' || c == '_' || c == '~';
            if (plain) {
                out.append((char) c);
            } else {
                out.append(String.format("%%%02X", c));
            }
        }
        return out.toString();
    }

    public static String maven(String group, String name, String version) {
        return "pkg:maven/" + segment(group) + "/" + segment(name) + "@" + segment(version);
    }
}
