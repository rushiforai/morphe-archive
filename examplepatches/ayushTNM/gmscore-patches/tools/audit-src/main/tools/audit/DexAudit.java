package tools.audit;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The DEX files of one side. */
final class DexAudit {
    static final int ORIGINAL_DEX = 6;

    /** The DEX entries of one side by name in DEX order, and its profile entries (null where absent). */
    record Side(List<String> names, Map<String, byte[]> dex, byte[] prof, byte[] profm, byte[] art) {
    }

    private DexAudit() {
    }

    /** Class descriptor → the DEX that defines it; C5: no class is defined in two DEX files of the set. */
    static Map<String, String> classes(Map<String, DexModel> models) {
        Map<String, String> where = new HashMap<>();
        for (DexModel m : models.values()) {
            for (String cls : m.classes.keySet()) {
                String old = where.put(cls, m.name);
                AuditFailure.require(old == null, "dex/format", "C5 " + cls + " defined in " + old + " and " + m.name);
            }
        }
        return where;
    }
}
