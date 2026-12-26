package tools.audit;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.zip.CRC32;

/**
 * CONTRACT G1 *Baseline profile carry-over* (a)–(d), on the entries decoded by {@link Profiles}. Parts resolve
 * through their DEX to class descriptors and method signatures with their hot/startup/post-startup flags:
 * an output DEX byte-identical to its input keeps exactly its input part; a changed original keeps its input
 * part minus the classes relocated out of it and the methods those classes own; a Patcher-generated DEX holds
 * only the profile of the relocated classes placed in it. A part is present exactly where that is nonempty.
 * Inline caches: the pinned writer writes none and its reader skips them, so input and output must have none.
 */
final class ProfileAudit {
    private ProfileAudit() {
    }

    /** One part resolved: profiled class descriptors and method signature → flags. */
    record Resolved(Set<String> classes, Map<String, Integer> methods) {
        boolean isEmpty() {
            return classes.isEmpty() && methods.isEmpty();
        }
    }

    static String artKey(String dex) {
        return dex.equals("classes.dex") ? "base.apk" : "base.apk!" + dex;
    }

    static long crc32(byte[] bytes) {
        CRC32 crc = new CRC32();
        crc.update(bytes);
        return crc.getValue();
    }

    static void check(DexAudit.Side input, DexAudit.Side output, Map<String, DexModel> in, Map<String, DexModel> out,
                      Map<String, String> source, Map<String, String> placement, Consumer<String> report) {
        // The input profile: six consistent parts, as the standard input carries them.
        AuditFailure.require(input.prof() != null && input.profm() != null, "profile/input", "input profile entries missing");
        List<Profiles.Part> inParts = Profiles.readV010(input.prof());
        List<Profiles.Part> inMeta = Profiles.readMetadata(input.profm());
        consistent(inParts, inMeta, null, input, in, "profile/input");
        AuditFailure.require(keys(inParts).equals(input.names()), "profile/input", "input parts " + keys(inParts));

        AuditFailure.require(output.prof() != null && output.profm() != null && output.art() != null, "profile/a",
                "output profile entries missing");
        List<Profiles.Part> v010 = Profiles.readV010(output.prof());
        List<Profiles.Part> meta = Profiles.readMetadata(output.profm());
        List<Profiles.Part> art = Profiles.readV015(output.art());
        consistent(v010, meta, art, output, out, null);

        // (d) conservation by descriptor and signature.
        Map<String, Resolved> inputResolved = new TreeMap<>();
        for (Profiles.Part p : inParts) inputResolved.put(p.key, resolve(p, in.get(p.key)));
        Map<String, Profiles.Part> inputByName = new TreeMap<>();
        for (Profiles.Part p : inParts) inputByName.put(p.key, p);
        Map<String, Profiles.Part> outputByName = new TreeMap<>();
        for (Profiles.Part p : v010) outputByName.put(p.key, p);
        List<String> present = new ArrayList<>();
        int classes = 0;
        int methods = 0;
        for (String name : output.names()) {
            Resolved expected = expected(name, input, output, in, out, source, placement, inputResolved);
            Profiles.Part part = outputByName.get(name);
            AuditFailure.require((part != null) == !expected.isEmpty(), "profile/d", name + (part == null
                    ? " has no part but should carry " + expected.classes().size() + " classes and " + expected.methods().size() + " methods"
                    : " has a part but nothing to carry"));
            if (part == null) continue;
            present.add(name);
            Resolved actual = resolve(part, out.get(name));
            AuditFailure.require(actual.classes().equals(expected.classes()), "profile/d", name + " classes "
                    + diff(actual.classes(), expected.classes()));
            AuditFailure.require(actual.methods().equals(expected.methods()), "profile/d", name + " methods "
                    + diff(actual.methods(), expected.methods()));
            if (dexIndex(name) <= DexAudit.ORIGINAL_DEX && Arrays.equals(input.dex().get(name), output.dex().get(name))) {
                Profiles.Part was = inputByName.get(name);
                AuditFailure.require(was.sameContent(part) && was.checksum == part.checksum && was.methodCount == part.methodCount,
                        "profile/d", name + " is byte-identical but its part changed");
            }
            classes += actual.classes().size();
            methods += actual.methods().size();
        }
        int inputClasses = 0;
        int inputMethods = 0;
        for (Resolved r : inputResolved.values()) {
            inputClasses += r.classes().size();
            inputMethods += r.methods().size();
        }
        report.accept("profile: " + present.size() + " parts " + present + "; " + classes + " classes and " + methods
                + " methods carried of the input's " + inputClasses + " and " + inputMethods + "; (a)-(d) hold");
    }

    private static int dexIndex(String name) {
        return ArchiveAudit.dexNumber(name);
    }

    private static List<String> keys(List<Profiles.Part> parts) {
        List<String> keys = new ArrayList<>();
        for (Profiles.Part p : parts) keys.add(p.key);
        return keys;
    }

    /**
     * (a)–(c), or the input's equivalent for v010 and profm when {@code art} is null: same DEX list in DEX order,
     * keys, checksums = CRC-32 of the DEX entry, method and type counts, class-def indices defining exactly the
     * profiled types, v015 = v010, no inline caches.
     */
    private static void consistent(List<Profiles.Part> v010, List<Profiles.Part> meta, List<Profiles.Part> art,
                                   DexAudit.Side side, Map<String, DexModel> models, String inputCheck) {
        String a = inputCheck == null ? "profile/a" : inputCheck;
        String b = inputCheck == null ? "profile/b" : inputCheck;
        String c = inputCheck == null ? "profile/c" : inputCheck;
        AuditFailure.require(!v010.isEmpty(), a, "no parts");
        AuditFailure.require(meta.size() == v010.size(), a, "profm has " + meta.size() + " parts, baseline.prof " + v010.size());
        AuditFailure.require(art == null || art.size() == v010.size(), a, "art profile has " + (art == null ? 0 : art.size())
                + " parts, baseline.prof " + v010.size());
        int last = 0;
        for (int i = 0; i < v010.size(); i++) {
            Profiles.Part p = v010.get(i);
            AuditFailure.require(side.names().contains(p.key), a, "part " + i + " key " + p.key + " is not an output DEX");
            AuditFailure.require(dexIndex(p.key) > last, a, "part " + i + " " + p.key + " out of DEX order");
            last = dexIndex(p.key);
            AuditFailure.require(meta.get(i).key.equals(p.key), a, "profm part " + i + " key " + meta.get(i).key + ", expected " + p.key);
            if (art != null) {
                AuditFailure.require(art.get(i).key.equals(artKey(p.key)), a, "art profile part " + i + " key " + art.get(i).key
                        + ", expected " + artKey(p.key));
            }
            DexModel dex = models.get(p.key);
            long crc = crc32(side.dex().get(p.key));
            AuditFailure.require(p.checksum == crc, b, p.key + " checksum " + Long.toHexString(p.checksum) + ", DEX CRC-32 "
                    + Long.toHexString(crc));
            AuditFailure.require(p.methodCount == dex.methodCount, b, p.key + " method count " + p.methodCount + ", DEX " + dex.methodCount);
            AuditFailure.require(meta.get(i).typeCount == dex.typeCount, b, p.key + " profm type count " + meta.get(i).typeCount
                    + ", DEX " + dex.typeCount);
            for (int type : p.classes) AuditFailure.require(type < dex.typeCount, b, p.key + " class type " + type + " out of range");
            for (int method : p.methods.keySet()) AuditFailure.require(method < dex.methodCount, b, p.key + " method " + method + " out of range");
            int[] defined = new int[meta.get(i).classDefs.length];
            for (int k = 0; k < defined.length; k++) {
                int def = meta.get(i).classDefs[k];
                AuditFailure.require(def < dex.classDefTypes.length, b, p.key + " class def " + def + " out of range");
                defined[k] = dex.classDefTypes[def];
            }
            Arrays.sort(defined);
            AuditFailure.require(Arrays.equals(defined, p.classes), b, p.key + " profm class defs define " + defined.length
                    + " types, not the " + p.classes.length + " profiled classes");
            AuditFailure.require(p.inlineCaches.isEmpty(), inputCheck == null ? "profile/d" : inputCheck, p.key + " has inline caches");
            if (art != null) {
                Profiles.Part q = art.get(i);
                AuditFailure.require(q.checksum == p.checksum && q.methodCount == p.methodCount, c, p.key + " v015 checksum/method count differ");
                AuditFailure.require(q.typeCount == dex.typeCount, b, p.key + " v015 type count " + q.typeCount + ", DEX " + dex.typeCount);
                AuditFailure.require(Arrays.equals(q.classes, p.classes), c, p.key + " v015 classes differ from v010");
                AuditFailure.require(q.methods.equals(p.methods), c, p.key + " v015 methods or flags differ from v010");
            }
        }
    }

    private static Resolved resolve(Profiles.Part p, DexModel dex) {
        Set<String> classes = new TreeSet<>();
        for (int type : p.classes) classes.add(dex.type(type));
        Map<String, Integer> methods = new TreeMap<>();
        for (Map.Entry<Integer, Integer> e : p.methods.entrySet()) {
            AuditFailure.require(methods.put(dex.methodSignature(e.getKey()), e.getValue()) == null, "profile/b",
                    p.key + " profiles a method twice");
        }
        return new Resolved(classes, methods);
    }

    private static Resolved expected(String name, DexAudit.Side input, DexAudit.Side output, Map<String, DexModel> in,
                                     Map<String, DexModel> out, Map<String, String> source, Map<String, String> placement,
                                     Map<String, Resolved> inputResolved) {
        if (dexIndex(name) <= DexAudit.ORIGINAL_DEX) {
            Resolved was = inputResolved.get(name);
            Set<String> classes = new TreeSet<>();
            for (String cls : was.classes()) if (!moved(cls, name, source, placement)) classes.add(cls);
            Map<String, Integer> methods = new TreeMap<>();
            for (Map.Entry<String, Integer> e : was.methods().entrySet()) {
                if (!moved(owner(e.getKey()), name, source, placement)) methods.put(e.getKey(), e.getValue());
            }
            return new Resolved(classes, methods);
        }
        Set<String> classes = new TreeSet<>();
        Map<String, Integer> methods = new TreeMap<>();
        Map<String, Integer> ids = null;
        for (Map.Entry<String, Resolved> part : inputResolved.entrySet()) {
            for (String cls : part.getValue().classes()) {
                if (moved(cls, part.getKey(), source, placement) && placement.get(cls).equals(name)) classes.add(cls);
            }
            for (Map.Entry<String, Integer> e : part.getValue().methods().entrySet()) {
                String owner = owner(e.getKey());
                if (!moved(owner, part.getKey(), source, placement) || !placement.get(owner).equals(name)) continue;
                if (ids == null) ids = out.get(name).methodIds();
                AuditFailure.require(ids.containsKey(e.getKey()), "profile/d", name + " lacks the method id of the moved "
                        + e.getKey() + ", so its profile cannot be carried over");
                methods.merge(e.getKey(), e.getValue(), (x, y) -> x | y);
            }
        }
        return new Resolved(classes, methods);
    }

    /** Whether {@code cls} was defined in the input DEX {@code dex} and placed elsewhere. */
    private static boolean moved(String cls, String dex, Map<String, String> source, Map<String, String> placement) {
        return dex.equals(source.get(cls)) && !dex.equals(placement.get(cls));
    }

    private static String owner(String signature) {
        return signature.substring(0, signature.indexOf("->"));
    }

    private static String diff(Set<String> actual, Set<String> expected) {
        Set<String> extra = new TreeSet<>(actual);
        extra.removeAll(expected);
        Set<String> missing = new TreeSet<>(expected);
        missing.removeAll(actual);
        return "added " + extra + ", dropped " + missing;
    }

    private static String diff(Map<String, Integer> actual, Map<String, Integer> expected) {
        List<String> lines = new ArrayList<>();
        Set<String> keys = new TreeSet<>(actual.keySet());
        keys.addAll(expected.keySet());
        for (String k : keys) {
            if (!java.util.Objects.equals(actual.get(k), expected.get(k))) lines.add(k + " " + actual.get(k) + " expected " + expected.get(k));
            if (lines.size() == 5) break;
        }
        return lines.toString();
    }
}
