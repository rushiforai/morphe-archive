package tools.audit;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Reads named entries of an APK held in memory; a name present more than once fails. */
final class Apk {
    private Apk() {
    }

    static Map<String, byte[]> entries(byte[] apk, List<String> names) throws IOException {
        Map<String, byte[]> found = new HashMap<>();
        Set<String> seen = new HashSet<>();
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(apk))) {
            for (ZipEntry entry; (entry = zip.getNextEntry()) != null; ) {
                AuditFailure.require(seen.add(entry.getName()), "zip/duplicate", entry.getName());
                if (names.contains(entry.getName())) found.put(entry.getName(), zip.readAllBytes());
            }
        }
        for (String name : names) AuditFailure.require(found.containsKey(name), "zip/missing", name);
        return found;
    }
}
