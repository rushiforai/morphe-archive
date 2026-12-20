package dev.jason.gboardpatches.extension.languagemodels;

import java.io.*;
import java.security.MessageDigest;
import java.util.Locale;

/** Content identities from reviewed Google ZIPs; a filename alone never proves a version. */
public final class GboardKeyCorrectionIdentity {
    private GboardKeyCorrectionIdentity() {}

    public static long versionForHash(String hash) {
        if ("6802978e328616a2d7de1e23347cd7daf896ac0d0e2be5771f4921a86628692c".equals(hash)) return 2020082801L;
        return "11333d811d060b6dd06de02ced8dd71717696a39228d7b083b697005aedbf248".equals(hash) ? 2024052201L : 0;
    }

    public static String hash(File file) {
        if (!file.getName().endsWith(".tflite") || !file.isFile() || file.length() > 262144) return "";
        try (FileInputStream s = new FileInputStream(file)) {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[8192];
            for (int n, tot = 0; (n = s.read(buf)) != -1; ) {
                if ((tot += n) > 262144) return "";
                md.update(buf, 0, n);
            }
            StringBuilder out = new StringBuilder();
            for (byte b : md.digest()) out.append(String.format(Locale.ROOT, "%02x", b & 255));
            return out.toString();
        } catch (Exception ignored) { return ""; }
    }
}
